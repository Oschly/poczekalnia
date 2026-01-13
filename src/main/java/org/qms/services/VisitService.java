package org.qms.services;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.qms.exception.ConversionErrorException;
import org.qms.exception.NoEntriesException;
import org.qms.exception.NotFoundException;
import org.qms.exception.ExistsException;
import org.qms.model.Visit;
import org.qms.pojo.request.visit.DayVisitsRequest;
import org.qms.pojo.request.visit.VisitRequest;
import org.qms.pojo.response.visit.DayVisitsListResponse;
import org.qms.pojo.response.visit.DoctorVisitsResponse;
import org.qms.pojo.response.visit.PatientVisitsResponse;
import org.qms.pojo.response.visit.VisitResponse;
import org.qms.repositories.DoctorRepository;
import org.qms.repositories.PatientRepository;
import org.qms.repositories.VisitRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class VisitService {

    private final ModelMapper modelMapper;
    private final VisitRepository visitRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    // Reservation of a visit
    public VisitResponse reservation(VisitRequest visitRequest){
        if (!patientRepository.existsPatientById(visitRequest.getPatientId())){
            throw new NotFoundException("Patient with id " + visitRequest.getPatientId() + " not found");
        }
        if (!doctorRepository.existsDoctorById(visitRequest.getDoctorId())){
            throw new NotFoundException("Doctor with id " + visitRequest.getDoctorId() + " not found");
        }
        if (visitRepository.existsVisitByDateStartAndDoctorId(visitRequest.getDateStart(), visitRequest.getDoctorId())){
            throw new ExistsException("Doctor already has a visit at this time: " + visitRequest.getDateStart());
        }
        if (visitRepository.existsVisitByDateStartAndPatientId(visitRequest.getDateStart(), visitRequest.getPatientId())){
            throw new ExistsException("Patient already has a visit at this time: " + visitRequest.getPatientId());
        }

        Visit visit = new Visit();
        try {
            visit.setPatient(patientRepository.getPatientById(visitRequest.getPatientId()));
            visit.setDoctor(doctorRepository.getDoctorById(visitRequest.getDoctorId()));
            visit.setDateStart(visitRequest.getDateStart());
            visit.setDateEnd(visitRequest.getDateEnd());
        } catch (Exception e) {
            throw new ConversionErrorException("Failed to convert visitRequest to Visit");
        }

        Visit savedVisit = visitRepository.save(visit);

        VisitResponse visitResponse = new VisitResponse();
        visitResponse.setVisitId(savedVisit.getId());
        visitResponse.setDoctorId(savedVisit.getDoctor().getId());
        visitResponse.setDateStart(savedVisit.getDateStart());
        visitResponse.setDateEnd(savedVisit.getDateEnd());

        return visitResponse;
    }

    // Cancel a visit
    public void cancelVisit(Long id) {
        if (!visitRepository.existsById(id)){
            throw new NotFoundException("Visit with id " + id + " not found");
        }
        visitRepository.deleteById(id);
    }

    // Get all visits for a specified day
    public DayVisitsListResponse getDayVisits(DayVisitsRequest visitsRequest) {
        List<Visit> visits = visitRepository.findVisitsByDate(visitsRequest.getDate());
        if (visits.isEmpty()){
            throw new NoEntriesException("No visits for the provided date:" + visitsRequest.getDate());
        }
        DayVisitsListResponse visitsListResponse = new DayVisitsListResponse();
        for (Visit visit : visits) {
            VisitResponse visitResponse = modelMapper.map(visit, VisitResponse.class);
            visitsListResponse.visits.add(visitResponse);
        }
        return visitsListResponse;
    }

    // Get all visits for a patient
    public PatientVisitsResponse getPatientVisits(Long id) {
        List<Visit> visits = visitRepository.findVisitsByPatientId(id);
        if (visits.isEmpty()){
            throw new NoEntriesException("No visits for the provided patient" + id);
        }
        PatientVisitsResponse visitsListResponse = new PatientVisitsResponse();
        for (Visit visit : visits) {
            VisitResponse visitResponse = modelMapper.map(visit, VisitResponse.class);
            visitResponse.setVisitId(visit.getId());
            visitResponse.setDoctorId(visit.getDoctor().getId());
            visitsListResponse.visits.add(visitResponse);
        }
        return visitsListResponse;
    }

    // Get all visits for a doctor
    public DoctorVisitsResponse getDoctorVisits(Long id) {
        List<Visit> visits = visitRepository.findVisitsByDoctorId(id);
        if (visits.isEmpty()){
            throw new NoEntriesException("No visits for the provided doctor" + id);
        }
        DoctorVisitsResponse visitsListResponse = new DoctorVisitsResponse();
        for (Visit visit : visits) {
            VisitResponse visitResponse = modelMapper.map(visit, VisitResponse.class);
            visitResponse.setVisitId(visit.getId());
            visitResponse.setDoctorId(visit.getDoctor().getId());
            visitsListResponse.visits.add(visitResponse);
        }
        return visitsListResponse;
    }
}
