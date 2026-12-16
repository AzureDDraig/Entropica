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
 * Biome #38 ({@code 4.38 Whispering Grove}) Approved Landmark Structure C:
 * {@code Whispering Moss Arch Bridge}
 * ({@code entropica:whispering_moss_arch_bridge}).
 *
 * <p>Symmetrical covered acoustic footbridge ({@code dx = -7..+7, dz = -4..+4}) spanning a recessed
 * watertight woodland {@code Water} stream channel ({@code dx = -2..+2, dz = -7..+7, dy = -2..0}) lined
 * with {@code Abyssal Root-Stone}, {@code Calcite}, and glowing {@code Abyssal Lichen}. Features stepped
 * stone/slab bridge approaches, {@code 100%}-connected {@code abyssal_spore_cypress_fence} balustrades, a
 * full solid hipped roof canopy ({@code dx = -5..+5, dz = -4..+4, dy = +5..+7}) of {@code Whispering Moss}
 * &amp; {@code abyssal_spore_cypress_slab} eaves sheltering {@code 2} indoor ceiling lanterns and {@code 2}
 * {@code echoing_hush_chime}s ({@code 0} outdoor lanterns!), plus a dry watertight bankside root-vault
 * ({@code dx = -7..-3, dy = -6..-2, dz = -3..+3}) housing exact {@code 2}
 * {@code abyssal_spore_cypress_chest}s.</p>
 */
public class WhisperingMossArchBridgeStructure extends Structure {

    public static final String ID = "whispering_moss_arch_bridge";

    public static final MapCodec<WhisperingMossArchBridgeStructure> CODEC =
            simpleCodec(WhisperingMossArchBridgeStructure::new);

    private static final StructureType<WhisperingMossArchBridgeStructure> FALLBACK_TYPE = () -> CODEC;

    public WhisperingMossArchBridgeStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 8, 7, seaLevel + 1, 230, seaLevel, 2, 4, 20);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 10 >= context.heightAccessor().getMaxY()
                || baseY - 9 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new WhisperingMossArchBridgePiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
