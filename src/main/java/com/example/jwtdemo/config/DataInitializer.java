package com.example.jwtdemo.config;

import java.util.Optional;

import com.example.jwtdemo.entity.Role;
import com.example.jwtdemo.entity.User;
import com.example.jwtdemo.mapper.RoleMapper;
import com.example.jwtdemo.mapper.UserMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleMapper roleMapper;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleMapper roleMapper, UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.roleMapper = roleMapper;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        createRoleIfNotExists("ROLE_USER", "Default user role");
        createRoleIfNotExists("ROLE_MODERATOR", "Moderator role");
        createRoleIfNotExists("ROLE_ADMIN", "Administrator role");

        createUserIfNotExists("admin", "admin@example.com", "admin123",
                new String[]{"ROLE_ADMIN", "ROLE_MODERATOR", "ROLE_USER"});
        createUserIfNotExists("user", "user@example.com", "user123",
                new String[]{"ROLE_USER"});
    }

    private void createRoleIfNotExists(String roleName, String description) {
        Optional<Role> existingRole = roleMapper.findByName(roleName);
        if (existingRole.isPresent()) {
            return;
        }

        Role role = new Role();
        role.setName(roleName);
        role.setDescription(description);
        roleMapper.insertRole(role);
    }

    private void createUserIfNotExists(String username, String email, String password, String[] roles) {
        if (userMapper.existsByUsername(username)) {
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setEnabled(true);
        userMapper.insertUser(user);

        for (String roleName : roles) {
            roleMapper.findByName(roleName)
                    .ifPresent(role -> userMapper.insertUserRole(user.getId(), role.getId()));
        }
    }
}
