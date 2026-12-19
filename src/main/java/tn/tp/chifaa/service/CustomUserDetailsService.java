package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import tn.tp.chifaa.repository.StaffRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final StaffRepository staffRepository;

    @Override
    public UserDetails loadUserByUsername(String login)
            throws UsernameNotFoundException {
        var staff = staffRepository.findByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Staff account not found"));
        return new org.springframework.security.core.userdetails.User(
                staff.getStaffId(),
                staff.getPasswordHash(),
                staff.isActive(),
                true,
                true,
                true,
                List.of(new SimpleGrantedAuthority("ROLE_" + staff.getRole())));
    }
}