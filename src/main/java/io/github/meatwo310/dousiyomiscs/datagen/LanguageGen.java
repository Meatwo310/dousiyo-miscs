package io.github.meatwo310.dousiyomiscs.datagen;

import io.github.meatwo310.dousiyomiscs.DousiyoMiscs;
import io.github.meatwo310.dousiyomiscs.command.HammerOfJustice;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.LanguageProvider;

public class LanguageGen {
    public static void register(boolean run, DataGenerator generator) {
        generator.addProvider(run, (DataProvider.Factory<EnUs>) EnUs::new);
        generator.addProvider(run, (DataProvider.Factory<JaJp>) JaJp::new);
    }

    private static class EnUs extends LanguageProvider {
        public EnUs(PackOutput output) {
            super(output, DousiyoMiscs.MODID, "en_us");
        }

        @Override
        protected void addTranslations() {
            add(HammerOfJustice.DEATH_MESSAGE, "%1$s was struck down by the §aHammer of Justice§r");
            add(HammerOfJustice.DEATH_MESSAGE_PLAYER, "%1$s was struck down by %2$s's §aHammer of Justice§r");
        }
    }

    private static class JaJp extends LanguageProvider {
        public JaJp(PackOutput output) {
            super(output, DousiyoMiscs.MODID, "ja_jp");
        }

        @Override
        protected void addTranslations() {
            add(HammerOfJustice.DEATH_MESSAGE, "%1$sに§a正義の鉄槌§rが下された");
            add(HammerOfJustice.DEATH_MESSAGE_PLAYER, "%1$sに%2$sの§a正義の鉄槌§rが下された");
        }
    }
}
