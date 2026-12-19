package tn.tp.chifaa.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tn.tp.chifaa.entity.GameAttempt;
import tn.tp.chifaa.entity.GameModule;
import tn.tp.chifaa.entity.SurveyResponse;
import tn.tp.chifaa.service.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class GameSurveyController {

    private final AccessControlService accessControlService;
    private final GameModuleService gameModuleService;
    private final GameAttemptService gameAttemptService;
    private final SurveyService surveyService;

    @GetMapping("/api/game-modules")
    public List<Map<String, Object>> modules() {
        return gameModuleService.getActiveModules().stream()
                .map(this::module).toList();
    }

    @PostMapping("/api/users/{userPid}/game-attempts")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> startAttempt(
            @PathVariable UUID userPid,
            @Valid @RequestBody StartAttemptRequest request,
            Authentication authentication) {
        accessControlService.requireUser(authentication, userPid);
        return attempt(gameAttemptService.createAttempt(
                userPid, request.moduleId(), request.preScore()));
    }

    @GetMapping("/api/users/{userPid}/game-attempts")
    public List<Map<String, Object>> attempts(
            @PathVariable UUID userPid, Authentication authentication) {
        accessControlService.requireUser(authentication, userPid);
        return gameAttemptService.getUserAttempts(userPid).stream()
                .map(this::attempt).toList();
    }

    @PostMapping("/api/users/{userPid}/game-attempts/{attemptId}/complete")
    public Map<String, Object> completeAttempt(
            @PathVariable UUID userPid,
            @PathVariable UUID attemptId,
            @Valid @RequestBody CompleteAttemptRequest request,
            Authentication authentication) {
        accessControlService.requireUser(authentication, userPid);
        return attempt(gameAttemptService.completeAttempt(
                userPid, attemptId, request.quizScore()));
    }

    @PostMapping("/api/backoffice/game-modules")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('Content team', 'Admin')")
    public Map<String, Object> createModule(
            @Valid @RequestBody ModuleRequest request) {
        GameModule module = new GameModule();
        module.setModuleId(request.moduleId());
        module.setTitle(request.title());
        module.setTopic(request.topic());
        return module(gameModuleService.createModule(module));
    }

    @PostMapping("/api/users/{userPid}/surveys")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createSurvey(
            @PathVariable UUID userPid,
            @Valid @RequestBody SurveyRequest request,
            Authentication authentication) {
        accessControlService.requireUser(authentication, userPid);
        SurveyResponse response = surveyService.createResponse(
                userPid, request.consentId(), request.surveyWave(),
                request.surveyDate(), request.timeSinceDiagnosisBand(),
                request.qualityOfLifeScore(), request.satisfaction(),
                request.openComments());
        return Map.of("responseId", response.getResponseId(),
                "surveyWave", response.getSurveyWave(),
                "surveyDate", response.getSurveyDate());
    }

    @GetMapping("/api/users/{userPid}/surveys")
    public List<Map<String, Object>> surveys(
            @PathVariable UUID userPid, Authentication authentication) {
        accessControlService.requireUser(authentication, userPid);
        return surveyService.getResponses(userPid).stream()
                .map(response -> Map.<String, Object>of(
                        "responseId", response.getResponseId(),
                        "surveyWave", response.getSurveyWave(),
                        "surveyDate", response.getSurveyDate(),
                        "satisfaction", response.getChifaaSatisfaction() == null
                                ? 0 : response.getChifaaSatisfaction(),
                        "openComments", response.getOpenComments() == null
                                ? "" : response.getOpenComments()))
                .toList();
    }

    @PostMapping("/api/users/{userPid}/surveys/{responseId}/unmet-needs")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> addNeed(
            @PathVariable UUID userPid,
            @PathVariable UUID responseId,
            @Valid @RequestBody ValueRequest request,
            Authentication authentication) {
        accessControlService.requireUser(authentication, userPid);
        surveyService.addNeed(userPid, responseId, request.value());
        return Map.of("need", request.value());
    }

    @PostMapping("/api/users/{userPid}/surveys/{responseId}/support-sources")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> addSupport(
            @PathVariable UUID userPid,
            @PathVariable UUID responseId,
            @Valid @RequestBody ValueRequest request,
            Authentication authentication) {
        accessControlService.requireUser(authentication, userPid);
        surveyService.addSupportSource(userPid, responseId, request.value());
        return Map.of("source", request.value());
    }

    private Map<String, Object> module(GameModule module) {
        return Map.of("moduleId", module.getModuleId(),
                "title", module.getTitle(), "topic", module.getTopic());
    }

    private Map<String, Object> attempt(GameAttempt attempt) {
        return Map.of(
                "attemptId", attempt.getAttemptId(),
                "moduleId", attempt.getModule().getModuleId(),
                "attemptNumber", attempt.getAttemptNumber(),
                "preScore", attempt.getPreScore() == null
                        ? 0 : attempt.getPreScore(),
                "quizScore", attempt.getQuizScore() == null
                        ? 0 : attempt.getQuizScore(),
                "completionStatus", attempt.getCompletionStatus(),
                "completedAt", attempt.getCompletedAt() == null
                        ? "" : attempt.getCompletedAt());
    }

    public record StartAttemptRequest(@NotBlank String moduleId,
                                      Short preScore) { }
    public record CompleteAttemptRequest(Short quizScore) { }
    public record ModuleRequest(@NotBlank String moduleId,
                                @NotBlank String title,
                                @NotBlank String topic) { }
    public record SurveyRequest(
            @NotBlank String consentId,
            @NotBlank String surveyWave,
            LocalDate surveyDate,
            String timeSinceDiagnosisBand,
            Double qualityOfLifeScore,
            Short satisfaction,
            String openComments) { }
    public record ValueRequest(@NotBlank String value) { }
}
