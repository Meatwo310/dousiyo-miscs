package io.github.meatwo310.dousiyomiscs.command;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.meatwo310.dousiyomiscs.config.ServerConfig;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

import javax.annotation.Nullable;

public class ChatPrefixSuffix {
    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("suffix")
                .requires(stack -> stack.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("online")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("suffix", StringArgumentType.string())
                                        .executes(ctx -> DMCommands.executeCommand(ctx, ChatPrefixSuffix::setSuffixOnline))
                                )
                                .executes(ctx -> DMCommands.executeCommand(ctx, ChatPrefixSuffix::getSuffixOnline))
                        )
                )
                .then(Commands.literal("offline")
                        .then(Commands.argument("playerName", StringArgumentType.string())
                                .then(Commands.argument("suffix", StringArgumentType.string())
                                        .executes(ctx -> DMCommands.executeCommand(ctx, ChatPrefixSuffix::setSuffixOffline))
                                )
                                .executes(ctx -> DMCommands.executeCommand(ctx, ChatPrefixSuffix::getSuffixOffline))
                        )
                )
        );
    }

    static int getSuffixOnline(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
        String playerName = player.getName().getString();
        return getSuffix(ctx, player, playerName);
    }

    static int getSuffixOffline(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        String playerName = StringArgumentType.getString(ctx, "playerName");
        return getSuffix(ctx, null, playerName);
    }

    private static int getSuffix(CommandContext<CommandSourceStack> ctx, @Nullable ServerPlayer player, String playerName) {
        JsonObject suffixPlayersObject = ServerConfig.getSuffixPlayers();
        JsonElement suffixNullable = suffixPlayersObject.get(playerName);
        String suffix = suffixNullable == null ? null : suffixNullable.getAsString();

        MutableComponent result;
        if (suffix == null) {
            result = Component.literal("のsuffixは設定されていません");
        } else {
            result = Component.literal("のsuffixは「" + suffix + "」です");
        }
        ctx.getSource().sendSuccess(() -> DMCommands.PLACEHOLDER.copy()
                        .append(player == null ? Component.literal(playerName) : player.getDisplayName())
                        .append(result),
                false
        );
        return Command.SINGLE_SUCCESS;
    }

    static int setSuffixOnline(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
        String playerName = player.getName().getString();
        String newSuffix = StringArgumentType.getString(ctx, "suffix");
        return setSuffix(ctx, player, playerName, newSuffix);
    }

    static int setSuffixOffline(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        String playerName = StringArgumentType.getString(ctx, "playerName");
        String newSuffix = StringArgumentType.getString(ctx, "suffix");
        return setSuffix(ctx, null, playerName, newSuffix);
    }

    private static int setSuffix(CommandContext<CommandSourceStack> ctx, @Nullable ServerPlayer player, String playerName, String newSuffix) {
        JsonObject suffixPlayersObject = ServerConfig.getSuffixPlayers();
        JsonElement oldSuffixNullable = suffixPlayersObject.get(playerName);
        String oldSuffix = oldSuffixNullable == null ? "" : oldSuffixNullable.getAsString();

        if (newSuffix.isEmpty()) {
            suffixPlayersObject.remove(playerName);
        } else if (oldSuffix.isEmpty()) {
            suffixPlayersObject.add(playerName, new JsonPrimitive(newSuffix));
        } else {
            suffixPlayersObject.add(playerName, new JsonPrimitive(newSuffix));
        }
        ServerConfig.SUFFIX_PLAYERS.set(suffixPlayersObject.toString());

        MutableComponent result;
        if (oldSuffix.isEmpty() && newSuffix.isEmpty()) {
            result = Component.literal("のsuffixは設定されていません");
        } else if (oldSuffix.equals(newSuffix)) {
            result = Component.literal("のsuffixは「" + newSuffix + "」のまま変更されませんでした");
        } else if (newSuffix.isEmpty()) {
            result = Component.literal("のsuffix「" + oldSuffix + "」は削除されました");
        } else if (oldSuffix.isEmpty()) {
            result = Component.literal("のsuffixを「" + newSuffix + "」に設定しました");
        } else {
            result = Component.literal("のsuffix「" + oldSuffix + "」を「" + newSuffix + "」に変更しました");
        }
        ctx.getSource().sendSuccess(() -> DMCommands.PLACEHOLDER.copy()
                        .append(player == null ? Component.literal(playerName) : player.getDisplayName())
                        .append(result),
                true // notify to all OPs
        );

        return Command.SINGLE_SUCCESS;
    }
}
