package tn.tp.chifaa.service;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.tp.chifaa.entity.GameModule;
import tn.tp.chifaa.repository.GameModuleRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class GameModuleService {

    private final GameModuleRepository gameModuleRepository;

    public GameModule createModule(GameModule module) {

        if (module.getModuleId() == null
                || !module.getModuleId().matches("^GM-[0-9]{2}$")) {
            throw new IllegalArgumentException("Invalid module ID");
        }

        if (gameModuleRepository.existsById(module.getModuleId())) {
            throw new IllegalArgumentException("Module already exists");
        }

        if (module.getTitle() == null || module.getTitle().isBlank()) {
            throw new IllegalArgumentException("Module title is required");
        }

        if (module.getTopic() == null || module.getTopic().isBlank()) {
            throw new IllegalArgumentException("Module topic is required");
        }

        module.setActive(true);

        return gameModuleRepository.save(module);
    }

    @Transactional(readOnly = true)
    public List<GameModule> getAllModules() {
        return gameModuleRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<GameModule> getActiveModules() {
        return gameModuleRepository.findAll()
                .stream()
                .filter(GameModule::isActive)
                .toList();
    }

    @Transactional(readOnly = true)
    public GameModule getModuleById(String moduleId) {

        return gameModuleRepository.findById(moduleId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Module not found"));
    }

    public GameModule updateModule(String moduleId, GameModule updatedModule) {

        GameModule existing = getModuleById(moduleId);

        if (updatedModule.getTitle() != null
                && !updatedModule.getTitle().isBlank()) {
            existing.setTitle(updatedModule.getTitle());
        }

        if (updatedModule.getTopic() != null
                && !updatedModule.getTopic().isBlank()) {
            existing.setTopic(updatedModule.getTopic());
        }

        return gameModuleRepository.save(existing);
    }

    public GameModule activateModule(String moduleId) {

        GameModule module = getModuleById(moduleId);
        module.setActive(true);

        return gameModuleRepository.save(module);
    }

    public GameModule deactivateModule(String moduleId) {

        GameModule module = getModuleById(moduleId);
        module.setActive(false);

        return gameModuleRepository.save(module);
    }
}
