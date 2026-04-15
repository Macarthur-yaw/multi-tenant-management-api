package com.example.hotelmanagement.services.impl;


import com.example.hotelmanagement.constants.EmailTemplate;
import com.example.hotelmanagement.dto.*;
import com.example.hotelmanagement.entities.Tenant;
import com.example.hotelmanagement.entities.Users;
import com.example.hotelmanagement.entities.VerificationToken;
import com.example.hotelmanagement.enums.Role;
import com.example.hotelmanagement.enums.TenantRole;
import com.example.hotelmanagement.enums.TenantStatus;
import com.example.hotelmanagement.exceptions.DuplicateException;
import com.example.hotelmanagement.exceptions.ResourceNotFoundException;
import com.example.hotelmanagement.repository.TenantRepository;
import com.example.hotelmanagement.repository.UserRepository;
import com.example.hotelmanagement.repository.VerificationTokenRepository;
import com.example.hotelmanagement.services.EmailService;
import com.example.hotelmanagement.services.TenantService;
import com.example.hotelmanagement.util.JwtUtil;
import com.example.hotelmanagement.util.OtpGenerator;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;


@Service
@RequiredArgsConstructor
public class TenantServiceImpl implements TenantService {

    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final VerificationTokenRepository verificationTokenRepository;

    private final AuthenticationManager authenticationManager;
    @Override
    public TenantOutputDto verifyTenants(String demo) {
        Tenant tenant = tenantRepository.findTenantByName(demo).orElseThrow(()->new ResourceNotFoundException("Can not find tenant with that email"));


        return new TenantOutputDto(
                tenant.getId(),
                tenant.getName(),
                tenant.getEmail(),
                tenant.getUsers().stream().map((users)->
                        new UserOutputDto(users.getTenant().getName(),
                                users.getFirstName(),
                                users.getLastName(),
                                users.getMiddleName(),
                                users.getRole(),
                                users.getEmail()
                                )
                        ).toList()
        );
    }


    @Override
    public TenantOutputDto getTenantDetails(UUID tenantId) {
        Tenant tenant = tenantRepository.findTenantById(tenantId).orElseThrow(()->new ResourceNotFoundException("Can not find tenant with that email"));

        return new TenantOutputDto(
                tenant.getId(),
                tenant.getName(),
                tenant.getEmail(),
                tenant.getUsers().stream().map((users)->
                        new UserOutputDto(users.getTenant().getName(),
                                users.getFirstName(),
                                users.getLastName(),
                                users.getMiddleName(),
                                users.getRole(),
                                users.getEmail()
                        )
                ).toList()
        );
    }

    @Transactional
    public TenantStatus updateTenantStatus(UUID tenantId, TenantStatus tenantStatus){

        //find the tenant
        Optional<Tenant> existingTenant = tenantRepository.findTenantById(tenantId);

        if(existingTenant.isEmpty()){
            throw new ResourceNotFoundException("Tenant can not be found");
        }
        existingTenant.get().setTenantStatus(tenantStatus);
        Map<String,Object> variables = new HashMap<>();
        variables.put("name",existingTenant.get().getName());
        variables.put("status", existingTenant.get().getTenantStatus());

        try {
            emailService.sendTemplateMail(existingTenant.get().getEmail(),"Tenant Status Update",EmailTemplate.TENANT_STATUS, variables);
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }

        Tenant tenant =tenantRepository.save(existingTenant.get());
        return tenant.getTenantStatus();
    }

