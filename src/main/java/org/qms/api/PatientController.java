package org.qms.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.qms.services.PatientService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/patients")
public class PatientController {
    private final PatientService patientService;

    @PostMapping("/list")
    public ResponseEntity<?> listAllPatients() {
        return ResponseEntity.ok(patientService.getAllPatients());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPatientById(@PathVariable Long id) {
        return ResponseEntity.ok(patientService.getPatientById(id));
    }

    @PutMapping("/{patientId}/sms-notifications")
    @PreAuthorize("@patientSecurityService.isPatientOwner(#patientId, authentication.principal.id)")
    @Operation(security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> updateSmsNotificationPreferences(
            @PathVariable Long patientId,
            @Valid @RequestBody SmsNotificationPreferenceRequest request) {

        patientService.updateNotificationPreference(patientId, request.smsNotificationsEnabled());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{patientId}/push-notifications")
    @PreAuthorize("@patientSecurityService.isPatientOwner(#patientId, authentication.principal.id)")
    @Operation(security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> updatePushNotificationPreferences(
            @PathVariable Long patientId,
            @Valid @RequestBody PushNotificationPreferenceRequest request) {

        patientService.updateNotificationPreference(patientId, request.pushNotificationsEnabled());
        return ResponseEntity.ok().build();
    }

    public record SmsNotificationPreferenceRequest(
            @Schema(description = "Does the patient want to receive SMS notifications", example = "true")
            boolean smsNotificationsEnabled
    ) {}

    public record PushNotificationPreferenceRequest(
            @Schema(description = "Does the patient want to receive Push notifications", example = "true")
            boolean pushNotificationsEnabled
    ) {}
}
