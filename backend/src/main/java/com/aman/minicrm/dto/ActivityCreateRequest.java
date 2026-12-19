package com.aman.minicrm.dto;

import com.aman.minicrm.entity.ActivityType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record ActivityCreateRequest(
        @NotNull Long userId, // temporary: replaced by the logged-in user once JWT is added
        @NotNull ActivityType type,
        @Size(max = 2000) String notes,
        Instant activityDate) {
}