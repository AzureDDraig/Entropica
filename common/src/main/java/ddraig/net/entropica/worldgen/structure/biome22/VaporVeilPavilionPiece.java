package ddraig.net.entropica.worldgen.structure.biome22;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import ddraig.net.entropica.worldgen.feature.biome22.Biome22FeatureHelper;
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
 * Programmatic 3D generator for Biome #22's 100% Core-Free &amp; Anchor-Free alpine landmark:
 * {@code Vapor-Veil Thermal Pavilion} ({@code 20 x 20 x 19},
 * {@code dx = -10..+9, dy = -3..+15, dz = -10..+9}).
 *
 * <ul>
 *   <li><b>Strictly ZERO Core blocks, ZERO Anchor blocks, and ZERO masonry block variants</b>:
 *       100% natural {@code Tuff}, {@code Basalt}, {@code Smooth Basalt}, {@code Calcite}, &amp;
 *       {@code Geyser Sinter} foundation paired with {@code Silver Pine} &amp; {@code Amber-Wood} timber.</li>
 *   <li><b>1. Grounded 20x20 Natural Terraced Plinth &amp; SE Hot-Spring Approach ({@code dy = -3..0})</b>:
 *       Concentric {@code Geyser Sinter}, {@code Calcite}, &amp; {@code Moss Block} terraces over downward
 *       {@code Tuff} &amp; {@code Basalt} slope skirts, plus a cascading SE warm spring pool &amp; Lantern #1 {@code (8, 4, 4)}.</li>
 *   <li><b>2. Open-Air Timber Bathhouse, Twin Mineral Soaking Pools &amp; Courtyard Geyser Elevator ({@code dy = 1..7})</b>:
 *       West {@code (-6..-3, -3..0)} &amp; East {@code (1..4, -3..0)} warm soaking pools fed by {@code Steam Vents}
 *       &amp; {@code Vapor Condensers} ({@code (-5, 2, -4)}, {@code (3, 2, -4)}), central unobstructed
 *       {@code Geyser Spout} ({@code (-1, 2, 2)}) framed by {@code 3} {@code Vapor Lift Mats}, Herbalist
 *       Chest #1 ({@code (-6, 2, 2)}), and {@code Vapor}/{@code Aura}/{@code Peach Glass} skylights.</li>
 *   <li><b>3. High Mist-Lookout Loft &amp; Continuous {@code Tough Fiber Rope} ({@code dy = 8..15})</b>:
 *       {@code (-1, 2..12, -1)} climbable {@code tough_fiber_rope} suspended beneath {@code (-1, 13, -1)},
 *       Mountaineer Chest #2 ({@code (1, 8, -4)}), and {@code 5} {@code entropica:alpine_vapor_lantern}s.</li>
 * </ul>
 */
public class VaporVeilPavilionPiece extends StructurePiece {

    private static final ResourceLocation VAPOR_MIST_WOLF_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vapor_mist_wolf");

    private final int originX;
    private final int baseY;
    private final int originZ;
    private boolean spawnedCourtyardWolf;

    public VaporVeilPavilionPiece(int originX, int baseY, int originZ) {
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
        this.spawnedCourtyardWolf = false;
    }

