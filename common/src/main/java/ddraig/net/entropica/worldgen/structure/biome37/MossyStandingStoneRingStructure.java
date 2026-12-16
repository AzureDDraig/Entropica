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
 * Biome #37 ({@code 4.37 Mossy Meadow}) Approved Landmark Structure D:
 * {@code Mossy Standing Stone Ring}
 * ({@code entropica:mossy_standing_stone_ring}).
 *
 * <p>Eight tall weathered standing monoliths ({@code Overgrown Stone}, {@code Calcite}, {@code Tuff},
 * and {@code Mossy Cobblestone} capped in {@code Vitae Moss} — strictly {@code 0} outdoor lanterns!)
 * encircling a ground-flush {@code 5x5} {@code vitae_glass} skylight roof ({@code dy = 0}) over a dry
 * underground herbalist root-cellar ({@code dx = -6..+6, dy = -6..-1, dz = -6..+6}) accessed via a
 * covered South stair vestibule hood, complete with connected {@code materia_echo_fence} trim, indoor
 * cellar lanterns, and {@code 2} {@code Materia-Echo Chest}s.</p>
 */
public class MossyStandingStoneRingStructure extends Structure {

    public static final String ID = "mossy_standing_stone_ring";

    public static final MapCodec<MossyStandingStoneRingStructure> CODEC =
            simpleCodec(MossyStandingStoneRingStructure::new);

    private static final StructureType<MossyStandingStoneRingStructure> FALLBACK_TYPE = () -> CODEC;

    public MossyStandingStoneRingStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 9, 9, seaLevel + 1, 230, seaLevel, 2, 4, 20);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 10 >= context.heightAccessor().getMaxY()
                || baseY - 9 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new MossyStandingStoneRingPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
