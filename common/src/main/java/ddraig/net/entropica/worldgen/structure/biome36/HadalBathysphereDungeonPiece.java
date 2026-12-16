package ddraig.net.entropica.worldgen.structure.biome36;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.block.entity.DilutedEssenceFluidBlockEntity;
import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModStructures;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.Optional;

/**
 * Integrated 18-Room Multi-Story Subterranean Citadel for Biome #36 ({@code 3.36 Cold Abyssal Chasm}):
 * {@code Integrated Hadal Bathysphere & Root-Panopticon Citadel} ({@code entropica:hadal_bathysphere_dungeon_piece}).
 *
 * <p>Fuses Bathysphere Lock-Vaults, a Petrified Stone-Pine Root-Vaulted Spore Citadel, and a Multi-Tier
 * Trench Panopticon wall-to-wall and floor-to-ceiling around a glowing central bioluminescent chasm inside
 * {@code dx = -44..+52}, {@code dy = -24..+16}, {@code dz = -26..+40} around subterranean {@code baseY ≈ -18}.</p>
 *
 * <p>Features {@code 18} strictly pairwise-disjoint {@link BoundingBox}es sharing flush walls &amp; ceilings,
 * {@code 100%} connected {@code barrow_pine_fence} balustrades, a glowing {@code Abyss Glass} tower cistern
 * holding {@code 27} blocks of live {@link EssenceType#ABYSS} {@code Diluted Essence Fluid}, a vertical
 * {@code Abyss Glass} dual bubble-column diving-bell elevator shaft, colossal calcified {@code Petrified Stone-Pine}
 * root arches, a cracked-slate false wall reliquary, a persistent {@code Glacial Hydra} / {@code Void Sea Serpent}
 * Leviathan Moon-Pool guardian, {@code 8} {@code barrow_pine_chest}s ({@code 5} Cache + {@code 3} Grand Sanctum),
 * and strictly {@code 0} outdoor lanterns.</p>
 */
public class HadalBathysphereDungeonPiece extends StructurePiece {

