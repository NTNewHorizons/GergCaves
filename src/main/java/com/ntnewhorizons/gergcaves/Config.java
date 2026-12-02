package com.ntnewhorizons.gergcaves;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public class Config {

    // Used by the config screen.
    public static Configuration configuration;

    public static boolean smoothBedrock = false;
    public static int caveLavaLevel = 2;
    public static boolean disableUndergroundLiquid = true;

    public static void init(File configFile) {
        configuration = new Configuration(configFile);
        synchronizeConfiguration();
    }

    // Called on startup and after the config screen. World generation reads these fields live.
    public static void synchronizeConfiguration() {
        smoothBedrock = configuration.getBoolean(
            "smoothBedrock",
            Configuration.CATEGORY_GENERAL,
            smoothBedrock,
            "Generate a single flat layer of bedrock, and stop noise caves above y=5.");
        caveLavaLevel = configuration.getInt(
            "caveLavaLevel",
            Configuration.CATEGORY_GENERAL,
            caveLavaLevel,
            0,
            256,
            "Caves and ravines are filled with lava below this height. Vanilla is 11.");
        disableUndergroundLiquid = configuration.getBoolean(
            "disableUndergroundLiquid",
            Configuration.CATEGORY_GENERAL,
            disableUndergroundLiquid,
            "Don't generate water and lava springs.");

        if (configuration.hasChanged()) {
            configuration.save();
        }
    }
}
