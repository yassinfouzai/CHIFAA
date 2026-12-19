package tn.tp.chifaa.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tn.tp.chifaa.entity.Consent;
import tn.tp.chifaa.entity.User;
import tn.tp.chifaa.service.AccessControlService;
import tn.tp.chifaa.service.ConsentService;
import tn.tp.chifaa.service.UserService;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users/{userPid}/consents")
public class ConsentController {

    private final ConsentService consentService;
    private final UserService userService;
    private final AccessControlService accessControlService;

    @GetMapping
    public List<Map<String, Object>> list(
            @PathVariable UUID userPid,
            Authentication authentication) {
        accessControlService.requireUser(authentication, userPid);
        return consentService.getUserConsents(userPid).stream()
                .map(this::toResponse).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> grant(
            @PathVariable UUID userPid,
            @Valid @RequestBody ConsentGrantRequest request,
            Authentication authentication) {
        accessControlService.requireUser(authentication, userPid);
        User user = userService.getUserById(userPid)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found"));
        Consent consent = new Consent();
        consent.setUser(user);
        consent.setConsentPurpose(request.purpose());
        consent.setConsentVersion(request.version());
        consent.setCaptureMethod(request.captureMethod());
        return toResponse(consentService.createConsent(consent));
    }

    @DeleteMapping("/{consentId}")
    public Map<String, Object> withdraw(
            @PathVariable UUID userPid,
            @PathVariable String consentId,
            Authentication authentication) {
        accessControlService.requireUser(authentication, userPid);
        return toResponse(consentService.withdrawConsent(userPid, consentId));
    }

    private Map<String, Object> toResponse(Consent consent) {
        return Map.of(
                "consentId", consent.getConsentId(),
                "purpose", consent.getConsentPurpose(),
                "version", consent.getConsentVersion(),
                "status", consent.getConsentStatus(),
                "givenAt", consent.getGivenAt(),
                "captureMethod", consent.getCaptureMethod(),
                "withdrawnAt", consent.getWithdrawnAt() == null
                        ? "" : consent.getWithdrawnAt());
    }

    public record ConsentGrantRequest(
            @NotBlank String purpose,
            @NotBlank String version,
            @NotBlank String captureMethod) { }
}
