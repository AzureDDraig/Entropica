package ddraig.net.entropica.worldgen.structure.biome34;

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
 * Biome #34 ({@code 3.34 Astral Valleys}) Approved Structure C (2 of 2 — B & D skipped):
 * {@code Celestial Transit Watch-Tower}
 * ({@code entropica:celestial_transit_watch_tower}, {@code 16 x 16} orthogonal footprint).
 *
 * <p>Tall {@code Astral Marble} &amp; {@code Astral Star-Pine} valley survey tower with connected
 * wooden balcony railings, an interior ladder climb, and a sealed {@code Astral Glass} observatory
 * dome lit strictly from inside ({@code 0} outdoor lanterns!).</p>
 */
public class CelestialTransitWatchTowerStructure extends Structure {

    public static final MapCodec<CelestialTransitWatchTowerStructure> CODEC =
            simpleCodec(CelestialTransitWatchTowerStructure::new);

    public CelestialTransitWatchTowerStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 7, 7, seaLevel + 2, 246, seaLevel + 1, 3, 4, 28);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 2, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 18 >= context.heightAccessor().getMaxY()
                || baseY - 8 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new CelestialTransitWatchTowerPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "celestial_transit_watch_tower"));
    }
}
