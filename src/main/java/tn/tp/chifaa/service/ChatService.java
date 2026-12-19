package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.tp.chifaa.entity.KBItem;
import tn.tp.chifaa.entity.Message;
import tn.tp.chifaa.entity.SafetyEvent;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ChatService {

    private final MessageService messageService;
    private final KBItemService kbItemService;
    private final SafetyEventService safetyEventService;

    @Value("${chifaa.safety.distress-keywords:}")
    private String distressKeywords;

    @Value("${chifaa.safety.resources:}")
    private String safetyResources;

    public ChatReply sendMessage(
            UUID userPid,
            UUID sessionId,
            String text,
            String language) {
        long start = System.nanoTime();
        Message userMessage = messageService.addUserMessage(
                userPid, sessionId, text, language);
        String normalized = text.toLowerCase(Locale.ROOT);

        if (containsConfiguredKeyword(normalized, distressKeywords)) {
            SafetyEvent event = safetyEventService.createEvent(
                    userPid, sessionId, "Distress keyword", "High");
            String response = safetyResources == null
                    || safetyResources.isBlank()
                    ? "I am concerned about your safety. Please contact your care team or local emergency services now."
                    : safetyResources;
            Message reply = messageService.addAssistantMessage(
                    userPid, sessionId, response, null, true, false, false,
                    elapsedMillis(start), kbVersion());
            return new ChatReply(userMessage, reply, null, event);
        }

        if (isDiagnosisOrDosageRequest(normalized)) {
            String response = "I cannot diagnose or recommend medication doses. Please ask your clinical care team.";
            Message reply = messageService.addAssistantMessage(
                    userPid, sessionId, response, null, false, false, false,
                    elapsedMillis(start), kbVersion());
            return new ChatReply(userMessage, reply, null, null);
        }

        List<KBItem> matches = kbItemService.searchContent(
                userPid, text, null, language);
        if (matches.isEmpty()) {
            String response = "I could not find an approved information sheet for that question. Please check the services directory or ask your care team.";
            Message reply = messageService.addAssistantMessage(
                    userPid, sessionId, response, null, false, false, false,
                    elapsedMillis(start), kbVersion());
            return new ChatReply(userMessage, reply, null, null);
        }

        KBItem item = matches.get(0);
        Message reply = messageService.addAssistantMessage(
                userPid, sessionId, item.getContentText(), item.getContentId(),
                false, false, false, elapsedMillis(start), kbVersion());
        return new ChatReply(userMessage, reply, item, null);
    }

    private boolean containsConfiguredKeyword(String text, String configured) {
        if (configured == null || configured.isBlank()) {
            return false;
        }
        return Arrays.stream(configured.split(","))
                .map(keyword -> keyword.trim().toLowerCase(Locale.ROOT))
                .filter(keyword -> !keyword.isEmpty())
                .anyMatch(text::contains);
    }

    private boolean isDiagnosisOrDosageRequest(String text) {
        return List.of("diagnose", "diagnosis", "what cancer do i have",
                        "dosage", "dose", "how much medicine", "posology")
                .stream().anyMatch(text::contains);
    }

    private Integer elapsedMillis(long start) {
        return (int) Math.min(Integer.MAX_VALUE,
                Duration.ofNanos(System.nanoTime() - start).toMillis());
    }

    private String kbVersion() {
        return "KB-" + LocalDate.now().toString().replace("-", "");
    }

    public record ChatReply(
            Message userMessage,
            Message assistantMessage,
            KBItem content,
            SafetyEvent safetyEvent) { }
}