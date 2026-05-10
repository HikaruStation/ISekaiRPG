package com.chsim.isekai.game.domain;

import java.util.ArrayList;
import java.util.List;

public class EnemyState {

    private final String id;
    private final String name;
    private int hp;
    private final int maxHp;
    private final List<String> status = new ArrayList<>();

    public EnemyState(String id, String name, int maxHp) {
        this.id = id;
        this.name = name;
        this.maxHp = maxHp;
        this.hp = maxHp;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public List<String> getStatus() {
        return List.copyOf(status);
    }

    public void damage(int amount) {
        if (amount <= 0) {
            return;
        }
        hp = Math.max(0, hp - amount);
    }

    public void heal(int amount) {
        if (amount <= 0) {
            return;
        }
        hp = Math.min(maxHp, hp + amount);
    }
}
