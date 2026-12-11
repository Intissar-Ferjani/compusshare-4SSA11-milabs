package org.example.campusshare.controller;

import lombok.RequiredArgsConstructor;
import org.example.campusshare.dto.UserReputationDetailsDto;
import org.example.campusshare.entity.ReputationScore;
import org.example.campusshare.service.ReputationScoreService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/reputation-scores")
@RequiredArgsConstructor
public class ReputationScoreController {
    
    private final ReputationScoreService reputationScoreService;
    
    @PostMapping
    public ResponseEntity<ReputationScore> createReputationScore(@RequestBody ReputationScore reputationScore) {
        ReputationScore created = reputationScoreService.createReputationScore(reputationScore);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @GetMapping
    public ResponseEntity<List<ReputationScore>> getAllReputationScores() {
        List<ReputationScore> scores = reputationScoreService.getAllReputationScores();
        return ResponseEntity.ok(scores);
    }
    
    @GetMapping("/{userId}")
    public ResponseEntity<ReputationScore> getReputationScoreByUserId(@PathVariable Long userId) {
        return reputationScoreService.getReputationScoreByUserId(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{userId}/details")
    public ResponseEntity<UserReputationDetailsDto> getReputationDetailsByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(reputationScoreService.getUserReputationDetails(userId));
    }
    
    @PutMapping("/{userId}")
    public ResponseEntity<ReputationScore> updateReputationScore(
            @PathVariable Long userId,
            @RequestBody ReputationScore reputationScore) {
        ReputationScore updated = reputationScoreService.updateReputationScore(userId, reputationScore);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteReputationScore(@PathVariable Long userId) {
        reputationScoreService.deleteReputationScore(userId);
        return ResponseEntity.noContent().build();
    }
}
