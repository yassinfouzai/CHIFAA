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
@Table(name = "checkin_side_effects")
@Getter
@Setter
@NoArgsConstructor
public class CheckinSideEffect {

    @EmbeddedId
    private CheckinSideEffectId id;

    @MapsId("checkinId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "checkin_id")
    private HealthCheckin checkin;
}

