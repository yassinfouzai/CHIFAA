package tn.tp.chifaa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.tp.chifaa.entity.SafetyEvent;

import java.util.List;
import java.util.UUID;

public interface SafetyEventRepository
        extends JpaRepository<SafetyEvent, UUID> {

    List<SafetyEvent> findByEventStatusOrderByFlaggedAtAsc(
            String eventStatus
    );

    List<SafetyEvent> findByUser_UserPidOrderByFlaggedAtDesc(
            UUID userPid
    );
}
