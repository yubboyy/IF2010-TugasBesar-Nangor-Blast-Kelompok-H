package com.nangorblast.view.gui;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.GdxRuntimeException;

/**
 * Plays the {@link Cue}s (G-05). The WAVs come from {@link SfxSynth} and stay in memory. A computer
 * without sound still runs the game, only silently. Use it on the LibGDX thread only.
 */
final class GdxSounds implements Disposable {

    private static final Logger log = LoggerFactory.getLogger(GdxSounds.class);
    private static final float VOLUME = 0.8f;
    private static final float[] PITCHES = {1f, 0.94f, 1.06f};

    // These repeat all the time, so each play is tuned a little differently.
    private static final Set<Sfx> VARIED = EnumSet.of(Sfx.STEP, Sfx.SLIDE, Sfx.BOMB_PLACE, Sfx.EXPLOSION,
            Sfx.BLOCK_BREAK, Sfx.ENEMY_DOWN, Sfx.CURSOR, Sfx.TILE);

    private final Map<Sfx, Sound> sounds = new EnumMap<>(Sfx.class);
    private boolean on = true;
    private int plays;

    GdxSounds() {
        for (Sfx sfx : Sfx.values()) {
            try {
                sounds.put(sfx, Gdx.audio.newSound(new WavInMemory(sfx)));
            } catch (GdxRuntimeException unavailable) {
                log.warn("No sound for {}; the game continues without it", sfx, unavailable);
            }
        }
    }

    /** One frame can have several cues of one kind (a strike covers nine tiles), heard as one sound. */
    void play(List<Cue> cues) {
        if (!on || cues.isEmpty()) {
            return;
        }
        Set<Sfx> once = EnumSet.noneOf(Sfx.class);
        cues.forEach(cue -> once.add(cue.sfx()));
        for (Sfx sfx : once) {
            Sound sound = sounds.get(sfx);
            if (sound != null) {
                float pitch = VARIED.contains(sfx) ? PITCHES[Math.floorMod(plays++, PITCHES.length)] : 1f;
                sound.play(VOLUME, pitch, 0);
            }
        }
    }

    boolean isOn() {
        return on;
    }

    void toggle() {
        on = !on;
        if (on) {
            play(List.of(Cue.of(Sfx.SELECT)));
        } else {
            sounds.values().forEach(Sound::stop);
        }
    }

    @Override
    public void dispose() {
        sounds.values().forEach(Sound::dispose);
    }

    /** LibGDX loads sounds from files. This is a file that only exists in memory. */
    private static final class WavInMemory extends FileHandle {

        private final byte[] bytes;

        WavInMemory(Sfx sfx) {
            super(sfx.name() + ".wav"); // the extension picks LibGDX's WAV decoder
            this.bytes = SfxSynth.wav(sfx);
        }

        @Override
        public InputStream read() {
            return new ByteArrayInputStream(bytes);
        }
    }
}
