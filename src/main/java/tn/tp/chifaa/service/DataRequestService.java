package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.DataRequest;
import tn.tp.chifaa.entity.User;
import tn.tp.chifaa.entity.Staff;

import tn.tp.chifaa.repository.DataRequestRepository;
import tn.tp.chifaa.repository.UserRepository;
import tn.tp.chifaa.repository.StaffRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.security.SecureRandom;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class DataRequestService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Set<String> ALLOWED_RECORD_TYPES = Set.of(
            "Access request", "Rectification", "Deletion request",
            "Consent withdrawal", "Incident / breach");

    private final DataRequestRepository dataRequestRepository;
    private final UserRepository userRepository;
    private final StaffRepository staffRepository;

    // Create a data request for a patient
    public DataRequest createRequest(
            UUID userPid,
            String requestId,
            String recordType) {

        if (requestId == null || requestId.isBlank()) {
            requestId = generateRequestId();
        }
        if (requestId.length() > 7
                || !requestId.matches("^REQ-[0-9]{3}$")) {
            throw new IllegalArgumentException(
                    "Invalid request ID"
            );
        }

        if (recordType == null || !ALLOWED_RECORD_TYPES.contains(recordType)) {
            throw new IllegalArgumentException(
                    "Invalid data request type"
            );
        }

        if (dataRequestRepository.existsById(requestId)) {
            throw new IllegalStateException(
                    "Request ID already exists"
            );
        }

        User user = userRepository.findById(userPid)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        DataRequest request = new DataRequest();

        request.setRequestId(requestId);
        request.setUser(user);
        request.setRecordType(recordType);
        request.setReceivedAt(LocalDate.now());
        request.setInpdpNotified(false);

        return dataRequestRepository.save(request);
    }

    private String generateRequestId() {
        String requestId;
        int attempts = 0;
        do {
            requestId = "REQ-" + String.format("%03d",
                    RANDOM.nextInt(1000));
            attempts++;
            if (attempts > 1000) {
                throw new IllegalStateException(
                        "Could not allocate a unique data request ID");
            }
        } while (dataRequestRepository.existsById(requestId));
        return requestId;
    }

    // Get all requests (staff operation)
    @Transactional(readOnly = true)
    public List<DataRequest> getAllRequests() {
        return dataRequestRepository.findAll();
    }

    // Get requests belonging to one patient
    @Transactional(readOnly = true)
    public List<DataRequest> getUserRequests(UUID userPid) {

        return dataRequestRepository
                .findByUser_UserPidOrderByReceivedAtDesc(userPid);
    }

    // Get requests that have not been closed
    @Transactional(readOnly = true)
    public List<DataRequest> getOpenRequests() {

        return dataRequestRepository
                .findByClosedAtIsNullOrderByReceivedAtAsc();
    }

    // Get a request by ID
    @Transactional(readOnly = true)
    public DataRequest getRequestById(String requestId) {

        return dataRequestRepository.findById(requestId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Request not found")
                );
    }

    // Assign a staff member to handle a request
    public DataRequest assignRequest(
            String requestId,
            String staffId) {

        DataRequest request = getRequestById(requestId);

        if (request.getClosedAt() != null) {
            throw new IllegalStateException(
                    "This request is already closed"
            );
        }

        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Staff member not found")
                );

        if (!staff.isActive()) {
            throw new IllegalStateException(
                    "Inactive staff cannot handle requests"
            );
        }

        request.setHandledBy(staff);

        return dataRequestRepository.save(request);
    }

    // Record INPDP notification
    public DataRequest markInpdpNotified(String requestId) {

        DataRequest request = getRequestById(requestId);

        if (request.getClosedAt() != null) {
            throw new IllegalStateException(
                    "Cannot modify a closed request"
            );
        }

        request.setInpdpNotified(true);

        return dataRequestRepository.save(request);
    }

    // Close a request
    public DataRequest closeRequest(
            String requestId,
            String outcome) {

        DataRequest request = getRequestById(requestId);

        if (request.getClosedAt() != null) {
            throw new IllegalStateException(
                    "Request is already closed"
            );
        }

        if (outcome == null || outcome.isBlank()) {
            throw new IllegalArgumentException(
                    "An outcome is required to close the request"
            );
        }

        request.setOutcome(outcome);
        request.setClosedAt(LocalDate.now());

        return dataRequestRepository.save(request);
    }
}
