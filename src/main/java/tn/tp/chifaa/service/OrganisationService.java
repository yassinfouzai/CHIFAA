package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.Organisation;
import tn.tp.chifaa.repository.OrganisationRepository;
import tn.tp.chifaa.repository.OrganisationLanguageRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OrganisationService {

    private final OrganisationRepository organisationRepository;
    private final OrganisationLanguageRepository languageRepository;

    // Create an organisation
    public Organisation createOrganisation(Organisation organisation) {

        if (organisation.getOrgId() == null
                || organisation.getOrgId().isBlank()) {
            throw new IllegalArgumentException(
                    "Organisation ID is required"
            );
        }

        if (organisationRepository.existsById(organisation.getOrgId())) {
            throw new IllegalStateException(
                    "Organisation already exists"
            );
        }

        validateOrganisation(organisation);

        if (organisation.getVerifiedDate() == null) {
            organisation.setVerifiedDate(LocalDate.now());
        }

        return organisationRepository.save(organisation);
    }

    // Get all organisations
    @Transactional(readOnly = true)
    public List<Organisation> getAllOrganisations() {
        return organisationRepository.findAll();
    }

    // Get an organisation by ID
    @Transactional(readOnly = true)
    public Organisation getOrganisationById(String orgId) {

        return organisationRepository.findById(orgId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Organisation not found"
                        )
                );
    }

    // Get organisations by governorate
    @Transactional(readOnly = true)
    public List<Organisation> getByGovernorate(String governorate) {

        if (governorate == null || governorate.isBlank()) {
            throw new IllegalArgumentException(
                    "Governorate is required"
            );
        }

        return organisationRepository.findByGovernorate(governorate);
    }

    // Get organisations by service type
    @Transactional(readOnly = true)
    public List<Organisation> getByServiceType(String serviceType) {

        if (serviceType == null || serviceType.isBlank()) {
            throw new IllegalArgumentException(
                    "Service type is required"
            );
        }

        return organisationRepository.findByServiceType(serviceType);
    }

    // Filter by governorate and service type
    @Transactional(readOnly = true)
    public List<Organisation> searchOrganisations(
            String governorate,
            String serviceType) {

        if (governorate != null && !governorate.isBlank()
                && serviceType != null && !serviceType.isBlank()) {
            return organisationRepository
                    .findByGovernorateAndServiceType(
                            governorate, serviceType
                    );
        }

        if (governorate != null && !governorate.isBlank()) {
            return getByGovernorate(governorate);
        }

        if (serviceType != null && !serviceType.isBlank()) {
            return getByServiceType(serviceType);
        }

        return getAllOrganisations();
    }

    // Update an organisation
    public Organisation updateOrganisation(
            String orgId,
            Organisation updatedOrganisation) {

        Organisation existing = getOrganisationById(orgId);

        validateOrganisation(updatedOrganisation);

        existing.setOrgName(updatedOrganisation.getOrgName());
        existing.setServiceType(updatedOrganisation.getServiceType());
        existing.setGovernorate(updatedOrganisation.getGovernorate());
        existing.setContactPhone(updatedOrganisation.getContactPhone());
        existing.setAddress(updatedOrganisation.getAddress());
        existing.setCost(updatedOrganisation.getCost());
        if (updatedOrganisation.getVerifiedDate() != null) {
            existing.setVerifiedDate(updatedOrganisation.getVerifiedDate());
        }
        existing.setVerificationMethod(
                updatedOrganisation.getVerificationMethod()
        );

        return organisationRepository.save(existing);
    }

    // Delete an organisation and its language entries
    public void deleteOrganisation(String orgId) {

        Organisation organisation = getOrganisationById(orgId);

        languageRepository.deleteByOrganisation_OrgId(orgId);

        organisationRepository.delete(organisation);
    }

    private void validateOrganisation(Organisation organisation) {

        if (organisation.getOrgName() == null
                || organisation.getOrgName().isBlank()
                || organisation.getOrgName().length() > 200) {
            throw new IllegalArgumentException(
                    "Invalid organisation name"
            );
        }

        if (organisation.getServiceType() == null
                || organisation.getServiceType().isBlank()
                || organisation.getServiceType().length() > 30) {
            throw new IllegalArgumentException(
                    "Invalid service type"
            );
        }

        if (organisation.getContactPhone() != null
                && organisation.getContactPhone().length() > 20) {
            throw new IllegalArgumentException(
                    "Contact phone is too long"
            );
        }

        if (organisation.getCost() != null
                && organisation.getCost().length() > 20) {
            throw new IllegalArgumentException(
                    "Cost value is too long"
            );
        }

        if (organisation.getVerificationMethod() != null
                && organisation.getVerificationMethod().length() > 25) {
            throw new IllegalArgumentException(
                    "Verification method is too long"
            );
        }
    }
}
