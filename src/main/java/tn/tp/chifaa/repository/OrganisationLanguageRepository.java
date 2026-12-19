package tn.tp.chifaa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.tp.chifaa.entity.OrganisationLanguage;
import tn.tp.chifaa.entity.OrganisationLanguageId;

import java.util.List;

public interface OrganisationLanguageRepository
        extends JpaRepository<OrganisationLanguage, OrganisationLanguageId> {

    List<OrganisationLanguage> findByOrganisation_OrgId(String orgId);

    void deleteByOrganisation_OrgId(String orgId);
}
