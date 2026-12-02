package ddraig.net.entropica.worldgen.structure;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * Biome #15 ({@code 2.15 Dust-Crusted Bergs}) Core-Free Sanctuary:
 * {@code Silt-Bound Berg Watch-Pylon} ({@code 20 x 20 x 22}).
 *
 * <p>Contains strictly ZERO Shrine Cores or Life-Force Anchors. Anchors at
 * {@code Math.max(seaLevel, surfaceY)} so it sits cleanly on open polar ocean water
 * OR wind-scoured coastal shelves without ever floating.</p>
 */
public class SiltBoundBergWatchPylonStructure extends Structure {

    public static final MapCodec<SiltBoundBergWatchPylonStructure> CODEC =
            simpleCodec(SiltBoundBergWatchPylonStructure::new);

    public SiltBoundBergWatchPylonStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int seaLevel = Math.max(63, context.chunkGenerator().getSeaLevel());
        Optional<StructureSiteFinder.SiteSample> siteOpt = StructureSiteFinder.findBestCoastalOrMarineSite(
                context, 8, 8, 28, seaLevel + 20, seaLevel + 22, 16, 48, 0);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int anchorY = Math.max(seaLevel, site.surfaceCenter());
        int plateauY = Math.max(seaLevel + 2, anchorY);

        if (plateauY + 14 >= context.heightAccessor().getMaxY()
                || plateauY - 12 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), anchorY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new SiltBoundBergWatchPylonPiece(site.x(), plateauY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.SILT_BOUND_BERG_WATCH_PYLON.isPresent()) {
            return ModStructures.SILT_BOUND_BERG_WATCH_PYLON.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silt_bound_berg_watch_pylon"));
    }
}
