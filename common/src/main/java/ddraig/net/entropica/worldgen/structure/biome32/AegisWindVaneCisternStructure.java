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
 * Biome #32 ({@code 3.32 Dust-Scoured Alpine}) Approved Structure B (2 of 4):
 * {@code Aegis Wind-Vane Cistern & Sifting Court}
 * ({@code entropica:aegis_wind_vane_cistern}, {@code 26 x 24} orthogonal footprint).
 *
 * <p>Anchors on wind-scoured alpine benches and carved mountain valley basins in
 * {@code entropica:dust_scoured_alpine}. Features a sunken {@code Tuff Brick},
 * {@code Polished Andesite}, and {@code Aegis-Plated Stone} courtyard shielded by stepped
 * stone wind-baffle walls, a {@code Bristlecone Pine} perimeter boardwalk with half-slab steps,
 * a central mineral-catchment cistern sealed inside an enclosed {@code Aegis Glass} skylight
 * pavilion (housing an indoor {@code Aegis Scree Lantern}), a covered sifting alcove,
 * and {@code 0} outdoor lanterns, keys, portcullises, anchors, or cores.</p>
 */
public class AegisWindVaneCisternStructure extends Structure {

    public static final MapCodec<AegisWindVaneCisternStructure> CODEC =
            simpleCodec(AegisWindVaneCisternStructure::new);

    public AegisWindVaneCisternStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 11, 10, seaLevel + 4, 262, seaLevel + 1, 3, 4, 30);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 4, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 14 >= context.heightAccessor().getMaxY()
                || baseY - 8 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new AegisWindVaneCisternPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_wind_vane_cistern"));
    }
}
