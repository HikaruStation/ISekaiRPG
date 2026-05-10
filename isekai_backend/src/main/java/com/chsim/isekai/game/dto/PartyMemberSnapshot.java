package com.chsim.isekai.game.dto;

import java.util.List;

public record PartyMemberSnapshot(
        String id,
        String name,
        String role,
        int hp,
        int maxHp,
        int mp,
        int maxMp,
        List<String> status
) {
}
