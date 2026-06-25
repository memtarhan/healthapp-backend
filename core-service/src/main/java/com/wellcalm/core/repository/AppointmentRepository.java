package com.wellcalm.core.repository;

import com.wellcalm.common.entity.Appointment;
import com.wellcalm.common.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientIdOrderByStartTimeDesc(Long patientId);
    List<Appointment> findByExpertIdOrderByStartTimeDesc(Long expertId);
    List<Appointment> findByStatusOrderByStartTimeDesc(AppointmentStatus status);
    List<Appointment> findByStartTimeBetween(LocalDateTime start, LocalDateTime end);
    List<Appointment> findByExpertIdAndStartTimeBetween(Long expertId, LocalDateTime start, LocalDateTime end);
    List<Appointment> findByPatientIdAndExpertIdAndStatus(Long patientId, Long expertId, AppointmentStatus status);

    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.patient p LEFT JOIN FETCH p.user LEFT JOIN FETCH a.expert e LEFT JOIN FETCH e.user ORDER BY a.startTime DESC")
    List<Appointment> findAllWithDetails();

    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.patient p LEFT JOIN FETCH p.user LEFT JOIN FETCH a.expert e LEFT JOIN FETCH e.user WHERE a.patient.id = :patientId ORDER BY a.startTime DESC")
    List<Appointment> findByPatientIdWithDetails(@Param("patientId") Long patientId);

    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.patient p LEFT JOIN FETCH p.user LEFT JOIN FETCH a.expert e LEFT JOIN FETCH e.user WHERE a.expert.id = :expertId ORDER BY a.startTime DESC")
    List<Appointment> findByExpertIdWithDetails(@Param("expertId") Long expertId);

    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.patient p LEFT JOIN FETCH p.user LEFT JOIN FETCH a.expert e LEFT JOIN FETCH e.user WHERE a.id = :id")
    Optional<Appointment> findByIdWithDetails(@Param("id") Long id);

    Optional<Appointment> findByRoomId(String roomId);
}
