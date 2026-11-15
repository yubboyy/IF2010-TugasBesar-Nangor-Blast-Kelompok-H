package com.nangorblast.testing;

import com.nangorblast.core.EntityKind;
import com.nangorblast.core.Position;
import com.nangorblast.player.Player;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryWorldTest {

    @Test
    void isWalkableFor_wallAndOutsideMap_areBlocked() {
        InMemoryWorld world = new InMemoryWorld();
        world.addWall(new Position(2, 1));

        assertFalse(world.isWalkableFor(new Position(2, 1), EntityKind.PLAYER));
        assertFalse(world.isWalkableFor(new Position(-1, 0), EntityKind.PLAYER));
        assertTrue(world.isWalkableFor(new Position(3, 1), EntityKind.PLAYER));
    }

    @Test
    void entitiesOf_findsOnlyActiveEntitiesOfThatType() {
        InMemoryWorld world = new InMemoryWorld();
        Player player = new Player(new Position(1, 1));
        world.add(player);

        assertEquals(1, world.entitiesOf(Player.class).size());
        player.deactivate();

        assertTrue(world.entitiesOf(Player.class).isEmpty());
    }

    @Test
    void firstAt_returnsEntityOnThatTile() {
        InMemoryWorld world = new InMemoryWorld();
        Player player = new Player(new Position(4, 4));
        world.add(player);

        assertEquals(player, world.firstAt(new Position(4, 4), Player.class).orElseThrow());
        assertTrue(world.firstAt(new Position(5, 4), Player.class).isEmpty());
    }
}
