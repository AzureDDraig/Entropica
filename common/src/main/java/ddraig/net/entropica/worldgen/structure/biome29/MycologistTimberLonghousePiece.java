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
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Programmatic 3D generator for Biome #29 ({@code 3.29 Spore-Wood Alpine}) Structure A (1 of 4):
 * {@code Mycologist's Timber Longhouse} ({@code 26 x 22} footprint: {@code dx = -13..+12, dy = -6..+15, dz = -11..+10}).
 *
 * <p>Strictly {@code 0} keys, {@code 0} portcullises, {@code 0} censers, {@code 0} cores, and {@code 0} anchors.
 * Uses straight axis-aligned walkways, slab steps, and {@link FenceConnectionHelper} so every porch railing
 * and puffball drying-rack beam connects properly.</p>
 */
public class MycologistTimberLonghousePiece extends StructurePiece {

    private static final ResourceLocation SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_log");
    private static final ResourceLocation STRIPPED_SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "stripped_silver_pine_log");
    private static final ResourceLocation SILVER_PINE_PLANKS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_planks");
    private static final ResourceLocation SILVER_PINE_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_slab");
    private static final ResourceLocation SILVER_PINE_FENCE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_fence");
    private static final ResourceLocation SPORE_WOOD_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_wood_log");
    private static final ResourceLocation SPORE_WOOD_PLANKS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_wood_planks");
    private static final ResourceLocation SPORE_WOOD_STAIRS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_wood_stairs");
    private static final ResourceLocation SPORE_WOOD_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_wood_slab");
    private static final ResourceLocation SPORE_WOOD_FENCE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_wood_fence");
    private static final ResourceLocation SPORE_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_glass");
    private static final ResourceLocation MYCELIAL_TAIGA_LOAM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mycelial_taiga_loam");
    private static final ResourceLocation GOLDEN_POLYPORE_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "golden_spore_polypore_slab");
    private static final ResourceLocation YELLOW_SPORE_POD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "yellow_spore_pod");
    private static final ResourceLocation SILVER_WINTERGREEN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_wintergreen");
    private static final ResourceLocation GOLDEN_PINE_BEARD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "golden_pine_beard");
    private static final ResourceLocation SPORE_BELLOWS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_bellows");
    private static final ResourceLocation SPORE_WARDEN_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_warden_lantern");
    private static final ResourceLocation MYCELIAL_SPORE_WEAVER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mycelial_spore_weaver");

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/mycologist_timber_longhouse")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;
    private boolean spawnedWeaver;

    public MycologistTimberLonghousePiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 13,
                baseY - 6,
                originZ - 11,
                originX + 12,
                baseY + 15,
                originZ + 10
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public MycologistTimberLonghousePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 13);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 6);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 11);
        this.spawnedWeaver = tag.getBooleanOr("SpawnedWeaver", false);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.MYCOLOGIST_TIMBER_LONGHOUSE_PIECE.isPresent()) {
            return ModStructures.MYCOLOGIST_TIMBER_LONGHOUSE_PIECE.get();
        }
        return BuiltInRegistries.STRUCTURE_PIECE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mycologist_timber_longhouse_piece"))
                .orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putBoolean("SpawnedWeaver", this.spawnedWeaver);
    }

    public BlockPos getGroundHallChestPos() {
        return new BlockPos(this.originX - 5, this.baseY + 1, this.originZ - 5);
    }

    public BlockPos getLoftStudyChestPos() {
        return new BlockPos(this.originX + 4, this.baseY + 5, this.originZ - 4);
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
        Block strippedPineLog = resolveBlock(STRIPPED_SILVER_PINE_LOG_ID, Blocks.STRIPPED_SPRUCE_LOG);
        Block silverPinePlanks = resolveBlock(SILVER_PINE_PLANKS_ID, Blocks.SPRUCE_PLANKS);
        Block silverPineSlab = resolveBlock(SILVER_PINE_SLAB_ID, Blocks.SPRUCE_SLAB);
        Block silverPineFence = resolveBlock(SILVER_PINE_FENCE_ID, Blocks.SPRUCE_FENCE);
        Block sporeWoodLog = resolveBlock(SPORE_WOOD_LOG_ID, Blocks.OAK_LOG);
        Block sporeWoodPlanks = resolveBlock(SPORE_WOOD_PLANKS_ID, Blocks.OAK_PLANKS);
        Block sporeWoodStairs = resolveBlock(SPORE_WOOD_STAIRS_ID, Blocks.OAK_STAIRS);
        Block sporeWoodSlab = resolveBlock(SPORE_WOOD_SLAB_ID, Blocks.OAK_SLAB);
        Block sporeWoodFence = resolveBlock(SPORE_WOOD_FENCE_ID, Blocks.OAK_FENCE);
        Block sporeGlass = resolveBlock(SPORE_GLASS_ID, Blocks.YELLOW_STAINED_GLASS);
        Block taigaLoam = resolveBlock(MYCELIAL_TAIGA_LOAM_ID, Blocks.PODZOL);
        Block polyporeSlab = resolveBlock(GOLDEN_POLYPORE_SLAB_ID, sporeWoodSlab);
        Block yellowPod = resolveBlock(YELLOW_SPORE_POD_ID, Blocks.BROWN_MUSHROOM);
        Block wintergreen = resolveBlock(SILVER_WINTERGREEN_ID, Blocks.FERN);
        Block pineBeard = resolveBlock(GOLDEN_PINE_BEARD_ID, Blocks.AIR);
        Block sporeBellows = resolveBlock(SPORE_BELLOWS_ID, Blocks.COMPOSTER);
        Block lanternBlock = resolveBlock(SPORE_WARDEN_LANTERN_ID, Blocks.LANTERN);

        BlockState pineLogY = silverPineLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState pineLogX = silverPineLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
        BlockState pineLogZ = silverPineLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
        BlockState strippedX = strippedPineLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
        BlockState strippedZ = strippedPineLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
        BlockState sporeLogY = sporeWoodLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState standingLantern = lanternBlock.defaultBlockState()
                .setValue(LanternBlock.HANGING, false)
                .setValue(LanternBlock.WATERLOGGED, false);
        BlockState hangingLantern = lanternBlock.defaultBlockState()
                .setValue(LanternBlock.HANGING, true)
                .setValue(LanternBlock.WATERLOGGED, false);
        BlockState bottomSporeSlab = sporeWoodSlab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        BlockState topSporeSlab = sporeWoodSlab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
        BlockState bottomPineSlab = silverPineSlab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        BlockState bottomPolyporeSlab = polyporeSlab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        BlockState topPolyporeSlab = polyporeSlab.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);

        // 1. Clear interior & yard air envelope + ground-anchored stone/loam foundation skirt
        for (int dz = -10; dz <= 9; dz++) {
            for (int dx = -12; dx <= 11; dx++) {
                for (int dy = 1; dy <= 14; dy++) {
                    setBlockSafe(level, chunkBox, dx, dy, dz, Blocks.AIR.defaultBlockState());
                }
                boolean underHouse = (dx >= -7 && dx <= 6 && dz >= -6 && dz <= 4);
                for (int dy = -6; dy <= -1; dy++) {
                    setBlockSafe(level, chunkBox, dx, dy, dz,
                            underHouse
                                    ? ((dx + dz + dy) % 3 == 0 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState())
                                    : Blocks.COARSE_DIRT.defaultBlockState());
                }
                if (underHouse) {
                    boolean timberBand = (dx > -7 && dx < 6 && dz > -6 && dz < 4);
                    setBlockSafe(level, chunkBox, dx, 0, dz,
                            timberBand ? silverPinePlanks.defaultBlockState() : Blocks.MOSSY_COBBLESTONE.defaultBlockState());
                } else {
                    setBlockSafe(level, chunkBox, dx, 0, dz,
                            ((dx * 3 + dz * 5) & 3) == 0 ? taigaLoam.defaultBlockState() : Blocks.PODZOL.defaultBlockState());
                }
            }
        }

        // 2. Straight front stone walkway (dz = +6..+9, dx = -1..0) & straight front porch w/ slab step
        for (int dz = 6; dz <= 9; dz++) {
            for (int dx = -1; dx <= 0; dx++) {
                setBlockSafe(level, chunkBox, dx, 0, dz,
                        (dx + dz) % 2 == 0 ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.GRAVEL.defaultBlockState());
            }
        }
        // Front porch deck (dx = -5..+4, dz = +4..+5) + bottom slab step at dz = +6 (dx = -1..0)
        for (int dx = -5; dx <= 4; dx++) {
            setBlockSafe(level, chunkBox, dx, 0, 5, Blocks.MOSSY_COBBLESTONE.defaultBlockState());
            setBlockSafe(level, chunkBox, dx, 0, 4, silverPinePlanks.defaultBlockState());
        }
        setBlockSafe(level, chunkBox, -1, 1, 6, bottomSporeSlab);
        setBlockSafe(level, chunkBox, 0, 1, 6, bottomSporeSlab);
        for (int dx = -5; dx <= 4; dx++) {
            if (dx >= -1 && dx <= 0) continue;
            setBlockSafe(level, chunkBox, dx, 1, 5, sporeWoodFence.defaultBlockState());
        }
        // Corner porch posts & lanterns flanking front steps
        setBlockSafe(level, chunkBox, -5, 1, 5, sporeLogY);
        setBlockSafe(level, chunkBox, -5, 2, 5, standingLantern);
        setBlockSafe(level, chunkBox, 4, 1, 5, sporeLogY);
        setBlockSafe(level, chunkBox, 4, 2, 5, standingLantern);

        // 3. Longhouse walls (dx = -7..+6, dz = -6..+3, dy = 1..4)
        for (int dy = 1; dy <= 4; dy++) {
            for (int dx = -7; dx <= 6; dx++) {
                setBlockSafe(level, chunkBox, dx, dy, -6, sporeWoodPlanks.defaultBlockState());
                setBlockSafe(level, chunkBox, dx, dy, 3, silverPinePlanks.defaultBlockState());
            }
            for (int dz = -6; dz <= 3; dz++) {
                setBlockSafe(level, chunkBox, -7, dy, dz, sporeWoodPlanks.defaultBlockState());
                setBlockSafe(level, chunkBox, 6, dy, dz, sporeWoodPlanks.defaultBlockState());
            }
        }
        // Corner & mid-wall Silver-Pine log pillars + horizontal ring beams at dy = 4
        int[] pillarXs = {-7, -2, 1, 6};
        int[] pillarZs = {-6, 3};
        for (int px : pillarXs) {
            for (int pz : pillarZs) {
                for (int dy = 1; dy <= 4; dy++) {
                    setBlockSafe(level, chunkBox, px, dy, pz, pineLogY);
                }
            }
        }
        for (int dx = -7; dx <= 6; dx++) {
            setBlockSafe(level, chunkBox, dx, 4, -6, pineLogX);
            setBlockSafe(level, chunkBox, dx, 4, 3, pineLogX);
        }
        for (int dz = -5; dz <= 2; dz++) {
            setBlockSafe(level, chunkBox, -7, 4, dz, pineLogZ);
            setBlockSafe(level, chunkBox, 6, 4, dz, pineLogZ);
        }

        // Open front entrance doorway (dx = -1..0, dz = 3, dy = 1..3) + Spore Glass windows
        for (int dx = -1; dx <= 0; dx++) {
            for (int dy = 1; dy <= 3; dy++) {
                setBlockSafe(level, chunkBox, dx, dy, 3, Blocks.AIR.defaultBlockState());
            }
        }
        for (int dy = 2; dy <= 3; dy++) {
            setBlockSafe(level, chunkBox, -4, dy, 3, sporeGlass.defaultBlockState());
            setBlockSafe(level, chunkBox, 3, dy, 3, sporeGlass.defaultBlockState());
            setBlockSafe(level, chunkBox, -4, dy, -6, sporeGlass.defaultBlockState());
            setBlockSafe(level, chunkBox, 1, dy, -6, sporeGlass.defaultBlockState());
            setBlockSafe(level, chunkBox, -7, dy, -2, sporeGlass.defaultBlockState());
            setBlockSafe(level, chunkBox, -7, dy, -1, sporeGlass.defaultBlockState());
            setBlockSafe(level, chunkBox, 6, dy, -1, sporeGlass.defaultBlockState());
            setBlockSafe(level, chunkBox, 6, dy, 0, sporeGlass.defaultBlockState());
        }

        // 4. Steep-gabled Spore-Wood & Golden Spore-Polypore roof (dy = 5..10) + loft deck
        // East mycologist study loft at dy = 4 (dx = +1..+5, dz = -5..+2) w/ ladder access & fence rail
        for (int dz = -5; dz <= 2; dz++) {
            for (int dx = 1; dx <= 5; dx++) {
                setBlockSafe(level, chunkBox, dx, 4, dz, topSporeSlab);
            }
            if (dz != 0) {
                setBlockSafe(level, chunkBox, 1, 5, dz, sporeWoodFence.defaultBlockState());
            }
        }
        for (int dy = 1; dy <= 4; dy++) {
            setBlockSafe(level, chunkBox, 2, dy, 0, pineLogY);
            setBlockSafe(level, chunkBox, 1, dy, 0,
                    Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST));
        }

        for (int tier = 0; tier <= 5; tier++) {
            int ry = 5 + tier;
            int minZ = -7 + tier;
            int maxZ = 4 - tier;
            if (minZ > maxZ) {
                break;
            }
            BlockState northSlope = sporeWoodStairs.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH);
            BlockState southSlope = sporeWoodStairs.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
            for (int dx = -8; dx <= 7; dx++) {
                setBlockSafe(level, chunkBox, dx, ry, minZ, northSlope);
                setBlockSafe(level, chunkBox, dx, ry, maxZ, southSlope);
                // Polypore eave brackets along the lower roof trim
                if (tier == 0 && (dx % 3 == 0)) {
                    setBlockSafe(level, chunkBox, dx, ry - 1, minZ - 1, topPolyporeSlab);
                    setBlockSafe(level, chunkBox, dx, ry - 1, maxZ + 1, topPolyporeSlab);
                }
                if ((dx == -7 || dx == 6) && minZ + 1 <= maxZ - 1) {
                    for (int gz = minZ + 1; gz <= maxZ - 1; gz++) {
                        setBlockSafe(level, chunkBox, dx, ry, gz,
                                (ry == 6 && (gz == -2 || gz == -1))
                                        ? sporeGlass.defaultBlockState()
                                        : silverPinePlanks.defaultBlockState());
                    }
                }
            }
        }
        // Ridge crest beam
        for (int dx = -8; dx <= 7; dx++) {
            setBlockSafe(level, chunkBox, dx, 10, -2, bottomPolyporeSlab);
            setBlockSafe(level, chunkBox, dx, 10, -1, bottomPolyporeSlab);
        }

        // 5. Cobblestone hearth & chimney stack (dx = +4..+5, dz = -5..-4)
        for (int dy = 1; dy <= 12; dy++) {
            setBlockSafe(level, chunkBox, 5, dy, -5,
                    dy % 3 == 0 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState());
            if (dy <= 3) {
                setBlockSafe(level, chunkBox, 4, dy, -5, Blocks.COBBLESTONE.defaultBlockState());
                setBlockSafe(level, chunkBox, 5, dy, -4, Blocks.COBBLESTONE.defaultBlockState());
            }
        }
        setBlockSafe(level, chunkBox, 4, 1, -4,
                Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
        setBlockSafe(level, chunkBox, 5, 13, -5,
                Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));

        // 6. West Yard Puffball Drying Rack (dx = -11..-8, dz = +6) — connected fence beam!
        for (int dy = 1; dy <= 3; dy++) {
            setBlockSafe(level, chunkBox, -11, dy, 6, silverPineFence.defaultBlockState());
            setBlockSafe(level, chunkBox, -8, dy, 6, silverPineFence.defaultBlockState());
        }
        setBlockSafe(level, chunkBox, -10, 3, 6, silverPineFence.defaultBlockState());
        setBlockSafe(level, chunkBox, -9, 3, 6, silverPineFence.defaultBlockState());
        if (!pineBeard.defaultBlockState().isAir()) {
            setBlockSafe(level, chunkBox, -10, 2, 6, pineBeard.defaultBlockState());
            setBlockSafe(level, chunkBox, -9, 2, 6, pineBeard.defaultBlockState());
        }
        setBlockSafe(level, chunkBox, -10, 1, 6, bottomPolyporeSlab);
        setBlockSafe(level, chunkBox, -9, 1, 6, bottomPolyporeSlab);

        // 7. East Yard Spore-Pod & Bellows Garden Bed (dx = +6..+10, dz = +5..+8)
        for (int dx = 6; dx <= 10; dx++) {
            setBlockSafe(level, chunkBox, dx, 1, 5, strippedX);
            setBlockSafe(level, chunkBox, dx, 1, 8, strippedX);
        }
        for (int dz = 6; dz <= 7; dz++) {
            setBlockSafe(level, chunkBox, 6, 1, dz, strippedZ);
            setBlockSafe(level, chunkBox, 10, 1, dz, strippedZ);
            for (int dx = 7; dx <= 9; dx++) {
                setBlockSafe(level, chunkBox, dx, 1, dz, taigaLoam.defaultBlockState());
                setBlockSafe(level, chunkBox, dx, 2, dz,
                        (dx + dz) % 2 == 0 ? yellowPod.defaultBlockState() : wintergreen.defaultBlockState());
            }
        }
        setBlockSafe(level, chunkBox, 8, 2, 6, sporeBellows.defaultBlockState());

        // 8. Interior furnishings, 6 Spore-Warden Lanterns & 2 Longhouse Chests
        int[][] hangCoords = {{-4, -3}, {-4, 1}, {0, -3}, {3, 1}};
        for (int[] hc : hangCoords) {
            setBlockSafe(level, chunkBox, hc[0], 7, hc[1], Blocks.IRON_CHAIN.defaultBlockState());
            setBlockSafe(level, chunkBox, hc[0], 6, hc[1], hangingLantern);
        }
        setBlockSafe(level, chunkBox, -6, 1, -5, Blocks.CRAFTING_TABLE.defaultBlockState());
        setBlockSafe(level, chunkBox, -6, 1, -4, Blocks.BARREL.defaultBlockState());
        setBlockSafe(level, chunkBox, 5, 5, -4, Blocks.BREWING_STAND.defaultBlockState());
        setBlockSafe(level, chunkBox, 5, 5, -3, bottomPineSlab);

        placeLootChest(level, chunkBox, random, getGroundHallChestPos(), Direction.SOUTH);
        placeLootChest(level, chunkBox, random, getLoftStudyChestPos(), Direction.SOUTH);

        // 9. Connect ALL fences across the longhouse porch, loft rail & drying rack!
        FenceConnectionHelper.connectFencesInBox(level, intersectBox(this.boundingBox, chunkBox));

        // 10. Spawn 1 peaceful Mycelial Spore-Weaver in the garden yard
        BlockPos weaverPos = new BlockPos(this.originX + 4, this.baseY + 1, this.originZ + 7);
        if (!this.spawnedWeaver && chunkBox.isInside(weaverPos)) {
            this.spawnedWeaver = true;
            spawnResidentMob(level, weaverPos, MYCELIAL_SPORE_WEAVER_ID);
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

    static void spawnResidentMob(WorldGenLevel level, BlockPos pos, ResourceLocation mobId) {
        try {
            if (level.getLevel() == null) {
                return;
            }
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(mobId).orElse(null);
            if (type != null && level instanceof ServerLevelAccessor sla) {
                var entity = type.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
                if (entity instanceof Mob mob) {
                    mob.snapTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
                    mob.setPersistenceRequired();
                    sla.addFreshEntityWithPassengers(mob);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    static BoundingBox intersectBox(BoundingBox a, BoundingBox b) {
        return new BoundingBox(
                Math.max(a.minX(), b.minX()), Math.max(a.minY(), b.minY()), Math.max(a.minZ(), b.minZ()),
                Math.min(a.maxX(), b.maxX()), Math.min(a.maxY(), b.maxY()), Math.min(a.maxZ(), b.maxZ())
        );
    }

    private static Block resolveBlock(ResourceLocation id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }
}
