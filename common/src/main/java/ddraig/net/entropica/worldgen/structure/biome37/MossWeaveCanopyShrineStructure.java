package ddraig.net.entropica.worldgen.structure.biome37;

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
 * Biome #37 ({@code 4.37 Mossy Meadow}) Approved Landmark Structure A:
 * {@code Moss-Weave Canopy Shrine}
 * ({@code entropica:moss_weave_canopy_shrine}, {@code 17 x 17} orthogonal footprint).
 *
 * <p>Overgrown square-arched {@code Mossy Stone Bricks}, {@code Overgrown Stone}, and {@code Materia-Echo}
 * timber colonnade draped on top in {@code Vitae Moss} and {@code Materia-Echo Leaves} ({@code 0} outdoor
 * lanterns!), sheltering a stepped sanctuary platform with a glowing {@code 3x3} {@code Vitae}
 * {@code DilutedEssenceFluidBlock} basin and a side {@code Cracked Stone Bricks} trapdoor hatch + ladder
 * descending into an enclosed underground root-crypt housing {@code 2} {@code Materia-Echo Chest}s.</p>
 */
public class MossWeaveCanopyShrineStructure extends Structure {

    public static final String ID = "moss_weave_canopy_shrine";

    public static final MapCodec<MossWeaveCanopyShrineStructure> CODEC =
            simpleCodec(MossWeaveCanopyShrineStructure::new);

    private static final StructureType<MossWeaveCanopyShrineStructure> FALLBACK_TYPE = () -> CODEC;

    public MossWeaveCanopyShrineStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 8, 8, seaLevel + 1, 230, seaLevel, 2, 4, 20);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 12 >= context.heightAccessor().getMaxY()
                || baseY - 9 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new MossWeaveCanopyShrinePiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
