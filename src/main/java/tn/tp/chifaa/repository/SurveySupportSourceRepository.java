package tn.tp.chifaa.repository;

import tn.tp.chifaa.entity.SurveySupportSource;
import tn.tp.chifaa.entity.SurveySupportSourceId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SurveySupportSourceRepository
        extends JpaRepository<SurveySupportSource, SurveySupportSourceId> {

    List<SurveySupportSource> findBySurveyResponse_ResponseId(UUID responseId);
}