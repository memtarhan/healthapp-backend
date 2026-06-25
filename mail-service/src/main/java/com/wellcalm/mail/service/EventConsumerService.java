package com.wellcalm.mail.service;

import com.wellcalm.common.event.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

@Service
public class EventConsumerService {

    private static final Logger log = LoggerFactory.getLogger(EventConsumerService.class);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final EmailService emailService;

    public EventConsumerService(EmailService emailService) {
        this.emailService = emailService;
    }

    @KafkaListener(topics = "user-registered", groupId = "mail-service-group",
                   containerFactory = "userRegisteredKafkaListenerContainerFactory")
    public void handleUserRegistered(UserRegisteredEvent event) {
        log.info("Received UserRegisteredEvent for: {}", event.getEmail());
        try {
            if (event.getVerificationToken() != null) {
                emailService.sendActivationEmail(event.getEmail(), event.getName(), event.getVerificationToken());
            }
        } catch (Exception e) {
            log.error("Failed to send activation email to: {}", event.getEmail(), e);
        }
    }

    @KafkaListener(topics = "expert-application", groupId = "mail-service-group",
                   containerFactory = "expertApplicationKafkaListenerContainerFactory")
    public void handleExpertApplication(ExpertApplicationEvent event) {
        log.info("Received ExpertApplicationEvent for: {}", event.getEmail());
        try {
            emailService.sendExpertApplicationReceived(event.getEmail(), event.getFullName());
        } catch (Exception e) {
            log.error("Failed to send expert-application-received email to: {}", event.getEmail(), e);
        }
        try {
            if (event.getAdminEmails() != null && !event.getAdminEmails().isEmpty()) {
                emailService.sendAdminExpertApplicationNotification(
                        event.getAdminEmails(), event.getFullName(), event.getRole());
            }
        } catch (Exception e) {
            log.error("Failed to send admin notification for expert application", e);
        }
    }

    @KafkaListener(topics = "expert-approved", groupId = "mail-service-group",
                   containerFactory = "expertApprovedKafkaListenerContainerFactory")
    public void handleExpertApproved(ExpertApprovedEvent event) {
        log.info("Received ExpertApprovedEvent for: {}", event.getEmail());
        try {
            String password = event.getTemporaryPassword() != null ? event.getTemporaryPassword() : "ChangeMe123";
            emailService.sendExpertApproved(event.getEmail(), event.getFullName(), password);
        } catch (Exception e) {
            log.error("Failed to send expert-approved email to: {}", event.getEmail(), e);
        }
    }

    @KafkaListener(topics = "appointment-created", groupId = "mail-service-group",
                   containerFactory = "appointmentCreatedKafkaListenerContainerFactory")
    public void handleAppointmentCreated(AppointmentCreatedEvent event) {
        log.info("Received AppointmentCreatedEvent for appointment: {}", event.getAppointmentId());
        try {
            if (event.getPatientEmail() != null) {
                String time = event.getStartTime().format(FORMATTER);
                emailService.sendAppointmentConfirmation(
                        event.getPatientEmail(), event.getPatientName(),
                        event.getPsychologistName(), time, event.getRoomId());
            }
        } catch (Exception e) {
            log.error("Failed to send appointment confirmation email", e);
        }
    }

    @KafkaListener(topics = "appointment-approval", groupId = "mail-service-group",
                   containerFactory = "appointmentApprovalKafkaListenerContainerFactory")
    public void handleAppointmentApproval(AppointmentApprovalEvent event) {
        log.info("Received AppointmentApprovalEvent for appointment: {}, approved={}", event.getAppointmentId(), event.isApproved());
        try {
            if (event.getPatientEmail() == null) return;
            String time = event.getStartTime().format(FORMATTER);
            if (event.isApproved()) {
                emailService.sendAppointmentApproved(
                        event.getPatientEmail(), event.getPatientName(),
                        event.getPsychologistName(), time, null);
            } else {
                emailService.sendAppointmentRejected(
                        event.getPatientEmail(), event.getPatientName(),
                        event.getPsychologistName(), event.getRejectionReason());
            }
        } catch (Exception e) {
            log.error("Failed to send appointment approval/rejection email", e);
        }
    }
}
