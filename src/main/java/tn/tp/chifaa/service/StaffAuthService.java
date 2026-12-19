package tn.tp.chifaa.service;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.tp.chifaa.dto.auth.StaffAuthResponse;
import tn.tp.chifaa.dto.auth.StaffLoginRequest;
import tn.tp.chifaa.dto.auth.StaffMfaRequest;
import tn.tp.chifaa.entity.Staff;
import tn.tp.chifaa.repository.StaffRepository;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Transactional
public class StaffAuthService {

    private static final long CHALLENGE_LIFETIME_SECONDS = 300;

    private final StaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;
    private final EncryptionService encryptionService;
    private final JwtService jwtService;
    private final GoogleAuthenticator authenticator = new GoogleAuthenticator();
    private final ConcurrentHashMap<String, PendingChallenge> challenges =
            new ConcurrentHashMap<>();

    public String provisionMfa(String staffId) {
        Staff staff = findActiveStaff(staffId);
        return provisionMfa(staff);
    }

    public String provisionMfaForBootstrap(String login, String password) {
        Staff staff = staffRepository.findByLogin(login)
                .filter(Staff::isActive)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid login or password"));
        if (!passwordEncoder.matches(password, staff.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid login or password");
        }
        if (staff.getMfaSecretEnc() != null) {
            throw new IllegalStateException(
                    "MFA is already provisioned; contact an administrator for recovery");
        }
        return provisionMfa(staff);
    }

    private String provisionMfa(Staff staff) {
        GoogleAuthenticatorKey credentials =
                authenticator.createCredentials();
        staff.setMfaSecretEnc(
                encryptionService.encrypt(credentials.getKey()));
        staff.setMfaEnabled(true);
        staffRepository.save(staff);
        return credentials.getKey();
    }

    public StaffAuthResponse beginLogin(StaffLoginRequest request) {
        if (request == null || request.getLogin() == null
                || request.getPassword() == null) {
            throw new IllegalArgumentException(
                    "Login and password are required");
        }

        Staff staff = staffRepository.findByLogin(request.getLogin())
                .filter(Staff::isActive)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid login or password"));
        if (!passwordEncoder.matches(request.getPassword(),
                staff.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid login or password");
        }
        if (!staff.isMfaEnabled() || staff.getMfaSecretEnc() == null) {
            throw new IllegalStateException(
                    "MFA must be provisioned before staff can sign in");
        }

        Instant now = Instant.now();
        challenges.entrySet().removeIf(entry ->
                entry.getValue().expiresAt().isBefore(now));
        String challengeId = UUID.randomUUID().toString();
        challenges.put(challengeId, new PendingChallenge(staff.getStaffId(),
                now.plusSeconds(CHALLENGE_LIFETIME_SECONDS)));
        return new StaffAuthResponse("MFA_REQUIRED", challengeId,
                staff.getStaffId(), staff.getRole());
    }

    public StaffAuthResponse completeLogin(StaffMfaRequest request) {
        if (request == null || request.getChallengeToken() == null
                || request.getCode() == null) {
            throw new IllegalArgumentException(
                    "MFA challenge and code are required");
        }

        PendingChallenge challenge =
                challenges.remove(request.getChallengeToken());
        if (challenge == null
                || challenge.expiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException(
                    "MFA challenge is invalid or expired");
        }

        Staff staff = findActiveStaff(challenge.staffId());
        String secret = encryptionService.decrypt(staff.getMfaSecretEnc());
        boolean validCode = authenticator.authorize(secret,
                Integer.parseInt(request.getCode()));
        if (!validCode) {
            throw new IllegalArgumentException("Invalid MFA code");
        }

        return new StaffAuthResponse("AUTHENTICATED",
                jwtService.generateToken(staff.getStaffId(), staff.getRole()),
                staff.getStaffId(), staff.getRole());
    }

    private Staff findActiveStaff(String staffId) {
        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Staff member not found"));
        if (!staff.isActive()) {
            throw new IllegalStateException(
                    "Inactive staff cannot authenticate");
        }
        return staff;
    }

    private record PendingChallenge(String staffId, Instant expiresAt) { }
}