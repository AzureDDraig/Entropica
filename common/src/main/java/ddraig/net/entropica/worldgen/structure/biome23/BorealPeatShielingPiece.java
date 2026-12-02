package ddraig.net.entropica.worldgen.structure.biome23;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import ddraig.net.entropica.worldgen.feature.biome23.Biome23FeatureHelper;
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
import net.minecraft.world.level.block.CampfireBlock;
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
 * Programmatic 3D generator for Biome #23's 100% Core-Free &amp; Anchor-Free moorland landmark:
 * {@code Boreal Peat-Cutter's Shieling} ({@code 20 x 18 x 20},
 * {@code dx = -10..+9, dy = -2..+15, dz = -10..+9}).
 *
 * <ul>
 *   <li><b>Strictly ZERO Core blocks, ZERO Anchor blocks, and ZERO cut-masonry variants</b>:
 *       natural {@code Tuff}, {@code Cobblestone}, {@code Mossy Cobblestone}, &amp; {@code Rotten Peat}
 *       plinth paired with Overworld {@code Spruce} timber.</li>
 *   <li><b>1. Grounded 20x20 Moorland Plinth &amp; SE Murky Blight Pool ({@code dy = -2..0})</b>:
 *       {@code Grass Block} (withered tint), {@code Barrow Moss}, {@code Necrotic Soil}, &amp;
 *       {@code Rotten Peat} over natural downward {@code Tuff} &amp; {@code Rotten Peat} slope skirts,
 *       plus a contained SE {@code #3A4F37} blight pool rimmed in {@code Mud}, {@code Necrotic Slime Block},
 *       &amp; {@code Necrotic Slime Patch}.</li>
 *   <li><b>2. Raised Spruce Bog-Boardwalks &amp; Covered Peat-Drying Shed ({@code dy = 1..6})</b>:
 *       {@code Spruce} boardwalk bridge + pier over the blight pool,
 *       and a covered NE peat-drying shed housing curing {@code Rotten Peat} ricks &amp; barrels.</li>
 *   <li><b>3. Sod-Banked Timber Shieling Cabin, Stone Hearth Chimney &amp; Herbalist Loft ({@code dy = 1..15})</b>:
 *       Natural {@code Cobblestone}/{@code Mossy Cobblestone}/{@code Tuff} hearth &amp; chimney rising to
 *       {@code dy = +15}, Ground Larder Chest #1 ({@code (-5, 2, -2)}), Herbalist Loft Chest #2
 *       ({@code (-6, 7, -7)}), {@code 5} {@code entropica:peat_ward_lantern}s, and a resident
 *       {@code entropica:boreal_mire_badger}.</li>
 * </ul>
 */
public class BorealPeatShielingPiece extends StructurePiece {

    private static final ResourceLocation BOREAL_MIRE_BADGER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "boreal_mire_badger");

    private final int originX;
    private final int baseY;
    private final int originZ;
    private boolean spawnedResidentBadger;

    public BorealPeatShielingPiece(int originX, int baseY, int originZ) {
        // Exact 20 (X: -10..+9) x 18 (Y: -2..+15) x 20 (Z: -10..+9) bounding box
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 10,
                baseY - 2,
                originZ - 10,
                originX + 9,
                baseY + 15,
                originZ + 9
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
        this.spawnedResidentBadger = false;
    }

    public BorealPeatShielingPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 10);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 2);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 10);
        this.spawnedResidentBadger = tag.getBooleanOr("SpawnedResidentBadger", false);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.BOREAL_PEAT_SHIELING_PIECE.isPresent()) {
            return ModStructures.BOREAL_PEAT_SHIELING_PIECE.get();
        }
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                Entropica.MODID, "boreal_peat_shieling_piece");
        return BuiltInRegistries.STRUCTURE_PIECE.getOptional(id).orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putBoolean("SpawnedResidentBadger", this.spawnedResidentBadger);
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

    public BlockPos getLarderChestPos() {
        return toWorld(-5, 2, -2);
    }

    public BlockPos getHerbalistLoftChestPos() {
        return toWorld(-6, 7, -7);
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
        clearShielingAirEnvelope(level, chunkBox);
        buildNaturalMoorPlinthAndBlightPool(level, chunkBox);
        buildBogBoardwalksAndPeatDryingShed(level, chunkBox);
        buildShielingCabinHearthLoftAndRoof(level, chunkBox, random);
        placeAllFiveWardLanterns(level, chunkBox);
        spawnResidentMireBadger(level, chunkBox);
    }

    private void clearShielingAirEnvelope(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int dx = -10; dx <= 9; dx++) {
            for (int dz = -10; dz <= 9; dz++) {
                for (int dy = 1; dy <= 15; dy++) {
                    setRel(level, chunkBox, dx, dy, dz, air);
                }
            }
        }
    }

    private void buildNaturalMoorPlinthAndBlightPool(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState grassBlock = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState mud = Blocks.MUD.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState rottenPeat = Biome23FeatureHelper.rottenPeat();
        BlockState necroticSoil = Biome23FeatureHelper.necroticSoil();
        BlockState barrowMoss = Biome23FeatureHelper.barrowMoss();
        BlockState barrowCarpet = Biome23FeatureHelper.barrowMossCarpet();
        BlockState graveMoss = Biome23FeatureHelper.graveMoss();
        BlockState slimeBlock = Biome23FeatureHelper.necroticSlimeBlock();
        BlockState slimePatch = Biome23FeatureHelper.necroticSlimePatch();
        BlockState heather = Biome23FeatureHelper.borealHeather();
        BlockState sootCap = Biome23FeatureHelper.sootVeilBlightCap();
        BlockState shortGrass = Blocks.SHORT_GRASS.defaultBlockState();

        // 1. Natural 20x20 Moorland & Murky Blight-Pool Plinth (dx = -10..+9, dz = -10..+9, dy = -2..0)
        for (int dx = -10; dx <= 9; dx++) {
            for (int dz = -10; dz <= 9; dz++) {
                fillSupportDown(level, chunkBox, dx, -3, dz, tuff, rottenPeat);
                setRel(level, chunkBox, dx, -2, dz, (Math.floorMod(dx + dz, 3) == 0) ? tuff : rottenPeat);
                setRel(level, chunkBox, dx, -1, dz, rottenPeat);

                double poolDist = Math.pow((dx - 4.0D) / 3.8D, 2.0D) + Math.pow((dz - 4.5D) / 3.4D, 2.0D);
                if (poolDist <= 0.58D && dx >= 1 && dx <= 7 && dz >= 2 && dz <= 7) {
                    setRel(level, chunkBox, dx, -1, dz, ((dx + dz) % 2 == 0) ? mud : rottenPeat);
                    setRel(level, chunkBox, dx, 0, dz, water);
                } else if (poolDist <= 1.08D && dx >= 0 && dx <= 8 && dz >= 1 && dz <= 8) {
                    BlockState rim = (dx == 5 && dz == 2) || (dx == 2 && dz == 6) ? slimeBlock : mud;
                    setRel(level, chunkBox, dx, 0, dz, rim);
                    if (rim.is(Blocks.MUD) && Math.floorMod(dx * 3 + dz * 5, 3) == 0
                            && !(dx <= 3 && dz >= 1) && !(dz >= 3 && dz <= 4 && dx <= 8)) {
                        setRel(level, chunkBox, dx, 1, dz, slimePatch);
                    }
                } else if (dx >= -9 && dx <= 1 && dz >= -9 && dz <= 0) {
                    BlockState cabinFoot = (Math.floorMod(dx + dz, 2) == 0)
                            ? mossyCobble : (Math.floorMod(dx, 2) == 0 ? tuff : cobble);
                    setRel(level, chunkBox, dx, 0, dz, cabinFoot);
                } else if (dx >= 3 && dx <= 8 && dz >= -8 && dz <= -1) {
                    setRel(level, chunkBox, dx, 0, dz, (Math.floorMod(dx + dz, 2) == 0) ? coarseDirt : tuff);
                } else {
                    int m = Math.floorMod(dx * 5 + dz * 9, 6);
                    BlockState moorSurf;
                    if (m <= 2) {
                        moorSurf = grassBlock;
                    } else if (m == 3) {
                        moorSurf = barrowMoss;
                    } else if (m == 4) {
                        moorSurf = necroticSoil;
                    } else {
                        moorSurf = rottenPeat;
                    }
                    setRel(level, chunkBox, dx, 0, dz, moorSurf);
                }
            }
        }

        // Outer moorland botanical accents
        setRel(level, chunkBox, -9, 1, 5, heather);
        setRel(level, chunkBox, -8, 1, 7, sootCap);
        setRel(level, chunkBox, -6, 1, 8, heather);
        setRel(level, chunkBox, 8, 1, -6, heather);
        setRel(level, chunkBox, 7, 1, -9, barrowCarpet);
        setRel(level, chunkBox, 9, 1, 8, sootCap);
        setRel(level, chunkBox, -3, 1, 7, heather);
        setRel(level, chunkBox, -5, 1, 4, graveMoss);
        setRel(level, chunkBox, 0, 1, 8, shortGrass);
    }

    private void buildBogBoardwalksAndPeatDryingShed(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState spruceLogY = Biome23FeatureHelper.spruceLog(Direction.Axis.Y);
        BlockState spruceWoodY = Biome23FeatureHelper.spruceWood(Direction.Axis.Y);
        BlockState strippedSpruceX = Biome23FeatureHelper.strippedSpruceLog(Direction.Axis.X);
        BlockState sprucePlanks = Biome23FeatureHelper.sprucePlanks();
        BlockState spruceSlabBottom = Biome23FeatureHelper.spruceSlab(SlabType.BOTTOM);
        BlockState spruceSlabTop = Biome23FeatureHelper.spruceSlab(SlabType.TOP);
        BlockState spruceFence = Biome23FeatureHelper.spruceFence();
        BlockState slatCap = Biome23FeatureHelper.spruceTrapdoor(Direction.NORTH, Half.BOTTOM, false);
        BlockState barrel = Biome23FeatureHelper.barrel(Direction.UP);
        BlockState rottenPeat = Biome23FeatureHelper.rottenPeat();

        // 1. Raised Spruce Bog-Boardwalks over the SE Blight Pool
        int[][] pilings = {{1, 2}, {3, 2}, {1, 5}, {3, 5}, {1, 8}, {3, 8}, {6, 3}, {8, 3}, {8, 4}};
        for (int[] p : pilings) {
            setRel(level, chunkBox, p[0], 0, p[1], spruceLogY);
            setRel(level, chunkBox, p[0], 1, p[1], spruceLogY);
        }

        for (int dz = 1; dz <= 8; dz++) {
            for (int dx = 1; dx <= 3; dx++) {
                setRel(level, chunkBox, dx, 1, dz, (dz == 1 || dz == 5) ? strippedSpruceX : sprucePlanks);
            }
            if (dz == 2 || dz == 5 || dz == 8) {
                setRel(level, chunkBox, 0, 1, dz, spruceWoodY);
            }
        }
        // Approach step at South edge (dz = +9)
        for (int dx = 1; dx <= 3; dx++) {
            setRel(level, chunkBox, dx, 1, 9, spruceSlabBottom);
        }

        // East pier overlooking Blight Pool (dx = 4..8, dz = 3..4) + Lantern #1 support arm
        for (int dx = 4; dx <= 8; dx++) {
            for (int dz = 3; dz <= 4; dz++) {
                setRel(level, chunkBox, dx, 1, dz, sprucePlanks);
            }
        }
        for (int dy = 2; dy <= 4; dy++) {
            setRel(level, chunkBox, 8, dy, 3, spruceFence);
        }
        setRel(level, chunkBox, 7, 4, 3, spruceSlabTop);

        // Porch boardwalk connecting Cabin South doorway (dx = -2..0, dz = 1..2) to main bridge
        for (int dx = -2; dx <= 0; dx++) {
            for (int dz = 1; dz <= 2; dz++) {
                setRel(level, chunkBox, dx, 1, dz, sprucePlanks);
            }
        }

        // 2. Covered NE Peat-Drying Shed (dx = 3..8, dz = -8..-2)
        int[][] shedPosts = {{3, -8}, {8, -8}, {3, -2}, {8, -2}};
        for (int[] sp : shedPosts) {
            int topY = (sp[1] == -8) ? 5 : 4;
            for (int dy = 1; dy <= topY; dy++) {
                setRel(level, chunkBox, sp[0], dy, sp[1], spruceLogY);
            }
        }

        for (int dx = 3; dx <= 8; dx++) {
            setRel(level, chunkBox, dx, 4, -8, sprucePlanks);
            setRel(level, chunkBox, dx, 4, -2, sprucePlanks);
            setRel(level, chunkBox, dx, 5, -8, strippedSpruceX);
        }
        for (int dz = -8; dz <= -2; dz++) {
            setRel(level, chunkBox, 3, 4, dz, sprucePlanks);
            setRel(level, chunkBox, 8, 4, dz, sprucePlanks);
        }

        for (int dx = 3; dx <= 8; dx++) {
            for (int dz = -8; dz <= -2; dz++) {
                int roofY = (dz <= -5) ? 6 : 5;
                setRel(level, chunkBox, dx, roofY, dz, spruceSlabBottom);
                if (roofY == 6 && dz == -5 && dx >= 4 && dx <= 7) {
                    setRel(level, chunkBox, dx, 5, dz, strippedSpruceX);
                }
            }
        }

        // Stacked Rotten Peat Drying Ricks + Barrel inside the shed
        int[][] peatRicks = {
                {4, -7}, {5, -7}, {6, -7},
                {4, -6}, {5, -6}, {7, -6},
                {4, -4}, {5, -4}
        };
        for (int[] r : peatRicks) {
            setRel(level, chunkBox, r[0], 1, r[1], rottenPeat);
            if (Math.floorMod(r[0] + r[1], 2) == 0) {
                setRel(level, chunkBox, r[0], 2, r[1], rottenPeat);
                setRel(level, chunkBox, r[0], 3, r[1], slatCap);
            } else {
                setRel(level, chunkBox, r[0], 2, r[1], slatCap);
            }
        }
        setRel(level, chunkBox, 7, 1, -4, barrel);
    }

    private void buildShielingCabinHearthLoftAndRoof(
            WorldGenLevel level,
            BoundingBox chunkBox,
            RandomSource random
    ) {
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState tuffWall = Biome23FeatureHelper.tuffWall();
        BlockState cobbleWall = Biome23FeatureHelper.cobblestoneWall();
        BlockState mossySlab = Biome23FeatureHelper.mossyCobblestoneSlab(SlabType.BOTTOM);
        BlockState grassBlock = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState rottenPeat = Biome23FeatureHelper.rottenPeat();
        BlockState barrowMoss = Biome23FeatureHelper.barrowMoss();
        BlockState barrowCarpet = Biome23FeatureHelper.barrowMossCarpet();
        BlockState heather = Biome23FeatureHelper.borealHeather();
        BlockState sootCap = Biome23FeatureHelper.sootVeilBlightCap();

        BlockState spruceLogY = Biome23FeatureHelper.spruceLog(Direction.Axis.Y);
        BlockState strippedSpruceZ = Biome23FeatureHelper.strippedSpruceLog(Direction.Axis.Z);
        BlockState strippedSpruceX = Biome23FeatureHelper.strippedSpruceLog(Direction.Axis.X);
        BlockState sprucePlanks = Biome23FeatureHelper.sprucePlanks();
        BlockState spruceSlabBottom = Biome23FeatureHelper.spruceSlab(SlabType.BOTTOM);
        BlockState spruceSlabTop = Biome23FeatureHelper.spruceSlab(SlabType.TOP);
        BlockState spruceFence = Biome23FeatureHelper.spruceFence();
        BlockState spruceStairsNorth = Biome23FeatureHelper.spruceStairs(Direction.NORTH, Half.BOTTOM);
        BlockState barrel = Biome23FeatureHelper.barrel(Direction.UP);
        BlockState rope = Biome23FeatureHelper.toughFiberRope();

        BlockState campfire = Blocks.CAMPFIRE.defaultBlockState()
                .setValue(CampfireBlock.LIT, true)
                .setValue(CampfireBlock.SIGNAL_FIRE, false)
                .setValue(CampfireBlock.WATERLOGGED, false)
                .setValue(CampfireBlock.FACING, Direction.EAST);

        // 1. Cabin Ground Floor Deck (dx = -9..+1, dz = -9..0, dy = 1)
        for (int dx = -9; dx <= 1; dx++) {
            for (int dz = -9; dz <= 0; dz++) {
                boolean isRim = (dx == -9 || dx == 1 || dz == -9 || dz == 0);
                BlockState floorBlk = isRim
                        ? ((Math.floorMod(dx + dz, 2) == 0) ? mossyCobble : cobble)
                        : sprucePlanks;
                setRel(level, chunkBox, dx, 1, dz, floorBlk);
            }
        }

        // Sod & Rotten Peat weather-banking along West (dx = -10) and North (dz = -10) outer walls
        for (int dz = -9; dz <= 0; dz++) {
            setRel(level, chunkBox, -10, 0, dz, rottenPeat);
            if (dz >= -8 && dz <= -2) {
                setRel(level, chunkBox, -10, 1, dz, rottenPeat);
                setRel(level, chunkBox, -10, 2, dz, mossySlab);
            }
        }
        for (int dx = -9; dx <= 2; dx++) {
            setRel(level, chunkBox, dx, 0, -10, rottenPeat);
            if (dx >= -8 && dx <= 0) {
                setRel(level, chunkBox, dx, 1, -10, rottenPeat);
                setRel(level, chunkBox, dx, 2, -10, barrowCarpet);
            }
        }

        // 2. Cabin Corner Timber Posts & Perimeter Walls (dy = 2..6)
        int[][] corners = {{-9, -9}, {1, -9}, {-9, 0}, {1, 0}};
        for (int[] c : corners) {
            for (int dy = 2; dy <= 6; dy++) {
                setRel(level, chunkBox, c[0], dy, c[1], spruceLogY);
            }
        }

        for (int dy = 2; dy <= 5; dy++) {
            for (int dx = -8; dx <= 0; dx++) {
                // North Wall (dz = -9)
                BlockState northBlk = (dy == 5) ? strippedSpruceX
                        : ((dy == 3 || dy == 4) && (dx == -6 || dx == -2) ? spruceFence : sprucePlanks);
                setRel(level, chunkBox, dx, dy, -9, northBlk);

                // South Front Wall (dz = 0) with open doorway at dx = -2..-1 (dy = 2..4)
                if (!((dx == -2 || dx == -1) && dy <= 4)) {
                    BlockState southBlk = (dy == 5) ? strippedSpruceX
                            : ((dy == 3 || dy == 4) && (dx == -6 || dx == -5) ? spruceFence : sprucePlanks);
                    setRel(level, chunkBox, dx, dy, 0, southBlk);
                }
            }
            for (int dz = -8; dz <= -1; dz++) {
                // West Wall (dx = -9)
                setRel(level, chunkBox, -9, dy, dz, (dy == 5) ? strippedSpruceZ : sprucePlanks);
                // East Wall (dx = 1) with doorway to Peat Shed at dz = -4 (dy = 2..4)
                if (!(dz == -4 && dy <= 4)) {
                    BlockState eastBlk = (dy == 5) ? strippedSpruceZ
                            : ((dy == 3 || dy == 4) && dz == -2 ? spruceFence : sprucePlanks);
                    setRel(level, chunkBox, 1, dy, dz, eastBlk);
                }
            }
        }

        // Cabin Front Porch Eave (dz = 1, dy = 5)
        for (int dx = -3; dx <= 0; dx++) {
            setRel(level, chunkBox, dx, 5, 1, spruceSlabTop);
        }

        // 3. Natural Cobblestone / Mossy Cobblestone / Tuff Hearth & Chimney up to dy = +15 (zero masonry!)
        for (int hz = -6; hz <= -4; hz++) {
            for (int hx = -9; hx <= -8; hx++) {
                for (int hy = 1; hy <= 6; hy++) {
                    BlockState stone = (Math.floorMod(hx + hy + hz, 3) == 0)
                            ? tuff : (hy <= 3 ? mossyCobble : cobble);
                    setRel(level, chunkBox, hx, hy, hz, stone);
                }
            }
        }
        setRel(level, chunkBox, -8, 1, -5, rottenPeat);
        setRel(level, chunkBox, -8, 2, -5, campfire);
        setRel(level, chunkBox, -8, 3, -5, Blocks.AIR.defaultBlockState());
        setRel(level, chunkBox, -7, 1, -6, cobble);
        setRel(level, chunkBox, -7, 1, -4, cobble);
        setRel(level, chunkBox, -7, 2, -6, tuffWall);
        setRel(level, chunkBox, -7, 2, -4, tuffWall);
        setRel(level, chunkBox, -7, 3, -6, cobble);
        setRel(level, chunkBox, -7, 3, -5, cobble);
        setRel(level, chunkBox, -7, 3, -4, cobble);

        for (int cy = 7; cy <= 14; cy++) {
            for (int cx = -9; cx <= -8; cx++) {
                setRel(level, chunkBox, cx, cy, -5, (Math.floorMod(cx + cy, 2) == 0) ? cobble : tuff);
            }
            setRel(level, chunkBox, -8, cy, -6, (cy <= 10) ? mossyCobble : tuff);
        }
        // Chimney Crown Pots at dy = +15 (spanning dy = -2..+15 == exact 18 height!)
        setRel(level, chunkBox, -8, 15, -5, cobbleWall);
        setRel(level, chunkBox, -9, 15, -5, tuffWall);

        // 4. Upstairs Herbalist Loft Floor (dy = 6, dz = -8..-4) + Stairs & Top-Supported Rope
        for (int dx = -7; dx <= 0; dx++) {
            for (int dz = -8; dz <= -4; dz++) {
                if (dx == 0 && (dz == -7 || dz == -6 || dz == -5)) {
                    continue;
                }
                setRel(level, chunkBox, dx, 6, dz, (dz == -4) ? strippedSpruceX : sprucePlanks);
            }
        }
        // Crossbeam supporting Ground Ceiling Lantern #4 at (-4, 6, -5)
        setRel(level, chunkBox, -4, 6, -5, strippedSpruceX);

        for (int dx = -7; dx <= -1; dx++) {
            setRel(level, chunkBox, dx, 7, -4, spruceFence);
        }

        // Stairs & Top-Anchored Tough Fiber Rope up to Herbalist Loft
        setRel(level, chunkBox, 0, 2, -5, spruceStairsNorth);
        setRel(level, chunkBox, 0, 3, -6, spruceStairsNorth);
        setRel(level, chunkBox, 0, 4, -7, spruceStairsNorth);
        setRel(level, chunkBox, 0, 5, -8, sprucePlanks);
        setRel(level, chunkBox, -1, 7, -8, sprucePlanks);
        for (int ry = 6; ry >= 2; ry--) {
            setRelNoShapeUpdate(level, chunkBox, -1, ry, -8, rope);
        }

        // 5. Steep Sod-and-Timber Boreal Gable Roof (dy = 6..13 along dz = -9..0)
        for (int dz = -9; dz <= 0; dz++) {
            for (int step = 0; step <= 5; step++) {
                int xl = -9 + step;
                int xr = 1 - step;
                int ry = 6 + step;
                for (int rx : new int[]{xl, xr}) {
                    if (isChimneyCell(rx, ry, dz)) {
                        continue;
                    }
                    BlockState roofBlk;
                    if (dz == -9 || dz == 0) {
                        roofBlk = strippedSpruceX;
                    } else if (step <= 1) {
                        roofBlk = (Math.floorMod(rx + dz, 2) == 0) ? grassBlock : barrowMoss;
                    } else {
                        roofBlk = sprucePlanks;
                    }
                    setRel(level, chunkBox, rx, ry, dz, roofBlk);
                }
                if (dz == -9 || dz == 0) {
                    for (int gx = xl + 1; gx < xr; gx++) {
                        if (!isChimneyCell(gx, ry, dz)) {
                            setRel(level, chunkBox, gx, ry, dz, (step == 3) ? spruceFence : sprucePlanks);
                        }
                    }
                }
            }
            if (!isChimneyCell(-4, 12, dz)) {
                setRel(level, chunkBox, -4, 12, dz, strippedSpruceZ);
            }
            if (dz == -9 || dz == 0) {
                setRel(level, chunkBox, -4, 13, dz, spruceSlabBottom);
            } else if (dz == -6 || dz == -3) {
                setRel(level, chunkBox, -4, 12, dz, grassBlock);
                setRel(level, chunkBox, -4, 13, dz, heather);
            }
        }

        // Loft ceiling hanger for Lantern #5 at (-4, 9, -6)
        setRel(level, chunkBox, -4, 11, -6, sprucePlanks);
        setRel(level, chunkBox, -4, 10, -6, spruceFence);

        // 6. Ground Larder & Herbalist Loft Furnishings + Exact 2 Loot Chests
        setRel(level, chunkBox, -4, 2, -8, barrel);
        setRel(level, chunkBox, -3, 2, -8, rottenPeat);
        placeLootChest(level, chunkBox, random, -5, 2, -2, Direction.SOUTH); // Chest #1 (Ground Larder)

        setRel(level, chunkBox, -5, 7, -7, barrel);
        setRel(level, chunkBox, -3, 7, -7, grassBlock);
        setRel(level, chunkBox, -3, 8, -7, heather);
        setRel(level, chunkBox, -2, 7, -7, rottenPeat);
        setRel(level, chunkBox, -2, 8, -7, sootCap);
        placeLootChest(level, chunkBox, random, -6, 7, -7, Direction.SOUTH); // Chest #2 (Herbalist Loft)
    }

    private boolean isChimneyCell(int dx, int dy, int dz) {
        if (dy >= 7 && dy <= 15 && dz == -5 && (dx == -9 || dx == -8)) {
            return true;
        }
        return dy >= 7 && dy <= 14 && dz == -6 && dx == -8;
    }

    private void placeAllFiveWardLanterns(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState hangingLantern = Biome23FeatureHelper.peatWardLantern(true);
        placeLantern(level, chunkBox, 7, 3, 3, hangingLantern);    // Lantern #1: Blight Pool Pier Post
        placeLantern(level, chunkBox, 6, 3, -2, hangingLantern);   // Lantern #2: Peat-Drying Shed Eave
        placeLantern(level, chunkBox, 0, 4, 1, hangingLantern);    // Lantern #3: Cabin Front Porch Beacon
        placeLantern(level, chunkBox, -4, 5, -5, hangingLantern);  // Lantern #4: Ground Cabin Ceiling
        placeLantern(level, chunkBox, -4, 9, -6, hangingLantern);  // Lantern #5: Herbalist Loft Rafters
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
                level, random, pos, ModStructures.BOREAL_PEAT_SHIELING_CACHE_CHEST_LOOT);
    }

    private void spawnResidentMireBadger(WorldGenLevel level, BoundingBox chunkBox) {
        if (this.spawnedResidentBadger) {
            return;
        }
        Optional<EntityType<?>> badgerOpt = BuiltInRegistries.ENTITY_TYPE.getOptional(BOREAL_MIRE_BADGER_ID);
        if (badgerOpt.isEmpty()) {
            return;
        }
        BlockPos boardwalkPos = toWorld(2, 2, 4);
        if (!chunkBox.isInside(boardwalkPos)) {
            return;
        }
        this.spawnedResidentBadger = true;
        if (level.getLevel() == null) {
            return;
        }
        Entity entity = badgerOpt.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
        if (entity == null) {
            return;
        }
        entity.setPos(boardwalkPos.getX() + 0.5D, boardwalkPos.getY(), boardwalkPos.getZ() + 0.5D);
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
            BlockState primary,
            BlockState secondary
    ) {
        int wx = this.originX + dx;
        int wz = this.originZ + dz;
        if (wx < chunkBox.minX() || wx > chunkBox.maxX() || wz < chunkBox.minZ() || wz > chunkBox.maxZ()) {
            return;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int minFillY = Math.max(level.getMinY() + 2, this.baseY - 20);
        for (int wy = this.baseY + startDy; wy >= minFillY; wy--) {
            cursor.set(wx, wy, wz);
            BlockState existing = level.getBlockState(cursor);
            if (Biome23FeatureHelper.isSolidHeathGround(existing) || existing.is(Blocks.BEDROCK)) {
                break;
            }
            double band = Math.sin(dx * 0.55D + wy * 0.35D) + Math.cos(dz * 0.55D - wy * 0.25D);
            level.setBlock(cursor, (band >= 0.0D) ? primary : secondary,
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
