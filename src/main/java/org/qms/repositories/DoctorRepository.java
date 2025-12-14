package org.qms.repositories;

import org.qms.model.Doctor;
import org.qms.model.QmsUser;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends CrudRepository<Doctor, Long> {
    Optional<Doctor> findDoctorById(Long doctorId);

    Optional<Doctor> findDoctorByUserId(Long userId);

    Optional<Doctor> findDoctorByUser(QmsUser user);

    Boolean existsDoctorById(Long Id);

    List<Doctor> findAllByOrderByIdAsc();

    Doctor getDoctorById(Long id);
}
