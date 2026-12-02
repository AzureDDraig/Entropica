package ddraig.net.entropica.worldgen.structure.biome28;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.Optional;

/**
 * Programmatic 3D generator for Biome #28 ({@code 3.28 Storm-Swept Ridges}) Structure C (3 of 4):
 * {@code Cantilevered Gale-Watch Aerie} ({@code 26 x 27 x 22} span: {@code dx = -13..+12, dy = -10..+16, dz = -11..+10}).
 *
 * <p>Strictly {@code 0} keys, {@code 0} portcullises, {@code 0} censers, {@code 0} cores, and {@code 0} anchors:
 * stepped Silver-Pine &amp; Aegis-Plated Stone cliff lookout tower, jutting cantilevered glider-launch deck with
 * a glowing Zephyr Updraft Grate pad, hanging Gyro-Arc Storm-Ridge Lanterns, Simurgh roost perch, and {@code 2} chests.</p>
 */
public class CantileveredGaleWatchAeriePiece extends StructurePiece {

    private static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    private static final ResourceLocation WIND_SHEARED_FULGURITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "wind_sheared_fulgurite");
    private static final ResourceLocation CHARGED_FULGURITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "charged_fulgurite");
    private static final ResourceLocation SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_log");
    private static final ResourceLocation SILVER_PINE_PLANKS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_planks");
    private static final ResourceLocation ZEPHYR_UPDRAFT_GRATE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_updraft_grate");
    private static final ResourceLocation STORM_RIDGE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "storm_ridge_lantern");
    private static final ResourceLocation ZEPHYR_SIMURGH_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_simurgh");
    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/cantilevered_gale_watch_aerie")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;
    private boolean spawnedRoostBird;

    public CantileveredGaleWatchAeriePiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 13,
                baseY - 10,
                originZ - 11,
                originX + 12,
                baseY + 16,
                originZ + 10
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
        this.spawnedRoostBird = false;
    }

    public CantileveredGaleWatchAeriePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 13);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 10);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 11);
        this.spawnedRoostBird = tag.getBooleanOr("SpawnedRoostBird", false);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.CANTILEVERED_GALE_WATCH_AERIE_PIECE.isPresent()) {
            return ModStructures.CANTILEVERED_GALE_WATCH_AERIE_PIECE.get();
        }
        return BuiltInRegistries.STRUCTURE_PIECE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cantilevered_gale_watch_aerie_piece"))
                .orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putBoolean("SpawnedRoostBird", this.spawnedRoostBird);
    }

    public BlockPos getLodgeChestPos() {
        return new BlockPos(this.originX - 8, this.baseY + 1, this.originZ - 5);
    }

    public BlockPos getLoftChestPos() {
        return new BlockPos(this.originX - 6, this.baseY + 7, this.originZ + 2);
    }

    @Override
    public void postProcess(
            WorldGenLevel level,
            StructureManager structureManager,
            ChunkGenerator generator,
            RandomSource random,
            BoundingBox chunkBox,
            ChunkPos chunkPos,
            BlockPos pivot
    ) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState stoneBricks = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState deepslateBricks = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        BlockState spruceFence = Blocks.SPRUCE_FENCE.defaultBlockState();
        BlockState glassPane = Blocks.TINTED_GLASS.defaultBlockState();
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState();
        BlockState lightningRod = Blocks.LIGHTNING_ROD.defaultBlockState();

        BlockState aegisStone = resolveBlock(AEGIS_PLATED_STONE_ID, Blocks.DEEPSLATE_BRICKS).defaultBlockState();
        BlockState windFulgurite = resolveBlock(WIND_SHEARED_FULGURITE_ID, Blocks.TUFF).defaultBlockState();
        BlockState chargedFulgurite = resolveBlock(CHARGED_FULGURITE_ID, windFulgurite.getBlock()).defaultBlockState();
        BlockState pineLog = resolveBlock(SILVER_PINE_LOG_ID, Blocks.SPRUCE_LOG).defaultBlockState();
        BlockState pinePlanks = resolveBlock(SILVER_PINE_PLANKS_ID, Blocks.SPRUCE_PLANKS).defaultBlockState();
        BlockState updraftGrate = resolveBlock(ZEPHYR_UPDRAFT_GRATE_ID, chargedFulgurite.getBlock()).defaultBlockState();

        Block lanternBlock = resolveBlock(STORM_RIDGE_LANTERN_ID, Blocks.SOUL_LANTERN);
        BlockState standingLantern = lanternBlock.defaultBlockState().hasProperty(LanternBlock.HANGING)
                ? lanternBlock.defaultBlockState().setValue(LanternBlock.HANGING, false)
                : lanternBlock.defaultBlockState();
        BlockState hangingLantern = lanternBlock.defaultBlockState().hasProperty(LanternBlock.HANGING)
                ? lanternBlock.defaultBlockState().setValue(LanternBlock.HANGING, true)
                : lanternBlock.defaultBlockState();

        // 1. Clear Aerie Air Envelope (dy = 1..16) & Build Deep Cliff-Rooted Stone Tower Base (dx = -11..+3, dz = -8..+7, dy = -10..0)
        for (int dx = -12; dx <= 11; dx++) {
            for (int dz = -10; dz <= 9; dz++) {
                for (int dy = 1; dy <= 16; dy++) {
                    setBlockSafe(level, chunkBox, dx, dy, dz, air);
                }
            }
        }
        for (int dx = -10; dx <= 3; dx++) {
            for (int dz = -7; dz <= 6; dz++) {
                for (int dy = 0; dy >= -10; dy--) {
                    boolean edge = (dx == -10 || dx == 3 || dz == -7 || dz == 6);
                    BlockState fill = (dy == 0) ? pinePlanks
                            : (edge && dy >= -4 ? aegisStone : (dy % 3 == 0 ? stoneBricks : deepslateBricks));
                    setBlockSafe(level, chunkBox, dx, dy, dz, fill);
                }
            }
        }

        // 2. Lower Silver-Pine Mountain Lodge Hall (dx = -10..+2, dz = -7..+6, dy = 1..6)
        for (int dx = -10; dx <= 2; dx++) {
            for (int dz = -7; dz <= 6; dz++) {
                boolean wallX = (dx == -10 || dx == 2);
                boolean wallZ = (dz == -7 || dz == 6);
                if (!wallX && !wallZ) {
                    setBlockSafe(level, chunkBox, dx, 6, dz, pinePlanks);
                    continue;
                }
                // East doorway opening onto the Cantilevered Glider Deck (dx == 2, dz = -1..0) & West mountain entry (dx == -10, dz = -1..0)
                if ((dx == 2 || dx == -10) && (dz == -1 || dz == 0)) {
                    for (int dy = 4; dy <= 6; dy++) {
                        setBlockSafe(level, chunkBox, dx, dy, dz, pineLog);
                    }
                    continue;
                }
                boolean corner = wallX && wallZ;
                for (int dy = 1; dy <= 6; dy++) {
                    if (corner) {
                        setBlockSafe(level, chunkBox, dx, dy, dz, pineLog);
                    } else if (dy == 1) {
                        setBlockSafe(level, chunkBox, dx, dy, dz, aegisStone);
                    } else if (dy == 3 && ((wallZ && (dx == -6 || dx == -2)) || (wallX && (dz == -4 || dz == 3)))) {
                        setBlockSafe(level, chunkBox, dx, dy, dz, glassPane);
                    } else {
                        setBlockSafe(level, chunkBox, dx, dy, dz, pinePlanks);
                    }
                }
            }
        }

        // Lower Lodge Side Roof Eaves (covering dz = -7..-5 and dz = 4..6 outside the upper tower)
        BlockState northRoofStair = Blocks.DEEPSLATE_TILE_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, Direction.SOUTH);
        BlockState southRoofStair = Blocks.DEEPSLATE_TILE_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, Direction.NORTH);
        for (int dx = -11; dx <= 3; dx++) {
            setBlockSafe(level, chunkBox, dx, 6, -8, northRoofStair);
            setBlockSafe(level, chunkBox, dx, 7, -7, northRoofStair);
            setBlockSafe(level, chunkBox, dx, 6, 7, southRoofStair);
            setBlockSafe(level, chunkBox, dx, 7, 6, southRoofStair);
        }

        // 3. Stepped Upper Watchtower Loft (dx = -8..0, dz = -4..+3, dy = 7..12) + Steep Peak Gable Roof (dy = 12..15)
        for (int dx = -8; dx <= 0; dx++) {
            for (int dz = -4; dz <= 3; dz++) {
                boolean wallX = (dx == -8 || dx == 0);
                boolean wallZ = (dz == -4 || dz == 3);
                if (!wallX && !wallZ) {
                    continue;
                }
                boolean corner = wallX && wallZ;
                for (int dy = 7; dy <= 11; dy++) {
                    if (corner) {
                        setBlockSafe(level, chunkBox, dx, dy, dz, pineLog);
                    } else if (dy == 9 && (dz == -1 || dz == 0 || dx == -4)) {
                        setBlockSafe(level, chunkBox, dx, dy, dz, spruceFence);
                    } else {
                        setBlockSafe(level, chunkBox, dx, dy, dz, dy == 7 ? windFulgurite : pinePlanks);
                    }
                }
            }
        }
        for (int tier = 0; tier <= 3; tier++) {
            int ry = 12 + tier;
            int minZ = -5 + tier;
            int maxZ = 4 - tier;
            if (minZ > maxZ) {
                break;
            }
            for (int dx = -9; dx <= 1; dx++) {
                setBlockSafe(level, chunkBox, dx, ry, minZ, northRoofStair);
                setBlockSafe(level, chunkBox, dx, ry, maxZ, southRoofStair);
                if (dx == -8 || dx == 0) {
                    for (int gz = minZ + 1; gz <= maxZ - 1; gz++) {
                        setBlockSafe(level, chunkBox, dx, ry, gz, pinePlanks);
                    }
                }
            }
        }
        setBlockSafe(level, chunkBox, -4, 16, 0, lightningRod);

        // Internal Ladder connecting Lower Lodge (dy = 1..6) to Upper Watchtower Loft (dy = 7)
        setBlockSafe(level, chunkBox, -7, 6, -3, air);
        BlockState ladderEast = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST);
        for (int dy = 1; dy <= 7; dy++) {
            setBlockSafe(level, chunkBox, -8, dy, -3, pineLog);
            setBlockSafe(level, chunkBox, -7, dy, -3, ladderEast);
        }

        // 4. Cantilevered Glider-Launch Deck (dx = +3..+11, dz = -5..+4, dy = 0) + Angled Knee-Braces + Zephyr Updraft Grate!
        for (int dx = 3; dx <= 11; dx++) {
            for (int dz = -5; dz <= 4; dz++) {
                boolean rim = (dx == 11 || dz == -5 || dz == 4);
                boolean updraftPad = (dx == 7 || dx == 8) && (dz == -1 || dz == 0);
                if (updraftPad) {
                    setBlockSafe(level, chunkBox, dx, 0, dz, updraftGrate);
                    setBlockSafe(level, chunkBox, dx, -1, dz, chargedFulgurite);
                } else {
                    setBlockSafe(level, chunkBox, dx, 0, dz, rim ? pineLog : pinePlanks);
                }
                // Side guardrails leaving the eastern launch edge (dx == 11, dz = -2..+1) open for glider takeoffs!
                if ((dz == -5 || dz == 4) || (dx == 11 && (dz <= -3 || dz >= 2))) {
                    setBlockSafe(level, chunkBox, dx, 1, dz, spruceFence);
                }
            }
        }
        // Angled timber & Aegis knee-braces under the cantilevered deck (dz = -4 and dz = 3)
        for (int step = 1; step <= 6; step++) {
            setBlockSafe(level, chunkBox, 3 + step, -step, -4, step <= 2 ? aegisStone : pineLog);
            setBlockSafe(level, chunkBox, 3 + step, -step, 3, step <= 2 ? aegisStone : pineLog);
        }

        // 5. Hanging Eave & Under-Deck Gyro-Arc Storm-Ridge Lanterns (8 lanterns!) + Workstations + 2 Chests + Roost Simurgh
        int[][] eaveLanterns = {
                {-10, 5, -8}, {2, 5, -8}, {-10, 5, 7}, {2, 5, 7},
                {0, 11, -5}, {0, 11, 4}
        };
        for (int[] el : eaveLanterns) {
            setBlockSafe(level, chunkBox, el[0], el[1], el[2], hangingLantern);
        }
        // Suspended beacon lanterns beneath the outer corners of the cantilevered launch deck
        for (int lz : new int[]{-5, 4}) {
            setBlockSafe(level, chunkBox, 11, -1, lz, chain);
            setBlockSafe(level, chunkBox, 11, -2, lz, chain);
            setBlockSafe(level, chunkBox, 11, -3, lz, hangingLantern);
            setBlockSafe(level, chunkBox, 11, 2, lz, standingLantern);
        }

        setBlockSafe(level, chunkBox, -8, 1, 4, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        setBlockSafe(level, chunkBox, -6, 1, 4, Blocks.FLETCHING_TABLE.defaultBlockState());

        placeLootChest(level, chunkBox, random, getLodgeChestPos(), Direction.SOUTH);
        placeLootChest(level, chunkBox, random, getLoftChestPos(), Direction.NORTH);

        // Spawn 1 persistent Zephyr-Simurgh on the upper launch roost if inside chunkBox
        BlockPos roostPos = new BlockPos(this.originX + 6, this.baseY + 2, this.originZ);
        if (!this.spawnedRoostBird && chunkBox.isInside(roostPos) && level.getLevel() != null) {
            Optional<EntityType<?>> simurghOpt = BuiltInRegistries.ENTITY_TYPE.getOptional(ZEPHYR_SIMURGH_ID);
            if (simurghOpt.isPresent()) {
                Entity entity = simurghOpt.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
                if (entity instanceof Mob mob) {
                    mob.snapTo(roostPos.getX() + 0.5D, roostPos.getY(), roostPos.getZ() + 0.5D,
                            random.nextFloat() * 360.0F, 0.0F);
                    mob.setPersistenceRequired();
                    level.addFreshEntityWithPassengers(mob);
                    this.spawnedRoostBird = true;
                }
            }
        }
    }

    private void setBlockSafe(WorldGenLevel level, BoundingBox box, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (box.isInside(pos)) {
            level.setBlock(pos, state, 2);
        }
    }

    private void placeLootChest(WorldGenLevel level, BoundingBox box, RandomSource random, BlockPos pos, Direction facing) {
        if (!box.isInside(pos)) {
            return;
        }
        BlockState chestState = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing);
        level.setBlock(pos, chestState, 2);
        if (level.getBlockEntity(pos) instanceof RandomizableContainer container) {
            container.setLootTable(CHEST_LOOT, random.nextLong());
        }
    }

    private static Block resolveBlock(ResourceLocation id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }
}
