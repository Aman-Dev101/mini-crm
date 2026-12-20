package com.aman.minicrm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AccountRequest(
        @NotBlank @Size(max = 200) String name,
        @Size(max = 100) String industry,
        @Size(max = 255) String website,
        Long ownerId) { // optional: defaults to the caller; only admins may assign someone else
}