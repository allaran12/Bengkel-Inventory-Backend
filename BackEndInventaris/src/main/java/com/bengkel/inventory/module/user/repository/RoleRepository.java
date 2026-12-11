package com.bengkel.inventory.module.user.repository;

import com.bengkel.inventory.module.user.entity.Role;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByNamaRole(String namaRole);
}
