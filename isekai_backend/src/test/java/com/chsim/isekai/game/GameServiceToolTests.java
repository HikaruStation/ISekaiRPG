package com.chsim.isekai.game;

import com.chsim.isekai.game.domain.GameException;
import com.chsim.isekai.game.domain.GameMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * GameService Tool 方法单测（S-2）
 */
class GameServiceToolTests {

    private GameService gameService;

    @BeforeEach
    void setUp() {
        gameService = new GameService();
    }

    // ========== QueryState Tests ==========

    @Test
    void queryStateWithPartyTypeReturnsPartyInfo() {
        String result = gameService.queryState("party");

        assertThat(result).contains("【队伍信息】");
        assertThat(result).contains("佐藤和真");
        assertThat(result).contains("HP:");
    }

    @Test
    void queryStateWithInventoryTypeReturnsInventoryInfo() {
        String result = gameService.queryState("inventory");

        assertThat(result).contains("【背包信息】");
        assertThat(result).contains("小型治疗药水");
        assertThat(result).contains("x2");
    }

    @Test
    void queryStateWithBattleTypeWhenNotInBattle() {
        String result = gameService.queryState("battle");

        assertThat(result).contains("【战斗信息】");
        assertThat(result).contains("当前不在战斗中");
    }

    @Test
    void queryStateWithAllTypeReturnsCompleteInfo() {
        String result = gameService.queryState("all");

        assertThat(result).contains("【游戏状态】");
        assertThat(result).contains("模式：LOBBY");
        assertThat(result).contains("【队伍信息】");
        assertThat(result).contains("【背包信息】");
    }

    // ========== ModifyHP Tests ==========

    @Test
    void modifyHPWithPositiveAmountHealsCharacter() {
        // 先造成伤害
        gameService.modifyHP("kazuma", -10, "test damage");
        
        // 然后治疗
        String result = gameService.modifyHP("kazuma", 5, "healing potion");

        assertThat(result).contains("佐藤和真");
        assertThat(result).contains("恢复");
        assertThat(result).contains("5 HP");
        assertThat(result).contains("healing potion");
    }

    @Test
    void modifyHPWithNegativeAmountDamagesCharacter() {
        String result = gameService.modifyHP("kazuma", -8, "enemy attack");

        assertThat(result).contains("佐藤和真");
        assertThat(result).contains("受到");
        assertThat(result).contains("8 HP");
        assertThat(result).contains("enemy attack");
    }

    @Test
    void modifyHPWithInvalidTargetThrowsException() {
        assertThatThrownBy(() -> gameService.modifyHP("invalid_id", 10, "test"))
                .isInstanceOf(GameException.class)
                .hasMessageContaining("目标不存在");
    }

    @Test
    void modifyHPWithEmptyTargetIdThrowsException() {
        assertThatThrownBy(() -> gameService.modifyHP("", 10, "test"))
                .isInstanceOf(GameException.class)
                .hasMessageContaining("targetId 不能为空");
    }

    // ========== Attack Tests ==========

    @Test
    void attackWhenNotInBattleThrowsException() {
        assertThatThrownBy(() -> gameService.attack("kazuma", "giant_toad_1", "basic attack"))
                .isInstanceOf(GameException.class)
                .hasMessageContaining("当前不在战斗中");
    }

    @Test
    void attackInBattleDamagesEnemy() {
        // 先开始战斗
        gameService.act(new com.chsim.isekai.game.dto.GameActRequest(
                com.chsim.isekai.game.domain.ActionType.START_LEVEL,
                null,
                java.util.Map.of("levelId", "1-1")
        ));

        String result = gameService.attack("kazuma", "giant_toad_1", "basic attack");

        assertThat(result).contains("佐藤和真");
        assertThat(result).contains("攻击");
        assertThat(result).contains("巨型蟾蜍");
        assertThat(result).contains("造成");
        assertThat(result).contains("点伤害");
    }

    @Test
    void attackWithInvalidAttackerThrowsException() {
        // 先开始战斗
        gameService.act(new com.chsim.isekai.game.dto.GameActRequest(
                com.chsim.isekai.game.domain.ActionType.START_LEVEL,
                null,
                java.util.Map.of("levelId", "1-1")
        ));

        assertThatThrownBy(() -> gameService.attack("invalid_id", "giant_toad_1", "basic attack"))
                .isInstanceOf(GameException.class)
                .hasMessageContaining("攻击者不存在");
    }

    @Test
    void attackWithInvalidTargetThrowsException() {
        // 先开始战斗
        gameService.act(new com.chsim.isekai.game.dto.GameActRequest(
                com.chsim.isekai.game.domain.ActionType.START_LEVEL,
                null,
                java.util.Map.of("levelId", "1-1")
        ));

        assertThatThrownBy(() -> gameService.attack("kazuma", "invalid_enemy", "basic attack"))
                .isInstanceOf(GameException.class)
                .hasMessageContaining("目标不存在");
    }

    // ========== EndBattle Tests ==========

    @Test
    void endBattleWhenNotInBattleThrowsException() {
        assertThatThrownBy(() -> gameService.endBattle(true))
                .isInstanceOf(GameException.class)
                .hasMessageContaining("当前不在战斗中");
    }

    @Test
    void endBattleWithVictoryWhenEnemiesAliveThrowsException() {
        // 先开始战斗
        gameService.act(new com.chsim.isekai.game.dto.GameActRequest(
                com.chsim.isekai.game.domain.ActionType.START_LEVEL,
                null,
                java.util.Map.of("levelId", "1-1")
        ));

        assertThatThrownBy(() -> gameService.endBattle(true))
                .isInstanceOf(GameException.class)
                .hasMessageContaining("还有敌人未被击败");
    }

    @Test
    void endBattleWithVictoryAfterDefeatingShouldSucceed() {
        // 先开始战斗
        gameService.act(new com.chsim.isekai.game.dto.GameActRequest(
                com.chsim.isekai.game.domain.ActionType.START_LEVEL,
                null,
                java.util.Map.of("levelId", "1-1")
        ));

        // 击败敌人
        gameService.modifyHP("giant_toad_1", -100, "test defeat");

        // 结束战斗
        String result = gameService.endBattle(true);

        assertThat(result).contains("战斗胜利");
        assertThat(gameService.snapshot().mode()).isEqualTo(GameMode.LOBBY);
    }

    @Test
    void endBattleWithDefeatShouldSucceed() {
        // 先开始战斗
        gameService.act(new com.chsim.isekai.game.dto.GameActRequest(
                com.chsim.isekai.game.domain.ActionType.START_LEVEL,
                null,
                java.util.Map.of("levelId", "1-1")
        ));

        // 直接认输
        String result = gameService.endBattle(false);

        assertThat(result).contains("战斗失败");
        assertThat(gameService.snapshot().mode()).isEqualTo(GameMode.LOBBY);
    }
}
