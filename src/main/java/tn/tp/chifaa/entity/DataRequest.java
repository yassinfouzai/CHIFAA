package tn.tp.chifaa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "data_requests")
@Getter
@Setter
@NoArgsConstructor
public class DataRequest {

    @Id
    @Column(name = "request_id", length = 7)
    private String requestId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_pid")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "handled_by")
    private Staff handledBy;

    @Column(name = "record_type", nullable = false, length = 25)
    private String recordType;

    @Column(name = "received_at", nullable = false)
    private LocalDate receivedAt;

    @Column(name = "closed_at")
    private LocalDate closedAt;

    @Column(columnDefinition = "TEXT")
    private String outcome;

    @Column(name = "inpdp_notified", nullable = false)
    private boolean inpdpNotified;
}
