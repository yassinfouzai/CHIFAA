package tn.tp.chifaa.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.tp.chifaa.entity.User;
import tn.tp.chifaa.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void createUserRejectsUnconfirmedAdultAge() {
        User user = new User();

        assertThrows(IllegalArgumentException.class,
                () -> userService.createUser(user));
        verifyNoInteractions(userRepository);
    }
}
