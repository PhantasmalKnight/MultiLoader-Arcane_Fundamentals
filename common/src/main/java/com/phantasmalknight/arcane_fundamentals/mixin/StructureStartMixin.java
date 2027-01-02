package com.phantasmalknight.arcane_fundamentals.mixin;

import com.phantasmalknight.arcane_fundamentals.Constants;
import com.phantasmalknight.arcane_fundamentals.mechanics.TrialSpawnerAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerConfig;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.entity.vault.VaultConfig;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Optional;

@Mixin(StructureStart.class)
public abstract class StructureStartMixin {

    @Shadow @Final private Structure structure;
    @Shadow @Final private PiecesContainer pieceContainer;
    @Shadow @Final private ChunkPos chunkPos;

    @Unique
    private static final ResourceKey<LootTable> SCULK_CORE_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "cores/sculk_core"));

    @Inject(method = "placeInChunk", at = @At("TAIL"))
    private void arcaneFundamentals$placeCoreChallenge(
            WorldGenLevel level,
            StructureManager structureManager,
            ChunkGenerator generator,
            RandomSource random,
            BoundingBox chunkBB,
            ChunkPos currentChunk,
            CallbackInfo ci
    ) {
        if (!currentChunk.equals(this.chunkPos)) {
            return;
        }
        List<StructurePiece> pieces = this.pieceContainer.pieces();
        if (pieces.isEmpty()) {
            return;
        }

        Optional<ResourceKey<Structure>> structureKey = level.registryAccess()
                .lookupOrThrow(Registries.STRUCTURE)
                .getResourceKey(this.structure);
        if (structureKey.isEmpty()) {
            return;
        }

        ResourceKey<Structure> key = structureKey.get();
        BlockPos targetPos = arcaneFundamentals$findInteriorPlacementPos(level, pieces.getFirst().getBoundingBox(), chunkBB);
        if (targetPos == null) {
            return;
        }

        if (key.equals(BuiltinStructures.OCEAN_MONUMENT)) {
            arcaneFundamentals$placeTrialSpawner(level, targetPos, "aqua_spawner_wave1");
        } else if (key.equals(BuiltinStructures.FORTRESS)) {
            arcaneFundamentals$placeTrialSpawner(level, targetPos, "nether_spawner");
        } else if (key.equals(BuiltinStructures.WOODLAND_MANSION)) {
            arcaneFundamentals$placeTrialSpawner(level, targetPos, "corruption_spawner");
        } else if (key.equals(BuiltinStructures.END_CITY)) {
            arcaneFundamentals$placeTrialSpawner(level, targetPos, "end_spawner");
        } else if (key.equals(BuiltinStructures.ANCIENT_CITY)) {
            arcaneFundamentals$placeSculkVault(level, targetPos);
        }
    }

    @Unique
    private static BlockPos arcaneFundamentals$findInteriorPlacementPos(WorldGenLevel level, BoundingBox pieceBB, BoundingBox chunkBB) {
        int x = Math.clamp(pieceBB.getCenter().getX(), chunkBB.minX(), chunkBB.maxX());
        int z = Math.clamp(pieceBB.getCenter().getZ(), chunkBB.minZ(), chunkBB.maxZ());
        int minY = Math.max(pieceBB.minY() + 1, level.getMinY() + 1);
        int maxY = Math.max(minY, Math.min(pieceBB.maxY() - 1, level.getMaxY() - 2));


        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(x, maxY, z);
        for (int y = maxY; y >= minY; y--) {
            cursor.setY(y);
            BlockState at = level.getBlockState(cursor);
            BlockState below = level.getBlockState(cursor.below());
            boolean openSpace = at.isAir() || at.is(Blocks.WATER);
            if (openSpace && below.isSolid()) {
                return cursor.immutable();
            }
        }
        return new BlockPos(x, Math.clamp(pieceBB.getCenter().getY(), minY, maxY), z);
    }

    @Unique
    private static void arcaneFundamentals$placeTrialSpawner(WorldGenLevel level, BlockPos pos, String configName) {
        ResourceKey<TrialSpawnerConfig> configKey = ResourceKey.create(
                Registries.TRIAL_SPAWNER_CONFIG,
                Identifier.fromNamespaceAndPath(Constants.MOD_ID, configName)
        );
        Optional<Holder.Reference<TrialSpawnerConfig>> holder = level.registryAccess()
                .lookupOrThrow(Registries.TRIAL_SPAWNER_CONFIG)
                .get(configKey);
        if (holder.isEmpty()) {
            return;
        }

        level.setBlock(pos, Blocks.TRIAL_SPAWNER.defaultBlockState(), 2);
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof TrialSpawnerBlockEntity spawnerBe) {
            TrialSpawner spawner = spawnerBe.getTrialSpawner();
            ((TrialSpawnerAccessor) (Object) spawner).arcaneFundamentals$setFullConfig(
                    new TrialSpawner.FullConfig(holder.get(), holder.get(), 36000, 14)
            );
            spawnerBe.setChanged();
        }

    }

    @Unique
    private static void arcaneFundamentals$placeSculkVault(WorldGenLevel level, BlockPos pos) {
        level.setBlock(pos, Blocks.VAULT.defaultBlockState(), 2);
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof VaultBlockEntity vaultBe && vaultBe instanceof VaultBlockEntityAccessor accessor) {
            accessor.arcaneFundamentals$setConfig(new VaultConfig(
                    SCULK_CORE_LOOT,
                    4.0,
                    4.5,
                    new ItemStack(Items.OMINOUS_TRIAL_KEY),
                    Optional.empty()
            ));
            vaultBe.setChanged();
        }
    }
}
