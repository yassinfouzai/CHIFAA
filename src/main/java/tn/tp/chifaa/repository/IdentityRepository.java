package tn.tp.chifaa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tn.tp.chifaa.entity.Identity;

import java.util.UUID;
import java.util.Optional;

@Repository
public interface IdentityRepository extends JpaRepository<Identity, UUID> {

    Optional<Identity> findByPhoneHash(String phoneHash);

    Optional<Identity> findByUser_UserPid(UUID userPid);
}