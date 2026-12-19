package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.Identity;
import tn.tp.chifaa.entity.User;
import tn.tp.chifaa.repository.IdentityRepository;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class IdentityService {

    private final IdentityRepository identityRepository;
    private final EncryptionService encryptionService;
    private final PhoneHashService phoneHashService;

    public Identity createIdentity(
            User user,
            String phoneNumber,
            String displayName) {
        if (user == null || phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "User and phone number are required");
        }

        String normalizedPhone = phoneNumber.trim();
        String phoneHash = phoneHashService.hash(normalizedPhone);
        if (identityRepository.findByPhoneHash(phoneHash).isPresent()) {
            throw new IllegalArgumentException(
                    "An account with this phone number already exists"
            );
        }

        Identity identity = new Identity();
        identity.setUser(user);
        identity.setPhoneNumberEnc(encryptionService.encrypt(normalizedPhone));
        identity.setPhoneHash(phoneHash);
        if (displayName != null && !displayName.isBlank()) {
            identity.setDisplayNameEnc(
                    encryptionService.encrypt(displayName.trim()));
        }
        return identityRepository.save(identity);
    }

    @Transactional(readOnly = true)
    public Optional<Identity> getByPhoneHash(String phoneHash) {
        return identityRepository.findByPhoneHash(phoneHash);
    }

    @Transactional(readOnly = true)
    public Optional<Identity> getByUserId(UUID userPid) {
        return identityRepository.findByUser_UserPid(userPid);
    }
}
