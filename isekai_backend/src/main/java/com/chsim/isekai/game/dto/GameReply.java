package com.chsim.isekai.game.dto;

import java.util.List;

public record GameReply(
        String text,
        String speaker,
        List<ToolEvent> toolEvents
) {
}
