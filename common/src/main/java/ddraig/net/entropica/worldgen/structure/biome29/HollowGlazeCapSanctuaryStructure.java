package ddraig.net.entropica.worldgen.structure.biome29;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import ddraig.net.entropica.worldgen.structure.StructureSiteFinder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * Biome #29 ({@code 3.29 Spore-Wood Alpine}) Structure B (2 of 4):
 * {@code Hollow Giant Glaze-Cap Sanctuary} ({@code entropica:hollow_glaze_cap_sanctuary}, {@code 28 x 28} footprint).
 *
 * <p>Strictly {@code 0} keys, {@code 0} portcullises, {@code 0} censers, {@code 0} cores, and {@code 0} anchors.
 * Exterior climb uses straight orthogonal shelf runs, square 90-degree corner landings, and half-block
 * {@code golden_spore_polypore_slab} steps ({@code BOTTOM -> TOP}) with connected fences.</p>
 */
public class HollowGlazeCapSanctuaryStructure extends Structure {

    public static final MapCodec<HollowGlazeCapSanctuaryStructure> CODEC =
            simpleCodec(HollowGlazeCapSanctuaryStructure::new);

    public HollowGlazeCapSanctuaryStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 10, 10, seaLevel + 2, 232, seaLevel + 1, 3, 4, 30);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 2, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 24 >= context.heightAccessor().getMaxY()
                || baseY - 8 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new HollowGlazeCapSanctuaryPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.HOLLOW_GLAZE_CAP_SANCTUARY.isPresent()) {
            return ModStructures.HOLLOW_GLAZE_CAP_SANCTUARY.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "hollow_glaze_cap_sanctuary"));
    }
}
