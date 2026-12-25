package tn.tp.chifaa.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tn.tp.chifaa.entity.HealthCheckin;
import tn.tp.chifaa.entity.HealthProfile;
import tn.tp.chifaa.service.*;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users/{userPid}")
public class HealthController {

    private final AccessControlService accessControlService;
    private final HealthProfileService healthProfileService;
    private final HealthCheckinService checkinService;
    private final CheckinSideEffectService sideEffectService;
    private final HealthProfileTreatmentService treatmentService;

    @GetMapping("/health-profile")
    public Map<String, Object> getProfile(
            @PathVariable UUID userPid, Authentication authentication) {
        requireOwner(authentication, userPid);
        HealthProfile profile = healthProfileService.getHealthProfile(userPid)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Health profile not found"));
        return profile(profile);
    }

    @PutMapping("/health-profile")
    public Map<String, Object> saveProfile(
            @PathVariable UUID userPid,
            @Valid @RequestBody HealthProfileRequest request,
            Authentication authentication) {
        requireOwner(authentication, userPid);
        HealthProfile profile = new HealthProfile();
        profile.setCancerType(request.cancerType());
        profile.setCarePhase(request.carePhase());
        profile.setDiagnosisPeriodBand(request.diagnosisPeriodBand());
        profile.setDiagnosisYear(request.diagnosisYear());
        profile.setFacilityType(request.facilityType());
        profile.setFertilityInfoInterest(request.fertilityInfoInterest());
        profile.setHealthConsentVersion(request.healthConsentVersion());
        return profile(healthProfileService.saveHealthProfile(userPid, profile));
    }

    @PostMapping("/health-profile/treatments")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> addTreatment(
            @PathVariable UUID userPid,
            @Valid @RequestBody StringValueRequest request,
            Authentication authentication) {
        requireOwner(authentication, userPid);
        return Map.of("treatmentType",
                treatmentService.addTreatment(userPid, request.value())
                        .getId().getTreatmentType());
    }

    @GetMapping("/health-profile/treatments")
    public List<String> treatments(
            @PathVariable UUID userPid, Authentication authentication) {
        requireOwner(authentication, userPid);
        return treatmentService.getUserTreatments(userPid).stream()
                .map(item -> item.getId().getTreatmentType()).toList();
    }

    @DeleteMapping("/health-profile/treatments/{treatmentType}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeTreatment(
            @PathVariable UUID userPid,
            @PathVariable String treatmentType,
            Authentication authentication) {
        requireOwner(authentication, userPid);
        treatmentService.removeTreatment(userPid, treatmentType);
    }

    @PostMapping("/checkins")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createCheckin(
            @PathVariable UUID userPid,
            @RequestBody(required = false) CheckinRequest request,
            Authentication authentication) {
        requireOwner(authentication, userPid);
        HealthCheckin checkin = new HealthCheckin();
        if (request != null) {
            checkin.setCheckinDate(request.checkinDate());
        }
        return checkin(checkinService.createCheckin(userPid, checkin));
    }

    @GetMapping("/checkins")
    public List<Map<String, Object>> checkins(
            @PathVariable UUID userPid, Authentication authentication) {
        requireOwner(authentication, userPid);
        return checkinService.getUserCheckins(userPid).stream()
                .map(this::checkin).toList();
    }

    @DeleteMapping("/checkins/{checkinId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCheckin(
            @PathVariable UUID userPid,
            @PathVariable UUID checkinId,
            Authentication authentication) {
        requireOwner(authentication, userPid);
        checkinService.deleteCheckin(userPid, checkinId);
    }

    @PostMapping("/checkins/{checkinId}/side-effects")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> addSideEffect(
            @PathVariable UUID userPid,
            @PathVariable UUID checkinId,
            @Valid @RequestBody StringValueRequest request,
            Authentication authentication) {
        requireOwner(authentication, userPid);
        return Map.of("sideEffect", sideEffectService.addSideEffect(
                userPid, checkinId, request.value())
                .getId().getSideEffect());
    }

    @GetMapping("/checkins/{checkinId}/side-effects")
    public List<String> sideEffects(
            @PathVariable UUID userPid,
            @PathVariable UUID checkinId,
            Authentication authentication) {
        requireOwner(authentication, userPid);
        return sideEffectService.getSideEffects(userPid, checkinId).stream()
                .map(item -> item.getId().getSideEffect()).toList();
    }

    @DeleteMapping("/checkins/{checkinId}/side-effects/{sideEffect}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeSideEffect(
            @PathVariable UUID userPid,
            @PathVariable UUID checkinId,
            @PathVariable String sideEffect,
            Authentication authentication) {
        requireOwner(authentication, userPid);
        sideEffectService.removeSideEffect(userPid, checkinId, sideEffect);
    }

    private void requireOwner(Authentication authentication, UUID userPid) {
        accessControlService.requireUser(authentication, userPid);
    }

    private Map<String, Object> profile(HealthProfile profile) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("userPid", profile.getUserPid());
        response.put("cancerType", value(profile.getCancerType()));
        response.put("carePhase", value(profile.getCarePhase()));
        response.put("diagnosisPeriodBand", value(profile.getDiagnosisPeriodBand()));
        response.put("diagnosisYear", profile.getDiagnosisYear() == null
                ? 0 : profile.getDiagnosisYear());
        response.put("facilityType", value(profile.getFacilityType()));
        response.put("fertilityInfoInterest", profile.getFertilityInfoInterest());
        response.put("healthConsentVersion", profile.getHealthConsentVersion());
        response.put("updatedAt", profile.getUpdatedAt());
        return response;
    }

    private Map<String, Object> checkin(HealthCheckin checkin) {
        return Map.of("checkinId", checkin.getCheckinId(),
                "checkinDate", checkin.getCheckinDate());
    }

    private String value(String value) {
        return value == null ? "" : value;
    }

    public record HealthProfileRequest(
            String cancerType,
            String carePhase,
            String diagnosisPeriodBand,
            Short diagnosisYear,
            String facilityType,
            Boolean fertilityInfoInterest,
            @NotBlank String healthConsentVersion) { }

    public record CheckinRequest(LocalDate checkinDate) { }

    public record StringValueRequest(@NotBlank String value) { }
}
