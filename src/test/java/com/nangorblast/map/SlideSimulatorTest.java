package com.nangorblast.map;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.Direction;
import com.nangorblast.core.Position;

/** M-03 / M-04: ice slides keep the direction and stop on floor or just before an obstacle (F07.3.4). */
class SlideSimulatorTest {

    private static final LoadedMap CORRIDOR = TestMaps.parse(
            "#######",
            "#.III.#",
            "#######");

    private final SlideSimulator slides = new SlideSimulator(new IceTileRule(CORRIDOR.map()));

    @Test
    void move_ontoIce_slidesToFirstFloorTile() {
        MovePath path = slides.move(at(1, 1), Direction.RIGHT, openTilesOf(CORRIDOR));

        assertEquals(List.of(at(2, 1), at(3, 1), at(4, 1), at(5, 1)), path.tiles());
        assertEquals(at(5, 1), path.end());
        assertTrue(path.isSlide());
    }

    @Test
    void move_ontoIce_neverChangesRowWhileSliding() {
        MovePath path = slides.move(at(1, 1), Direction.RIGHT, openTilesOf(CORRIDOR));

        assertTrue(path.tiles().stream().allMatch(tile -> tile.y() == 1));
    }

    @Test
    void move_ontoFloor_takesOneStepOnly() {
        LoadedMap floor = TestMaps.parse("#....#");
        SlideSimulator onFloor = new SlideSimulator(new IceTileRule(floor.map()));

        MovePath path = onFloor.move(at(1, 0), Direction.RIGHT, openTilesOf(floor));

        assertEquals(List.of(at(2, 0)), path.tiles());
        assertFalse(path.isSlide());
    }

    @Test
    void move_iceEndsAtWall_stopsOnLastIceTile() {
        LoadedMap toWall = TestMaps.parse("#.III#");
        SlideSimulator onIce = new SlideSimulator(new IceTileRule(toWall.map()));

        MovePath path = onIce.move(at(1, 0), Direction.RIGHT, openTilesOf(toWall));

        assertEquals(at(4, 0), path.end());
    }

    @Test
    void move_destructibleBlockOnIcePath_stopsBeforeBlock() {
        LoadedMap withBlock = TestMaps.parse("#.IID.#");
        SlideSimulator onIce = new SlideSimulator(new IceTileRule(withBlock.map()));

        MovePath path = onIce.move(at(1, 0), Direction.RIGHT, openTilesOf(withBlock));

        assertEquals(at(3, 0), path.end());
    }

    @Test
    void move_bombOnIcePath_stopsBeforeBomb() {
        Set<Position> bombs = Set.of(at(4, 1));

        MovePath path = slides.move(at(1, 1), Direction.RIGHT, openTilesOf(CORRIDOR).and(tile -> !bombs.contains(tile)));

        assertEquals(at(3, 1), path.end());
    }

    @Test
    void move_enemyOnIcePath_stopsBeforeEnemy() {
        Set<Position> enemies = Set.of(at(3, 1));

        MovePath path = slides.move(at(1, 1), Direction.RIGHT, openTilesOf(CORRIDOR).and(tile -> !enemies.contains(tile)));

        assertEquals(at(2, 1), path.end());
    }

    @Test
    void move_iceRunsToMapEdge_stopsOnEdgeTile() {
        LoadedMap noBorder = TestMaps.parse(".III");
        SlideSimulator onIce = new SlideSimulator(new IceTileRule(noBorder.map()));

        MovePath path = onIce.move(at(0, 0), Direction.RIGHT, openTilesOf(noBorder));

        assertEquals(at(3, 0), path.end());
    }

    @Test
    void move_firstStepBlocked_staysPut() {
        MovePath path = slides.move(at(1, 1), Direction.UP, openTilesOf(CORRIDOR));

        assertFalse(path.hasMoved());
        assertEquals(at(1, 1), path.end());
    }

    @Test
    void move_restingOnIceAfterStop_mayLeaveInANewDirection() {
        LoadedMap corner = TestMaps.parse(
                "####",
                "#.I#",
                "##.#",
                "####");
        SlideSimulator onIce = new SlideSimulator(new IceTileRule(corner.map()));
        MovePath intoCorner = onIce.move(at(1, 1), Direction.RIGHT, openTilesOf(corner));

        MovePath turnDown = onIce.move(intoCorner.end(), Direction.DOWN, openTilesOf(corner));

        assertEquals(at(2, 1), intoCorner.end());
        assertEquals(at(2, 2), turnDown.end());
    }

    private static Predicate<Position> openTilesOf(LoadedMap loaded) {
        return tile -> loaded.map().isInside(tile)
                && loaded.map().tileAt(tile).isWalkable()
                && loaded.blockAt(tile).isEmpty();
    }
}
