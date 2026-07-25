package com.arogyam.doctor.application.dto;

import com.arogyam.doctor.domain.model.Specialization;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateDoctorRequest(
    @NotBlank(message = "userId is required")
    String userId,

    @NotBlank(message = "firstName is required")
    String firstName,

    @NotBlank(message = "lastName is required")
    String lastName,

    @NotBlank(message = "email is required")
    @Email(message = "Invalid email format")
    String email,

    @NotBlank(message = "licenseNumber is required")
    String licenseNumber,

    @NotNull(message = "specialization is required")
    Specialization specialization,

    Integer experienceYears,
    Double consultationFee,
    String phone,
    String clinicAddress,
    String bio
) {}
