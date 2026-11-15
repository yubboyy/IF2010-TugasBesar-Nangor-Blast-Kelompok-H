package com.nangorblast.core;

/**
 * Every number the game uses. Values marked with a spec ID come from the official spec
 * (see .ai/spec-reference.md); values marked with a D- or Q- ID are team decisions or interim
 * answers from .ai/decisions.md and may change after playtesting or asistensi.
 */
public final class GameConstants {

    // Map and timer (F00.2, F00.3, F07.1)
    public static final int MAP_WIDTH = 14;
    public static final int MAP_HEIGHT = 10;
    public static final int GAME_DURATION_SECONDS = 300;
    public static final int STARTING_SCORE = 0;

    // Player (F01.1, F01.2.4)
    public static final int PLAYER_START_LIVES = 3;
    public static final int PLAYER_MAX_LIVES = 5;
    public static final int PLAYER_START_BOMB_CAPACITY = 1;
    public static final int PLAYER_MAX_BOMB_CAPACITY = 3;
    public static final int PLAYER_START_BLAST_RANGE = 1;
    public static final int PLAYER_MAX_BLAST_RANGE = 5;
    public static final double RESPAWN_INVULNERABILITY_SECONDS = 1.5;

    // Bombs and explosion (F02.2, F03.2)
    public static final double NORMAL_BOMB_FUSE_SECONDS = 3.0;
    public static final double PUMPED_BOMB_FUSE_SECONDS = 4.5;
    public static final int PUMPED_EXTRA_RANGE = 2;
    public static final int PUMPED_MAX_RANGE = 7;
    public static final double EXPLOSION_DURATION_SECONDS = 0.5;
    public static final int BOSS_DAMAGE_NORMAL_BOMB = 1;
    public static final int BOSS_DAMAGE_REMOTE_BOMB = 1;
    public static final int BOSS_DAMAGE_PUMPED_BOMB = 2;

    // Normal Enemy (F05.2)
    public static final int NORMAL_ENEMY_COUNT = 5;
    public static final int NORMAL_ENEMY_HEALTH = 1;
    public static final int CHASE_DETECTION_RANGE_TILES = 3;

    // Boss, general rules (F05.3.1)
    public static final int BOSS_MAX_HEALTH = 8;
    public static final int BOSS_PHASE_TWO_HEALTH = BOSS_MAX_HEALTH / 2;
    public static final double BOSS_WARNING_SECONDS = 1.0;
    public static final double BOSS_COOLDOWN_SECONDS = 5.0;
    public static final double BOSS_VULNERABLE_SECONDS = 4.0;

    // Mantis (F05.3.5)
    public static final double MANTIS_SCYTHE_SWIPE_SECONDS = 1.0;
    public static final double MANTIS_JUMP_SLAM_SECONDS = 1.0;
    public static final double MANTIS_SPIDERLING_SECONDS = 1.0;
    public static final double MANTIS_WALL_CRAWL_SECONDS = 1.0;
    public static final int SPIDERLING_HATCHLINGS_PHASE_ONE = 3;
    public static final int SPIDERLING_HATCHLINGS_PHASE_TWO = 4;

    // Power-ups (F06.2, F06.3)
    public static final double POWER_UP_DROP_CHANCE = 0.30;
    public static final double SPEED_UP_BONUS_FRACTION = 0.5;
    public static final double SPEED_UP_MAX_BONUS_FRACTION = 1.0;

    // Score (F08.1)
    public static final int SCORE_NORMAL_ENEMY = 100;
    public static final int SCORE_BOSS = 500;
    public static final int SCORE_PER_LIFE_ON_WIN = 100;
    public static final int SCORE_PER_SECOND_ON_WIN = 10;

    /**
     * Timers are doubles, so 1.5 - 1.4 - 0.1 leaves about 5e-17 instead of 0. Treat anything at or
     * below this as "time is up", e.g. {@code if (remainingFuseSeconds <= TIME_EPSILON_SECONDS)}.
     */
    public static final double TIME_EPSILON_SECONDS = 1e-9;

    // Team decisions, not in the spec (.ai/decisions.md)
    public static final long LOGIC_TICK_MILLIS = 50;                        // D-07
    public static final long RENDER_TICK_MILLIS = 60;                       // D-07
    public static final double BASE_PLAYER_SPEED_TILES_PER_SECOND = 5.0;    // D-08
    public static final double NORMAL_ENEMY_SPEED_TILES_PER_SECOND = 2.5;   // D-09
    public static final double HATCHLING_SPEED_TILES_PER_SECOND = 3.0;      // D-09
    public static final double MANTIS_SPEED_TILES_PER_SECOND = 2.0;         // D-09
    public static final double CHASE_REPATH_SECONDS = 0.25;                 // D-11

    // SPEC-QUESTION(Q2): do Hatchlings count for WIN and give points? Assuming yes until asistensi.
    public static final boolean HATCHLINGS_REQUIRED_FOR_WIN = true;
    public static final int SCORE_HATCHLING = SCORE_NORMAL_ENEMY;

    private GameConstants() {
    }
}
