package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.KBItem;
import tn.tp.chifaa.entity.Staff;
import tn.tp.chifaa.repository.KBItemRepository;
import tn.tp.chifaa.repository.StaffRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ContentManagementService {

    private final KBItemRepository kbItemRepository;
    private final StaffRepository staffRepository;

    // Create new draft content
    public KBItem createContent(KBItem content) {

        if (content.getContentId() == null
                || content.getContentId().isBlank()) {
            throw new IllegalArgumentException(
                    "Content ID is required"
            );
        }

        if (kbItemRepository.existsById(content.getContentId())) {
            throw new IllegalStateException(
                    "Content ID already exists"
            );
        }

        validateContent(content);

        content.setApprovalStatus("Draft");
        content.setReviewDate(null);

        return kbItemRepository.save(content);
    }

    // Retrieve all content for staff management
    @Transactional(readOnly = true)
    public List<KBItem> getAllContent() {
        return kbItemRepository.findAll();
    }

    // Retrieve content by ID
    @Transactional(readOnly = true)
    public KBItem getContentById(String contentId) {
        return kbItemRepository.findById(contentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Content not found")
                );
    }

    // Edit content that has not been retired
    public KBItem updateContent(
            String contentId,
            KBItem updatedContent) {

        KBItem existing = getContentById(contentId);

        if ("Retired".equals(existing.getApprovalStatus())) {
            throw new IllegalStateException(
                    "Retired content cannot be edited"
            );
        }

        return createRevision(existing, updatedContent);
    }

    private KBItem createRevision(KBItem existing, KBItem revision) {
        validateContent(revision);

        if (revision.getContentId().equals(existing.getContentId())
                || kbItemRepository.existsById(revision.getContentId())) {
            throw new IllegalArgumentException(
                    "A revision requires a new, unused content ID"
            );
        }

        if (revision.getContentVersion().equals(existing.getContentVersion())) {
            throw new IllegalArgumentException(
                    "A revision requires a new content version"
            );
        }

        revision.setApprovalStatus("Draft");
        revision.setReviewDate(null);

        KBItem savedRevision = kbItemRepository.save(revision);
        existing.setSupersededBy(savedRevision);
        existing.setApprovalStatus("Retired");
        kbItemRepository.save(existing);

        return savedRevision;
    }

    // Assign a clinical reviewer
    public KBItem assignReviewer(
            String contentId,
            String reviewerId) {

        KBItem content = getContentById(contentId);

        Staff reviewer = staffRepository.findById(reviewerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Reviewer not found")
                );

        if (!reviewer.isActive()
                || !"Clinical reviewer".equals(reviewer.getRole())) {
            throw new IllegalArgumentException(
                    "An active clinical reviewer is required"
            );
        }

        content.setClinicalReviewer(reviewer);

        return kbItemRepository.save(content);
    }

    // Approve content after clinical review
    public KBItem approveContent(
            String contentId,
            String reviewerId) {

        KBItem content = getContentById(contentId);

        Staff reviewer = staffRepository.findById(reviewerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Reviewer not found")
                );

        if (!reviewer.isActive()
                || !"Clinical reviewer".equals(reviewer.getRole())) {
            throw new IllegalArgumentException(
                    "Only an active clinical reviewer can approve content"
            );
        }

        if (content.getClinicalReviewer() == null
                || !content.getClinicalReviewer()
                .getStaffId().equals(reviewerId)) {
            throw new IllegalStateException(
                    "This staff member is not assigned as the reviewer"
            );
        }

        if (content.getSourceReference() == null
                || content.getSourceReference().isBlank()) {
            throw new IllegalStateException(
                    "A source reference is required for approval"
            );
        }

        if (content.getExpiryDate() != null
                && content.getExpiryDate().isBefore(LocalDate.now())) {
            throw new IllegalStateException(
                    "Expired content cannot be approved"
            );
        }

        content.setApprovalStatus("Clinically approved");
        content.setReviewDate(LocalDate.now());

        return kbItemRepository.save(content);
    }

    // Retire outdated content
    public KBItem retireContent(String contentId) {

        KBItem content = getContentById(contentId);

        content.setApprovalStatus("Retired");

        return kbItemRepository.save(content);
    }

    private void validateContent(KBItem content) {

        if (content == null) {
            throw new IllegalArgumentException("Content is required");
        }

        if (content.getContentId() == null
                || !content.getContentId().matches("^KB-[0-9]{4}$")) {
            throw new IllegalArgumentException("Invalid content ID");
        }

        if (content.getTitle() == null
                || content.getTitle().isBlank()
                || content.getTitle().length() > 200) {
            throw new IllegalArgumentException("Invalid title");
        }

        if (content.getTopic() == null
                || content.getTopic().isBlank()
                || content.getTopic().length() > 50) {
            throw new IllegalArgumentException("Invalid topic");
        }

        if (content.getContentText() == null
                || content.getContentText().isBlank()) {
            throw new IllegalArgumentException("Content text is required");
        }

        if (content.getLanguage() == null
                || content.getLanguage().isBlank()) {
            throw new IllegalArgumentException("Language is required");
        }

        if (content.getSourceType() == null
                || content.getSourceType().isBlank()) {
            throw new IllegalArgumentException("Source type is required");
        }

        if (content.getSourceReference() == null
                || content.getSourceReference().isBlank()) {
            throw new IllegalArgumentException(
                    "Source reference is required"
            );
        }

        if (content.getContentVersion() == null
                || !content.getContentVersion()
                .matches("^v[0-9]+\\.[0-9]+$")) {
            throw new IllegalArgumentException(
                    "Invalid content version"
            );
        }
    }
}
