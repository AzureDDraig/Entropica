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
 * Programmatic 3D generator for Biome #28 ({@code 3.28 Storm-Swept Ridges}) Structure B (2 of 4):
 * {@code Fulgurite Lightning Cistern} ({@code 36 x 29 x 36} span: {@code dx = -18..+17, dy = -10..+18, dz = -18..+17}).
 *
 * <p>Strictly {@code 0} keys, {@code 0} portcullises, {@code 0} censers, {@code 0} cores, and {@code 0} anchors:
 * open storm courtyard surrounded by arched Aegis-Plated Stone &amp; Deepslate Brick cloister galleries, four
 * stepped Lightning Rod pylon towers linked overhead by Iron Chains, a sunken glowing Charged Fulgurite &amp;
 * Blue Ice capacitor basin, Gyro-Arc Storm-Ridge Lanterns, and {@code 3} chests.</p>
 */
public class FulguriteLightningCisternPiece extends StructurePiece {

    private static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    private static final ResourceLocation WIND_SHEARED_FULGURITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "wind_sheared_fulgurite");
    private static final ResourceLocation CHARGED_FULGURITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "charged_fulgurite");
    private static final ResourceLocation ZEPHYR_ICE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_ice");
    private static final ResourceLocation BIOMASS_CAPACITOR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "biomass_capacitor");
    private static final ResourceLocation STORM_RIDGE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "storm_ridge_lantern");
    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/fulgurite_lightning_cistern")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public FulguriteLightningCisternPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 18,
                baseY - 10,
                originZ - 18,
                originX + 17,
                baseY + 18,
                originZ + 17
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public FulguriteLightningCisternPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 18);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 10);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 18);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.FULGURITE_LIGHTNING_CISTERN_PIECE.isPresent()) {
            return ModStructures.FULGURITE_LIGHTNING_CISTERN_PIECE.get();
        }
        return BuiltInRegistries.STRUCTURE_PIECE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_lightning_cistern_piece"))
                .orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
    }

    public BlockPos getNorthVaultChestPos() {
        return new BlockPos(this.originX, this.baseY + 1, this.originZ - 15);
    }

    public BlockPos getWestGalleryChestPos() {
        return new BlockPos(this.originX - 15, this.baseY + 1, this.originZ);
    }

    public BlockPos getEastGalleryChestPos() {
        return new BlockPos(this.originX + 14, this.baseY + 1, this.originZ);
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
        BlockState deepslateBricks = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        BlockState deepslateTiles = Blocks.DEEPSLATE_TILES.defaultBlockState();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState lightningRod = Blocks.LIGHTNING_ROD.defaultBlockState();
        BlockState chainY = Blocks.IRON_CHAIN.defaultBlockState();
        BlockState chainX = chainY.hasProperty(ChainBlock.AXIS)
                ? chainY.setValue(ChainBlock.AXIS, Direction.Axis.X) : chainY;
        BlockState chainZ = chainY.hasProperty(ChainBlock.AXIS)
                ? chainY.setValue(ChainBlock.AXIS, Direction.Axis.Z) : chainY;

        BlockState aegisStone = resolveBlock(AEGIS_PLATED_STONE_ID, Blocks.DEEPSLATE_BRICKS).defaultBlockState();
        BlockState windFulgurite = resolveBlock(WIND_SHEARED_FULGURITE_ID, Blocks.TUFF).defaultBlockState();
        BlockState chargedFulgurite = resolveBlock(CHARGED_FULGURITE_ID, windFulgurite.getBlock()).defaultBlockState();
        BlockState zephyrIce = resolveBlock(ZEPHYR_ICE_ID, Blocks.PACKED_ICE).defaultBlockState();
        BlockState capacitorBlock = resolveBlock(BIOMASS_CAPACITOR_ID, chargedFulgurite.getBlock()).defaultBlockState();

        Block lanternBlock = resolveBlock(STORM_RIDGE_LANTERN_ID, Blocks.SOUL_LANTERN);
        BlockState standingLantern = lanternBlock.defaultBlockState().hasProperty(LanternBlock.HANGING)
                ? lanternBlock.defaultBlockState().setValue(LanternBlock.HANGING, false)
                : lanternBlock.defaultBlockState();
        BlockState hangingLantern = lanternBlock.defaultBlockState().hasProperty(LanternBlock.HANGING)
                ? lanternBlock.defaultBlockState().setValue(LanternBlock.HANGING, true)
                : lanternBlock.defaultBlockState();

        // 1. Foundation Plinth (dy = -10..0) & Open Courtyard Air Clearance (dy = 1..18)
        for (int dx = -17; dx <= 16; dx++) {
            for (int dz = -17; dz <= 16; dz++) {
                for (int dy = 1; dy <= 18; dy++) {
                    setBlockSafe(level, chunkBox, dx, dy, dz, air);
                }
                for (int dy = 0; dy >= -10; dy--) {
                    boolean border = (dx == -17 || dx == 16 || dz == -17 || dz == 16);
                    BlockState pState = (dy == 0)
                            ? (((dx + dz) & 1) == 0 ? deepslateTiles : deepslateBricks)
                            : (border && dy >= -3 ? aegisStone : deepslateBricks);
                    setBlockSafe(level, chunkBox, dx, dy, dz, pState);
                }
            }
        }

        // 2. Sunken Glowing Charged Fulgurite & Blue Ice Capacitor Basin (radius ~5.5 around (-0.5, -0.5))
        for (int dx = -6; dx <= 5; dx++) {
            for (int dz = -6; dz <= 5; dz++) {
                double dist = Math.hypot(dx + 0.5D, dz + 0.5D);
                if (dist > 5.8D) {
                    continue;
                }
                if (dist > 4.6D) {
                    // Stepped Blue Ice & Wind-Sheared Fulgurite rim
                    setBlockSafe(level, chunkBox, dx, 0, dz, ((dx + dz) & 1) == 0 ? blueIce : windFulgurite);
                    setBlockSafe(level, chunkBox, dx, -1, dz, aegisStone);
                } else if (dist > 2.4D) {
                    // Sunken Zephyr Ice & Blue Ice capacitor ring (dy = -2..0)
                    setBlockSafe(level, chunkBox, dx, 0, dz, air);
                    setBlockSafe(level, chunkBox, dx, -1, dz, dist < 3.5D ? zephyrIce : packedIce);
                    setBlockSafe(level, chunkBox, dx, -2, dz, chargedFulgurite);
                } else {
                    // Central Fulgurite & Charged Fulgurite core plinth
                    setBlockSafe(level, chunkBox, dx, 0, dz, air);
                    setBlockSafe(level, chunkBox, dx, -1, dz, dist < 1.3D ? windFulgurite : chargedFulgurite);
                    setBlockSafe(level, chunkBox, dx, -2, dz, chargedFulgurite);
                    if (dx == 0 && dz == 0) {
                        setBlockSafe(level, chunkBox, 0, 0, 0, chargedFulgurite);
                        setBlockSafe(level, chunkBox, 0, 1, 0, capacitorBlock);
                        setBlockSafe(level, chunkBox, 0, 2, 0, lightningRod);
                    }
                }
            }
        }

        // 3. Four Covered Arched Perimeter Cloister Galleries (outer wall |coord|=17/16, inner arcade |coord|=12/11)
        for (int dx = -17; dx <= 16; dx++) {
            for (int dz = -17; dz <= 16; dz++) {
                boolean outerWall = (dx == -17 || dx == 16 || dz == -17 || dz == 16);
                boolean inGalleryBand = (dx <= -12 || dx >= 11 || dz <= -12 || dz >= 11);
                boolean innerArcade = !outerWall && (dx == -12 || dx == 11 || dz == -12 || dz == 11)
                        && (dx >= -12 && dx <= 11 && dz >= -12 && dz <= 11);

                if (outerWall) {
                    // Vaulted South Courtyard Gateway (dz == 16, dx = -2..+1)
                    if (dz == 16 && dx >= -2 && dx <= 1) {
                        for (int dy = 5; dy <= 7; dy++) {
                            setBlockSafe(level, chunkBox, dx, dy, dz, dy == 6 ? windFulgurite : aegisStone);
                        }
                        continue;
                    }
                    for (int dy = 1; dy <= 7; dy++) {
                        BlockState st = (dy == 1 || dy == 7) ? aegisStone
                                : (dy == 4 && ((dx + dz) % 4 == 0) ? windFulgurite : deepslateBricks);
                        setBlockSafe(level, chunkBox, dx, dy, dz, st);
                    }
                    if (((dx + dz) & 1) == 0) {
                        setBlockSafe(level, chunkBox, dx, 8, dz, aegisStone);
                    }
                } else if (inGalleryBand) {
                    // Gallery vault ceiling at dy = 6..7
                    setBlockSafe(level, chunkBox, dx, 6, dz, deepslateTiles);
                    setBlockSafe(level, chunkBox, dx, 7, dz, aegisStone);
                }

                if (innerArcade) {
                    int along = (dx == -12 || dx == 11) ? dz : dx;
                    int mod = Math.floorMod(along + 12, 5);
                    boolean pillar = (mod == 0);
                    for (int dy = 1; dy <= 5; dy++) {
                        if (pillar || dy == 5 || (dy == 4 && (mod == 1 || mod == 4))) {
                            setBlockSafe(level, chunkBox, dx, dy, dz, dy == 3 && pillar ? windFulgurite : aegisStone);
                        }
                    }
                }
            }
        }

        // South Gateway exterior stairs
        BlockState southApproach = Blocks.DEEPSLATE_BRICK_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, Direction.NORTH)
                .setValue(StairBlock.HALF, Half.BOTTOM);
        for (int dx = -2; dx <= 1; dx++) {
            setBlockSafe(level, chunkBox, dx, 0, 17, southApproach);
        }

        // 4. Four Towering Stepped Lightning Pylon Spires (at (-9,-9), (8,-9), (-9,8), (8,8), rising to dy = 17)
        int[][] pylons = {{-9, -9}, {8, -9}, {-9, 8}, {8, 8}};
        for (int[] p : pylons) {
            int px = p[0], pz = p[1];
            for (int dy = 1; dy <= 15; dy++) {
                int r = dy <= 5 ? 1 : 0;
                for (int ox = -r; ox <= r; ox++) {
                    for (int oz = -r; oz <= r; oz++) {
                        if (r == 1 && Math.abs(ox) == 1 && Math.abs(oz) == 1 && dy > 2) {
                            continue;
                        }
                        BlockState tBlock = (ox == 0 && oz == 0)
                                ? (dy % 4 == 0 ? chargedFulgurite : windFulgurite)
                                : aegisStone;
                        setBlockSafe(level, chunkBox, px + ox, dy, pz + oz, tBlock);
                    }
                }
            }
            setBlockSafe(level, chunkBox, px, 16, pz, chargedFulgurite);
            setBlockSafe(level, chunkBox, px, 17, pz, lightningRod);
        }

        // Overhead Iron Chain Catenaries & Suspended Storm-Ridge Lanterns between the 4 Lightning Spires
        for (int x = -8; x <= 7; x++) {
            int sagY = 14 - (Math.abs(x) <= 3 ? 1 : 0);
            setBlockSafe(level, chunkBox, x, sagY, -9, chainX);
            setBlockSafe(level, chunkBox, x, sagY, 8, chainX);
            if (x == 0) {
                setBlockSafe(level, chunkBox, 0, sagY - 1, -9, hangingLantern);
                setBlockSafe(level, chunkBox, 0, sagY - 1, 8, hangingLantern);
            }
        }
        for (int z = -8; z <= 7; z++) {
            int sagY = 14 - (Math.abs(z) <= 3 ? 1 : 0);
            setBlockSafe(level, chunkBox, -9, sagY, z, chainZ);
            setBlockSafe(level, chunkBox, 8, sagY, z, chainZ);
            if (z == 0) {
                setBlockSafe(level, chunkBox, -9, sagY - 1, 0, hangingLantern);
                setBlockSafe(level, chunkBox, 8, sagY - 1, 0, hangingLantern);
            }
        }

        // 5. Cloister Gallery Hanging Lanterns + Standing Pedestal Lanterns + 3 Cistern Chests
        int[][] galleryLanterns = {
                {-14, -7}, {13, -7}, {-14, 6}, {13, 6},
                {-6, -14}, {5, -14}, {-6, 13}, {5, 13}
        };
        for (int[] gl : galleryLanterns) {
            setBlockSafe(level, chunkBox, gl[0], 5, gl[1], chainY);
            setBlockSafe(level, chunkBox, gl[0], 4, gl[1], hangingLantern);
        }
        setBlockSafe(level, chunkBox, -2, 1, -15, aegisStone);
        setBlockSafe(level, chunkBox, -2, 2, -15, standingLantern);
        setBlockSafe(level, chunkBox, 2, 1, -15, aegisStone);
        setBlockSafe(level, chunkBox, 2, 2, -15, standingLantern);

        placeLootChest(level, chunkBox, random, getNorthVaultChestPos(), Direction.SOUTH);
        placeLootChest(level, chunkBox, random, getWestGalleryChestPos(), Direction.EAST);
        placeLootChest(level, chunkBox, random, getEastGalleryChestPos(), Direction.WEST);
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
