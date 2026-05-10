package com.chsim.isekai.game.domain;

import java.util.ArrayList;
import java.util.List;

public class CharacterState {

    private final String id;
    private final String name;
    private final String role;
    private int hp;
    private final int maxHp;
    private int mp;
    private final int maxMp;
    private final List<String> status = new ArrayList<>();

    public CharacterState(String id, String name, String role, int maxHp, int maxMp) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.maxHp = maxHp;
        this.maxMp = maxMp;
        this.hp = maxHp;
        this.mp = maxMp;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getMp() {
        return mp;
    }

    public int getMaxMp() {
        return maxMp;
    }

    public List<String> getStatus() {
        return List.copyOf(status);
    }

    public void heal(int amount) {
        if (amount <= 0) {
            return;
        }
        hp = Math.min(maxHp, hp + amount);
    }

    public void damage(int amount) {
        if (amount <= 0) {
            return;
        }
        hp = Math.max(0, hp - amount);
    }
}
