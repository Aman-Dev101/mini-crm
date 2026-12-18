package com.aman.minicrm.dto;

import com.aman.minicrm.entity.Account;

import java.time.Instant;

public record AccountResponse(
        Long id,
        String name,
        String industry,
        String website,
        Long ownerId,
        String ownerName,
        Instant createdAt) {

    public static AccountResponse from(Account a) {
        return new AccountResponse(a.getId(), a.getName(), a.getIndustry(), a.getWebsite(),
                a.getOwner().getId(), a.getOwner().getFullName(), a.getCreatedAt());
    }
}