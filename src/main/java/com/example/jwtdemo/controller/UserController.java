package com.example.jwtdemo.controller;

import java.util.List;

import com.example.jwtdemo.dto.AssignRoleRequest;
import com.example.jwtdemo.dto.UserSummary;
import com.example.jwtdemo.mapper.RoleMapper;
import com.example.jwtdemo.mapper.UserMapper;
import com.example.jwtdemo.service.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;

    public UserController(UserMapper userMapper, RoleMapper roleMapper) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
    }

    @GetMapping("/me")
    public UserSummary currentUser(@AuthenticationPrincipal UserPrincipal principal) {
        return userMapper.findByIdWithRoles(principal.getId())
                .map(UserSummary::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserSummary> allUsers() {
        return userMapper.findAllWithRoles().stream()
                .map(UserSummary::from)
                .toList();
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN') or #userId == principal.id")
    public UserSummary userById(@PathVariable Long userId) {
        return userMapper.findByIdWithRoles(userId)
                .map(UserSummary::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    @PostMapping("/{userId}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public UserSummary assignRole(@PathVariable Long userId, @Valid @RequestBody AssignRoleRequest request) {
        ensureUserExists(userId);
        Long roleId = roleMapper.findByName(request.roleName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Role not found"))
                .getId();

        userMapper.insertUserRole(userId, roleId);
        return userMapper.findByIdWithRoles(userId)
                .map(UserSummary::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    @DeleteMapping("/{userId}/roles/{roleName}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void removeRole(@PathVariable Long userId, @PathVariable String roleName) {
        ensureUserExists(userId);
        Long roleId = roleMapper.findByName(roleName)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Role not found"))
                .getId();
        userMapper.deleteUserRole(userId, roleId);
    }

    private void ensureUserExists(Long userId) {
        if (userMapper.findByIdWithRoles(userId).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
    }
}
