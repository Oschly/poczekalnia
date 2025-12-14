package org.qms.pojo.response.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientResponse {
    private Long id;

    private String pesel;

    private boolean smsNotificationsEnabled;

    private boolean pushNotificationsEnabled;
}
