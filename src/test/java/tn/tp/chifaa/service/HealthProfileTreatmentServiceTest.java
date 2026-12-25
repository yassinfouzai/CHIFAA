package tn.tp.chifaa.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.tp.chifaa.entity.HealthProfile;
import tn.tp.chifaa.entity.HealthProfileTreatment;
import tn.tp.chifaa.entity.HealthProfileTreatmentId;
import tn.tp.chifaa.repository.HealthProfileRepository;
import tn.tp.chifaa.repository.HealthProfileTreatmentRepository;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HealthProfileTreatmentServiceTest {

    @Mock
    private HealthProfileTreatmentRepository treatmentRepository;

    @Mock
    private HealthProfileRepository healthProfileRepository;

    @Mock
    private ConsentService consentService;

    @InjectMocks
    private HealthProfileTreatmentService treatmentService;

    @Test
    void rejectsValuesOutsideTheDatabaseTreatmentCatalogue() {
        UUID userPid = UUID.randomUUID();
        when(consentService.hasActiveConsent(userPid, "Health data")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> treatmentService.addTreatment(userPid, "hhh"));
        assertThrows(IllegalArgumentException.class,
                () -> treatmentService.addTreatment(userPid, null));

        verifyNoInteractions(treatmentRepository, healthProfileRepository);
    }

    @Test
    void trimsAndPersistsAnAllowedTreatment() {
        UUID userPid = UUID.randomUUID();
        HealthProfile profile = new HealthProfile();
        when(consentService.hasActiveConsent(userPid, "Health data")).thenReturn(true);
        when(healthProfileRepository.findById(userPid)).thenReturn(Optional.of(profile));
        when(treatmentRepository.existsById(
                new HealthProfileTreatmentId(userPid, "Chemotherapy"))).thenReturn(false);
        when(treatmentRepository.save(any(HealthProfileTreatment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        HealthProfileTreatment result = treatmentService.addTreatment(
                userPid, " Chemotherapy ");

        assertEquals("Chemotherapy", result.getId().getTreatmentType());
        verify(treatmentRepository).save(result);
    }
}
