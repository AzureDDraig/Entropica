package ddraig.net.entropica.worldgen.structure.biome37;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.block.entity.DilutedEssenceFluidBlockEntity;
import ddraig.net.entropica.registry.ModBlocks;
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
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.Optional;

/**
 * Programmatic 3D generator for Biome #37 ({@code 4.37 Mossy Meadow}) Landmark A:
 * {@code Moss-Weave Canopy Shrine} ({@code 17 x 17} footprint: {@code dx = -8..+8, dy = -7..+9, dz = -8..+8}).
 *
 * <ul>
 *   <li>Overgrown square-arched {@code Mossy Stone Bricks}, {@code Overgrown Stone}, &amp; {@code Materia-Echo}
 *       colonnade with {@code 100%} connected {@code materia_echo_fence} balustrades and a draped canopy of
 *       {@code Vitae Moss} &amp; persistent {@code materia_echo_leaves} ({@code 0} outdoor lanterns!).</li>
 *   <li>Stepped central sanctuary platform holding a {@code 3x3} glowing {@link EssenceType#VITAE}
 *       {@code DilutedEssenceFluidBlock} basin over {@code vitae_spring_stone}.</li>
 *   <li>Side {@code Cracked Stone Bricks} + {@code materia_echo_trapdoor} hatch and {@code Ladder} shaft
 *       descending into a solidly roofed underground root-crypt ({@code dy = -6..-2}) lit strictly by indoor
 *       lanterns and housing {@code 2} {@code materia_echo_chest}s ({@code entropica:chests/moss_weave_canopy_shrine}).</li>
 * </ul>
 */
public class MossWeaveCanopyShrinePiece extends StructurePiece {

