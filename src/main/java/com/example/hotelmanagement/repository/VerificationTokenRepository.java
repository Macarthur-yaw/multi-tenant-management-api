package com.example.hotelmanagement.repository;

import com.example.hotelmanagement.entities.VerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VerificationTokenRepository extends JpaRepository<VerificationToken, UUID> {

    Optional<VerificationToken> findVerificationTokenByToken(String token);


    @Query("Select m from VerificationToken m Where m.token = :token And (m.used = false AND m.expiryDate >= :time)")
    Optional<VerificationToken> findUnusedOtpWithNoExpiry(@Param("token") String token, @Param("time") LocalDateTime localDateTime);

}
