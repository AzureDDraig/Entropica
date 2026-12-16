package ddraig.net.entropica.worldgen.structure.biome45;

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
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SmokerBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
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
 * Biome #45 ({@code 4.45 Spore Orchard}) Approved Structure B:
 * {@code Orchardist's Parasol Still-House & Spore-Loft} ({@code entropica:spore_orchard_parasol_still_house}):
 * <ul>
 *   <li>Solid {@code Stone}, {@code Mossy Cobblestone}, {@code Overgrown Stone}, and {@code Spore-Wood Log}
 *       foundation extending cleanly into uneven orchard ground ({@code baseY - 4..baseY}).</li>
 *   <li>Cozy {@code 9x7} cottage with {@code Spore-Wood} timber frame, attached side brew-shed wing,
 *       and ladder up to an upper {@code Spore-Loft} furnished with a paired {@code Yellow Bed}.</li>
 *   <li>Living giant {@code Verdant Canopy-Parasol} mushroom rising through the rear cottage ridge to shelter
 *       the house beneath a {@code 13x13} domed {@code verdant_parasol_cap_block} umbrella with {@code pore_block}
 *       trim, glowing {@code Light 10} {@code verdant_parasol_gill_block} eaves, and hanging {@code moss_curtain_vine} strands.</li>
 *   <li>Ground-floor Still-House interior with {@code Brewing Stand}, full {@code Water Cauldron}, {@code Crafting Table},
 *       {@code Smoker}, {@code 2x Barrel}, {@code Spore-Warden Lantern}, potted mushroom, and stocked loot {@code Chest},
 *       flanked outdoors by {@code Spore-Wood Fence} mushroom-drying racks, {@code Composter}, and {@code Vitae Moss} paths.</li>
 * </ul>
 */
public class SporeOrchardParasolStillHousePiece extends StructurePiece {

    public static final String PIECE_ID = "spore_orchard_parasol_still_house_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = SporeOrchardParasolStillHousePiece::new;

    public static final ResourceKey<LootTable> LOOT_KEY = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/spore_orchard_parasol_still_house")
    );

    public static final ResourceKey<LootTable> SPORE_ORCHARD_PARASOL_STILL_HOUSE_LOOT = LOOT_KEY;

    private final int originX;
    private final int baseY;
    private final int originZ;

    public SporeOrchardParasolStillHousePiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 9, baseY - 6, originZ - 9,
                originX + 9, baseY + 16, originZ + 9
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public SporeOrchardParasolStillHousePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 9);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 6);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 9);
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
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState craftingTable = Blocks.CRAFTING_TABLE.defaultBlockState();
        BlockState brewingStand = Blocks.BREWING_STAND.defaultBlockState();
        BlockState fullWaterCauldron = Blocks.WATER_CAULDRON.defaultBlockState()
                .setValue(LayeredCauldronBlock.LEVEL, 3);
        BlockState smokerEast = Blocks.SMOKER.defaultBlockState()
                .setValue(SmokerBlock.FACING, Direction.EAST)
                .setValue(SmokerBlock.LIT, true);
        BlockState barrelUp = configureBarrel(Blocks.BARREL, Direction.UP);
        BlockState composterFilled = Blocks.COMPOSTER.defaultBlockState()
                .setValue(ComposterBlock.LEVEL, 5);
        BlockState ladderWest = Blocks.LADDER.defaultBlockState()
                .setValue(LadderBlock.FACING, Direction.WEST)
                .setValue(LadderBlock.WATERLOGGED, false);

        BlockState overgrownStone = resolveBlock("overgrown_stone", Blocks.MOSSY_COBBLESTONE).defaultBlockState();
        BlockState vitaeMoss = resolveBlock("vitae_moss", Blocks.MOSS_BLOCK).defaultBlockState();
        BlockState mycelialLoam = resolveBlock("mycelial_taiga_loam", Blocks.PODZOL).defaultBlockState();

        Block sporeLogBlock = resolveBlock("spore_wood_log", Blocks.SPRUCE_LOG);
        BlockState sporeLogY = axisLog(sporeLogBlock, Direction.Axis.Y);
        BlockState sporeLogX = axisLog(sporeLogBlock, Direction.Axis.X);
        BlockState sporeLogZ = axisLog(sporeLogBlock, Direction.Axis.Z);
        BlockState sporePlanks = resolveBlock("spore_wood_planks", Blocks.SPRUCE_PLANKS).defaultBlockState();
        Block sporeStairs = resolveBlock("spore_wood_stairs", Blocks.SPRUCE_STAIRS);
        Block sporeSlab = resolveBlock("spore_wood_slab", Blocks.SPRUCE_SLAB);
        BlockState sporeSlabBottom = configureSlab(sporeSlab, SlabType.BOTTOM);
        BlockState sporeSlabTop = configureSlab(sporeSlab, SlabType.TOP);
        BlockState sporeFence = nonWaterlogged(resolveBlock("spore_wood_fence", Blocks.SPRUCE_FENCE).defaultBlockState());

        Block parasolStemBlock = resolveBlock("verdant_parasol_stem", Blocks.MUSHROOM_STEM);
        BlockState parasolStemY = axisLog(parasolStemBlock, Direction.Axis.Y);
        Block parasolHyphaeBlock = resolveBlock("verdant_parasol_hyphae", parasolStemBlock);
        BlockState parasolHyphaeY = axisLog(parasolHyphaeBlock, Direction.Axis.Y);
        BlockState parasolCap = resolveBlock("verdant_parasol_cap_block", Blocks.RED_MUSHROOM_BLOCK).defaultBlockState();
        BlockState parasolPore = resolveBlock("verdant_parasol_pore_block", Blocks.MUSHROOM_STEM).defaultBlockState();
        BlockState parasolGill = resolveBlock("verdant_parasol_gill_block", Blocks.SHROOMLIGHT).defaultBlockState();

        Block polyporeSlabBlock = resolveBlock("golden_spore_polypore_slab", sporeSlab);
        BlockState polyporeTray = configureSlab(polyporeSlabBlock, SlabType.TOP);

        Block lanternBlock = resolveBlock("spore_warden_lantern", Blocks.LANTERN);
        BlockState hangingWardenLantern = configureLantern(lanternBlock, true);
        BlockState standingWardenLantern = configureLantern(lanternBlock, false);

        BlockState pottedParasol = resolveBlock("potted_verdant_parasol_mushroom", Blocks.POTTED_RED_MUSHROOM).defaultBlockState();
        BlockState pottedSporePod = resolveBlock("potted_yellow_spore_pod", Blocks.POTTED_BROWN_MUSHROOM).defaultBlockState();
        BlockState yellowSporePod = resolveBlock("yellow_spore_pod", Blocks.BROWN_MUSHROOM).defaultBlockState();
        BlockState sporeBurstPuffball = resolveBlock("spore_burst_puffball", Blocks.RED_MUSHROOM).defaultBlockState();
        BlockState parasolMushroom = resolveBlock("verdant_parasol_mushroom", Blocks.BROWN_MUSHROOM).defaultBlockState();

        Block vineTipBlock = resolveBlock("moss_curtain_vine", Blocks.AIR);
        Block vineBodyBlock = resolveBlock("moss_curtain_vine_plant", Blocks.AIR);

        BlockState paneEW = configurePane(Blocks.GLASS_PANE, Direction.Axis.X);
        BlockState paneNS = configurePane(Blocks.GLASS_PANE, Direction.Axis.Z);

        // 1. Clear above-ground volume & anchor orchard yard + solid cottage/shed foundation (baseY - 4..baseY)
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                if (Math.abs(dx) == 8 && Math.abs(dz) == 7) {
                    continue;
                }
                for (int dy = 1; dy <= 15; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }

                boolean inCottage = (dx >= -4 && dx <= 4 && dz >= -3 && dz <= 3);
                boolean inBrewShed = (dx >= 5 && dx <= 7 && dz >= -2 && dz <= 2);
                boolean inFrontPorch = (dx >= -1 && dx <= 1 && dz == -4);

                if (inCottage || inBrewShed || inFrontPorch) {
                    boolean cornerLog = (Math.abs(dx) == 4 && Math.abs(dz) == 3)
                            || (dx == 7 && Math.abs(dz) == 2);

                    for (int dy = -4; dy <= -1; dy++) {
                        BlockState subFill = cornerLog ? sporeLogY
                                : (((dx + dy + dz) & 1) == 0
                                ? (dy >= -2 ? mossyCobble : stone)
                                : overgrownStone);
                        setIfInChunk(level, writeBox, dx, dy, dz, subFill);
                    }
                    fillDownwardSupport(level, writeBox, this.originX, this.baseY, this.originZ,
                            dx, -5, dz, cornerLog ? sporeLogY : overgrownStone);

                    if (inFrontPorch) {
                        setIfInChunk(level, writeBox, dx, 0, dz, dx == 0 ? mossyCobble : overgrownStone);
                    } else if (inBrewShed) {
                        BlockState shedFloor = (dx == 7 && Math.abs(dz) == 2) ? sporeLogY
                                : (((dx + dz) & 1) == 0 ? mossyCobble : cobble);
                        setIfInChunk(level, writeBox, dx, 0, dz, shedFloor);
                    } else {
                        boolean cottageEdge = (Math.abs(dx) == 4 || Math.abs(dz) == 3);
                        BlockState floorBlock;
                        if (cornerLog) {
                            floorBlock = sporeLogY;
                        } else if (dx == 0 && (dz == 2 || dz == 3)) {
                            floorBlock = parasolStemY;
                        } else if (cottageEdge && !(dx == 4 && dz == 0)) {
                            floorBlock = ((dx + dz) & 1) == 0 ? mossyCobble : overgrownStone;
                        } else if (dx == -3 && dz == 0) {
                            floorBlock = mossyCobble;
                        } else {
                            floorBlock = sporePlanks;
                        }
                        setIfInChunk(level, writeBox, dx, 0, dz, floorBlock);
                    }
                } else {
                    // Surrounding orchard yard & Vitae Moss walkways
                    fillDownwardSupport(level, writeBox, this.originX, this.baseY, this.originZ,
                            dx, -1, dz, overgrownStone);
                    boolean frontPath = (Math.abs(dx) <= 1 && dz >= -7 && dz <= -5);
                    boolean westRackPath = (dx >= -6 && dx <= -5 && dz >= -2 && dz <= 1);
                    boolean eastRackPath = (dx >= 3 && dx <= 7 && dz >= -5 && dz <= -3);

                    BlockState yardFloor;
                    if (frontPath) {
                        yardFloor = ((dz & 1) == 0) ? vitaeMoss : overgrownStone;
                    } else if (westRackPath || eastRackPath) {
                        yardFloor = (((dx + dz) & 1) == 0) ? vitaeMoss : mycelialLoam;
                    } else {
                        int hash = Math.floorMod(dx * 7 + dz * 13, 5);
                        yardFloor = (hash <= 1) ? vitaeMoss : ((hash <= 3) ? mycelialLoam : overgrownStone);
                    }
                    setIfInChunk(level, writeBox, dx, 0, dz, yardFloor);
                }
            }
        }

        // 2. Cozy 9x7 Cottage Walls (dx = -4..+4, dz = -3..+3, dy = 1..4)
        for (int dy = 1; dy <= 4; dy++) {
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    boolean edgeX = (Math.abs(dx) == 4);
                    boolean edgeZ = (Math.abs(dz) == 3);
                    if (!edgeX && !edgeZ) {
                        continue;
                    }

                    // Corner Spore-Wood Log pillars
                    if (edgeX && edgeZ) {
                        setIfInChunk(level, writeBox, dx, dy, dz, sporeLogY);
                        continue;
                    }

                    // Living Verdant Parasol rear trunk integration at dz = +3, dx = -1..+1
                    if (dz == 3 && dx == 0) {
                        setIfInChunk(level, writeBox, dx, dy, dz, parasolStemY);
                        continue;
                    }
                    if (dz == 3 && Math.abs(dx) == 1 && dy <= 2) {
                        setIfInChunk(level, writeBox, dx, dy, dz, parasolHyphaeY);
                        continue;
                    }

                    // Front South doorway opening (dx = 0, dz = -3, dy = 1..2)
                    if (dz == -3 && dx == 0 && (dy == 1 || dy == 2)) {
                        continue;
                    }

                    // Interior East archway into attached brew-shed wing (dx = +4, dz = 0, dy = 1..2)
                    if (dx == 4 && dz == 0 && (dy == 1 || dy == 2)) {
                        continue;
                    }

                    // Top wall-plate tie beams at dy = 4
                    if (dy == 4) {
                        setIfInChunk(level, writeBox, dx, dy, dz, edgeZ ? sporeLogX : sporeLogZ);
                        continue;
                    }

                    // Ground-course stone wainscoting at dy = 1
                    if (dy == 1) {
                        BlockState masonry = ((dx + dz) & 1) == 0 ? mossyCobble : cobble;
                        setIfInChunk(level, writeBox, dx, dy, dz, masonry);
                        continue;
                    }

                    // Cottage windows at dy = 2
                    if (dy == 2 && dz == -3 && Math.abs(dx) == 2) {
                        setIfInChunk(level, writeBox, dx, dy, dz, paneEW);
                    } else if (dy == 2 && dz == 3 && Math.abs(dx) == 2) {
                        setIfInChunk(level, writeBox, dx, dy, dz, paneEW);
                    } else if (dy == 2 && dx == -4 && dz == -1) {
                        setIfInChunk(level, writeBox, dx, dy, dz, paneNS);
                    } else if (dy == 2 && dx == -4 && dz == 0) {
                        setIfInChunk(level, writeBox, dx, dy, dz, sporeFence);
                    } else {
                        setIfInChunk(level, writeBox, dx, dy, dz, sporePlanks);
                    }
                }
            }
        }

        // Front Spruce Door & sheltered porch awning
        placeDoor(level, writeBox, Blocks.SPRUCE_DOOR, 0, 1, -3, Direction.NORTH);
        setIfInChunk(level, writeBox, -1, 1, -4, sporeFence);
        setIfInChunk(level, writeBox, 1, 1, -4, sporeFence);
        setIfInChunk(level, writeBox, -1, 2, -4, sporeFence);
        setIfInChunk(level, writeBox, 1, 2, -4, sporeFence);
        setIfInChunk(level, writeBox, -1, 3, -4, configureStair(sporeStairs, Direction.EAST, Half.BOTTOM));
        setIfInChunk(level, writeBox, 0, 3, -4, sporeSlabBottom);
        setIfInChunk(level, writeBox, 1, 3, -4, configureStair(sporeStairs, Direction.WEST, Half.BOTTOM));

        // 3. Attached Side Brew-Shed Wing (dx = +5..+7, dz = -2..+2, dy = 1..4)
        for (int dx = 5; dx <= 7; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                boolean outerWall = (dx == 7 || Math.abs(dz) == 2);
                boolean corner = (dx == 7 && Math.abs(dz) == 2);
                if (outerWall) {
                    if (corner) {
                        setIfInChunk(level, writeBox, dx, 1, dz, sporeLogY);
                        setIfInChunk(level, writeBox, dx, 2, dz, sporeLogY);
                    } else {
                        setIfInChunk(level, writeBox, dx, 1, dz, ((dx + dz) & 1) == 0 ? mossyCobble : cobble);
                        boolean ventWindow = (dx == 6 && Math.abs(dz) == 2) || (dx == 7 && dz == 0);
                        setIfInChunk(level, writeBox, dx, 2, dz, ventWindow ? sporeFence : sporePlanks);
                    }
                }
                if (Math.abs(dz) == 2 && dx <= 6) {
                    setIfInChunk(level, writeBox, dx, 3, dz, sporePlanks);
                }
            }
        }
        // Pitched Spore-Wood Stairs shed roof sloping down toward the East yard
        for (int dz = -2; dz <= 2; dz++) {
            setIfInChunk(level, writeBox, 5, 4, dz, configureStair(sporeStairs, Direction.WEST, Half.BOTTOM));
            setIfInChunk(level, writeBox, 6, 4, dz, sporeSlabBottom);
            setIfInChunk(level, writeBox, 7, 3, dz, configureStair(sporeStairs, Direction.WEST, Half.BOTTOM));
            setIfInChunk(level, writeBox, 8, 3, dz, sporeSlabTop);
        }

        // 4. Upper Spore-Loft Floor (dy = 4), Gable Ends & Pitched Cottage Roof (dy = 5..8)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx == 0 && dz == 2) {
                    setIfInChunk(level, writeBox, dx, 4, dz, parasolStemY);
                } else if (dx == 3 && dz == 2) {
                    // Open ladder shaft ascending into the Spore-Loft
                    setIfInChunk(level, writeBox, dx, 4, dz, air);
                } else {
                    setIfInChunk(level, writeBox, dx, 4, dz, sporePlanks);
                }
            }
        }

        // Kneewalls at dy = 5 along North/South cottage eaves & corner posts
        for (int dx = -4; dx <= 4; dx++) {
            if (Math.abs(dx) == 4) {
                setIfInChunk(level, writeBox, dx, 5, -3, sporeLogY);
                setIfInChunk(level, writeBox, dx, 5, 3, sporeLogY);
            } else {
                setIfInChunk(level, writeBox, dx, 5, -3, (dx == 0) ? sporeFence : sporePlanks);
                setIfInChunk(level, writeBox, dx, 5, 3, (dx == 0) ? parasolStemY : sporePlanks);
            }
        }

        // West & East Gable End Triangles (dx = -4 and dx = +4, dy = 5..7)
        for (int side : new int[]{-4, 4}) {
            for (int dz = -2; dz <= 2; dz++) {
                setIfInChunk(level, writeBox, side, 5, dz, sporePlanks);
            }
            for (int dz = -1; dz <= 1; dz++) {
                setIfInChunk(level, writeBox, side, 6, dz, (dz == 0) ? sporeFence : sporePlanks);
            }
            setIfInChunk(level, writeBox, side, 7, 0, sporePlanks);
        }

        // Pitched Spore-Wood Stairs & Slab Roof (dx = -5..+5)
        for (int dx = -5; dx <= 5; dx++) {
            setIfInChunk(level, writeBox, dx, 5, -4, configureStair(sporeStairs, Direction.NORTH, Half.BOTTOM));
            if (dx != 0) {
                setIfInChunk(level, writeBox, dx, 5, 4, configureStair(sporeStairs, Direction.SOUTH, Half.BOTTOM));
            }
            setIfInChunk(level, writeBox, dx, 6, -3, configureStair(sporeStairs, Direction.NORTH, Half.BOTTOM));
            if (dx != 0) {
                setIfInChunk(level, writeBox, dx, 6, 3, configureStair(sporeStairs, Direction.SOUTH, Half.BOTTOM));
            }
            setIfInChunk(level, writeBox, dx, 7, -2, configureStair(sporeStairs, Direction.NORTH, Half.BOTTOM));
            if (Math.abs(dx) > 1) {
                setIfInChunk(level, writeBox, dx, 7, 2, configureStair(sporeStairs, Direction.SOUTH, Half.BOTTOM));
            } else if (Math.abs(dx) == 1) {
                // Dormer skylight curb looking up into the glowing Verdant Parasol gills!
                setIfInChunk(level, writeBox, dx, 7, 2, sporeSlabBottom);
            }

            setIfInChunk(level, writeBox, dx, 8, -1, sporeSlabBottom);
            setIfInChunk(level, writeBox, dx, 8, 0, sporeSlabBottom);
            if (Math.abs(dx) > 1) {
                setIfInChunk(level, writeBox, dx, 8, 1, sporeSlabBottom);
            }
        }

        // Continuous Ladder climbing from ground-floor Still-House up into the Spore-Loft (dx = +3, dz = +2, dy = 1..4)
        for (int dy = 1; dy <= 4; dy++) {
            setIfInChunk(level, writeBox, 3, dy, 2, ladderWest);
        }

        // 5. Cozy Upper Spore-Loft Furnishings (dy = 5): Paired Yellow Bed, Barrels & Spore-Warden Lantern
        placeBed(level, writeBox, Blocks.YELLOW_BED, -2, 5, 0, Direction.SOUTH);
        setIfInChunk(level, writeBox, -3, 5, 1, barrelUp);
        setIfInChunk(level, writeBox, -3, 5, -1, standingWardenLantern);
        setIfInChunk(level, writeBox, 1, 5, -1, barrelUp);

        // 6. Living Giant Verdant Canopy-Parasol Trunk & 13x13 Domed Umbrella Roof (dx = -6..+6, dz = -6..+6)
        //    Rear-center stem rising through the cottage ridge and arching into the canopy crown
        for (int dy = 1; dy <= 5; dy++) {
            setIfInChunk(level, writeBox, 0, dy, 2, parasolStemY);
            setIfInChunk(level, writeBox, 0, dy, 3, parasolStemY);
        }
        setIfInChunk(level, writeBox, 0, 1, 4, parasolHyphaeY);
        for (int dy = 6; dy <= 8; dy++) {
            setIfInChunk(level, writeBox, 0, dy, 2, parasolStemY);
            setIfInChunk(level, writeBox, 0, dy, 1, parasolStemY);
        }
        for (int dy = 9; dy <= 12; dy++) {
            setIfInChunk(level, writeBox, 0, dy, 1, parasolStemY);
            setIfInChunk(level, writeBox, 0, dy, 0, parasolStemY);
        }

        // 13x13 Domed Umbrella Cap (dy = 10..13), Pore Trim & Bioluminescent Gill Underside
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                int r2 = dx * dx + dz * dz;
                boolean radialRib = (dx == 0 || dz == 0 || Math.abs(dx) == Math.abs(dz));

                // Crown dome (dy = 13)
                if (r2 <= 5) {
                    setIfInChunk(level, writeBox, dx, 13, dz, parasolCap);
                }

                // Upper mid-dome (dy = 12)
                if (r2 <= 18) {
                    if (r2 >= 5) {
                        setIfInChunk(level, writeBox, dx, 12, dz, parasolCap);
                    } else if (!(dx == 0 && (dz == 0 || dz == 1))) {
                        setIfInChunk(level, writeBox, dx, 12, dz, parasolPore);
                    }
                }

                // Broad canopy skirt & inner gill spokes (dy = 11)
                if (r2 >= 18 && r2 <= 32) {
                    setIfInChunk(level, writeBox, dx, 11, dz, parasolCap);
                } else if (r2 >= 6 && r2 < 18 && !(dx == 0 && dz == 1)) {
                    setIfInChunk(level, writeBox, dx, 11, dz, radialRib ? parasolGill : parasolPore);
                }

                // Outer 13x13 drooping umbrella brim & outer gill ring (dy = 10)
                if (r2 >= 32 && r2 <= 41) {
                    boolean poreTrimTip = (Math.abs(dx) == 6 && dz == 0)
                            || (Math.abs(dz) == 6 && dx == 0)
                            || (Math.abs(dx) == 4 && Math.abs(dz) == 5)
                            || (Math.abs(dx) == 5 && Math.abs(dz) == 4);
                    setIfInChunk(level, writeBox, dx, 10, dz, poreTrimTip ? parasolPore : parasolCap);
                } else if (r2 >= 19 && r2 < 32 && radialRib) {
                    setIfInChunk(level, writeBox, dx, 10, dz, parasolGill);
                }
            }
        }

        // Glowing Light-10 Verdant Parasol Gill eaves clusters under the 13x13 brim (dy = 9)
        int[][] gillEaves = {
                {-5, 0}, {5, 0}, {0, -5}, {0, 5},
                {-4, -4}, {4, -4}, {-4, 4}, {4, 4}
        };
        for (int[] g : gillEaves) {
            setIfInChunk(level, writeBox, g[0], 9, g[1], parasolGill);
        }

        // Short hanging Moss-Curtain Vine strands around the outer 13x13 parasol eaves (dy = 8..9)
        int[][] vineAnchors = {
                {-6, -1, 1}, {-6, 1, 1}, {6, -1, 1}, {6, 1, 1},
                {-1, -6, 1}, {1, -6, 1}, {-1, 6, 1}, {1, 6, 1},
                {-5, -3, 2}, {5, -3, 2}, {-5, 3, 2}, {5, 3, 2}
        };
        if (vineTipBlock != Blocks.AIR) {
            for (int i = 0; i < vineAnchors.length; i++) {
                int vx = vineAnchors[i][0];
                int vz = vineAnchors[i][1];
                int len = vineAnchors[i][2];
                boolean goldenDrop = (i % 3 == 0);
                if (len == 2 && vineBodyBlock != Blocks.AIR) {
                    setIfInChunk(level, writeBox, vx, 9, vz, configureVine(vineBodyBlock, false, false));
                    setIfInChunk(level, writeBox, vx, 8, vz, configureVine(vineTipBlock, true, goldenDrop));
                } else {
                    setIfInChunk(level, writeBox, vx, 9, vz, configureVine(vineTipBlock, true, goldenDrop));
                }
            }
        }

        // 7. Ground-Floor Still-House & Brew-Shed Interior Furnishings (dy = 1..3)
        setIfInChunk(level, writeBox, -3, 1, -2, craftingTable);
        setIfInChunk(level, writeBox, -3, 1, 0, smokerEast);
        setIfInChunk(level, writeBox, -3, 1, 1, barrelUp);
        setIfInChunk(level, writeBox, -3, 1, 2, barrelUp);
        setIfInChunk(level, writeBox, -3, 2, 2, pottedParasol);

        // Still-House brewing counter & full water cauldron
        setIfInChunk(level, writeBox, 3, 1, -2, sporePlanks);
        setIfInChunk(level, writeBox, 3, 2, -2, brewingStand);
        setIfInChunk(level, writeBox, 3, 1, -1, fullWaterCauldron);

        // Attached brew-shed vessels
        setIfInChunk(level, writeBox, 6, 1, -1, barrelUp);
        setIfInChunk(level, writeBox, 6, 2, -1, pottedSporePod);
        setIfInChunk(level, writeBox, 6, 1, 1, fullWaterCauldron);

        // Warm central hanging Spore-Warden Lantern & stocked Still-House Loot Chest
        setIfInChunk(level, writeBox, 0, 3, 0, hangingWardenLantern);
        placeLootChest(level, writeBox, random, Blocks.CHEST, 2, 1, 2, Direction.NORTH, LOOT_KEY);

        // 8. Outdoor Yard Details: Mushroom-Drying Racks on Both Sides, Composter & Orchard Mushrooms
        //    West drying rack (dx = -6, dz = -2..+1)
        setIfInChunk(level, writeBox, -6, 1, -2, sporeFence);
        setIfInChunk(level, writeBox, -6, 2, -2, sporeFence);
        setIfInChunk(level, writeBox, -6, 1, 1, sporeFence);
        setIfInChunk(level, writeBox, -6, 2, 1, sporeFence);
        setIfInChunk(level, writeBox, -6, 1, -1, polyporeTray);
        setIfInChunk(level, writeBox, -6, 1, 0, polyporeTray);
        setIfInChunk(level, writeBox, -6, 2, -1, sporeSlabBottom);
        setIfInChunk(level, writeBox, -6, 2, 0, sporeSlabBottom);

        //    East/South-East drying rack (dx = +5..+7, dz = -4) & Composter
        setIfInChunk(level, writeBox, 5, 1, -4, sporeFence);
        setIfInChunk(level, writeBox, 5, 2, -4, sporeFence);
        setIfInChunk(level, writeBox, 7, 1, -4, sporeFence);
        setIfInChunk(level, writeBox, 7, 2, -4, sporeFence);
        setIfInChunk(level, writeBox, 6, 1, -4, polyporeTray);
        setIfInChunk(level, writeBox, 6, 2, -4, sporeSlabBottom);
        setIfInChunk(level, writeBox, 3, 1, -4, composterFilled);

        //    Curated orchard flora on guaranteed Mycelial Taiga Loam pockets
        placeFloraOnLoam(level, writeBox, mycelialLoam, yellowSporePod, -5, -4);
        placeFloraOnLoam(level, writeBox, mycelialLoam, sporeBurstPuffball, -6, 3);
        placeFloraOnLoam(level, writeBox, mycelialLoam, parasolMushroom, -3, 5);
        placeFloraOnLoam(level, writeBox, mycelialLoam, yellowSporePod, 3, 5);
        placeFloraOnLoam(level, writeBox, mycelialLoam, sporeBurstPuffball, 6, 4);
        placeFloraOnLoam(level, writeBox, mycelialLoam, yellowSporePod, 4, -6);

        FenceConnectionHelper.connectFencesInBox(level, writeBox);
    }

    private void placeFloraOnLoam(WorldGenLevel level, BoundingBox writeBox,
                                  BlockState loamState, BlockState floraState, int dx, int dz) {
        setIfInChunk(level, writeBox, dx, 0, dz, loamState);
        setIfInChunk(level, writeBox, dx, 1, dz, floraState);
    }

    private void placeDoor(WorldGenLevel level, BoundingBox writeBox, Block doorBlock,
                           int dx, int dy, int dz, Direction facing) {
        BlockState base = doorBlock.defaultBlockState();
        if (base.hasProperty(DoorBlock.FACING)) {
            base = base.setValue(DoorBlock.FACING, facing);
        }
        if (base.hasProperty(DoorBlock.HINGE)) {
            base = base.setValue(DoorBlock.HINGE, DoorHingeSide.LEFT);
        }
        if (base.hasProperty(DoorBlock.OPEN)) {
            base = base.setValue(DoorBlock.OPEN, false);
        }
        BlockState lower = base.hasProperty(DoorBlock.HALF) ? base.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER) : base;
        BlockState upper = base.hasProperty(DoorBlock.HALF) ? base.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER) : base;
        setIfInChunkNoShapeUpdate(level, writeBox, dx, dy, dz, lower);
        setIfInChunkNoShapeUpdate(level, writeBox, dx, dy + 1, dz, upper);
    }

    private void placeBed(WorldGenLevel level, BoundingBox writeBox, Block bedBlock,
                          int footDx, int dy, int footDz, Direction headFacing) {
        BlockState base = bedBlock.defaultBlockState();
        if (base.hasProperty(BedBlock.FACING)) {
            base = base.setValue(BedBlock.FACING, headFacing);
        }
        if (base.hasProperty(BedBlock.OCCUPIED)) {
            base = base.setValue(BedBlock.OCCUPIED, false);
        }
        BlockState footState = base.hasProperty(BedBlock.PART) ? base.setValue(BedBlock.PART, BedPart.FOOT) : base;
        BlockState headState = base.hasProperty(BedBlock.PART) ? base.setValue(BedBlock.PART, BedPart.HEAD) : base;

        int headDx = footDx + headFacing.getStepX();
        int headDz = footDz + headFacing.getStepZ();
        setIfInChunkNoShapeUpdate(level, writeBox, footDx, dy, footDz, footState);
        setIfInChunkNoShapeUpdate(level, writeBox, headDx, dy, headDz, headState);
    }

    private void placeLootChest(WorldGenLevel level, BoundingBox writeBox, RandomSource random,
                                Block chestBlock, int dx, int dy, int dz,
                                Direction facing, ResourceKey<LootTable> lootTable) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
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
            container.setLootTable(lootTable, random.nextLong());
        } else {
            RandomizableContainer.setBlockEntityLootTable(level, random, pos, lootTable);
        }
    }

    private void setIfInChunk(WorldGenLevel level, BoundingBox writeBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (writeBox.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }

    private void setIfInChunkNoShapeUpdate(WorldGenLevel level, BoundingBox writeBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (writeBox.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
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

    static BoundingBox intersectBoxes(BoundingBox a, BoundingBox b) {
        int minX = Math.max(a.minX(), b.minX());
        int minY = Math.max(a.minY(), b.minY());
        int minZ = Math.max(a.minZ(), b.minZ());
        int maxX = Math.min(a.maxX(), b.maxX());
        int maxY = Math.min(a.maxY(), b.maxY());
        int maxZ = Math.min(a.maxZ(), b.maxZ());
        return (minX > maxX || minY > maxY || minZ > maxZ)
                ? null
                : new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    static BlockState axisLog(Block block, Direction.Axis axis) {
        BlockState st = block.defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    static BlockState configureSlab(Block block, SlabType type) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(SlabBlock.TYPE)) {
            st = st.setValue(SlabBlock.TYPE, type);
        }
        return nonWaterlogged(st);
    }

    static BlockState configureStair(Block block, Direction facing, Half half) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(StairBlock.FACING)) {
            st = st.setValue(StairBlock.FACING, facing);
        }
        if (st.hasProperty(StairBlock.HALF)) {
            st = st.setValue(StairBlock.HALF, half);
        }
        if (st.hasProperty(StairBlock.SHAPE)) {
            st = st.setValue(StairBlock.SHAPE, StairsShape.STRAIGHT);
        }
        return nonWaterlogged(st);
    }

    static BlockState configurePane(Block block, Direction.Axis wallAxis) {
        BlockState st = nonWaterlogged(block.defaultBlockState());
        if (wallAxis == Direction.Axis.X) {
            if (st.hasProperty(CrossCollisionBlock.EAST)) {
                st = st.setValue(CrossCollisionBlock.EAST, true);
            }
            if (st.hasProperty(CrossCollisionBlock.WEST)) {
                st = st.setValue(CrossCollisionBlock.WEST, true);
            }
        } else {
            if (st.hasProperty(CrossCollisionBlock.NORTH)) {
                st = st.setValue(CrossCollisionBlock.NORTH, true);
            }
            if (st.hasProperty(CrossCollisionBlock.SOUTH)) {
                st = st.setValue(CrossCollisionBlock.SOUTH, true);
            }
        }
        return st;
    }

    static BlockState configureBarrel(Block block, Direction facing) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BarrelBlock.FACING)) {
            st = st.setValue(BarrelBlock.FACING, facing);
        }
        return nonWaterlogged(st);
    }

    static BlockState configureLantern(Block block, boolean hanging) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BlockStateProperties.HANGING)) {
            st = st.setValue(BlockStateProperties.HANGING, hanging);
        }
        return nonWaterlogged(st);
    }

    static BlockState configureVine(Block block, boolean isTip, boolean berries) {
        BlockState st = block.defaultBlockState();
        if (isTip && st.hasProperty(GrowingPlantHeadBlock.AGE)) {
            st = st.setValue(GrowingPlantHeadBlock.AGE, 25);
        }
        if (st.hasProperty(BlockStateProperties.BERRIES)) {
            st = st.setValue(BlockStateProperties.BERRIES, berries);
        }
        return st;
    }

    static BlockState nonWaterlogged(BlockState state) {
        return state.hasProperty(BlockStateProperties.WATERLOGGED)
                ? state.setValue(BlockStateProperties.WATERLOGGED, false)
                : state;
    }

    static Block resolveBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path))
                .orElse(fallback);
    }
}
