package ddraig.net.entropica.worldgen.structure.biome38;

import ddraig.net.entropica.Entropica;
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
 * Programmatic 3D generator for Biome #38 ({@code 4.38 Whispering Grove}) Landmark C:
 * {@code Whispering Moss Arch Bridge}.
 *
 * <ul>
 *   <li>Symmetrical covered footbridge ({@code dx = -7..+7, dz = -4..+4}) spanning a recessed watertight
 *       woodland {@link Blocks#WATER} stream channel ({@code dx = -2..+2, dz = -7..+7, dy = -2..0}) lined
 *       with {@code abyssal_root_stone}, {@link Blocks#CALCITE}, and {@code abyssal_lichen}.</li>
 *   <li>Stepped stone/slab bridge approaches ({@code dx = -7..-4} and {@code dx = +4..+7}) rising onto the
 *       covered {@code abyssal_spore_cypress_planks} &amp; {@link Blocks#MOSSY_STONE_BRICKS} bridge deck
 *       ({@code dx = -4..+4, dz = -3..+3, dy = +1}), framed by {@code lagoon_banyan_log} &amp;
 *       {@code abyssal_spore_cypress_log} corner/mid pillars and {@code 100%}-connected
 *       {@code abyssal_spore_cypress_fence} balustrades along {@code dz = -3} and {@code dz = +3}.</li>
 *   <li>Full solid hipped roof canopy ({@code dx = -5..+5, dz = -4..+4, dy = +5..+7}) of
 *       {@code whispering_moss} &amp; {@code abyssal_spore_cypress_slab} eaves sheltering {@code 2} indoor
 *       ceiling lanterns and {@code 2} {@code echoing_hush_chime}s ({@code 0} outdoor lanterns!).</li>
 *   <li>Dry watertight bankside under-abutment root-vault ({@code dx = -7..-3, dy = -6..-2, dz = -3..+3},
 *       accessed via a bankside {@code abyssal_spore_cypress_trapdoor} + {@link Blocks#LADDER} shaft) lit by
 *       {@code 2} indoor vault lanterns under a solid stone/moss ceiling and housing exact {@code 2}
 *       {@code abyssal_spore_cypress_chest}s ({@code entropica:chests/whispering_moss_arch_bridge}).</li>
 * </ul>
 */
public class WhisperingMossArchBridgePiece extends StructurePiece {

    public static final String PIECE_ID = "whispering_moss_arch_bridge_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = WhisperingMossArchBridgePiece::new;

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/whispering_moss_arch_bridge")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public WhisperingMossArchBridgePiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 9, baseY - 8, originZ - 8,
                originX + 9, baseY + 9, originZ + 8
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public WhisperingMossArchBridgePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 9);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 8);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 8);
    }

    private static StructurePieceType resolvePieceType() {
        return BuiltInRegistries.STRUCTURE_PIECE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, PIECE_ID))
                .orElse(FALLBACK_PIECE_TYPE);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
    }

    public BlockPos getNorthRootVaultChestPos() {
        return new BlockPos(this.originX - 4, this.baseY - 5, this.originZ - 2);
    }

    public BlockPos getSouthRootVaultChestPos() {
        return new BlockPos(this.originX - 4, this.baseY - 5, this.originZ + 2);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox writeBox = intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        Block rootStoneBlock = resolveBlock("abyssal_root_stone", Blocks.MOSSY_COBBLESTONE);
        Block whisperingMoss = resolveBlock("whispering_moss", Blocks.MOSS_BLOCK);
        Block abyssalLichen = resolveBlock("abyssal_lichen", Blocks.GLOW_LICHEN);

        Block cypressLog = resolveBlock("abyssal_spore_cypress_log", Blocks.SPRUCE_LOG);
        Block strippedCypressLog = resolveBlock("stripped_abyssal_spore_cypress_log", Blocks.STRIPPED_SPRUCE_LOG);
        Block cypressPlanks = resolveBlock("abyssal_spore_cypress_planks", Blocks.SPRUCE_PLANKS);
        Block cypressStairs = resolveBlock("abyssal_spore_cypress_stairs", Blocks.SPRUCE_STAIRS);
        Block cypressSlab = resolveBlock("abyssal_spore_cypress_slab", Blocks.SPRUCE_SLAB);
        Block cypressFence = resolveBlock("abyssal_spore_cypress_fence", Blocks.SPRUCE_FENCE);
        Block cypressTrapdoor = resolveBlock("abyssal_spore_cypress_trapdoor", Blocks.SPRUCE_TRAPDOOR);
        Block cypressBarrel = resolveBlock("abyssal_spore_cypress_barrel", Blocks.BARREL);
        Block cypressChest = resolveBlock("abyssal_spore_cypress_chest", Blocks.CHEST);

        Block banyanLog = resolveBlock("lagoon_banyan_log", Blocks.JUNGLE_LOG);
        Block strippedBanyanLog = resolveBlock("stripped_lagoon_banyan_log", Blocks.STRIPPED_JUNGLE_LOG);

        Block hushChime = resolveBlock("echoing_hush_chime", Blocks.SPORE_BLOSSOM);
        Block sporeLantern = resolveBlock("spore_warden_lantern", Blocks.LANTERN);

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState rootStone = rootStoneBlock.defaultBlockState();
        BlockState moss = whisperingMoss.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState mossyBricks = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        BlockState mossyBrickSlab = configureSlab(Blocks.MOSSY_STONE_BRICK_SLAB, SlabType.BOTTOM);

        BlockState cypressLogY = axisLog(cypressLog, Direction.Axis.Y);
        BlockState cypressStripX = axisLog(strippedCypressLog, Direction.Axis.X);
        BlockState banyanLogY = axisLog(banyanLog, Direction.Axis.Y);
        BlockState banyanStripX = axisLog(strippedBanyanLog, Direction.Axis.X);
        BlockState banyanStripZ = axisLog(strippedBanyanLog, Direction.Axis.Z);
        BlockState planks = cypressPlanks.defaultBlockState();
        BlockState slabBottom = configureSlab(cypressSlab, SlabType.BOTTOM);
        BlockState baseFence = nonWaterlogged(cypressFence.defaultBlockState());

        // 1. Clear above-ground footbridge & stream-bank air pocket (dx = -8..+8, dz = -7..+7, dy = 1..8)
        for (int dy = 1; dy <= 8; dy++) {
            for (int dx = -8; dx <= 8; dx++) {
                for (int dz = -7; dz <= 7; dz++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }
            }
        }

        // 2. Woodland Stream-Bank Terraces outside the stream channel (|dx| = 4..7, dz = -5..+5, dy = 0)
        for (int sideSign : new int[]{-1, 1}) {
            for (int ax = 4; ax <= 7; ax++) {
                int dx = sideSign * ax;
                for (int dz = -5; dz <= 5; dz++) {
                    BlockState bankTop;
                    if (Math.abs(dz) <= 2 && ax <= 6) {
                        bankTop = ((dx + dz) & 1) == 0 ? mossyBricks : calcite;
                    } else if (Math.abs(dz) == 3 && ax <= 6) {
                        bankTop = rootStone;
                    } else {
                        bankTop = ((dx + dz) & 1) == 0 ? moss : rootStone;
                    }
                    setIfInChunk(level, writeBox, dx, 0, dz, bankTop);
                    // Preserve West bankside root-vault volume (dx = -7..-3, dz = -3..+3, dy = -6..-1)
                    if (!(dx >= -7 && dx <= -3 && Math.abs(dz) <= 3)) {
                        fillDownwardSupport(level, writeBox, dx, -1, dz, rootStone);
                    }
                }
            }
        }

        // 3. Recessed Watertight Woodland Stream Channel (dx = -3..+3, dz = -7..+7, dy = -3..0)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                // Watertight stream bed at dy = -3
                BlockState bedBlock = (dx == 0 && (dz % 2 == 0)) ? calcite
                        : (((dx + dz) & 1) == 0 ? rootStone : calcite);
                if (!(dx == -3 && Math.abs(dz) <= 3)) {
                    setIfInChunk(level, writeBox, dx, -3, dz, bedBlock);
                    fillDownwardSupport(level, writeBox, dx, -4, dz, rootStone);
                }

                boolean bankWall = (Math.abs(dx) == 3 || Math.abs(dz) == 7);
                if (bankWall) {
                    for (int dy = -2; dy <= -1; dy++) {
                        BlockState liner = (Math.abs(dx) == 3 && Math.abs(dz) <= 3)
                                ? mossyBricks
                                : (((dx + dy + dz) & 1) == 0 ? rootStone : calcite);
                        setIfInChunk(level, writeBox, dx, dy, dz, liner);
                    }
                    BlockState bankCrest = (Math.abs(dx) == 3 && Math.abs(dz) <= 3)
                            ? mossyBricks
                            : (((dx + dz) & 1) == 0 ? moss : calcite);
                    setIfInChunk(level, writeBox, dx, 0, dz, bankCrest);
                } else {
                    // Crystal woodland stream water at dy = -2..-1 + vaulted arch channel air at dy = 0
                    setIfInChunk(level, writeBox, dx, -2, dz, water);
                    setIfInChunk(level, writeBox, dx, -1, dz, water);
                    setIfInChunk(level, writeBox, dx, 0, dz, air);
                }
            }
        }

        // Under-bridge acoustic arch springers (dy = 0) & bioluminescent Abyssal Lichen along stream banks
        for (int dz = -3; dz <= 3; dz++) {
            setIfInChunk(level, writeBox, -2, 0, dz, configureStair(Blocks.MOSSY_STONE_BRICK_STAIRS, Direction.WEST, Half.TOP));
            setIfInChunk(level, writeBox, 2, 0, dz, configureStair(Blocks.MOSSY_STONE_BRICK_STAIRS, Direction.EAST, Half.TOP));
        }
        for (int dz : new int[]{-5, -2, 2, 5}) {
            setIfInChunk(level, writeBox, -2, -2, dz, configureLichen(abyssalLichen, Direction.WEST, true));
            setIfInChunk(level, writeBox, 2, -2, dz, configureLichen(abyssalLichen, Direction.EAST, true));
        }
        setIfInChunk(level, writeBox, -2, 0, -4, configureLichen(abyssalLichen, Direction.WEST, false));
        setIfInChunk(level, writeBox, 2, 0, -4, configureLichen(abyssalLichen, Direction.EAST, false));
        setIfInChunk(level, writeBox, -2, 0, 4, configureLichen(abyssalLichen, Direction.WEST, false));
        setIfInChunk(level, writeBox, 2, 0, 4, configureLichen(abyssalLichen, Direction.EAST, false));

        // 4. Stepped Stone/Slab Bridge Approaches (dx = -7..-5 & +5..+7) + Covered Bridge Deck (dx = -4..+4, dz = -3..+3, dy = 1)
        for (int sideSign : new int[]{-1, 1}) {
            Direction stairToBridge = (sideSign < 0) ? Direction.EAST : Direction.WEST;
            int stepX = sideSign * 5;
            int outerSlabX = sideSign * 6;
            for (int dz = -2; dz <= 2; dz++) {
                setIfInChunk(level, writeBox, stepX, 1, dz, configureStair(cypressStairs, stairToBridge, Half.BOTTOM));
            }
            // Flanking low mossy-stone cheek-curbs at dz = -3 and dz = +3 (dy = 1 only — keeps dy = 2 clear!)
            setIfInChunk(level, writeBox, stepX, 1, -3, mossyBricks);
            setIfInChunk(level, writeBox, stepX, 1, 3, mossyBricks);
            setIfInChunk(level, writeBox, outerSlabX, 1, -3, mossyBrickSlab);
            setIfInChunk(level, writeBox, outerSlabX, 1, 3, mossyBrickSlab);
        }

        // Covered Bridge Deck across dx = -4..+4, dz = -3..+3 at dy = +1
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                BlockState deckBlock;
                if (Math.abs(dz) == 3) {
                    deckBlock = (dx == 0) ? calcite : mossyBricks;
                } else if (dz == 0) {
                    deckBlock = ((dx & 1) == 0) ? calcite : mossyBricks;
                } else {
                    deckBlock = planks;
                }
                setIfInChunk(level, writeBox, dx, 1, dz, deckBlock);
            }
        }

        // 5. Bridge Corner/Mid Timber Pillars (dy = 2..4) & 100%-Connected Abyssal Spore-Cypress Fence Balustrades
        for (int zSign : new int[]{-1, 1}) {
            int rz = zSign * 3;
            for (int dy = 2; dy <= 4; dy++) {
                setIfInChunk(level, writeBox, -4, dy, rz, banyanLogY);
                setIfInChunk(level, writeBox, 0, dy, rz, cypressLogY);
                setIfInChunk(level, writeBox, 4, dy, rz, banyanLogY);
            }
            for (int dx = -3; dx <= 3; dx++) {
                if (dx == 0) {
                    continue;
                }
                setIfInChunk(level, writeBox, dx, 2, rz, baseFence);
                setIfInChunk(level, writeBox, dx, 4, rz, cypressStripX);
            }
        }

        // 6. Full Solid Hipped Roof Canopy (dx = -5..+5, dz = -4..+4, dy = 5..7) of Whispering Moss & Cypress Slab Eaves
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                boolean outerEave = (Math.abs(dx) == 5 || Math.abs(dz) == 4);
                if (outerEave) {
                    setIfInChunk(level, writeBox, dx, 5, dz, slabBottom);
                } else if (dz == 0) {
                    setIfInChunk(level, writeBox, dx, 5, dz, banyanStripX);
                } else if (Math.abs(dx) == 4 || dx == 0) {
                    setIfInChunk(level, writeBox, dx, 5, dz, banyanStripZ);
                } else {
                    setIfInChunk(level, writeBox, dx, 5, dz, planks);
                }
            }
        }
        // Hipped Whispering Moss tier 1 at dy = 6 (dx = -4..+4, dz = -3..+3)
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                boolean cornerSlab = (Math.abs(dx) == 4 && Math.abs(dz) == 3);
                setIfInChunk(level, writeBox, dx, 6, dz, cornerSlab ? slabBottom : moss);
            }
        }
        // Hipped Whispering Moss ridge crown at dy = 7 (dx = -3..+3, dz = -1..+1) + side slab trim
        for (int dx = -3; dx <= 3; dx++) {
            setIfInChunk(level, writeBox, dx, 7, -2, slabBottom);
            setIfInChunk(level, writeBox, dx, 7, 2, slabBottom);
            for (int dz = -1; dz <= 1; dz++) {
                setIfInChunk(level, writeBox, dx, 7, dz, moss);
            }
        }

        // 7. 2 Indoor Ceiling Lanterns & 2 Echoing Hush Chimes strictly underneath the solid roof canopy (0 outdoor!)
        setIfInChunk(level, writeBox, -2, 4, 0, configureLantern(sporeLantern, true));
        setIfInChunk(level, writeBox, 2, 4, 0, configureLantern(Blocks.SOUL_LANTERN, true));
        setIfInChunk(level, writeBox, 0, 4, -2, configureChime(hushChime, Direction.SOUTH));
        setIfInChunk(level, writeBox, 0, 4, 2, configureChime(hushChime, Direction.NORTH));

        // 8. Dry Watertight Bankside Under-Abutment Root-Vault (dx = -7..-3, dy = -6..-2, dz = -3..+3)
        for (int dx = -7; dx <= -3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                fillDownwardSupport(level, writeBox, dx, -7, dz, rootStone);

                boolean wall = (dx == -7 || dx == -3 || Math.abs(dz) == 3);
                // Dry vault floor at dy = -6
                BlockState vaultFloor = (dx == -5 && Math.abs(dz) <= 1) ? calcite
                        : (((dx + dz) & 1) == 0 ? mossyBricks : rootStone);
                setIfInChunk(level, writeBox, dx, -6, dz, vaultFloor);

                // Solid watertight stone ceiling at dy = -1 (except bankside ladder shaft at dx = -6, dz = 2)
                if (!(dx == -6 && dz == 2)) {
                    BlockState vaultCeiling = ((dx + dz) & 1) == 0 ? mossyBricks : rootStone;
                    setIfInChunk(level, writeBox, dx, -1, dz, vaultCeiling);
                }

                // Watertight stone/timber vault walls & carved dry interior (dy = -5..-2)
                for (int dy = -5; dy <= -2; dy++) {
                    if (wall) {
                        boolean cornerPillar = (dx == -7 || dx == -3) && Math.abs(dz) == 3;
                        BlockState wallState = cornerPillar ? cypressLogY
                                : (dx == -3 ? mossyBricks : (((dx + dy + dz) & 1) == 0 ? rootStone : mossyBricks));
                        setIfInChunk(level, writeBox, dx, dy, dz, wallState);
                    } else {
                        setIfInChunk(level, writeBox, dx, dy, dz, air);
                    }
                }
            }
        }

        // Bankside Abyssal Spore-Cypress Trapdoor (dx = -6, dy = 0, dz = 2) + Ladder Shaft (dy = -5..-1)
        setIfInChunk(level, writeBox, -6, 0, 2, configureTrapdoor(cypressTrapdoor, Direction.EAST, Half.TOP, false));
        BlockState ladderEast = nonWaterlogged(Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST));
        for (int dy = -5; dy <= -1; dy++) {
            setIfInChunk(level, writeBox, -6, dy, 2, ladderEast);
        }

        // 2 strictly indoor vault lanterns beneath solid dy = -1..0 stone/moss ceiling + vault details & Exact 2 Chests
        setIfInChunk(level, writeBox, -5, -2, -1, configureLantern(sporeLantern, true));
        setIfInChunk(level, writeBox, -5, -2, 1, configureLantern(Blocks.SOUL_LANTERN, true));

        setIfInChunk(level, writeBox, -4, -5, 0, configureBarrel(cypressBarrel, Direction.WEST));
        setIfInChunk(level, writeBox, -6, -5, -2, Blocks.CRAFTING_TABLE.defaultBlockState());

        placeLootChest(level, writeBox, random, cypressChest, getNorthRootVaultChestPos(), Direction.WEST);
        placeLootChest(level, writeBox, random, cypressChest, getSouthRootVaultChestPos(), Direction.WEST);

        // 9. Explicitly connect all bridge balustrade fences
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

    private void fillDownwardSupport(WorldGenLevel level, BoundingBox writeBox, int dx, int startDy, int dz, BlockState fill) {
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

    private static BlockState configureChime(Block block, Direction facing) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BlockStateProperties.HANGING)) st = st.setValue(BlockStateProperties.HANGING, true);
        if (st.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            st = st.setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
        }
        return nonWaterlogged(st);
    }

    private static BlockState nonWaterlogged(BlockState state) {
        return state.hasProperty(BlockStateProperties.WATERLOGGED)
                ? state.setValue(BlockStateProperties.WATERLOGGED, false) : state;
    }

    private static Block resolveBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path))
                .orElse(fallback);
    }
}
