package ddraig.net.entropica.worldgen.structure.biome30;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import ddraig.net.entropica.worldgen.structure.StructureSiteFinder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * Biome #30 ({@code 3.30 Mirage Peaks}) Approved Structure C (1 of 2):
 * {@code Summit Heliostat Lookout} ({@code entropica:summit_heliostat_lookout}, {@code 22 x 22} footprint).
 *
 * <p>Strictly {@code 0} Aegis blocks, {@code 0} outdoor lanterns, {@code 0} keys/portcullises/cores,
 * straight {@code 90°} timber-and-stone framing, half-slab steps, connected {@code Silver-Pine}
 * fence railings, and an overhead {@code entropica:mirage_glass} skylight gallery.</p>
 */
public class SummitHeliostatLookoutStructure extends Structure {

    public static final MapCodec<SummitHeliostatLookoutStructure> CODEC =
            simpleCodec(SummitHeliostatLookoutStructure::new);

    public SummitHeliostatLookoutStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 9, 9, seaLevel + 18, 256, seaLevel + 2, 4, 5, 28);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 10, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 24 >= context.heightAccessor().getMaxY()
                || baseY - 8 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new SummitHeliostatLookoutPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.SUMMIT_HELIOSTAT_LOOKOUT.isPresent()) {
            return ModStructures.SUMMIT_HELIOSTAT_LOOKOUT.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "summit_heliostat_lookout"));
    }
}
