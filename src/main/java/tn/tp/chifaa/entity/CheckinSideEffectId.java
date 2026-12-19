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
public class CheckinSideEffectId implements Serializable {

    @Column(name = "checkin_id")
    private UUID checkinId;

    @Column(name = "side_effect", length = 25)
    private String sideEffect;
}
