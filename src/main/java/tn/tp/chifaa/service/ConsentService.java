package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.Consent;
import tn.tp.chifaa.repository.ConsentRepository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
@Transactional
public class ConsentService {

    private final ConsentRepository consentRepository;

    private static final Set<String> ALLOWED_PURPOSES = Set.of(
            "Service use",
            "Health data",
            "AI training reuse",
            "Research interview",
            "Survey",
            "Usability test",
            "Recording"
    );
    private static final SecureRandom RANDOM = new SecureRandom();

    // Create a consent record
    public Consent createConsent(Consent consent) {

        if (consent == null) {
            throw new IllegalArgumentException("Consent is required");
        }

        if (!ALLOWED_PURPOSES.contains(consent.getConsentPurpose())) {
            throw new IllegalArgumentException("Invalid consent purpose");
        }

        if (consent.getConsentVersion() == null ||
                !consent.getConsentVersion().matches("^v[0-9]+\\.[0-9]+$")) {
            throw new IllegalArgumentException("Invalid consent version");
        }

        if (!Set.of("In-app", "Written form", "Recorded verbal")
                .contains(consent.getCaptureMethod())) {
            throw new IllegalArgumentException("Invalid capture method");
        }

        if (consent.getConsentId() == null) {
            consent.setConsentId(generateConsentId());
        }
        if (!consent.getConsentId().matches("^CS-[0-9]{5}$")) {
            throw new IllegalArgumentException("Invalid consent ID");
        }

        consent.setConsentStatus("Given");
        consent.setGivenAt(OffsetDateTime.now(ZoneOffset.UTC));
        consent.setWithdrawnAt(null);

        return consentRepository.save(consent);
    }

    private String generateConsentId() {
        for (int attempt = 0; attempt < 1000; attempt++) {
            String consentId =
                    "CS-" + String.format("%05d", RANDOM.nextInt(100_000));
            if (!consentRepository.existsById(consentId)) {
                return consentId;
            }
        }
        throw new IllegalStateException(
                "Could not allocate a unique consent ID");
    }

    // Get all consents belonging to a patient
    @Transactional(readOnly = true)
    public List<Consent> getUserConsents(UUID userPid) {

        if (userPid == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        return consentRepository.findByUser_UserPid(userPid);
    }

    // Check whether a patient has active consent for a purpose
    @Transactional(readOnly = true)
    public boolean hasActiveConsent(UUID userPid, String purpose) {

        if (userPid == null || purpose == null || purpose.isBlank()) {
            return false;
        }

        return !consentRepository
                .findByUser_UserPidAndConsentPurposeAndConsentStatus(
                        userPid,
                        purpose,
                        "Given"
                )
                .isEmpty();
    }

    // Withdraw consent - ownership is mandatory
    public Consent withdrawConsent(UUID userPid, String consentId) {

        if (userPid == null || consentId == null || consentId.isBlank()) {
            throw new IllegalArgumentException(
                    "User ID and consent ID are required"
            );
        }

        Consent consent = consentRepository
                .findByConsentIdAndUser_UserPid(consentId, userPid)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Consent not found for this user"
                        )
                );

        if (!"Given".equals(consent.getConsentStatus())) {
            throw new IllegalStateException(
                    "This consent is not currently active"
            );
        }

        consent.setConsentStatus("Withdrawn");
        consent.setWithdrawnAt(OffsetDateTime.now(ZoneOffset.UTC));

        return consentRepository.save(consent);
    }
}
