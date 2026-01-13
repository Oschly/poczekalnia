package org.qms.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.qms.exception.NoEntriesException;
import org.qms.exception.NotFoundException;
import org.qms.model.Patient;
import org.qms.model.QmsUser;
import org.qms.pojo.response.user.PatientListResponse;
import org.qms.pojo.response.user.PatientResponse;
import org.qms.repositories.PatientRepository;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private PatientService patientService;

    @Test
    void getAllPatients_empty_throwsNoEntriesException() {
        // Given
        when(patientRepository.findAllByOrderByIdAsc()).thenReturn(Collections.emptyList());

        // When/Then
        assertThrows(NoEntriesException.class, () -> patientService.getAllPatients());
    }

    @Test
    void getAllPatients_success_returnsMappedList() {
        // Given
        Patient patient1 = new Patient();
        patient1.setId(1L);
        Patient patient2 = new Patient();
        patient2.setId(2L);
        List<Patient> patients = Arrays.asList(patient1, patient2);

        PatientResponse response1 = new PatientResponse();
        response1.setId(1L);
        PatientResponse response2 = new PatientResponse();
        response2.setId(2L);

        when(patientRepository.findAllByOrderByIdAsc()).thenReturn(patients);
        when(modelMapper.map(patient1, PatientResponse.class)).thenReturn(response1);
        when(modelMapper.map(patient2, PatientResponse.class)).thenReturn(response2);

        // When
        PatientListResponse result = patientService.getAllPatients();

        // Then
        assertNotNull(result);
        assertEquals(2, result.getPatients().size());
        assertEquals(1L, result.getPatients().get(0).getId());
        assertEquals(2L, result.getPatients().get(1).getId());
        verify(patientRepository).findAllByOrderByIdAsc();
        verify(modelMapper, times(2)).map(any(Patient.class), eq(PatientResponse.class));
    }

    @Test
    void getPatientById_notFound_throwsNotFoundException() {
        // Given
        Long patientId = 999L;
        when(patientRepository.findById(patientId)).thenReturn(Optional.empty());

        // When/Then
        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> patientService.getPatientById(patientId)
        );
        assertTrue(exception.getMessage().contains("Patient with id 999 not found"));
    }

    @Test
    void getPatientById_success_returnsMappedPatient() {
        // Given
        Long patientId = 1L;
        Patient patient = new Patient();
        patient.setId(patientId);
        QmsUser user = new QmsUser();
        user.setName("Jan");
        user.setSurname("Kowalski");
        patient.setUser(user);

        PatientResponse expectedResponse = new PatientResponse();
        expectedResponse.setId(patientId);

        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));
        when(modelMapper.map(patient, PatientResponse.class)).thenReturn(expectedResponse);

        // When
        PatientResponse result = patientService.getPatientById(patientId);

        // Then
        assertNotNull(result);
        assertEquals(patientId, result.getId());
        verify(patientRepository).findById(patientId);
        verify(modelMapper).map(patient, PatientResponse.class);
    }
}

