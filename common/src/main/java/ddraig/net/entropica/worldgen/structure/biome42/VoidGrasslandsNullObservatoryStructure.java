package ddraig.net.entropica.worldgen.structure.biome42;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Biome #42 ({@code 4.42 Void-Touched Grasslands}) Single Multi-Floor 3D Jigsaw Void-Dungeon:
 * {@code Rift-Root Observatory & Sub-Pool Null-Vault} ({@code entropica:void_grasslands_null_observatory}).
 *
 * <p>Generates <b>both</b> multi-floor wings as part of a <b>single</b> dungeon structure with a strict
 * spine-first Jigsaw priority ({@code selection_priority = 100, placement_priority = 100}) plus a runtime
 * mandatory-room verification guard guaranteeing that <b>100%</b> of spawned dungeons contain every
 * Entrance room, all {@code 4} Waystone rooms, and all {@code 5} Spawner rooms:</p>
 * <ul>
 *   <li><b>Upper Multi-Floor Wing ({@code U01–U15})</b>:
 *     <ul>
 *       <li>{@code u01_observatory_crater_hub} — Surface Pool &amp; Drop-Shaft Entrance + Floating Sky Observatory (<b>Active Waystone #1</b>)</li>
 *       <li>{@code u06_two_story_spiral_stairwell} — 2-Story Spiral Stairwell ({@code -6m})</li>
 *       <li>{@code u07_two_story_balcony_atrium} — 2-Story Balcony Atrium (<b>Guaranteed {@code Void-Rift Shade} Spawner Room #1</b>, {@code -6m})</li>
 *       <li>{@code u14_singularity_root_heart} — Standing Root-Heart Sanctum (<b>Gated Waystone #2</b> + <b>Guaranteed {@code Void-Rift Shade} Guardian Spawner #2</b>)</li>
 *     </ul>
 *   </li>
 *   <li><b>Deep Waystone-Only Red-Void Multi-Floor Wing ({@code D01–D15})</b>:
 *     <ul>
 *       <li>{@code d01_sealed_red_void_arrival} — Deep Sealed Entrance Vault (<b>Gated Waystone #3</b>, unsealed by Waystone #2)</li>
 *       <li>{@code d06_two_story_obsidian_stairwell} — 2-Story Obsidian Spiral Stairwell ({@code -6m})</li>
 *       <li>{@code d07_two_story_red_shade_arena} — 2-Story Red-Shade Gallery Arena (<b>Guaranteed {@code Red Void-Shade} Spawner Room #1</b>, {@code -6m})</li>
 *       <li>{@code d13_corrupted_monolith_hall} — Corrupted Monolith Hall (<b>Guaranteed {@code Red Void-Shade} Spawner Room #2</b>)</li>
 *       <li>{@code d14_crimson_singularity_sanctum} — Standing Crimson-Singularity Sanctum (<b>Gated Waystone #4</b> + <b>Guaranteed {@code Red Void-Shade} Guardian Spawner #3</b>)</li>
 *     </ul>
 *   </li>
 * </ul>
 */
public class VoidGrasslandsNullObservatoryStructure extends Structure {

    public static final String ID = "void_grasslands_null_observatory";

    public static final ResourceKey<StructureTemplatePool> FLOOR1_START_POOL = ResourceKey.create(
            Registries.TEMPLATE_POOL,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_grasslands_null_observatory/observatory_crater_hub")
    );

    public static final ResourceKey<StructureTemplatePool> FLOOR2_RED_VOID_START_POOL = ResourceKey.create(
            Registries.TEMPLATE_POOL,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_grasslands_null_observatory/deep_red_void_arrival")
    );

    /**
     * Mandatory Entrance, Waystone, Stairwell, and Spawner rooms that MUST appear in every generated
     * {@code void_grasslands_null_observatory} instance.
     */
    public static final List<String> GUARANTEED_ENTRANCE_ROOMS = List.of(
            "u01_observatory_crater_hub",
            "d01_sealed_red_void_arrival"
    );

    public static final List<String> GUARANTEED_WAYSTONE_ROOMS = List.of(
            "u01_observatory_crater_hub",
            "u14_singularity_root_heart",
            "d01_sealed_red_void_arrival",
            "d14_crimson_singularity_sanctum"
    );

    public static final List<String> GUARANTEED_SPAWNER_ROOMS = List.of(
            "u07_two_story_balcony_atrium",
            "u14_singularity_root_heart",
            "d07_two_story_red_shade_arena",
            "d13_corrupted_monolith_hall",
            "d14_crimson_singularity_sanctum"
    );

    public static final List<String> ALL_GUARANTEED_ROOMS = List.of(
            "u01_observatory_crater_hub",
            "u06_two_story_spiral_stairwell",
            "u07_two_story_balcony_atrium",
            "u12_hovering_sod_chasm",
            "u13_dogleg_null_grafting_study",
            "u14_singularity_root_heart",
            "d01_sealed_red_void_arrival",
            "d06_two_story_obsidian_stairwell",
            "d07_two_story_red_shade_arena",
            "d11_broken_obsidian_skybridge",
            "d13_corrupted_monolith_hall",
            "d14_crimson_singularity_sanctum"
    );

    public static final MapCodec<VoidGrasslandsNullObservatoryStructure> CODEC =
            simpleCodec(VoidGrasslandsNullObservatoryStructure::new);

    private static final StructureType<VoidGrasslandsNullObservatoryStructure> FALLBACK_TYPE = () -> CODEC;

    public VoidGrasslandsNullObservatoryStructure(StructureSettings settings) {
        super(settings);
    }

    /**
     * Verifies that {@code pieces} contains every guaranteed Entrance room, all {@code 4} Waystone rooms
     * (each appearing exactly once so the 4-way network never overflows), and all {@code 5} Spawner rooms.
     */
    public static boolean hasAllGuaranteedRooms(List<StructurePiece> pieces) {
        if (pieces == null || pieces.isEmpty()) {
            return false;
        }
        Map<String, Integer> counts = new HashMap<>();
        for (StructurePiece piece : pieces) {
            String desc = (piece instanceof PoolElementStructurePiece poolPiece)
                    ? poolPiece.getElement().toString()
                    : piece.toString();
            for (String req : ALL_GUARANTEED_ROOMS) {
                if (desc.contains(req)) {
                    counts.merge(req, 1, Integer::sum);
                }
            }
        }
        for (String req : ALL_GUARANTEED_ROOMS) {
            if (counts.getOrDefault(req, 0) < 1) {
                return false;
            }
        }
        for (String wsRoom : GUARANTEED_WAYSTONE_ROOMS) {
            if (counts.getOrDefault(wsRoom, 0) != 1) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        return assembleGuaranteedDungeon(context);
    }

    public static Optional<GenerationStub> assembleGuaranteedDungeon(GenerationContext context) {
        var poolRegistry = context.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);
        Optional<Holder.Reference<StructureTemplatePool>> floor1PoolOpt = poolRegistry.get(FLOOR1_START_POOL);
        Optional<Holder.Reference<StructureTemplatePool>> floor2PoolOpt = poolRegistry.get(FLOOR2_RED_VOID_START_POOL);
        if (floor1PoolOpt.isEmpty() || floor2PoolOpt.isEmpty()) {
            return Optional.empty();
        }

        ChunkPos chunkPos = context.chunkPos();
        int minX = chunkPos.getMinBlockX();
        int minZ = chunkPos.getMinBlockZ();
        int surfaceY = context.chunkGenerator().getFirstFreeHeight(
                minX + 8, minZ + 8, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());

        // Require enough underground depth to keep >=22 blocks of solid rock between the deepest Upper floor
        // and the sealed Deep Red-Void Wing roof, AND >=24 blocks above world bottom for multi-floor stairwells!
        int minAllowedDeepY = context.heightAccessor().getMinY() + 24;
        int maxAllowedDeepY = surfaceY - 42;
        if (maxAllowedDeepY < minAllowedDeepY) {
            return Optional.empty();
        }
        int deepY = Mth.clamp(surfaceY - 68, minAllowedDeepY, maxAllowedDeepY);

        for (int attempt = 0; attempt < 6; attempt++) {
            long attemptSeedA = context.seed() + (long) attempt * 0x9E3779B97F4A7C15L;
            long attemptSeedB = attemptSeedA ^ 0x5BF036358E4D2A19L;

            GenerationContext upperCtx = (attempt == 0)
                    ? context
                    : new GenerationContext(
                            context.registryAccess(),
                            context.chunkGenerator(),
                            context.biomeSource(),
                            context.randomState(),
                            context.structureTemplateManager(),
                            attemptSeedA,
                            context.chunkPos(),
                            context.heightAccessor(),
                            context.validBiome()
                    );

            GenerationContext deepCtx = new GenerationContext(
                    context.registryAccess(),
                    context.chunkGenerator(),
                    context.biomeSource(),
                    context.randomState(),
                    context.structureTemplateManager(),
                    attemptSeedB,
                    context.chunkPos(),
                    context.heightAccessor(),
                    context.validBiome()
            );

            // 1. Assemble Upper Multi-Floor Wing (U01..U15: Entrance + Sky Waystone #1, 2 Upper Spawner Rooms, Gated Waystone #2)
            Optional<GenerationStub> floor1Opt = JigsawPlacement.addPieces(
                    upperCtx,
                    floor1PoolOpt.get(),
                    Optional.empty(),
                    12,
                    new BlockPos(minX, -10, minZ),
                    false,
                    Optional.of(Heightmap.Types.WORLD_SURFACE_WG),
                    new JigsawStructure.MaxDistance(112, 84),
                    PoolAliasLookup.EMPTY,
                    DimensionPadding.ZERO,
                    LiquidSettings.IGNORE_WATERLOGGING
            );
            if (floor1Opt.isEmpty()) {
                continue;
            }

            // 2. Assemble Deep Sealed Waystone-Only Red-Void Multi-Floor Wing (D01..D15: Deep Entrance/Waystone #3, 3 Red-Shade Spawner Rooms, Gated Waystone #4)
            //    Centered at minZ + 24 beneath the Upper Spine so all 4 Waystones sit comfortably within <=112m (<< 144m MAX_NETWORK_RANGE)!
            Optional<GenerationStub> floor2Opt = JigsawPlacement.addPieces(
                    deepCtx,
                    floor2PoolOpt.get(),
                    Optional.empty(),
                    12,
                    new BlockPos(minX, deepY, minZ + 24),
                    false,
                    Optional.empty(),
                    new JigsawStructure.MaxDistance(112, 84),
                    PoolAliasLookup.EMPTY,
                    DimensionPadding.ZERO,
                    LiquidSettings.IGNORE_WATERLOGGING
            );
            if (floor2Opt.isEmpty()) {
                continue;
            }

            List<StructurePiece> upperPieces = floor1Opt.get().getPiecesBuilder().build().pieces();
            List<StructurePiece> deepPieces = floor2Opt.get().getPiecesBuilder().build().pieces();
            List<StructurePiece> combined = new ArrayList<>(upperPieces.size() + deepPieces.size());
            combined.addAll(upperPieces);
            combined.addAll(deepPieces);

            if (hasAllGuaranteedRooms(combined)) {
                StructurePiecesBuilder merged = new StructurePiecesBuilder();
                for (StructurePiece piece : combined) {
                    merged.addPiece(piece);
                }
                return Optional.of(new GenerationStub(floor1Opt.get().position(), Either.right(merged)));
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
