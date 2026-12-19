package tn.tp.chifaa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "kb_items")
@Getter
@Setter
@NoArgsConstructor
public class KBItem {

    @Id
    @Column(name = "content_id", length = 7)
    private String contentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clinical_reviewer")
    private Staff clinicalReviewer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "superseded_by")
    private KBItem supersededBy;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 50)
    private String topic;

    @Column(name = "content_text", nullable = false, columnDefinition = "TEXT")
    private String contentText;

    @Column(nullable = false, length = 10)
    private String language;

    @Column(name = "source_type", nullable = false, length = 25)
    private String sourceType;

    @Column(name = "source_reference", nullable = false, columnDefinition = "TEXT")
    private String sourceReference;

    @Column(name = "evidence_level", length = 20)
    private String evidenceLevel;

    @Column(name = "local_applicability", length = 20)
    private String localApplicability;

    @Column(name = "content_version", nullable = false, length = 10)
    private String contentVersion;

    @Column(name = "approval_status", nullable = false, length = 20)
    private String approvalStatus = "Draft";

    @Column(name = "review_date")
    private LocalDate reviewDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "is_fictional", nullable = false)
    private boolean fictional = true;
}
