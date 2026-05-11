package com.chatflow.user.controller;

import com.chatflow.user.dto.UpdateProfileRequest;
import com.chatflow.user.dto.UpdateSettingsRequest;
import com.chatflow.user.dto.UserResponse;
import com.chatflow.user.dto.UserSearchResult;
import com.chatflow.user.dto.UserSettings;
import com.chatflow.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/yo")
    public ResponseEntity<UserResponse> getCurrentUser(@AuthenticationPrincipal Long userId) {
        log.debug("Getting current user: {}", userId);
        return ResponseEntity.ok(userService.getCurrentUser(userId));
    }

    @PutMapping("/yo")
    public ResponseEntity<UserResponse> updateProfile(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        log.info("Updating profile for user: {}", userId);
        return ResponseEntity.ok(userService.updateProfile(userId, request));
    }

    @PutMapping(value = "/yo/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, String>> updateAvatar(
            @AuthenticationPrincipal Long userId,
            @RequestParam("file") MultipartFile file
    ) {
        log.info("Updating avatar for user: {}", userId);
        String avatarUrl = userService.updateAvatar(userId, file);
        return ResponseEntity.ok(Map.of("avatarUrl", avatarUrl));
    }

    @DeleteMapping("/yo/avatar")
    public ResponseEntity<Void> deleteAvatar(@AuthenticationPrincipal Long userId) {
        log.info("Deleting avatar for user: {}", userId);
        userService.deleteAvatar(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/yo/preferencias")
    public ResponseEntity<UserSettings> getSettings(@AuthenticationPrincipal Long userId) {
        log.debug("Getting settings for user: {}", userId);
        return ResponseEntity.ok(userService.getSettings(userId));
    }

    @PutMapping("/yo/preferencias")
    public ResponseEntity<UserSettings> updateSettings(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody UpdateSettingsRequest request
    ) {
        log.info("Updating settings for user: {}", userId);
        return ResponseEntity.ok(userService.updateSettings(userId, request));
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<UserSearchResult>> searchUsers(
            @AuthenticationPrincipal Long userId,
            @RequestParam("q") String query
    ) {
        log.debug("Searching users with query: {} by user: {}", query, userId);
        return ResponseEntity.ok(userService.searchUsers(query, userId));
    }

    @GetMapping("/{username}")
    public ResponseEntity<UserResponse> getPublicProfile(
            @AuthenticationPrincipal Long userId,
            @PathVariable String username
    ) {
        log.debug("Getting public profile for: {} by user: {}", username, userId);
        return ResponseEntity.ok(userService.getPublicProfile(username, userId));
    }
}
