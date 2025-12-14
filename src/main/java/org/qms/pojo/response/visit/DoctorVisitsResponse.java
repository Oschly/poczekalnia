package org.qms.pojo.response.visit;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class DoctorVisitsResponse {
    public List<VisitResponse> visits = new ArrayList<>();
}
