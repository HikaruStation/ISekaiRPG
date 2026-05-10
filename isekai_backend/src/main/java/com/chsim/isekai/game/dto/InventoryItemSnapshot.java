package com.chsim.isekai.game.dto;

import com.chsim.isekai.game.domain.ItemType;

public record InventoryItemSnapshot(
        String itemId,
        String name,
        ItemType type,
        int quantity
) {
}
