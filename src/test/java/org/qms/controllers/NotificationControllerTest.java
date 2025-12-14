package org.qms.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.qms.api.NotificationController;
import org.qms.exception.SmsApiException;
import org.qms.pojo.request.SmsRequest;
import org.qms.services.SmsService;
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
@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SmsService smsService;

    @Test
    void sendSms_onApiException_returnsServerError() throws Exception {
        SmsRequest req = new SmsRequest();
        req.setPhoneNumber("123");
        req.setMessage("hi");

        when(smsService.sendSingleSms("123", "hi")).thenThrow(new SmsApiException("err"));

        mockMvc.perform(post("/api/sms/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isInternalServerError());
    }

    @TestConfiguration
    static class TestConfig {
        @Bean
        SmsService smsService() {
            return mock(SmsService.class);
        }
    }
}
