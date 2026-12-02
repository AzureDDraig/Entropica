package ddraig.net.entropica.worldgen.structure.biome25;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.biome25.BarrowBurialUrnBlock;
import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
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
import java.util.function.Supplier;

/**
 * Modular 16-Room Ancient Passage-Grave Generator for {@code Grand Frost-Barrow Catacombs}:
 * spans {@code 156} blocks North-South ({@code dz = -82..+73}) x {@code 96} blocks West-East
 * ({@code dx = -48..+47}) x {@code 34} blocks vertically ({@code dy = -20..+13}) with 16
 * strictly pairwise-disjoint bounding boxes safely inside Minecraft's {@code +/-128} structure window.
 */
public class FrostBarrowCatacombsPiece extends StructurePiece {

    public enum RoomType {
        // 0: South Surface Earthen Tumulus Mound & Megalithic Portal + Spawner #1 + Descent Stairs
        EARTHEN_TUMULUS_ENTRANCE(-11, -10, 50, 11, 13, 73),
        // 1: Weathered Fluted-Pillar Passage + Frost-Draft Traps + Spawner #2 (Strays)
        FLUTED_PILLAR_PASSAGE(-6, -11, 26, 6, -3, 49),
        // 2: Permafrost Chasm + Stone/Ice Arch Bridge + Spawner #3 (Barrow Hounds)
        PERMAFROST_CHASM_BRIDGE(-9, -16, 2, 9, -3, 25),
        // 3: Four-Way Ossuary Crossroads Rotunda + Spawner #4 (Skeletons/Zombies)
        OSSUARY_CROSSROADS_ROTUNDA(-9, -11, -16, 9, -2, 1),
        // 4: West Frost-Draft Trap Gauntlet (18m)
        WEST_FROST_TRAP_GAUNTLET(-27, -11, -13, -10, -3, -2),
        // 5: West Reliquary Crypt (21m) + Spawner #5 (Cryo-Stalker) + Chest #1
        WEST_RELIQUARY_CRYPT(-48, -11, -14, -28, -2, -1),
        // 6: East Funerary Urn Gallery (18m)
        EAST_URN_GALLERY(10, -11, -13, 27, -3, -2),
        // 7: East Web Ossuary (20m) + Spawner #6 (Cave Spider) + Chest #2 + Cracked False Wall
        EAST_WEB_OSSUARY(28, -11, -14, 47, -2, -1),
        // 8: Sealed Secret Tomb behind Cracked Barrow Wall + Chest #3
        EAST_SEALED_SECRET_NOOK(34, -11, -24, 44, -4, -15),
        // 9: Descending Ceremonial Megalithic Stairs (dy = -10 -> -18)
        GRAND_MEGALITHIC_STAIRS(-5, -19, -38, 5, -3, -17),
        // 10: West Vanguard Honour-Guard Crypt + Spawner #7 (Stray)
        WEST_VANGUARD_CRYPT(-19, -19, -38, -6, -11, -27),
        // 11: East Vanguard Honour-Guard Crypt + Spawner #8 (Barrow Hound)
        EAST_VANGUARD_CRYPT(6, -19, -38, 19, -11, -27),
        // 12: Sunken Permafrost Sanctum + Barrow Wight Golem + Open Corbelled Stone Arch
        SUNKEN_SANCTUM_CENTER(-10, -20, -66, 10, -7, -39),
        // 13: Sanctum West Sarcophagus & Frost-Trap Aisle
        SANCTUM_WEST_AISLE(-20, -20, -64, -11, -9, -41),
        // 14: Sanctum East Sarcophagus & Urn Aisle
        SANCTUM_EAST_AISLE(11, -20, -64, 20, -9, -41),
        // 15: Corbelled Inner Burial Chamber + 3 Grand Tomb Chests (#4, #5, #6)
        INNER_BURIAL_CHAMBER(-9, -19, -82, 9, -9, -67);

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
            return (idx >= 0 && idx < vals.length) ? vals[idx] : EARTHEN_TUMULUS_ENTRANCE;
        }
    }

    private static final ResourceLocation BARROW_HOUND_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "barrow_hound");
    private static final ResourceLocation CRYO_STALKER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cryo_stalker");
    private static final ResourceLocation BARROW_WIGHT_GOLEM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "barrow_wight_golem");

    private final int originX;
    private final int baseY;
    private final int originZ;
    private final RoomType roomType;
    private boolean spawnedSanctumSentinel;

    public FrostBarrowCatacombsPiece(int originX, int baseY, int originZ, RoomType roomType) {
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
        this.spawnedSanctumSentinel = false;
    }

    public FrostBarrowCatacombsPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.roomType = RoomType.byOrdinal(tag.getIntOr("RoomIdx", 0));
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() - this.roomType.minDx);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() - this.roomType.minDy);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() - this.roomType.minDz);
        this.spawnedSanctumSentinel = tag.getBooleanOr("SpawnedSentinel", false);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.FROST_BARROW_CATACOMBS_PIECE.isPresent()) {
            return ModStructures.FROST_BARROW_CATACOMBS_PIECE.get();
        }
        return BuiltInRegistries.STRUCTURE_PIECE.getOptional(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "frost_barrow_catacombs_piece")).orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putInt("RoomIdx", this.roomType.ordinal());
        tag.putBoolean("SpawnedSentinel", this.spawnedSanctumSentinel);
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
            case EARTHEN_TUMULUS_ENTRANCE -> buildEarthenTumulusEntrance(level, chunkBox, cursor, random);
            case FLUTED_PILLAR_PASSAGE -> buildFlutedPillarPassage(level, chunkBox, cursor, random);
            case PERMAFROST_CHASM_BRIDGE -> buildPermafrostChasmBridge(level, chunkBox, cursor, random);
            case OSSUARY_CROSSROADS_ROTUNDA -> buildOssuaryCrossroadsRotunda(level, chunkBox, cursor, random);
            case WEST_FROST_TRAP_GAUNTLET -> buildWestFrostTrapGauntlet(level, chunkBox, cursor);
            case WEST_RELIQUARY_CRYPT -> buildWestReliquaryCrypt(level, chunkBox, cursor, random);
            case EAST_URN_GALLERY -> buildEastUrnGallery(level, chunkBox, cursor);
            case EAST_WEB_OSSUARY -> buildEastWebOssuary(level, chunkBox, cursor, random);
            case EAST_SEALED_SECRET_NOOK -> buildEastSealedSecretNook(level, chunkBox, cursor, random);
            case GRAND_MEGALITHIC_STAIRS -> buildGrandMegalithicStairs(level, chunkBox, cursor);
            case WEST_VANGUARD_CRYPT -> buildVanguardCrypt(level, chunkBox, cursor, random, true);
            case EAST_VANGUARD_CRYPT -> buildVanguardCrypt(level, chunkBox, cursor, random, false);
            case SUNKEN_SANCTUM_CENTER -> buildSunkenSanctumCenter(level, chunkBox, cursor);
            case SANCTUM_WEST_AISLE -> buildSanctumSideAisle(level, chunkBox, cursor, true);
            case SANCTUM_EAST_AISLE -> buildSanctumSideAisle(level, chunkBox, cursor, false);
            case INNER_BURIAL_CHAMBER -> buildInnerBurialChamber(level, chunkBox, cursor, random);
        }
    }

    // =========================================================================
    // PIECE 0: EARTHEN TUMULUS ENTRANCE + SPAWNER #1 + DESCENT STAIRS (dz = 50..73)
    // =========================================================================
    private void buildEarthenTumulusEntrance(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor, RandomSource random) {
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState cobbledDeep = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        BlockState barrowMoss = resolveModBlock("barrow_moss", () -> ModBlocks.BARROW_MOSS.get(), Blocks.MOSS_BLOCK).defaultBlockState();
        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState chiseled = chiseledStone();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Earthen & stone tumulus mound (dx = -10..10, dz = 56..71, dy = 0..8)
        for (int dx = -10; dx <= 10; dx++) {
            for (int dz = 56; dz <= 73; dz++) {
                double dist = Math.hypot(dx * 0.95D, (dz - 64.0D) * 0.95D);
                if (dist <= 10.2D) {
                    fillFoundationDown(level, chunkBox, cursor, dx, 0, dz, cobbledDeep);
                    setRel(level, chunkBox, cursor, dx, 0, dz, Math.abs(dx) <= 4 ? agedMasonry(dx, 0, dz) : podzol);
                    int moundH = Math.max(0, (int) Math.round((1.0D - (dist / 10.5D)) * 8.5D));
                    for (int dy = 1; dy <= moundH; dy++) {
                        boolean top = (dy == moundH);
                        BlockState mBlk = top
                                ? (((dx + dz) % 6 == 0) ? packedIce : (((dx * 3 + dz) % 5 == 0) ? barrowMoss : podzol))
                                : ((dy <= moundH - 2) ? agedMasonry(dx, dy, dz) : coarseDirt);
                        setRel(level, chunkBox, cursor, dx, dy, dz, mBlk);
                    }
                }
            }
        }

        // 2. Carve ancient stone entrance vestibule (dx = -3..3, dz = 61..73, dy = 1..5)
        for (int dz = 61; dz <= 73; dz++) {
            for (int dx = -4; dx <= 4; dx++) {
                for (int dy = 1; dy <= 5; dy++) {
                    boolean wall = (Math.abs(dx) == 4 || dy == 5);
                    if (dz >= 71 && Math.abs(dx) <= 2 && dy <= 4) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air); // South portal opening!
                    } else if (wall && dz <= 71) {
                        setRel(level, chunkBox, cursor, dx, dy, dz,
                                (Math.abs(dx) == 4 && dz % 3 == 0 && dy <= 4) ? pillarY : agedMasonry(dx, dy, dz));
                    } else if (Math.abs(dx) <= 3 && dy <= 4) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Megalithic South Portal Lintel & Standing Stones at dz = 71..73
        for (int dy = 1; dy <= 5; dy++) {
            setRel(level, chunkBox, cursor, -3, dy, 71, pillarY);
            setRel(level, chunkBox, cursor, 3, dy, 71, pillarY);
        }
        for (int dx = -3; dx <= 3; dx++) {
            setRel(level, chunkBox, cursor, dx, 5, 71, Math.abs(dx) <= 1 ? chiseled : cobbledDeep);
        }
        for (int sx : new int[]{-6, 6}) {
            fillFoundationDown(level, chunkBox, cursor, sx, 0, 73, cobbledDeep);
            for (int dy = 1; dy <= 4; dy++) {
                setRel(level, chunkBox, cursor, sx, dy, 73, dy == 4 ? packedIce : cobbledDeep);
            }
        }

        // Spawner #1 (Entrance Crypt Guard) tucked in side niche at (-3, 1, 65) + Urns
        placeSpawner(level, chunkBox, random, -3, 1, 65, random.nextBoolean() ? EntityType.STRAY : EntityType.SKELETON);
        setRel(level, chunkBox, cursor, 3, 1, 65, sealedUrn());
        setRel(level, chunkBox, cursor, 3, 1, 67, sealedUrn());
        setRel(level, chunkBox, cursor, 0, 4, 66, siphonLantern(true));

        // 3. Enclosed Descending Passage-Grave Stairwell (dz = 60 -> 50, plunging dy = 0 -> -10!)
        for (int step = 0; step <= 10; step++) {
            int dz = 60 - step;
            int floorY = -step;
            for (int dx = -3; dx <= 3; dx++) {
                setRel(level, chunkBox, cursor, dx, floorY - 1, dz, cobbledDeep);
                for (int dy = floorY; dy <= floorY + 5; dy++) {
                    if (Math.abs(dx) == 3 || dy == floorY + 5) {
                        setRel(level, chunkBox, cursor, dx, dy, dz,
                                (Math.abs(dx) == 3 && step % 3 == 0) ? pillarY : agedMasonry(dx, dy, dz));
                    } else if (dy == floorY) {
                        BlockState tread = (step < 10)
                                ? deepslateStair(Direction.SOUTH, Half.BOTTOM)
                                : agedMasonry(dx, dy, dz);
                        setRel(level, chunkBox, cursor, dx, dy, dz, tread);
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }
    }

    // =========================================================================
    // PIECE 1: FLUTED PILLAR PASSAGE + FROST TRAPS + SPAWNER #2 (dz = 26..49, floor dy = -10)
    // =========================================================================
    private void buildFlutedPillarPassage(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor, RandomSource random) {
        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState pillarX = pillar(Direction.Axis.X);
        BlockState chiseled = chiseledStone();
        BlockState trap = frostTrap();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dz = 26; dz <= 49; dz++) {
            boolean rib = (dz - 26) % 4 == 0;
            for (int dx = -6; dx <= 6; dx++) {
                setRel(level, chunkBox, cursor, dx, -11, dz, Blocks.COBBLED_DEEPSLATE.defaultBlockState());
                // Floor at dy = -10 with 6 disguised Frost-Draft Trap Stones!
                boolean isTrap = (Math.abs(dx) == 1 && (dz == 31 || dz == 37 || dz == 43));
                setRel(level, chunkBox, cursor, dx, -10, dz, isTrap ? trap : agedMasonry(dx, -10, dz));

                for (int dy = -9; dy <= -3; dy++) {
                    boolean outerWall = (Math.abs(dx) == 6 || dy == -3);
                    if (outerWall) {
                        BlockState w = (rib && Math.abs(dx) == 6) ? pillarY
                                : ((rib && dy == -3 && Math.abs(dx) <= 4) ? pillarX : agedMasonry(dx, dy, dz));
                        setRel(level, chunkBox, cursor, dx, dy, dz, w);
                    } else if (rib && Math.abs(dx) == 4 && dy <= -4) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, dy == -4 ? chiseled : pillarY);
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Raised West Stray Archer Gallery at dx = -5..-4, dz = 35..39 + Spawner #2!
        for (int dz = 35; dz <= 39; dz++) {
            setRel(level, chunkBox, cursor, -5, -9, dz, agedMasonry(-5, -9, dz));
            setRel(level, chunkBox, cursor, -4, -9, dz, deepslateSlab(SlabType.BOTTOM));
        }
        placeSpawner(level, chunkBox, random, -5, -8, 37, EntityType.STRAY);

        // Ancient Burial Urns in East wall niches + Cobwebs
        setRel(level, chunkBox, cursor, 5, -9, 30, sealedUrn());
        setRel(level, chunkBox, cursor, 5, -9, 38, sealedUrn());
        setRel(level, chunkBox, cursor, 5, -9, 44, sealedUrn());
        setRel(level, chunkBox, cursor, 5, -4, 33, Blocks.COBWEB.defaultBlockState());
        setRel(level, chunkBox, cursor, -5, -4, 45, Blocks.COBWEB.defaultBlockState());
    }

    // =========================================================================
    // PIECE 2: PERMAFROST CHASM & ARCH BRIDGE + SPAWNER #3 (dz = 2..25, bridge dy = -10, pit dy = -15)
    // =========================================================================
    private void buildPermafrostChasmBridge(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor, RandomSource random) {
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState necrotic = resolveModBlock("necrotic_soil", () -> ModBlocks.NECROTIC_SOIL.get(), Blocks.COARSE_DIRT).defaultBlockState();
        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dz = 2; dz <= 25; dz++) {
            for (int dx = -9; dx <= 9; dx++) {
                setRel(level, chunkBox, cursor, dx, -16, dz, Blocks.COBBLED_DEEPSLATE.defaultBlockState());
                BlockState pitFloor = (Math.abs(dx) >= 4) ? blueIce : (((dx + dz) % 3 == 0) ? packedIce : necrotic);
                setRel(level, chunkBox, cursor, dx, -15, dz, pitFloor);

                for (int dy = -14; dy <= -3; dy++) {
                    if (Math.abs(dx) == 9 || dy == -3) {
                        setRel(level, chunkBox, cursor, dx, dy, dz,
                                (Math.abs(dx) == 9 && dz % 5 == 0) ? pillarY : agedMasonry(dx, dy, dz));
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }

            // Narrow Ancient Stone & Packed Ice Arch Bridge at dx = -1..+1, dy = -10!
            for (int bx = -1; bx <= 1; bx++) {
                BlockState deck = (bx == 0 && dz % 2 == 0) ? packedIce : agedMasonry(bx, -10, dz);
                setRel(level, chunkBox, cursor, bx, -10, dz, deck);
            }
            // Under-bridge stone piers at dz = 7 & dz = 19
            if (dz == 7 || dz == 19) {
                for (int py = -14; py <= -11; py++) {
                    setRel(level, chunkBox, cursor, 0, py, dz, pillarY);
                }
                setRel(level, chunkBox, cursor, -1, -9, dz, chiseledStone());
                setRel(level, chunkBox, cursor, 1, -9, dz, chiseledStone());
            }
        }

        // Stepped rubble climb-out along North chasm wall (dz = 3..7, dx = -3) so nobody gets trapped in the pit
        for (int s = 0; s < 5; s++) {
            for (int fillY = -14; fillY <= -14 + s; fillY++) {
                setRel(level, chunkBox, cursor, -3, fillY, 3 + s, Blocks.COBBLED_DEEPSLATE.defaultBlockState());
            }
        }

        // Spawner #3: Barrow Hound pack prowling the frozen chasm below!
        EntityType<?> houndType = resolveEntityType(BARROW_HOUND_ID, EntityType.STRAY);
        placeSpawner(level, chunkBox, random, 4, -14, 13, houndType);
        setRel(level, chunkBox, cursor, -5, -14, 10,
                resolveModBlock("rime_cap_mushroom", () -> ModBlocks.RIME_CAP_MUSHROOM.get(), Blocks.BROWN_MUSHROOM).defaultBlockState());
    }

    // =========================================================================
    // PIECE 3: OSSUARY CROSSROADS ROTUNDA + SPAWNER #4 (dx = -9..9, dz = -16..1, floor dy = -10)
    // =========================================================================
    private void buildOssuaryCrossroadsRotunda(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor, RandomSource random) {
        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState chiseled = chiseledStone();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -16; dz <= 1; dz++) {
                setRel(level, chunkBox, cursor, dx, -11, dz, Blocks.COBBLED_DEEPSLATE.defaultBlockState());
                boolean centerMedallion = Math.abs(dx) <= 1 && Math.abs(dz + 7) <= 1;
                setRel(level, chunkBox, cursor, dx, -10, dz, centerMedallion ? chiseled : agedMasonry(dx, -10, dz));

                boolean northSouthDoor = (dz == 1 || dz == -16) && Math.abs(dx) <= 2;
                boolean westEastDoor = (Math.abs(dx) == 9) && (dz >= -10 && dz <= -5);

                for (int dy = -9; dy <= -2; dy++) {
                    boolean border = (Math.abs(dx) == 9 || dz == 1 || dz == -16 || dy == -2);
                    if ((northSouthDoor || westEastDoor) && dy <= -5) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    } else if (border) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, agedMasonry(dx, dy, dz));
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Four corner Ancient Barrow Pillars framing the rotunda dome
        for (int[] p : new int[][]{{-5, -12}, {5, -12}, {-5, -3}, {5, -3}}) {
            for (int dy = -9; dy <= -3; dy++) {
                setRel(level, chunkBox, cursor, p[0], dy, p[1], dy == -3 ? chiseled : pillarY);
            }
        }

        // Spawner #4 at center of Rotunda + Urns in corners
        placeSpawner(level, chunkBox, random, 0, -9, -7, random.nextBoolean() ? EntityType.SKELETON : EntityType.ZOMBIE);
        setRel(level, chunkBox, cursor, 0, -8, -7, chiseled);
        setRel(level, chunkBox, cursor, -7, -9, -14, sealedUrn());
        setRel(level, chunkBox, cursor, 7, -9, -14, sealedUrn());
        setRel(level, chunkBox, cursor, -7, -9, -1, sealedUrn());
        setRel(level, chunkBox, cursor, 7, -9, -1, sealedUrn());
    }

    // =========================================================================
    // PIECE 4: WEST FROST-TRAP GAUNTLET (dx = -27..-10, dz = -13..-2, floor dy = -10)
    // =========================================================================
    private void buildWestFrostTrapGauntlet(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor) {
        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState pillarZ = pillar(Direction.Axis.Z);
        BlockState trap = frostTrap();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -27; dx <= -10; dx++) {
            boolean archRib = (dx == -14 || dx == -19 || dx == -24);
            for (int dz = -13; dz <= -2; dz++) {
                setRel(level, chunkBox, cursor, dx, -11, dz, Blocks.COBBLED_DEEPSLATE.defaultBlockState());
                boolean isTrap = (dz >= -9 && dz <= -6) && ((dx + dz) % 3 == 0) && dx <= -12 && dx >= -25;
                setRel(level, chunkBox, cursor, dx, -10, dz, isTrap ? trap : agedMasonry(dx, -10, dz));

                boolean eastWestDoor = (dx == -10 || dx == -27) && (dz >= -10 && dz <= -5);
                for (int dy = -9; dy <= -3; dy++) {
                    boolean wall = (dz == -13 || dz == -2 || dy == -3 || ((dx == -10 || dx == -27) && !eastWestDoor));
                    if (eastWestDoor && dy <= -5) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    } else if (wall) {
                        BlockState w = (archRib && (dz == -13 || dz == -2)) ? pillarY
                                : ((archRib && dy == -3) ? pillarZ : agedMasonry(dx, dy, dz));
                        setRel(level, chunkBox, cursor, dx, dy, dz, w);
                    } else if (archRib && (dz == -11 || dz == -4) && dy <= -4) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, pillarY);
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }
        setRel(level, chunkBox, cursor, -16, -9, -12, sealedUrn());
        setRel(level, chunkBox, cursor, -22, -9, -3, sealedUrn());
    }

    // =========================================================================
    // PIECE 5: WEST RELIQUARY CRYPT + SPAWNER #5 + CHEST #1 (dx = -48..-28, dz = -14..-1)
    // =========================================================================
    private void buildWestReliquaryCrypt(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor, RandomSource random) {
        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState chiseled = chiseledStone();
        BlockState trap = frostTrap();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -48; dx <= -28; dx++) {
            for (int dz = -14; dz <= -1; dz++) {
                setRel(level, chunkBox, cursor, dx, -11, dz, Blocks.COBBLED_DEEPSLATE.defaultBlockState());
                boolean isTrap = (dx == -33 && (dz == -9 || dz == -6));
                setRel(level, chunkBox, cursor, dx, -10, dz, isTrap ? trap : agedMasonry(dx, -10, dz));

                boolean eastDoor = (dx == -28 && dz >= -10 && dz <= -5);
                for (int dy = -9; dy <= -2; dy++) {
                    boolean wall = (dx == -48 || dz == -14 || dz == -1 || dy == -2 || (dx == -28 && !eastDoor));
                    if (eastDoor && dy <= -5) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    } else if (wall) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, agedMasonry(dx, dy, dz));
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        for (int px : new int[]{-44, -38, -32}) {
            for (int pz : new int[]{-12, -3}) {
                for (int dy = -9; dy <= -3; dy++) {
                    setRel(level, chunkBox, cursor, px, dy, pz, dy == -3 ? chiseled : pillarY);
                }
            }
        }

        // Raised West Reliquary Altar + Spawner #5 (Cryo-Stalker) + Loot Chest #1!
        for (int dz = -9; dz <= -6; dz++) {
            setRel(level, chunkBox, cursor, -46, -9, dz, chiseled);
        }
        EntityType<?> stalkerType = resolveEntityType(CRYO_STALKER_ID, EntityType.STRAY);
        placeSpawner(level, chunkBox, random, -40, -9, -8, stalkerType);
        placeLootChest(level, chunkBox, random, -46, -8, -8, Direction.EAST,
                ModStructures.FROST_BARROW_CATACOMBS_CRYPT_LOOT);
        setRel(level, chunkBox, cursor, -46, -8, -6, runedBrazier(true));
        setRel(level, chunkBox, cursor, -46, -9, -12, sealedUrn());
        setRel(level, chunkBox, cursor, -46, -9, -3, sealedUrn());
    }

    // =========================================================================
    // PIECE 6: EAST FUNERARY URN GALLERY (dx = 10..27, dz = -13..-2, floor dy = -10)
    // =========================================================================
    private void buildEastUrnGallery(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor) {
        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = 10; dx <= 27; dx++) {
            boolean rib = (dx == 14 || dx == 19 || dx == 24);
            for (int dz = -13; dz <= -2; dz++) {
                setRel(level, chunkBox, cursor, dx, -11, dz, Blocks.COBBLED_DEEPSLATE.defaultBlockState());
                setRel(level, chunkBox, cursor, dx, -10, dz, agedMasonry(dx, -10, dz));

                boolean door = (dx == 10 || dx == 27) && (dz >= -10 && dz <= -5);
                for (int dy = -9; dy <= -3; dy++) {
                    boolean wall = (dz == -13 || dz == -2 || dy == -3 || ((dx == 10 || dx == 27) && !door));
                    if (door && dy <= -5) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    } else if (wall) {
                        setRel(level, chunkBox, cursor, dx, dy, dz,
                                (rib && (dz == -13 || dz == -2)) ? pillarY : agedMasonry(dx, dy, dz));
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // 8 Sealed Ancient Barrow Burial Urns lining recessed catacomb shelves!
        for (int ux : new int[]{12, 16, 21, 25}) {
            setRel(level, chunkBox, cursor, ux, -9, -12, sealedUrn());
            setRel(level, chunkBox, cursor, ux, -9, -3, sealedUrn());
        }
        setRel(level, chunkBox, cursor, 18, -4, -7, Blocks.COBWEB.defaultBlockState());
    }

    // =========================================================================
    // PIECE 7: EAST WEB OSSUARY + SPAWNER #6 + CHEST #2 + CRACKED SECRET WALL (dx = 28..47)
    // =========================================================================
    private void buildEastWebOssuary(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor, RandomSource random) {
        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState cracked = resolveModBlock("cracked_barrow_bricks",
                () -> ModBlocks.CRACKED_BARROW_BRICKS.get(), Blocks.CRACKED_DEEPSLATE_BRICKS).defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = 28; dx <= 47; dx++) {
            for (int dz = -14; dz <= -1; dz++) {
                setRel(level, chunkBox, cursor, dx, -11, dz, Blocks.COBBLED_DEEPSLATE.defaultBlockState());
                setRel(level, chunkBox, cursor, dx, -10, dz, agedMasonry(dx, -10, dz));

                boolean westDoor = (dx == 28 && dz >= -10 && dz <= -5);
                boolean secretFalseWall = (dz == -14 && (dx == 38 || dx == 39));
                for (int dy = -9; dy <= -2; dy++) {
                    boolean wall = (dx == 47 || dz == -14 || dz == -1 || dy == -2 || (dx == 28 && !westDoor));
                    if (westDoor && dy <= -5) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    } else if (secretFalseWall && dy <= -7) {
                        // Telltale 2x3 Cracked Barrow Bricks false wall hiding Piece 8!
                        setRel(level, chunkBox, cursor, dx, dy, dz, cracked);
                    } else if (wall) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, agedMasonry(dx, dy, dz));
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        for (int px : new int[]{32, 37, 43}) {
            for (int dy = -9; dy <= -3; dy++) {
                setRel(level, chunkBox, cursor, px, dy, -12, pillarY);
                setRel(level, chunkBox, cursor, px, dy, -3, pillarY);
            }
        }

        // Spawner #6 (Cave Spider / Spider) + 6 Burial Urns + Cobwebs + Loot Chest #2!
        placeSpawner(level, chunkBox, random, 38, -9, -7,
                random.nextBoolean() ? EntityType.CAVE_SPIDER : EntityType.SPIDER);
        placeLootChest(level, chunkBox, random, 45, -9, -8, Direction.WEST,
                ModStructures.FROST_BARROW_CATACOMBS_CRYPT_LOOT);
        for (int ux : new int[]{34, 40, 45}) {
            setRel(level, chunkBox, cursor, ux, -9, -13, sealedUrn());
            setRel(level, chunkBox, cursor, ux, -9, -2, sealedUrn());
        }
        setRel(level, chunkBox, cursor, 36, -8, -6, Blocks.COBWEB.defaultBlockState());
        setRel(level, chunkBox, cursor, 41, -4, -9, Blocks.COBWEB.defaultBlockState());
        setRel(level, chunkBox, cursor, 44, -8, -11, Blocks.COBWEB.defaultBlockState());
    }

    // =========================================================================
    // PIECE 8: SEALED SECRET TOMB NOOK + CHEST #3 (dx = 34..44, dz = -24..-15)
    // =========================================================================
    private void buildEastSealedSecretNook(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor, RandomSource random) {
        BlockState chiseled = chiseledStone();
        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = 34; dx <= 44; dx++) {
            for (int dz = -24; dz <= -15; dz++) {
                setRel(level, chunkBox, cursor, dx, -11, dz, Blocks.COBBLED_DEEPSLATE.defaultBlockState());
                setRel(level, chunkBox, cursor, dx, -10, dz, Math.abs(dx - 39) <= 1 ? chiseled : agedMasonry(dx, -10, dz));
                boolean southPassage = (dz == -15 && (dx == 38 || dx == 39));
                for (int dy = -9; dy <= -4; dy++) {
                    boolean wall = (dx == 34 || dx == 44 || dz == -24 || dy == -4 || (dz == -15 && !southPassage));
                    if (southPassage && dy <= -7) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    } else if (wall) {
                        setRel(level, chunkBox, cursor, dx, dy, dz,
                                ((dx == 34 || dx == 44) && dz == -20) ? pillarY : agedMasonry(dx, dy, dz));
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        placeLootChest(level, chunkBox, random, 39, -9, -22, Direction.SOUTH,
                ModStructures.FROST_BARROW_CATACOMBS_SANCTUM_LOOT);
        setRel(level, chunkBox, cursor, 36, -9, -22, sealedUrn());
        setRel(level, chunkBox, cursor, 42, -9, -22, sealedUrn());
        setRel(level, chunkBox, cursor, 39, -5, -20, siphonLantern(true));
    }

    // =========================================================================
    // PIECE 9: GRAND MEGALITHIC STAIRS (dx = -5..5, dz = -38..-17, dy = -10 -> -18)
    // =========================================================================
    private void buildGrandMegalithicStairs(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor) {
        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState chiseled = chiseledStone();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dz = -17; dz >= -38; dz--) {
            int progress = -17 - dz; // 0..21
            int drop = Math.min(8, progress / 2); // descends smoothly -10 -> -18 by dz = -33
            int floorY = -10 - drop;
            boolean stepEdge = (progress < 16) && (progress % 2 == 1);
            boolean vanguardDoors = (dz <= -31 && dz >= -35);

            for (int dx = -5; dx <= 5; dx++) {
                setRel(level, chunkBox, cursor, dx, floorY - 1, dz, Blocks.COBBLED_DEEPSLATE.defaultBlockState());
                for (int dy = -19; dy <= -3; dy++) {
                    if (dy < floorY) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, agedMasonry(dx, dy, dz));
                    } else if (dy == floorY) {
                        BlockState tread = (stepEdge && Math.abs(dx) <= 2)
                                ? deepslateStair(Direction.SOUTH, Half.BOTTOM)
                                : agedMasonry(dx, dy, dz);
                        setRel(level, chunkBox, cursor, dx, dy, dz, tread);
                    } else if (dy <= floorY + 6) {
                        if (Math.abs(dx) == 5) {
                            if (vanguardDoors && dy <= -14) {
                                setRel(level, chunkBox, cursor, dx, dy, dz, air);
                            } else {
                                setRel(level, chunkBox, cursor, dx, dy, dz,
                                        (dz % 4 == 0) ? pillarY : agedMasonry(dx, dy, dz));
                            }
                        } else if (dy == floorY + 6) {
                            setRel(level, chunkBox, cursor, dx, dy, dz,
                                    (dx == 0 && dz % 4 == 0) ? chiseled : agedMasonry(dx, dy, dz));
                        } else {
                            setRel(level, chunkBox, cursor, dx, dy, dz, air);
                        }
                    }
                }
            }
        }
    }

    // =========================================================================
    // PIECES 10 & 11: TWIN VANGUARD HONOUR-GUARD CRYPTS + SPAWNERS #7 & #8
    // =========================================================================
    private void buildVanguardCrypt(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor,
                                    RandomSource random, boolean westSide) {
        int x0 = westSide ? -19 : 6;
        int x1 = westSide ? -6 : 19;
        int doorX = westSide ? -6 : 6;
        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState chiseled = chiseledStone();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = x0; dx <= x1; dx++) {
            for (int dz = -38; dz <= -27; dz++) {
                setRel(level, chunkBox, cursor, dx, -19, dz, Blocks.COBBLED_DEEPSLATE.defaultBlockState());
                setRel(level, chunkBox, cursor, dx, -18, dz, agedMasonry(dx, -18, dz));

                boolean stairDoor = (dx == doorX && dz >= -35 && dz <= -31);
                for (int dy = -17; dy <= -11; dy++) {
                    boolean wall = (dx == x0 || dx == x1 || dz == -38 || dz == -27 || dy == -11);
                    if (stairDoor && dy <= -14) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    } else if (wall) {
                        setRel(level, chunkBox, cursor, dx, dy, dz,
                                ((dx == x0 || dx == x1) && dz == -33) ? pillarY : agedMasonry(dx, dy, dz));
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        int midX = westSide ? -13 : 13;
        EntityType<?> guardType = westSide ? EntityType.STRAY : resolveEntityType(BARROW_HOUND_ID, EntityType.STRAY);
        placeSpawner(level, chunkBox, random, midX, -17, -33, guardType);
        setRel(level, chunkBox, cursor, midX, -16, -33, chiseled);
        setRel(level, chunkBox, cursor, westSide ? -17 : 17, -17, -36, sealedUrn());
        setRel(level, chunkBox, cursor, westSide ? -17 : 17, -17, -29, sealedUrn());
    }

    // =========================================================================
    // PIECE 12: SUNKEN PERMAFROST SANCTUM + WIGHT GOLEM + CORBELLED ARCH (dz = -66..-39)
    // =========================================================================
    private void buildSunkenSanctumCenter(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor) {
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState chiseled = chiseledStone();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -10; dx <= 10; dx++) {
            for (int dz = -66; dz <= -39; dz++) {
                setRel(level, chunkBox, cursor, dx, -20, dz, Blocks.COBBLED_DEEPSLATE.defaultBlockState());
                setRel(level, chunkBox, cursor, dx, -19, dz, Blocks.COBBLED_DEEPSLATE.defaultBlockState());

                double r = Math.hypot(dx, dz + 52.5D);
                boolean causeway = Math.abs(dx) <= 2;
                BlockState floor = (!causeway && r >= 5.2D && r <= 9.2D)
                        ? (((dx + dz) % 2 == 0) ? blueIce : packedIce)
                        : agedMasonry(dx, -18, dz);
                setRel(level, chunkBox, cursor, dx, -18, dz, floor);

                boolean southStairDoor = (dz == -39 && Math.abs(dx) <= 3);
                boolean sideAisleOpen = (Math.abs(dx) == 10 && dz >= -62 && dz <= -43);

                for (int dy = -17; dy <= -7; dy++) {
                    if (dz == -66) {
                        // OPEN ANCIENT CORBELLED STONE ARCHWAY INTO INNER BURIAL CHAMBER (ZERO PORTCULLIS!)
                        boolean archOpen = (Math.abs(dx) <= 2 && dy <= -14)
                                || (Math.abs(dx) <= 1 && dy == -13)
                                || (dx == 0 && dy == -12);
                        if (archOpen) {
                            setRel(level, chunkBox, cursor, dx, dy, dz, air);
                        } else if (Math.abs(dx) == 3 && dy <= -12) {
                            setRel(level, chunkBox, cursor, dx, dy, dz, pillarY);
                        } else if (Math.abs(dx) <= 2 && dy == -11) {
                            setRel(level, chunkBox, cursor, dx, dy, dz, chiseled);
                        } else {
                            setRel(level, chunkBox, cursor, dx, dy, dz, agedMasonry(dx, dy, dz));
                        }
                    } else if (southStairDoor && dy <= -13) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    } else if (sideAisleOpen && dy <= -11) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    } else if (Math.abs(dx) == 10 || dz == -39 || dy == -7) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, agedMasonry(dx, dy, dz));
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Four Towering Ancient Barrow Pillars supporting the sunken vault
        for (int[] col : new int[][]{{-6, -59}, {6, -59}, {-6, -46}, {6, -46}}) {
            for (int dy = -17; dy <= -8; dy++) {
                setRel(level, chunkBox, cursor, col[0], dy, col[1],
                        (dy == -17 || dy == -8) ? chiseled : pillarY);
            }
        }

        // Central Sanctum Dais + 3 Runed Braziers + Barrow Wight Golem Sentinel!
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -56; dz <= -50; dz++) {
                setRel(level, chunkBox, cursor, dx, -17, dz,
                        (Math.abs(dx) <= 1 && Math.abs(dz + 53) <= 1) ? chiseled : agedMasonry(dx, -17, dz));
            }
        }
        setRel(level, chunkBox, cursor, -3, -16, -56, runedBrazier(true));
        setRel(level, chunkBox, cursor, 3, -16, -56, runedBrazier(true));
        setRel(level, chunkBox, cursor, 0, -16, -50, runedBrazier(true));

        trySpawnSanctumWightGolem(level, chunkBox);
    }

    // =========================================================================
    // PIECES 13 & 14: SANCTUM WEST & EAST SARCOPHAGUS AISLES (dx = +/-11..20, dz = -64..-41)
    // =========================================================================
    private void buildSanctumSideAisle(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor, boolean westSide) {
        int x0 = westSide ? -20 : 11;
        int x1 = westSide ? -11 : 20;
        int innerX = westSide ? -11 : 11;
        int backX = westSide ? -19 : 19;
        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState trap = frostTrap();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = x0; dx <= x1; dx++) {
            for (int dz = -64; dz <= -41; dz++) {
                setRel(level, chunkBox, cursor, dx, -20, dz, Blocks.COBBLED_DEEPSLATE.defaultBlockState());
                setRel(level, chunkBox, cursor, dx, -19, dz, Blocks.COBBLED_DEEPSLATE.defaultBlockState());
                boolean isTrap = westSide && (dx == -15 && (dz == -56 || dz == -49));
                setRel(level, chunkBox, cursor, dx, -18, dz, isTrap ? trap : agedMasonry(dx, -18, dz));

                boolean openToSanctum = (dx == innerX && dz >= -62 && dz <= -43);
                for (int dy = -17; dy <= -9; dy++) {
                    boolean wall = (dx == x0 || dx == x1 || dz == -64 || dz == -41 || dy == -9);
                    if (openToSanctum && dy <= -11) {
                        if (dz % 6 == 0) {
                            setRel(level, chunkBox, cursor, dx, dy, dz, pillarY);
                        } else {
                            setRel(level, chunkBox, cursor, dx, dy, dz, air);
                        }
                    } else if (wall) {
                        setRel(level, chunkBox, cursor, dx, dy, dz, agedMasonry(dx, dy, dz));
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Stone sarcophagus biers + Sealed Funerary Urns
        for (int uz : new int[]{-60, -53, -46}) {
            setRel(level, chunkBox, cursor, backX, -17, uz, sealedUrn());
            setRel(level, chunkBox, cursor, backX, -17, uz + 2, deepslateSlab(SlabType.BOTTOM));
            setRel(level, chunkBox, cursor, backX, -17, uz + 3, chiseledStone());
        }
    }

    // =========================================================================
    // PIECE 15: CORBELLED INNER BURIAL CHAMBER + 3 GRAND TOMB CHESTS (dz = -82..-67)
    // =========================================================================
    private void buildInnerBurialChamber(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor, RandomSource random) {
        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState chiseled = chiseledStone();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -82; dz <= -67; dz++) {
                setRel(level, chunkBox, cursor, dx, -19, dz, Blocks.COBBLED_DEEPSLATE.defaultBlockState());
                setRel(level, chunkBox, cursor, dx, -18, dz,
                        Math.abs(dx) <= 2 ? chiseled : agedMasonry(dx, -18, dz));

                for (int dy = -17; dy <= -9; dy++) {
                    if (dz == -67) {
                        boolean archOpen = (Math.abs(dx) <= 2 && dy <= -14)
                                || (Math.abs(dx) <= 1 && dy == -13)
                                || (dx == 0 && dy == -12);
                        setRel(level, chunkBox, cursor, dx, dy, dz, archOpen ? air : agedMasonry(dx, dy, dz));
                    } else if (Math.abs(dx) == 9 || dz == -82 || dy == -9) {
                        setRel(level, chunkBox, cursor, dx, dy, dz,
                                (Math.abs(dx) == 9 && dz % 4 == 0) ? pillarY : agedMasonry(dx, dy, dz));
                    } else {
                        setRel(level, chunkBox, cursor, dx, dy, dz, air);
                    }
                }
            }
        }

        // Raised Burial Dais at North Wall (dz = -80..-78) + 3 Grand Tomb Chests (#4, #5, #6) + 4 Urns!
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -80; dz <= -78; dz++) {
                setRel(level, chunkBox, cursor, dx, -17, dz, Math.abs(dx) <= 2 ? chiseled : agedMasonry(dx, -17, dz));
            }
        }
        placeLootChest(level, chunkBox, random, -3, -16, -79, Direction.SOUTH,
                ModStructures.FROST_BARROW_CATACOMBS_SANCTUM_LOOT);
        placeLootChest(level, chunkBox, random, 0, -16, -80, Direction.SOUTH,
                ModStructures.FROST_BARROW_CATACOMBS_SANCTUM_LOOT);
        placeLootChest(level, chunkBox, random, 3, -16, -79, Direction.SOUTH,
                ModStructures.FROST_BARROW_CATACOMBS_SANCTUM_LOOT);

        setRel(level, chunkBox, cursor, -6, -17, -80, sealedUrn());
        setRel(level, chunkBox, cursor, 6, -17, -80, sealedUrn());
        setRel(level, chunkBox, cursor, -6, -17, -71, sealedUrn());
        setRel(level, chunkBox, cursor, 6, -17, -71, sealedUrn());
        setRel(level, chunkBox, cursor, -4, -15, -75, runedBrazier(true));
        setRel(level, chunkBox, cursor, 4, -15, -75, runedBrazier(true));
        setRel(level, chunkBox, cursor, 0, -10, -76, siphonLantern(true));
    }

    // =========================================================================
    // SHARED ANCIENT BLOCK, SPAWNER, LOOT & SENTINEL HELPERS
    // =========================================================================
    private BlockState agedMasonry(int dx, int dy, int dz) {
        int h = Math.floorMod(dx * 17 + dy * 31 + dz * 13, 12);
        if (h <= 3) {
            return resolveModBlock("cracked_barrow_bricks",
                    () -> ModBlocks.CRACKED_BARROW_BRICKS.get(), Blocks.CRACKED_DEEPSLATE_BRICKS).defaultBlockState();
        }
        if (h <= 6) {
            return resolveModBlock("mossy_barrow_bricks",
                    () -> ModBlocks.MOSSY_BARROW_BRICKS.get(), Blocks.DEEPSLATE_BRICKS).defaultBlockState();
        }
        if (h == 7) {
            return Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        }
        return resolveModBlock("barrow_stone_bricks",
                () -> ModBlocks.BARROW_STONE_BRICKS.get(), Blocks.DEEPSLATE_BRICKS).defaultBlockState();
    }

    private BlockState pillar(Direction.Axis axis) {
        BlockState st = resolveModBlock("frost_barrow_pillar",
                () -> ModBlocks.FROST_BARROW_PILLAR.get(), Blocks.POLISHED_BASALT).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    private BlockState chiseledStone() {
        return resolveModBlock("chiseled_frost_barrow_stone",
                () -> ModBlocks.CHISELED_FROST_BARROW_STONE.get(), Blocks.CHISELED_DEEPSLATE).defaultBlockState();
    }

    private BlockState frostTrap() {
        return resolveModBlock("frost_breath_trap",
                () -> ModBlocks.FROST_BREATH_TRAP.get(), Blocks.CHISELED_DEEPSLATE).defaultBlockState();
    }

    private BlockState sealedUrn() {
        BlockState st = resolveModBlock("barrow_burial_urn",
                () -> ModBlocks.BARROW_BURIAL_URN.get(), Blocks.DECORATED_POT).defaultBlockState();
        if (st.hasProperty(BarrowBurialUrnBlock.SEALED)) {
            st = st.setValue(BarrowBurialUrnBlock.SEALED, true);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    private BlockState runedBrazier(boolean lit) {
        BlockState st = resolveModBlock("runed_brazier",
                () -> ModBlocks.RUNED_BRAZIER.get(), Blocks.SOUL_CAMPFIRE).defaultBlockState();
        Property<?> p = st.getBlock().getStateDefinition().getProperty("lit");
        if (p instanceof BooleanProperty bp) {
            st = st.setValue(bp, lit);
        }
        return st;
    }

    private BlockState siphonLantern(boolean hanging) {
        BlockState st = resolveModBlock("crypt_siphon_lantern",
                () -> ModBlocks.CRYPT_SIPHON_LANTERN.get(), Blocks.SOUL_LANTERN).defaultBlockState();
        if (st.hasProperty(LanternBlock.HANGING)) {
            st = st.setValue(LanternBlock.HANGING, hanging);
        } else {
            Property<?> p = st.getBlock().getStateDefinition().getProperty("hanging");
            if (p instanceof BooleanProperty bp) {
                st = st.setValue(bp, hanging);
            }
        }
        return st;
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

    private static Block resolveModBlock(String path, Supplier<Block> supplier, Block fallback) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path);
        Optional<Block> opt = BuiltInRegistries.BLOCK.getOptional(id);
        if (opt.isPresent()) {
            return opt.get();
        }
        try {
            Block b = supplier.get();
            if (b != null) {
                return b;
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private static EntityType<?> resolveEntityType(ResourceLocation id, EntityType<?> fallback) {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(fallback);
    }

    private void setRel(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor, int dx, int dy, int dz, BlockState state) {
        int wx = this.originX + dx;
        int wy = this.baseY + dy;
        int wz = this.originZ + dz;
        if (!chunkBox.isInside(wx, wy, wz)) {
            return;
        }
        cursor.set(wx, wy, wz);
        level.setBlock(cursor, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private void fillFoundationDown(WorldGenLevel level, BoundingBox chunkBox, BlockPos.MutableBlockPos cursor, int dx, int startDy, int dz, BlockState state) {
        int wx = this.originX + dx;
        int wz = this.originZ + dz;
        if (wx < chunkBox.minX() || wx > chunkBox.maxX() || wz < chunkBox.minZ() || wz > chunkBox.maxZ()) {
            return;
        }
        int topWy = this.baseY + startDy;
        int minAllowedY = Math.max(level.getMinY() + 2, topWy - 12);
        for (int wy = topWy; wy >= minAllowedY; wy--) {
            cursor.set(wx, wy, wz);
            BlockState existing = level.getBlockState(cursor);
            if (existing.isAir() || !existing.getFluidState().isEmpty() || existing.canBeReplaced()) {
                level.setBlock(cursor, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            } else {
                break;
            }
        }
    }

    private void placeSpawner(WorldGenLevel level, BoundingBox chunkBox, RandomSource random, int dx, int dy, int dz, EntityType<?> entityType) {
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

    private void trySpawnSanctumWightGolem(WorldGenLevel level, BoundingBox chunkBox) {
        if (this.spawnedSanctumSentinel) {
            return;
        }
        int sx = this.originX;
        int sy = this.baseY - 16;
        int sz = this.originZ - 53;
        if (!chunkBox.isInside(sx, sy, sz)) {
            return;
        }
        this.spawnedSanctumSentinel = true;
        Optional<EntityType<?>> typeOpt = BuiltInRegistries.ENTITY_TYPE.getOptional(BARROW_WIGHT_GOLEM_ID);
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
