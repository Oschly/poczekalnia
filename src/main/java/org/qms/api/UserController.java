package org.qms.api;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.qms.pojo.request.auth.PasswordUpdateRequest;
import org.qms.pojo.request.auth.UserDetailsUpdateRequest;
import org.qms.pojo.response.MessageResponse;
import org.qms.pojo.response.user.UserResponse;
import org.qms.services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/user")
public class UserController {
    private final UserService userService;

    @GetMapping("/list/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PatchMapping("/update/account-details")
    @PreAuthorize("isAuthenticated()")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<MessageResponse> updateUserDetails(
            @Valid @RequestBody UserDetailsUpdateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        userService.updateUserDetails(userDetails.getUsername(), request);
        return ResponseEntity.ok(new MessageResponse("User details updated successfully"));
    }

    @PatchMapping("/update/password")
    @PreAuthorize("isAuthenticated()")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<MessageResponse> updatePassword(
            @Valid @RequestBody PasswordUpdateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        userService.updatePassword(userDetails.getUsername(), request);
        return ResponseEntity.ok(new MessageResponse("Password changed successfully"));
    }
}