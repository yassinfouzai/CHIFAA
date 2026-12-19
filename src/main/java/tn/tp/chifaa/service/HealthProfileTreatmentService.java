package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.HealthProfile;
import tn.tp.chifaa.entity.HealthProfileTreatment;
import tn.tp.chifaa.entity.HealthProfileTreatmentId;
import tn.tp.chifaa.repository.HealthProfileRepository;
import tn.tp.chifaa.repository.HealthProfileTreatmentRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class HealthProfileTreatmentService {

    private final HealthProfileTreatmentRepository treatmentRepository;
    private final HealthProfileRepository healthProfileRepository;
    private final ConsentService consentService;

    private void verifyHealthConsent(UUID userPid) {
        if (!consentService.hasActiveConsent(userPid, "Health data")) {
            throw new IllegalStateException(
                    "Active health data consent is required"
            );
        }
    }

    public HealthProfileTreatment addTreatment(
            UUID userPid,
            String treatmentType) {

        verifyHealthConsent(userPid);

        if (treatmentType == null || treatmentType.isBlank()
                || treatmentType.length() > 20) {
            throw new IllegalArgumentException(
                    "Invalid treatment type"
            );
        }

        HealthProfile profile = healthProfileRepository.findById(userPid)
                .orElseThrow(() ->
                        new IllegalArgumentException("Health profile not found")
                );

        HealthProfileTreatmentId id =
                new HealthProfileTreatmentId(userPid, treatmentType);

        if (treatmentRepository.existsById(id)) {
            throw new IllegalStateException(
                    "This treatment already exists in the profile"
            );
        }

        HealthProfileTreatment treatment = new HealthProfileTreatment();
        treatment.setId(id);
        treatment.setHealthProfile(profile);

        return treatmentRepository.save(treatment);
    }

    @Transactional(readOnly = true)
    public List<HealthProfileTreatment> getUserTreatments(UUID userPid) {

        verifyHealthConsent(userPid);

        return treatmentRepository
                .findByHealthProfile_User_UserPid(userPid);
    }

    public void removeTreatment(
            UUID userPid,
            String treatmentType) {

        verifyHealthConsent(userPid);

        HealthProfileTreatmentId id =
                new HealthProfileTreatmentId(userPid, treatmentType);

        if (!treatmentRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "Treatment not found"
            );
        }

        treatmentRepository.deleteById(id);
    }
}
