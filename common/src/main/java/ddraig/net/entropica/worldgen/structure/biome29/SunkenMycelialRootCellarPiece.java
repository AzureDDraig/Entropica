package ddraig.net.entropica.worldgen.structure.biome29;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import ddraig.net.entropica.worldgen.util.FenceConnectionHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Programmatic 3D generator for Biome #29 ({@code 3.29 Spore-Wood Alpine}) Structure D (4 of 4):
 * {@code Sunken Mycelial Root-Cellar & Fairy Circle} ({@code 26 x 26} footprint: {@code dx = -13..+12, dy = -8..+8, dz = -13..+12}).
 *
 * <p>Strictly {@code 0} keys, {@code 0} portcullises, {@code 0} censers, {@code 0} cores, and {@code 0} anchors.
 * Surface mossy Tuff &amp; Stone monolith circle with a straight North-descending {@code spore_wood_slab}
 * staircase flanked by connected {@code silver_pine_fence} guardrails into a 3-room underground apothecary cellar.</p>
 */
public class SunkenMycelialRootCellarPiece extends StructurePiece {

    private static final ResourceLocation SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_log");
    private static final ResourceLocation SILVER_PINE_PLANKS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_planks");
    private static final ResourceLocation SILVER_PINE_FENCE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_fence");
    private static final ResourceLocation SPORE_WOOD_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_wood_log");
    private static final ResourceLocation SPORE_WOOD_PLANKS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_wood_planks");
    private static final ResourceLocation SPORE_WOOD_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_wood_slab");
    private static final ResourceLocation GOLDEN_POLYPORE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "golden_spore_polypore");
    private static final ResourceLocation GOLDEN_POLYPORE_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "golden_spore_polypore_slab");
    private static final ResourceLocation MYCELIAL_TAIGA_LOAM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mycelial_taiga_loam");
    private static final ResourceLocation FROZEN_SPORE_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "frozen_spore_moss");
    private static final ResourceLocation YELLOW_SPORE_POD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "yellow_spore_pod");
    private static final ResourceLocation POTTED_YELLOW_POD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "potted_yellow_spore_pod");
    private static final ResourceLocation SPORE_BELLOWS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_bellows");
    private static final ResourceLocation SPORE_WARDEN_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_warden_lantern");
    private static final ResourceLocation OVERGROWTH_OVIS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrowth_ovis");

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/sunken_mycelial_root_cellar")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;
    private boolean spawnedOvis;

    public SunkenMycelialRootCellarPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 13,
                baseY - 8,
                originZ - 13,
                originX + 12,
                baseY + 8,
                originZ + 12
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public SunkenMycelialRootCellarPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 13);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 8);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 13);
        this.spawnedOvis = tag.getBooleanOr("SpawnedOvis", false);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.SUNKEN_MYCELIAL_ROOT_CELLAR_PIECE.isPresent()) {
            return ModStructures.SUNKEN_MYCELIAL_ROOT_CELLAR_PIECE.get();
        }
        return BuiltInRegistries.STRUCTURE_PIECE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sunken_mycelial_root_cellar_piece"))
                .orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putBoolean("SpawnedOvis", this.spawnedOvis);
    }

    public BlockPos getWestNurseryChestPos() {
        return new BlockPos(this.originX - 8, this.baseY - 5, this.originZ - 6);
    }

    public BlockPos getEastVaultChestPos() {
        return new BlockPos(this.originX + 8, this.baseY - 5, this.originZ - 6);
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
        Block silverPineLog = resolveBlock(SILVER_PINE_LOG_ID, Blocks.SPRUCE_LOG);
        Block silverPinePlanks = resolveBlock(SILVER_PINE_PLANKS_ID, Blocks.SPRUCE_PLANKS);
        Block silverPineFence = resolveBlock(SILVER_PINE_FENCE_ID, Blocks.SPRUCE_FENCE);
        Block sporeWoodLog = resolveBlock(SPORE_WOOD_LOG_ID, Blocks.OAK_LOG);
        Block sporeWoodPlanks = resolveBlock(SPORE_WOOD_PLANKS_ID, Blocks.OAK_PLANKS);
        Block sporeWoodSlab = resolveBlock(SPORE_WOOD_SLAB_ID, Blocks.OAK_SLAB);
        Block polypore = resolveBlock(GOLDEN_POLYPORE_ID, sporeWoodPlanks);
        Block polyporeSlab = resolveBlock(GOLDEN_POLYPORE_SLAB_ID, sporeWoodSlab);
        Block taigaLoam = resolveBlock(MYCELIAL_TAIGA_LOAM_ID, Blocks.PODZOL);
        Block sporeMoss = resolveBlock(FROZEN_SPORE_MOSS_ID, Blocks.MOSS_BLOCK);
        Block yellowPod = resolveBlock(YELLOW_SPORE_POD_ID, Blocks.BROWN_MUSHROOM);
        Block pottedPod = resolveBlock(POTTED_YELLOW_POD_ID, Blocks.POTTED_BROWN_MUSHROOM);
        Block sporeBellows = resolveBlock(SPORE_BELLOWS_ID, Blocks.COMPOSTER);
        Block lanternBlock = resolveBlock(SPORE_WARDEN_LANTERN_ID, Blocks.LANTERN);

        BlockState pineLogY = silverPineLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState sporeLogX = sporeWoodLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
        BlockState bottomSporeSlab = sporeWoodSlab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        BlockState topSporeSlab = sporeWoodSlab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
        BlockState bottomPolyporeSlab = polyporeSlab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        BlockState standingLantern = lanternBlock.defaultBlockState()
                .setValue(LanternBlock.HANGING, false)
                .setValue(LanternBlock.WATERLOGGED, false);
        BlockState hangingLantern = lanternBlock.defaultBlockState()
                .setValue(LanternBlock.HANGING, true)
                .setValue(LanternBlock.WATERLOGGED, false);

        // 1. Solid subterranean stone/loam envelope & clear surface fairy-circle clearing
        for (int dz = -12; dz <= 11; dz++) {
            for (int dx = -12; dx <= 11; dx++) {
                for (int dy = 1; dy <= 7; dy++) {
                    setBlockSafe(level, chunkBox, dx, dy, dz, Blocks.AIR.defaultBlockState());
                }
                for (int dy = -8; dy <= -1; dy++) {
                    setBlockSafe(level, chunkBox, dx, dy, dz,
                            dy <= -7 ? Blocks.TUFF.defaultBlockState() : Blocks.MOSSY_COBBLESTONE.defaultBlockState());
                }
                double r = Math.hypot(dx + 0.5D, dz + 0.5D);
                if (r >= 6.8D && r <= 9.6D) {
                    setBlockSafe(level, chunkBox, dx, 0, dz, sporeMoss.defaultBlockState());
                    if (((dx * 3 + dz * 7) & 3) == 0 && Math.abs(dx) > 2) {
                        setBlockSafe(level, chunkBox, dx, 1, dz, yellowPod.defaultBlockState());
                    }
                } else {
                    setBlockSafe(level, chunkBox, dx, 0, dz,
                            ((dx + dz) & 1) == 0 ? taigaLoam.defaultBlockState() : Blocks.PODZOL.defaultBlockState());
                }
            }
        }

        // 2. Surface Ring of 8 Mossy Tuff & Stone Monoliths Overgrown with Golden Spore-Polypores
        int[][] monoliths = {
                {-8, -4, 4}, {-5, -8, 5}, {4, -8, 5}, {8, -4, 4},
                {8, 4, 4}, {5, 8, 5}, {-5, 8, 5}, {-8, 4, 4}
        };
        for (int[] m : monoliths) {
            int mx = m[0], mz = m[1], mh = m[2];
            for (int dy = 0; dy <= mh; dy++) {
                for (int oz = 0; oz <= (dy < 2 ? 1 : 0); oz++) {
                    for (int ox = 0; ox <= (dy < 3 ? 1 : 0); ox++) {
                        BlockState st = (dy + ox + oz) % 3 == 0 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState()
                                : ((dy % 2 == 0) ? Blocks.TUFF.defaultBlockState() : Blocks.STONE.defaultBlockState());
                        setBlockSafe(level, chunkBox, mx + ox, dy, mz + oz, st);
                    }
                }
            }
            setBlockSafe(level, chunkBox, mx, mh + 1, mz, polypore.defaultBlockState());
            setBlockSafe(level, chunkBox, mx + 1, mh, mz, bottomPolyporeSlab);
        }
        // Twin surface entry lanterns flanking the stair head
        setBlockSafe(level, chunkBox, -2, 1, 9, pineLogY);
        setBlockSafe(level, chunkBox, -2, 2, 9, standingLantern);
        setBlockSafe(level, chunkBox, 2, 1, 9, pineLogY);
        setBlockSafe(level, chunkBox, 2, 2, 9, standingLantern);

        // 3. 3-Room Subterranean Spore-Wood Apothecary Cellar (dy = -6 floor, dy = -5..-2 rooms, dy = -1 ceiling)
        //    - Central Atrium: dx = -4..+4, dz = -9..-1
        //    - West Culture Nursery: dx = -10..-5, dz = -8..-2
        //    - East Herbalist Vault: dx = +5..+10, dz = -8..-2
        carveCellarRoom(level, chunkBox, -4, 4, -9, -1, sporeWoodPlanks, silverPinePlanks, pineLogY, polypore);
        carveCellarRoom(level, chunkBox, -10, -5, -8, -2, sporeWoodPlanks, silverPinePlanks, pineLogY, polypore);
        carveCellarRoom(level, chunkBox, 5, 10, -8, -2, sporeWoodPlanks, silverPinePlanks, pineLogY, polypore);

        // Open timber doorways connecting Central Atrium <-> West Nursery & East Vault (dz = -6..-4, dy = -5..-3)
        for (int dz = -6; dz <= -4; dz++) {
            for (int dy = -5; dy <= -3; dy++) {
                setBlockSafe(level, chunkBox, -4, dy, dz, Blocks.AIR.defaultBlockState());
                setBlockSafe(level, chunkBox, -5, dy, dz, Blocks.AIR.defaultBlockState());
                setBlockSafe(level, chunkBox, 4, dy, dz, Blocks.AIR.defaultBlockState());
                setBlockSafe(level, chunkBox, 5, dy, dz, Blocks.AIR.defaultBlockState());
            }
        }

        // 4. STRAIGHT SLAB STAIRWELL DESCENT (dx = -1..+1, dz = +8 down to 0, dy = 0 down to -5)
        //    Flanked on dx = -2 and dx = +2 (dz = 0..+8) by continuous connected silver_pine_fence guardrails!
        int[][] descentSteps = {
                {8, 0, 0}, {7, -1, 1}, {6, -1, 0}, {5, -2, 1}, {4, -2, 0},
                {3, -3, 1}, {2, -3, 0}, {1, -4, 1}, {0, -4, 0}, {-1, -5, 1}
        };
        for (int[] ds : descentSteps) {
            int sz = ds[0];
            int sy = ds[1];
            BlockState stepSlab = ds[2] == 0 ? bottomSporeSlab : topSporeSlab;
            // Side retaining walls of Mossy Cobblestone / Tuff
            for (int wy = sy; wy <= 0; wy++) {
                setBlockSafe(level, chunkBox, -2, wy, sz, Blocks.MOSSY_COBBLESTONE.defaultBlockState());
                setBlockSafe(level, chunkBox, 2, wy, sz, Blocks.MOSSY_COBBLESTONE.defaultBlockState());
            }
            // Surface connected fence guardrails around the open stairwell trench (dz = 0..8)
            if (sz >= 0) {
                setBlockSafe(level, chunkBox, -2, 1, sz, silverPineFence.defaultBlockState());
                setBlockSafe(level, chunkBox, 2, 1, sz, silverPineFence.defaultBlockState());
            }
            for (int sx = -1; sx <= 1; sx++) {
                setBlockSafe(level, chunkBox, sx, sy - 1, sz, Blocks.TUFF.defaultBlockState());
                setBlockSafe(level, chunkBox, sx, sy, sz, stepSlab);
                for (int clearY = sy + 1; clearY <= Math.max(2, sy + 4); clearY++) {
                    if (sz >= 0 || clearY <= -2) {
                        setBlockSafe(level, chunkBox, sx, clearY, sz, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        // Connect North end of surface stairwell fence rail across dx = -2..+2 at dz = 0 + Spore-Wood lintel
        for (int sx = -2; sx <= 2; sx++) {
            setBlockSafe(level, chunkBox, sx, 0, -1, sporeLogX);
            setBlockSafe(level, chunkBox, sx, 1, 0, silverPineFence.defaultBlockState());
        }

        // 5. Furnishings, Culture Beds, 6 Spore-Warden Lanterns & 2 Cellar Chests
        // Central Atrium furnishings
        setBlockSafe(level, chunkBox, 0, -2, -5, hangingLantern);
        setBlockSafe(level, chunkBox, 0, -2, -8, hangingLantern);
        setBlockSafe(level, chunkBox, -2, -5, -8, Blocks.BREWING_STAND.defaultBlockState());
        setBlockSafe(level, chunkBox, 2, -5, -8, pottedPod.defaultBlockState());

        // West Culture Nursery beds
        for (int dz = -6; dz <= -4; dz++) {
            setBlockSafe(level, chunkBox, -9, -6, dz, taigaLoam.defaultBlockState());
            setBlockSafe(level, chunkBox, -8, -6, dz, sporeMoss.defaultBlockState());
            setBlockSafe(level, chunkBox, -9, -5, dz, yellowPod.defaultBlockState());
        }
        setBlockSafe(level, chunkBox, -7, -5, -3, sporeBellows.defaultBlockState());
        setBlockSafe(level, chunkBox, -7, -2, -5, hangingLantern);

        // East Herbalist Vault
        setBlockSafe(level, chunkBox, 9, -5, -4, Blocks.BARREL.defaultBlockState());
        setBlockSafe(level, chunkBox, 9, -5, -3, Blocks.CRAFTING_TABLE.defaultBlockState());
        setBlockSafe(level, chunkBox, 9, -4, -4, Blocks.BOOKSHELF.defaultBlockState());
        setBlockSafe(level, chunkBox, 7, -2, -5, hangingLantern);

        placeLootChest(level, chunkBox, random, getWestNurseryChestPos(), Direction.SOUTH);
        placeLootChest(level, chunkBox, random, getEastVaultChestPos(), Direction.SOUTH);

        // 6. Connect ALL fences around the sunken stairwell trench!
        FenceConnectionHelper.connectFencesInBox(level, MycologistTimberLonghousePiece.intersectBox(this.boundingBox, chunkBox));

        // 7. Spawn 1 peaceful Overgrowth Ovis grazing inside the surface Fairy Circle
        BlockPos ovisPos = new BlockPos(this.originX - 4, this.baseY + 1, this.originZ + 3);
        if (!this.spawnedOvis && chunkBox.isInside(ovisPos)) {
            this.spawnedOvis = true;
            MycologistTimberLonghousePiece.spawnResidentMob(level, ovisPos, OVERGROWTH_OVIS_ID);
        }
    }

    private void carveCellarRoom(
            WorldGenLevel level, BoundingBox box,
            int minX, int maxX, int minZ, int maxZ,
            Block sporePlanks, Block pinePlanks, BlockState pineLogY, Block polypore) {
        for (int dz = minZ; dz <= maxZ; dz++) {
            for (int dx = minX; dx <= maxX; dx++) {
                boolean wall = (dx == minX || dx == maxX || dz == minZ || dz == maxZ);
                boolean corner = (dx == minX || dx == maxX) && (dz == minZ || dz == maxZ);
                setBlockSafe(level, box, dx, -6, dz,
                        (dx + dz) % 2 == 0 ? sporePlanks.defaultBlockState() : pinePlanks.defaultBlockState());
                setBlockSafe(level, box, dx, -1, dz,
                        (dx == (minX + maxX) / 2 && dz == (minZ + maxZ) / 2)
                                ? polypore.defaultBlockState()
                                : sporePlanks.defaultBlockState());
                for (int dy = -5; dy <= -2; dy++) {
                    if (corner) {
                        setBlockSafe(level, box, dx, dy, dz, pineLogY);
                    } else if (wall) {
                        setBlockSafe(level, box, dx, dy, dz, pinePlanks.defaultBlockState());
                    } else {
                        setBlockSafe(level, box, dx, dy, dz, Blocks.AIR.defaultBlockState());
                    }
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
