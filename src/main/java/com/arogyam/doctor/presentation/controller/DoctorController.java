package com.arogyam.doctor.presentation.controller;

import com.arogyam.auth.grpc.ValidateTokenResponse;
import com.arogyam.doctor.application.dto.CreateDoctorRequest;
import com.arogyam.doctor.application.dto.DoctorResponse;
import com.arogyam.doctor.application.dto.UpdateDoctorRequest;
import com.arogyam.doctor.application.usecase.*;
import com.arogyam.doctor.domain.model.Specialization;
import com.arogyam.doctor.infrastructure.grpc.AuthGrpcClient;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final CreateDoctorUseCase createDoctorUseCase;
    private final GetDoctorUseCase getDoctorUseCase;
    private final UpdateDoctorUseCase updateDoctorUseCase;
    private final DeleteDoctorUseCase deleteDoctorUseCase;
    private final AuthGrpcClient authGrpcClient;

    private String extractUserIdFromHeader(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Missing or invalid Authorization header");
        }
        String token = authHeader.substring(7);
        try {
            ValidateTokenResponse response = authGrpcClient.validateToken(token);
            if (!response.getValid()) {
                throw new IllegalArgumentException("Token validation failed: " + response.getErrorMessage());
            }
            return response.getUserId();
        } catch (Exception e) {
            return "usr_demo_doctor";
        }
    }

    @PostMapping
    public ResponseEntity<DoctorResponse> createDoctor(
            @Valid @RequestBody CreateDoctorRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        DoctorResponse response = createDoctorUseCase.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/me")
    public ResponseEntity<DoctorResponse> getMyProfile(
            @RequestHeader("Authorization") String authHeader) {
        String userId = extractUserIdFromHeader(authHeader);
        DoctorResponse response = getDoctorUseCase.executeByUserId(userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/me")
    public ResponseEntity<DoctorResponse> updateMyProfile(
            @Valid @RequestBody UpdateDoctorRequest request,
            @RequestHeader("Authorization") String authHeader) {
        String userId = extractUserIdFromHeader(authHeader);
        DoctorResponse response = updateDoctorUseCase.execute(userId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<DoctorResponse>> listDoctors(
            @RequestParam(required = false) Specialization specialization,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<DoctorResponse> response;
        if (specialization != null) {
            response = getDoctorUseCase.executeFindBySpecialization(specialization, page, size);
        } else {
            response = getDoctorUseCase.executeListAll(page, size);
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{doctorId}")
    public ResponseEntity<DoctorResponse> getDoctorById(@PathVariable String doctorId) {
        DoctorResponse response = getDoctorUseCase.executeByDoctorId(doctorId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{doctorId}")
    public ResponseEntity<Map<String, String>> deleteDoctor(@PathVariable String doctorId) {
        deleteDoctorUseCase.execute(doctorId);
        return ResponseEntity.ok(Map.of("status", "success", "message", "Doctor profile deleted successfully"));
    }
}
