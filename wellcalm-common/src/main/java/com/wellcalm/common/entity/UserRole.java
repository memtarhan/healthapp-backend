package com.wellcalm.common.entity;

public enum UserRole {
    // Admin roles
    SUPER_ADMIN,
    ADMIN,

    // Patient role
    PATIENT,

    // Expert roles
    CLINICAL_PSYCHOLOGIST,      // Klinik Psikolog
    PSYCHOLOGICAL_COUNSELOR,    // Psikolojik Danışman
    PHYSIOTHERAPIST,            // Fizyoterapist
    DIETITIAN,                  // Diyetisyen

    // Legacy role - kept for backward compatibility
    PSYCHOLOGIST;               // Maps to CLINICAL_PSYCHOLOGIST for now

    public boolean isExpertRole() {
        return this == CLINICAL_PSYCHOLOGIST || this == PSYCHOLOGICAL_COUNSELOR
                || this == PHYSIOTHERAPIST || this == DIETITIAN || this == PSYCHOLOGIST;
    }

    public boolean isAdminRole() {
        return this == ADMIN || this == SUPER_ADMIN;
    }
}
