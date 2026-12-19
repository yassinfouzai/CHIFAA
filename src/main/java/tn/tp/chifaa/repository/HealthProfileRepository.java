package tn.tp.chifaa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.tp.chifaa.entity.HealthProfile;
import java.util.UUID;

public interface HealthProfileRepository
        extends JpaRepository<HealthProfile, UUID> {
}