package tn.tp.chifaa.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.tp.chifaa.repository.KBItemRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KBItemServiceTest {

    @Mock
    private KBItemRepository kbItemRepository;

    @Mock
    private ConsentService consentService;

    @InjectMocks
    private KBItemService kbItemService;

    @Test
    void searchNormalizesTopicBeforeCaseInsensitiveRepositoryComparison() {
        UUID userPid = UUID.randomUUID();
        when(consentService.hasActiveConsent(userPid, "Service use")).thenReturn(true);
        when(kbItemRepository.searchApprovedContent(
                any(LocalDate.class), eq("French"), eq("fertility"), eq("Nausea")))
                .thenReturn(List.of());

        kbItemService.searchContent(userPid, " Nausea ", " Fertility ", " French ");

        verify(kbItemRepository).searchApprovedContent(
                any(LocalDate.class), eq("French"), eq("fertility"), eq("Nausea"));
    }
}
