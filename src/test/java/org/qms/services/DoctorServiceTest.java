package org.qms.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.qms.exception.NoEntriesException;
import org.qms.exception.NotFoundException;
import org.qms.model.Doctor;
import org.qms.model.QmsUser;
import org.qms.pojo.response.user.DoctorListResponse;
import org.qms.pojo.response.user.DoctorResponse;
import org.qms.repositories.DoctorRepository;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoctorServiceTest {

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private DoctorService doctorService;

    @Test
    void getAllDoctors_empty_throwsNoEntriesException() {
        // Given
        when(doctorRepository.findAllByOrderByIdAsc()).thenReturn(Collections.emptyList());

        // When/Then
        assertThrows(NoEntriesException.class, () -> doctorService.getAllDoctors());
    }

    @Test
    void getAllDoctors_success_returnsMappedList() {
        // Given
        Doctor doctor1 = new Doctor();
        doctor1.setId(1L);
        doctor1.setSpecialization("Kardiolog");

        Doctor doctor2 = new Doctor();
        doctor2.setId(2L);
        doctor2.setSpecialization("Dermatolog");

        List<Doctor> doctors = Arrays.asList(doctor1, doctor2);

        DoctorResponse response1 = new DoctorResponse();
        response1.setId(1L);
        response1.setSpecialization("Kardiolog");

        DoctorResponse response2 = new DoctorResponse();
        response2.setId(2L);
        response2.setSpecialization("Dermatolog");

        when(doctorRepository.findAllByOrderByIdAsc()).thenReturn(doctors);
        when(modelMapper.map(doctor1, DoctorResponse.class)).thenReturn(response1);
        when(modelMapper.map(doctor2, DoctorResponse.class)).thenReturn(response2);

        // When
        DoctorListResponse result = doctorService.getAllDoctors();

        // Then
        assertNotNull(result);
        assertEquals(2, result.getDoctors().size());
        assertEquals(1L, result.getDoctors().get(0).getId());
        assertEquals("Kardiolog", result.getDoctors().get(0).getSpecialization());
        assertEquals(2L, result.getDoctors().get(1).getId());
        assertEquals("Dermatolog", result.getDoctors().get(1).getSpecialization());
        verify(doctorRepository).findAllByOrderByIdAsc();
        verify(modelMapper, times(2)).map(any(Doctor.class), eq(DoctorResponse.class));
    }

    @Test
    void getDoctorById_notFound_throwsNotFoundException() {
        // Given
        Long doctorId = 999L;
        when(doctorRepository.findById(doctorId)).thenReturn(Optional.empty());

        // When/Then
        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> doctorService.getDoctorById(doctorId)
        );
        assertTrue(exception.getMessage().contains("Doctor with id 999 not found"));
    }

    @Test
    void getDoctorById_success_returnsMappedDoctor() {
        // Given
        Long doctorId = 1L;
        Doctor doctor = new Doctor();
        doctor.setId(doctorId);
        doctor.setSpecialization("Kardiolog");

        QmsUser user = new QmsUser();
        user.setName("Jan");
        user.setSurname("Kowalski");
        doctor.setUser(user);

        DoctorResponse expectedResponse = new DoctorResponse();
        expectedResponse.setId(doctorId);
        expectedResponse.setSpecialization("Kardiolog");

        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(modelMapper.map(doctor, DoctorResponse.class)).thenReturn(expectedResponse);

        // When
        DoctorResponse result = doctorService.getDoctorById(doctorId);

        // Then
        assertNotNull(result);
        assertEquals(doctorId, result.getId());
        assertEquals("Kardiolog", result.getSpecialization());
        verify(doctorRepository).findById(doctorId);
        verify(modelMapper).map(doctor, DoctorResponse.class);
    }
}

