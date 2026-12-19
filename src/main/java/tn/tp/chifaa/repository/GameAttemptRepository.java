package tn.tp.chifaa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.tp.chifaa.entity.GameAttempt;

import java.util.List;
import java.util.UUID;

@Repository
public interface GameAttemptRepository
        extends JpaRepository<GameAttempt, UUID> {

    List<GameAttempt> findByUser_UserPidOrderByAttemptNumberDesc(UUID userPid);

    List<GameAttempt> findByUser_UserPidAndModule_ModuleIdOrderByAttemptNumberDesc(
            UUID userPid, String moduleId);

    boolean existsByUser_UserPidAndModule_ModuleIdAndAttemptNumber(
            UUID userPid, String moduleId, Short attemptNumber);
}