    public VaporVeilPavilionPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 10);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 3);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 10);
        this.spawnedCourtyardWolf = tag.getBooleanOr("SpawnedCourtyardWolf", false);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.VAPOR_VEIL_PAVILION_PIECE.isPresent()) {
            return ModStructures.VAPOR_VEIL_PAVILION_PIECE.get();
        }
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                Entropica.MODID, "vapor_veil_pavilion_piece");
        return BuiltInRegistries.STRUCTURE_PIECE.getOptional(id).orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putBoolean("SpawnedCourtyardWolf", this.spawnedCourtyardWolf);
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

    public BlockPos getHerbalistChestPos() {
        return toWorld(-6, 2, 2);
    }

    public BlockPos getLoftChestPos() {
        return toWorld(1, 8, -4);
    }

    public BlockPos getGeyserSpoutPos() {
        return toWorld(-1, 2, 2);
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
        clearPavilionAirEnvelope(level, chunkBox);
        buildNaturalTerracedPlinthAndApproachPool(level, chunkBox);
        buildBathhouseDeckTwinPoolsAndGeyserElevator(level, chunkBox, random);
        buildTimberColonnadeSkylightsAndMistLoft(level, chunkBox, random);
        spawnResidentCourtyardWolf(level, chunkBox);
    }

    private void clearPavilionAirEnvelope(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int dx = -10; dx <= 9; dx++) {
            for (int dz = -10; dz <= 9; dz++) {
                double r = Math.hypot(dx + 0.5D, dz + 0.5D);
                if (r <= 11.4D && (Math.abs(dx + 0.5D) + Math.abs(dz + 0.5D) <= 16.5D)) {
                    for (int dy = 1; dy <= 15; dy++) {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    }
                }
            }
        }
    }

    private void buildNaturalTerracedPlinthAndApproachPool(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState basalt = Blocks.BASALT.defaultBlockState();
        BlockState smoothBasalt = Blocks.SMOOTH_BASALT.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState mossBlock = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState sinter = Biome22FeatureHelper.geyserSinter();
        BlockState springStone = Biome22FeatureHelper.steamingSpringStone();
        BlockState steamVent = Biome22FeatureHelper.steamVent();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState basaltCol = Biome22FeatureHelper.basaltColumn(Direction.Axis.Y);
        BlockState tuffWall = Biome22FeatureHelper.tuffWall();
        BlockState fence = Biome22FeatureHelper.silverPineFence();
        BlockState standingLantern = Biome22FeatureHelper.alpineVaporLantern(false);
        BlockState mistBell = Biome22FeatureHelper.alpineMistBell();
        BlockState fern = Biome22FeatureHelper.mistVeilFern();

        // 1. Grounded 20x20 Natural Terraced Plinth (dx = -10..+9, dz = -10..+9, dy = -3..0)
        for (int dx = -10; dx <= 9; dx++) {
            for (int dz = -10; dz <= 9; dz++) {
                double r = Math.hypot(dx + 0.5D, dz + 0.5D);
                if (r <= 11.4D && (Math.abs(dx + 0.5D) + Math.abs(dz + 0.5D) <= 16.5D)) {
                    fillSupportDown(level, chunkBox, dx, -4, dz, tuff, basalt);
                    double wNoise = 0.6D * Math.sin(dx * 0.5D + 0.4D) + 0.5D * Math.cos(dz * 0.5D - 0.3D);
                    setRel(level, chunkBox, dx, -3, dz, (wNoise < -0.2D) ? basalt : tuff);
                    setRel(level, chunkBox, dx, -2, dz, (wNoise < -0.1D) ? smoothBasalt : tuff);
                    setRel(level, chunkBox, dx, -1, dz, (r <= 8.2D) ? sinter : calcite);

                    double contour = r + 0.45D * wNoise;
                    BlockState surf;
                    if (contour <= 7.8D) {
                        surf = sinter;
                    } else if (contour <= 9.1D) {
                        surf = calcite;
                    } else {
                        surf = mossBlock;
                    }
                    setRel(level, chunkBox, dx, 0, dz, surf);

                    if (r >= 8.6D && r <= 10.3D && Math.floorMod(dx * 2 + dz * 3, 5) == 0) {
                        setRel(level, chunkBox, dx, 1, dz,
                                (((dx + dz) & 1) == 0) ? mistBell : fern);
                    }
                }
            }
        }

        // Exact X: -10..+9 and Z: -10..+9 grounded natural terraced sinter & tuff spurs
        for (int[] spur : new int[][]{{-10, 0}, {9, 0}, {0, -10}, {0, 9}}) {
            fillSupportDown(level, chunkBox, spur[0], -4, spur[1], tuff, basalt);
            for (int sy = -3; sy <= 0; sy++) {
                setRel(level, chunkBox, spur[0], sy, spur[1], (sy == 0) ? sinter : tuff);
            }
        }

        // 2. SE Cascading Hot-Spring Approach Pool (dx = 5..8, dz = 4..7) + Trail Lantern #1 at (8, 4, 4)
        for (int dx = 5; dx <= 8; dx++) {
            for (int dz = 4; dz <= 7; dz++) {
                double d = Math.hypot(dx - 6.5D, dz - 5.8D);
                if (d <= 2.1D) {
                    setRel(level, chunkBox, dx, -1, dz, (dx == 6 && dz == 6) ? steamVent : springStone);
                    setRel(level, chunkBox, dx, 0, dz, water);
                    setRel(level, chunkBox, dx, 1, dz, air);
                } else if (d <= 2.9D) {
                    setRel(level, chunkBox, dx, -1, dz, sinter);
                    setRel(level, chunkBox, dx, 0, dz, sinter);
                }
            }
        }
        // Guarantee lateral containment around SE approach pool water
        for (int dx = 5; dx <= 8; dx++) {
            for (int dz = 4; dz <= 7; dz++) {
                if (Math.hypot(dx - 6.5D, dz - 5.8D) <= 2.1D) {
                    for (Direction h : Direction.Plane.HORIZONTAL) {
                        int nx = dx + h.getStepX();
                        int nz = dz + h.getStepZ();
                        if (Math.hypot(nx - 6.5D, nz - 5.8D) > 2.1D) {
                            fillSupportDown(level, chunkBox, nx, -1, nz, tuff, basalt);
                            setRel(level, chunkBox, nx, 0, nz, sinter);
                        }
                    }
                }
            }
        }

        setRel(level, chunkBox, 8, 1, 4, basaltCol);
        setRel(level, chunkBox, 8, 2, 4, tuffWall);
        setRel(level, chunkBox, 8, 3, 4, fence);
        placeLantern(level, chunkBox, 8, 4, 4, standingLantern); // Lantern #1 (SE Terraced Spring Approach)
    }

    private void buildBathhouseDeckTwinPoolsAndGeyserElevator(
            WorldGenLevel level,
            BoundingBox chunkBox,
            RandomSource random
    ) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState sinter = Biome22FeatureHelper.geyserSinter();
        BlockState springStone = Biome22FeatureHelper.steamingSpringStone();
        BlockState steamVent = Biome22FeatureHelper.steamVent();
        BlockState condenser = Biome22FeatureHelper.vaporCondenser();
        BlockState lichenDown = Biome22FeatureHelper.vaporWeaverLichen(Direction.DOWN);
        BlockState geyserSpout = Biome22FeatureHelper.geyserSpout(false);
        BlockState liftMat = Biome22FeatureHelper.vaporLiftMat();
        BlockState spPlanks = Biome22FeatureHelper.silverPinePlanks();
        BlockState amberPlanks = Biome22FeatureHelper.amberPlanks();
        BlockState amberStairsNorth = Biome22FeatureHelper.amberStairs(Direction.NORTH, Half.BOTTOM);
        BlockState amberBarrelUp = Biome22FeatureHelper.amberBarrel(Direction.UP);

        // 1. Bathhouse Timber & Geyser Sinter Main Deck (dx = -8..+6, dz = -8..+6, dy = 1)
        for (int dx = -8; dx <= 6; dx++) {
            for (int dz = -8; dz <= 6; dz++) {
                if (Math.abs(dx + 1) + Math.abs(dz + 1) > 12) {
                    continue;
                }
                boolean isRim = (dx == -8 || dx == 6 || dz == -8 || dz == 6)
                        || (Math.abs(dx + 1) + Math.abs(dz + 1) == 12);
                BlockState deckBlk;
                if (isRim) {
                    deckBlk = sinter;
                } else if (dx == -1 || dz == 1) {
                    deckBlk = spPlanks;
                } else {
                    deckBlk = amberPlanks;
                }
                setRel(level, chunkBox, dx, 1, dz, deckBlk);
                setRel(level, chunkBox, dx, 2, dz, air);
            }
        }

        // South Entrance Steps (dx = -2..0, dz = 7)
        for (int sx : new int[]{-2, -1, 0}) {
            setRel(level, chunkBox, sx, 0, 7, sinter);
            setRel(level, chunkBox, sx, 1, 7, amberStairsNorth);
        }

        // 2. Twin Turquoise Mineral Soaking Pools + Submerged Steam Vents & Vapor Condensers
        int[][] pools = {
                // px0, px1, pz0, pz1, ventX, ventZ, condX, condY, condZ
                {-6, -3, -3, 0, -5, -2, -5, 2, -4},
                { 1,  4, -3, 0,  2, -2,  3, 2, -4}
        };
        for (int[] p : pools) {
            int px0 = p[0], px1 = p[1], pz0 = p[2], pz1 = p[3];
            int vx = p[4], vz = p[5];
            int cxC = p[6], cyC = p[7], czC = p[8];

            for (int dx = px0 - 1; dx <= px1 + 1; dx++) {
                for (int dz = pz0 - 1; dz <= pz1 + 1; dz++) {
                    if (dx >= px0 && dx <= px1 && dz >= pz0 && dz <= pz1) {
                        setRel(level, chunkBox, dx, 0, dz, (dx == vx && dz == vz) ? steamVent : springStone);
                        setRel(level, chunkBox, dx, 1, dz, water);
                    } else {
                        // Continuous Geyser Sinter collar conducts steam from pool vents to Vapor Condensers!
                        setRel(level, chunkBox, dx, 0, dz, sinter);
                        setRel(level, chunkBox, dx, 1, dz, sinter);
                    }
                }
            }
            setRel(level, chunkBox, cxC, cyC - 1, czC, sinter);
            setRel(level, chunkBox, cxC, cyC, czC, condenser);
            setRelNoShapeUpdate(level, chunkBox, cxC, cyC + 1, czC, lichenDown);
        }

        // 3. Central Courtyard Geyser Spout (-1, 2, 2) + 3x Vapor Lift Mats Elevator
        for (int dx = -2; dx <= 0; dx++) {
            for (int dz = 1; dz <= 3; dz++) {
                setRel(level, chunkBox, dx, 1, dz, sinter);
            }
        }
        setRel(level, chunkBox, -1, 1, 2, steamVent);
        placeGeyserSpout(level, chunkBox, random, -1, 2, 2, geyserSpout);
        setRel(level, chunkBox, -2, 2, 2, liftMat);
        setRel(level, chunkBox,  0, 2, 2, liftMat);
        setRel(level, chunkBox, -1, 2, 3, liftMat);

        // 4. Bathhouse Herbalist Alcove Furnishings: Loot Chest #1 (-6, 2, 2) & Amber Barrel (-6, 2, 3)
        placeLootChest(level, chunkBox, random, -6, 2, 2, Direction.EAST);
        setRel(level, chunkBox, -6, 2, 3, amberBarrelUp);
    }

    private void buildTimberColonnadeSkylightsAndMistLoft(
            WorldGenLevel level,
            BoundingBox chunkBox,
            RandomSource random
    ) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState sinter = Biome22FeatureHelper.geyserSinter();
        BlockState spLogY = Biome22FeatureHelper.silverPineLog(Direction.Axis.Y);
        BlockState spBeamX = Biome22FeatureHelper.strippedSilverPineLog(Direction.Axis.X);
        BlockState spBeamZ = Biome22FeatureHelper.strippedSilverPineLog(Direction.Axis.Z);
        BlockState spPlanks = Biome22FeatureHelper.silverPinePlanks();
        BlockState spFence = Biome22FeatureHelper.silverPineFence();
        BlockState spBarrelUp = Biome22FeatureHelper.silverPineBarrel(Direction.UP);
        BlockState amberLogY = Biome22FeatureHelper.amberLog(Direction.Axis.Y);
        BlockState amberBeamX = Biome22FeatureHelper.strippedAmberLog(Direction.Axis.X);
        BlockState amberBeamZ = Biome22FeatureHelper.strippedAmberLog(Direction.Axis.Z);
        BlockState amberPlanks = Biome22FeatureHelper.amberPlanks();
        BlockState amberSlabBottom = Biome22FeatureHelper.amberSlab(SlabType.BOTTOM);
        BlockState vaporGlass = Biome22FeatureHelper.vaporGlass();
        BlockState auraGlass = Biome22FeatureHelper.auraGlass();
        BlockState peachGlass = Biome22FeatureHelper.peachGlass();
        BlockState rope = Biome22FeatureHelper.toughFiberRope();
        BlockState hangingLantern = Biome22FeatureHelper.alpineVaporLantern(true);
        BlockState mistBell = Biome22FeatureHelper.alpineMistBell();

        // 1. Open-Air Silver Pine & Amber-Wood Timber Columns (dy = 2..6)
        int[][] pillars = {
                {-7, -6}, {-3, -7}, {1, -7}, {5, -6},
                {-7, -1}, {5, -1},
                {-7,  3}, {5,  3},
                {-3,  6}, {1,  6}
        };
        for (int[] p : pillars) {
            for (int py = 2; py <= 6; py++) {
                setRel(level, chunkBox, p[0], py, p[1], (py == 4) ? amberLogY : spLogY);
            }
        }

        // Airy Timber Eave Ring Beam at dy = 6
        for (int dx = -7; dx <= 5; dx++) {
            for (int dz : new int[]{-7, 6}) {
                if (Math.abs(dx + 1) + Math.abs(dz + 1) <= 12) {
                    setRel(level, chunkBox, dx, 6, dz, amberBeamX);
                }
            }
        }
        for (int dz = -6; dz <= 5; dz++) {
            for (int dx : new int[]{-7, 5}) {
                if (Math.abs(dx + 1) + Math.abs(dz + 1) <= 12) {
                    setRel(level, chunkBox, dx, 6, dz, amberBeamZ);
                }
            }
        }

        // Back North Lattice Screens (dz = -7)
        for (int dx : new int[]{-5, -4, -2, 0, 2, 3}) {
            setRel(level, chunkBox, dx, 2, -7, sinter);
            setRel(level, chunkBox, dx, 3, -7, (dx == -4 || dx == 2) ? vaporGlass : spFence);
            setRel(level, chunkBox, dx, 4, -7, (dx == -4 || dx == 2) ? peachGlass : spFence);
            setRel(level, chunkBox, dx, 5, -7, spBeamX);
        }

        // West Lattice Screens (dx = -7)
        for (int dz : new int[]{-4, -3, -2, 0, 1, 2}) {
            setRel(level, chunkBox, -7, 2, dz, sinter);
            setRel(level, chunkBox, -7, 3, dz, spFence);
            setRel(level, chunkBox, -7, 4, dz, (dz == -3 || dz == 1) ? auraGlass : spFence);
            setRel(level, chunkBox, -7, 5, dz, spBeamZ);
        }

        // Bathhouse Interior & Portal Alpine Vapor Lanterns (#2, #3, #4)
        setRel(level, chunkBox, -6, 6, -1, spFence);
        placeLantern(level, chunkBox, -6, 5, -1, hangingLantern); // Lantern #2 (West Soaking Pool Eave)

        setRel(level, chunkBox, 2, 6, -7, amberBeamX);
        setRel(level, chunkBox, 2, 6, -6, spFence);
        placeLantern(level, chunkBox, 2, 5, -6, hangingLantern);  // Lantern #3 (East Soaking Pool North Sconce)

        placeLantern(level, chunkBox, -1, 5, 6, hangingLantern);  // Lantern #4 (South Bathhouse Portal Arch)

        // 2. Sweeping Bathhouse Roof Deck & Vapor/Aura/Peach Glass Skylights (dy = 7)
        //    Leaves (-2..0, -1..3) open overhead so the central Geyser Spout erupts cleanly into the sky/loft!
        for (int dx = -8; dx <= 6; dx++) {
            for (int dz = -8; dz <= 6; dz++) {
                if (Math.abs(dx + 1) + Math.abs(dz + 1) > 13) {
                    continue;
                }
                if (dx >= -2 && dx <= 0 && dz >= -1 && dz <= 3) {
                    setRel(level, chunkBox, dx, 7, dz, air);
                    continue;
                }
                boolean isOuter = (dx == -8 || dx == 6 || dz == -8 || dz == 6)
                        || (Math.abs(dx + 1) + Math.abs(dz + 1) >= 12);
                BlockState roofBlk;
                if (isOuter) {
                    roofBlk = amberSlabBottom;
                } else if (dx >= -6 && dx <= -4 && dz >= -2 && dz <= -1) {
                    roofBlk = (dz == -2) ? vaporGlass : peachGlass;
                } else if (dx >= 2 && dx <= 4 && dz >= -2 && dz <= -1) {
                    roofBlk = (dz == -2) ? vaporGlass : auraGlass;
                } else if (dx == -3 || dx == 1 || dz == 1) {
                    roofBlk = amberPlanks;
                } else {
                    roofBlk = spPlanks;
                }
                setRel(level, chunkBox, dx, 7, dz, roofBlk);
            }
        }

        // 3. High Mist-Lookout Loft Floor (dx = -4..+2, dz = -6..0, dy = 7), keeping (-1, 7, -1) open for Rope!
        for (int dx = -4; dx <= 2; dx++) {
            for (int dz = -6; dz <= 0; dz++) {
                if (dx == -1 && dz == -1) {
                    setRel(level, chunkBox, dx, 7, dz, air);
                    continue;
                }
                boolean isLoftRim = (dx == -4 || dx == 2 || dz == -6 || dz == 0);
                setRel(level, chunkBox, dx, 7, dz, isLoftRim ? amberPlanks : spPlanks);
            }
        }

        // Loft Corner Posts (dy = 8..12)
        int[][] loftCorners = {{-4, -6}, {2, -6}, {-4, 0}, {2, 0}};
        for (int[] lc : loftCorners) {
            for (int ly = 8; ly <= 12; ly++) {
                setRel(level, chunkBox, lc[0], ly, lc[1], (ly == 10) ? amberLogY : spLogY);
            }
        }

        // Wrap-around Mist-Lookout Balustrade (dy = 8) & Clerestory Ring Beam / Glass Transoms (dy = 11..12)
        for (int dx = -4; dx <= 2; dx++) {
            for (int dz = -6; dz <= 0; dz++) {
                boolean isCorner = (dx == -4 || dx == 2) && (dz == -6 || dz == 0);
                boolean isEdge = (dx == -4 || dx == 2 || dz == -6 || dz == 0);
                if (!isEdge) {
                    continue;
                }
                if (!isCorner) {
                    setRel(level, chunkBox, dx, 8, dz, spFence);
                }
                setRel(level, chunkBox, dx, 12, dz, (dz == -6 || dz == 0) ? amberBeamX : amberBeamZ);
                if (!isCorner && (((dx == -4 || dx == 2) && (dz == -4 || dz == -3))
                        || ((dz == -6 || dz == 0) && (dx == -2 || dx == 0)))) {
                    setRel(level, chunkBox, dx, 11, dz, (dx <= -1) ? vaporGlass : auraGlass);
                }
            }
        }

        // 4. Crown Gable Roof & Sinter-Vapor Finial (dy = 13..15 -> exact 19-block vertical span -3..+15!)
        for (int dx = -4; dx <= 2; dx++) {
            for (int dz = -6; dz <= 0; dz++) {
                boolean isEdge = (dx == -4 || dx == 2 || dz == -6 || dz == 0);
                setRel(level, chunkBox, dx, 13, dz, isEdge ? amberSlabBottom : spPlanks);
            }
        }
        for (int dx = -3; dx <= 1; dx++) {
            for (int dz = -5; dz <= -1; dz++) {
                if (Math.abs(dx + 1) + Math.abs(dz + 3) <= 2) {
                    boolean isRidge = (dx == -1 && (dz == -3 || dz == -2));
                    setRel(level, chunkBox, dx, 14, dz, isRidge ? sinter : amberPlanks);
                }
            }
        }
        setRel(level, chunkBox, -1, 15, -2, vaporGlass); // Peak Finial at dy = +15!
        setRelNoShapeUpdate(level, chunkBox, -1, 15, -3, mistBell);

        // 5. Top-Supported Continuous Climbable Tough Fiber Rope from dy = 12 down to dy = 2 beneath (-1, 13, -1)!
        for (int ry = 12; ry >= 2; ry--) {
            setRelNoShapeUpdate(level, chunkBox, -1, ry, -1, rope);
        }

        // 6. Loft Furnishings: Mountaineer Loot Chest #2 (1, 8, -4), Silver Pine Barrel (0, 8, -5) & Lantern #5 (-3, 11, -3)
        placeLootChest(level, chunkBox, random, 1, 8, -4, Direction.WEST);
        setRel(level, chunkBox, 0, 8, -5, spBarrelUp);
        setRel(level, chunkBox, -3, 12, -3, spFence);
        placeLantern(level, chunkBox, -3, 11, -3, hangingLantern); // Lantern #5 (High Mist-Lookout Loft Beacon)
    }

    private void placeGeyserSpout(
            WorldGenLevel level,
            BoundingBox chunkBox,
            RandomSource random,
            int dx,
            int dy,
            int dz,
            BlockState spoutState
    ) {
        BlockPos pos = toWorld(dx, dy, dz);
        if (!chunkBox.isInside(pos)) {
            return;
        }
        level.setBlock(pos, spoutState, Block.UPDATE_CLIENTS);
        level.scheduleTick(pos, spoutState.getBlock(), 20 + random.nextInt(60));
    }

    private void placeLantern(
            WorldGenLevel level,
            BoundingBox chunkBox,
            int dx,
            int dy,
            int dz,
            BlockState lanternState
    ) {
        BlockPos pos = toWorld(dx, dy, dz);
        if (!chunkBox.isInside(pos)) {
            return;
        }
        level.setBlock(pos, lanternState, Block.UPDATE_CLIENTS);
        level.scheduleTick(pos, lanternState.getBlock(), 20);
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
                level, random, pos, ModStructures.VAPOR_VEIL_PAVILION_CACHE_CHEST_LOOT);
    }

    private void spawnResidentCourtyardWolf(WorldGenLevel level, BoundingBox chunkBox) {
        if (this.spawnedCourtyardWolf) {
            return;
        }
        Optional<EntityType<?>> wolfOpt = BuiltInRegistries.ENTITY_TYPE.getOptional(VAPOR_MIST_WOLF_ID);
        if (wolfOpt.isEmpty()) {
            return;
        }
        BlockPos courtyardPos = toWorld(3, 2, 3);
        if (!chunkBox.isInside(courtyardPos)) {
            return;
        }
        this.spawnedCourtyardWolf = true;
        if (level.getLevel() == null) {
            return;
        }
        Entity entity = wolfOpt.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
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
            BlockState basalt
    ) {
        int wx = this.originX + dx;
        int wz = this.originZ + dz;
        if (wx < chunkBox.minX() || wx > chunkBox.maxX() || wz < chunkBox.minZ() || wz > chunkBox.maxZ()) {
            return;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int minFillY = Math.max(level.getMinY() + 2, this.baseY - 22);
        for (int wy = this.baseY + startDy; wy >= minFillY; wy--) {
            cursor.set(wx, wy, wz);
            BlockState existing = level.getBlockState(cursor);
            if (Biome22FeatureHelper.isSolidAlpineGround(existing) || existing.is(Blocks.BEDROCK)) {
                break;
            }
            double band = Math.sin(dx * 0.55D + wy * 0.35D) + Math.cos(dz * 0.55D - wy * 0.25D);
            level.setBlock(cursor, (band >= 0.0D) ? tuff : basalt,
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
