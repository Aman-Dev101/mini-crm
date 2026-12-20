package com.aman.minicrm.dto;

import com.aman.minicrm.entity.Role;
import com.aman.minicrm.entity.User;

public record UserSummary(Long id, String fullName, String email, Role role) {

    public static UserSummary from(User u) {
        return new UserSummary(u.getId(), u.getFullName(), u.getEmail(), u.getRole());
    }
}