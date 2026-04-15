package com.example.hotelmanagement.controllers;

import com.example.hotelmanagement.dto.*;
import com.example.hotelmanagement.enums.Role;
import com.example.hotelmanagement.enums.TenantStatus;
import com.example.hotelmanagement.services.impl.TenantServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants")
@RequiredArgsConstructor
@Tag(name = "Tenant Controller", description = "Endpoints for managing tenant accounts, users, and authentication")
public class TenantController {

    private final TenantServiceImpl tenantService;


    @Operation(summary = "Register a new tenant",
            description = "Creates a tenant account and automatically generates an admin user with email and password sent to the tenant email")
    @PostMapping("/register")
    public ResponseEntity<NewTenantOutputDto> registerTenant(
            @RequestBody TenantInputDto tenantInputDto) {
        return ResponseEntity.ok(tenantService.createTenant(tenantInputDto));
    }

    @Operation(summary = "Tenant login",
            description = "Allows a tenant admin to login using domain/email and password")
    @PostMapping("/login")
    public ResponseEntity<NewTenantOutputDto> loginTenant(
            @RequestBody TenantLoginInputDto tenantInputDto) {
        return ResponseEntity.ok(tenantService.loginTenant(tenantInputDto));
    }

    @Operation(summary = "Verify tenant by domain",
            description = "Checks if a tenant exists using the provided domain")
    @GetMapping("/verify")
    public ResponseEntity<TenantOutputDto> verifyTenant(
            @RequestParam String domain) {
        return ResponseEntity.ok(tenantService.verifyTenants(domain));
    }


    @Operation(summary = "Update tenant status",
            description = "Allows main admin to activate or deactivate a tenant account")
    @PutMapping("/update-status/{id}")
    public ResponseEntity<TenantStatus> updateTenantStatus(
            @PathVariable UUID id,
            @RequestBody TenantStatus tenantStatus) {
        return ResponseEntity.ok(tenantService.updateTenantStatus(id, tenantStatus));
    }

    @Operation(summary = "Get tenant details by ID",
            description = "Retrieves all tenant information for a specific tenant")
    @GetMapping("/details/{id}")
    public ResponseEntity<TenantOutputDto> getTenantDetails(
            @PathVariable UUID id) {
        return ResponseEntity.ok(tenantService.getTenantDetails(id));
    }

    @Operation(summary = "Get all tenants",
            description = "Retrieves a paginated list of all tenants")
    @GetMapping("/all")
    public ResponseEntity<Page<TenantOutputDto>> getAllTenants(Pageable pageable) {
        return ResponseEntity.ok(tenantService.getAllTenants(pageable));
    }

    @Operation(summary = "Update tenant details",
            description = "Allows updating tenant information (name, email, domain, etc.)")
    @PutMapping("/{id}")
    public ResponseEntity<TenantOutputDto> updateTenantDetails(
            @PathVariable UUID id,
            @RequestBody TenantUpdateDto tenantUpdateDto) {
        return ResponseEntity.ok(tenantService.updateTenantDetails(id, tenantUpdateDto));
    }

    @Operation(summary = "Add user to tenant",
            description = "Adds a user under a specific tenant. Tenant must be active")
    @PostMapping("/add-users/{tenantId}")
    public ResponseEntity<UserOutputDto> addUsersToTenant(
            @PathVariable UUID tenantId,
            @RequestBody UserInputDto userInputDto) {
        return ResponseEntity.ok(tenantService.addUserToTenants(tenantId, userInputDto));
    }

    @Operation(summary = "Assign role to tenant user",
            description = "Assigns a role to a user under a tenant")
    @PostMapping("/add-role/{tenantId}/{userId}")
    public ResponseEntity<UserOutputDto> addRoleToTenantUser(
            @PathVariable UUID tenantId,
            @PathVariable UUID userId,
            @RequestParam Role roleName) {
        return ResponseEntity.ok(tenantService.assignRoleToUser(tenantId, userId, roleName));
    }


    @Operation(summary = "Send OTP to tenant user",
            description = "Sends a one-time password to verify tenant user email")
    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(@RequestParam String email) {
        tenantService.sendOtp(email);
        return ResponseEntity.ok("OTP sent to email");
    }

    @Operation(summary = "Verify OTP",
            description = "Verifies the OTP sent to the tenant user")
    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(@RequestBody OtpDto otpDto) {
        tenantService.verifyOtp(otpDto);
        return ResponseEntity.ok("OTP verified successfully");
    }

    @Operation(summary = "Reset password",
            description = "Allows tenant user to reset password using email")
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody ResetPasswordDto resetPasswordDto) {
        tenantService.resetPassword(resetPasswordDto);
        return ResponseEntity.ok("Password reset email sent");
    }





//    @Operation(summary = "Update tenant profile picture",
//            description = "Updates the profile picture for a tenant")
//    @PutMapping("/{id}/profile-picture")
//    public ResponseEntity<TenantOutputDto> updateProfilePicture(
//            @PathVariable UUID id,
//            @RequestBody ProfilePictureDto profilePictureDto) {
//        return ResponseEntity.ok(tenantService.updateProfilePicture(id, profilePictureDto));
//    }

}
