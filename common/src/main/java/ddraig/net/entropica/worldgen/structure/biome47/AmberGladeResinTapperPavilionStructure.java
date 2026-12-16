package ddraig.net.entropica.worldgen.structure.biome47;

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
 * Biome #47 ({@code 4.47 Amber Glade}) Approved Structure B:
 * {@code Glade Resin-Tapper's & Apiary Pavilion} ({@code entropica:amber_glade_resin_tapper_pavilion}).
 */
public class AmberGladeResinTapperPavilionStructure extends Structure {

    public static final String ID = "amber_glade_resin_tapper_pavilion";

    public static final MapCodec<AmberGladeResinTapperPavilionStructure> CODEC =
            simpleCodec(AmberGladeResinTapperPavilionStructure::new);

    private static final StructureType<AmberGladeResinTapperPavilionStructure> FALLBACK_TYPE = () -> CODEC;

    public AmberGladeResinTapperPavilionStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 7, 7, seaLevel + 1, 210, seaLevel, 2, 4, 14);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 13 >= context.heightAccessor().getMaxY() || baseY - 6 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }
        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new AmberGladeResinTapperPavilionPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
