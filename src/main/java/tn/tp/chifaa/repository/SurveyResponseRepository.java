package tn.tp.chifaa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.tp.chifaa.entity.SurveyResponse;

import java.util.List;
import java.util.UUID;

@Repository
public interface SurveyResponseRepository
        extends JpaRepository<SurveyResponse, UUID> {

    List<SurveyResponse> findByUser_UserPidOrderBySurveyDateDesc(UUID userPid);
}