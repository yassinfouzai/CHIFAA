package tn.tp.chifaa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.tp.chifaa.entity.HealthProfileTreatment;
import tn.tp.chifaa.entity.HealthProfileTreatmentId;

import java.util.List;
import java.util.UUID;

public interface HealthProfileTreatmentRepository
        extends JpaRepository<HealthProfileTreatment, HealthProfileTreatmentId> {

    List<HealthProfileTreatment> findByHealthProfile_User_UserPid(
            UUID userPid
    );
}
