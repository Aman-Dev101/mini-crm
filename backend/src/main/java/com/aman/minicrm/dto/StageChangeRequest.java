package com.aman.minicrm.dto;

import com.aman.minicrm.entity.DealStage;
import jakarta.validation.constraints.NotNull;

public record StageChangeRequest(@NotNull DealStage stage) {
}