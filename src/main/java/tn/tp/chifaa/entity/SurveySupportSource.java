package tn.tp.chifaa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "survey_support_sources")
@Getter
@Setter
@NoArgsConstructor
public class SurveySupportSource {

    @EmbeddedId
    private SurveySupportSourceId id;

    @MapsId("responseId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "response_id")
    private SurveyResponse surveyResponse;
}

