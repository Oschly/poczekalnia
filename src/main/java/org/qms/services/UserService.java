package org.qms.services;

import lombok.RequiredArgsConstructor;
import org.qms.exception.ExistsException;
import org.qms.exception.NotFoundException;
import org.qms.exception.ValidationException;
import org.qms.model.Doctor;
import org.qms.model.Patient;
import org.qms.model.QmsUser;
import org.qms.pojo.request.auth.PasswordUpdateRequest;
import org.qms.pojo.request.auth.UserDetailsUpdateRequest;
import org.qms.pojo.response.user.DoctorResponse;
import org.qms.pojo.response.user.PatientResponse;
import org.qms.pojo.response.user.UserDetailsResponse;
import org.qms.pojo.response.user.UserResponse;
import org.qms.repositories.DoctorRepository;
import org.qms.repositories.PatientRepository;
import org.qms.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.modelmapper.ModelMapper;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    // Get user by id
    public UserResponse getUserById(Long id) throws NotFoundException {
        Optional<QmsUser> userOptional = userRepository.findById(id);
        if (userOptional.isEmpty()) {
            throw new NotFoundException("User with id " + id + " not found");
        }
        QmsUser qmsUser = userOptional.get();
        return modelMapper.map(qmsUser, UserResponse.class);
    }

    // Get user by username
    public Optional<QmsUser> getUserByUsername(String username){
        return userRepository.findUserByUsername(username);
    }

    // Get user details
    public UserDetailsResponse getUserDetails(Long id) throws NotFoundException {
        Optional<QmsUser> userOptional = userRepository.findById(id);
        if (userOptional.isEmpty()) {
            throw new NotFoundException("User with id " + id + " not found");
        }
        QmsUser user = userOptional.get();

        Patient patient = patientRepository.findPatientByUser(user).orElse(null);
        Doctor doctor = doctorRepository.findDoctorByUser(user).orElse(null);
        PatientResponse patientResponse = null;
        DoctorResponse doctorResponse = null;

        if (patient != null) {
             patientResponse =  modelMapper.map(patient, PatientResponse.class);
        }

        if (doctor != null) {
            doctorResponse = modelMapper.map(doctor, DoctorResponse.class);
        }

        return new UserDetailsResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPhone(),
                user.getRoles().stream()
                        .map(role -> role.getName().name())
                        .collect(Collectors.toSet()),
                user.getName(),
                user.getSurname(),
                patientResponse,
                doctorResponse
        );
    }

    public void updateUserDetails(String username, UserDetailsUpdateRequest request) {
        QmsUser user = userRepository.findUserByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));

        boolean updated = false;

        // Update email if provided
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            if (!request.getEmail().equals(user.getEmail())) {
                if (userRepository.existsUserByEmail(request.getEmail())) {
                    throw new ExistsException("Email already in use");
                }
                user.setEmail(request.getEmail());
                updated = true;
            }
        }

        // Update phone if provided
        if (request.getPhone() != null && !request.getPhone().isBlank()) {
            if (!request.getPhone().equals(user.getPhone())) {
                user.setPhone(request.getPhone());
                updated = true;
            }
        }

        if (updated) {
            userRepository.save(user);
        }
    }

    public void updatePassword(String username, PasswordUpdateRequest request) {

        QmsUser user = userRepository.findUserByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));

        // Verify current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new ValidationException("Current password is incorrect");
        }

        // Check that new password is different from current
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new ValidationException("New password must be different from current password");
        }

        // Update password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }


}
