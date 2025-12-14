package org.qms.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.qms.pojo.request.auth.RegisterDeviceTokenRequest;
import org.qms.services.DeviceTokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/push")
@RequiredArgsConstructor
public class DeviceTokenController {

    private final DeviceTokenService deviceTokenService;

    @PostMapping("/device-token")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> registerDeviceToken(@Valid @RequestBody RegisterDeviceTokenRequest request,
                                                    Authentication authentication) {
        deviceTokenService.saveDeviceTokenForUser(authentication.getName(), request.getDeviceToken());
        return ResponseEntity.ok().build();
    }
}
