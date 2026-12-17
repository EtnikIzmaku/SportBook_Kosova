package com.sportbook.presentation.common.security.controller;

import com.sportbook.common.security.CurrentUser;
import com.sportbook.common.security.service.UserRoleManagementService;
import com.sportbook.presentation.common.security.dto.UserRolesRequest;
import com.sportbook.presentation.common.security.dto.UserRolesResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/users")
public class UserRoleManagementController {

    private final CurrentUser currentUser;
    private final UserRoleManagementService userRoleManagementService;

    public UserRoleManagementController(
            CurrentUser currentUser,
            UserRoleManagementService userRoleManagementService) {
        this.currentUser = currentUser;
        this.userRoleManagementService = userRoleManagementService;
    }

    @GetMapping
    public List<UserRolesResponse> getUsers() {
        return userRoleManagementService.getAllUsers(currentUser.getCurrentUser()).stream()
                .map(UserRolesResponse::from)
                .toList();
    }

    @PutMapping("/{userID}/roles")
    public UserRolesResponse setRoles(
            @PathVariable int userID,
            @Valid @RequestBody UserRolesRequest request) {
        return UserRolesResponse.from(userRoleManagementService.setRoles(
                currentUser.getCurrentUser(), userID, request.roles()));
    }
}
