package ddraig.net.entropica.worldgen.structure.biome38;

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
 * Biome #38 ({@code 4.38 Whispering Grove}) Approved Landmark Structure B:
 * {@code Whispering Cypress Pool-House}
 * ({@code entropica:whispering_cypress_pool_house}).
 *
 * <p>Stilted {@code Abyssal Spore-Cypress} &amp; {@code Lagoon Banyan} hermit cottage raised on timber
 * pilings above a recessed watertight crystal {@code Water} spring pool ({@code dx = -7..+7, dy = -3..0, dz = -6..+7})
 * rimmed in {@code Abyssal Root-Stone}, {@code Calcite}, and {@code Whispering Moss}, with a wrap-around
 * {@code 100%}-connected {@code abyssal_spore_cypress_fence} boardwalk deck, stepped living moss roof,
 * {@code 2} hanging {@code echoing_hush_chime}s beneath the roofed porch corners, an indoor moon-pool
 * fishing hatch, {@code 4} strictly indoor ceiling lanterns ({@code 0} outdoor lanterns!), and exact
 * {@code 2} {@code abyssal_spore_cypress_chest}s.</p>
 */
public class WhisperingCypressPoolHouseStructure extends Structure {

    public static final String ID = "whispering_cypress_pool_house";

    public static final MapCodec<WhisperingCypressPoolHouseStructure> CODEC =
            simpleCodec(WhisperingCypressPoolHouseStructure::new);

    private static final StructureType<WhisperingCypressPoolHouseStructure> FALLBACK_TYPE = () -> CODEC;

    public WhisperingCypressPoolHouseStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 8, 8, seaLevel + 1, 230, seaLevel, 2, 4, 20);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 11 >= context.heightAccessor().getMaxY()
                || baseY - 7 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new WhisperingCypressPoolHousePiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
