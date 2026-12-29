package org.topiinho.itensclumps;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(ItensClumps.MODID)
public class ItensClumps {
    public static final String MODID = "itens_clumps";

    public ItensClumps(IEventBus modEventBus, ModContainer modContainer) {
        ModEntityTypes.ENTITY_TYPES.register(modEventBus);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
}
