package tn.tp.chifaa.controller;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import tn.tp.chifaa.entity.HealthProfile;
import tn.tp.chifaa.service.AccessControlService;
import tn.tp.chifaa.service.CheckinSideEffectService;
import tn.tp.chifaa.service.HealthCheckinService;
import tn.tp.chifaa.service.HealthProfileService;
import tn.tp.chifaa.service.HealthProfileTreatmentService;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HealthControllerTest {
    @Test
    void profilePreservesUnansweredOptionalFertilityInterest() {
        UUID userPid = UUID.randomUUID();
        HealthProfile profile = new HealthProfile();
        profile.setUserPid(userPid);
        profile.setHealthConsentVersion("v1.0");
        profile.setUpdatedAt(OffsetDateTime.parse("2026-01-01T00:00:00Z"));

        AccessControlService accessControlService = mock(AccessControlService.class);
        HealthProfileService healthProfileService = mock(HealthProfileService.class);
        when(healthProfileService.getHealthProfile(userPid))
                .thenReturn(Optional.of(profile));

        HealthController controller = new HealthController(
                accessControlService,
                healthProfileService,
                mock(HealthCheckinService.class),
                mock(CheckinSideEffectService.class),
                mock(HealthProfileTreatmentService.class));

        Map<String, Object> response = controller.getProfile(
                userPid, mock(Authentication.class));

        assertTrue(response.containsKey("fertilityInfoInterest"));
        assertNull(response.get("fertilityInfoInterest"));
    }
}
