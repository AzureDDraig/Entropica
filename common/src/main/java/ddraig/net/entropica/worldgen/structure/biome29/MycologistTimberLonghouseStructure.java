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
 * Biome #29 ({@code 3.29 Spore-Wood Alpine}) Structure A (1 of 4):
 * {@code Mycologist's Timber Longhouse} ({@code entropica:mycologist_timber_longhouse}, {@code 26 x 22} footprint).
 *
 * <p>Strictly {@code 0} keys, {@code 0} portcullises, {@code 0} censers, {@code 0} cores, and {@code 0} anchors.
 * Anchors on flat U-valley floors and forest clearings in {@code entropica:spore_wood_alpine}.</p>
 */
public class MycologistTimberLonghouseStructure extends Structure {

    public static final MapCodec<MycologistTimberLonghouseStructure> CODEC =
            simpleCodec(MycologistTimberLonghouseStructure::new);

    public MycologistTimberLonghouseStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 10, 9, seaLevel + 2, 238, seaLevel + 1, 3, 4, 28);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 2, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 18 >= context.heightAccessor().getMaxY()
                || baseY - 8 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new MycologistTimberLonghousePiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.MYCOLOGIST_TIMBER_LONGHOUSE.isPresent()) {
            return ModStructures.MYCOLOGIST_TIMBER_LONGHOUSE.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mycologist_timber_longhouse"));
    }
}
