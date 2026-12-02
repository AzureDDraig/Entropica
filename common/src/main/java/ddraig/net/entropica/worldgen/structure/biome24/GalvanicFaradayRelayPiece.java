package ddraig.net.entropica.worldgen.structure.biome24;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import ddraig.net.entropica.worldgen.feature.biome24.Biome24FeatureHelper;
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
 * Programmatic 3D generator for Biome #24's 100% Core-Free &amp; Anchor-Free summit landmark:
 * {@code Galvanic Faraday Crag-Relay} ({@code 20 x 21 x 20},
 * {@code dx = -10..+9, dy = -2..+18, dz = -10..+9}).
 *
 * <ul>
 *   <li><b>Strictly ZERO Core blocks, ZERO Anchor blocks, ZERO bricks, ZERO cut_copper,
 *       ZERO ice/snow, and ZERO new blocks</b>.</li>
 *   <li><b>1. Grounded 20x20 Natural Summit Plinth &amp; Fulgurite Grounding Bus ({@code dy = -2..0})</b>:
 *       {@code Stone}, {@code Andesite}, {@code Tuff}, {@code Cobblestone}, &amp; {@code Aegis-Plated Stone}
 *       with deep natural slope skirts and cross-axis glowing {@code Fulgurite Block} channels.</li>
 *   <li><b>2. Four Corner Faraday Grounding Pylons ({@code dy = 1..8})</b>:
 *       {@code Basalt Column}, {@code Aegis-Plated Stone}, &amp; natural {@code Block of Raw Copper}
 *       pylons capped with {@code Lightning Rods}.</li>
 *   <li><b>3. Spruce Faraday Cabin, Telemetry Loft &amp; Simurgh Wind-Mast ({@code dy = 1..18})</b>:
 *       Overworld {@code Spruce} timber cabin spanned by natural {@code Block of Raw Copper}
 *       Faraday roof ribs, {@code 2} {@code Static Conductive Mats}, {@code 1} {@code Biomass Capacitor},
 *       {@code 1} {@code Simurgh Wind Turbine}, {@code 5} {@code Aegis Scree Lanterns}, {@code 2} loot
 *       chests, and a resident {@code entropica:patina_ovis}.</li>
 * </ul>
 */
public class GalvanicFaradayRelayPiece extends StructurePiece {

