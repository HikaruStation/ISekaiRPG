package com.chsim.isekai.game.domain;

public class InventoryStack {

    private final String itemId;
    private final String name;
    private final ItemType type;
    private int quantity;

    public InventoryStack(String itemId, String name, ItemType type, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("quantity must not be negative");
        }
        this.itemId = itemId;
        this.name = name;
        this.type = type;
        this.quantity = quantity;
    }

    public String getItemId() {
        return itemId;
    }

    public String getName() {
        return name;
    }

    public ItemType getType() {
        return type;
    }

    public int getQuantity() {
        return quantity;
    }

    public boolean consumeOne() {
        if (quantity <= 0) {
            return false;
        }
        quantity -= 1;
        return true;
    }
}
