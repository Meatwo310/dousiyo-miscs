package io.github.meatwo310.dousiyomiscs.mixin.lightmanscurrency;

import io.github.lightman314.lightmanscurrency.common.capability.wallet.IWalletHandler;
import io.github.lightman314.lightmanscurrency.common.enchantments.CoinMagnetEnchantment;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CoinMagnetEnchantment.class, remap = false)
public class CoinMagnetEnchantmentMixin {
    @Inject(method = "runEntityTick", at = @At("HEAD"), cancellable = true)
    private static void runEntityTickMixin(IWalletHandler walletHandler, LivingEntity entity, CallbackInfo ci) {
        ci.cancel();
    }
}
