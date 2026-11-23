package com.nangorblast.view.gui;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** G-05: every sound is synthesised in code into a normal WAV that is short, clean and not clipped. */
class SfxSynthTest {

    private static final double MAX_SECONDS = 2.5;
    private static final int LOUDEST_ALLOWED = 29_200;   // -1 dBFS, room for two sounds at once
    private static final int QUIETEST_ALLOWED = 600;     // still audible
    private static final int SILENT_EDGE = 700;          // a jump bigger than this at either end clicks

    @ParameterizedTest
    @EnumSource(Sfx.class)
    void isAMono16BitWavThatARealDecoderReads(Sfx sfx) throws Exception {
        try (AudioInputStream wav = AudioSystem.getAudioInputStream(new ByteArrayInputStream(SfxSynth.wav(sfx)))) {
            AudioFormat format = wav.getFormat();

            assertEquals(1, format.getChannels());
            assertEquals(16, format.getSampleSizeInBits());
            assertEquals(SfxSynth.SAMPLE_RATE, (int) format.getSampleRate());
            assertEquals(SfxSynth.samples(sfx).length, wav.getFrameLength());
            assertTrue(wav.getFrameLength() / format.getSampleRate() <= MAX_SECONDS, "too long for an effect");
            assertEquals(2L * wav.getFrameLength(), wav.readAllBytes().length);
        }
    }

    @ParameterizedTest
    @EnumSource(Sfx.class)
    void isAudibleButNeverClips(Sfx sfx) {
        int peak = peak(sfx);

        assertTrue(peak >= QUIETEST_ALLOWED, "inaudible: " + peak);
        assertTrue(peak <= LOUDEST_ALLOWED, "too loud: " + peak);
    }

    @ParameterizedTest
    @EnumSource(Sfx.class)
    void startsAndEndsSilentlySoItDoesNotClick(Sfx sfx) {
        short[] samples = SfxSynth.samples(sfx);

        assertTrue(Math.abs(samples[0]) <= SILENT_EDGE, "clicks at the start: " + samples[0]);
        assertTrue(Math.abs(samples[samples.length - 1]) <= SILENT_EDGE, "clicks at the end");
    }

    @ParameterizedTest
    @EnumSource(Sfx.class)
    void isTheSameEveryTime(Sfx sfx) {
        assertArrayEquals(SfxSynth.wav(sfx), SfxSynth.wav(sfx));
    }

    @Test
    void everyCueSoundsDifferent() {
        Set<Integer> different = new HashSet<>();
        for (Sfx sfx : Sfx.values()) {
            different.add(Arrays.hashCode(SfxSynth.samples(sfx)));
        }

        assertEquals(Sfx.values().length, different.size());
    }

    @Test
    void theMixPutsDangerAboveActionsAndActionsAboveFootsteps() {
        assertTrue(peak(Sfx.STEP) < peak(Sfx.BOMB_PLACE), "footsteps repeat five times a second");
        assertTrue(peak(Sfx.CURSOR) < peak(Sfx.TILE));
        assertTrue(peak(Sfx.BOMB_PLACE) < peak(Sfx.EXPLOSION));
        assertTrue(peak(Sfx.SLIDE) < peak(Sfx.HURT));
    }

    private static int peak(Sfx sfx) {
        int peak = 0;
        for (short sample : SfxSynth.samples(sfx)) {
            peak = Math.max(peak, Math.abs(sample));
        }
        return peak;
    }
}
