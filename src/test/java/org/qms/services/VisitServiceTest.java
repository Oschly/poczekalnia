package org.qms.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.qms.exception.NotFoundException;
import org.qms.model.Doctor;
import org.qms.model.Visit;
import org.qms.pojo.response.visit.VisitResponse;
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

    @InjectMocks
    private VisitService visitService;

    @Test
    void getPatientVisits_returnsMappedList() {
        // Given
        Visit visit = new Visit();
        visit.setId(10L);

        Doctor doctor = new Doctor();
        doctor.setId(2L);
        visit.setDoctor(doctor);

        when(visitRepository.findVisitsByPatientId(1L)).thenReturn(Collections.singletonList(visit));

        VisitResponse mapped = new VisitResponse();
        when(modelMapper.map(visit, VisitResponse.class)).thenReturn(mapped);

        // When
        var resp = visitService.getPatientVisits(1L);

        // Then
        assertEquals(mapped, resp.visits.getFirst());
        assertEquals(10L, resp.visits.getFirst().getVisitId().longValue());
        assertEquals(2L, resp.visits.getFirst().getDoctorId().longValue());
    }

    @Test
    void cancelVisit_success_deletesVisit() {
        // Given
        Long visitId = 1L;
        when(visitRepository.existsById(visitId)).thenReturn(true);

        // When
        visitService.cancelVisit(visitId);

        // Then
        verify(visitRepository).existsById(visitId);
        verify(visitRepository).deleteById(visitId);
    }

    @Test
    void cancelVisit_notFound_throwsNotFoundException() {
        // Given
        Long visitId = 999L;
        when(visitRepository.existsById(visitId)).thenReturn(false);

        // When/Then
        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> visitService.cancelVisit(visitId)
        );
        assertTrue(exception.getMessage().contains("Visit with id 999 not found"));
        verify(visitRepository).existsById(visitId);
        verify(visitRepository, never()).deleteById(any());
    }
}
