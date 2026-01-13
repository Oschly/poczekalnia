package org.qms.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.qms.exception.ExistsException;
import org.qms.exception.NotFoundException;
import org.qms.exception.ValidationException;
import org.qms.model.QmsUser;
import org.qms.pojo.request.auth.PasswordUpdateRequest;
import org.qms.pojo.request.auth.UserDetailsUpdateRequest;
import org.qms.repositories.DoctorRepository;
import org.qms.repositories.PatientRepository;
import org.qms.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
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

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void updateUserDetails_success_updatesEmailAndPhone() {
        // Given
        String username = "testuser";
        QmsUser user = new QmsUser();
        user.setId(1L);
        user.setUsername(username);
        user.setEmail("old@example.com");
        user.setPhone("123456789");

        UserDetailsUpdateRequest request = new UserDetailsUpdateRequest();
        request.setEmail("new@example.com");
        request.setPhone("987654321");

        when(userRepository.findUserByUsername(username)).thenReturn(Optional.of(user));
        when(userRepository.existsUserByEmail("new@example.com")).thenReturn(false);

        // When
        userService.updateUserDetails(username, request);

        // Then
        assertEquals("new@example.com", user.getEmail());
        assertEquals("987654321", user.getPhone());
        verify(userRepository).save(user);
    }

    @Test
    void updateUserDetails_emailExists_throwsException() {
        // Given
        String username = "testuser";
        QmsUser user = new QmsUser();
        user.setId(1L);
        user.setUsername(username);
        user.setEmail("old@example.com");

        UserDetailsUpdateRequest request = new UserDetailsUpdateRequest();
        request.setEmail("existing@example.com");

        when(userRepository.findUserByUsername(username)).thenReturn(Optional.of(user));
        when(userRepository.existsUserByEmail("existing@example.com")).thenReturn(true);

        // When/Then
        assertThrows(ExistsException.class, () -> userService.updateUserDetails(username, request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUserDetails_userNotFound_throwsException() {
        // Given
        String username = "nonexistent";
        UserDetailsUpdateRequest request = new UserDetailsUpdateRequest();

        when(userRepository.findUserByUsername(username)).thenReturn(Optional.empty());

        // When/Then
        assertThrows(NotFoundException.class, () -> userService.updateUserDetails(username, request));
    }

    @Test
    void updatePassword_success_updatesPassword() {
        // Given
        String username = "testuser";
        QmsUser user = new QmsUser();
        user.setUsername(username);
        user.setPassword("$2a$10$oldHashedPassword");

        PasswordUpdateRequest request = new PasswordUpdateRequest();
        request.setCurrentPassword("oldPassword");
        request.setNewPassword("newPassword123");

        when(userRepository.findUserByUsername(username)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPassword", user.getPassword())).thenReturn(true);
        when(passwordEncoder.matches("newPassword123", user.getPassword())).thenReturn(false);
        when(passwordEncoder.encode("newPassword123")).thenReturn("$2a$10$newHashedPassword");

        // When
        userService.updatePassword(username, request);

        // Then
        verify(passwordEncoder).encode("newPassword123");
        verify(userRepository).save(user);
    }


    @Test
    void updatePassword_incorrectCurrentPassword_throwsException() {
        // Given
        String username = "testuser";
        QmsUser user = new QmsUser();
        user.setPassword("$2a$10$oldHashedPassword");

        PasswordUpdateRequest request = new PasswordUpdateRequest();
        request.setCurrentPassword("wrongPassword");
        request.setNewPassword("newPassword123");

        when(userRepository.findUserByUsername(username)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPassword", user.getPassword())).thenReturn(false);

        // When/Then
        assertThrows(ValidationException.class, () -> userService.updatePassword(username, request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void updatePassword_sameAsCurrentPassword_throwsException() {
        // Given
        String username = "testuser";
        QmsUser user = new QmsUser();
        user.setPassword("$2a$10$hashedPassword");

        PasswordUpdateRequest request = new PasswordUpdateRequest();
        request.setCurrentPassword("currentPassword");
        request.setNewPassword("currentPassword");

        when(userRepository.findUserByUsername(username)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("currentPassword", user.getPassword())).thenReturn(true);

        // When/Then
        assertThrows(ValidationException.class, () -> userService.updatePassword(username, request));
        verify(userRepository, never()).save(any());
    }
}

