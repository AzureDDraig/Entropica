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
 * Biome #9 ({@code 2.9 Null-Fringe Bay}) Legendary Sanctuary:
 * {@code Null-Fringe Rift Bastion} ({@code 24 x 26 x 24} spatial rift bastion anchored at
 * bay sea level / shoreline, featuring the Causeway Pier &amp; Sunken {@code Void Glass}
 * Reliquary Vault, Four Crystal-Crowned Obsidian Buttress Pylons, Low-Gravity Floating
 * Stepping-Stone Spiral, and the Central Sanctuary Dais &amp; Rift Crown housing a floating
 * {@code void_crystal_block} focus beneath an apex {@code spatial_phase_anchor}).
 */
public class NullFringeRiftBastionStructure extends Structure {

    public static final MapCodec<NullFringeRiftBastionStructure> CODEC =
            simpleCodec(NullFringeRiftBastionStructure::new);

    public NullFringeRiftBastionStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int seaLevel = Math.max(63, context.chunkGenerator().getSeaLevel());
        Optional<StructureSiteFinder.SiteSample> siteOpt = StructureSiteFinder.findBestCoastalOrMarineSite(
                context, 10, 10, seaLevel - 24, seaLevel + 16, seaLevel + 16, 16, 30, 0);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int surfaceY = Math.max(seaLevel, site.surfaceCenter());
        if (surfaceY + 21 >= context.heightAccessor().getMaxY()
                || surfaceY - 8 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), surfaceY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new NullFringeRiftBastionPiece(site.x(), surfaceY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.NULL_FRINGE_RIFT_BASTION.isPresent()) {
            return ModStructures.NULL_FRINGE_RIFT_BASTION.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "null_fringe_rift_bastion"));
    }
}
