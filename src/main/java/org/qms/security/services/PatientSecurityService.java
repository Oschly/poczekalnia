package org.qms.security.services;

import lombok.RequiredArgsConstructor;
import org.qms.exception.NotFoundException;
import org.qms.model.Patient;
import org.qms.repositories.PatientRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PatientSecurityService {
    private final PatientRepository patientRepository;

    public boolean isPatientOwner(Long patientId, Long userId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new NotFoundException("Patient not found"));
        return patient.getUser().getId().equals(userId);
    }
}