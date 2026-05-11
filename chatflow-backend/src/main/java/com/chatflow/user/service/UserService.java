package com.chatflow.user.service;

import com.chatflow.user.dto.UpdateProfileRequest;
import com.chatflow.user.dto.UpdateSettingsRequest;
import com.chatflow.user.dto.UserResponse;
import com.chatflow.user.dto.UserSearchResult;
import com.chatflow.user.dto.UserSettings;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface UserService {

    UserResponse getCurrentUser(Long userId);

    UserResponse updateProfile(Long userId, UpdateProfileRequest request);

    String updateAvatar(Long userId, MultipartFile file);

    void deleteAvatar(Long userId);

    UserSettings getSettings(Long userId);

    UserSettings updateSettings(Long userId, UpdateSettingsRequest request);

    List<UserSearchResult> searchUsers(String query, Long currentUserId);

    UserResponse getPublicProfile(String username, Long currentUserId);

    void updateLastSeen(Long userId);
}
