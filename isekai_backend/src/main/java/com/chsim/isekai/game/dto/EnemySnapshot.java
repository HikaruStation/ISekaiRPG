package com.chsim.isekai.game.dto;

import java.util.List;

public record EnemySnapshot(
        String id,
        String name,
        int hp,
        int maxHp,
        List<String> status
) {
}
