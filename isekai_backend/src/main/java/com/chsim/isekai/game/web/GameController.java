package com.chsim.isekai.game.web;

import com.chsim.isekai.game.ChatOrchestrator;
import com.chsim.isekai.game.GameService;
import com.chsim.isekai.game.dto.ChatRequest;
import com.chsim.isekai.game.dto.ChatResponse;
import com.chsim.isekai.game.dto.GameActRequest;
import com.chsim.isekai.game.dto.GameActResponse;
import com.chsim.isekai.game.dto.SnapshotResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/game")
public class GameController {

    private final GameService gameService;
    private final ChatOrchestrator chatOrchestrator;

    public GameController(GameService gameService, ChatOrchestrator chatOrchestrator) {
        this.gameService = gameService;
        this.chatOrchestrator = chatOrchestrator;
    }

    @GetMapping("/snapshot")
    public SnapshotResponse snapshot() {
        return new SnapshotResponse(gameService.snapshot());
    }

    @PostMapping("/act")
    public GameActResponse act(@RequestBody GameActRequest request) {
        return gameService.act(request);
    }

    /**
     * AI Chat 端点（R-7）
     * 接收用户输入，返回 AI 叙事和新快照
     */
    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        String narrative = chatOrchestrator.chat(request.message());
        return new ChatResponse(narrative, gameService.snapshot());
    }

    /**
     * 重置对话历史
     */
    @PostMapping("/chat/reset")
    public void resetChat() {
        chatOrchestrator.resetHistory();
    }
}
