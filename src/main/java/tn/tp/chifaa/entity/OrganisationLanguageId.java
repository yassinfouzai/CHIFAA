package tn.tp.chifaa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class OrganisationLanguageId implements Serializable {

    @Column(name = "org_id", length = 7)
    private String orgId;

    @Column(length = 10)
    private String language;
}
