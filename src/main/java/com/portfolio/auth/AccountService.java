package com.portfolio.auth;

import com.portfolio.entity.User;
import com.portfolio.repository.UserRepository;
import com.portfolio.entity.UserProfile;
import com.portfolio.repository.UserProfileRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccountService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserProfileRepository profileRepository;

    public AccountService(UserRepository userRepository, PasswordEncoder passwordEncoder, UserProfileRepository profileRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public AccountResponse register(RegisterRequest request) {
        if (request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mật khẩu không được vượt quá 72 byte UTF-8");
        }
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email này đã được đăng ký");
        }

        User user = new User(
            request.getFullName().trim(),
            normalizedEmail,
            passwordEncoder.encode(request.getPassword())
        );
        User saved = userRepository.save(user);
        profileRepository.save(new UserProfile(saved, saved.getFullName()));
        return new AccountResponse(saved.getId(), saved.getFullName(), saved.getEmail(), saved.getStatus().name());
    }
}
