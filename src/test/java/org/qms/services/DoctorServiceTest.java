package org.qms.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.qms.exception.NoEntriesException;
import org.qms.exception.NotFoundException;
import org.qms.model.Doctor;
import org.qms.pojo.response.user.DoctorListResponse;
import org.qms.pojo.response.user.DoctorResponse;
import org.qms.repositories.DoctorRepository;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoctorServiceTest {

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private ModelMapper modelMapper;

    @Test
    void getAllDoctors_empty_throwsNoEntriesException() {
        DoctorService service = new DoctorService(doctorRepository, modelMapper);
        when(doctorRepository.findAllByOrderByIdAsc()).thenReturn(Collections.emptyList());
        assertThrows(NoEntriesException.class, service::getAllDoctors);
    }

    @Test
    void getAllDoctors_returnsMappedList() {
        DoctorService service = new DoctorService(doctorRepository, modelMapper);
        Doctor doctor = new Doctor();
        List<Doctor> list = Arrays.asList(doctor);
        when(doctorRepository.findAllByOrderByIdAsc()).thenReturn(list);

        DoctorResponse mapped = new DoctorResponse();
        when(modelMapper.map(doctor, DoctorResponse.class)).thenReturn(mapped);

        DoctorListResponse resp = service.getAllDoctors();
        assertNotNull(resp);
        assertEquals(1, resp.getDoctors().size());
        assertSame(mapped, resp.getDoctors().getFirst());
    }

    @Test
    void getDoctorById_notFound_throwsNotFoundException() {
        DoctorService service = new DoctorService(doctorRepository, modelMapper);
        when(doctorRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.getDoctorById(1L));
    }

    @Test
    void getDoctorById_returnsMappedResponse() {
        DoctorService service = new DoctorService(doctorRepository, modelMapper);
        Doctor doctor = new Doctor();
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));

        DoctorResponse mapped = new DoctorResponse();
        when(modelMapper.map(doctor, DoctorResponse.class)).thenReturn(mapped);

        DoctorResponse resp = service.getDoctorById(1L);
        assertSame(mapped, resp);
    }
}
