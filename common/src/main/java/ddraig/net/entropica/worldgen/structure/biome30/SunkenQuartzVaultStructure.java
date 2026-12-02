package ddraig.net.entropica.worldgen.structure.biome30;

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
 * Biome #30 ({@code 3.30 Mirage Peaks}) Approved Structure D (2 of 2):
 * {@code Sunken Quartz-Vault & Pine Circle} ({@code entropica:sunken_quartz_vault}, {@code 26 x 26} footprint).
 *
 * <p>Strictly {@code 0} Aegis blocks, {@code 0} lanterns on the surface, straight {@code 90°} timber-and-stone
 * subterranean vault framing, half-slab steps, connected {@code Silver-Pine} fences, {@code Vitreous Crag-Stone}
 * standing stones, hardy {@code Silver-Pines}, and a flush {@code entropica:mirage_glass} cellar skylight.</p>
 */
public class SunkenQuartzVaultStructure extends Structure {

    public static final MapCodec<SunkenQuartzVaultStructure> CODEC =
            simpleCodec(SunkenQuartzVaultStructure::new);

    public SunkenQuartzVaultStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 10, 10, seaLevel + 6, 224, seaLevel + 2, 3, 4, 28);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 8, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 14 >= context.heightAccessor().getMaxY()
                || baseY - 10 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new SunkenQuartzVaultPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.SUNKEN_QUARTZ_VAULT.isPresent()) {
            return ModStructures.SUNKEN_QUARTZ_VAULT.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sunken_quartz_vault"));
    }
}
