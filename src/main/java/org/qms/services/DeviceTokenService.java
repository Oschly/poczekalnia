package org.qms.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.qms.repositories.UserRepository;
import org.springframework.stereotype.Service;


@RequiredArgsConstructor
@Service
public class DeviceTokenService {

    private final UserRepository userRepository;

    @Transactional
    public void saveDeviceTokenForUser(String username, String deviceToken) {
        userRepository.findUserByUsername(username).ifPresent(user -> {
            user.setDeviceToken(deviceToken);
            userRepository.save(user);
        });
    }
}