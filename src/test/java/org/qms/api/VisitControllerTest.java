package org.qms.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.qms.pojo.request.visit.VisitRequest;
import org.qms.pojo.response.visit.VisitResponse;
import org.qms.services.VisitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(VisitController.class)
class VisitControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private VisitService visitService;

    @Test
    void reservation_returnsOk() throws Exception {
        VisitRequest req = new VisitRequest();
        req.setPatientId(1L);
        req.setDoctorId(2L);
        req.setDateStart(LocalDateTime.now().plusDays(1));
        req.setDateEnd(LocalDateTime.now().plusDays(1).plusHours(1));

        VisitResponse resp = new VisitResponse();
        when(visitService.reservation(req)).thenReturn(resp);

        mockMvc.perform(post("/api/visits/reservation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    @Test
    void cancelVisit_success_returnsOk() throws Exception {
        // Given
        Long visitId = 1L;
        doNothing().when(visitService).cancelVisit(visitId);

        // When/Then
        mockMvc.perform(delete("/api/visits/cancel/{id}", visitId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Visit cancelled successfully"));

        verify(visitService).cancelVisit(visitId);
    }

    @TestConfiguration
    static class TestConfig {
        @Bean
        VisitService visitService() {
            return mock(VisitService.class);
        }
    }
}
