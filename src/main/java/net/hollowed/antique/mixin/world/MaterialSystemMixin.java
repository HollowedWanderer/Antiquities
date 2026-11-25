package net.hollowed.antique.mixin.world;

import com.llamalad7.mixinextras.sugar.Local;
import net.hollowed.antique.Antiquities;
import net.hollowed.antique.index.AntiqueBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.material.MaterialSystem;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

@Mixin(MaterialSystem.class)
public class MaterialSystemMixin {

    @Inject(method = "buildSurface", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/BlockColumn;setBlock(ILnet/minecraft/world/level/block/state/BlockState;)V"))
    private void buildSurface(
            RandomState randomState,
            BiomeManager biomeManager,
            WorldGenerationContext generationContext,
            ChunkAccess protoChunk,
            NoiseChunk noiseChunk,
            MaterialRule ruleSource,
            @Nullable Set<Holder<Biome>> possibleBiomes,
            CallbackInfo ci,
            @Local(name = "state")BlockState state,
            @Local(name = "blockX") int blockX,
            @Local(name = "blockZ") int blockZ,
            @Local(name = "y") int y
    ) {
//        if (state.getBlock().equals(AntiqueBlocks.MYRIAD_ORE) || state.getBlock().equals(AntiqueBlocks.DEEPSLATE_MYRIAD_ORE)) {
//            for (Direction direction : Direction.values()) {
//                BlockPos blockPos = new BlockPos(blockX, y, blockZ).offset(direction.getUnitVec3i());
//                LevelChunkSection section = protoChunk.getSection(protoChunk.getSectionIndex(blockPos.getY()));
//
//                int originX = SectionPos.sectionRelative(blockX);
//                int originY = SectionPos.sectionRelative(y);
//                int originZ = SectionPos.sectionRelative(blockZ);
//
//                int newX = SectionPos.sectionRelative(blockPos.getX());
//                int newY = SectionPos.sectionRelative(blockPos.getY());
//                int newZ = SectionPos.sectionRelative(blockPos.getZ());
//
//                BlockState cluster = state.getBlock().equals(AntiqueBlocks.MYRIAD_ORE) ? AntiqueBlocks.MYRIAD_CLUSTER.defaultBlockState() : AntiqueBlocks.DEEPSLATE_MYRIAD_CLUSTER.defaultBlockState();
//
//                cluster = cluster.setValue(AmethystClusterBlock.FACING, direction)
//                        .setValue(AmethystClusterBlock.WATERLOGGED, section.getFluidState(newX, newY, newZ).getType() == Fluids.WATER);
//
//                boolean notOnBorder = Math.abs(originX - newX) <= 1
//                        && Math.abs(originY - newY) <= 1
//                        && Math.abs(originZ - newZ) <= 1;
//
//                if (Antiquities.isAirOrWater(section.getBlockState(newX, newY, newZ)) && Math.random() < 0.3 && notOnBorder) {
//                    section.setBlockState(newX, newY, newZ, cluster, false);
//                }
//            }
//        }
    }
}
