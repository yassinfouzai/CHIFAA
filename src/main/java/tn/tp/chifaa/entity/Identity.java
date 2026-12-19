package tn.tp.chifaa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "identities")
@Getter
@Setter
@NoArgsConstructor
public class Identity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "identity_record_id", nullable = false, updatable = false)
    private UUID identityRecordId;

    // Owning side of the One-to-One relationship
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_pid", nullable = false, unique = true)
    private User user;

    @Column(name = "phone_number_enc", nullable = false, columnDefinition = "bytea")
    private byte[] phoneNumberEnc;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "phone_hash", nullable = false, unique = true, length = 64)
    private String phoneHash;

    @Column(name = "display_name_enc", columnDefinition = "bytea")
    private byte[] displayNameEnc;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now(ZoneOffset.UTC);
        }
    }
}
