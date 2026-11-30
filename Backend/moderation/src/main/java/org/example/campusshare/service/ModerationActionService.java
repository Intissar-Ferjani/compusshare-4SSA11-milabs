package org.example.campusshare.service;

import lombok.RequiredArgsConstructor;
import org.example.campusshare.entity.ModerationAction;
import org.example.campusshare.repository.ModerationActionRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ModerationActionService {
    
    private final ModerationActionRepository moderationActionRepository;
    
    public ModerationAction createModerationAction(ModerationAction moderationAction) {
        return moderationActionRepository.save(moderationAction);
    }
    
    public List<ModerationAction> getAllModerationActions() {
        return moderationActionRepository.findAll();
    }
    
    public Optional<ModerationAction> getModerationActionById(Long id) {
        return moderationActionRepository.findById(id);
    }
    
    public ModerationAction updateModerationAction(Long id, ModerationAction moderationAction) {
        moderationAction.setId(id);
        return moderationActionRepository.save(moderationAction);
    }
    
    public void deleteModerationAction(Long id) {
        moderationActionRepository.deleteById(id);
    }
}
