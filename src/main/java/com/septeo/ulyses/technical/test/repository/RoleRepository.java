package com.septeo.ulyses.technical.test.repository;

import com.septeo.ulyses.technical.test.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(String name);
}
