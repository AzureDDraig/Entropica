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
 * Biome #28 ({@code 3.28 Storm-Swept Ridges}) Structure C (3 of 4):
 * {@code Cantilevered Gale-Watch Aerie} ({@code entropica:cantilevered_gale_watch_aerie}, {@code 26 x 22} footprint).
 *
 * <p>Strictly {@code 0} keys, {@code 0} portcullises, {@code 0} censers, {@code 0} cores, and {@code 0} anchors.
 * Stepped Silver-Pine timber &amp; Aegis-Plated Stone mountain lookout clinging to high ridges and cliff overlooks
 * with a cantilevered Zephyr Updraft Grate glider-launch deck, hanging Gyro-Arc Lanterns, and {@code 2} chests.</p>
 */
public class CantileveredGaleWatchAerieStructure extends Structure {

    public static final MapCodec<CantileveredGaleWatchAerieStructure> CODEC =
            simpleCodec(CantileveredGaleWatchAerieStructure::new);

    public CantileveredGaleWatchAerieStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        // Accepts steep high cliff edges & wind-pass shoulder overlooks (relief up to 44!)
        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 10, 8, 102, 268, seaLevel + 4, 3, 4, 44);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(102, Math.min(site.maxSurface(), site.surfaceCenter() + 1));
        if (baseY + 18 >= context.heightAccessor().getMaxY()
                || baseY - 12 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new CantileveredGaleWatchAeriePiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.CANTILEVERED_GALE_WATCH_AERIE.isPresent()) {
            return ModStructures.CANTILEVERED_GALE_WATCH_AERIE.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cantilevered_gale_watch_aerie"));
    }
}
