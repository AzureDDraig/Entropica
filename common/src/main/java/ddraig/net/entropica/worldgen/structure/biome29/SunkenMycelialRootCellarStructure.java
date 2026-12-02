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
 * Biome #29 ({@code 3.29 Spore-Wood Alpine}) Structure D (4 of 4):
 * {@code Sunken Mycelial Root-Cellar & Fairy Circle} ({@code entropica:sunken_mycelial_root_cellar}, {@code 26 x 26} footprint).
 *
 * <p>Strictly {@code 0} keys, {@code 0} portcullises, {@code 0} censers, {@code 0} cores, and {@code 0} anchors.
 * Surface mossy standing-stone fairy ring with a straight slab staircase framed by connected fences
 * descending into a 3-room underground Spore-Wood apothecary cellar.</p>
 */
public class SunkenMycelialRootCellarStructure extends Structure {

    public static final MapCodec<SunkenMycelialRootCellarStructure> CODEC =
            simpleCodec(SunkenMycelialRootCellarStructure::new);

    public SunkenMycelialRootCellarStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 10, 10, seaLevel + 4, 236, seaLevel + 2, 3, 4, 28);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 4, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 10 >= context.heightAccessor().getMaxY()
                || baseY - 10 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new SunkenMycelialRootCellarPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.SUNKEN_MYCELIAL_ROOT_CELLAR.isPresent()) {
            return ModStructures.SUNKEN_MYCELIAL_ROOT_CELLAR.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sunken_mycelial_root_cellar"));
    }
}
