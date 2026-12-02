package ddraig.net.entropica.worldgen.structure.biome32;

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
 * Biome #32 ({@code 3.32 Dust-Scoured Alpine}) Approved Structure A (1 of 4):
 * {@code Leeward Bristlecone Windbreak Shelter}
 * ({@code entropica:leeward_bristlecone_shelter}, {@code 24 x 20} orthogonal footprint).
 *
 * <p>Anchors along wind-scoured alpine passes, loess benches, and ridge saddles in
 * {@code entropica:dust_scoured_alpine}. Features a thick north/west {@code Aegis-Plated Stone}
 * &amp; {@code Tuff Brick} windbreak baffle wall shielding a sloped-roof {@code Bristlecone Pine}
 * mountaineer cabin, half-slab porch steps, connected {@code Bristlecone Pine} dust-break fence
 * enclosures, flush {@code Dust Glass} skylight strip, indoor {@code Wind-Baffle Lantern} warmth,
 * and {@code 0} outdoor lanterns, keys, portcullises, anchors, or cores.</p>
 */
public class LeewardBristleconeShelterStructure extends Structure {

    public static final MapCodec<LeewardBristleconeShelterStructure> CODEC =
            simpleCodec(LeewardBristleconeShelterStructure::new);

    public LeewardBristleconeShelterStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 10, 8, seaLevel + 4, 264, seaLevel + 1, 3, 4, 30);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 4, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 14 >= context.heightAccessor().getMaxY()
                || baseY - 7 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new LeewardBristleconeShelterPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "leeward_bristlecone_shelter"));
    }
}
