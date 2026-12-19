package com.aman.minicrm.dto;

import com.aman.minicrm.entity.Contact;

import java.time.Instant;

public record ContactResponse(
        Long id,
        Long accountId,
        String accountName,
        String firstName,
        String lastName,
        String email,
        String phone,
        String jobTitle,
        Instant createdAt) {

    public static ContactResponse from(Contact c) {
        return new ContactResponse(c.getId(), c.getAccount().getId(), c.getAccount().getName(),
                c.getFirstName(), c.getLastName(), c.getEmail(), c.getPhone(),
                c.getJobTitle(), c.getCreatedAt());
    }
}