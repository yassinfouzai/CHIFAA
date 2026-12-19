package tn.tp.chifaa.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.tp.chifaa.entity.SafetyEvent;
import tn.tp.chifaa.service.SafetyEventService;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/backoffice/safety-events")
@PreAuthorize("hasAnyRole('Safety reviewer', 'Admin')")
public class SafetyController {

    private final SafetyEventService safetyEventService;

    @GetMapping("/open")
    public List<Map<String, Object>> openEvents() {
        return safetyEventService.getOpenEvents().stream()
                .map(this::response).toList();
    }

    @PostMapping("/{eventId}/reviewer")
    public Map<String, Object> assignReviewer(
            @PathVariable UUID eventId,
            @RequestParam @NotBlank String staffId) {
        return response(safetyEventService.assignReviewer(eventId, staffId));
    }

    @PostMapping("/{eventId}/organisation")
    public Map<String, Object> assignOrganisation(
            @PathVariable UUID eventId,
            @RequestParam @NotBlank String orgId) {
        return response(safetyEventService.assignOrganisation(eventId, orgId));
    }

    @PatchMapping("/{eventId}/action")
    public Map<String, Object> action(
            @PathVariable UUID eventId,
            @Valid @RequestBody ValueRequest request) {
        return response(safetyEventService.updateAction(
                eventId, request.value()));
    }

    @PatchMapping("/{eventId}/status")
    public Map<String, Object> status(
            @PathVariable UUID eventId,
            @Valid @RequestBody ValueRequest request) {
        return response(safetyEventService.updateStatus(
                eventId, request.value()));
    }

    @PostMapping("/{eventId}/resolve")
    public Map<String, Object> resolve(
            @PathVariable UUID eventId,
            @RequestParam(required = false) String referralOutcome) {
        return response(safetyEventService.resolveEvent(
                eventId, referralOutcome));
    }

    private Map<String, Object> response(SafetyEvent event) {
        return Map.ofEntries(
                Map.entry("eventId", event.getEventId()),
                Map.entry("userPid", event.getUser() == null ? ""
                        : event.getUser().getUserPid().toString()),
                Map.entry("sessionId", event.getSession() == null ? ""
                        : event.getSession().getSessionId().toString()),
                Map.entry("triggerType", event.getTriggerType()),
                Map.entry("severity", event.getSeverity()),
                Map.entry("status", event.getEventStatus()),
                Map.entry("reviewerId", event.getReviewer() == null ? ""
                        : event.getReviewer().getStaffId()),
                Map.entry("actionTaken", event.getActionTaken() == null ? ""
                        : event.getActionTaken()),
                Map.entry("flaggedAt", event.getFlaggedAt()),
                Map.entry("resolvedAt", event.getResolvedAt() == null ? ""
                        : event.getResolvedAt()),
                Map.entry("referralOutcome",
                        event.getReferralOutcome() == null ? ""
                                : event.getReferralOutcome()));
    }

    public record ValueRequest(@NotBlank String value) { }
}
