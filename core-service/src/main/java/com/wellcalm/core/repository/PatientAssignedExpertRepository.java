package com.wellcalm.core.repository;

import com.wellcalm.common.entity.PatientAssignedExpert;
import com.wellcalm.common.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatientAssignedExpertRepository extends JpaRepository<PatientAssignedExpert, Long> {
    Optional<PatientAssignedExpert> findByPatientIdAndExpertRole(Long patientId, UserRole expertRole);

    List<PatientAssignedExpert> findAllByPatientId(Long patientId);

    List<PatientAssignedExpert> findAllByExpertId(Long expertId);

    boolean existsByPatientIdAndExpertId(Long patientId, Long expertId);
}
