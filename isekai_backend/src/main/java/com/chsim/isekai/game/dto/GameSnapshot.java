package com.chsim.isekai.game.dto;

import com.chsim.isekai.game.domain.GameMode;

import java.util.List;
import java.util.Map;

public record GameSnapshot(
        int schemaVersion,
        GameMode mode,
        String levelId,
        String location,
        List<PartyMemberSnapshot> party,
        List<InventoryItemSnapshot> inventory,
        BattleSnapshot battle,
        Map<String, Object> flags,
        String lastNarration
) {
}
