package com.aman.minicrm.dto;

import com.aman.minicrm.entity.Activity;
import com.aman.minicrm.entity.ActivityType;

import java.time.Instant;

public record ActivityResponse(
        Long id,
        Long dealId,
        Long userId,
        String userName,
        ActivityType type,
        String notes,
        Instant activityDate,
        Instant createdAt) {

    public static ActivityResponse from(Activity a) {
        return new ActivityResponse(a.getId(), a.getDeal().getId(),
                a.getUser().getId(), a.getUser().getFullName(),
                a.getType(), a.getNotes(), a.getActivityDate(), a.getCreatedAt());
    }
}