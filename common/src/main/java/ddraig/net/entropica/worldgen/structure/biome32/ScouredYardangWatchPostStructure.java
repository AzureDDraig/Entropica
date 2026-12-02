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
 * Biome #32 ({@code 3.32 Dust-Scoured Alpine}) Approved Structure C (3 of 4):
 * {@code Scoured Yardang Watch-Post}
 * ({@code entropica:scoured_yardang_watch_post}, {@code 22 x 22} footprint, {@code 24} blocks tall).
 *
 * <p>Anchors on exposed alpine ridges, wind-scoured plateaus, and mountain passes in
 * {@code entropica:dust_scoured_alpine}. Combines a tall natural full-cube {@code Andesite}
 * &amp; {@code Calcite} yardang stone fin with a square {@code 90°} orthogonal {@code Tuff Brick},
 * {@code Aegis-Plated Stone}, and {@code Bristlecone Pine} lookout tower, half-slab
 * {@code Polished Andesite} approach steps, enclosed {@code Aegis Glass} &amp; {@code Dust Glass}
 * observation windows, strictly indoor {@code Wind-Baffle} &amp; {@code Aegis Scree} lanterns,
 * and {@code 0} outdoor lanterns, keys, portcullises, anchors, or cores.</p>
 */
public class ScouredYardangWatchPostStructure extends Structure {

    public static final MapCodec<ScouredYardangWatchPostStructure> CODEC =
            simpleCodec(ScouredYardangWatchPostStructure::new);

    public ScouredYardangWatchPostStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 9, 9, seaLevel + 4, 256, seaLevel + 1, 3, 4, 30);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 4, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 26 >= context.heightAccessor().getMaxY()
                || baseY - 7 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new ScouredYardangWatchPostPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "scoured_yardang_watch_post"));
    }
}
