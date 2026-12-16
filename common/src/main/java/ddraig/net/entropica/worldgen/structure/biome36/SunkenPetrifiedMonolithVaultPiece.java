package ddraig.net.entropica.worldgen.structure.biome36;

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
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Programmatic 3D generator for Biome #36 ({@code 3.36 Cold Abyssal Chasm}) Approved Structure D:
 * {@code Sunken Petrified Monolith Vault} ({@code 15 x 15 x 14} landmark:
 * {@code dx = -7..+7, dy = -7..+6, dz = -7..+7}, plus beveled cave dome &amp; downward foundation).
 *
 * <ul>
 *   <li>Surface ({@code dy = 0..6}): Unlit ring of {@code 8} water-worn {@code Deep-Sea Slate} &amp;
 *       {@code Polished Basalt} petrified stone-pine pillars ({@code 0} outdoor lanterns!) framing a
 *       ground-flush {@code 5x5} {@code Abyss Glass} skylight roof and a covered south vault hatch.</li>
 *   <li>Underground ({@code dy = -7..-1}): Dry, fully excavated subterranean vault accessed via a
 *       climbable {@link Blocks#LADDER} shaft and stepped {@code Barrow-Pine} gallery treads,
 *       with connected {@code barrow_pine_fence} gallery balustrades, strictly indoor lanterns,
 *       and {@code 2} {@code barrow_pine_chest} containers.</li>
 * </ul>
 */
public class SunkenPetrifiedMonolithVaultPiece extends StructurePiece {

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/sunken_petrified_monolith_vault")
    );

    /** Symmetric 8-pillar petrified stone-pine monolith ring (dx, dz, height) — strictly 0 outdoor lanterns! */
    private static final int[][] PETRIFIED_MONOLITHS = {
            {-3, -6, 6}, {3, -6, 6},
            {6, -3, 5},  {6, 3, 5},
            {3, 6, 5},   {-3, 6, 5},
            {-6, 3, 5},  {-6, -3, 6}
    };

    private final int originX;
    private final int baseY;
    private final int originZ;

    public SunkenPetrifiedMonolithVaultPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 9, baseY - 8, originZ - 9,
                originX + 9, baseY + 8, originZ + 9
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public SunkenPetrifiedMonolithVaultPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 9);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 8);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 9);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.SUNKEN_PETRIFIED_MONOLITH_VAULT_PIECE.isPresent()) {
            return ModStructures.SUNKEN_PETRIFIED_MONOLITH_VAULT_PIECE.get();
        }
        return BuiltInRegistries.STRUCTURE_PIECE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sunken_petrified_monolith_vault_piece"));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
    }

    public BlockPos getWestVaultChestPos() {
        return new BlockPos(this.originX - 5, this.baseY - 4, this.originZ);
    }

    public BlockPos getEastVaultChestPos() {
        return new BlockPos(this.originX + 5, this.baseY - 4, this.originZ);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox writeBox = intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        Block deepSeaSlate = resolveBlock("deep_sea_slate", Blocks.DEEPSLATE);
        Block abyssalMoss = resolveBlock("abyssal_chasm_moss", Blocks.MOSS_BLOCK);
        Block pineLog = resolveBlock("barrow_pine_log", Blocks.SPRUCE_LOG);
        Block strippedPineLog = resolveBlock("stripped_barrow_pine_log", Blocks.STRIPPED_SPRUCE_LOG);
        Block pinePlanks = resolveBlock("barrow_pine_planks", Blocks.SPRUCE_PLANKS);
        Block pineStairs = resolveBlock("barrow_pine_stairs", Blocks.SPRUCE_STAIRS);
        Block pineSlab = resolveBlock("barrow_pine_slab", Blocks.SPRUCE_SLAB);
        Block pineFence = resolveBlock("barrow_pine_fence", Blocks.SPRUCE_FENCE);
        Block pineTrapdoor = resolveBlock("barrow_pine_trapdoor", Blocks.SPRUCE_TRAPDOOR);
        Block pineChest = resolveBlock("barrow_pine_chest", Blocks.CHEST);
        Block pineBarrel = resolveBlock("barrow_pine_barrel", Blocks.BARREL);
        Block abyssGlass = resolveAbyssGlass();
        Block gillBlock = resolveBlock("abyssal_lantern_cap_gill_block", Blocks.SEA_LANTERN);
        Block abyssalLichen = resolveBlock("abyssal_lichen", Blocks.GLOW_LICHEN);
        Block rimeCap = resolveBlock("rime_cap_mushroom", Blocks.BROWN_MUSHROOM);
        Block pottedRimeCap = resolveBlock("potted_rime_cap_mushroom", Blocks.POTTED_BROWN_MUSHROOM);
        Block pottedPineSapling = resolveBlock("potted_barrow_pine_sapling", Blocks.POTTED_SPRUCE_SAPLING);

        Block sporeLantern = resolveBlock("spore_warden_lantern", Blocks.SOUL_LANTERN);
        Block cryptLantern = resolveBlock("crypt_siphon_lantern", Blocks.SOUL_LANTERN);

        BlockState slate = deepSeaSlate.defaultBlockState();
        BlockState slateBricks = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        BlockState basaltY = axisLog(Blocks.POLISHED_BASALT, Direction.Axis.Y);
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState moss = abyssalMoss.defaultBlockState();
        BlockState planks = pinePlanks.defaultBlockState();
        BlockState logY = axisLog(pineLog, Direction.Axis.Y);
        BlockState stripX = axisLog(strippedPineLog, Direction.Axis.X);
        BlockState stripZ = axisLog(strippedPineLog, Direction.Axis.Z);
        BlockState slabBottom = configureSlab(pineSlab, SlabType.BOTTOM);
        BlockState slabTop = configureSlab(pineSlab, SlabType.TOP);
        BlockState glass = nonWaterlogged(abyssGlass.defaultBlockState());
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Carve clean beveled cavern dome above the 15x15 monolith plaza (dy = 1..8)
        for (int dy = 1; dy <= 8; dy++) {
            for (int dx = -9; dx <= 9; dx++) {
                for (int dz = -9; dz <= 9; dz++) {
                    double nx = dx / 9.5D;
                    double nz = dz / 9.5D;
                    double ny = Math.max(0.0D, (dy - 3.0D) / 5.5D);
                    if (nx * nx + nz * nz + ny * ny <= 1.10D) {
                        setIfInChunk(level, writeBox, dx, dy, dz, air);
                    } else if (nx * nx + nz * nz + ny * ny <= 1.26D && dy >= 5) {
                        setIfInChunk(level, writeBox, dx, dy, dz, ((dx + dy + dz) % 4 == 0) ? moss : slate);
                    }
                }
            }
        }

        // 2. Solid 15x15 Subterranean Casing & Ground-Flush Plaza Deck (dx = -7..+7, dz = -7..+7, dy = -7..0)
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                for (int dy = -7; dy <= -1; dy++) {
                    BlockState casing = (Math.abs(dx) <= 6 && Math.abs(dz) <= 6) ? slateBricks : slate;
                    setIfInChunk(level, writeBox, dx, dy, dz, casing);
                }
                fillDownwardFoundation(level, writeBox, dx, -8, dz, slate);

                boolean outerRim = (Math.abs(dx) == 7 || Math.abs(dz) == 7);
                boolean skylightCurb = (Math.max(Math.abs(dx), Math.abs(dz)) == 3);
                boolean skylightPane = (Math.abs(dx) <= 2 && Math.abs(dz) <= 2);

                BlockState plazaBlock;
                if (skylightPane) {
                    // Ground-flush 5x5 Abyss Glass skylight roof (25 Abyss Glass blocks!)
                    plazaBlock = glass;
                } else if (skylightCurb) {
                    plazaBlock = ((dx + dz) & 1) == 0 ? slateBricks : basaltY;
                } else if (outerRim) {
                    plazaBlock = switch (Math.floorMod(dx * 3 + dz, 4)) {
                        case 0 -> moss;
                        case 1 -> blueIce;
                        default -> slate;
                    };
                } else {
                    plazaBlock = ((dx + dz) % 3 == 0) ? slateBricks : slate;
                }
                setIfInChunk(level, writeBox, dx, 0, dz, plazaBlock);
            }
        }

        // 3. Dry Excavated Underground Vault (dx = -6..+6, dz = -6..+6, dy = -6..-1)
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                boolean wallX = (Math.abs(dx) == 6);
                boolean wallZ = (Math.abs(dz) == 6);
                boolean corner = wallX && wallZ;

                if (wallX || wallZ) {
                    // Watertight outer vault masonry walls
                    for (int dy = -6; dy <= -1; dy++) {
                        BlockState wallState = corner ? basaltY
                                : ((dy == -6 || dy == -1) ? slateBricks
                                : (((dx + dy + dz) & 1) == 0 ? slate : slateBricks));
                        setIfInChunk(level, writeBox, dx, dy, dz, wallState);
                    }
                } else if (Math.abs(dx) <= 2 && Math.abs(dz) <= 2) {
                    // Central Sunken Skylight Sanctum Well (floor at dy = -6, excavated air dy = -5..-1 up to dy = 0 Abyss Glass!)
                    BlockState sanctumFloor;
                    if (dx == 0 && dz == 0) {
                        sanctumFloor = blueIce;
                    } else if (dx == 0 || dz == 0) {
                        sanctumFloor = basaltY;
                    } else {
                        sanctumFloor = ((dx + dz) & 1) == 0 ? slateBricks : slate;
                    }
                    setIfInChunk(level, writeBox, dx, -6, dz, sanctumFloor);
                    for (int dy = -5; dy <= -1; dy++) {
                        setIfInChunk(level, writeBox, dx, dy, dz, air);
                    }
                } else {
                    // Raised Perimeter Timber Gallery (floor at dy = -5, excavated air dy = -4..-2, solid ceiling soffit dy = -1)
                    setIfInChunk(level, writeBox, dx, -6, dz, slate);
                    BlockState galleryFloor = (Math.abs(dx) == 3 && Math.abs(dz) == 3) ? basaltY : planks;
                    setIfInChunk(level, writeBox, dx, -5, dz, galleryFloor);
                    for (int dy = -4; dy <= -2; dy++) {
                        setIfInChunk(level, writeBox, dx, dy, dz, air);
                    }
                    BlockState galleryCeiling = (Math.abs(dx) == 3 && Math.abs(dz) <= 3)
                            ? stripZ
                            : ((Math.abs(dz) == 3) ? stripX : slateBricks);
                    setIfInChunk(level, writeBox, dx, -1, dz, galleryCeiling);
                }
            }
        }

        // Stepped Barrow-Pine Half-Slab & Stair Treads from Gallery (dy = -5) into Sunken Sanctum Well (dy = -6)
        setIfInChunk(level, writeBox, 0, -5, -2, slabBottom);
        setIfInChunk(level, writeBox, 0, -5, 2, slabBottom);
        setIfInChunk(level, writeBox, -2, -5, 0, slabBottom);
        setIfInChunk(level, writeBox, 2, -5, 0, slabBottom);

        // 4. Connected Barrow-Pine Fence Gallery Balustrades (dy = -4, 16 connected fences in 8 pairs + 4 log pillars)
        int[][] galleryPillars = {{-3, -3}, {3, -3}, {-3, 3}, {3, 3}};
        for (int[] gp : galleryPillars) {
            for (int dy = -4; dy <= -2; dy++) {
                setIfInChunk(level, writeBox, gp[0], dy, gp[1], logY);
            }
        }
        BlockState baseFence = nonWaterlogged(pineFence.defaultBlockState());
        for (int zRail : new int[]{-3, 3}) {
            setIfInChunk(level, writeBox, -2, -4, zRail, baseFence);
            setIfInChunk(level, writeBox, -1, -4, zRail, baseFence);
            setIfInChunk(level, writeBox, 1, -4, zRail, baseFence);
            setIfInChunk(level, writeBox, 2, -4, zRail, baseFence);
        }
        for (int xRail : new int[]{-3, 3}) {
            setIfInChunk(level, writeBox, xRail, -4, -2, baseFence);
            setIfInChunk(level, writeBox, xRail, -4, -1, baseFence);
            setIfInChunk(level, writeBox, xRail, -4, 1, baseFence);
            setIfInChunk(level, writeBox, xRail, -4, 2, baseFence);
        }

        // 5. Covered South Vault Vestibule + Climbable Ladder & Stepped Landing Descent (dx = -1..+1, dz = 4..6)
        // Stepped interior landing at dz = 4..5
        setIfInChunk(level, writeBox, 0, -4, 5, slateBricks);
        setIfInChunk(level, writeBox, 0, -4, 4, configureStair(pineStairs, Direction.SOUTH, Half.BOTTOM));
        for (int dy = -3; dy <= 0; dy++) {
            setIfInChunk(level, writeBox, -1, dy, 5, slateBricks);
            setIfInChunk(level, writeBox, 1, dy, 5, slateBricks);
            setIfInChunk(level, writeBox, 0, dy, 6, slateBricks);
            // Climbable Ladder mounted on solid dz = 6 south shaft wall
            BlockState ladder = Blocks.LADDER.defaultBlockState()
                    .setValue(LadderBlock.FACING, Direction.NORTH)
                    .setValue(LadderBlock.WATERLOGGED, false);
            setIfInChunk(level, writeBox, 0, dy, 5, ladder);
        }
        // Covered South Surface Vestibule Hood (dx = -1..+1, dz = 5..6, dy = 1..3 — 0 outdoor lanterns!)
        for (int dz = 5; dz <= 6; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (Math.abs(dx) == 1 || dz == 6) {
                    setIfInChunk(level, writeBox, dx, 1, dz, slateBricks);
                    setIfInChunk(level, writeBox, dx, 2, dz, (dz == 6 && dx == 0) ? basaltY : slate);
                }
                setIfInChunk(level, writeBox, dx, 3, dz,
                        (Math.abs(dx) == 1) ? configureStair(pineStairs, dx < 0 ? Direction.EAST : Direction.WEST, Half.BOTTOM) : slabBottom);
            }
        }
        setIfInChunk(level, writeBox, 0, 1, 5, configureTrapdoor(pineTrapdoor, Direction.NORTH, Half.BOTTOM, false));
        setIfInChunk(level, writeBox, 0, 2, 5, air);

        // 6. Surface Ring of 8 Water-Worn Deep-Sea Slate & Polished Basalt Petrified Stone-Pine Pillars (0 outdoor lanterns!)
        for (int[] mp : PETRIFIED_MONOLITHS) {
            int px = mp[0];
            int pz = mp[1];
            int h = mp[2];
            setIfInChunk(level, writeBox, px, 0, pz, slateBricks);
            for (int dy = 1; dy <= h; dy++) {
                BlockState course;
                if (dy == 1) {
                    course = slate;
                } else if (dy == h) {
                    course = slateBricks;
                } else {
                    course = (dy % 2 == 0) ? basaltY : slate;
                }
                setIfInChunk(level, writeBox, px, dy, pz, course);
            }
            // Weathered unlit stone-pine slab cap (strictly 0 lanterns!)
            setIfInChunk(level, writeBox, px, h + 1, pz, configureSlab(Blocks.DEEPSLATE_BRICK_SLAB, SlabType.BOTTOM));

            // Orthogonal water-worn root buttresses at dy = 1
            int outX = px + (px > 0 ? 1 : -1);
            int outZ = pz + (pz > 0 ? 1 : -1);
            setIfInChunk(level, writeBox, outX, 0, pz, moss);
            setIfInChunk(level, writeBox, outX, 1, pz, slabBottom);
            setIfInChunk(level, writeBox, px, 0, outZ, blueIce);
            setIfInChunk(level, writeBox, px, 1, outZ, configureSlab(Blocks.DEEPSLATE_BRICK_SLAB, SlabType.BOTTOM));
        }
        // Natural Rime-Cap Mushrooms & Abyssal Lichen on weathered monolith bases
        setIfInChunk(level, writeBox, -7, 0, -5, moss);
        setIfInChunk(level, writeBox, -7, 1, -5, rimeCap.defaultBlockState());
        setIfInChunk(level, writeBox, 7, 0, -5, moss);
        setIfInChunk(level, writeBox, 7, 1, -5, rimeCap.defaultBlockState());
        setIfInChunk(level, writeBox, -3, 2, -5, configureLichen(abyssalLichen, Direction.NORTH, false));
        setIfInChunk(level, writeBox, 3, 2, -5, configureLichen(abyssalLichen, Direction.NORTH, false));

        // 7. Strictly Indoor Underground Vault Lighting, Furnishings & 2 Barrow-Pine Loot Chests (0 outdoor lanterns!)
        setIfInChunk(level, writeBox, 0, -1, -4, gillBlock.defaultBlockState());
        setIfInChunk(level, writeBox, 0, -1, 3, gillBlock.defaultBlockState());

        setIfInChunk(level, writeBox, -4, -2, -2, configureLantern(sporeLantern, true));
        setIfInChunk(level, writeBox, 4, -2, 2, configureLantern(sporeLantern, true));
        setIfInChunk(level, writeBox, -4, -2, 2, configureLantern(cryptLantern, true));
        setIfInChunk(level, writeBox, 4, -2, -2, configureLantern(cryptLantern, true));

        setIfInChunk(level, writeBox, -5, -4, -4, configureBarrel(pineBarrel, Direction.UP));
        setIfInChunk(level, writeBox, -5, -3, -4, pottedRimeCap.defaultBlockState());
        setIfInChunk(level, writeBox, 5, -4, -4, configureBarrel(pineBarrel, Direction.UP));
        setIfInChunk(level, writeBox, 5, -3, -4, pottedPineSapling.defaultBlockState());
        setIfInChunk(level, writeBox, -4, -4, -5, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, 4, -4, -5, Blocks.STONECUTTER.defaultBlockState());
        setIfInChunk(level, writeBox, -5, -4, 4, slabTop);
        setIfInChunk(level, writeBox, 5, -4, 4, slabTop);

        placeLootChest(level, writeBox, random, pineChest, getWestVaultChestPos(), Direction.EAST);
        placeLootChest(level, writeBox, random, pineChest, getEastVaultChestPos(), Direction.WEST);

        // 8. Compute and set FenceBlock NORTH/SOUTH/EAST/WEST boolean connections on all gallery railings
        connectAllFences(level, writeBox);
    }

    private void connectAllFences(WorldGenLevel level, BoundingBox writeBox) {
        BoundingBox connectBox = new BoundingBox(
                Math.max(this.boundingBox.minX(), writeBox.minX() - 1),
                this.boundingBox.minY(),
                Math.max(this.boundingBox.minZ(), writeBox.minZ() - 1),
                Math.min(this.boundingBox.maxX(), writeBox.maxX() + 1),
                this.boundingBox.maxY(),
                Math.min(this.boundingBox.maxZ(), writeBox.maxZ() + 1)
        );
        FenceConnectionHelper.connectFencesInBox(level, connectBox);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = connectBox.minY(); y <= connectBox.maxY(); y++) {
            for (int z = connectBox.minZ(); z <= connectBox.maxZ(); z++) {
                for (int x = connectBox.minX(); x <= connectBox.maxX(); x++) {
                    pos.set(x, y, z);
                    BlockState st = level.getBlockState(pos);
                    if (st.getBlock() instanceof FenceBlock) {
                        BlockState updated = st
                                .setValue(FenceBlock.NORTH, FenceConnectionHelper.canFenceConnectTo(level, pos, st, Direction.NORTH))
                                .setValue(FenceBlock.SOUTH, FenceConnectionHelper.canFenceConnectTo(level, pos, st, Direction.SOUTH))
                                .setValue(FenceBlock.EAST, FenceConnectionHelper.canFenceConnectTo(level, pos, st, Direction.EAST))
                                .setValue(FenceBlock.WEST, FenceConnectionHelper.canFenceConnectTo(level, pos, st, Direction.WEST));
                        if (updated != st) {
                            level.setBlock(pos.immutable(), updated, Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }
        }
    }

    private void fillDownwardFoundation(WorldGenLevel level, BoundingBox writeBox, int dx, int startDy, int dz, BlockState fill) {
        for (int dy = startDy; dy >= -8; dy--) {
            BlockPos p = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
            if (!writeBox.isInside(p)) {
                continue;
            }
            BlockState existing = level.getBlockState(p);
            if (existing.isAir() || existing.canBeReplaced() || !existing.getFluidState().isEmpty()) {
                level.setBlock(p, fill, Block.UPDATE_CLIENTS);
            } else {
                break;
            }
        }
    }

    private void setIfInChunk(WorldGenLevel level, BoundingBox writeBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (writeBox.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }

    private void placeLootChest(WorldGenLevel level, BoundingBox writeBox, RandomSource random,
                                Block chestBlock, BlockPos pos, Direction facing) {
        if (!writeBox.isInside(pos)) {
            return;
        }
        BlockState st = chestBlock.defaultBlockState();
        if (st.hasProperty(ChestBlock.FACING)) {
            st = st.setValue(ChestBlock.FACING, facing);
        }
        st = nonWaterlogged(st);
        level.setBlock(pos, st, Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(pos) instanceof RandomizableContainer container) {
            container.setLootTable(CHEST_LOOT, random.nextLong());
        } else {
            RandomizableContainer.setBlockEntityLootTable(level, random, pos, CHEST_LOOT);
        }
    }

    private static BoundingBox intersectBoxes(BoundingBox a, BoundingBox b) {
        int minX = Math.max(a.minX(), b.minX()), minY = Math.max(a.minY(), b.minY()), minZ = Math.max(a.minZ(), b.minZ());
        int maxX = Math.min(a.maxX(), b.maxX()), maxY = Math.min(a.maxY(), b.maxY()), maxZ = Math.min(a.maxZ(), b.maxZ());
        return (minX > maxX || minY > maxY || minZ > maxZ) ? null : new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private static BlockState axisLog(Block block, Direction.Axis axis) {
        BlockState st = block.defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    private static BlockState configureSlab(Block block, SlabType type) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(SlabBlock.TYPE)) st = st.setValue(SlabBlock.TYPE, type);
        return nonWaterlogged(st);
    }

    private static BlockState configureStair(Block block, Direction facing, Half half) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(StairBlock.FACING)) st = st.setValue(StairBlock.FACING, facing);
        if (st.hasProperty(StairBlock.HALF)) st = st.setValue(StairBlock.HALF, half);
        if (st.hasProperty(StairBlock.SHAPE)) st = st.setValue(StairBlock.SHAPE, StairsShape.STRAIGHT);
        return nonWaterlogged(st);
    }

    private static BlockState configureTrapdoor(Block block, Direction facing, Half half, boolean open) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(HorizontalDirectionalBlock.FACING)) st = st.setValue(HorizontalDirectionalBlock.FACING, facing);
        if (st.hasProperty(TrapDoorBlock.HALF)) st = st.setValue(TrapDoorBlock.HALF, half);
        if (st.hasProperty(TrapDoorBlock.OPEN)) st = st.setValue(TrapDoorBlock.OPEN, open);
        if (st.hasProperty(TrapDoorBlock.POWERED)) st = st.setValue(TrapDoorBlock.POWERED, false);
        return nonWaterlogged(st);
    }

    private static BlockState configureLichen(Block lichenBlock, Direction attachedFace, boolean waterlogged) {
        BlockState st = lichenBlock.defaultBlockState();
        var prop = MultifaceBlock.getFaceProperty(attachedFace);
        if (st.hasProperty(prop)) {
            st = st.setValue(prop, true);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, waterlogged);
        }
        return st;
    }

    private static BlockState configureBarrel(Block block, Direction facing) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BarrelBlock.FACING)) st = st.setValue(BarrelBlock.FACING, facing);
        return nonWaterlogged(st);
    }

    private static BlockState configureLantern(Block block, boolean hanging) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BlockStateProperties.HANGING)) st = st.setValue(BlockStateProperties.HANGING, hanging);
        return nonWaterlogged(st);
    }

    private static BlockState nonWaterlogged(BlockState state) {
        return state.hasProperty(BlockStateProperties.WATERLOGGED)
                ? state.setValue(BlockStateProperties.WATERLOGGED, false) : state;
    }

    private static Block resolveAbyssGlass() {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "abyss_essence_enriched_glass"))
                .or(() -> BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "essence_enriched_glass_abyss")))
                .or(() -> BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "abyss_glass")))
                .orElse(Blocks.CYAN_STAINED_GLASS);
    }

    private static Block resolveBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path)).orElse(fallback);
    }
}
