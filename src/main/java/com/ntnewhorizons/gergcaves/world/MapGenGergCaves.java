package com.ntnewhorizons.gergcaves.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.MapGenCaves;

import com.ntnewhorizons.gergcaves.Config;

/** Vanilla caves, plus noise caves. */
public class MapGenGergCaves extends MapGenCaves {

    // Keeps the cave noise from being seeded the same as the terrain noise.
    private static final long SEED_SALT = 0x6765726763617665L;

    private static final int WIDTH = TerrainDensity.WIDTH;
    private static final int HEIGHT = TerrainDensity.HEIGHT;
    // Distance between grid points in blocks.
    private static final int CELL_WIDTH = 4;
    private static final int CELL_HEIGHT = 8;

    // All of vanilla's bedrock is at or below this y. Noise caves stay above it with smooth bedrock.
    private static final int MAX_BEDROCK = 5;

    private final double[] densities = new double[WIDTH * WIDTH * HEIGHT];
    private TerrainDensity terrainDensity;
    private CaveDensity caveDensity;

    /** Generates the caves of a chunk. */
    @Override
    public void func_151539_a(IChunkProvider provider, World world, int chunkX, int chunkZ, Block[] blocks) {
        if (worldObj != world) {
            terrainDensity = new TerrainDensity(world);
            caveDensity = new CaveDensity(new Random(world.getSeed() ^ SEED_SALT));
        }
        if (Config.smoothBedrock) {
            smoothBedrock(blocks);
        }
        super.func_151539_a(provider, world, chunkX, chunkZ, blocks);
        generateDensities(chunkX, chunkZ);
        carveNoiseCaves(blocks);
    }

    @Override
    protected void digBlock(Block[] blocks, int index, int x, int y, int z, int chunkX, int chunkZ, boolean foundTop) {
        super.digBlock(blocks, index, x, CaveLava.digHeight(index), z, chunkX, chunkZ, foundTop);
    }

    private static void smoothBedrock(Block[] blocks) {
        for (int column = 0; column < blocks.length; column += 256) {
            for (int y = 1; y <= MAX_BEDROCK; y++) {
                if (blocks[column + y] == Blocks.bedrock) {
                    blocks[column + y] = Blocks.stone;
                }
            }
        }
    }

    private void generateDensities(int chunkX, int chunkZ) {
        terrainDensity.generate(chunkX, chunkZ);

        for (int x = 0; x < WIDTH; x++) {
            for (int z = 0; z < WIDTH; z++) {
                generateColumn(x, z, chunkX * 16 + x * CELL_WIDTH, chunkZ * 16 + z * CELL_WIDTH);
            }
        }
    }

    private void generateColumn(int x, int z, int blockX, int blockZ) {
        // Caves close off below sea level, and further down around low biomes like oceans. Each unit of root height is
        // roughly 16 blocks, 20 leaves some more room.
        double lowestRootHeight = terrainDensity.getLowestRootHeight(x, z);
        int closedY = (int) ((56 + lowestRootHeight * 20) / CELL_HEIGHT);
        double closedDensity = 20 - lowestRootHeight * 30;

        for (int y = 0; y < HEIGHT; y++) {
            double density = closedDensity;
            if (y < closedY) {
                density = caveDensity.sample(terrainDensity.getDensity(x, y, z), blockX, y * CELL_HEIGHT, blockZ);
                density = MathHelper.denormalizeClamp(density, closedDensity, (y - closedY + 2) / 2.0);
            }
            densities[densityIndex(x, y, z)] = density;
        }
    }

    private void carveNoiseCaves(Block[] blocks) {
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                carveColumn(blocks, x, z);
            }
        }
    }

    private void carveColumn(Block[] blocks, int x, int z) {
        int column = x << 12 | z << 8;
        int minY = Config.smoothBedrock ? MAX_BEDROCK + 1 : 1;

        double upper = interpolateDensity(x, 0, z);
        for (int gridY = 0; gridY < HEIGHT - 1; gridY++) {
            double lower = upper;
            upper = interpolateDensity(x, gridY + 1, z);
            for (int offset = 0; offset < CELL_HEIGHT; offset++) {
                int y = gridY * CELL_HEIGHT + offset;
                if (y >= minY && lerp((double) offset / CELL_HEIGHT, lower, upper) < 0) {
                    carve(blocks, column | y);
                }
            }
        }
    }

    private double interpolateDensity(int x, int gridY, int z) {
        int gridX = x / CELL_WIDTH;
        int gridZ = z / CELL_WIDTH;
        double deltaX = (double) (x % CELL_WIDTH) / CELL_WIDTH;
        double deltaZ = (double) (z % CELL_WIDTH) / CELL_WIDTH;
        double z0 = lerp(
            deltaX,
            densities[densityIndex(gridX, gridY, gridZ)],
            densities[densityIndex(gridX + 1, gridY, gridZ)]);
        double z1 = lerp(
            deltaX,
            densities[densityIndex(gridX, gridY, gridZ + 1)],
            densities[densityIndex(gridX + 1, gridY, gridZ + 1)]);
        return lerp(deltaZ, z0, z1);
    }

    private static void carve(Block[] blocks, int index) {
        Block block = blocks[index];
        if (block == null || block.getMaterial()
            .isLiquid()) {
            return;
        }
        if (block == Blocks.bedrock) {
            blocks[index] = Blocks.stone;
        } else {
            blocks[index] = CaveLava.isLava(index) ? Blocks.lava : null;
        }
    }

    private static int densityIndex(int x, int y, int z) {
        return (x * WIDTH + z) * HEIGHT + y;
    }

    private static double lerp(double delta, double start, double end) {
        return start + delta * (end - start);
    }
}
