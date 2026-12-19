package tn.tp.chifaa.service;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccessControlServiceTest {

    private final AccessControlService service = new AccessControlService();

    @Test
    void allowsOnlyAuthenticatedUserToAccessTheirOwnData() {
        UUID userId = UUID.randomUUID();
        var authentication = new UsernamePasswordAuthenticationToken(
                userId.toString(), null,
                List.of(new SimpleGrantedAuthority("ROLE_USER")));

        assertEquals(userId, service.requireUser(authentication, userId));
        assertThrows(AccessDeniedException.class,
                () -> service.requireUser(authentication, UUID.randomUUID()));
    }

    @Test
    void rejectsStaffAuthenticationForPatientData() {
        var authentication = new UsernamePasswordAuthenticationToken(
                "STAFF-01", null,
                List.of(new SimpleGrantedAuthority("ROLE_Admin")));

        assertThrows(AccessDeniedException.class,
                () -> service.requireUser(authentication, UUID.randomUUID()));
    }
}
