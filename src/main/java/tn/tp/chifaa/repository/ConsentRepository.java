package tn.tp.chifaa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tn.tp.chifaa.entity.Consent;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConsentRepository extends JpaRepository<Consent, String> {

    List<Consent> findByUser_UserPid(java.util.UUID userPid);

    List<Consent> findByUser_UserPidAndConsentStatus(
            java.util.UUID userPid,
            String consentStatus
    );

    List<Consent> findByUser_UserPidAndConsentPurposeAndConsentStatus(
            UUID userPid,
            String consentPurpose,
            String consentStatus
    );

    Optional<Consent> findByConsentIdAndUser_UserPid(
            String consentId,
            UUID userPid
    );
}