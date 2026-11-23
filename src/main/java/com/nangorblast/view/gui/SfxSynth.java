package com.nangorblast.view.gui;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;

/**
 * Turns an {@link Sfx} recipe into a WAV in memory (G-05). It is a very small chip-tune synthesiser:
 * four wave shapes, a glide from one pitch to another and a fade, with no LibGDX in it, so the
 * sounds are tested without an audio device.
 */
final class SfxSynth {

    static final int SAMPLE_RATE = 22_050;

    private static final int BYTES_PER_SAMPLE = 2;
    private static final int HEADER_BYTES = 44;
    private static final int FORMAT_CHUNK_BYTES = 16;
    private static final short PCM = 1;
    private static final short MONO = 1;
    private static final double ATTACK_SECONDS = 0.004; // fading in over 4 ms avoids a click
    private static final double FADE_CURVE = 1.5;

    enum Wave { SQUARE, TRIANGLE, SINE, NOISE }

    /** One tone gliding from one pitch to another while it fades out. */
    record Tone(Wave wave, double fromHz, double toHz, double seconds, double volume) {

        int length() {
            return (int) Math.round(seconds * SAMPLE_RATE);
        }
    }

    /** Tones that follow each other. The layers of one sound play together. */
    record Layer(List<Tone> tones) {

        int length() {
            return tones.stream().mapToInt(Tone::length).sum();
        }
    }

    private SfxSynth() {
    }

    static Layer layer(Tone... tones) {
        return new Layer(List.of(tones));
    }

    static Tone square(double fromHz, double toHz, double seconds, double volume) {
        return new Tone(Wave.SQUARE, fromHz, toHz, seconds, volume);
    }

    static Tone triangle(double fromHz, double toHz, double seconds, double volume) {
        return new Tone(Wave.TRIANGLE, fromHz, toHz, seconds, volume);
    }

    static Tone sine(double fromHz, double toHz, double seconds, double volume) {
        return new Tone(Wave.SINE, fromHz, toHz, seconds, volume);
    }

    /** Random steps. The pitch is how often the step changes: high is a hiss, low is a rumble. */
    static Tone noise(double fromHz, double toHz, double seconds, double volume) {
        return new Tone(Wave.NOISE, fromHz, toHz, seconds, volume);
    }

    static Tone rest(double seconds) {
        return new Tone(Wave.SINE, 1, 1, seconds, 0);
    }

    static short[] samples(Sfx sfx) {
        double[] mix = new double[sfx.layers().stream().mapToInt(Layer::length).max().orElse(0)];
        Random noise = new Random(sfx.name().hashCode()); // seeded, so a sound is the same on every run
        for (Layer layer : sfx.layers()) {
            int start = 0;
            for (Tone tone : layer.tones()) {
                add(mix, start, tone, noise);
                start += tone.length();
            }
        }
        short[] samples = new short[mix.length];
        for (int i = 0; i < mix.length; i++) {
            samples[i] = (short) Math.round(Math.max(-1, Math.min(1, mix[i])) * Short.MAX_VALUE);
        }
        return samples;
    }

    private static void add(double[] mix, int start, Tone tone, Random noise) {
        int length = tone.length();
        double phase = 0;
        double step = noise.nextDouble() * 2 - 1;
        for (int i = 0; i < length; i++) {
            double done = (double) i / length;
            double value = switch (tone.wave()) {
                case SQUARE -> phase < 0.5 ? 1 : -1;
                case TRIANGLE -> 1 - 4 * Math.abs(phase - 0.5);
                case SINE -> Math.sin(2 * Math.PI * phase);
                case NOISE -> step;
            };
            double fadeIn = Math.min(1, i / (ATTACK_SECONDS * SAMPLE_RATE));
            double fadeOut = Math.pow(1 - done, FADE_CURVE);
            mix[start + i] += value * tone.volume() * fadeIn * fadeOut;

            phase += tone.fromHz() * Math.pow(tone.toHz() / tone.fromHz(), done) / SAMPLE_RATE;
            if (phase >= 1) {
                phase -= Math.floor(phase);
                step = noise.nextDouble() * 2 - 1;
            }
        }
    }

    /** The sound as the bytes of a 16-bit mono WAV file. */
    static byte[] wav(Sfx sfx) {
        short[] samples = samples(sfx);
        int dataBytes = samples.length * BYTES_PER_SAMPLE;
        ByteBuffer file = ByteBuffer.allocate(HEADER_BYTES + dataBytes).order(ByteOrder.LITTLE_ENDIAN);
        file.put(ascii("RIFF")).putInt(HEADER_BYTES - 8 + dataBytes).put(ascii("WAVE"));
        file.put(ascii("fmt ")).putInt(FORMAT_CHUNK_BYTES).putShort(PCM).putShort(MONO)
                .putInt(SAMPLE_RATE).putInt(SAMPLE_RATE * BYTES_PER_SAMPLE)
                .putShort((short) BYTES_PER_SAMPLE).putShort((short) (BYTES_PER_SAMPLE * Byte.SIZE));
        file.put(ascii("data")).putInt(dataBytes);
        for (short sample : samples) {
            file.putShort(sample);
        }
        return file.array();
    }

    private static byte[] ascii(String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }
}
