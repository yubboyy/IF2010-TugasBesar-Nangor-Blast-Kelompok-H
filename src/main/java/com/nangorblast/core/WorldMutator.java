package com.nangorblast.core;

/**
 * Write access to the game state, given only to systems that change it (bomb, enemy, map,
 * player). Kept separate from {@link WorldView} so read-only code can't change anything.
 *
 * <p>Call only while holding the world lock. Don't add or remove entities while iterating a list
 * returned by a query; collect first, apply after (chain reactions, Spiderling).
 */
public interface WorldMutator extends WorldView {

    void add(Entity entity);

    /** Removes the entity from the world. It should already be {@link Entity#deactivate() deactivated}. */
    void remove(Entity entity);

    EventBus events();
}
