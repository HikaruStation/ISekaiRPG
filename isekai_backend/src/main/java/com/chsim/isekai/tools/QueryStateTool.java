package com.chsim.isekai.tools;

import com.chsim.isekai.game.GameService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

/**
 * 查询状态工具 - 获取当前游戏状态的详细信息
 */
@Component
public class QueryStateTool {

    private final GameService gameService;

    public QueryStateTool(GameService gameService) {
        this.gameService = gameService;
    }

    @Tool(description = """
            Query current game state information.
            Use this to get detailed information about party members, inventory, or battle status.
            
            Parameters:
            - queryType: Type of query - "party", "inventory", "battle", or "all"
            
            Returns: Formatted text description of the requested information.
            
            Example:
            - queryType: "party" - returns all party members with HP/MP
            - queryType: "inventory" - returns all items with quantities
            - queryType: "battle" - returns current battle status and enemies
            - queryType: "all" - returns complete game state
            """)
    public String queryState(String queryType) {
        return gameService.queryState(queryType);
    }
}
