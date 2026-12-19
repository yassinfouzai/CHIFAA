package tn.tp.chifaa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "organisations")
@Getter
@Setter
@NoArgsConstructor
public class Organisation {

    @Id
    @Column(name = "org_id", length = 7)
    private String orgId;

    @Column(name = "org_name", nullable = false, length = 200)
    private String orgName;

    @Column(name = "service_type", nullable = false, length = 30)
    private String serviceType;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "governorate", length = 5)
    private String governorate;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    @Column(columnDefinition = "TEXT")
    private String address;

    @Column(length = 20)
    private String cost;

    @Column(name = "verified_date", nullable = false)
    private LocalDate verifiedDate;

    @Column(name = "verification_method", length = 25)
    private String verificationMethod;

    @OneToMany(mappedBy = "organisation", fetch = FetchType.LAZY)
    private List<OrganisationLanguage> languages = new ArrayList<>();
}