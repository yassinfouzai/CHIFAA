package tn.tp.chifaa.controller;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import tn.tp.chifaa.entity.AccessLog;
import tn.tp.chifaa.entity.Staff;
import tn.tp.chifaa.service.AccessLogService;
import tn.tp.chifaa.service.StaffAuthService;
import tn.tp.chifaa.service.StaffService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/backoffice")
@PreAuthorize("hasRole('Admin')")
public class StaffController {

    private final StaffService staffService;
    private final StaffAuthService staffAuthService;
    private final AccessLogService accessLogService;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/staff")
    public List<Map<String, Object>> staff() {
        return staffService.getAllStaff().stream().map(this::staff).toList();
    }

    @PostMapping("/staff")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createStaff(
            @Valid @RequestBody CreateStaffRequest request) {
        Staff staff = new Staff();
        staff.setStaffId(request.staffId());
        staff.setLogin(request.login());
        staff.setPasswordHash(passwordEncoder.encode(request.password()));
        staff.setRole(request.role());
        return staff(staffService.createStaff(staff));
    }

    @PostMapping("/staff/{staffId}/mfa")
    public Map<String, String> provisionMfa(@PathVariable String staffId) {
        return Map.of("staffId", staffId,
                "secret", staffAuthService.provisionMfa(staffId),
                "warning", "Store this secret in the staff authenticator now; it is shown once.");
    }

    @PatchMapping("/staff/{staffId}/role")
    public Map<String, Object> updateRole(
            @PathVariable String staffId,
            @Valid @RequestBody ValueRequest request) {
        return staff(staffService.updateStaffRole(staffId, request.value()));
    }

    @PostMapping("/staff/{staffId}/deactivate")
    public Map<String, Object> deactivate(@PathVariable String staffId) {
        return staff(staffService.deactivateStaff(staffId));
    }

    @PostMapping("/staff/{staffId}/activate")
    public Map<String, Object> activate(@PathVariable String staffId) {
        return staff(staffService.activateStaff(staffId));
    }

    @GetMapping("/access-logs")
    public List<Map<String, Object>> accessLogs() {
        return accessLogService.getAllLogs().stream()
                .map(this::accessLog).toList();
    }

    @GetMapping("/access-logs/{logId}")
    public Map<String, Object> accessLog(@PathVariable UUID logId) {
        return accessLog(accessLogService.getLogById(logId));
    }

    private Map<String, Object> staff(Staff staff) {
        return Map.of(
                "staffId", staff.getStaffId(),
                "login", staff.getLogin(),
                "role", staff.getRole(),
                "active", staff.isActive(),
                "mfaEnabled", staff.isMfaEnabled(),
                "createdAt", staff.getCreatedAt());
    }

    private Map<String, Object> accessLog(AccessLog log) {
        return Map.of(
                "logId", log.getLogId(),
                "staffId", log.getStaff().getStaffId(),
                "tableName", log.getTableName(),
                "recordRef", log.getRecordRef(),
                "action", log.getAction(),
                "accessedAt", log.getAccessedAt(),
                "purpose", log.getPurpose());
    }

    public record CreateStaffRequest(
            @NotBlank @Size(max = 10) String staffId,
            @NotBlank @Size(max = 100) String login,
            @NotBlank @Size(min = 12, max = 100) String password,
            @NotBlank String role) { }

    public record ValueRequest(@NotBlank String value) { }
}
