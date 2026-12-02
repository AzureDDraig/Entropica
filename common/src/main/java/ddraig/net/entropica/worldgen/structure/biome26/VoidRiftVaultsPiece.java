package ddraig.net.entropica.worldgen.structure.biome26;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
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
 * Modular 16-Room Subterranean Rift-Vault Generator for {@code Abyssal Rift-Vaults}:
 * spans {@code 156} blocks North-South ({@code dz = -82..+73}) x {@code 96} blocks West-East
 * ({@code dx = -48..+47}) x {@code 36} blocks vertically ({@code dy = -18..+17}) around {@code baseY ≈ 0}
 * with 16 strictly pairwise-disjoint bounding boxes safely inside Minecraft's {@code +/-128} structure window.
 */
public class VoidRiftVaultsPiece extends StructurePiece {

    public static final ResourceLocation PIECE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_rift_vaults_piece");

    public static final ResourceKey<LootTable> CACHE_LOOT_TABLE = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/void_rift_vaults_cache")
    );
    public static final ResourceKey<LootTable> SANCTUM_LOOT_TABLE = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/void_rift_vaults_sanctum")
    );

    private static final ResourceLocation VOID_SHADOW_GARGOYLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_shadow_gargoyle");
    private static final ResourceLocation VOID_RIFT_SHADE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_rift_shade");
    private static final ResourceLocation VOID_ARACHNE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_arachne");
    private static final ResourceLocation OBSIDIAN_GOLEM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "obsidian_golem");

    public enum RoomType {
        // 0: South Fissure-Wall Cliff Vestibule + Spawner #1 (Enderman) + Descent Stairs (dy = +8 -> 0)
        FISSURE_RIM_VESTIBULE(-11, 0, 52, 11, 17, 73),
        // 1: Colonnaded Void-Pillar Approach + 4 Void Gravity Traps + Spawner #2 (Stray/Skeleton)
        COLONNADED_RIFT_APPROACH(-6, -3, 28, 6, 7, 51),
        // 2: Open-Top/Open-Bottom Central Abyssal Chasm + Levitating Chained Pylon + Spawner #3 & #4
        CENTRAL_ABYSSAL_CHASM(-14, -16, -5, 14, 16, 27),
        // 3: Four-Way Void-Pillar Crossroads Rotunda + 2 Void Gravity Traps
        VOID_CROSSROADS_ROTUNDA(-9, -4, -19, 9, 8, -6),
        // 4: West Void-Gravity Trap Gauntlet (18m) + 6 Void Gravity Traps + Null-Field Bramble
        WEST_GRAVITY_TRAP_GAUNTLET(-27, -3, -17, -10, 6, -8),
        // 5: West Void-Crystal Geode Vault (21m) + Spawner #5 (Void-Rift Shade) + Chest #1
        WEST_CRYSTAL_GEODE_VAULT(-48, -4, -18, -28, 8, -7),
        // 6: East Void-Pillar Gallery (18m) + 2 Void Gravity Traps
        EAST_VOID_PILLAR_GALLERY(10, -3, -17, 27, 6, -8),
        // 7: East Silk-Spun Cavern (20m) + Spawner #6 (Void Arachne) + Chest #2 + Cracked False Wall
        EAST_ARACHNE_SILK_CAVERN(28, -4, -18, 47, 8, -7),
        // 8: Sealed Secret Vault behind Cracked fissured_void_rock Wall + Secret Chest #3
        EAST_CRACKED_SECRET_VAULT(34, -3, -28, 44, 5, -19),
        // 9: Descending Ceremonial Rift Stairs (dy = 0 -> -10)
        DESCENDING_RIFT_STAIRS(-5, -12, -39, 5, 4, -20),
        // 10: West Gargoyle Watch-Crypt flanking Rift Stairs + Spawner #7 (Void Shadow-Gargoyle)
        WEST_GARGOYLE_WATCH_CRYPT(-19, -12, -39, -6, -2, -27),
        // 11: East Arachne Watch-Crypt flanking Rift Stairs + Spawner #8 (Void Arachne)
        EAST_ARACHNE_WATCH_CRYPT(6, -12, -39, 19, -2, -27),
        // 12: Sunken Null-Horizon Sanctum + Persistent Obsidian Golem + Open Corbelled Stone Archway
        SUNKEN_NULL_HORIZON_SANCTUM(-10, -18, -66, 10, 0, -40),
        // 13: Sanctum West Aegis Aisle + 2 Void Gravity Traps
        SANCTUM_WEST_AEGIS_AISLE(-20, -13, -64, -11, -2, -42),
        // 14: Sanctum East Void Aisle + Hanging Void-Weaver Vines & Lanterns
        SANCTUM_EAST_VOID_AISLE(11, -13, -64, 20, -2, -42),
        // 15: Corbelled 3-Chest Aegis Treasury (#4, #5, #6)
        CORBELLED_AEGIS_TREASURY(-9, -13, -82, 9, -2, -67);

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
            return (idx >= 0 && idx < vals.length) ? vals[idx] : FISSURE_RIM_VESTIBULE;
        }
    }

    private final int originX;
    private final int baseY;
    private final int originZ;
    private final RoomType roomType;
    private boolean spawnedSanctumGolem;

    public VoidRiftVaultsPiece(int originX, int baseY, int originZ, RoomType roomType) {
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
        this.spawnedSanctumGolem = false;
    }

    public VoidRiftVaultsPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.roomType = RoomType.byOrdinal(tag.getIntOr("RoomIdx", 0));
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() - this.roomType.minDx);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() - this.roomType.minDy);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() - this.roomType.minDz);
        this.spawnedSanctumGolem = tag.getBooleanOr("SpawnedGolem", false);
    }

    private static StructurePieceType resolvePieceType() {
        return BuiltInRegistries.STRUCTURE_PIECE.getOptional(PIECE_ID).orElse(StructurePieceType.JIGSAW);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putInt("RoomIdx", this.roomType.ordinal());
        tag.putBoolean("SpawnedGolem", this.spawnedSanctumGolem);
    }

    public RoomType getRoomType() {
        return this.roomType;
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
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        switch (this.roomType) {
            case FISSURE_RIM_VESTIBULE -> buildFissureRimVestibule(level, chunkBox, cursor, random);
            case COLONNADED_RIFT_APPROACH -> buildColonnadedRiftApproach(level, chunkBox, cursor, random);
            case CENTRAL_ABYSSAL_CHASM -> buildCentralAbyssalChasm(level, chunkBox, cursor, random);
            case VOID_CROSSROADS_ROTUNDA -> buildVoidCrossroadsRotunda(level, chunkBox, cursor);
            case WEST_GRAVITY_TRAP_GAUNTLET -> buildWestGravityTrapGauntlet(level, chunkBox, cursor);
            case WEST_CRYSTAL_GEODE_VAULT -> buildWestCrystalGeodeVault(level, chunkBox, cursor, random);
            case EAST_VOID_PILLAR_GALLERY -> buildEastVoidPillarGallery(level, chunkBox, cursor);
            case EAST_ARACHNE_SILK_CAVERN -> buildEastArachneSilkCavern(level, chunkBox, cursor, random);
            case EAST_CRACKED_SECRET_VAULT -> buildEastCrackedSecretVault(level, chunkBox, cursor, random);
            case DESCENDING_RIFT_STAIRS -> buildDescendingRiftStairs(level, chunkBox, cursor);
            case WEST_GARGOYLE_WATCH_CRYPT -> buildWatchCrypt(level, chunkBox, cursor, random, true);
            case EAST_ARACHNE_WATCH_CRYPT -> buildWatchCrypt(level, chunkBox, cursor, random, false);
            case SUNKEN_NULL_HORIZON_SANCTUM -> buildSunkenNullHorizonSanctum(level, chunkBox, cursor);
            case SANCTUM_WEST_AEGIS_AISLE -> buildSanctumSideAisle(level, chunkBox, cursor, true);
            case SANCTUM_EAST_VOID_AISLE -> buildSanctumSideAisle(level, chunkBox, cursor, false);
            case CORBELLED_AEGIS_TREASURY -> buildCorbelledAegisTreasury(level, chunkBox, cursor, random);
        }
    }

    // =========================================================================
    // PIECE 0: SOUTH FISSURE-RIM CLIFF VESTIBULE + SPAWNER #1 (dz = 52..73, dy = 0..17)
    // =========================================================================
    private void buildFissureRimVestibule(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor, RandomSource random) {
        BlockState pillarY = voidPillar(Direction.Axis.Y);
        BlockState chiseled = chiseledVoidStone();
        BlockState aegis = aegisPlatedStone();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Fortified cliff-face bastion & upper portal hall (dx = -8..8, dz = 60..73, dy = 7..17)
        for (int dz = 60; dz <= 73; dz++) {
            for (int dx = -8; dx <= 8; dx++) {
                setRel(level, chunkBox, cursor, dx, 7, dz, aegis);
                setRel(level, chunkBox, cursor, dx, 8, dz, Math.abs(dx) <= 2 ? chiseled : agedVoidMasonry(dx, 8, dz));

                for (int dy = 9; dy <= 17; dy++) {
                    boolean southPortalOpen = (dz >= 71 && Math.abs(dx) <= 2 && dy <= 14);
                    boolean outerShell = (Math.abs(dx) >= 7 || dy >= 16 || (dz == 73 && !southPortalOpen));
                    if (southPortalOpen) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    } else if (outerShell) {
                        BlockState w = (Math.abs(dx) == 7 && dz % 4 == 0 && dy <= 15) ? pillarY : agedVoidMasonry(dx, dy, dz);
                        setRel(level, chunkBox, cursor, dx, dy, dz, w);
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Flanking monumental portal pylons at dx = -10..-9 & +9..+10, dz = 70..73
        for (int sx : new int[]{-10, 10}) {
            for (int dy = 4; dy <= 17; dy++) {
                setRel(level, chunkBox, cursor, sx, dy, 72, dy == 17 ? chiseled : pillarY);
                setRel(level, chunkBox, cursor, sx > 0 ? sx - 1 : sx + 1, dy, 72, aegis);
            }
        }

        // Spawner #1 (Enderman) in recessed Void alcove + Void Crystal Clusters + Lantern
        setRel(level, chunkBox, cursor, -5, 9, 66, chiseled);
        placeSpawner(level, chunkBox, random, -5, 10, 66, EntityType.ENDERMAN);
        setRel(level, chunkBox, cursor, 5, 10, 66, voidCrystalCluster(Direction.WEST));
        setRel(level, chunkBox, cursor, 0, 15, 66, eclipseLantern(true));

        // 2. Enclosed Descending Stairwell plunging from dy = 8 (dz = 60) down to dy = 0 (dz = 52)
        for (int step = 0; step <= 8; step++) {
            int dz = 60 - step;
            int floorY = 8 - step;
            for (int dx = -4; dx <= 4; dx++) {
                for (int f = floorY - 2; f < floorY; f++) {
                    if (f >= 0) {
                        setRel(level, chunkBox, cursor, dx, f, dz, aegis);
                    }
                }
                for (int dy = floorY; dy <= floorY + 6; dy++) {
                    if (Math.abs(dx) == 4 || dy == floorY + 6) {
                        setRel(level, chunkBox, cursor, dx, dy, dz,
                                (Math.abs(dx) == 4 && step % 3 == 0) ? pillarY : agedVoidMasonry(dx, dy, dz));
                    } else if (dy == floorY) {
                        BlockState tread = (step < 8)
                                ? deepslateStair(Direction.SOUTH, Half.BOTTOM)
                                : agedVoidMasonry(dx, dy, dz);
                        setRel(level, chunkBox, cursor, dx, dy, dz, tread);
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }
    }

    // =========================================================================
    // PIECE 1: COLONNADED RIFT APPROACH + 4 TRAPS + SPAWNER #2 (dz = 28..51, floor dy = 0)
    // =========================================================================
    private void buildColonnadedRiftApproach(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor, RandomSource random) {
        BlockState pillarY = voidPillar(Direction.Axis.Y);
        BlockState pillarX = voidPillar(Direction.Axis.X);
        BlockState chiseled = chiseledVoidStone();
        BlockState trap = gravityTrap();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dz = 28; dz <= 51; dz++) {
            boolean rib = (dz - 28) % 4 == 0;
            for (int dx = -6; dx <= 6; dx++) {
                setRel(level, chunkBox, cursor, dx, -2, dz, Blocks.DEEPSLATE.defaultBlockState());
                setRel(level, chunkBox, cursor, dx, -1, dz, aegisPlatedStone());

                // 4 Void Gravity Traps along the approach floor
                boolean isTrap = (Math.abs(dx) == 1 && (dz == 35 || dz == 43));
                setRel(level, chunkBox, cursor, dx, 0, dz, isTrap ? trap : agedVoidMasonry(dx, 0, dz));

                for (int dy = 1; dy <= 7; dy++) {
                    boolean outer = (Math.abs(dx) == 6 || dy == 7);
                    if (outer) {
                        BlockState w = (rib && Math.abs(dx) == 6) ? pillarY
                                : ((rib && dy == 7 && Math.abs(dx) <= 4) ? pillarX : agedVoidMasonry(dx, dy, dz));
                        setRel(level, chunkBox, cursor, dx, dy, dz, w);
                    } else if (rib && Math.abs(dx) == 4 && dy <= 6) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, dy == 6 ? chiseled : pillarY);
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Raised West Archer Gallery + Spawner #2 (Stray / Skeleton)
        for (int dz = 37; dz <= 41; dz++) {
            setRel(level, chunkBox, cursor, -5, 1, dz, agedVoidMasonry(-5, 1, dz));
            setRel(level, chunkBox, cursor, -4, 1, dz, deepslateSlab(SlabType.BOTTOM));
        }
        placeSpawner(level, chunkBox, random, -5, 2, 39,
                random.nextBoolean() ? EntityType.STRAY : EntityType.SKELETON);

        setRel(level, chunkBox, cursor, 5, 3, 33, voidCrystalCluster(Direction.WEST));
        setRel(level, chunkBox, cursor, 5, 3, 45, voidCrystalCluster(Direction.WEST));
        setRel(level, chunkBox, cursor, 0, 6, 40, eclipseLantern(true));
    }

    // =========================================================================
    // PIECE 2: CENTRAL ABYSSAL CHASM + LEVITATING CHAINED PYLON + SPAWNER #3 & #4
    // (dx = -14..14, dy = -16..16, dz = -5..27 — OPEN TOP & BOTTOM INTO BEDROCK FISSURE!)
    // =========================================================================
    private void buildCentralAbyssalChasm(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor, RandomSource random) {
        BlockState pillarY = voidPillar(Direction.Axis.Y);
        BlockState chiseled = chiseledVoidStone();
        BlockState aegis = aegisPlatedStone();
        BlockState obsidian = Blocks.OBSIDIAN.defaultBlockState();
        BlockState cryingObs = Blocks.CRYING_OBSIDIAN.defaultBlockState();
        BlockState crystalBlock = voidCrystalBlock();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Carve central chasm throat (dx = -8..8 left OPEN at dy = 16 & dy = -16 to merge seamlessly with Bedrock Fissure!)
        //    and build flanking cliff-side galleries along dx = -14..-9 and dx = 9..14
        for (int dz = -5; dz <= 27; dz++) {
            for (int dx = -14; dx <= 14; dx++) {
                int absX = Math.abs(dx);
                if (absX >= 10) {
                    // Outer cliff wall & rim ledge
                    for (int dy = -16; dy <= 16; dy++) {
                        if (absX == 14) {
                            setRel(level, chunkBox, cursor, dx, dy, dz,
                                    (dz % 6 == 0) ? pillarY : agedVoidMasonry(dx, dy, dz));
                        } else if (dy <= -1 || dy >= 13) {
                            setRel(level, chunkBox, cursor, dx, dy, dz, agedVoidMasonry(dx, dy, dz));
                        } else if (dy == 0 && absX <= 12) {
                            setRel(level, chunkBox, cursor, dx, dy, dz, agedVoidMasonry(dx, dy, dz));
                        } else if (absX == 13 && dy <= 12) {
                            setRel(level, chunkBox, cursor, dx, dy, dz, agedVoidMasonry(dx, dy, dz));
                        } else {
                            setRel(level, chunkBox, cursor, dx, dy, dz, air);
                        }
                    }
                    // Hang Void-Weaver Vines from side gallery brows (dy = 12 -> 9)
                    if (absX == 10 && Math.floorMod(dz * 7 + dx, 5) == 0) {
                        placeVineStrandRel(level, chunkBox, cursor, dx, 12, dz, 4);
                    }
                } else {
                    // Open central chasm throat: carve interior dy = -15..15 to AIR while leaving dy = -16 and dy = +16
                    // completely unsealed so the carved Bedrock Fissure continues straight above and below!
                    for (int dy = -15; dy <= 15; dy++) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // 2. South Cantilevered Chasm Walkway (dz = 12..27, dx = -2..2, dy = 0) + Spawner #4 (Void-Rift Shade)
        for (int dz = 11; dz <= 27; dz++) {
            for (int dx = -2; dx <= 2; dx++) {
                BlockState deck = (Math.abs(dx) == 2 && dz % 3 == 0) ? chiseled : agedVoidMasonry(dx, 0, dz);
                setRel(level, chunkBox, cursor, dx, 0, dz, deck);
                if (dz % 5 == 0 && Math.abs(dx) <= 1) {
                    setRel(level, chunkBox, cursor, dx, -1, dz, aegis);
                }
            }
        }
        // East chasm sentry spur at (3..6, 0, 18..22) + Spawner #4 (Void-Rift Shade)!
        for (int dx = 3; dx <= 6; dx++) {
            for (int dz = 18; dz <= 22; dz++) {
                setRel(level, chunkBox, cursor, dx, 0, dz, dx == 6 ? chiseled : agedVoidMasonry(dx, 0, dz));
                setRel(level, chunkBox, cursor, dx, -1, dz, aegis);
            }
        }
        placeSpawner(level, chunkBox, random, 5, 1, 20, resolveEntityType(VOID_RIFT_SHADE_ID, EntityType.ENDERMAN));

        // North Chasm Causeway connecting Pylon (dz = 0) to Void Crossroads Rotunda (dz = -5)
        for (int dz = -5; dz <= 0; dz++) {
            for (int dx = -2; dx <= 2; dx++) {
                setRel(level, chunkBox, cursor, dx, 0, dz, Math.abs(dx) == 2 ? aegis : agedVoidMasonry(dx, 0, dz));
            }
        }
        // Stepping bridge stones between South Walkway (dz = 11) and Pylon (dz = 8)
        for (int dz = 8; dz <= 10; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                setRel(level, chunkBox, cursor, dx, 0, dz, agedVoidMasonry(dx, 0, dz));
            }
        }

        // West chasm wall stepped scramble ledges (dy = -12 -> 0) so fallen explorers can climb back up
        for (int step = 0; step <= 12; step++) {
            int lz = -4 + step * 2;
            int ly = -12 + step;
            setRel(level, chunkBox, cursor, -9, ly, lz, aegis);
            setRel(level, chunkBox, cursor, -9, ly, lz + 1, agedVoidMasonry(-9, ly, lz + 1));
        }

        // 3. LEVITATING DOUBLE-POINTED VOID & AEGIS PYLON (centered at dx = 0, dz = 4, spanning dy = -10..+10)
        // Lower inverted obelisk tip (dy = -9..-1)
        for (int dy = -9; dy <= -1; dy++) {
            int r = Math.max(0, 3 - ((-dy) / 3));
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = 4 - r; dz <= 4 + r; dz++) {
                    if (Math.abs(dx) + Math.abs(dz - 4) <= r + 1) {
                        BlockState body = (dy <= -7) ? crystalBlock : (((dx + dy + dz) & 1) == 0 ? aegis : agedVoidMasonry(dx, dy, dz));
                        setRel(level, chunkBox, cursor, dx, dy, dz, body);
                    }
                }
            }
        }
        setRel(level, chunkBox, cursor, 0, -10, 4, voidCrystalCluster(Direction.DOWN));

        // Walkable Pylon Deck (dy = 0, dx = -3..3, dz = 1..7) + 4 Corner Void Stone Pillars (dy = 1..4)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = 1; dz <= 7; dz++) {
                boolean cornerCut = (Math.abs(dx) == 3 && Math.abs(dz - 4) == 3);
                if (!cornerCut) {
                    BlockState deck = (Math.abs(dx) <= 1 && Math.abs(dz - 4) <= 1) ? chiseled : aegis;
                    setRel(level, chunkBox, cursor, dx, 0, dz, deck);
                }
            }
        }
        for (int[] col : new int[][]{{-2, 2}, {2, 2}, {-2, 6}, {2, 6}}) {
            for (int dy = 1; dy <= 4; dy++) {
                setRel(level, chunkBox, cursor, col[0], dy, col[1], pillarY);
            }
        }

        // Spawner #3 (Void Shadow-Gargoyle) mounted atop the Levitating Chained Pylon dais!
        placeSpawner(level, chunkBox, random, 0, 1, 4, resolveEntityType(VOID_SHADOW_GARGOYLE_ID, EntityType.ENDERMAN));
        setRel(level, chunkBox, cursor, 0, 2, 4, chiseled);

        // Upper Pylon Spire (dy = 5..9) + Crown Crystal (dy = 10)
        for (int dy = 5; dy <= 9; dy++) {
            int r = Math.max(0, 3 - ((dy - 4) / 2));
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = 4 - r; dz <= 4 + r; dz++) {
                    if (Math.abs(dx) + Math.abs(dz - 4) <= r + 1) {
                        BlockState spire = (dy >= 8) ? crystalBlock : (dy == 5 ? chiseled : aegis);
                        setRel(level, chunkBox, cursor, dx, dy, dz, spire);
                    }
                }
            }
        }
        setRel(level, chunkBox, cursor, 0, 10, 4, voidCrystalCluster(Direction.UP));

        // 4. FOUR DIAGONAL OBSIDIAN & CRYING-OBSIDIAN SUSPENSION CHAINS anchoring Pylon to Chasm Walls!
        int[][] chainEndpoints = new int[][]{
                {-2, 5, 6, -13, 12, 14},
                { 2, 5, 6,  13, 12, 14},
                {-2, 5, 2, -13, 12, -4},
                { 2, 5, 2,  13, 12, -4}
        };
        for (int[] ep : chainEndpoints) {
            int steps = 14;
            for (int i = 0; i <= steps; i++) {
                double t = (double) i / (double) steps;
                int cx = (int) Math.round(Mth.lerp(t, ep[0], ep[3]));
                int cy = (int) Math.round(Mth.lerp(t, ep[1], ep[4]));
                int cz = (int) Math.round(Mth.lerp(t, ep[2], ep[5]));
                BlockState link = (i % 3 == 1) ? cryingObs : obsidian;
                setRel(level, chunkBox, cursor, cx, cy, cz, link);
            }
            // Wall chain anchor socket
            setRel(level, chunkBox, cursor, ep[3], ep[4] + 1, ep[5], aegis);
            setRel(level, chunkBox, cursor, ep[3], ep[4] - 1, ep[5], aegis);
        }
    }

    // =========================================================================
    // PIECE 3: VOID CROSSROADS ROTUNDA (dx = -9..9, dz = -19..-6, floor dy = 0)
    // =========================================================================
    private void buildVoidCrossroadsRotunda(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor) {
        BlockState pillarY = voidPillar(Direction.Axis.Y);
        BlockState chiseled = chiseledVoidStone();
        BlockState trap = gravityTrap();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -19; dz <= -6; dz++) {
                setRel(level, chunkBox, cursor, dx, -2, dz, Blocks.DEEPSLATE.defaultBlockState());
                setRel(level, chunkBox, cursor, dx, -1, dz, aegisPlatedStone());

                boolean medallion = Math.abs(dx) <= 1 && Math.abs(dz + 12) <= 1;
                boolean isTrap = (Math.abs(dx) == 4 && dz == -12);
                BlockState floor = isTrap ? trap : (medallion ? chiseled : agedVoidMasonry(dx, 0, dz));
                setRel(level, chunkBox, cursor, dx, 0, dz, floor);

                boolean nsArch = (dz == -6 || dz == -19) && Math.abs(dx) <= 2;
                boolean weArch = (Math.abs(dx) == 9) && (dz >= -14 && dz <= -11);

                for (int dy = 1; dy <= 8; dy++) {
                    boolean border = (Math.abs(dx) == 9 || dz == -6 || dz == -19 || dy == 8);
                    if ((nsArch || weArch) && dy <= 5) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    } else if (border) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, agedVoidMasonry(dx, dy, dz));
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        for (int[] p : new int[][]{{-5, -16}, {5, -16}, {-5, -9}, {5, -9}}) {
            for (int dy = 1; dy <= 7; dy++) {
                setRel(level, chunkBox, cursor, p[0], dy, p[1], dy == 7 ? chiseled : pillarY);
            }
        }
        setRel(level, chunkBox, cursor, 0, 7, -12, eclipseLantern(true));
    }

    // =========================================================================
    // PIECE 4: WEST GRAVITY-TRAP GAUNTLET (dx = -27..-10, dz = -17..-8, floor dy = 0)
    // =========================================================================
    private void buildWestGravityTrapGauntlet(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor) {
        BlockState pillarY = voidPillar(Direction.Axis.Y);
        BlockState pillarZ = voidPillar(Direction.Axis.Z);
        BlockState trap = gravityTrap();
        BlockState bramble = nullFieldBramble();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -27; dx <= -10; dx++) {
            boolean archRib = (dx == -13 || dx == -18 || dx == -23);
            for (int dz = -17; dz <= -8; dz++) {
                setRel(level, chunkBox, cursor, dx, -1, dz, aegisPlatedStone());

                // 6 staggered Void Gravity Traps across the West Gauntlet floor
                boolean isTrap = (dx == -12 && dz == -12)
                        || (dx == -15 && dz == -13)
                        || (dx == -17 && dz == -11)
                        || (dx == -20 && dz == -13)
                        || (dx == -22 && dz == -11)
                        || (dx == -25 && dz == -12);
                setRel(level, chunkBox, cursor, dx, 0, dz, isTrap ? trap : agedVoidMasonry(dx, 0, dz));

                for (int dy = 1; dy <= 6; dy++) {
                    boolean wall = (dz == -17 || dz == -8 || dy == 6);
                    if (wall) {
                        BlockState w = (archRib && (dz == -17 || dz == -8)) ? pillarY
                                : ((archRib && dy == 6) ? pillarZ : agedVoidMasonry(dx, dy, dz));
                        setRel(level, chunkBox, cursor, dx, dy, dz, w);
                    } else if (archRib && (dz == -16 || dz == -9) && dy <= 5) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, pillarY);
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Null-Field Bramble clusters & hanging Void-Weaver Vines along gauntlet margins
        setRel(level, chunkBox, cursor, -14, 1, -16, bramble);
        setRel(level, chunkBox, cursor, -21, 1, -9, bramble);
        placeVineStrandRel(level, chunkBox, cursor, -16, 5, -15, 2);
        placeVineStrandRel(level, chunkBox, cursor, -24, 5, -10, 2);
    }

    // =========================================================================
    // PIECE 5: WEST CRYSTAL GEODE VAULT + SPAWNER #5 + CHEST #1 (dx = -48..-28, dz = -18..-7)
    // =========================================================================
    private void buildWestCrystalGeodeVault(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor, RandomSource random) {
        BlockState pillarY = voidPillar(Direction.Axis.Y);
        BlockState chiseled = chiseledVoidStone();
        BlockState crystalBlk = voidCrystalBlock();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -48; dx <= -28; dx++) {
            for (int dz = -18; dz <= -7; dz++) {
                setRel(level, chunkBox, cursor, dx, -2, dz, Blocks.DEEPSLATE.defaultBlockState());
                setRel(level, chunkBox, cursor, dx, -1, dz, aegisPlatedStone());
                boolean crystalVein = ((dx * 7 + dz * 11) % 7 == 0) && Math.abs(dz + 12) >= 2;
                setRel(level, chunkBox, cursor, dx, 0, dz, crystalVein ? crystalBlk : agedVoidMasonry(dx, 0, dz));

                boolean eastDoor = (dx == -28 && dz >= -14 && dz <= -11);
                for (int dy = 1; dy <= 8; dy++) {
                    boolean wall = (dx == -48 || dx == -28 || dz == -18 || dz == -7 || dy == 8);
                    if (eastDoor && dy <= 5) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    } else if (wall) {
                        BlockState w = ((dx + dy + dz) % 6 == 0) ? crystalBlk
                                : (((dx == -48 || dz == -18 || dz == -7) && dx % 5 == 0) ? pillarY : agedVoidMasonry(dx, dy, dz));
                        setRel(level, chunkBox, cursor, dx, dy, dz, w);
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Raised Chiseled Void Stone Dais + Loot Chest #1 (Cache) + Spawner #5 (Void-Rift Shade)
        for (int dz = -14; dz <= -11; dz++) {
            setRel(level, chunkBox, cursor, -46, 1, dz, chiseled);
            setRel(level, chunkBox, cursor, -45, 1, dz, chiseled);
        }
        placeLootChest(level, chunkBox, random, -45, 2, -12, Direction.EAST, CACHE_LOOT_TABLE);
        placeSpawner(level, chunkBox, random, -38, 1, -12, resolveEntityType(VOID_RIFT_SHADE_ID, EntityType.ENDERMAN));

        // Void Crystal Clusters sprouting from geode ribs
        setRel(level, chunkBox, cursor, -47, 3, -15, voidCrystalCluster(Direction.EAST));
        setRel(level, chunkBox, cursor, -47, 3, -10, voidCrystalCluster(Direction.EAST));
        setRel(level, chunkBox, cursor, -42, 7, -12, voidCrystalCluster(Direction.DOWN));
        setRel(level, chunkBox, cursor, -34, 7, -13, voidCrystalCluster(Direction.DOWN));
    }

    // =========================================================================
    // PIECE 6: EAST VOID-PILLAR GALLERY + 2 TRAPS (dx = 10..27, dz = -17..-8)
    // =========================================================================
    private void buildEastVoidPillarGallery(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor) {
        BlockState pillarY = voidPillar(Direction.Axis.Y);
        BlockState chiseled = chiseledVoidStone();
        BlockState trap = gravityTrap();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = 10; dx <= 27; dx++) {
            boolean col = (dx == 13 || dx == 18 || dx == 23);
            for (int dz = -17; dz <= -8; dz++) {
                setRel(level, chunkBox, cursor, dx, -1, dz, aegisPlatedStone());
                boolean isTrap = (dx == 16 && dz == -12) || (dx == 21 && dz == -13);
                setRel(level, chunkBox, cursor, dx, 0, dz, isTrap ? trap : agedVoidMasonry(dx, 0, dz));

                for (int dy = 1; dy <= 6; dy++) {
                    boolean wall = (dz == -17 || dz == -8 || dy == 6);
                    if (wall) {
                        BlockState w = (dy == 3 && !col && (dz == -17 || dz == -8)) ? chiseled : agedVoidMasonry(dx, dy, dz);
                        setRel(level, chunkBox, cursor, dx, dy, dz, w);
                    } else if (col && (dz == -16 || dz == -9) && dy <= 5) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, dy == 5 ? chiseled : pillarY);
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }
        setRel(level, chunkBox, cursor, 18, 5, -12, eclipseLantern(true));
    }

    // =========================================================================
    // PIECE 7: EAST ARACHNE SILK CAVERN + SPAWNER #6 + CHEST #2 + CRACKED FALSE WALL (dx = 28..47, dz = -18..-7)
    // =========================================================================
    private void buildEastArachneSilkCavern(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor, RandomSource random) {
        BlockState pillarY = voidPillar(Direction.Axis.Y);
        BlockState chiseled = chiseledVoidStone();
        BlockState fissuredFalseWall = fissuredVoidRock();
        BlockState cobweb = Blocks.COBWEB.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = 28; dx <= 47; dx++) {
            for (int dz = -18; dz <= -7; dz++) {
                setRel(level, chunkBox, cursor, dx, -2, dz, Blocks.DEEPSLATE.defaultBlockState());
                setRel(level, chunkBox, cursor, dx, -1, dz, aegisPlatedStone());
                setRel(level, chunkBox, cursor, dx, 0, dz, agedVoidMasonry(dx, 0, dz));

                boolean westDoor = (dx == 28 && dz >= -14 && dz <= -11);
                boolean secretFalseWall = (dz == -18 && dx >= 38 && dx <= 40);

                for (int dy = 1; dy <= 8; dy++) {
                    boolean wall = (dx == 28 || dx == 47 || dz == -18 || dz == -7 || dy == 8);
                    if (westDoor && dy <= 5) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    } else if (secretFalseWall && dy <= 3) {
                        // Cracked fissured_void_rock false wall concealing Room 8 (EAST_CRACKED_SECRET_VAULT)!
                        setRel(level, chunkBox, cursor, dx, dy, dz, fissuredFalseWall);
                    } else if (dz == -18 && (dx == 37 || dx == 41) && dy <= 4) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, dy == 4 ? chiseled : pillarY);
                    } else if (wall) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, agedVoidMasonry(dx, dy, dz));
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Spawner #6 (Void Arachne) + Chest #2 + dense silk cobwebs & hanging Void-Weaver Vines
        placeSpawner(level, chunkBox, random, 38, 1, -12, resolveEntityType(VOID_ARACHNE_ID, EntityType.CAVE_SPIDER));
        setRel(level, chunkBox, cursor, 45, 1, -12, chiseled);
        placeLootChest(level, chunkBox, random, 45, 2, -12, Direction.WEST, CACHE_LOOT_TABLE);

        for (int[] w : new int[][]{{32, 6, -15}, {35, 5, -9}, {42, 6, -15}, {44, 4, -9}, {39, 2, -16}}) {
            setRel(level, chunkBox, cursor, w[0], w[1], w[2], cobweb);
        }
        placeVineStrandRel(level, chunkBox, cursor, 34, 7, -12, 3);
        placeVineStrandRel(level, chunkBox, cursor, 42, 7, -11, 3);
    }

    // =========================================================================
    // PIECE 8: EAST CRACKED SECRET VAULT + SECRET CHEST #3 (dx = 34..44, dz = -28..-19)
    // =========================================================================
    private void buildEastCrackedSecretVault(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor, RandomSource random) {
        BlockState pillarY = voidPillar(Direction.Axis.Y);
        BlockState chiseled = chiseledVoidStone();
        BlockState crystalBlk = voidCrystalBlock();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = 34; dx <= 44; dx++) {
            for (int dz = -28; dz <= -19; dz++) {
                setRel(level, chunkBox, cursor, dx, -1, dz, aegisPlatedStone());
                setRel(level, chunkBox, cursor, dx, 0, dz,
                        (Math.abs(dx - 39) <= 1 && dz <= -24) ? crystalBlk : agedVoidMasonry(dx, 0, dz));

                boolean southSecretPassage = (dz == -19 && dx >= 38 && dx <= 40);
                for (int dy = 1; dy <= 5; dy++) {
                    boolean wall = (dx == 34 || dx == 44 || dz == -28 || dz == -19 || dy == 5);
                    if (southSecretPassage && dy <= 3) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    } else if (wall) {
                        BlockState w = ((dx == 35 || dx == 43) && (dz == -28 || dz == -19)) ? pillarY : agedVoidMasonry(dx, dy, dz);
                        setRel(level, chunkBox, cursor, dx, dy, dz, w);
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Secret Loot Chest #3 on Chiseled Void Stone plinth
        setRel(level, chunkBox, cursor, 39, 1, -25, chiseled);
        placeLootChest(level, chunkBox, random, 39, 2, -25, Direction.SOUTH, CACHE_LOOT_TABLE);
        setRel(level, chunkBox, cursor, 39, 4, -23, eclipseLantern(true));
        setRel(level, chunkBox, cursor, 36, 1, -26, voidCrystalCluster(Direction.UP));
        setRel(level, chunkBox, cursor, 42, 1, -26, voidCrystalCluster(Direction.UP));
    }

    // =========================================================================
    // PIECE 9: DESCENDING CEREMONIAL RIFT STAIRS (dx = -5..5, dz = -39..-20, dy = 0 -> -10)
    // =========================================================================
    private void buildDescendingRiftStairs(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor) {
        BlockState pillarY = voidPillar(Direction.Axis.Y);
        BlockState aegis = aegisPlatedStone();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int i = 0; i <= 19; i++) {
            int dz = -20 - i;
            int stepDrop = Math.min(10, (i + 1) / 2);
            int floorY = -stepDrop;
            boolean stepEdge = (i % 2 == 1 && stepDrop <= 10);
            boolean cryptArch = (dz >= -35 && dz <= -31);

            for (int dx = -5; dx <= 5; dx++) {
                setRel(level, chunkBox, cursor, dx, floorY - 2, dz, Blocks.DEEPSLATE.defaultBlockState());
                setRel(level, chunkBox, cursor, dx, floorY - 1, dz, aegis);

                int ceilY = Math.min(4, floorY + 7);
                for (int dy = floorY; dy <= ceilY; dy++) {
                    if (Math.abs(dx) == 5) {
                        if (cryptArch && dy >= -9 && dy <= -5) {
                            setRel(level, chunkBox, cursor, dx, dy, dz, air);
                        } else {
                            setRel(level, chunkBox, cursor, dx, dy, dz, (i % 4 == 0) ? pillarY : agedVoidMasonry(dx, dy, dz));
                        }
                    } else if (dy == ceilY) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, agedVoidMasonry(dx, dy, dz));
                    } else if (dy == floorY) {
                        BlockState tread = (stepEdge && Math.abs(dx) <= 3)
                                ? deepslateStair(Direction.SOUTH, Half.BOTTOM)
                                : agedVoidMasonry(dx, dy, dz);
                        setRel(level, chunkBox, cursor, dx, dy, dz, tread);
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }
    }

    // =========================================================================
    // PIECES 10 & 11: WEST GARGOYLE & EAST ARACHNE WATCH-CRYPTS + SPAWNER #7 & #8
    // =========================================================================
    private void buildWatchCrypt(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor, RandomSource random, boolean westSide) {
        int x0 = westSide ? -19 : 6;
        int x1 = westSide ? -6 : 19;
        int doorX = westSide ? -6 : 6;
        int centerX = westSide ? -13 : 13;

        BlockState pillarY = voidPillar(Direction.Axis.Y);
        BlockState chiseled = chiseledVoidStone();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = x0; dx <= x1; dx++) {
            for (int dz = -39; dz <= -27; dz++) {
                setRel(level, chunkBox, cursor, dx, -12, dz, Blocks.DEEPSLATE.defaultBlockState());
                setRel(level, chunkBox, cursor, dx, -11, dz, aegisPlatedStone());
                setRel(level, chunkBox, cursor, dx, -10, dz, agedVoidMasonry(dx, -10, dz));

                boolean stairArch = (dx == doorX && dz >= -35 && dz <= -31);
                for (int dy = -9; dy <= -2; dy++) {
                    boolean wall = (dx == x0 || dx == x1 || dz == -39 || dz == -27 || dy == -2);
                    if (stairArch && dy <= -5) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    } else if (wall) {
                        BlockState w = ((dx == x0 + 2 || dx == x1 - 2) && (dz == -39 || dz == -27)) ? pillarY : agedVoidMasonry(dx, dy, dz);
                        setRel(level, chunkBox, cursor, dx, dy, dz, w);
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        setRel(level, chunkBox, cursor, centerX, -9, -33, chiseled);
        EntityType<?> spawnerMob = westSide
                ? resolveEntityType(VOID_SHADOW_GARGOYLE_ID, EntityType.ENDERMAN)
                : resolveEntityType(VOID_ARACHNE_ID, EntityType.CAVE_SPIDER);
        placeSpawner(level, chunkBox, random, centerX, -8, -33, spawnerMob);

        if (westSide) {
            setRel(level, chunkBox, cursor, -16, -9, -36, nullFieldBramble());
            setRel(level, chunkBox, cursor, -16, -9, -29, voidCrystalCluster(Direction.UP));
        } else {
            setRel(level, chunkBox, cursor, 16, -4, -36, Blocks.COBWEB.defaultBlockState());
            placeVineStrandRel(level, chunkBox, cursor, 15, -3, -30, 3);
        }
    }

    // =========================================================================
    // PIECE 12: SUNKEN NULL-HORIZON SANCTUM + OBSIDIAN GOLEM + OPEN CORBELLED ARCH (dz = -66..-40, dy = -18..0)
    // =========================================================================
    private void buildSunkenNullHorizonSanctum(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor) {
        BlockState pillarY = voidPillar(Direction.Axis.Y);
        BlockState chiseled = chiseledVoidStone();
        BlockState aegis = aegisPlatedStone();
        BlockState trap = gravityTrap();
        BlockState cryingObs = Blocks.CRYING_OBSIDIAN.defaultBlockState();
        BlockState crystalBlk = voidCrystalBlock();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -10; dx <= 10; dx++) {
            for (int dz = -66; dz <= -40; dz++) {
                // Deep sunken foundation at dy = -18..-17 (gives exact 36-block vertical span -18..+17!)
                setRel(level, chunkBox, cursor, dx, -18, dz, Blocks.DEEPSLATE.defaultBlockState());
                setRel(level, chunkBox, cursor, dx, -17, dz, aegis);

                boolean centralArenaOrCauseway = (Math.abs(dx) <= 4) || (dz >= -58 && dz <= -49 && Math.abs(dx) <= 7);
                if (centralArenaOrCauseway || Math.abs(dx) >= 9 || dz == -66 || dz == -40) {
                    for (int dy = -16; dy <= -11; dy++) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, agedVoidMasonry(dx, dy, dz));
                    }
                    boolean isTrap = (Math.abs(dx) == 2 && dz == -46);
                    boolean arenaRing = (Math.abs(dx) <= 2 && Math.abs(dz + 54) <= 2);
                    BlockState floor = isTrap ? trap : (arenaRing ? chiseled : agedVoidMasonry(dx, -10, dz));
                    setRel(level, chunkBox, cursor, dx, -10, dz, floor);
                } else {
                    // Flanking Sunken Null-Horizon Rift Trenches (dy = -16 floor, open -15..-10)
                    setRel(level, chunkBox, cursor, dx, -16, dz, ((dx + dz) & 1) == 0 ? cryingObs : crystalBlk);
                    for (int dy = -15; dy <= -10; dy++) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }

                boolean southStairPortal = (dz == -40 && Math.abs(dx) <= 2);
                boolean sideAisleArcade = (Math.abs(dx) == 10 && dz >= -62 && dz <= -44);

                for (int dy = -9; dy <= 0; dy++) {
                    if (dz == -66) {
                        // Wide OPEN corbelled stone archway into the 3-Chest Aegis Treasury (0 portcullis, 0 lock!)
                        boolean corbelOpen = (Math.abs(dx) <= 2 && dy <= -6)
                                || (Math.abs(dx) <= 1 && dy == -5)
                                || (dx == 0 && dy == -4);
                        setRel(level, chunkBox, cursor, dx, dy, dz,
                                corbelOpen ? air : (Math.abs(dx) == 3 && dy <= -4 ? pillarY : agedVoidMasonry(dx, dy, dz)));
                    } else if (southStairPortal && dy <= -4) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    } else if (sideAisleArcade && dy <= -4) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, (dz % 6 == 0) ? pillarY : air);
                    } else if (Math.abs(dx) == 10 || dz == -40 || dy == 0) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, agedVoidMasonry(dx, dy, dz));
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Monumental Sanctum Pillars & Eclipse Ridge Lanterns
        for (int[] col : new int[][]{{-6, -61}, {6, -61}, {-6, -47}, {6, -47}}) {
            for (int dy = -15; dy <= -1; dy++) {
                setRel(level, chunkBox, cursor, col[0], dy, col[1], dy == -1 ? chiseled : pillarY);
            }
        }
        setRel(level, chunkBox, cursor, 0, -1, -54, eclipseLantern(true));
        setRel(level, chunkBox, cursor, -3, -9, -64, eclipseLantern(false));
        setRel(level, chunkBox, cursor, 3, -9, -64, eclipseLantern(false));

        // Spawn persistent Obsidian Golem directly before the open corbelled archway!
        trySpawnSanctumObsidianGolem(level, chunkBox);
    }

    // =========================================================================
    // PIECES 13 & 14: SANCTUM WEST AEGIS & EAST VOID AISLES (dz = -64..-42, floor dy = -10)
    // =========================================================================
    private void buildSanctumSideAisle(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor, boolean westSide) {
        int x0 = westSide ? -20 : 11;
        int x1 = westSide ? -11 : 20;
        int innerX = westSide ? -11 : 11;
        int backX = westSide ? -18 : 18;

        BlockState pillarY = voidPillar(Direction.Axis.Y);
        BlockState chiseled = chiseledVoidStone();
        BlockState aegis = aegisPlatedStone();
        BlockState trap = gravityTrap();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = x0; dx <= x1; dx++) {
            for (int dz = -64; dz <= -42; dz++) {
                setRel(level, chunkBox, cursor, dx, -13, dz, Blocks.DEEPSLATE.defaultBlockState());
                setRel(level, chunkBox, cursor, dx, -12, dz, aegis);
                setRel(level, chunkBox, cursor, dx, -11, dz, aegis);

                boolean isTrap = westSide && (dx == -15 && (dz == -56 || dz == -49));
                setRel(level, chunkBox, cursor, dx, -10, dz, isTrap ? trap : agedVoidMasonry(dx, -10, dz));

                boolean openToSanctum = (dx == innerX && dz >= -62 && dz <= -44);
                for (int dy = -9; dy <= -2; dy++) {
                    boolean wall = (dx == x0 || dx == x1 || dz == -64 || dz == -42 || dy == -2);
                    if (openToSanctum && dy <= -4) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, (dz % 6 == 0) ? pillarY : air);
                    } else if (wall) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, agedVoidMasonry(dx, dy, dz));
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        for (int az : new int[]{-59, -53, -47}) {
            setRel(level, chunkBox, cursor, backX, -9, az, aegis);
            setRel(level, chunkBox, cursor, backX, -9, az + 1, chiseled);
            if (westSide) {
                setRel(level, chunkBox, cursor, backX, -8, az, voidCrystalCluster(Direction.UP));
            } else {
                placeVineStrandRel(level, chunkBox, cursor, backX, -3, az + 2, 3);
            }
        }
        if (!westSide) {
            setRel(level, chunkBox, cursor, 15, -3, -53, eclipseLantern(true));
        }
    }

    // =========================================================================
    // PIECE 15: CORBELLED 3-CHEST AEGIS TREASURY (dx = -9..9, dz = -82..-67, floor dy = -10)
    // =========================================================================
    private void buildCorbelledAegisTreasury(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor, RandomSource random) {
        BlockState pillarY = voidPillar(Direction.Axis.Y);
        BlockState chiseled = chiseledVoidStone();
        BlockState aegis = aegisPlatedStone();
        BlockState crystalBlk = voidCrystalBlock();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -82; dz <= -67; dz++) {
                setRel(level, chunkBox, cursor, dx, -13, dz, Blocks.DEEPSLATE.defaultBlockState());
                setRel(level, chunkBox, cursor, dx, -12, dz, aegis);
                setRel(level, chunkBox, cursor, dx, -11, dz, aegis);
                setRel(level, chunkBox, cursor, dx, -10, dz,
                        Math.abs(dx) <= 2 ? chiseled : agedVoidMasonry(dx, -10, dz));

                for (int dy = -9; dy <= -2; dy++) {
                    if (dz == -67) {
                        // Matching open corbelled stone archway from Sanctum
                        boolean archOpen = (Math.abs(dx) <= 2 && dy <= -6)
                                || (Math.abs(dx) <= 1 && dy == -5)
                                || (dx == 0 && dy == -4);
                        setRel(level, chunkBox, cursor, dx, dy, dz, archOpen ? air : agedVoidMasonry(dx, dy, dz));
                    } else if (Math.abs(dx) == 9 || dz == -82 || dy == -2) {
                        setRel(level, chunkBox, cursor, dx, dy, dz,
                                (Math.abs(dx) == 9 && dz % 4 == 0) ? pillarY : agedVoidMasonry(dx, dy, dz));
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Raised Aegis & Void-Crystal Treasury Dais + 3 Sanctum Loot Chests (#4, #5, #6)!
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -80; dz <= -78; dz++) {
                BlockState dais = (dx == 0 && dz == -80) ? crystalBlk : (Math.abs(dx) <= 2 ? chiseled : aegis);
                setRel(level, chunkBox, cursor, dx, -9, dz, dais);
            }
        }
        placeLootChest(level, chunkBox, random, -3, -8, -79, Direction.SOUTH, SANCTUM_LOOT_TABLE);
        placeLootChest(level, chunkBox, random, 0, -8, -80, Direction.SOUTH, SANCTUM_LOOT_TABLE);
        placeLootChest(level, chunkBox, random, 3, -8, -79, Direction.SOUTH, SANCTUM_LOOT_TABLE);

        for (int cxCol : new int[]{-6, 6}) {
            for (int dy = -9; dy <= -3; dy++) {
                setRel(level, chunkBox, cursor, cxCol, dy, -80, dy == -3 ? chiseled : pillarY);
            }
        }
        setRel(level, chunkBox, cursor, 0, -3, -75, eclipseLantern(true));
        setRel(level, chunkBox, cursor, -5, -9, -73, voidCrystalCluster(Direction.UP));
        setRel(level, chunkBox, cursor, 5, -9, -73, voidCrystalCluster(Direction.UP));
    }

    // =========================================================================
    // SHARED VOID/OBSIDIAN/AEGIS BLOCK, SPAWNER, LOOT & GOLEM HELPERS
    // =========================================================================
    private BlockState agedVoidMasonry(int dx, int dy, int dz) {
        int h = Math.floorMod(dx * 17 + dy * 31 + dz * 13, 12);
        if (h <= 4) {
            return resolveBlock("obsidian_bricks", Blocks.DEEPSLATE_BRICKS).defaultBlockState();
        }
        if (h <= 7) {
            return resolveBlock("void_stone", Blocks.DEEPSLATE).defaultBlockState();
        }
        if (h <= 9) {
            return resolveBlock("aegis_plated_stone", Blocks.ANDESITE).defaultBlockState();
        }
        if (h == 10) {
            return Blocks.OBSIDIAN.defaultBlockState();
        }
        return Blocks.CRYING_OBSIDIAN.defaultBlockState();
    }

    private BlockState voidPillar(Direction.Axis axis) {
        BlockState st = resolveBlock("void_stone_pillar", Blocks.POLISHED_BASALT).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    private BlockState chiseledVoidStone() {
        return resolveBlock("chiseled_void_stone", Blocks.CHISELED_DEEPSLATE).defaultBlockState();
    }

    private BlockState gravityTrap() {
        return resolveBlock("void_gravity_trap", Blocks.CHISELED_DEEPSLATE).defaultBlockState();
    }

    private BlockState fissuredVoidRock() {
        return resolveBlock("fissured_void_rock", Blocks.CRYING_OBSIDIAN).defaultBlockState();
    }

    private BlockState aegisPlatedStone() {
        return resolveBlock("aegis_plated_stone", Blocks.ANDESITE).defaultBlockState();
    }

    private BlockState voidCrystalBlock() {
        return resolveBlock("void_crystal_block", Blocks.AMETHYST_BLOCK).defaultBlockState();
    }

    private BlockState nullFieldBramble() {
        return resolveBlock("null_field_bramble", Blocks.DEAD_BUSH).defaultBlockState();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private BlockState voidCrystalCluster(Direction facing) {
        BlockState st = resolveBlock("void_crystal_cluster", Blocks.AMETHYST_CLUSTER).defaultBlockState();
        if (st.hasProperty(AmethystClusterBlock.FACING)) {
            st = st.setValue(AmethystClusterBlock.FACING, facing);
        } else {
            Property<?> prop = st.getBlock().getStateDefinition().getProperty("facing");
            if (prop instanceof EnumProperty ep && ep.getPossibleValues().contains(facing)) {
                st = st.setValue(ep, facing);
            }
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    private BlockState eclipseLantern(boolean hanging) {
        BlockState st = resolveBlock("eclipse_ridge_lantern", Blocks.SOUL_LANTERN).defaultBlockState();
        if (st.hasProperty(LanternBlock.HANGING)) {
            st = st.setValue(LanternBlock.HANGING, hanging);
        } else {
            Property<?> p = st.getBlock().getStateDefinition().getProperty("hanging");
            if (p instanceof BooleanProperty bp) {
                st = st.setValue(bp, hanging);
            }
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    private void placeVineStrandRel(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor,
                                    int dx, int topDy, int dz, int length) {
        Block headBlock = resolveBlock("void_weaver_vine", Blocks.WEEPING_VINES);
        Block bodyBlock = BuiltInRegistries.BLOCK.getOptional(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_weaver_vine_plant"))
                .orElse(headBlock == Blocks.WEEPING_VINES ? Blocks.WEEPING_VINES_PLANT : headBlock);

        for (int i = 0; i < length; i++) {
            boolean isTip = (i == length - 1);
            Block target = isTip ? headBlock : bodyBlock;
            BlockState st = target.defaultBlockState();
            if (target instanceof VineBlock) {
                st = st.setValue(VineBlock.UP, true);
            } else {
                Property<?> tipProp = target.getStateDefinition().getProperty("tip");
                if (tipProp instanceof BooleanProperty bp) {
                    st = st.setValue(bp, isTip);
                }
            }
            if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
                st = st.setValue(BlockStateProperties.WATERLOGGED, false);
            }
            setRel(level, chunkBox, cursor, dx, topDy - i, dz, st);
        }
    }

    private static BlockState deepslateStair(Direction facing, Half half) {
        return Blocks.DEEPSLATE_BRICK_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, half)
                .setValue(StairBlock.WATERLOGGED, false);
    }

    private static BlockState deepslateSlab(SlabType type) {
        return Blocks.DEEPSLATE_BRICK_SLAB.defaultBlockState()
                .setValue(SlabBlock.TYPE, type)
                .setValue(SlabBlock.WATERLOGGED, false);
    }

    private static Block resolveBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path)).orElse(fallback);
    }

    private static EntityType<?> resolveEntityType(ResourceLocation id, EntityType<?> fallback) {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(fallback);
    }

    private void setRel(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor,
                        int dx, int dy, int dz, BlockState state) {
        int wx = this.originX + dx;
        int wy = this.baseY + dy;
        int wz = this.originZ + dz;
        if (!chunkBox.isInside(wx, wy, wz)) {
            return;
        }
        cursor.set(wx, wy, wz);
        level.setBlock(cursor, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private void placeSpawner(WorldGenLevel level, BoundingBox chunkBox, RandomSource random,
                              int dx, int dy, int dz, EntityType<?> entityType) {
        int wx = this.originX + dx;
        int wy = this.baseY + dy;
        int wz = this.originZ + dz;
        if (!chunkBox.isInside(wx, wy, wz)) {
            return;
        }
        BlockPos spawnerPos = new BlockPos(wx, wy, wz);
        level.setBlock(spawnerPos, Blocks.SPAWNER.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        BlockEntity be = level.getBlockEntity(spawnerPos);
        if (be instanceof SpawnerBlockEntity spawner) {
            spawner.setEntityId(entityType, random);
        }
    }

    private void placeLootChest(WorldGenLevel level, BoundingBox chunkBox, RandomSource random,
                                int dx, int dy, int dz, Direction facing, ResourceKey<LootTable> lootTable) {
        int wx = this.originX + dx;
        int wy = this.baseY + dy;
        int wz = this.originZ + dz;
        if (!chunkBox.isInside(wx, wy, wz)) {
            return;
        }
        BlockPos chestPos = new BlockPos(wx, wy, wz);
        BlockState chestState = Blocks.CHEST.defaultBlockState()
                .setValue(ChestBlock.FACING, facing)
                .setValue(ChestBlock.WATERLOGGED, false);
        level.setBlock(chestPos, chestState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        if (level.getBlockEntity(chestPos) instanceof RandomizableContainer container) {
            container.setLootTable(lootTable, random.nextLong());
        }
    }

    private void trySpawnSanctumObsidianGolem(WorldGenLevel level, BoundingBox chunkBox) {
        if (this.spawnedSanctumGolem) {
            return;
        }
        int sx = this.originX;
        int sy = this.baseY - 9;
        int sz = this.originZ - 54;
        if (!chunkBox.isInside(sx, sy, sz)) {
            return;
        }
        this.spawnedSanctumGolem = true;
        Optional<EntityType<?>> typeOpt = BuiltInRegistries.ENTITY_TYPE.getOptional(OBSIDIAN_GOLEM_ID);
        if (typeOpt.isEmpty()) {
            return;
        }
        try {
            Entity entity = typeOpt.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
            if (entity instanceof Mob mob) {
                mob.setPos(sx + 0.5D, sy, sz + 0.5D);
                mob.setPersistenceRequired();
                level.addFreshEntityWithPassengers(mob);
            }
        } catch (Throwable ignored) {
            // Safe no-op in headless verification proxies where getLevel() is null
        }
    }
}
