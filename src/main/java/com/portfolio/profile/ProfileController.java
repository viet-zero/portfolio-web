package com.portfolio.profile;

import com.portfolio.entity.User;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController {
    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) { this.profileService = profileService; }

    @GetMapping("/me")
    public ProfileResponse getOwnProfile(@AuthenticationPrincipal User user) {
        return profileService.getOwnProfile(user);
    }

    @PutMapping("/me")
    public ProfileResponse updateOwnProfile(@AuthenticationPrincipal User user,
                                            @Valid @RequestBody ProfileUpdateRequest request) {
        return profileService.updateOwnProfile(user, request);
    }

    @GetMapping("/{userId}")
    public ProfileResponse getPublicProfile(@PathVariable Long userId) {
        return profileService.getPublicProfile(userId);
    }
}
