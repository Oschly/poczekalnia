package org.qms.pojo.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PushRequest {
    @NotBlank(message = "Device token cannot be blank")
    String deviceToken;

    @NotBlank(message = "Title cannot be blank")
    String title;

    @NotBlank(message = "Body cannot be blank")
    String body;
}
