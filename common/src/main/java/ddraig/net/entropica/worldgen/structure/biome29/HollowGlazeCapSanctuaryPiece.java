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
 * Programmatic 3D generator for Biome #29 ({@code 3.29 Spore-Wood Alpine}) Structure B (2 of 4):
 * {@code Hollow Giant Glaze-Cap Sanctuary} ({@code 28 x 28} footprint: {@code dx = -14..+13, dy = -6..+22, dz = -14..+13}).
 *
 * <p>Strictly {@code 0} keys, {@code 0} portcullises, {@code 0} censers, {@code 0} cores, and {@code 0} anchors.
 * Exterior fungal climb uses strictly straight axis-aligned shelf runs, 90-degree square landings, and
 * {@code golden_spore_polypore_slab} half-block steps ({@code BOTTOM -> TOP}) with connected fence railings.</p>
 */
public class HollowGlazeCapSanctuaryPiece extends StructurePiece {

    private static final ResourceLocation SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_log");
    private static final ResourceLocation SILVER_PINE_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_leaves");
    private static final ResourceLocation SPORE_WOOD_PLANKS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_wood_planks");
    private static final ResourceLocation SPORE_WOOD_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_wood_slab");
    private static final ResourceLocation SPORE_WOOD_FENCE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_wood_fence");
    private static final ResourceLocation GLAZE_CAP_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "glaze_cap_mushroom_block");
    private static final ResourceLocation GOLDEN_POLYPORE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "golden_spore_polypore");
    private static final ResourceLocation GOLDEN_POLYPORE_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "golden_spore_polypore_slab");
    private static final ResourceLocation MYCELIAL_TAIGA_LOAM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mycelial_taiga_loam");
    private static final ResourceLocation FROZEN_SPORE_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "frozen_spore_moss");
    private static final ResourceLocation SPORE_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_glass");
    private static final ResourceLocation YELLOW_SPORE_POD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "yellow_spore_pod");
    private static final ResourceLocation SPORE_BELLOWS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_bellows");
    private static final ResourceLocation SPORE_WARDEN_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_warden_lantern");
    private static final ResourceLocation SPORE_DRIFTER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_drifter");

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/hollow_glaze_cap_sanctuary")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;
    private boolean spawnedDrifter;

    public HollowGlazeCapSanctuaryPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 14,
                baseY - 6,
                originZ - 14,
                originX + 13,
                baseY + 22,
                originZ + 13
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public HollowGlazeCapSanctuaryPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 14);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 6);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 14);
        this.spawnedDrifter = tag.getBooleanOr("SpawnedDrifter", false);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.HOLLOW_GLAZE_CAP_SANCTUARY_PIECE.isPresent()) {
            return ModStructures.HOLLOW_GLAZE_CAP_SANCTUARY_PIECE.get();
        }
        return BuiltInRegistries.STRUCTURE_PIECE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "hollow_glaze_cap_sanctuary_piece"))
                .orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putBoolean("SpawnedDrifter", this.spawnedDrifter);
    }

    public BlockPos getGroundChestPos() {
        return new BlockPos(this.originX + 4, this.baseY + 1, this.originZ + 3);
    }

    public BlockPos getMidLoftChestPos() {
        return new BlockPos(this.originX + 4, this.baseY + 7, this.originZ + 3);
    }

    public BlockPos getCrownSanctumChestPos() {
        return new BlockPos(this.originX + 2, this.baseY + 13, this.originZ);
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
        Block sporeWoodPlanks = resolveBlock(SPORE_WOOD_PLANKS_ID, Blocks.OAK_PLANKS);
        Block sporeWoodSlab = resolveBlock(SPORE_WOOD_SLAB_ID, Blocks.OAK_SLAB);
        Block sporeWoodFence = resolveBlock(SPORE_WOOD_FENCE_ID, Blocks.OAK_FENCE);
        Block glazeCap = resolveBlock(GLAZE_CAP_BLOCK_ID, Blocks.RED_MUSHROOM_BLOCK);
        Block polypore = resolveBlock(GOLDEN_POLYPORE_ID, glazeCap);
        Block polyporeSlab = resolveBlock(GOLDEN_POLYPORE_SLAB_ID, sporeWoodSlab);
        Block taigaLoam = resolveBlock(MYCELIAL_TAIGA_LOAM_ID, Blocks.PODZOL);
        Block sporeMoss = resolveBlock(FROZEN_SPORE_MOSS_ID, Blocks.MOSS_BLOCK);
        Block sporeGlass = resolveBlock(SPORE_GLASS_ID, Blocks.YELLOW_STAINED_GLASS);
        Block yellowPod = resolveBlock(YELLOW_SPORE_POD_ID, Blocks.BROWN_MUSHROOM);
        Block sporeBellows = resolveBlock(SPORE_BELLOWS_ID, Blocks.COMPOSTER);
        Block lanternBlock = resolveBlock(SPORE_WARDEN_LANTERN_ID, Blocks.LANTERN);

        BlockState pineLogY = silverPineLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState mushroomStem = Blocks.MUSHROOM_STEM.defaultBlockState();
        BlockState bottomSporeSlab = sporeWoodSlab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        BlockState bottomPolyporeSlab = polyporeSlab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        BlockState topPolyporeSlab = polyporeSlab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
        BlockState standingLantern = lanternBlock.defaultBlockState()
                .setValue(LanternBlock.HANGING, false)
                .setValue(LanternBlock.WATERLOGGED, false);
        BlockState hangingLantern = lanternBlock.defaultBlockState()
                .setValue(LanternBlock.HANGING, true)
                .setValue(LanternBlock.WATERLOGGED, false);

        // 1. Clear air envelope & build grounded root/stone foundation skirt
        for (int dz = -13; dz <= 12; dz++) {
            for (int dx = -13; dx <= 12; dx++) {
                for (int dy = 1; dy <= 21; dy++) {
                    setBlockSafe(level, chunkBox, dx, dy, dz, Blocks.AIR.defaultBlockState());
                }
                boolean corePad = (dx >= -9 && dx <= 7 && dz >= -7 && dz <= 7);
                for (int dy = -6; dy <= -1; dy++) {
                    setBlockSafe(level, chunkBox, dx, dy, dz,
                            corePad ? Blocks.TUFF.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState());
                }
                if (dx >= -2 && dx <= 6 && dz >= -5 && dz <= 5) {
                    setBlockSafe(level, chunkBox, dx, 0, dz, sporeWoodPlanks.defaultBlockState());
                } else if (dx >= -8 && dx <= -3 && dz >= -4 && dz <= 3) {
                    setBlockSafe(level, chunkBox, dx, 0, dz, pineLogY);
                } else {
                    setBlockSafe(level, chunkBox, dx, 0, dz,
                            ((dx + dz) & 3) == 0 ? sporeMoss.defaultBlockState() : taigaLoam.defaultBlockState());
                }
            }
        }

        // 2. West Ancient Silver-Pine Mega-Trunk (dx = -8..-3, dz = -4..+3, dy = 1..17) + Conifer Crown
        for (int dy = 1; dy <= 17; dy++) {
            int shrink = dy >= 13 ? 1 : 0;
            for (int dz = -4 + shrink; dz <= 3 - shrink; dz++) {
                for (int dx = -8 + shrink; dx <= -3 - shrink; dx++) {
                    setBlockSafe(level, chunkBox, dx, dy, dz, pineLogY);
                }
            }
        }
        for (int dy = 16; dy <= 21; dy++) {
            int rad = Math.max(1, 5 - (dy - 16));
            for (int dz = -rad; dz <= rad; dz++) {
                for (int dx = -5 - rad; dx <= -5 + rad; dx++) {
                    if (Math.abs(dx + 5) + Math.abs(dz) <= rad + 2) {
                        setBlockSafe(level, chunkBox, dx, dy, dz, silverPineLeaves.defaultBlockState());
                    }
                }
            }
        }

        // 3. East Hollow Colossal Mushroom Stem Tower (dx = -2..+6, dz = -5..+5, dy = 1..12)
        for (int dy = 1; dy <= 12; dy++) {
            for (int dz = -5; dz <= 5; dz++) {
                for (int dx = -2; dx <= 6; dx++) {
                    boolean wall = (dx == -2 || dx == 6 || dz == -5 || dz == 5);
                    if (wall) {
                        setBlockSafe(level, chunkBox, dx, dy, dz, mushroomStem);
                    }
                }
            }
        }
        // Mid Loft floor at dy = 6 & Crown Sanctum floor at dy = 12
        for (int dz = -4; dz <= 4; dz++) {
            for (int dx = -1; dx <= 5; dx++) {
                setBlockSafe(level, chunkBox, dx, 6, dz, sporeWoodPlanks.defaultBlockState());
                setBlockSafe(level, chunkBox, dx, 12, dz, sporeWoodPlanks.defaultBlockState());
            }
        }
        // Central ladder column (dx = -1, dz = 0, dy = 1..12)
        for (int dy = 1; dy <= 12; dy++) {
            setBlockSafe(level, chunkBox, -2, dy, 0, pineLogY);
            setBlockSafe(level, chunkBox, -1, dy, 0,
                    Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST));
        }

        // Ground South doorway (dx = 1..3, dz = 5, dy = 1..3) + straight slab entry steps (dz = 6..7)
        for (int dx = 1; dx <= 3; dx++) {
            for (int dy = 1; dy <= 3; dy++) {
                setBlockSafe(level, chunkBox, dx, dy, 5, Blocks.AIR.defaultBlockState());
            }
            setBlockSafe(level, chunkBox, dx, 0, 6, Blocks.MOSSY_COBBLESTONE.defaultBlockState());
            setBlockSafe(level, chunkBox, dx, 1, 6, bottomSporeSlab);
            setBlockSafe(level, chunkBox, dx, 0, 7, Blocks.COBBLESTONE.defaultBlockState());
        }
        // Mid-loft North doorway (dx = 0..1, dz = -5, dy = 7..9) for exterior slab stair arrival
        for (int dx = 0; dx <= 1; dx++) {
            for (int dy = 7; dy <= 9; dy++) {
                setBlockSafe(level, chunkBox, dx, dy, -5, Blocks.AIR.defaultBlockState());
            }
        }
        // Tall glowing Spore Glass windows (East & South/North walls)
        int[] winYs = {2, 3, 4, 8, 9, 10};
        for (int wy : winYs) {
            setBlockSafe(level, chunkBox, 6, wy, -2, sporeGlass.defaultBlockState());
            setBlockSafe(level, chunkBox, 6, wy, 0, sporeGlass.defaultBlockState());
            setBlockSafe(level, chunkBox, 6, wy, 2, sporeGlass.defaultBlockState());
            if (wy >= 8) {
                setBlockSafe(level, chunkBox, 2, wy, 5, sporeGlass.defaultBlockState());
            }
        }

        // 4. Stepped Colossal Giant Glaze-Cap Dome (dy = 13..18, dx = -5..+9, dz = -8..+8)
        for (int tier = 0; tier <= 4; tier++) {
            int cy = 13 + tier;
            int minX = -5 + tier;
            int maxX = 9 - tier;
            int minZ = -8 + tier;
            int maxZ = 8 - tier;
            for (int dz = minZ; dz <= maxZ; dz++) {
                for (int dx = minX; dx <= maxX; dx++) {
                    boolean rim = (dx == minX || dx == maxX || dz == minZ || dz == maxZ);
                    if (tier < 4) {
                        if (rim || tier == 3) {
                            setBlockSafe(level, chunkBox, dx, cy, dz, glazeCap.defaultBlockState());
                        }
                    } else {
                        setBlockSafe(level, chunkBox, dx, cy, dz, glazeCap.defaultBlockState());
                        setBlockSafe(level, chunkBox, dx, cy + 1, dz, Blocks.SNOW.defaultBlockState());
                    }
                }
            }
        }
        // Hanging Spore-Warden Lanterns from the 4 corners of the Giant Glaze-Cap rim
        int[][] rimLanterns = {{-4, -7}, {8, -7}, {-4, 7}, {8, 7}};
        for (int[] rl : rimLanterns) {
            setBlockSafe(level, chunkBox, rl[0], 12, rl[1], Blocks.IRON_CHAIN.defaultBlockState());
            setBlockSafe(level, chunkBox, rl[0], 11, rl[1], Blocks.IRON_CHAIN.defaultBlockState());
            setBlockSafe(level, chunkBox, rl[0], 10, rl[1], hangingLantern);
        }

        // 5. STRAIGHT ORTHOGONAL EXTERIOR SHELF-FUNGUS SLAB STAIRWAY (0 curves — pure X/Z runs & 90° landings!)
        // Run 1 (South front going West along dz = 4..5):
        //   dx = -5: dy=1 BOTTOM, dx = -6: dy=1 TOP, dx = -7: dy=2 BOTTOM, dx = -8: dy=2 TOP
        placeShelfRunZ(level, chunkBox, -5, 4, 5, 1, bottomPolyporeSlab);
        placeShelfRunZ(level, chunkBox, -6, 4, 5, 1, topPolyporeSlab);
        placeShelfRunZ(level, chunkBox, -7, 4, 5, 2, bottomPolyporeSlab);
        placeShelfRunZ(level, chunkBox, -8, 4, 5, 2, topPolyporeSlab);
        // SW 90-degree square corner landing (dx = -10..-9, dz = 3..5, dy = 2 full polypore + fence corner rail)
        for (int dz = 3; dz <= 5; dz++) {
            for (int dx = -10; dx <= -9; dx++) {
                setBlockSafe(level, chunkBox, dx, 2, dz, polypore.defaultBlockState());
            }
        }
        setBlockSafe(level, chunkBox, -10, 3, 5, sporeWoodFence.defaultBlockState());
        setBlockSafe(level, chunkBox, -9, 3, 5, sporeWoodFence.defaultBlockState());
        setBlockSafe(level, chunkBox, -10, 3, 4, sporeWoodFence.defaultBlockState());

        // Run 2 (West flank going straight North along dx = -10..-9, dz = 2..-4):
        //   dz=2: dy=3 BOTTOM, dz=1: dy=3 TOP, dz=0: dy=4 BOTTOM, dz=-1: dy=4 TOP,
        //   dz=-2: dy=5 BOTTOM, dz=-3: dy=5 TOP, dz=-4: dy=5 polypore
        int[][] westSteps = {
                {2, 3, 0}, {1, 3, 1}, {0, 4, 0}, {-1, 4, 1}, {-2, 5, 0}, {-3, 5, 1}, {-4, 5, 2}
        };
        for (int[] ws : westSteps) {
            BlockState st = ws[2] == 0 ? bottomPolyporeSlab : (ws[2] == 1 ? topPolyporeSlab : polypore.defaultBlockState());
            setBlockSafe(level, chunkBox, -10, ws[1], ws[0], st);
            setBlockSafe(level, chunkBox, -9, ws[1], ws[0], st);
        }
        // NW 90-degree square corner landing (dx = -10..-9, dz = -7..-5, dy = 5 full polypore + connected fence rail)
        for (int dz = -7; dz <= -5; dz++) {
            for (int dx = -10; dx <= -9; dx++) {
                setBlockSafe(level, chunkBox, dx, 5, dz, polypore.defaultBlockState());
            }
        }
        setBlockSafe(level, chunkBox, -10, 6, -7, sporeWoodFence.defaultBlockState());
        setBlockSafe(level, chunkBox, -9, 6, -7, sporeWoodFence.defaultBlockState());
        setBlockSafe(level, chunkBox, -10, 6, -6, sporeWoodFence.defaultBlockState());
        setBlockSafe(level, chunkBox, -10, 7, -7, standingLantern);

        // Run 3 (North face going straight East along dz = -7..-6, dx = -8..+1 into Loft Doorway at dy = 6):
        setBlockSafe(level, chunkBox, -8, 6, -7, bottomPolyporeSlab);
        setBlockSafe(level, chunkBox, -8, 6, -6, bottomPolyporeSlab);
        setBlockSafe(level, chunkBox, -7, 6, -7, topPolyporeSlab);
        setBlockSafe(level, chunkBox, -7, 6, -6, topPolyporeSlab);
        for (int dx = -6; dx <= 2; dx++) {
            setBlockSafe(level, chunkBox, dx, 6, -7, polypore.defaultBlockState());
            setBlockSafe(level, chunkBox, dx, 6, -6, sporeWoodPlanks.defaultBlockState());
            setBlockSafe(level, chunkBox, dx, 7, -7, sporeWoodFence.defaultBlockState());
        }

        // 6. Interior rooms, stations, lanterns & 3 Sanctuary Chests
        setBlockSafe(level, chunkBox, 0, 0, -2, taigaLoam.defaultBlockState());
        setBlockSafe(level, chunkBox, 1, 0, -2, taigaLoam.defaultBlockState());
        setBlockSafe(level, chunkBox, 0, 1, -2, yellowPod.defaultBlockState());
        setBlockSafe(level, chunkBox, 1, 1, -2, sporeBellows.defaultBlockState());
        setBlockSafe(level, chunkBox, 4, 1, -3, Blocks.BREWING_STAND.defaultBlockState());
        setBlockSafe(level, chunkBox, 5, 1, -3, Blocks.CRAFTING_TABLE.defaultBlockState());
        setBlockSafe(level, chunkBox, 2, 5, 0, hangingLantern);
        setBlockSafe(level, chunkBox, 4, 7, -3, Blocks.BOOKSHELF.defaultBlockState());
        setBlockSafe(level, chunkBox, 5, 7, -3, Blocks.BOOKSHELF.defaultBlockState());
        setBlockSafe(level, chunkBox, 2, 11, 0, hangingLantern);
        setBlockSafe(level, chunkBox, 4, 13, 0, standingLantern);

        placeLootChest(level, chunkBox, random, getGroundChestPos(), Direction.NORTH);
        placeLootChest(level, chunkBox, random, getMidLoftChestPos(), Direction.NORTH);
        placeLootChest(level, chunkBox, random, getCrownSanctumChestPos(), Direction.SOUTH);

        // 7. Connect ALL fences across the straight corner landings & North balcony rail!
        FenceConnectionHelper.connectFencesInBox(level, MycologistTimberLonghousePiece.intersectBox(this.boundingBox, chunkBox));

        // 8. Spawn 1 peaceful Spore Drifter hovering beneath the giant mushroom cap
        BlockPos drifterPos = new BlockPos(this.originX + 7, this.baseY + 8, this.originZ + 6);
        if (!this.spawnedDrifter && chunkBox.isInside(drifterPos)) {
            this.spawnedDrifter = true;
            MycologistTimberLonghousePiece.spawnResidentMob(level, drifterPos, SPORE_DRIFTER_ID);
        }
    }

    private void placeShelfRunZ(WorldGenLevel level, BoundingBox box, int dx, int z0, int z1, int dy, BlockState state) {
        for (int dz = z0; dz <= z1; dz++) {
            setBlockSafe(level, box, dx, dy, dz, state);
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
