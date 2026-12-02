package ddraig.net.entropica.worldgen.structure.biome27;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * Biome #27 ({@code 3.27 Luminous Crags}) Structure A (1 of 4):
 * {@code Gilded Aegis Solarium} ({@code entropica:gilded_aegis_solarium}, {@code 26 x 26} footprint).
 *
 * <p>Strictly {@code 0} Cores, {@code 0} Anchors, {@code 0} keys, {@code 0} portcullises, and {@code 0} censers.
 * Crowns high dry alpine ridges and peaks ({@code surfaceCenter >= 120}, dry corners above sea level,
 * relief {@code maxSurface - minSurface <= 30}) in {@code entropica:luminous_crags}.</p>
 */
public class GildedAegisSolariumStructure extends Structure {

    public static final MapCodec<GildedAegisSolariumStructure> CODEC =
            simpleCodec(GildedAegisSolariumStructure::new);

    public GildedAegisSolariumStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<ddraig.net.entropica.worldgen.structure.StructureSiteFinder.SiteSample> siteOpt =
                ddraig.net.entropica.worldgen.structure.StructureSiteFinder.findBestDryLandSite(
                        context, 10, 10, 96, 268, seaLevel + 2, 3, 4, 34);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        var site = siteOpt.get();
        int baseY = Math.max(96, Math.min(site.surfaceCenter() + 1, (site.minSurface() + site.maxSurface()) / 2 + 2));
        if (baseY + 14 >= context.heightAccessor().getMaxY()
                || baseY - 12 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new GildedAegisSolariumPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.GILDED_AEGIS_SOLARIUM.isPresent()) {
            return ModStructures.GILDED_AEGIS_SOLARIUM.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "gilded_aegis_solarium"));
    }
}
