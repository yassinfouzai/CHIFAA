package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.tp.chifaa.entity.Organisation;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OrganisationManagementService {

    private final OrganisationService organisationService;

    public List<Organisation> getOrganisationsDueForVerification() {
        LocalDate cutoff = LocalDate.now().minusMonths(12);
        return organisationService.getAllOrganisations().stream()
                .filter(organisation -> organisation.getVerifiedDate() == null
                        || organisation.getVerifiedDate().isBefore(cutoff))
                .toList();
    }

    public Organisation verifyOrganisation(
            String orgId,
            String verificationMethod) {
        if (verificationMethod == null
                || !List.of("Phone call", "Site visit",
                "Partner confirmation").contains(verificationMethod)) {
            throw new IllegalArgumentException(
                    "Invalid organisation verification method");
        }
        Organisation organisation =
                organisationService.getOrganisationById(orgId);
        organisation.setVerifiedDate(LocalDate.now());
        organisation.setVerificationMethod(verificationMethod);
        return organisationService.updateOrganisation(orgId, organisation);
    }

    public Organisation createOrganisation(Organisation organisation) {
        return organisationService.createOrganisation(organisation);
    }

    public Organisation updateOrganisation(
            String orgId,
            Organisation organisation) {
        return organisationService.updateOrganisation(orgId, organisation);
    }

    public void deleteOrganisation(String orgId) {
        organisationService.deleteOrganisation(orgId);
    }
}