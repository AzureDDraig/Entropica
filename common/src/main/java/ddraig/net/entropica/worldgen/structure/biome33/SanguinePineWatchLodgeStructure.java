package ddraig.net.entropica.worldgen.structure.biome33;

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
 * Biome #33 ({@code 3.33 Blood-Stone Ridges}) Approved Structure A (1 of 3 — Structure C skipped):
 * {@code Sanguine-Pine Ridge Watch-Lodge}
 * ({@code entropica:sanguine_pine_watch_lodge}, {@code 24 x 20} orthogonal footprint).
 *
 * <p>Anchors on hematite-banded mountain benches, quartz-striped ledges, and ridge saddles in
 * {@code entropica:blood_stone_ridges}. Features a raised plinth of {@code Smooth Quartz},
 * {@code Aegis-Plated Stone}, {@code Sanguine Stone}, and {@code Sanguine Clay Bricks} supporting
 * a steep-gabled {@code Sanguine Pine} alpine watch-lodge with glowing ruby {@code Blood Glass}
 * ridge skylights, {@code Aegis Glass Pane} / {@code Blood Glass Pane} windows, a wraparound
 * cliffside timber deck with multi-block connected {@code Sanguine Pine Fence} railings and
 * half-slab entry steps, strictly indoor {@code Crimson Tide} &amp; {@code Aegis Scree} lanterns,
 * and {@code 0} outdoor lanterns, cores, anchors, keys, spawners, or portcullises.</p>
 */
public class SanguinePineWatchLodgeStructure extends Structure {

    public static final MapCodec<SanguinePineWatchLodgeStructure> CODEC =
            simpleCodec(SanguinePineWatchLodgeStructure::new);

    public SanguinePineWatchLodgeStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 10, 8, seaLevel + 6, 264, seaLevel + 1, 3, 4, 30);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 6, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 15 >= context.heightAccessor().getMaxY()
                || baseY - 12 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new SanguinePineWatchLodgePiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_pine_watch_lodge"));
    }
}
