package org.example.campusshare.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.campusshare.entity.ModerationAction;
import org.example.campusshare.enums.Decision;
import org.example.campusshare.service.ModerationActionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/moderation-actions")
@RequiredArgsConstructor
public class ModerationActionController {
    
    private final ModerationActionService moderationActionService;
    
    @PostMapping
    public ResponseEntity<ModerationAction> createModerationAction(@Valid @RequestBody ModerationAction moderationAction) {
        ModerationAction created = moderationActionService.createModerationAction(moderationAction);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/rules-check")
    public ResponseEntity<Map<String, Object>> checkModerationRules(
            @RequestParam Long reportId,
            @RequestParam Decision decision) {
        return ResponseEntity.ok(moderationActionService.checkModerationRules(reportId, decision));
    }
    
    @GetMapping
    public ResponseEntity<List<ModerationAction>> getAllModerationActions() {
        List<ModerationAction> actions = moderationActionService.getAllModerationActions();
        return ResponseEntity.ok(actions);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ModerationAction> getModerationActionById(@PathVariable Long id) {
        return moderationActionService.getModerationActionById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/report/{reportId}")
    public ResponseEntity<List<ModerationAction>> getActionsByReportId(@PathVariable Long reportId) {
        return ResponseEntity.ok(moderationActionService.getActionsByReportId(reportId));
    }

    @GetMapping("/admin/{adminId}")
    public ResponseEntity<List<ModerationAction>> getActionsByAdminId(@PathVariable Long adminId) {
        return ResponseEntity.ok(moderationActionService.getActionsByAdminId(adminId));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ModerationAction> updateModerationAction(
            @PathVariable Long id,
            @RequestBody ModerationAction moderationAction) {
        ModerationAction updated = moderationActionService.updateModerationAction(id, moderationAction);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModerationAction(@PathVariable Long id) {
        moderationActionService.deleteModerationAction(id);
        return ResponseEntity.noContent().build();
    }
}
