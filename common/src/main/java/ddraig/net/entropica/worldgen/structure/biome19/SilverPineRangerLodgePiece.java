package ddraig.net.entropica.worldgen.structure.biome19;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import ddraig.net.entropica.worldgen.feature.biome19.Biome19FeatureHelper;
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
 * Programmatic 3D generator for Biome #19's 100% Core-Free &amp; Anchor-Free boreal landmark:
 * {@code Silver-Pine Ranger Lodge} ({@code 20 x 20 x 18},
 * {@code dx = -10..+9, dy = -3..+14, dz = -10..+9}).
 *
 * <ul>
 *   <li><b>Strictly ZERO Core blocks and ZERO Anchor blocks</b> (purely architectural, utility,
 *       lantern, and chest blocks).</li>
 *   <li><b>1. Grounded Boreal Terrace &amp; Courtyard Unfrozen {@code Silver Taiga Pool} ({@code dy = -3..0})</b>:
 *       {@code Mossy Cobblestone} &amp; {@code Tuff Bricks} plinth + downward terrain-skirt pilings,
 *       paired with an east courtyard spring pool lined with reused {@code entropica:vitae_spring_stone},
 *       {@code Silver Pine Slab} footbridge, and two framing persistent-leaf {@code Silver Pines}.</li>
 *   <li><b>2. Nordic A-Frame Timber Hall, Covered Porch &amp; Stone Hearth Chimney ({@code dy = 1..14})</b>:
 *       {@code Silver Pine Log} corner columns, horizontal {@code Stripped Silver Pine} beams,
 *       {@code Silver Pine Planks} walls/floors, {@code Taiga Glass} &amp; {@code Overgrowth Glass}
 *       gables, {@code Tuff Bricks} chimney with lit {@code Campfire} hearth, and snow-crested roof.</li>
 *   <li><b>3. Mezzanine Timber Loft &amp; Top-Supported {@code Tough Fiber Rope} ({@code dy = 2..10})</b>:
 *       {@code dy = 6} lookout loft with central {@code 2}-block headroom opening and an {@code 8}-block
 *       climbable {@code tough_fiber_rope} column ({@code (-2, 2..9, -1)}) suspended directly beneath
 *       sturdy {@code Silver Pine Planks} ({@code (-2, 10, -1)}).</li>
 *   <li><b>4. 5 {@code entropica:silver_pine_lantern}s &amp; 2 Clean Forester Chests</b>:
 *       Ground-floor Quartermaster Chest ({@code (-4, 2, -5)}) and Mezzanine Loft Expedition Chest
 *       ({@code (-4, 7, -4)}) stocked from {@link ModStructures#SILVER_PINE_RANGER_LODGE_CHEST_LOOT}.</li>
 * </ul>
 */
public class SilverPineRangerLodgePiece extends StructurePiece {

    private static final ResourceLocation ARCTIC_LYNX_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "arctic_lynx");

    private final int originX;
    private final int baseY;
    private final int originZ;
    private boolean spawnedCourtyardLynx;

    public SilverPineRangerLodgePiece(int originX, int baseY, int originZ) {
        // Exact 20 (X: -10..+9) x 18 (Y: -3..+14) x 20 (Z: -10..+9) bounding box
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 10,
                baseY - 3,
                originZ - 10,
                originX + 9,
                baseY + 14,
                originZ + 9
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
        this.spawnedCourtyardLynx = false;
    }

    public SilverPineRangerLodgePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 10);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 3);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 10);
        this.spawnedCourtyardLynx = tag.getBooleanOr("SpawnedCourtyardLynx", false);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.SILVER_PINE_RANGER_LODGE_PIECE.isPresent()) {
            return ModStructures.SILVER_PINE_RANGER_LODGE_PIECE.get();
        }
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                Entropica.MODID, "silver_pine_ranger_lodge_piece");
        return BuiltInRegistries.STRUCTURE_PIECE.getOptional(id).orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putBoolean("SpawnedCourtyardLynx", this.spawnedCourtyardLynx);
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
        return toWorld(-4, 2, -5);
    }

    public BlockPos getLoftExpeditionChestPos() {
        return toWorld(-4, 7, -4);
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
        buildTerraceCourtyardPoolAndFramingPines(level, chunkBox);
        buildLodgeHallRoofChimneyAndPorch(level, chunkBox);
        buildLoftRopeLanternsAndChests(level, chunkBox, random);
        spawnResidentArcticLynx(level, chunkBox);
    }

    private void clearInteriorAndCourtyardAir(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int dx = -9; dx <= 8; dx++) {
            for (int dz = -9; dz <= 8; dz++) {
                if (Math.hypot(dx + 0.5D, dz + 0.5D) <= 9.6D) {
                    for (int dy = 1; dy <= 14; dy++) {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    }
                }
            }
        }
    }

    private void buildTerraceCourtyardPoolAndFramingPines(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState blueMoss = Biome19FeatureHelper.blueFrozenMoss();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState tuffBricks = Blocks.TUFF_BRICKS.defaultBlockState();
        BlockState springStone = Biome19FeatureHelper.vitaeSpringStone();
        BlockState coarseGravel = Biome19FeatureHelper.coarseGravel();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState slabBot = Biome19FeatureHelper.silverPineSlab(SlabType.BOTTOM);
        BlockState fence = Biome19FeatureHelper.silverPineFence();
        BlockState standingLantern = Biome19FeatureHelper.silverPineLantern(false);
        BlockState snow = Biome19FeatureHelper.snowLayers(1);

        // 1. Grounded clearing terrace + downward slope skirt pilings
        for (int dx = -10; dx <= 9; dx++) {
            for (int dz = -10; dz <= 9; dz++) {
                double r = Math.hypot(dx + 0.5D, dz + 0.5D);
                if (r > 10.2D) {
                    continue;
                }
                fillSupportDown(level, chunkBox, dx, -4, dz, tuff, mossyCobble);
                setRel(level, chunkBox, dx, -3, dz, tuff);
                setRel(level, chunkBox, dx, -2, dz, ((dx + dz) & 1) == 0 ? tuff : coarseDirt);
                setRel(level, chunkBox, dx, -1, dz, coarseDirt);

                int hMod = Math.floorMod(dx * 3 + dz * 5, 6);
                BlockState surf = (hMod <= 1) ? moss : (hMod == 2 ? podzol : (hMod == 3 ? coarseDirt : blueMoss));
                setRel(level, chunkBox, dx, 0, dz, surf);
                if (r > 8.0D && ((dx + dz) % 3 == 0)) {
                    setRel(level, chunkBox, dx, 1, dz, snow);
                }
            }
        }

        // 2. East Courtyard Unfrozen Silver Taiga Pool (dx = 3..8, dz = -3..5) lined with Vitae Spring-Stone
        for (int dx = 3; dx <= 8; dx++) {
            for (int dz = -3; dz <= 5; dz++) {
                double pr = Math.hypot((dx - 5.8D) / 2.6D, (dz - 1.5D) / 3.8D);
                if (pr <= 1.0D) {
                    setRel(level, chunkBox, dx, -2, dz, tuff);
                    setRel(level, chunkBox, dx, -1, dz, ((dx + dz) % 3 != 0) ? springStone : coarseGravel);
                    setRel(level, chunkBox, dx, 0, dz, water);
                    setRel(level, chunkBox, dx, 1, dz, Blocks.AIR.defaultBlockState());
                } else if (pr <= 1.32D) {
                    setRel(level, chunkBox, dx, -1, dz, springStone);
                    setRel(level, chunkBox, dx, 0, dz, ((dx + dz) & 1) == 0 ? springStone : blueMoss);
                    setRel(level, chunkBox, dx, 1, dz, Blocks.AIR.defaultBlockState());
                }
            }
        }
        // Stepping footbridge across courtyard spring at dz = 1
        for (int bx = 3; bx <= 7; bx++) {
            setRel(level, chunkBox, bx, 1, 1, slabBot);
        }
        // Lantern #1: Courtyard Silver Taiga Pool post at (8, 4, -2)
        setRel(level, chunkBox, 8, 1, -2, mossyCobble);
        setRel(level, chunkBox, 8, 2, -2, fence);
        setRel(level, chunkBox, 8, 3, -2, fence);
        setRel(level, chunkBox, 8, 4, -2, standingLantern);

        // 3. Two framing persistent-leaf Silver Pines on NW & NE shoulders
        placeFramingPine(level, chunkBox, -9, 5, 10);
        placeFramingPine(level, chunkBox, 5, -8, 9);
    }

    private void placeFramingPine(WorldGenLevel level, BoundingBox chunkBox, int tx, int tz, int height) {
        BlockState logY = Biome19FeatureHelper.silverPineLog(Direction.Axis.Y);
        BlockState leaves = Biome19FeatureHelper.persistentSilverPineLeaves();
        setRel(level, chunkBox, tx, 0, tz, Blocks.MOSS_BLOCK.defaultBlockState());
        for (int dy = 1; dy <= height - 1; dy++) {
            setRel(level, chunkBox, tx, dy, tz, logY);
        }
        for (int dy = 3; dy <= height; dy++) {
            double rad = Math.max(0.6D, 2.2D * (1.0D - (dy - 3) / (double) Math.max(1, height - 2)));
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (dx == 0 && dz == 0 && dy < height - 1) {
                        continue;
                    }
                    if (Math.hypot(dx, dz) <= rad) {
                        setRelIfAir(level, chunkBox, tx + dx, dy, tz + dz, leaves);
                    }
                }
            }
        }
        setRel(level, chunkBox, tx, height, tz, leaves);
        setRel(level, chunkBox, tx, height + 1, tz, leaves);
    }

    private void buildLodgeHallRoofChimneyAndPorch(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState tuffBricks = Blocks.TUFF_BRICKS.defaultBlockState();
        BlockState planks = Biome19FeatureHelper.silverPinePlanks();
        BlockState logY = Biome19FeatureHelper.silverPineLog(Direction.Axis.Y);
        BlockState woodZ = Biome19FeatureHelper.silverPineWood(Direction.Axis.Z);
        BlockState beamX = Biome19FeatureHelper.strippedSilverPineWood(Direction.Axis.X);
        BlockState beamZ = Biome19FeatureHelper.strippedSilverPineWood(Direction.Axis.Z);
        BlockState fence = Biome19FeatureHelper.silverPineFence();
        BlockState slabBot = Biome19FeatureHelper.silverPineSlab(SlabType.BOTTOM);
        BlockState taigaGlass = Biome19FeatureHelper.taigaGlass();
        BlockState overgrowthGlass = Biome19FeatureHelper.overgrowthGlass();
        BlockState stairNorth = Biome19FeatureHelper.silverPineStairs(Direction.NORTH, Half.BOTTOM);
        BlockState stairEast = Biome19FeatureHelper.silverPineStairs(Direction.EAST, Half.BOTTOM);
        BlockState stairWest = Biome19FeatureHelper.silverPineStairs(Direction.WEST, Half.BOTTOM);
        BlockState snow = Biome19FeatureHelper.snowLayers(1);

        // 1. Raised Masonry Lodge Plinth & Main Timber Hall Floor (dx = -8..2, dz = -7..3, dy = 0..1)
        for (int dx = -8; dx <= 2; dx++) {
            for (int dz = -7; dz <= 3; dz++) {
                boolean isRim = (dx == -8 || dx == 2 || dz == -7 || dz == 3);
                setRel(level, chunkBox, dx, 0, dz, ((dx + dz) & 1) == 0 ? mossyCobble : tuffBricks);
                setRel(level, chunkBox, dx, 1, dz, isRim ? tuffBricks : planks);
            }
        }
        // Keep interior floor inside walls as warm Silver Pine Planks
        for (int dx = -6; dx <= 1; dx++) {
            for (int dz = -5; dz <= 2; dz++) {
                setRel(level, chunkBox, dx, 1, dz, planks);
            }
        }
        // Doorway thresholds
        setRel(level, chunkBox, -3, 1, 3, planks);
        setRel(level, chunkBox, -2, 1, 3, planks);
        setRel(level, chunkBox, 2, 1, 1, planks);

        // 2. Covered South Ranger Porch (dx = -6..1, dz = 4..6, dy = 1) + Steps (dz = 7)
        for (int dx = -6; dx <= 1; dx++) {
            for (int dz = 4; dz <= 6; dz++) {
                setRel(level, chunkBox, dx, 0, dz, mossyCobble);
                setRel(level, chunkBox, dx, 1, dz, planks);
            }
        }
        for (int sx : new int[]{-3, -2, -1}) {
            setRel(level, chunkBox, sx, 1, 7, stairNorth);
        }
        for (int rx : new int[]{-6, -5, -4, 0, 1}) {
            setRel(level, chunkBox, rx, 2, 6, fence);
        }
        for (int pz : new int[]{4, 5}) {
            setRel(level, chunkBox, -6, 2, pz, fence);
            setRel(level, chunkBox, 1, 2, pz, fence);
        }
        for (int px : new int[]{-6, 1}) {
            for (int py = 2; py <= 5; py++) {
                setRel(level, chunkBox, px, py, 6, logY);
            }
        }
        for (int bx = -6; bx <= 1; bx++) {
            setRel(level, chunkBox, bx, 5, 6, beamX);
        }

        // 3. Main Hall Timber Walls, Corner Log Pillars & Taiga/Overgrowth Glass Windows (dy = 2..5)
        for (int dx = -7; dx <= 2; dx++) {
            for (int dz = -6; dz <= 3; dz++) {
                boolean isX = (dx == -7 || dx == 2);
                boolean isZ = (dz == -6 || dz == 3);
                if (!isX && !isZ) {
                    continue;
                }
                boolean isCorner = isX && isZ;
                for (int dy = 2; dy <= 5; dy++) {
                    if (isCorner) {
                        setRel(level, chunkBox, dx, dy, dz, logY);
                    } else if (dz == 3 && (dx == -3 || dx == -2) && dy <= 4) {
                        // Open front doorway onto covered ranger porch
                        setRel(level, chunkBox, dx, dy, dz, Blocks.AIR.defaultBlockState());
                    } else if (dx == 2 && dz == 1 && dy <= 3) {
                        // Side doorway out onto Courtyard Silver Taiga Pool bridge
                        setRel(level, chunkBox, dx, dy, dz, Blocks.AIR.defaultBlockState());
                    } else if ((dy == 3 || dy == 4)
                            && ((isX && (dz == -4 || dz == -3 || dz == 0))
                                || (dz == -6 && dx >= -4 && dx <= -1))) {
                        setRel(level, chunkBox, dx, dy, dz, ((dx + dz) & 1) == 0 ? taigaGlass : overgrowthGlass);
                    } else {
                        BlockState beam = isX ? beamZ : beamX;
                        setRel(level, chunkBox, dx, dy, dz, (dy == 2 || dy == 4) ? planks : beam);
                    }
                }
            }
        }

        // Gable end triangles on North (dz = -6) & South (dz = 3) walls (dy = 6..10)
        for (int step = 1; step <= 5; step++) {
            int gy = 5 + step;
            int xMin = -7 + step;
            int xMax = 2 - step;
            for (int gz : new int[]{-6, 3}) {
                for (int gx = xMin; gx <= xMax; gx++) {
                    if ((step == 2 || step == 3) && (gx == -3 || gx == -2)) {
                        setRel(level, chunkBox, gx, gy, gz, taigaGlass);
                    } else {
                        setRel(level, chunkBox, gx, gy, gz, planks);
                    }
                }
            }
        }

        // 4. Steep Nordic A-Frame Silver Pine Roof + Snow Crest (dy = 5..12, dz = -8..6)
        for (int step = 0; step <= 6; step++) {
            int ry = 5 + step;
            int lxRoof = -8 + step;
            int rxRoof = 3 - step;
            for (int rz = -8; rz <= 6; rz++) {
                if (rz > 4 && step > 2) {
                    continue;
                }
                if (lxRoof <= rxRoof) {
                    setRel(level, chunkBox, lxRoof, ry, rz, step < 6 ? stairEast : planks);
                    setRel(level, chunkBox, rxRoof, ry, rz, step < 6 ? stairWest : planks);
                    if (lxRoof + 1 <= rxRoof - 1 && step >= 1) {
                        if (step == 5) {
                            for (int mx = lxRoof + 1; mx < rxRoof; mx++) {
                                setRel(level, chunkBox, mx, ry, rz, planks);
                            }
                        } else {
                            setRel(level, chunkBox, lxRoof + 1, ry, rz, planks);
                            setRel(level, chunkBox, rxRoof - 1, ry, rz, planks);
                        }
                    }
                    if ((step == 0 || step == 6) && (rz & 1) == 0) {
                        setRel(level, chunkBox, lxRoof, ry + 1, rz, snow);
                        setRel(level, chunkBox, rxRoof, ry + 1, rz, snow);
                    }
                }
            }
        }
        // Solid ridgepole along dx = -3..-2 at dy = 11..12
        for (int rz = -8; rz <= 4; rz++) {
            setRel(level, chunkBox, -3, 11, rz, woodZ);
            setRel(level, chunkBox, -2, 11, rz, woodZ);
            setRel(level, chunkBox, -3, 12, rz, slabBot);
            setRel(level, chunkBox, -2, 12, rz, slabBot);
        }

        // 5. Tuff-Brick & Mossy Cobblestone Hearth Chimney on West Wall (dx = -8..-7, dz = -2..0, dy = 1..14)
        for (int cy = 1; cy <= 13; cy++) {
            for (int cz = -2; cz <= 0; cz++) {
                if (cy <= 7 || cz == -1) {
                    setRel(level, chunkBox, -8, cy, cz, ((cy + cz) & 1) == 0 ? tuffBricks : mossyCobble);
                    if (cy <= 5) {
                        setRel(level, chunkBox, -7, cy, cz, tuffBricks);
                    }
                }
            }
        }
        setRel(level, chunkBox, -8, 14, -1, mossyCobble);
        // Interior glowing ranger hearth at (-6, 2, -1)
        setRel(level, chunkBox, -6, 2, -1, Biome19FeatureHelper.litCampfire());
        setRel(level, chunkBox, -6, 2, -2, tuffBricks);
        setRel(level, chunkBox, -6, 2, 0, tuffBricks);
        setRel(level, chunkBox, -6, 3, -1, tuffBricks);
    }

    private void buildLoftRopeLanternsAndChests(
            WorldGenLevel level,
            BoundingBox chunkBox,
            RandomSource random
    ) {
        BlockState planks = Biome19FeatureHelper.silverPinePlanks();
        BlockState fence = Biome19FeatureHelper.silverPineFence();
        BlockState needleCarpet = Biome19FeatureHelper.silverNeedleCarpet();
        BlockState barrelUp = Biome19FeatureHelper.silverPineBarrel(Direction.UP);
        BlockState barrelSouth = Biome19FeatureHelper.silverPineBarrel(Direction.SOUTH);
        BlockState rope = Biome19FeatureHelper.toughFiberRope();
        BlockState hangingLantern = Biome19FeatureHelper.silverPineLantern(true);
        BlockState standingLantern = Biome19FeatureHelper.silverPineLantern(false);

        // 1. Silver Needle Carpet runner across ground-floor hall
        for (int rx = -4; rx <= -1; rx++) {
            for (int rz = -2; rz <= 1; rz++) {
                setRel(level, chunkBox, rx, 2, rz, needleCarpet);
            }
        }

        // 2. Ground-Floor Furnishings & Quartermaster Supply Chest #1 (-4, 2, -5)
        setRel(level, chunkBox, -5, 2, -5, barrelSouth);
        setRel(level, chunkBox, -6, 2, -5, barrelUp);
        setRel(level, chunkBox, -6, 3, -5, barrelSouth);
        placeLootChest(level, chunkBox, random, -4, 2, -5, Direction.SOUTH);
        setRel(level, chunkBox, 0, 2, -5, Blocks.CRAFTING_TABLE.defaultBlockState());
        setRel(level, chunkBox, 1, 2, -5, barrelUp);

        // 3. Upper Mezzanine Timber Loft (dy = 6, dx = -6..1, dz = -5..-2) + Fence Balustrade
        for (int lx = -6; lx <= 1; lx++) {
            for (int lz = -5; lz <= -2; lz++) {
                setRel(level, chunkBox, lx, 6, lz, planks);
            }
        }
        // Leave central 2-block headroom opening at dx = -3..-2, dz = -2 (3+ blocks of vertical clearance!)
        for (int lx : new int[]{-6, -5, -4, 0, 1}) {
            setRel(level, chunkBox, lx, 7, -2, fence);
        }

        // 4. Top-Supported Climbable Tough Fiber Rope Column at (-2, 2..9, -1)
        // Ensure sturdy full block directly overhead at (-2, 10, -1) BEFORE placing rope top-down!
        setRel(level, chunkBox, -2, 10, -1, planks);
        for (int ry = 9; ry >= 2; ry--) {
            setRelNoShapeUpdate(level, chunkBox, -2, ry, -1, rope);
        }

        // 5. Mezzanine Loft Warden's Expedition Chest #2 (-4, 7, -4) + Barrel
        placeLootChest(level, chunkBox, random, -4, 7, -4, Direction.SOUTH);
        setRel(level, chunkBox, -5, 7, -4, barrelSouth);

        // 6. Remaining 4 Silver-Pine Warden Lanterns (#1 already placed on Courtyard Pool post at (8, 4, -2))
        setRel(level, chunkBox, -2, 4, 6, hangingLantern);   // #2 Front porch gable lantern (under y=5 beam)
        setRel(level, chunkBox, -6, 4, 0, standingLantern);  // #3 Hearth chimney sconce lantern
        setRel(level, chunkBox, -5, 5, -3, hangingLantern);  // #4 Ground hall lantern (under y=6 loft planks)
        setRel(level, chunkBox, -3, 10, -3, hangingLantern); // #5 High ridgepole lantern (under y=11 ridgepole)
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
                level, random, pos, ModStructures.SILVER_PINE_RANGER_LODGE_CHEST_LOOT);
    }

    private void spawnResidentArcticLynx(WorldGenLevel level, BoundingBox chunkBox) {
        if (this.spawnedCourtyardLynx) {
            return;
        }
        Optional<EntityType<?>> lynxOpt = BuiltInRegistries.ENTITY_TYPE.getOptional(ARCTIC_LYNX_ID);
        if (lynxOpt.isEmpty()) {
            return;
        }
        BlockPos porchPos = toWorld(-2, 2, 5);
        if (!chunkBox.isInside(porchPos)) {
            return;
        }
        this.spawnedCourtyardLynx = true;
        Entity entity = lynxOpt.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
        if (entity == null) {
            return;
        }
        entity.setPos(porchPos.getX() + 0.5D, porchPos.getY(), porchPos.getZ() + 0.5D);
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
            BlockState mossyCobble
    ) {
        int wx = this.originX + dx;
        int wz = this.originZ + dz;
        if (wx < chunkBox.minX() || wx > chunkBox.maxX() || wz < chunkBox.minZ() || wz > chunkBox.maxZ()) {
            return;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int minFillY = Math.max(level.getMinY() + 2, this.baseY - 14);
        for (int wy = this.baseY + startDy; wy >= minFillY; wy--) {
            cursor.set(wx, wy, wz);
            BlockState existing = level.getBlockState(cursor);
            if (Biome19FeatureHelper.isSolidBorealGround(existing)
                    || existing.is(Blocks.BEDROCK)
                    || existing.is(Blocks.DEEPSLATE)) {
                break;
            }
            level.setBlock(cursor, (((dx + wy + dz) & 1) == 0) ? tuff : mossyCobble, Block.UPDATE_CLIENTS);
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

    private void setRelIfAir(WorldGenLevel level, BoundingBox chunkBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = toWorld(dx, dy, dz);
        if (chunkBox.isInside(pos) && level.getBlockState(pos).isAir()) {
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
