package com.aman.minicrm.security;

import com.aman.minicrm.entity.Role;

public record CurrentUser(Long id, Role role) {

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}