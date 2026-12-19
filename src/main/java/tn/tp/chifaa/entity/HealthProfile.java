package tn.tp.chifaa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "health_profiles")
@Getter
@Setter
@NoArgsConstructor
public class HealthProfile {

    @Id
    @Column(name = "user_pid")
    private java.util.UUID userPid;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_pid")
    private User user;

    @Column(name = "cancer_type", length = 25)
    private String cancerType;

    @Column(name = "care_phase", length = 30)
    private String carePhase;

    @Column(name = "diagnosis_period_band", length = 10)
    private String diagnosisPeriodBand;

    @Column(name = "diagnosis_year")
    private Short diagnosisYear;

    @Column(name = "facility_type", length = 20)
    private String facilityType;

    @Column(name = "fertility_info_interest")
    private Boolean fertilityInfoInterest;

    @Column(name = "health_consent_version", nullable = false, length = 10)
    private String healthConsentVersion;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @OneToMany(mappedBy = "healthProfile", fetch = FetchType.LAZY)
    private List<HealthProfileTreatment> treatments = new ArrayList<>();

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }
}
