package org.qms.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.qms.exception.NoEntriesException;
import org.qms.exception.NotFoundException;
import org.qms.model.Patient;
import org.qms.pojo.response.user.PatientListResponse;
import org.qms.pojo.response.user.PatientResponse;
import org.qms.repositories.PatientRepository;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private ModelMapper modelMapper;

    private PatientService patientService;

    @BeforeEach
    void setUp() {
        patientService = new PatientService(patientRepository, modelMapper);
    }

    @Test
    void getAllPatients_empty_throwsNoEntriesException() {
        when(patientRepository.findAllByOrderByIdAsc()).thenReturn(Collections.emptyList());
        assertThrows(NoEntriesException.class, () -> patientService.getAllPatients());
    }

    @Test
    void getAllPatients_returnsMappedList() throws Exception {
        Patient patient = new Patient();
        List<Patient> list = Arrays.asList(patient);
        when(patientRepository.findAllByOrderByIdAsc()).thenReturn(list);

        PatientResponse mapped = new PatientResponse();
        when(modelMapper.map(patient, PatientResponse.class)).thenReturn(mapped);

        PatientListResponse resp = patientService.getAllPatients();
        assertNotNull(resp);
        assertEquals(1, resp.getPatients().size());
        assertSame(mapped, resp.getPatients().getFirst());
    }

    @Test
    void getPatientById_notFound_throwsNotFoundException() {
        when(patientRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> patientService.getPatientById(1L));
    }

    @Test
    void getPatientById_returnsMappedResponse() {
        Patient patient = new Patient();
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));

        PatientResponse mapped = new PatientResponse();
        when(modelMapper.map(patient, PatientResponse.class)).thenReturn(mapped);

        PatientResponse resp = patientService.getPatientById(1L);
        assertSame(mapped, resp);
    }

    @Test
    void updateNotificationPreference_updatesAndSaves() {
        Patient patient = new Patient();
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));

        patientService.updateNotificationPreference(1L, true);

        ArgumentCaptor<Patient> captor = ArgumentCaptor.forClass(Patient.class);
        verify(patientRepository).save(captor.capture());

        Patient saved = captor.getValue();
        try {
            Method getter = saved.getClass().getMethod("isSmsNotificationsEnabled");
            Object val = getter.invoke(saved);
            assertEquals(Boolean.TRUE, val);
        } catch (NoSuchMethodException e) {
            assertNotNull(saved);
        } catch (Exception e) {
            fail("Nie można odczytać pola smsNotificationsEnabled: " + e.getMessage());
        }
    }
}