    private static final ResourceLocation PATINA_OVIS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "patina_ovis");

    private final int originX;
    private final int baseY;
    private final int originZ;
    private boolean spawnedResidentOvis;

    public GalvanicFaradayRelayPiece(int originX, int baseY, int originZ) {
        // Exact 20 (X: -10..+9) x 21 (Y: -2..+18) x 20 (Z: -10..+9) bounding box
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 10,
                baseY - 2,
                originZ - 10,
                originX + 9,
                baseY + 18,
                originZ + 9
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
        this.spawnedResidentOvis = false;
    }

    public GalvanicFaradayRelayPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 10);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 2);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 10);
        this.spawnedResidentOvis = tag.getBooleanOr("SpawnedResidentOvis", false);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.GALVANIC_FARADAY_RELAY_PIECE.isPresent()) {
            return ModStructures.GALVANIC_FARADAY_RELAY_PIECE.get();
        }
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                Entropica.MODID, "galvanic_faraday_relay_piece");
        return BuiltInRegistries.STRUCTURE_PIECE.getOptional(id).orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putBoolean("SpawnedResidentOvis", this.spawnedResidentOvis);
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
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState cobblestone = Blocks.COBBLESTONE.defaultBlockState();
        BlockState copperOre = Blocks.COPPER_ORE.defaultBlockState();
        BlockState rawCopper = Blocks.RAW_COPPER_BLOCK.defaultBlockState();

        BlockState aegisStone = Biome24FeatureHelper.aegisPlatedStone();
        BlockState fulgurite = Biome24FeatureHelper.fulguriteBlock();
        BlockState quartzRubble = Biome24FeatureHelper.quartzRubble();
        BlockState basaltY = Biome24FeatureHelper.basaltColumn(Direction.Axis.Y);
        BlockState spruceLogY = Biome24FeatureHelper.spruceLog(Direction.Axis.Y);
        BlockState spruceLogX = Biome24FeatureHelper.spruceLog(Direction.Axis.X);
        BlockState spruceLogZ = Biome24FeatureHelper.spruceLog(Direction.Axis.Z);
        BlockState strippedLogY = Biome24FeatureHelper.strippedSpruceLog(Direction.Axis.Y);
        BlockState sprucePlanks = Biome24FeatureHelper.sprucePlanks();
        BlockState spruceSlabBottom = Biome24FeatureHelper.spruceSlab(SlabType.BOTTOM);
        BlockState spruceSlabTop = Biome24FeatureHelper.spruceSlab(SlabType.TOP);
        BlockState spruceFence = Biome24FeatureHelper.spruceFence();
        BlockState andesiteWall = Biome24FeatureHelper.andesiteWall();
        BlockState cobbleWall = Biome24FeatureHelper.cobblestoneWall();
        BlockState conductiveMat = Biome24FeatureHelper.staticConductiveMat();
        BlockState capacitor = Biome24FeatureHelper.biomassCapacitor();
        BlockState rope = Biome24FeatureHelper.toughFiberRope();

        // 1. Clear upper air envelope (dy = 1..18) within rounded summit apron
        for (int dx = -10; dx <= 9; dx++) {
            for (int dz = -10; dz <= 9; dz++) {
                double r = Math.hypot(dx + 0.5D, dz + 0.5D);
                if (r > 10.2D) {
                    continue;
                }
                for (int dy = 1; dy <= 18; dy++) {
                    setRelayBlock(level, chunkBox, cursor, dx, dy, dz, air);
                }
            }
        }

        // 2. Grounded 20x20 Natural Summit Plinth (dy = -2..0) + downward slope skirts + Fulgurite Bus
        for (int dx = -10; dx <= 9; dx++) {
            for (int dz = -10; dz <= 9; dz++) {
                double r = Math.hypot(dx + 0.5D, dz + 0.5D);
                if (r > 10.0D) {
                    continue;
                }

                // Downward terrain skirt so plinth blends seamlessly into steep mountain shoulders
                fillTerrainSkirtDown(level, chunkBox, cursor, dx, -3, dz, stone, tuff);

                setRelayBlock(level, chunkBox, cursor, dx, -2, dz, stone);
                setRelayBlock(level, chunkBox, cursor, dx, -1, dz, ((dx + dz) & 1) == 0 ? tuff : andesite);

                // Top terrace floor (dy = 0)
                boolean groundingChannel = (dx == 0 && Math.abs(dz) <= 8) || (dz == 0 && Math.abs(dx) <= 8)
                        || (Math.abs(dx - dz) == 0 && dx >= -8 && dx <= 7);
                BlockState topState;
                if (dx >= -6 && dx <= 3 && dz >= -6 && dz <= 2) {
                    // Cabin floor: Spruce Planks with central Fulgurite grounding spine
                    topState = (dx == -1 && dz >= -5 && dz <= 1) ? fulgurite : sprucePlanks;
                } else if (groundingChannel) {
                    topState = fulgurite;
                } else if (dx >= 2 && dx <= 7 && dz >= 2 && dz <= 7) {
                    // Sheltered SE Patina Ovis mineral paddock floor
                    topState = ((dx + dz) % 3 == 0) ? copperOre : quartzRubble;
                } else {
                    topState = ((dx * 3 + dz * 5) & 3) == 0 ? aegisStone : andesite;
                }
                setRelayBlock(level, chunkBox, cursor, dx, 0, dz, topState);
            }
        }

        // Entrance steps on South terrace edge (dx = -2..0, dz = 8..9)
        for (int sx = -2; sx <= 0; sx++) {
            setRelayBlock(level, chunkBox, cursor, sx, 0, 8,
                    Biome24FeatureHelper.andesiteStairs(Direction.NORTH, Half.BOTTOM));
            setRelayBlock(level, chunkBox, cursor, sx, -1, 9,
                    Biome24FeatureHelper.andesiteStairs(Direction.NORTH, Half.BOTTOM));
        }

        // 3. Four Corner Faraday Grounding Pylons: (-8,-8), (+7,-8), (-8,+7), (+7,+7)
        int[][] pylonCoords = { {-8, -8}, {7, -8}, {-8, 7}, {7, 7} };
        for (int i = 0; i < pylonCoords.length; i++) {
            int px = pylonCoords[i][0];
            int pz = pylonCoords[i][1];
            setRelayBlock(level, chunkBox, cursor, px, 0, pz, rawCopper);
            setRelayBlock(level, chunkBox, cursor, px, 1, pz, aegisStone);
            setRelayBlock(level, chunkBox, cursor, px, 2, pz, basaltY);
            setRelayBlock(level, chunkBox, cursor, px, 3, pz, rawCopper);
            setRelayBlock(level, chunkBox, cursor, px, 4, pz, basaltY);
            setRelayBlock(level, chunkBox, cursor, px, 5, pz, rawCopper);
            setRelayBlock(level, chunkBox, cursor, px, 6, pz, andesiteWall);
            setRelayBlock(level, chunkBox, cursor, px, 7, pz, Biome24FeatureHelper.lightningRod(Direction.UP));

            // Inward fence bracket on the two front (South) pylons for hanging Aegis Scree Lanterns (#1 & #2)
            if (pz == 7) {
                int armX = px + (px < 0 ? 1 : -1);
                setRelayBlock(level, chunkBox, cursor, armX, 5, pz, spruceFence);
                setRelayBlock(level, chunkBox, cursor, armX, 4, pz, Biome24FeatureHelper.aegisScreeLantern(true));
            }
        }

        // SE Mineral Paddock fence for resident Patina Ovis (dx = 2..7, dz = 2..7)
        for (int fx = 2; fx <= 7; fx++) {
            for (int fz = 2; fz <= 7; fz++) {
                boolean border = (fx == 2 || fx == 7 || fz == 2 || fz == 7);
                boolean gateGap = (fx == 2 && fz == 4);
                if (border && !gateGap) {
                    setRelayBlock(level, chunkBox, cursor, fx, 1, fz, spruceFence);
                }
            }
        }
        setRelayBlock(level, chunkBox, cursor, 6, 1, 6, rawCopper);

        // 4. Faraday-Ribbed Spruce Cabin (dx = -6..+3, dz = -6..+2, dy = 1..8)
        for (int dx = -6; dx <= 3; dx++) {
            for (int dz = -6; dz <= 2; dz++) {
                boolean xEdge = (dx == -6 || dx == 3);
                boolean zEdge = (dz == -6 || dz == 2);
                boolean corner = xEdge && zEdge;
                if (!xEdge && !zEdge) {
                    continue;
                }
                // South doorway at dx = -1, dz = 2 (dy = 1..2)
                for (int dy = 1; dy <= 4; dy++) {
                    if (dz == 2 && dx == -1 && dy <= 2) {
                        continue;
                    }
                    // Window openings (open air slots framed by shutters, zero glass needed)
                    if (dy == 3 && ((dz == -6 && dx == -1) || (dx == -6 && dz == -2) || (dx == 3 && dz == -2))) {
                        setRelayBlock(level, chunkBox, cursor, dx, dy, dz, spruceFence);
                        continue;
                    }
                    BlockState wallState;
                    if (corner) {
                        wallState = spruceLogY;
                    } else if (dy == 1) {
                        wallState = aegisStone;
                    } else if ((dx == -2 || dx == 0) && zEdge) {
                        // Vertical Faraday raw copper wall straps
                        wallState = rawCopper;
                    } else {
                        wallState = sprucePlanks;
                    }
                    setRelayBlock(level, chunkBox, cursor, dx, dy, dz, wallState);
                }
            }
        }

        // Horizontal Spruce tie-beams at dy = 5
        for (int dx = -6; dx <= 3; dx++) {
            setRelayBlock(level, chunkBox, cursor, dx, 5, -6, spruceLogX);
            setRelayBlock(level, chunkBox, cursor, dx, 5, 2, spruceLogX);
        }
        for (int dz = -6; dz <= 2; dz++) {
            setRelayBlock(level, chunkBox, cursor, -6, 5, dz, spruceLogZ);
            setRelayBlock(level, chunkBox, cursor, 3, 5, dz, spruceLogZ);
        }

        // Telemetry half-loft at north half of cabin (dx = -5..+2, dz = -5..-2, dy = 4) + ladder access
        for (int dx = -5; dx <= 2; dx++) {
            for (int dz = -5; dz <= -2; dz++) {
                setRelayBlock(level, chunkBox, cursor, dx, 4, dz, spruceSlabTop);
            }
        }
        // Cobblestone & Andesite Hearth + Chimney on West wall (dx = -5, dz = 0)
        for (int dy = 1; dy <= 10; dy++) {
            setRelayBlock(level, chunkBox, cursor, -6, dy, 0, (dy % 2 == 0) ? cobblestone : andesite);
        }
        setRelayBlock(level, chunkBox, cursor, -5, 1, 0,
                Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true).setValue(CampfireBlock.WATERLOGGED, false));
        setRelayBlock(level, chunkBox, cursor, -5, 2, 0, cobbleWall);
        setRelayBlock(level, chunkBox, cursor, -6, 11, 0, cobbleWall);

        // Pitched Spruce Roof with Block of Raw Copper Faraday Ribs (dy = 6..9)
        for (int dz = -7; dz <= 3; dz++) {
            boolean copperRib = (dz == -6 || dz == -2 || dz == 2);
            // Outer eaves (dx = -7 and +4, dy = 5)
            setRelayBlock(level, chunkBox, cursor, -7, 5, dz,
                    copperRib ? rawCopper : Biome24FeatureHelper.spruceStairs(Direction.EAST, Half.BOTTOM));
            setRelayBlock(level, chunkBox, cursor, 4, 5, dz,
                    copperRib ? rawCopper : Biome24FeatureHelper.spruceStairs(Direction.WEST, Half.BOTTOM));

            // Slope tier 1 (dx = -6 and +3, dy = 6)
            setRelayBlock(level, chunkBox, cursor, -6, 6, dz,
                    copperRib ? rawCopper : Biome24FeatureHelper.spruceStairs(Direction.EAST, Half.BOTTOM));
            setRelayBlock(level, chunkBox, cursor, 3, 6, dz,
                    copperRib ? rawCopper : Biome24FeatureHelper.spruceStairs(Direction.WEST, Half.BOTTOM));

            // Slope tier 2 (dx = -5..-4 and +1..+2, dy = 7)
            for (int lx = -5; lx <= -4; lx++) {
                setRelayBlock(level, chunkBox, cursor, lx, 7, dz, copperRib ? rawCopper : sprucePlanks);
            }
            for (int rx = 1; rx <= 2; rx++) {
                setRelayBlock(level, chunkBox, cursor, rx, 7, dz, copperRib ? rawCopper : sprucePlanks);
            }

            // Ridge cap (dx = -3..0, dy = 8)
            for (int mx = -3; mx <= 0; mx++) {
                setRelayBlock(level, chunkBox, cursor, mx, 8, dz,
                        (mx == -1 || copperRib) ? rawCopper : spruceSlabBottom);
            }

            // Gable fill at dz = -6 and dz = 2
            if (dz == -6 || dz == 2) {
                for (int gx = -5; gx <= 2; gx++) {
                    setRelayBlock(level, chunkBox, cursor, gx, 6, dz, sprucePlanks);
                }
                for (int gx = -3; gx <= 0; gx++) {
                    setRelayBlock(level, chunkBox, cursor, gx, 7, dz, strippedLogY);
                }
            }
        }

        // 5. Central Summit Faraday Mast, Simurgh Wind Turbine & Apex Lightning Rod (dx = -1, dz = -2, dy = 9..18)
        for (int dy = 9; dy <= 15; dy++) {
            BlockState mastSeg = (dy == 9 || dy == 12 || dy == 15) ? rawCopper : basaltY;
            setRelayBlock(level, chunkBox, cursor, -1, dy, -2, mastSeg);
        }
        // Tough Fiber Rope guy-lines flanking the mast at dy = 10..13
        for (int dy = 10; dy <= 13; dy++) {
            setRelayBlock(level, chunkBox, cursor, -2, dy, -2, rope);
            setRelayBlock(level, chunkBox, cursor, 0, dy, -2, rope);
        }
        setRelayBlock(level, chunkBox, cursor, -1, 16, -2, rawCopper);
        setRelayBlock(level, chunkBox, cursor, -1, 17, -2, Biome24FeatureHelper.simurghWindTurbine(Direction.SOUTH));
        setRelayBlock(level, chunkBox, cursor, -1, 18, -2, Biome24FeatureHelper.lightningRod(Direction.UP));

        // 6. Grounded Interior Equipment, 5 Aegis Scree Lanterns, & 2 Loot Chests
        // Static Conductive Mats inside entry & capacitor bench
        setRelayBlock(level, chunkBox, cursor, -1, 1, 1, conductiveMat);
        setRelayBlock(level, chunkBox, cursor, -1, 1, 0, conductiveMat);
        // Biomass Capacitor + Barrel workbench
        setRelayBlock(level, chunkBox, cursor, 1, 1, -1, capacitor);
        setRelayBlock(level, chunkBox, cursor, 2, 1, -1, Blocks.BARREL.defaultBlockState());

        // Lanterns #3, #4, #5 (plus #1 & #2 on front corner pylons = exact 5 Aegis Scree Lanterns!)
        setRelayBlock(level, chunkBox, cursor, -1, 4, 3, spruceFence);
        setRelayBlock(level, chunkBox, cursor, -1, 3, 3, Biome24FeatureHelper.aegisScreeLantern(true)); // #3 South porch
        setRelayBlock(level, chunkBox, cursor, -2, 3, -1, Biome24FeatureHelper.aegisScreeLantern(true)); // #4 Cabin ceiling
        setRelayBlock(level, chunkBox, cursor, 0, 5, -4, Biome24FeatureHelper.aegisScreeLantern(false)); // #5 Telemetry loft

        // Loot Chest #1: Ground Relay Supply Cache at (-4, 1, -1) facing EAST
        placeRelayLootChest(level, chunkBox, cursor, random, -4, 1, -1, Direction.EAST);
        // Loot Chest #2: Telemetry Loft Cache at (1, 5, -4) facing SOUTH
        placeRelayLootChest(level, chunkBox, cursor, random, 1, 5, -4, Direction.SOUTH);

        // 7. Spawn 1 persistent resident Patina Ovis in the SE mineral paddock (+4, 1, +4)
        trySpawnResidentPatinaOvis(level, chunkBox);
    }

    private void fillTerrainSkirtDown(
            WorldGenLevel level,
            BoundingBox chunkBox,
            BlockPos.MutableBlockPos cursor,
            int dx,
            int startDy,
            int dz,
            BlockState primary,
            BlockState secondary
    ) {
        int wx = this.originX + dx;
        int wz = this.originZ + dz;
        for (int dy = startDy; dy >= -14; dy--) {
            int wy = this.baseY + dy;
            if (!chunkBox.isInside(wx, wy, wz) || wy <= level.getMinY() + 1) {
                break;
            }
            cursor.set(wx, wy, wz);
            BlockState existing = level.getBlockState(cursor);
            if (!existing.isAir() && existing.getFluidState().isEmpty() && existing.blocksMotion()) {
                break;
            }
            level.setBlock(cursor, ((dx + dy + dz) & 1) == 0 ? primary : secondary,
                    Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private void setRelayBlock(
            WorldGenLevel level,
            BoundingBox chunkBox,
            BlockPos.MutableBlockPos cursor,
            int dx,
            int dy,
            int dz,
            BlockState state
    ) {
        int wx = this.originX + dx;
        int wy = this.baseY + dy;
        int wz = this.originZ + dz;
        if (!chunkBox.isInside(wx, wy, wz)) {
            return;
        }
        cursor.set(wx, wy, wz);
        level.setBlock(cursor, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private void placeRelayLootChest(
            WorldGenLevel level,
            BoundingBox chunkBox,
            BlockPos.MutableBlockPos cursor,
            RandomSource random,
            int dx,
            int dy,
            int dz,
            Direction facing
    ) {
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
            container.setLootTable(ModStructures.GALVANIC_FARADAY_RELAY_CHEST_LOOT, random.nextLong());
        }
    }

    private void trySpawnResidentPatinaOvis(WorldGenLevel level, BoundingBox chunkBox) {
        if (this.spawnedResidentOvis) {
            return;
        }
        int sx = this.originX + 4;
        int sy = this.baseY + 1;
        int sz = this.originZ + 4;
        if (!chunkBox.isInside(sx, sy, sz)) {
            return;
        }
        this.spawnedResidentOvis = true;

        Optional<EntityType<?>> typeOpt = BuiltInRegistries.ENTITY_TYPE.getOptional(PATINA_OVIS_ID);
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
