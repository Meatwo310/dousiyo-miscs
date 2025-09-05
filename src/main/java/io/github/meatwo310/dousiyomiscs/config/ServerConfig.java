package io.github.meatwo310.dousiyomiscs.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.ForgeConfigSpec;
import org.slf4j.Logger;

import java.util.List;

public class ServerConfig {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.ConfigValue<String> SUFFIX_PLAYERS = BUILDER
            .comment("JSON-formatted list of players and their suffixes. Format: {\"playerName\": \"suffix\"}")
            .define("suffixPlayers", "{}", ServerConfig::validate);
    public static final ForgeConfigSpec.ConfigValue<String> PREFIX_PLAYERS = BUILDER
            .comment("JSON-formatted list of players and their prefixes. Format: {\"playerName\": \"prefix\"}")
            .define("prefixPlayers", "{}", ServerConfig::validate);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private static boolean validate(Object obj) {
        if (!(obj instanceof String str)) {
            return false;
        }

        try {
            JsonObject jsonObject = JsonParser.parseString(str).getAsJsonObject();
            // Check if all values are strings
            return jsonObject.entrySet().stream().allMatch(element ->
                    element.getValue().isJsonPrimitive() && element.getValue().getAsJsonPrimitive().isString()
            );
        } catch (JsonSyntaxException e) {
            return false;
        }
    }

    private static JsonObject getPlayersConfig(ForgeConfigSpec.ConfigValue<String> configValue) {
        String jsonString = configValue.get();

        if (jsonString != null && !jsonString.isEmpty()) {
            try {
                return JsonParser.parseString(jsonString).getAsJsonObject();
            } catch (JsonSyntaxException e) {
                List<String> path = configValue.getPath();
                LOGGER.error("Invalid JSON format for {} config: {}", path.get(path.size() - 1), jsonString, e);
            }
        }
        return new JsonObject();
    }

    public static JsonObject getSuffixPlayers() {
        return getPlayersConfig(SUFFIX_PLAYERS);
    }

    public static JsonObject getPrefixPlayers() {
        return getPlayersConfig(PREFIX_PLAYERS);
    }
}
