package com.campusshare.user.service;

import com.campusshare.user.dto.ProfileRequest;
import com.campusshare.user.dto.ProfileResponse;
import com.campusshare.user.entity.Profile;
import com.campusshare.user.exception.ResourceNotFoundException;
import com.campusshare.user.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final UserService userService;

    @Transactional(readOnly = true)
    public List<ProfileResponse> getAllProfiles() {
        return profileRepository.findAll().stream()
                .map(ProfileResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(UUID userId) {
        return ProfileResponse.from(findProfile(userId));
    }

    /** Met à jour le profil, ou le crée si le compte n'en a pas encore. */
    @Transactional
    public ProfileResponse saveProfile(UUID userId, ProfileRequest request) {
        Profile profile = profileRepository.findByUserId(userId)
                .orElseGet(() -> Profile.builder().user(userService.findUser(userId)).build());

        profile.setFirstName(request.firstName());
        profile.setLastName(request.lastName());
        profile.setUniversity(request.university());
        profile.setField(request.field());
        profile.setLevel(request.level());
        if (request.bio() != null) {
            profile.setBio(request.bio());
        }
        return ProfileResponse.from(profileRepository.save(profile));
    }

    /** Supprime le profil sans toucher au compte. */
    @Transactional
    public void deleteProfile(UUID userId) {
        Profile profile = findProfile(userId);
        profile.getUser().setProfile(null);
        profileRepository.delete(profile);
    }

    private Profile findProfile(UUID userId) {
        return profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profil", userId));
    }
}
