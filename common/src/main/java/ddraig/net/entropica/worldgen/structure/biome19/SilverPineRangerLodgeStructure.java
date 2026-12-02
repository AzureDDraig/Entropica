package ddraig.net.entropica.worldgen.structure.biome19;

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
 * Biome #19 ({@code 3.19 Silver-Pine Taiga}) Core-Free &amp; Anchor-Free Boreal Landmark:
 * {@code Silver-Pine Ranger Lodge} ({@code 20 x 20 x 18}).
 *
 * <p>Contains strictly ZERO Core blocks and ZERO Anchor blocks. Generates on gentle, dry
 * inland valley and hillside clearings above sea level, featuring a Nordic A-frame
 * {@code Silver Pine} timber hall, {@code Taiga/Overgrowth Glass} gables, a stone hearth chimney,
 * a built-in courtyard unfrozen {@code Silver Taiga Pool} lined with reused
 * {@code entropica:vitae_spring_stone}, a mezzanine loft with climbable {@code Tough Fiber Rope},
 * {@code 5} {@code entropica:silver_pine_lantern}s, and {@code 2} forester supply chests.</p>
 */
public class SilverPineRangerLodgeStructure extends Structure {

    public static final MapCodec<SilverPineRangerLodgeStructure> CODEC =
            simpleCodec(SilverPineRangerLodgeStructure::new);

    public SilverPineRangerLodgeStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<ddraig.net.entropica.worldgen.structure.StructureSiteFinder.SiteSample> siteOpt =
                ddraig.net.entropica.worldgen.structure.StructureSiteFinder.findBestDryLandSite(
                        context, 8, 8, seaLevel + 1, 232, seaLevel - 1, 3, 4, 15);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        var site = siteOpt.get();
        int baseY = Math.max(seaLevel + 2, (site.minSurface() + site.surfaceCenter()) / 2);
        if (baseY + 16 >= context.heightAccessor().getMaxY()
                || baseY - 12 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos originPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(originPos, builder ->
                builder.addPiece(new SilverPineRangerLodgePiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.SILVER_PINE_RANGER_LODGE.isPresent()) {
            return ModStructures.SILVER_PINE_RANGER_LODGE.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_ranger_lodge"));
    }
}
