package tn.tp.chifaa.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tn.tp.chifaa.dto.auth.OtpChallengeResponse;
import tn.tp.chifaa.dto.auth.OtpRequest;
import tn.tp.chifaa.dto.auth.StaffAuthResponse;
import tn.tp.chifaa.dto.auth.StaffLoginRequest;
import tn.tp.chifaa.dto.auth.StaffMfaRequest;
import tn.tp.chifaa.dto.auth.UserRegistrationRequest;
import tn.tp.chifaa.entity.User;
import tn.tp.chifaa.service.AuthService;
import tn.tp.chifaa.service.StaffAuthService;

import java.util.Map;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;
    private final StaffAuthService staffAuthService;

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> register(
            @Valid @RequestBody UserRegistrationRequest request) {
        User user = authService.register(request);
        return Map.of("userPid", user.getUserPid(), "status", "REGISTERED");
    }

    @PostMapping("/auth/registration-code")
    public OtpChallengeResponse requestRegistrationCode(
            @RequestParam @NotBlank @Size(max = 30) String phoneNumber) {
        return authService.requestRegistrationCode(phoneNumber);
    }

    @PostMapping("/auth/login-code")
    public OtpChallengeResponse requestCode(
            @RequestParam @NotBlank @Size(max = 30) String phoneNumber) {
        return authService.requestLoginCode(phoneNumber);
    }

    @PostMapping("/auth/verify-code")
    public Map<String, String> verifyCode(
            @Valid @RequestBody OtpRequest request) {
        return Map.of("token", authService.verifyLoginCode(
                request.getChallengeId(), request.getCode()));
    }

    @PostMapping("/staff/auth/login")
    public StaffAuthResponse staffLogin(
            @Valid @RequestBody StaffLoginRequest request) {
        return staffAuthService.beginLogin(request);
    }

    @PostMapping("/staff/auth/mfa")
    public StaffAuthResponse verifyStaffMfa(
            @Valid @RequestBody StaffMfaRequest request) {
        return staffAuthService.completeLogin(request);
    }

    @PostMapping("/staff/auth/mfa/setup")
    public Map<String, String> bootstrapStaffMfa(
            @Valid @RequestBody StaffLoginRequest request) {
        return Map.of("secret", staffAuthService.provisionMfaForBootstrap(
                        request.getLogin(), request.getPassword()),
                "warning", "Store this secret in your authenticator app now; it is shown once.");
    }
}
