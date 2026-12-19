package tn.tp.chifaa.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import tn.tp.chifaa.entity.Message;
import tn.tp.chifaa.entity.SafetyEvent;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock
    private MessageService messageService;

    @Mock
    private KBItemService kbItemService;

    @Mock
    private SafetyEventService safetyEventService;

    @InjectMocks
    private ChatService chatService;

    @Test
    void distressKeywordCreatesSafetyEventAndReturnsConfiguredResource() {
        UUID userId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();
        ReflectionTestUtils.setField(chatService, "distressKeywords", "help");
        ReflectionTestUtils.setField(chatService, "safetyResources",
                "CHIFAA-approved support instructions");
        when(messageService.addUserMessage(
                userId, sessionId, "please help", "French"))
                .thenReturn(new Message());
        when(safetyEventService.createEvent(userId, sessionId,
                "Distress keyword", "High")).thenReturn(new SafetyEvent());
        when(messageService.addAssistantMessage(any(), any(), any(),
                isNull(), eq(true), eq(false), eq(false), anyInt(), anyString()))
                .thenAnswer(invocation -> {
                    Message message = new Message();
                    message.setMessageText(invocation.getArgument(2));
                    return message;
                });

        ChatService.ChatReply reply = chatService.sendMessage(
                userId, sessionId, "please help", "French");

        assertTrue(reply.assistantMessage().getMessageText()
                .contains("CHIFAA-approved"));
        verify(safetyEventService).createEvent(userId, sessionId,
                "Distress keyword", "High");
        verifyNoInteractions(kbItemService);
    }

    @Test
    void missingKnowledgeMatchDoesNotInventMedicalAdvice() {
        UUID userId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();
        when(messageService.addUserMessage(
                userId, sessionId, "where can I find support?", "French"))
                .thenReturn(new Message());
        when(kbItemService.searchContent(
                userId, "where can I find support?", null, "French"))
                .thenReturn(List.of());
        when(messageService.addAssistantMessage(any(), any(), any(),
                isNull(), eq(false), eq(false), eq(false), anyInt(), anyString()))
                .thenAnswer(invocation -> {
                    Message message = new Message();
                    message.setMessageText(invocation.getArgument(2));
                    return message;
                });

        ChatService.ChatReply reply = chatService.sendMessage(
                userId, sessionId, "where can I find support?", "French");

        assertTrue(reply.assistantMessage().getMessageText()
                .contains("could not find an approved"));
        verifyNoInteractions(safetyEventService);
    }
}