    @Override
    @Transactional
    public NewTenantOutputDto createTenant(TenantInputDto tenantInputDto) {

        //check if domain exist
        Optional<Tenant> existingTenant = tenantRepository.findTenantByName(tenantInputDto.domain());
        if(existingTenant.isPresent()){
            throw new DuplicateException("Tenant with domain "+existingTenant.get().getName()+ "already exists");
        }
        // create tenant
        //create a default admin user
        Tenant tenant1 = Tenant.builder().email(tenantInputDto.email()).
                name(tenantInputDto.domain())
                .tenantStatus(TenantStatus.PENDING).build();
        Tenant tenant = tenantRepository.save(tenant1);

        Users admin = Users.builder()
                .email(tenantInputDto.email())
                .password(passwordEncoder.encode(tenantInputDto.password()))
                .role(Role.ADMIN)
                .tenant(tenant)
                .build();

        userRepository.save(admin);

        String accessToken = jwtUtil.generateAccessToken(admin);
        String refreshToken = jwtUtil.generateRefreshToken(admin);
        String otp = OtpGenerator.generateOtp();

        VerificationToken verificationToken = VerificationToken.builder().used(false).token(otp).createdAt(LocalDateTime.now()).expiryDate(LocalDateTime.now().plusHours(1)).users(admin).build();

        verificationTokenRepository.save(verificationToken);
        Map<String,Object> variables = new HashMap<>();
        variables.put("token",otp);
        variables.put("name",tenant.getName());
        try {
            emailService.sendTemplateMail(tenant.getEmail(),"Verify Account", EmailTemplate.WELCOME, variables);
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }


        return new NewTenantOutputDto(
                tenant1.getId(),
                tenant1.getName(),
                tenant1.getEmail(),
                tenant1.getTenantStatus(),
                TenantRole.SUB,
                accessToken,
                refreshToken
        );


    }

    @Transactional
    public UserOutputDto addUserToTenants(UUID tenantId, UserInputDto userInputDto) {

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant does not exist"));
  if (userRepository.findByEmailAndTenantId(userInputDto.email(), tenantId).isPresent()) {
            throw new DuplicateException("User with that email already exists for this tenant");
        }

        String userPassword = UUID.randomUUID().toString();

        Users user = Users.builder()
                .tenant(tenant)
                .email(userInputDto.email())
                .role(userInputDto.role())
                .password(passwordEncoder.encode(userPassword))
                .build();

       userRepository.save(user);

        Map<String, Object> variables = new HashMap<>();
        variables.put("name", tenant.getName());
        variables.put("password", userPassword);

        try {
            emailService.sendTemplateMail(user.getEmail(), "User Account Created", EmailTemplate.INVITE_USER, variables);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email to user", e);
        }

        return new UserOutputDto(
                tenant.getName(),
                user.getFirstName(),
                user.getLastName(),
                user.getMiddleName(),
                user.getRole(),
                user.getEmail()
        );
    }

