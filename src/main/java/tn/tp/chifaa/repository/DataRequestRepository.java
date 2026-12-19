package tn.tp.chifaa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.tp.chifaa.entity.DataRequest;

import java.util.List;
import java.util.UUID;

public interface DataRequestRepository
        extends JpaRepository<DataRequest, String> {

    List<DataRequest> findByUser_UserPidOrderByReceivedAtDesc(
            UUID userPid
    );

    List<DataRequest> findByClosedAtIsNullOrderByReceivedAtAsc();
}
