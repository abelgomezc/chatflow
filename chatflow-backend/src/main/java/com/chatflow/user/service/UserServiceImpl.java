package com.chatflow.user.service;

import com.chatflow.common.exception.UserNotFoundException;
import com.chatflow.file.service.FileService;
import com.chatflow.user.dto.UpdateProfileRequest;
import com.chatflow.user.dto.UpdateSettingsRequest;
import com.chatflow.user.dto.UserResponse;
import com.chatflow.user.dto.UserSearchResult;
import com.chatflow.user.dto.UserSettings;
import com.chatflow.user.entity.User;
import com.chatflow.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final FileService fileService;

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(Long userId) {
        User user = findUserById(userId);
        return UserResponse.fromEntity(user);
    }

    @Override
    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        log.info("Updating profile for user: {}", userId);
        User user = findUserById(userId);

        if (request.fullName() != null && !request.fullName().isBlank()) {
            user.setFullName(request.fullName());
        }
        if (request.bio() != null) {
            user.setBio(request.bio().isBlank() ? null : request.bio());
        }
        if (request.statusMessage() != null) {
            user.setStatusMessage(request.statusMessage().isBlank() ? null : request.statusMessage());
        }

        user = userRepository.save(user);
        log.info("Profile updated for user: {}", userId);
        return UserResponse.fromEntity(user);
    }

    @Override
    @Transactional
    public String updateAvatar(Long userId, MultipartFile file) {
        log.info("Updating avatar for user: {}", userId);
        User user = findUserById(userId);

        // Eliminar avatar anterior si existe
        if (user.getAvatarUrl() != null) {
            try {
                fileService.deleteFile(user.getAvatarUrl());
            } catch (Exception e) {
                log.warn("Could not delete old avatar: {}", e.getMessage());
            }
        }

        // Subir nuevo avatar
        String avatarUrl = fileService.uploadAvatar(file, userId);
        user.setAvatarUrl(avatarUrl);
        userRepository.save(user);

        log.info("Avatar updated for user: {}", userId);
        return avatarUrl;
    }

    @Override
    @Transactional
    public void deleteAvatar(Long userId) {
        log.info("Deleting avatar for user: {}", userId);
        User user = findUserById(userId);

        if (user.getAvatarUrl() != null) {
            try {
                fileService.deleteFile(user.getAvatarUrl());
            } catch (Exception e) {
                log.warn("Could not delete avatar: {}", e.getMessage());
            }
            user.setAvatarUrl(null);
            userRepository.save(user);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserSettings getSettings(Long userId) {
        User user = findUserById(userId);
        return UserSettings.fromEntity(user);
    }

    @Override
    @Transactional
    public UserSettings updateSettings(Long userId, UpdateSettingsRequest request) {
        log.info("Updating settings for user: {}", userId);
        User user = findUserById(userId);

        if (request.theme() != null) {
            user.setTheme(request.theme());
        }
        if (request.language() != null) {
            user.setLanguage(request.language());
        }
        if (request.notificationsEnabled() != null) {
            user.setNotificationsEnabled(request.notificationsEnabled());
        }
        if (request.soundEnabled() != null) {
            user.setSoundEnabled(request.soundEnabled());
        }

        user = userRepository.save(user);
        log.info("Settings updated for user: {}", userId);
        return UserSettings.fromEntity(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserSearchResult> searchUsers(String query, Long currentUserId) {
        if (query == null || query.trim().length() < 2) {
            return List.of();
        }

        return userRepository.searchUsers(query.trim(), currentUserId).stream()
            .map(UserSearchResult::fromEntity)
            .limit(20)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getPublicProfile(String username, Long currentUserId) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> UserNotFoundException.byUsername(username));

        if (!user.getActive()) {
            throw UserNotFoundException.byUsername(username);
        }

        return UserResponse.publicProfile(user);
    }

    @Override
    @Transactional
    public void updateLastSeen(Long userId) {
        userRepository.findById(userId).ifPresent(user -> {
            user.setLastSeen(LocalDateTime.now());
            userRepository.save(user);
        });
    }

    private User findUserById(Long userId) {
        return userRepository.findById(userId)
            .orElseThrow(() -> UserNotFoundException.byId(userId));
    }
}
