package com.arogyam.doctor.application.usecase;

import com.arogyam.doctor.application.dto.CreateDoctorRequest;
import com.arogyam.doctor.application.dto.DoctorResponse;
import com.arogyam.doctor.domain.model.Specialization;
import com.arogyam.doctor.infrastructure.persistence.DoctorJpaEntity;
import com.arogyam.doctor.infrastructure.persistence.SpringDataDoctorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateDoctorUseCaseTest {

    @Mock
    private SpringDataDoctorRepository repository;

    @InjectMocks
    private CreateDoctorUseCase createDoctorUseCase;

    private CreateDoctorRequest request;

    @BeforeEach
    void setUp() {
        request = new CreateDoctorRequest(
                "usr_doc_test_100",
                "Subhash",
                "Mukherjee",
                "doctor.subhash@arogyam.com",
                "WBMC-654321",
                Specialization.CARDIOLOGY,
                15,
                1000.0,
                "+919876543210",
                "Kolkata Heart Institute",
                "Leading Senior Cardiologist"
        );
    }

    @Test
    void testCreateDoctorSuccess() {
        when(repository.findByUserId(anyString())).thenReturn(Optional.empty());
        when(repository.save(any(DoctorJpaEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DoctorResponse response = createDoctorUseCase.execute(request);

        assertNotNull(response);
        assertEquals("usr_doc_test_100", response.userId());
        assertEquals("Subhash", response.firstName());
        assertEquals(Specialization.CARDIOLOGY, response.specialization());
        assertTrue(response.id().startsWith("doc_"));
        verify(repository, times(1)).save(any(DoctorJpaEntity.class));
    }
}
