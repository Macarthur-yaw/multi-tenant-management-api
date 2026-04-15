package com.example.hotelmanagement.services;

import com.example.hotelmanagement.dto.*;
import com.example.hotelmanagement.enums.Role;
import com.example.hotelmanagement.enums.TenantStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.util.UUID;

public interface TenantService {

    TenantOutputDto verifyTenants(String demo);

    TenantOutputDto getTenantDetails(UUID tenantId);

    NewTenantOutputDto createTenant(TenantInputDto tenantInputDto);

    NewTenantOutputDto loginTenant(TenantLoginInputDto tenantInputDto);

    UserOutputDto addUserToTenants(UUID tenantId, UserInputDto userInputDto);

    TenantOutputDto updateTenantDetails(UUID tenantId, TenantUpdateDto tenantUpdateDto);

    UserOutputDto assignRoleToUser(UUID tenantId, UUID userId, Role role);

    String sendOtp(String email);

    String verifyOtp(OtpDto otpDto);

    String resetPassword(ResetPasswordDto resetPasswordDto);



    TenantStatus updateTenantStatus(UUID tenantId, TenantStatus tenantStatus);
    Page<TenantOutputDto> getAllTenants(Pageable pageable);

    TenantOutputDto updateTenantDetails(UUID tenantId);
}
