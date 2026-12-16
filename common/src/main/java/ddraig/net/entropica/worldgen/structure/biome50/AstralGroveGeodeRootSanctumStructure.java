package ddraig.net.entropica.worldgen.structure.biome50;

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
 * Biome #50 ({@code 4.50 Astral Grove}) Approved Landmark Structure C:
 * {@code Sunken Geode Root-Sanctum & Star-Dew Cellar} ({@code entropica:astral_grove_geode_root_sanctum}).
 */
public class AstralGroveGeodeRootSanctumStructure extends Structure {

    public static final String ID = "astral_grove_geode_root_sanctum";

    public static final MapCodec<AstralGroveGeodeRootSanctumStructure> CODEC =
            simpleCodec(AstralGroveGeodeRootSanctumStructure::new);

    private static final StructureType<AstralGroveGeodeRootSanctumStructure> FALLBACK_TYPE = () -> CODEC;

    public AstralGroveGeodeRootSanctumStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 5, 5, seaLevel + 2, 210, seaLevel, 2, 5, 14);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 2, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 12 >= context.heightAccessor().getMaxY() || baseY - 8 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }
        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new AstralGroveGeodeRootSanctumPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
