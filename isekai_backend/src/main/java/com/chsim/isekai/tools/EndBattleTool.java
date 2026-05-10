package com.chsim.isekai.tools;

import com.chsim.isekai.game.GameService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

/**
 * 结束战斗工具 - 当所有敌人被击败时调用
 */
@Component
public class EndBattleTool {

    private final GameService gameService;

    public EndBattleTool(GameService gameService) {
        this.gameService = gameService;
    }

    @Tool(description = """
            End the current battle when all enemies are defeated.
            This will transition the game from BATTLE mode back to LOBBY mode.
            
            Parameters:
            - victory: true if player won, false if player lost
            
            Returns: Battle result summary and rewards (if victory).
            
            Note: Only call this when all enemies have HP <= 0 (victory) or all party members have HP <= 0 (defeat).
            """)
    public String endBattle(boolean victory) {
        return gameService.endBattle(victory);
    }
}
