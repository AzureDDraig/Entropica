package ddraig.net.entropica.worldgen.structure.biome42;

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
 * Biome #42 ({@code 4.42 Void-Touched Grasslands}) Approved Structure B:
 * {@code Levitating Sod-Island Homestead} ({@code entropica:void_sod_island_homestead}).
 *
 * <p>Pure-cube shepherd cottage built from {@code Eclipse Ebony} &amp; {@code Void Stone} with
 * {@code Void Glass} windows and a mossy turf roof, perched atop a hovering {@code Singularity Clover-Turf}
 * &amp; {@code Void Stone} root-island {@code +7} blocks above a ground-level {@code Null-U}
 * {@code Diluted Essence Fluid} pool, connected by paired {@code Horizon Phase-Waystones}.</p>
 */
public class VoidSodIslandHomesteadStructure extends Structure {

    public static final String ID = "void_sod_island_homestead";

    public static final MapCodec<VoidSodIslandHomesteadStructure> CODEC =
            simpleCodec(VoidSodIslandHomesteadStructure::new);

    private static final StructureType<VoidSodIslandHomesteadStructure> FALLBACK_TYPE = () -> CODEC;

    public VoidSodIslandHomesteadStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 9, 9, seaLevel + 1, 200, seaLevel, 2, 5, 18);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 20 >= context.heightAccessor().getMaxY()
                || baseY - 5 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new VoidSodIslandHomesteadPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