    public NewTenantOutputDto loginTenant(TenantLoginInputDto tenantInputDto){

        //check if email already exists

        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                tenantInputDto.userEmail(), tenantInputDto.userPassword()
        ));
        Optional<Tenant> existingTenant = tenantRepository.findTenantByName(tenantInputDto.domain());

        if(existingTenant.isEmpty()){
            throw new ResourceNotFoundException("Tenant not found");
        }

        if(existingTenant.get().getTenantStatus() != TenantStatus.ACTIVE){
            throw new RuntimeException("Tenant not active");
        }



        //
        Optional<Users> existingUsers = userRepository.findUsersByEmail(tenantInputDto.userEmail());

        if(existingUsers.isEmpty()){
            throw  new ResourceNotFoundException("User with that email not found");
        }

        boolean isValid = passwordEncoder.matches(tenantInputDto.userPassword(), existingUsers.get().getPassword());

        if(!isValid){
            throw new RuntimeException("Password Not valid");
        }

        String accessToken = jwtUtil.generateAccessToken(existingUsers.get());
        String refreshToken = jwtUtil.generateRefreshToken(existingUsers.get());

        return new NewTenantOutputDto(
                existingTenant.get().getId(),
                existingTenant.get().getName(),
                existingTenant.get().getEmail(),
                existingTenant.get().getTenantStatus(),
                TenantRole.SUB,
                accessToken,
                refreshToken
        );
    }

    @Override
    public Page<TenantOutputDto> getAllTenants(Pageable pageable) {
        return tenantRepository.FindAllTenants(pageable).map(
                tenant ->
                new TenantOutputDto(tenant.getId(), tenant.getName(),
                        tenant.getEmail(),
                        mapUserOutputDto(tenant.getUsers())
                )
        );
    }

    @Override
    public TenantOutputDto updateTenantDetails(UUID tenantId) {
        return null;
    }


   public TenantOutputDto updateTenantDetails(UUID tenantId, TenantUpdateDto tenantUpdateDto){

        Optional<Tenant> tenant = tenantRepository.findTenantById(tenantId);

        if(tenant.isEmpty()){
            throw new ResourceNotFoundException("Can not find tenant with that id");
        }

        tenant.get().setName(tenantUpdateDto.domain());
        tenant.get().setEmail(tenantUpdateDto.email());

        Tenant tenant1 = tenantRepository.save(tenant.get());

        return  new TenantOutputDto(
               tenant1.getId(),
               tenant1.getName(),
               tenant1.getEmail(),
               tenant1.getUsers().stream().map((users)->
                       new UserOutputDto(users.getTenant().getName(),
                               users.getFirstName(),
                               users.getLastName(),
                               users.getMiddleName(),
                               users.getRole(),
                               users.getEmail()
                       )
               ).toList()
       );
   }

    public UserOutputDto assignRoleToUser(UUID tenantId, UUID userId, Role role){
        Optional<Tenant> tenant = tenantRepository.findTenantById(tenantId);

        if(tenant.isEmpty()){
            throw new ResourceNotFoundException("Can not find tenant with that id");
        }

        Optional<Users> user = userRepository.findUsersById(userId);
        if(user.isEmpty()){
            throw new ResourceNotFoundException("Can not find user with that id");
        }

        user.get().setRole(role);

        userRepository.save(user.get());



        return new UserOutputDto(
                user.get().getTenant().getName(),
                user.get().getFirstName(),
                user.get().getLastName(),
                user.get().getMiddleName(),
                user.get().getRole(),
                user.get().getEmail()
        );

    }

    public String sendOtp(String email) {

        String otp = OtpGenerator.generateOtp();

        Optional<Users> users = userRepository.findUsersByEmail(email);

        if(users.isEmpty()) {
            throw new ResourceNotFoundException("User does not have an account");
        }

        VerificationToken verificationToken = VerificationToken.
                builder().used(false).tenant(users.get().getTenant()).users(users.get()).createdAt(LocalDateTime.now()).
                expiryDate(LocalDateTime.now().plusHours(1)).
                token(otp).
                build();

        Map<String, Object> variables = new HashMap<>();
        variables.put("name", users.get().getFirstName());
        variables.put("token", otp);

        try {
            emailService.sendTemplateMail(email, "Email Verification",EmailTemplate.WELCOME,variables);
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
        //call email service

         return "Otp has been sent";
    }

    public String verifyOtp(OtpDto otpDto){

        //verify otp

        // we first check if the otp

        Optional<VerificationToken> verificationToken = verificationTokenRepository.findVerificationTokenByToken(otpDto.otp());
        if(verificationToken.isEmpty()){
            throw new ResourceNotFoundException("Otp does not exist");
        }

       Optional<VerificationToken> verificationToken1 = verificationTokenRepository.findUnusedOtpWithNoExpiry(otpDto.otp(), LocalDateTime.now());

        if(verificationToken1.isEmpty()){
            throw new ResourceNotFoundException("You have entered a wrong otp");
        }

        //
        verificationToken1.get().getUsers().setVerified(true);
        verificationToken1.get().setUsed(true);

        return "Otp has been verified successfully";



    }

    public String resetPassword(ResetPasswordDto resetPasswordDto){


        Optional<Users> existingUser= userRepository.findUsersByEmail(resetPasswordDto.emailAddress());

        if(existingUser.isEmpty()){
            throw new ResourceNotFoundException("No user exists with that email");
        }

        existingUser.get().setPassword(passwordEncoder.encode(resetPasswordDto.newPassword()));
        Map<String, Object> variables = new HashMap<>();

        variables.put("name", existingUser.get().getFirstName());
        try {
            emailService.sendTemplateMail(existingUser.get().getEmail(), "Password Changed Successfully",EmailTemplate.PASSWORD_RESET,variables);
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
        userRepository.save(existingUser.get());
        return "Password has been changed successfully";

    }







    private List<UserOutputDto> mapUserOutputDto(List<Users> usersList){
        return usersList.stream().map(users -> new UserOutputDto(users.getTenant().getName(),
                users.getFirstName(),
                users.getLastName(),
                users.getMiddleName(),
                users.getRole(),
                users.getEmail()
        )).toList();
    }


    //generates random verification token




}
