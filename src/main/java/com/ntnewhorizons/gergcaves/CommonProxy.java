package com.ntnewhorizons.gergcaves;

import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        Config.init(event.getSuggestedConfigurationFile());

        MinecraftForge.TERRAIN_GEN_BUS.register(new TerrainGenHandler());
    }
}
