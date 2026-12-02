package ddraig.net.entropica.worldgen.structure.biome32;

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
 * Biome #32 ({@code 3.32 Dust-Scoured Alpine}) Approved Structure D (4 of 4):
 * {@code Sunken Loess-Bunker & Aegis Ring}
 * ({@code entropica:sunken_loess_bunker}, {@code 26 x 26} orthogonal footprint).
 *
 * <p>Anchors on loess-drifted alpine plateaus, carved valley floors, and mountain saddles in
 * {@code entropica:dust_scoured_alpine}. Features an unlit surface octagon of {@code 8} orthogonal
 * {@code Aegis-Plated Stone} &amp; {@code Smooth Quartz} standing wind-pillars ({@code 0} outdoor
 * lanterns!), a central flush {@code 5x5} {@code Aegis Glass} skylight, and a half-slab
 * {@code Tuff Brick} / {@code Polished Andesite} stairwell descending into a {@code 3}-room
 * subterranean {@code Bristlecone Pine} &amp; {@code Tuff Brick} loess bunker lit strictly indoors
 * by {@code Aegis Scree} &amp; {@code Wind-Baffle} lanterns.</p>
 */
public class SunkenLoessBunkerStructure extends Structure {

    public static final MapCodec<SunkenLoessBunkerStructure> CODEC =
            simpleCodec(SunkenLoessBunkerStructure::new);

    public SunkenLoessBunkerStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 10, 10, seaLevel + 6, 262, seaLevel + 1, 3, 4, 30);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 6, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 11 >= context.heightAccessor().getMaxY()
                || baseY - 10 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new SunkenLoessBunkerPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sunken_loess_bunker"));
    }
}
