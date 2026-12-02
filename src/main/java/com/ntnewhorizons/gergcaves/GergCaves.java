package com.ntnewhorizons.gergcaves;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

@Mod(
    modid = GergCaves.MODID,
    version = Tags.VERSION,
    name = "GergCaves",
    acceptedMinecraftVersions = "[1.7.10]",
    acceptableRemoteVersions = "*",
    guiFactory = "com.ntnewhorizons.gergcaves.GergCavesGuiFactory")
public class GergCaves {

    public static final String MODID = "gergcaves";

    @SidedProxy(
        clientSide = "com.ntnewhorizons.gergcaves.ClientProxy",
        serverSide = "com.ntnewhorizons.gergcaves.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }
}
