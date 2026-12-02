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
import net.minecraft.world.level.block.LadderBlock;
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
 * Programmatic 3D generator for Biome #29 ({@code 3.29 Spore-Wood Alpine}) Structure C (3 of 4):
 * {@code Cliffside Canopy Spore-Walk} ({@code 30 x 24} footprint: {@code dx = -15..+14, dy = -6..+19, dz = -12..+11}).
 *
 * <p>Strictly {@code 0} keys, {@code 0} portcullises, {@code 0} censers, {@code 0} cores, and {@code 0} anchors.
 * Every canopy bridge is strictly axis-aligned (East-West or North-South) with square 90-degree turn landings,
 * half-block {@code SlabType.BOTTOM / TOP} steps, and connected fence guardrails via {@link FenceConnectionHelper}.</p>
 */
public class CliffsideCanopySporeWalkPiece extends StructurePiece {

    private static final ResourceLocation SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_log");
    private static final ResourceLocation SILVER_PINE_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_leaves");
    private static final ResourceLocation SILVER_PINE_FENCE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_fence");
    private static final ResourceLocation SPORE_WOOD_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_wood_log");
    private static final ResourceLocation SPORE_WOOD_PLANKS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_wood_planks");
    private static final ResourceLocation SPORE_WOOD_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_wood_slab");
    private static final ResourceLocation SPORE_WOOD_FENCE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_wood_fence");
    private static final ResourceLocation GOLDEN_POLYPORE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "golden_spore_polypore");
    private static final ResourceLocation GOLDEN_POLYPORE_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "golden_spore_polypore_slab");
    private static final ResourceLocation MYCELIAL_TAIGA_LOAM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mycelial_taiga_loam");
    private static final ResourceLocation GOLDEN_PINE_BEARD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "golden_pine_beard");
    private static final ResourceLocation SPORE_WARDEN_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_warden_lantern");
    private static final ResourceLocation ARCTIC_LYNX_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "arctic_lynx");

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/cliffside_canopy_spore_walk")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;
    private boolean spawnedLynx;

    public CliffsideCanopySporeWalkPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 15,
                baseY - 6,
                originZ - 12,
                originX + 14,
                baseY + 19,
                originZ + 11
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public CliffsideCanopySporeWalkPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 15);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 6);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 12);
        this.spawnedLynx = tag.getBooleanOr("SpawnedLynx", false);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.CLIFFSIDE_CANOPY_SPORE_WALK_PIECE.isPresent()) {
            return ModStructures.CLIFFSIDE_CANOPY_SPORE_WALK_PIECE.get();
        }
        return BuiltInRegistries.STRUCTURE_PIECE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cliffside_canopy_spore_walk_piece"))
                .orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putBoolean("SpawnedLynx", this.spawnedLynx);
    }

    public BlockPos getCenterShelterChestPos() {
        return new BlockPos(this.originX + 2, this.baseY + 8, this.originZ - 5);
    }

    public BlockPos getEastLookoutChestPos() {
        return new BlockPos(this.originX + 10, this.baseY + 9, this.originZ + 6);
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
        Block silverPineLeaves = resolveBlock(SILVER_PINE_LEAVES_ID, Blocks.SPRUCE_LEAVES);
        Block silverPineFence = resolveBlock(SILVER_PINE_FENCE_ID, Blocks.SPRUCE_FENCE);
        Block sporeWoodLog = resolveBlock(SPORE_WOOD_LOG_ID, Blocks.OAK_LOG);
        Block sporeWoodPlanks = resolveBlock(SPORE_WOOD_PLANKS_ID, Blocks.OAK_PLANKS);
        Block sporeWoodSlab = resolveBlock(SPORE_WOOD_SLAB_ID, Blocks.OAK_SLAB);
        Block sporeWoodFence = resolveBlock(SPORE_WOOD_FENCE_ID, Blocks.OAK_FENCE);
        Block polypore = resolveBlock(GOLDEN_POLYPORE_ID, sporeWoodPlanks);
        Block polyporeSlab = resolveBlock(GOLDEN_POLYPORE_SLAB_ID, sporeWoodSlab);
        Block taigaLoam = resolveBlock(MYCELIAL_TAIGA_LOAM_ID, Blocks.PODZOL);
        Block pineBeard = resolveBlock(GOLDEN_PINE_BEARD_ID, Blocks.AIR);
        Block lanternBlock = resolveBlock(SPORE_WARDEN_LANTERN_ID, Blocks.LANTERN);

        BlockState pineLogY = silverPineLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState sporeLogY = sporeWoodLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState bottomSporeSlab = sporeWoodSlab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        BlockState topSporeSlab = sporeWoodSlab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
        BlockState bottomPolyporeSlab = polyporeSlab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        BlockState topPolyporeSlab = polyporeSlab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
        BlockState standingLantern = lanternBlock.defaultBlockState()
                .setValue(LanternBlock.HANGING, false)
                .setValue(LanternBlock.WATERLOGGED, false);
        BlockState hangingLantern = lanternBlock.defaultBlockState()
                .setValue(LanternBlock.HANGING, true)
                .setValue(LanternBlock.WATERLOGGED, false);

        // 1. Clear air volume & build grounded forest floor + North natural Stone/Tuff cliff shoulder (0 bricks!)
        for (int dz = -11; dz <= 10; dz++) {
            for (int dx = -14; dx <= 13; dx++) {
                for (int dy = 1; dy <= 18; dy++) {
                    setBlockSafe(level, chunkBox, dx, dy, dz, Blocks.AIR.defaultBlockState());
                }
                for (int dy = -6; dy <= -1; dy++) {
                    setBlockSafe(level, chunkBox, dx, dy, dz,
                            dz <= -6 ? Blocks.STONE.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState());
                }
                setBlockSafe(level, chunkBox, dx, 0, dz,
                        dz <= -7 ? Blocks.TUFF.defaultBlockState()
                                : (((dx + dz) & 3) == 0 ? taigaLoam.defaultBlockState() : Blocks.PODZOL.defaultBlockState()));
            }
        }
        // Natural rock cliff shoulder along North edge (dz = -11..-7, dx = -13..+6) w/ Golden Spore-Polypore brackets
        for (int dz = -11; dz <= -7; dz++) {
            int maxCliffY = 6 + (-7 - dz) * 2;
            for (int dx = -13; dx <= 6; dx++) {
                int drop = Math.abs(dx + 3) / 5;
                int topY = Math.max(2, maxCliffY - drop);
                for (int dy = 1; dy <= topY; dy++) {
                    BlockState rock = (dx + dy + dz) % 3 == 0 ? Blocks.ANDESITE.defaultBlockState()
                            : ((dx + dy) % 2 == 0 ? Blocks.TUFF.defaultBlockState() : Blocks.STONE.defaultBlockState());
                    setBlockSafe(level, chunkBox, dx, dy, dz, rock);
                }
            }
        }
        // Decorative cliff polypore shelves under Platform #1 & #2
        for (int dx = -6; dx <= -4; dx++) {
            setBlockSafe(level, chunkBox, dx, 3, -6, topPolyporeSlab);
            setBlockSafe(level, chunkBox, dx, 3, -5, bottomPolyporeSlab);
        }

        // 2. Three Ancient Silver-Pine Trunks & Snow-Dusted Conifer Crowns
        buildAncientConifer(level, chunkBox, -9, -3, 16, pineLogY, silverPineLeaves, pineBeard);
        buildAncientConifer(level, chunkBox, 0, -3, 17, pineLogY, silverPineLeaves, pineBeard);
        buildAncientConifer(level, chunkBox, 8, 4, 17, pineLogY, silverPineLeaves, pineBeard);

        // 3. Straight Ground-to-Canopy Slab Ramp on South-West side into Platform #1 (dx = -10..-8, dz = +9..+1)
        //    9 straight steps along -Z rising cleanly from dy=1 BOTTOM to dy=5 platform!
        int[][] entryRamp = {
                {9, 1, 0}, {8, 1, 1}, {7, 2, 0}, {6, 2, 1},
                {5, 3, 0}, {4, 3, 1}, {3, 4, 0}, {2, 4, 1}, {1, 5, 0}
        };
        for (int[] step : entryRamp) {
            int rz = step[0];
            int ry = step[1];
            BlockState slab = step[2] == 0 ? bottomPolyporeSlab : topPolyporeSlab;
            setBlockSafe(level, chunkBox, -10, ry, rz, slab);
            setBlockSafe(level, chunkBox, -9, ry, rz, slab);
            // Side fence support posts at ends & midpoint
            if (rz == 9 || rz == 5 || rz == 1) {
                for (int py = 1; py <= ry + 1; py++) {
                    setBlockSafe(level, chunkBox, -11, py, rz, silverPineFence.defaultBlockState());
                    setBlockSafe(level, chunkBox, -8, py, rz, silverPineFence.defaultBlockState());
                }
            }
        }

        // 4. Platform #1 (West Tree Deck: dx = -12..-6, dz = -6..0, floor at dy = 5)
        buildTreePlatform(level, chunkBox, -12, -6, -6, 0, 5,
                sporeWoodPlanks, sporeLogY, sporeWoodFence, hangingLantern,
                false, true, true, false); // open South for entry ramp (-10..-9) & East for Bridge #1 (-4..-2)
        // Clear exact South ramp opening (-10..-9, dz=0) & East bridge opening (dx=-6, dz=-4..-2)
        setBlockSafe(level, chunkBox, -10, 6, 0, Blocks.AIR.defaultBlockState());
        setBlockSafe(level, chunkBox, -9, 6, 0, Blocks.AIR.defaultBlockState());
        for (int dz = -4; dz <= -2; dz++) {
            setBlockSafe(level, chunkBox, -6, 6, dz, Blocks.AIR.defaultBlockState());
        }

        // 5. STRAIGHT EAST-WEST BRIDGE #1 (dx = -5..-4, dz = -4..-2) rising dy=5 -> dy=7 via slabs!
        for (int dz = -4; dz <= -2; dz++) {
            setBlockSafe(level, chunkBox, -5, 6, dz, bottomSporeSlab);
            setBlockSafe(level, chunkBox, -4, 6, dz, topSporeSlab);
        }
        for (int dx = -5; dx <= -4; dx++) {
            setBlockSafe(level, chunkBox, dx, 7, -5, sporeWoodFence.defaultBlockState());
            setBlockSafe(level, chunkBox, dx, 7, -1, sporeWoodFence.defaultBlockState());
        }

        // 6. Platform #2 (Center Shelter Deck: dx = -3..+3, dz = -6..0, floor at dy = 7 + roof at dy = 11)
        buildTreePlatform(level, chunkBox, -3, 3, -6, 0, 7,
                sporeWoodPlanks, sporeLogY, sporeWoodFence, hangingLantern,
                true, true, false, false);
        for (int dz = -4; dz <= -2; dz++) {
            setBlockSafe(level, chunkBox, -3, 8, dz, Blocks.AIR.defaultBlockState());
            setBlockSafe(level, chunkBox, 3, 8, dz, Blocks.AIR.defaultBlockState());
        }
        // Shelter roof over Platform #2 (dy = 11)
        for (int dz = -6; dz <= 0; dz++) {
            for (int dx = -3; dx <= 3; dx++) {
                if (Math.abs(dx) <= 1 && Math.abs(dz + 3) <= 1) continue; // trunk core
                setBlockSafe(level, chunkBox, dx, 11, dz, bottomPolyporeSlab);
            }
        }
        int[][] p2Corners = {{-3, -6}, {3, -6}, {-3, 0}, {3, 0}};
        for (int[] c : p2Corners) {
            for (int dy = 8; dy <= 10; dy++) {
                setBlockSafe(level, chunkBox, c[0], dy, c[1], sporeWoodFence.defaultBlockState());
            }
        }
        setBlockSafe(level, chunkBox, -2, 8, -5, Blocks.CRAFTING_TABLE.defaultBlockState());

        // 7. STRAIGHT EAST-WEST BRIDGE #2 (dx = +4..+6, dz = -4..-2, flat at dy = 7) + 90-DEGREE SQUARE TURN LANDING!
        for (int dx = 4; dx <= 6; dx++) {
            for (int dz = -4; dz <= -2; dz++) {
                setBlockSafe(level, chunkBox, dx, 7, dz, topSporeSlab);
            }
            setBlockSafe(level, chunkBox, dx, 8, -5, sporeWoodFence.defaultBlockState());
            setBlockSafe(level, chunkBox, dx, 8, -1, sporeWoodFence.defaultBlockState());
        }
        // Square 90-degree NE Turn Landing (dx = +7..+9, dz = -4..-2, floor at dy = 7) supported on a Spore-Wood pillar
        for (int dy = 1; dy <= 7; dy++) {
            setBlockSafe(level, chunkBox, 8, dy, -3, sporeLogY);
        }
        for (int dz = -4; dz <= -2; dz++) {
            for (int dx = 7; dx <= 9; dx++) {
                setBlockSafe(level, chunkBox, dx, 7, dz, sporeWoodPlanks.defaultBlockState());
            }
        }
        // Outer North & East fence rails on the 90-degree turn landing (open West to Bridge #2 & open South to Bridge #3)
        for (int dx = 7; dx <= 10; dx++) {
            setBlockSafe(level, chunkBox, dx, 8, -5, sporeWoodFence.defaultBlockState());
        }
        for (int dz = -5; dz <= -1; dz++) {
            setBlockSafe(level, chunkBox, 10, 8, dz, sporeWoodFence.defaultBlockState());
        }
        setBlockSafe(level, chunkBox, 10, 9, -5, standingLantern);

        // 8. STRAIGHT NORTH-SOUTH BRIDGE #3 (dx = +7..+9, dz = -1..0) rising dy=7 -> dy=8 into Platform #3!
        for (int dx = 7; dx <= 9; dx++) {
            setBlockSafe(level, chunkBox, dx, 8, -1, bottomSporeSlab);
            setBlockSafe(level, chunkBox, dx, 8, 0, topSporeSlab);
        }
        for (int dz = -1; dz <= 0; dz++) {
            setBlockSafe(level, chunkBox, 6, 9, dz, sporeWoodFence.defaultBlockState());
            setBlockSafe(level, chunkBox, 10, 9, dz, sporeWoodFence.defaultBlockState());
        }

        // 9. Platform #3 (South-East Double-Deck Overlook: lower deck dy = 4, upper deck dy = 8, dx = +5..+11, dz = +1..+7)
        buildTreePlatform(level, chunkBox, 5, 11, 1, 7, 4,
                sporeWoodPlanks, sporeLogY, sporeWoodFence, hangingLantern,
                false, false, false, false);
        buildTreePlatform(level, chunkBox, 5, 11, 1, 7, 8,
                sporeWoodPlanks, sporeLogY, sporeWoodFence, hangingLantern,
                false, false, false, true);
        // Open North rail of Platform #3 (dx = 7..9, dz = 1) for Bridge #3 arrival + trunk ladder between dy=1..8
        for (int dx = 7; dx <= 9; dx++) {
            setBlockSafe(level, chunkBox, dx, 9, 1, Blocks.AIR.defaultBlockState());
        }
        for (int dy = 1; dy <= 8; dy++) {
            setBlockSafe(level, chunkBox, 6, dy, 4,
                    Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST));
        }
        setBlockSafe(level, chunkBox, 5, 9, 7, standingLantern);
        setBlockSafe(level, chunkBox, 11, 9, 7, standingLantern);

        // 10. Place 2 Canopy Chests & connect ALL fences across every platform, turn landing & straight bridge!
        placeLootChest(level, chunkBox, random, getCenterShelterChestPos(), Direction.SOUTH);
        placeLootChest(level, chunkBox, random, getEastLookoutChestPos(), Direction.NORTH);

        FenceConnectionHelper.connectFencesInBox(level, MycologistTimberLonghousePiece.intersectBox(this.boundingBox, chunkBox));

        // 11. Spawn 1 peaceful Arctic Lynx on Platform #1
        BlockPos lynxPos = new BlockPos(this.originX - 11, this.baseY + 6, this.originZ - 4);
        if (!this.spawnedLynx && chunkBox.isInside(lynxPos)) {
            this.spawnedLynx = true;
            MycologistTimberLonghousePiece.spawnResidentMob(level, lynxPos, ARCTIC_LYNX_ID);
        }
    }

    private void buildAncientConifer(
            WorldGenLevel level, BoundingBox box, int cx, int cz, int height,
            BlockState pineLogY, Block leaves, Block pineBeard) {
        for (int dy = 0; dy <= height; dy++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dx = -1; dx <= 1; dx++) {
                    if (dy > height - 3 && Math.abs(dx) == 1 && Math.abs(dz) == 1) continue;
                    setBlockSafe(level, box, cx + dx, dy, cz + dz, pineLogY);
                }
            }
        }
        for (int dy = height - 3; dy <= height + 2; dy++) {
            int rad = Math.max(1, 4 - Math.max(0, dy - (height - 1)));
            for (int dz = -rad; dz <= rad; dz++) {
                for (int dx = -rad; dx <= rad; dx++) {
                    if (Math.abs(dx) + Math.abs(dz) <= rad + 1) {
                        if (dy <= height && Math.abs(dx) <= 1 && Math.abs(dz) <= 1) continue;
                        setBlockSafe(level, box, cx + dx, dy, cz + dz, leaves.defaultBlockState());
                        if (dy == height - 3 && !pineBeard.defaultBlockState().isAir() && ((dx + dz) & 1) == 0) {
                            setBlockSafe(level, box, cx + dx, dy - 1, cz + dz, pineBeard.defaultBlockState());
                        }
                    }
                }
            }
        }
    }

    private void buildTreePlatform(
            WorldGenLevel level, BoundingBox box,
            int minX, int maxX, int minZ, int maxZ, int floorY,
            Block planks, BlockState cornerLog, Block fence, BlockState hangingLantern,
            boolean openWest, boolean openEast, boolean openSouth, boolean openNorth) {
        int midX = (minX + maxX) / 2;
        int midZ = (minZ + maxZ) / 2;
        for (int dz = minZ; dz <= maxZ; dz++) {
            for (int dx = minX; dx <= maxX; dx++) {
                if (Math.abs(dx - midX) <= 1 && Math.abs(dz - midZ) <= 1) continue; // 3x3 tree trunk
                boolean corner = (dx == minX || dx == maxX) && (dz == minZ || dz == maxZ);
                setBlockSafe(level, box, dx, floorY, dz, corner ? cornerLog : planks.defaultBlockState());

                boolean edge = (dx == minX || dx == maxX || dz == minZ || dz == maxZ);
                if (edge) {
                    setBlockSafe(level, box, dx, floorY + 1, dz, fence.defaultBlockState());
                }
            }
        }
        // Hanging lanterns under the 4 corners of each platform
        setBlockSafe(level, box, minX, floorY - 1, minZ, hangingLantern);
        setBlockSafe(level, box, maxX, floorY - 1, maxZ, hangingLantern);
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
