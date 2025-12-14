package org.qms.repositories;

import org.qms.model.Visit;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VisitRepository extends CrudRepository<Visit, Long> {
    Optional<Visit> findVisitById(Long visitId);

    List<Visit> findVisitsByDoctorId(Long doctorId);

    List<Visit> findVisitsByPatientId(Long patientId);

    List<Visit> findVisitsByDateStart(LocalDateTime date);

    @Query("SELECT v FROM Visit v WHERE DATE(v.dateStart) = :date")
    List<Visit> findVisitsByDate(@Param("date") LocalDate date);

    @Query("SELECT v FROM Visit v WHERE v.dateStart BETWEEN :start AND :end")
    List<Visit> findByDateStartBetween(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
    Boolean existsVisitByDateStart(LocalDateTime dateStart);

    Boolean existsVisitByDateStartAndDoctorId(LocalDateTime dateStart, Long doctorId);

    Boolean existsVisitByDateStartAndPatientId(LocalDateTime dateStart, Long patientId);

    Boolean existsVisitByDoctorId(Long visitId);

    Boolean existsVisitByPatientId(Long patientId);

    Boolean existsVisitById(Long visitId);

    Boolean existsVisitsByDoctorId(Long doctorId);
}
