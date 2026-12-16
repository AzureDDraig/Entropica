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
 * Biome #50 ({@code 4.50 Astral Grove}) Approved Landmark Structure A:
 * {@code Star-Gazer's Astrolabe Rotunda} ({@code entropica:astral_grove_astrolabe_rotunda}).
 */
public class AstralGroveAstrolabeRotundaStructure extends Structure {

    public static final String ID = "astral_grove_astrolabe_rotunda";

    public static final MapCodec<AstralGroveAstrolabeRotundaStructure> CODEC =
            simpleCodec(AstralGroveAstrolabeRotundaStructure::new);

    private static final StructureType<AstralGroveAstrolabeRotundaStructure> FALLBACK_TYPE = () -> CODEC;

    public AstralGroveAstrolabeRotundaStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 6, 6, seaLevel + 1, 210, seaLevel, 2, 5, 14);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 13 >= context.heightAccessor().getMaxY() || baseY - 6 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }
        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new AstralGroveAstrolabeRotundaPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
