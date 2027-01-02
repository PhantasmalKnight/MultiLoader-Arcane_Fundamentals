package com.phantasmalknight.arcane_fundamentals.mixin;

import com.phantasmalknight.arcane_fundamentals.Constants;
import com.phantasmalknight.arcane_fundamentals.mechanics.TrialSpawnerAccessor;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerConfig;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerStateData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(TrialSpawner.class)
public abstract class TrialSpawnerMixin implements TrialSpawnerAccessor {


    @Shadow @Final private TrialSpawnerStateData data;
    @Shadow private TrialSpawner.FullConfig config;

    @Shadow
    public abstract void setState(Level level, TrialSpawnerState state);

    @Unique
    private static final ResourceKey<TrialSpawnerConfig> AQUA_WAVE_1 =
            ResourceKey.create(Registries.TRIAL_SPAWNER_CONFIG, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "aqua_spawner_wave1"));
    @Unique
    private static final ResourceKey<TrialSpawnerConfig> AQUA_WAVE_2 =
            ResourceKey.create(Registries.TRIAL_SPAWNER_CONFIG, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "aqua_spawner_wave2"));

    @Unique
    public void arcaneFundamentals$setFullConfig(TrialSpawner.FullConfig fullConfig) {
        this.config = fullConfig;
    }

    @Inject(method = "setState", at = @At("HEAD"), cancellable = true)
    private void arcaneFundamentals$escalateAquaWave1ToWave2(Level level, TrialSpawnerState state, CallbackInfo ci) {
        if (state == TrialSpawnerState.COOLDOWN
                && level instanceof ServerLevel serverLevel
                && this.config.normal().is(AQUA_WAVE_1)) {
            Optional<Holder.Reference<TrialSpawnerConfig>> wave2 = serverLevel.registryAccess()
                    .lookupOrThrow(Registries.TRIAL_SPAWNER_CONFIG)
                    .get(AQUA_WAVE_2);
            if (wave2.isPresent()) {
                Holder<TrialSpawnerConfig> holder = wave2.get();
                this.config = new TrialSpawner.FullConfig(holder, holder, 36000, 14);
                this.data.reset();
                this.setState(serverLevel, TrialSpawnerState.ACTIVE);
                ci.cancel();
            }
        }
    }
}
