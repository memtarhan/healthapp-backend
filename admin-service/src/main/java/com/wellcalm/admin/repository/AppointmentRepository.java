package com.wellcalm.admin.repository;

import com.wellcalm.common.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.patient p LEFT JOIN FETCH p.user LEFT JOIN FETCH a.expert e LEFT JOIN FETCH e.user ORDER BY a.startTime DESC")
    List<Appointment> findAllByOrderByStartTimeDesc();

    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.expert e LEFT JOIN FETCH e.user LEFT JOIN FETCH a.patient p LEFT JOIN FETCH p.user WHERE a.patient.user.id = :userId ORDER BY a.startTime DESC")
    List<Appointment> findByPatientUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.startTime >= :start AND a.startTime < :end")
    long countByStartTimeBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    List<Appointment> findTop5ByOrderByCreatedAtDesc();
}
