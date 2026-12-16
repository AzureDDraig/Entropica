package ddraig.net.entropica.worldgen.structure.biome43;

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
 * Biome #43 ({@code 4.43 Radiant Fields}) Approved Structure C:
 * {@code Aureate Sun-Geode Fane} ({@code entropica:radiant_sun_geode_fane}).
 */
public class RadiantSunGeodeFaneStructure extends Structure {

    public static final String ID = "radiant_sun_geode_fane";

    public static final MapCodec<RadiantSunGeodeFaneStructure> CODEC =
            simpleCodec(RadiantSunGeodeFaneStructure::new);

    private static final StructureType<RadiantSunGeodeFaneStructure> FALLBACK_TYPE = () -> CODEC;

    public RadiantSunGeodeFaneStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 7, 7, seaLevel + 1, 200, seaLevel, 2, 4, 15);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 13 >= context.heightAccessor().getMaxY()
                || baseY - 4 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new RadiantSunGeodeFanePiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
