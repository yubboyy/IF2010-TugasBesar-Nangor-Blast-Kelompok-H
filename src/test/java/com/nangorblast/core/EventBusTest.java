package com.nangorblast.core;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventBusTest {

    private static final class DummyEnemy extends Entity {
        DummyEnemy() {
            super(new Position(1, 1));
        }

        @Override
        public EntityKind kind() {
            return EntityKind.NORMAL_ENEMY;
        }
    }

    @Test
    void publish_subscribedType_reachesListener() {
        EventBus bus = new EventBus();
        List<GameEvent.EnemyDefeated> received = new ArrayList<>();
        bus.subscribe(GameEvent.EnemyDefeated.class, received::add);
        DummyEnemy enemy = new DummyEnemy();

        bus.publish(new GameEvent.EnemyDefeated(enemy));

        assertEquals(1, received.size());
        assertEquals(enemy, received.get(0).enemy());
    }

    @Test
    void publish_otherType_doesNotReachListener() {
        EventBus bus = new EventBus();
        List<GameEvent> received = new ArrayList<>();
        bus.subscribe(GameEvent.BossDefeated.class, received::add);

        bus.publish(new GameEvent.EnemyDefeated(new DummyEnemy()));

        assertTrue(received.isEmpty());
    }

    @Test
    void publish_noSubscribers_doesNothing() {
        EventBus bus = new EventBus();

        bus.publish(new GameEvent.PlayerDied(new DummyEnemy()));
    }
}