    public static final String PIECE_ID = "moss_weave_canopy_shrine_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = MossWeaveCanopyShrinePiece::new;

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/moss_weave_canopy_shrine")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public MossWeaveCanopyShrinePiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 9, baseY - 8, originZ - 9,
                originX + 9, baseY + 10, originZ + 9
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public MossWeaveCanopyShrinePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 9);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 8);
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

    public BlockPos getNorthCryptChestPos() {
        return new BlockPos(this.originX - 4, this.baseY - 5, this.originZ - 2);
    }

    public BlockPos getSouthCryptChestPos() {
        return new BlockPos(this.originX - 4, this.baseY - 5, this.originZ + 2);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox writeBox = intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        Block overgrownStone = resolveBlock("overgrown_stone", Blocks.MOSS_BLOCK);
        Block vitaeMoss = resolveBlock("vitae_moss", Blocks.MOSS_BLOCK);
        Block vitaeSpringStone = resolveBlock("vitae_spring_stone", Blocks.CALCITE);

        Block echoLog = resolveBlock("materia_echo_log", Blocks.OAK_LOG);
        Block strippedEchoLog = resolveBlock("stripped_materia_echo_log", Blocks.STRIPPED_OAK_LOG);
        Block echoPlanks = resolveBlock("materia_echo_planks", Blocks.OAK_PLANKS);
        Block echoStairs = resolveBlock("materia_echo_stairs", Blocks.OAK_STAIRS);
        Block echoFence = resolveBlock("materia_echo_fence", Blocks.OAK_FENCE);
        Block echoTrapdoor = resolveBlock("materia_echo_trapdoor", Blocks.OAK_TRAPDOOR);
        Block echoLeaves = resolveBlock("materia_echo_leaves", Blocks.AZALEA_LEAVES);
        Block echoBarrel = resolveBlock("materia_echo_barrel", Blocks.BARREL);
        Block echoChest = resolveBlock("materia_echo_chest", Blocks.CHEST);

        Block butterBell = resolveBlock("meadow_butter_bell", Blocks.DANDELION);
        Block auroralButtercup = resolveBlock("auroral_buttercup", Blocks.OXEYE_DAISY);
        Block pottedVitaeOrchid = resolveBlock("potted_vitae_orchid", Blocks.POTTED_OXEYE_DAISY);

        Block auroralLantern = resolveBlock("auroral_lantern", Blocks.LANTERN);
        Block sunGlazedLantern = resolveBlock("sun_glazed_lantern", Blocks.LANTERN);
        Block essenceFluidBlock = resolveDilutedEssenceFluidBlock();

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState mossyBricks = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        BlockState crackedBricks = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
        BlockState stoneBricks = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState overgrown = overgrownStone.defaultBlockState();
        BlockState moss = vitaeMoss.defaultBlockState();
        BlockState springStone = vitaeSpringStone.defaultBlockState();
        BlockState logY = axisLog(echoLog, Direction.Axis.Y);
        BlockState stripX = axisLog(strippedEchoLog, Direction.Axis.X);
        BlockState stripZ = axisLog(strippedEchoLog, Direction.Axis.Z);
        BlockState planks = echoPlanks.defaultBlockState();
        BlockState leaves = persistentLeaves(echoLeaves);
        BlockState baseFence = nonWaterlogged(echoFence.defaultBlockState());
        BlockState essenceFluidState = essenceFluidBlock.defaultBlockState();

        // 1. Clear above-ground sanctuary & canopy volume (dx = -8..+8, dz = -8..+8, dy = 1..9)
        for (int dy = 1; dy <= 9; dy++) {
            for (int dx = -8; dx <= 8; dx++) {
                for (int dz = -8; dz <= 8; dz++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }
            }
        }

        // 2. Canonical 17x17 Sanctuary Plinth (dx = -8..+8, dz = -8..+8, dy = 0) + slope support
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                BlockState floorTile;
                if (cheb <= 1) {
                    floorTile = springStone;
                } else if (cheb == 8) {
                    if (Math.abs(dx) <= 1 && dz == -8) {
                        floorTile = configureStair(Blocks.MOSSY_STONE_BRICK_STAIRS, Direction.SOUTH, Half.BOTTOM);
                    } else if (Math.abs(dx) <= 1 && dz == 8) {
                        floorTile = configureStair(Blocks.MOSSY_STONE_BRICK_STAIRS, Direction.NORTH, Half.BOTTOM);
                    } else if (Math.abs(dz) <= 1 && dx == -8) {
                        floorTile = configureStair(Blocks.MOSSY_STONE_BRICK_STAIRS, Direction.EAST, Half.BOTTOM);
                    } else if (Math.abs(dz) <= 1 && dx == 8) {
                        floorTile = configureStair(Blocks.MOSSY_STONE_BRICK_STAIRS, Direction.WEST, Half.BOTTOM);
                    } else {
                        floorTile = ((dx + dz) & 1) == 0 ? overgrown : moss;
                    }
                } else if (Math.abs(dx) <= 1 || Math.abs(dz) <= 1) {
                    floorTile = ((dx + dz) & 1) == 0 ? calcite : mossyBricks;
                } else if (cheb == 7) {
                    floorTile = overgrown;
                } else {
                    floorTile = ((dx * 3 + dz) % 3 == 0) ? overgrown : mossyBricks;
                }
                setIfInChunk(level, writeBox, dx, 0, dz, floorTile);
                fillDownwardSupport(level, writeBox, dx, -1, dz, overgrown);
            }
        }

        // 3. Raised Stepped Sanctuary Platform (-3..+3 x -3..+3, dy = 1) + 3x3 Vitae Diluted Essence Basin
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                if (cheb == 3) {
                    if (Math.abs(dx) == 3 && Math.abs(dz) == 3) {
                        setIfInChunk(level, writeBox, dx, 1, dz, overgrown);
                    } else if (dz == -3) {
                        setIfInChunk(level, writeBox, dx, 1, dz, configureStair(Blocks.MOSSY_STONE_BRICK_STAIRS, Direction.SOUTH, Half.BOTTOM));
                    } else if (dz == 3) {
                        setIfInChunk(level, writeBox, dx, 1, dz, configureStair(Blocks.MOSSY_STONE_BRICK_STAIRS, Direction.NORTH, Half.BOTTOM));
                    } else if (dx == -3) {
                        setIfInChunk(level, writeBox, dx, 1, dz, configureStair(Blocks.MOSSY_STONE_BRICK_STAIRS, Direction.EAST, Half.BOTTOM));
                    } else {
                        setIfInChunk(level, writeBox, dx, 1, dz, configureStair(Blocks.MOSSY_STONE_BRICK_STAIRS, Direction.WEST, Half.BOTTOM));
                    }
                } else if (cheb == 2) {
                    BlockState curb = (Math.abs(dx) == 2 && Math.abs(dz) == 2) ? springStone : calcite;
                    setIfInChunk(level, writeBox, dx, 1, dz, curb);
                } else {
                    placeVitaeDilutedEssenceFluid(level, writeBox, dx, 1, dz, essenceFluidState);
                }
            }
        }

        // 4. Square-Arched Mossy Stone Bricks, Overgrown Stone & Materia-Echo Colonnade (|dx|==7 or |dz|==7, dy = 1..5)
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                boolean edgeX = (Math.abs(dx) == 7);
                boolean edgeZ = (Math.abs(dz) == 7);
                if (!edgeX && !edgeZ) {
                    continue;
                }
                boolean isCorner = edgeX && edgeZ;
                boolean isArchPier = (edgeZ && Math.abs(dx) == 3) || (edgeX && Math.abs(dz) == 3);
                if (isCorner) {
                    setIfInChunk(level, writeBox, dx, 1, dz, overgrown);
                    for (int dy = 2; dy <= 5; dy++) {
                        setIfInChunk(level, writeBox, dx, dy, dz, dy == 4 ? crackedBricks : mossyBricks);
                    }
                } else if (isArchPier) {
                    setIfInChunk(level, writeBox, dx, 1, dz, overgrown);
                    for (int dy = 2; dy <= 5; dy++) {
                        setIfInChunk(level, writeBox, dx, dy, dz, logY);
                    }
                } else {
                    // Top colonnade ring-lintel at dy = 5
                    BlockState lintel = ((Math.abs(dx) <= 2 && edgeZ) || (Math.abs(dz) <= 2 && edgeX))
                            ? mossyBricks
                            : (edgeZ ? stripX : stripZ);
                    setIfInChunk(level, writeBox, dx, 5, dz, lintel);

                    // Connected Materia-Echo Fence Balustrades in outer bays (4..6 and -6..-4) anchored to solid piers
                    int spanCoord = edgeZ ? Math.abs(dx) : Math.abs(dz);
                    if (spanCoord >= 4 && spanCoord <= 6) {
                        setIfInChunk(level, writeBox, dx, 1, dz, baseFence);
                    }

                    // Square-shouldered arch springers at dy = 4 beside every pillar & pier
                    if (edgeZ) {
                        if (dx == -6 || dx == -2 || dx == 4) {
                            setIfInChunk(level, writeBox, dx, 4, dz, configureStair(echoStairs, Direction.WEST, Half.TOP));
                        } else if (dx == -4 || dx == 2 || dx == 6) {
                            setIfInChunk(level, writeBox, dx, 4, dz, configureStair(echoStairs, Direction.EAST, Half.TOP));
                        }
                    } else {
                        if (dz == -6 || dz == -2 || dz == 4) {
                            setIfInChunk(level, writeBox, dx, 4, dz, configureStair(echoStairs, Direction.NORTH, Half.TOP));
                        } else if (dz == -4 || dz == 2 || dz == 6) {
                            setIfInChunk(level, writeBox, dx, 4, dz, configureStair(echoStairs, Direction.SOUTH, Half.TOP));
                        }
                    }
                }
            }
        }

        // 5. Draped Vitae Moss & Materia-Echo Leaf Canopy Crown (dy = 6..9, strictly 0 outdoor lanterns!)
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                if (cheb == 8) {
                    if ((Math.abs(dx) + Math.abs(dz)) % 2 == 0) {
                        setIfInChunk(level, writeBox, dx, 6, dz, leaves);
                    }
                    if (Math.abs(dx) == 8 && Math.abs(dz) == 8) {
                        setIfInChunk(level, writeBox, dx, 5, dz, leaves);
                    }
                } else if (cheb <= 1) {
                    // Open lower oculus directly over 3x3 Vitae basin (capped by high leaf-moss crown at dy = 8)
                } else if (Math.abs(dx) == 3 || Math.abs(dz) == 3 || cheb == 7) {
                    BlockState beam = (Math.abs(dz) == 3 || Math.abs(dz) == 7) ? stripX : stripZ;
                    setIfInChunk(level, writeBox, dx, 6, dz, beam);
                } else {
                    setIfInChunk(level, writeBox, dx, 6, dz, ((dx + dz) & 1) == 0 ? leaves : moss);
                }
            }
        }
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                if (cheb <= 1) {
                    continue;
                }
                setIfInChunk(level, writeBox, dx, 7, dz, (cheb == 6 && ((dx + dz) & 1) != 0) ? leaves : moss);
            }
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                setIfInChunk(level, writeBox, dx, 8, dz, cheb == 3 ? leaves : moss);
            }
        }
        setIfInChunk(level, writeBox, -2, 9, 0, butterBell.defaultBlockState());
        setIfInChunk(level, writeBox, 2, 9, 0, butterBell.defaultBlockState());
        setIfInChunk(level, writeBox, 0, 9, -2, auroralButtercup.defaultBlockState());
        setIfInChunk(level, writeBox, 0, 9, 2, auroralButtercup.defaultBlockState());

        // 6. Enclosed Underground Root-Crypt (dx = -5..+5, dz = -5..+5, dy = -7..-1) + East Trapdoor Hatch & Ladder
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                setIfInChunk(level, writeBox, dx, -7, dz, overgrown);
                fillDownwardSupport(level, writeBox, dx, -8, dz, overgrown);

                boolean wall = (Math.abs(dx) == 5 || Math.abs(dz) == 5);
                // Floor at dy = -6
                BlockState cryptFloor;
                if (dx == 0 && dz == 0) {
                    cryptFloor = springStone;
                } else if (dx == 0 || dz == 0) {
                    cryptFloor = calcite;
                } else if (wall) {
                    cryptFloor = mossyBricks;
                } else {
                    cryptFloor = ((dx + dz) & 1) == 0 ? mossyBricks : stoneBricks;
                }
                setIfInChunk(level, writeBox, dx, -6, dz, cryptFloor);

                // Solid crypt ceiling at dy = -1 (except East ladder shaft at dx = 4, dz = 0)
                if (!(dx == 4 && dz == 0)) {
                    BlockState ceiling = (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) ? springStone : mossyBricks;
                    setIfInChunk(level, writeBox, dx, -1, dz, ceiling);
                }

                // Walls & interior (dy = -5..-2)
                for (int dy = -5; dy <= -2; dy++) {
                    if (wall) {
                        BlockState wallBlk;
                        if (Math.abs(dx) == 5 && Math.abs(dz) == 5) {
                            wallBlk = logY;
                        } else if (dx == 5 && Math.abs(dz) <= 1) {
                            wallBlk = crackedBricks;
                        } else {
                            wallBlk = ((dx + dy + dz) % 3 == 0) ? crackedBricks : mossyBricks;
                        }
                        setIfInChunk(level, writeBox, dx, dy, dz, wallBlk);
                    } else {
                        setIfInChunk(level, writeBox, dx, dy, dz, air);
                    }
                }
            }
        }

        // Overhead root-beams inside crypt at dy = -2 (avoiding ladder shaft at dx = 4, dz = 0)
        for (int dz = -4; dz <= 4; dz++) {
            setIfInChunk(level, writeBox, -2, -2, dz, stripZ);
            setIfInChunk(level, writeBox, 2, -2, dz, stripZ);
        }
        setIfInChunk(level, writeBox, -4, -2, -4, moss);
        setIfInChunk(level, writeBox, -4, -2, 4, moss);

        // Side Cracked Stone Bricks Hatch Frame (dx = 4..5, dz = -1..+1, dy = 0) + Materia-Echo Trapdoor + Ladder
        for (int dz = -1; dz <= 1; dz++) {
            setIfInChunk(level, writeBox, 5, 0, dz, crackedBricks);
            if (dz != 0) {
                setIfInChunk(level, writeBox, 4, 0, dz, crackedBricks);
            }
        }
        setIfInChunk(level, writeBox, 4, 0, 0, configureTrapdoor(echoTrapdoor, Direction.WEST, Half.TOP, false));
        BlockState ladderWest = nonWaterlogged(Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST));
        for (int dy = -5; dy <= -1; dy++) {
            setIfInChunk(level, writeBox, 4, dy, 0, ladderWest);
        }

        // 7. Strictly Indoor Root-Crypt Lanterns (4 hanging lanterns under solid dy = -1..0 masonry roof — 0 outdoor!)
        setIfInChunk(level, writeBox, -3, -2, -3, configureLantern(auroralLantern, true));
        setIfInChunk(level, writeBox, 3, -2, -3, configureLantern(sunGlazedLantern, true));
        setIfInChunk(level, writeBox, -3, -2, 3, configureLantern(sunGlazedLantern, true));
        setIfInChunk(level, writeBox, 3, -2, 3, configureLantern(auroralLantern, true));

        // 8. Root-Crypt Furnishings & Exact 2 Materia-Echo Loot Chests
        setIfInChunk(level, writeBox, -4, -5, 0, configureBarrel(echoBarrel, Direction.EAST));
        setIfInChunk(level, writeBox, -2, -5, -4, planks);
        setIfInChunk(level, writeBox, 0, -5, -4, calcite);
        setIfInChunk(level, writeBox, 0, -4, -4, pottedVitaeOrchid.defaultBlockState());
        setIfInChunk(level, writeBox, 0, -5, 4, calcite);
        setIfInChunk(level, writeBox, 0, -4, 4, pottedVitaeOrchid.defaultBlockState());
        setIfInChunk(level, writeBox, 2, -5, -4, Blocks.CRAFTING_TABLE.defaultBlockState());

        placeLootChest(level, writeBox, random, echoChest, getNorthCryptChestPos(), Direction.EAST);
        placeLootChest(level, writeBox, random, echoChest, getSouthCryptChestPos(), Direction.EAST);

        // 9. Explicitly connect all adjacent Materia-Echo Fence balustrades
        connectAllFences(level, writeBox);
    }

    private void placeVitaeDilutedEssenceFluid(WorldGenLevel level, BoundingBox writeBox,
                                               int dx, int dy, int dz, BlockState essenceFluidState) {
        BlockPos fluidPos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (!writeBox.isInside(fluidPos)) {
            return;
        }
        level.setBlock(fluidPos, essenceFluidState, Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(fluidPos) instanceof DilutedEssenceFluidBlockEntity fluidBe) {
            fluidBe.setEssenceType(EssenceType.VITAE);
            try {
                fluidBe.addCharge(8);
            } catch (Throwable ignored) {
            }
        }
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

    private static BlockState persistentLeaves(Block leavesBlock) {
        BlockState st = leavesBlock.defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, true);
        }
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

    private static Block resolveDilutedEssenceFluidBlock() {
        Optional<Block> reg = BuiltInRegistries.BLOCK.getOptional(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "diluted_essence_fluid_block"));
        if (reg.isPresent()) {
            return reg.get();
        }
        try {
            if (ModBlocks.DILUTED_ESSENCE_FLUID_BLOCK.isPresent()) {
                return ModBlocks.DILUTED_ESSENCE_FLUID_BLOCK.get();
            }
        } catch (Throwable ignored) {
        }
        return Blocks.WATER;
    }

    private static Block resolveBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path))
                .orElse(fallback);
    }
}
