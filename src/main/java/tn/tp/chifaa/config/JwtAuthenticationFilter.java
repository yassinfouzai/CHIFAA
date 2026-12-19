package tn.tp.chifaa.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import tn.tp.chifaa.entity.Staff;
import tn.tp.chifaa.repository.UserRepository;
import tn.tp.chifaa.repository.StaffRepository;
import tn.tp.chifaa.service.JwtService;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final StaffRepository staffRepository;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        if (!jwtService.isTokenValid(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        String staffId = jwtService.extractStaffId(token);
        String role = jwtService.extractRole(token);

        if (SecurityContextHolder.getContext().getAuthentication() == null) {

            if ("USER".equals(role)) {
                try {
                    if (userRepository.existsById(
                            java.util.UUID.fromString(staffId))) {
                        var authentication =
                                new UsernamePasswordAuthenticationToken(
                                        staffId,
                                        null,
                                        List.of(new SimpleGrantedAuthority(
                                                "ROLE_USER"))
                                );
                        SecurityContextHolder.getContext()
                                .setAuthentication(authentication);
                    }
                } catch (IllegalArgumentException ignored) {
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                            "Invalid user token");
                    return;
                }
            } else {
                Staff staff = staffRepository.findById(staffId).orElse(null);

                if (staff != null && staff.isActive()
                        && staff.getRole().equals(role)) {

                    var authorities = List.of(
                            new SimpleGrantedAuthority("ROLE_" + staff.getRole())
                    );

                    var authentication =
                            new UsernamePasswordAuthenticationToken(
                                    staff.getStaffId(),
                                    null,
                                    authorities
                            );

                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
