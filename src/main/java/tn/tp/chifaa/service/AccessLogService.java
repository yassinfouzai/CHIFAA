package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.AccessLog;
import tn.tp.chifaa.entity.Staff;

import tn.tp.chifaa.repository.AccessLogRepository;
import tn.tp.chifaa.repository.StaffRepository;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AccessLogService {

    private static final Set<String> ALLOWED_ACTIONS =
            Set.of("Read", "Export", "Edit", "Delete");
    private static final Set<String> ALLOWED_PURPOSES =
            Set.of("Safety follow-up", "Support", "Analysis",
                    "Maintenance", "Audit", "Other");

    private final AccessLogRepository accessLogRepository;
    private final StaffRepository staffRepository;

    // Record a staff member's access to a record
    public AccessLog createLog(
            String staffId,
            String tableName,
            String recordRef,
            String action,
            String purpose) {

        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Staff member not found")
                );

        if (!staff.isActive()) {
            throw new IllegalStateException(
                    "Inactive staff cannot access records"
            );
        }

        if (tableName == null || tableName.isBlank()
                || tableName.length() > 50) {
            throw new IllegalArgumentException(
                    "Invalid table name"
            );
        }

        if (recordRef == null || recordRef.isBlank()
                || recordRef.length() > 50) {
            throw new IllegalArgumentException(
                    "Invalid record reference"
            );
        }

        if (!ALLOWED_ACTIONS.contains(action)) {
            throw new IllegalArgumentException(
                    "Invalid action"
            );
        }

        if (!ALLOWED_PURPOSES.contains(purpose)) {
            throw new IllegalArgumentException(
                    "Invalid access purpose"
            );
        }

        AccessLog log = new AccessLog();

        log.setStaff(staff);
        log.setTableName(tableName);
        log.setRecordRef(recordRef);
        log.setAction(action);
        log.setPurpose(purpose);

        return accessLogRepository.save(log);
    }

    // Get all access logs (authorized staff only)
    @Transactional(readOnly = true)
    public List<AccessLog> getAllLogs() {

        return accessLogRepository
                .findAllByOrderByAccessedAtDesc();
    }

    // Get logs for a particular staff member
    @Transactional(readOnly = true)
    public List<AccessLog> getStaffLogs(String staffId) {

        if (!staffRepository.existsById(staffId)) {
            throw new IllegalArgumentException(
                    "Staff member not found"
            );
        }

        return accessLogRepository
                .findByStaff_StaffIdOrderByAccessedAtDesc(staffId);
    }

    // Get one log by ID
    @Transactional(readOnly = true)
    public AccessLog getLogById(UUID logId) {

        return accessLogRepository.findById(logId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Access log not found")
                );
    }
}
