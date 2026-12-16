package ddraig.net.entropica.worldgen.structure.biome40;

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
 * Biome #40 ({@code 4.40 Blighted Orchard}) Approved Structure D:
 * {@code Mossy Orchard Spring-Well} ({@code entropica:blighted_orchard_well}).
 *
 * <p>Compact rural {@code 7x7} {@code Mossy Stone Bricks} &amp; {@code Blight-Thorn} roofed wellhead
 * framing a watertight shallow {@code EssenceType.BLIGHT} {@code DilutedEssenceFluidBlock} spring basin,
 * accented with {@code Blighted Bark Mulch}, {@code Blight Fungal Cap Block} roof patches,
 * {@code 1} {@code blight_thorn_barrel}, and {@code 1} {@code blight_thorn_chest}.</p>
 */
public class BlightedOrchardWellStructure extends Structure {

    public static final String ID = "blighted_orchard_well";

    public static final MapCodec<BlightedOrchardWellStructure> CODEC =
            simpleCodec(BlightedOrchardWellStructure::new);

    private static final StructureType<BlightedOrchardWellStructure> FALLBACK_TYPE = () -> CODEC;

    public BlightedOrchardWellStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 5, 5, seaLevel + 1, 210, seaLevel, 2, 3, 18);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 9 >= context.heightAccessor().getMaxY()
                || baseY - 5 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new BlightedOrchardWellPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
