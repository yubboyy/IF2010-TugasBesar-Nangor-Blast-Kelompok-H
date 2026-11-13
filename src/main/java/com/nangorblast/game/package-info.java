/**
 * Inti permainan: game loop, game state, menu, pause, inisialisasi, restart, gerak player.
 *
 * PIC: Yubi (System Architect & Orchestrator).
 * Fitur: F00 (inisialisasi, restart), F01 (gerak & aksi player), F09 (game flow).
 * Catatan concurrency: tentukan di sini thread mana yang boleh mengubah state game,
 * dan bagaimana timer berhenti saat PAUSED.
 */
package com.nangorblast.game;
