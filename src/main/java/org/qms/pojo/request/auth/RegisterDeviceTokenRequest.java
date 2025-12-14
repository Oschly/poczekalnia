package org.qms.pojo.request.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterDeviceTokenRequest {
    @NotBlank(message = "Device token cannot be blank")
    private String deviceToken;
}
