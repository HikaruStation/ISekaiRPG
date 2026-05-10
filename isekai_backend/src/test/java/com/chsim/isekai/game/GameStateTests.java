package com.chsim.isekai.game;

import com.chsim.isekai.game.domain.GameException;
import com.chsim.isekai.game.domain.GameState;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameStateTests {

    @Test
    void initialStateContainsKazumaAndPotion() {
        GameState state = new GameState();

        assertThat(state.getParty()).hasSize(1);
        assertThat(state.getParty().getFirst().getId()).isEqualTo("kazuma");
        assertThat(state.getInventory()).hasSize(1);
        assertThat(state.getInventory().getFirst().getQuantity()).isEqualTo(2);
    }

    @Test
    void partyCannotExceedFourMembers() {
        GameState state = new GameState();

        state.recruit("aqua", "阿库娅", "大祭司");
        state.recruit("megumin", "惠惠", "大魔法师");
        state.recruit("darkness", "达克妮丝", "十字骑士");

        assertThatThrownBy(() -> state.recruit("yunyun", "芸芸", "魔法师"))
                .isInstanceOf(GameException.class)
                .hasMessageContaining("队伍人数已达上限");
    }

    @Test
    void usingPotionConsumesInventory() {
        GameState state = new GameState();

        state.getParty().getFirst().damage(10);
        state.useItem("minor_heal_potion", "kazuma");

        assertThat(state.getInventory().getFirst().getQuantity()).isEqualTo(1);
        assertThat(state.getParty().getFirst().getHp()).isEqualTo(32);
    }

    @Test
    void usingMissingItemFails() {
        GameState state = new GameState();

        assertThatThrownBy(() -> state.useItem("missing", "kazuma"))
                .isInstanceOf(GameException.class)
                .hasMessageContaining("道具不存在");
    }
}
