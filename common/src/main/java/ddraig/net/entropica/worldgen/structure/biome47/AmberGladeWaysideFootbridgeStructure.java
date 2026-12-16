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
 * Biome #47 ({@code 4.47 Amber Glade}) Approved Structure D (NO Dew-Well):
 * {@code Wayside Amber-Spring Footbridge} ({@code entropica:amber_glade_wayside_footbridge}).
 */
public class AmberGladeWaysideFootbridgeStructure extends Structure {

    public static final String ID = "amber_glade_wayside_footbridge";

    public static final MapCodec<AmberGladeWaysideFootbridgeStructure> CODEC =
            simpleCodec(AmberGladeWaysideFootbridgeStructure::new);

    private static final StructureType<AmberGladeWaysideFootbridgeStructure> FALLBACK_TYPE = () -> CODEC;

    public AmberGladeWaysideFootbridgeStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 6, 5, seaLevel + 1, 210, seaLevel, 2, 4, 14);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 11 >= context.heightAccessor().getMaxY() || baseY - 5 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }
        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new AmberGladeWaysideFootbridgePiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
