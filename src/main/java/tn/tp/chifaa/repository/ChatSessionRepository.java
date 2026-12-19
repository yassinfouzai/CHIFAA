package tn.tp.chifaa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.tp.chifaa.entity.ChatSession;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChatSessionRepository
        extends JpaRepository<ChatSession, UUID> {

    List<ChatSession> findByUser_UserPidOrderByStartedAtDesc(
            UUID userPid
    );

    Optional<ChatSession> findBySessionIdAndUser_UserPid(
            UUID sessionId,
            UUID userPid
    );
}
