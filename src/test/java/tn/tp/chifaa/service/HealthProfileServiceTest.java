package tn.tp.chifaa.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.tp.chifaa.entity.HealthProfile;
import tn.tp.chifaa.entity.User;
import tn.tp.chifaa.repository.HealthProfileRepository;
import tn.tp.chifaa.repository.UserRepository;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HealthProfileServiceTest {

    @Mock
    private HealthProfileRepository healthProfileRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ConsentService consentService;

    @InjectMocks
    private HealthProfileService healthProfileService;

    @Test
    void savingExistingProfileUpdatesTheStoredEntity() {
        UUID userPid = UUID.randomUUID();
        User user = new User();
        HealthProfile stored = new HealthProfile();
        stored.setUserPid(userPid);
        HealthProfile submitted = profile("Breast", "Treatment");

        when(consentService.hasActiveConsent(userPid, "Health data")).thenReturn(true);
        when(userRepository.findById(userPid)).thenReturn(Optional.of(user));
        when(healthProfileRepository.findById(userPid)).thenReturn(Optional.of(stored));
        when(healthProfileRepository.save(stored)).thenReturn(stored);

        HealthProfile result = healthProfileService.saveHealthProfile(userPid, submitted);

        assertSame(stored, result);
        assertSame(user, stored.getUser());
        assertEquals(userPid, stored.getUserPid());
        assertEquals("Breast", stored.getCancerType());
        assertEquals("Treatment", stored.getCarePhase());
        verify(healthProfileRepository).save(stored);
    }

    @Test
    void savingNewProfileAssignsTheUserIdBeforePersisting() {
        UUID userPid = UUID.randomUUID();
        User user = new User();
        HealthProfile submitted = profile("Breast", "Treatment");

        when(consentService.hasActiveConsent(userPid, "Health data")).thenReturn(true);
        when(userRepository.findById(userPid)).thenReturn(Optional.of(user));
        when(healthProfileRepository.findById(userPid)).thenReturn(Optional.empty());
        when(healthProfileRepository.save(submitted)).thenReturn(submitted);

        HealthProfile result = healthProfileService.saveHealthProfile(userPid, submitted);

        assertSame(submitted, result);
        assertSame(user, submitted.getUser());
        assertEquals(userPid, submitted.getUserPid());
        verify(healthProfileRepository).save(submitted);
    }

    private HealthProfile profile(String cancerType, String carePhase) {
        HealthProfile profile = new HealthProfile();
        profile.setCancerType(cancerType);
        profile.setCarePhase(carePhase);
        profile.setHealthConsentVersion("v1.0");
        return profile;
    }
}
