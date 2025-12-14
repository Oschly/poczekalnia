package org.qms.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.qms.model.QmsUser;
import org.qms.repositories.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeviceTokenServiceTest {

    @Mock
    private UserRepository userRepository;

    @Test
    void saveDeviceTokenForUser_savesWhenUserExists() {
        DeviceTokenService svc = new DeviceTokenService(userRepository);

        QmsUser user = new QmsUser();
        user.setUsername("kacper");

        when(userRepository.findUserByUsername("kacper")).thenReturn(Optional.of(user));

        svc.saveDeviceTokenForUser("kacper", "token-abc");

        ArgumentCaptor<QmsUser> captor = ArgumentCaptor.forClass(QmsUser.class);
        verify(userRepository).save(captor.capture());
        QmsUser saved = captor.getValue();
        assertEquals("token-abc", saved.getDeviceToken());
    }

    @Test
    void saveDeviceTokenForUser_doesNothingWhenUserNotFound() {
        DeviceTokenService svc = new DeviceTokenService(userRepository);

        when(userRepository.findUserByUsername("unknown")).thenReturn(Optional.empty());

        svc.saveDeviceTokenForUser("unknown", "token-abc");

        verify(userRepository, never()).save(any());
    }
}
