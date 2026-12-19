package tn.tp.chifaa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.tp.chifaa.entity.GameModule;

@Repository
public interface GameModuleRepository
        extends JpaRepository<GameModule, String> {
}