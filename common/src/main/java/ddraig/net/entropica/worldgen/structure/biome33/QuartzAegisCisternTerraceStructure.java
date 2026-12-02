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
 * Biome #33 ({@code 3.33 Blood-Stone Ridges}) Approved Structure B (2 of 3 — Structure C skipped):
 * {@code Quartz-Striped Aegis Terrace & Cistern}
 * ({@code entropica:quartz_aegis_cistern_terrace}, {@code 26 x 24} orthogonal footprint).
 *
 * <p>Anchors on stepped hematite benches and carved alpine terraces in
 * {@code entropica:blood_stone_ridges}. Features a sunken courtyard built in alternating horizontal
 * courses of {@code Sanguine Clay Bricks}, {@code Smooth Quartz}, and {@code Aegis-Plated Stone},
 * framed by a {@code Sanguine Pine} perimeter walkway with half-slab steps and connected fence
 * balustrades, two symmetric open red-water runnel channels topped with {@code Sanguine Lily} pads,
 * a central enclosed {@code Blood Glass} &amp; {@code Aegis Glass} skylight pavilion housing a
 * {@code 3x3} basin of {@code BLOOD}-typed {@code Diluted Essence Fluid}, a covered north alchemical
 * study alcove, and {@code 0} outdoor lanterns, cores, anchors, keys, spawners, or portcullises.</p>
 */
public class QuartzAegisCisternTerraceStructure extends Structure {

    public static final MapCodec<QuartzAegisCisternTerraceStructure> CODEC =
            simpleCodec(QuartzAegisCisternTerraceStructure::new);

    public QuartzAegisCisternTerraceStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 11, 10, seaLevel + 6, 262, seaLevel + 1, 3, 4, 30);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 6, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 14 >= context.heightAccessor().getMaxY()
                || baseY - 12 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new QuartzAegisCisternTerracePiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "quartz_aegis_cistern_terrace"));
    }
}
