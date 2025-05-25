package com.monprojet.annotationplatform.repository;

import com.monprojet.annotationplatform.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Role findByNomRole(String nomRole);
}
