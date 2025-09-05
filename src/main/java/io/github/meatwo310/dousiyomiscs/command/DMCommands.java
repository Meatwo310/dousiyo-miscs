package io.github.meatwo310.dousiyomiscs.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod.EventBusSubscriber
public class DMCommands {
    private static final Logger LOGGER = LogUtils.getLogger();
    static final Component PLACEHOLDER = Component.empty().append(Component
            .literal("[DMiscs] ")
            .withStyle(ChatFormatting.YELLOW)
    );

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        var dispatcher = event.getDispatcher();
        ChatPrefixSuffix.register(dispatcher);
        HammerOfJustice.register(dispatcher);
    }

    /**
     * コマンド実行をtry-catchで囲むラッパーメソッド
     *
     * @param ctx コマンドコンテキスト
     * @param commandFunc 実行する実際のコマンド関数
     * @return コマンド実行結果
     */
    static int exec(CommandContext<CommandSourceStack> ctx, CommandExecutor commandFunc) throws CommandSyntaxException {
        try {
            return commandFunc.execute(ctx);
        } catch (Exception e) {
            LOGGER.error("コマンド実行中にエラーが発生しました", e);
            throw new SimpleCommandExceptionType(Component.literal(e.getMessage())).create();
        }
    }

    @FunctionalInterface
    interface CommandExecutor {
        int execute(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException;
    }
}
