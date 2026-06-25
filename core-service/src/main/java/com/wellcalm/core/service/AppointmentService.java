package com.wellcalm.core.service;

import com.wellcalm.common.dto.AppointmentDTO;
import com.wellcalm.common.dto.CreateAppointmentRequest;
import com.wellcalm.common.entity.*;
import com.wellcalm.common.event.AppointmentApprovalEvent;
import com.wellcalm.common.event.AppointmentCreatedEvent;
import com.wellcalm.core.repository.AppointmentRepository;
import com.wellcalm.core.repository.ExpertRepository;
import com.wellcalm.core.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final ExpertRepository expertRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public AppointmentDTO createAppointment(CreateAppointmentRequest request) {
        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        Expert expert = expertRepository.findById(request.getPsychologistId())
                .orElseThrow(() -> new RuntimeException("Expert not found"));

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .expert(expert)
                .startTime(request.getScheduledAt())
                .endTime(request.getScheduledAt().plusMinutes(60))
                .status(AppointmentStatus.PENDING_APPROVAL)
                .approvedByExpert(false)
                .sessionCompleted(false)
                .creditDeducted(false)
                .sessionDurationSeconds(0)
                .notes(request.getNotes())
                .build();

        appointment = appointmentRepository.save(appointment);

        log.info("Created appointment: {} for patient: {} with expert: {}",
                appointment.getId(), patient.getId(), expert.getId());

        // Publish event to Kafka (with enriched patient/expert data for email)
        try {
            AppointmentCreatedEvent event = new AppointmentCreatedEvent(
                    appointment.getId(),
                    patient.getId(),
                    expert.getId(),
                    appointment.getStartTime(),
                    appointment.getRoomId(),
                    patient.getUser().getEmail(),
                    patient.getUser().getFullName(),
                    expert.getUser().getFullName());
            kafkaTemplate.send("appointment-created", event);
            log.info("Published AppointmentCreatedEvent for appointment: {}", appointment.getId());
        } catch (Exception e) {
            log.error("Failed to publish AppointmentCreatedEvent: {}", e.getMessage());
        }

        return toDTO(appointment);
    }

    public List<AppointmentDTO> getPatientAppointments(Long patientId) {
        return appointmentRepository.findByPatientIdWithDetails(patientId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<AppointmentDTO> getPsychologistAppointments(Long expertId) {
        return appointmentRepository.findByExpertIdWithDetails(expertId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public AppointmentDTO getAppointment(Long id) {
        Appointment appointment = appointmentRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));
        return toDTO(appointment);
    }

    @Transactional
    public AppointmentDTO updateAppointmentStatus(Long id, AppointmentStatus status) {
        Appointment appointment = appointmentRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        appointment.setStatus(status);
        appointment = appointmentRepository.save(appointment);

        log.info("Updated appointment {} status to: {}", id, status);

        return toDTO(appointment);
    }

    @Transactional
    public void cancelAppointment(Long id) {
        Appointment appointment = appointmentRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);

        log.info("Cancelled appointment: {}", id);
    }

    public List<AppointmentDTO> getAllAppointments() {
        return appointmentRepository.findAllWithDetails()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public AppointmentDTO approveAppointment(Long id) {
        Appointment appointment = appointmentRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        if (appointment.getStatus() != AppointmentStatus.PENDING_APPROVAL) {
            throw new RuntimeException("Appointment is not pending approval");
        }

        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointment.setApprovedByExpert(true);
        appointment = appointmentRepository.save(appointment);

        log.info("Approved appointment: {}", id);

        // Auto-reject other PENDING_APPROVAL appointments for the same patient+expert
        // pair
        List<Appointment> siblings = appointmentRepository.findByPatientIdAndExpertIdAndStatus(
                appointment.getPatient().getId(),
                appointment.getExpert().getId(),
                AppointmentStatus.PENDING_APPROVAL);
        for (Appointment sibling : siblings) {
            sibling.setStatus(AppointmentStatus.REJECTED);
            sibling.setApprovedByExpert(false);
            sibling.setNotes(sibling.getNotes() != null
                    ? sibling.getNotes() + "\nAuto-rejected: another alternative was approved"
                    : "Auto-rejected: another alternative was approved");
            appointmentRepository.save(sibling);
            log.info("Auto-rejected sibling appointment: {}", sibling.getId());
        }

        // Publish event to Kafka
        try {
            AppointmentApprovalEvent event = new AppointmentApprovalEvent(
                    appointment.getId(),
                    appointment.getPatient().getId(),
                    appointment.getExpert().getId(),
                    appointment.getPatient().getUser().getFullName(),
                    appointment.getExpert().getUser().getFullName(),
                    appointment.getPatient().getUser().getEmail(),
                    appointment.getStartTime(),
                    true,
                    null);
            kafkaTemplate.send("appointment-approval", event);
            log.info("Published AppointmentApprovalEvent for appointment: {}", id);
        } catch (Exception e) {
            log.error("Failed to publish AppointmentApprovalEvent", e);
        }

        return toDTO(appointment);
    }

    @Transactional
    public AppointmentDTO rejectAppointment(Long id, String reason) {
        Appointment appointment = appointmentRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        if (appointment.getStatus() != AppointmentStatus.PENDING_APPROVAL) {
            throw new RuntimeException("Appointment is not pending approval");
        }

        appointment.setStatus(AppointmentStatus.REJECTED);
        appointment.setApprovedByExpert(false);
        if (reason != null) {
            appointment.setNotes(appointment.getNotes() != null
                    ? appointment.getNotes() + "\nRejection reason: " + reason
                    : "Rejection reason: " + reason);
        }
        appointment = appointmentRepository.save(appointment);

        log.info("Rejected appointment: {}", id);

        // Publish event to Kafka
        try {
            AppointmentApprovalEvent event = new AppointmentApprovalEvent(
                    appointment.getId(),
                    appointment.getPatient().getId(),
                    appointment.getExpert().getId(),
                    appointment.getPatient().getUser().getFullName(),
                    appointment.getExpert().getUser().getFullName(),
                    appointment.getPatient().getUser().getEmail(),
                    appointment.getStartTime(),
                    false,
                    reason);
            kafkaTemplate.send("appointment-approval", event);
            log.info("Published AppointmentApprovalEvent (rejected) for appointment: {}", id);
        } catch (Exception e) {
            log.error("Failed to publish AppointmentApprovalEvent", e);
        }

        return toDTO(appointment);
    }

    public List<AppointmentDTO> getPendingAppointments(Long expertId) {
        return appointmentRepository.findByExpertIdWithDetails(expertId)
                .stream()
                .filter(a -> a.getStatus() == AppointmentStatus.PENDING_APPROVAL)
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private AppointmentDTO toDTO(Appointment appointment) {
        String expertType = appointment.getExpert().getUser().getRole() != null
                ? appointment.getExpert().getUser().getRole().name()
                : null;
        return AppointmentDTO.builder()
                .id(appointment.getId())
                .patientId(appointment.getPatient().getId())
                .patientName(appointment.getPatient().getUser().getFullName())
                .psychologistId(appointment.getExpert().getId())
                .psychologistName(appointment.getExpert().getUser().getFullName())
                .startTime(appointment.getStartTime())
                .endTime(appointment.getEndTime())
                .status(appointment.getStatus())
                .roomId(appointment.getRoomId())
                .notes(appointment.getNotes())
                .expertType(expertType)
                .sessionDurationSeconds(appointment.getSessionDurationSeconds())
                .sessionStartedAt(appointment.getSessionStartedAt())
                .build();
    }
}
