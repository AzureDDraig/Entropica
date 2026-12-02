package ddraig.net.entropica.worldgen.structure.biome20;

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
 * Biome #20 ({@code 3.20 Cragged Scree}) 100% Core-Free &amp; Anchor-Free Alpine Landmark:
 * {@code Aegis Scree Redoubt} ({@code 20 x 19 x 20}).
 *
 * <p>Contains strictly ZERO Core blocks and ZERO Anchor blocks. Generates on dry high-country
 * mountain-base talus shoulders above sea level, featuring a fortified {@code Tuff Bricks} &amp;
 * {@code Aegis-Plated Stone} keep, fluted {@code Quartz Pillar} &amp; {@code Aegis Quartz} buttresses,
 * a perimeter {@code Shielding Bramble} scree-reinforcement parapet, an integrated NE Quartz Monolith,
 * an East Prospector's Sifting Courtyard, a crenellated Watch-Turret reached via climbable
 * {@code Tough Fiber Rope}, {@code 5} retextured {@code entropica:aegis_scree_lantern}s, and
 * {@code 2} prospector &amp; warden loot chests.</p>
 */
public class AegisScreeRedoubtStructure extends Structure {

    public static final MapCodec<AegisScreeRedoubtStructure> CODEC =
            simpleCodec(AegisScreeRedoubtStructure::new);

    public AegisScreeRedoubtStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<ddraig.net.entropica.worldgen.structure.StructureSiteFinder.SiteSample> siteOpt =
                ddraig.net.entropica.worldgen.structure.StructureSiteFinder.findBestDryLandSite(
                        context, 8, 8, seaLevel + 2, 248, seaLevel, 3, 4, 22);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        var site = siteOpt.get();
        int baseY = Math.max(seaLevel + 3, (site.minSurface() + site.surfaceCenter()) / 2);
        if (baseY + 18 >= context.heightAccessor().getMaxY()
                || baseY - 16 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos originPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(originPos, builder ->
                builder.addPiece(new AegisScreeRedoubtPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.AEGIS_SCREE_REDOUBT.isPresent()) {
            return ModStructures.AEGIS_SCREE_REDOUBT.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_scree_redoubt"));
    }
}
