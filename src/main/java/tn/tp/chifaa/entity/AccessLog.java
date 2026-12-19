package tn.tp.chifaa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(name = "access_log")
@Getter
@Setter
@NoArgsConstructor
public class AccessLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "log_id")
    private UUID logId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id", nullable = false)
    private Staff staff;

    @Column(name = "table_name", nullable = false, length = 50)
    private String tableName;

    @Column(name = "record_ref", nullable = false, length = 50)
    private String recordRef;

    @Column(nullable = false, length = 10)
    private String action;

    @Column(name = "accessed_at", nullable = false)
    private OffsetDateTime accessedAt;

    @Column(nullable = false, length = 20)
    private String purpose;

    @PrePersist
    protected void onCreate() {
        if (accessedAt == null) {
            accessedAt = OffsetDateTime.now(ZoneOffset.UTC);
        }
    }
}
