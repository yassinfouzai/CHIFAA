package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.User;
import tn.tp.chifaa.repository.UserRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;

    public User createUser(User user) {
        requireAdultConfirmation(user);
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserById(UUID userPid) {
        return userRepository.findById(userPid);
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User updateUser(User user) {
        requireAdultConfirmation(user);

        if (user.getUserPid() == null ||
                !userRepository.existsById(user.getUserPid())) {
            throw new IllegalArgumentException("User does not exist");
        }

        return userRepository.save(user);
    }

    private void requireAdultConfirmation(User user) {
        if (user == null || !user.isAgeConfirmed18plus()) {
            throw new IllegalArgumentException(
                    "Users must confirm they are at least 18 years old"
            );
        }
    }
}
