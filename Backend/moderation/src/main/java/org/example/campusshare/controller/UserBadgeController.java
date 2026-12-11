package org.example.campusshare.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.campusshare.entity.UserBadge;
import org.example.campusshare.service.UserBadgeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/user-badges")
@RequiredArgsConstructor
public class UserBadgeController {
    
    private final UserBadgeService userBadgeService;
    
    @PostMapping
    public ResponseEntity<UserBadge> createUserBadge(@Valid @RequestBody UserBadge userBadge) {
        UserBadge created = userBadgeService.createUserBadge(userBadge);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @GetMapping
    public ResponseEntity<List<UserBadge>> getAllUserBadges() {
        List<UserBadge> userBadges = userBadgeService.getAllUserBadges();
        return ResponseEntity.ok(userBadges);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<UserBadge> getUserBadgeById(@PathVariable Long id) {
        return userBadgeService.getUserBadgeById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<UserBadge>> getUserBadgesByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(userBadgeService.getUserBadgesByUserId(userId));
    }

    @GetMapping("/badge/{badgeId}")
    public ResponseEntity<List<UserBadge>> getUserBadgesByBadgeId(@PathVariable Long badgeId) {
        return ResponseEntity.ok(userBadgeService.getUserBadgesByBadgeId(badgeId));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<UserBadge> updateUserBadge(@PathVariable Long id, @RequestBody UserBadge userBadge) {
        UserBadge updated = userBadgeService.updateUserBadge(id, userBadge);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUserBadge(@PathVariable Long id) {
        userBadgeService.deleteUserBadge(id);
        return ResponseEntity.noContent().build();
    }
}
