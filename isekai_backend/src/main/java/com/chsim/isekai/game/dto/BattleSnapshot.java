package com.chsim.isekai.game.dto;

import java.util.List;

public record BattleSnapshot(
        String battleId,
        int turn,
        List<EnemySnapshot> enemies
) {
}
