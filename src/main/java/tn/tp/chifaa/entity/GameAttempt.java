package tn.tp.chifaa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "game_attempts")
@Getter
@Setter
@NoArgsConstructor
public class GameAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "attempt_id")
    private UUID attemptId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_pid", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", nullable = false)
    private GameModule module;

    @Column(name = "attempt_number", nullable = false)
    private Short attemptNumber;

    @Column(name = "pre_score")
    private Short preScore;

    @Column(name = "quiz_score")
    private Short quizScore;

    @Column(name = "completion_status", nullable = false, length = 10)
    private String completionStatus;

    @Column(name = "completed_at")
    private OffsetDateTime completedAt;
}
