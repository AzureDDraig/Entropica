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
 * Biome #17 ({@code 2.17 Astral Skerries}) Core-Free &amp; Anchor-Free Signature Observatory:
 * {@code Stardust Skerry Orrery} ({@code 20 x 20 x 22}).
 *
 * <p>Contains strictly ZERO Life-Force Core blocks and ZERO Life-Force Anchor blocks.
 * Anchors on rocky/starlight-ice skerries or shallow cosmic channels with a tapered
 * {@code Astral Impactite}, {@code Starlight Ice}, and {@code Coarse Gravel} skerry foundation
 * extending down to the solid seafloor so the observatory never floats awkwardly over water.</p>
 */
public class StardustSkerryOrreryStructure extends Structure {

    public static final MapCodec<StardustSkerryOrreryStructure> CODEC =
            simpleCodec(StardustSkerryOrreryStructure::new);

    public StardustSkerryOrreryStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt = StructureSiteFinder.findBestCoastalOrMarineSite(
                context, 8, 8, seaLevel - 26, seaLevel + 20, seaLevel + 22, 18, 42, 0);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel - 1, Math.min(site.surfaceCenter(), seaLevel + 8));
        if (baseY + 19 >= context.heightAccessor().getMaxY()
                || baseY - 22 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new StardustSkerryOrreryPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.STARDUST_SKERRY_ORRERY.isPresent()) {
            return ModStructures.STARDUST_SKERRY_ORRERY.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "stardust_skerry_orrery"));
    }
}
