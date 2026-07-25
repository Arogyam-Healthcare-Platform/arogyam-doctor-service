package com.arogyam.doctor.application.usecase;

import com.arogyam.doctor.application.dto.CreateDoctorRequest;
import com.arogyam.doctor.application.dto.DoctorResponse;
import com.arogyam.doctor.infrastructure.persistence.DoctorJpaEntity;
import com.arogyam.doctor.infrastructure.persistence.SpringDataDoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreateDoctorUseCase {

    private final SpringDataDoctorRepository repository;

    @Transactional
    public DoctorResponse execute(CreateDoctorRequest request) {
        if (repository.findByUserId(request.userId()).isPresent()) {
            throw new IllegalArgumentException("Doctor profile already exists for User ID: " + request.userId());
        }

        DoctorJpaEntity entity = DoctorJpaEntity.builder()
                .id("doc_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12))
                .userId(request.userId())
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .licenseNumber(request.licenseNumber())
                .specialization(request.specialization())
                .experienceYears(request.experienceYears())
                .consultationFee(request.consultationFee())
                .phone(request.phone())
                .clinicAddress(request.clinicAddress())
                .bio(request.bio())
                .build();

        DoctorJpaEntity saved = repository.save(entity);
        return DoctorResponse.fromEntity(saved);
    }
}
