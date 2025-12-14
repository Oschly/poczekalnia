package org.qms.repositories;

import org.qms.model.Patient;
import org.qms.model.QmsUser;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends CrudRepository<Patient, Long> {
    Optional<Patient> findPatientById(Long id);

    Optional<Patient> findPatientByUserId(Long userId);

    Optional<Patient> findPatientByUser(QmsUser user);

    Boolean existsPatientById(Long id);

    List<Patient> findAllByOrderByIdAsc();

    Patient getPatientById(Long id);
}
