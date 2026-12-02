package com.ntnewhorizons.gergcaves.noise;

import java.util.Random;

/** Two octave noises at slightly different scales added together, as in modern noise caves. Mostly in [-1, 1]. */
public final class DoublePerlinNoise {

    private static final double SECOND_SCALE = 1.0181268882175227;

    private final OctaveNoise first;
    private final OctaveNoise second;
    private final double amplitude;

    /**
     * @param firstOctave log2 of the first octave's frequency
     * @param weights     multiplier of each octave's amplitude, 0 to skip the octave
     */
    public DoublePerlinNoise(Random random, int firstOctave, double... weights) {
        first = new OctaveNoise(random, firstOctave, weights);
        second = new OctaveNoise(random, firstOctave, weights);

        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        for (int i = 0; i < weights.length; i++) {
            if (weights[i] != 0) {
                lowest = Math.min(lowest, i);
                highest = Math.max(highest, i);
            }
        }
        int span = highest - lowest + 1;
        amplitude = 5.0 / 3.0 * span / (span + 1);
    }

    public double sample(double x, double y, double z) {
        return (first.sample(x, y, z) + second.sample(x * SECOND_SCALE, y * SECOND_SCALE, z * SECOND_SCALE))
            * amplitude;
    }

    /** Samples with [-1, 1] mapped to [min, max], without clamping. */
    public double sampleInRange(double x, double y, double z, double min, double max) {
        return min + (sample(x, y, z) + 1) / 2 * (max - min);
    }
}
