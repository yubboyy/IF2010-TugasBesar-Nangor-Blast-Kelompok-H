package com.nangorblast.player;

import com.nangorblast.core.BombType;
import com.nangorblast.core.DamageSource;
import com.nangorblast.core.DamageType;
import com.nangorblast.core.Direction;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerTest {

    private final Player player = new Player(new Position(1, 1));

    @Test
    void newPlayer_hasSpecStartingValues() {
        assertEquals(3, player.getLives());
        assertEquals(1, player.getBombCapacity());
        assertEquals(1, player.getBlastRange());
        assertEquals(BombType.NORMAL, player.getSelectedBombType());
        assertFalse(player.isRemoteUnlocked());
    }

    @Test
    void canPlaceBomb_capacityFull_returnsFalse() {
        player.onBombPlaced();

        assertFalse(player.canPlaceBomb());
    }

    @Test
    void onBombFinished_givesCapacityBack() {
        player.onBombPlaced();

        player.onBombFinished();

        assertTrue(player.canPlaceBomb());
    }

    @Test
    void onBombPlaced_overCapacity_throws() {
        player.onBombPlaced();

        assertThrows(IllegalStateException.class, player::onBombPlaced);
    }

    @Test
    void selectBombType_remoteBeforeDetonator_isRefused() {
        assertFalse(player.selectBombType(BombType.REMOTE));
        assertEquals(BombType.NORMAL, player.getSelectedBombType());
    }

    @Test
    void selectBombType_remoteAfterDetonator_isAccepted() {
        player.unlockRemote();

        assertTrue(player.selectBombType(BombType.REMOTE));
    }

    @Test
    void takeDamage_sameActivationTwice_losesOneLife() {
        DamageSource blast = DamageSource.newActivation(DamageType.EXPLOSION, 1);

        assertTrue(player.takeDamage(blast));
        assertFalse(player.takeDamage(blast));

        assertEquals(2, player.getLives());
    }

    @Test
    void takeDamage_whileInvulnerable_isIgnored() {
        player.respawnAt(player.getSpawn());

        boolean hit = player.takeDamage(DamageSource.newActivation(DamageType.ENEMY_CONTACT, 0));

        assertFalse(hit);
        assertEquals(3, player.getLives());
    }

    @Test
    void tick_afterInvulnerabilityDuration_endsInvulnerability() {
        player.respawnAt(player.getSpawn());

        player.tick(1.4);
        assertTrue(player.isInvulnerable());
        player.tick(0.1);

        assertFalse(player.isInvulnerable());
    }

    @Test
    void tick_zeroDeltaWhilePaused_keepsInvulnerability() {
        player.respawnAt(player.getSpawn());

        player.tick(0);

        assertTrue(player.isInvulnerable());
    }

    @Test
    void powerUps_neverExceedSpecMaximums() {
        for (int i = 0; i < 10; i++) {
            player.addLife();
            player.increaseBombCapacity();
            player.increaseBlastRange();
            player.increaseSpeed();
        }

        assertEquals(GameConstants.PLAYER_MAX_LIVES, player.getLives());
        assertEquals(GameConstants.PLAYER_MAX_BOMB_CAPACITY, player.getBombCapacity());
        assertEquals(GameConstants.PLAYER_MAX_BLAST_RANGE, player.getBlastRange());
        assertEquals(2 * GameConstants.BASE_PLAYER_SPEED_TILES_PER_SECOND, player.getSpeedTilesPerSecond());
    }

    @Test
    void step_movesAndRemembersDirection() {
        player.step(Direction.RIGHT);

        assertEquals(new Position(2, 1), player.getPosition());
        assertEquals(Direction.RIGHT, player.getDirection());
    }
}
