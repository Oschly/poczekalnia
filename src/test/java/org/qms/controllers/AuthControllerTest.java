package org.qms.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.qms.model.Role;
import org.qms.model.ERole;
import org.qms.pojo.request.auth.PatientRegisterRequest;
import org.qms.repositories.DoctorRepository;
import org.qms.repositories.PatientRepository;
import org.qms.repositories.RoleRepository;
import org.qms.repositories.UserRepository;
import org.qms.security.jwt.JwtUtils;
import org.qms.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.Set;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(org.qms.api.AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private UserRepository userRepository;
    @Autowired private PatientRepository patientRepository;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private PasswordEncoder encoder;
    @Autowired private JwtUtils jwtUtils;
    @Autowired private UserService userService;

    @Test
    void registerPatient_success_returnsOk() throws Exception {
        PatientRegisterRequest req = new PatientRegisterRequest();
        req.setUsername("validuser");
        req.setEmail("valid.user@example.com");
        req.setPhone("501234567");
        req.setName("Jan");
        req.setSurname("Kowalski");
        req.setPassword("P@ssw0rd1");
        req.setPesel("01234567890");
        req.setRoles(Set.of("ROLE_PATIENT"));

        when(userRepository.existsByUsername("validuser")).thenReturn(false);
        when(userRepository.existsUserByEmail("valid.user@example.com")).thenReturn(false);
        when(userRepository.existsUserByPhone("501234567")).thenReturn(false);
        when(roleRepository.findByName(ERole.ROLE_PATIENT)).thenReturn(Optional.of(new Role()));
        when(userRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(patientRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/api/auth/register/patient")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    @Test
    void registerPatient_usernameExists_returnsConflict() throws Exception {
        PatientRegisterRequest req = new PatientRegisterRequest();
        req.setUsername("existinguser");
        req.setEmail("existing.user@example.com");
        req.setPhone("502345678");
        req.setName("Anna");
        req.setSurname("Nowak");
        req.setPassword("Str0ngPass!");
        req.setPesel("12345678901");
        req.setRoles(Set.of("ROLE_PATIENT"));

        when(userRepository.existsByUsername("existinguser")).thenReturn(true);

        mockMvc.perform(post("/api/auth/register/patient")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict());
    }

    @TestConfiguration
    static class TestConfig {
        @Bean AuthenticationManager authenticationManager() { return mock(AuthenticationManager.class); }
        @Bean UserRepository userRepository() { return mock(UserRepository.class); }
        @Bean PatientRepository patientRepository() { return mock(PatientRepository.class); }
        @Bean DoctorRepository doctorRepository() { return mock(DoctorRepository.class); }
        @Bean RoleRepository role_repository() { return mock(RoleRepository.class); }
        @Bean PasswordEncoder passwordEncoder() { return mock(PasswordEncoder.class); }
        @Bean JwtUtils jwtUtils() { return mock(JwtUtils.class); }
        @Bean UserService userService() { return mock(UserService.class); }
    }
}
