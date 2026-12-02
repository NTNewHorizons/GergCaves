package com.ntnewhorizons.gergcaves.noise;

import java.util.Random;

import net.minecraft.util.MathHelper;

/** Single octave of improved Perlin noise. */
final class PerlinNoise {

    private static final int[][] GRADIENTS = { { 1, 1, 0 }, { -1, 1, 0 }, { 1, -1, 0 }, { -1, -1, 0 }, { 1, 0, 1 },
        { -1, 0, 1 }, { 1, 0, -1 }, { -1, 0, -1 }, { 0, 1, 1 }, { 0, -1, 1 }, { 0, 1, -1 }, { 0, -1, -1 }, { 1, 1, 0 },
        { 0, -1, 1 }, { -1, 1, 0 }, { 0, -1, -1 } };

    private final int[] permutations = new int[256];
    private final double originX;
    private final double originY;
    private final double originZ;

    PerlinNoise(Random random) {
        originX = random.nextDouble() * 256;
        originY = random.nextDouble() * 256;
        originZ = random.nextDouble() * 256;

        for (int i = 0; i < 256; i++) {
            permutations[i] = i;
        }
        for (int i = 0; i < 256; i++) {
            int j = i + random.nextInt(256 - i);
            int swapped = permutations[i];
            permutations[i] = permutations[j];
            permutations[j] = swapped;
        }
    }

    double sample(double x, double y, double z) {
        x += originX;
        y += originY;
        z += originZ;
        int cellX = MathHelper.floor_double(x);
        int cellY = MathHelper.floor_double(y);
        int cellZ = MathHelper.floor_double(z);
        // Position inside the cell.
        x -= cellX;
        y -= cellY;
        z -= cellZ;

        int x0 = permute(cellX);
        int x1 = permute(cellX + 1);
        int x0y0 = permute(x0 + cellY) + cellZ;
        int x0y1 = permute(x0 + cellY + 1) + cellZ;
        int x1y0 = permute(x1 + cellY) + cellZ;
        int x1y1 = permute(x1 + cellY + 1) + cellZ;

        double fadeX = fade(x);
        double fadeY = fade(y);
        double z0 = lerp(
            fadeY,
            lerp(fadeX, gradient(x0y0, x, y, z), gradient(x1y0, x - 1, y, z)),
            lerp(fadeX, gradient(x0y1, x, y - 1, z), gradient(x1y1, x - 1, y - 1, z)));
        double z1 = lerp(
            fadeY,
            lerp(fadeX, gradient(x0y0 + 1, x, y, z - 1), gradient(x1y0 + 1, x - 1, y, z - 1)),
            lerp(fadeX, gradient(x0y1 + 1, x, y - 1, z - 1), gradient(x1y1 + 1, x - 1, y - 1, z - 1)));
        return lerp(fade(z), z0, z1);
    }

    private int permute(int hash) {
        return permutations[hash & 255];
    }

    private double gradient(int hash, double x, double y, double z) {
        int[] gradient = GRADIENTS[permute(hash) & 15];
        return gradient[0] * x + gradient[1] * y + gradient[2] * z;
    }

    private static double fade(double t) {
        return t * t * t * (t * (t * 6 - 15) + 10);
    }

    private static double lerp(double delta, double start, double end) {
        return start + delta * (end - start);
    }
}
