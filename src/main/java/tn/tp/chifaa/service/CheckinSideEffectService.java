package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.CheckinSideEffect;
import tn.tp.chifaa.entity.CheckinSideEffectId;
import tn.tp.chifaa.entity.HealthCheckin;
import tn.tp.chifaa.repository.CheckinSideEffectRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CheckinSideEffectService {

    private final CheckinSideEffectRepository sideEffectRepository;
    private final HealthCheckinService healthCheckinService;

    public CheckinSideEffect addSideEffect(
            UUID userPid,
            UUID checkinId,
            String sideEffect) {

        if (sideEffect == null || sideEffect.isBlank()
                || sideEffect.length() > 25) {
            throw new IllegalArgumentException(
                    "Invalid side effect"
            );
        }

        // Verifies consent and check-in ownership
        HealthCheckin checkin =
                healthCheckinService.getCheckinById(userPid, checkinId);

        CheckinSideEffectId id =
                new CheckinSideEffectId(checkinId, sideEffect);

        if (sideEffectRepository.existsById(id)) {
            throw new IllegalStateException(
                    "This side effect is already recorded"
            );
        }

        CheckinSideEffect entity = new CheckinSideEffect();
        entity.setId(id);
        entity.setCheckin(checkin);

        return sideEffectRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public List<CheckinSideEffect> getSideEffects(
            UUID userPid,
            UUID checkinId) {

        // Verifies consent and check-in ownership
        healthCheckinService.getCheckinById(userPid, checkinId);

        return sideEffectRepository
                .findByCheckin_CheckinId(checkinId);
    }

    public void removeSideEffect(
            UUID userPid,
            UUID checkinId,
            String sideEffect) {

        // Verifies consent and check-in ownership
        healthCheckinService.getCheckinById(userPid, checkinId);

        CheckinSideEffectId id =
                new CheckinSideEffectId(checkinId, sideEffect);

        if (!sideEffectRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "Side effect not found"
            );
        }

        sideEffectRepository.deleteById(id);
    }
}
