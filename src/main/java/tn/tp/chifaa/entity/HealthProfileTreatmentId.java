package tn.tp.chifaa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class HealthProfileTreatmentId implements Serializable {

    @Column(name = "user_pid")
    private UUID userPid;

    @Column(name = "treatment_type", length = 20)
    private String treatmentType;
}
