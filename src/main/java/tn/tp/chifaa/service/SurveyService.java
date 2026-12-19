package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.tp.chifaa.entity.SurveyResponse;
import tn.tp.chifaa.entity.SurveySupportSource;
import tn.tp.chifaa.entity.SurveyUnmetNeed;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SurveyService {

    private final ConsentService consentService;
    private final SurveyResponseService responseService;
    private final SurveyUnmetNeedService unmetNeedService;
    private final SurveySupportSourceService supportSourceService;

    public SurveyResponse createResponse(
            UUID userPid,
            String consentId,
            String surveyWave,
            LocalDate surveyDate,
            String timeSinceDiagnosisBand,
            Double qualityOfLifeScore,
            Short satisfaction,
            String openComments) {
        if (!consentService.hasActiveConsent(userPid, "Survey")) {
            throw new IllegalStateException(
                    "Active survey consent is required");
        }
        return responseService.createResponse(userPid, consentId, surveyWave,
                surveyDate, timeSinceDiagnosisBand, qualityOfLifeScore,
                satisfaction, openComments);
    }

    @Transactional(readOnly = true)
    public List<SurveyResponse> getResponses(UUID userPid) {
        if (!consentService.hasActiveConsent(userPid, "Survey")) {
            throw new IllegalStateException(
                    "Active survey consent is required");
        }
        return responseService.getUserResponses(userPid);
    }

    public SurveyUnmetNeed addNeed(
            UUID userPid, UUID responseId, String need) {
        requireSurveyConsent(userPid);
        return unmetNeedService.addNeed(userPid, responseId, need);
    }

    @Transactional(readOnly = true)
    public List<SurveyUnmetNeed> getNeeds(UUID userPid, UUID responseId) {
        requireSurveyConsent(userPid);
        return unmetNeedService.getResponseNeeds(userPid, responseId);
    }

    public void removeNeed(UUID userPid, UUID responseId, String need) {
        requireSurveyConsent(userPid);
        unmetNeedService.removeNeed(userPid, responseId, need);
    }

    public SurveySupportSource addSupportSource(
            UUID userPid, UUID responseId, String source) {
        requireSurveyConsent(userPid);
        return supportSourceService.addSupportSource(
                userPid, responseId, source);
    }

    @Transactional(readOnly = true)
    public List<SurveySupportSource> getSupportSources(
            UUID userPid, UUID responseId) {
        requireSurveyConsent(userPid);
        return supportSourceService.getSupportSources(userPid, responseId);
    }

    public void removeSupportSource(
            UUID userPid, UUID responseId, String source) {
        requireSurveyConsent(userPid);
        supportSourceService.removeSupportSource(
                userPid, responseId, source);
    }

    private void requireSurveyConsent(UUID userPid) {
        if (!consentService.hasActiveConsent(userPid, "Survey")) {
            throw new IllegalStateException(
                    "Active survey consent is required");
        }
    }
}