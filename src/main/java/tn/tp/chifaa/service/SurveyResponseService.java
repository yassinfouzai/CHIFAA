package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.Consent;
import tn.tp.chifaa.entity.SurveyResponse;
import tn.tp.chifaa.entity.User;

import tn.tp.chifaa.repository.ConsentRepository;
import tn.tp.chifaa.repository.SurveyResponseRepository;
import tn.tp.chifaa.repository.UserRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SurveyResponseService {

    private final SurveyResponseRepository surveyResponseRepository;
    private final UserRepository userRepository;
    private final ConsentRepository consentRepository;

    public SurveyResponse createResponse(
            UUID userPid,
            String consentId,
            String surveyWave,
            LocalDate surveyDate,
            String timeSinceDiagnosisBand,
            Double qualityOfLifeScore,
            Short chifaaSatisfaction,
            String openComments) {

        User user = userRepository.findById(userPid)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        Consent consent = consentRepository.findById(consentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Consent not found"));

        if (consent.getUser() == null
                || !consent.getUser().getUserPid().equals(userPid)) {
            throw new IllegalArgumentException("Consent does not belong to this user");
        }

        if (!"Survey".equals(consent.getConsentPurpose())
                || !"Given".equals(consent.getConsentStatus())) {
            throw new IllegalStateException("Active survey consent is required");
        }

        if (surveyWave == null || !surveyWave.matches("^W[0-9]+$")) {
            throw new IllegalArgumentException("Invalid survey wave");
        }

        if (surveyDate == null) {
            surveyDate = LocalDate.now();
        }

        if (chifaaSatisfaction != null
                && (chifaaSatisfaction < 1 || chifaaSatisfaction > 5)) {
            throw new IllegalArgumentException(
                    "Satisfaction must be between 1 and 5");
        }

        if (qualityOfLifeScore != null
                && (qualityOfLifeScore < 0 || qualityOfLifeScore > 100)) {
            throw new IllegalArgumentException(
                    "Quality of life score must be between 0 and 100");
        }

        SurveyResponse response = new SurveyResponse();

        response.setUser(user);
        response.setConsent(consent);
        response.setSurveyWave(surveyWave);
        response.setSurveyDate(surveyDate);
        response.setTimeSinceDiagnosisBand(timeSinceDiagnosisBand);
        response.setQualityOfLifeScore(
                qualityOfLifeScore == null ? null :
                        java.math.BigDecimal.valueOf(qualityOfLifeScore));
        response.setChifaaSatisfaction(chifaaSatisfaction);
        response.setOpenComments(openComments);

        return surveyResponseRepository.save(response);
    }

    @Transactional(readOnly = true)
    public List<SurveyResponse> getUserResponses(UUID userPid) {

        return surveyResponseRepository
                .findByUser_UserPidOrderBySurveyDateDesc(userPid);
    }

    @Transactional(readOnly = true)
    public SurveyResponse getResponseById(UUID userPid, UUID responseId) {

        SurveyResponse response = surveyResponseRepository.findById(responseId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Survey response not found"));

        if (!response.getUser().getUserPid().equals(userPid)) {
            throw new IllegalArgumentException(
                    "Survey response does not belong to this user");
        }

        return response;
    }
}
