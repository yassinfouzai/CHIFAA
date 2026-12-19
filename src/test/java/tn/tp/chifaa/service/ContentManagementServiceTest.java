package tn.tp.chifaa.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.tp.chifaa.entity.KBItem;
import tn.tp.chifaa.repository.KBItemRepository;
import tn.tp.chifaa.repository.StaffRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContentManagementServiceTest {

    @Mock
    private KBItemRepository kbItemRepository;

    @Mock
    private StaffRepository staffRepository;

    @InjectMocks
    private ContentManagementService contentManagementService;

    @Test
    void updatingApprovedContentCreatesDraftRevisionAndRetiresOldVersion() {
        KBItem approved = content("KB-0001", "v1.0");
        approved.setApprovalStatus("Clinically approved");
        KBItem revision = content("KB-0002", "v1.1");

        when(kbItemRepository.findById("KB-0001"))
                .thenReturn(Optional.of(approved));
        when(kbItemRepository.existsById("KB-0002")).thenReturn(false);
        when(kbItemRepository.save(any(KBItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        KBItem result = contentManagementService.updateContent(
                "KB-0001", revision);

        assertSame(revision, result);
        assertEquals("Draft", revision.getApprovalStatus());
        assertEquals("Retired", approved.getApprovalStatus());
        assertSame(revision, approved.getSupersededBy());
        verify(kbItemRepository).save(revision);
        verify(kbItemRepository).save(approved);
    }

    private KBItem content(String contentId, String contentVersion) {
        KBItem item = new KBItem();
        item.setContentId(contentId);
        item.setTitle("Example");
        item.setTopic("Support");
        item.setContentText("Fictional content");
        item.setLanguage("French");
        item.setSourceType("Fictional");
        item.setSourceReference("Fictional source");
        item.setContentVersion(contentVersion);
        return item;
    }
}
