package ddraig.net.entropica.worldgen.structure.biome21;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * Biome #21 ({@code 3.21 Shaded Ridge}) 100% Core-Free &amp; Anchor-Free High-Ridge Landmark:
 * {@code Eclipse Ridge Bastion} ({@code 20 x 20 x 21}).
 *
 * <p>Contains strictly ZERO Core blocks and ZERO Anchor blocks. Generates on sheer dark-stone
 * mountain chains and high basalt ridge shoulders above sea level, featuring an octagonal
 * {@code Basalt Column}, {@code Chiseled Eclipse Basalt}, {@code Deepslate Tiles}, and
 * {@code Aegis-Plated Stone} watch-sanctuary, twin {@code Void Quartz} &amp; {@code Aegis Quartz}
 * spire buttresses with {@code Budding Void Quartz} germination hearts, {@code Eclipse} &amp;
 * {@code Penumbra Glass} lancet windows, a sunken {@code Shadowed Eclipse Moss} stealth undercroft,
 * a climbable {@code Tough Fiber Rope} watch-belfry, {@code 5} {@code entropica:eclipse_ridge_lantern}s,
 * and {@code 2} mountaineer loot chests.</p>
 */
public class EclipseRidgeBastionStructure extends Structure {

    public static final MapCodec<EclipseRidgeBastionStructure> CODEC =
            simpleCodec(EclipseRidgeBastionStructure::new);

    public EclipseRidgeBastionStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<ddraig.net.entropica.worldgen.structure.StructureSiteFinder.SiteSample> siteOpt =
                ddraig.net.entropica.worldgen.structure.StructureSiteFinder.findBestDryLandSite(
                        context, 8, 8, seaLevel + 6, 260, seaLevel, 3, 4, 28);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        var site = siteOpt.get();
        int baseY = Math.max(seaLevel + 6, (site.minSurface() + site.surfaceCenter()) / 2);
        if (baseY + 18 >= context.heightAccessor().getMaxY()
                || baseY - 20 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos originPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(originPos, builder ->
                builder.addPiece(new EclipseRidgeBastionPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.ECLIPSE_RIDGE_BASTION.isPresent()) {
            return ModStructures.ECLIPSE_RIDGE_BASTION.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "eclipse_ridge_bastion"));
    }
}
