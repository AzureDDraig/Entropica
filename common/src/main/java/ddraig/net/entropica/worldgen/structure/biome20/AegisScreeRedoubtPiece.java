package ddraig.net.entropica.worldgen.structure.biome20;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import ddraig.net.entropica.worldgen.feature.biome20.Biome20FeatureHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BlastFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

import java.util.Optional;

/**
 * Programmatic 3D generator for Biome #20's 100% Core-Free &amp; Anchor-Free alpine landmark:
 * {@code Aegis Scree Redoubt} ({@code 20 x 19 x 20},
 * {@code dx = -10..+9, dy = -3..+15, dz = -10..+9}).
 *
 * <ul>
 *   <li><b>Strictly ZERO Core blocks and ZERO Anchor blocks</b> (purely architectural, environmental,
 *       lantern, chest, and utility blocks).</li>
 *   <li><b>1. Grounded Scree Terrace, Reinforced Bramble Parapet &amp; NE Quartz Monolith ({@code dy = -3..0})</b>:
 *       {@code Stone}, {@code Andesite}, {@code Tuff}, {@code Coarse Gravel}, &amp; {@code Quartz Rubble}
 *       plinth + downward slope skirt pilings, ringed by {@code Loose Scree Slabs} stabilized by
 *       perimeter {@code Shielding Bramble}, an integrated NE {@code Geometric Quartz & Aegis Monolith},
 *       and an East Prospector's Sifting Courtyard.</li>
 *   <li><b>2. Fortified Keep, Fluted Quartz Corner Buttresses &amp; Glass Embrasures ({@code dy = 1..6})</b>:
 *       {@code Tuff Bricks}, {@code Polished Andesite}, &amp; {@code Aegis-Plated Stone} walls framed by
 *       {@code Quartz Pillar} &amp; {@code Aegis Quartz Block} buttresses, {@code Aegis/Arid Glass}
 *       windows, and a fortified South Gatehouse.</li>
 *   <li><b>3. Mezzanine Watch-Loft, Crenellated NW Watch-Turret &amp; Top-Supported {@code Tough Fiber Rope}</b>:
 *       {@code dy = 6} watch-loft and {@code dy = 7..15} crenellated quartz-and-tuff turret accessed via
 *       a {@code 9}-block climbable {@code tough_fiber_rope} hoist ({@code (-2, 2..10, -1)}) suspended
 *       directly beneath solid {@code Stripped Silver Pine Wood} ({@code (-2, 11, -1)}).</li>
 *   <li><b>4. 5 Retextured {@code entropica:aegis_scree_lantern}s &amp; 2 Clean Loot Chests</b>:
 *       Ground-floor Quartermaster &amp; Sifter's Chest ({@code (0, 2, 2)}) and Upper Watch-Loft
 *       Expedition Chest ({@code (0, 7, -2)}) stocked from
 *       {@link ModStructures#AEGIS_SCREE_REDOUBT_CHEST_LOOT}.</li>
 * </ul>
 */
public class AegisScreeRedoubtPiece extends StructurePiece {

    private static final ResourceLocation AEGIS_TORTOISE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_tortoise");

    private final int originX;
    private final int baseY;
    private final int originZ;
    private boolean spawnedCourtyardTortoise;

    public AegisScreeRedoubtPiece(int originX, int baseY, int originZ) {
        // Exact 20 (X: -10..+9) x 19 (Y: -3..+15) x 20 (Z: -10..+9) bounding box
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 10,
                baseY - 3,
                originZ - 10,
                originX + 9,
                baseY + 15,
                originZ + 9
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
        this.spawnedCourtyardTortoise = false;
    }

