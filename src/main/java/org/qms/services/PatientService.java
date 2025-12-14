package org.qms.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.qms.exception.NoEntriesException;
import org.qms.exception.NotFoundException;
import org.qms.model.Patient;
import org.qms.pojo.response.user.PatientListResponse;
import org.qms.pojo.response.user.PatientResponse;
import org.qms.repositories.PatientRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class PatientService {
    private final PatientRepository patientRepository;

    private final ModelMapper modelMapper;

    // Get a list of all patients
    public PatientListResponse getAllPatients() throws NoEntriesException {
        List<Patient> patients = patientRepository.findAllByOrderByIdAsc();
        if (patients.isEmpty()){
            throw new NoEntriesException("Patient table is empty");
        }
        PatientListResponse patientListResponse = new PatientListResponse();
        for (Patient patient : patients) {
            PatientResponse patientResponse = modelMapper.map(patient, PatientResponse.class);
            patientListResponse.getPatients().add(patientResponse);
        }
        return patientListResponse;
    }

    // Get a specified patient by ID
    public PatientResponse getPatientById(Long id) throws NotFoundException {
        Optional<Patient> patientOptional = patientRepository.findById(id);
        if (patientOptional.isEmpty()) {
            throw new NotFoundException("Patient with id " + id + " not found");
        }
        Patient patient = patientOptional.get();
        return modelMapper.map(patient, PatientResponse.class);
    }

    // Update notification status for a specified patient
    @Transactional
    public void updateNotificationPreference(Long patientId, boolean notificationsEnabled) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new NotFoundException("Patient with id " + patientId + " not found"));

        patient.setSmsNotificationsEnabled(notificationsEnabled);
        patientRepository.save(patient);
    }
}
