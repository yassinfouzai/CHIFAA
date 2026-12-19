package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.DataRequest;
import tn.tp.chifaa.entity.Staff;

import tn.tp.chifaa.repository.StaffRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class DataDeletionService {

    private static final String DELETION_REQUEST = "Deletion request";

    private final DataRequestService dataRequestService;
    private final StaffRepository staffRepository;

    // Patient submits a deletion request
    public DataRequest requestDeletion(
            UUID userPid,
            String requestId) {

        return dataRequestService.createRequest(
                userPid,
                requestId,
                DELETION_REQUEST
        );
    }

    // Get deletion requests belonging to a patient
    @Transactional(readOnly = true)
    public List<DataRequest> getUserDeletionRequests(UUID userPid) {

        return dataRequestService.getUserRequests(userPid)
                .stream()
                .filter(request ->
                        DELETION_REQUEST.equals(request.getRecordType())
                )
                .toList();
    }

    // Get all pending deletion requests (staff operation)
    @Transactional(readOnly = true)
    public List<DataRequest> getPendingDeletionRequests() {

        return dataRequestService.getOpenRequests()
                .stream()
                .filter(request ->
                        DELETION_REQUEST.equals(request.getRecordType())
                )
                .toList();
    }

    // Review and record the outcome of a deletion request
    public DataRequest reviewDeletionRequest(
            String requestId,
            String staffId,
            String outcome) {

        if (outcome == null || outcome.isBlank()) {
            throw new IllegalArgumentException(
                    "Review outcome cannot be empty"
            );
        }

        DataRequest request =
                dataRequestService.getRequestById(requestId);

        if (!DELETION_REQUEST.equals(request.getRecordType())) {
            throw new IllegalArgumentException(
                    "This is not a deletion request"
            );
        }

        if (request.getClosedAt() != null) {
            throw new IllegalStateException(
                    "This deletion request has already been closed"
            );
        }

        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Staff member not found"
                        )
                );

        if (!staff.isActive()) {
            throw new IllegalStateException(
                    "Inactive staff cannot review deletion requests"
            );
        }

        if (!"Data steward".equals(staff.getRole())
                && !"Admin".equals(staff.getRole())) {
            throw new IllegalStateException(
                    "Only a data steward or admin can review deletion requests"
            );
        }

        dataRequestService.assignRequest(requestId, staffId);

        return dataRequestService.closeRequest(requestId, outcome);
    }
}
