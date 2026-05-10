package com.chsim.isekai.game;

import com.chsim.isekai.game.domain.ActionType;
import com.chsim.isekai.game.domain.CharacterState;
import com.chsim.isekai.game.domain.EnemyState;
import com.chsim.isekai.game.domain.GameErrorCode;
import com.chsim.isekai.game.domain.GameException;
import com.chsim.isekai.game.domain.GameMode;
import com.chsim.isekai.game.domain.GameState;
import com.chsim.isekai.game.domain.InventoryStack;
import com.chsim.isekai.game.dto.GameActRequest;
import com.chsim.isekai.game.dto.GameActResponse;
import com.chsim.isekai.game.dto.GameReply;
import com.chsim.isekai.game.dto.GameSnapshot;
import com.chsim.isekai.game.dto.SnapshotMapper;
import com.chsim.isekai.game.dto.ToolEvent;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class GameService {

    private final GameState gameState = new GameState();
    
    // R-9: 会话记忆管理
    private final List<Message> messageHistory = new ArrayList<>();
    private static final int MAX_HISTORY_SIZE = 20; // 最多保留 20 轮对话

    public GameSnapshot snapshot() {
        return SnapshotMapper.toSnapshot(gameState);
    }

    public GameActResponse act(GameActRequest request) {
        if (request == null || request.actionType() == null) {
            throw new GameException(GameErrorCode.INVALID_REQUEST, "actionType 不能为空");
        }

        GameReply reply = switch (request.actionType()) {
            case CHAT -> chat(request.message());
            case START_LEVEL -> startLevel(request.payload());
            case USE_ITEM -> useItem(request.payload());
            case RECRUIT -> recruit(request.payload());
            case RESET_GAME -> resetGame();
        };

        return new GameActResponse(reply, snapshot());
    }

    private GameReply chat(String message) {
        gameState.appendChatNarration(message);
        return new GameReply(
                "你整理了一下思路：" + message,
                "旁白",
                List.of()
        );
    }

    private GameReply startLevel(Map<String, Object> payload) {
        String levelId = stringPayload(payload, "levelId");
        gameState.startLevel(levelId);
        
        // R-9: 进入新关卡时清空对话历史
        clearMessageHistory();
        
        return new GameReply(
                "你接下了任务，城外传来巨型蟾蜍的低鸣。战斗开始。",
                "旁白",
                List.of(new ToolEvent("startLevel", "开始关卡 " + (levelId == null ? "1-1" : levelId), "SUCCESS"))
        );
    }

    private GameReply useItem(Map<String, Object> payload) {
        String itemId = requiredStringPayload(payload, "itemId");
        String targetId = requiredStringPayload(payload, "targetId");
        gameState.useItem(itemId, targetId);
        return new GameReply(
                "道具使用成功。",
                "系统",
                List.of(new ToolEvent("useItem", "使用道具 " + itemId + "，目标 " + targetId, "SUCCESS"))
        );
    }

    private GameReply recruit(Map<String, Object> payload) {
        String memberId = requiredStringPayload(payload, "memberId");
        String name = requiredStringPayload(payload, "name");
        String role = stringPayload(payload, "role");
        gameState.recruit(memberId, name, role);
        return new GameReply(
                name + "加入了队伍。",
                "系统",
                List.of(new ToolEvent("recruit", "招募 " + name, "SUCCESS"))
        );
    }

    private GameReply resetGame() {
        gameState.reset();
        
        // R-9: 重置游戏时清空对话历史
        clearMessageHistory();
        
        return new GameReply(
                "游戏状态已重置。",
                "系统",
                List.of(new ToolEvent("resetGame", "重置单机内存状态", "SUCCESS"))
        );
    }

    private static String requiredStringPayload(Map<String, Object> payload, String key) {
        String value = stringPayload(payload, key);
        if (value == null || value.isBlank()) {
            throw new GameException(GameErrorCode.INVALID_REQUEST, "payload." + key + " 不能为空", Map.of("field", key));
        }
        return value;
    }

    private static String stringPayload(Map<String, Object> payload, String key) {
        if (payload == null) {
            return null;
        }
        Object value = payload.get(key);
        return value instanceof String stringValue ? stringValue : null;
    }

    // ========== Tool 方法（R-10）==========

    /**
     * 查询游戏状态（供 QueryStateTool 调用）
     */
    public synchronized String queryState(String queryType) {
        if (queryType == null || queryType.isBlank()) {
            queryType = "all";
        }

        return switch (queryType.toLowerCase()) {
            case "party" -> formatPartyInfo();
            case "inventory" -> formatInventoryInfo();
            case "battle" -> formatBattleInfo();
            case "all" -> formatAllInfo();
            default -> "未知的查询类型：" + queryType;
        };
    }

    /**
     * 修改 HP（供 ModifyHPTool 调用）
     */
    public synchronized String modifyHP(String targetId, int amount, String reason) {
        if (targetId == null || targetId.isBlank()) {
            throw new GameException(GameErrorCode.INVALID_REQUEST, "targetId 不能为空");
        }

        // 尝试在队伍中查找
        var partyMember = gameState.getParty().stream()
                .filter(m -> m.getId().equals(targetId))
                .findFirst();

        if (partyMember.isPresent()) {
            CharacterState character = partyMember.get();
            int oldHp = character.getHp();
            if (amount > 0) {
                character.heal(amount);
            } else {
                character.damage(-amount);
            }
            int newHp = character.getHp();
            String action = amount > 0 ? "恢复" : "受到";
            return String.format("%s %s了 %d HP（%d → %d）。原因：%s",
                    character.getName(), action, Math.abs(amount), oldHp, newHp, reason);
        }

        // 尝试在敌人中查找
        if (gameState.getBattle() != null) {
            var enemy = gameState.getBattle().getEnemies().stream()
                    .filter(e -> e.getId().equals(targetId))
                    .findFirst();

            if (enemy.isPresent()) {
                EnemyState enemyState = enemy.get();
                int oldHp = enemyState.getHp();
                if (amount > 0) {
                    enemyState.heal(amount);
                } else {
                    enemyState.damage(-amount);
                }
                int newHp = enemyState.getHp();
                String action = amount > 0 ? "恢复" : "受到";
                String status = newHp <= 0 ? "【已击败】" : "";
                return String.format("%s %s了 %d HP（%d → %d）%s。原因：%s",
                        enemyState.getName(), action, Math.abs(amount), oldHp, newHp, status, reason);
            }
        }

        throw new GameException(GameErrorCode.INVALID_ACTION, "目标不存在", Map.of("targetId", targetId));
    }

    /**
     * 攻击（供 AttackTool 调用）
     */
    public synchronized String attack(String attackerId, String targetId, String skillName) {
        if (gameState.getMode() != GameMode.BATTLE) {
            throw new GameException(GameErrorCode.BATTLE_NOT_ACTIVE, "当前不在战斗中");
        }

        var attacker = gameState.getParty().stream()
                .filter(m -> m.getId().equals(attackerId))
                .findFirst()
                .orElseThrow(() -> new GameException(GameErrorCode.INVALID_ACTION, "攻击者不存在", Map.of("attackerId", attackerId)));

        if (attacker.getHp() <= 0) {
            throw new GameException(GameErrorCode.INVALID_ACTION, attacker.getName() + " 已无法战斗");
        }

        var target = gameState.getBattle().getEnemies().stream()
                .filter(e -> e.getId().equals(targetId))
                .findFirst()
                .orElseThrow(() -> new GameException(GameErrorCode.INVALID_ACTION, "目标不存在", Map.of("targetId", targetId)));

        if (target.getHp() <= 0) {
            throw new GameException(GameErrorCode.INVALID_ACTION, target.getName() + " 已被击败");
        }

        // 简单伤害计算（后续可扩展）
        int damage = calculateDamage(attacker, skillName);
        target.damage(damage);

        String skill = (skillName == null || skillName.isBlank()) ? "普通攻击" : skillName;
        String status = target.getHp() <= 0 ? "【已击败】" : "";
        return String.format("%s 使用 %s 攻击 %s，造成 %d 点伤害！%s（剩余 HP：%d）",
                attacker.getName(), skill, target.getName(), damage, status, Math.max(0, target.getHp()));
    }

    /**
     * 结束战斗（供 EndBattleTool 调用）
     */
    public synchronized String endBattle(boolean victory) {
        if (gameState.getMode() != GameMode.BATTLE) {
            throw new GameException(GameErrorCode.BATTLE_NOT_ACTIVE, "当前不在战斗中");
        }

        if (victory) {
            // 检查是否所有敌人都被击败
            boolean allEnemiesDefeated = gameState.getBattle().getEnemies().stream()
                    .allMatch(e -> e.getHp() <= 0);
            if (!allEnemiesDefeated) {
                throw new GameException(GameErrorCode.INVALID_ACTION, "还有敌人未被击败，无法结束战斗");
            }

            gameState.endBattle(true);
            return "战斗胜利！你们成功击败了所有敌人，获得了经验和奖励。";
        } else {
            gameState.endBattle(false);
            return "战斗失败...你们被击败了，回到了公会。";
        }
    }

    // ========== 辅助方法 ==========

    private String formatPartyInfo() {
        StringBuilder sb = new StringBuilder("【队伍信息】\n");
        for (CharacterState member : gameState.getParty()) {
            sb.append(String.format("- %s（%s）HP: %d/%d, MP: %d/%d\n",
                    member.getName(), member.getRole(), member.getHp(), member.getMaxHp(),
                    member.getMp(), member.getMaxMp()));
        }
        return sb.toString();
    }

    private String formatInventoryInfo() {
        StringBuilder sb = new StringBuilder("【背包信息】\n");
        var items = gameState.getInventory();
        if (items.isEmpty()) {
            sb.append("背包是空的\n");
        } else {
            for (InventoryStack item : items) {
                sb.append(String.format("- %s x%d\n", item.getName(), item.getQuantity()));
            }
        }
        return sb.toString();
    }

    private String formatBattleInfo() {
        if (gameState.getMode() != GameMode.BATTLE || gameState.getBattle() == null) {
            return "【战斗信息】\n当前不在战斗中\n";
        }

        StringBuilder sb = new StringBuilder("【战斗信息】\n");
        sb.append(String.format("回合：%d\n", gameState.getBattle().getTurn()));
        sb.append("敌人：\n");
        for (EnemyState enemy : gameState.getBattle().getEnemies()) {
            String status = enemy.getHp() <= 0 ? "【已击败】" : "";
            sb.append(String.format("- %s HP: %d/%d %s\n",
                    enemy.getName(), Math.max(0, enemy.getHp()), enemy.getMaxHp(), status));
        }
        return sb.toString();
    }

    private String formatAllInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("【游戏状态】\n模式：%s\n关卡：%s\n位置：%s\n\n",
                gameState.getMode(), gameState.getLevelId(), gameState.getLocation()));
        sb.append(formatPartyInfo()).append("\n");
        sb.append(formatInventoryInfo()).append("\n");
        sb.append(formatBattleInfo());
        return sb.toString();
    }

    private int calculateDamage(CharacterState attacker, String skillName) {
        // 简单的伤害计算逻辑
        int baseDamage = 5;
        if ("explosion".equalsIgnoreCase(skillName)) {
            return 30; // 爆裂魔法
        }
        return baseDamage + (int) (Math.random() * 5); // 5-9 点伤害
    }

    // ========== R-9: 会话记忆管理 ==========

    /**
     * 获取消息历史（供 ChatOrchestrator 使用）
     */
    public synchronized List<Message> getMessageHistory() {
        return new ArrayList<>(messageHistory);
    }

    /**
     * 保存消息历史（供 ChatOrchestrator 使用）
     */
    public synchronized void saveMessageHistory(List<Message> messages) {
        messageHistory.clear();
        
        // 如果消息过多，只保留最近的 MAX_HISTORY_SIZE 条
        if (messages.size() > MAX_HISTORY_SIZE) {
            int startIndex = messages.size() - MAX_HISTORY_SIZE;
            messageHistory.addAll(messages.subList(startIndex, messages.size()));
        } else {
            messageHistory.addAll(messages);
        }
    }

    /**
     * 清空消息历史（进入新关卡时调用）
     */
    public synchronized void clearMessageHistory() {
        messageHistory.clear();
    }

    /**
     * 获取消息历史大小
     */
    public synchronized int getMessageHistorySize() {
        return messageHistory.size();
    }
}
