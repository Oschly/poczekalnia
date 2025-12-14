package org.qms.pojo.request.visit;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VisitRequest {
    @NotNull(message = "Patient id cannot be null")
    private Long patientId;

    @NotNull@NotNull(message = "Doctor id cannot be null")
    private Long doctorId;

    @NotNull(message = "Date End cannot be empty")
    @FutureOrPresent(message = "Date of visit cannot be in the past")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Europe/Warsaw")
    private LocalDateTime dateStart;

    @NotNull(message = "Date End cannot be empty")
    @Future(message = "Date of visit cannot be in the past")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Europe/Warsaw")
    private LocalDateTime dateEnd;
}
