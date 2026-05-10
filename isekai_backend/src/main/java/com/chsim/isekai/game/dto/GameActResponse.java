package com.chsim.isekai.game.dto;

public record GameActResponse(
        GameReply reply,
        GameSnapshot snapshot
) {
}
