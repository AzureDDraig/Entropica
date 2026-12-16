package ddraig.net.entropica.worldgen.structure.biome49;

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
 * Biome #49 ({@code 4.49 Crimson Orchard}) Approved Structure A:
 * {@code Crimson Cider & Sap-Press Lodge} ({@code entropica:crimson_orchard_sap_press_lodge}).
 */
public class CrimsonOrchardSapPressLodgeStructure extends Structure {

    public static final String ID = "crimson_orchard_sap_press_lodge";

    public static final MapCodec<CrimsonOrchardSapPressLodgeStructure> CODEC =
            simpleCodec(CrimsonOrchardSapPressLodgeStructure::new);

    private static final StructureType<CrimsonOrchardSapPressLodgeStructure> FALLBACK_TYPE = () -> CODEC;

    public CrimsonOrchardSapPressLodgeStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 6, 5, seaLevel + 1, 210, seaLevel, 2, 5, 14);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 12 >= context.heightAccessor().getMaxY() || baseY - 6 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }
        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new CrimsonOrchardSapPressLodgePiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
