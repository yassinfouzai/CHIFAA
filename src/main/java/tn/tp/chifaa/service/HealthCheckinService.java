package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.HealthCheckin;
import tn.tp.chifaa.entity.User;
import tn.tp.chifaa.repository.HealthCheckinRepository;
import tn.tp.chifaa.repository.UserRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class HealthCheckinService {

    private final HealthCheckinRepository healthCheckinRepository;
    private final UserRepository userRepository;
    private final ConsentService consentService;

    private void verifyHealthConsent(UUID userPid) {
        if (!consentService.hasActiveConsent(userPid, "Health data")) {
            throw new IllegalStateException(
                    "Active health data consent is required"
            );
        }
    }

    public HealthCheckin createCheckin(
            UUID userPid,
            HealthCheckin checkin) {

        verifyHealthConsent(userPid);

        User user = userRepository.findById(userPid)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        if (checkin.getCheckinDate() == null) {
            checkin.setCheckinDate(LocalDate.now());
        }

        if (healthCheckinRepository.existsByUser_UserPidAndCheckinDate(
                userPid, checkin.getCheckinDate())) {
            throw new IllegalStateException(
                    "A check-in already exists for this date"
            );
        }

        checkin.setUser(user);

        return healthCheckinRepository.save(checkin);
    }

    @Transactional(readOnly = true)
    public List<HealthCheckin> getUserCheckins(UUID userPid) {

        verifyHealthConsent(userPid);

        return healthCheckinRepository
                .findByUser_UserPidOrderByCheckinDateDesc(userPid);
    }

    @Transactional(readOnly = true)
    public HealthCheckin getCheckinById(
            UUID userPid,
            UUID checkinId) {

        verifyHealthConsent(userPid);

        HealthCheckin checkin = healthCheckinRepository.findById(checkinId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Check-in not found")
                );

        if (!checkin.getUser().getUserPid().equals(userPid)) {
            throw new IllegalArgumentException("Check-in not found");
        }

        return checkin;
    }

    public void deleteCheckin(UUID userPid, UUID checkinId) {

        verifyHealthConsent(userPid);

        HealthCheckin checkin = getCheckinById(userPid, checkinId);

        healthCheckinRepository.delete(checkin);
    }
}