    public AegisScreeRedoubtPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 10);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 3);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 10);
        this.spawnedCourtyardTortoise = tag.getBooleanOr("SpawnedCourtyardTortoise", false);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.AEGIS_SCREE_REDOUBT_PIECE.isPresent()) {
            return ModStructures.AEGIS_SCREE_REDOUBT_PIECE.get();
        }
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                Entropica.MODID, "aegis_scree_redoubt_piece");
        return BuiltInRegistries.STRUCTURE_PIECE.getOptional(id).orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putBoolean("SpawnedCourtyardTortoise", this.spawnedCourtyardTortoise);
    }

    public int getOriginX() {
        return this.originX;
    }

    public int getBaseY() {
        return this.baseY;
    }

    public int getOriginZ() {
        return this.originZ;
    }

    public BlockPos getQuartermasterChestPos() {
        return toWorld(0, 2, 2);
    }

    public BlockPos getLoftExpeditionChestPos() {
        return toWorld(0, 7, -2);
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
        clearInteriorAndCourtyardAir(level, chunkBox);
        buildScreeTerraceMonolithAndSiftingYard(level, chunkBox);
        buildKeepButtressesGatehouseAndTurret(level, chunkBox);
        buildLoftRopeLanternsAndChests(level, chunkBox, random);
        spawnResidentAegisTortoise(level, chunkBox);
    }

    private void clearInteriorAndCourtyardAir(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int dx = -9; dx <= 8; dx++) {
            for (int dz = -9; dz <= 8; dz++) {
                if (Math.hypot(dx + 0.5D, dz + 0.5D) <= 9.7D) {
                    for (int dy = 1; dy <= 15; dy++) {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    }
                }
            }
        }
    }

    private void buildScreeTerraceMonolithAndSiftingYard(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState polAndesite = Blocks.POLISHED_ANDESITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState tuffBricks = Blocks.TUFF_BRICKS.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState gravel = Blocks.GRAVEL.defaultBlockState();
        BlockState coarseGravel = Biome20FeatureHelper.coarseGravel();
        BlockState quartzRubble = Biome20FeatureHelper.quartzRubble();
        BlockState screeSlab = Biome20FeatureHelper.reinforcedLooseScreeSlab(SlabType.BOTTOM);
        BlockState bramble = Biome20FeatureHelper.shieldingBramble();
        BlockState quartzPillar = Biome20FeatureHelper.quartzPillar(Direction.Axis.Y);
        BlockState aegisQuartz = Biome20FeatureHelper.aegisQuartzBlock();
        BlockState aegisCluster = Biome20FeatureHelper.aegisQuartzCluster(Direction.UP);
        BlockState aegisPlated = Biome20FeatureHelper.aegisPlatedStone();
        BlockState fence = Biome20FeatureHelper.silverPineFence();
        BlockState barrelUp = Biome20FeatureHelper.silverPineBarrel(Direction.UP);
        BlockState standingLantern = Biome20FeatureHelper.aegisScreeLantern(false);
        BlockState saxifrage = Biome20FeatureHelper.quartzSaxifrage();

        // 1. Grounded mountain-pass scree terrace + downward slope skirt pilings
        for (int dx = -10; dx <= 9; dx++) {
            for (int dz = -10; dz <= 9; dz++) {
                double r = Math.hypot(dx + 0.5D, dz + 0.5D);
                if (r > 10.3D) {
                    continue;
                }
                fillSupportDown(level, chunkBox, dx, -4, dz, tuff, andesite);
                setRel(level, chunkBox, dx, -3, dz, stone);
                setRel(level, chunkBox, dx, -2, dz, ((dx + dz) & 1) == 0 ? andesite : tuff);
                setRelNoShapeUpdate(level, chunkBox, dx, -1, dz, ((dx + dz) & 1) == 0 ? coarseGravel : tuff);

                int m = Math.floorMod(dx * 3 + dz * 5, 7);
                BlockState surf;
                if (m <= 1) {
                    surf = coarseGravel;
                } else if (m <= 3) {
                    surf = gravel;
                } else if (m == 4) {
                    surf = coarseDirt;
                } else if (m == 5) {
                    surf = andesite;
                } else {
                    surf = quartzRubble;
                }
                setRelNoShapeUpdate(level, chunkBox, dx, 0, dz, surf);

                // Outer scree apron reinforced by perimeter Shielding Bramble
                if (r >= 8.0D && r <= 9.6D) {
                    if (Math.floorMod(dx + dz, 3) == 0) {
                        setRel(level, chunkBox, dx, 1, dz, bramble);
                    } else if (((dx + dz) & 1) == 0) {
                        setRelNoShapeUpdate(level, chunkBox, dx, 1, dz, screeSlab);
                    }
                }
            }
        }

        // 2. Integrated NE Geometric Quartz & Aegis Monolith Outcrop (dx = 5..8, dz = -8..-5)
        for (int dx = 5; dx <= 8; dx++) {
            for (int dz = -8; dz <= -5; dz++) {
                if (Math.hypot(dx - 6.5D, dz + 6.5D) <= 2.3D) {
                    setRelNoShapeUpdate(level, chunkBox, dx, 0, dz, quartzRubble);
                    setRel(level, chunkBox, dx, 1, dz, Blocks.AIR.defaultBlockState());
                }
            }
        }
        int[][] monoCols = {
                {6, -6, 10}, {7, -6, 8}, {6, -7, 7}, {5, -6, 5}, {6, -5, 5}, {7, -7, 6}
        };
        for (int[] mc : monoCols) {
            int mx = mc[0];
            int mz = mc[1];
            int mh = mc[2];
            for (int dy = 1; dy <= mh; dy++) {
                BlockState blk = (dy == mh || Math.floorMod(dy + mx, 3) == 0) ? aegisQuartz : quartzPillar;
                setRel(level, chunkBox, mx, dy, mz, blk);
            }
        }
        setRel(level, chunkBox, 6, 11, -6, aegisCluster);
        setRel(level, chunkBox, 7, 9, -6, aegisCluster);

        // 3. East Courtyard Prospector's Sifting Yard (dx = 3..8, dz = -2..5)
        for (int dx = 3; dx <= 8; dx++) {
            for (int dz = -2; dz <= 5; dz++) {
                if (Math.hypot(dx - 5.5D, dz - 1.5D) <= 3.8D) {
                    setRel(level, chunkBox, dx, 0, dz, ((dx + dz) & 1) == 0 ? tuffBricks : polAndesite);
                    setRel(level, chunkBox, dx, 1, dz, Blocks.AIR.defaultBlockState());
                }
            }
        }
        setRelNoShapeUpdate(level, chunkBox, 5, 1, -1, quartzRubble);
        setRelNoShapeUpdate(level, chunkBox, 6, 1, -1, quartzRubble);
        setRelNoShapeUpdate(level, chunkBox, 5, 1, 0, screeSlab);
        setRel(level, chunkBox, 4, 1, 3, barrelUp);
        setRel(level, chunkBox, 5, 1, 4, Blocks.CRAFTING_TABLE.defaultBlockState());

        // Lantern #1: Courtyard Sifting Yard Waymarker Beacon at (8, 4, 2)
        setRel(level, chunkBox, 8, 1, 2, aegisPlated);
        setRel(level, chunkBox, 8, 2, 2, fence);
        setRel(level, chunkBox, 8, 3, 2, fence);
        setRel(level, chunkBox, 8, 4, 2, standingLantern);
        setRel(level, chunkBox, 7, 1, 5, saxifrage);
    }

    private void buildKeepButtressesGatehouseAndTurret(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState tuffBricks = Blocks.TUFF_BRICKS.defaultBlockState();
        BlockState polAndesite = Blocks.POLISHED_ANDESITE.defaultBlockState();
        BlockState smoothQuartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        BlockState smoothQuartzSlab = Biome20FeatureHelper.smoothQuartzSlab(SlabType.BOTTOM);
        BlockState smoothQuartzStairsN = Biome20FeatureHelper.smoothQuartzStairs(Direction.NORTH, Half.BOTTOM);
        BlockState quartzPillar = Biome20FeatureHelper.quartzPillar(Direction.Axis.Y);
        BlockState aegisQuartz = Biome20FeatureHelper.aegisQuartzBlock();
        BlockState aegisCluster = Biome20FeatureHelper.aegisQuartzCluster(Direction.UP);
        BlockState aegisPlated = Biome20FeatureHelper.aegisPlatedStone();
        BlockState aegisGlass = Biome20FeatureHelper.aegisGlass();
        BlockState aridGlass = Biome20FeatureHelper.aridGlass();
        BlockState planks = Biome20FeatureHelper.silverPinePlanks();
        BlockState stairNorth = Biome20FeatureHelper.silverPineStairs(Direction.NORTH, Half.BOTTOM);
        BlockState stairWest = Biome20FeatureHelper.silverPineStairs(Direction.WEST, Half.BOTTOM);

        // 1. Raised Bastion Keep Plinth & Main Floor (dx = -8..2, dz = -7..4, dy = 0..1)
        for (int dx = -8; dx <= 2; dx++) {
            for (int dz = -7; dz <= 4; dz++) {
                boolean isRim = (dx == -8 || dx == 2 || dz == -7 || dz == 4);
                setRel(level, chunkBox, dx, 0, dz, isRim ? aegisPlated : tuffBricks);
                if (isRim) {
                    setRel(level, chunkBox, dx, 1, dz, ((dx + dz) & 1) == 0 ? aegisPlated : tuffBricks);
                } else if (dx >= -4 && dx <= -1 && dz >= -2 && dz <= 1) {
                    // Decorative Smooth Quartz & Aegis Glass floor mosaic (ZERO Cores / ZERO Anchors!)
                    boolean centerPane = (dx == -3 || dx == -2) && (dz == -1 || dz == 0);
                    setRel(level, chunkBox, dx, 1, dz, centerPane ? aegisGlass : smoothQuartz);
                } else {
                    setRel(level, chunkBox, dx, 1, dz, planks);
                }
            }
        }
        // Thresholds for South Gatehouse & East Courtyard Archway
        setRel(level, chunkBox, -3, 1, 4, planks);
        setRel(level, chunkBox, -2, 1, 4, planks);
        setRel(level, chunkBox, 2, 1, 1, planks);
        setRel(level, chunkBox, 2, 1, 2, planks);

        // 2. South Fortified Gatehouse Steps & Bollards (dx = -5..0, dz = 5..6)
        for (int gx = -4; gx <= -1; gx++) {
            setRel(level, chunkBox, gx, 0, 5, tuffBricks);
            setRel(level, chunkBox, gx, 1, 5, polAndesite);
            setRel(level, chunkBox, gx, 0, 6, polAndesite);
            setRel(level, chunkBox, gx, 1, 6, smoothQuartzStairsN);
        }
        for (int bx : new int[]{-5, 0}) {
            setRel(level, chunkBox, bx, 0, 5, aegisPlated);
            for (int gy = 1; gy <= 4; gy++) {
                setRel(level, chunkBox, bx, gy, 5, (gy == 2 || gy == 3) ? quartzPillar : aegisPlated);
            }
        }
        for (int lx = -5; lx <= 0; lx++) {
            setRel(level, chunkBox, lx, 5, 5, tuffBricks);
        }
        setRel(level, chunkBox, -5, 6, 5, smoothQuartzSlab);
        setRel(level, chunkBox, 0, 6, 5, smoothQuartzSlab);

        // 3. Main Bastion Masonry Walls, Fluted Quartz Corner Buttresses & Aegis/Arid Glass Embrasures (dy = 2..6)
        for (int dx = -7; dx <= 2; dx++) {
            for (int dz = -6; dz <= 4; dz++) {
                boolean isX = (dx == -7 || dx == 2);
                boolean isZ = (dz == -6 || dz == 4);
                if (!isX && !isZ) {
                    continue;
                }
                boolean isCorner = isX && isZ;
                for (int dy = 2; dy <= 6; dy++) {
                    if (isCorner) {
                        setRel(level, chunkBox, dx, dy, dz, (dy == 3 || dy == 6) ? aegisQuartz : quartzPillar);
                    } else if (dz == 4 && (dx == -3 || dx == -2) && dy <= 4) {
                        // Open South Gatehouse doorway
                        setRel(level, chunkBox, dx, dy, dz, Blocks.AIR.defaultBlockState());
                    } else if (dx == 2 && (dz == 1 || dz == 2) && dy <= 3) {
                        // Open East Sifting Courtyard archway
                        setRel(level, chunkBox, dx, dy, dz, Blocks.AIR.defaultBlockState());
                    } else if ((dy == 3 || dy == 4)
                            && ((isX && (dz == -3 || dz == -2)) || (dz == -6 && dx >= -4 && dx <= -2))) {
                        setRel(level, chunkBox, dx, dy, dz, (((dx + dy + dz) & 1) == 0) ? aegisGlass : aridGlass);
                    } else if (dy == 2) {
                        setRel(level, chunkBox, dx, dy, dz, aegisPlated);
                    } else {
                        setRel(level, chunkBox, dx, dy, dz, (((dx + dy + dz) & 1) == 0) ? tuffBricks : polAndesite);
                    }
                }
            }
        }

        // Fluted Quartz Exterior Wall Pilasters
        int[][] pilasters = {{-8, -6}, {-8, 4}, {-7, -7}, {2, -7}};
        for (int[] p : pilasters) {
            for (int wy = 1; wy <= 6; wy++) {
                setRel(level, chunkBox, p[0], wy, p[1], quartzPillar);
            }
            setRel(level, chunkBox, p[0], 7, p[1], aegisCluster);
        }

        // 4. NW Crenellated Quartz & Tuff Watch-Turret (dx = -7..-1, dz = -6..0, dy = 7..15)
        for (int dx = -7; dx <= -1; dx++) {
            for (int dz = -6; dz <= 0; dz++) {
                boolean isTx = (dx == -7 || dx == -1);
                boolean isTz = (dz == -6 || dz == 0);
                if (!isTx && !isTz) {
                    continue;
                }
                boolean tCorner = isTx && isTz;
                for (int dy = 7; dy <= 12; dy++) {
                    if (dz == 0 && (dx == -3 || dx == -2) && dy <= 9) {
                        setRel(level, chunkBox, dx, dy, dz, Blocks.AIR.defaultBlockState());
                        continue;
                    }
                    if (tCorner) {
                        setRel(level, chunkBox, dx, dy, dz, (dy == 9 || dy == 12) ? aegisQuartz : quartzPillar);
                    } else if ((dy == 9 || dy == 10)
                            && ((isTx && (dz == -4 || dz == -3)) || (isTz && (dx == -5 || dx == -4)))) {
                        setRel(level, chunkBox, dx, dy, dz, aegisGlass);
                    } else {
                        setRel(level, chunkBox, dx, dy, dz, (((dx + dy + dz) & 1) == 0) ? tuffBricks : polAndesite);
                    }
                }
            }
        }
        // Turret roof deck (dy = 12) & crenellated battlements (dy = 13..15)
        for (int dx = -7; dx <= -1; dx++) {
            for (int dz = -6; dz <= 0; dz++) {
                if (dx >= -6 && dx <= -2 && dz >= -5 && dz <= -1) {
                    setRel(level, chunkBox, dx, 12, dz, planks);
                }
                boolean isEdge = (dx == -7 || dx == -1 || dz == -6 || dz == 0);
                boolean isCorner = (dx == -7 || dx == -1) && (dz == -6 || dz == 0);
                if (isCorner || (isEdge && ((dx + dz) & 1) == 0)) {
                    setRel(level, chunkBox, dx, 13, dz, isCorner ? smoothQuartz : tuffBricks);
                }
            }
        }
        for (int[] tc : new int[][]{{-7, -6}, {-1, -6}, {-7, 0}, {-1, 0}}) {
            setRel(level, chunkBox, tc[0], 14, tc[1], aegisQuartz);
            setRel(level, chunkBox, tc[0], 15, tc[1], aegisCluster);
        }

        // 5. Sloped Silver-Pine & Smooth-Quartz Alpine Roof over SE Keep Half (dy = 7..10)
        for (int zStep = 0; zStep < 4; zStep++) {
            int rz = 1 + zStep;
            int ry = 10 - zStep;
            for (int rx = -7; rx <= 2; rx++) {
                setRel(level, chunkBox, rx, ry, rz, (rx == -7 || rx == 2) ? smoothQuartz : stairNorth);
                if (rz < 4) {
                    setRel(level, chunkBox, rx, ry - 1, rz, planks);
                }
            }
        }
        for (int xStep = 0; xStep < 3; xStep++) {
            int rx = xStep;
            int ry = 10 - xStep;
            for (int rz = -6; rz <= 0; rz++) {
                setRel(level, chunkBox, rx, ry, rz, (rz == -6 || rz == 0) ? smoothQuartz : stairWest);
                if (rx < 2) {
                    setRel(level, chunkBox, rx, ry - 1, rz, planks);
                }
            }
        }
    }

    private void buildLoftRopeLanternsAndChests(
            WorldGenLevel level,
            BoundingBox chunkBox,
            RandomSource random
    ) {
        BlockState planks = Biome20FeatureHelper.silverPinePlanks();
        BlockState fence = Biome20FeatureHelper.silverPineFence();
        BlockState beamX = Biome20FeatureHelper.strippedSilverPineWood(Direction.Axis.X);
        BlockState tuffBricks = Blocks.TUFF_BRICKS.defaultBlockState();
        BlockState barrelUp = Biome20FeatureHelper.silverPineBarrel(Direction.UP);
        BlockState barrelSouth = Biome20FeatureHelper.silverPineBarrel(Direction.SOUTH);
        BlockState quartzRubble = Biome20FeatureHelper.quartzRubble();
        BlockState rope = Biome20FeatureHelper.toughFiberRope();
        BlockState hangingLantern = Biome20FeatureHelper.aegisScreeLantern(true);
        BlockState standingLantern = Biome20FeatureHelper.aegisScreeLantern(false);
        BlockState blastFurnace = Blocks.BLAST_FURNACE.defaultBlockState()
                .setValue(BlastFurnaceBlock.FACING, Direction.EAST);

        // 1. Mezzanine Watch-Loft Floor (dy = 6, dx = -6..1, dz = -5..0) + Open Climb Shaft at (-2, 6, -1)
        for (int lx = -6; lx <= 1; lx++) {
            for (int lz = -5; lz <= 0; lz++) {
                if (lx == -2 && lz == -1) {
                    setRel(level, chunkBox, lx, 6, lz, Blocks.AIR.defaultBlockState());
                } else {
                    setRel(level, chunkBox, lx, 6, lz, planks);
                }
            }
        }
        for (int rxF : new int[]{-6, -5, -4, 0, 1}) {
            setRel(level, chunkBox, rxF, 7, 0, fence);
        }

        // 2. Ground-Floor Assayer Blast Furnace, Barrels & Quartermaster Chest #1 (0, 2, 2)
        setRel(level, chunkBox, -6, 2, -1, blastFurnace);
        setRel(level, chunkBox, -6, 2, -2, tuffBricks);
        setRel(level, chunkBox, -6, 3, -1, tuffBricks);
        setRel(level, chunkBox, -6, 2, -5, barrelUp);
        setRel(level, chunkBox, -6, 3, -5, barrelSouth);
        placeLootChest(level, chunkBox, random, 0, 2, 2, Direction.NORTH);
        setRel(level, chunkBox, 1, 2, 3, barrelUp);
        setRel(level, chunkBox, 1, 2, -4, barrelSouth);
        setRelNoShapeUpdate(level, chunkBox, 1, 2, -5, quartzRubble);

        // 3. Top-Supported Climbable Tough Fiber Rope Hoist at (-2, 2..10, -1)
        // Place sturdy Stripped Silver Pine Wood beam directly overhead at (-2, 11, -1) FIRST!
        setRel(level, chunkBox, -2, 11, -1, beamX);
        setRel(level, chunkBox, -1, 11, -1, tuffBricks);
        for (int ry = 10; ry >= 2; ry--) {
            setRelNoShapeUpdate(level, chunkBox, -2, ry, -1, rope);
        }

        // 4. Upper Mezzanine Watch-Loft Warden's Expedition Chest #2 (0, 7, -2) + Provisions Barrel
        placeLootChest(level, chunkBox, random, 0, 7, -2, Direction.WEST);
        setRel(level, chunkBox, 0, 7, -3, barrelUp);

        // 5. Remaining 4 Retextured Aegis Scree Lanterns (#1 already placed at (8, 4, 2))
        setRel(level, chunkBox, -2, 4, 5, hangingLantern);   // #2 South Gatehouse portal lintel lantern (under y=5 lintel)
        setRel(level, chunkBox, -6, 4, -1, standingLantern); // #3 Ground-floor Assayer Forge sconce lantern (above y=3 hood)
        setRel(level, chunkBox, -4, 5, -3, hangingLantern);  // #4 Ground hall ceiling lantern (under y=6 loft planks)
        setRel(level, chunkBox, -4, 11, -3, hangingLantern); // #5 High Watch-Turret ceiling lantern (under y=12 turret deck)
    }

    private void placeLootChest(
            WorldGenLevel level,
            BoundingBox chunkBox,
            RandomSource random,
            int dx,
            int dy,
            int dz,
            Direction facing
    ) {
        BlockPos pos = toWorld(dx, dy, dz);
        if (!chunkBox.isInside(pos)) {
            return;
        }
        BlockState chestState = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing);
        level.setBlock(pos, chestState, Block.UPDATE_CLIENTS);
        RandomizableContainer.setBlockEntityLootTable(
                level, random, pos, ModStructures.AEGIS_SCREE_REDOUBT_CHEST_LOOT);
    }

    private void spawnResidentAegisTortoise(WorldGenLevel level, BoundingBox chunkBox) {
        if (this.spawnedCourtyardTortoise) {
            return;
        }
        Optional<EntityType<?>> tortoiseOpt = BuiltInRegistries.ENTITY_TYPE.getOptional(AEGIS_TORTOISE_ID);
        if (tortoiseOpt.isEmpty()) {
            return;
        }
        BlockPos courtyardPos = toWorld(5, 1, 2);
        if (!chunkBox.isInside(courtyardPos)) {
            return;
        }
        this.spawnedCourtyardTortoise = true;
        Entity entity = tortoiseOpt.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
        if (entity == null) {
            return;
        }
        entity.setPos(courtyardPos.getX() + 0.5D, courtyardPos.getY(), courtyardPos.getZ() + 0.5D);
        if (entity instanceof Mob mob) {
            mob.setPersistenceRequired();
        }
        level.addFreshEntityWithPassengers(entity);
    }

    private void fillSupportDown(
            WorldGenLevel level,
            BoundingBox chunkBox,
            int dx,
            int startDy,
            int dz,
            BlockState tuff,
            BlockState andesite
    ) {
        int wx = this.originX + dx;
        int wz = this.originZ + dz;
        if (wx < chunkBox.minX() || wx > chunkBox.maxX() || wz < chunkBox.minZ() || wz > chunkBox.maxZ()) {
            return;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int minFillY = Math.max(level.getMinY() + 2, this.baseY - 18);
        for (int wy = this.baseY + startDy; wy >= minFillY; wy--) {
            cursor.set(wx, wy, wz);
            BlockState existing = level.getBlockState(cursor);
            if (Biome20FeatureHelper.isSolidScreeGround(existing)
                    || existing.is(Blocks.BEDROCK)
                    || existing.is(Blocks.DEEPSLATE)) {
                break;
            }
            level.setBlock(cursor, (((dx + wy + dz) & 1) == 0) ? tuff : andesite,
                    Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private BlockPos toWorld(int dx, int dy, int dz) {
        return new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
    }

    private void setRel(WorldGenLevel level, BoundingBox chunkBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = toWorld(dx, dy, dz);
        if (chunkBox.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }

    private void setRelNoShapeUpdate(WorldGenLevel level, BoundingBox chunkBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = toWorld(dx, dy, dz);
        if (chunkBox.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }
}
