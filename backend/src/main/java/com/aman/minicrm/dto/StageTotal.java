package com.aman.minicrm.dto;

import com.aman.minicrm.entity.DealStage;

import java.math.BigDecimal;

public record StageTotal(DealStage stage, Long count, BigDecimal total) {
}