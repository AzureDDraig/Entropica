package ddraig.net.entropica.worldgen.structure.biome46;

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
 * Biome #46 ({@code 4.46 Shimmering Glade}) Approved Structure D:
 * {@code Fata-Morgana Mirror-Spring Well & Sun-Dial Arch}
 * ({@code entropica:shimmering_glade_mirror_spring_well}).
 */
public class ShimmeringGladeMirrorSpringWellStructure extends Structure {

    public static final String ID = "shimmering_glade_mirror_spring_well";

    public static final MapCodec<ShimmeringGladeMirrorSpringWellStructure> CODEC =
            simpleCodec(ShimmeringGladeMirrorSpringWellStructure::new);

    private static final StructureType<ShimmeringGladeMirrorSpringWellStructure> FALLBACK_TYPE = () -> CODEC;

    public ShimmeringGladeMirrorSpringWellStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 6, 6, seaLevel + 1, 210, seaLevel, 2, 3, 12);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 11 >= context.heightAccessor().getMaxY()
                || baseY - 4 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new ShimmeringGladeMirrorSpringWellPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
