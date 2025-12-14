package org.qms.pojo.request.auth;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.Set;

@Data
public class DoctorRegisterRequest implements UserRegistrationRequest {
    @NotBlank(message = "Username cannot be blank")
    @Size(min = 3, max = 20)
    private String username;

    @NotBlank(message = "Email cannot be blank")
    @Size(max = 50)
    @Email
    private String email;

    @NotBlank(message = "Phone number cannot be blank")
    @Digits(integer = 11, fraction = 0)
    private String phone;

    @NotEmpty(message = "Roles cannot be blank")
    private Set<String> roles;

    @NotBlank(message = "Password cannot be blank")
    @Size(min = 6, max = 40)
    private String password;

    @NotBlank(message = "Specialization cannot be blank")
    String specialization;

    @NotBlank
    String name;

    @NotBlank
    String surname;

    @NotBlank
    String jobIdNumber;
}
