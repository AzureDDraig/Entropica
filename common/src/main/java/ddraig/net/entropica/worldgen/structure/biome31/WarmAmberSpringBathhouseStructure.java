package ddraig.net.entropica.worldgen.structure.biome31;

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
 * Biome #31 ({@code 3.31 Amber Pine-Vale}) Approved Structure B (1 of 2):
 * {@code Warm Amber-Spring Bathhouse & Covered Footbridge}
 * ({@code entropica:warm_amber_spring_bathhouse}, {@code 26 x 20} orthogonal footprint).
 *
 * <p>Anchors on sheltered U-valley floors in {@code entropica:amber_pine_vale}. Strictly straight
 * {@code 90°} orthogonal framing, half-slab steps, connected {@code Amber-Pine} fence railings,
 * {@code Oasis} &amp; {@code Taiga Glass} skylight roof, indoor {@code Amber Torch} &amp;
 * {@code Oasis Dew Basin} warmth, and {@code 0} outdoor lanterns, keys, portcullises, or cores.</p>
 */
public class WarmAmberSpringBathhouseStructure extends Structure {

    public static final MapCodec<WarmAmberSpringBathhouseStructure> CODEC =
            simpleCodec(WarmAmberSpringBathhouseStructure::new);

    public WarmAmberSpringBathhouseStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 11, 9, seaLevel + 2, 238, seaLevel + 1, 3, 4, 28);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 2, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 14 >= context.heightAccessor().getMaxY()
                || baseY - 6 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new WarmAmberSpringBathhousePiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "warm_amber_spring_bathhouse"));
    }
}
