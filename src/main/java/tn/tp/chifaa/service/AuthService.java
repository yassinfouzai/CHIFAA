package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.tp.chifaa.dto.auth.OtpChallengeResponse;
import tn.tp.chifaa.dto.auth.UserRegistrationRequest;
import tn.tp.chifaa.entity.Consent;
import tn.tp.chifaa.entity.Identity;
import tn.tp.chifaa.entity.User;
import tn.tp.chifaa.repository.IdentityRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private static final long CHALLENGE_LIFETIME_SECONDS = 300;

    private final UserService userService;
    private final IdentityService identityService;
    private final IdentityRepository identityRepository;
    private final ConsentService consentService;
    private final PhoneHashService phoneHashService;
    private final JwtService jwtService;

    @Value("${chifaa.auth.simulated-sms-code:}")
    private String simulatedSmsCode;

    private final ConcurrentHashMap<String, PendingChallenge> challenges =
            new ConcurrentHashMap<>();

    public User register(UserRegistrationRequest request) {
        if (request == null || !Boolean.TRUE.equals(
                request.getAgeConfirmed18plus())) {
            throw new IllegalArgumentException(
                    "Registration requires confirmation that the user is at least 18");
        }
        PendingChallenge challenge = consumeChallenge(
                request.getChallengeId(), request.getVerificationCode(), true);
        if (!challenge.phoneHash().equals(
                phoneHashService.hash(request.getPhoneNumber().trim()))) {
            throw new IllegalArgumentException(
                    "Registration challenge does not match phone number");
        }

        User user = new User();
        user.setAgeBand(request.getAgeBand());
        user.setGovernorate(request.getGovernorate());
        user.setPreferredLanguage(request.getPreferredLanguage());
        user.setAccessChannel(request.getAccessChannel());
        user.setAgeConfirmed18plus(true);
        User savedUser = userService.createUser(user);
        identityService.createIdentity(savedUser, request.getPhoneNumber(),
                request.getDisplayName());

        if (request.getConsents() != null) {
            for (UserRegistrationRequest.ConsentGrant grant
                    : request.getConsents()) {
                Consent consent = new Consent();
                consent.setUser(savedUser);
                consent.setConsentPurpose(grant.getPurpose());
                consent.setConsentVersion(grant.getVersion());
                consent.setConsentStatus("Given");
                consent.setGivenAt(OffsetDateTime.now(ZoneOffset.UTC));
                consent.setCaptureMethod(grant.getCaptureMethod());
                consentService.createConsent(consent);
            }
        }
        return savedUser;
    }

    public OtpChallengeResponse requestRegistrationCode(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Phone number is required");
        }
        if (simulatedSmsCode == null
                || !simulatedSmsCode.matches("^[0-9]{6}$")) {
            throw new IllegalStateException(
                    "Simulated SMS sign-in is not configured");
        }

        String phoneHash = phoneHashService.hash(phoneNumber.trim());
        if (identityRepository.findByPhoneHash(phoneHash).isPresent()) {
            throw new IllegalStateException(
                    "An account with this phone number already exists");
        }
        return createChallenge(phoneHash, true);
    }

    public OtpChallengeResponse requestLoginCode(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Phone number is required");
        }
        if (simulatedSmsCode == null
                || !simulatedSmsCode.matches("^[0-9]{6}$")) {
            throw new IllegalStateException(
                    "Simulated SMS sign-in is not configured");
        }

        String phoneHash = phoneHashService.hash(phoneNumber.trim());
        if (identityRepository.findByPhoneHash(phoneHash).isEmpty()) {
            throw new IllegalArgumentException("Account not found");
        }

        return createChallenge(phoneHash, false);
    }

    public String verifyLoginCode(String challengeId, String code) {
        PendingChallenge challenge = consumeChallenge(
                challengeId, code, false);

        Identity identity = identityRepository.findByPhoneHash(
                challenge.phoneHash()).orElseThrow(() ->
                new IllegalArgumentException("Account not found"));
        return jwtService.generateUserToken(
                identity.getUser().getUserPid());
    }

    private OtpChallengeResponse createChallenge(
            String phoneHash, boolean registration) {
        Instant now = Instant.now();
        challenges.entrySet().removeIf(entry ->
                entry.getValue().expiresAt().isBefore(now));
        String challengeId = UUID.randomUUID().toString();
        challenges.put(challengeId, new PendingChallenge(phoneHash,
                now.plusSeconds(CHALLENGE_LIFETIME_SECONDS),
                registration));
        return new OtpChallengeResponse(challengeId, "CODE_SENT");
    }

    private PendingChallenge consumeChallenge(
            String challengeId, String code, boolean registration) {
        if (challengeId == null || code == null) {
            throw new IllegalArgumentException(
                    "Challenge ID and code are required");
        }
        PendingChallenge challenge = challenges.remove(challengeId);
        if (challenge == null || challenge.expiresAt().isBefore(Instant.now())
                || challenge.registration() != registration) {
            throw new IllegalArgumentException(
                    "Verification challenge is invalid or expired");
        }
        boolean matches = MessageDigest.isEqual(
                simulatedSmsCode.getBytes(StandardCharsets.UTF_8),
                code.getBytes(StandardCharsets.UTF_8));
        if (!matches) {
            throw new IllegalArgumentException("Invalid verification code");
        }
        return challenge;
    }

    private record PendingChallenge(
            String phoneHash, Instant expiresAt, boolean registration) { }
}