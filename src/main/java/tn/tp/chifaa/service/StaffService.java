package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.Staff;
import tn.tp.chifaa.repository.StaffRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class StaffService {

    private final StaffRepository staffRepository;

    private static final List<String> VALID_ROLES = List.of(
            "Data steward",
            "Clinical reviewer",
            "Safety reviewer",
            "Content team",
            "Admin"
    );

    // Create a staff account
    public Staff createStaff(Staff staff) {

        if (staff.getStaffId() == null
                || staff.getStaffId().isBlank()
                || staff.getStaffId().length() > 10) {
            throw new IllegalArgumentException(
                    "Invalid staff ID"
            );
        }

        if (staff.getLogin() == null
                || staff.getLogin().isBlank()
                || staff.getLogin().length() > 100) {
            throw new IllegalArgumentException(
                    "Invalid login"
            );
        }

        if (staff.getPasswordHash() == null
                || staff.getPasswordHash().isBlank()
                || staff.getPasswordHash().length() > 255) {
            throw new IllegalArgumentException(
                    "Password hash is required"
            );
        }

        if (staffRepository.existsById(staff.getStaffId())) {
            throw new IllegalStateException(
                    "Staff ID already exists"
            );
        }

        if (staffRepository.existsByLogin(staff.getLogin())) {
            throw new IllegalStateException(
                    "Login already exists"
            );
        }

        validateRole(staff.getRole());

        staff.setActive(true);
        staff.setMfaEnabled(true);

        return staffRepository.save(staff);
    }

    // Get all staff members
    @Transactional(readOnly = true)
    public List<Staff> getAllStaff() {
        return staffRepository.findAll();
    }

    // Get staff member by ID
    @Transactional(readOnly = true)
    public Staff getStaffById(String staffId) {

        return staffRepository.findById(staffId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Staff member not found")
                );
    }

    // Get staff member by login
    @Transactional(readOnly = true)
    public Staff getStaffByLogin(String login) {

        return staffRepository.findByLogin(login)
                .orElseThrow(() ->
                        new IllegalArgumentException("Staff member not found")
                );
    }

    // Update staff role
    public Staff updateStaffRole(
            String staffId,
            String newRole) {

        Staff staff = getStaffById(staffId);

        validateRole(newRole);

        staff.setRole(newRole);

        return staffRepository.save(staff);
    }

    // Activate a staff account
    public Staff activateStaff(String staffId) {

        Staff staff = getStaffById(staffId);

        staff.setActive(true);

        return staffRepository.save(staff);
    }

    // Deactivate a staff account
    public Staff deactivateStaff(String staffId) {

        Staff staff = getStaffById(staffId);

        staff.setActive(false);

        return staffRepository.save(staff);
    }

    private void validateRole(String role) {

        if (role == null || !VALID_ROLES.contains(role)) {
            throw new IllegalArgumentException(
                    "Invalid staff role"
            );
        }
    }
}
