package com.ntnewhorizons.gergcaves.world;

import java.util.Random;

import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.NoiseGeneratorOctaves;
import net.minecraft.world.gen.NoiseGeneratorPerlin;

/**
 * Recreates the lower part of the density that ChunkProviderGenerate builds its terrain from, so caves know how far
 * they are from the surface.
 */
final class TerrainDensity {

    /** Grid points per chunk on the x and z axes, 4 blocks apart. */
    static final int WIDTH = 5;
    /** Grid points on the y axis, 8 blocks apart. */
    static final int HEIGHT = 8;

    // Each column's height is blended from the biomes this many grid points around it.
    private static final int BLEND_RADIUS = 2;
    private static final int BLEND_WIDTH = 2 * BLEND_RADIUS + 1;
    private static final int BIOMES_WIDTH = 10;
    private static final float[] BLEND_WEIGHTS = new float[BLEND_WIDTH * BLEND_WIDTH];

    static {
        for (int x = -BLEND_RADIUS; x <= BLEND_RADIUS; x++) {
            for (int z = -BLEND_RADIUS; z <= BLEND_RADIUS; z++) {
                BLEND_WEIGHTS[blendIndex(x, z)] = 10 / MathHelper.sqrt_float(x * x + z * z + 0.2F);
            }
        }
    }

    private final World world;
    private final NoiseGeneratorOctaves lowerNoise;
    private final NoiseGeneratorOctaves upperNoise;
    private final NoiseGeneratorOctaves blendNoise;
    private final NoiseGeneratorOctaves depthNoise;

    private double[] lower;
    private double[] upper;
    private double[] blend;
    private double[] depth;
    private BiomeGenBase[] biomes;

    private final double[] density = new double[WIDTH * WIDTH * HEIGHT];
    private final double[] lowestRootHeight = new double[WIDTH * WIDTH];

    TerrainDensity(World world) {
        this.world = world;

        // Has to create the same generators in the same order as ChunkProviderGenerate to match the actual terrain.
        Random random = new Random(world.getSeed());
        lowerNoise = new NoiseGeneratorOctaves(random, 16);
        upperNoise = new NoiseGeneratorOctaves(random, 16);
        blendNoise = new NoiseGeneratorOctaves(random, 8);
        new NoiseGeneratorPerlin(random, 4);
        new NoiseGeneratorOctaves(random, 10);
        depthNoise = new NoiseGeneratorOctaves(random, 16);
    }

    /** Terrain density at a grid point of the last generated chunk. Positive is solid. */
    double getDensity(int x, int y, int z) {
        return density[(x * WIDTH + z) * HEIGHT + y];
    }

    /** Lowest biome root height around a grid column of the last generated chunk, at most 0. */
    double getLowestRootHeight(int x, int z) {
        return lowestRootHeight[x * WIDTH + z];
    }

    void generate(int chunkX, int chunkZ) {
        int gridX = chunkX * 4;
        int gridZ = chunkZ * 4;
        depth = depthNoise.generateNoiseOctaves(depth, gridX, gridZ, WIDTH, WIDTH, 200, 200, 0.5);
        blend = generateNoise(blendNoise, blend, gridX, gridZ, 8.555150000000001, 4.277575000000001);
        lower = generateNoise(lowerNoise, lower, gridX, gridZ, 684.412, 684.412);
        upper = generateNoise(upperNoise, upper, gridX, gridZ, 684.412, 684.412);
        biomes = world.getWorldChunkManager()
            .getBiomesForGeneration(biomes, gridX - BLEND_RADIUS, gridZ - BLEND_RADIUS, BIOMES_WIDTH, BIOMES_WIDTH);

        for (int x = 0; x < WIDTH; x++) {
            for (int z = 0; z < WIDTH; z++) {
                generateColumn(x, z);
            }
        }
    }

    private static double[] generateNoise(NoiseGeneratorOctaves noise, double[] values, int gridX, int gridZ,
        double scaleXZ, double scaleY) {
        return noise.generateNoiseOctaves(values, gridX, 0, gridZ, WIDTH, HEIGHT, WIDTH, scaleXZ, scaleY, scaleXZ);
    }

    private void generateColumn(int x, int z) {
        boolean amplified = world.getWorldInfo()
            .getTerrainType() == WorldType.AMPLIFIED;
        float centerHeight = getBiome(x, z).rootHeight;
        float totalHeight = 0;
        float totalVariation = 0;
        float totalWeight = 0;
        double lowestHeight = 0;

        for (int offsetX = -BLEND_RADIUS; offsetX <= BLEND_RADIUS; offsetX++) {
            for (int offsetZ = -BLEND_RADIUS; offsetZ <= BLEND_RADIUS; offsetZ++) {
                BiomeGenBase biome = getBiome(x + offsetX, z + offsetZ);
                float height = biome.rootHeight;
                float variation = biome.heightVariation;
                if (amplified && height > 0) {
                    height = 1 + height * 2;
                    variation = 1 + variation * 4;
                }

                float weight = BLEND_WEIGHTS[blendIndex(offsetX, offsetZ)] / (height + 2);
                if (biome.rootHeight > centerHeight) {
                    weight /= 2;
                }

                totalHeight += height * weight;
                totalVariation += variation * weight;
                totalWeight += weight;
                lowestHeight = Math.min(lowestHeight, biome.rootHeight);
            }
        }

        int column = x * WIDTH + z;
        lowestRootHeight[column] = lowestHeight;

        double height = (totalHeight / totalWeight * 4 - 1) / 8;
        double variation = totalVariation / totalWeight * 0.9F + 0.1F;
        // In grid points.
        double surfaceY = 8.5 + (height + scaleDepth(depth[column]) * 0.2) * 4.25;

        for (int y = 0; y < HEIGHT; y++) {
            double falloff = (y - surfaceY) * 6 / variation;
            if (falloff < 0) {
                falloff *= 4;
            }

            int i = column * HEIGHT + y;
            density[i] = MathHelper.denormalizeClamp(lower[i] / 512, upper[i] / 512, (blend[i] / 10 + 1) / 2) - falloff;
        }
    }

    private BiomeGenBase getBiome(int x, int z) {
        return biomes[x + BLEND_RADIUS + (z + BLEND_RADIUS) * BIOMES_WIDTH];
    }

    private static int blendIndex(int offsetX, int offsetZ) {
        return offsetX + BLEND_RADIUS + (offsetZ + BLEND_RADIUS) * BLEND_WIDTH;
    }

    private static double scaleDepth(double depth) {
        depth /= 8000;
        if (depth < 0) {
            depth *= -0.3;
        }
        depth = depth * 3 - 2;
        return depth < 0 ? Math.max(depth / 2, -1) / 2.8 : Math.min(depth, 1) / 8;
    }
}
