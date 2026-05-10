package com.chsim.isekai.game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 会话记忆管理测试（R-9）
 */
class MessageHistoryTests {

    private GameService gameService;

    @BeforeEach
    void setUp() {
        gameService = new GameService();
    }

    @Test
    void initialHistoryShouldBeEmpty() {
        assertThat(gameService.getMessageHistory()).isEmpty();
        assertThat(gameService.getMessageHistorySize()).isEqualTo(0);
    }

    @Test
    void saveMessageHistoryShouldStoreMessages() {
        List<Message> messages = new ArrayList<>();
        messages.add(new UserMessage("Hello"));
        messages.add(new AssistantMessage("Hi there!"));

        gameService.saveMessageHistory(messages);

        assertThat(gameService.getMessageHistorySize()).isEqualTo(2);
        assertThat(gameService.getMessageHistory()).hasSize(2);
    }

    @Test
    void saveMessageHistoryShouldTruncateWhenExceedingLimit() {
        List<Message> messages = new ArrayList<>();
        
        // 添加 25 条消息（超过 MAX_HISTORY_SIZE = 20）
        for (int i = 0; i < 25; i++) {
            messages.add(new UserMessage("Message " + i));
        }

        gameService.saveMessageHistory(messages);

        // 应该只保留最近的 20 条
        assertThat(gameService.getMessageHistorySize()).isEqualTo(20);
        
        // 验证保留的是最后 20 条
        List<Message> history = gameService.getMessageHistory();
        assertThat(((UserMessage) history.get(0)).getContent()).isEqualTo("Message 5");
        assertThat(((UserMessage) history.get(19)).getContent()).isEqualTo("Message 24");
    }

    @Test
    void clearMessageHistoryShouldRemoveAllMessages() {
        List<Message> messages = new ArrayList<>();
        messages.add(new UserMessage("Hello"));
        messages.add(new AssistantMessage("Hi there!"));

        gameService.saveMessageHistory(messages);
        assertThat(gameService.getMessageHistorySize()).isEqualTo(2);

        gameService.clearMessageHistory();
        assertThat(gameService.getMessageHistorySize()).isEqualTo(0);
        assertThat(gameService.getMessageHistory()).isEmpty();
    }

    @Test
    void getMessageHistoryShouldReturnCopy() {
        List<Message> messages = new ArrayList<>();
        messages.add(new UserMessage("Hello"));

        gameService.saveMessageHistory(messages);

        List<Message> history1 = gameService.getMessageHistory();
        List<Message> history2 = gameService.getMessageHistory();

        // 应该返回不同的实例（副本）
        assertThat(history1).isNotSameAs(history2);
        assertThat(history1).isEqualTo(history2);
    }

    @Test
    void saveMessageHistoryShouldReplaceExistingHistory() {
        List<Message> messages1 = new ArrayList<>();
        messages1.add(new UserMessage("First"));
        gameService.saveMessageHistory(messages1);
        assertThat(gameService.getMessageHistorySize()).isEqualTo(1);

        List<Message> messages2 = new ArrayList<>();
        messages2.add(new UserMessage("Second"));
        messages2.add(new AssistantMessage("Response"));
        gameService.saveMessageHistory(messages2);

        assertThat(gameService.getMessageHistorySize()).isEqualTo(2);
        List<Message> history = gameService.getMessageHistory();
        assertThat(((UserMessage) history.get(0)).getContent()).isEqualTo("Second");
    }
}
