package org.topiinho.itensclumps;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    public static final double VANILLA_RADIUS = 0.5;
    public static final double MAX_RADIUS = 16.0;
    private static final double DEFAULT_RADIUS = 1.5;

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue MERGE_RADIUS = BUILDER
            .comment("How far apart, in blocks, identical ground items can be and still merge.",
                    "0.5 is the vanilla distance. Beyond it, items only merge if there is no solid block between them.")
            .defineInRange("mergeRadius", DEFAULT_RADIUS, VANILLA_RADIUS, MAX_RADIUS);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
