package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.ChatSession;
import tn.tp.chifaa.entity.SafetyEvent;
import tn.tp.chifaa.entity.Staff;
import tn.tp.chifaa.entity.User;
import tn.tp.chifaa.entity.Organisation;

import tn.tp.chifaa.repository.SafetyEventRepository;
import tn.tp.chifaa.repository.StaffRepository;
import tn.tp.chifaa.repository.OrganisationRepository;
import tn.tp.chifaa.repository.UserRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Comparator;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SafetyEventService {

    private final SafetyEventRepository safetyEventRepository;
    private final ChatSessionService chatSessionService;
    private final StaffRepository staffRepository;
    private final OrganisationRepository organisationRepository;
    private final UserRepository userRepository;

    // Create an event detected by backend safety logic
    public SafetyEvent createEvent(
            UUID userPid,
            UUID sessionId,
            String triggerType,
            String severity) {

        if (triggerType == null || triggerType.isBlank()
                || triggerType.length() > 30) {
            throw new IllegalArgumentException("Invalid trigger type");
        }

        if (severity == null || severity.isBlank()
                || severity.length() > 10) {
            throw new IllegalArgumentException("Invalid severity");
        }

        ChatSession session =
                chatSessionService.getSessionById(userPid, sessionId);

        User user = userRepository.findById(userPid)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        SafetyEvent event = new SafetyEvent();

        event.setUser(user);
        event.setSession(session);
        event.setTriggerType(triggerType);
        event.setSeverity(severity);
        event.setEventStatus("Open");
        event.setFlaggedAt(OffsetDateTime.now(java.time.ZoneOffset.UTC));

        return safetyEventRepository.save(event);
    }

    // Retrieve a patient's own safety events
    @Transactional(readOnly = true)
    public List<SafetyEvent> getUserEvents(UUID userPid) {

        return safetyEventRepository
                .findByUser_UserPidOrderByFlaggedAtDesc(userPid);
    }

    // Retrieve all events awaiting review
    @Transactional(readOnly = true)
    public List<SafetyEvent> getOpenEvents() {

        return safetyEventRepository
                .findByEventStatusOrderByFlaggedAtAsc("Open")
                .stream()
                .sorted(Comparator.comparingInt(
                        event -> severityRank(event.getSeverity())))
                .toList();
    }

    private int severityRank(String severity) {
        return switch (severity) {
            case "Critical" -> 0;
            case "High" -> 1;
            case "Medium" -> 2;
            case "Low" -> 3;
            default -> 4;
        };
    }

    // Assign a staff reviewer to an event
    public SafetyEvent assignReviewer(
            UUID eventId,
            String reviewerId) {

        SafetyEvent event = safetyEventRepository.findById(eventId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Safety event not found")
                );

        Staff reviewer = staffRepository.findById(reviewerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Staff member not found")
                );

        event.setReviewer(reviewer);

        return safetyEventRepository.save(event);
    }

    // Associate an organisation with an event
    public SafetyEvent assignOrganisation(
            UUID eventId,
            String organisationId) {

        SafetyEvent event = safetyEventRepository.findById(eventId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Safety event not found")
                );

        Organisation organisation =
                organisationRepository.findById(organisationId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Organisation not found"
                                )
                        );

        event.setOrganisation(organisation);

        return safetyEventRepository.save(event);
    }

    // Record the action taken by the safety team
    public SafetyEvent updateAction(
            UUID eventId,
            String actionTaken) {

        if (actionTaken == null || actionTaken.isBlank()
                || actionTaken.length() > 20) {
            throw new IllegalArgumentException("Invalid action");
        }

        SafetyEvent event = safetyEventRepository.findById(eventId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Safety event not found")
                );

        event.setActionTaken(actionTaken);

        return safetyEventRepository.save(event);
    }

    public SafetyEvent updateStatus(UUID eventId, String eventStatus) {
        if (eventStatus == null
                || !List.of("Open", "In progress", "Resolved", "Closed")
                .contains(eventStatus)) {
            throw new IllegalArgumentException("Invalid event status");
        }
        SafetyEvent event = safetyEventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Safety event not found"));
        if ("Resolved".equals(event.getEventStatus())
                || "Closed".equals(event.getEventStatus())) {
            throw new IllegalStateException(
                    "Resolved or closed safety events cannot be reopened");
        }
        if ("Resolved".equals(eventStatus)) {
            return resolveEvent(eventId, event.getReferralOutcome());
        }
        event.setEventStatus(eventStatus);
        return safetyEventRepository.save(event);
    }

    // Resolve an event after staff review
    public SafetyEvent resolveEvent(
            UUID eventId,
            String referralOutcome) {

        SafetyEvent event = safetyEventRepository.findById(eventId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Safety event not found")
                );

        if ("Resolved".equals(event.getEventStatus())) {
            throw new IllegalStateException(
                    "Safety event is already resolved"
            );
        }

        if (referralOutcome != null
                && referralOutcome.length() > 10) {
            throw new IllegalArgumentException(
                    "Referral outcome is too long"
            );
        }

        event.setReferralOutcome(referralOutcome);
        event.setEventStatus("Resolved");
        event.setResolvedAt(OffsetDateTime.now(java.time.ZoneOffset.UTC));

        return safetyEventRepository.save(event);
    }
}
