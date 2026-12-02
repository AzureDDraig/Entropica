package ddraig.net.entropica.worldgen.structure.biome34;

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
 * Biome #34 ({@code 3.34 Astral Valleys}) Approved Structure A (1 of 2 — B & D skipped):
 * {@code Astral-Pine Stargazer Cabin}
 * ({@code entropica:astral_pine_stargazer_cabin}, {@code 20 x 18} orthogonal footprint).
 *
 * <p>Anchors on sheltered subalpine U-valley benches in {@code entropica:astral_valleys}.
 * Features a raised plinth of {@code Astral Marble Bricks} and {@code Astral Impactite},
 * a wraparound {@code Astral-Pine} porch with multi-block connected {@code Astral-Pine Fence}
 * railings ({@code 0} outdoor lanterns!), a steep gabled {@code Astral-Pine} roof with glowing
 * {@code Astral Glass} skylight strips, and warm indoor-only {@code Celestial Orrery} &amp;
 * {@code Silver-Pine} lanterns plus {@code 2} stargazer loot chests.</p>
 */
public class AstralPineStargazerCabinStructure extends Structure {

    public static final MapCodec<AstralPineStargazerCabinStructure> CODEC =
            simpleCodec(AstralPineStargazerCabinStructure::new);

    public AstralPineStargazerCabinStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 9, 8, seaLevel + 2, 244, seaLevel + 1, 3, 4, 28);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 2, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 13 >= context.heightAccessor().getMaxY()
                || baseY - 8 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new AstralPineStargazerCabinPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "astral_pine_stargazer_cabin"));
    }
}
