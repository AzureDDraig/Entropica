package ddraig.net.entropica.worldgen.structure.biome31;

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
 * Biome #31 ({@code 3.31 Amber Pine-Vale}) Approved Structure D (2 of 2):
 * {@code Sunken Fossil-Amber Vault & Standing-Stone Glade}
 * ({@code entropica:sunken_fossil_amber_vault}, {@code 26 x 26} orthogonal footprint).
 *
 * <p>Strictly {@code 0} outdoor lanterns, {@code 0} bricks, straight {@code 90°} subterranean
 * apothecary vault framing ({@code 3} chambers), half-slab steps, connected {@code Amber-Pine}
 * stairwell fences, {@code 8} natural {@code Mossy Cobblestone} &amp; {@code Tuff} standing stones,
 * {@code 4} corner {@code Amber-Resin Pines}, and a flush {@code 5x5} {@code entropica:oasis_glass} skylight.</p>
 */
public class SunkenFossilAmberVaultStructure extends Structure {

    public static final MapCodec<SunkenFossilAmberVaultStructure> CODEC =
            simpleCodec(SunkenFossilAmberVaultStructure::new);

    public SunkenFossilAmberVaultStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 10, 10, seaLevel + 4, 238, seaLevel + 1, 3, 4, 28);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 6, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 15 >= context.heightAccessor().getMaxY()
                || baseY - 10 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new SunkenFossilAmberVaultPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sunken_fossil_amber_vault"));
    }
}
