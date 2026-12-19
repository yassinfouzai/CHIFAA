package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.GameAttempt;
import tn.tp.chifaa.entity.GameModule;
import tn.tp.chifaa.entity.User;

import tn.tp.chifaa.repository.GameAttemptRepository;
import tn.tp.chifaa.repository.GameModuleRepository;
import tn.tp.chifaa.repository.UserRepository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class GameAttemptService {

    private final GameAttemptRepository gameAttemptRepository;
    private final GameModuleRepository gameModuleRepository;
    private final UserRepository userRepository;

    public GameAttempt createAttempt(
            UUID userPid,
            String moduleId,
            Short preScore) {

        User user = userRepository.findById(userPid)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        GameModule module = gameModuleRepository.findById(moduleId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Game module not found"));

        if (!module.isActive()) {
            throw new IllegalStateException("Game module is inactive");
        }

        if (preScore != null && (preScore < 0 || preScore > 100)) {
            throw new IllegalArgumentException("Pre-score must be between 0 and 100");
        }

        List<GameAttempt> attempts =
                gameAttemptRepository
                        .findByUser_UserPidAndModule_ModuleIdOrderByAttemptNumberDesc(
                                userPid, moduleId);

        short nextAttemptNumber = attempts.isEmpty()
                ? (short) 1
                : (short) (attempts.get(0).getAttemptNumber() + 1);

        GameAttempt attempt = new GameAttempt();

        attempt.setUser(user);
        attempt.setModule(module);
        attempt.setAttemptNumber(nextAttemptNumber);
        attempt.setPreScore(preScore);
        attempt.setCompletionStatus("Started");

        return gameAttemptRepository.save(attempt);
    }

    public GameAttempt completeAttempt(
            UUID userPid,
            UUID attemptId,
            Short quizScore) {

        GameAttempt attempt = getAttemptById(userPid, attemptId);

        if ("Completed".equals(attempt.getCompletionStatus())) {
            throw new IllegalStateException("Attempt is already completed");
        }

        if (quizScore != null && (quizScore < 0 || quizScore > 100)) {
            throw new IllegalArgumentException("Quiz score must be between 0 and 100");
        }

        attempt.setQuizScore(quizScore);
        attempt.setCompletionStatus("Completed");
        attempt.setCompletedAt(OffsetDateTime.now(ZoneOffset.UTC));

        return gameAttemptRepository.save(attempt);
    }

    @Transactional(readOnly = true)
    public List<GameAttempt> getUserAttempts(UUID userPid) {

        return gameAttemptRepository
                .findByUser_UserPidOrderByAttemptNumberDesc(userPid);
    }

    @Transactional(readOnly = true)
    public List<GameAttempt> getModuleAttempts(
            UUID userPid,
            String moduleId) {

        return gameAttemptRepository
                .findByUser_UserPidAndModule_ModuleIdOrderByAttemptNumberDesc(
                        userPid, moduleId);
    }

    @Transactional(readOnly = true)
    public GameAttempt getAttemptById(UUID userPid, UUID attemptId) {

        GameAttempt attempt = gameAttemptRepository.findById(attemptId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Attempt not found"));

        if (!attempt.getUser().getUserPid().equals(userPid)) {
            throw new IllegalArgumentException("Attempt does not belong to this user");
        }

        return attempt;
    }
}
