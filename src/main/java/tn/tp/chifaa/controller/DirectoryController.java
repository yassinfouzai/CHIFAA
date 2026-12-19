package tn.tp.chifaa.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.tp.chifaa.entity.Organisation;
import tn.tp.chifaa.service.OrganisationLanguageService;
import tn.tp.chifaa.service.OrganisationManagementService;
import tn.tp.chifaa.service.OrganisationService;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/directory")
public class DirectoryController {

    private final OrganisationService organisationService;
    private final OrganisationManagementService managementService;
    private final OrganisationLanguageService languageService;

    @GetMapping
    public List<Map<String, Object>> search(
            @RequestParam(required = false) String governorate,
            @RequestParam(required = false) String serviceType) {
        return organisationService.searchOrganisations(governorate, serviceType)
                .stream().map(this::toResponse).toList();
    }

    @GetMapping("/verification-due")
    @PreAuthorize("hasAnyRole('Content team', 'Admin')")
    public List<Map<String, Object>> dueForVerification() {
        return managementService.getOrganisationsDueForVerification().stream()
                .map(this::toResponse).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('Content team', 'Admin')")
    public Map<String, Object> create(
            @Valid @RequestBody OrganisationRequest request) {
        return toResponse(managementService.createOrganisation(
                request.toEntity()));
    }

    @PutMapping("/{orgId}")
    @PreAuthorize("hasAnyRole('Content team', 'Admin')")
    public Map<String, Object> update(
            @PathVariable String orgId,
            @Valid @RequestBody OrganisationRequest request) {
        return toResponse(managementService.updateOrganisation(
                orgId, request.toEntity()));
    }

    @PostMapping("/{orgId}/verify")
    @PreAuthorize("hasAnyRole('Content team', 'Admin')")
    public Map<String, Object> verify(
            @PathVariable String orgId,
            @RequestParam String method) {
        return toResponse(
                managementService.verifyOrganisation(orgId, method));
    }

    @DeleteMapping("/{orgId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('Content team', 'Admin')")
    public void delete(@PathVariable String orgId) {
        managementService.deleteOrganisation(orgId);
    }

    @PostMapping("/{orgId}/languages")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('Content team', 'Admin')")
    public List<String> addLanguage(
            @PathVariable String orgId,
            @RequestBody @Valid LanguageRequest request) {
        languageService.addLanguage(orgId, request.language());
        return languageService.getOrganisationLanguages(orgId).stream()
                .map(language -> language.getId().getLanguage()).toList();
    }

    private Map<String, Object> toResponse(Organisation organisation) {
        List<String> languages = languageService
                .getOrganisationLanguages(organisation.getOrgId()).stream()
                .map(language -> language.getId().getLanguage()).toList();
        return Map.of(
                "orgId", organisation.getOrgId(),
                "name", organisation.getOrgName(),
                "serviceType", organisation.getServiceType(),
                "governorate", organisation.getGovernorate() == null
                        ? "" : organisation.getGovernorate().trim(),
                "phone", organisation.getContactPhone() == null
                        ? "" : organisation.getContactPhone(),
                "address", organisation.getAddress() == null
                        ? "" : organisation.getAddress(),
                "cost", organisation.getCost() == null
                        ? "" : organisation.getCost(),
                "verifiedDate", organisation.getVerifiedDate() == null
                        ? "" : organisation.getVerifiedDate(),
                "verificationMethod",
                organisation.getVerificationMethod() == null
                        ? "" : organisation.getVerificationMethod(),
                "languages", languages);
    }

    public record LanguageRequest(@NotBlank String language) { }

    public record OrganisationRequest(
            @NotBlank @Size(max = 7) String orgId,
            @NotBlank @Size(max = 200) String orgName,
            @NotBlank @Size(max = 30) String serviceType,
            @NotBlank @Size(min = 5, max = 5) String governorate,
            @Size(max = 20) String contactPhone,
            String address,
            @Size(max = 20) String cost,
            java.time.LocalDate verifiedDate,
            @Size(max = 25) String verificationMethod) {

        private Organisation toEntity() {
            Organisation organisation = new Organisation();
            organisation.setOrgId(orgId);
            organisation.setOrgName(orgName);
            organisation.setServiceType(serviceType);
            organisation.setGovernorate(governorate);
            organisation.setContactPhone(contactPhone);
            organisation.setAddress(address);
            organisation.setCost(cost);
            organisation.setVerifiedDate(verifiedDate);
            organisation.setVerificationMethod(verificationMethod);
            return organisation;
        }
    }
}
