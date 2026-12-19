package tn.tp.chifaa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Entity
@Table(name = "consents")
@Getter
@Setter
@NoArgsConstructor
public class Consent {

    @Id
    @Column(name = "consent_id", length = 8)
    private String consentId;

    // Owning side of the Many-to-One relationship
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_pid")
    private User user;

    @Column(name = "consent_purpose", nullable = false, length = 25)
    private String consentPurpose;

    @Column(name = "consent_version", nullable = false, length = 10)
    private String consentVersion;

    @Column(name = "consent_status", nullable = false, length = 10)
    private String consentStatus;

    @Column(name = "given_at", nullable = false)
    private OffsetDateTime givenAt;

    @Column(name = "withdrawn_at")
    private OffsetDateTime withdrawnAt;

    @Column(name = "capture_method", nullable = false, length = 20)
    private String captureMethod;
}
