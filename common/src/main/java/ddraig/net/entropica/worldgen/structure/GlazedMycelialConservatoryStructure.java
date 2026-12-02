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
 * Biome #12 ({@code 2.12 Spore-Glazed Pack}) Core-Free Landmark:
 * {@code Glazed Mycelial Conservatory} ({@code 20 x 20 x 18} coastal pack-ice biodome).
 *
 * <p>Contains strictly ZERO Shrine Cores or Anchors. Anchors cleanly onto sheltered coastal
 * bay margins, pack-ice shelves, or shallow sea-level bay mouths.</p>
 */
public class GlazedMycelialConservatoryStructure extends Structure {

    public static final MapCodec<GlazedMycelialConservatoryStructure> CODEC =
            simpleCodec(GlazedMycelialConservatoryStructure::new);

    public GlazedMycelialConservatoryStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int seaLevel = context.chunkGenerator().getSeaLevel();
        int waterTopY = Math.max(62, seaLevel - 1);

        Optional<StructureSiteFinder.SiteSample> siteOpt = StructureSiteFinder.findBestCoastalOrMarineSite(
                context, 8, 8, waterTopY - 12, 110, 112, 14, 24, 0);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int avgSurface = (site.minSurface() + site.maxSurface()) / 2;
        int baseY = Math.max(waterTopY, avgSurface - 1);

        if (baseY + 18 >= context.heightAccessor().getMaxY()
                || baseY - 8 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new GlazedMycelialConservatoryPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.GLAZED_MYCELIAL_CONSERVATORY.isPresent()) {
            return ModStructures.GLAZED_MYCELIAL_CONSERVATORY.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "glazed_mycelial_conservatory"));
    }
}
