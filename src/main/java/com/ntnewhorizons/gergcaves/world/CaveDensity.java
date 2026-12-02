package com.ntnewhorizons.gergcaves.world;

import java.util.Random;

import net.minecraft.util.MathHelper;

import com.ntnewhorizons.gergcaves.noise.DoublePerlinNoise;

/** The shape of the noise caves. Densities below 0 are carved out. */
final class CaveDensity {

    // Terrain less dense than this is close to the surface and only gets tunnels.
    private static final double SURFACE_DENSITY = 170;

    private final DoublePerlinNoise pillar;
    private final DoublePerlinNoise pillarFalloff;
    private final DoublePerlinNoise pillarScale;
    private final DoublePerlinNoise cavern;
    private final DoublePerlinNoise cavernHeight;
    private final DoublePerlinNoise cavernScale;
    private final DoublePerlinNoise cavernFalloff;
    private final DoublePerlinNoise tunnel1;
    private final DoublePerlinNoise tunnel2;
    private final DoublePerlinNoise tunnelScale;
    private final DoublePerlinNoise tunnelFalloff;
    private final DoublePerlinNoise roughness;
    private final DoublePerlinNoise roughnessScale;
    private final DoublePerlinNoise ledge;
    private final DoublePerlinNoise cheese;

    CaveDensity(Random random) {
        pillar = new DoublePerlinNoise(random, -7, 1, 1);
        pillarFalloff = new DoublePerlinNoise(random, -8, 1);
        pillarScale = new DoublePerlinNoise(random, -8, 1);
        cavern = new DoublePerlinNoise(random, -7, 1);
        cavernHeight = new DoublePerlinNoise(random, -8, 1);
        cavernScale = new DoublePerlinNoise(random, -11, 1);
        cavernFalloff = new DoublePerlinNoise(random, -11, 1);
        tunnel1 = new DoublePerlinNoise(random, -7, 1);
        tunnel2 = new DoublePerlinNoise(random, -7, 1);
        tunnelScale = new DoublePerlinNoise(random, -11, 1);
        tunnelFalloff = new DoublePerlinNoise(random, -8, 1);
        roughness = new DoublePerlinNoise(random, -5, 1);
        roughnessScale = new DoublePerlinNoise(random, -8, 1);
        ledge = new DoublePerlinNoise(random, -8, 1);
        cheese = new DoublePerlinNoise(random, -8, 0.5, 1, 2, 1, 2, 1, 0, 2, 0);
    }

    double sample(double terrainDensity, int x, int y, int z) {
        double tunnels = sampleTunnels(x, y, z);
        double roughness = sampleRoughness(x, y, z);

        if (terrainDensity < SURFACE_DENSITY) {
            return Math.min(terrainDensity, (tunnels + roughness) * 640);
        }

        double cheese = sampleCheese(x, y, z) + sampleLedges(x, y, z);
        double caves = Math.min(cheese, Math.min(tunnels, sampleCaverns(x, y, z)) + roughness);
        return 128 * clamp(Math.max(caves, samplePillars(x, y, z)));
    }

    /** Large open caves. */
    private double sampleCheese(int x, int y, int z) {
        double density = clamp(cheese.sample(x, y / 1.5, z) + 0.25);
        // Less dense from y=30 down to y=22, which opens up the deep.
        return density + MathHelper.denormalizeClamp(0.5, 0, (30 - y) / 8.0);
    }

    /** Ledges that make the large caves less round and uniform. */
    private double sampleLedges(int x, int y, int z) {
        double value = ledge.sample(x, y * 8, z);
        return value * value * 4;
    }

    /** Wide, flat caverns that follow a wandering height, mostly between y=0 and y=64. */
    private double sampleCaverns(int x, int y, int z) {
        double scale = cavernScale(cavernScale.sample(x * 2, y, z * 2));
        double falloff = cavernFalloff.sampleInRange(x * 2, y, z * 2, 0.6, 1.3);
        double shape = Math.abs(scale * sampleScaled(cavern, x, y, z, scale)) - 0.083 * falloff;

        double height = cavernHeight.sampleInRange(x, 0, z, 0, 8);
        double distance = Math.abs(height - y / 8.0) - 2 * falloff;
        return clamp(Math.max(distance * distance * distance, shape));
    }

    /** Winding tunnels where two noises are both close to 0. */
    private double sampleTunnels(int x, int y, int z) {
        double scale = tunnelScale(tunnelScale.sample(x * 2, y, z * 2));
        double falloff = tunnelFalloff.sampleInRange(x, y, z, 0.065, 0.088);
        double distance1 = Math.abs(scale * sampleScaled(tunnel1, x, y, z, scale));
        double distance2 = Math.abs(scale * sampleScaled(tunnel2, x, y, z, scale));
        return clamp(Math.max(distance1, distance2) - falloff);
    }

    /** Roughens the walls of tunnels and caverns. */
    private double sampleRoughness(int x, int y, int z) {
        double scale = roughnessScale.sampleInRange(x, y, z, 0, 0.1);
        return (0.4 - Math.abs(roughness.sample(x, y, z))) * scale;
    }

    private double samplePillars(int x, int y, int z) {
        double falloff = pillarFalloff.sampleInRange(x, y, z, 0, 2);
        double scale = pillarScale.sampleInRange(x, y, z, 0, 1.1);
        double density = scale * scale * scale * (pillar.sample(x * 25.0, y * 0.3, z * 25.0) * 2 - falloff);
        // Only keep pillars in certain areas.
        return density > 0.03 ? density : Double.NEGATIVE_INFINITY;
    }

    private static double sampleScaled(DoublePerlinNoise noise, int x, int y, int z, double scale) {
        return noise.sample(x / scale, y / scale, z / scale);
    }

    private static double cavernScale(double value) {
        if (value < -0.75) return 0.5;
        if (value < -0.5) return 0.75;
        if (value < 0.5) return 1;
        return value < 0.75 ? 2 : 3;
    }

    private static double tunnelScale(double value) {
        if (value < -0.5) return 0.75;
        if (value < 0) return 1;
        return value < 0.5 ? 1.5 : 2;
    }

    private static double clamp(double value) {
        return MathHelper.clamp_double(value, -1, 1);
    }
}
