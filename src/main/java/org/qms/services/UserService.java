package org.qms.services;

import lombok.RequiredArgsConstructor;
import org.qms.exception.NotFoundException;
import org.qms.model.Doctor;
import org.qms.model.Patient;
import org.qms.model.QmsUser;
import org.qms.pojo.response.user.DoctorResponse;
import org.qms.pojo.response.user.PatientResponse;
import org.qms.pojo.response.user.UserDetailsResponse;
import org.qms.pojo.response.user.UserResponse;
import org.qms.repositories.DoctorRepository;
import org.qms.repositories.PatientRepository;
import org.qms.repositories.UserRepository;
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
}
