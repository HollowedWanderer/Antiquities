package net.hollowed.antique.mixin.world;

import com.mojang.serialization.MapCodec;
import net.hollowed.antique.Antiquities;
import net.hollowed.antique.worldgen.AntiqueOreVeinRule;
import net.minecraft.core.Registry;
import net.minecraft.world.level.levelgen.material.MaterialRules;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MaterialRules.class)
public class MaterialRulesMixin {

    @Inject(method = "bootstrapRules", at = @At("TAIL"))
    private static void bootstrapRules(Registry<MapCodec<? extends MaterialRule>> registry, CallbackInfoReturnable<MapCodec<? extends MaterialRule>> cir) {
        Registry.register(registry, Antiquities.id("ore_vein"), AntiqueOreVeinRule.CODEC);
    }
}
