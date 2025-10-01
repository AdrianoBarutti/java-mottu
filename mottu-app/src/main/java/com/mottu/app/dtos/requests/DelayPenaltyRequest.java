package com.mottu.app.dtos.requests;

public record DelayPenaltyRequest(
        Integer days,
        Double percentage
) {
}
