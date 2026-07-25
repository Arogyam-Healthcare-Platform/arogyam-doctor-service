package com.arogyam.doctor.application.usecase;

import com.arogyam.doctor.infrastructure.persistence.SpringDataDoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteDoctorUseCase {

    private final SpringDataDoctorRepository repository;

    @Transactional
    public void execute(String doctorId) {
        if (!repository.existsById(doctorId)) {
            throw new IllegalArgumentException("Doctor profile not found for ID: " + doctorId);
        }
        repository.deleteById(doctorId);
    }
}
