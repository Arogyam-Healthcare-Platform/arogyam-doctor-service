package com.arogyam.doctor.infrastructure.persistence;

import com.arogyam.doctor.domain.model.Specialization;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SpringDataDoctorRepository extends JpaRepository<DoctorJpaEntity, String> {
    Optional<DoctorJpaEntity> findByUserId(String userId);
    Page<DoctorJpaEntity> findBySpecialization(Specialization specialization, Pageable pageable);
}
