package io.github.meatwo310.dousiyomiscs.event;

import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import io.github.meatwo310.dousiyomiscs.DousiyoMiscs;
import io.github.meatwo310.dousiyomiscs.config.ServerConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.slf4j.Logger;

@Mod.EventBusSubscriber(modid = DousiyoMiscs.MODID, bus = Bus.FORGE)
public class ChatMessageInjector {
    private static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void addPrefixSuffix(ServerChatEvent event) {
        try {
            ServerPlayer player = event.getPlayer();
            String playerName = player.getName().getString();

            JsonObject prefixPlayersObject = ServerConfig.getPrefixPlayers();
            JsonObject suffixPlayersObject = ServerConfig.getSuffixPlayers();

            boolean hasPrefix = prefixPlayersObject.has(playerName);
            boolean hasSuffix = suffixPlayersObject.has(playerName);

            if (!hasPrefix && !hasSuffix) {
                return;
            }

            MutableComponent message = event.getMessage().copy();

            // プレフィックスを先頭に追加
            if (hasPrefix) {
                message = Component.literal(prefixPlayersObject.get(playerName).getAsString()).append(message.copy());
            }

            // サフィックスを末尾に追加
            if (hasSuffix) {
                message.append(suffixPlayersObject.get(playerName).getAsString());
            }

            event.setMessage(message);
        } catch (Exception e) {
            LOGGER.error("Error processing chat message for player: {}", event.getPlayer().getName().getString(), e);
        }
    }
}
