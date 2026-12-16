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
 * Biome #37 ({@code 4.37 Mossy Meadow}) Approved Landmark Structure B:
 * {@code Mossy Meadow Shepherd Cote}
 * ({@code entropica:mossy_meadow_shepherd_cote}).
 *
 * <p>Cozy pastoral {@code Overgrown Stone}, {@code Calcite}, and {@code Materia-Echo} timber shepherd
 * cottage ({@code dx = -6..+4, dz = -5..+5}) crowned by a thick stepped living turf roof of
 * {@code Vitae Moss} &amp; {@code Meadow Butter-Bell} / {@code Auroral Buttercup}, with an attached
 * {@code 100%} connected rectangular {@code materia_echo_fence} sheep paddock ({@code dx = -6..+4, dz = 6..10}),
 * a roofed side wooden apiary overhang ({@code dx = 5..8, dz = -3..+2}) sheltering {@code 2} {@code Beehive}s,
 * strictly indoor cottage lanterns ({@code 0} outdoor lanterns!), and {@code 2} {@code Materia-Echo Chest}s.</p>
 */
public class MossyMeadowShepherdCoteStructure extends Structure {

    public static final String ID = "mossy_meadow_shepherd_cote";

    public static final MapCodec<MossyMeadowShepherdCoteStructure> CODEC =
            simpleCodec(MossyMeadowShepherdCoteStructure::new);

    private static final StructureType<MossyMeadowShepherdCoteStructure> FALLBACK_TYPE = () -> CODEC;

    public MossyMeadowShepherdCoteStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 8, 9, seaLevel + 1, 230, seaLevel, 2, 4, 20);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 12 >= context.heightAccessor().getMaxY()
                || baseY - 7 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new MossyMeadowShepherdCotePiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
