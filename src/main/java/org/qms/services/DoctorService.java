package org.qms.services;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.qms.exception.NoEntriesException;
import org.qms.exception.NotFoundException;
import org.qms.model.Doctor;
import org.qms.pojo.response.user.*;
import org.qms.repositories.DoctorRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final ModelMapper modelMapper;

    // Get a list of all doctors
    public DoctorListResponse getAllDoctors() {
        List<Doctor> doctors = doctorRepository.findAllByOrderByIdAsc();
        if (doctors.isEmpty()){
            throw new NoEntriesException("Doctor table is empty");
        }
        DoctorListResponse doctorListResponse = new DoctorListResponse();
        for (Doctor doctor : doctors) {
            DoctorResponse doctorResponse = modelMapper.map(doctor, DoctorResponse.class);
            doctorListResponse.getDoctors().add(doctorResponse);
        }
        return doctorListResponse;
    }

    // Get a specified doctor by ID
    public DoctorResponse getDoctorById(Long id) throws NotFoundException {
        Optional<Doctor> doctorOptional = doctorRepository.findById(id);
        if (doctorOptional.isEmpty()) {
            throw new NotFoundException("Doctor with id " + id + " not found");
        }
        Doctor doctor = doctorOptional.get();
        return modelMapper.map(doctor, DoctorResponse.class);
    }
}
