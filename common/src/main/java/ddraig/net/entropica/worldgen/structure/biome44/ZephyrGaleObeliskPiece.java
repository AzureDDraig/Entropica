package ddraig.net.entropica.worldgen.structure.biome44;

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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Canonical Structure 11 Debut — {@code Zephyr Gale Obelisk} ({@code entropica:zephyr_gale_obelisk}):
 * <ul>
 *   <li>{@code 9x9} bluff plinth tapering to a {@code 7x7} mid-shaft and {@code 5x5} upper shaft ({@code ~18} blocks tall).</li>
 *   <li>Hollow {@code 3x3} central updraft shaft paved at {@code baseY + 1} with {@code 9x entropica:zephyr_updraft_grate}
 *       ({@code powered = true} over hidden {@code Redstone Block}s at {@code baseY}) projecting a full 22-block wind column.</li>
 *   <li>Four cardinal {@code 3}-block-tall arched/linteled doorways armed with {@code Heavy Weighted Pressure Plate}s over
 *       {@code Polished Andesite} flanked by {@code Charged Fulgurite} &amp; outward {@code Dispenser} Hurricane Blowout nozzles.</li>
 *   <li>{@code 5x5} rimmed {@code Polished Andesite} &amp; {@code Weathered Cut Copper} summit platform ({@code baseY + 16..18})
 *       with {@code 4} corner {@code Exposed Copper} + {@code Lightning Rod} conductors and {@code 2} summit sky-chests.</li>
 * </ul>
 */
public class ZephyrGaleObeliskPiece extends StructurePiece {

    public static final String PIECE_ID = "zephyr_gale_obelisk_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = ZephyrGaleObeliskPiece::new;

