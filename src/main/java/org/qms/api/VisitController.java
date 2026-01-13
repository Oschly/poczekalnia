package org.qms.api;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.qms.pojo.request.visit.DayVisitsRequest;
import org.qms.pojo.request.visit.VisitRequest;
import org.qms.pojo.response.MessageResponse;
import org.qms.pojo.response.visit.DayVisitsListResponse;
import org.qms.pojo.response.visit.DoctorVisitsResponse;
import org.qms.pojo.response.visit.PatientVisitsResponse;
import org.qms.pojo.response.visit.VisitResponse;
import org.qms.services.VisitService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/visits")
public class VisitController {

    private final VisitService visitService;

    @PostMapping("/reservation")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<VisitResponse> visitReservation(@Valid @RequestBody VisitRequest visitRequest) {
        return ResponseEntity.ok(visitService.reservation(visitRequest));
    }

    @DeleteMapping("/cancel/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public  ResponseEntity<MessageResponse> cancelVisit(@PathVariable Long id) {
        visitService.cancelVisit(id);
        return ResponseEntity.ok(new MessageResponse("Visit cancelled successfully"));
    }

    @PostMapping("/list")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<DayVisitsListResponse> visitList(@Valid @RequestBody DayVisitsRequest dayVisitsRequest) {
        return ResponseEntity.ok(visitService.getDayVisits(dayVisitsRequest));
    }

    @GetMapping("/list/patient/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<PatientVisitsResponse> listPatientVisits(@PathVariable Long id) {
        return ResponseEntity.ok(visitService.getPatientVisits(id));
    }

    @GetMapping("/list/doctor/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<DoctorVisitsResponse> listDoctorVisits(@PathVariable Long id) {
        return ResponseEntity.ok(visitService.getDoctorVisits(id));
    }
}
