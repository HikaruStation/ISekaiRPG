package com.chsim.isekai.tools;

import com.chsim.isekai.game.GameService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

/**
 * 攻击工具 - 处理战斗中的攻击行为
 */
@Component
public class AttackTool {

    private final GameService gameService;

    public AttackTool(GameService gameService) {
        this.gameService = gameService;
    }

    @Tool(description = """
            Execute an attack from a party member to an enemy during battle.
            This will calculate damage and modify enemy HP.
            
            Parameters:
            - attackerId: ID of the attacking party member
            - targetId: ID of the target enemy
            - skillName: Name of the skill/attack used (optional, defaults to "basic attack")
            
            Returns: Description of the attack result including damage dealt.
            
            Example:
            - attackerId: "kazuma", targetId: "giant_toad_1", skillName: "basic attack"
            - attackerId: "megumin", targetId: "giant_toad_1", skillName: "explosion"
            """)
    public String attack(String attackerId, String targetId, String skillName) {
        return gameService.attack(attackerId, targetId, skillName);
    }
}
