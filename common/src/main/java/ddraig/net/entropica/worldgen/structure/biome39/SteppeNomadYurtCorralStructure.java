package ddraig.net.entropica.worldgen.structure.biome39;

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
 * Biome #39 ({@code 4.39 Static Steppe}) Landmark B:
 * {@code Steppe Nomad Yurt & Corral} ({@code entropica:steppe_nomad_yurt_corral}).
 * Pure-cube Zephyr-Ash, White Wool, Steppe Turf-Stone &amp; Lightning-Glass yurt + sheep corral
 * over a full underground root-cellar &amp; static-grounding basement.
 */
public class SteppeNomadYurtCorralStructure extends Structure {

    public static final String ID = "steppe_nomad_yurt_corral";

    public static final MapCodec<SteppeNomadYurtCorralStructure> CODEC =
            simpleCodec(SteppeNomadYurtCorralStructure::new);

    private static final StructureType<SteppeNomadYurtCorralStructure> FALLBACK_TYPE = () -> CODEC;

    public SteppeNomadYurtCorralStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 9, 9, seaLevel + 1, 220, seaLevel, 2, 4, 20);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 10 >= context.heightAccessor().getMaxY()
                || baseY - 8 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new SteppeNomadYurtCorralPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
