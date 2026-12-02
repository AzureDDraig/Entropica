package ddraig.net.entropica.worldgen.structure.biome29;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import ddraig.net.entropica.worldgen.structure.StructureSiteFinder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * Biome #29 ({@code 3.29 Spore-Wood Alpine}) Structure C (3 of 4):
 * {@code Cliffside Canopy Spore-Walk} ({@code entropica:cliffside_canopy_spore_walk}, {@code 30 x 24} footprint).
 *
 * <p>Strictly {@code 0} keys, {@code 0} portcullises, {@code 0} censers, {@code 0} cores, and {@code 0} anchors.
 * Built with pure orthogonal straight plank-and-slab bridges, square 90-degree turn landings, half-block slab steps,
 * and fully connected {@code spore_wood_fence} &amp; {@code silver_pine_fence} guardrails.</p>
 */
public class CliffsideCanopySporeWalkStructure extends Structure {

    public static final MapCodec<CliffsideCanopySporeWalkStructure> CODEC =
            simpleCodec(CliffsideCanopySporeWalkStructure::new);

    public CliffsideCanopySporeWalkStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 11, 9, seaLevel + 2, 236, seaLevel + 1, 3, 4, 34);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 2, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 21 >= context.heightAccessor().getMaxY()
                || baseY - 8 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new CliffsideCanopySporeWalkPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.CLIFFSIDE_CANOPY_SPORE_WALK.isPresent()) {
            return ModStructures.CLIFFSIDE_CANOPY_SPORE_WALK.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cliffside_canopy_spore_walk"));
    }
}
