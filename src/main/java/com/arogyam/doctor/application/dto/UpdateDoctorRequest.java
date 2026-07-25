package com.arogyam.doctor.application.dto;

import com.arogyam.doctor.domain.model.Specialization;

public record UpdateDoctorRequest(
    String firstName,
    String lastName,
    Specialization specialization,
    Integer experienceYears,
    Double consultationFee,
    String phone,
    String clinicAddress,
    String bio
) {}
