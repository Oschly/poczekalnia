package org.qms.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.qms.pojo.request.visit.DayVisitsRequest;
import org.qms.pojo.request.visit.VisitRequest;
import org.qms.services.VisitService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/visits")
public class VisitController {

    private final VisitService visitService;

    @PostMapping("/reservation")
    public ResponseEntity<?> visitReservation(@Valid @RequestBody VisitRequest visitRequest) {
        return ResponseEntity.ok(visitService.reservation(visitRequest));
    }

    @PostMapping("/list")
    public ResponseEntity<?> visitList(@Valid @RequestBody DayVisitsRequest dayVisitsRequest) {
        return ResponseEntity.ok(visitService.getDayVisits(dayVisitsRequest));
    }

    @GetMapping("/list/patient/{id}")
    public ResponseEntity<?> listPatientVisits(@PathVariable Long id) {
        return ResponseEntity.ok(visitService.getPatientVisits(id));
    }

    @GetMapping("/list/doctor/{id}")
    public ResponseEntity<?> listDoctorVisits(@PathVariable Long id) {
        return ResponseEntity.ok(visitService.getDoctorVisits(id));
    }
}
