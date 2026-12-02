package com.ntnewhorizons.gergcaves;

import net.minecraftforge.event.terraingen.DecorateBiomeEvent;
import net.minecraftforge.event.terraingen.InitMapGenEvent;

import com.ntnewhorizons.gergcaves.world.MapGenGergCaves;
import com.ntnewhorizons.gergcaves.world.MapGenGergRavine;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class TerrainGenHandler {

    @SubscribeEvent
    public void onInitMapGen(InitMapGenEvent event) {
        if (event.type == InitMapGenEvent.EventType.CAVE) {
            event.newGen = new MapGenGergCaves();
        } else if (event.type == InitMapGenEvent.EventType.RAVINE) {
            event.newGen = new MapGenGergRavine();
        }
    }

    // Despite the name, this is the spring generation in BiomeDecorator. Actual lakes use PopulateChunkEvent.
    @SubscribeEvent
    public void onDecorate(DecorateBiomeEvent.Decorate event) {
        if (Config.disableUndergroundLiquid && event.type == DecorateBiomeEvent.Decorate.EventType.LAKE) {
            event.setResult(Event.Result.DENY);
        }
    }
}
