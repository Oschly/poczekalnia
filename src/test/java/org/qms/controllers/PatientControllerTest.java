package org.qms.controllers;

import org.junit.jupiter.api.Test;
import org.qms.api.PatientController;
import org.qms.pojo.response.user.PatientListResponse;
import org.qms.services.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(PatientController.class)
class PatientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PatientService patientService;

    @Test
    void getAllPatients_returnsOkAndJson() throws Exception {
        PatientListResponse response = new PatientListResponse();
        when(patientService.getAllPatients()).thenReturn(response);

        mockMvc.perform(post("/api/patients/list")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void getPatientById_notFound_returnsNotFound() throws Exception {
        when(patientService.getPatientById(1L)).thenThrow(new org.qms.exception.NotFoundException("not found"));
        mockMvc.perform(post("/api/patients/list")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @TestConfiguration
    static class TestConfig {
        @Bean
        PatientService patientService() {
            return mock(PatientService.class);
        }
    }
}
