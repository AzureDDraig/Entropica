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
 * Biome #16 ({@code 2.16 Blood-Ice Shallows}) Core-Free Sanctuary:
 * {@code Crimson Tide Sanctum} ({@code 20 x 20 x 18}).
 *
 * <p>Contains strictly ZERO Shrine Cores and ZERO Anchors. Anchors at sea level
 * ({@code Y = 62} coastal bay margin / shallow water) with {@code Red Clay Sand} and
 * {@code Deepslate Tiles} pilings extending downward to seal into the seabed so the
 * sanctum never floats.</p>
 */
public class CrimsonTideSanctumStructure extends Structure {

    public static final MapCodec<CrimsonTideSanctumStructure> CODEC =
            simpleCodec(CrimsonTideSanctumStructure::new);

    public CrimsonTideSanctumStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;
        int waterTopY = seaLevel - 1; // Y = 62 sea-level water surface

        if (waterTopY + 15 >= context.heightAccessor().getMaxY()
                || waterTopY - 16 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        Optional<StructureSiteFinder.SiteSample> siteOpt = StructureSiteFinder.findBestCoastalOrMarineSite(
                context, 8, 8, waterTopY - 18, waterTopY + 14, waterTopY + 14, 14, 28, waterTopY);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        BlockPos anchorPos = new BlockPos(site.x(), waterTopY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new CrimsonTideSanctumPiece(site.x(), waterTopY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.CRIMSON_TIDE_SANCTUM.isPresent()) {
            return ModStructures.CRIMSON_TIDE_SANCTUM.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "crimson_tide_sanctum"));
    }
}
