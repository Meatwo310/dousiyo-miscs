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
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class ChatPrefixSuffix {
    /**
     * PrefixとSuffixのコマンドをまとめて登録します。
     * @param dispatcher コマンドディスパッチャー
     */
    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        for (SettingType type : SettingType.values()) {
            dispatcher.register(Commands.literal(type.name)
                    .requires(stack -> stack.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    .then(Commands.literal("online")
                            .then(Commands.argument("player", EntityArgument.player())
                                    .then(Commands.argument(type.name, StringArgumentType.string())
                                            .executes(ctx -> DMCommands.exec(ctx, c -> setSetting(c, type, true)))
                                    )
                                    .executes(ctx -> DMCommands.exec(ctx, c -> getSetting(c, type, true)))
                            )
                    )
                    .then(Commands.literal("offline")
                            .then(Commands.argument("playerName", StringArgumentType.string())
                                    .then(Commands.argument(type.name, StringArgumentType.string())
                                            .executes(ctx -> DMCommands.exec(ctx, c -> setSetting(c, type, false)))
                                    )
                                    .executes(ctx -> DMCommands.exec(ctx, c -> getSetting(c, type, false)))
                            )
                    )
            );
        }
    }

    /**
     * プレイヤーの設定（Prefix/Suffix）を取得する共通処理
     * @param ctx コマンドコンテキスト
     * @param type 設定タイプ
     * @param isOnline オンラインプレイヤーかどうか
     * @return コマンド実行結果
     * @throws CommandSyntaxException 構文エラー
     */
    private static int getSetting(CommandContext<CommandSourceStack> ctx, SettingType type, boolean isOnline) throws CommandSyntaxException {
        ServerPlayer player = isOnline ? EntityArgument.getPlayer(ctx, "player") : null;
        String playerName = isOnline ? player.getName().getString() : StringArgumentType.getString(ctx, "playerName");

        JsonObject playersObject = type.playersObjectSupplier.get();
        JsonElement settingNullable = playersObject.get(playerName);
        String setting = settingNullable == null ? null : settingNullable.getAsString();

        MutableComponent result;
        if (setting == null) {
            result = Component.literal("の" + type.name + "は設定されていません");
        } else {
            result = Component.literal("の" + type.name + "は「" + setting + "」です");
        }
        ctx.getSource().sendSuccess(() -> DMCommands.PLACEHOLDER.copy()
                        .append(player == null ? Component.literal(playerName) : player.getDisplayName())
                        .append(result),
                false
        );
        return Command.SINGLE_SUCCESS;
    }

    /**
     * プレイヤーの設定（Prefix/Suffix）を設定する共通処理
     * @param ctx コマンドコンテキスト
     * @param type 設定タイプ
     * @param isOnline オンラインプレイヤーかどうか
     * @return コマンド実行結果
     * @throws CommandSyntaxException 構文エラー
     */
    private static int setSetting(CommandContext<CommandSourceStack> ctx, SettingType type, boolean isOnline) throws CommandSyntaxException {
        ServerPlayer player = isOnline ? EntityArgument.getPlayer(ctx, "player") : null;
        String playerName = isOnline ? player.getName().getString() : StringArgumentType.getString(ctx, "playerName");
        String newSetting = StringArgumentType.getString(ctx, type.name);

        JsonObject playersObject = type.playersObjectSupplier.get();
        JsonElement oldSettingNullable = playersObject.get(playerName);
        String oldSetting = oldSettingNullable == null ? "" : oldSettingNullable.getAsString();

        if (newSetting.isEmpty()) {
            playersObject.remove(playerName);
        } else {
            playersObject.add(playerName, new JsonPrimitive(newSetting));
        }

        // enum経由でConfigの更新処理を呼び出す
        type.configSetter.accept(playersObject.toString());

        MutableComponent result = getResult(type, oldSetting, newSetting);
        ctx.getSource().sendSuccess(() -> DMCommands.PLACEHOLDER.copy()
                        .append(player == null ? Component.literal(playerName) : player.getDisplayName())
                        .append(result),
                true // notify to all OPs
        );

        return Command.SINGLE_SUCCESS;
    }

    private static @NotNull MutableComponent getResult(SettingType type, String oldSetting, String newSetting) {
        MutableComponent result;
        if (oldSetting.isEmpty() && newSetting.isEmpty()) {
            result = Component.literal("の" + type.name + "は設定されていません");
        } else if (oldSetting.equals(newSetting)) {
            result = Component.literal("の" + type.name + "は「" + newSetting + "」のまま変更されませんでした");
        } else if (newSetting.isEmpty()) {
            result = Component.literal("の" + type.name + "「" + oldSetting + "」は削除されました");
        } else if (oldSetting.isEmpty()) {
            result = Component.literal("の" + type.name + "を「" + newSetting + "」に設定しました");
        } else {
            result = Component.literal("の" + type.name + "「" + oldSetting + "」を「" + newSetting + "」に変更しました");
        }
        return result;
    }

    /**
     * 設定の種類（Prefix/Suffix）を定義するenum
     */
    private enum SettingType {
        PREFIX("prefix", ServerConfig::getPrefixPlayers, ServerConfig.PREFIX_PLAYERS::set),
        SUFFIX("suffix", ServerConfig::getSuffixPlayers, ServerConfig.SUFFIX_PLAYERS::set);

        private final String name;
        private final Supplier<JsonObject> playersObjectSupplier;
        private final Consumer<String> configSetter;

        SettingType(String name, Supplier<JsonObject> playersObjectSupplier, Consumer<String> configSetter) {
            this.name = name;
            this.playersObjectSupplier = playersObjectSupplier;
            this.configSetter = configSetter;
        }
    }
}
