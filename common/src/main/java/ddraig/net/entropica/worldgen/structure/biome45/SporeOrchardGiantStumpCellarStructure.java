package ddraig.net.entropica.worldgen.structure.biome45;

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
 * Biome #45 ({@code 4.45 Spore Orchard}) Approved Structure C:
 * {@code Hollow Giant-Stump Mushroom Cellar} ({@code entropica:spore_orchard_giant_stump_cellar}).
 */
public class SporeOrchardGiantStumpCellarStructure extends Structure {

    public static final String ID = "spore_orchard_giant_stump_cellar";

    public static final MapCodec<SporeOrchardGiantStumpCellarStructure> CODEC =
            simpleCodec(SporeOrchardGiantStumpCellarStructure::new);

    private static final StructureType<SporeOrchardGiantStumpCellarStructure> FALLBACK_TYPE = () -> CODEC;

    public SporeOrchardGiantStumpCellarStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 7, 7, seaLevel + 2, 215, seaLevel, 2, 4, 14);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 2, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 10 >= context.heightAccessor().getMaxY()
                || baseY - 9 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new SporeOrchardGiantStumpCellarPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
