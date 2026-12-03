package com.nangorblast.player;

import com.nangorblast.core.DamageSource;
import com.nangorblast.core.DamageType;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The DEEPERGOD cheat (X-05) as seen by the player. */
class PlayerCheatTest {

    private final Player player = new Player(new Position(1, 1));

    @Test
    void invinciblePlayer_losesNoLife() {
        player.setInvincible(true);

        assertFalse(player.takeDamage(DamageSource.newActivation(DamageType.ENEMY_CONTACT, 0)));
        assertEquals(GameConstants.PLAYER_START_LIVES, player.getLives());
        assertTrue(player.consumePendingHit().isEmpty(), "no respawn either");
    }

    @Test
    void switchedOff_hitsCountAgain() {
        player.setInvincible(true);
        player.setInvincible(false);

        assertTrue(player.takeDamage(DamageSource.newActivation(DamageType.EXPLOSION, 1)));
        assertEquals(GameConstants.PLAYER_START_LIVES - 1, player.getLives());
    }
}
