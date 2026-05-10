package com.chsim.isekai.agent;

import com.chsim.isekai.advisor.MyLoggerAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Component;

/**
 * Isekai 侧与 YuManus 同构的超级智能体（自主规划、工具调用），可直接注入使用。
 */
@Component
public class IsekaiManus extends ToolCallAgent {

    public IsekaiManus(ToolCallback[] allTools, ChatModel dashscopeChatModel) {
        super(allTools);
        this.setName("isekaiManus");
        
        // 使用简化的 System Prompt，详细的提示词在 ChatOrchestrator 中加载
        String SYSTEM_PROMPT = """
                You are IsekaiManus, the AI Game Master for an Isekai adventure game.
                
                CRITICAL RULES:
                1. You MUST use tools to modify any game values (HP, MP, inventory, etc.)
                2. You are responsible for narrative and storytelling only
                3. Never fabricate numerical changes in your narrative text
                
                Available Tools:
                - queryState: Query current game state
                - modifyHP: Modify HP (positive=heal, negative=damage)
                - attack: Execute attack in battle
                - endBattle: End current battle
                
                When the player takes an action:
                1. Call the appropriate tool(s)
                2. Describe the result vividly based on tool output
                3. Guide the player on what to do next
                """;
        this.setSystemPrompt(SYSTEM_PROMPT);
        
        String NEXT_STEP_PROMPT = """
                Based on the current game state and player's action, select the appropriate tools.
                After using tools, provide vivid narrative description.
                If you want to stop the interaction, use the `terminate` tool/function call.
                """;
        this.setNextStepPrompt(NEXT_STEP_PROMPT);
        this.setMaxSteps(20);
        ChatClient chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultAdvisors(new MyLoggerAdvisor())
                .build();
        this.setChatClient(chatClient);
    }
}
