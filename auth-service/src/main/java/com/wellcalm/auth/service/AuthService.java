package com.wellcalm.auth.service;

import com.wellcalm.auth.entity.EmailVerificationToken;
import com.wellcalm.auth.repository.EmailVerificationTokenRepository;
import com.wellcalm.auth.repository.ExpertApplicationRepository;
import com.wellcalm.auth.repository.PatientRepository;
import com.wellcalm.auth.repository.ExpertRepository;
import com.wellcalm.auth.repository.UserRepository;
import com.wellcalm.common.security.JwtTokenProvider;
import com.wellcalm.common.dto.*;
import com.wellcalm.common.entity.*;
import com.wellcalm.common.event.ExpertApplicationEvent;
import com.wellcalm.common.event.UserRegisteredEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private final UserRepository userRepository;
    private final ExpertRepository expertRepository;
    private final PatientRepository patientRepository;
    private final ExpertApplicationRepository expertApplicationRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public AuthService(UserRepository userRepository,
            ExpertRepository expertRepository,
            PatientRepository patientRepository,
            ExpertApplicationRepository expertApplicationRepository,
            EmailVerificationTokenRepository emailVerificationTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider,
            AuthenticationManager authenticationManager,
            KafkaTemplate<String, Object> kafkaTemplate) {
        this.userRepository = userRepository;
        this.expertRepository = expertRepository;
        this.patientRepository = patientRepository;
        this.expertApplicationRepository = expertApplicationRepository;
        this.emailVerificationTokenRepository = emailVerificationTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.authenticationManager = authenticationManager;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Only PATIENT registration allowed via public endpoint
        // PSYCHOLOGIST accounts must be created by admin
        if (request.getRole() == UserRole.PSYCHOLOGIST ||
                request.getRole() == UserRole.CLINICAL_PSYCHOLOGIST ||
                request.getRole() == UserRole.PSYCHOLOGICAL_COUNSELOR ||
                request.getRole() == UserRole.PHYSIOTHERAPIST ||
                request.getRole() == UserRole.DIETITIAN) {
            throw new RuntimeException("Uzman hesapları sadece admin tarafından oluşturulabilir");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());
        user.setRole(request.getRole() != null ? request.getRole() : UserRole.PATIENT);

        user = userRepository.save(user);
        log.info("User registered: {}", user.getEmail());

        Long profileId = null;

        // Create patient profile
        Patient patient = new Patient();
        patient.setUser(user);
        patient = patientRepository.save(patient);
        profileId = patient.getId();

        // Generate email verification token
        String verificationToken = UUID.randomUUID().toString();
        EmailVerificationToken evToken = new EmailVerificationToken();
        evToken.setToken(verificationToken);
        evToken.setUserId(user.getId());
        evToken.setExpiresAt(LocalDateTime.now().plusHours(24));
        emailVerificationTokenRepository.save(evToken);

        // Publish UserRegisteredEvent to Kafka (with verification token)
        try {
            UserRegisteredEvent event = new UserRegisteredEvent(
                    user.getId(),
                    user.getEmail(),
                    user.getFullName(),
                    user.getRole().name(),
                    verificationToken);
            kafkaTemplate.send("user-registered", event);
            log.info("Published UserRegisteredEvent for user: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to publish UserRegisteredEvent", e);
            // Don't fail registration if Kafka publish fails
        }

        AuthResponse response = new AuthResponse();
        response.setEmailVerificationRequired(true);
        response.setEmail(user.getEmail());
        response.setFullName(user.getFullName());
        response.setRole(user.getRole());
        response.setUserId(user.getId());
        response.setProfileId(profileId);
        response.setUser(toUserDTO(user));
        // Note: no token returned - user must verify email before logging in
        return response;
    }

    public AuthResponse login(AuthRequest request) {
         authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Block login if email not verified (only for PATIENT accounts)
        if (!user.isEmailVerified() && user.getRole() == UserRole.PATIENT) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "EMAIL_NOT_VERIFIED");
        }

        log.info("User logged in: {}", user.getEmail());

        Long profileId;

        if (user.getRole().isExpertRole()) {
            profileId = expertRepository.findByUser(user)
                    .map(Expert::getId)
                    .orElse(null);
        } else {
            profileId = patientRepository.findByUser(user)
                    .map(Patient::getId)
                    .orElse(null);
        }

        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), user.getRole());

        AuthResponse response = new AuthResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setEmail(user.getEmail());
        response.setFullName(user.getFullName());
        response.setRole(user.getRole());
        response.setProfileId(profileId);
        response.setUser(toUserDTO(user));
        return response;
    }

    public User getCurrentUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public UserDTO getCurrentUserDTO(String email) {
        User user = getCurrentUser(email);
        return toUserDTO(user);
    }

    public AuthResponse getCurrentUserResponse(String email) {
        User user = getCurrentUser(email);
        Long profileId = null;
        if (user.getRole().isExpertRole()) {
            profileId = expertRepository.findByUser(user)
                    .map(Expert::getId)
                    .orElse(null);
        } else {
            profileId = patientRepository.findByUser(user)
                    .map(Patient::getId)
                    .orElse(null);
        }

        AuthResponse response = new AuthResponse();
        // We don't necessarily need to return a new token here, but we can if we want
        // to refresh it implicitly
        // response.setToken(...);
        response.setUserId(user.getId());
        response.setEmail(user.getEmail());
        response.setFullName(user.getFullName());
        response.setRole(user.getRole());
        response.setProfileId(profileId);
        response.setUser(toUserDTO(user));
        return response;
    }

    public AuthResponse refreshToken(String refreshToken) {
        // Validate and extract email from refresh token
        String email = jwtTokenProvider.getEmailFromToken(refreshToken);
        User user = getCurrentUser(email);

        // Generate new access token
        String newToken = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), user.getRole());

        AuthResponse response = new AuthResponse();
        response.setToken(newToken);
        response.setUserId(user.getId());
        response.setEmail(user.getEmail());
        response.setFullName(user.getFullName());
        response.setRole(user.getRole());
        response.setUser(toUserDTO(user));

        log.info("Token refreshed for user: {}", email);
        return response;
    }

    public void logout(String email) {
        // For stateless JWT, we don't need to do anything server-side
        // In a more robust implementation, you might want to blacklist the token
        log.info("User logged out: {}", email);
    }

    @Transactional
    public ExpertApplicationDTO expertApply(ExpertApplyRequest request) {
        // Validate expert role
        if (!request.getRole().isExpertRole()) {
            throw new RuntimeException("Invalid expert role: " + request.getRole());
        }

        // Check if application already exists
        if (expertApplicationRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Application already exists for this email");
        }

        // Check if user already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("User already exists with this email");
        }

        ExpertApplication application = ExpertApplication.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .role(request.getRole())
                .specialization(request.getSpecialization())
                .bio(request.getBio())
                .licenseNumber(request.getLicenseNumber())
                // New file fields
                .cvUrl(request.getCvUrl())
                .diplomaFiles(request.getDiplomaFiles())
                .certificateFiles(request.getCertificateFiles())
                // New fields mapping
                .title(request.getTitle())
                .experience(request.getExperience())
                .currentWorkplace(request.getCurrentWorkplace())
                .website(request.getWebsite())
                .socialMedia(request.getSocialMedia())
                .languages(request.getLanguages())
                .educationDetails(request.getEducationDetails())
                .status(ApplicationStatus.PENDING)
                .build();

        application = expertApplicationRepository.save(application);
        log.info("Expert application created: {} - {}", application.getEmail(), application.getRole());

        // Collect admin emails for notification
        List<String> adminEmails = userRepository.findByRole(UserRole.ADMIN).stream()
                .map(User::getEmail).collect(Collectors.toList());
        List<String> superAdminEmails = userRepository.findByRole(UserRole.SUPER_ADMIN).stream()
                .map(User::getEmail).collect(Collectors.toList());
        adminEmails.addAll(superAdminEmails);

        // Publish event to Kafka
        try {
            ExpertApplicationEvent event = new ExpertApplicationEvent(
                    application.getId(),
                    application.getFullName(),
                    application.getEmail(),
                    application.getRole().name(),
                    application.getSpecialization(),
                    adminEmails);
            kafkaTemplate.send("expert-application", event);
            log.info("Published ExpertApplicationEvent for: {}", application.getEmail());
        } catch (Exception e) {
            log.error("Failed to publish ExpertApplicationEvent", e);
        }

        return toApplicationDTO(application);
    }

    @Transactional
    public User createAdminAccount(CreateAdminRequest request, User currentUser) {
        // Only SUPER_ADMIN can create admin accounts
        if (currentUser.getRole() != UserRole.SUPER_ADMIN) {
            throw new RuntimeException("Only SUPER_ADMIN can create admin accounts");
        }

        // Validate admin role
        if (!request.getRole().isAdminRole()) {
            throw new RuntimeException("Invalid admin role: " + request.getRole());
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("User already exists with this email");
        }

        User admin = new User();
        admin.setEmail(request.getEmail());
        admin.setPassword(passwordEncoder.encode(request.getPassword()));
        admin.setFullName(request.getFullName());
        admin.setPhone(request.getPhone());
        admin.setRole(request.getRole());
        admin.setEmailVerified(true); // Admin accounts don't need email verification
        admin = userRepository.save(admin);
        log.info("Admin account created: {} - {}", admin.getEmail(), admin.getRole());

        return admin;
    }

    @Transactional
    public void verifyEmail(String token) {
        EmailVerificationToken evToken = emailVerificationTokenRepository.findByToken(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Geçersiz veya süresi dolmuş doğrulama linki"));

        if (evToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            emailVerificationTokenRepository.delete(evToken);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Doğrulama linkinin süresi dolmuş. Lütfen tekrar kayıt olun.");
        }

        User user = userRepository.findById(evToken.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Kullanıcı bulunamadı"));

        user.setEmailVerified(true);
        userRepository.save(user);
        emailVerificationTokenRepository.delete(evToken);
        log.info("Email verified for user: {}", user.getEmail());
    }

    private ExpertApplicationDTO toApplicationDTO(ExpertApplication application) {
        return ExpertApplicationDTO.builder()
                .id(application.getId())
                .fullName(application.getFullName())
                .email(application.getEmail())
                .phone(application.getPhone())
                .role(application.getRole())
                .specialization(application.getSpecialization())
                .bio(application.getBio())
                .licenseNumber(application.getLicenseNumber())
                // New file fields
                .cvUrl(application.getCvUrl())
                .diplomaFiles(application.getDiplomaFiles())
                .certificateFiles(application.getCertificateFiles())
                // New fields mapping
                .title(application.getTitle())
                .experience(application.getExperience())
                .currentWorkplace(application.getCurrentWorkplace())
                .website(application.getWebsite())
                .socialMedia(application.getSocialMedia())
                .languages(application.getLanguages())
                .educationDetails(application.getEducationDetails())
                .status(application.getStatus())
                .adminNotes(application.getAdminNotes())
                .hourlyRate(application.getHourlyRate())
                .createdAt(application.getCreatedAt())
                .reviewedAt(application.getReviewedAt())
                .reviewedBy(application.getReviewedBy())
                .build();
    }

    private UserDTO toUserDTO(User user) {
        return UserDTO.builder()
                .id(String.valueOf(user.getId()))
                .email(user.getEmail())
                .name(user.getFullName())
                .role(convertRoleToFrontendFormat(user.getRole()))
                .phone(user.getPhone())
                .createdAt(user.getCreatedAt() != null ? user.getCreatedAt().toString() : null)
                .build();
    }

    private String convertRoleToFrontendFormat(UserRole role) {
        return switch (role) {
            case SUPER_ADMIN -> "super_admin";
            case ADMIN -> "admin";
            case PATIENT -> "user";
            case PSYCHOLOGIST -> "clinical_psychologist";
            case CLINICAL_PSYCHOLOGIST -> "clinical_psychologist";
            case PSYCHOLOGICAL_COUNSELOR -> "psychological_counselor";
            case PHYSIOTHERAPIST -> "physiotherapist";
            case DIETITIAN -> "dietitian";
        };
    }
}
