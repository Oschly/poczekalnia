package org.qms.pojo.response.user;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Set;

@AllArgsConstructor
@Data
public class UserDetailsResponse {
    private Long id;
    private String username;
    private String email;
    private String phone;
    private Set<String> roles;
    private String name;
    private String surname;
    private PatientResponse patient;
    private DoctorResponse doctor;
}
