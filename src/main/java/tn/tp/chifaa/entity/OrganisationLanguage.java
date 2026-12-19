package tn.tp.chifaa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Entity
@Table(name = "organisation_languages")
@Getter
@Setter
@NoArgsConstructor
public class OrganisationLanguage {

    @EmbeddedId
    private OrganisationLanguageId id;

    @MapsId("orgId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "org_id")
    private Organisation organisation;
}

