package com.example.hotelmanagement.repository;

import com.example.hotelmanagement.entities.Users;
//import liquibase.license.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<Users, UUID> {

    Optional<Users> findUsersByEmail(String emailAddress);

    Optional<Users> findUsersById(UUID id);

    Optional<Users> findByEmailAndTenantId(String email, UUID tenantId);
}
