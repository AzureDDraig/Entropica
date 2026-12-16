package ddraig.net.entropica.worldgen.structure.biome43;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

import java.util.List;
import java.util.Optional;

/**
 * Biome #43 ({@code 4.43 Radiant Fields}) Randomized Dry Multi-Floor Jigsaw Dungeon:
 * {@code Resonant Vitae Font & Sun-Cistern} ({@code entropica:radiant_fields_sun_cistern}).
 *
 * <ul>
 *   <li><b>100% Dry Corridors, Turns, Junctions, Spawner Arenas, Stairs &amp; Studies</b>:
 *       Zero hallway troughs and zero stair waterfalls!</li>
 *   <li><b>Regular {@code minecraft:water} ONLY at Bottom &amp; Dead Ends</b> (+ surface fountain rim):
 *       Strictly zero unique fluids!</li>
 *   <li><b>Swappable Multi-Variant Jigsaw Template Pools</b>: Every stage of the dungeon swaps
 *       randomly among multiple room geometries, turns, stairwells, spawner arenas ({@code H1}
 *       {@code Helio-Prism Sentinel} &amp; {@code H2} {@code Sun-Scorched Root-Warden}), side wings,
 *       and dead-end water basins so no two Sun-Cisterns ever share the same layout, while runtime
 *       validation guarantees {@code 100%} of spawned dungeons contain an Entrance, Spawner Arena,
 *       Dry Descent Stair, and Bottom {@code Heart of the Sun-Well}!</li>
 * </ul>
 */
public class RadiantSunCisternStructure extends Structure {

    public static final String ID = "radiant_fields_sun_cistern";

    public static final ResourceKey<StructureTemplatePool> START_POOL = ResourceKey.create(
            Registries.TEMPLATE_POOL,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "radiant_fields_sun_cistern/entrance_fonts")
    );

    public static final List<String> ENTRANCE_VARIANTS = List.of(
            "c01a_surface_resonant_font_entrance",
            "c01b_surface_pear_pergola_entrance"
    );

    public static final List<String> SPAWNER_VARIANTS = List.of(
            "c07a_prism_pillared_nave_spawner",
            "c07b_octagonal_mirror_court_spawner",
            "c07c_twin_pillar_warden_hall_spawner"
    );

    public static final List<String> STAIR_VARIANTS = List.of(
            "c08a_dry_grand_stepped_stair",
            "c08b_dry_helical_lightwell_stair",
            "c08c_dry_twin_flight_landing_stair"
    );

    public static final List<String> BOTTOM_HEART_VARIANTS = List.of(
            "c17a_heart_of_the_sun_well",
            "c17b_sunken_colonnade_reservoir_heart"
    );

    public static final MapCodec<RadiantSunCisternStructure> CODEC =
            simpleCodec(RadiantSunCisternStructure::new);

    private static final StructureType<RadiantSunCisternStructure> FALLBACK_TYPE = () -> CODEC;

    public RadiantSunCisternStructure(StructureSettings settings) {
        super(settings);
    }

    public static boolean hasAllGuaranteedCategories(List<StructurePiece> pieces) {
        if (pieces == null || pieces.isEmpty()) {
            return false;
        }
        boolean hasEntrance = false;
        boolean hasSpawner = false;
        boolean hasStair = false;
        boolean hasBottomHeart = false;

        for (StructurePiece piece : pieces) {
            String desc = (piece instanceof PoolElementStructurePiece poolPiece)
                    ? poolPiece.getElement().toString()
                    : piece.toString();
            for (String e : ENTRANCE_VARIANTS) {
                if (desc.contains(e)) {
                    hasEntrance = true;
                    break;
                }
            }
            for (String sp : SPAWNER_VARIANTS) {
                if (desc.contains(sp)) {
                    hasSpawner = true;
                    break;
                }
            }
            for (String st : STAIR_VARIANTS) {
                if (desc.contains(st)) {
                    hasStair = true;
                    break;
                }
            }
            for (String bh : BOTTOM_HEART_VARIANTS) {
                if (desc.contains(bh)) {
                    hasBottomHeart = true;
                    break;
                }
            }
        }
        return hasEntrance && hasSpawner && hasStair && hasBottomHeart;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        return assembleGuaranteedCistern(context);
    }

    public static Optional<GenerationStub> assembleGuaranteedCistern(GenerationContext context) {
        var poolRegistry = context.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);
        Optional<Holder.Reference<StructureTemplatePool>> startPoolOpt = poolRegistry.get(START_POOL);
        if (startPoolOpt.isEmpty()) {
            return Optional.empty();
        }

        ChunkPos chunkPos = context.chunkPos();
        int minX = chunkPos.getMinBlockX();
        int minZ = chunkPos.getMinBlockZ();
        int surfaceY = context.chunkGenerator().getFirstFreeHeight(
                minX + 8, minZ + 8, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        int seaLevel = context.chunkGenerator().getSeaLevel() > 0 ? context.chunkGenerator().getSeaLevel() : 63;

        if (surfaceY < seaLevel || surfaceY - 32 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        for (int attempt = 0; attempt < 16; attempt++) {
            long attemptSeed = context.seed() + (long) attempt * 0x9E3779B97F4A7C15L;
            GenerationContext attemptCtx = (attempt == 0)
                    ? context
                    : new GenerationContext(
                            context.registryAccess(),
                            context.chunkGenerator(),
                            context.biomeSource(),
                            context.randomState(),
                            context.structureTemplateManager(),
                            attemptSeed,
                            context.chunkPos(),
                            context.heightAccessor(),
                            context.validBiome()
                    );

            Optional<GenerationStub> stubOpt = JigsawPlacement.addPieces(
                    attemptCtx,
                    startPoolOpt.get(),
                    Optional.empty(),
                    8,
                    new BlockPos(minX, -10, minZ),
                    false,
                    Optional.of(Heightmap.Types.WORLD_SURFACE_WG),
                    new JigsawStructure.MaxDistance(96, 64),
                    PoolAliasLookup.EMPTY,
                    DimensionPadding.ZERO,
                    LiquidSettings.IGNORE_WATERLOGGING
            );
            if (stubOpt.isEmpty()) {
                continue;
            }
            List<StructurePiece> built = stubOpt.get().getPiecesBuilder().build().pieces();
            if (hasAllGuaranteedCategories(built)) {
                StructurePiecesBuilder rebuilt = new StructurePiecesBuilder();
                for (StructurePiece piece : built) {
                    rebuilt.addPiece(piece);
                }
                return Optional.of(new GenerationStub(stubOpt.get().position(), Either.right(rebuilt)));
            }
        }
        return Optional.empty();
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
