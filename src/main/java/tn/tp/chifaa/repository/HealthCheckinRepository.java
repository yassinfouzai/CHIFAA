package tn.tp.chifaa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.tp.chifaa.entity.HealthCheckin;

import java.util.List;
import java.util.UUID;

public interface HealthCheckinRepository
        extends JpaRepository<HealthCheckin, UUID> {

    List<HealthCheckin> findByUser_UserPidOrderByCheckinDateDesc(
            UUID userPid
    );

    boolean existsByUser_UserPidAndCheckinDate(
            UUID userPid,
            java.time.LocalDate checkinDate
    );
}
