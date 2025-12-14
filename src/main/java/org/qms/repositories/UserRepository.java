package org.qms.repositories;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import org.qms.model.QmsUser;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends CrudRepository<QmsUser, Long> {
    Optional<QmsUser> findUserByUsername(String username);

    Optional<QmsUser> findUserById(Long id);

    Boolean existsByUsername(String username);

    Boolean existsUserById(Long id);

    Boolean existsUserByEmail(String email);

    boolean existsUserByPhone(@NotBlank(message = "Phone number cannot be blank") @Digits(integer = 11, fraction = 0) String phone);
}
