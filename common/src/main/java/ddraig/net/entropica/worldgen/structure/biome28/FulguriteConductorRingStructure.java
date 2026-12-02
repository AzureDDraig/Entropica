package ddraig.net.entropica.worldgen.structure.biome28;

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
 * Biome #28 ({@code 3.28 Storm-Swept Ridges}) Structure D (4 of 4):
 * {@code Fulgurite Conductor Ring} ({@code entropica:fulgurite_conductor_ring}, {@code 24 x 24} footprint).
 *
 * <p>Strictly {@code 0} keys, {@code 0} portcullises, {@code 0} censers, {@code 0} cores, and {@code 0} anchors.
 * Summit circle of eight jagged Wind-Sheared Fulgurite &amp; Zephyr Ice monoliths linked overhead by Iron Chains
 * and Lightning Rods around a central lightning-charged ice anvil and stairs down to a {@code 2}-chest storm cellar.</p>
 */
public class FulguriteConductorRingStructure extends Structure {

    public static final MapCodec<FulguriteConductorRingStructure> CODEC =
            simpleCodec(FulguriteConductorRingStructure::new);

    public FulguriteConductorRingStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 9, 9, 98, 272, seaLevel + 4, 3, 4, 34);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(98, Math.min(site.surfaceCenter() + 1, (site.minSurface() + site.maxSurface()) / 2 + 2));
        if (baseY + 14 >= context.heightAccessor().getMaxY()
                || baseY - 12 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new FulguriteConductorRingPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.FULGURITE_CONDUCTOR_RING.isPresent()) {
            return ModStructures.FULGURITE_CONDUCTOR_RING.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_conductor_ring"));
    }
}
