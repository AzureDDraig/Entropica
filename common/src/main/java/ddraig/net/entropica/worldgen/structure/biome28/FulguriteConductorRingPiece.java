package ddraig.net.entropica.worldgen.structure.biome28;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Programmatic 3D generator for Biome #28 ({@code 3.28 Storm-Swept Ridges}) Structure D (4 of 4):
 * {@code Fulgurite Conductor Ring} ({@code 24 x 23 x 24} span: {@code dx = -12..+11, dy = -10..+12, dz = -12..+11}).
 *
 * <p>Strictly {@code 0} keys, {@code 0} portcullises, {@code 0} censers, {@code 0} cores, and {@code 0} anchors:
 * summit ring of 8 jagged Wind-Sheared Fulgurite, Fulgurite Block, &amp; Zephyr Ice monoliths linked overhead by
 * Iron Chains &amp; Lightning Rods around a central Charged Fulgurite &amp; Zephyr Ice anvil dais, plus ladder/stair
 * access into a sunken under-ring storm cellar with {@code 2} chests and Gyro-Arc Storm-Ridge Lanterns.</p>
 */
public class FulguriteConductorRingPiece extends StructurePiece {

    private static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    private static final ResourceLocation WIND_SHEARED_FULGURITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "wind_sheared_fulgurite");
    private static final ResourceLocation CHARGED_FULGURITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "charged_fulgurite");
    private static final ResourceLocation FULGURITE_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_block");
    private static final ResourceLocation ZEPHYR_ICE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_ice");
    private static final ResourceLocation STORM_RIDGE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "storm_ridge_lantern");
    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/fulgurite_conductor_ring")
    );

    private static final int[][] MONOLITHS = {
            {0, -9, 9}, {6, -6, 8}, {9, 0, 10}, {6, 6, 8},
            {-6, 6, 8}, {-9, 0, 10}, {-6, -6, 8}, {3, -8, 7}
    };

    private final int originX;
    private final int baseY;
    private final int originZ;

    public FulguriteConductorRingPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 12,
                baseY - 10,
                originZ - 12,
                originX + 11,
                baseY + 12,
                originZ + 11
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public FulguriteConductorRingPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 12);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 10);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 12);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.FULGURITE_CONDUCTOR_RING_PIECE.isPresent()) {
            return ModStructures.FULGURITE_CONDUCTOR_RING_PIECE.get();
        }
        return BuiltInRegistries.STRUCTURE_PIECE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_conductor_ring_piece"))
                .orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
    }

    public BlockPos getWestCellarChestPos() {
        return new BlockPos(this.originX - 4, this.baseY - 5, this.originZ);
    }

    public BlockPos getEastCellarChestPos() {
        return new BlockPos(this.originX + 3, this.baseY - 5, this.originZ);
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
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState snowBlock = Blocks.SNOW_BLOCK.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState deepslateBricks = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        BlockState deepslateTiles = Blocks.DEEPSLATE_TILES.defaultBlockState();
        BlockState lightningRod = Blocks.LIGHTNING_ROD.defaultBlockState();
        BlockState anvil = Blocks.ANVIL.defaultBlockState();
        BlockState chainY = Blocks.IRON_CHAIN.defaultBlockState();
        BlockState chainX = chainY.hasProperty(ChainBlock.AXIS)
                ? chainY.setValue(ChainBlock.AXIS, Direction.Axis.X) : chainY;
        BlockState chainZ = chainY.hasProperty(ChainBlock.AXIS)
                ? chainY.setValue(ChainBlock.AXIS, Direction.Axis.Z) : chainY;

        BlockState aegisStone = resolveBlock(AEGIS_PLATED_STONE_ID, Blocks.DEEPSLATE_BRICKS).defaultBlockState();
        BlockState windFulgurite = resolveBlock(WIND_SHEARED_FULGURITE_ID, Blocks.TUFF).defaultBlockState();
        BlockState chargedFulgurite = resolveBlock(CHARGED_FULGURITE_ID, windFulgurite.getBlock()).defaultBlockState();
        BlockState fulguriteBlock = resolveBlock(FULGURITE_BLOCK_ID, Blocks.TUFF).defaultBlockState();
        BlockState zephyrIce = resolveBlock(ZEPHYR_ICE_ID, Blocks.PACKED_ICE).defaultBlockState();

        Block lanternBlock = resolveBlock(STORM_RIDGE_LANTERN_ID, Blocks.SOUL_LANTERN);
        BlockState standingLantern = lanternBlock.defaultBlockState().hasProperty(LanternBlock.HANGING)
                ? lanternBlock.defaultBlockState().setValue(LanternBlock.HANGING, false)
                : lanternBlock.defaultBlockState();
        BlockState hangingLantern = lanternBlock.defaultBlockState().hasProperty(LanternBlock.HANGING)
                ? lanternBlock.defaultBlockState().setValue(LanternBlock.HANGING, true)
                : lanternBlock.defaultBlockState();

        // 1. Circular Summit Mound Plinth (dy = -10..0, radius <= 11.2) & Open Sky Clearance (dy = 1..12)
        for (int dx = -11; dx <= 11; dx++) {
            for (int dz = -11; dz <= 11; dz++) {
                double dist = Math.hypot(dx + 0.25D, dz + 0.25D);
                if (dist > 11.2D) {
                    continue;
                }
                for (int dy = 1; dy <= 12; dy++) {
                    setBlockSafe(level, chunkBox, dx, dy, dz, air);
                }
                for (int dy = 0; dy >= -10; dy--) {
                    BlockState fill;
                    if (dy == 0) {
                        if (dist <= 3.6D) {
                            fill = ((dx + dz) & 1) == 0 ? zephyrIce : windFulgurite;
                        } else if (dist <= 6.2D) {
                            fill = (dx == 0 || dz == 0 || Math.abs(dx) == Math.abs(dz)) ? windFulgurite : packedIce;
                        } else {
                            fill = dist > 9.2D ? snowBlock : packedIce;
                        }
                    } else if (dy >= -2) {
                        fill = dist > 8.5D ? packedIce : aegisStone;
                    } else {
                        fill = deepslateBricks;
                    }
                    setBlockSafe(level, chunkBox, dx, dy, dz, fill);
                }
            }
        }

        // South Stepped Deepslate Approach Stairway up onto the Ring Platform (dz = 7..10, dx = -2..+1)
        BlockState southStep = Blocks.DEEPSLATE_BRICK_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, Direction.NORTH)
                .setValue(StairBlock.HALF, Half.BOTTOM);
        for (int dx = -2; dx <= 1; dx++) {
            setBlockSafe(level, chunkBox, dx, 0, 8, deepslateTiles);
            setBlockSafe(level, chunkBox, dx, 0, 9, southStep);
            setBlockSafe(level, chunkBox, dx, -1, 10, southStep);
        }

        // 2. Central Lightning-Charged Ice Dais & Storm Anvil (dx = -1..+1, dz = -1..+1)
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                boolean center = (dx == 0 && dz == 0);
                setBlockSafe(level, chunkBox, dx, 1, dz, center ? chargedFulgurite : zephyrIce);
            }
        }
        setBlockSafe(level, chunkBox, 0, 2, 0, anvil);

        // 4 Standing Gyro-Arc Storm-Ridge Lanterns flanking the central dais
        int[][] ringLanterns = {{-4, -4}, {4, -4}, {-4, 4}, {4, 4}};
        for (int[] rl : ringLanterns) {
            setBlockSafe(level, chunkBox, rl[0], 1, rl[1], windFulgurite);
            setBlockSafe(level, chunkBox, rl[0], 2, rl[1], standingLantern);
        }

        // 3. Eight Jagged Wind-Sheared Fulgurite & Zephyr Ice Monoliths + Lightning Rod Finials + Overhead Chains
        for (int i = 0; i < MONOLITHS.length; i++) {
            int mx = MONOLITHS[i][0];
            int mz = MONOLITHS[i][1];
            int height = MONOLITHS[i][2];
            boolean iceVariant = (i % 2 == 1);

            for (int dy = 1; dy <= height; dy++) {
                BlockState core = (dy == height) ? zephyrIce
                        : (dy % 3 == 0 ? chargedFulgurite : (iceVariant && dy >= height - 2 ? blueIce : windFulgurite));
                setBlockSafe(level, chunkBox, mx, dy, mz, core);

                // Jagged buttress shoulder up to half height
                if (dy <= height / 2 + 1) {
                    int sx = mx > 0 ? -1 : 1;
                    int sz = mz > 0 ? -1 : 1;
                    setBlockSafe(level, chunkBox, mx + sx, dy, mz, dy == 2 ? chargedFulgurite : fulguriteBlock);
                    if (dy <= 3) {
                        setBlockSafe(level, chunkBox, mx, dy, mz + sz, iceVariant ? zephyrIce : aegisStone);
                    }
                }
            }
            setBlockSafe(level, chunkBox, mx, height + 1, mz, lightningRod);
        }

        // Overhead Iron Chain Arcs linking North/South & East/West Monolith Summits
        for (int x = -8; x <= 8; x++) {
            if (Math.abs(x) >= 5) {
                setBlockSafe(level, chunkBox, x, 8, x > 0 ? -6 + (x - 6) : -6 - (x + 6), chainX);
            }
        }
        for (int z = -5; z <= 5; z++) {
            setBlockSafe(level, chunkBox, -8, 8, z, chainZ);
            setBlockSafe(level, chunkBox, 8, 8, z, chainZ);
        }

        // 4. Sunken Under-Ring Storm Cellar (dx = -5..+4, dz = -5..+4, dy = -6..-2) + North Ladder Shaft
        for (int dx = -5; dx <= 4; dx++) {
            for (int dz = -5; dz <= 4; dz++) {
                boolean wall = (dx == -5 || dx == 4 || dz == -5 || dz == 4);
                setBlockSafe(level, chunkBox, dx, -6, dz, ((dx + dz) & 1) == 0 ? aegisStone : deepslateTiles);
                setBlockSafe(level, chunkBox, dx, -1, dz,
                        (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) ? chargedFulgurite : aegisStone);
                for (int dy = -5; dy <= -2; dy++) {
                    if (wall) {
                        setBlockSafe(level, chunkBox, dx, dy, dz,
                                dy == -3 && ((dx + dz) % 3 == 0) ? windFulgurite : deepslateBricks);
                    } else {
                        setBlockSafe(level, chunkBox, dx, dy, dz, air);
                    }
                }
            }
        }

        // Ladder access shaft at (0, -5..0, -4) inside a protective Fulgurite hatch curb
        BlockState ladderSouth = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH);
        for (int dy = -5; dy <= 0; dy++) {
            setBlockSafe(level, chunkBox, 0, dy, -5, aegisStone);
            setBlockSafe(level, chunkBox, 0, dy, -4, ladderSouth);
        }
        setBlockSafe(level, chunkBox, -1, 1, -4, windFulgurite);
        setBlockSafe(level, chunkBox, 1, 1, -4, windFulgurite);

        // Cellar Hanging Storm-Ridge Lanterns + Brewing Stand + 2 Storm Cellar Chests
        int[][] cellarLanterns = {{-3, -3}, {2, -3}, {-3, 2}, {2, 2}};
        for (int[] cl : cellarLanterns) {
            setBlockSafe(level, chunkBox, cl[0], -2, cl[1], hangingLantern);
        }
        setBlockSafe(level, chunkBox, 0, -5, 3, chargedFulgurite);
        setBlockSafe(level, chunkBox, 0, -4, 3, Blocks.BREWING_STAND.defaultBlockState());

        placeLootChest(level, chunkBox, random, getWestCellarChestPos(), Direction.EAST);
        placeLootChest(level, chunkBox, random, getEastCellarChestPos(), Direction.WEST);
    }

    private void setBlockSafe(WorldGenLevel level, BoundingBox box, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (box.isInside(pos)) {
            level.setBlock(pos, state, 2);
        }
    }

    private void placeLootChest(WorldGenLevel level, BoundingBox box, RandomSource random, BlockPos pos, Direction facing) {
        if (!box.isInside(pos)) {
            return;
        }
        BlockState chestState = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing);
        level.setBlock(pos, chestState, 2);
        if (level.getBlockEntity(pos) instanceof RandomizableContainer container) {
            container.setLootTable(CHEST_LOOT, random.nextLong());
        }
    }

    private static Block resolveBlock(ResourceLocation id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }
}
