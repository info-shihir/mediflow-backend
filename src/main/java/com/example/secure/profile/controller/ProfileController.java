package com.example.secure.profile.controller;

import com.example.secure.audit.AuditService;
import com.example.secure.common.model.ApiResponse;
import com.example.secure.common.model.ApiResponseEntityFactory;
import com.example.secure.profile.dto.ChangePasswordDto;
import com.example.secure.profile.dto.ProfileResponse;
import com.example.secure.profile.dto.ProfileUpdateDto;
import com.example.secure.profile.service.ProfileService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/profile", produces = {"application/json"})
@RequiredArgsConstructor
public class ProfileController {

    private final ApiResponseEntityFactory responseFactory;
    private final ProfileService profileService;
    private final AuditService auditService;

    @GetMapping
    public ResponseEntity<ApiResponse<ProfileResponse>> me(Authentication authentication) {
        return responseFactory.getResponse(profileService.getProfile(authentication.getName()));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<ProfileResponse>> update(
        @RequestBody ProfileUpdateDto dto,
        Authentication authentication) {
        return responseFactory.updateResponse(
            "Profile updated successfully.",
            profileService.updateProfile(authentication.getName(), dto));
    }

    @PutMapping("/password")
    public ResponseEntity<ApiResponse<String>> changePassword(
        @Valid @RequestBody ChangePasswordDto dto,
        Authentication authentication) {
        profileService.changePassword(authentication.getName(), dto);
        return responseFactory.updateResponse("Password changed successfully.", "ok");
    }

    @GetMapping("/activity")
    public ResponseEntity<ApiResponse<List<AuditService.AuditView>>> activity(
        Authentication authentication,
        @RequestParam(defaultValue = "25") int limit) {
        return responseFactory.getResponse(
            auditService.recentForPrincipal(authentication.getName(), Math.min(limit, 100)));
    }
}
