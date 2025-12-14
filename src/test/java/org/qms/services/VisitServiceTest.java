package org.qms.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.qms.model.Doctor;
import org.qms.model.Visit;
import org.qms.pojo.response.visit.VisitResponse;
import org.qms.repositories.DoctorRepository;
import org.qms.repositories.PatientRepository;
import org.qms.repositories.VisitRepository;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VisitServiceTest {

    @Mock
    private ModelMapper modelMapper;
    @Mock
    private VisitRepository visitRepository;
    @Mock
    private NotificationService notificationService;
    @Mock
    private PatientRepository patientRepository;
    @Mock
    private DoctorRepository doctorRepository;

    @Test
    void getPatientVisits_returnsMappedList() {
        VisitService svc = new VisitService(modelMapper, visitRepository, notificationService, patientRepository, doctorRepository);

        Visit visit = new Visit();
        visit.setId(10L);

        Doctor doctor = new Doctor();
        doctor.setId(2L);
        visit.setDoctor(doctor);

        when(visitRepository.findVisitsByPatientId(1L)).thenReturn(Collections.singletonList(visit));

        VisitResponse mapped = new VisitResponse();
        when(modelMapper.map(visit, VisitResponse.class)).thenReturn(mapped);

        var resp = svc.getPatientVisits(1L);
        assertEquals(mapped, resp.visits.getFirst());
        assertEquals(10L, resp.visits.getFirst().getVisitId().longValue());
        assertEquals(2L, resp.visits.getFirst().getDoctorId().longValue());
    }
}
