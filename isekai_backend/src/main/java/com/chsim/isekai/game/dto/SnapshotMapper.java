package com.chsim.isekai.game.dto;

import com.chsim.isekai.game.domain.BattleState;
import com.chsim.isekai.game.domain.CharacterState;
import com.chsim.isekai.game.domain.EnemyState;
import com.chsim.isekai.game.domain.GameState;
import com.chsim.isekai.game.domain.InventoryStack;

public final class SnapshotMapper {

    private static final int SCHEMA_VERSION = 1;

    private SnapshotMapper() {
    }

    public static GameSnapshot toSnapshot(GameState state) {
        return new GameSnapshot(
                SCHEMA_VERSION,
                state.getMode(),
                state.getLevelId(),
                state.getLocation(),
                state.getParty().stream().map(SnapshotMapper::toPartyMemberSnapshot).toList(),
                state.getInventory().stream().map(SnapshotMapper::toInventoryItemSnapshot).toList(),
                toBattleSnapshot(state.getBattle()),
                state.getFlags(),
                state.getLastNarration()
        );
    }

    private static PartyMemberSnapshot toPartyMemberSnapshot(CharacterState member) {
        return new PartyMemberSnapshot(
                member.getId(),
                member.getName(),
                member.getRole(),
                member.getHp(),
                member.getMaxHp(),
                member.getMp(),
                member.getMaxMp(),
                member.getStatus()
        );
    }

    private static InventoryItemSnapshot toInventoryItemSnapshot(InventoryStack item) {
        return new InventoryItemSnapshot(
                item.getItemId(),
                item.getName(),
                item.getType(),
                item.getQuantity()
        );
    }

    private static BattleSnapshot toBattleSnapshot(BattleState battle) {
        if (battle == null) {
            return null;
        }
        return new BattleSnapshot(
                battle.getBattleId(),
                battle.getTurn(),
                battle.getEnemies().stream().map(SnapshotMapper::toEnemySnapshot).toList()
        );
    }

    private static EnemySnapshot toEnemySnapshot(EnemyState enemy) {
        return new EnemySnapshot(
                enemy.getId(),
                enemy.getName(),
                enemy.getHp(),
                enemy.getMaxHp(),
                enemy.getStatus()
        );
    }
}
