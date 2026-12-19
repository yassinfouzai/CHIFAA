package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.Organisation;
import tn.tp.chifaa.entity.OrganisationLanguage;
import tn.tp.chifaa.entity.OrganisationLanguageId;

import tn.tp.chifaa.repository.OrganisationRepository;
import tn.tp.chifaa.repository.OrganisationLanguageRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OrganisationLanguageService {

    private final OrganisationLanguageRepository languageRepository;
    private final OrganisationRepository organisationRepository;

    // Add a supported language to an organisation
    public OrganisationLanguage addLanguage(
            String orgId,
            String language) {

        if (language == null || language.isBlank()
                || language.length() > 10) {
            throw new IllegalArgumentException(
                    "Invalid language"
            );
        }

        Organisation organisation = organisationRepository
                .findById(orgId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Organisation not found"
                        )
                );

        OrganisationLanguageId id =
                new OrganisationLanguageId(orgId, language);

        if (languageRepository.existsById(id)) {
            throw new IllegalStateException(
                    "This language is already registered"
            );
        }

        OrganisationLanguage organisationLanguage =
                new OrganisationLanguage();

        organisationLanguage.setId(id);
        organisationLanguage.setOrganisation(organisation);

        return languageRepository.save(organisationLanguage);
    }

    // Get all languages supported by an organisation
    @Transactional(readOnly = true)
    public List<OrganisationLanguage> getOrganisationLanguages(
            String orgId) {

        if (!organisationRepository.existsById(orgId)) {
            throw new IllegalArgumentException(
                    "Organisation not found"
            );
        }

        return languageRepository.findByOrganisation_OrgId(orgId);
    }

    // Remove a supported language
    public void removeLanguage(String orgId, String language) {

        OrganisationLanguageId id =
                new OrganisationLanguageId(orgId, language);

        if (!languageRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "Organisation language not found"
            );
        }

        languageRepository.deleteById(id);
    }
}
