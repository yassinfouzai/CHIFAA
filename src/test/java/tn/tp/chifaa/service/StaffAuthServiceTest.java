package tn.tp.chifaa.service;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import tn.tp.chifaa.dto.auth.StaffLoginRequest;
import tn.tp.chifaa.dto.auth.StaffMfaRequest;
import tn.tp.chifaa.entity.Staff;
import tn.tp.chifaa.repository.StaffRepository;

import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StaffAuthServiceTest {

    @Test
    void staffMustCompleteTotpBeforeReceivingAccessToken() {
        StaffRepository repository = mock(StaffRepository.class);
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        EncryptionService encryptionService = new EncryptionService();
        ReflectionTestUtils.setField(encryptionService, "encryptionKey",
                Base64.getEncoder().encodeToString(new byte[32]));
        JwtService jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret",
                Base64.getEncoder().encodeToString(new byte[32]));
        ReflectionTestUtils.setField(jwtService, "expiration", 60_000L);

        Staff staff = new Staff();
        staff.setStaffId("SR-01");
        staff.setLogin("reviewer");
        staff.setRole("Safety reviewer");
        staff.setActive(true);
        staff.setMfaEnabled(true);
        staff.setPasswordHash(passwordEncoder.encode("long-enough-password"));
        when(repository.findByLogin("reviewer")).thenReturn(
                Optional.of(staff));
        when(repository.findById("SR-01")).thenReturn(Optional.of(staff));
        when(repository.save(any(Staff.class))).thenAnswer(
                invocation -> invocation.getArgument(0));

        StaffAuthService service = new StaffAuthService(
                repository, passwordEncoder, encryptionService, jwtService);
        String secret = service.provisionMfa("SR-01");

        StaffLoginRequest login = new StaffLoginRequest();
        login.setLogin("reviewer");
        login.setPassword("long-enough-password");
        var challenge = service.beginLogin(login);
        assertEquals("MFA_REQUIRED", challenge.getStatus());

        StaffMfaRequest mfa = new StaffMfaRequest();
        mfa.setChallengeToken(challenge.getToken());
        mfa.setCode(String.format("%06d",
                new GoogleAuthenticator().getTotpPassword(secret)));
        var authenticated = service.completeLogin(mfa);

        assertEquals("AUTHENTICATED", authenticated.getStatus());
        assertEquals("Safety reviewer", authenticated.getRole());
    }
}
