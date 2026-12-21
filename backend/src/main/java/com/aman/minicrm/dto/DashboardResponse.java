package com.aman.minicrm.dto;

import com.aman.minicrm.entity.DealStage;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
        List<StageSummary> stages,
        long totalDeals,
        BigDecimal openPipelineValue,
        BigDecimal wonValue,
        Double winRatePercent) {

    public record StageSummary(DealStage stage, long count, BigDecimal totalAmount) {
    }
}