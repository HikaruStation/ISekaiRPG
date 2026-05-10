package com.chsim.isekai.game;

import com.chsim.isekai.agent.IsekaiManus;
import com.chsim.isekai.game.domain.GameErrorCode;
import com.chsim.isekai.game.domain.GameException;
import com.chsim.isekai.game.dto.GameSnapshot;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Chat 编排层（R-7）
 * 负责：
 * 1. 加载 System 提示词模板
 * 2. 组装 Prompt（System + 快照 + 历史 + 用户输入）
 * 3. 调用 IsekaiManus 处理 Tool 调用循环
 * 4. 返回最终叙事文本
 */
@Service
@Slf4j
public class ChatOrchestrator {

    private final IsekaiManus isekaiManus;
    private final GameService gameService;
    private final String systemPrompt;

    public ChatOrchestrator(IsekaiManus isekaiManus, GameService gameService) {
        this.isekaiManus = isekaiManus;
        this.gameService = gameService;
        this.systemPrompt = loadSystemPrompt();
    }

    /**
     * 处理用户输入，返回 AI 叙事
     */
    public String chat(String userInput) {
        if (userInput == null || userInput.isBlank()) {
            throw new GameException(GameErrorCode.INVALID_REQUEST, "用户输入不能为空");
        }

        // 1. 获取当前游戏快照
        GameSnapshot snapshot = gameService.snapshot();

        // 2. 组装完整的 Prompt
        String fullPrompt = buildPrompt(snapshot, userInput);

        // 3. 获取历史消息
        List<Message> history = gameService.getMessageHistory();
        
        // 4. 调用 IsekaiManus
        try {
            log.info("用户输入: {}", userInput);
            log.info("当前模式: {}, 关卡: {}", snapshot.mode(), snapshot.levelId());
            
            // 设置历史消息
            isekaiManus.setMessageList(new ArrayList<>(history));
            
            // 执行 Agent 循环（传入完整的 Prompt）
            String result = isekaiManus.run(fullPrompt);
            
            // 5. 保存消息历史
            gameService.saveMessageHistory(isekaiManus.getMessageList());
            
            log.info("AI 响应: {}", result);
            return result;
            
        } catch (Exception e) {
            log.error("Chat 编排失败", e);
            throw new GameException(GameErrorCode.AI_UNAVAILABLE, "AI 服务暂时不可用: " + e.getMessage());
        }
    }

    /**
     * 构建完整的 Prompt
     */
    private String buildPrompt(GameSnapshot snapshot, String userInput) {
        StringBuilder prompt = new StringBuilder();
        
        // 添加当前游戏状态
        prompt.append("【当前游戏状态】\n");
        prompt.append(formatSnapshot(snapshot));
        prompt.append("\n\n");
        
        // 添加用户输入
        prompt.append("【玩家行动】\n");
        prompt.append(userInput);
        
        return prompt.toString();
    }

    /**
     * 格式化快照为可读文本
     */
    private String formatSnapshot(GameSnapshot snapshot) {
        StringBuilder sb = new StringBuilder();
        
        sb.append(String.format("模式: %s\n", snapshot.mode()));
        sb.append(String.format("关卡: %s\n", snapshot.levelId()));
        sb.append(String.format("位置: %s\n", snapshot.location()));
        
        sb.append("\n队伍:\n");
        snapshot.party().forEach(member -> {
            sb.append(String.format("- %s (%s) HP: %d/%d, MP: %d/%d\n",
                    member.name(), member.role(), member.hp(), member.maxHp(),
                    member.mp(), member.maxMp()));
        });
        
        sb.append("\n背包:\n");
        if (snapshot.inventory().isEmpty()) {
            sb.append("- 空\n");
        } else {
            snapshot.inventory().forEach(item -> {
                sb.append(String.format("- %s x%d\n", item.name(), item.quantity()));
            });
        }
        
        if (snapshot.battle() != null) {
            sb.append("\n战斗状态:\n");
            sb.append(String.format("回合: %d\n", snapshot.battle().turn()));
            sb.append("敌人:\n");
            snapshot.battle().enemies().forEach(enemy -> {
                String status = enemy.hp() <= 0 ? " [已击败]" : "";
                sb.append(String.format("- %s HP: %d/%d%s\n",
                        enemy.name(), Math.max(0, enemy.hp()), enemy.maxHp(), status));
            });
        }
        
        if (snapshot.lastNarration() != null && !snapshot.lastNarration().isBlank()) {
            sb.append("\n上次叙事:\n");
            sb.append(snapshot.lastNarration());
        }
        
        return sb.toString();
    }

    /**
     * 加载 System 提示词模板
     */
    private String loadSystemPrompt() {
        try {
            ClassPathResource resource = new ClassPathResource("prompts/system-v1.txt");
            return resource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("加载 System 提示词失败", e);
            // 返回一个简化的默认提示词
            return """
                    你是 Isekai 游戏的 AI 叙事者和游戏主持人。
                    
                    核心规则：
                    1. 所有数值修改（HP、MP、道具数量等）必须通过 Tool 调用
                    2. 你只负责叙事，不能在文本中直接编造数值变化
                    3. 使用生动的语言描述游戏世界和战斗场景
                    
                    可用 Tools：
                    - queryState: 查询游戏状态
                    - modifyHP: 修改 HP（正数=治疗，负数=伤害）
                    - attack: 执行攻击
                    - endBattle: 结束战斗
                    """;
        }
    }

    /**
     * 重置对话历史（用于开始新关卡等场景）
     */
    public void resetHistory() {
        gameService.clearMessageHistory();
        log.info("对话历史已重置");
    }
}
