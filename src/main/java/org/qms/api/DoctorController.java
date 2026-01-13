package org.qms.api;

import lombok.RequiredArgsConstructor;
import org.qms.pojo.response.user.DoctorListResponse;
import org.qms.pojo.response.user.DoctorResponse;
import org.qms.services.DoctorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/doctors")
public class DoctorController {
    private final DoctorService doctorService;

    @PostMapping("/list")
    public ResponseEntity<DoctorListResponse> listAllDoctors() {
        return ResponseEntity.ok(doctorService.getAllDoctors());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DoctorResponse> getDoctorById(@PathVariable Long id) {
        return ResponseEntity.ok(doctorService.getDoctorById(id));
    }
}