    public static final ResourceLocation PIECE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "hadal_bathysphere_dungeon_piece");

    public static final ResourceKey<LootTable> CACHE_LOOT_TABLE = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/hadal_bathysphere_dungeon_cache")
    );
    public static final ResourceKey<LootTable> SANCTUM_LOOT_TABLE = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/hadal_bathysphere_dungeon_sanctum")
    );

    private static final ResourceLocation ABYSS_GROT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "abyss_grot");
    private static final ResourceLocation GROT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "grot");
    private static final ResourceLocation CRYO_STALKER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cryo_stalker");
    private static final ResourceLocation OBSIDIAN_WENDIGO_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "obsidian_wendigo");
    private static final ResourceLocation BARROW_HOUND_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "barrow_hound");
    private static final ResourceLocation BARROW_WIGHT_GOLEM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "barrow_wight_golem");
    private static final ResourceLocation GLACIAL_HYDRA_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "glacial_hydra");
    private static final ResourceLocation VOID_SEA_SERPENT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_sea_serpent");

    /**
     * All 18 fused multi-story rooms inside {@code dx = -44..+52, dy = -24..+16, dz = -26..+40}.
     * Verified 100% strictly pairwise-disjoint ({@code !a.intersects(b)} for all {@code i != j})
     * with flush wall-to-wall and floor-to-ceiling shared boundaries.
     */
    public enum RoomType {
        // --- Upper Story (dy = 0..+16 — Wall-to-Wall Bathysphere Lock-Vaults + Root-Vaulted Spore Citadel) ---
        // 0: Far-West Blue Ice & Packed Ice sluice channel pouring chilled water East into the airlocks
        BLUE_ICE_SLUICE_LOCK(-44, 0, -10, -29, 10, 8),
        // 1: Three sequential flooded heavy-water airlock bays with Soul Sand bubble curtains & Barrow-Pine walkways
        FLOODED_BUBBLE_AIRLOCKS(-28, 0, -10, -10, 11, 8),
        // 2: Gabled Barrow Black-Pine & Deep-Sea Slate decompression hall + Cache Chest #1 + top of Bubble Shaft
        TIMBERED_DECOMPRESSION_HALL(-26, 0, 9, -10, 12, 24),
        // 3: Enclosed Deep-Sea Slate vault with glowing Abyss Glass tower tank (>=12 Abyss Diluted Essence Fluid) + Spawner #1 + Cache Chest #2
        ABYSS_ESSENCE_CISTERN_HALL(-26, 0, -26, -10, 12, -11),
        // 4: Grand octagonal Deep-Sea Slate rotunda crowned with ocean-teal Abyss Glass dome + calcified roots + Spawner #2
        BATHYSPHERE_ROTUNDA_DOME(-9, 0, -26, 9, 15, -9),
        // 5: Thick-walled roofed Deep-Sea Slate & Barrow-Pine viaduct gallery + Abyss Glass chasm viewports uniting West & East wings
        COVERED_CHASM_VIADUCT(-9, 1, -8, 9, 11, 8),
        // 6: Massive Deep-Sea Slate keep crowned & buttressed by colossal calcified Petrified Stone-Pine roots (dy=10..16) + Spawner #3
        PETRIFIED_ROOT_CITADEL_HALL(10, 0, -24, 26, 16, 8),
        // 7: Roofed spore gallery carpeted in Abyssal Chasm-Moss & glowing Lantern-Caps + Cache Chest #3 + Cracked Slate false wall
        LANTERN_CAP_SPORE_GALLERY(27, 0, -18, 42, 11, 6),
        // 8: Secret fissure reliquary behind #7's cracked-slate false wall + Secret Cache Chest #4
        CRACKED_SLATE_RELIQUARY(43, 0, -14, 52, 10, 4),

        // --- Mid Story (dy = -22..0 — Stacked Directly Underneath Upper Citadel Around the Central Glowing Chasm) ---
        // 9: Glowing cyan heart of the citadel beneath #5 Viaduct, flowing South into the Moon-Pool Arena (#16)
        CENTRAL_BIOLUMINESCENT_CHASM(-9, -22, -8, 9, 0, 18),
        // 10: Cantilevered West observation gallery with panoramic Abyss Glass chasm windows + connected fences + Spawner #4
        WEST_PANOPTICON_GALLERY(-26, -11, -10, -10, -1, 10),
        // 11: Vertical ocean-teal Abyss Glass dual Soul Sand (up) + Magma (down) bubble-column shaft connecting #2, #10 & #16
        DIVING_BELL_BUBBLE_SHAFT(-16, -22, 11, -10, -1, 18),
        // 12: Enclosed roofed grand stepped staircase connecting Upper #2 -> Mid #10 -> Lower Moon-Pool Plaza #16
        WEST_CITADEL_STAIRWELL(-28, -22, 11, -17, -1, 26),
        // 13: Mirror East panoramic Abyss Glass chasm gallery + cold-seep bubble tank + Cache Chest #5 + Spawner #5
        EAST_PANOPTICON_GALLERY(10, -11, -10, 26, -1, 10),
        // 14: Symmetric enclosed roofed grand stepped staircase descending from #13 (dy=-9) to Lower Plaza (dy=-20)
        EAST_CITADEL_STAIRWELL(10, -22, 11, 26, -1, 24),

        // --- Lower Story (dy = -24..-1 — Deep Root Undervault, Leviathan Moon-Pool Arena & Grand Diving-Bell Sanctum) ---
        // 15: Calcified root-ribbed undervault beneath #4 Rotunda uniting #10 & #13 at dy=-9 over a flooded grotto + Spawner #6
        NORTH_ROOT_UNDERVAULT(-9, -22, -26, 9, -1, -9),
        // 16: Roofed subterranean Leviathan Moon-Pool Arena with connected railings & Glacial Hydra / Void Sea Serpent guardian
        LEVIATHAN_MOON_POOL_ARENA(-16, -24, 19, 9, -8, 38),
        // 17: Pressurized octagonal ocean-teal Abyss Glass Diving-Bell Sanctum dome + 3 Grand Sanctum barrow_pine_chests
        GRAND_DIVING_BELL_SANCTUM(10, -24, 25, 26, -8, 40);

        public final int minDx, minDy, minDz, maxDx, maxDy, maxDz;

        RoomType(int minDx, int minDy, int minDz, int maxDx, int maxDy, int maxDz) {
            this.minDx = minDx;
            this.minDy = minDy;
            this.minDz = minDz;
            this.maxDx = maxDx;
            this.maxDy = maxDy;
            this.maxDz = maxDz;
        }

        public BoundingBox toBoundingBox(int originX, int baseY, int originZ) {
            return new BoundingBox(
                    originX + this.minDx, baseY + this.minDy, originZ + this.minDz,
                    originX + this.maxDx, baseY + this.maxDy, originZ + this.maxDz
            );
        }

        public static RoomType byOrdinal(int idx) {
            RoomType[] vals = values();
            return (idx >= 0 && idx < vals.length) ? vals[idx] : BLUE_ICE_SLUICE_LOCK;
        }

        public static boolean areAllPairwiseDisjoint() {
            RoomType[] vals = values();
            for (int i = 0; i < vals.length; i++) {
                BoundingBox a = vals[i].toBoundingBox(0, 0, 0);
                for (int j = i + 1; j < vals.length; j++) {
                    BoundingBox b = vals[j].toBoundingBox(0, 0, 0);
                    if (a.intersects(b)) {
                        return false;
                    }
                }
            }
            return true;
        }
    }

    private final int originX;
    private final int baseY;
    private final int originZ;
    private final RoomType roomType;
    private boolean spawnedMoonPoolGuardian;

    public HadalBathysphereDungeonPiece(int originX, int baseY, int originZ, RoomType roomType) {
        super(resolvePieceType(), roomType.ordinal(), roomType.toBoundingBox(originX, baseY, originZ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
        this.roomType = roomType;
        this.spawnedMoonPoolGuardian = false;
    }

    public HadalBathysphereDungeonPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.roomType = RoomType.byOrdinal(tag.getIntOr("RoomIdx", 0));
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() - this.roomType.minDx);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() - this.roomType.minDy);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() - this.roomType.minDz);
        this.spawnedMoonPoolGuardian = tag.getBooleanOr("SpawnedGuardian", false);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.HADAL_BATHYSPHERE_DUNGEON_PIECE.isPresent()) {
            return ModStructures.HADAL_BATHYSPHERE_DUNGEON_PIECE.get();
        }
        return BuiltInRegistries.STRUCTURE_PIECE.getOptional(PIECE_ID).orElse(StructurePieceType.JIGSAW);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putInt("RoomIdx", this.roomType.ordinal());
        tag.putBoolean("SpawnedGuardian", this.spawnedMoonPoolGuardian);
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
            BlockPos pos
    ) {
        BoundingBox writeBox = intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        switch (this.roomType) {
            case BLUE_ICE_SLUICE_LOCK -> buildBlueIceSluiceLock(level, writeBox, cursor);
            case FLOODED_BUBBLE_AIRLOCKS -> buildFloodedBubbleAirlocks(level, writeBox, cursor);
            case TIMBERED_DECOMPRESSION_HALL -> buildTimberedDecompressionHall(level, writeBox, cursor, random);
            case ABYSS_ESSENCE_CISTERN_HALL -> buildAbyssEssenceCisternHall(level, writeBox, cursor, random);
            case BATHYSPHERE_ROTUNDA_DOME -> buildBathysphereRotundaDome(level, writeBox, cursor, random);
            case COVERED_CHASM_VIADUCT -> buildCoveredChasmViaduct(level, writeBox, cursor);
            case PETRIFIED_ROOT_CITADEL_HALL -> buildPetrifiedRootCitadelHall(level, writeBox, cursor, random);
            case LANTERN_CAP_SPORE_GALLERY -> buildLanternCapSporeGallery(level, writeBox, cursor, random);
            case CRACKED_SLATE_RELIQUARY -> buildCrackedSlateReliquary(level, writeBox, cursor, random);
            case CENTRAL_BIOLUMINESCENT_CHASM -> buildCentralBioluminescentChasm(level, writeBox, cursor);
            case WEST_PANOPTICON_GALLERY -> buildWestPanopticonGallery(level, writeBox, cursor, random);
            case DIVING_BELL_BUBBLE_SHAFT -> buildDivingBellBubbleShaft(level, writeBox, cursor);
            case WEST_CITADEL_STAIRWELL -> buildWestCitadelStairwell(level, writeBox, cursor);
            case EAST_PANOPTICON_GALLERY -> buildEastPanopticonGallery(level, writeBox, cursor, random);
            case EAST_CITADEL_STAIRWELL -> buildEastCitadelStairwell(level, writeBox, cursor);
            case NORTH_ROOT_UNDERVAULT -> buildNorthRootUndervault(level, writeBox, cursor, random);
            case LEVIATHAN_MOON_POOL_ARENA -> buildLeviathanMoonPoolArena(level, writeBox, cursor, random);
            case GRAND_DIVING_BELL_SANCTUM -> buildGrandDivingBellSanctum(level, writeBox, cursor, random);
        }

        connectRoomFencesSafely(level, writeBox);
    }

    // =========================================================================
    // ROOM 0: BLUE_ICE_SLUICE_LOCK (-44, 0, -10, -29, 10, 8)
    // Glacial Blue Ice & Packed Ice sluice vault pouring chilled water East into #1
    // =========================================================================
    private void buildBlueIceSluiceLock(WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor) {
        BlockState slate = deepSeaSlate();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState abyssGlass = abyssGlass();
        BlockState gill = lanternCapGill();
        BlockState soulSand = Blocks.SOUL_SAND.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -44; dx <= -29; dx++) {
            boolean iceRib = (dx == -42 || dx == -38 || dx == -34 || dx == -30);
            for (int dz = -10; dz <= 8; dz++) {
                boolean outerPerimeter = (dx == -44 || dz == -10 || dz == 8);
                boolean inSluiceChannel = (dx >= -42 && dz >= -3 && dz <= 1);
                boolean eastWaterGate = (dx == -29 && dz >= -3 && dz <= 1);
                boolean eastWalkwayDoors = (dx == -29 && ((dz >= -7 && dz <= -5) || (dz >= 3 && dz <= 5)));

                // Foundation & chilled water sluice (dy = 0..2)
                if (outerPerimeter) {
                    setRel(level, writeBox, cursor, dx, 0, dz, slate);
                    setRel(level, writeBox, cursor, dx, 1, dz, packedIce);
                    setRel(level, writeBox, cursor, dx, 2, dz, blueIce);
                } else if (inSluiceChannel) {
                    boolean chillBubble = (dz == -1 && (dx == -40 || dx == -36 || dx == -32));
                    boolean glowBed = !chillBubble && ((dx + dz) % 4 == 0);
                    setRel(level, writeBox, cursor, dx, 0, dz, chillBubble ? soulSand : (glowBed ? gill : blueIce));
                    setRel(level, writeBox, cursor, dx, 1, dz, water);
                    boolean iceStep = (dz == -1 && (dx == -38 || dx == -34));
                    setRel(level, writeBox, cursor, dx, 2, dz, iceStep ? blueIce : water);
                } else {
                    setRel(level, writeBox, cursor, dx, 0, dz, slate);
                    setRel(level, writeBox, cursor, dx, 1, dz, packedIce);
                    BlockState walkway = ((dx + dz) % 3 == 0) ? calcite : (((dx + dz) & 1) == 0 ? blueIce : packedIce);
                    setRel(level, writeBox, cursor, dx, 2, dz, walkway);
                }

                // Arched glacial ribs, frost-glass side bays & solid vaulted ice roof (dy = 3..10)
                for (int dy = 3; dy <= 10; dy++) {
                    if ((eastWaterGate && dy <= 7) || (eastWalkwayDoors && dy <= 6)) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (dy >= 9) {
                        setRel(level, writeBox, cursor, dx, dy, dz, (dy == 10 && !iceRib) ? packedIce : blueIce);
                    } else if (outerPerimeter || dx == -29) {
                        boolean frostBacklight = (dy >= 4 && dy <= 7 && !iceRib) && (dz == -10 || dz == 8) && dx >= -42 && dx <= -31;
                        setRel(level, writeBox, cursor, dx, dy, dz, frostBacklight ? gill : (iceRib ? blueIce : packedIce));
                    } else if ((dz == -9 || dz == 7) && dx >= -42 && dx <= -31) {
                        setRel(level, writeBox, cursor, dx, dy, dz, (iceRib || dy >= 8) ? calcite : abyssGlass);
                    } else if (iceRib && (dz <= -7 || dz >= 5 || dy == 8)) {
                        setRel(level, writeBox, cursor, dx, dy, dz, dy == 8 ? blueIce : calcite);
                    } else {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Hanging Abyss-Rime Tendrils from glacial ceiling ribs + strictly indoor lanterns
        placeAbyssRimeTendrilStrand(level, writeBox, cursor, -38, 7, -4, 3);
        placeAbyssRimeTendrilStrand(level, writeBox, cursor, -34, 7, 2, 3);
        placeIndoorLantern(level, writeBox, cursor, -38, 7, -1, cryptSiphonLanternBlock(), true);
        placeIndoorLantern(level, writeBox, cursor, -34, 7, -1, cryptSiphonLanternBlock(), true);
    }

    // =========================================================================
    // ROOM 1: FLOODED_BUBBLE_AIRLOCKS (-28, 0, -10, -10, 11, 8)
    // 3 sequential heavy-water airlock bays + Soul Sand bubble curtains + Barrow-Pine walkways
    // =========================================================================
    private void buildFloodedBubbleAirlocks(WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor) {
        BlockState slate = deepSeaSlate();
        BlockState basaltY = polishedBasalt(Direction.Axis.Y);
        BlockState pineLogY = barrowPineLog(Direction.Axis.Y);
        BlockState strippedX = strippedBarrowPineLog(Direction.Axis.X);
        BlockState planks = barrowPinePlanks();
        BlockState topSlab = barrowPineSlab(SlabType.TOP);
        BlockState abyssGlass = abyssGlass();
        BlockState gill = lanternCapGill();
        BlockState soulSand = Blocks.SOUL_SAND.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -28; dx <= -10; dx++) {
            boolean bulkheadX = (dx == -22 || dx == -16);
            boolean bubbleCurtainX = (dx == -25 || dx == -19 || dx == -13);
            boolean dryEastThreshold = (dx >= -12);

            for (int dz = -10; dz <= 8; dz++) {
                boolean northPortal = (dz == -10 && dx >= -21 && dx <= -17);
                boolean southPortal = (dz == 8 && dx >= -21 && dx <= -17);
                boolean westWaterGate = (dx == -28 && dz >= -3 && dz <= 1);
                boolean westWalkwayDoors = (dx == -28 && ((dz >= -7 && dz <= -5) || (dz >= 3 && dz <= 5)));
                boolean eastViaductPortal = (dx == -10 && dz >= -2 && dz <= 2);

                boolean inLockBasin = !dryEastThreshold && (dx >= -27) && (dz >= -4 && dz <= 2);
                boolean nsCrossBridge = (dx >= -20 && dx <= -18) && (dz <= -5 || dz >= 3);

                // Lower lock basins vs dry walkways (dy = 0..2)
                setRel(level, writeBox, cursor, dx, 0, dz,
                        (inLockBasin && bubbleCurtainX && dz >= -3 && dz <= 1) ? soulSand
                                : ((inLockBasin && ((dx + dz) % 4 == 0)) ? gill : slate));

                if (inLockBasin) {
                    boolean culvert = !bulkheadX || (dz >= -2 && dz <= 0);
                    setRel(level, writeBox, cursor, dx, 1, dz, culvert ? water : slate);
                    boolean steppingSlab = !bulkheadX && (dz == -1 && (dx == -26 || dx == -24 || dx == -20 || dx == -18 || dx == -14));
                    setRel(level, writeBox, cursor, dx, 2, dz, culvert ? (steppingSlab ? topSlab : water) : planks);
                } else if (dx == -28 && dz >= -3 && dz <= 1) {
                    setRel(level, writeBox, cursor, dx, 1, dz, water);
                    setRel(level, writeBox, cursor, dx, 2, dz, water);
                } else {
                    setRel(level, writeBox, cursor, dx, 1, dz, slate);
                    boolean timberDeck = nsCrossBridge || (dz >= -7 && dz <= -5) || (dz >= 3 && dz <= 5)
                            || (dryEastThreshold && dz >= -3 && dz <= 3);
                    setRel(level, writeBox, cursor, dx, 2, dz, timberDeck ? planks : agedAbyssalSlate(dx, 2, dz));
                }

                // Airlock bulkheads, overhead timbered catwalk & coffered roof (dy = 3..11)
                for (int dy = 3; dy <= 11; dy++) {
                    if ((northPortal && dy <= 6) || (southPortal && dy <= 6)
                            || (westWaterGate && dy <= 7) || (westWalkwayDoors && dy <= 6)
                            || (eastViaductPortal && dy <= 7)) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (dy >= 10) {
                        setRel(level, writeBox, cursor, dx, dy, dz, agedAbyssalSlate(dx, dy, dz));
                    } else if (dz == -10 || dz == 8 || dx == -28 || dx == -10) {
                        BlockState w = (bulkheadX && dy <= 9) ? basaltY : agedAbyssalSlate(dx, dy, dz);
                        setRel(level, writeBox, cursor, dx, dy, dz, w);
                    } else if (bulkheadX) {
                        boolean lockArchOpen = (dz >= -3 && dz <= 1 && dy <= 7)
                                || ((dz == -6 || dz == 4) && dy <= 6);
                        if (lockArchOpen) {
                            setRel(level, writeBox, cursor, dx, dy, dz, air);
                        } else if (dz == -4 || dz == 2) {
                            setRel(level, writeBox, cursor, dx, dy, dz, pineLogY);
                        } else {
                            setRel(level, writeBox, cursor, dx, dy, dz, (dy == 8 && dz >= -2 && dz <= 0) ? abyssGlass : agedAbyssalSlate(dx, dy, dz));
                        }
                    } else if (dy == 9 && (dz == -5 || dz == 3)) {
                        setRel(level, writeBox, cursor, dx, dy, dz, strippedX);
                    } else {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Connected Barrow-Pine Fence safety balustrades along West & East airlock bays (dy = 3, leaving center bay open!)
        for (int[] bayX : new int[][]{{-27, -23}, {-15, -11}}) {
            for (int railZ : new int[]{-5, 3}) {
                setRel(level, writeBox, cursor, bayX[0], 3, railZ, pineLogY);
                setRel(level, writeBox, cursor, bayX[1], 3, railZ, pineLogY);
                placeFenceRunX(level, writeBox, cursor, bayX[0] + 1, bayX[1] - 1, 3, railZ, true, true);
            }
        }

        // Submerged Abyssal Lichen & Hadal Bell-Anemones + strictly indoor lanterns beneath dy = 10..11 roof
        setRel(level, writeBox, cursor, -24, 1, -4, hadalBellAnemone(true));
        setRel(level, writeBox, cursor, -18, 1, 2, hadalBellAnemone(true));
        setRel(level, writeBox, cursor, -23, 1, -3, abyssalLichen(Direction.EAST, true));
        setRel(level, writeBox, cursor, -17, 1, 1, abyssalLichen(Direction.EAST, true));

        placeIndoorLantern(level, writeBox, cursor, -25, 9, -1, cryptSiphonLanternBlock(), true);
        placeIndoorLantern(level, writeBox, cursor, -19, 9, -1, cryptSiphonLanternBlock(), true);
        placeIndoorLantern(level, writeBox, cursor, -13, 9, -1, cryptSiphonLanternBlock(), true);
    }

    // =========================================================================
    // ROOM 2: TIMBERED_DECOMPRESSION_HALL (-26, 0, 9, -10, 12, 24)
    // Gabled Barrow Black-Pine hall + Cache Chest #1 + top of Diving-Bell Bubble Shaft & West Stairs
    // =========================================================================
    private void buildTimberedDecompressionHall(
            WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor, RandomSource random
    ) {
        BlockState slate = deepSeaSlate();
        BlockState pineLogY = barrowPineLog(Direction.Axis.Y);
        BlockState strippedX = strippedBarrowPineLog(Direction.Axis.X);
        BlockState strippedZ = strippedBarrowPineLog(Direction.Axis.Z);
        BlockState planks = barrowPinePlanks();
        BlockState abyssGlass = abyssGlass();
        BlockState gill = lanternCapGill();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -26; dx <= -10; dx++) {
            for (int dz = 9; dz <= 24; dz++) {
                boolean outerWall = (dx == -26 || dx == -10 || dz == 9 || dz == 24);
                boolean northPortal = (dz == 9 && dx >= -21 && dx <= -17);

                // Top well of Diving-Bell Bubble Shaft (aligned with #11 at dx = -15..-11, dz = 13..16)
                boolean bubbleTubeUp = (dx == -14 && (dz == 14 || dz == 15));
                boolean bubbleTubeDown = (dx == -12 && (dz == 14 || dz == 15));
                boolean bubbleDivider = (dx == -13 && (dz == 14 || dz == 15));
                boolean bubbleGlassRim = (dx >= -15 && dx <= -11 && dz >= 13 && dz <= 16)
                        && !(bubbleTubeUp || bubbleTubeDown || bubbleDivider);

                // Upper start of West Interior Stairwell (dx = -21..-19, dz = 20..22 -> descending North into #12!)
                boolean westStairOpen = (dx >= -21 && dx <= -19 && dz >= 17 && dz <= 22);

                if (bubbleTubeUp || bubbleTubeDown) {
                    setRel(level, writeBox, cursor, dx, 0, dz, water);
                    setRel(level, writeBox, cursor, dx, 1, dz, water);
                    setRel(level, writeBox, cursor, dx, 2, dz, air);
                } else if (bubbleDivider) {
                    setRel(level, writeBox, cursor, dx, 0, dz, gill);
                    setRel(level, writeBox, cursor, dx, 1, dz, abyssGlass);
                    setRel(level, writeBox, cursor, dx, 2, dz, abyssGlass);
                } else if (bubbleGlassRim) {
                    setRel(level, writeBox, cursor, dx, 0, dz, slate);
                    setRel(level, writeBox, cursor, dx, 1, dz, abyssGlass);
                    setRel(level, writeBox, cursor, dx, 2, dz, (dz == 13 && (dx == -14 || dx == -12)) ? planks : abyssGlass);
                } else if (westStairOpen && !outerWall) {
                    // dz=22 -> step at dy=2, dz=21 -> dy=1, dz=20 -> dy=0, dz=17..19 -> open stairwell headroom over #12!
                    int stepY = dz - 20;
                    for (int dy = 0; dy <= 2; dy++) {
                        if (dz >= 20 && dy < stepY) {
                            setRel(level, writeBox, cursor, dx, dy, dz, slate);
                        } else if (dz >= 20 && dy == stepY) {
                            setRel(level, writeBox, cursor, dx, dy, dz, barrowPineStair(Direction.SOUTH, Half.BOTTOM));
                        } else {
                            setRel(level, writeBox, cursor, dx, dy, dz, air);
                        }
                    }
                } else {
                    setRel(level, writeBox, cursor, dx, 0, dz, slate);
                    setRel(level, writeBox, cursor, dx, 1, dz, slate);
                    setRel(level, writeBox, cursor, dx, 2, dz, outerWall ? agedAbyssalSlate(dx, 2, dz) : planks);
                }

                // Timbered hall walls & pitched Barrow Black-Pine gable roof (dy = 3..12)
                int distFromRidge = Math.min(4, Math.abs(dx + 18) / 2);
                int roofY = 12 - distFromRidge; // 8..12 solid pitched gable roof across entire hall!
                boolean timberPillar = ((dx == -25 || dx == -21 || dx == -15 || dx == -11)
                        && (dz == 10 || dz == 14 || dz == 19 || dz == 23));

                for (int dy = 3; dy <= 12; dy++) {
                    if (northPortal && dy <= 6) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (dy > roofY) {
                        setRel(level, writeBox, cursor, dx, dy, dz, slate);
                    } else if (dy >= roofY - 1) {
                        BlockState roofMat = (dx == -26 || dx == -10 || dz == 9 || dz == 24)
                                ? slate : ((dx == -18) ? strippedZ : planks);
                        setRel(level, writeBox, cursor, dx, dy, dz, roofMat);
                    } else if (outerWall) {
                        boolean glazedGable = (dy >= 4 && dy <= 6) && (
                                (dz == 24 && (dx == -23 || dx == -13)) || (dx == -26 && (dz == 12 || dz == 21)));
                        setRel(level, writeBox, cursor, dx, dy, dz, glazedGable ? gill : agedAbyssalSlate(dx, dy, dz));
                    } else if ((dz == 23 && (dx == -23 || dx == -13) && dy >= 4 && dy <= 6)
                            || (dx == -25 && (dz == 12 || dz == 21) && dy >= 4 && dy <= 6)) {
                        setRel(level, writeBox, cursor, dx, dy, dz, abyssGlass);
                    } else if (timberPillar && dy <= 8) {
                        setRel(level, writeBox, cursor, dx, dy, dz, pineLogY);
                    } else if (dy == 8 && (dz == 14 || dz == 19)) {
                        setRel(level, writeBox, cursor, dx, dy, dz, strippedX);
                    } else {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Connected Barrow-Pine Fence guardrails around stairwell & bubble-shaft top (dy = 3)
        setRel(level, writeBox, cursor, -22, 3, 16, pineLogY);
        setRel(level, writeBox, cursor, -22, 3, 22, pineLogY);
        placeFenceRunZ(level, writeBox, cursor, -22, 3, 17, 21, true, true);

        setRel(level, writeBox, cursor, -18, 3, 16, pineLogY);
        setRel(level, writeBox, cursor, -18, 3, 22, pineLogY);
        placeFenceRunZ(level, writeBox, cursor, -18, 3, 17, 21, true, true);

        setRel(level, writeBox, cursor, -16, 3, 13, pineLogY);
        setRel(level, writeBox, cursor, -16, 3, 17, pineLogY);
        placeFenceRunZ(level, writeBox, cursor, -16, 3, 14, 16, true, true);

        // Dive-gear lockers & Cache Chest #1 (barrow_pine_chest)
        setRel(level, writeBox, cursor, -24, 3, 11, barrowPineBarrel(Direction.EAST));
        setRel(level, writeBox, cursor, -24, 4, 11, barrowPineBarrel(Direction.UP));
        setRel(level, writeBox, cursor, -24, 3, 12, Blocks.SMITHING_TABLE.defaultBlockState());
        setRel(level, writeBox, cursor, -15, 2, 22, slate);
        placeBarrowPineLootChest(level, writeBox, random, -15, 3, 22, Direction.NORTH, CACHE_LOOT_TABLE);

        // Strictly indoor lanterns hung from solid collar/ridge beams
        placeIndoorLantern(level, writeBox, cursor, -18, 9, 12, cryptSiphonLanternBlock(), true);
        placeIndoorLantern(level, writeBox, cursor, -18, 9, 19, cryptSiphonLanternBlock(), true);
    }

    // =========================================================================
    // ROOM 3: ABYSS_ESSENCE_CISTERN_HALL (-26, 0, -26, -10, 12, -11)
    // Glowing Abyss Glass Tower Tank (27 blocks live EssenceType.ABYSS fluid) + Spawner #1 + Cache Chest #2
    // =========================================================================
    private void buildAbyssEssenceCisternHall(
            WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor, RandomSource random
    ) {
        BlockState slate = deepSeaSlate();
        BlockState basaltY = polishedBasalt(Direction.Axis.Y);
        BlockState pineLogY = barrowPineLog(Direction.Axis.Y);
        BlockState planks = barrowPinePlanks();
        BlockState bismuth = resolveBlock("bismuth_block", Blocks.PRISMARINE_BRICKS).defaultBlockState();
        BlockState abyssGlass = abyssGlass();
        BlockState gill = lanternCapGill();
        BlockState essenceFluidState = resolveDilutedEssenceFluidBlock().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -26; dx <= -10; dx++) {
            for (int dz = -26; dz <= -11; dz++) {
                boolean outerWall = (dx == -26 || dx == -10 || dz == -26 || dz == -11);
                boolean southPortal = (dz == -11 && dx >= -21 && dx <= -17);
                boolean eastPortal = (dx == -10 && dz >= -20 && dz <= -16);

                setRel(level, writeBox, cursor, dx, 0, dz, slate);
                setRel(level, writeBox, cursor, dx, 1, dz, slate);

                boolean towerFootprint = (dx >= -20 && dx <= -16 && dz >= -21 && dz <= -17);
                boolean walkAisle = (dx >= -21 && dx <= -15 && dz >= -22 && dz <= -16)
                        || (dx >= -21 && dx <= -17) || (dz >= -20 && dz <= -16);
                setRel(level, writeBox, cursor, dx, 2, dz,
                        towerFootprint ? bismuth : (outerWall ? agedAbyssalSlate(dx, 2, dz) : (walkAisle ? planks : agedAbyssalSlate(dx, 2, dz))));

                for (int dy = 3; dy <= 12; dy++) {
                    if ((southPortal || eastPortal) && dy <= 6) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (dy >= 11 || outerWall) {
                        BlockState w = (outerWall && (dx + dz) % 4 == 0 && dy <= 10) ? basaltY : agedAbyssalSlate(dx, dy, dz);
                        setRel(level, writeBox, cursor, dx, dy, dz, w);
                    } else {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Central Glowing Abyss Glass Tower Cistern (dx = -20..-16, dz = -21..-17, dy = 3..9)
        // Holds 3x3x3 = 27 live EssenceType.ABYSS DilutedEssenceFluidBlocks (>= 12)!
        for (int dx = -20; dx <= -16; dx++) {
            for (int dz = -21; dz <= -17; dz++) {
                boolean corner = (dx == -20 || dx == -16) && (dz == -21 || dz == -17);
                boolean tankWall = (dx == -20 || dx == -16 || dz == -21 || dz == -17);
                for (int dy = 3; dy <= 9; dy++) {
                    if (dy == 9) {
                        setRel(level, writeBox, cursor, dx, dy, dz,
                                (dx >= -19 && dx <= -17 && dz >= -20 && dz <= -18) ? slate : air);
                    } else if (dy == 8) {
                        setRel(level, writeBox, cursor, dx, dy, dz, corner ? basaltY : slate);
                    } else if (corner) {
                        setRel(level, writeBox, cursor, dx, dy, dz, basaltY);
                    } else if (tankWall) {
                        setRel(level, writeBox, cursor, dx, dy, dz, abyssGlass);
                    } else if (dy <= 5) {
                        placeAbyssDilutedEssenceFluid(level, writeBox, dx, dy, dz, essenceFluidState);
                    } else {
                        setRel(level, writeBox, cursor, dx, dy, dz, (dx == -18 && dz == -19) ? gill : air);
                    }
                }
            }
        }

        // Connected Barrow-Pine Fence perimeter safety rail on West side of tower (dy = 3)
        setRel(level, writeBox, cursor, -22, 3, -22, pineLogY);
        setRel(level, writeBox, cursor, -22, 3, -16, pineLogY);
        placeFenceRunZ(level, writeBox, cursor, -22, 3, -21, -17, true, true);

        // Spawner #1: Cryo-Stalker sentinel + Cache Chest #2 (barrow_pine_chest)
        setRel(level, writeBox, cursor, -24, 2, -19, bismuth);
        placeSpawner(level, writeBox, random, -24, 3, -19, resolveEntityType(CRYO_STALKER_ID, EntityType.STRAY));

        setRel(level, writeBox, cursor, -18, 2, -24, bismuth);
        placeBarrowPineLootChest(level, writeBox, random, -18, 3, -24, Direction.SOUTH, CACHE_LOOT_TABLE);

        // Strictly indoor lanterns beneath solid dy = 11..12 ceiling
        placeIndoorLantern(level, writeBox, cursor, -23, 10, -14, cryptSiphonLanternBlock(), true);
        placeIndoorLantern(level, writeBox, cursor, -13, 10, -23, cryptSiphonLanternBlock(), true);
    }

    // =========================================================================
    // ROOM 4: BATHYSPHERE_ROTUNDA_DOME (-9, 0, -26, 9, 15, -9)
    // Octagonal Deep-Sea Slate rotunda + ocean-teal Abyss Glass dome (dy=9..15) + calcified roots + Spawner #2
    // =========================================================================
    private void buildBathysphereRotundaDome(
            WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor, RandomSource random
    ) {
        BlockState slate = deepSeaSlate();
        BlockState basaltY = polishedBasalt(Direction.Axis.Y);
        BlockState pineLogY = barrowPineLog(Direction.Axis.Y);
        BlockState planks = barrowPinePlanks();
        BlockState bismuth = resolveBlock("bismuth_block", Blocks.PRISMARINE_BRICKS).defaultBlockState();
        BlockState abyssGlass = abyssGlass();
        BlockState gill = lanternCapGill();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -9; dx <= 9; dx++) {
            int absX = Math.abs(dx);
            for (int dz = -26; dz <= -9; dz++) {
                int rz = dz + 18; // center at dz = -18 (rz = -8..+9)
                int absZ = Math.abs(rz);
                int octDist = Math.max(absX, absZ) + Math.min(absX, absZ) / 2;

                boolean westPortal = (dx == -9 && dz >= -20 && dz <= -16);
                boolean eastPortal = (dx == 9 && dz >= -19 && dz <= -15);
                boolean southPortal = (dz == -9 && absX <= 2);

                boolean glowWell = (absX >= 3 && absX <= 5 && absZ >= 3 && absZ <= 5);
                setRel(level, writeBox, cursor, dx, 0, dz, slate);
                setRel(level, writeBox, cursor, dx, 1, dz, glowWell ? gill : slate);

                BlockState floor = glowWell ? abyssGlass
                        : ((absX <= 1 && absZ <= 1) ? bismuth
                        : ((absX <= 2 || absZ <= 2) ? planks : agedAbyssalSlate(dx, 2, dz)));
                setRel(level, writeBox, cursor, dx, 2, dz, floor);

                // Encroaching calcified Petrified Stone-Pine roots on East flank (dx >= 5)
                boolean calcifiedRootCreep = (dx >= 5 && ((dx + dz * 2) % 4 == 0));

                for (int dy = 3; dy <= 15; dy++) {
                    if ((westPortal && dy <= 6) || (eastPortal && dy <= 6) || (southPortal && dy <= 7)) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (dy <= 8) {
                        boolean outerDrum = (absX == 9 || dz == -26 || dz == -9 || octDist >= 10);
                        if (outerDrum) {
                            BlockState w = (calcifiedRootCreep && dy <= 10) ? petrifiedRootStone(dx, dy, dz)
                                    : (((absX == 3 || absZ == 3) && dy <= 8) ? basaltY : agedAbyssalSlate(dx, dy, dz));
                            setRel(level, writeBox, cursor, dx, dy, dz, w);
                        } else {
                            setRel(level, writeBox, cursor, dx, dy, dz, air);
                        }
                    } else {
                        // Ocean-teal Abyss Glass hemisphere dome (dy = 9..15)
                        int domeRadius = 10 - (dy - 8); // dy=9->9, dy=10->8, ..., dy=14->4, dy=15->3
                        if (octDist > domeRadius + 1) {
                            BlockState roofCorner = (dy == 9 && calcifiedRootCreep)
                                    ? petrifiedRootStone(dx, dy, dz)
                                    : ((dy == 9) ? agedAbyssalSlate(dx, dy, dz) : air);
                            // Ensure solid perimeter eaves at dy = 9 so every interior cell is roofed!
                            setRel(level, writeBox, cursor, dx, dy, dz, roofCorner);
                        } else if (octDist >= domeRadius || dy == 15) {
                            boolean meridianRib = (absX <= 1 || absZ <= 1);
                            setRel(level, writeBox, cursor, dx, dy, dz, meridianRib ? slate : abyssGlass);
                        } else {
                            setRel(level, writeBox, cursor, dx, dy, dz, air);
                        }
                    }
                }
            }
        }

        // Connected Barrow-Pine Fence balustrades framing North glass floor wells (dy = 3)
        for (int sx : new int[]{-6, 6}) {
            setRel(level, writeBox, cursor, sx, 3, -24, pineLogY);
            setRel(level, writeBox, cursor, sx, 3, -20, pineLogY);
            placeFenceRunZ(level, writeBox, cursor, sx, 3, -23, -21, true, true);
        }

        // Spawner #2: Abyss Grot on central Astrolabe Pedestal
        placeSpawner(level, writeBox, random, 0, 3, -18, resolveAbyssGrot(EntityType.STRAY));
        setRel(level, writeBox, cursor, 0, 4, -18, barrowPineSlab(SlabType.BOTTOM));

        // Strictly indoor lanterns under solid meridian ribs of the dome
        setRel(level, writeBox, cursor, -4, 10, -18, slate);
        placeIndoorLantern(level, writeBox, cursor, -4, 9, -18, cryptSiphonLanternBlock(), true);
        setRel(level, writeBox, cursor, 4, 10, -18, slate);
        placeIndoorLantern(level, writeBox, cursor, 4, 9, -18, cryptSiphonLanternBlock(), true);
        placeIndoorLantern(level, writeBox, cursor, 0, 14, -18, sporeWardenLanternBlock(), true);
    }

    // =========================================================================
    // ROOM 5: COVERED_CHASM_VIADUCT (-9, 1, -8, 9, 11, 8)
    // Roofed Deep-Sea Slate & Barrow-Pine viaduct gallery + Abyss Glass chasm floor viewports
    // =========================================================================
    private void buildCoveredChasmViaduct(WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor) {
        BlockState slate = deepSeaSlate();
        BlockState pineLogY = barrowPineLog(Direction.Axis.Y);
        BlockState strippedX = strippedBarrowPineLog(Direction.Axis.X);
        BlockState planks = barrowPinePlanks();
        BlockState abyssGlass = abyssGlass();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -9; dx <= 9; dx++) {
            int absX = Math.abs(dx);
            boolean mullionX = (dx == -8 || dx == -5 || dx == -2 || dx == 2 || dx == 5 || dx == 8);
            for (int dz = -8; dz <= 8; dz++) {
                boolean westPortal = (dx == -9 && dz >= -2 && dz <= 2);
                boolean eastPortal = (dx == 9 && dz >= -2 && dz <= 2);
                boolean northPortal = (dz == -8 && absX <= 2);

                boolean chasmGlassWell = ((absX >= 4 && absX <= 6) && (dz >= -1 && dz <= 1));

                // Structural viaduct deck & Abyss Glass chasm viewports (dy = 1..2)
                setRel(level, writeBox, cursor, dx, 1, dz, chasmGlassWell ? abyssGlass : slate);
                BlockState walk = chasmGlassWell ? abyssGlass
                        : ((dz >= -3 && dz <= 3 || absX <= 2) ? planks : agedAbyssalSlate(dx, 2, dz));
                setRel(level, writeBox, cursor, dx, 2, dz, walk);

                // Pitched slate-and-pine viaduct roof (dy = 8..11) covering 100% of [-9..9] x [-8..8]!
                int distZ = Math.min(3, Math.abs(dz) / 3);
                int roofY = 11 - distZ; // 8..11

                // Calcified Petrified Stone-Pine root tendrils draping over East end (matching render!)
                boolean eastRootClaw = (dx >= 6 && dz >= 4 && ((dx + dz + 1) % 3 == 0));

                for (int dy = 3; dy <= 11; dy++) {
                    if ((westPortal || eastPortal || northPortal) && dy <= 7) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (dy > roofY) {
                        setRel(level, writeBox, cursor, dx, dy, dz, eastRootClaw ? petrifiedRootStone(dx, dy, dz) : air);
                    } else if (dy >= roofY - 1) {
                        BlockState rf = eastRootClaw ? petrifiedRootStone(dx, dy, dz)
                                : ((dz == 0) ? strippedX : ((Math.abs(dz) >= 7) ? slate : planks));
                        setRel(level, writeBox, cursor, dx, dy, dz, rf);
                    } else if (dz == 8 || dz == -8 || dx == -9 || dx == 9) {
                        boolean southWindow = (dz == 8 && !mullionX && dy >= 4 && dy <= 6);
                        boolean northWindow = (dz == -8 && (absX >= 4 && absX <= 7) && !mullionX && dy >= 4 && dy <= 6);
                        if (southWindow || northWindow) {
                            setRel(level, writeBox, cursor, dx, dy, dz, abyssGlass);
                        } else if (eastRootClaw) {
                            setRel(level, writeBox, cursor, dx, dy, dz, petrifiedRootStone(dx, dy, dz));
                        } else if ((dz == 8 || dz == -8) && mullionX && dy <= 7) {
                            setRel(level, writeBox, cursor, dx, dy, dz, pineLogY);
                        } else {
                            setRel(level, writeBox, cursor, dx, dy, dz, agedAbyssalSlate(dx, dy, dz));
                        }
                    } else if ((dz == 7 || dz == -7) && mullionX && dy <= 7) {
                        setRel(level, writeBox, cursor, dx, dy, dz, pineLogY);
                    } else {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Connected Barrow-Pine Fence guardrails beside the 2 chasm-viewport floor wells (dy = 3)
        for (int[] span : new int[][]{{-7, -3}, {3, 7}}) {
            for (int fz : new int[]{-2, 2}) {
                setRel(level, writeBox, cursor, span[0], 3, fz, pineLogY);
                setRel(level, writeBox, cursor, span[1], 3, fz, pineLogY);
                placeFenceRunX(level, writeBox, cursor, span[0] + 1, span[1] - 1, 3, fz, true, true);
            }
        }

        // Strictly indoor lanterns under the viaduct ridge beam
        placeIndoorLantern(level, writeBox, cursor, -5, 9, 0, cryptSiphonLanternBlock(), true);
        placeIndoorLantern(level, writeBox, cursor, 0, 9, 0, sporeWardenLanternBlock(), true);
        placeIndoorLantern(level, writeBox, cursor, 5, 9, 0, cryptSiphonLanternBlock(), true);
    }

    // =========================================================================
    // ROOM 6: PETRIFIED_ROOT_CITADEL_HALL (10, 0, -24, 26, 16, 8)
    // Massive Deep-Sea Slate keep crowned by colossal calcified Petrified Stone-Pine roots + Spawner #3
    // =========================================================================
    private void buildPetrifiedRootCitadelHall(
            WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor, RandomSource random
    ) {
        BlockState slate = deepSeaSlate();
        BlockState pineLogY = barrowPineLog(Direction.Axis.Y);
        BlockState planks = barrowPinePlanks();
        BlockState moss = abyssalChasmMoss();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = 10; dx <= 26; dx++) {
            for (int dz = -24; dz <= 8; dz++) {
                boolean outerWall = (dx == 10 || dx == 26 || dz == -24 || dz == 8);
                boolean westRotundaPortal = (dx == 10 && dz >= -19 && dz <= -15);
                boolean westViaductPortal = (dx == 10 && dz >= -2 && dz <= 2);
                boolean eastSporePortals = (dx == 26 && ((dz >= -13 && dz <= -9) || (dz >= -5 && dz <= -1)));

                // East Upper-to-Mid Stairwell opening (dx = 15..17, dz = -7..4 -> descending South into #13!)
                boolean eastStairWell = (dx >= 15 && dx <= 17 && dz >= -7 && dz <= 4);

                if (eastStairWell && !outerWall) {
                    // dz=-7 -> dy=2, dz=-6 -> dy=1, dz=-5 -> dy=0, dz=-4..4 -> open stairwell headroom over #13!
                    int stepY = -5 - dz; // dz=-7->2, dz=-6->1, dz=-5->0
                    for (int dy = 0; dy <= 2; dy++) {
                        if (dz <= -5 && dy < stepY) {
                            setRel(level, writeBox, cursor, dx, dy, dz, slate);
                        } else if (dz <= -5 && dy == stepY) {
                            setRel(level, writeBox, cursor, dx, dy, dz, barrowPineStair(Direction.NORTH, Half.BOTTOM));
                        } else {
                            setRel(level, writeBox, cursor, dx, dy, dz, air);
                        }
                    }
                } else {
                    setRel(level, writeBox, cursor, dx, 0, dz, slate);
                    setRel(level, writeBox, cursor, dx, 1, dz, slate);
                    BlockState floor = outerWall ? agedAbyssalSlate(dx, 2, dz)
                            : (((dx * 3 + dz * 5) % 7 == 0) ? moss
                            : (((dx + dz) % 6 == 0) ? petrifiedRootStone(dx, 2, dz) : agedAbyssalSlate(dx, 2, dz)));
                    setRel(level, writeBox, cursor, dx, 2, dz, floor);
                }

                // Vaulted citadel hall (dy = 3..9) + solid slate ceiling (dy = 10..11)
                boolean innerRootRib = !outerWall && ((dz == -20 || dz == -14 || dz == -6 || dz == 3)
                        && (dx <= 12 || dx >= 24));
                boolean outerRootButtress = outerWall && ((dz == -20 || dz == -14 || dz == -6 || dz == 3)
                        || (dx == 14 || dx == 19 || dx == 23));

                for (int dy = 3; dy <= 11; dy++) {
                    if ((westRotundaPortal && dy <= 6) || (westViaductPortal && dy <= 7) || (eastSporePortals && dy <= 7)) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (dy >= 10) {
                        setRel(level, writeBox, cursor, dx, dy, dz,
                                outerRootButtress ? petrifiedRootStone(dx, dy, dz) : agedAbyssalSlate(dx, dy, dz));
                    } else if (outerWall) {
                        setRel(level, writeBox, cursor, dx, dy, dz,
                                outerRootButtress ? petrifiedRootStone(dx, dy, dz) : agedAbyssalSlate(dx, dy, dz));
                    } else if (innerRootRib || (dy == 9 && (dz == -20 || dz == -14 || dz == -6 || dz == 3))) {
                        setRel(level, writeBox, cursor, dx, dy, dz, petrifiedRootStone(dx, dy, dz));
                    } else {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    }
                }

                // Clear dy = 12..16 before sculpting the colossal calcified Petrified Stone-Pine crown
                for (int dy = 12; dy <= 16; dy++) {
                    setRel(level, writeBox, cursor, dx, dy, dz, air);
                }
            }
        }

        // Sculpt colossal pale-grey Petrified Stone-Pine shattered trunk spire & sweeping root buttresses (dy = 12..16)
        for (int dx = 10; dx <= 26; dx++) {
            for (int dz = -24; dz <= 8; dz++) {
                double rx = dx - 18.0;
                double rz = (dz + 9.0) * 0.75;
                double dist = Math.sqrt(rx * rx + rz * rz);
                double angle = Math.atan2(rz, rx);
                double rootRidge = Math.cos(angle * 5.0);
                int crownTop = -1;
                if (dist <= 3.2) {
                    crownTop = 16 - (int) (dist * 0.7);
                } else if (dist <= 9.5 && rootRidge > 0.35) {
                    crownTop = 15 - (int) ((dist - 2.5) * 0.65);
                }
                for (int dy = 12; dy <= crownTop; dy++) {
                    setRel(level, writeBox, cursor, dx, dy, dz, petrifiedRootStone(dx, dy, dz));
                }
            }
        }

        // Connected Barrow-Pine Fence guardrails flanking the East Upper-to-Mid stairwell (dy = 3)
        for (int fx : new int[]{14, 18}) {
            setRel(level, writeBox, cursor, fx, 3, -7, pineLogY);
            setRel(level, writeBox, cursor, fx, 3, 5, pineLogY);
            placeFenceRunZ(level, writeBox, cursor, fx, 3, -6, 4, true, true);
        }

        // Spawner #3: Obsidian Wendigo / Barrow Hound on central calcified root shrine
        setRel(level, writeBox, cursor, 20, 2, -10, planks);
        EntityType<?> citadelMob = random.nextBoolean()
                ? resolveEntityType(OBSIDIAN_WENDIGO_ID, EntityType.SKELETON)
                : resolveEntityType(BARROW_HOUND_ID, EntityType.STRAY);
        placeSpawner(level, writeBox, random, 20, 3, -10, citadelMob);

        // Strictly indoor Spore-Warden Lanterns beneath solid dy = 10..11 slate roof
        placeIndoorLantern(level, writeBox, cursor, 18, 8, -17, sporeWardenLanternBlock(), true);
        placeIndoorLantern(level, writeBox, cursor, 21, 8, -9, sporeWardenLanternBlock(), true);
        placeIndoorLantern(level, writeBox, cursor, 21, 8, 0, sporeWardenLanternBlock(), true);
    }

    // =========================================================================
    // ROOM 7: LANTERN_CAP_SPORE_GALLERY (27, 0, -18, 42, 11, 6)
    // Lush glowing Abyssal Lantern-Cap spore hall + Cache Chest #3 + Cracked Slate false wall
    // =========================================================================
    private void buildLanternCapSporeGallery(
            WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor, RandomSource random
    ) {
        BlockState slate = deepSeaSlate();
        BlockState basaltY = polishedBasalt(Direction.Axis.Y);
        BlockState pineLogY = barrowPineLog(Direction.Axis.Y);
        BlockState strippedZ = strippedBarrowPineLog(Direction.Axis.Z);
        BlockState hyphaeY = lanternCapHyphae(Direction.Axis.Y);
        BlockState stemY = lanternCapStem(Direction.Axis.Y);
        BlockState capBlock = lanternCapBlock();
        BlockState gill = lanternCapGill();
        BlockState moss = abyssalChasmMoss();
        BlockState crackedWall = crackedSlateWall();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = 27; dx <= 42; dx++) {
            boolean timberRibX = (dx == 28 || dx == 33 || dx == 38 || dx == 41);
            for (int dz = -18; dz <= 6; dz++) {
                boolean outerWall = (dx == 27 || dx == 42 || dz == -18 || dz == 6);
                boolean westPortals = (dx == 27 && ((dz >= -13 && dz <= -9) || (dz >= -5 && dz <= -1)));
                boolean secretFalseWall = (dx == 42 && dz >= -7 && dz <= -3);
                boolean secretPilaster = (dx == 42 && (dz == -8 || dz == -2));

                setRel(level, writeBox, cursor, dx, 0, dz, slate);
                setRel(level, writeBox, cursor, dx, 1, dz, slate);
                BlockState floor = outerWall ? agedAbyssalSlate(dx, 2, dz)
                        : (((dx * 5 + dz * 3) % 4 == 0) ? agedAbyssalSlate(dx, 2, dz) : moss);
                setRel(level, writeBox, cursor, dx, 2, dz, floor);

                for (int dy = 3; dy <= 11; dy++) {
                    if (westPortals && dy <= 7) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (secretFalseWall && dy <= 5) {
                        setRel(level, writeBox, cursor, dx, dy, dz, crackedWall);
                    } else if (secretPilaster && dy <= 6) {
                        setRel(level, writeBox, cursor, dx, dy, dz, basaltY);
                    } else if (dy >= 9 || outerWall) {
                        setRel(level, writeBox, cursor, dx, dy, dz, agedAbyssalSlate(dx, dy, dz));
                    } else if (timberRibX && (dz == -17 || dz == 5) && dy <= 8) {
                        setRel(level, writeBox, cursor, dx, dy, dz, pineLogY);
                    } else if (timberRibX && dy == 8) {
                        setRel(level, writeBox, cursor, dx, dy, dz, strippedZ);
                    } else {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Four glowing cyan Abyssal Lantern-Cap mushroom trees & clusters (matching render!)
        int[][] mushroomTrees = new int[][]{{30, -14, 6}, {34, -2, 7}, {38, -12, 6}, {39, 1, 5}};
        for (int[] mt : mushroomTrees) {
            int mx = mt[0];
            int mz = mt[1];
            int topY = mt[2];
            for (int dy = 3; dy < topY; dy++) {
                setRel(level, writeBox, cursor, mx, dy, mz, dy == 3 ? hyphaeY : stemY);
            }
            for (int ox = -1; ox <= 1; ox++) {
                for (int oz = -1; oz <= 1; oz++) {
                    setRel(level, writeBox, cursor, mx + ox, topY, mz + oz, capBlock);
                    if (ox != 0 || oz != 0) {
                        setRel(level, writeBox, cursor, mx + ox, topY - 1, mz + oz, gill);
                    }
                }
            }
        }

        // Ground flora: glowing Lantern-Cap mushrooms, Rime-Caps, Hadal Bell-Anemones & Abyssal Lichen
        setRel(level, writeBox, cursor, 31, 3, -6, lanternCapMushroom());
        setRel(level, writeBox, cursor, 36, 3, -9, lanternCapMushroom());
        setRel(level, writeBox, cursor, 32, 3, 2, rimeCapMushroom());
        setRel(level, writeBox, cursor, 40, 3, -8, hadalBellAnemone(false));
        setRel(level, writeBox, cursor, 41, 4, -8, abyssalLichen(Direction.EAST, false));

        // Cache Chest #3 (barrow_pine_chest) on mossy slate shelf
        setRel(level, writeBox, cursor, 35, 2, -16, slate);
        placeBarrowPineLootChest(level, writeBox, random, 35, 3, -16, Direction.SOUTH, CACHE_LOOT_TABLE);

        // Strictly indoor Spore-Warden Lanterns beneath solid dy = 9..11 ceiling
        placeIndoorLantern(level, writeBox, cursor, 33, 7, -7, sporeWardenLanternBlock(), true);
        placeIndoorLantern(level, writeBox, cursor, 38, 7, -5, sporeWardenLanternBlock(), true);
    }

    // =========================================================================
    // ROOM 8: CRACKED_SLATE_RELIQUARY (43, 0, -14, 52, 10, 4)
    // Barrel-vaulted calcified fissure reliquary behind #7's false wall + Secret Cache Chest #4
    // =========================================================================
    private void buildCrackedSlateReliquary(
            WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor, RandomSource random
    ) {
        BlockState slate = deepSeaSlate();
        BlockState crackedWall = crackedSlateWall();
        BlockState bismuth = resolveBlock("bismuth_block", Blocks.PRISMARINE_BRICKS).defaultBlockState();
        BlockState abyssGlass = abyssGlass();
        BlockState gill = lanternCapGill();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = 43; dx <= 52; dx++) {
            for (int dz = -14; dz <= 4; dz++) {
                boolean outerWall = (dx == 43 || dx == 52 || dz == -14 || dz == 4);
                boolean westSecretEntry = (dx == 43 && dz >= -7 && dz <= -3);
                boolean glowVein = (dz >= -6 && dz <= -4 && dx >= 45 && dx <= 49);

                setRel(level, writeBox, cursor, dx, 0, dz, slate);
                setRel(level, writeBox, cursor, dx, 1, dz, glowVein ? gill : slate);
                setRel(level, writeBox, cursor, dx, 2, dz,
                        glowVein ? abyssGlass : (((dx + dz) % 3 == 0 && !outerWall) ? petrifiedRootStone(dx, 2, dz) : agedAbyssalSlate(dx, 2, dz)));

                int vaultCeil = 9 - Math.min(2, Math.abs(dz + 5) / 4); // barrel vault 7..9 under solid dy = 10!
                for (int dy = 3; dy <= 10; dy++) {
                    if (westSecretEntry && dy <= 5) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (dy >= vaultCeil || outerWall) {
                        boolean fissureVein = (dx >= 50 || dz == -14 || dz == 4) && ((dx * 3 + dy * 5 + dz) % 4 == 0);
                        BlockState w = (dx == 51 && Math.abs(dz + 5) <= 2 && dy <= 6) ? gill
                                : (fissureVein ? crackedWall : petrifiedRootStone(dx, dy, dz));
                        if (dy >= 9 || dx == 52 || dz == -14 || dz == 4 || dx == 43) {
                            w = agedAbyssalSlate(dx, dy, dz);
                        }
                        setRel(level, writeBox, cursor, dx, dy, dz, w);
                    } else if (dx == 51 && dy <= 7) {
                        // Calcified fissure backdrop veined with cracked slate & cyan glow (matching render!)
                        BlockState back = ((dy + dz) % 4 == 0) ? crackedWall
                                : (((dy * 2 + dz) % 7 == 0) ? gill : petrifiedRootStone(dx, dy, dz));
                        setRel(level, writeBox, cursor, dx, dy, dz, back);
                    } else {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Secret Cache Chest #4 (barrow_pine_chest) on raised Bismuth & Calcite reliquary plinth
        for (int dz = -7; dz <= -3; dz++) {
            setRel(level, writeBox, cursor, 49, 3, dz, dz == -5 ? bismuth : petrifiedRootStone(49, 3, dz));
        }
        placeBarrowPineLootChest(level, writeBox, random, 49, 4, -5, Direction.WEST, CACHE_LOOT_TABLE);
        setRel(level, writeBox, cursor, 49, 4, -7, resolveBlock("potted_rime_cap_mushroom", Blocks.POTTED_RED_MUSHROOM).defaultBlockState());
        setRel(level, writeBox, cursor, 49, 4, -3, resolveBlock("potted_abyssal_lantern_cap_mushroom", Blocks.POTTED_WARPED_FUNGUS).defaultBlockState());

        // Strictly indoor lantern beneath solid dy = 9..10 barrel vault
        placeIndoorLantern(level, writeBox, cursor, 47, 7, -5, sporeWardenLanternBlock(), true);
    }

    // =========================================================================
    // ROOM 9: CENTRAL_BIOLUMINESCENT_CHASM (-9, -22, -8, 9, 0, 18)
    // Glowing cyan subterranean chasm beneath #5 Viaduct, cascading South into #16 Moon-Pool!
    // =========================================================================
    private void buildCentralBioluminescentChasm(WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor) {
        BlockState slate = deepSeaSlate();
        BlockState gill = lanternCapGill();
        BlockState seaLantern = Blocks.SEA_LANTERN.defaultBlockState();
        BlockState soulSand = Blocks.SOUL_SAND.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -9; dx <= 9; dx++) {
            int absX = Math.abs(dx);
            for (int dz = -8; dz <= 18; dz++) {
                boolean underViaduct = (dz <= 8);
                boolean inNorthDeepChasm = (dz <= 10);

                // 1. Chasm Bed & Bioluminescent Water / South Spillway Cascade (dy = -22..-14)
                boolean shoreWalkway = !inNorthDeepChasm && (absX >= 6);
                if (shoreWalkway) {
                    setRel(level, writeBox, cursor, dx, -22, dz, slate);
                    setRel(level, writeBox, cursor, dx, -21, dz, slate);
                    setRel(level, writeBox, cursor, dx, -20, dz,
                            (absX == 9 && dz <= 15) ? petrifiedRootStone(dx, -20, dz) : agedAbyssalSlate(dx, -20, dz));
                    for (int dy = -19; dy <= -14; dy++) {
                        boolean sidePlazaAccess = (absX == 9 && dz >= 16 && dz <= 18 && dy <= -16);
                        setRel(level, writeBox, cursor, dx, dy, dz,
                                sidePlazaAccess ? air : ((absX == 9) ? agedAbyssalSlate(dx, dy, dz) : air));
                    }
                } else if (inNorthDeepChasm) {
                    boolean cliffRib = (absX >= 8) || (dz == -8 && absX >= 5);
                    if (cliffRib) {
                        for (int dy = -22; dy <= -14; dy++) {
                            BlockState rib = ((dy + dz) % 4 == 0) ? gill : petrifiedRootStone(dx, dy, dz);
                            setRel(level, writeBox, cursor, dx, dy, dz, rib);
                        }
                    } else {
                        boolean bubble = (absX == 3 && (dz == -4 || dz == 4));
                        boolean brightBed = ((dx * 3 + dz * 5) % 3 == 0);
                        setRel(level, writeBox, cursor, dx, -22, dz,
                                bubble ? soulSand : (brightBed ? seaLantern : gill));
                        for (int dy = -21; dy <= -14; dy++) {
                            setRel(level, writeBox, cursor, dx, dy, dz, water);
                        }
                    }
                } else {
                    // dz = 11..18 South Spillway stepping water smoothly from dy=-14 down to dy=-21 at dz=18 (matching #16 Moon-Pool!)
                    int waterTopY = (dz == 11) ? -14 : (dz == 12) ? -16 : (dz == 13) ? -18 : (dz == 14) ? -20 : -21;
                    setRel(level, writeBox, cursor, dx, -22, dz, ((dx + dz) & 1) == 0 ? seaLantern : gill);
                    for (int dy = -21; dy <= -14; dy++) {
                        if (dy <= waterTopY) {
                            setRel(level, writeBox, cursor, dx, dy, dz, water);
                        } else {
                            setRel(level, writeBox, cursor, dx, dy, dz, air);
                        }
                    }
                }

                // 2. Upper Chasm Cliffs, Panopticon Window Bays & Viaduct Support Arch (dy = -13..0)
                boolean panopticonWindowOpen = (absX == 9 && dz >= -7 && dz <= 8 && dz != -3 && dz != 3);
                boolean northBridgeOpen = (dz == -8 && absX <= 4);

                for (int dy = -13; dy <= 0; dy++) {
                    if (!underViaduct && dy >= -1) {
                        // Seal ceiling at dz = 9..18 (south of Viaduct) underground!
                        setRel(level, writeBox, cursor, dx, dy, dz,
                                (dy == -1 && absX <= 4 && (dz % 3 == 0)) ? gill : agedAbyssalSlate(dx, dy, dz));
                    } else if (underViaduct && dy == 0) {
                        // Grand stone arch springing under #5 COVERED_CHASM_VIADUCT (leaving absX <= 6 open under floor viewports!)
                        setRel(level, writeBox, cursor, dx, dy, dz,
                                (absX >= 7) ? petrifiedRootStone(dx, dy, dz) : air);
                    } else if (panopticonWindowOpen && dy >= -7 && dy <= -4) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (northBridgeOpen && dy >= -8 && dy <= -4) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (absX == 9) {
                        boolean glowSeam = ((dy + dz) % 4 == 0);
                        setRel(level, writeBox, cursor, dx, dy, dz,
                                glowSeam ? gill : (dz <= 10 ? petrifiedRootStone(dx, dy, dz) : agedAbyssalSlate(dx, dy, dz)));
                    } else if (dz == -8 && !(absX <= 3 && dy <= -15)) {
                        setRel(level, writeBox, cursor, dx, dy, dz,
                                ((dx + dy) % 5 == 0) ? gill : petrifiedRootStone(dx, dy, dz));
                    } else if (absX == 8 && (dz == -8 || dz == -3 || dz == 3 || dz == 9)) {
                        // Calcified root-ribs climbing the chasm walls (matching render!)
                        setRel(level, writeBox, cursor, dx, dy, dz,
                                (dy % 5 == 0) ? seaLantern : petrifiedRootStone(dx, dy, dz));
                    } else if (dz == 18 && dy >= -7) {
                        // Upper curtain arch between chasm vault & lower Moon-Pool ceiling (dy = -8)
                        setRel(level, writeBox, cursor, dx, dy, dz, agedAbyssalSlate(dx, dy, dz));
                    } else {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Bioluminescent Abyssal Lichen & hanging Abyss-Rime Tendrils inside the chasm
        for (int rz : new int[]{-5, 0, 6}) {
            setRel(level, writeBox, cursor, -8, -10, rz, abyssalLichen(Direction.WEST, false));
            setRel(level, writeBox, cursor, 8, -10, rz, abyssalLichen(Direction.EAST, false));
        }
        placeAbyssRimeTendrilStrand(level, writeBox, cursor, -3, -2, 12, 4);
        placeAbyssRimeTendrilStrand(level, writeBox, cursor, 3, -2, 15, 4);
    }

    // =========================================================================
    // ROOM 10: WEST_PANOPTICON_GALLERY (-26, -11, -10, -10, -1, 10)
    // Cantilevered West observation gallery + continuous Abyss Glass chasm windows + Spawner #4
    // =========================================================================
    private void buildWestPanopticonGallery(
            WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor, RandomSource random
    ) {
        BlockState slate = deepSeaSlate();
        BlockState basaltY = polishedBasalt(Direction.Axis.Y);
        BlockState pineLogY = barrowPineLog(Direction.Axis.Y);
        BlockState planks = barrowPinePlanks();
        BlockState bismuth = resolveBlock("bismuth_block", Blocks.PRISMARINE_BRICKS).defaultBlockState();
        BlockState abyssGlass = abyssGlass();
        BlockState gill = lanternCapGill();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -26; dx <= -10; dx++) {
            for (int dz = -10; dz <= 10; dz++) {
                boolean outerWall = (dx == -26 || dx == -10 || dz == -10 || dz == 10);
                boolean eastChasmWindow = (dx == -10 && dz >= -7 && dz <= 8 && dz != -3 && dz != 3);
                boolean northUndervaultDoor = (dx == -10 && (dz == -10 || dz == -9));
                boolean southBubbleDoor = (dz == 10 && dx >= -15 && dx <= -11);
                boolean southStairDoor = (dz == 10 && dx >= -24 && dx <= -19);

                setRel(level, writeBox, cursor, dx, -11, dz, slate);
                boolean glowFloorStrip = (dx == -15 && dz >= -7 && dz <= 7);
                setRel(level, writeBox, cursor, dx, -10, dz, glowFloorStrip ? gill : slate);
                setRel(level, writeBox, cursor, dx, -9, dz,
                        glowFloorStrip ? abyssGlass : (outerWall ? agedAbyssalSlate(dx, -9, dz) : planks));

                for (int dy = -8; dy <= -1; dy++) {
                    if ((northUndervaultDoor || southBubbleDoor || southStairDoor) && dy <= -5) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (eastChasmWindow && dy >= -7 && dy <= -4) {
                        setRel(level, writeBox, cursor, dx, dy, dz, abyssGlass);
                    } else if (dy >= -2) {
                        setRel(level, writeBox, cursor, dx, dy, dz, agedAbyssalSlate(dx, dy, dz));
                    } else if (outerWall) {
                        boolean westBacklight = (dx == -26 && dy >= -7 && dy <= -4 && dz >= -7 && dz <= 7 && dz % 4 != 0);
                        BlockState w = westBacklight ? gill
                                : (((dx == -10 && (dz == -3 || dz == 3)) || (dx == -26 && dz % 4 == 0)) ? basaltY : agedAbyssalSlate(dx, dy, dz));
                        setRel(level, writeBox, cursor, dx, dy, dz, w);
                    } else if (dx == -25 && dy >= -7 && dy <= -4 && dz >= -7 && dz <= 7) {
                        // Illuminated interior wrap-around Abyss Glass ribbon
                        setRel(level, writeBox, cursor, dx, dy, dz, (dz % 4 == 0) ? basaltY : abyssGlass);
                    } else {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Connected Barrow-Pine Fence mezzanine balustrade overlooking chasm windows (dy = -8)
        setRel(level, writeBox, cursor, -12, -8, -7, pineLogY);
        setRel(level, writeBox, cursor, -12, -8, 0, pineLogY);
        setRel(level, writeBox, cursor, -12, -8, 7, pineLogY);
        placeFenceRunZ(level, writeBox, cursor, -12, -8, -6, -1, true, true);
        placeFenceRunZ(level, writeBox, cursor, -12, -8, 1, 6, true, true);

        // Spawner #4: Abyss Grot / Stray on central observation console
        setRel(level, writeBox, cursor, -18, -9, 0, bismuth);
        EntityType<?> westGalleryMob = random.nextBoolean() ? resolveAbyssGrot(EntityType.STRAY) : EntityType.STRAY;
        placeSpawner(level, writeBox, random, -18, -8, 0, westGalleryMob);

        // Strictly indoor Crypt-Siphon Lanterns beneath solid dy = -2..-1 ceiling
        placeIndoorLantern(level, writeBox, cursor, -16, -3, -5, cryptSiphonLanternBlock(), true);
        placeIndoorLantern(level, writeBox, cursor, -16, -3, 5, cryptSiphonLanternBlock(), true);
        placeIndoorLantern(level, writeBox, cursor, -22, -3, 0, cryptSiphonLanternBlock(), true);
    }

    // =========================================================================
    // ROOM 11: DIVING_BELL_BUBBLE_SHAFT (-16, -22, 11, -10, -1, 18)
    // Vertical Abyss Glass dual Soul Sand (up) + Magma (down) bubble-column elevator shaft
    // =========================================================================
    private void buildDivingBellBubbleShaft(WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor) {
        BlockState slate = deepSeaSlate();
        BlockState basaltY = polishedBasalt(Direction.Axis.Y);
        BlockState planks = barrowPinePlanks();
        BlockState abyssGlass = abyssGlass();
        BlockState gill = lanternCapGill();
        BlockState soulSand = Blocks.SOUL_SAND.defaultBlockState();
        BlockState magma = Blocks.MAGMA_BLOCK.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -16; dx <= -10; dx++) {
            for (int dz = 11; dz <= 18; dz++) {
                boolean upTube = (dx == -14 && (dz == 14 || dz == 15));
                boolean downTube = (dx == -12 && (dz == 14 || dz == 15));
                boolean tubeDivider = (dx == -13 && (dz == 14 || dz == 15));
                boolean tubeCasing = (dx >= -15 && dx <= -11 && dz >= 13 && dz <= 16)
                        && !(upTube || downTube || tubeDivider);
                boolean tubeCorner = (dx == -15 || dx == -11) && (dz == 13 || dz == 16);

                setRel(level, writeBox, cursor, dx, -22, dz, slate);

                for (int dy = -21; dy <= -1; dy++) {
                    if (upTube) {
                        setRel(level, writeBox, cursor, dx, dy, dz, dy == -21 ? soulSand : water);
                    } else if (downTube) {
                        setRel(level, writeBox, cursor, dx, dy, dz, dy == -21 ? magma : water);
                    } else if (tubeDivider) {
                        setRel(level, writeBox, cursor, dx, dy, dz, (dy % 4 == 0) ? gill : abyssGlass);
                    } else if (tubeCasing) {
                        boolean midStepIn = (dz == 13 && (dx == -14 || dx == -12) && dy >= -8 && dy <= -7);
                        boolean lowStepOut = (dz == 16 && (dx == -14 || dx == -12) && dy >= -19 && dy <= -18);
                        if (midStepIn || lowStepOut) {
                            setRel(level, writeBox, cursor, dx, dy, dz, air);
                        } else if (dy == -21) {
                            setRel(level, writeBox, cursor, dx, dy, dz, slate);
                        } else {
                            setRel(level, writeBox, cursor, dx, dy, dz, tubeCorner ? basaltY : abyssGlass);
                        }
                    } else if (dz <= 12) {
                        // North mid-level vestibule connecting #10 WEST_PANOPTICON_GALLERY (dy = -9) to the bubble shaft!
                        boolean midVestibuleWalk = (dx >= -15 && dx <= -11);
                        if (dy == -9 && midVestibuleWalk) {
                            setRel(level, writeBox, cursor, dx, dy, dz, planks);
                        } else if (dy >= -8 && dy <= -5 && midVestibuleWalk) {
                            setRel(level, writeBox, cursor, dx, dy, dz, air);
                        } else if (dy == -4 && midVestibuleWalk && dz == 12) {
                            setRel(level, writeBox, cursor, dx, dy, dz, air);
                        } else {
                            setRel(level, writeBox, cursor, dx, dy, dz, agedAbyssalSlate(dx, dy, dz));
                        }
                    } else {
                        // South lower-level vestibule (dz = 17..18) opening South into #16 Moon-Pool & East into #9!
                        boolean lowWalk = (dx >= -15 && dx <= -10 && dz >= 17);
                        boolean eastShoreDoor = (dx == -10 && dz >= 16 && dz <= 18 && dy >= -19 && dy <= -16);
                        if (dy == -21) {
                            setRel(level, writeBox, cursor, dx, dy, dz, slate);
                        } else if (dy == -20 && (lowWalk || (dx == -10 && dz == 16))) {
                            setRel(level, writeBox, cursor, dx, dy, dz, planks);
                        } else if (eastShoreDoor || (dz >= 17 && dx >= -14 && dx <= -11 && dy >= -19 && dy <= -16)) {
                            setRel(level, writeBox, cursor, dx, dy, dz, air);
                        } else if (dz == 17 && dx >= -14 && dx <= -12 && dy >= -15 && dy <= -3) {
                            setRel(level, writeBox, cursor, dx, dy, dz, abyssGlass);
                        } else {
                            setRel(level, writeBox, cursor, dx, dy, dz, agedAbyssalSlate(dx, dy, dz));
                        }
                    }
                }
            }
        }

        // Strictly indoor lantern in the mid-level shaft vestibule beneath solid dy = -3..-1 ceiling
        placeIndoorLantern(level, writeBox, cursor, -13, -4, 12, cryptSiphonLanternBlock(), true);
    }

    // =========================================================================
    // ROOM 12: WEST_CITADEL_STAIRWELL (-28, -22, 11, -17, -1, 26)
    // Enclosed roofed dual-flight grand staircase: Upper #2 -> Mid #10 -> Lower Moon-Pool #16
    // =========================================================================
    private void buildWestCitadelStairwell(WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor) {
        BlockState slate = deepSeaSlate();
        BlockState basaltY = polishedBasalt(Direction.Axis.Y);
        BlockState planks = barrowPinePlanks();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -28; dx <= -17; dx++) {
            for (int dz = 11; dz <= 26; dz++) {
                boolean outerWall = (dx == -28 || dx == -17 || dz == 11 || dz == 26);
                boolean northMidDoor = (dz == 11 && dx >= -24 && dx <= -19);
                boolean eastLowerDoor = (dx == -17 && dz >= 21 && dz <= 25);

                // Determine active stair/landing floorY at (dx, dz):
                // 1) Inner Upper-to-Mid Flight (dx = -21..-19, dz = 11..19): dz=19->-1 .. dz=12->-8, dz=11..12->-9
                // 2) Mid Landing crossover (dx = -26..-18, dz = 11..12): floorY = -9
                // 3) Outer Mid-to-Lower Grand Flight (dx = -26..-23, dz = 13..23): dz=13->-10 .. dz=23->-20
                // 4) Lower Plaza Landing (dx = -26..-18, dz = 21..25 on East & dz = 23..25 across all): floorY = -20
                int floorY = Integer.MIN_VALUE;
                Direction stairDir = null;

                if (!outerWall) {
                    if (dz <= 12 && dx >= -26 && dx <= -18) {
                        floorY = -9;
                    } else if (dx >= -21 && dx <= -19 && dz >= 13 && dz <= 19) {
                        floorY = dz - 20; // dz=19->-1, ..., dz=13->-7 (smoothly meets -9 landing!)
                        stairDir = Direction.SOUTH;
                    } else if (dx >= -26 && dx <= -23 && dz >= 13 && dz <= 22) {
                        floorY = -9 - (dz - 12); // dz=13->-10, ..., dz=22->-19
                        stairDir = Direction.NORTH;
                    } else if ((dz >= 23 && dz <= 25 && dx >= -26 && dx <= -18)
                            || (dz >= 21 && dz <= 25 && dx >= -21 && dx <= -18)) {
                        floorY = -20;
                    }
                }

                for (int dy = -22; dy <= -1; dy++) {
                    if (northMidDoor && dy >= -8 && dy <= -5) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (eastLowerDoor && dy >= -19 && dy <= -15) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (floorY != Integer.MIN_VALUE) {
                        // Open headroom up to floorY + 5 (and open to dy = -1 for upper flight dz = 17..19 under #2!)
                        boolean openTopToUpperHall = (dx >= -21 && dx <= -19 && dz >= 16 && dz <= 19);
                        int maxAirY = openTopToUpperHall ? -1 : Math.min(-2, floorY + 6);
                        if (dy < floorY) {
                            setRel(level, writeBox, cursor, dx, dy, dz, slate);
                        } else if (dy == floorY) {
                            BlockState tread = (stairDir != null) ? barrowPineStair(stairDir, Half.BOTTOM) : planks;
                            setRel(level, writeBox, cursor, dx, dy, dz, tread);
                        } else if (dy <= maxAirY) {
                            setRel(level, writeBox, cursor, dx, dy, dz, air);
                        } else {
                            setRel(level, writeBox, cursor, dx, dy, dz, agedAbyssalSlate(dx, dy, dz));
                        }
                    } else {
                        BlockState w = (outerWall && (dx + dz) % 4 == 0 && dy < -1) ? basaltY : agedAbyssalSlate(dx, dy, dz);
                        setRel(level, writeBox, cursor, dx, dy, dz, w);
                    }
                }
            }
        }

        // Strictly indoor lanterns hung directly beneath solid Deep-Sea Slate ceiling blocks
        placeIndoorLantern(level, writeBox, cursor, -24, -4, 12, cryptSiphonLanternBlock(), true);
        placeIndoorLantern(level, writeBox, cursor, -24, -14, 24, cryptSiphonLanternBlock(), true);
    }

    // =========================================================================
    // ROOM 13: EAST_PANOPTICON_GALLERY (10, -11, -10, 26, -1, 10)
    // Mirror East panoramic Abyss Glass chasm gallery + cold-seep tank + Cache Chest #5 + Spawner #5
    // =========================================================================
    private void buildEastPanopticonGallery(
            WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor, RandomSource random
    ) {
        BlockState slate = deepSeaSlate();
        BlockState basaltY = polishedBasalt(Direction.Axis.Y);
        BlockState pineLogY = barrowPineLog(Direction.Axis.Y);
        BlockState planks = barrowPinePlanks();
        BlockState soulSand = Blocks.SOUL_SAND.defaultBlockState();
        BlockState seepStone = resolveBlock("cold_seep_vent", slate.getBlock()).defaultBlockState();
        BlockState abyssGlass = abyssGlass();
        BlockState gill = lanternCapGill();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = 10; dx <= 26; dx++) {
            for (int dz = -10; dz <= 10; dz++) {
                boolean outerWall = (dx == 10 || dx == 26 || dz == -10 || dz == 10);
                boolean westChasmWindow = (dx == 10 && dz >= -7 && dz <= 8 && dz != -3 && dz != 3);
                boolean northUndervaultDoor = (dx == 10 && (dz == -10 || dz == -9));
                boolean southStairDoor = (dz == 10 && dx >= 17 && dx <= 22);

                // East Upper-to-Mid Stairwell descending from #6 (dx = 15..17, dz = -4..4 -> dy = -1..-9)
                boolean upperStairFlight = (dx >= 15 && dx <= 17 && dz >= -4 && dz <= 3);
                int stairY = -5 - dz; // dz=-4->-1, ..., dz=3->-8

                // Recessed Cold-Seep Bubble Vent Tank (dx = 21..23, dz = -3..1)
                boolean seepPool = (dx >= 21 && dx <= 23 && dz >= -3 && dz <= 1);

                setRel(level, writeBox, cursor, dx, -11, dz, slate);
                if (seepPool) {
                    setRel(level, writeBox, cursor, dx, -10, dz, ((dx + dz) & 1) == 0 ? soulSand : seepStone);
                    setRel(level, writeBox, cursor, dx, -9, dz, water);
                } else {
                    setRel(level, writeBox, cursor, dx, -10, dz, slate);
                    setRel(level, writeBox, cursor, dx, -9, dz, outerWall ? agedAbyssalSlate(dx, -9, dz) : planks);
                }

                for (int dy = -8; dy <= -1; dy++) {
                    if ((northUndervaultDoor || southStairDoor) && dy <= -5) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (westChasmWindow && dy >= -7 && dy <= -4) {
                        setRel(level, writeBox, cursor, dx, dy, dz, abyssGlass);
                    } else if (upperStairFlight) {
                        if (dy < stairY) {
                            setRel(level, writeBox, cursor, dx, dy, dz, slate);
                        } else if (dy == stairY) {
                            setRel(level, writeBox, cursor, dx, dy, dz, barrowPineStair(Direction.NORTH, Half.BOTTOM));
                        } else {
                            setRel(level, writeBox, cursor, dx, dy, dz, air);
                        }
                    } else if (dx >= 15 && dx <= 17 && dz == 4 && dy >= -2) {
                        // Headroom clearance at bottom of upper stair flight!
                        setRel(level, writeBox, cursor, dx, dy, dz, dy == -1 ? slate : air);
                    } else if (dy >= -2) {
                        setRel(level, writeBox, cursor, dx, dy, dz, agedAbyssalSlate(dx, dy, dz));
                    } else if (outerWall) {
                        boolean eastBacklight = (dx == 26 && dy >= -7 && dy <= -4 && dz >= -7 && dz <= 7 && dz % 4 != 0);
                        BlockState w = eastBacklight ? gill
                                : (((dx == 10 && (dz == -3 || dz == 3)) || (dx == 26 && dz % 4 == 0)) ? basaltY : agedAbyssalSlate(dx, dy, dz));
                        setRel(level, writeBox, cursor, dx, dy, dz, w);
                    } else if (dx == 25 && dy >= -7 && dy <= -4 && dz >= -7 && dz <= 7) {
                        setRel(level, writeBox, cursor, dx, dy, dz, (dz % 4 == 0) ? basaltY : abyssGlass);
                    } else {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Connected Barrow-Pine Fence mezzanine rail + Cold-Seep tank safety rail (dy = -8)
        setRel(level, writeBox, cursor, 12, -8, -8, pineLogY);
        setRel(level, writeBox, cursor, 12, -8, -5, pineLogY);
        placeFenceRunZ(level, writeBox, cursor, 12, -8, -7, -6, true, true);

        setRel(level, writeBox, cursor, 12, -8, 5, pineLogY);
        setRel(level, writeBox, cursor, 12, -8, 8, pineLogY);
        placeFenceRunZ(level, writeBox, cursor, 12, -8, 6, 7, true, true);

        setRel(level, writeBox, cursor, 20, -8, -4, pineLogY);
        setRel(level, writeBox, cursor, 20, -8, 2, pineLogY);
        placeFenceRunZ(level, writeBox, cursor, 20, -8, -3, 1, true, true);

        // Submerged Hadal Bell-Anemone + Spawner #5 (Drowned / Cryo-Stalker) + Cache Chest #5
        setRel(level, writeBox, cursor, 22, -9, -1, hadalBellAnemone(true));
        EntityType<?> eastArmoryMob = random.nextBoolean()
                ? EntityType.DROWNED
                : resolveEntityType(CRYO_STALKER_ID, EntityType.DROWNED);
        placeSpawner(level, writeBox, random, 19, -8, 6, eastArmoryMob);

        setRel(level, writeBox, cursor, 24, -9, -7, seepStone);
        setRel(level, writeBox, cursor, 24, -8, -8, barrowPineBarrel(Direction.WEST));
        placeBarrowPineLootChest(level, writeBox, random, 24, -8, -7, Direction.WEST, CACHE_LOOT_TABLE);

        // Strictly indoor lanterns beneath solid dy = -2..-1 ceiling
        placeIndoorLantern(level, writeBox, cursor, 18, -3, -6, cryptSiphonLanternBlock(), true);
        placeIndoorLantern(level, writeBox, cursor, 18, -3, 6, cryptSiphonLanternBlock(), true);
    }

    // =========================================================================
    // ROOM 14: EAST_CITADEL_STAIRWELL (10, -22, 11, 26, -1, 24)
    // Symmetric enclosed roofed grand staircase from #13 (dy=-9) down to Lower Plaza (dy=-20)
    // =========================================================================
    private void buildEastCitadelStairwell(WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor) {
        BlockState slate = deepSeaSlate();
        BlockState basaltY = polishedBasalt(Direction.Axis.Y);
        BlockState pineLogY = barrowPineLog(Direction.Axis.Y);
        BlockState planks = barrowPinePlanks();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = 10; dx <= 26; dx++) {
            for (int dz = 11; dz <= 24; dz++) {
                boolean outerWall = (dx == 10 || dx == 26 || dz == 11 || dz == 24);
                boolean northMidDoor = (dz == 11 && dx >= 17 && dx <= 22);
                boolean southSanctumDoor = (dz == 24 && dx >= 16 && dx <= 21);
                boolean westMoonPoolDoor = (dx == 10 && dz >= 20 && dz <= 23);
                boolean westShoreDoor = (dx == 10 && dz >= 16 && dz <= 18);

                int floorY = Integer.MIN_VALUE;
                boolean isStep = false;
                if (!outerWall) {
                    if (dz <= 12 && dx >= 16 && dx <= 23) {
                        floorY = -9;
                    } else if (dz >= 13 && dz <= 22 && dx >= 16 && dx <= 23) {
                        floorY = -9 - (dz - 12); // dz=13->-10 .. dz=22->-19
                        isStep = true;
                    } else if ((dz >= 23 && dx >= 11 && dx <= 24) || (dx >= 11 && dx <= 15 && dz >= 16)) {
                        floorY = -20;
                    }
                }

                for (int dy = -22; dy <= -1; dy++) {
                    if (northMidDoor && dy >= -8 && dy <= -5) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if ((southSanctumDoor || westMoonPoolDoor) && dy >= -19 && dy <= -15) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (westShoreDoor && dy >= -19 && dy <= -16) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (floorY != Integer.MIN_VALUE) {
                        int maxAirY = Math.min(-2, floorY + 6);
                        if (dy < floorY) {
                            setRel(level, writeBox, cursor, dx, dy, dz, slate);
                        } else if (dy == floorY) {
                            BlockState tread = (isStep && dx >= 17 && dx <= 22)
                                    ? barrowPineStair(Direction.NORTH, Half.BOTTOM) : planks;
                            setRel(level, writeBox, cursor, dx, dy, dz, tread);
                        } else if (dy <= maxAirY) {
                            setRel(level, writeBox, cursor, dx, dy, dz, air);
                        } else {
                            setRel(level, writeBox, cursor, dx, dy, dz, agedAbyssalSlate(dx, dy, dz));
                        }
                    } else {
                        BlockState w = (outerWall && (dx + dz) % 4 == 0 && dy < -1) ? basaltY : agedAbyssalSlate(dx, dy, dz);
                        setRel(level, writeBox, cursor, dx, dy, dz, w);
                    }
                }
            }
        }

        // Connected Barrow-Pine Fence balustrade along lower landing side (dy = -19)
        setRel(level, writeBox, cursor, 15, -19, 17, pineLogY);
        setRel(level, writeBox, cursor, 15, -19, 22, pineLogY);
        placeFenceRunZ(level, writeBox, cursor, 15, -19, 18, 21, true, true);

        // Strictly indoor lanterns hung directly beneath solid Deep-Sea Slate ceiling blocks
        placeIndoorLantern(level, writeBox, cursor, 19, -4, 12, cryptSiphonLanternBlock(), true);
        placeIndoorLantern(level, writeBox, cursor, 19, -14, 23, cryptSiphonLanternBlock(), true);
    }

    // =========================================================================
    // ROOM 15: NORTH_ROOT_UNDERVAULT (-9, -22, -26, 9, -1, -9)
    // Calcified root-ribbed deep grotto + dy=-9 perimeter bridge uniting #10 & #13 + Spawner #6
    // =========================================================================
    private void buildNorthRootUndervault(
            WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor, RandomSource random
    ) {
        BlockState slate = deepSeaSlate();
        BlockState pineLogY = barrowPineLog(Direction.Axis.Y);
        BlockState planks = barrowPinePlanks();
        BlockState bismuth = resolveBlock("bismuth_block", Blocks.PRISMARINE_BRICKS).defaultBlockState();
        BlockState gill = lanternCapGill();
        BlockState soulSand = Blocks.SOUL_SAND.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -9; dx <= 9; dx++) {
            int absX = Math.abs(dx);
            for (int dz = -26; dz <= -9; dz++) {
                boolean outerWall = (absX == 9 || dz == -26 || dz == -9);
                boolean sidePanopticonDoors = (absX == 9 && (dz == -10 || dz == -9));
                boolean southChasmArch = (dz == -9 && absX <= 4);

                boolean onRootBridge = (dz >= -12 && dz <= -9 && absX <= 8)
                        || (absX <= 3 && dz >= -21 && dz <= -12);

                // 1. Deep Flooded Root Grotto (dy = -22..-14)
                if (absX == 9 || dz == -26 || (dz == -9 && absX >= 4)) {
                    for (int dy = -22; dy <= -14; dy++) {
                        BlockState rib = ((dx + dy + dz) % 5 == 0) ? gill : petrifiedRootStone(dx, dy, dz);
                        setRel(level, writeBox, cursor, dx, dy, dz, rib);
                    }
                } else {
                    boolean vent = (absX == 4 && dz == -18);
                    setRel(level, writeBox, cursor, dx, -22, dz, vent ? soulSand : (((dx + dz) % 3 == 0) ? gill : slate));
                    for (int dy = -21; dy <= -14; dy++) {
                        boolean rootPillar = (absX == 3 && (dz == -21 || dz == -13));
                        setRel(level, writeBox, cursor, dx, dy, dz, rootPillar ? petrifiedRootStone(dx, dy, dz) : water);
                    }
                }

                // 2. Mid-Story Calcified Root Bridge (dy = -9) & Vaulted Grotto Ceiling (dy = -13..-1)
                for (int dy = -13; dy <= -1; dy++) {
                    if ((sidePanopticonDoors && dy >= -8 && dy <= -5)
                            || (southChasmArch && dy >= -8 && dy <= -4)) {
                        setRel(level, writeBox, cursor, dx, dy, dz, dy == -9 ? planks : air);
                    } else if (dy >= -2) {
                        setRel(level, writeBox, cursor, dx, dy, dz, agedAbyssalSlate(dx, dy, dz));
                    } else if (outerWall) {
                        setRel(level, writeBox, cursor, dx, dy, dz,
                                ((dx + dz) % 3 == 0) ? petrifiedRootStone(dx, dy, dz) : agedAbyssalSlate(dx, dy, dz));
                    } else if (dy == -10 && onRootBridge) {
                        setRel(level, writeBox, cursor, dx, dy, dz, petrifiedRootStone(dx, dy, dz));
                    } else if (dy == -9 && onRootBridge) {
                        setRel(level, writeBox, cursor, dx, dy, dz, (absX <= 1 && dz == -18) ? bismuth : planks);
                    } else {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Connected Barrow-Pine Fence railings along the North shrine spur (dy = -8)
        for (int sx : new int[]{-3, 3}) {
            setRel(level, writeBox, cursor, sx, -8, -21, pineLogY);
            setRel(level, writeBox, cursor, sx, -8, -13, pineLogY);
            placeFenceRunZ(level, writeBox, cursor, sx, -8, -20, -14, true, true);
        }

        // Submerged Hadal Bell-Anemones + Spawner #6 (Barrow Wight Golem / Abyss Grot)
        setRel(level, writeBox, cursor, -5, -21, -20, hadalBellAnemone(true));
        setRel(level, writeBox, cursor, 5, -21, -20, hadalBellAnemone(true));

        EntityType<?> undervaultMob = random.nextBoolean()
                ? resolveEntityType(BARROW_WIGHT_GOLEM_ID, EntityType.STRAY)
                : resolveAbyssGrot(EntityType.STRAY);
        placeSpawner(level, writeBox, random, 0, -8, -18, undervaultMob);

        // Strictly indoor Spore-Warden Lanterns beneath solid dy = -2..-1 ceiling
        placeIndoorLantern(level, writeBox, cursor, -4, -3, -11, sporeWardenLanternBlock(), true);
        placeIndoorLantern(level, writeBox, cursor, 4, -3, -11, sporeWardenLanternBlock(), true);
    }

    // =========================================================================
    // ROOM 16: LEVIATHAN_MOON_POOL_ARENA (-16, -24, 19, 9, -8, 38)
    // Roofed vault + glowing Leviathan Moon-Pool + connected railings + Glacial Hydra / Void Sea Serpent
    // =========================================================================
    private void buildLeviathanMoonPoolArena(
            WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor, RandomSource random
    ) {
        BlockState slate = deepSeaSlate();
        BlockState basaltY = polishedBasalt(Direction.Axis.Y);
        BlockState pineLogY = barrowPineLog(Direction.Axis.Y);
        BlockState planks = barrowPinePlanks();
        BlockState slabTop = barrowPineSlab(SlabType.TOP);
        BlockState abyssGlass = abyssGlass();
        BlockState gill = lanternCapGill();
        BlockState seaLantern = Blocks.SEA_LANTERN.defaultBlockState();
        BlockState soulSand = Blocks.SOUL_SAND.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -16; dx <= 9; dx++) {
            for (int dz = 19; dz <= 38; dz++) {
                boolean outerWall = (dx == -16 || dx == 9 || dz == 19 || dz == 38);
                boolean westStairDoor = (dx == -16 && dz >= 21 && dz <= 25);
                boolean northBubbleExit = (dz == 19 && dx >= -14 && dx <= -11);
                boolean northChasmInlet = (dz == 19 && dx >= -8 && dx <= 8);
                boolean eastStairDoor = (dx == 9 && dz >= 20 && dz <= 23);
                boolean eastSanctumPortal = (dx == 9 && dz >= 30 && dz <= 35);

                boolean inMoonPool = (dx >= -9 && dx <= 3 && dz >= 23 && dz <= 34);
                boolean northInletChannel = (dx >= -5 && dx <= 3 && dz >= 19 && dz <= 22);

                // 1. Glowing Leviathan Moon-Pool (water in dy = -23..-21) vs Perimeter Decks (dy = -20)
                if (inMoonPool) {
                    boolean bubble = ((dx == -7 || dx == 1) && (dz == 25 || dz == 32));
                    boolean brightSea = ((dx * 3 + dz * 5) % 4 == 0);
                    setRel(level, writeBox, cursor, dx, -24, dz,
                            bubble ? soulSand : (brightSea ? seaLantern : gill));
                    for (int dy = -23; dy <= -21; dy++) {
                        boolean climbLedge = (dy == -21) && (
                                ((dx == -9 || dx == 3) && dz >= 27 && dz <= 30)
                                || ((dz == 23 || dz == 34) && dx >= -4 && dx <= -2));
                        setRel(level, writeBox, cursor, dx, dy, dz, climbLedge ? slabTop : water);
                    }
                    setRel(level, writeBox, cursor, dx, -20, dz, air);
                } else if (northInletChannel) {
                    setRel(level, writeBox, cursor, dx, -24, dz, ((dx + dz) & 1) == 0 ? seaLantern : gill);
                    for (int dy = -23; dy <= -21; dy++) {
                        setRel(level, writeBox, cursor, dx, dy, dz, water);
                    }
                    // Arched Abyss Glass & Barrow-Pine walkway bridge at dz = 21..22 (dy = -20)
                    BlockState inletBridge = (dz >= 21) ? (Math.abs(dx + 1) <= 1 ? abyssGlass : planks) : air;
                    setRel(level, writeBox, cursor, dx, -20, dz, inletBridge);
                } else {
                    for (int dy = -24; dy <= -21; dy++) {
                        setRel(level, writeBox, cursor, dx, dy, dz, slate);
                    }
                    BlockState deck = outerWall ? agedAbyssalSlate(dx, -20, dz)
                            : (((dx + dz) % 5 == 0) ? planks : agedAbyssalSlate(dx, -20, dz));
                    setRel(level, writeBox, cursor, dx, -20, dz, deck);
                }

                // 2. Subterranean Arena Walls, Portals & Solid Slate Vault Ceiling (dy = -19..-8)
                for (int dy = -19; dy <= -8; dy++) {
                    if (dy >= -9) {
                        // Solid 2-layer slate ceiling across entire [-16..9] x [19..38] so 0 outdoor lanterns!
                        setRel(level, writeBox, cursor, dx, dy, dz, agedAbyssalSlate(dx, dy, dz));
                    } else if ((westStairDoor || eastStairDoor) && dy <= -15) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (northBubbleExit && dy <= -16) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (northChasmInlet && dy <= -11) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (eastSanctumPortal && dy <= -14) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (outerWall) {
                        BlockState w = ((dx == -16 || dz == 38) && (dx + dz) % 5 == 0)
                                ? basaltY : agedAbyssalSlate(dx, dy, dz);
                        setRel(level, writeBox, cursor, dx, dy, dz, w);
                    } else {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // 100% Connected Barrow-Pine Fence safety railings around the Leviathan Moon-Pool (dy = -19)
        // West rim (dx = -10, dz = 24..33 between log posts at dz = 23 & 34)
        setRel(level, writeBox, cursor, -10, -19, 23, pineLogY);
        setRel(level, writeBox, cursor, -10, -19, 34, pineLogY);
        placeFenceRunZ(level, writeBox, cursor, -10, -19, 24, 33, true, true);

        // South rim (dz = 35, dx = -9..2 between log posts at dx = -10 & 3)
        setRel(level, writeBox, cursor, -10, -19, 35, pineLogY);
        setRel(level, writeBox, cursor, 3, -19, 35, pineLogY);
        placeFenceRunX(level, writeBox, cursor, -9, 2, -19, 35, true, true);

        // East rim north of Sanctum portal (dx = 4, dz = 24..28 between log posts at dz = 23 & 29)
        setRel(level, writeBox, cursor, 4, -19, 23, pineLogY);
        setRel(level, writeBox, cursor, 4, -19, 29, pineLogY);
        placeFenceRunZ(level, writeBox, cursor, 4, -19, 24, 28, true, true);

        // Submerged Hadal Bell-Anemones + Strictly Indoor Lanterns beneath solid dy = -9..-8 roof
        setRel(level, writeBox, cursor, -8, -23, 24, hadalBellAnemone(true));
        setRel(level, writeBox, cursor, 2, -23, 33, hadalBellAnemone(true));

        placeIndoorLantern(level, writeBox, cursor, -12, -10, 24, cryptSiphonLanternBlock(), true);
        placeIndoorLantern(level, writeBox, cursor, -12, -10, 33, cryptSiphonLanternBlock(), true);
        placeIndoorLantern(level, writeBox, cursor, 6, -10, 24, sporeWardenLanternBlock(), true);
        placeIndoorLantern(level, writeBox, cursor, 6, -10, 35, sporeWardenLanternBlock(), true);

        // Persistent Glacial Hydra / Void Sea Serpent Moon-Pool Guardian!
        trySpawnMoonPoolGuardian(level, writeBox, random);
    }

    // =========================================================================
    // ROOM 17: GRAND_DIVING_BELL_SANCTUM (10, -24, 25, 26, -8, 40)
    // Pressurized ocean-teal Abyss Glass Diving-Bell Dome + 3 Grand Sanctum barrow_pine_chests!
    // =========================================================================
    private void buildGrandDivingBellSanctum(
            WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor, RandomSource random
    ) {
        BlockState slate = deepSeaSlate();
        BlockState basaltY = polishedBasalt(Direction.Axis.Y);
        BlockState pineLogY = barrowPineLog(Direction.Axis.Y);
        BlockState planks = barrowPinePlanks();
        BlockState bismuth = resolveBlock("bismuth_block", Blocks.PRISMARINE_BRICKS).defaultBlockState();
        BlockState abyssGlass = abyssGlass();
        BlockState gill = lanternCapGill();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = 10; dx <= 26; dx++) {
            int rx = dx - 18;
            int absX = Math.abs(rx);
            for (int dz = 25; dz <= 40; dz++) {
                int rz = dz - 33;
                int absZ = Math.abs(rz);
                int octDist = Math.max(absX, absZ) + Math.min(absX, absZ) / 2;

                boolean westArenaPortal = (dx == 10 && dz >= 30 && dz <= 35);
                boolean northStairPortal = (dz == 25 && dx >= 16 && dx <= 21);

                for (int dy = -24; dy <= -22; dy++) {
                    setRel(level, writeBox, cursor, dx, dy, dz, slate);
                }

                boolean glowRing = (octDist >= 3 && octDist <= 4) || (absX == 0 && absZ == 0);
                setRel(level, writeBox, cursor, dx, -21, dz, glowRing ? gill : slate);
                BlockState floor = glowRing ? abyssGlass
                        : ((absX <= 2 || absZ <= 2) ? planks : agedAbyssalSlate(dx, -20, dz));
                setRel(level, writeBox, cursor, dx, -20, dz, floor);

                for (int dy = -19; dy <= -8; dy++) {
                    if (dy == -8) {
                        // Solid subterranean protective vault cap over the Diving-Bell Dome!
                        setRel(level, writeBox, cursor, dx, dy, dz, agedAbyssalSlate(dx, dy, dz));
                    } else if (westArenaPortal && dy <= -14) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (northStairPortal && dy <= -15) {
                        setRel(level, writeBox, cursor, dx, dy, dz, air);
                    } else if (dx == 10 || dx == 26 || dz == 25 || dz == 40) {
                        BlockState w = ((absX == 4 || absZ == 4) && dy <= -10) ? basaltY : agedAbyssalSlate(dx, dy, dz);
                        setRel(level, writeBox, cursor, dx, dy, dz, w);
                    } else if (dy <= -15) {
                        // Lower pressurized Abyss Glass cylinder drum (octDist >= 8)
                        if (octDist >= 9) {
                            setRel(level, writeBox, cursor, dx, dy, dz, agedAbyssalSlate(dx, dy, dz));
                        } else if (octDist == 8) {
                            boolean rib = (absX <= 1 || absZ <= 1);
                            setRel(level, writeBox, cursor, dx, dy, dz, rib ? basaltY : abyssGlass);
                        } else {
                            setRel(level, writeBox, cursor, dx, dy, dz, air);
                        }
                    } else {
                        // Hemispherical ocean-teal Abyss Glass Diving-Bell Dome (dy = -14..-9)
                        int domeRadius = 8 - (dy + 14); // dy=-14->8, -13->7, -12->6, -11->5, -10->4, -9->3
                        if (octDist > domeRadius + 1) {
                            setRel(level, writeBox, cursor, dx, dy, dz, agedAbyssalSlate(dx, dy, dz));
                        } else if (octDist >= domeRadius || dy == -9) {
                            boolean meridianRib = (absX <= 1 || absZ <= 1);
                            setRel(level, writeBox, cursor, dx, dy, dz, meridianRib ? slate : abyssGlass);
                        } else {
                            setRel(level, writeBox, cursor, dx, dy, dz, air);
                        }
                    }
                }
            }
        }

        // Connected Barrow-Pine Fence ceremonial balustrades inside the Diving-Bell Dome (dy = -19)
        for (int sx : new int[]{14, 22}) {
            setRel(level, writeBox, cursor, sx, -19, 28, pineLogY);
            setRel(level, writeBox, cursor, sx, -19, 32, pineLogY);
            placeFenceRunZ(level, writeBox, cursor, sx, -19, 29, 31, true, true);
        }

        // Semicircular Grand Sanctum Treasure Dais (dy = -19) + 3 Grand Sanctum barrow_pine_chests!
        for (int dx = 14; dx <= 22; dx++) {
            for (int dz = 35; dz <= 37; dz++) {
                if ((dx == 14 || dx == 22) && dz == 37) {
                    continue;
                }
                boolean chestPedestal = (dx == 15 && dz == 35) || (dx == 18 && dz == 37) || (dx == 21 && dz == 35);
                setRel(level, writeBox, cursor, dx, -19, dz, chestPedestal ? bismuth : slate);
            }
        }
        placeBarrowPineLootChest(level, writeBox, random, 15, -18, 35, Direction.NORTH, SANCTUM_LOOT_TABLE);
        placeBarrowPineLootChest(level, writeBox, random, 18, -18, 37, Direction.NORTH, SANCTUM_LOOT_TABLE);
        placeBarrowPineLootChest(level, writeBox, random, 21, -18, 35, Direction.NORTH, SANCTUM_LOOT_TABLE);

        // Decorative Barrow-Pine supply casks & potted abyssal flora flanking the dais
        setRel(level, writeBox, cursor, 14, -18, 35, barrowPineBarrel(Direction.NORTH));
        setRel(level, writeBox, cursor, 22, -18, 35, barrowPineBarrel(Direction.NORTH));
        setRel(level, writeBox, cursor, 16, -18, 37, resolveBlock("potted_barrow_pine_sapling", Blocks.POTTED_SPRUCE_SAPLING).defaultBlockState());
        setRel(level, writeBox, cursor, 20, -18, 37, resolveBlock("potted_abyssal_lantern_cap_mushroom", Blocks.POTTED_WARPED_FUNGUS).defaultBlockState());

        // Strictly indoor lanterns under the Diving-Bell Dome ribs
        setRel(level, writeBox, cursor, 15, -12, 33, slate);
        placeIndoorLantern(level, writeBox, cursor, 15, -13, 33, cryptSiphonLanternBlock(), true);
        setRel(level, writeBox, cursor, 21, -12, 33, slate);
        placeIndoorLantern(level, writeBox, cursor, 21, -13, 33, cryptSiphonLanternBlock(), true);
        placeIndoorLantern(level, writeBox, cursor, 18, -10, 33, sporeWardenLanternBlock(), true);
    }

    // =========================================================================
    // ESSENCE FLUID, GUARDIAN, CHEST, SPAWNER, FENCE & PALETTE HELPERS
    // =========================================================================
    private static Block resolveDilutedEssenceFluidBlock() {
        Block fromReg = resolveBlock("diluted_essence_fluid_block", Blocks.AIR);
        if (fromReg != Blocks.AIR) {
            return fromReg;
        }
        try {
            if (ModBlocks.DILUTED_ESSENCE_FLUID_BLOCK.isPresent()) {
                return ModBlocks.DILUTED_ESSENCE_FLUID_BLOCK.get();
            }
        } catch (Throwable ignored) {
        }
        return Blocks.WATER;
    }

    private void placeAbyssDilutedEssenceFluid(
            WorldGenLevel level, BoundingBox writeBox, int dx, int dy, int dz, BlockState essenceFluidState
    ) {
        int wx = this.originX + dx;
        int wy = this.baseY + dy;
        int wz = this.originZ + dz;
        if (!writeBox.isInside(wx, wy, wz)) {
            return;
        }
        BlockPos fluidPos = new BlockPos(wx, wy, wz);
        level.setBlock(fluidPos, essenceFluidState, Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(fluidPos) instanceof DilutedEssenceFluidBlockEntity fluidBe) {
            fluidBe.setEssenceType(EssenceType.ABYSS);
            try {
                fluidBe.addCharge(8);
            } catch (Throwable ignored) {
                // Safe guard when @ExpectPlatform config is uninitialized in headless tests
            }
        }
    }

    private void trySpawnMoonPoolGuardian(WorldGenLevel level, BoundingBox writeBox, RandomSource random) {
        if (this.spawnedMoonPoolGuardian) {
            return;
        }
        int anchorX = this.originX - 3;
        int anchorY = this.baseY - 21;
        int anchorZ = this.originZ + 28;
        if (!writeBox.isInside(anchorX, anchorY, anchorZ)) {
            return;
        }
        this.spawnedMoonPoolGuardian = true;

        boolean chooseSerpent = random.nextBoolean();
        Optional<EntityType<?>> primaryOpt = BuiltInRegistries.ENTITY_TYPE.getOptional(
                chooseSerpent ? VOID_SEA_SERPENT_ID : GLACIAL_HYDRA_ID);
        Optional<EntityType<?>> fallbackOpt = BuiltInRegistries.ENTITY_TYPE.getOptional(
                chooseSerpent ? GLACIAL_HYDRA_ID : VOID_SEA_SERPENT_ID);
        Optional<EntityType<?>> chosenOpt = primaryOpt.isPresent() ? primaryOpt : fallbackOpt;
        if (chosenOpt.isEmpty()) {
            return;
        }

        EntityType<?> chosenType = chosenOpt.get();
        boolean isSerpent = BuiltInRegistries.ENTITY_TYPE.getOptional(VOID_SEA_SERPENT_ID)
                .map(t -> t == chosenType).orElse(false);

        double spawnX = this.originX - 2.5D;
        double spawnY = isSerpent ? (this.baseY - 22.0D) : (this.baseY - 19.0D);
        double spawnZ = isSerpent ? (this.originZ + 28.5D) : (this.originZ + 36.5D);

        try {
            Entity entity = chosenType.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
            if (entity instanceof Mob mob) {
                mob.setPos(spawnX, spawnY, spawnZ);
                mob.setPersistenceRequired();
                level.addFreshEntityWithPassengers(mob);
            }
        } catch (Throwable ignored) {
            // Safe no-op in headless verification proxies where getLevel() is null
        }
    }

    private void placeBarrowPineLootChest(
            WorldGenLevel level, BoundingBox writeBox, RandomSource random,
            int dx, int dy, int dz, Direction facing, ResourceKey<LootTable> lootTable
    ) {
        int wx = this.originX + dx;
        int wy = this.baseY + dy;
        int wz = this.originZ + dz;
        if (!writeBox.isInside(wx, wy, wz)) {
            return;
        }
        BlockPos chestPos = new BlockPos(wx, wy, wz);
        Block chestBlock = resolveBlock("barrow_pine_chest", Blocks.CHEST);
        BlockState chestState = chestBlock.defaultBlockState();
        if (chestState.hasProperty(ChestBlock.FACING)) {
            chestState = chestState.setValue(ChestBlock.FACING, facing);
        }
        chestState = nonWaterlogged(chestState);
        level.setBlock(chestPos, chestState, Block.UPDATE_CLIENTS);
        RandomizableContainer.setBlockEntityLootTable(level, random, chestPos, lootTable);
    }

    private void placeSpawner(
            WorldGenLevel level, BoundingBox writeBox, RandomSource random,
            int dx, int dy, int dz, EntityType<?> entityType
    ) {
        int wx = this.originX + dx;
        int wy = this.baseY + dy;
        int wz = this.originZ + dz;
        if (!writeBox.isInside(wx, wy, wz)) {
            return;
        }
        BlockPos spawnerPos = new BlockPos(wx, wy, wz);
        level.setBlock(spawnerPos, Blocks.SPAWNER.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        BlockEntity be = level.getBlockEntity(spawnerPos);
        if (be instanceof SpawnerBlockEntity spawner) {
            spawner.setEntityId(entityType, random);
        }
    }

    private void placeIndoorLantern(
            WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor,
            int dx, int dy, int dz, Block lanternBlock, boolean hanging
    ) {
        // Guarantee solid non-air ceiling support directly above every lantern inside this room!
        if (dy + 1 <= this.roomType.maxDy) {
            int upX = this.originX + dx;
            int upY = this.baseY + dy + 1;
            int upZ = this.originZ + dz;
            if (writeBox.isInside(upX, upY, upZ)) {
                cursor.set(upX, upY, upZ);
                if (level.getBlockState(cursor).isAir()) {
                    level.setBlock(cursor.immutable(), deepSeaSlate(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
            }
        }

        BlockState st = lanternBlock.defaultBlockState();
        if (st.hasProperty(LanternBlock.HANGING)) {
            st = st.setValue(LanternBlock.HANGING, hanging);
        } else if (st.hasProperty(BlockStateProperties.HANGING)) {
            st = st.setValue(BlockStateProperties.HANGING, hanging);
        } else {
            Property<?> p = lanternBlock.getStateDefinition().getProperty("hanging");
            if (p instanceof BooleanProperty bp) {
                st = st.setValue(bp, hanging);
            }
        }
        setRel(level, writeBox, cursor, dx, dy, dz, nonWaterlogged(st));
    }

    private void placeFenceRunX(
            WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor,
            int minDx, int maxDx, int dy, int dz, boolean connectWestEnd, boolean connectEastEnd
    ) {
        BlockState base = nonWaterlogged(resolveBlock("barrow_pine_fence", Blocks.SPRUCE_FENCE).defaultBlockState());
        for (int dx = minDx; dx <= maxDx; dx++) {
            boolean west = (dx > minDx) || connectWestEnd;
            boolean east = (dx < maxDx) || connectEastEnd;
            BlockState st = base;
            if (st.hasProperty(CrossCollisionBlock.WEST)) {
                st = st.setValue(CrossCollisionBlock.WEST, west);
            }
            if (st.hasProperty(CrossCollisionBlock.EAST)) {
                st = st.setValue(CrossCollisionBlock.EAST, east);
            }
            setRel(level, writeBox, cursor, dx, dy, dz, st);
        }
    }

    private void placeFenceRunZ(
            WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor,
            int dx, int dy, int minDz, int maxDz, boolean connectNorthEnd, boolean connectSouthEnd
    ) {
        BlockState base = nonWaterlogged(resolveBlock("barrow_pine_fence", Blocks.SPRUCE_FENCE).defaultBlockState());
        for (int dz = minDz; dz <= maxDz; dz++) {
            boolean north = (dz > minDz) || connectNorthEnd;
            boolean south = (dz < maxDz) || connectSouthEnd;
            BlockState st = base;
            if (st.hasProperty(CrossCollisionBlock.NORTH)) {
                st = st.setValue(CrossCollisionBlock.NORTH, north);
            }
            if (st.hasProperty(CrossCollisionBlock.SOUTH)) {
                st = st.setValue(CrossCollisionBlock.SOUTH, south);
            }
            setRel(level, writeBox, cursor, dx, dy, dz, st);
        }
    }

    private void connectRoomFencesSafely(WorldGenLevel level, BoundingBox writeBox) {
        try {
            BoundingBox connectBox = new BoundingBox(
                    Math.max(this.boundingBox.minX(), writeBox.minX() - 1),
                    this.boundingBox.minY(),
                    Math.max(this.boundingBox.minZ(), writeBox.minZ() - 1),
                    Math.min(this.boundingBox.maxX(), writeBox.maxX() + 1),
                    this.boundingBox.maxY(),
                    Math.min(this.boundingBox.maxZ(), writeBox.maxZ() + 1)
            );
            FenceConnectionHelper.connectFencesInBox(level, connectBox);
        } catch (Throwable ignored) {
            FenceConnectionHelper.connectFencesInBox(level, writeBox);
        }
    }

    private void placeAbyssRimeTendrilStrand(
            WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor,
            int dx, int topDy, int dz, int length
    ) {
        Block headBlock = resolveBlock("abyss_rime_tendril", Blocks.CAVE_VINES);
        Block bodyBlock = BuiltInRegistries.BLOCK.getOptional(
                        ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "abyss_rime_tendril_plant"))
                .orElse(headBlock == Blocks.CAVE_VINES ? Blocks.CAVE_VINES_PLANT : headBlock);

        for (int i = 0; i < length; i++) {
            boolean isTip = (i == length - 1);
            Block target = isTip ? headBlock : bodyBlock;
            BlockState st = target.defaultBlockState();
            if (st.hasProperty(BlockStateProperties.BERRIES)) {
                st = st.setValue(BlockStateProperties.BERRIES, isTip || (i % 2 == 0));
            }
            Property<?> tipProp = target.getStateDefinition().getProperty("tip");
            if (tipProp instanceof BooleanProperty bp) {
                st = st.setValue(bp, isTip);
            }
            setRel(level, writeBox, cursor, dx, topDy - i, dz, nonWaterlogged(st));
        }
    }

    private static BlockState abyssalLichen(Direction attachFace, boolean waterlogged) {
        Block lichen = resolveBlock("abyssal_lichen", Blocks.GLOW_LICHEN);
        BlockState st = lichen.defaultBlockState();
        for (BooleanProperty prop : new BooleanProperty[]{
                BlockStateProperties.NORTH, BlockStateProperties.SOUTH,
                BlockStateProperties.EAST, BlockStateProperties.WEST,
                BlockStateProperties.UP, BlockStateProperties.DOWN
        }) {
            if (st.hasProperty(prop)) {
                st = st.setValue(prop, false);
            }
        }
        BooleanProperty targetProp = switch (attachFace) {
            case NORTH -> BlockStateProperties.NORTH;
            case SOUTH -> BlockStateProperties.SOUTH;
            case EAST -> BlockStateProperties.EAST;
            case WEST -> BlockStateProperties.WEST;
            case UP -> BlockStateProperties.UP;
            case DOWN -> BlockStateProperties.DOWN;
        };
        if (st.hasProperty(targetProp)) {
            st = st.setValue(targetProp, true);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, waterlogged);
        }
        return st;
    }

    private static BlockState hadalBellAnemone(boolean waterlogged) {
        Block fallback = waterlogged ? Blocks.SEA_PICKLE : Blocks.WARPED_FUNGUS;
        Block anemone = resolveBlock("hadal_bell_anemone", fallback);
        BlockState st = anemone.defaultBlockState();
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, waterlogged);
        }
        return st;
    }

    /**
     * Calcified pale-grey Petrified Stone-Pine root & trunk palette
     * ({@code Calcite}, {@code Diorite}, {@code Polished Diorite}, {@code Andesite}, {@code Tuff}, {@code Polished Basalt}).
     */
    private static BlockState petrifiedRootStone(int dx, int dy, int dz) {
        int h = Math.floorMod(dx * 17 + dy * 29 + dz * 11, 12);
        if (h <= 4) {
            return Blocks.CALCITE.defaultBlockState();
        }
        if (h <= 7) {
            return Blocks.DIORITE.defaultBlockState();
        }
        if (h == 8) {
            return Blocks.POLISHED_DIORITE.defaultBlockState();
        }
        if (h == 9) {
            return Blocks.ANDESITE.defaultBlockState();
        }
        if (h == 10) {
            return Blocks.TUFF.defaultBlockState();
        }
        return polishedBasalt(Direction.Axis.Y);
    }

    private static BlockState agedAbyssalSlate(int dx, int dy, int dz) {
        int h = Math.floorMod(dx * 19 + dy * 31 + dz * 13, 12);
        if (h <= 6) {
            return deepSeaSlate();
        }
        if (h <= 8) {
            return Blocks.DEEPSLATE_TILES.defaultBlockState();
        }
        if (h <= 10) {
            return Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        }
        return Blocks.DARK_PRISMARINE.defaultBlockState();
    }

    private static BlockState deepSeaSlate() {
        return resolveBlock("deep_sea_slate", Blocks.DEEPSLATE_TILES).defaultBlockState();
    }

    private static BlockState crackedSlateWall() {
        return BuiltInRegistries.BLOCK.getOptional(
                        ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cracked_deep_sea_slate"))
                .or(() -> BuiltInRegistries.BLOCK.getOptional(
                        ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cracked_deep_sea_slate_bricks")))
                .orElse(Blocks.CRACKED_DEEPSLATE_TILES)
                .defaultBlockState();
    }

    private static BlockState abyssalChasmMoss() {
        return BuiltInRegistries.BLOCK.getOptional(
                        ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "abyssal_chasm_moss"))
                .or(() -> BuiltInRegistries.BLOCK.getOptional(
                        ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "barrow_moss")))
                .orElse(Blocks.MOSS_BLOCK)
                .defaultBlockState();
    }

    private static BlockState polishedBasalt(Direction.Axis axis) {
        return Blocks.POLISHED_BASALT.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    private static BlockState barrowPineLog(Direction.Axis axis) {
        BlockState st = resolveBlock("barrow_pine_log", Blocks.SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    private static BlockState strippedBarrowPineLog(Direction.Axis axis) {
        BlockState st = resolveBlock("stripped_barrow_pine_log", Blocks.STRIPPED_SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    private static BlockState barrowPinePlanks() {
        return resolveBlock("barrow_pine_planks", Blocks.SPRUCE_PLANKS).defaultBlockState();
    }

    private static BlockState barrowPineStair(Direction facing, Half half) {
        BlockState st = resolveBlock("barrow_pine_stairs", Blocks.SPRUCE_STAIRS).defaultBlockState();
        if (st.hasProperty(StairBlock.FACING)) {
            st = st.setValue(StairBlock.FACING, facing);
        }
        if (st.hasProperty(StairBlock.HALF)) {
            st = st.setValue(StairBlock.HALF, half);
        }
        return nonWaterlogged(st);
    }

    private static BlockState barrowPineSlab(SlabType type) {
        BlockState st = resolveBlock("barrow_pine_slab", Blocks.SPRUCE_SLAB).defaultBlockState();
        if (st.hasProperty(SlabBlock.TYPE)) {
            st = st.setValue(SlabBlock.TYPE, type);
        }
        return nonWaterlogged(st);
    }

    private static BlockState barrowPineBarrel(Direction facing) {
        BlockState st = resolveBlock("barrow_pine_barrel", Blocks.BARREL).defaultBlockState();
        if (st.hasProperty(BarrelBlock.FACING)) {
            st = st.setValue(BarrelBlock.FACING, facing);
        }
        return nonWaterlogged(st);
    }

    private static BlockState abyssGlass() {
        return nonWaterlogged(resolveBlock("abyss_glass", Blocks.CYAN_STAINED_GLASS).defaultBlockState());
    }

    private static BlockState lanternCapStem(Direction.Axis axis) {
        BlockState st = resolveBlock("abyssal_lantern_cap_stem", Blocks.MUSHROOM_STEM).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    private static BlockState lanternCapHyphae(Direction.Axis axis) {
        BlockState st = resolveBlock("abyssal_lantern_cap_hyphae", Blocks.WARPED_HYPHAE).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    private static BlockState lanternCapBlock() {
        return resolveBlock("abyssal_lantern_cap_block", Blocks.WARPED_WART_BLOCK).defaultBlockState();
    }

    private static BlockState lanternCapGill() {
        return resolveBlock("abyssal_lantern_cap_gill_block", Blocks.SEA_LANTERN).defaultBlockState();
    }

    private static BlockState lanternCapMushroom() {
        return nonWaterlogged(resolveBlock("abyssal_lantern_cap_mushroom", Blocks.WARPED_FUNGUS).defaultBlockState());
    }

    private static BlockState rimeCapMushroom() {
        return nonWaterlogged(resolveBlock("rime_cap_mushroom", Blocks.BROWN_MUSHROOM).defaultBlockState());
    }

    private static Block cryptSiphonLanternBlock() {
        return resolveBlock("crypt_siphon_lantern", Blocks.SOUL_LANTERN);
    }

    private static Block sporeWardenLanternBlock() {
        return resolveBlock("spore_warden_lantern", Blocks.SOUL_LANTERN);
    }

    private static BlockState nonWaterlogged(BlockState state) {
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            return state.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return state;
    }

    private static Block resolveBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path)).orElse(fallback);
    }

    private static EntityType<?> resolveAbyssGrot(EntityType<?> fallback) {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(ABYSS_GROT_ID)
                .or(() -> BuiltInRegistries.ENTITY_TYPE.getOptional(GROT_ID))
                .orElse(fallback);
    }

    private static EntityType<?> resolveEntityType(ResourceLocation id, EntityType<?> fallback) {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(fallback);
    }

    private static BoundingBox intersectBoxes(BoundingBox a, BoundingBox b) {
        int minX = Math.max(a.minX(), b.minX());
        int minY = Math.max(a.minY(), b.minY());
        int minZ = Math.max(a.minZ(), b.minZ());
        int maxX = Math.min(a.maxX(), b.maxX());
        int maxY = Math.min(a.maxY(), b.maxY());
        int maxZ = Math.min(a.maxZ(), b.maxZ());
        if (minX > maxX || minY > maxY || minZ > maxZ) {
            return null;
        }
        return new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private void setRel(
            WorldGenLevel level, BoundingBox writeBox, BlockPos.MutableBlockPos cursor,
            int dx, int dy, int dz, BlockState state
    ) {
        int wx = this.originX + dx;
        int wy = this.baseY + dy;
        int wz = this.originZ + dz;
        if (!writeBox.isInside(wx, wy, wz)) {
            return;
        }
        cursor.set(wx, wy, wz);
        level.setBlock(cursor, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }
}
