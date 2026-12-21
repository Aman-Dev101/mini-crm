package com.aman.minicrm.entity;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class DealStageTest {

    @ParameterizedTest(name = "{0} can move to {1}")
    @CsvSource({"LEAD,QUALIFIED", "LEAD,LOST", "QUALIFIED,WON", "QUALIFIED,LOST"})
    void allowedMoves(DealStage from, DealStage to) {
        assertThat(from.canMoveTo(to)).isTrue();
    }

    @ParameterizedTest(name = "{0} cannot move to {1}")
    @CsvSource({
            "LEAD,LEAD", "LEAD,WON",
            "QUALIFIED,LEAD", "QUALIFIED,QUALIFIED",
            "WON,LEAD", "WON,QUALIFIED", "WON,WON", "WON,LOST",
            "LOST,LEAD", "LOST,QUALIFIED", "LOST,WON", "LOST,LOST"})
    void forbiddenMoves(DealStage from, DealStage to) {
        assertThat(from.canMoveTo(to)).isFalse();
    }
}