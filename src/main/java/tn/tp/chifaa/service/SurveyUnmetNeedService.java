package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.SurveyResponse;
import tn.tp.chifaa.entity.SurveyUnmetNeed;
import tn.tp.chifaa.entity.SurveyUnmetNeedId;

import tn.tp.chifaa.repository.SurveyUnmetNeedRepository;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SurveyUnmetNeedService {

    private final SurveyUnmetNeedRepository unmetNeedRepository;
    private final SurveyResponseService surveyResponseService;

    private static final Set<String> VALID_NEEDS = Set.of(
            "Information",
            "Emotional",
            "Financial",
            "Legal",
            "Fertility",
            "Practical",
            "Other"
    );

    public SurveyUnmetNeed addNeed(
            UUID userPid,
            UUID responseId,
            String need) {

        if (need == null || !VALID_NEEDS.contains(need)) {
            throw new IllegalArgumentException("Invalid unmet need");
        }

        SurveyResponse response =
                surveyResponseService.getResponseById(userPid, responseId);

        SurveyUnmetNeedId id =
                new SurveyUnmetNeedId(responseId, need);

        if (unmetNeedRepository.existsById(id)) {
            throw new IllegalArgumentException("Need already exists");
        }

        SurveyUnmetNeed unmetNeed = new SurveyUnmetNeed();

        unmetNeed.setId(new SurveyUnmetNeedId(responseId, need));
        unmetNeed.setSurveyResponse(response);

        return unmetNeedRepository.save(unmetNeed);
    }

    @Transactional(readOnly = true)
    public List<SurveyUnmetNeed> getResponseNeeds(
            UUID userPid,
            UUID responseId) {

        surveyResponseService.getResponseById(userPid, responseId);

        return unmetNeedRepository
                .findBySurveyResponse_ResponseId(responseId);
    }

    public void removeNeed(
            UUID userPid,
            UUID responseId,
            String need) {

        surveyResponseService.getResponseById(userPid, responseId);

        SurveyUnmetNeedId id =
                new SurveyUnmetNeedId(responseId, need);

        if (!unmetNeedRepository.existsById(id)) {
            throw new IllegalArgumentException("Need not found");
        }

        unmetNeedRepository.deleteById(id);
    }
}
