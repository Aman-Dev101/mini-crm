package com.aman.minicrm.dto;

import com.aman.minicrm.entity.Contact;
import com.aman.minicrm.entity.Deal;
import com.aman.minicrm.entity.DealStage;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record DealResponse(
        Long id,
        Long accountId,
        String accountName,
        Long contactId,
        String contactName,
        Long ownerId,
        String ownerName,
        String title,
        BigDecimal amount,
        DealStage stage,
        LocalDate expectedCloseDate,
        Instant createdAt,
        Instant updatedAt) {

    public static DealResponse from(Deal d) {
        Contact c = d.getContact();
        return new DealResponse(
                d.getId(),
                d.getAccount().getId(), d.getAccount().getName(),
                c == null ? null : c.getId(),
                c == null ? null : c.getFirstName() + " " + c.getLastName(),
                d.getOwner().getId(), d.getOwner().getFullName(),
                d.getTitle(), d.getAmount(), d.getStage(),
                d.getExpectedCloseDate(), d.getCreatedAt(), d.getUpdatedAt());
    }
}