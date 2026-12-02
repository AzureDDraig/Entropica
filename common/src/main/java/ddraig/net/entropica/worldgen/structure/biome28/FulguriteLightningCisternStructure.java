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
 * Biome #28 ({@code 3.28 Storm-Swept Ridges}) Structure B (2 of 4):
 * {@code Fulgurite Lightning Cistern} ({@code entropica:fulgurite_lightning_cistern}, {@code 36 x 36} footprint).
 *
 * <p>Strictly {@code 0} keys, {@code 0} portcullises, {@code 0} censers, {@code 0} cores, and {@code 0} anchors.
 * Cliff-cut open courtyard &amp; arched Aegis galleries where four tall Lightning Rod spires channel storm bolts
 * into a sunken glowing Charged Fulgurite &amp; Blue Ice capacitor basin ({@code 3} chests).</p>
 */
public class FulguriteLightningCisternStructure extends Structure {

    public static final MapCodec<FulguriteLightningCisternStructure> CODEC =
            simpleCodec(FulguriteLightningCisternStructure::new);

    public FulguriteLightningCisternStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 14, 14, 84, 262, seaLevel + 2, 3, 4, 38);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(84, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2 + 1));
        if (baseY + 20 >= context.heightAccessor().getMaxY()
                || baseY - 12 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new FulguriteLightningCisternPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.FULGURITE_LIGHTNING_CISTERN.isPresent()) {
            return ModStructures.FULGURITE_LIGHTNING_CISTERN.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_lightning_cistern"));
    }
}
