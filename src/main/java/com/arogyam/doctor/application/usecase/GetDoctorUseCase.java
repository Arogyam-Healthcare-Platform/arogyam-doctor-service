package com.arogyam.doctor.application.usecase;

import com.arogyam.doctor.application.dto.DoctorResponse;
import com.arogyam.doctor.domain.model.Specialization;
import com.arogyam.doctor.infrastructure.persistence.SpringDataDoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetDoctorUseCase {

    private final SpringDataDoctorRepository repository;

    public DoctorResponse executeByUserId(String userId) {
        return repository.findByUserId(userId)
                .map(DoctorResponse::fromEntity)
                .orElseThrow(() -> new IllegalArgumentException("Doctor profile not found for User ID: " + userId));
    }

    public DoctorResponse executeByDoctorId(String doctorId) {
        return repository.findById(doctorId)
                .map(DoctorResponse::fromEntity)
                .orElseThrow(() -> new IllegalArgumentException("Doctor profile not found for ID: " + doctorId));
    }

    public Page<DoctorResponse> executeListAll(int page, int size) {
        return repository.findAll(PageRequest.of(page, size))
                .map(DoctorResponse::fromEntity);
    }

    public Page<DoctorResponse> executeFindBySpecialization(Specialization specialization, int page, int size) {
        return repository.findBySpecialization(specialization, PageRequest.of(page, size))
                .map(DoctorResponse::fromEntity);
    }
}
