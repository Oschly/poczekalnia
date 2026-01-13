package org.qms.api;

import lombok.RequiredArgsConstructor;
import org.qms.pojo.response.user.PatientListResponse;
import org.qms.pojo.response.user.PatientResponse;
import org.qms.services.PatientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/patients")
public class PatientController {
    private final PatientService patientService;

    @PostMapping("/list")
    public ResponseEntity<PatientListResponse> listAllPatients() {
        return ResponseEntity.ok(patientService.getAllPatients());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PatientResponse> getPatientById(@PathVariable Long id) {
        return ResponseEntity.ok(patientService.getPatientById(id));
    }
}
