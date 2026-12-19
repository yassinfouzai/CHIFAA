package tn.tp.chifaa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "survey_responses")
@Getter
@Setter
@NoArgsConstructor
public class SurveyResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "response_id")
    private UUID responseId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_pid", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consent_id", nullable = false)
    private Consent consent;

    @Column(name = "survey_wave", nullable = false, length = 5)
    private String surveyWave;

    @Column(name = "survey_date", nullable = false)
    private LocalDate surveyDate;

    @Column(name = "time_since_diagnosis_band", length = 10)
    private String timeSinceDiagnosisBand;

    @Column(name = "quality_of_life_score", precision = 5, scale = 2)
    private BigDecimal qualityOfLifeScore;

    @Column(name = "chifaa_satisfaction")
    private Short chifaaSatisfaction;

    @Column(name = "open_comments", columnDefinition = "TEXT")
    private String openComments;

    @OneToMany(mappedBy = "surveyResponse", fetch = FetchType.LAZY)
    private List<SurveyUnmetNeed> unmetNeeds = new ArrayList<>();

    @OneToMany(mappedBy = "surveyResponse", fetch = FetchType.LAZY)
    private List<SurveySupportSource> supportSources = new ArrayList<>();
}
