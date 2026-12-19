package tn.tp.chifaa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tn.tp.chifaa.entity.SurveyUnmetNeed;
import tn.tp.chifaa.entity.SurveyUnmetNeedId;

import java.util.List;
import java.util.UUID;

@Repository
public interface SurveyUnmetNeedRepository
        extends JpaRepository<SurveyUnmetNeed, SurveyUnmetNeedId> {

    List<SurveyUnmetNeed> findBySurveyResponse_ResponseId(UUID responseId);
}