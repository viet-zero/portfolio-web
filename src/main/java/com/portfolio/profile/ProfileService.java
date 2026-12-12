package com.portfolio.profile;

import com.portfolio.entity.User;
import com.portfolio.entity.UserProfile;
import com.portfolio.repository.UserProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProfileService {
    private final UserProfileRepository profileRepository;

    public ProfileService(UserProfileRepository profileRepository) { this.profileRepository = profileRepository; }

    @Transactional
    public ProfileResponse getOwnProfile(User user) {
        UserProfile profile = profileRepository.findByUser_Id(user.getId())
            .orElseGet(() -> profileRepository.save(new UserProfile(user, user.getFullName())));
        return toResponse(profile);
    }

    @Transactional
    public ProfileResponse updateOwnProfile(User user, ProfileUpdateRequest request) {
        UserProfile profile = profileRepository.findByUser_Id(user.getId())
            .orElseGet(() -> new UserProfile(user, user.getFullName()));
        profile.setDisplayName(request.getDisplayName().trim());
        profile.setBio(cleanOptional(request.getBio()));
        profile.setCountry(cleanOptional(request.getCountry()));
        profile.setTimezone(cleanOptional(request.getTimezone()));
        return toResponse(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public ProfileResponse getPublicProfile(Long userId) {
        UserProfile profile = profileRepository.findByUser_Id(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hồ sơ"));
        return toResponse(profile);
    }

    private String cleanOptional(String value) {
        if (value == null || value.isBlank()) return null;
        return value.trim();
    }

    private ProfileResponse toResponse(UserProfile profile) {
        return new ProfileResponse(profile.getUser().getId(), profile.getDisplayName(), profile.getBio(),
            profile.getCountry(), profile.getTimezone());
    }
}
