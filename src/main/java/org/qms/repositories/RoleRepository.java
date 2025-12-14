package org.qms.repositories;

import java.util.Optional;
import org.qms.model.ERole;
import org.qms.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(ERole name);

    Optional<Role> findRoleById(Long id);
}
