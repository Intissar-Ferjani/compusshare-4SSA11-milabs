package org.example.campusshare.service;

import lombok.RequiredArgsConstructor;
import org.example.campusshare.entity.UserBadge;
import org.example.campusshare.repository.UserBadgeRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserBadgeService {
    
    private final UserBadgeRepository userBadgeRepository;
    
    public UserBadge createUserBadge(UserBadge userBadge) {
        return userBadgeRepository.save(userBadge);
    }
    
    public List<UserBadge> getAllUserBadges() {
        return userBadgeRepository.findAll();
    }
    
    public Optional<UserBadge> getUserBadgeById(Long id) {
        return userBadgeRepository.findById(id);
    }
    
    public UserBadge updateUserBadge(Long id, UserBadge userBadge) {
        userBadge.setId(id);
        return userBadgeRepository.save(userBadge);
    }
    
    public void deleteUserBadge(Long id) {
        userBadgeRepository.deleteById(id);
    }
}
