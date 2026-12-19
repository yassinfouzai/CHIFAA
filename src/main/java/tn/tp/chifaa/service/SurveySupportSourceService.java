package tn.tp.chifaa.service;

import tn.tp.chifaa.entity.SurveyResponse;
import tn.tp.chifaa.entity.SurveySupportSource;
import tn.tp.chifaa.entity.SurveySupportSourceId;
import tn.tp.chifaa.repository.SurveySupportSourceRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SurveySupportSourceService {

    private final SurveySupportSourceRepository supportSourceRepository;
    private final SurveyResponseService surveyResponseService;

    private static final List<String> ALLOWED_SOURCES = List.of(
            "Family",
            "Peers",
            "Association",
            "Clinician",
            "Online",
            "CHIFAA"
    );

    // Add a support source to a survey response
    public SurveySupportSource addSupportSource(UUID userPid,
                                                UUID responseId,
                                                String source) {

        SurveyResponse response =
                surveyResponseService.getResponseById(userPid, responseId);

        if (source == null || !ALLOWED_SOURCES.contains(source)) {
            throw new IllegalArgumentException("Invalid support source.");
        }

        SurveySupportSourceId id =
                new SurveySupportSourceId(responseId, source);

        if (supportSourceRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "This support source has already been added."
            );
        }

        SurveySupportSource supportSource = new SurveySupportSource();
        supportSource.setId(id);
        supportSource.setSurveyResponse(response);

        return supportSourceRepository.save(supportSource);
    }

    // Get all support sources for a user's survey response
    @Transactional(readOnly = true)
    public List<SurveySupportSource> getSupportSources(UUID userPid,
                                                       UUID responseId) {

        surveyResponseService.getResponseById(userPid, responseId);

        return supportSourceRepository
                .findBySurveyResponse_ResponseId(responseId);
    }

    // Remove a support source from a survey response
    public void removeSupportSource(UUID userPid,
                                    UUID responseId,
                                    String source) {

        surveyResponseService.getResponseById(userPid, responseId);

        SurveySupportSourceId id =
                new SurveySupportSourceId(responseId, source);

        if (!supportSourceRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "Support source not found."
            );
        }

        supportSourceRepository.deleteById(id);
    }
}