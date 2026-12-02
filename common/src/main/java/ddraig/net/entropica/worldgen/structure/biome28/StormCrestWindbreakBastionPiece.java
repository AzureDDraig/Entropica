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
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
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
 * Programmatic 3D generator for Biome #28 ({@code 3.28 Storm-Swept Ridges}) Structure A (1 of 4):
 * {@code Storm-Crest Windbreak Bastion} ({@code 24 x 24 x 24} footprint: {@code dx = -12..+11, dy = -8..+15, dz = -12..+11}).
 *
 * <p>Strictly {@code 0} keys, {@code 0} portcullises, {@code 0} censers, {@code 0} cores, and {@code 0} anchors:
 * angled Aegis-Plated Stone &amp; Wind-Sheared Fulgurite windbreak buttresses, timber-framed steep gable roof
 * topped with Lightning Rods and a Simurgh Wind Turbine mast charging a sunken Charged Fulgurite floor bank,
 * Gyro-Arc Storm-Ridge Lanterns, and {@code 2} bastion chests.</p>
 */
public class StormCrestWindbreakBastionPiece extends StructurePiece {

    private static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    private static final ResourceLocation WIND_SHEARED_FULGURITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "wind_sheared_fulgurite");
    private static final ResourceLocation CHARGED_FULGURITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "charged_fulgurite");
    private static final ResourceLocation FULGURITE_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_block");
    private static final ResourceLocation SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_log");
    private static final ResourceLocation STORM_RIDGE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "storm_ridge_lantern");
    private static final ResourceLocation SIMURGH_TURBINE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "simurgh_wind_turbine");
    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/storm_crest_windbreak_bastion")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public StormCrestWindbreakBastionPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 12,
                baseY - 8,
                originZ - 12,
                originX + 11,
                baseY + 15,
                originZ + 11
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public StormCrestWindbreakBastionPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 12);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 8);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 12);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.STORM_CREST_WINDBREAK_BASTION_PIECE.isPresent()) {
            return ModStructures.STORM_CREST_WINDBREAK_BASTION_PIECE.get();
        }
        return BuiltInRegistries.STRUCTURE_PIECE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "storm_crest_windbreak_bastion_piece"))
                .orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
    }

    public BlockPos getWestChestPos() {
        return new BlockPos(this.originX - 5, this.baseY + 1, this.originZ - 2);
    }

    public BlockPos getEastChestPos() {
        return new BlockPos(this.originX + 4, this.baseY + 1, this.originZ + 2);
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
        BlockState stoneBricks = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState ironBars = Blocks.IRON_BARS.defaultBlockState();
        BlockState lightningRod = Blocks.LIGHTNING_ROD.defaultBlockState();
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState();
        BlockState copperGrate = Blocks.WAXED_OXIDIZED_COPPER_GRATE.defaultBlockState();

        BlockState aegisStone = resolveBlock(AEGIS_PLATED_STONE_ID, Blocks.DEEPSLATE_BRICKS).defaultBlockState();
        BlockState windFulgurite = resolveBlock(WIND_SHEARED_FULGURITE_ID, Blocks.TUFF).defaultBlockState();
        BlockState chargedFulgurite = resolveBlock(CHARGED_FULGURITE_ID, windFulgurite.getBlock()).defaultBlockState();
        BlockState fulguriteBlock = resolveBlock(FULGURITE_BLOCK_ID, Blocks.TUFF).defaultBlockState();
        Block pineLogBlock = resolveBlock(SILVER_PINE_LOG_ID, Blocks.SPRUCE_LOG);
        BlockState pineLogY = pineLogBlock.defaultBlockState();
        BlockState pineLogX = pineLogY.hasProperty(RotatedPillarBlock.AXIS)
                ? pineLogY.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X) : pineLogY;
        BlockState pineLogZ = pineLogY.hasProperty(RotatedPillarBlock.AXIS)
                ? pineLogY.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z) : pineLogY;

        Block lanternBlock = resolveBlock(STORM_RIDGE_LANTERN_ID, Blocks.SOUL_LANTERN);
        BlockState standingLantern = lanternBlock.defaultBlockState().hasProperty(LanternBlock.HANGING)
                ? lanternBlock.defaultBlockState().setValue(LanternBlock.HANGING, false)
                : lanternBlock.defaultBlockState();
        BlockState hangingLantern = lanternBlock.defaultBlockState().hasProperty(LanternBlock.HANGING)
                ? lanternBlock.defaultBlockState().setValue(LanternBlock.HANGING, true)
                : lanternBlock.defaultBlockState();
        BlockState turbineState = resolveBlock(SIMURGH_TURBINE_ID, Blocks.LIGHTNING_ROD).defaultBlockState();

        // 1. Clear interior/courtyard air pocket & build solid downward foundation plinth (dy = -8..0)
        for (int dx = -11; dx <= 10; dx++) {
            for (int dz = -11; dz <= 10; dz++) {
                boolean onPlinth = Math.abs(dx) <= 9 && Math.abs(dz) <= 9
                        && (Math.abs(dx) + Math.abs(dz) <= 15);
                if (!onPlinth) {
                    continue;
                }
                for (int dy = 1; dy <= 14; dy++) {
                    setBlockSafe(level, chunkBox, dx, dy, dz, air);
                }
                for (int dy = 0; dy >= -8; dy--) {
                    BlockState fill = (dy == 0)
                            ? ((Math.abs(dx) <= 6 && Math.abs(dz) <= 5) ? deepslateTiles : stoneBricks)
                            : ((dy >= -2 && (Math.abs(dx) == 9 || Math.abs(dz) == 9)) ? aegisStone : deepslateBricks);
                    setBlockSafe(level, chunkBox, dx, dy, dz, fill);
                }
            }
        }

        // 2. Central sunken Charged Fulgurite capacitor bank (dx = -2..+1, dz = -2..+1)
        for (int dx = -2; dx <= 1; dx++) {
            for (int dz = -2; dz <= 1; dz++) {
                setBlockSafe(level, chunkBox, dx, -1, dz, chargedFulgurite);
                boolean rim = (dx == -2 || dx == 1 || dz == -2 || dz == 1);
                setBlockSafe(level, chunkBox, dx, 0, dz, rim ? windFulgurite : copperGrate);
            }
        }

        // 3. Angled Gale-Deflecting Windbreak Walls & Corner Bastions (dx = -7..+6, dz = -6..+5, dy = 1..5)
        for (int dx = -7; dx <= 6; dx++) {
            for (int dz = -6; dz <= 5; dz++) {
                boolean wallX = (dx == -7 || dx == 6);
                boolean wallZ = (dz == -6 || dz == 5);
                if (!wallX && !wallZ) {
                    continue;
                }
                // South & North sheltered portals (dx = -1..0)
                if (wallZ && (dx == -1 || dx == 0)) {
                    setBlockSafe(level, chunkBox, dx, 4, dz, aegisStone);
                    setBlockSafe(level, chunkBox, dx, 5, dz, windFulgurite);
                    continue;
                }
                boolean corner = wallX && wallZ;
                for (int dy = 1; dy <= 5; dy++) {
                    BlockState wState;
                    if (corner) {
                        wState = (dy == 2 || dy == 4) ? windFulgurite : aegisStone;
                    } else if (dy == 3 && ((wallX && (dz == -2 || dz == 1)) || (wallZ && (dx == -4 || dx == 3)))) {
                        wState = ironBars;
                    } else if (dy == 1 || dy == 5) {
                        wState = aegisStone;
                    } else {
                        wState = deepslateBricks;
                    }
                    setBlockSafe(level, chunkBox, dx, dy, dz, wState);
                }
            }
        }

        // Sloped outer windbreak buttresses & corner Lightning Rod finials
        int[][] corners = {{-8, -7}, {7, -7}, {-8, 6}, {7, 6}};
        for (int[] c : corners) {
            int cx = c[0], cz = c[1];
            for (int dy = 1; dy <= 4; dy++) {
                setBlockSafe(level, chunkBox, cx, dy, cz, dy == 2 ? chargedFulgurite : windFulgurite);
            }
            setBlockSafe(level, chunkBox, cx, 5, cz, aegisStone);
            setBlockSafe(level, chunkBox, cx, 6, cz, lightningRod);
        }

        // Stepped South & North entry porches + flanking standing Storm-Ridge Lanterns
        for (int sgn : new int[]{-1, 1}) {
            int porchZ = sgn < 0 ? -7 : 6;
            Direction stairFace = sgn < 0 ? Direction.SOUTH : Direction.NORTH;
            BlockState approachStair = Blocks.STONE_BRICK_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING, stairFace)
                    .setValue(StairBlock.HALF, Half.BOTTOM);
            for (int dx = -2; dx <= 1; dx++) {
                setBlockSafe(level, chunkBox, dx, 0, porchZ, stoneBricks);
                setBlockSafe(level, chunkBox, dx, 0, porchZ + sgn, approachStair);
            }
            setBlockSafe(level, chunkBox, -2, 1, porchZ, aegisStone);
            setBlockSafe(level, chunkBox, -2, 2, porchZ, standingLantern);
            setBlockSafe(level, chunkBox, 1, 1, porchZ, aegisStone);
            setBlockSafe(level, chunkBox, 1, 2, porchZ, standingLantern);
        }

        // 4. Timber-framed Steep Gable Roof (dy = 6..10) + Rooftop Simurgh Wind Turbine Mast (dy = 11..14)
        for (int dx = -7; dx <= 6; dx++) {
            setBlockSafe(level, chunkBox, dx, 5, -6, pineLogX);
            setBlockSafe(level, chunkBox, dx, 5, 5, pineLogX);
        }
        for (int dz = -6; dz <= 5; dz++) {
            setBlockSafe(level, chunkBox, -7, 5, dz, pineLogZ);
            setBlockSafe(level, chunkBox, 6, 5, dz, pineLogZ);
        }
        for (int tier = 0; tier <= 4; tier++) {
            int ry = 6 + tier;
            int minZ = -6 + tier;
            int maxZ = 5 - tier;
            if (minZ > maxZ) {
                break;
            }
            BlockState southSlope = Blocks.DEEPSLATE_TILE_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING, Direction.NORTH);
            BlockState northSlope = Blocks.DEEPSLATE_TILE_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING, Direction.SOUTH);
            for (int dx = -8; dx <= 7; dx++) {
                setBlockSafe(level, chunkBox, dx, ry, minZ, northSlope);
                setBlockSafe(level, chunkBox, dx, ry, maxZ, southSlope);
                if (dx == -7 || dx == 6) {
                    for (int gz = minZ + 1; gz <= maxZ - 1; gz++) {
                        setBlockSafe(level, chunkBox, dx, ry, gz, gz == -1 || gz == 0 ? windFulgurite : aegisStone);
                    }
                }
            }
        }
        // Ridge beam & rooftop Turbine + Lightning Rods
        for (int dx = -8; dx <= 7; dx++) {
            setBlockSafe(level, chunkBox, dx, 10, -1, pineLogX);
            setBlockSafe(level, chunkBox, dx, 10, 0, pineLogX);
        }
        setBlockSafe(level, chunkBox, -7, 11, 0, lightningRod);
        setBlockSafe(level, chunkBox, 6, 11, 0, lightningRod);
        for (int dy = 11; dy <= 13; dy++) {
            setBlockSafe(level, chunkBox, 0, dy, 0, fulguriteBlock);
        }
        setBlockSafe(level, chunkBox, 0, 14, 0, turbineState);

        // Central conductor column linking roof turbine mast to floor Charged Fulgurite capacitor bank
        for (int dy = 1; dy <= 9; dy++) {
            if (dy == 1 || dy == 9) {
                setBlockSafe(level, chunkBox, 0, dy, 0, chargedFulgurite);
            } else {
                setBlockSafe(level, chunkBox, 0, dy, 0, chain);
            }
        }

        // 5. Interior hanging Storm-Ridge Lanterns, storm-craft stations & 2 Bastion Chests
        int[][] hangCoords = {{-4, -3}, {3, -3}, {-4, 2}, {3, 2}};
        for (int[] hc : hangCoords) {
            setBlockSafe(level, chunkBox, hc[0], 6, hc[1], chain);
            setBlockSafe(level, chunkBox, hc[0], 5, hc[1], hangingLantern);
        }
        setBlockSafe(level, chunkBox, -5, 1, 2, Blocks.SMITHING_TABLE.defaultBlockState());
        setBlockSafe(level, chunkBox, -5, 1, 3, Blocks.BLAST_FURNACE.defaultBlockState());
        setBlockSafe(level, chunkBox, 4, 1, -3, Blocks.STONECUTTER.defaultBlockState());

        placeLootChest(level, chunkBox, random, getWestChestPos(), Direction.EAST);
        placeLootChest(level, chunkBox, random, getEastChestPos(), Direction.WEST);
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
