package com.example.hotelmanagement.repository;

import com.example.hotelmanagement.entities.Tenant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, UUID> {

    Optional<Tenant> findTenantByName(String name);

    Optional<Tenant> findTenantById(UUID id);

    @Query(value = "Select * from Tenant", nativeQuery = true)
    Page<Tenant> FindAllTenants(Pageable pageable);


    //find all tenants with a particular user



}
