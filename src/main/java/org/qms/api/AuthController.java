package org.qms.api;

import java.util.HashSet;
import java.util.Set;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.qms.exception.NotFoundException;
import org.qms.model.*;
import org.qms.pojo.request.auth.*;
import org.qms.pojo.response.MessageResponse;
import org.qms.pojo.response.user.UserDetailsResponse;
import org.qms.repositories.DoctorRepository;
import org.qms.repositories.PatientRepository;
import org.qms.repositories.RoleRepository;
import org.qms.repositories.UserRepository;
import org.qms.security.jwt.JwtUtils;
import org.qms.security.services.UserDetailsImpl;
import org.qms.services.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder encoder;
    private final JwtUtils jwtUtils;
    private final UserService userService;

    @PostMapping(value = "/login", produces = MediaType.TEXT_PLAIN_VALUE)
    @PermitAll
    @Operation(summary = "Authenticate user and return JWT token")
    @ApiResponse(responseCode = "200", description = "OK",
            content = @Content(mediaType = MediaType.TEXT_PLAIN_VALUE, schema = @Schema(implementation = String.class)))
    public ResponseEntity<String> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {

        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        return ResponseEntity
                .ok(jwt);
    }

    @GetMapping("/me")
    @Operation(security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<UserDetailsResponse> getCurrentUserDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        return ResponseEntity.ok(userService.getUserDetails(userDetails.getId()));
    }

    @PostMapping("/register/patient")
    @PermitAll
    public ResponseEntity<MessageResponse> registerPatient(@Valid @RequestBody PatientRegisterRequest request) {
        ResponseEntity<?> validationError = validateRegistration(request);
        if (validationError != null) {
            return new ResponseEntity<>((MessageResponse) validationError.getBody(), validationError.getStatusCode());
        }

        QmsUser user = new QmsUser(
                request.getUsername(),
                request.getEmail(),
                request.getPhone(),
                request.getName(),
                request.getSurname(),
                encoder.encode(request.getPassword())
        );

        Set<Role> roles = new HashSet<>();
        Role patientRole = roleRepository.findByName(ERole.ROLE_PATIENT)
                .orElseThrow(() -> new NotFoundException("Role is not found."));
        roles.add(patientRole);
        user.setRoles(roles);

        QmsUser savedUser = userRepository.save(user);


        Patient patient = new Patient();
        patient.setPesel(request.getPesel());
        patient.setUser(savedUser);
        patientRepository.save(patient);

        return ResponseEntity.ok(new MessageResponse("Patient registered successfully!"));
    }

    @PostMapping("/register/doctor")
    @PermitAll
    public ResponseEntity<MessageResponse> registerDoctor(@Valid @RequestBody DoctorRegisterRequest request) {
        ResponseEntity<?> validationError = validateRegistration(request);
        if (validationError != null) {
            return new ResponseEntity<>((MessageResponse) validationError.getBody(), validationError.getStatusCode());
        }

        QmsUser user = new QmsUser(
                request.getUsername(),
                request.getEmail(),
                request.getPhone(),
                request.getName(),
                request.getSurname(),
                encoder.encode(request.getPassword()));

        Set<Role> roles = new HashSet<>();
        Role doctorRole = roleRepository.findByName(ERole.ROLE_DOCTOR)
                .orElseThrow(() -> new NotFoundException("Role is not found."));
        roles.add(doctorRole);
        user.setRoles(roles);

        QmsUser savedUser = userRepository.save(user);

        Doctor doctor = new Doctor();
        doctor.setJobIdNumber(request.getJobIdNumber());
        doctor.setUser(savedUser);
        doctorRepository.save(doctor);

        return ResponseEntity.ok(new MessageResponse("Doctor registered successfully!"));
    }

    private <T extends UserRegistrationRequest> ResponseEntity<?> validateRegistration(T request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            return conflictResponse("Username is already taken!");
        }
        if (userRepository.existsUserByEmail(request.getEmail())) {
            return conflictResponse("Email is already in use!");
        }
        if (userRepository.existsUserByPhone(request.getPhone())) {
            return conflictResponse("Phone is already in use!");
        }
        return null;
    }

    private ResponseEntity<MessageResponse> conflictResponse(String message) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new MessageResponse("Error: " + message));
    }
}