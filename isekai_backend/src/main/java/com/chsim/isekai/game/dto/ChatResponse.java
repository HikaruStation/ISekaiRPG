package com.chsim.isekai.game.dto;

/**
 * AI Chat 响应
 */
public record ChatResponse(
        String narrative,
        GameSnapshot snapshot
) {
}
