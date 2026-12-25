package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.KBItem;
import tn.tp.chifaa.repository.KBItemRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class KBItemService {

    private final KBItemRepository kbItemRepository;
    private final ConsentService consentService;

    private void verifyServiceConsent(UUID userPid) {

        if (userPid == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (!consentService.hasActiveConsent(userPid, "Service use")) {
            throw new IllegalStateException(
                    "Active service-use consent is required"
            );
        }
    }

    public List<KBItem> searchContent(
            UUID userPid,
            String keyword,
            String topic,
            String language) {

        verifyServiceConsent(userPid);

        return kbItemRepository.searchApprovedContent(
                LocalDate.now(),
                normalize(language),
                normalizeLower(topic),
                normalize(keyword)
        );
    }

    public KBItem getContentById(
            UUID userPid,
            String contentId) {

        verifyServiceConsent(userPid);

        if (contentId == null || contentId.isBlank()) {
            throw new IllegalArgumentException(
                    "Content ID is required"
            );
        }

        return kbItemRepository.findActiveApprovedContent(
                contentId.trim(),
                LocalDate.now()
        ).orElseThrow(() ->
                new IllegalArgumentException(
                        "Approved medical content not found"
                )
        );
    }

    private String normalize(String value) {

        return value == null || value.isBlank()
                ? null
                : value.trim();
    }

    private String normalizeLower(String value) {
        String normalized = normalize(value);
        return normalized == null ? null : normalized.toLowerCase(Locale.ROOT);
    }
}
