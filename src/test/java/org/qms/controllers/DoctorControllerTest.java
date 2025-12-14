package org.qms.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.qms.pojo.response.user.DoctorListResponse;
import org.qms.pojo.response.user.DoctorResponse;
import org.qms.services.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(org.qms.api.DoctorController.class)
class DoctorControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DoctorService doctorService;

    @Test
    void listAllDoctors_returnsOkJson() throws Exception {
        DoctorListResponse list = new DoctorListResponse();
        list.getDoctors().add(new DoctorResponse());
        when(doctorService.getAllDoctors()).thenReturn(list);

        mockMvc.perform(post("/api/doctors/list").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.doctors", hasSize(1)));
    }

    @Test
    void getDoctorById_returnsOk() throws Exception {
        DoctorResponse resp = new DoctorResponse();
        when(doctorService.getDoctorById(1L)).thenReturn(resp);

        mockMvc.perform(get("/api/doctors/1"))
                .andExpect(status().isOk());
    }

    @TestConfiguration
    static class TestConfig {
        @Bean
        DoctorService doctorService() {
            return mock(DoctorService.class);
        }
    }
}
