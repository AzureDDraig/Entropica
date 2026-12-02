package ddraig.net.entropica.worldgen.structure;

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
 * Biome #3 ({@code 2.3 Frost-Bite Floes}) Structure: Icebound Blight-Wreck ({@code 16 x 22 x 14}
 * canted timber sailing vessel crushed and locked into a sea-level Blight-packed ice pressure ridge
 * at {@code Y = 63}, featuring a rime-icicle bowsprit, flooded necrotic-rot bilge with Rotten Ice
 * trap floorboards and a smuggler's barrel, snapped ice-crusted central mast, and elevated stern
 * Captain's Cabin).
 */
public class IceboundBlightWreckStructure extends Structure {

    public static final MapCodec<IceboundBlightWreckStructure> CODEC =
            simpleCodec(IceboundBlightWreckStructure::new);

    private static final int SEA_LEVEL_ANCHOR_Y = 63;

    public IceboundBlightWreckStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int baseY = SEA_LEVEL_ANCHOR_Y;
        if (baseY + 11 >= context.heightAccessor().getMaxY() || baseY - 4 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        Optional<StructureSiteFinder.SiteSample> siteOpt = StructureSiteFinder.findBestCoastalOrMarineSite(
                context, 7, 9, 40, 72, 76, 14, 34, baseY);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new IceboundBlightWreckPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.ICEBOUND_BLIGHT_WRECK.isPresent()) {
            return ModStructures.ICEBOUND_BLIGHT_WRECK.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "icebound_blight_wreck"));
    }
}
