package tn.tp.chifaa.controller;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import tn.tp.chifaa.entity.ChatSession;
import tn.tp.chifaa.entity.Message;
import tn.tp.chifaa.service.AccessControlService;
import tn.tp.chifaa.service.ChatService;
import tn.tp.chifaa.service.ChatSessionService;
import tn.tp.chifaa.service.MessageService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users/{userPid}/chat-sessions")
public class ChatController {

    private final AccessControlService accessControlService;
    private final ChatSessionService sessionService;
    private final MessageService messageService;
    private final ChatService chatService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createSession(
            @PathVariable UUID userPid,
            @Valid @RequestBody CreateSessionRequest request,
            Authentication authentication) {
        requireOwner(authentication, userPid);
        return session(sessionService.createSession(userPid, request.channel()));
    }

    @GetMapping
    public List<Map<String, Object>> listSessions(
            @PathVariable UUID userPid, Authentication authentication) {
        requireOwner(authentication, userPid);
        return sessionService.getUserSessions(userPid).stream()
                .map(this::session).toList();
    }

    @PostMapping("/{sessionId}/messages")
    public Map<String, Object> sendMessage(
            @PathVariable UUID userPid,
            @PathVariable UUID sessionId,
            @Valid @RequestBody SendMessageRequest request,
            Authentication authentication) {
        requireOwner(authentication, userPid);
        ChatService.ChatReply reply = chatService.sendMessage(
                userPid, sessionId, request.text(), request.language());
        return Map.of(
                "userMessage", message(reply.userMessage()),
                "assistantMessage", message(reply.assistantMessage()),
                "contentId", reply.content() == null
                        ? "" : reply.content().getContentId(),
                "safetyEventId", reply.safetyEvent() == null
                        ? "" : reply.safetyEvent().getEventId().toString());
    }

    @GetMapping("/{sessionId}/messages")
    public List<Map<String, Object>> getMessages(
            @PathVariable UUID userPid,
            @PathVariable UUID sessionId,
            Authentication authentication) {
        requireOwner(authentication, userPid);
        return messageService.getSessionMessages(userPid, sessionId).stream()
                .map(this::message).toList();
    }

    @PatchMapping("/{sessionId}/messages/{messageId}/feedback")
    public Map<String, Object> rateMessage(
            @PathVariable UUID userPid,
            @PathVariable UUID sessionId,
            @PathVariable UUID messageId,
            @Valid @RequestBody FeedbackRequest request,
            Authentication authentication) {
        requireOwner(authentication, userPid);
        return message(messageService.rateAssistantMessage(
                userPid, sessionId, messageId, request.rating()));
    }

    @PostMapping("/{sessionId}/close")
    public Map<String, Object> closeSession(
            @PathVariable UUID userPid,
            @PathVariable UUID sessionId,
            Authentication authentication) {
        requireOwner(authentication, userPid);
        return session(sessionService.endSession(userPid, sessionId));
    }

    private void requireOwner(Authentication authentication, UUID userPid) {
        accessControlService.requireUser(authentication, userPid);
    }

    private Map<String, Object> session(ChatSession session) {
        return Map.of(
                "sessionId", session.getSessionId(),
                "channel", session.getChannel(),
                "startedAt", session.getStartedAt(),
                "endedAt", session.getEndedAt() == null
                        ? "" : session.getEndedAt());
    }

    private Map<String, Object> message(Message message) {
        return Map.ofEntries(
                Map.entry("messageId", message.getMessageId()),
                Map.entry("senderRole", message.getSenderRole()),
                Map.entry("timestamp", message.getMessageTimestamp()),
                Map.entry("text", message.getMessageText()),
                Map.entry("detectedLanguage",
                        message.getDetectedLanguage() == null
                                ? "" : message.getDetectedLanguage()),
                Map.entry("topicTag", message.getTopicTag() == null
                        ? "" : message.getTopicTag()),
                Map.entry("distressFlag", message.isDistressFlag()),
                Map.entry("rephraseFlag", message.isRephraseFlag()),
                Map.entry("errorFlag", message.isErrorFlag()),
                Map.entry("contentId", message.getContent() == null
                        ? "" : message.getContent().getContentId()),
                Map.entry("userFeedback", message.getUserFeedback() == null
                        ? 0 : message.getUserFeedback()));
    }

    public record CreateSessionRequest(
            @NotBlank @Size(max = 10) String channel) { }

    public record SendMessageRequest(
            @NotBlank @Size(max = 5000) String text,
            @Size(max = 10) String language) { }

    public record FeedbackRequest(short rating) { }
}
