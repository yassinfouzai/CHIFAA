package tn.tp.chifaa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.tp.chifaa.entity.Organisation;

import java.util.List;

public interface OrganisationRepository
        extends JpaRepository<Organisation, String> {

    List<Organisation> findByGovernorate(String governorate);

    List<Organisation> findByServiceType(String serviceType);

    List<Organisation> findByGovernorateAndServiceType(
            String governorate,
            String serviceType
    );
}
