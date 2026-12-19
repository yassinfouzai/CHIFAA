package tn.tp.chifaa.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tn.tp.chifaa.entity.User;
import tn.tp.chifaa.service.AccessControlService;
import tn.tp.chifaa.service.UserService;

import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final AccessControlService accessControlService;

    @GetMapping("/{userPid}")
    public Map<String, Object> getProfile(
            @PathVariable UUID userPid,
            Authentication authentication) {
        accessControlService.requireUser(authentication, userPid);
        User user = userService.getUserById(userPid)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found"));
        return profile(user);
    }

    @PutMapping("/{userPid}")
    public Map<String, Object> updateProfile(
            @PathVariable UUID userPid,
            @Valid @RequestBody ProfileUpdateRequest request,
            Authentication authentication) {
        accessControlService.requireUser(authentication, userPid);
        User user = userService.getUserById(userPid)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found"));
        user.setAgeBand(request.ageBand());
        user.setGovernorate(request.governorate());
        user.setPreferredLanguage(request.preferredLanguage());
        user.setAccessChannel(request.accessChannel());
        return profile(userService.updateUser(user));
    }

    private Map<String, Object> profile(User user) {
        return Map.of(
                "userPid", user.getUserPid(),
                "ageBand", user.getAgeBand(),
                "governorate", user.getGovernorate().trim(),
                "preferredLanguage", user.getPreferredLanguage(),
                "ageConfirmed18plus", user.isAgeConfirmed18plus(),
                "registrationDate", user.getRegistrationDate(),
                "accessChannel", user.getAccessChannel() == null
                        ? "" : user.getAccessChannel());
    }

    public record ProfileUpdateRequest(
            @NotBlank @Size(max = 10) String ageBand,
            @NotBlank @Size(min = 5, max = 5) String governorate,
            @NotBlank @Size(max = 10) String preferredLanguage,
            @Size(max = 10) String accessChannel) { }
}
