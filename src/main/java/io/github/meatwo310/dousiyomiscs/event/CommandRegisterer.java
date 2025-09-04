package io.github.meatwo310.dousiyomiscs.event;

import io.github.meatwo310.dousiyomiscs.command.DMCommands;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class CommandRegisterer {
    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        DMCommands.register(event.getDispatcher());
    }
}
