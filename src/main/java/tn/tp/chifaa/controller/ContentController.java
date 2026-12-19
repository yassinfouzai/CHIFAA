package tn.tp.chifaa.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tn.tp.chifaa.entity.KBItem;
import tn.tp.chifaa.service.AccessControlService;
import tn.tp.chifaa.service.ContentManagementService;
import tn.tp.chifaa.service.KBItemService;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ContentController {

    private final AccessControlService accessControlService;
    private final KBItemService publishedContent;
    private final ContentManagementService contentManagementService;

    @GetMapping("/api/users/{userPid}/content")
    public List<Map<String, Object>> search(
            @PathVariable UUID userPid,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String topic,
            @RequestParam(required = false) String language,
            Authentication authentication) {
        accessControlService.requireUser(authentication, userPid);
        return publishedContent.searchContent(userPid, keyword, topic, language)
                .stream().map(this::content).toList();
    }

    @GetMapping("/api/users/{userPid}/content/{contentId}")
    public Map<String, Object> getPublished(
            @PathVariable UUID userPid,
            @PathVariable String contentId,
            Authentication authentication) {
        accessControlService.requireUser(authentication, userPid);
        return content(publishedContent.getContentById(userPid, contentId));
    }

    @GetMapping("/api/backoffice/content")
    @PreAuthorize("hasAnyRole('Content team', 'Clinical reviewer', 'Admin')")
    public List<Map<String, Object>> listAll() {
        return contentManagementService.getAllContent().stream()
                .map(this::content).toList();
    }

    @PostMapping("/api/backoffice/content")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('Content team', 'Admin')")
    public Map<String, Object> create(
            @Valid @RequestBody ContentRequest request) {
        return content(contentManagementService.createContent(
                request.toEntity()));
    }

    @PutMapping("/api/backoffice/content/{contentId}")
    @PreAuthorize("hasAnyRole('Content team', 'Admin')")
    public Map<String, Object> update(
            @PathVariable String contentId,
            @Valid @RequestBody ContentRequest request) {
        return content(contentManagementService.updateContent(
                contentId, request.toEntity()));
    }

    @PostMapping("/api/backoffice/content/{contentId}/reviewer")
    @PreAuthorize("hasAnyRole('Clinical reviewer', 'Admin')")
    public Map<String, Object> assignReviewer(
            @PathVariable String contentId,
            @RequestParam String reviewerId) {
        return content(contentManagementService.assignReviewer(
                contentId, reviewerId));
    }

    @PostMapping("/api/backoffice/content/{contentId}/approve")
    @PreAuthorize("hasAnyRole('Clinical reviewer', 'Admin')")
    public Map<String, Object> approve(
            @PathVariable String contentId,
            Authentication authentication) {
        return content(contentManagementService.approveContent(
                contentId, authentication.getName()));
    }

    @PostMapping("/api/backoffice/content/{contentId}/retire")
    @PreAuthorize("hasAnyRole('Clinical reviewer', 'Admin')")
    public Map<String, Object> retire(@PathVariable String contentId) {
        return content(contentManagementService.retireContent(contentId));
    }

    private Map<String, Object> content(KBItem item) {
        return Map.ofEntries(
                Map.entry("contentId", item.getContentId()),
                Map.entry("title", item.getTitle()),
                Map.entry("topic", item.getTopic()),
                Map.entry("contentText", item.getContentText()),
                Map.entry("language", item.getLanguage()),
                Map.entry("sourceType", item.getSourceType()),
                Map.entry("sourceReference", item.getSourceReference()),
                Map.entry("evidenceLevel", value(item.getEvidenceLevel())),
                Map.entry("localApplicability",
                        value(item.getLocalApplicability())),
                Map.entry("contentVersion", item.getContentVersion()),
                Map.entry("approvalStatus", item.getApprovalStatus()),
                Map.entry("clinicalReviewer",
                        item.getClinicalReviewer() == null ? ""
                                : item.getClinicalReviewer().getStaffId()),
                Map.entry("reviewDate", item.getReviewDate() == null ? ""
                        : item.getReviewDate()),
                Map.entry("expiryDate", item.getExpiryDate() == null ? ""
                        : item.getExpiryDate()),
                Map.entry("isFictional", item.isFictional()),
                Map.entry("supersededBy", item.getSupersededBy() == null ? ""
                        : item.getSupersededBy().getContentId()));
    }

    private String value(String value) {
        return value == null ? "" : value;
    }

    public record ContentRequest(
            @NotBlank @Size(max = 7) String contentId,
            @NotBlank @Size(max = 200) String title,
            @NotBlank @Size(max = 50) String topic,
            @NotBlank String contentText,
            @NotBlank @Size(max = 10) String language,
            @NotBlank @Size(max = 25) String sourceType,
            @NotBlank String sourceReference,
            String evidenceLevel,
            String localApplicability,
            @NotBlank @Size(max = 10) String contentVersion,
            java.time.LocalDate expiryDate,
            Boolean fictional) {

        private KBItem toEntity() {
            KBItem item = new KBItem();
            item.setContentId(contentId);
            item.setTitle(title);
            item.setTopic(topic);
            item.setContentText(contentText);
            item.setLanguage(language);
            item.setSourceType(sourceType);
            item.setSourceReference(sourceReference);
            item.setEvidenceLevel(evidenceLevel);
            item.setLocalApplicability(localApplicability);
            item.setContentVersion(contentVersion);
            item.setExpiryDate(expiryDate);
            item.setFictional(fictional == null || fictional);
            return item;
        }
    }
}
