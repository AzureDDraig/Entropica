package ddraig.net.entropica.worldgen.structure.biome41;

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
 * Biome #41 ({@code 4.41 Barrow Heath}) Approved Structure C:
 * {@code Megalithic Cromlech & Dolmen Ring} ({@code entropica:barrow_heath_dolmen_ring}).
 *
 * <p>Pure-cube surface circle of towering {@code Deepslate} &amp; {@code Tuff} orthostat monoliths
 * linked by solid {@code Barrow Stone Bricks} lintels around a central {@code Barrow Glass}-capped
 * dolmen altar, {@code Sepulcher Lych-Bell}, {@code Barrow Burial Urn}, {@code Essence Receptacle},
 * and {@code 2} {@code Sepulcher-Yew Chests} (zero checkerboards, zero {@code materia_echo} wood).</p>
 */
public class BarrowHeathDolmenRingStructure extends Structure {

    public static final String ID = "barrow_heath_dolmen_ring";

    public static final MapCodec<BarrowHeathDolmenRingStructure> CODEC =
            simpleCodec(BarrowHeathDolmenRingStructure::new);

    private static final StructureType<BarrowHeathDolmenRingStructure> FALLBACK_TYPE = () -> CODEC;

    public BarrowHeathDolmenRingStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 10, 10, seaLevel + 1, 210, seaLevel, 2, 5, 18);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 12 >= context.heightAccessor().getMaxY()
                || baseY - 5 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new BarrowHeathDolmenRingPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
