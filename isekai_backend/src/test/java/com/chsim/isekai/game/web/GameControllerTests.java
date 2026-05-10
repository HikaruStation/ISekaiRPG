package com.chsim.isekai.game.web;

import com.chsim.isekai.game.GameService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {GameController.class, HealthController.class})
@Import({GameService.class, GameExceptionHandler.class, WebConfig.class})
class GameControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void resetGame() throws Exception {
        mockMvc.perform(post("/api/game/act")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"actionType\":\"RESET_GAME\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void healthReturnsUp() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void snapshotMatchesContractShape() throws Exception {
        mockMvc.perform(get("/api/game/snapshot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.snapshot.schemaVersion").value(1))
                .andExpect(jsonPath("$.snapshot.mode").value("LOBBY"))
                .andExpect(jsonPath("$.snapshot.levelId").value("1-1"))
                .andExpect(jsonPath("$.snapshot.party", hasSize(1)))
                .andExpect(jsonPath("$.snapshot.party[0].id").value("kazuma"))
                .andExpect(jsonPath("$.snapshot.inventory[0].itemId").value("minor_heal_potion"));
    }

    @Test
    void startLevelReturnsBattleSnapshot() throws Exception {
        mockMvc.perform(post("/api/game/act")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"actionType\":\"START_LEVEL\",\"payload\":{\"levelId\":\"1-1\"}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.snapshot.mode").value("BATTLE"))
                .andExpect(jsonPath("$.snapshot.battle.battleId").value("battle-1-1"))
                .andExpect(jsonPath("$.snapshot.battle.enemies[0].id").value("giant_toad_1"));
    }

    @Test
    void invalidUseItemReturnsContractError() throws Exception {
        mockMvc.perform(post("/api/game/act")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"actionType\":\"USE_ITEM\",\"payload\":{\"itemId\":\"missing\",\"targetId\":\"kazuma\"}}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("ITEM_NOT_FOUND"));
    }
}
