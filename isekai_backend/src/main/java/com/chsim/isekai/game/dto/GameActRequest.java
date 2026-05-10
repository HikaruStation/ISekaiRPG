package com.chsim.isekai.game.dto;

import com.chsim.isekai.game.domain.ActionType;

import java.util.Map;

public record GameActRequest(
        ActionType actionType,
        String message,
        Map<String, Object> payload,
        Map<String, Object> clientContext
) {
}
