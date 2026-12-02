package ddraig.net.entropica.worldgen.structure.biome28;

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
 * Biome #28 ({@code 3.28 Storm-Swept Ridges}) Structure A (1 of 4):
 * {@code Storm-Crest Windbreak Bastion} ({@code entropica:storm_crest_windbreak_bastion}, {@code 24 x 24} footprint).
 *
 * <p>Strictly {@code 0} keys, {@code 0} portcullises, {@code 0} censers, {@code 0} cores, and {@code 0} anchors.
 * Anchors along wind-scoured mountain passes, glacial valley floors, and high ridge saddles in
 * {@code entropica:storm_swept_ridges}.</p>
 */
public class StormCrestWindbreakBastionStructure extends Structure {

    public static final MapCodec<StormCrestWindbreakBastionStructure> CODEC =
            simpleCodec(StormCrestWindbreakBastionStructure::new);

    public StormCrestWindbreakBastionStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 9, 9, 86, 268, seaLevel + 2, 3, 4, 34);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(86, Math.min(site.surfaceCenter() + 1, (site.minSurface() + site.maxSurface()) / 2 + 1));
        if (baseY + 16 >= context.heightAccessor().getMaxY()
                || baseY - 10 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new StormCrestWindbreakBastionPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.STORM_CREST_WINDBREAK_BASTION.isPresent()) {
            return ModStructures.STORM_CREST_WINDBREAK_BASTION.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "storm_crest_windbreak_bastion"));
    }
}
