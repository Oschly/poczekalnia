package org.qms.pojo.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ErrorStatus {
    @Builder.Default
    private String ok = "false";
    private String code;
    private String message;
    private List<String> errors;
}
