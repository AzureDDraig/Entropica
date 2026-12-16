package ddraig.net.entropica.worldgen.structure.biome42;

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
 * Biome #42 ({@code 4.42 Void-Touched Grasslands}) Approved Structure C:
 * {@code Twin Phase-Arch Waystation} ({@code entropica:void_twin_phase_waystation}).
 *
 * <p>Paired {@code Void Stone} &amp; {@code Void Crystal} prairie arches linked by dual
 * {@code Horizon Phase-Waystones} along a mossy stone trail beside an {@code Eclipse Ebony}
 * shepherd waystation shelter and supply chest.</p>
 */
public class VoidTwinPhaseWaystationStructure extends Structure {

    public static final String ID = "void_twin_phase_waystation";

    public static final MapCodec<VoidTwinPhaseWaystationStructure> CODEC =
            simpleCodec(VoidTwinPhaseWaystationStructure::new);

    private static final StructureType<VoidTwinPhaseWaystationStructure> FALLBACK_TYPE = () -> CODEC;

    public VoidTwinPhaseWaystationStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 10, 10, seaLevel + 1, 205, seaLevel, 2, 5, 18);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 12 >= context.heightAccessor().getMaxY()
                || baseY - 5 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new VoidTwinPhaseWaystationPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
