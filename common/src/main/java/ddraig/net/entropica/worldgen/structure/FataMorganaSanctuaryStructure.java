package ddraig.net.entropica.worldgen.structure;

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
 * Biome #13 ({@code 2.13 Mirage Glacier}) Core-Free Landmark:
 * {@code Fata Morgana Mirage Arch-Sanctuary} ({@code 22 x 22 x 20} inland desert-glacier oasis &amp; parabolic sky-arch).
 *
 * <p>Contains strictly ZERO Shrine Cores or Anchors. Anchors cleanly onto U-shaped inland
 * glacier valleys and far-inland desert-glacier shelf pockets ({@code groundY >= 62}).</p>
 */
public class FataMorganaSanctuaryStructure extends Structure {

    public static final MapCodec<FataMorganaSanctuaryStructure> CODEC =
            simpleCodec(FataMorganaSanctuaryStructure::new);

    public FataMorganaSanctuaryStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        Optional<StructureSiteFinder.SiteSample> siteOpt = StructureSiteFinder.findBestDryLandSite(
                context, 9, 9, 61, 224, 58, 3, 4, 16);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int groundY = Math.max(62, (site.minSurface() + site.surfaceCenter()) / 2);
        // dy = 3 inside the 20-block-tall piece sits flush at groundY; dy = 0..2 houses the sub-glacier refraction alcove & pool basin
        int baseY = groundY - 3;

        if (baseY + 20 >= context.heightAccessor().getMaxY()
                || baseY - 8 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), groundY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new FataMorganaSanctuaryPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.FATA_MORGANA_SANCTUARY.isPresent()) {
            return ModStructures.FATA_MORGANA_SANCTUARY.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fata_morgana_sanctuary"));
    }
}
