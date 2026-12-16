package ddraig.net.entropica.worldgen.structure.biome39;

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
 * Biome #39 ({@code 4.39 Static Steppe}) Landmark D:
 * {@code Fulgurite Kurgan Ring} ({@code entropica:fulgurite_kurgan_ring}).
 * 8 pure-cube Shattered/Charged Fulgurite &amp; Basalt standing stones ringing a 3x3
 * {@code Lightning Glass} skylight mound over an underground Faraday barrow vault.
 */
public class FulguriteKurganRingStructure extends Structure {

    public static final String ID = "fulgurite_kurgan_ring";

    public static final MapCodec<FulguriteKurganRingStructure> CODEC =
            simpleCodec(FulguriteKurganRingStructure::new);

    private static final StructureType<FulguriteKurganRingStructure> FALLBACK_TYPE = () -> CODEC;

    public FulguriteKurganRingStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 8, 8, seaLevel + 1, 220, seaLevel, 2, 4, 20);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 8 >= context.heightAccessor().getMaxY()
                || baseY - 8 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new FulguriteKurganRingPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
