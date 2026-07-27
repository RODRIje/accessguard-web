package com.tp.accessguard_web.repository;

import com.tp.accessguard_web.model.Role;
import com.tp.accessguard_web.model.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
