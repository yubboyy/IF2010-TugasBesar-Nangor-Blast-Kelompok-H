/**
 * Normal Enemies (Patrol, Chase, Hatchling), their movement and contact damage, the Enemy Loop,
 * and NormalEnemies, which builds them from the map config.
 *
 * Owner: Person 3 - Leon. Tasks: E-01, E-02, E-03. Spec: F05.1, F05.2, F01.2.2.
 * Boss Mantis lives in enemy.boss (E-04 to E-07); the WIN/LOSE check lives in rules (C-08).
 * Coordination: Person 1 (player lives and respawn), Person 2 (explosion damage, score),
 * Person 4 (spawns, patrol routes and boss arena come from map/config).
 */
package com.nangorblast.enemy;
