package ddraig.net.entropica.worldgen.structure.biome40;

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
 * Biome #40 ({@code 4.40 Blighted Orchard}) Approved Structure C:
 * {@code Blighted Orchard Glasshouse} ({@code entropica:blighted_orchard_glasshouse}).
 *
 * <p>1-story botanical orchard conservatory built from {@code Tuff Bricks}, {@code Mossy Stone Bricks},
 * {@code Blight-Thorn} beams, and arched {@code Overgrowth Glass} &amp; {@code Blight Glass} vaults
 * sheltering dwarf {@code Blight-Thorn} sapling/leaf beds over {@code Blighted Bark Mulch} and
 * {@code Rotten Peat}, {@code 1} {@code Essence Receptacle}, {@code 2} {@code blight_thorn_chest}s,
 * and {@code 1} resident {@code Blighted Groundskeeper}.</p>
 */
public class BlightedOrchardGlasshouseStructure extends Structure {

    public static final String ID = "blighted_orchard_glasshouse";

    public static final MapCodec<BlightedOrchardGlasshouseStructure> CODEC =
            simpleCodec(BlightedOrchardGlasshouseStructure::new);

    private static final StructureType<BlightedOrchardGlasshouseStructure> FALLBACK_TYPE = () -> CODEC;

    public BlightedOrchardGlasshouseStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 7, 8, seaLevel + 1, 210, seaLevel, 2, 4, 20);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 12 >= context.heightAccessor().getMaxY()
                || baseY - 4 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new BlightedOrchardGlasshousePiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
