package ddraig.net.entropica.worldgen.structure.biome27;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import ddraig.net.entropica.worldgen.feature.biome27.Biome27FeatureHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Modular 14-Room Subterranean Mountain Bastion Generator for Biome #27 ({@code 3.27 Luminous Crags})
 * Structure B (2 of 4): {@code Vaults of the Golden Bastion} ({@code entropica:golden_bastion_vaults}).
 *
 * <p>Spans {@code 136} blocks North-South ({@code dz = -68..+67}) x {@code 92} blocks West-East
 * ({@code dx = -46..+45}) x {@code 41} blocks vertically ({@code dy = -8..+32}) across {@code 14}
 * strictly pairwise-disjoint {@link RoomType} bounding boxes safely inside Minecraft's {@code +/-128}
 * structure window:</p>
 * <ul>
 *   <li><b>Cliffside Crystal-Framed Gallery Vestibule &amp; Grand Stair Descent</b>: Framed
 *       {@code Aureate Calcite} &amp; {@code Aegis-Plated Stone} mountain gallery mouth flanked by giant
 *       sculpted {@code Gold-Veined Aegis Crystal}, {@code Gold-Veined Aegis Cluster}, and
 *       {@code Aureate Calcite} crystal spires, descending {@code 14} blocks into the mountain heart.</li>
 *   <li><b>Grand Pillared Bastion Hall (Central Nave)</b>: Soaring {@code 19}-block-tall vaulted hall
 *       supported by tall fluted {@code Aegis-Plated Stone} columns with vertical {@code Aureate Calcite}
 *       &amp; golden flutes, crossed along the floor by glowing recessed golden water channels
 *       ({@code Gold Block} / {@code Aureate Calcite} / {@code Vitae Spring Stone} channel bed under
 *       {@code Water}), hanging {@code Luminous Crag Lantern}s suspended on {@code Iron Chain}s, and
 *       giant upper-vault crystal clusters.</li>
 *   <li><b>Two-Tier Recessed Wall Alcoves, West &amp; East Crystal Geode Galleries, Warm Vitae Cistern
 *       Rotunda, &amp; Deep Aureate Bastion Treasury</b>: Two-story recessed wall alcoves lit by hanging
 *       {@code Luminous Crag Lantern}s along both nave walls, flanking sapphire-and-gold crystal geode
 *       chambers, a steaming healing spring rotunda, {@code 4} mountain bastion monster spawners
 *       ({@code Stray}, {@code Breeze}, {@code Skeleton}, {@code Vindicator}), and {@code 6} loot chests
 *       ({@code 4} cache + {@code 2} treasury) behind wide-open stone archways.</li>
 * </ul>
 *
 * <p>Strictly {@code 0} Cores, {@code 0} Anchors, {@code 0} keys, {@code 0} portcullises, and {@code 0} censers.</p>
 */
public class GoldenBastionVaultsPiece extends StructurePiece {

