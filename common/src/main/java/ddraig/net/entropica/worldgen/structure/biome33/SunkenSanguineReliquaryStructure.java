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
 * Biome #33 ({@code 3.33 Blood-Stone Ridges}) Approved Structure D (3 of 3 — Structure C skipped):
 * {@code Sunken Sanguine-Quartz Reliquary & Monolith Ring}
 * ({@code entropica:sunken_sanguine_reliquary}, {@code 26 x 26} orthogonal footprint).
 *
 * <p>Anchors on high hematite-quartz plateaus and broad ridge saddles in
 * {@code entropica:blood_stone_ridges}. Features an unlit surface ring of {@code 8} orthogonal
 * standing monolith pillars built of striped {@code Smooth Quartz}, {@code Calcite},
 * {@code Sanguine Stone}, and {@code Aegis-Plated Stone} ({@code 0} outdoor lanterns!) framing a
 * flush {@code Blood Glass} &amp; {@code Aegis Glass} skylight court and a covered half-slab
 * stairwell descending into a fully excavated {@code 3}-room underground reliquary vault
 * (central skylight sanctum + west sanguine archive + east aegis ward chamber).</p>
 */
public class SunkenSanguineReliquaryStructure extends Structure {

    public static final MapCodec<SunkenSanguineReliquaryStructure> CODEC =
            simpleCodec(SunkenSanguineReliquaryStructure::new);

    public SunkenSanguineReliquaryStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 10, 10, seaLevel + 8, 260, seaLevel + 1, 3, 4, 30);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 8, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 12 >= context.heightAccessor().getMaxY()
                || baseY - 12 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new SunkenSanguineReliquaryPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sunken_sanguine_reliquary"));
    }
}
