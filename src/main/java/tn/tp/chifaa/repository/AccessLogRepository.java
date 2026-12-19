package tn.tp.chifaa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.tp.chifaa.entity.AccessLog;

import java.util.List;
import java.util.UUID;

public interface AccessLogRepository
        extends JpaRepository<AccessLog, UUID> {

    List<AccessLog> findByStaff_StaffIdOrderByAccessedAtDesc(
            String staffId
    );

    List<AccessLog> findAllByOrderByAccessedAtDesc();
}
