package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.ChatSession;
import tn.tp.chifaa.entity.User;
import tn.tp.chifaa.repository.ChatSessionRepository;
import tn.tp.chifaa.repository.UserRepository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ChatSessionService {

    private final ChatSessionRepository chatSessionRepository;
    private final UserRepository userRepository;
    private final ConsentService consentService;

    private void verifyServiceConsent(UUID userPid) {
        if (!consentService.hasActiveConsent(userPid, "Service use")) {
            throw new IllegalStateException(
                    "Active service-use consent is required"
            );
        }
    }

    public ChatSession createSession(
            UUID userPid,
            String channel) {

        verifyServiceConsent(userPid);

        if (channel == null || channel.isBlank()
                || channel.length() > 10) {
            throw new IllegalArgumentException(
                    "Invalid conversation channel"
            );
        }

        User user = userRepository.findById(userPid)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        ChatSession session = new ChatSession();
        session.setUser(user);
        session.setChannel(channel);
        session.setStartedAt(OffsetDateTime.now(ZoneOffset.UTC));

        return chatSessionRepository.save(session);
    }

    @Transactional(readOnly = true)
    public List<ChatSession> getUserSessions(UUID userPid) {

        verifyServiceConsent(userPid);

        return chatSessionRepository
                .findByUser_UserPidOrderByStartedAtDesc(userPid);
    }

    @Transactional(readOnly = true)
    public ChatSession getSessionById(
            UUID userPid,
            UUID sessionId) {

        verifyServiceConsent(userPid);

        return chatSessionRepository
                .findBySessionIdAndUser_UserPid(sessionId, userPid)
                .orElseThrow(() ->
                        new IllegalArgumentException("Chat session not found")
                );
    }

    public ChatSession endSession(
            UUID userPid,
            UUID sessionId) {

        ChatSession session = getSessionById(userPid, sessionId);

        if (session.getEndedAt() != null) {
            throw new IllegalStateException(
                    "This chat session has already ended"
            );
        }

        session.setEndedAt(OffsetDateTime.now(ZoneOffset.UTC));

        return chatSessionRepository.save(session);
    }
}
