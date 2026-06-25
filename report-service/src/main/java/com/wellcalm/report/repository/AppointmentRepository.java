package com.wellcalm.report.repository;

import com.wellcalm.common.entity.Appointment;
import com.wellcalm.common.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    long countByStatus(AppointmentStatus status);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.startTime >= :startDate AND a.startTime < :endDate")
    long countByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.status = :status AND a.startTime >= :startDate AND a.startTime < :endDate")
    long countByStatusAndDateRange(
        @Param("status") AppointmentStatus status,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    List<Appointment> findByExpertIdAndStartTimeBetween(
        Long expertId,
        LocalDateTime startDate,
        LocalDateTime endDate
    );

    @Query("SELECT a.expert.id, COUNT(a) FROM Appointment a WHERE a.status = 'COMPLETED' GROUP BY a.expert.id ORDER BY COUNT(a) DESC")
    List<Object[]> findTopPsychologistsByCompletedAppointments();
}
