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
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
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
 * Programmatic 3D generator for Biome #38 ({@code 4.38 Whispering Grove}) Landmark B:
 * {@code Whispering Cypress Pool-House}.
 *
 * <ul>
 *   <li>Watertight recessed crystal {@link Blocks#WATER} spring pool ({@code dx = -7..+7, dy = -3..0, dz = -6..+7})
 *       rimmed in {@code abyssal_root_stone}, {@link Blocks#CALCITE}, and {@code whispering_moss}, with flush
 *       {@link Blocks#SEA_LANTERN} &amp; {@code abyssal_lantern_cap_gill_block} pool-bed glow tiles.</li>
 *   <li>Stilted {@code abyssal_spore_cypress_log} pilings supporting a wrap-around wooden deck
 *       ({@code dx = -6..+6, dz = -5..+6, dy = +1}) bordered by a {@code 100%}-connected
 *       {@code abyssal_spore_cypress_fence} perimeter rail anchored into corner timber posts, plus front
 *       stair/slab shore steps at {@code dz = -6}.</li>
 *   <li>Cozy enclosed {@code abyssal_spore_cypress_planks}, {@code lagoon_banyan_log}, &amp;
 *       {@code abyssal_root_stone} hermit cottage with {@code abyss_glass_pane} &amp;
 *       {@code overgrowth_glass_pane} windows, an indoor moon-pool {@code abyssal_spore_cypress_trapdoor}
 *       fishing hatch, stepped living roof ({@code dy = +5..+8}) of {@code whispering_moss} &amp;
 *       {@code abyssal_spore_cypress_slab} eaves, {@code 2} {@code echoing_hush_chime}s beneath the roofed
 *       porch corners, {@code 4} strictly indoor ceiling lanterns ({@code 0} outdoor lanterns!), and exact
 *       {@code 2} {@code abyssal_spore_cypress_chest}s ({@code entropica:chests/whispering_cypress_pool_house}).</li>
 * </ul>
 */
public class WhisperingCypressPoolHousePiece extends StructurePiece {

    public static final String PIECE_ID = "whispering_cypress_pool_house_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = WhisperingCypressPoolHousePiece::new;

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/whispering_cypress_pool_house")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public WhisperingCypressPoolHousePiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 9, baseY - 6, originZ - 8,
                originX + 9, baseY + 10, originZ + 9
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public WhisperingCypressPoolHousePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 9);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 6);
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

    public BlockPos getWestPoolHouseChestPos() {
        return new BlockPos(this.originX - 3, this.baseY + 2, this.originZ - 2);
    }

    public BlockPos getEastPoolHouseChestPos() {
        return new BlockPos(this.originX + 3, this.baseY + 2, this.originZ + 2);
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

        Block cypressLog = resolveBlock("abyssal_spore_cypress_log", Blocks.SPRUCE_LOG);
        Block strippedCypressLog = resolveBlock("stripped_abyssal_spore_cypress_log", Blocks.STRIPPED_SPRUCE_LOG);
        Block cypressPlanks = resolveBlock("abyssal_spore_cypress_planks", Blocks.SPRUCE_PLANKS);
        Block cypressStairs = resolveBlock("abyssal_spore_cypress_stairs", Blocks.SPRUCE_STAIRS);
        Block cypressSlab = resolveBlock("abyssal_spore_cypress_slab", Blocks.SPRUCE_SLAB);
        Block cypressFence = resolveBlock("abyssal_spore_cypress_fence", Blocks.SPRUCE_FENCE);
        Block cypressDoor = resolveBlock("abyssal_spore_cypress_door", Blocks.SPRUCE_DOOR);
        Block cypressTrapdoor = resolveBlock("abyssal_spore_cypress_trapdoor", Blocks.SPRUCE_TRAPDOOR);
        Block cypressBarrel = resolveBlock("abyssal_spore_cypress_barrel", Blocks.BARREL);
        Block cypressChest = resolveBlock("abyssal_spore_cypress_chest", Blocks.CHEST);

        Block banyanLog = resolveBlock("lagoon_banyan_log", Blocks.JUNGLE_LOG);
        Block strippedBanyanLog = resolveBlock("stripped_lagoon_banyan_log", Blocks.STRIPPED_JUNGLE_LOG);

        Block abyssPane = resolveBlock("abyss_glass_pane", Blocks.CYAN_STAINED_GLASS_PANE);
        Block overgrowthPane = resolveBlock("overgrowth_glass_pane", Blocks.GREEN_STAINED_GLASS_PANE);
        Block gillBlock = resolveBlock("abyssal_lantern_cap_gill_block", Blocks.SEA_LANTERN);
        Block hushChime = resolveBlock("echoing_hush_chime", Blocks.SPORE_BLOSSOM);
        Block sporeLantern = resolveBlock("spore_warden_lantern", Blocks.LANTERN);

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState rootStone = rootStoneBlock.defaultBlockState();
        BlockState moss = whisperingMoss.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState seaLantern = Blocks.SEA_LANTERN.defaultBlockState();
        BlockState gillGlow = gillBlock.defaultBlockState();

        BlockState cypressLogY = axisLog(cypressLog, Direction.Axis.Y);
        BlockState cypressStripX = axisLog(strippedCypressLog, Direction.Axis.X);
        BlockState cypressStripZ = axisLog(strippedCypressLog, Direction.Axis.Z);
        BlockState banyanLogY = axisLog(banyanLog, Direction.Axis.Y);
        BlockState banyanStripX = axisLog(strippedBanyanLog, Direction.Axis.X);
        BlockState banyanStripZ = axisLog(strippedBanyanLog, Direction.Axis.Z);
        BlockState planks = cypressPlanks.defaultBlockState();
        BlockState slabBottom = configureSlab(cypressSlab, SlabType.BOTTOM);
        BlockState slabTop = configureSlab(cypressSlab, SlabType.TOP);
        BlockState baseFence = nonWaterlogged(cypressFence.defaultBlockState());

        // 1. Clear above-ground air envelope (dx = -8..+8, dz = -7..+8, dy = 1..9)
        for (int dy = 1; dy <= 9; dy++) {
            for (int dx = -8; dx <= 8; dx++) {
                for (int dz = -7; dz <= 8; dz++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }
            }
        }

        // 2. Watertight Recessed Crystal Water Spring Pool (dx = -7..+7, dy = -3..0, dz = -6..+7)
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -6; dz <= 7; dz++) {
                boolean rimWall = (dx == -7 || dx == 7 || dz == -6 || dz == 7);
                if (rimWall) {
                    for (int dy = -3; dy <= -1; dy++) {
                        BlockState liner = ((dx + dy + dz) & 1) == 0 ? rootStone : calcite;
                        setIfInChunk(level, writeBox, dx, dy, dz, liner);
                    }
                    // Surface rim crowned in Abyssal Root-Stone, Calcite, and Whispering Moss
                    BlockState topRim;
                    if (dz == -6 && Math.abs(dx) <= 2) {
                        topRim = calcite;
                    } else if (((dx + dz) % 3) == 0) {
                        topRim = calcite;
                    } else if (((dx + dz) & 1) == 0) {
                        topRim = moss;
                    } else {
                        topRim = rootStone;
                    }
                    setIfInChunk(level, writeBox, dx, 0, dz, topRim);
                    fillDownwardSupport(level, writeBox, dx, -4, dz, rootStone);
                } else {
                    // Watertight pool bed at dy = -3 with flush Sea Lantern & Abyssal Lantern-Cap Gill glow
                    BlockState poolFloor;
                    if (dx == 0 && dz == 0) {
                        poolFloor = seaLantern;
                    } else if (Math.abs(dx) == 3 && Math.abs(dz) == 2) {
                        poolFloor = ((dx * dz) > 0) ? gillGlow : seaLantern;
                    } else if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
                        poolFloor = calcite;
                    } else {
                        poolFloor = ((dx + dz) & 1) == 0 ? rootStone : calcite;
                    }
                    setIfInChunk(level, writeBox, dx, -3, dz, poolFloor);
                    fillDownwardSupport(level, writeBox, dx, -4, dz, rootStone);

                    // Crystal spring water filling dy = -2..0
                    for (int dy = -2; dy <= 0; dy++) {
                        setIfInChunk(level, writeBox, dx, dy, dz, water);
                    }
                }
            }
        }

        // North shore threshold apron at dz = -7, dx = -2..+2 (flush at dy = 0) + stairs/slab steps at dz = -6, dy = +1
        for (int dx = -2; dx <= 2; dx++) {
            setIfInChunk(level, writeBox, dx, 0, -7, Math.abs(dx) == 2 ? moss : rootStone);
            fillDownwardSupport(level, writeBox, dx, -1, -7, rootStone);
        }
        for (int dx = -1; dx <= 1; dx++) {
            setIfInChunk(level, writeBox, dx, 1, -6, configureStair(cypressStairs, Direction.SOUTH, Half.BOTTOM));
        }
        setIfInChunk(level, writeBox, -2, 1, -6, slabBottom);
        setIfInChunk(level, writeBox, 2, 1, -6, slabBottom);

        // 3. Stilted Abyssal Spore-Cypress Log Pilings rising from the pool bed (dy = -2..0)
        int[][] pilingCoords = {
                {-6, -5}, {-2, -5}, {2, -5}, {6, -5},
                {-6, 0}, {6, 0},
                {-6, 6}, {0, 6}, {6, 6},
                {-4, -3}, {4, -3}, {-4, 3}, {4, 3}
        };
        for (int[] pc : pilingCoords) {
            for (int dy = -2; dy <= 0; dy++) {
                setIfInChunk(level, writeBox, pc[0], dy, pc[1], cypressLogY);
            }
        }

        // 4. Wrap-Around Stilted Wooden Deck & Cottage Floor Platform (dx = -6..+6, dz = -5..+6, dy = +1)
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -5; dz <= 6; dz++) {
                BlockState deckState;
                if (dx == 0 && dz == 0) {
                    // Indoor moon-pool Abyssal Spore-Cypress Trapdoor fishing hatch over crystal pool below
                    deckState = configureTrapdoor(cypressTrapdoor, Direction.SOUTH, Half.TOP, false);
                } else if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
                    deckState = calcite;
                } else if (Math.abs(dx) <= 4 && Math.abs(dz) <= 3
                        && (Math.abs(dx) == 4 || Math.abs(dz) == 3)) {
                    // Cottage foundation sill ring
                    deckState = ((dx + dz) & 1) == 0 ? rootStone : planks;
                } else if (Math.abs(dx) == 6 && (dz == -5 || dz == 6)) {
                    deckState = cypressLogY;
                } else if (Math.abs(dx) == 6) {
                    deckState = cypressStripZ;
                } else if (dz == -5 || dz == 6) {
                    deckState = cypressStripX;
                } else {
                    deckState = planks;
                }
                setIfInChunk(level, writeBox, dx, 1, dz, deckState);
            }
        }

        // 5. Corner Timber Porch Posts (dy = 2..4) & 100%-Connected Abyssal Spore-Cypress Fence Deck Rail (dy = 2)
        int[][] tallDeckPosts = {
                {-6, -5}, {6, -5}, {-6, 6}, {6, 6},
                {-2, -5}, {2, -5}
        };
        for (int[] post : tallDeckPosts) {
            for (int dy = 2; dy <= 4; dy++) {
                setIfInChunk(level, writeBox, post[0], dy, post[1], banyanLogY);
            }
        }
        // Mid-span timber rail posts at dy = 2
        setIfInChunk(level, writeBox, -6, 2, 0, cypressLogY);
        setIfInChunk(level, writeBox, 6, 2, 0, cypressLogY);
        setIfInChunk(level, writeBox, 0, 2, 6, cypressLogY);

        // North fence runs flanking the shore step opening (dx = -5..-3 and dx = +3..+5 at dz = -5)
        for (int dx = -5; dx <= -3; dx++) {
            setIfInChunk(level, writeBox, dx, 2, -5, baseFence);
        }
        for (int dx = 3; dx <= 5; dx++) {
            setIfInChunk(level, writeBox, dx, 2, -5, baseFence);
        }
        // West & East boardwalk fence runs (dz = -4..-1 and dz = +1..+5 at dx = -6 and dx = +6)
        for (int dz = -4; dz <= 5; dz++) {
            if (dz == 0) {
                continue;
            }
            setIfInChunk(level, writeBox, -6, 2, dz, baseFence);
            setIfInChunk(level, writeBox, 6, 2, dz, baseFence);
        }
        // South veranda fence runs (dx = -5..-1 and dx = +1..+5 at dz = 6)
        for (int dx = -5; dx <= 5; dx++) {
            if (dx == 0) {
                continue;
            }
            setIfInChunk(level, writeBox, dx, 2, 6, baseFence);
        }

        // 6. Cozy Hermit Cottage Walls (dx = -4..+4, dz = -3..+3, dy = 2..4) + Abyss & Overgrowth Glass Pane Windows
        for (int dy = 2; dy <= 4; dy++) {
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    boolean edgeX = (Math.abs(dx) == 4);
                    boolean edgeZ = (Math.abs(dz) == 3);
                    if (!edgeX && !edgeZ) {
                        continue;
                    }
                    boolean isCorner = edgeX && edgeZ;
                    boolean isDoorFrame = edgeZ && Math.abs(dx) == 2;
                    if (isCorner || isDoorFrame) {
                        setIfInChunk(level, writeBox, dx, dy, dz, banyanLogY);
                    } else if (edgeZ && dx == 0 && (dy == 2 || dy == 3)) {
                        // North front door & South veranda door placed below
                    } else if ((dy == 3 || dy == 4) && edgeZ && Math.abs(dx) == 3) {
                        setIfInChunk(level, writeBox, dx, dy, dz, configurePane(overgrowthPane, Direction.Axis.X));
                    } else if ((dy == 3 || dy == 4) && edgeX && Math.abs(dz) <= 1) {
                        setIfInChunk(level, writeBox, dx, dy, dz, configurePane(abyssPane, Direction.Axis.Z));
                    } else if (dy == 2) {
                        setIfInChunk(level, writeBox, dx, dy, dz, ((dx + dz) & 1) == 0 ? rootStone : calcite);
                    } else {
                        setIfInChunk(level, writeBox, dx, dy, dz, planks);
                    }
                }
            }
        }
        placeDoor(level, writeBox, cypressDoor, 0, 2, -3, Direction.SOUTH);
        placeDoor(level, writeBox, cypressDoor, 0, 2, 3, Direction.NORTH);

        // 7. Stepped Living Roof (dy = 5..8) of Whispering Moss & Abyssal Spore-Cypress Slab Eaves
        // dy = 5: solid cottage & porch ceiling across dx = -5..+5, dz = -4..+5 + outer TOP-slab porch eaves
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -5; dz <= 6; dz++) {
                boolean outerEave = (Math.abs(dx) == 6 || dz == -5 || dz == 6);
                if (outerEave) {
                    setIfInChunk(level, writeBox, dx, 5, dz, slabTop);
                } else if (Math.abs(dx) == 4 && Math.abs(dz) <= 3) {
                    setIfInChunk(level, writeBox, dx, 5, dz, banyanStripZ);
                } else if (Math.abs(dz) == 3 && Math.abs(dx) <= 4) {
                    setIfInChunk(level, writeBox, dx, 5, dz, banyanStripX);
                } else if (dx == 0 || dz == 0) {
                    setIfInChunk(level, writeBox, dx, 5, dz, dz == 0 ? cypressStripX : cypressStripZ);
                } else {
                    setIfInChunk(level, writeBox, dx, 5, dz, planks);
                }
            }
        }
        // dy = 6: Whispering Moss blanket tier 1 across dx = -5..+5, dz = -4..+4 + South veranda eave slab row
        for (int dx = -5; dx <= 5; dx++) {
            setIfInChunk(level, writeBox, dx, 6, 5, slabBottom);
            for (int dz = -4; dz <= 4; dz++) {
                boolean cornerTrim = (Math.abs(dx) == 5 && Math.abs(dz) == 4);
                setIfInChunk(level, writeBox, dx, 6, dz, cornerTrim ? slabBottom : moss);
            }
        }
        // dy = 7: Whispering Moss tier 2 across dx = -3..+3, dz = -2..+2 with cypress slab collar
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                boolean collar = (Math.abs(dx) == 4 || Math.abs(dz) == 3);
                if (collar) {
                    if (!(Math.abs(dx) == 4 && Math.abs(dz) == 3)) {
                        setIfInChunk(level, writeBox, dx, 7, dz, slabBottom);
                    }
                } else {
                    setIfInChunk(level, writeBox, dx, 7, dz, moss);
                }
            }
        }
        // dy = 8: Living Whispering Moss ridge crown across dx = -2..+2, dz = -1..+1
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                setIfInChunk(level, writeBox, dx, 8, dz, moss);
            }
        }

        // 8. 2 Echoing Hush Chimes hung beneath the roofed front porch corners + 4 Strictly Indoor Ceiling Lanterns
        setIfInChunk(level, writeBox, -5, 4, -4, configureChime(hushChime, Direction.SOUTH));
        setIfInChunk(level, writeBox, 5, 4, -4, configureChime(hushChime, Direction.SOUTH));

        // 4 strictly indoor ceiling lanterns inside the enclosed cottage (under solid dy = 5..8 roof — 0 outdoor!)
        setIfInChunk(level, writeBox, -2, 4, -1, configureLantern(sporeLantern, true));
        setIfInChunk(level, writeBox, 2, 4, -1, configureLantern(Blocks.SOUL_LANTERN, true));
        setIfInChunk(level, writeBox, -2, 4, 1, configureLantern(Blocks.SOUL_LANTERN, true));
        setIfInChunk(level, writeBox, 2, 4, 1, configureLantern(sporeLantern, true));

        // 9. Cozy Cottage Furnishings & Exact 2 Abyssal Spore-Cypress Chests
        BlockState fullCauldron = Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3);
        setIfInChunk(level, writeBox, -3, 2, 2, Blocks.CRAFTING_TABLE.defaultBlockState());
        setIfInChunk(level, writeBox, 3, 2, -2, fullCauldron);
        setIfInChunk(level, writeBox, -2, 2, -2, configureBarrel(cypressBarrel, Direction.UP));
        setIfInChunk(level, writeBox, 2, 2, 2, configureBarrel(cypressBarrel, Direction.UP));

        placeLootChest(level, writeBox, random, cypressChest, getWestPoolHouseChestPos(), Direction.SOUTH);
        placeLootChest(level, writeBox, random, cypressChest, getEastPoolHouseChestPos(), Direction.NORTH);

        // 10. Explicitly connect all wrap-around deck fences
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
        for (int dy = startDy; dy >= -6; dy--) {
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

    private void placeDoor(WorldGenLevel level, BoundingBox writeBox, Block doorBlock, int dx, int dy, int dz, Direction facing) {
        BlockState base = doorBlock.defaultBlockState();
        if (base.hasProperty(DoorBlock.FACING)) base = base.setValue(DoorBlock.FACING, facing);
        if (base.hasProperty(DoorBlock.HINGE)) base = base.setValue(DoorBlock.HINGE, DoorHingeSide.LEFT);
        if (base.hasProperty(DoorBlock.OPEN)) base = base.setValue(DoorBlock.OPEN, false);
        BlockState lower = base.hasProperty(DoorBlock.HALF) ? base.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER) : base;
        BlockState upper = base.hasProperty(DoorBlock.HALF) ? base.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER) : base;
        setIfInChunk(level, writeBox, dx, dy, dz, lower);
        setIfInChunk(level, writeBox, dx, dy + 1, dz, upper);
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

    private static BlockState configurePane(Block block, Direction.Axis wallAxis) {
        BlockState st = nonWaterlogged(block.defaultBlockState());
        if (wallAxis == Direction.Axis.X) {
            if (st.hasProperty(CrossCollisionBlock.EAST)) st = st.setValue(CrossCollisionBlock.EAST, true);
            if (st.hasProperty(CrossCollisionBlock.WEST)) st = st.setValue(CrossCollisionBlock.WEST, true);
        } else {
            if (st.hasProperty(CrossCollisionBlock.NORTH)) st = st.setValue(CrossCollisionBlock.NORTH, true);
            if (st.hasProperty(CrossCollisionBlock.SOUTH)) st = st.setValue(CrossCollisionBlock.SOUTH, true);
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
