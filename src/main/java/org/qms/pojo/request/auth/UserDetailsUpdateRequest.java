package org.qms.pojo.request.auth;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserDetailsUpdateRequest {
    @Size(max = 50)
    @Email
    private String email;

    @Digits(integer = 11, fraction = 0)
    private String phone;
}
