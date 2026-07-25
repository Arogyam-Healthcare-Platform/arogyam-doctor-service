package com.arogyam.doctor.application.usecase;

import com.arogyam.doctor.application.dto.DoctorResponse;
import com.arogyam.doctor.application.dto.UpdateDoctorRequest;
import com.arogyam.doctor.infrastructure.persistence.DoctorJpaEntity;
import com.arogyam.doctor.infrastructure.persistence.SpringDataDoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateDoctorUseCase {

    private final SpringDataDoctorRepository repository;

    @Transactional
    public DoctorResponse execute(String userId, UpdateDoctorRequest request) {
        DoctorJpaEntity entity = repository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor profile not found for User ID: " + userId));

        if (request.firstName() != null) entity.setFirstName(request.firstName());
        if (request.lastName() != null) entity.setLastName(request.lastName());
        if (request.specialization() != null) entity.setSpecialization(request.specialization());
        if (request.experienceYears() != null) entity.setExperienceYears(request.experienceYears());
        if (request.consultationFee() != null) entity.setConsultationFee(request.consultationFee());
        if (request.phone() != null) entity.setPhone(request.phone());
        if (request.clinicAddress() != null) entity.setClinicAddress(request.clinicAddress());
        if (request.bio() != null) entity.setBio(request.bio());

        DoctorJpaEntity updated = repository.save(entity);
        return DoctorResponse.fromEntity(updated);
    }
}
