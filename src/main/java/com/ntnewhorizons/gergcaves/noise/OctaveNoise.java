package com.ntnewhorizons.gergcaves.noise;

import java.util.Random;

/** Sum of Perlin octaves, each with double the frequency and half the base amplitude of the previous one. */
final class OctaveNoise {

    private final PerlinNoise[] octaves;
    private final double[] frequencies;
    private final double[] amplitudes;

    /**
     * @param firstOctave log2 of the first octave's frequency
     * @param weights     multiplier of each octave's amplitude, 0 to skip the octave
     */
    OctaveNoise(Random random, int firstOctave, double... weights) {
        int count = weights.length;
        octaves = new PerlinNoise[count];
        frequencies = new double[count];
        amplitudes = new double[count];

        double frequency = Math.pow(2, firstOctave);
        // Normalizes the base amplitudes so they add up to 1.
        double amplitude = Math.pow(2, count - 1) / (Math.pow(2, count) - 1);
        for (int i = 0; i < count; i++) {
            if (weights[i] != 0) {
                octaves[i] = new PerlinNoise(random);
            }
            frequencies[i] = frequency;
            amplitudes[i] = amplitude * weights[i];
            frequency *= 2;
            amplitude /= 2;
        }
    }

    double sample(double x, double y, double z) {
        double value = 0;
        for (int i = 0; i < octaves.length; i++) {
            if (octaves[i] != null) {
                double frequency = frequencies[i];
                value += amplitudes[i] * octaves[i].sample(x * frequency, y * frequency, z * frequency);
            }
        }
        return value;
    }
}
