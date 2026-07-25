package com.arogyam.doctor.application.dto;

import com.arogyam.doctor.domain.model.Specialization;
import com.arogyam.doctor.infrastructure.persistence.DoctorJpaEntity;

public record DoctorResponse(
    String id,
    String userId,
    String firstName,
    String lastName,
    String email,
    String licenseNumber,
    Specialization specialization,
    Integer experienceYears,
    Double consultationFee,
    Double rating,
    String phone,
    String clinicAddress,
    String bio
) {
    public static DoctorResponse fromEntity(DoctorJpaEntity entity) {
        return new DoctorResponse(
            entity.getId(),
            entity.getUserId(),
            entity.getFirstName(),
            entity.getLastName(),
            entity.getEmail(),
            entity.getLicenseNumber(),
            entity.getSpecialization(),
            entity.getExperienceYears(),
            entity.getConsultationFee(),
            entity.getRating(),
            entity.getPhone(),
            entity.getClinicAddress(),
            entity.getBio()
        );
    }
}
