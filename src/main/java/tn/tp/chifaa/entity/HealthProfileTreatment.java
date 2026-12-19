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
@Table(name = "health_profile_treatments")
@Getter
@Setter
@NoArgsConstructor
public class HealthProfileTreatment {

    @EmbeddedId
    private HealthProfileTreatmentId id;

    @MapsId("userPid")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_pid")
    private HealthProfile healthProfile;
}

