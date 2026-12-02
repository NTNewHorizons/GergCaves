package com.ntnewhorizons.gergcaves.world;

import net.minecraft.block.Block;
import net.minecraft.world.gen.MapGenRavine;

/** Vanilla ravines with a configurable lava level. */
public class MapGenGergRavine extends MapGenRavine {

    @Override
    protected void digBlock(Block[] blocks, int index, int x, int y, int z, int chunkX, int chunkZ, boolean foundTop) {
        super.digBlock(blocks, index, x, CaveLava.digHeight(index), z, chunkX, chunkZ, foundTop);
    }
}
