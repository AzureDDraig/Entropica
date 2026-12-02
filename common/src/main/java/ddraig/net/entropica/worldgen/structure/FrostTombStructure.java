package ddraig.net.entropica.worldgen.structure;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * Biome #8 ({@code 2.8 Barrow-Mound Tundra}) Signature Structure 5:
 * Frost-Tomb of the Aegis Wardens ({@code 26 x 15 x 32} earthen barrow mound
 * embedded ~4 blocks into solid tundra ground, housing the Recessed Tomb Portal,
 * Sarcophagus Antechamber, Central Crypt with Crypt-Siphon Lantern dais + 3 Runed Braziers,
 * and the breakable-wall Hidden Warden's Vault).
 */
public class FrostTombStructure extends Structure {

    public static final MapCodec<FrostTombStructure> CODEC =
            simpleCodec(FrostTombStructure::new);

    public FrostTombStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int minSolidY = Math.max(61, context.chunkGenerator().getSeaLevel() - 1);
        Optional<StructureSiteFinder.SiteSample> siteOpt = StructureSiteFinder.findBestDryLandSite(
                context, 11, 13, minSolidY + 1, 224, minSolidY, 3, 3, 18);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int anchorSurfaceY = Mth.clamp(Math.min(site.surfaceCenter(), (site.minFloor() + site.maxFloor()) / 2), minSolidY + 1, 220);
        if (anchorSurfaceY + 12 >= context.heightAccessor().getMaxY()
                || anchorSurfaceY - 8 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), anchorSurfaceY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new FrostTombPiece(site.x(), anchorSurfaceY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.FROST_TOMB_OF_THE_AEGIS_WARDENS.isPresent()) {
            return ModStructures.FROST_TOMB_OF_THE_AEGIS_WARDENS.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "frost_tomb_of_the_aegis_wardens"));
    }
}
