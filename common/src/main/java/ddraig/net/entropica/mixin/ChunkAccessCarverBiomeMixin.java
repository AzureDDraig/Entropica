package ddraig.net.entropica.mixin;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Ensures custom Entropica surface &amp; alpine {@code WorldCarver}s (such as {@code entropica:alpine_glacial_valley},
 * {@code entropica:storm_wind_pass}, and {@code entropica:void_bedrock_fissure}) always fire on high mountain chunks.
 *
 * <p>Vanilla {@code NoiseBasedChunkGenerator.applyCarvers} samples {@code carverBiome} at {@code quartY = 0}
 * ({@code Y = 0}), which beneath {@code Y = 180-250} peaks has high underground {@code depth} and can fall back
 * to a vanilla underground biome if a surface mountain biome restricts {@code depth <= 0.32}. By checking the
 * chunk's already-generated {@code WORLD_SURFACE_WG} biome first when it belongs to {@code entropica}, every
 * Entropica mountain biome reliably executes its own configured carvers.</p>
 */
@Mixin(ChunkAccess.class)
public abstract class ChunkAccessCarverBiomeMixin {

    @Shadow
    @Nullable
    private BiomeGenerationSettings carverBiomeSettings;

    @Shadow
    public abstract int getHeight(Heightmap.Types type, int x, int z);

    @Shadow
    public abstract Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ);

    @Inject(method = "carverBiome", at = @At("HEAD"), cancellable = true)
    private void entropica$preferSurfaceEntropicaCarverBiome(
            Supplier<BiomeGenerationSettings> fallbackSupplier,
            CallbackInfoReturnable<BiomeGenerationSettings> cir
    ) {
        if (this.carverBiomeSettings != null) {
            cir.setReturnValue(this.carverBiomeSettings);
            return;
        }
        try {
            int surfY = this.getHeight(Heightmap.Types.WORLD_SURFACE_WG, 8, 8);
            Holder<Biome> surfHolder = this.getNoiseBiome(2, QuartPos.fromBlock(surfY - 1), 2);
            if (surfHolder != null && surfHolder.isBound()) {
                Optional<ResourceKey<Biome>> keyOpt = surfHolder.unwrapKey();
                if (keyOpt.isPresent() && Entropica.MODID.equals(keyOpt.get().location().getNamespace())) {
                    BiomeGenerationSettings settings = surfHolder.value().getGenerationSettings();
                    if (settings != null) {
                        this.carverBiomeSettings = settings;
                        cir.setReturnValue(settings);
                    }
                }
            }
        } catch (Throwable ignored) {
            // Fall through cleanly to vanilla supplier in headless or synthetic chunks
        }
    }
}
