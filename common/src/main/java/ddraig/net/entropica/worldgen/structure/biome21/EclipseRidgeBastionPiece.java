package ddraig.net.entropica.worldgen.structure.biome21;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import ddraig.net.entropica.worldgen.feature.biome21.Biome21FeatureHelper;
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
 * Programmatic 3D generator for Biome #21's 100% Core-Free &amp; Anchor-Free alpine ridge landmark:
 * {@code Eclipse Ridge Bastion} ({@code 20 x 20 x 21},
 * {@code dx = -10..+9, dy = -4..+16, dz = -10..+9}).
 *
 * <ul>
 *   <li><b>Strictly ZERO Core blocks and ZERO Anchor blocks</b> (purely architectural, crystal,
 *       botanical, lantern, chest, and mountaineer utility blocks).</li>
 *   <li><b>1. Grounded 20x20 Basalt Crag Plinth, East Overlook Courtyard &amp; Stealth Undercroft ({@code dy = -4..0})</b>:
 *       {@code Deepslate}, {@code Basalt Column}, {@code Smooth Basalt}, {@code Blue Frozen Moss}, &amp;
 *       {@code Void Quartz Block} crag foundation + downward slope skirt pilings, housing a sunken
 *       {@code Shadowed Eclipse Moss} stealth undercroft ({@code Chest #1} at {@code (-1, -3, 0)}).</li>
 *   <li><b>2. Octagonal Watch-Sanctuary, Twin Dual-Quartz Spire Buttresses &amp; Lancet Windows ({@code dy = 1..14})</b>:
 *       {@code Basalt Column}, {@code Runed Basalt Pillar}, {@code Chiseled Eclipse Basalt}, {@code Deepslate Tiles},
 *       and {@code Aegis-Plated Stone} walls pierced by {@code Eclipse} &amp; {@code Penumbra Glass} lancets and
 *       flanked by NE &amp; SW {@code Void Quartz} / {@code Budding Void Quartz} / {@code Aegis Quartz} spires
 *       sprouting all 4 directional stages of Void Quartz growth.</li>
 *   <li><b>3. Silver-Pine Rafters, Top-Supported {@code Tough Fiber Rope} &amp; High Watch-Belfry ({@code dy = 6..16})</b>:
 *       {@code dy = 7..16} watch-belfry ({@code Chest #2} at {@code (0, 8, -2)}) reached via continuous
 *       climbable {@code tough_fiber_rope} ({@code (-2, 2..12, -1)}) suspended beneath {@code (-2, 13, -1)}
 *       {@code Stripped Silver Pine Wood}, illuminated by {@code 5} {@code entropica:eclipse_ridge_lantern}s.</li>
 * </ul>
 */
public class EclipseRidgeBastionPiece extends StructurePiece {

    private static final ResourceLocation ECLIPSE_IBEX_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "eclipse_ibex");

    private static final int SANCTUARY_CX = -2;
    private static final int SANCTUARY_CZ = -1;

    private final int originX;
    private final int baseY;
    private final int originZ;
    private boolean spawnedOverlookIbex;

    public EclipseRidgeBastionPiece(int originX, int baseY, int originZ) {
        // Exact 20 (X: -10..+9) x 21 (Y: -4..+16) x 20 (Z: -10..+9) bounding box
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 10,
                baseY - 4,
                originZ - 10,
                originX + 9,
                baseY + 16,
                originZ + 9
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
        this.spawnedOverlookIbex = false;
    }

    public EclipseRidgeBastionPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 10);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 4);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 10);
        this.spawnedOverlookIbex = tag.getBooleanOr("SpawnedOverlookIbex", false);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.ECLIPSE_RIDGE_BASTION_PIECE.isPresent()) {
            return ModStructures.ECLIPSE_RIDGE_BASTION_PIECE.get();
        }
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                Entropica.MODID, "eclipse_ridge_bastion_piece");
        return BuiltInRegistries.STRUCTURE_PIECE.getOptional(id).orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putBoolean("SpawnedOverlookIbex", this.spawnedOverlookIbex);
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

    public BlockPos getUndercroftChestPos() {
        return toWorld(-1, -3, 0);
    }

    public BlockPos getBelfryChestPos() {
        return toWorld(0, 8, -2);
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
        clearBastionAirEnvelope(level, chunkBox);
        buildCragFoundationOverlookAndUndercroft(level, chunkBox, random);
        buildOctagonalSanctuaryAndTwinQuartzButtresses(level, chunkBox);
        buildRoofBelfryRopeLanternsAndChests(level, chunkBox, random);
        spawnResidentOverlookIbex(level, chunkBox);
    }

    private void clearBastionAirEnvelope(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int dx = -10; dx <= 9; dx++) {
            for (int dz = -10; dz <= 9; dz++) {
                double r = Math.hypot(dx + 0.5D, dz + 0.5D);
                if (r <= 11.4D && (Math.abs(dx + 0.5D) + Math.abs(dz + 0.5D) <= 16.5D)) {
                    for (int dy = 1; dy <= 16; dy++) {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    }
                }
            }
        }
    }

    private void buildCragFoundationOverlookAndUndercroft(
            WorldGenLevel level,
            BoundingBox chunkBox,
            RandomSource random
    ) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState basalt = Blocks.BASALT.defaultBlockState();
        BlockState smoothBasalt = Blocks.SMOOTH_BASALT.defaultBlockState();
        BlockState deepslateBricks = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        BlockState deepslateTiles = Blocks.DEEPSLATE_TILES.defaultBlockState();
        BlockState stairSouth = Biome21FeatureHelper.deepslateTileStairs(Direction.SOUTH, Half.BOTTOM);
        BlockState basaltCol = Biome21FeatureHelper.basaltColumn(Direction.Axis.Y);
        BlockState chisEclipse = Biome21FeatureHelper.chiseledEclipseBasalt();
        BlockState aegisPlated = Biome21FeatureHelper.aegisPlatedStone();
        BlockState voidQuartz = Biome21FeatureHelper.voidQuartzBlock();
        BlockState blueMoss = Biome21FeatureHelper.blueFrozenMoss();
        BlockState eclipseMoss = Biome21FeatureHelper.shadowedEclipseMoss();
        BlockState bellwort = Biome21FeatureHelper.penumbraBellwort();
        BlockState orchid = Biome21FeatureHelper.aegisSpireOrchid();
        BlockState vqClusterUp = Biome21FeatureHelper.voidQuartzCluster(Direction.UP);
        BlockState barrelUp = Biome21FeatureHelper.silverPineBarrel(Direction.UP);
        BlockState fence = Biome21FeatureHelper.silverPineFence();
        BlockState standingLantern = Biome21FeatureHelper.eclipseRidgeLantern(false);
        BlockState hangingLantern = Biome21FeatureHelper.eclipseRidgeLantern(true);
        BlockState cartography = Blocks.CARTOGRAPHY_TABLE.defaultBlockState();

        // 1. Grounded 20x20 High-Ridge Basalt & Moss Crag Foundation (dx = -10..+9, dz = -10..+9, dy = -4..0)
        for (int dx = -10; dx <= 9; dx++) {
            for (int dz = -10; dz <= 9; dz++) {
                double r = Math.hypot(dx + 0.5D, dz + 0.5D);
                if (r <= 11.4D && (Math.abs(dx + 0.5D) + Math.abs(dz + 0.5D) <= 16.5D)) {
                    fillSupportDown(level, chunkBox, dx, -5, dz, deepslate, basalt);
                    setRel(level, chunkBox, dx, -4, dz, deepslate);
                    setRel(level, chunkBox, dx, -3, dz, (((dx + dz) & 1) == 0) ? basaltCol : deepslate);
                    setRel(level, chunkBox, dx, -2, dz, (((dx ^ dz) & 1) == 0) ? basaltCol : smoothBasalt);
                    setRel(level, chunkBox, dx, -1, dz, (((dx + dz) & 1) == 0) ? deepslate : basalt);

                    int m = Math.floorMod(dx * 3 + dz * 5, 9);
                    BlockState surf;
                    if (m <= 2) {
                        surf = basaltCol;
                    } else if (m <= 4) {
                        surf = deepslate;
                    } else if (m <= 6) {
                        surf = blueMoss;
                    } else if (m == 7) {
                        surf = smoothBasalt;
                    } else {
                        surf = voidQuartz;
                    }
                    setRel(level, chunkBox, dx, 0, dz, surf);

                    if (r >= 8.2D && r <= 10.2D && Math.floorMod(dx + dz, 3) == 0) {
                        setRel(level, chunkBox, dx, 1, dz, ((dx & 1) == 0) ? eclipseMoss : bellwort);
                    }
                }
            }
        }

        // Exact X: -10..+9 and Z: -10..+9 grounded basalt crag spurs
        for (int[] spur : new int[][]{{-10, 0}, {9, 0}, {0, -10}, {0, 9}}) {
            fillSupportDown(level, chunkBox, spur[0], -5, spur[1], deepslate, basalt);
            for (int sy = -4; sy <= 0; sy++) {
                setRel(level, chunkBox, spur[0], sy, spur[1], basaltCol);
            }
        }

        // 2. East Cliffside Overlook Courtyard & Lantern #1 at (8, 4, 3)
        for (int dx = 4; dx <= 8; dx++) {
            for (int dz = 0; dz <= 6; dz++) {
                if (Math.hypot(dx - 6.0D, dz - 3.0D) <= 3.4D) {
                    setRel(level, chunkBox, dx, 0, dz, (((dx + dz) & 1) == 0) ? deepslateTiles : aegisPlated);
                    setRel(level, chunkBox, dx, 1, dz, air);
                }
            }
        }
        setRel(level, chunkBox, 5, 1, 5, barrelUp);
        setRel(level, chunkBox, 6, 1, 5, cartography);
        setRel(level, chunkBox, 8, 1, 3, chisEclipse);
        setRel(level, chunkBox, 8, 2, 3, fence);
        setRel(level, chunkBox, 8, 3, 3, fence);
        placeLantern(level, chunkBox, 8, 4, 3, standingLantern); // Lantern #1 (East Overlook Beacon)

        // 3. Sunken Shadowed Eclipse Moss Stealth Undercroft (dx = -6..+2, dz = -5..+3, dy = -4..-1)
        for (int dx = -6; dx <= 2; dx++) {
            for (int dz = -5; dz <= 3; dz++) {
                boolean isWall = (dx == -6 || dx == 2 || dz == -5 || dz == 3);
                setRel(level, chunkBox, dx, -4, dz,
                        (Math.floorMod(dx + dz, 3) == 0) ? chisEclipse : deepslateTiles);
                for (int dy = -3; dy <= -1; dy++) {
                    if (isWall) {
                        BlockState wallBlk = (dy == -1) ? aegisPlated
                                : ((Math.floorMod(dx + dz, 5) == 0 && dy == -2) ? voidQuartz : deepslateBricks);
                        setRel(level, chunkBox, dx, dy, dz, wallBlk);
                    } else {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    }
                }
                if (!isWall) {
                    setRel(level, chunkBox, dx, -3, dz, eclipseMoss);
                }
            }
        }

        // West Undercroft Stair Descent (dx = -5, dz = 0..2)
        setRel(level, chunkBox, -5, -3, 0, deepslateTiles);
        setRel(level, chunkBox, -5, -2, 1, stairSouth);
        setRel(level, chunkBox, -5, -1, 2, stairSouth);

        // Stealth Undercroft Furnishings: Chest #1 (-1, -3, 0), Barrel, Aegis-Spire Orchid, Void Quartz & Lantern #2 (-4, -2, 0)
        placeLootChest(level, chunkBox, random, -1, -3, 0, Direction.NORTH);
        setRel(level, chunkBox, -4, -3, -3, barrelUp);
        setRel(level, chunkBox, -3, -4, -4, chisEclipse);
        setRel(level, chunkBox, -3, -3, -4, orchid);
        setRel(level, chunkBox, 1, -4, -2, voidQuartz);
        setRel(level, chunkBox, 1, -3, -2, vqClusterUp);
        setRel(level, chunkBox, -4, -1, 0, fence);
        placeLantern(level, chunkBox, -4, -2, 0, hangingLantern); // Lantern #2 (Stealth Undercroft Sconce)
    }

    private void buildOctagonalSanctuaryAndTwinQuartzButtresses(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState deepslateTiles = Blocks.DEEPSLATE_TILES.defaultBlockState();
        BlockState stairNorth = Biome21FeatureHelper.deepslateTileStairs(Direction.NORTH, Half.BOTTOM);
        BlockState basaltCol = Biome21FeatureHelper.basaltColumn(Direction.Axis.Y);
        BlockState runedPillar = Biome21FeatureHelper.runedBasaltPillar(Direction.Axis.Y);
        BlockState chisEclipse = Biome21FeatureHelper.chiseledEclipseBasalt();
        BlockState aegisPlated = Biome21FeatureHelper.aegisPlatedStone();
        BlockState voidQuartz = Biome21FeatureHelper.voidQuartzBlock();
        BlockState buddingVoidQuartz = Biome21FeatureHelper.buddingVoidQuartz();
        BlockState aegisQuartz = Biome21FeatureHelper.aegisQuartzBlock();
        BlockState eclipseGlass = Biome21FeatureHelper.eclipseGlass();
        BlockState penumbraGlass = Biome21FeatureHelper.penumbraGlass();
        BlockState planks = Biome21FeatureHelper.silverPinePlanks();
        BlockState beamX = Biome21FeatureHelper.strippedSilverPineWood(Direction.Axis.X);
        BlockState fence = Biome21FeatureHelper.silverPineFence();
        BlockState barrelUp = Biome21FeatureHelper.silverPineBarrel(Direction.UP);
        BlockState cartography = Blocks.CARTOGRAPHY_TABLE.defaultBlockState();
        BlockState hangingLantern = Biome21FeatureHelper.eclipseRidgeLantern(true);

        // 1. Octagonal Watch-Sanctuary Plinth & Main Hall Floor (dx = -8..+4, dz = -7..+5, dy = 0..1)
        for (int dx = -8; dx <= 4; dx++) {
            for (int dz = -7; dz <= 5; dz++) {
                if (!isOctagonInside(dx - SANCTUARY_CX, dz - SANCTUARY_CZ, 6, 9)) {
                    continue;
                }
                // Keep West Undercroft stairwell open at dx == -5, dz in (1, 2)
                if (dx == -5 && (dz == 1 || dz == 2)) {
                    setRel(level, chunkBox, dx, 0, dz, air);
                    setRel(level, chunkBox, dx, 1, dz, air);
                    continue;
                }
                boolean isEdge = isOctagonEdge(dx - SANCTUARY_CX, dz - SANCTUARY_CZ, 6, 9);
                if (isEdge) {
                    setRel(level, chunkBox, dx, 0, dz, aegisPlated);
                    setRel(level, chunkBox, dx, 1, dz, (((dx + dz) & 1) == 0) ? chisEclipse : aegisPlated);
                } else {
                    setRel(level, chunkBox, dx, 0, dz, deepslateTiles);
                    // Decorative Void Quartz & Chiseled Eclipse Basalt medallion (ZERO Core / ZERO Anchor!)
                    if (Math.abs(dx - SANCTUARY_CX) <= 1 && Math.abs(dz - SANCTUARY_CZ) <= 1) {
                        setRel(level, chunkBox, dx, 1, dz,
                                (dx == SANCTUARY_CX && dz == SANCTUARY_CZ) ? voidQuartz : chisEclipse);
                    } else {
                        setRel(level, chunkBox, dx, 1, dz, planks);
                    }
                }
            }
        }
        // Threshold planks for South Gatehouse & East Overlook Archways
        for (int tx : new int[]{-3, -2, -1}) {
            setRel(level, chunkBox, tx, 1, 5, planks);
        }
        setRel(level, chunkBox, 4, 1, 0, planks);
        setRel(level, chunkBox, 4, 1, 1, planks);

        // 2. South Gatehouse Portal Steps & Lantern #3 at (-2, 5, 6)
        for (int gx = -3; gx <= -1; gx++) {
            setRel(level, chunkBox, gx, 0, 6, deepslateTiles);
            setRel(level, chunkBox, gx, 1, 6, stairNorth);
        }
        for (int pxG : new int[]{-4, 0}) {
            for (int gy = 1; gy <= 5; gy++) {
                setRel(level, chunkBox, pxG, gy, 6, (gy == 2 || gy == 4) ? runedPillar : basaltCol);
            }
        }
        for (int lxG = -4; lxG <= 0; lxG++) {
            setRel(level, chunkBox, lxG, 6, 6, chisEclipse);
        }
        placeLantern(level, chunkBox, -2, 5, 6, hangingLantern); // Lantern #3 (South Gatehouse Portal)

        // 3. Octagonal Sanctuary Walls, Runed Piers & Eclipse/Penumbra Glass Lancet Windows (dy = 2..6)
        for (int dx = -8; dx <= 4; dx++) {
            for (int dz = -7; dz <= 5; dz++) {
                int ox = dx - SANCTUARY_CX;
                int oz = dz - SANCTUARY_CZ;
                if (!isOctagonInside(ox, oz, 6, 9) || !isOctagonEdge(ox, oz, 6, 9)) {
                    continue;
                }
                boolean isVertex = (Math.abs(ox) == 6 && Math.abs(oz) == 3)
                        || (Math.abs(oz) == 6 && Math.abs(ox) == 3);
                for (int dy = 2; dy <= 6; dy++) {
                    // South Portal Archway
                    if (dz == 5 && dx >= -3 && dx <= -1 && dy <= 4) {
                        setRel(level, chunkBox, dx, dy, dz, air);
                        continue;
                    }
                    // East Overlook Courtyard Archway
                    if (dx == 4 && (dz == 0 || dz == 1) && dy <= 4) {
                        setRel(level, chunkBox, dx, dy, dz, air);
                        continue;
                    }
                    if (isVertex) {
                        setRel(level, chunkBox, dx, dy, dz, (dy == 3 || dy == 5) ? runedPillar : basaltCol);
                    } else if (dy >= 3 && dy <= 5
                            && ((Math.abs(ox) == 6 && Math.abs(oz) <= 1)
                            || (Math.abs(oz) == 6 && Math.abs(ox) <= 1)
                            || (Math.abs(ox) + Math.abs(oz) == 9 && Math.abs(ox) == 4))) {
                        setRel(level, chunkBox, dx, dy, dz, (dy == 4) ? penumbraGlass : eclipseGlass);
                    } else if (dy == 2) {
                        setRel(level, chunkBox, dx, dy, dz, aegisPlated);
                    } else if (dy == 6) {
                        setRel(level, chunkBox, dx, dy, dz, chisEclipse);
                    } else {
                        setRel(level, chunkBox, dx, dy, dz, (((dx + dy + dz) & 1) == 0) ? deepslateTiles : basaltCol);
                    }
                }
            }
        }

        // Silver Pine Rafters spanning Sanctuary Ceiling at dy = 6 + Hall Sconce Lantern #4 at (-6, 4, -1)
        for (int rx = -7; rx <= 3; rx++) {
            for (int rz : new int[]{-5, -3, -1, 1, 3}) {
                int ox = rx - SANCTUARY_CX;
                int oz = rz - SANCTUARY_CZ;
                if (isOctagonInside(ox, oz, 6, 9) && !isOctagonEdge(ox, oz, 6, 9)) {
                    setRel(level, chunkBox, rx, 6, rz, beamX);
                }
            }
        }
        setRel(level, chunkBox, -6, 5, -1, fence);
        placeLantern(level, chunkBox, -6, 4, -1, hangingLantern); // Lantern #4 (Sanctuary Hall Sconce)
        setRel(level, chunkBox, -6, 2, -3, barrelUp);
        setRel(level, chunkBox, -6, 2, -2, cartography);

        // 4. Twin Void-Quartz, Budding Void-Quartz & Aegis-Quartz Spire Buttresses (NE & SW)
        int[][][] buttresses = {
                // NE Buttress Spire
                {{4, -6, 13}, {5, -6, 11}, {4, -7, 11}, {5, -7, 9}, {3, -7, 9}, {5, -5, 8}},
                // SW Buttress Spire
                {{-7, 4, 13}, {-8, 4, 11}, {-7, 5, 11}, {-8, 5, 9}, {-6, 5, 9}, {-8, 3, 8}}
        };
        for (int[][] group : buttresses) {
            for (int idx = 0; idx < group.length; idx++) {
                int bx = group[idx][0];
                int bz = group[idx][1];
                int bh = group[idx][2];
                for (int dy = 1; dy <= bh; dy++) {
                    BlockState blk;
                    if ((idx == 0 && (dy == 8 || dy == 11)) || (idx == 1 && dy == 9)) {
                        // Embedded Budding Void Quartz hearts inside the twin buttress spires!
                        blk = buddingVoidQuartz;
                    } else if (dy >= bh - 1) {
                        blk = ((idx & 1) == 0) ? voidQuartz : aegisQuartz;
                    } else if (Math.floorMod(dy + idx, 3) == 0) {
                        blk = ((dy & 1) == 0) ? aegisQuartz : voidQuartz;
                    } else {
                        blk = basaltCol;
                    }
                    setRel(level, chunkBox, bx, dy, bz, blk);
                }
                // Crown all 6 columns of each buttress across all 4 Void Quartz growth stages + Aegis Quartz Clusters!
                BlockState crown = switch (idx) {
                    case 0 -> Biome21FeatureHelper.voidQuartzCluster(Direction.UP);
                    case 1, 3 -> Biome21FeatureHelper.aegisQuartzCluster(Direction.UP);
                    case 2 -> Biome21FeatureHelper.largeVoidQuartzBud(Direction.UP);
                    case 4 -> Biome21FeatureHelper.mediumVoidQuartzBud(Direction.UP);
                    default -> Biome21FeatureHelper.smallVoidQuartzBud(Direction.UP);
                };
                setRelNoShapeUpdate(level, chunkBox, bx, bh + 1, bz, crown);
            }
        }

        // Directional lateral Small/Medium/Large Void Quartz Buds sprouting off the NE & SW Budding Void Quartz hearts!
        setRelNoShapeUpdate(level, chunkBox, 6, 9, -6, Biome21FeatureHelper.largeVoidQuartzBud(Direction.EAST));
        setRelNoShapeUpdate(level, chunkBox, 4, 11, -8, Biome21FeatureHelper.mediumVoidQuartzBud(Direction.NORTH));
        setRelNoShapeUpdate(level, chunkBox, 6, 8, -5, Biome21FeatureHelper.smallVoidQuartzBud(Direction.EAST));

        setRelNoShapeUpdate(level, chunkBox, -9, 9, 4, Biome21FeatureHelper.largeVoidQuartzBud(Direction.WEST));
        setRelNoShapeUpdate(level, chunkBox, -7, 11, 6, Biome21FeatureHelper.mediumVoidQuartzBud(Direction.SOUTH));
        setRelNoShapeUpdate(level, chunkBox, -9, 8, 3, Biome21FeatureHelper.smallVoidQuartzBud(Direction.WEST));
    }

    private void buildRoofBelfryRopeLanternsAndChests(
            WorldGenLevel level,
            BoundingBox chunkBox,
            RandomSource random
    ) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState deepslateTiles = Blocks.DEEPSLATE_TILES.defaultBlockState();
        BlockState basaltCol = Biome21FeatureHelper.basaltColumn(Direction.Axis.Y);
        BlockState runedPillar = Biome21FeatureHelper.runedBasaltPillar(Direction.Axis.Y);
        BlockState chisEclipse = Biome21FeatureHelper.chiseledEclipseBasalt();
        BlockState voidQuartz = Biome21FeatureHelper.voidQuartzBlock();
        BlockState aegisQuartz = Biome21FeatureHelper.aegisQuartzBlock();
        BlockState vqClusterUp = Biome21FeatureHelper.voidQuartzCluster(Direction.UP);
        BlockState eclipseGlass = Biome21FeatureHelper.eclipseGlass();
        BlockState aegisGlass = Biome21FeatureHelper.aegisGlass();
        BlockState planks = Biome21FeatureHelper.silverPinePlanks();
        BlockState stairNorth = Biome21FeatureHelper.silverPineStairs(Direction.NORTH, Half.BOTTOM);
        BlockState slabBottom = Biome21FeatureHelper.silverPineSlab(SlabType.BOTTOM);
        BlockState fence = Biome21FeatureHelper.silverPineFence();
        BlockState beamX = Biome21FeatureHelper.strippedSilverPineWood(Direction.Axis.X);
        BlockState barrelUp = Biome21FeatureHelper.silverPineBarrel(Direction.UP);
        BlockState rope = Biome21FeatureHelper.toughFiberRope();
        BlockState hangingLantern = Biome21FeatureHelper.eclipseRidgeLantern(true);

        // 1. Sloped Silver-Pine & Deepslate Skirt Roof (dy = 7..8) around Central Watch-Belfry
        for (int dx = -8; dx <= 4; dx++) {
            for (int dz = -7; dz <= 5; dz++) {
                int ox = dx - SANCTUARY_CX;
                int oz = dz - SANCTUARY_CZ;
                boolean inOuter = isOctagonInside(ox, oz, 6, 9);
                boolean inInner = isOctagonInside(ox, oz, 4, 6);
                if (inOuter && !inInner) {
                    setRel(level, chunkBox, dx, 7, dz, (((dx + dz) & 1) == 0) ? stairNorth : deepslateTiles);
                } else if (inInner && !(dx >= -5 && dx <= 1 && dz >= -4 && dz <= 2)) {
                    setRel(level, chunkBox, dx, 7, dz, planks);
                    setRel(level, chunkBox, dx, 8, dz, slabBottom);
                }
            }
        }

        // 2. Watch-Belfry Deck at dy = 7 (dx = -5..+1, dz = -4..+2), keeping (-2, 7, -1) open for Rope climb
        for (int dx = -5; dx <= 1; dx++) {
            for (int dz = -4; dz <= 2; dz++) {
                if (dx == -2 && dz == -1) {
                    setRel(level, chunkBox, dx, 7, dz, air);
                } else {
                    setRel(level, chunkBox, dx, 7, dz, planks);
                }
            }
        }

        // 3. Watch-Belfry Corner Piers, Balustrade Fences & Glass Transoms (dy = 8..12)
        for (int dx = -5; dx <= 1; dx++) {
            for (int dz = -4; dz <= 2; dz++) {
                boolean isBx = (dx == -5 || dx == 1);
                boolean isBz = (dz == -4 || dz == 2);
                if (!isBx && !isBz) {
                    continue;
                }
                boolean isCorner = isBx && isBz;
                for (int dy = 8; dy <= 12; dy++) {
                    if (isCorner) {
                        setRel(level, chunkBox, dx, dy, dz, (dy == 9 || dy == 11) ? runedPillar : basaltCol);
                    } else if (dy == 8 && (Math.abs(dx - SANCTUARY_CX) >= 2 || Math.abs(dz - SANCTUARY_CZ) >= 2)) {
                        setRel(level, chunkBox, dx, dy, dz, fence);
                    } else if (dy == 12) {
                        setRel(level, chunkBox, dx, dy, dz, chisEclipse);
                    } else if (dy == 11 && (dx == SANCTUARY_CX || dz == SANCTUARY_CZ)) {
                        setRel(level, chunkBox, dx, dy, dz, (dx == SANCTUARY_CX) ? aegisGlass : eclipseGlass);
                    }
                }
            }
        }

        // 4. Belfry Crown Roof Deck & Stepped Void/Aegis Quartz Finial Spire (dy = 13..16 -> exact 21 height!)
        for (int dx = -5; dx <= 1; dx++) {
            for (int dz = -4; dz <= 2; dz++) {
                boolean isRim = (dx == -5 || dx == 1 || dz == -4 || dz == 2);
                setRel(level, chunkBox, dx, 13, dz, isRim ? deepslateTiles : beamX);
            }
        }
        for (int dx = -4; dx <= 0; dx++) {
            for (int dz = -3; dz <= 1; dz++) {
                if (Math.abs(dx - SANCTUARY_CX) + Math.abs(dz - SANCTUARY_CZ) <= 2) {
                    setRel(level, chunkBox, dx, 14, dz,
                            (dx == SANCTUARY_CX && dz == SANCTUARY_CZ) ? voidQuartz : chisEclipse);
                }
            }
        }
        setRel(level, chunkBox, SANCTUARY_CX, 15, SANCTUARY_CZ, aegisQuartz);
        setRelNoShapeUpdate(level, chunkBox, SANCTUARY_CX, 16, SANCTUARY_CZ, vqClusterUp); // Peak at dy = +16!
        for (int[] cf : new int[][]{{-5, -4}, {1, -4}, {-5, 2}, {1, 2}}) {
            setRelNoShapeUpdate(level, chunkBox, cf[0], 14, cf[1], vqClusterUp);
        }

        // 5. Top-Supported Climbable Tough Fiber Rope from dy = 12 down to dy = 2 beneath (-2, 13, -1) beam!
        for (int ry = 12; ry >= 2; ry--) {
            setRelNoShapeUpdate(level, chunkBox, -2, ry, -1, rope);
        }

        // 6. Belfry Deck Warden's Loot Chest #2 (0, 8, -2), Provisions Barrel & High Belfry Lantern #5 (-3, 11, -1)
        placeLootChest(level, chunkBox, random, 0, 8, -2, Direction.WEST);
        setRel(level, chunkBox, 0, 8, -3, barrelUp);
        setRel(level, chunkBox, -3, 12, -1, fence);
        placeLantern(level, chunkBox, -3, 11, -1, hangingLantern); // Lantern #5 (High Belfry Beacon)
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
                level, random, pos, ModStructures.ECLIPSE_RIDGE_BASTION_CHEST_LOOT);
    }

    private void spawnResidentOverlookIbex(WorldGenLevel level, BoundingBox chunkBox) {
        if (this.spawnedOverlookIbex) {
            return;
        }
        Optional<EntityType<?>> ibexOpt = BuiltInRegistries.ENTITY_TYPE.getOptional(ECLIPSE_IBEX_ID);
        if (ibexOpt.isEmpty()) {
            return;
        }
        BlockPos overlookPos = toWorld(5, 1, 2);
        if (!chunkBox.isInside(overlookPos)) {
            return;
        }
        this.spawnedOverlookIbex = true;
        Entity entity = ibexOpt.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
        if (entity == null) {
            return;
        }
        entity.setPos(overlookPos.getX() + 0.5D, overlookPos.getY(), overlookPos.getZ() + 0.5D);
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
            BlockState deepslate,
            BlockState basalt
    ) {
        int wx = this.originX + dx;
        int wz = this.originZ + dz;
        if (wx < chunkBox.minX() || wx > chunkBox.maxX() || wz < chunkBox.minZ() || wz > chunkBox.maxZ()) {
            return;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int minFillY = Math.max(level.getMinY() + 2, this.baseY - 24);
        for (int wy = this.baseY + startDy; wy >= minFillY; wy--) {
            cursor.set(wx, wy, wz);
            BlockState existing = level.getBlockState(cursor);
            if (Biome21FeatureHelper.isSolidRidgeGround(existing)
                    || existing.is(Blocks.BEDROCK)
                    || existing.is(Blocks.DEEPSLATE)) {
                break;
            }
            level.setBlock(cursor, (((dx + wy + dz) & 1) == 0) ? deepslate : basalt,
                    Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private static boolean isOctagonInside(int dx, int dz, int rBox, int rMan) {
        int adx = Math.abs(dx);
        int adz = Math.abs(dz);
        return adx <= rBox && adz <= rBox && (adx + adz) <= rMan;
    }

    private static boolean isOctagonEdge(int dx, int dz, int rBox, int rMan) {
        int adx = Math.abs(dx);
        int adz = Math.abs(dz);
        return adx == rBox || adz == rBox || (adx + adz) == rMan;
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
