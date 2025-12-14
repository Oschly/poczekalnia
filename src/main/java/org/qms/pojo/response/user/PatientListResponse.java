package org.qms.pojo.response.user;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class PatientListResponse {
    private List<PatientResponse> patients = new ArrayList<>();
}
