package com.chsim.isekai.game.domain;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class GameState {

    public static final int PARTY_LIMIT = 4;

    private GameMode mode;
    private String levelId;
    private String location;
    private final List<CharacterState> party = new ArrayList<>();
    private final List<InventoryStack> inventory = new ArrayList<>();
    private BattleState battle;
    private final Map<String, Object> flags = new LinkedHashMap<>();
    private String lastNarration;

    public GameState() {
        reset();
    }

    public synchronized void reset() {
        mode = GameMode.LOBBY;
        levelId = "1-1";
        location = "AXEL_GUILD";
        party.clear();
        party.add(new CharacterState("kazuma", "佐藤和真", "冒险者", 32, 12));
        inventory.clear();
        inventory.add(new InventoryStack("minor_heal_potion", "小型治疗药水", ItemType.CONSUMABLE, 2));
        battle = null;
        flags.clear();
        flags.put("introPlayed", false);
        lastNarration = "你站在阿克塞尔冒险者公会的公告板前，新的任务正等待领取。";
    }

    public synchronized void startLevel(String requestedLevelId) {
        String nextLevelId = requestedLevelId == null || requestedLevelId.isBlank() ? levelId : requestedLevelId;
        levelId = nextLevelId;
        mode = GameMode.BATTLE;
        location = "AXEL_OUTSKIRTS";
        battle = new BattleState("battle-" + nextLevelId, List.of(new EnemyState("giant_toad_1", "巨型蟾蜍", 18)));
        flags.put("introPlayed", true);
        lastNarration = "你接下了城外巨型蟾蜍讨伐任务，战斗开始。";
    }

    public synchronized void appendChatNarration(String message) {
        if (message == null || message.isBlank()) {
            throw new GameException(GameErrorCode.INVALID_REQUEST, "CHAT 行动必须提供 message");
        }
        lastNarration = "你说：" + message;
    }

    public synchronized void recruit(String memberId, String name, String role) {
        if (party.size() >= PARTY_LIMIT) {
            throw new GameException(GameErrorCode.PARTY_FULL, "队伍人数已达上限", Map.of("limit", PARTY_LIMIT));
        }
        if (memberId == null || memberId.isBlank() || name == null || name.isBlank()) {
            throw new GameException(GameErrorCode.INVALID_REQUEST, "招募必须提供 memberId 和 name");
        }
        party.add(new CharacterState(memberId, name, role == null || role.isBlank() ? "冒险者" : role, 28, 10));
        lastNarration = name + "加入了队伍。";
    }

    public synchronized void useItem(String itemId, String targetId) {
        InventoryStack item = findItem(itemId)
                .orElseThrow(() -> new GameException(GameErrorCode.ITEM_NOT_FOUND, "道具不存在", Map.of("itemId", itemId)));
        if (item.getQuantity() <= 0) {
            throw new GameException(GameErrorCode.ITEM_NOT_ENOUGH, item.getName() + "数量不足", Map.of("itemId", itemId, "quantity", 0));
        }
        CharacterState target = findPartyMember(targetId)
                .orElseThrow(() -> new GameException(GameErrorCode.INVALID_ACTION, "目标不存在", Map.of("targetId", targetId)));
        if (!item.consumeOne()) {
            throw new GameException(GameErrorCode.ITEM_NOT_ENOUGH, item.getName() + "数量不足", Map.of("itemId", itemId, "quantity", 0));
        }
        if ("minor_heal_potion".equals(item.getItemId())) {
            target.heal(12);
        }
        lastNarration = target.getName() + "使用了" + item.getName() + "。";
    }

    public synchronized void endBattle(boolean victory) {
        if (mode != GameMode.BATTLE) {
            throw new GameException(GameErrorCode.BATTLE_NOT_ACTIVE, "当前不在战斗中");
        }
        mode = GameMode.LOBBY;
        location = "AXEL_GUILD";
        battle = null;
        if (victory) {
            lastNarration = "战斗胜利！你们回到了公会。";
        } else {
            lastNarration = "战斗失败...你们被击败了，回到了公会。";
        }
    }

    public synchronized GameMode getMode() {
        return mode;
    }

    public synchronized String getLevelId() {
        return levelId;
    }

    public synchronized String getLocation() {
        return location;
    }

    public synchronized List<CharacterState> getParty() {
        return List.copyOf(party);
    }

    public synchronized List<InventoryStack> getInventory() {
        return inventory.stream().filter(item -> item.getQuantity() > 0).toList();
    }

    public synchronized BattleState getBattle() {
        return battle;
    }

    public synchronized Map<String, Object> getFlags() {
        return Map.copyOf(flags);
    }

    public synchronized String getLastNarration() {
        return lastNarration;
    }

    private Optional<InventoryStack> findItem(String itemId) {
        return inventory.stream().filter(item -> item.getItemId().equals(itemId)).findFirst();
    }

    private Optional<CharacterState> findPartyMember(String targetId) {
        return party.stream().filter(member -> member.getId().equals(targetId)).findFirst();
    }
}
