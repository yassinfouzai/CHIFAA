package tn.tp.chifaa.service;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AccessControlService {

    public UUID requireUser(Authentication authentication, UUID requestedUserId) {
        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getAuthorities().stream()
                .noneMatch(authority ->
                        "ROLE_USER".equals(authority.getAuthority()))) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "A user session is required");
        }

        UUID authenticatedUserId;
        try {
            authenticatedUserId = UUID.fromString(authentication.getName());
        } catch (IllegalArgumentException exception) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Invalid user session");
        }

        if (!authenticatedUserId.equals(requestedUserId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Users can access only their own records");
        }
        return authenticatedUserId;
    }
}