    public static final ResourceKey<LootTable> ZEPHYR_GALE_OBELISK_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/zephyr_gale_obelisk")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public ZephyrGaleObeliskPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 7, baseY - 4, originZ - 7,
                originX + 7, baseY + 20, originZ + 7
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public ZephyrGaleObeliskPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 7);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 4);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 7);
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

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox writeBox = intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState polishedAndesite = Blocks.POLISHED_ANDESITE.defaultBlockState();
        BlockState redstoneBlock = Blocks.REDSTONE_BLOCK.defaultBlockState();
        BlockState goldPlate = Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE.defaultBlockState();
        BlockState weatheredCutCopper = Blocks.WEATHERED_CUT_COPPER.defaultBlockState();
        BlockState topWeatheredCopperSlab = Blocks.WEATHERED_CUT_COPPER_SLAB.defaultBlockState()
                .setValue(SlabBlock.TYPE, SlabType.TOP);
        BlockState exposedCopper = Blocks.EXPOSED_COPPER.defaultBlockState();
        BlockState lightningRod = Blocks.LIGHTNING_ROD.defaultBlockState();
        BlockState grassBlock = Blocks.GRASS_BLOCK.defaultBlockState();

        BlockState overgrownStone = resolveBlock("overgrown_stone", Blocks.STONE).defaultBlockState();
        Block pineLogBlock = resolveBlock("silver_pine_log", Blocks.SPRUCE_LOG);
        BlockState pineLogY = axisLog(pineLogBlock, Direction.Axis.Y);
        BlockState pineFence = resolveBlock("silver_pine_fence", Blocks.SPRUCE_FENCE).defaultBlockState();
        BlockState chargedFulgurite = resolveBlock("charged_fulgurite", Blocks.SEA_LANTERN).defaultBlockState();
        BlockState stormGlass = resolveBlock("storm_glass", Blocks.CYAN_STAINED_GLASS).defaultBlockState();
        Block grateBlock = resolveBlock("zephyr_updraft_grate", Blocks.WAXED_COPPER_GRATE);
        BlockState poweredGrate = withBoolProperty(grateBlock.defaultBlockState(), "powered", true);
        BlockState galeThistle = resolveBlock("gale_thistle", Blocks.DEAD_BUSH).defaultBlockState();
        BlockState zephyrGlassGrass = resolveBlock("zephyr_glass_grass", Blocks.FERN).defaultBlockState();
        Block summitChest = resolveBlock("silver_pine_chest", Blocks.CHEST);

        // 1. Clear obelisk air envelope & build bluff plinth foundation + base planter collar
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                if (cheb == 6 && Math.abs(dx) > 2 && Math.abs(dz) > 2) {
                    continue;
                }
                fillDownwardSupport(level, writeBox, dx, -1, dz, cheb >= 5 ? overgrownStone : andesite);
                for (int dy = 1; dy <= 20; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }

                if (cheb <= 1) {
                    // Hidden Redstone power bed at baseY directly beneath the 3x3 Updraft Grate floor!
                    setIfInChunk(level, writeBox, dx, 0, dz, redstoneBlock);
                } else if (cheb <= 3) {
                    setIfInChunk(level, writeBox, dx, 0, dz, andesite);
                } else if (cheb == 4) {
                    setIfInChunk(level, writeBox, dx, 0, dz, overgrownStone);
                } else if (cheb == 5) {
                    boolean cardinalPorch = (Math.abs(dx) <= 1 || Math.abs(dz) <= 1);
                    if (cardinalPorch) {
                        setIfInChunk(level, writeBox, dx, 0, dz, overgrownStone);
                        setIfInChunk(level, writeBox, dx, 1, dz, polishedAndesite);
                    } else if (Math.abs(dx) <= 4 && Math.abs(dz) <= 4) {
                        setIfInChunk(level, writeBox, dx, 0, dz, overgrownStone);
                    } else if (Math.abs(dx) == 5 && Math.abs(dz) == 5) {
                        setIfInChunk(level, writeBox, dx, 0, dz, overgrownStone);
                    } else {
                        // Planter beds around the base plinth (dx/dz = +-5, offset 2..4)
                        setIfInChunk(level, writeBox, dx, 0, dz, grassBlock);
                        BlockState flora = ((Math.abs(dx) + Math.abs(dz)) % 2 == 0) ? galeThistle : zephyrGlassGrass;
                        setIfInChunk(level, writeBox, dx, 1, dz, flora);
                    }
                } else {
                    // cheb == 6 cardinal approach steps leading smoothly onto the dy = 1 porch
                    if (Math.abs(dx) <= 1 && dz == -6) {
                        setIfInChunk(level, writeBox, dx, 0, dz, overgrownStone);
                        setIfInChunk(level, writeBox, dx, 1, dz, stair(Blocks.POLISHED_ANDESITE_STAIRS, Direction.SOUTH, Half.BOTTOM));
                    } else if (Math.abs(dx) <= 1 && dz == 6) {
                        setIfInChunk(level, writeBox, dx, 0, dz, overgrownStone);
                        setIfInChunk(level, writeBox, dx, 1, dz, stair(Blocks.POLISHED_ANDESITE_STAIRS, Direction.NORTH, Half.BOTTOM));
                    } else if (Math.abs(dz) <= 1 && dx == -6) {
                        setIfInChunk(level, writeBox, dx, 0, dz, overgrownStone);
                        setIfInChunk(level, writeBox, dx, 1, dz, stair(Blocks.POLISHED_ANDESITE_STAIRS, Direction.EAST, Half.BOTTOM));
                    } else if (Math.abs(dz) <= 1 && dx == 6) {
                        setIfInChunk(level, writeBox, dx, 0, dz, overgrownStone);
                        setIfInChunk(level, writeBox, dx, 1, dz, stair(Blocks.POLISHED_ANDESITE_STAIRS, Direction.WEST, Half.BOTTOM));
                    }
                }
            }
        }

        // 2. Base Chamber Floor (baseY + 1): 3x3 Powered Zephyr Updraft Grates + Polished Andesite Deck
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                if (cheb <= 1) {
                    BlockPos gratePos = new BlockPos(this.originX + dx, this.baseY + 1, this.originZ + dz);
                    if (writeBox.isInside(gratePos)) {
                        level.setBlock(gratePos, poweredGrate, Block.UPDATE_CLIENTS);
                        try {
                            level.scheduleTick(gratePos, poweredGrate.getBlock(), 2);
                        } catch (Throwable ignored) {
                        }
                    }
                } else if (cheb == 2 || cheb == 3) {
                    boolean runeCorner = Math.abs(dx) == 2 && Math.abs(dz) == 2;
                    setIfInChunk(level, writeBox, dx, 1, dz, runeCorner ? chargedFulgurite : polishedAndesite);
                } else {
                    boolean corner = Math.abs(dx) == 4 && Math.abs(dz) == 4;
                    setIfInChunk(level, writeBox, dx, 1, dz, corner ? pineLogY : overgrownStone);
                }
            }
        }

        // 3. Lower 9x9 Bluff Plinth Walls (dy = 2..5) & 4 Cardinal Hurricane Blowout Trap Doorways
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                if (cheb <= 1) {
                    continue; // Keep central 3x3 updraft shaft strictly open!
                }
                if (cheb == 4) {
                    boolean corner = Math.abs(dx) == 4 && Math.abs(dz) == 4;
                    if (corner) {
                        for (int dy = 2; dy <= 5; dy++) {
                            setIfInChunk(level, writeBox, dx, dy, dz, dy == 5 ? polishedAndesite : pineLogY);
                        }
                        continue;
                    }

                    boolean northWall = (dz == -4);
                    boolean southWall = (dz == 4);
                    boolean westWall = (dx == -4);
                    boolean eastWall = (dx == 4);
                    int coord = (northWall || southWall) ? dx : dz;
                    Direction outward = northWall ? Direction.NORTH
                            : (southWall ? Direction.SOUTH : (westWall ? Direction.WEST : Direction.EAST));

                    if (coord == 0) {
                        // 3-block-tall doorway threshold (dy = 2..4 open) with Hurricane Blowout Gold Pressure Plate!
                        setIfInChunk(level, writeBox, dx, 1, dz, polishedAndesite);
                        setIfInChunk(level, writeBox, dx, 2, dz, goldPlate);
                        setIfInChunk(level, writeBox, dx, 3, dz, air);
                        setIfInChunk(level, writeBox, dx, 4, dz, air);
                        setIfInChunk(level, writeBox, dx, 5, dz, chargedFulgurite);
                    } else if (Math.abs(coord) == 1) {
                        // Flanking Charged Fulgurite rune jambs & outward Dispenser wind-jet blocks + arch lintel
                        setIfInChunk(level, writeBox, dx, 1, dz, chargedFulgurite);
                        setIfInChunk(level, writeBox, dx, 2, dz, chargedFulgurite);
                        BlockState disp = Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, outward);
                        setIfInChunk(level, writeBox, dx, 3, dz, disp);
                        setIfInChunk(level, writeBox, dx, 4, dz, polishedAndesite);
                        setIfInChunk(level, writeBox, dx, 5, dz, polishedAndesite);
                    } else if (Math.abs(coord) == 2) {
                        setIfInChunk(level, writeBox, dx, 2, dz, polishedAndesite);
                        setIfInChunk(level, writeBox, dx, 3, dz, stormGlass);
                        setIfInChunk(level, writeBox, dx, 4, dz, stormGlass);
                        setIfInChunk(level, writeBox, dx, 5, dz, stair(Blocks.POLISHED_ANDESITE_STAIRS, outward.getOpposite(), Half.BOTTOM));
                    } else {
                        setIfInChunk(level, writeBox, dx, 2, dz, andesite);
                        setIfInChunk(level, writeBox, dx, 3, dz, andesite);
                        setIfInChunk(level, writeBox, dx, 4, dz, polishedAndesite);
                        setIfInChunk(level, writeBox, dx, 5, dz, stair(Blocks.POLISHED_ANDESITE_STAIRS, outward.getOpposite(), Half.BOTTOM));
                    }
                } else if (cheb == 2 || cheb == 3) {
                    // Vaulted base chamber ceiling collar at dy = 5 tapering into the 7x7 mid-shaft
                    setIfInChunk(level, writeBox, dx, 5, dz, (Math.abs(dx) == 3 && Math.abs(dz) == 3) ? pineLogY : polishedAndesite);
                }
            }
        }

        // 4. Tapering 7x7 Mid-Shaft (dy = 6..11) with Spiral Glowing Wind-Rune Inlays
        for (int dy = 6; dy <= 11; dy++) {
            int spiralPhase = dy - 6; // Helical wind-rune band climbing around the 4 faces
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                    if (cheb <= 1) {
                        continue; // Keep central 3x3 updraft shaft open!
                    }
                    if (cheb == 2) {
                        boolean innerRune = ((dx + dz + dy) % 4 == 0);
                        setIfInChunk(level, writeBox, dx, dy, dz, innerRune ? chargedFulgurite : polishedAndesite);
                    } else {
                        // cheb == 3 outer 7x7 facade
                        if (Math.abs(dx) == 3 && Math.abs(dz) == 3) {
                            setIfInChunk(level, writeBox, dx, dy, dz, dy == 11 ? polishedAndesite : pineLogY);
                        } else if (dy == 11) {
                            Direction inward = (dz == -3) ? Direction.SOUTH
                                    : (dz == 3 ? Direction.NORTH : (dx == -3 ? Direction.EAST : Direction.WEST));
                            setIfInChunk(level, writeBox, dx, dy, dz, stair(Blocks.POLISHED_ANDESITE_STAIRS, inward, Half.BOTTOM));
                        } else {
                            int perimeterIdx = perimeterIndex(dx, dz, 3);
                            int delta = Math.floorMod(perimeterIdx - spiralPhase * 2, 16);
                            BlockState facade = (delta == 0) ? chargedFulgurite
                                    : ((delta == 1) ? stormGlass : ((dy % 2 == 0) ? polishedAndesite : andesite));
                            setIfInChunk(level, writeBox, dx, dy, dz, facade);
                        }
                    }
                }
            }
        }

        // 5. Tapering 5x5 Upper Shaft (dy = 12..15) with Continuing Spiral Wind-Rune Inlays
        for (int dy = 12; dy <= 15; dy++) {
            int spiralPhase = dy - 6;
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                    if (cheb <= 1) {
                        continue; // Keep central 3x3 updraft shaft open!
                    }
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                        setIfInChunk(level, writeBox, dx, dy, dz, pineLogY);
                    } else {
                        int perimeterIdx = perimeterIndex(dx, dz, 2);
                        int delta = Math.floorMod(perimeterIdx - spiralPhase, 8);
                        BlockState facade = (delta == 0) ? chargedFulgurite
                                : ((delta == 1) ? stormGlass : polishedAndesite);
                        setIfInChunk(level, writeBox, dx, dy, dz, facade);
                    }
                }
            }
        }
        // Corbel brackets at dy = 15 supporting the summit platform rim
        for (int c = -2; c <= 2; c++) {
            setIfInChunk(level, writeBox, c, 15, -3, stair(Blocks.POLISHED_ANDESITE_STAIRS, Direction.SOUTH, Half.TOP));
            setIfInChunk(level, writeBox, c, 15, 3, stair(Blocks.POLISHED_ANDESITE_STAIRS, Direction.NORTH, Half.TOP));
            setIfInChunk(level, writeBox, -3, 15, c, stair(Blocks.POLISHED_ANDESITE_STAIRS, Direction.EAST, Half.TOP));
            setIfInChunk(level, writeBox, 3, 15, c, stair(Blocks.POLISHED_ANDESITE_STAIRS, Direction.WEST, Half.TOP));
        }

        // 6. Summit Sky-Chest Platform (dy = 16..18):
        //    5x5 rimmed Polished Andesite & Weathered Cut Copper landing ring around the open 3x3 updraft hatch,
        //    outer safety guardrail, 4 corner Exposed Copper + Lightning Rod conductors, and 2 summit chests!
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                if (cheb <= 1) {
                    continue; // Open 3x3 center updraft exit hatch!
                }
                if (cheb == 2) {
                    boolean corner = Math.abs(dx) == 2 && Math.abs(dz) == 2;
                    BlockState deck = (corner || (Math.abs(dx) == 1 && Math.abs(dz) == 2) || (Math.abs(dx) == 2 && Math.abs(dz) == 1))
                            ? weatheredCutCopper
                            : polishedAndesite;
                    setIfInChunk(level, writeBox, dx, 16, dz, deck);
                    if (corner) {
                        setIfInChunk(level, writeBox, dx, 17, dz, exposedCopper);
                        setIfInChunk(level, writeBox, dx, 18, dz, lightningRod);
                    }
                } else if (!(Math.abs(dx) == 3 && Math.abs(dz) == 3)) {
                    // Rimmed parapet balcony around the 5x5 summit landing platform
                    setIfInChunk(level, writeBox, dx, 16, dz, topWeatheredCopperSlab);
                    setIfInChunk(level, writeBox, dx, 17, dz, pineFence);
                }
            }
        }

        placeChest(level, writeBox, random, summitChest, 0, 17, -2, Direction.SOUTH, ZEPHYR_GALE_OBELISK_LOOT);
        placeChest(level, writeBox, random, summitChest, 0, 17, 2, Direction.NORTH, ZEPHYR_GALE_OBELISK_LOOT);

        FenceConnectionHelper.connectFencesInBox(level, writeBox);
    }

    private static int perimeterIndex(int dx, int dz, int r) {
        if (dz == -r && dx < r) {
            return dx + r;
        }
        if (dx == r && dz < r) {
            return 2 * r + (dz + r);
        }
        if (dz == r && dx > -r) {
            return 4 * r + (r - dx);
        }
        return 6 * r + (r - dz);
    }

    static void placeChest(WorldGenLevel level, BoundingBox writeBox, RandomSource random,
                           Block chestBlock, int originX, int baseY, int originZ,
                           int dx, int dy, int dz, Direction facing, ResourceKey<LootTable> lootTable) {
        BlockPos pos = new BlockPos(originX + dx, baseY + dy, originZ + dz);
        if (!writeBox.isInside(pos)) {
            return;
        }
        BlockState st = chestBlock.defaultBlockState();
        if (st.hasProperty(ChestBlock.FACING)) {
            st = st.setValue(ChestBlock.FACING, facing);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        level.setBlock(pos, st, Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(pos) instanceof RandomizableContainer container) {
            container.setLootTable(lootTable, random.nextLong());
        } else {
            RandomizableContainer.setBlockEntityLootTable(level, random, pos, lootTable);
        }
    }

    private void placeChest(WorldGenLevel level, BoundingBox writeBox, RandomSource random,
                            Block chestBlock, int dx, int dy, int dz, Direction facing, ResourceKey<LootTable> lootTable) {
        placeChest(level, writeBox, random, chestBlock, this.originX, this.baseY, this.originZ, dx, dy, dz, facing, lootTable);
    }

    private void fillDownwardSupport(WorldGenLevel level, BoundingBox writeBox, int dx, int startDy, int dz, BlockState fill) {
        fillDownwardSupport(level, writeBox, this.originX, this.baseY, this.originZ, dx, startDy, dz, fill);
    }

    static void fillDownwardSupport(WorldGenLevel level, BoundingBox writeBox,
                                    int originX, int baseY, int originZ,
                                    int dx, int startDy, int dz, BlockState fill) {
        int wx = originX + dx;
        int wz = originZ + dz;
        if (wx < writeBox.minX() || wx > writeBox.maxX() || wz < writeBox.minZ() || wz > writeBox.maxZ()) {
            return;
        }
        int minY = Math.max(level.getMinY() + 1, writeBox.minY());
        for (int y = baseY + startDy; y >= minY; y--) {
            BlockPos pos = new BlockPos(wx, y, wz);
            BlockState existing = level.getBlockState(pos);
            if (!existing.isAir() && !existing.canBeReplaced() && existing.getFluidState().isEmpty()) {
                break;
            }
            level.setBlock(pos, fill, Block.UPDATE_CLIENTS);
        }
    }

    private void setIfInChunk(WorldGenLevel level, BoundingBox writeBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (writeBox.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }

    static BoundingBox intersectBoxes(BoundingBox a, BoundingBox b) {
        int minX = Math.max(a.minX(), b.minX()), minY = Math.max(a.minY(), b.minY()), minZ = Math.max(a.minZ(), b.minZ());
        int maxX = Math.min(a.maxX(), b.maxX()), maxY = Math.min(a.maxY(), b.maxY()), maxZ = Math.min(a.maxZ(), b.maxZ());
        return (minX > maxX || minY > maxY || minZ > maxZ) ? null : new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    static BlockState axisLog(Block block, Direction.Axis axis) {
        BlockState st = block.defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    static BlockState stair(Block stairBlock, Direction facing, Half half) {
        BlockState st = stairBlock.defaultBlockState();
        if (st.hasProperty(StairBlock.FACING)) {
            st = st.setValue(StairBlock.FACING, facing);
        }
        if (st.hasProperty(StairBlock.HALF)) {
            st = st.setValue(StairBlock.HALF, half);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    static BlockState hangingLantern(Block block) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BlockStateProperties.HANGING)) {
            st = st.setValue(BlockStateProperties.HANGING, true);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    static BlockState uprightBarrel(Block block) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BlockStateProperties.FACING)) {
            st = st.setValue(BlockStateProperties.FACING, Direction.UP);
        }
        return st;
    }

    static BlockState withBoolProperty(BlockState state, String propName, boolean value) {
        Property<?> prop = state.getBlock().getStateDefinition().getProperty(propName);
        if (prop instanceof BooleanProperty boolProp) {
            return state.setValue(boolProp, value);
        }
        return state;
    }

    static BlockState withIntProperty(BlockState state, String propName, int value) {
        Property<?> prop = state.getBlock().getStateDefinition().getProperty(propName);
        if (prop instanceof IntegerProperty intProp && intProp.getPossibleValues().contains(value)) {
            return state.setValue(intProp, value);
        }
        return state;
    }

    static Block resolveBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path))
                .orElse(fallback);
    }
}
