package com.chsim.isekai.tools;

import com.chsim.isekai.game.GameService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

/**
 * HP 修改工具 - 处理伤害和治疗
 * 
 * 规则：
 * - amount > 0 表示治疗
 * - amount < 0 表示伤害
 * - HP 不会超过 maxHp，不会低于 0
 */
@Component
public class ModifyHPTool {

    private final GameService gameService;

    public ModifyHPTool(GameService gameService) {
        this.gameService = gameService;
    }

    @Tool(description = """
            Modify HP of a party member or enemy.
            Use positive amount for healing, negative for damage.
            
            Parameters:
            - targetId: ID of the target (party member or enemy)
            - amount: HP change amount (positive = heal, negative = damage)
            - reason: Description of why HP changed (e.g., "attacked by toad", "used potion")
            
            Example:
            - targetId: "kazuma", amount: -5, reason: "attacked by giant toad"
            - targetId: "giant_toad_1", amount: -8, reason: "kazuma's basic attack"
            - targetId: "aqua", amount: 15, reason: "healing spell"
            """)
    public String modifyHP(String targetId, int amount, String reason) {
        return gameService.modifyHP(targetId, amount, reason);
    }
}
