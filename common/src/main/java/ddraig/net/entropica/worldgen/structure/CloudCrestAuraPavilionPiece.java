package ddraig.net.entropica.worldgen.structure;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import ddraig.net.entropica.worldgen.feature.biome18.Biome18FeatureHelper;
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
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

import java.util.Optional;

/**
 * Programmatic 3D generator for Biome #18's core-free &amp; anchor-free summit pavilion:
 * {@code Cloud-Crest Aura Pavilion} ({@code 18 x 18 x 20},
 * {@code dx = -9..+8, dy = -5..+14, dz = -9..+8} — strictly ZERO Core or Anchor blocks):
 * <ul>
 *   <li><b>1. Peak Foundation &amp; Billowy Cloud-Bank Collar ({@code dy = -5..0})</b>:
 *       {@code Blue Ice}, {@code Zephyr Ice}, {@code Mirage Ice}, and {@code Calcite} peak pedestal
 *       ringed by a billowy {@code entropica:cloud_bank_block} waist collar and {@code Aura-Drift Sedge}.</li>
 *   <li><b>2. Two Windswept Krummholz Silver Pines</b>:
 *       Persistent {@code silver_pine_leaves} ({@code PERSISTENT = true}) &amp; {@code silver_pine_log}
 *       clinging to the NW/SE and NE/SW peak shoulders.</li>
 *   <li><b>3. Octagonal Launch Deck &amp; {@code 3x3} {@code Zephyr Updraft Grate} Pad ({@code dy = 1})</b>:
 *       {@code Calcite}, {@code Silver Pine Planks}, and {@code Mirage Ice} deck with cardinal
 *       {@code Calcite} step approaches and an active {@code 3x3} central glider launch pad.</li>
 *   <li><b>4. 8 Pillars, 4 {@code Aura Glass} Windscreens, Pagoda-Eave Roof &amp; Open Launch Oculus ({@code dy = 2..12})</b>:
 *       {@code Calcite} &amp; {@code Silver Pine Log} colonnade supporting a tiered pagoda roof with an
 *       unobstructed central sky oculus directly above the updraft launch pad.</li>
 *   <li><b>5. 4 {@code Wind-Baffle Lantern}s &amp; 2 Clean Mountaineer Chests</b>:
 *       Four corner lanterns creating a warm summit sanctuary plus two supply chests populated from
 *       {@link ModStructures#CLOUD_CREST_AURA_PAVILION_CHEST_LOOT} (strictly core-free and shard-free).</li>
 * </ul>
 */
public class CloudCrestAuraPavilionPiece extends StructurePiece {

    private static final ResourceLocation CLOUD_PLUME_JACKALOPE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cloud_plume_jackalope");

    private static final int[][] OCTAGON_PILLARS = {
            {-4, -2}, {-2, -4}, {2, -4}, {4, -2},
            {-4,  2}, {-2,  4}, {2,  4}, {4,  2}
    };

    private static final int[][] DIAGONAL_WINDSCREENS = {
            {-3, -3}, {3, -3}, {-3, 3}, {3, 3}
    };

    private static final int[][] CORNER_BAFFLE_LANTERNS = {
            {-4, -4}, {4, -4}, {-4, 4}, {4, 4}
    };

    private static final int[][] KRUMMHOLZ_PINES = {
            {-7, 5}, {5, -7}
    };

    private final int originX;
    private final int baseY;
    private final int originZ;
    private boolean spawnedFirstJackalope;
    private boolean spawnedSecondJackalope;

    public CloudCrestAuraPavilionPiece(int originX, int baseY, int originZ) {
        // Exact 18 (X: -9..+8) x 20 (Y: -5..+14) x 18 (Z: -9..+8) bounding box
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 9,
                baseY - 5,
                originZ - 9,
                originX + 8,
                baseY + 14,
                originZ + 8
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
        this.spawnedFirstJackalope = false;
        this.spawnedSecondJackalope = false;
    }

    public CloudCrestAuraPavilionPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 9);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 5);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 9);
        this.spawnedFirstJackalope = tag.getBooleanOr("SpawnedFirstJackalope", false);
        this.spawnedSecondJackalope = tag.getBooleanOr("SpawnedSecondJackalope", false);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.CLOUD_CREST_AURA_PAVILION_PIECE.isPresent()) {
            return ModStructures.CLOUD_CREST_AURA_PAVILION_PIECE.get();
        }
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                Entropica.MODID, "cloud_crest_aura_pavilion_piece");
        return BuiltInRegistries.STRUCTURE_PIECE.getOptional(id).orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putBoolean("SpawnedFirstJackalope", this.spawnedFirstJackalope);
        tag.putBoolean("SpawnedSecondJackalope", this.spawnedSecondJackalope);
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

    public BlockPos getWestSupplyChestPos() {
        return toWorld(-3, 2, 0);
    }

    public BlockPos getNorthSupplyChestPos() {
        return toWorld(0, 2, -3);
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
        buildPeakFoundationCloudCollarAndPines(level, chunkBox);
        buildOctagonalDeckAndUpdraftLaunchPad(level, chunkBox);
        buildColonnadePagodaRoofLanternsAndChests(level, chunkBox, random);
        spawnPavilionJackalopes(level, chunkBox);
    }

    private void buildPeakFoundationCloudCollarAndPines(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState mirageIce = Biome18FeatureHelper.mirageIce();
        BlockState zephyrIce = Biome18FeatureHelper.zephyrIce();
        BlockState cloudBank = Biome18FeatureHelper.cloudBankBlock();
        BlockState logY = Biome18FeatureHelper.silverPineLog(Direction.Axis.Y);
        BlockState leaves = Biome18FeatureHelper.persistentSilverPineLeaves();
        Optional<Block> sedgeOpt = BuiltInRegistries.BLOCK.getOptional(Biome18FeatureHelper.AURA_DRIFT_SEDGE_ID);

        // 1. Clear above-deck volume inside the 18x18 pavilion footprint (dy = 1..14)
        for (int dx = -9; dx <= 8; dx++) {
            for (int dz = -9; dz <= 8; dz++) {
                double rx = dx + 0.5D;
                double rz = dz + 0.5D;
                if (Math.hypot(rx, rz) <= 9.1D) {
                    for (int dy = 1; dy <= 14; dy++) {
                        setRel(level, chunkBox, dx, dy, dz, air);
                    }
                }
            }
        }

        // 2. Sculpted Blue Ice / Zephyr Ice / Mirage Ice / Calcite peak pedestal + Cloud-Bank Cushion collar
        for (int dx = -9; dx <= 8; dx++) {
            for (int dz = -9; dz <= 8; dz++) {
                double rx = dx + 0.5D;
                double rz = dz + 0.5D;
                double r = Math.hypot(rx, rz);
                if (r > 8.9D) {
                    continue;
                }

                // Billowy Cloud-Bank Cushion collar ringing the peak waist (5.9 <= r <= 8.9)
                if (r >= 5.9D) {
                    setRel(level, chunkBox, dx, -2, dz, cloudBank);
                    if (((dx + dz) & 1) == 0 || r > 7.1D) {
                        setRel(level, chunkBox, dx, -1, dz, cloudBank);
                    }
                }

                // Solid glacial & calcite summit core (r <= 6.8)
                if (r <= 6.8D) {
                    setRel(level, chunkBox, dx, -5, dz, packedIce);
                    setRel(level, chunkBox, dx, -4, dz, blueIce);
                    setRel(level, chunkBox, dx, -3, dz, blueIce);
                    setRel(level, chunkBox, dx, -2, dz, (Math.floorMod(dx * dz, 3) != 0) ? blueIce : zephyrIce);
                    setRel(level, chunkBox, dx, -1, dz, (((dx + dz) & 1) == 0) ? mirageIce : blueIce);
                    setRel(level, chunkBox, dx, 0, dz, (r > 5.3D) ? mirageIce : calcite);

                    // Seal downward into steep peak flanks so the pavilion never floats on razor ridges
                    if (r <= 6.2D) {
                        fillSummitSupportDown(level, chunkBox, dx, -6, dz, blueIce, packedIce, calcite);
                    }

                    // Perimeter Aura-Drift Sedge tufts
                    if (sedgeOpt.isPresent() && r >= 5.5D && r <= 6.6D && Math.floorMod(dx * 3 + dz * 5, 7) == 0) {
                        setRelNoShapeUpdate(level, chunkBox, dx, 1, dz,
                                Biome18FeatureHelper.nonWaterlogged(sedgeOpt.get().defaultBlockState()));
                    }
                }
            }
        }

        // 3. Two Windswept Krummholz Silver Pines (PERSISTENT = true)
        for (int[] pine : KRUMMHOLZ_PINES) {
            int tx = pine[0];
            int tz = pine[1];
            setRel(level, chunkBox, tx, 0, tz, blueIce);
            setRel(level, chunkBox, tx, 1, tz, logY);
            for (int ox = 0; ox <= 2; ox++) {
                for (int oz = -1; oz <= 1; oz++) {
                    if (Math.abs(ox - 1) + Math.abs(oz) <= 2) {
                        BlockState canopy = (ox == 1 && oz == 0) ? logY : leaves;
                        setRel(level, chunkBox, tx + ox, 2, tz + oz, canopy);
                    }
                }
            }
            setRel(level, chunkBox, tx + 1, 3, tz, leaves);
            setRel(level, chunkBox, tx + 2, 3, tz, leaves);
        }
    }

    private void buildOctagonalDeckAndUpdraftLaunchPad(WorldGenLevel level, BoundingBox chunkBox) {
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState planks = Biome18FeatureHelper.silverPinePlanks();
        BlockState mirageIce = Biome18FeatureHelper.mirageIce();
        BlockState updraftGrate = Biome18FeatureHelper.zephyrUpdraftGrate();

        // Octagonal deck (dx, dz in -5..5 with |dx| + |dz| <= 8) + central 3x3 Zephyr Updraft Grate launch pad!
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                int ax = Math.abs(dx);
                int az = Math.abs(dz);
                if (ax + az <= 8 && Math.max(ax, az) <= 5) {
                    if (ax <= 1 && az <= 1) {
                        setRelAndTick(level, chunkBox, dx, 1, dz, updraftGrate, 2);
                    } else if (Math.max(ax, az) == 5 || ax + az == 8) {
                        setRel(level, chunkBox, dx, 1, dz, planks);
                    } else if (ax == az) {
                        setRel(level, chunkBox, dx, 1, dz, mirageIce);
                    } else {
                        setRel(level, chunkBox, dx, 1, dz, calcite);
                    }
                }
            }
        }

        // Four cardinal Calcite entry step aprons (±6)
        for (int w = -1; w <= 1; w++) {
            setRel(level, chunkBox, w, 1, 6, calcite);
            setRel(level, chunkBox, w, 1, -6, calcite);
            setRel(level, chunkBox, 6, 1, w, calcite);
            setRel(level, chunkBox, -6, 1, w, calcite);
        }
    }

    private void buildColonnadePagodaRoofLanternsAndChests(
            WorldGenLevel level,
            BoundingBox chunkBox,
            RandomSource random
    ) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState logY = Biome18FeatureHelper.silverPineLog(Direction.Axis.Y);
        BlockState planks = Biome18FeatureHelper.silverPinePlanks();
        BlockState auraGlass = Biome18FeatureHelper.auraGlass();
        BlockState baffleLantern = Biome18FeatureHelper.windBaffleLantern();

        // 1. Eight Calcite + Silver Pine Log pillars (dy = 2..8)
        for (int[] p : OCTAGON_PILLARS) {
            for (int dy = 2; dy <= 8; dy++) {
                BlockState pState = (dy == 2 || dy == 8) ? calcite : logY;
                setRel(level, chunkBox, p[0], dy, p[1], pState);
            }
        }

        // 2. Four diagonal Aura Glass windscreens (dy = 2..6)
        for (int[] ws : DIAGONAL_WINDSCREENS) {
            for (int dy = 2; dy <= 6; dy++) {
                setRel(level, chunkBox, ws[0], dy, ws[1], auraGlass);
            }
        }

        // 3. Tiered Pagoda-Eave Silver Pine Planks / Calcite / Aura Glass Roof (dy = 9..12)
        //    with open central glider launch oculus!
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                int ax = Math.abs(dx);
                int az = Math.abs(dz);
                int d = Math.max(ax, az);
                if (d == 6 && ax + az <= 10) {
                    setRel(level, chunkBox, dx, 9, dz, planks);
                } else if (d >= 3 && d <= 5 && ax + az <= 9) {
                    setRel(level, chunkBox, dx, 10, dz, (d == 4) ? calcite : planks);
                }
            }
        }

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                int ax = Math.abs(dx);
                int az = Math.abs(dz);
                int d = Math.max(ax, az);
                if (d >= 2 && d <= 3 && ax + az <= 5) {
                    setRel(level, chunkBox, dx, 11, dz, (d == 2) ? auraGlass : planks);
                } else if (d == 2 && ax + az == 4) {
                    setRel(level, chunkBox, dx, 11, dz, planks);
                }
            }
        }

        // Crown oculus collar at dy = 12 leaving the central launch shaft open to the sky!
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int ax = Math.abs(dx);
                int az = Math.abs(dz);
                if (Math.max(ax, az) == 2 && ax + az <= 3) {
                    setRel(level, chunkBox, dx, 12, dz, calcite);
                }
            }
        }
        // Ensure central 3x3 updraft launch shaft (dx, dz in -1..1, dy = 2..14) stays 100% clear sky air!
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dy = 2; dy <= 14; dy++) {
                    setRel(level, chunkBox, dx, dy, dz, air);
                }
            }
        }

        // 4. Four corner Wind-Baffle Lanterns (dy = 8, beneath dy = 9/10 eave brackets)
        for (int[] lb : CORNER_BAFFLE_LANTERNS) {
            setRel(level, chunkBox, lb[0], 9, lb[1], planks);
            setRelAndTick(level, chunkBox, lb[0], 8, lb[1], baffleLantern, 40);
        }

        // 5. Two clean Mountaineer Supply Chests (strictly core-free, anchor-free, and blessing-shard-free)
        placePavilionChest(level, chunkBox, random, -3, 2, 0, Direction.EAST);
        placePavilionChest(level, chunkBox, random, 0, 2, -3, Direction.SOUTH);
    }

    private void placePavilionChest(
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
                level, random, pos, ModStructures.CLOUD_CREST_AURA_PAVILION_CHEST_LOOT);
    }

    private void spawnPavilionJackalopes(WorldGenLevel level, BoundingBox chunkBox) {
        Optional<EntityType<?>> jackalopeOpt = BuiltInRegistries.ENTITY_TYPE.getOptional(CLOUD_PLUME_JACKALOPE_ID);
        if (jackalopeOpt.isEmpty()) {
            return;
        }
        EntityType<?> type = jackalopeOpt.get();

        if (!this.spawnedFirstJackalope) {
            BlockPos pos1 = toWorld(-2, 2, 2);
            if (chunkBox.isInside(pos1)) {
                this.spawnedFirstJackalope = true;
                spawnPersistentEntity(level, type, pos1);
            }
        }
        if (!this.spawnedSecondJackalope) {
            BlockPos pos2 = toWorld(2, 2, -2);
            if (chunkBox.isInside(pos2)) {
                this.spawnedSecondJackalope = true;
                spawnPersistentEntity(level, type, pos2);
            }
        }
    }

    private static void spawnPersistentEntity(WorldGenLevel level, EntityType<?> type, BlockPos pos) {
        Entity entity = type.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
        if (entity == null) {
            return;
        }
        entity.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        if (entity instanceof Mob mob) {
            mob.setPersistenceRequired();
        }
        level.addFreshEntityWithPassengers(entity);
    }

    private void fillSummitSupportDown(
            WorldGenLevel level,
            BoundingBox chunkBox,
            int dx,
            int startDy,
            int dz,
            BlockState blueIce,
            BlockState packedIce,
            BlockState calcite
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
            if (Biome18FeatureHelper.isSolidCliffTerrain(existing) || Biome18FeatureHelper.isProtectedBlock(existing)) {
                break;
            }
            BlockState fill = (((dx + wy + dz) & 1) == 0) ? packedIce : ((wy % 3 == 0) ? calcite : blueIce);
            level.setBlock(cursor, fill, Block.UPDATE_CLIENTS);
        }
    }

    private BlockPos toWorld(int dx, int dy, int dz) {
        return new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
    }

    private void setRel(WorldGenLevel level, BoundingBox chunkBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = toWorld(dx, dy, dz);
        if (chunkBox.isInside(pos) && !Biome18FeatureHelper.isProtectedBlock(level.getBlockState(pos))) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }

    private void setRelNoShapeUpdate(WorldGenLevel level, BoundingBox chunkBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = toWorld(dx, dy, dz);
        if (chunkBox.isInside(pos) && !Biome18FeatureHelper.isProtectedBlock(level.getBlockState(pos))) {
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
        if (chunkBox.isInside(pos) && !Biome18FeatureHelper.isProtectedBlock(level.getBlockState(pos))) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
            level.scheduleTick(pos, state.getBlock(), tickDelay);
        }
    }
}
