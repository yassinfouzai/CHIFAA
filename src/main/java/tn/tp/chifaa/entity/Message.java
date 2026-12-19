package tn.tp.chifaa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "messages")
@Getter
@Setter
@NoArgsConstructor
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "message_id")
    private UUID messageId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private ChatSession session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "content_id")
    private KBItem content;

    @Column(name = "sender_role", nullable = false, length = 15)
    private String senderRole;

    @Column(name = "message_timestamp", nullable = false)
    private OffsetDateTime messageTimestamp;

    @Column(name = "message_text", nullable = false, columnDefinition = "TEXT")
    private String messageText;

    @Column(name = "detected_language", length = 10)
    private String detectedLanguage;

    @Column(name = "topic_tag", length = 50)
    private String topicTag;

    @Column(name = "distress_flag", nullable = false)
    private boolean distressFlag;

    @Column(name = "rephrase_flag", nullable = false)
    private boolean rephraseFlag;

    @Column(name = "error_flag", nullable = false)
    private boolean errorFlag;

    @Column(name = "response_latency_ms")
    private Integer responseLatencyMs;

    @Column(name = "kb_version", length = 12)
    private String kbVersion;

    @Column(name = "user_feedback")
    private Short userFeedback;
}
