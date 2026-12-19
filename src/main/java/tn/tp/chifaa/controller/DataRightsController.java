package tn.tp.chifaa.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tn.tp.chifaa.entity.DataRequest;
import tn.tp.chifaa.service.AccessControlService;
import tn.tp.chifaa.service.AccessLogService;
import tn.tp.chifaa.service.DataDeletionService;
import tn.tp.chifaa.service.DataExportService;
import tn.tp.chifaa.service.DataRequestService;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class DataRightsController {

    private final AccessControlService accessControlService;
    private final DataExportService dataExportService;
    private final DataDeletionService dataDeletionService;
    private final DataRequestService dataRequestService;
    private final AccessLogService accessLogService;

    @GetMapping("/api/users/{userPid}/data-export")
    public Map<String, Object> export(
            @PathVariable UUID userPid, Authentication authentication) {
        accessControlService.requireUser(authentication, userPid);
        return dataExportService.exportUserData(userPid);
    }

    @PostMapping("/api/users/{userPid}/deletion-requests")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> requestDeletion(
            @PathVariable UUID userPid, Authentication authentication) {
        accessControlService.requireUser(authentication, userPid);
        return request(dataDeletionService.requestDeletion(
                userPid, null));
    }

    @PostMapping("/api/users/{userPid}/data-requests")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createRequest(
            @PathVariable UUID userPid,
            @Valid @RequestBody CreateRequest body,
            Authentication authentication) {
        accessControlService.requireUser(authentication, userPid);
        return request(dataRequestService.createRequest(
                userPid, null, body.recordType()));
    }

    @GetMapping("/api/users/{userPid}/data-requests")
    public List<Map<String, Object>> userRequests(
            @PathVariable UUID userPid, Authentication authentication) {
        accessControlService.requireUser(authentication, userPid);
        return dataRequestService.getUserRequests(userPid).stream()
                .map(this::request).toList();
    }

    @GetMapping("/api/backoffice/data-requests")
    @PreAuthorize("hasAnyRole('Data steward', 'Admin')")
    public List<Map<String, Object>> openRequests(
            Authentication authentication) {
        return dataRequestService.getOpenRequests().stream()
                .map(item -> {
                    accessLogService.createLog(authentication.getName(),
                            "data_requests", item.getRequestId(), "Read",
                            "Support");
                    return request(item);
                }).toList();
    }

    @PostMapping("/api/backoffice/data-requests/{requestId}/close")
    @PreAuthorize("hasAnyRole('Data steward', 'Admin')")
    public Map<String, Object> closeRequest(
            @PathVariable String requestId,
            @Valid @RequestBody CloseRequest body,
            Authentication authentication) {
        accessLogService.createLog(authentication.getName(), "data_requests",
                requestId, "Edit", "Support");
        dataRequestService.assignRequest(requestId, authentication.getName());
        return request(dataRequestService.closeRequest(
                requestId, body.outcome()));
    }

    @PostMapping("/api/backoffice/data-requests/{requestId}/inpdp-notified")
    @PreAuthorize("hasAnyRole('Data steward', 'Admin')")
    public Map<String, Object> markNotified(
            @PathVariable String requestId,
            Authentication authentication) {
        accessLogService.createLog(authentication.getName(), "data_requests",
                requestId, "Edit", "Audit");
        return request(dataRequestService.markInpdpNotified(requestId));
    }

    private Map<String, Object> request(DataRequest request) {
        return Map.of(
                "requestId", request.getRequestId(),
                "userPid", request.getUser() == null ? ""
                        : request.getUser().getUserPid().toString(),
                "recordType", request.getRecordType(),
                "receivedAt", request.getReceivedAt(),
                "closedAt", request.getClosedAt() == null
                        ? "" : request.getClosedAt(),
                "outcome", request.getOutcome() == null
                        ? "" : request.getOutcome(),
                "handledBy", request.getHandledBy() == null
                        ? "" : request.getHandledBy().getStaffId(),
                "inpdpNotified", request.isInpdpNotified());
    }

    public record CloseRequest(@NotBlank String outcome) { }
    public record CreateRequest(@NotBlank String recordType) { }
}
