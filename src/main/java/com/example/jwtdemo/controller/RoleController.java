package com.example.jwtdemo.controller;

import java.util.List;

import com.example.jwtdemo.entity.Role;
import com.example.jwtdemo.mapper.RoleMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    private final RoleMapper roleMapper;

    public RoleController(RoleMapper roleMapper) {
        this.roleMapper = roleMapper;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Role> allRoles() {
        return roleMapper.findAll();
    }
}
