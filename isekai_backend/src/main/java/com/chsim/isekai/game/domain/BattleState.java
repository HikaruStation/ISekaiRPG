package com.chsim.isekai.game.domain;

import java.util.ArrayList;
import java.util.List;

public class BattleState {

    private final String battleId;
    private int turn;
    private final List<EnemyState> enemies = new ArrayList<>();

    public BattleState(String battleId, List<EnemyState> enemies) {
        this.battleId = battleId;
        this.turn = 1;
        this.enemies.addAll(enemies);
    }

    public String getBattleId() {
        return battleId;
    }

    public int getTurn() {
        return turn;
    }

    public List<EnemyState> getEnemies() {
        return List.copyOf(enemies);
    }

    public void nextTurn() {
        turn += 1;
    }
}
