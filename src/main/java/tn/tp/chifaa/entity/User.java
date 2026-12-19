package tn.tp.chifaa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "user_pid", nullable = false, updatable = false)
    private UUID userPid;

    @Column(name = "age_band", nullable = false, length = 10)
    private String ageBand;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "governorate", nullable = false, length = 5)
    private String governorate;

    @Column(name = "preferred_language", nullable = false, length = 10)
    private String preferredLanguage;

    @Column(name = "access_channel", length = 10)
    private String accessChannel;

    @Column(name = "age_confirmed_18plus", nullable = false)
    private boolean ageConfirmed18plus;

    @Column(name = "registration_date", nullable = false)
    private LocalDate registrationDate;

    @Column(name = "last_active_date")
    private LocalDate lastActiveDate;

    // One user has one identity
    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY)
    private Identity identity;

    // One user can have multiple consents
    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<Consent> consents = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (registrationDate == null) {
            registrationDate = LocalDate.now();
        }
    }
}
