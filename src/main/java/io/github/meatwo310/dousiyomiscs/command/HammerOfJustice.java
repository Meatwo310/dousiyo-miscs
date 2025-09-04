package io.github.meatwo310.dousiyomiscs.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.meatwo310.dousiyomiscs.DousiyoMiscs;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import top.theillusivec4.curios.api.CuriosApi;

public class HammerOfJustice {
    public static final String DEATH_MESSAGE = "death.attack.jpy.hammer_of_justice";
    public static final String DEATH_MESSAGE_PLAYER = "death.attack.jpy.hammer_of_justice.player";

    public static final ResourceKey<DamageType> HAMMER_OF_JUSTICE = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(DousiyoMiscs.MODID, "hammer_of_justice")
    );

    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("hammer")
                .requires(stack -> stack.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(ctx -> DMCommands.executeCommand(ctx, HammerOfJustice::hammer))
                )
        );
    }

    static int hammer(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
        ServerLevel level = player.serverLevel();

        DamageSource source = new DamageSource(level
                .registryAccess()
                .lookupOrThrow(Registries.DAMAGE_TYPE)
                .getOrThrow(HAMMER_OF_JUSTICE)
        );

        boolean hasProcessedCurio = CuriosApi.getCuriosInventory(player).map(inv -> inv
                .getStacksHandler("heartamulet")
                .map(slot -> {
                    var stacks = slot.getStacks();
                    var curio = stacks.extractItem(0, 1, false);
                    kill(player, source, level);
                    if (!curio.isEmpty()) {
                        stacks.insertItem(0, curio, false);
                    }
                    return true;
                }).orElse(false)
        ).orElse(false);

        if (!hasProcessedCurio) {
            kill(player, source, level);
        }

        return Command.SINGLE_SUCCESS;
    }

    private static void kill(ServerPlayer player, DamageSource source, ServerLevel level) {
        player.setHealth(0F);
        player.getCombatTracker().recordDamage(source, 0.0F);
        player.die(source);

        level.playSound(null, player, SoundEvents.ANVIL_LAND, player.getSoundSource(), 1.0F, 1.0F);
    }
}