    public static final ResourceLocation PIECE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "golden_bastion_vaults_piece");

    private static final ResourceLocation KINTSUGI_SAPPHIRE_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "kintsugi_sapphire_block");
    private static final ResourceLocation IRON_CHAIN_ID =
            ResourceLocation.withDefaultNamespace("iron_chain");

    private static final int[][] ALCOVE_BAYS = {
            {-13, -9},
            {-5, -1},
            {3, 7},
            {11, 15}
    };

    public enum RoomType {
        // 0: South Cliffside Crystal-Framed Gallery Vestibule & Slope Forecourt (dz = 47..67, floor dy = 14)
        CLIFFSIDE_GALLERY_VESTIBULE(-13, -8, 47, 13, 32, 67),
        // 1: Grand Royal Stair Descent (dz = 26..46, descending dy = 14 -> 0)
        GRAND_STAIR_DESCENT(-8, -3, 26, 8, 25, 46),
        // 2: East Bastion Gate Guardhouse overlooking Mid-Stair Landing + Spawner #1 (Stray)
        BASTION_GATE_GUARDHOUSE(9, 4, 30, 23, 16, 42),
        // 3: Soaring 19-Block-Tall Grand Pillared Bastion Hall (Central Nave, dz = -18..25, floor dy = 0)
        GRAND_BASTION_NAVE(-11, -4, -18, 11, 19, 25),
        // 4: West Two-Tier Recessed Wall Alcove Gallery & Upper Loggia + Chest #1 (Cache)
        WEST_TWO_TIER_ALCOVE_GALLERY(-19, -3, -16, -12, 16, 24),
        // 5: East Two-Tier Recessed Wall Alcove Gallery & Upper Loggia
        EAST_TWO_TIER_ALCOVE_GALLERY(12, -3, -16, 19, 16, 24),
        // 6: West Bastion Guard Chamber + Spawner #2 (Breeze)
        WEST_BASTION_GUARD_CHAMBER(-31, -3, -1, -20, 10, 11),
        // 7: West Sapphire-and-Gold Crystal Geode Gallery (dx = -46..-32) + Chest #2 (Cache)
        WEST_SAPPHIRE_GEODE_CHAMBER(-46, -4, -3, -32, 13, 13),
        // 8: East Bastion Guard Chamber + Spawner #3 (Skeleton)
        EAST_BASTION_GUARD_CHAMBER(20, -3, -1, 30, 10, 11),
        // 9: East Sapphire-and-Gold Crystal Geode Gallery (dx = 31..45) + Chest #3 (Cache)
        EAST_AUREATE_GEODE_CHAMBER(31, -4, -3, 45, 13, 13),
        // 10: Warm Vitae Cistern Rotunda + Healing Spring + Flora + Chest #4 (Cache)
        VITAE_CISTERN_ROTUNDA(20, -5, -19, 36, 12, -4),
        // 11: West Lantern & Mirror-Spring Cloister
        WEST_LANTERN_CLOISTER(-35, -4, -19, -20, 11, -4),
        // 12: Treasury Vanguard Honour-Guard Hall + Spawner #4 (Vindicator) + Open Stone Archway
        TREASURY_VANGUARD_HALL(-12, -4, -42, 12, 17, -19),
        // 13: Grand Open-Arched Aureate Bastion Treasury (dz = -68..-43) + Chests #5 & #6 (Treasury)
        AUREATE_BASTION_TREASURY(-15, -4, -68, 15, 19, -43);

        public final int minDx, minDy, minDz, maxDx, maxDy, maxDz;

        RoomType(int minDx, int minDy, int minDz, int maxDx, int maxDy, int maxDz) {
            this.minDx = minDx;
            this.minDy = minDy;
            this.minDz = minDz;
            this.maxDx = maxDx;
            this.maxDy = maxDy;
            this.maxDz = maxDz;
        }

        public static RoomType byOrdinal(int idx) {
            RoomType[] vals = values();
            return (idx >= 0 && idx < vals.length) ? vals[idx] : CLIFFSIDE_GALLERY_VESTIBULE;
        }
    }

    private final int originX;
    private final int baseY;
    private final int originZ;
    private final RoomType roomType;

    public GoldenBastionVaultsPiece(int originX, int baseY, int originZ, RoomType roomType) {
        super(resolvePieceType(), roomType.ordinal(), new BoundingBox(
                originX + roomType.minDx,
                baseY + roomType.minDy,
                originZ + roomType.minDz,
                originX + roomType.maxDx,
                baseY + roomType.maxDy,
                originZ + roomType.maxDz
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
        this.roomType = roomType;
    }

    public GoldenBastionVaultsPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.roomType = RoomType.byOrdinal(tag.getIntOr("RoomIdx", 0));
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() - this.roomType.minDx);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() - this.roomType.minDy);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() - this.roomType.minDz);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.GOLDEN_BASTION_VAULTS_PIECE.isPresent()) {
            return ModStructures.GOLDEN_BASTION_VAULTS_PIECE.get();
        }
        return BuiltInRegistries.STRUCTURE_PIECE.getOptional(PIECE_ID).orElse(StructurePieceType.JIGSAW);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putInt("RoomIdx", this.roomType.ordinal());
    }

    public RoomType getRoomType() {
        return this.roomType;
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
        switch (this.roomType) {
            case CLIFFSIDE_GALLERY_VESTIBULE -> buildCliffsideGalleryVestibule(level, chunkBox);
            case GRAND_STAIR_DESCENT -> buildGrandStairDescent(level, chunkBox);
            case BASTION_GATE_GUARDHOUSE -> buildBastionGateGuardhouse(level, chunkBox, random);
            case GRAND_BASTION_NAVE -> buildGrandBastionNave(level, chunkBox);
            case WEST_TWO_TIER_ALCOVE_GALLERY -> buildTwoTierAlcoveGallery(level, chunkBox, random, true);
            case EAST_TWO_TIER_ALCOVE_GALLERY -> buildTwoTierAlcoveGallery(level, chunkBox, random, false);
            case WEST_BASTION_GUARD_CHAMBER -> buildSideGuardChamber(level, chunkBox, random, true);
            case WEST_SAPPHIRE_GEODE_CHAMBER -> buildCrystalGeodeGallery(level, chunkBox, random, true);
            case EAST_BASTION_GUARD_CHAMBER -> buildSideGuardChamber(level, chunkBox, random, false);
            case EAST_AUREATE_GEODE_CHAMBER -> buildCrystalGeodeGallery(level, chunkBox, random, false);
            case VITAE_CISTERN_ROTUNDA -> buildVitaeCisternRotunda(level, chunkBox, random);
            case WEST_LANTERN_CLOISTER -> buildWestLanternCloister(level, chunkBox);
            case TREASURY_VANGUARD_HALL -> buildTreasuryVanguardHall(level, chunkBox, random);
            case AUREATE_BASTION_TREASURY -> buildAureateBastionTreasury(level, chunkBox, random);
        }
    }

    // =========================================================================
    // ROOM 0: CLIFFSIDE CRYSTAL-FRAMED GALLERY VESTIBULE (dx = -13..13, dy = -8..32, dz = 47..67)
    // =========================================================================
    private void buildCliffsideGalleryVestibule(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState aegis = Biome27FeatureHelper.aegisPlatedStone();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState goldCrystal = Biome27FeatureHelper.goldVeinedAegisCrystal();
        BlockState pillarY = quartzPillar(Direction.Axis.Y);
        BlockState slabBottom = paleSlab(SlabType.BOTTOM);

        // 1. Vaulted Gallery Vestibule Hall (dz = 47..57, dx = -10..10, floor dy = 14, vault ceiling dy = 26)
        for (int dz = 47; dz <= 57; dz++) {
            boolean rib = (dz == 47 || dz == 52 || dz == 57);
            for (int dx = -10; dx <= 10; dx++) {
                int ax = Math.abs(dx);

                // Solid mountain plinth below floor (dy = 8..13)
                for (int dy = 8; dy <= 13; dy++) {
                    setRel(level, chunkBox, dx, dy, dz, ((dx + dy + dz) & 1) == 0 ? aegis : calcite);
                }

                // Patterned Aureate & Aegis gallery floor at dy = 14
                BlockState floor = (ax <= 1 || (ax == 4 && dz % 2 == 0))
                        ? aureate
                        : (((dx + dz) & 1) == 0 ? aegis : calcite);
                setRel(level, chunkBox, dx, 14, dz, floor);

                boolean northStairArch = (dz == 47 && isPointedArchOpen(ax, 15, 14, 4, 23));
                boolean southMouthArch = (dz == 57 && isPointedArchOpen(ax, 15, 14, 5, 24));

                for (int dy = 15; dy <= 26; dy++) {
                    int vaultHalfWidth = Math.max(3, 10 - Math.max(0, dy - 20));
                    if (dz == 47 && isPointedArchOpen(ax, dy, 14, 4, 23)) {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    } else if (dz == 57 && isPointedArchOpen(ax, dy, 14, 5, 24)) {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    } else if (dz == 47 || dz == 57 || ax >= vaultHalfWidth || dy == 26) {
                        BlockState shell = (rib && (ax == vaultHalfWidth || dy >= 24)) ? aureate : bastionMasonry(dx, dy, dz);
                        setRel(level, chunkBox, dx, dy, dz, shell);
                    } else if (rib && ax == 8 && dy <= 22) {
                        setRel(level, chunkBox, dx, dy, dz, (dy == 15 || dy == 22) ? aureate : pillarY);
                    } else {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    }
                }
                if (northStairArch || southMouthArch) {
                    setRel(level, chunkBox, dx, 14, dz, ax <= 1 ? aureate : aegis);
                }
            }
        }

        // Hanging Luminous Crag Lantern chandeliers in the Vestibule
        placeHangingChainLantern(level, chunkBox, 0, 25, 20, 50);
        placeHangingChainLantern(level, chunkBox, 0, 25, 20, 55);
        placeHangingChainLantern(level, chunkBox, -6, 22, 18, 52);
        placeHangingChainLantern(level, chunkBox, 6, 22, 18, 52);

        // 2. Cliffside Belvedere Terrace & Adaptive Slope Forecourt (dz = 58..67)
        for (int dz = 58; dz <= 67; dz++) {
            for (int dx = -11; dx <= 11; dx++) {
                int ax = Math.abs(dx);
                if (ax > 10 && dz >= 64) {
                    continue;
                }

                // Battered Aureate & Aegis cliffside masonry plinth down to dy = -8 + natural rock anchor
                fillCliffPlinthDown(level, chunkBox, dx, -8, dz, calcite, aegis, aureate);
                for (int dy = -8; dy <= 13; dy++) {
                    int allowedX = (dy < 4) ? 11 : 10;
                    if (ax <= allowedX) {
                        BlockState plinth = (dy % 4 == 0 && (ax == allowedX || dz == 67))
                                ? aureate
                                : (((dx + dy + dz) & 1) == 0 ? aegis : calcite);
                        setRel(level, chunkBox, dx, dy, dz, plinth);
                    }
                }

                if (dz <= 62) {
                    // Open-air crystal-framed cliffside terrace at dy = 14
                    BlockState terrace = (ax == 10 || ax <= 1) ? aureate : (((dx + dz) & 1) == 0 ? aegis : calcite);
                    setRel(level, chunkBox, dx, 14, dz, terrace);
                    for (int dy = 15; dy <= 32; dy++) {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    }
                    if (ax == 10) {
                        setRel(level, chunkBox, dx, 15, dz, (dz % 2 == 0) ? aureate : slabBottom);
                    }
                } else {
                    // dz = 63..67: Central 7-wide stair ascending up to mountain slope (dy = 15..19)
                    // + flanking switchback cliff-balcony stairs descending along the plinth (dy = 13..9)
                    int stepIdx = dz - 62; // 1..5
                    if (ax <= 3) {
                        int treadY = 14 + stepIdx; // 15..19
                        for (int fillY = 14; fillY < treadY; fillY++) {
                            setRel(level, chunkBox, dx, fillY, dz, aegis);
                        }
                        BlockState tread = (dz < 67) ? paleStair(Direction.SOUTH, Half.BOTTOM) : aureate;
                        setRel(level, chunkBox, dx, treadY, dz, tread);
                        for (int clearY = treadY + 1; clearY <= 32; clearY++) {
                            setRel(level, chunkBox, dx, clearY, dz, air);
                        }
                    } else if (ax == 4) {
                        int cheekY = 14 + stepIdx;
                        for (int fillY = 14; fillY <= cheekY; fillY++) {
                            setRel(level, chunkBox, dx, fillY, dz, fillY == cheekY ? aureate : aegis);
                        }
                        for (int clearY = cheekY + 1; clearY <= 32; clearY++) {
                            setRel(level, chunkBox, dx, clearY, dz, air);
                        }
                    } else if (ax <= 8) {
                        // Lateral cliff-ledge descent stairs (dy = 14 - stepIdx -> 13..9) for sheer cliff approaches
                        int cliffTreadY = 14 - stepIdx;
                        for (int clearY = cliffTreadY + 1; clearY <= 30; clearY++) {
                            setRel(level, chunkBox, dx, clearY, dz, air);
                        }
                        setRel(level, chunkBox, dx, cliffTreadY, dz, paleStair(Direction.NORTH, Half.BOTTOM));
                    } else {
                        for (int clearY = 15; clearY <= 30; clearY++) {
                            setRel(level, chunkBox, dx, clearY, dz, air);
                        }
                    }
                }
            }
        }

        // Monumental Aureate Calcite & Gold-Veined Aegis Portal Frame crowning dz = 57..58
        for (int dx = -8; dx <= 8; dx++) {
            int ax = Math.abs(dx);
            int archTop = 27 - (ax / 3);
            for (int dy = 15; dy <= archTop; dy++) {
                if (!isPointedArchOpen(ax, dy, 14, 5, 24)) {
                    BlockState portal = (dy == archTop || ax == 6) ? aureate
                            : ((dy == 25 && ax <= 2) ? goldCrystal : aegis);
                    setRel(level, chunkBox, dx, dy, 58, portal);
                }
            }
        }
        // Standing Luminous Crag Lantern beacons flanking the portal threshold
        setRel(level, chunkBox, -5, 15, 60, aureate);
        setRel(level, chunkBox, -5, 16, 60, aureate);
        setRelAndTick(level, chunkBox, -5, 17, 60, Biome27FeatureHelper.luminousCragLantern(false), 40);

        setRel(level, chunkBox, 5, 15, 60, aureate);
        setRel(level, chunkBox, 5, 16, 60, aureate);
        setRelAndTick(level, chunkBox, 5, 17, 60, Biome27FeatureHelper.luminousCragLantern(false), 40);

        // 3. Giant Sculpted Gold-Veined Aegis Crystal & Aureate Calcite Cliffside Formations (dx = ±7..±13, dz = 55..65)
        for (int side : new int[]{-1, 1}) {
            buildSculptedCliffCrystalSpire(level, chunkBox, side * 9, 13, 59, side, 16, goldCrystal, aureate);
            buildSculptedCliffCrystalSpire(level, chunkBox, side * 11, 10, 62, side, 13, goldCrystal, aureate);
            buildSculptedCliffCrystalSpire(level, chunkBox, side * 8, 18, 56, side, 11, goldCrystal, aureate);
        }
    }

    private void buildSculptedCliffCrystalSpire(
            WorldGenLevel level,
            BoundingBox chunkBox,
            int baseX,
            int baseDy,
            int baseZ,
            int leanX,
            int height,
            BlockState goldCrystal,
            BlockState aureate
    ) {
        for (int h = 0; h < height; h++) {
            int cx = baseX + (leanX * (h / 4));
            int cy = baseDy + h;
            int cz = baseZ + (h / 5);
            int radius = (h < height / 3) ? 2 : ((h < (height * 3) / 4) ? 1 : 0);

            for (int ox = -radius; ox <= radius; ox++) {
                for (int oz = -radius; oz <= radius; oz++) {
                    if (Math.abs(ox) + Math.abs(oz) > radius + (radius > 0 ? 0 : 0)) {
                        continue;
                    }
                    BlockState crystalMat = ((h + Math.abs(ox) + Math.abs(oz)) % 3 == 0) ? aureate : goldCrystal;
                    setRel(level, chunkBox, cx + ox, cy, cz + oz, crystalMat);
                }
            }
            if (h == height - 1) {
                setRelNoShapeUpdate(level, chunkBox, cx, cy + 1, cz, Biome27FeatureHelper.goldVeinedAegisCluster(Direction.UP));
            } else if (h % 4 == 2 && radius >= 1) {
                Direction outFace = leanX > 0 ? Direction.EAST : Direction.WEST;
                setRelNoShapeUpdate(level, chunkBox, cx + leanX * (radius + 1), cy, cz,
                        Biome27FeatureHelper.goldVeinedAegisCluster(outFace));
                setRelNoShapeUpdate(level, chunkBox, cx, cy, cz + radius + 1,
                        Biome27FeatureHelper.goldVeinedAegisCluster(Direction.SOUTH));
            }
        }
    }

    // =========================================================================
    // ROOM 1: GRAND STAIR DESCENT (dx = -8..8, dy = -3..25, dz = 26..46)
    // =========================================================================
    private void buildGrandStairDescent(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState aegis = Biome27FeatureHelper.aegisPlatedStone();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState pillarY = quartzPillar(Direction.Axis.Y);
        BlockState stairSouth = paleStair(Direction.SOUTH, Half.BOTTOM);

        for (int dz = 26; dz <= 46; dz++) {
            // Exact elevation profile:
            // dz = 45..46: upper landing solid at dy = 14
            // dz = 38..44: 7 bottom stairs at dy = 8..14 (ascending South toward dz = 45)
            // dz = 35..37: mid-landing solid at dy = 7 (connects East to Room 2 Guardhouse!)
            // dz = 28..34: 7 bottom stairs at dy = 1..7 (ascending South toward dz = 35)
            // dz = 26..27: lower bastion threshold solid at dy = 0 (connects North to Room 3 Grand Nave!)
            final int walkBlockY;
            final boolean isStairStep;
            if (dz >= 45) {
                walkBlockY = 14;
                isStairStep = false;
            } else if (dz >= 38) {
                walkBlockY = 8 + (dz - 38); // 8..14
                isStairStep = true;
            } else if (dz >= 35) {
                walkBlockY = 7;
                isStairStep = false;
            } else if (dz >= 28) {
                walkBlockY = 1 + (dz - 28); // 1..7
                isStairStep = true;
            } else {
                walkBlockY = 0;
                isStairStep = false;
            }

            int ceilY = Math.min(25, walkBlockY + 11);
            boolean colonnadeRib = ((dz - 26) % 4 == 0);
            boolean eastGuardArch = (dz >= 35 && dz <= 37);

            for (int dx = -8; dx <= 8; dx++) {
                int ax = Math.abs(dx);

                // Solid subfloor down to minDy = -3
                for (int subY = Math.max(-3, walkBlockY - 4); subY < walkBlockY; subY++) {
                    setRel(level, chunkBox, dx, subY, dz, subY == walkBlockY - 1 ? aegis : calcite);
                }

                // Clear & frame interior above walkBlockY up to ceilY
                for (int dy = walkBlockY; dy <= ceilY; dy++) {
                    if (ax == 8) {
                        if (dx == 8 && eastGuardArch && dy >= 8 && dy <= 12) {
                            setRel(level, chunkBox, dx, dy, dz, air);
                        } else {
                            BlockState wall = colonnadeRib ? aureate : bastionMasonry(dx, dy, dz);
                            setRel(level, chunkBox, dx, dy, dz, wall);
                        }
                    } else if (dy == ceilY) {
                        setRel(level, chunkBox, dx, dy, dz, (ax <= 2 || colonnadeRib) ? aureate : bastionMasonry(dx, dy, dz));
                    } else if (dy == walkBlockY) {
                        if (ax <= 3) {
                            BlockState tread = isStairStep
                                    ? stairSouth
                                    : (ax <= 1 ? aureate : aegis);
                            setRel(level, chunkBox, dx, dy, dz, tread);
                        } else if (ax == 4) {
                            // Gilded stair cheek balustrade
                            setRel(level, chunkBox, dx, dy, dz, aureate);
                        } else if (ax == 6 && !isStairStep && (dz == 45 || dz == 36 || dz == 27)) {
                            // Contained glowing golden water basin on each flat landing!
                            setRel(level, chunkBox, dx, dy - 1, dz, Blocks.GOLD_BLOCK.defaultBlockState());
                            setRel(level, chunkBox, dx, dy, dz, Blocks.WATER.defaultBlockState());
                        } else {
                            setRel(level, chunkBox, dx, dy, dz, ((dx + dz) & 1) == 0 ? aegis : aureate);
                        }
                    } else if (colonnadeRib && ax == 5 && dy <= ceilY - 1) {
                        setRel(level, chunkBox, dx, dy, dz, (dy == walkBlockY + 1 || dy == ceilY - 1) ? aureate : pillarY);
                    } else {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    }
                }

                // Seal masonry above sloped ceiling inside bounding box so mountain caves never break in
                for (int overY = ceilY + 1; overY <= 25; overY++) {
                    if (overY <= ceilY + 2) {
                        setRel(level, chunkBox, dx, overY, dz, bastionMasonry(dx, overY, dz));
                    }
                }
            }
        }

        // Suspended Iron-Chain Luminous Crag Lanterns descending above the royal stairs
        placeHangingChainLantern(level, chunkBox, 0, 24, 20, 44);
        placeHangingChainLantern(level, chunkBox, 0, 17, 13, 36);
        placeHangingChainLantern(level, chunkBox, 0, 11, 7, 28);
    }

    // =========================================================================
    // ROOM 2: BASTION GATE GUARDHOUSE + SPAWNER #1 (dx = 9..23, dy = 4..16, dz = 30..42)
    // =========================================================================
    private void buildBastionGateGuardhouse(WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState aegis = Biome27FeatureHelper.aegisPlatedStone();
        BlockState goldCrystal = Biome27FeatureHelper.goldVeinedAegisCrystal();
        BlockState pillarY = quartzPillar(Direction.Axis.Y);

        for (int dx = 9; dx <= 23; dx++) {
            for (int dz = 30; dz <= 42; dz++) {
                setRel(level, chunkBox, dx, 5, dz, Blocks.CALCITE.defaultBlockState());
                setRel(level, chunkBox, dx, 6, dz, aegis);

                boolean goldenCross = (dx == 16 || dz == 36);
                setRel(level, chunkBox, dx, 7, dz, goldenCross ? aureate : bastionFloor(dx, dz));

                boolean westDoor = (dx == 9 && dz >= 35 && dz <= 37);
                for (int dy = 8; dy <= 16; dy++) {
                    boolean boundary = (dx == 9 || dx == 23 || dz == 30 || dz == 42 || dy == 16);
                    if (westDoor && dy <= 12) {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    } else if (boundary) {
                        boolean wallRib = ((dx == 13 || dx == 19) && (dz == 30 || dz == 42))
                                || ((dz == 33 || dz == 39) && dx == 23);
                        setRel(level, chunkBox, dx, dy, dz, wallRib ? aureate : bastionMasonry(dx, dy, dz));
                    } else {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    }
                }
            }
        }

        // Four fluted guard pillars
        for (int[] col : new int[][]{{12, 32}, {20, 32}, {12, 40}, {20, 40}}) {
            for (int dy = 8; dy <= 15; dy++) {
                setRel(level, chunkBox, col[0], dy, col[1], (dy == 8 || dy == 15) ? aureate : pillarY);
            }
        }

        // Guardhouse Spawner #1 (Stray) on gilded plinth + Crystal sconces + Hanging Lantern
        setRel(level, chunkBox, 16, 7, 36, goldCrystal);
        placeSpawner(level, chunkBox, random, 16, 8, 36, EntityType.STRAY);
        placeHangingChainLantern(level, chunkBox, 16, 15, 12, 36);
        setRelNoShapeUpdate(level, chunkBox, 22, 10, 36, Biome27FeatureHelper.goldVeinedAegisCluster(Direction.WEST));
    }

    // =========================================================================
    // ROOM 3: GRAND PILLARED BASTION HALL / CENTRAL NAVE (dx = -11..11, dy = -4..19, dz = -18..25)
    // =========================================================================
    private void buildGrandBastionNave(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState aegis = Biome27FeatureHelper.aegisPlatedStone();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState goldCrystal = Biome27FeatureHelper.goldVeinedAegisCrystal();
        BlockState goldBlock = Blocks.GOLD_BLOCK.defaultBlockState();
        BlockState springStone = Biome27FeatureHelper.vitaeSpringStone();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState pillarY = quartzPillar(Direction.Axis.Y);

        // 1. Subfloor, Glowing Recessed Golden Water Channels, Side Two-Tier Arcade Walls & Soaring 19m Vault
        for (int dz = -18; dz <= 25; dz++) {
            boolean vaultRibZ = (dz == -14 || dz == -6 || dz == 2 || dz == 10 || dz == 18);
            boolean groundGalleryStairDoor = (dz >= 21 && dz <= 23);
            boolean inAlcoveBay = isInsideAlcoveBay(dz);

            for (int dx = -11; dx <= 11; dx++) {
                int ax = Math.abs(dx);

                // Watertight 3-layer subfloor (dy = -4..-2)
                setRel(level, chunkBox, dx, -4, dz, calcite);
                setRel(level, chunkBox, dx, -3, dz, aegis);
                setRel(level, chunkBox, dx, -2, dz, aegis);

                // Determine glowing recessed golden water channels at dy = 0 (over dy = -1 golden bed):
                // Twin longitudinal channels at dx = -4 and dx = +4 (dz = -18..24, stopping cleanly before dz = 25),
                // plus 3 transverse cross-channels at dz = 15, dz = 3, dz = -9 (with dry central bridge at |dx| <= 1)
                boolean longChannel = (ax == 4 && dz <= 24);
                boolean crossChannel = ((dz == 15 || dz == 3 || dz == -9) && ax >= 2 && ax <= 5);
                boolean centralFountainBasin = (ax <= 1 && Math.abs(dz - 3) <= 1 && !(dx == 0 && dz == 3));
                boolean isWaterChannel = (ax <= 9) && (longChannel || crossChannel || centralFountainBasin);

                if (isWaterChannel) {
                    BlockState bed = (((dx + dz) % 3 == 0) ? goldBlock
                            : (((dx + dz) & 1) == 0 ? aureate : springStone));
                    setRel(level, chunkBox, dx, -1, dz, bed);
                    setRel(level, chunkBox, dx, 0, dz, water);
                } else {
                    setRel(level, chunkBox, dx, -1, dz, aegis);
                    BlockState floor;
                    if (dx == 0 && dz == 3) {
                        floor = goldCrystal;
                    } else if (ax == 0 || ax == 3 || ax == 5) {
                        floor = aureate;
                    } else {
                        floor = bastionFloor(dx, dz);
                    }
                    setRel(level, chunkBox, dx, 0, dz, floor);
                }

                // Vertical walls, open North/South triumphal arches, & open Two-Tier Side Alcove Arcades
                for (int dy = 1; dy <= 19; dy++) {
                    // Pointed vault profile above dy = 13: narrows smoothly toward crown at dy = 19
                    int vaultWallX = (dy <= 13) ? 11 : Math.max(2, 11 - (dy - 13));

                    if (dz == 25) {
                        // South Grand Stairway Portal (dx = -4..+4, dy = 1..13)
                        if (isPointedArchOpen(ax, dy, 0, 4, 13)) {
                            setRel(level, chunkBox, dx, dy, dz, air);
                        } else {
                            setRel(level, chunkBox, dx, dy, dz, (ax == 5 && dy <= 13) ? aureate : bastionMasonry(dx, dy, dz));
                        }
                    } else if (dz == -18) {
                        // North Triumphal Arch into Treasury Vanguard Hall (dx = -5..+5, dy = 1..13, keeping dx = ±4 channels open!)
                        if (isPointedArchOpen(ax, dy, 0, 5, 13)) {
                            setRel(level, chunkBox, dx, dy, dz, air);
                        } else {
                            setRel(level, chunkBox, dx, dy, dz, (ax == 6 && dy <= 13) ? aureate : bastionMasonry(dx, dy, dz));
                        }
                    } else if (ax == 11 && dy <= 13) {
                        // Side Nave Walls with Two-Tier Open Stone Archways into Rooms 4 & 5!
                        boolean tier1Open = (inAlcoveBay && isBayArchOpen(dz, dy, 1, 5))
                                || (groundGalleryStairDoor && dy >= 1 && dy <= 5);
                        boolean tier2Open = inAlcoveBay && isBayArchOpen(dz, dy, 8, 13);
                        if (tier1Open || tier2Open) {
                            setRel(level, chunkBox, dx, dy, dz, air);
                        } else if (dy == 6 || dy == 7 || dy == 13) {
                            // Moulded golden stringcourse belt between Tier 1 & Tier 2 alcoves
                            setRel(level, chunkBox, dx, dy, dz, (dy == 7) ? aureate : aegis);
                        } else {
                            setRel(level, chunkBox, dx, dy, dz, vaultRibZ ? pillarY : bastionMasonry(dx, dy, dz));
                        }
                    } else if (dy == 19 || ax >= vaultWallX) {
                        BlockState vaultBlock = (vaultRibZ || (dy >= 18 && ax <= 2))
                                ? aureate
                                : bastionMasonry(dx, dy, dz);
                        setRel(level, chunkBox, dx, dy, dz, vaultBlock);
                    } else if (vaultRibZ && dy >= 15 && ax == vaultWallX - 1) {
                        // Transverse golden vault arch ribs spanning overhead
                        setRel(level, chunkBox, dx, dy, dz, aureate);
                    } else {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    }
                }
            }
        }

        // 2. Ten Monumental Fluted Aegis-Plated Stone & Aureate Calcite Columns (dx = ±7, dz = -14, -6, 2, 10, 18)
        for (int colZ : new int[]{-14, -6, 2, 10, 18}) {
            for (int side : new int[]{-1, 1}) {
                buildFlutedBastionColumn(level, chunkBox, side * 7, 1, 15, colZ);
            }
        }

        // 3. Central Fountain Crystal Finial at (0, 1..2, 3)
        setRel(level, chunkBox, 0, 1, 3, aureate);
        setRelNoShapeUpdate(level, chunkBox, 0, 2, 3, Biome27FeatureHelper.goldVeinedAegisCluster(Direction.UP));

        // 4. Multi-Length Iron-Chain Chandeliers with Hanging Luminous Crag Lanterns along the Nave
        for (int lz : new int[]{-14, -6, 2, 10, 18}) {
            placeHangingChainLantern(level, chunkBox, 0, 18, 12, lz);
        }
        for (int lz : new int[]{-10, -2, 6, 14}) {
            placeHangingChainLantern(level, chunkBox, -4, 17, 13, lz);
            placeHangingChainLantern(level, chunkBox, 4, 17, 13, lz);
        }

        // 5. Giant Upper-Vault Gold-Veined Aegis Crystal Clusters clinging along vault haunches
        for (int cz : new int[]{-12, -2, 6, 14, 21}) {
            for (int sx : new int[]{-1, 1}) {
                setRel(level, chunkBox, sx * 8, 15, cz, goldCrystal);
                setRel(level, chunkBox, sx * 7, 16, cz, aureate);
                setRelNoShapeUpdate(level, chunkBox, sx * 8, 14, cz,
                        Biome27FeatureHelper.goldVeinedAegisCluster(Direction.DOWN));
                setRelNoShapeUpdate(level, chunkBox, sx * 7, 15, cz,
                        Biome27FeatureHelper.goldVeinedAegisCluster(Direction.DOWN));
            }
        }
    }

    /**
     * Builds a tall fluted {@code Aegis-Plated Stone} column with vertical {@code Aureate Calcite} /
     * {@code Quartz Pillar} golden flutes, moulded {@code 3x3} base, and crystal-crowned capital.
     */
    private void buildFlutedBastionColumn(
            WorldGenLevel level,
            BoundingBox chunkBox,
            int cx,
            int bottomDy,
            int topDy,
            int cz
    ) {
        BlockState aegis = Biome27FeatureHelper.aegisPlatedStone();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState goldCrystal = Biome27FeatureHelper.goldVeinedAegisCrystal();
        BlockState flutePillar = quartzPillar(Direction.Axis.Y);

        // Moulded 3x3 plinth base at bottomDy
        for (int ox = -1; ox <= 1; ox++) {
            for (int oz = -1; oz <= 1; oz++) {
                if (ox == 0 && oz == 0) {
                    setRel(level, chunkBox, cx, bottomDy, cz, aegis);
                } else if (ox == 0 || oz == 0) {
                    setRel(level, chunkBox, cx + ox, bottomDy, cz + oz, aureate);
                } else {
                    setRel(level, chunkBox, cx + ox, bottomDy, cz + oz, paleSlab(SlabType.BOTTOM));
                }
            }
        }

        // Tall fluted shaft: Aegis-Plated Stone core + vertical Aureate Calcite & Quartz flutes on cardinal faces
        for (int dy = bottomDy + 1; dy <= topDy - 2; dy++) {
            setRel(level, chunkBox, cx, dy, cz, aegis);
            BlockState cardinalFlute = (dy % 3 == 0) ? aureate : flutePillar;
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                setRel(level, chunkBox, cx + dir.getStepX(), dy, cz + dir.getStepZ(), cardinalFlute);
            }
            if (dy == bottomDy + 1) {
                setRel(level, chunkBox, cx - 1, dy, cz - 1, aegis);
                setRel(level, chunkBox, cx + 1, dy, cz - 1, aegis);
                setRel(level, chunkBox, cx - 1, dy, cz + 1, aegis);
                setRel(level, chunkBox, cx + 1, dy, cz + 1, aegis);
            }
        }

        // Gilded capital & inverted stair brackets at topDy - 1 .. topDy
        setRel(level, chunkBox, cx, topDy - 1, cz, goldCrystal);
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            setRel(level, chunkBox, cx + dir.getStepX(), topDy - 1, cz + dir.getStepZ(),
                    paleStair(dir.getOpposite(), Half.TOP));
        }
        for (int ox = -1; ox <= 1; ox++) {
            for (int oz = -1; oz <= 1; oz++) {
                setRel(level, chunkBox, cx + ox, topDy, cz + oz, (ox == 0 || oz == 0) ? aureate : aegis);
            }
        }
    }

    // =========================================================================
    // ROOMS 4 & 5: TWO-TIER RECESSED WALL ALCOVE GALLERIES (West dx = -19..-12, East dx = 12..19)
    // =========================================================================
    private void buildTwoTierAlcoveGallery(
            WorldGenLevel level,
            BoundingBox chunkBox,
            RandomSource random,
            boolean westSide
    ) {
        int xMin = westSide ? -19 : 12;
        int xMax = westSide ? -12 : 19;
        int innerX = westSide ? -12 : 12;
        int outerX = westSide ? -19 : 19;
        int sign = westSide ? -1 : 1; // points away from nave toward outer wall

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState aegis = Biome27FeatureHelper.aegisPlatedStone();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState goldCrystal = Biome27FeatureHelper.goldVeinedAegisCrystal();
        BlockState pillarY = quartzPillar(Direction.Axis.Y);
        BlockState slabBottom = paleSlab(SlabType.BOTTOM);

        // 1. Base two-story shell (Ground Tier dy = 0..6, Upper Tier dy = 7..15, Roof dy = 16)
        for (int dz = -16; dz <= 24; dz++) {
            boolean inAlcoveBay = isInsideAlcoveBay(dz);
            boolean naveStairDoor = (dz >= 21 && dz <= 23);
            boolean outerPassageBay = (dz >= 3 && dz <= 7) || (dz >= -13 && dz <= -9);

            for (int dx = xMin; dx <= xMax; dx++) {
                setRel(level, chunkBox, dx, -3, dz, calcite);
                setRel(level, chunkBox, dx, -2, dz, aegis);
                setRel(level, chunkBox, dx, -1, dz, aegis);
                setRel(level, chunkBox, dx, 0, dz, bastionFloor(dx, dz));

                for (int dy = 1; dy <= 16; dy++) {
                    boolean isEndWall = (dz == -16 || dz == 24);
                    boolean isOuterWall = (dx == outerX);
                    boolean isInnerInterface = (dx == innerX);

                    if (dy == 16 || isEndWall) {
                        setRel(level, chunkBox, dx, dy, dz, bastionMasonry(dx, dy, dz));
                    } else if (isOuterWall) {
                        if (outerPassageBay && isBayArchOpen(dz, dy, 1, 5)) {
                            // Open Ground-Tier Stone Archway into West/East Guard Chambers & Rotunda/Cloister!
                            setRel(level, chunkBox, dx, dy, dz, air);
                        } else {
                            BlockState backWall = (inAlcoveBay && (dy == 3 || dy == 10 || dy == 11))
                                    ? aureate
                                    : bastionMasonry(dx, dy, dz);
                            setRel(level, chunkBox, dx, dy, dz, backWall);
                        }
                    } else if (isInnerInterface) {
                        boolean tier1Open = (inAlcoveBay && isBayArchOpen(dz, dy, 1, 5))
                                || (naveStairDoor && dy >= 1 && dy <= 5);
                        boolean tier2Open = inAlcoveBay && isBayArchOpen(dz, dy, 8, 13);
                        if (tier1Open) {
                            setRel(level, chunkBox, dx, dy, dz, air);
                        } else if (tier2Open) {
                            // Low 2nd-story balustrade at dy = 8 overlooking the Grand Pillared Bastion Hall!
                            if (dy == 8) {
                                boolean centerKey = (Math.floorMod(dz + 16, 8) == 5);
                                setRel(level, chunkBox, dx, dy, dz, centerKey ? aureate : slabBottom);
                            } else {
                                setRel(level, chunkBox, dx, dy, dz, air);
                            }
                        } else if (dy == 7) {
                            setRel(level, chunkBox, dx, dy, dz, aureate);
                        } else {
                            setRel(level, chunkBox, dx, dy, dz, bastionMasonry(dx, dy, dz));
                        }
                    } else if (dy == 7 && dz <= 15) {
                        // Second-story walkable gallery floor (dz = -15..15)
                        setRel(level, chunkBox, dx, dy, dz, (Math.abs(dx) == 14) ? aureate : bastionFloor(dx, dz));
                    } else if (!inAlcoveBay && dz <= 15 && Math.abs(dx) >= 17) {
                        // Deeply recessed alcove division piers so each of the 4 bays reads as a distinct vaulted alcove!
                        setRel(level, chunkBox, dx, dy, dz, (Math.abs(dx) == 17) ? pillarY : bastionMasonry(dx, dy, dz));
                    } else {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    }
                }
            }
        }

        // 2. Internal Stone Gallery Staircase (dz = 22 -> 16, climbing smoothly dy = 1 -> 7)
        for (int step = 1; step <= 7; step++) {
            int sz = 23 - step; // 22 down to 16
            int treadY = step;  // 1 up to 7
            for (int w = 14; w <= 17; w++) {
                int sx = sign * w;
                for (int fillY = 1; fillY < treadY; fillY++) {
                    setRel(level, chunkBox, sx, fillY, sz, aegis);
                }
                if (w == 17) {
                    setRel(level, chunkBox, sx, treadY, sz, aureate);
                } else {
                    setRel(level, chunkBox, sx, treadY, sz, paleStair(Direction.NORTH, Half.BOTTOM));
                }
                for (int clearY = treadY + 1; clearY <= 14; clearY++) {
                    setRel(level, chunkBox, sx, clearY, sz, air);
                }
            }
        }

        // 3. Dress all 4 Ground-Tier & 4 Second-Story Recessed Alcoves with Hanging Luminous Crag Lanterns & Crystals!
        Direction inwardToNave = westSide ? Direction.EAST : Direction.WEST;
        for (int[] bay : ALCOVE_BAYS) {
            int midZ = (bay[0] + bay[1]) / 2; // -11, -3, +5, +13
            boolean groundIsPassage = (midZ == 5 || midZ == -11);

            // Ground-Tier Alcove lighting & golden crystal shrine backing
            placeHangingChainLantern(level, chunkBox, sign * 15, 6, 4, midZ);
            if (!groundIsPassage) {
                setRel(level, chunkBox, sign * 18, 1, midZ, aureate);
                setRel(level, chunkBox, sign * 18, 2, midZ, goldCrystal);
                setRel(level, chunkBox, sign * 18, 3, midZ, aureate);
                setRelNoShapeUpdate(level, chunkBox, sign * 17, 2, midZ,
                        Biome27FeatureHelper.goldVeinedAegisCluster(inwardToNave));
            }

            // Second-Story Tier Alcove lighting (exact Option B two-story glowing wall alcoves!)
            placeHangingChainLantern(level, chunkBox, sign * 15, 15, 12, midZ);
            setRel(level, chunkBox, sign * 18, 9, midZ, aureate);
            setRel(level, chunkBox, sign * 18, 10, midZ, goldCrystal);
            setRel(level, chunkBox, sign * 18, 11, midZ, aureate);
            setRelNoShapeUpdate(level, chunkBox, sign * 17, 10, midZ - 1,
                    Biome27FeatureHelper.goldVeinedAegisCluster(inwardToNave));
            setRelNoShapeUpdate(level, chunkBox, sign * 17, 10, midZ + 1,
                    Biome27FeatureHelper.goldVeinedAegisCluster(inwardToNave));
        }

        // 4. Loot Chest #1 (Cache) in West Upper North Alcove (-17, 8, -11) + Kintsugi crystal shrine on East
        if (westSide) {
            setRel(level, chunkBox, -17, 8, -12, aureate);
            setRel(level, chunkBox, -17, 8, -10, aureate);
            placeLootChest(level, chunkBox, random, -17, 8, -11, Direction.EAST, ModStructures.GOLDEN_BASTION_CACHE_LOOT);
        } else {
            setRel(level, chunkBox, 17, 8, -11, kintsugiSapphireBlock());
            setRelNoShapeUpdate(level, chunkBox, 17, 9, -11, Biome27FeatureHelper.goldVeinedAegisCluster(Direction.UP));
        }
    }

    // =========================================================================
    // ROOMS 6 & 8: WEST & EAST BASTION GUARD CHAMBERS + SPAWNERS #2 (Breeze) & #3 (Skeleton)
    // =========================================================================
    private void buildSideGuardChamber(
            WorldGenLevel level,
            BoundingBox chunkBox,
            RandomSource random,
            boolean westSide
    ) {
        int xMin = westSide ? -31 : 20;
        int xMax = westSide ? -20 : 30;
        int naveSideX = westSide ? -20 : 20;
        int geodeSideX = westSide ? -31 : 30;
        int centerX = -25 * (westSide ? 1 : -1); // -25 on West, +25 on East

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState aegis = Biome27FeatureHelper.aegisPlatedStone();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState goldBlock = Blocks.GOLD_BLOCK.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState pillarY = quartzPillar(Direction.Axis.Y);

        for (int dx = xMin; dx <= xMax; dx++) {
            for (int dz = -1; dz <= 11; dz++) {
                setRel(level, chunkBox, dx, -3, dz, calcite);
                setRel(level, chunkBox, dx, -2, dz, aegis);

                // Flanking recessed golden water troughs along dz = 1 and dz = 9 (away from central walkway dz = 3..7)
                boolean sideWater = (dz == 1 || dz == 9) && dx > xMin + 1 && dx < xMax - 1;
                if (sideWater) {
                    setRel(level, chunkBox, dx, -1, dz, ((dx + dz) & 1) == 0 ? goldBlock : aureate);
                    setRel(level, chunkBox, dx, 0, dz, water);
                } else {
                    setRel(level, chunkBox, dx, -1, dz, aegis);
                    setRel(level, chunkBox, dx, 0, dz, (dz == 5 || dx == centerX) ? aureate : bastionFloor(dx, dz));
                }

                boolean eastWestArch = (dx == naveSideX || dx == geodeSideX) && isBayArchOpen(dz, 1, 1, 5);
                for (int dy = 1; dy <= 10; dy++) {
                    boolean boundary = (dx == xMin || dx == xMax || dz == -1 || dz == 11 || dy == 10);
                    if ((dx == naveSideX || dx == geodeSideX) && isBayArchOpen(dz, dy, 1, 6)) {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    } else if (boundary) {
                        setRel(level, chunkBox, dx, dy, dz, (dy == 9 && (dz == 0 || dz == 10)) ? aureate : bastionMasonry(dx, dy, dz));
                    } else {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    }
                }
                if (eastWestArch) {
                    setRel(level, chunkBox, dx, 0, dz, dz == 5 ? aureate : aegis);
                }
            }
        }

        // Four corner fluted pillars
        for (int px : new int[]{xMin + 2, xMax - 2}) {
            for (int pz : new int[]{1, 9}) {
                for (int dy = 1; dy <= 9; dy++) {
                    setRel(level, chunkBox, px, dy, pz, (dy == 1 || dy == 9) ? aureate : pillarY);
                }
            }
        }

        // Spawner #2 (Breeze in West Guard Chamber) & Spawner #3 (Skeleton in East Guard Chamber)
        setRel(level, chunkBox, centerX, 0, 5, Biome27FeatureHelper.goldVeinedAegisCrystal());
        placeSpawner(level, chunkBox, random, centerX, 1, 5, westSide ? EntityType.BREEZE : EntityType.SKELETON);
        placeHangingChainLantern(level, chunkBox, centerX, 9, 6, 5);
    }

    // =========================================================================
    // ROOMS 7 & 9: WEST & EAST SAPPHIRE-AND-GOLD CRYSTAL GEODE GALLERIES + CHESTS #2 & #3
    // =========================================================================
    private void buildCrystalGeodeGallery(
            WorldGenLevel level,
            BoundingBox chunkBox,
            RandomSource random,
            boolean westSide
    ) {
        int xMin = westSide ? -46 : 31;
        int xMax = westSide ? -32 : 45;
        int doorX = westSide ? -32 : 31;
        int centerX = westSide ? -39 : 38;
        int chestX = westSide ? -41 : 40;
        Direction chestFacing = westSide ? Direction.EAST : Direction.WEST;

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState aegis = Biome27FeatureHelper.aegisPlatedStone();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState goldCrystal = Biome27FeatureHelper.goldVeinedAegisCrystal();
        BlockState sapphireBlock = kintsugiSapphireBlock();
        BlockState sapphireOre = Biome27FeatureHelper.kintsugiSapphireOre();
        BlockState rawGold = Blocks.RAW_GOLD_BLOCK.defaultBlockState();
        BlockState goldBlock = Blocks.GOLD_BLOCK.defaultBlockState();
        BlockState springStone = Biome27FeatureHelper.vitaeSpringStone();
        BlockState water = Blocks.WATER.defaultBlockState();

        // 1. Sculpted Domed Crystal Geode Shell & Glowing Ring Channel (dz = -3..13, dy = -4..13)
        for (int dx = xMin; dx <= xMax; dx++) {
            for (int dz = -3; dz <= 13; dz++) {
                double rx = (dx - centerX) / 7.2D;
                double rz = (dz - 5.0D) / 8.0D;
                double horizSq = rx * rx + rz * rz;

                setRel(level, chunkBox, dx, -4, dz, calcite);
                setRel(level, chunkBox, dx, -3, dz, aegis);
                setRel(level, chunkBox, dx, -2, dz, aegis);

                // Circular glowing golden water ring around the crystal plinth (leave East-West walkway dz = 4..6 dry!)
                boolean dryBridge = (dz >= 4 && dz <= 6) && ((westSide && dx >= chestX) || (!westSide && dx <= chestX));
                boolean ringWater = !dryBridge && horizSq >= 0.16D && horizSq <= 0.42D;
                if (ringWater) {
                    BlockState bed = (((dx + dz) % 3 == 0) ? goldBlock : (((dx + dz) & 1) == 0 ? goldCrystal : springStone));
                    setRel(level, chunkBox, dx, -1, dz, bed);
                    setRel(level, chunkBox, dx, 0, dz, water);
                } else {
                    setRel(level, chunkBox, dx, -1, dz, aegis);
                    BlockState floor = (horizSq < 0.16D) ? aureate
                            : ((((dx * 5 + dz * 7) % 6 == 0) ? goldCrystal : bastionFloor(dx, dz)));
                    setRel(level, chunkBox, dx, 0, dz, floor);
                }

                for (int dy = 1; dy <= 13; dy++) {
                    double ry = (dy - 4.0D) / 8.5D;
                    double domeDist = horizSq + ry * ry;
                    boolean entryPortal = (dx == doorX || Math.abs(dx - doorX) <= 2) && isBayArchOpen(dz, dy, 1, 6);

                    if (entryPortal && ((westSide && dx >= centerX + 3) || (!westSide && dx <= centerX - 3))) {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    } else if (dx == xMin || dx == xMax || dz == -3 || dz == 13 || dy == 13 || domeDist >= 0.92D) {
                        // Geode outer armor & inner crystalline crust
                        BlockState shell;
                        if (domeDist < 1.15D) {
                            int h = Math.floorMod(dx * 13 + dy * 19 + dz * 7, 14);
                            if (h <= 4) {
                                shell = goldCrystal;
                            } else if (h <= 7) {
                                shell = aureate;
                            } else if (h <= 9) {
                                shell = sapphireOre;
                            } else if (h == 10) {
                                shell = sapphireBlock;
                            } else if (h == 11) {
                                shell = rawGold;
                            } else {
                                shell = calcite;
                            }
                        } else {
                            shell = bastionMasonry(dx, dy, dz);
                        }
                        setRel(level, chunkBox, dx, dy, dz, shell);
                    } else {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    }
                }
            }
        }

        // 2. Central Raised Kintsugi & Gold-Veined Aegis Plinth + Loot Chest (#2 West / #3 East)
        for (int ox = -1; ox <= 1; ox++) {
            for (int oz = -1; oz <= 1; oz++) {
                BlockState dais = (ox == 0 && oz == 0) ? sapphireBlock : aureate;
                setRel(level, chunkBox, chestX + ox, 1, 5 + oz, dais);
            }
        }
        // Step up onto plinth facing doorway
        int stepX = westSide ? chestX + 2 : chestX - 2;
        setRel(level, chunkBox, stepX, 1, 5, paleStair(chestFacing.getOpposite(), Half.BOTTOM));
        placeLootChest(level, chunkBox, random, chestX, 2, 5, chestFacing, ModStructures.GOLDEN_BASTION_CACHE_LOOT);

        // Towering crystal spire behind the chest plinth
        int spireX = westSide ? chestX - 2 : chestX + 2;
        for (int dy = 1; dy <= 7; dy++) {
            setRel(level, chunkBox, spireX, dy, 5, (dy % 2 == 0) ? sapphireBlock : goldCrystal);
        }
        setRelNoShapeUpdate(level, chunkBox, spireX, 8, 5, Biome27FeatureHelper.goldVeinedAegisCluster(Direction.UP));

        // Sprouting Gold-Veined Aegis Clusters from floor & dome ceiling + Hanging Lantern
        placeHangingChainLantern(level, chunkBox, centerX, 11, 8, 5);
        for (int[] c : new int[][]{{-3, 1}, {-3, 9}, {2, 0}, {2, 10}}) {
            setRel(level, chunkBox, centerX + c[0], 1, c[1], goldCrystal);
            setRelNoShapeUpdate(level, chunkBox, centerX + c[0], 2, c[1],
                    Biome27FeatureHelper.goldVeinedAegisCluster(Direction.UP));
        }
        setRelNoShapeUpdate(level, chunkBox, centerX - 2, 10, 3, Biome27FeatureHelper.goldVeinedAegisCluster(Direction.DOWN));
        setRelNoShapeUpdate(level, chunkBox, centerX + 2, 10, 7, Biome27FeatureHelper.goldVeinedAegisCluster(Direction.DOWN));
    }

    // =========================================================================
    // ROOM 10: WARM VITAE CISTERN ROTUNDA + CHEST #4 (dx = 20..36, dy = -5..12, dz = -19..-4)
    // =========================================================================
    private void buildVitaeCisternRotunda(WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        final int cx = 28;
        final int cz = -11;

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState aegis = Biome27FeatureHelper.aegisPlatedStone();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState springStone = Biome27FeatureHelper.vitaeSpringStone();
        BlockState goldCrystal = Biome27FeatureHelper.goldVeinedAegisCrystal();
        BlockState goldBlock = Blocks.GOLD_BLOCK.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState pillarY = quartzPillar(Direction.Axis.Y);

        // 1. Domed Rotunda Shell & Central Steaming Vitae Healing Basin
        for (int dx = 20; dx <= 36; dx++) {
            for (int dz = -19; dz <= -4; dz++) {
                double distSq = (dx - cx) * (dx - cx) + (dz - cz + 0.5D) * (dz - cz + 0.5D);

                setRel(level, chunkBox, dx, -5, dz, calcite);
                setRel(level, chunkBox, dx, -4, dz, aegis);
                setRel(level, chunkBox, dx, -3, dz, aegis);

                if (distSq <= 11.5D) {
                    // Warm 2-deep Vitae Spring cistern basin (water at dy = -1..0, glowing spring/gold floor at dy = -2)
                    BlockState poolFloor = (distSq <= 2.5D) ? goldBlock
                            : ((((dx + dz) & 1) == 0) ? springStone : goldCrystal);
                    setRel(level, chunkBox, dx, -2, dz, poolFloor);
                    setRel(level, chunkBox, dx, -1, dz, water);
                    setRel(level, chunkBox, dx, 0, dz, water);
                } else {
                    setRel(level, chunkBox, dx, -2, dz, aegis);
                    setRel(level, chunkBox, dx, -1, dz, springStone);
                    BlockState rim = (distSq <= 18.5D) ? aureate : bastionFloor(dx, dz);
                    setRel(level, chunkBox, dx, 0, dz, rim);
                }

                for (int dy = 1; dy <= 12; dy++) {
                    double domeR = 8.2D - Math.max(0.0D, (dy - 6.0D) * 0.85D);
                    boolean westEntry = (dx <= 22 && dz >= -13 && dz <= -9 && isBayArchOpen(dz, dy, 1, 5));

                    if (westEntry) {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    } else if (dx == 20 || dx == 36 || dz == -19 || dz == -4 || dy == 12 || distSq >= domeR * domeR) {
                        BlockState dome = (dy >= 10 && distSq <= 12.0D) ? aureate : bastionMasonry(dx, dy, dz);
                        setRel(level, chunkBox, dx, dy, dz, dome);
                    } else {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    }
                }
            }
        }

        // Central glowing Vitae Crystal fountain column rising from the warm cistern
        setRel(level, chunkBox, cx, -1, cz, goldBlock);
        setRel(level, chunkBox, cx, 0, cz, aureate);
        setRel(level, chunkBox, cx, 1, cz, goldCrystal);
        setRelNoShapeUpdate(level, chunkBox, cx, 2, cz, Biome27FeatureHelper.goldVeinedAegisCluster(Direction.UP));

        // Ring of 4 Diagonal Fluted Rotunda Columns + 4 Lush Vitae Orchid & Aegis Rose Planters
        for (int[] sign : new int[][]{{-1, -1}, {1, -1}, {-1, 1}, {1, 1}}) {
            int px = cx + sign[0] * 5;
            int pz = cz + sign[1] * 5;
            for (int dy = 1; dy <= 8; dy++) {
                setRel(level, chunkBox, px, dy, pz, (dy == 1 || dy == 8) ? aureate : pillarY);
            }

            // Warm subterranean moss planter nourished by the Vitae spring & Luminous Crag Lantern
            int fx = cx + sign[0] * 4;
            int fz = cz + sign[1] * 4;
            setRel(level, chunkBox, fx, 0, fz, Blocks.MOSS_BLOCK.defaultBlockState());
            if ((sign[0] + sign[1]) == 0) {
                placeDoubleBloom(level, chunkBox, fx, 1, fz, Biome27FeatureHelper.tallVitaeOrchidBlock());
            } else {
                setRelNoShapeUpdate(level, chunkBox, fx, 1, fz, Biome27FeatureHelper.aegisRose());
            }
        }

        // Oculus Iron-Chain Chandelier + Loot Chest #4 (Cache) on gilded sanctuary pedestal at (34, 1, -11)
        placeHangingChainLantern(level, chunkBox, cx, 11, 7, cz);
        setRel(level, chunkBox, 34, 1, -12, aureate);
        setRel(level, chunkBox, 34, 1, -10, aureate);
        setRelAndTick(level, chunkBox, 34, 2, -12, Biome27FeatureHelper.luminousCragLantern(false), 40);
        placeLootChest(level, chunkBox, random, 34, 1, -11, Direction.WEST, ModStructures.GOLDEN_BASTION_CACHE_LOOT);
    }

    // =========================================================================
    // ROOM 11: WEST LANTERN & MIRROR-SPRING CLOISTER (dx = -35..-20, dy = -4..11, dz = -19..-4)
    // =========================================================================
    private void buildWestLanternCloister(WorldGenLevel level, BoundingBox chunkBox) {
        final int cx = -27;
        final int cz = -11;

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState aegis = Biome27FeatureHelper.aegisPlatedStone();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState goldCrystal = Biome27FeatureHelper.goldVeinedAegisCrystal();
        BlockState goldBlock = Blocks.GOLD_BLOCK.defaultBlockState();
        BlockState springStone = Biome27FeatureHelper.vitaeSpringStone();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState pillarY = quartzPillar(Direction.Axis.Y);

        for (int dx = -35; dx <= -20; dx++) {
            for (int dz = -19; dz <= -4; dz++) {
                setRel(level, chunkBox, dx, -4, dz, calcite);
                setRel(level, chunkBox, dx, -3, dz, aegis);
                setRel(level, chunkBox, dx, -2, dz, aegis);

                boolean mirrorPool = Math.abs(dx - cx) <= 3 && Math.abs(dz - cz) <= 3
                        && !(dx == cx && dz == cz);
                if (mirrorPool) {
                    setRel(level, chunkBox, dx, -1, dz, ((dx + dz) & 1) == 0 ? goldBlock : springStone);
                    setRel(level, chunkBox, dx, 0, dz, water);
                } else {
                    setRel(level, chunkBox, dx, -1, dz, aegis);
                    boolean poolRim = Math.abs(dx - cx) <= 4 && Math.abs(dz - cz) <= 4;
                    setRel(level, chunkBox, dx, 0, dz, poolRim ? aureate : bastionFloor(dx, dz));
                }

                boolean eastDoor = (dx == -20 && isBayArchOpen(dz, 1, 1, 5));
                for (int dy = 1; dy <= 11; dy++) {
                    boolean boundary = (dx == -35 || dx == -20 || dz == -19 || dz == -4 || dy == 11);
                    if (dx == -20 && isBayArchOpen(dz, dy, 1, 5)) {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    } else if (boundary) {
                        setRel(level, chunkBox, dx, dy, dz, (dy == 10 && Math.abs(dx - cx) <= 3) ? aureate : bastionMasonry(dx, dy, dz));
                    } else {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    }
                }
                if (eastDoor) {
                    setRel(level, chunkBox, dx, 0, dz, dz == -11 ? aureate : aegis);
                }
            }
        }

        // Cloister arcade pillars & central Kintsugi-and-Aegis obelisk
        for (int ox : new int[]{-4, 4}) {
            for (int oz : new int[]{-4, 4}) {
                for (int dy = 1; dy <= 9; dy++) {
                    setRel(level, chunkBox, cx + ox, dy, cz + oz, (dy == 1 || dy == 9) ? aureate : pillarY);
                }
            }
        }
        setRel(level, chunkBox, cx, 0, cz, aureate);
        setRel(level, chunkBox, cx, 1, cz, goldCrystal);
        setRel(level, chunkBox, cx, 2, cz, kintsugiSapphireBlock());
        setRel(level, chunkBox, cx, 3, cz, goldCrystal);
        setRelNoShapeUpdate(level, chunkBox, cx, 4, cz, Biome27FeatureHelper.goldVeinedAegisCluster(Direction.UP));

        placeHangingChainLantern(level, chunkBox, cx - 2, 10, 7, cz - 2);
        placeHangingChainLantern(level, chunkBox, cx + 2, 10, 7, cz - 2);
        placeHangingChainLantern(level, chunkBox, cx - 2, 10, 7, cz + 2);
        placeHangingChainLantern(level, chunkBox, cx + 2, 10, 7, cz + 2);
    }

    // =========================================================================
    // ROOM 12: TREASURY VANGUARD HALL + SPAWNER #4 (Vindicator) + OPEN TREASURY ARCH
    // (dx = -12..12, dy = -4..17, dz = -42..-19)
    // =========================================================================
    private void buildTreasuryVanguardHall(WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState aegis = Biome27FeatureHelper.aegisPlatedStone();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState goldBlock = Blocks.GOLD_BLOCK.defaultBlockState();
        BlockState springStone = Biome27FeatureHelper.vitaeSpringStone();
        BlockState goldCrystal = Biome27FeatureHelper.goldVeinedAegisCrystal();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState stairNorth = paleStair(Direction.NORTH, Half.BOTTOM);

        for (int dz = -42; dz <= -19; dz++) {
            boolean raisedTerrace = (dz <= -36);
            int floorY = raisedTerrace ? 2 : 0;

            for (int dx = -12; dx <= 12; dx++) {
                int ax = Math.abs(dx);

                // Solid subfloor
                for (int sy = -4; sy < floorY; sy++) {
                    setRel(level, chunkBox, dx, sy, dz, sy == floorY - 1 ? aegis : calcite);
                }

                // Continuation of the Grand Nave's twin golden floor water channels (dx = ±4, dz = -33..-19)
                boolean waterChannel = (!raisedTerrace && dz >= -33 && ax == 4);
                if (waterChannel) {
                    setRel(level, chunkBox, dx, -1, dz, ((dz & 1) == 0) ? goldBlock : springStone);
                    setRel(level, chunkBox, dx, 0, dz, water);
                } else if (dz == -34 && ax <= 5) {
                    // Step 1 rising North toward the dy = 2 Honour-Guard terrace
                    setRel(level, chunkBox, dx, 0, dz, aegis);
                    setRel(level, chunkBox, dx, 1, dz, ax == 5 ? aureate : stairNorth);
                } else if (dz == -35 && ax <= 5) {
                    // Step 2 rising North onto the dy = 2 Honour-Guard terrace
                    setRel(level, chunkBox, dx, 0, dz, aegis);
                    setRel(level, chunkBox, dx, 1, dz, aegis);
                    setRel(level, chunkBox, dx, 2, dz, ax == 5 ? aureate : stairNorth);
                } else {
                    BlockState floor = (ax <= 1 || ax == 5) ? aureate : bastionFloor(dx, dz);
                    setRel(level, chunkBox, dx, floorY, dz, floor);
                }

                int startAirY = (dz == -34 && ax <= 5) ? 2 : ((dz == -35 && ax <= 5) ? 3 : floorY + 1);
                for (int dy = startAirY; dy <= 17; dy++) {
                    int vaultWallX = (dy <= 12) ? 12 : Math.max(3, 12 - (dy - 12));

                    if (dz == -19) {
                        // Matching South Triumphal Arch from Grand Bastion Nave
                        if (isPointedArchOpen(ax, dy, 0, 5, 13)) {
                            setRel(level, chunkBox, dx, dy, dz, air);
                        } else {
                            setRel(level, chunkBox, dx, dy, dz, (ax == 6 && dy <= 13) ? aureate : bastionMasonry(dx, dy, dz));
                        }
                    } else if (dz == -42) {
                        // GRAND WIDE-OPEN STEPPED STONE ARCHWAY into the Aureate Bastion Treasury
                        // (Strictly 0 portcullises, 0 iron bars, 0 keys, 0 locks!)
                        if (isPointedArchOpen(ax, dy, 2, 4, 13)) {
                            setRel(level, chunkBox, dx, dy, dz, air);
                        } else {
                            BlockState portalFrame = (ax == 5 && dy <= 13) || (dy == 14 && ax <= 3)
                                    ? aureate
                                    : ((ax <= 2 && dy == 15) ? goldCrystal : bastionMasonry(dx, dy, dz));
                            setRel(level, chunkBox, dx, dy, dz, portalFrame);
                        }
                    } else if (dy == 17 || ax >= vaultWallX) {
                        // Recessed 2-tier lit wall niches along dx = ±11 at dz = -29..-25
                        boolean sideNiche = (ax == 11 && dz >= -29 && dz <= -25 && ((dy >= 2 && dy <= 5) || (dy >= 8 && dy <= 11)));
                        setRel(level, chunkBox, dx, dy, dz, sideNiche ? air : bastionMasonry(dx, dy, dz));
                    } else {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    }
                }
            }
        }

        // Four Monumental Fluted Vanguard Columns
        for (int colZ : new int[]{-24, -33}) {
            for (int sx : new int[]{-1, 1}) {
                buildFlutedBastionColumn(level, chunkBox, sx * 7, 1, 14, colZ);
            }
        }

        // Two-tier lit wall niche lanterns at dz = -27
        for (int sx : new int[]{-1, 1}) {
            placeHangingChainLantern(level, chunkBox, sx * 11, 5, 4, -27);
            placeHangingChainLantern(level, chunkBox, sx * 11, 11, 10, -27);
        }

        // Honour-Guard Spawner #4 (Vindicator) on gilded arena plinth + Chandeliers + Standing Portal Lanterns
        setRel(level, chunkBox, 0, 0, -27, goldCrystal);
        placeSpawner(level, chunkBox, random, 0, 1, -27, EntityType.VINDICATOR);
        placeHangingChainLantern(level, chunkBox, 0, 16, 11, -24);
        placeHangingChainLantern(level, chunkBox, 0, 16, 11, -38);

        setRel(level, chunkBox, -5, 3, -40, aureate);
        setRelAndTick(level, chunkBox, -5, 4, -40, Biome27FeatureHelper.luminousCragLantern(false), 40);
        setRel(level, chunkBox, 5, 3, -40, aureate);
        setRelAndTick(level, chunkBox, 5, 4, -40, Biome27FeatureHelper.luminousCragLantern(false), 40);
    }

    // =========================================================================
    // ROOM 13: OPEN-ARCHED AUREATE BASTION TREASURY + CHESTS #5 & #6
    // (dx = -15..15, dy = -4..19, dz = -68..-43)
    // =========================================================================
    private void buildAureateBastionTreasury(WorldGenLevel level, BoundingBox chunkBox, RandomSource random) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState aegis = Biome27FeatureHelper.aegisPlatedStone();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState goldCrystal = Biome27FeatureHelper.goldVeinedAegisCrystal();
        BlockState sapphireBlock = kintsugiSapphireBlock();
        BlockState goldBlock = Blocks.GOLD_BLOCK.defaultBlockState();
        BlockState springStone = Biome27FeatureHelper.vitaeSpringStone();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState stairNorth = paleStair(Direction.NORTH, Half.BOTTOM);

        // 1. Vaulted 31 x 26 Treasury Shell, Recessed Golden Water Channels & Floor (floor dy = 2, vault crown dy = 19)
        for (int dz = -68; dz <= -43; dz++) {
            boolean vaultRib = (dz == -48 || dz == -55 || dz == -62);
            for (int dx = -15; dx <= 15; dx++) {
                int ax = Math.abs(dx);

                for (int sy = -4; sy <= 1; sy++) {
                    setRel(level, chunkBox, dx, sy, dz, sy == 1 ? aegis : calcite);
                }

                // Glowing recessed golden water moat framing the central aisle & treasury dais
                boolean moatSide = (ax == 7 && dz >= -64 && dz <= -46);
                boolean moatFront = (dz == -53 && ax >= 3 && ax <= 7);
                boolean moatBack = (dz == -65 && ax <= 7);
                boolean isGoldenChannel = moatSide || moatFront || moatBack;

                if (isGoldenChannel) {
                    BlockState bed = (((dx + dz) % 3 == 0) ? goldBlock
                            : (((dx + dz) & 1) == 0 ? aureate : springStone));
                    setRel(level, chunkBox, dx, 1, dz, bed);
                    setRel(level, chunkBox, dx, 2, dz, water);
                } else {
                    BlockState floor = (ax <= 2 || ax == 6 || ax == 8) ? aureate : bastionFloor(dx, dz);
                    setRel(level, chunkBox, dx, 2, dz, floor);
                }

                for (int dy = 3; dy <= 19; dy++) {
                    int vaultWallX = (dy <= 13) ? 15 : Math.max(3, 15 - (dy - 13));

                    if (dz == -43) {
                        // Matching Wide-Open Stepped Stone Archway from Vanguard Hall (0 portcullises, 0 keys!)
                        if (isPointedArchOpen(ax, dy, 2, 4, 13)) {
                            setRel(level, chunkBox, dx, dy, dz, air);
                        } else {
                            setRel(level, chunkBox, dx, dy, dz,
                                    (ax == 5 && dy <= 13) ? aureate : bastionMasonry(dx, dy, dz));
                        }
                    } else if (dz == -68 || dy == 19 || ax >= vaultWallX) {
                        BlockState vault = (vaultRib || (dy >= 18 && ax <= 3))
                                ? aureate
                                : bastionMasonry(dx, dy, dz);
                        setRel(level, chunkBox, dx, dy, dz, vault);
                    } else if (vaultRib && dy >= 15 && ax == vaultWallX - 1) {
                        setRel(level, chunkBox, dx, dy, dz, aureate);
                    } else {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    }
                }
            }
        }

        // 2. Six Towering Fluted Treasury Columns (dx = ±10, dz = -48, -55, -62)
        for (int colZ : new int[]{-48, -55, -62}) {
            for (int sx : new int[]{-1, 1}) {
                buildFlutedBastionColumn(level, chunkBox, sx * 10, 3, 16, colZ);
            }
        }

        // 3. Grand Raised Aureate & Kintsugi Treasury Dais (dx = -5..5, dz = -63..-58, top dy = 4)
        //    with wide ceremonial stairs at dz = -56 (dy = 3) and dz = -57 (dy = 4)
        for (int dx = -3; dx <= 3; dx++) {
            setRel(level, chunkBox, dx, 3, -56, Math.abs(dx) == 3 ? aureate : stairNorth);
            setRel(level, chunkBox, dx, 3, -57, aegis);
            setRel(level, chunkBox, dx, 4, -57, Math.abs(dx) == 3 ? aureate : stairNorth);
        }
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -63; dz <= -58; dz++) {
                setRel(level, chunkBox, dx, 3, dz, aegis);
                int ax = Math.abs(dx);
                BlockState daisTop;
                if (dx == 0 && dz == -61) {
                    daisTop = sapphireBlock;
                } else if ((ax == 3 && dz == -61) || (ax <= 1 && dz == -60)) {
                    daisTop = goldBlock;
                } else if (ax == 5 || dz == -63 || dz == -58) {
                    daisTop = aureate;
                } else {
                    daisTop = goldCrystal;
                }
                setRel(level, chunkBox, dx, 4, dz, daisTop);
            }
        }

        // 4. Sculpted Sunburst Crystal Crest behind the Dais (dz = -64, dy = 5..13)
        for (int dx = -4; dx <= 4; dx++) {
            int ax = Math.abs(dx);
            int crestTop = 13 - ax;
            for (int dy = 5; dy <= crestTop; dy++) {
                BlockState crest = (ax == 0 && (dy == 8 || dy == 10)) ? sapphireBlock
                        : (((dy + ax) % 2 == 0) ? goldCrystal : aureate);
                setRel(level, chunkBox, dx, dy, -64, crest);
            }
            setRelNoShapeUpdate(level, chunkBox, dx, crestTop + 1, -64,
                    Biome27FeatureHelper.goldVeinedAegisCluster(Direction.UP));
        }

        // 5. Two Grand Treasury Loot Chests (#5 West & #6 East) populated from GOLDEN_BASTION_TREASURY_LOOT!
        placeLootChest(level, chunkBox, random, -3, 5, -61, Direction.SOUTH, ModStructures.GOLDEN_BASTION_TREASURY_LOOT);
        placeLootChest(level, chunkBox, random, 3, 5, -61, Direction.SOUTH, ModStructures.GOLDEN_BASTION_TREASURY_LOOT);

        // Flanking standing Luminous Crag Lanterns on the dais + 5 Iron-Chain Chandeliers overhead
        setRel(level, chunkBox, -5, 5, -59, aureate);
        setRelAndTick(level, chunkBox, -5, 6, -59, Biome27FeatureHelper.luminousCragLantern(false), 40);
        setRel(level, chunkBox, 5, 5, -59, aureate);
        setRelAndTick(level, chunkBox, 5, 6, -59, Biome27FeatureHelper.luminousCragLantern(false), 40);

        placeHangingChainLantern(level, chunkBox, 0, 18, 12, -49);
        placeHangingChainLantern(level, chunkBox, 0, 18, 12, -56);
        placeHangingChainLantern(level, chunkBox, 0, 18, 13, -61);
        placeHangingChainLantern(level, chunkBox, -6, 17, 12, -55);
        placeHangingChainLantern(level, chunkBox, 6, 17, 12, -55);
    }

    // =========================================================================
    // SHARED ARCHITECTURAL & BLOCK PLACEMENT HELPERS
    // =========================================================================
    private static boolean isInsideAlcoveBay(int dz) {
        for (int[] bay : ALCOVE_BAYS) {
            if (dz >= bay[0] && dz <= bay[1]) {
                return true;
            }
        }
        return false;
    }

    private static boolean isBayArchOpen(int dz, int dy, int minOpenDy, int maxOpenDy) {
        if (dy < minOpenDy || dy > maxOpenDy) {
            return false;
        }
        for (int[] bay : ALCOVE_BAYS) {
            if (dz >= bay[0] && dz <= bay[1]) {
                int distFromMid = Math.abs(dz - (bay[0] + bay[1]) / 2);
                if (dy == maxOpenDy) {
                    return distFromMid <= 1;
                }
                return distFromMid <= 2;
            }
        }
        return false;
    }

    private static boolean isPointedArchOpen(int absDx, int dy, int floorDy, int halfSpan, int crownDy) {
        if (dy <= floorDy || dy > crownDy || absDx > halfSpan) {
            return false;
        }
        int springDy = crownDy - 3;
        if (dy <= springDy) {
            return true;
        }
        int allowedHalfWidth = Math.max(1, halfSpan - (dy - springDy));
        return absDx <= allowedHalfWidth;
    }

    private static BlockState bastionMasonry(int dx, int dy, int dz) {
        int h = Math.floorMod(dx * 17 + dy * 31 + dz * 13, 12);
        if (h <= 4) {
            return Biome27FeatureHelper.aegisPlatedStone();
        }
        if (h <= 8) {
            return Blocks.CALCITE.defaultBlockState();
        }
        if (h <= 10) {
            return Biome27FeatureHelper.aureateCalcite();
        }
        return Blocks.POLISHED_DIORITE.defaultBlockState();
    }

    private static BlockState bastionFloor(int dx, int dz) {
        if (((dx + dz) & 1) == 0) {
            return Biome27FeatureHelper.aegisPlatedStone();
        }
        return (Math.floorMod(dx * 3 + dz * 5, 4) == 0)
                ? Biome27FeatureHelper.aureateCalcite()
                : Blocks.CALCITE.defaultBlockState();
    }

    private static BlockState kintsugiSapphireBlock() {
        return Biome27FeatureHelper.resolveBlock(KINTSUGI_SAPPHIRE_BLOCK_ID, Blocks.LAPIS_BLOCK).defaultBlockState();
    }

    private static BlockState verticalIronChain() {
        Block chain = BuiltInRegistries.BLOCK.getOptional(IRON_CHAIN_ID).orElse(Blocks.IRON_BARS);
        BlockState st = chain.defaultBlockState();
        if (st.hasProperty(RotatedPillarBlock.AXIS)) {
            st = st.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    private static BlockState quartzPillar(Direction.Axis axis) {
        return Blocks.QUARTZ_PILLAR.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    private static BlockState paleStair(Direction facing, Half half) {
        return Blocks.SMOOTH_QUARTZ_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, half)
                .setValue(StairBlock.WATERLOGGED, false);
    }

    private static BlockState paleSlab(SlabType type) {
        return Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState()
                .setValue(SlabBlock.TYPE, type)
                .setValue(SlabBlock.WATERLOGGED, false);
    }

    private void placeHangingChainLantern(
            WorldGenLevel level,
            BoundingBox chunkBox,
            int dx,
            int topChainDy,
            int lanternDy,
            int dz
    ) {
        BlockState chain = verticalIronChain();
        for (int dy = topChainDy; dy > lanternDy; dy--) {
            setRelNoShapeUpdate(level, chunkBox, dx, dy, dz, chain);
        }
        setRelAndTick(level, chunkBox, dx, lanternDy, dz, Biome27FeatureHelper.luminousCragLantern(true), 40);
    }

    private void placeDoubleBloom(WorldGenLevel level, BoundingBox chunkBox, int dx, int lowerDy, int dz, Block plant) {
        BlockState base = plant.defaultBlockState();
        if (!base.hasProperty(DoublePlantBlock.HALF)) {
            setRelNoShapeUpdate(level, chunkBox, dx, lowerDy, dz, base);
            return;
        }
        setRelNoShapeUpdate(level, chunkBox, dx, lowerDy, dz, base.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER));
        setRelNoShapeUpdate(level, chunkBox, dx, lowerDy + 1, dz, base.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
    }

    private void fillCliffPlinthDown(
            WorldGenLevel level,
            BoundingBox chunkBox,
            int dx,
            int startDy,
            int dz,
            BlockState calcite,
            BlockState aegis,
            BlockState aureate
    ) {
        int wx = this.originX + dx;
        int wz = this.originZ + dz;
        if (wx < chunkBox.minX() || wx > chunkBox.maxX() || wz < chunkBox.minZ() || wz > chunkBox.maxZ()) {
            return;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int minFillY = Math.max(level.getMinY() + 2, this.baseY - 28);
        for (int wy = this.baseY + startDy - 1; wy >= minFillY; wy--) {
            cursor.set(wx, wy, wz);
            BlockState existing = level.getBlockState(cursor);
            if ((Biome27FeatureHelper.isNaturalCragGround(existing) && existing.getFluidState().isEmpty())
                    || existing.is(Blocks.BEDROCK)) {
                break;
            }
            BlockState fill = (Math.floorMod(wy, 5) == 0) ? aureate : (((dx + wy + dz) & 1) == 0 ? aegis : calcite);
            level.setBlock(cursor, fill, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private void placeSpawner(
            WorldGenLevel level,
            BoundingBox chunkBox,
            RandomSource random,
            int dx,
            int dy,
            int dz,
            EntityType<?> entityType
    ) {
        BlockPos pos = toWorld(dx, dy, dz);
        if (!this.boundingBox.isInside(pos) || !chunkBox.isInside(pos)) {
            return;
        }
        level.setBlock(pos, Blocks.SPAWNER.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof SpawnerBlockEntity spawner) {
            spawner.setEntityId(entityType, random);
        }
    }

    private void placeLootChest(
            WorldGenLevel level,
            BoundingBox chunkBox,
            RandomSource random,
            int dx,
            int dy,
            int dz,
            Direction facing,
            ResourceKey<LootTable> lootTable
    ) {
        BlockPos pos = toWorld(dx, dy, dz);
        if (!this.boundingBox.isInside(pos) || !chunkBox.isInside(pos)) {
            return;
        }
        BlockState chestState = Blocks.CHEST.defaultBlockState()
                .setValue(ChestBlock.FACING, facing)
                .setValue(ChestBlock.WATERLOGGED, false);
        level.setBlock(pos, chestState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        RandomizableContainer.setBlockEntityLootTable(level, random, pos, lootTable);
    }

    private BlockPos toWorld(int dx, int dy, int dz) {
        return new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
    }

    private void setRel(WorldGenLevel level, BoundingBox chunkBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = toWorld(dx, dy, dz);
        if (this.boundingBox.isInside(pos) && chunkBox.isInside(pos) && !level.getBlockState(pos).is(Blocks.BEDROCK)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private void setRelNoShapeUpdate(WorldGenLevel level, BoundingBox chunkBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = toWorld(dx, dy, dz);
        if (this.boundingBox.isInside(pos) && chunkBox.isInside(pos) && !level.getBlockState(pos).is(Blocks.BEDROCK)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private void setRelAndTick(
            WorldGenLevel level,
            BoundingBox chunkBox,
            int dx,
            int dy,
            int dz,
            BlockState state,
            int tickDelay
    ) {
        BlockPos pos = toWorld(dx, dy, dz);
        if (this.boundingBox.isInside(pos) && chunkBox.isInside(pos) && !level.getBlockState(pos).is(Blocks.BEDROCK)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            level.scheduleTick(pos, state.getBlock(), tickDelay);
        }
    }
}
