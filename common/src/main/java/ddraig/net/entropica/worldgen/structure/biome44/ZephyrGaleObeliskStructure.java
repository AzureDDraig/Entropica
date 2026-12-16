package ddraig.net.entropica.worldgen.structure.biome44;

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
 * Biome #44 ({@code 4.44 Storm-Swept Plains}) Approved Structure A (Canonical Structure 11 Debut):
 * {@code Zephyr Gale Obelisk} ({@code entropica:zephyr_gale_obelisk}).
 */
public class ZephyrGaleObeliskStructure extends Structure {

    public static final String ID = "zephyr_gale_obelisk";

    public static final MapCodec<ZephyrGaleObeliskStructure> CODEC =
            simpleCodec(ZephyrGaleObeliskStructure::new);

    private static final StructureType<ZephyrGaleObeliskStructure> FALLBACK_TYPE = () -> CODEC;

    public ZephyrGaleObeliskStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 7, 7, seaLevel + 1, 220, seaLevel, 2, 4, 16);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 21 >= context.heightAccessor().getMaxY()
                || baseY - 4 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new ZephyrGaleObeliskPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
