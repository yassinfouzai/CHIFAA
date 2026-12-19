package tn.tp.chifaa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.tp.chifaa.entity.Message;

import java.util.List;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {

    List<Message> findBySession_SessionIdOrderByMessageTimestampAsc(
            UUID sessionId
    );
}
