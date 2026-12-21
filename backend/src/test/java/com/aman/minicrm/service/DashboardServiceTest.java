package com.aman.minicrm.service;

import com.aman.minicrm.dto.DashboardResponse;
import com.aman.minicrm.dto.StageTotal;
import com.aman.minicrm.entity.DealStage;
import com.aman.minicrm.repository.DealRepository;
import com.aman.minicrm.security.AccessControl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    DealRepository deals;
    @Mock
    AccessControl access;

    @InjectMocks
    DashboardService service;

    private static StageTotal row(DealStage stage, long count, String total) {
        return new StageTotal(stage, count, new BigDecimal(total));
    }

    @Test
    void fillsMissingStagesAndComputesTotals() {
        when(access.ownerScope()).thenReturn(null);
        when(deals.totalsByStage()).thenReturn(List.of(
                row(DealStage.LEAD, 2, "300.00"),
                row(DealStage.QUALIFIED, 1, "700.00"),
                row(DealStage.WON, 3, "1000.00")));

        DashboardResponse response = service.summary();

        assertThat(response.stages())
                .extracting(DashboardResponse.StageSummary::stage)
                .containsExactly(DealStage.LEAD, DealStage.QUALIFIED, DealStage.WON, DealStage.LOST);
        assertThat(response.stages().get(3).count()).isZero();
        assertThat(response.stages().get(3).totalAmount()).isEqualByComparingTo("0");
        assertThat(response.totalDeals()).isEqualTo(6);
        assertThat(response.openPipelineValue()).isEqualByComparingTo("1000.00");
        assertThat(response.wonValue()).isEqualByComparingTo("1000.00");
        assertThat(response.winRatePercent()).isEqualTo(100.0);
    }

    @Test
    void winRateUsesOnlyWonAndLostDeals() {
        when(access.ownerScope()).thenReturn(null);
        when(deals.totalsByStage()).thenReturn(List.of(
                row(DealStage.LEAD, 10, "5000.00"),
                row(DealStage.WON, 1, "100.00"),
                row(DealStage.LOST, 3, "300.00")));

        assertThat(service.summary().winRatePercent()).isEqualTo(25.0);
    }

    @Test
    void winRateIsNullWhenNothingIsClosed() {
        when(access.ownerScope()).thenReturn(null);
        when(deals.totalsByStage()).thenReturn(List.of(row(DealStage.LEAD, 4, "400.00")));

        assertThat(service.summary().winRatePercent()).isNull();
    }

    @Test
    void salesRepsGetOwnerScopedTotals() {
        when(access.ownerScope()).thenReturn(2L);
        when(deals.totalsByStageForOwner(2L)).thenReturn(List.of(row(DealStage.QUALIFIED, 1, "2500.00")));

        DashboardResponse response = service.summary();

        assertThat(response.totalDeals()).isEqualTo(1);
        assertThat(response.openPipelineValue()).isEqualByComparingTo("2500.00");
        verify(deals, never()).totalsByStage();
    }
}
