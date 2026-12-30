package com.raikiservices.licensemanager.user;

import com.raikiservices.licensemanager.common.security.JwtAuthenticationFilter.AuthenticatedUser;
import com.raikiservices.licensemanager.user.dto.UpdateCompanyRequest;
import com.raikiservices.licensemanager.user.dto.UserProfileResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/api/customer/profile")
    public UserProfileResponse getMyProfile(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return userService.toProfileResponse(userService.getById(currentUser.id()));
    }

    @PutMapping("/api/customer/profile/company")
    public UserProfileResponse updateCompany(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @Valid @RequestBody UpdateCompanyRequest request
    ) {
        return userService.updateCompanyName(currentUser.id(), request.companyName());
    }

    @GetMapping("/api/admin/users")
    public List<UserProfileResponse> listAllUsers() {
        return userService.getAllUsers();
    }
}
