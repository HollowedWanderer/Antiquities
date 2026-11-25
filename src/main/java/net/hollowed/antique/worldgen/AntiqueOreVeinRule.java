package net.hollowed.antique.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.SharedConstants;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.material.MaterialRuleContext;
import net.minecraft.world.level.levelgen.material.MaterialRules;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.minecraft.world.level.levelgen.material.rule.RuleEvaluator;
import org.jspecify.annotations.NonNull;

public record AntiqueOreVeinRule(
	BlockState oreBlock,
	BlockState deepOreBlock,
	BlockState rawOreBlock,
	BlockState fillerBlock,
	BlockState deepFillerBlock,
	float rawOreChance,
	DensityFunction density,
	DensityFunction richness,
	DensityFunction fillerGap
) implements MaterialRule {
	public static final MapCodec<AntiqueOreVeinRule> CODEC = RecordCodecBuilder.mapCodec(
		i -> i.group(
				BlockState.CODEC.fieldOf("ore_block").forGetter(AntiqueOreVeinRule::oreBlock),
						BlockState.CODEC.fieldOf("deep_ore_block").forGetter(AntiqueOreVeinRule::deepOreBlock),
						BlockState.CODEC.fieldOf("raw_ore_block").forGetter(AntiqueOreVeinRule::rawOreBlock),
						BlockState.CODEC.fieldOf("filler_block").forGetter(AntiqueOreVeinRule::fillerBlock),
						BlockState.CODEC.fieldOf("deep_filler_block").forGetter(AntiqueOreVeinRule::deepFillerBlock),
						Codec.floatRange(0.0F, 1.0F).fieldOf("raw_ore_chance").forGetter(AntiqueOreVeinRule::rawOreChance),
						DensityFunction.CODEC.fieldOf("density").forGetter(AntiqueOreVeinRule::density),
						DensityFunction.CODEC.fieldOf("richness").forGetter(AntiqueOreVeinRule::richness),
						DensityFunction.CODEC.fieldOf("filler_gap").forGetter(AntiqueOreVeinRule::fillerGap)
				)
				.apply(i, AntiqueOreVeinRule::new)
	);

	@Override
	public @NonNull RuleEvaluator compile(final @NonNull MaterialRuleContext context) {
		if (SharedConstants.DEBUG_DISABLE_ORE_VEINS) {
			return (_, _, _) -> null;
		}

		BlockState defaultState = SharedConstants.DEBUG_ORE_VEINS ? Blocks.AIR.defaultBlockState() : null;
		MaterialRules.DensityGetter densitySampler = context.getDensitiesInChunk(this.density, true);
		MaterialRules.DensityGetter richnessSampler = context.getDensitiesInChunk(this.richness, true);
		MaterialRules.DensityGetter fillerGapSampler = context.getDensitiesInChunk(this.fillerGap, false);
		PositionalRandomFactory randomFactory = context.getOrCreateRandomFactory(Identifier.withDefaultNamespace("ore"));
		BlockState fillerBlock = SharedConstants.DEBUG_ORE_VEINS ? Blocks.OAK_BUTTON.defaultBlockState() : this.fillerBlock;
		return (blockX, blockY, blockZ) -> {
			float density = densitySampler.get();
			if (density <= 0.0F) {
				return defaultState;
			} else {
				RandomSource random = randomFactory.at(blockX, blockY, blockZ);
				if (random.nextFloat() > density) {
					return defaultState;
				} else {
					float richness = richnessSampler.get();
					if (random.nextFloat() < richness && fillerGapSampler.get() < 0.0F) {
						return random.nextFloat() < this.rawOreChance ? this.rawOreBlock : blockY > 0 ? this.oreBlock : this.deepOreBlock;
					} else {
						return blockY > 0 ? fillerBlock : deepFillerBlock;
					}
				}
			}
		};
	}

	@Override
	public @NonNull MapCodec<AntiqueOreVeinRule> codec() {
		return CODEC;
	}
}
