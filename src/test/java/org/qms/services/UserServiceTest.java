package org.qms.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.qms.exception.NotFoundException;
import org.qms.model.Doctor;
import org.qms.model.Patient;
import org.qms.model.QmsUser;
import org.qms.pojo.response.user.DoctorResponse;
import org.qms.pojo.response.user.PatientResponse;
import org.qms.pojo.response.user.UserDetailsResponse;
import org.qms.repositories.DoctorRepository;
import org.qms.repositories.PatientRepository;
import org.qms.repositories.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PatientRepository patientRepository;
    @Mock
    private DoctorRepository doctorRepository;
    @Mock
    private ModelMapper modelMapper;

    @Test
    void getUserById_notFound_throwsNotFoundException() {
        UserService service = new UserService(userRepository, patientRepository, doctorRepository, modelMapper);
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.getUserById(1L));
    }

    @Test
    void getUserDetails_returnsCombinedResponse() {
        UserService service = new UserService(userRepository, patientRepository, doctorRepository, modelMapper);

        QmsUser user = new QmsUser();
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        Patient patient = new Patient();
        Doctor doctor = new Doctor();

        when(patientRepository.findPatientByUser(user)).thenReturn(Optional.of(patient));
        when(doctorRepository.findDoctorByUser(user)).thenReturn(Optional.of(doctor));

        PatientResponse pResp = new PatientResponse();
        DoctorResponse dResp = new DoctorResponse();
        when(modelMapper.map(patient, PatientResponse.class)).thenReturn(pResp);
        when(modelMapper.map(doctor, DoctorResponse.class)).thenReturn(dResp);

        UserDetailsResponse details = service.getUserDetails(1L);
        assertNotNull(details);
        assertEquals(1L, details.getId().longValue());
        assertSame(pResp, details.getPatient());
        assertSame(dResp, details.getDoctor());
    }
}
