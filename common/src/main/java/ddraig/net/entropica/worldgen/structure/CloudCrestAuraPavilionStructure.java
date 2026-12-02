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
 * Biome #18 ({@code 2.18 Aura-Glazed Peak}) Core-Free &amp; Anchor-Free Summit Landmark:
 * {@code Cloud-Crest Aura Pavilion} ({@code 18 x 18 x 20}).
 *
 * <p>Contains strictly ZERO Life-Force Core blocks and ZERO Life-Force Anchor blocks.
 * Crowns high mountain peaks at {@code Y >= 112} where surrounding corners are dry alpine rock/ice,
 * featuring a {@code Cloud-Bank Cushion} waist collar, {@code 3x3} {@code Zephyr Updraft Grate}
 * glider launch shaft, open pagoda roof oculus, {@code 4} {@code Wind-Baffle Lantern}s, and
 * {@code 2} mountaineer supply chests.</p>
 */
public class CloudCrestAuraPavilionStructure extends Structure {

    public static final MapCodec<CloudCrestAuraPavilionStructure> CODEC =
            simpleCodec(CloudCrestAuraPavilionStructure::new);

    public CloudCrestAuraPavilionStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt = StructureSiteFinder.findBestDryLandSite(
                context, 7, 7, 94, 260, seaLevel + 2, 3, 4, 30);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(94, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2 + 2));
        if (baseY + 16 >= context.heightAccessor().getMaxY()
                || baseY - 12 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new CloudCrestAuraPavilionPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.CLOUD_CREST_AURA_PAVILION.isPresent()) {
            return ModStructures.CLOUD_CREST_AURA_PAVILION.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cloud_crest_aura_pavilion"));
    }
}
