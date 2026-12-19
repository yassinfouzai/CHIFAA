package tn.tp.chifaa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.tp.chifaa.entity.CheckinSideEffect;
import tn.tp.chifaa.entity.CheckinSideEffectId;

import java.util.List;
import java.util.UUID;

public interface CheckinSideEffectRepository
        extends JpaRepository<CheckinSideEffect, CheckinSideEffectId> {

    List<CheckinSideEffect> findByCheckin_CheckinId(UUID checkinId);
}
