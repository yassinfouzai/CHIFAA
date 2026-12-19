package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.ChatSession;
import tn.tp.chifaa.entity.KBItem;
import tn.tp.chifaa.entity.Message;
import tn.tp.chifaa.repository.KBItemRepository;
import tn.tp.chifaa.repository.MessageRepository;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class MessageService {

    private final MessageRepository messageRepository;
    private final ChatSessionService chatSessionService;
    private final KBItemRepository kbItemRepository;

    private static final Set<String> ALLOWED_LANGUAGES = Set.of(
            "Darija", "French", "MSA", "Mixed"
    );

    public Message addUserMessage(
            UUID userPid,
            UUID sessionId,
            String messageText,
            String detectedLanguage) {

        validateMessage(messageText);
        validateLanguage(detectedLanguage);

        ChatSession session =
                chatSessionService.getSessionById(userPid, sessionId);

        verifySessionIsActive(session);

        Message message = new Message();
        message.setSession(session);
        message.setSenderRole("User");
        message.setMessageTimestamp(OffsetDateTime.now(ZoneOffset.UTC));
        message.setMessageText(messageText.trim());
        message.setDetectedLanguage(detectedLanguage);
        message.setDistressFlag(false);
        message.setRephraseFlag(false);
        message.setErrorFlag(false);

        return messageRepository.save(message);
    }

    public Message addAssistantMessage(
            UUID userPid,
            UUID sessionId,
            String messageText,
            String contentId,
            boolean distressFlag,
            boolean rephraseFlag,
            boolean errorFlag,
            Integer responseLatencyMs,
            String kbVersion) {

        validateMessage(messageText);
        validateResponseLatency(responseLatencyMs);
        validateKbVersion(kbVersion);

        ChatSession session =
                chatSessionService.getSessionById(userPid, sessionId);

        verifySessionIsActive(session);

        Message message = new Message();
        message.setSession(session);
        message.setSenderRole("AI");
        message.setMessageTimestamp(OffsetDateTime.now(ZoneOffset.UTC));
        message.setMessageText(messageText.trim());
        message.setDistressFlag(distressFlag);
        message.setRephraseFlag(rephraseFlag);
        message.setErrorFlag(errorFlag);
        message.setResponseLatencyMs(responseLatencyMs);
        message.setKbVersion(kbVersion);

        if (contentId != null) {

            KBItem content = kbItemRepository.findById(contentId)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Knowledge base content not found"
                            )
                    );

            validateKnowledgeBaseContent(content);

            message.setContent(content);
        }

        return messageRepository.save(message);
    }

    @Transactional(readOnly = true)
    public List<Message> getSessionMessages(
            UUID userPid,
            UUID sessionId) {

        ChatSession session =
                chatSessionService.getSessionById(userPid, sessionId);

        return messageRepository
                .findBySession_SessionIdOrderByMessageTimestampAsc(
                        session.getSessionId()
                );
    }

    public Message rateAssistantMessage(
            UUID userPid,
            UUID sessionId,
            UUID messageId,
            short rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException(
                    "Feedback rating must be between 1 and 5");
        }
        ChatSession session =
                chatSessionService.getSessionById(userPid, sessionId);
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Message not found"));
        if (!message.getSession().getSessionId().equals(session.getSessionId())
                || !"AI".equals(message.getSenderRole())) {
            throw new IllegalArgumentException(
                    "Feedback can be added only to an assistant response in this chat");
        }
        message.setUserFeedback(rating);
        return messageRepository.save(message);
    }

    private void validateMessage(String messageText) {

        if (messageText == null || messageText.isBlank()) {
            throw new IllegalArgumentException(
                    "Message cannot be empty"
            );
        }
    }

    private void validateLanguage(String language) {

        if (language != null && !ALLOWED_LANGUAGES.contains(language)) {
            throw new IllegalArgumentException(
                    "Invalid detected language"
            );
        }
    }

    private void validateResponseLatency(Integer latency) {

        if (latency != null && latency < 0) {
            throw new IllegalArgumentException(
                    "Response latency cannot be negative"
            );
        }
    }

    private void validateKbVersion(String kbVersion) {

        if (kbVersion != null &&
                !kbVersion.matches("^KB-[0-9]{8}$")) {

            throw new IllegalArgumentException(
                    "Invalid knowledge base version format"
            );
        }
    }

    private void validateKnowledgeBaseContent(KBItem content) {

        if (!"Clinically approved".equals(
                content.getApprovalStatus())) {

            throw new IllegalArgumentException(
                    "Only clinically approved content can be referenced"
            );
        }

        if (content.getExpiryDate() != null &&
                content.getExpiryDate().isBefore(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Knowledge base content has expired"
            );
        }
    }

    private void verifySessionIsActive(ChatSession session) {

        if (session.getEndedAt() != null) {
            throw new IllegalStateException(
                    "Cannot send messages to an ended conversation"
            );
        }
    }
}
