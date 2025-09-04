package io.github.meatwo310.dousiyomiscs;

import io.github.meatwo310.dousiyomiscs.config.ClientConfig;
import io.github.meatwo310.dousiyomiscs.config.ServerConfig;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(DousiyoMiscs.MODID)
public class DousiyoMiscs {
    public static final String MODID = "dousiyomiscs";

    public DousiyoMiscs(FMLJavaModLoadingContext ctx) {
        ctx.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        ctx.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
    }
}
