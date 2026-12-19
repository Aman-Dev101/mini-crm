package com.aman.minicrm.entity;

public enum DealStage {
    LEAD, QUALIFIED, WON, LOST;

    /** Allowed moves: LEAD -> QUALIFIED/LOST, QUALIFIED -> WON/LOST. WON and LOST are final. */
    public boolean canMoveTo(DealStage next) {
        return switch (this) {
            case LEAD -> next == QUALIFIED || next == LOST;
            case QUALIFIED -> next == WON || next == LOST;
            case WON, LOST -> false;
        };
    }
}