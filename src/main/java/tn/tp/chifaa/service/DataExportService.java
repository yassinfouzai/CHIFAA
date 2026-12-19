package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.*;
import tn.tp.chifaa.repository.*;

import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DataExportService {

    private final UserRepository userRepository;
    private final ConsentRepository consentRepository;
    private final HealthProfileRepository healthProfileRepository;
    private final HealthProfileTreatmentRepository treatmentRepository;
    private final HealthCheckinRepository checkinRepository;
    private final CheckinSideEffectRepository sideEffectRepository;
    private final ChatSessionRepository chatSessionRepository;
    private final MessageRepository messageRepository;
    private final SafetyEventRepository safetyEventRepository;
    private final ConsentService consentService;

    public Map<String, Object> exportUserData(UUID userPid) {

        User user = userRepository.findById(userPid)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        Map<String, Object> export = new LinkedHashMap<>();

        export.put("user", exportUser(user));
        export.put("consents", exportConsents(userPid));
        if (consentService.hasActiveConsent(userPid, "Health data")) {
            export.put("healthProfile", exportHealthProfile(userPid));
            export.put("healthCheckins", exportCheckins(userPid));
        }
        export.put("chatSessions", exportChatSessions(userPid));
        export.put("safetyEvents", exportSafetyEvents(userPid));

        export.put("exportedUserId", userPid);
        export.put("formatVersion", "1.0");

        return export;
    }

    private Map<String, Object> exportUser(User user) {

        Map<String, Object> data = new LinkedHashMap<>();

        data.put("userPid", user.getUserPid());
        data.put("ageBand", user.getAgeBand());
        data.put("governorate", user.getGovernorate());
        data.put("preferredLanguage", user.getPreferredLanguage());
        data.put("accessChannel", user.getAccessChannel());
        data.put("ageConfirmed18plus", user.isAgeConfirmed18plus());
        data.put("registrationDate", user.getRegistrationDate());
        data.put("lastActiveDate", user.getLastActiveDate());

        return data;
    }

    private List<Map<String, Object>> exportConsents(UUID userPid) {

        return consentRepository.findByUser_UserPid(userPid)
                .stream()
                .map(consent -> {
                    Map<String, Object> data = new LinkedHashMap<>();

                    data.put("consentId", consent.getConsentId());
                    data.put("purpose", consent.getConsentPurpose());
                    data.put("version", consent.getConsentVersion());
                    data.put("status", consent.getConsentStatus());
                    data.put("givenAt", consent.getGivenAt());
                    data.put("withdrawnAt", consent.getWithdrawnAt());
                    data.put("captureMethod", consent.getCaptureMethod());

                    return data;
                })
                .toList();
    }

    private Map<String, Object> exportHealthProfile(UUID userPid) {

        Optional<HealthProfile> optionalProfile =
                healthProfileRepository.findById(userPid);

        if (optionalProfile.isEmpty()) {
            return null;
        }

        HealthProfile profile = optionalProfile.get();

        Map<String, Object> data = new LinkedHashMap<>();

        data.put("cancerType", profile.getCancerType());
        data.put("carePhase", profile.getCarePhase());
        data.put("diagnosisPeriodBand", profile.getDiagnosisPeriodBand());
        data.put("diagnosisYear", profile.getDiagnosisYear());
        data.put("facilityType", profile.getFacilityType());
        data.put("fertilityInfoInterest", profile.getFertilityInfoInterest());
        data.put("healthConsentVersion", profile.getHealthConsentVersion());
        data.put("updatedAt", profile.getUpdatedAt());

        List<String> treatments = treatmentRepository
                .findByHealthProfile_User_UserPid(userPid)
                .stream()
                .map(treatment -> treatment.getId().getTreatmentType())
                .toList();

        data.put("treatments", treatments);

        return data;
    }

    private List<Map<String, Object>> exportCheckins(UUID userPid) {

        return checkinRepository
                .findByUser_UserPidOrderByCheckinDateDesc(userPid)
                .stream()
                .map(checkin -> {

                    Map<String, Object> data = new LinkedHashMap<>();

                    data.put("checkinId", checkin.getCheckinId());
                    data.put("checkinDate", checkin.getCheckinDate());

                    List<String> sideEffects = sideEffectRepository
                            .findByCheckin_CheckinId(checkin.getCheckinId())
                            .stream()
                            .map(effect -> effect.getId().getSideEffect())
                            .toList();

                    data.put("sideEffects", sideEffects);

                    return data;
                })
                .toList();
    }

    private List<Map<String, Object>> exportChatSessions(UUID userPid) {

        return chatSessionRepository
                .findByUser_UserPidOrderByStartedAtDesc(userPid)
                .stream()
                .map(session -> {

                    Map<String, Object> sessionData =
                            new LinkedHashMap<>();

                    sessionData.put("sessionId", session.getSessionId());
                    sessionData.put("channel", session.getChannel());
                    sessionData.put("startedAt", session.getStartedAt());
                    sessionData.put("endedAt", session.getEndedAt());

                    List<Map<String, Object>> messages =
                            messageRepository
                                    .findBySession_SessionIdOrderByMessageTimestampAsc(
                                            session.getSessionId()
                                    )
                                    .stream()
                                    .map(message -> {

                                        Map<String, Object> messageData =
                                                new LinkedHashMap<>();

                                        messageData.put("senderRole", message.getSenderRole());
                                        messageData.put("timestamp",
                                                message.getMessageTimestamp());
                                        messageData.put("text", message.getMessageText());
                                        messageData.put("detectedLanguage",
                                                message.getDetectedLanguage());
                                        messageData.put("topicTag", message.getTopicTag());
                                        messageData.put("distressFlag",
                                                message.isDistressFlag());
                                        messageData.put("rephraseFlag",
                                                message.isRephraseFlag());
                                        messageData.put("errorFlag",
                                                message.isErrorFlag());

                                        return messageData;
                                    })
                                    .toList();

                    sessionData.put("messages", messages);

                    return sessionData;
                })
                .toList();
    }

    private List<Map<String, Object>> exportSafetyEvents(UUID userPid) {

        return safetyEventRepository
                .findByUser_UserPidOrderByFlaggedAtDesc(userPid)
                .stream()
                .map(event -> {

                    Map<String, Object> data = new LinkedHashMap<>();

                    data.put("eventId", event.getEventId());
                    data.put("triggerType", event.getTriggerType());
                    data.put("severity", event.getSeverity());
                    data.put("actionTaken", event.getActionTaken());
                    data.put("eventStatus", event.getEventStatus());
                    data.put("flaggedAt", event.getFlaggedAt());
                    data.put("resolvedAt", event.getResolvedAt());
                    data.put("referralOutcome", event.getReferralOutcome());

                    return data;
                })
                .toList();
    }
}
