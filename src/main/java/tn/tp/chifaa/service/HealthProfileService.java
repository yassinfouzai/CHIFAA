package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.HealthProfile;
import tn.tp.chifaa.entity.User;
import tn.tp.chifaa.repository.HealthProfileRepository;
import tn.tp.chifaa.repository.UserRepository;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class HealthProfileService {

    private final HealthProfileRepository healthProfileRepository;
    private final UserRepository userRepository;
    private final ConsentService consentService;

    private void verifyHealthConsent(UUID userPid) {
        if (!consentService.hasActiveConsent(userPid, "Health data")) {
            throw new IllegalStateException(
                    "Active health data consent is required"
            );
        }
    }

    @Transactional(readOnly = true)
    public Optional<HealthProfile> getHealthProfile(UUID userPid) {
        verifyHealthConsent(userPid);
        return healthProfileRepository.findById(userPid);
    }

    public HealthProfile saveHealthProfile(
            UUID userPid,
            HealthProfile healthProfile) {

        verifyHealthConsent(userPid);

        User user = userRepository.findById(userPid)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        HealthProfile profile = healthProfileRepository.findById(userPid)
                .orElse(healthProfile);
        profile.setUserPid(userPid);
        profile.setUser(user);
        profile.setCancerType(healthProfile.getCancerType());
        profile.setCarePhase(healthProfile.getCarePhase());
        profile.setDiagnosisPeriodBand(healthProfile.getDiagnosisPeriodBand());
        profile.setDiagnosisYear(healthProfile.getDiagnosisYear());
        profile.setFacilityType(healthProfile.getFacilityType());
        profile.setFertilityInfoInterest(healthProfile.getFertilityInfoInterest());
        profile.setHealthConsentVersion(healthProfile.getHealthConsentVersion());

        return healthProfileRepository.save(profile);
    }

    public void deleteHealthProfile(UUID userPid) {
        verifyHealthConsent(userPid);

        if (!healthProfileRepository.existsById(userPid)) {
            throw new IllegalArgumentException(
                    "Health profile not found"
            );
        }

        healthProfileRepository.deleteById(userPid);
    }
}
