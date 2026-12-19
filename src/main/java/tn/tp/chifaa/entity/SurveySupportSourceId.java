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
public class SurveySupportSourceId implements Serializable {

    @Column(name = "response_id")
    private UUID responseId;

    @Column(length = 15)
    private String source;
}