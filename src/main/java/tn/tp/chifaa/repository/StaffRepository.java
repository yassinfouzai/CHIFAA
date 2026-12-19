package tn.tp.chifaa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.tp.chifaa.entity.Staff;

import java.util.Optional;

public interface StaffRepository extends JpaRepository<Staff, String> {

    Optional<Staff> findByLogin(String login);

    boolean existsByLogin(String login);
}
