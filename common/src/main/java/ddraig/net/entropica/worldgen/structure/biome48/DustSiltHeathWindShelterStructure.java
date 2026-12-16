package ddraig.net.entropica.worldgen.structure.biome48;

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
 * Biome #48 ({@code 4.48 Dust-Silt Heath}) Approved Rare Landmark Structure D:
 * {@code Wayside Wind-Baffle Shelter & Milepost Cairn} ({@code entropica:dust_silt_heath_wind_shelter}).
 */
public class DustSiltHeathWindShelterStructure extends Structure {

    public static final String ID = "dust_silt_heath_wind_shelter";

    public static final MapCodec<DustSiltHeathWindShelterStructure> CODEC =
            simpleCodec(DustSiltHeathWindShelterStructure::new);

    private static final StructureType<DustSiltHeathWindShelterStructure> FALLBACK_TYPE = () -> CODEC;

    public DustSiltHeathWindShelterStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 5, 5, seaLevel + 1, 210, seaLevel, 2, 4, 14);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 10 >= context.heightAccessor().getMaxY() || baseY - 5 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }
        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new DustSiltHeathWindShelterPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
