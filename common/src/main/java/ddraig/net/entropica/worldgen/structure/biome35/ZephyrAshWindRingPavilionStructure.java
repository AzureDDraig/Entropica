package ddraig.net.entropica.worldgen.structure.biome35;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.worldgen.structure.StructureSiteFinder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * Biome #35 ({@code 3.35 Aura Alpine}) Approved Structure A (ONLY Structure A approved — B, C &amp; D skipped):
 * {@code Zephyr-Ash Wind-Ring Pavilion}
 * ({@code entropica:zephyr_ash_wind_ring_pavilion}, {@code 19 x 19} orthogonal footprint).
 *
 * <p>Uncommon mountaineer wind-shelter pavilion ({@code spacing: 32, separation: 14}) anchored on high
 * alpine cols and cirque shoulders in {@code entropica:aura_alpine}. Built from orthogonal {@code 90°}
 * {@code Zephyr-Ash} timber, {@code Calcite}, and {@code Aegis-Plated Stone}, with {@code Zephyr-Ash Slab}
 * &amp; {@code Calcite} steps, connected {@code Zephyr-Ash Fence} porch railings, a central {@code Aura Glass}
 * &amp; {@code Aegis Glass} skylight cupola, {@code 2} supply chests, and {@code 4} strictly indoor
 * {@code Wind-Baffle} &amp; {@code Aegis Scree} lanterns ({@code 0} outdoor lanterns!).</p>
 */
public class ZephyrAshWindRingPavilionStructure extends Structure {

    public static final MapCodec<ZephyrAshWindRingPavilionStructure> CODEC =
            simpleCodec(ZephyrAshWindRingPavilionStructure::new);

    public ZephyrAshWindRingPavilionStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 9, 9, seaLevel + 2, 250, seaLevel + 1, 3, 5, 32);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 2, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 13 >= context.heightAccessor().getMaxY()
                || baseY - 8 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new ZephyrAshWindRingPavilionPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_ash_wind_ring_pavilion"));
    }
}
