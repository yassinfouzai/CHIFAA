package tn.tp.chifaa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "health_checkins")
@Getter
@Setter
@NoArgsConstructor
public class HealthCheckin {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "checkin_id")
    private UUID checkinId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_pid", nullable = false)
    private User user;

    @Column(name = "checkin_date", nullable = false)
    private LocalDate checkinDate;

    @OneToMany(mappedBy = "checkin", fetch = FetchType.LAZY)
    private List<CheckinSideEffect> sideEffects = new ArrayList<>();
}
