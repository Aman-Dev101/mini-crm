package com.aman.minicrm.service;

import com.aman.minicrm.dto.DashboardResponse;
import com.aman.minicrm.dto.DashboardResponse.StageSummary;
import com.aman.minicrm.dto.StageTotal;
import com.aman.minicrm.entity.DealStage;
import com.aman.minicrm.repository.DealRepository;
import com.aman.minicrm.security.AccessControl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final DealRepository deals;
    private final AccessControl access;

    public DashboardService(DealRepository deals, AccessControl access) {
        this.deals = deals;
        this.access = access;
    }

    @Transactional(readOnly = true)
    public DashboardResponse summary() {
        Long scope = access.ownerScope(); // null for admins, the user's id for sales reps
        List<StageTotal> rows = (scope == null)
                ? deals.totalsByStage()
                : deals.totalsByStageForOwner(scope);

        Map<DealStage, StageTotal> byStage = new EnumMap<>(DealStage.class);
        for (StageTotal row : rows) {
            byStage.put(row.stage(), row);
        }

        List<StageSummary> stages = new ArrayList<>();
        long totalDeals = 0;
        long wonCount = 0;
        long lostCount = 0;
        BigDecimal openValue = BigDecimal.ZERO;
        BigDecimal wonValue = BigDecimal.ZERO;

        // Always return all four stages, even those with no deals, so the UI can draw every column.
        for (DealStage stage : DealStage.values()) {
            StageTotal row = byStage.get(stage);
            long count = (row == null) ? 0 : row.count();
            BigDecimal total = (row == null) ? BigDecimal.ZERO : row.total();

            stages.add(new StageSummary(stage, count, total));
            totalDeals += count;

            switch (stage) {
                case LEAD, QUALIFIED -> openValue = openValue.add(total);
                case WON -> {
                    wonValue = total;
                    wonCount = count;
                }
                case LOST -> lostCount = count;
            }
        }

        long closed = wonCount + lostCount;
        Double winRate = (closed == 0) ? null : Math.round(wonCount * 1000.0 / closed) / 10.0;

        return new DashboardResponse(stages, totalDeals, openValue, wonValue, winRate);
    }
}