package org.qms.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.qms.pojo.request.auth.PasswordUpdateRequest;
import org.qms.pojo.request.auth.UserDetailsUpdateRequest;
import org.qms.pojo.response.user.UserResponse;
import org.qms.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getUserById_returnsOkJson() throws Exception {
        UserResponse ur = new UserResponse();
        when(userService.getUserById(1L)).thenReturn(ur);

        mockMvc.perform(get("/api/user/list/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @WithMockUser(username = "testuser")
    void updateUserDetails_success_returnsOk() throws Exception {
        UserDetailsUpdateRequest request = new UserDetailsUpdateRequest();
        request.setEmail("new@example.com");
        request.setPhone("987654321");

        doNothing().when(userService).updateUserDetails(eq("testuser"), any(UserDetailsUpdateRequest.class));

        mockMvc.perform(patch("/api/user/update/account-details")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User details updated successfully"));

        verify(userService).updateUserDetails(eq("testuser"), any(UserDetailsUpdateRequest.class));
    }

    @Test
    @WithMockUser(username = "testuser")
    void updatePassword_success_returnsOk() throws Exception {
        PasswordUpdateRequest request = new PasswordUpdateRequest();
        request.setCurrentPassword("oldPassword");
        request.setNewPassword("newPassword123");

        doNothing().when(userService).updatePassword(eq("testuser"), any(PasswordUpdateRequest.class));

        mockMvc.perform(patch("/api/user/update/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password changed successfully"));

        verify(userService).updatePassword(eq("testuser"), any(PasswordUpdateRequest.class));
    }

    @TestConfiguration
    static class TestConfig {
        @Bean
        UserService userService() {
            return mock(UserService.class);
        }
    }
}
