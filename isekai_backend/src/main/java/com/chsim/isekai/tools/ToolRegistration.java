package com.chsim.isekai.tools;

import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 集中的工具注册类（与 yu-ai-agent 的 ToolRegistration 结构一致，可按需扩展更多 Tool）
 */
@Configuration
public class ToolRegistration {

    private final QueryStateTool queryStateTool;
    private final ModifyHPTool modifyHPTool;
    private final AttackTool attackTool;
    private final EndBattleTool endBattleTool;

    public ToolRegistration(
            QueryStateTool queryStateTool,
            ModifyHPTool modifyHPTool,
            AttackTool attackTool,
            EndBattleTool endBattleTool) {
        this.queryStateTool = queryStateTool;
        this.modifyHPTool = modifyHPTool;
        this.attackTool = attackTool;
        this.endBattleTool = endBattleTool;
    }

    @Bean
    public ToolCallback[] allTools() {
        TerminateTool terminateTool = new TerminateTool();
        return ToolCallbacks.from(
                terminateTool,
                queryStateTool,
                modifyHPTool,
                attackTool,
                endBattleTool
        );
    }
}
