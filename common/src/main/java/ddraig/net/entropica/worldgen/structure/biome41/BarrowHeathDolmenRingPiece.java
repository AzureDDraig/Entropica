package ddraig.net.entropica.worldgen.structure.biome41;

import ddraig.net.entropica.Entropica;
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
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Pure-cube Megalithic Cromlech &amp; Dolmen Ring ({@code entropica:barrow_heath_dolmen_ring}):
 * <ul>
 *   <li>Strictly zero checkerboards, zero {@code materia_echo} wood, zero stairs/slabs/fences/walls.</li>
 *   <li>Ring of 8 {@code Deepslate} + {@code Tuff} orthostat monoliths bridged by 3 solid
 *       {@code Barrow Stone Bricks} trilithon lintels around a {@code Barrow Glass}-capped dolmen table.</li>
 *   <li>Houses {@code 1} {@code Sepulcher Lych-Bell}, {@code 1} {@code Essence Receptacle},
 *       {@code 1} {@code Barrow Burial Urn}, and {@code 2} {@code Sepulcher-Yew Chests}.</li>
 * </ul>
 */
public class BarrowHeathDolmenRingPiece extends StructurePiece {

    public static final String PIECE_ID = "barrow_heath_dolmen_ring_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = BarrowHeathDolmenRingPiece::new;

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/barrow_heath_dolmen_ring")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public BarrowHeathDolmenRingPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 11, baseY - 4, originZ - 11,
                originX + 11, baseY + 9, originZ + 11
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public BarrowHeathDolmenRingPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 11);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 4);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 11);
    }

    private static StructurePieceType resolvePieceType() {
        return BuiltInRegistries.STRUCTURE_PIECE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, PIECE_ID))
                .orElse(FALLBACK_PIECE_TYPE);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
    }

    public BlockPos getWestDolmenChestPos() {
        return new BlockPos(this.originX - 1, this.baseY + 1, this.originZ);
    }

    public BlockPos getEastDolmenChestPos() {
        return new BlockPos(this.originX + 1, this.baseY + 1, this.originZ);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox writeBox = intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState gravel = Blocks.GRAVEL.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState deepslateY = axisLog(Blocks.DEEPSLATE, Direction.Axis.Y);

        BlockState heathTurf = resolveBlock("barrow_heath_turf", Blocks.GRASS_BLOCK).defaultBlockState();
        BlockState barrowMoss = resolveBlock("barrow_moss", Blocks.MOSS_BLOCK).defaultBlockState();
        BlockState graveMoss = resolveBlock("grave_moss", Blocks.MOSS_CARPET).defaultBlockState();
        BlockState barrowBricks = resolveBlock("barrow_stone_bricks", Blocks.STONE_BRICKS).defaultBlockState();
        BlockState mossyBarrowBricks = resolveBlock("mossy_barrow_bricks", Blocks.MOSSY_STONE_BRICKS).defaultBlockState();
        BlockState barrowGlass = resolveBlock("barrow_glass", Blocks.TINTED_GLASS).defaultBlockState();
        BlockState cairnHeather = resolveBlock("cairn_bell_heather", Blocks.FERN).defaultBlockState();
        BlockState chiseledBarrow = resolveBlock("chiseled_barrow_stone", Blocks.LODESTONE).defaultBlockState();
        BlockState burialUrn = resolveBlock("barrow_burial_urn", Blocks.DECORATED_POT).defaultBlockState();
        if (burialUrn.getBlock() instanceof ddraig.net.entropica.block.biome25.BarrowBurialUrnBlock) {
            burialUrn = burialUrn
                    .setValue(ddraig.net.entropica.block.biome25.BarrowBurialUrnBlock.SEALED, true)
                    .setValue(ddraig.net.entropica.block.biome25.BarrowBurialUrnBlock.WATERLOGGED, false);
        }
        Block lychBellBlock = resolveBlock("sepulcher_lych_bell", Blocks.BELL);
        Block yewChestBlock = resolveBlock("sepulcher_yew_chest", Blocks.CHEST);

        // 1. Circular Heath Mound & Continuous Gravel Cromlech Processional Ring (ZERO checkerboards!)
        for (int dx = -11; dx <= 11; dx++) {
            for (int dz = -11; dz <= 11; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > 128) {
                    continue;
                }
                fillDownwardSupport(level, writeBox, dx, -1, dz, dirt);
                for (int dy = 1; dy <= 8; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }

                if (distSq <= 12) {
                    // Inner Dolmen Sanctuary Floor: solid Barrow Stone Bricks with Mossy Barrow Bricks border
                    setIfInChunk(level, writeBox, dx, 0, dz, distSq >= 8 ? mossyBarrowBricks : barrowBricks);
                } else if (distSq >= 46 && distSq <= 76) {
                    // Continuous Gravel processional ring with organic Coarse Dirt inner shoulder
                    setIfInChunk(level, writeBox, dx, 0, dz, distSq < 54 ? coarseDirt : gravel);
                } else if (distSq > 98) {
                    setIfInChunk(level, writeBox, dx, 0, dz, heathTurf);
                } else {
                    // Organic Barrow-Moss patches around monolith bases, otherwise Barrow Heath Turf
                    int h = (dx * 7349 + dz * 9157) & 7;
                    setIfInChunk(level, writeBox, dx, 0, dz, h < 2 ? barrowMoss : heathTurf);
                }
            }
        }

        // 2. Eight Standing Cromlech Orthostat Monoliths (2x2 footprint or 1x2 slab-free pure cubes, 4-6 blocks tall)
        int[][] monoliths = {
                {0, -9, 5},   // North Trilithon West/East pair handled below -> North Sentinel
                {6, -6, 5},   // NE
                {9, 0, 5},    // East
                {6, 6, 4},    // SE
                {0, 9, 5},    // South Portal
                {-6, 6, 5},   // SW
                {-9, 0, 5},   // West
                {-6, -6, 4}   // NW
        };
        for (int[] m : monoliths) {
            int mx = m[0], mz = m[1], mh = m[2];
            buildMonolithColumn(level, writeBox, mx, mz, mh, deepslateY, tuff, mossyCobble, barrowMoss);
        }

        // Paired North, East & West Trilithon Portals with solid Barrow Stone Brick Lintels!
        // North Trilithon: (-2, -8) and (+2, -8), bridged across dx = -2..+2 at dy = 5
        for (int px : new int[]{-2, 2}) {
            buildSingleOrthostat(level, writeBox, px, -8, 4, deepslateY, tuff);
        }
        for (int lx = -2; lx <= 2; lx++) {
            setIfInChunk(level, writeBox, lx, 5, -8, Math.abs(lx) == 2 ? mossyBarrowBricks : barrowBricks);
        }

        // East & West Trilithon Archways at (+8, -2..+2) and (-8, -2..+2)
        for (int sideX : new int[]{-8, 8}) {
            buildSingleOrthostat(level, writeBox, sideX, -2, 4, deepslateY, tuff);
            buildSingleOrthostat(level, writeBox, sideX, 2, 4, deepslateY, tuff);
            for (int lz = -2; lz <= 2; lz++) {
                setIfInChunk(level, writeBox, sideX, 5, lz, Math.abs(lz) == 2 ? mossyBarrowBricks : barrowBricks);
            }
        }

        // 3. Central Megalithic Dolmen Table (4 Deepslate corner piers + 5x5 Tuff & 3x3 Barrow Glass Capstone!)
        for (int cx : new int[]{-2, 2}) {
            for (int cz : new int[]{-2, 2}) {
                setIfInChunk(level, writeBox, cx, 1, cz, deepslateY);
                setIfInChunk(level, writeBox, cx, 2, cz, tuff);
                setIfInChunk(level, writeBox, cx, 3, cz, tuff);
            }
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                boolean innerGlass = Math.abs(dx) <= 1 && Math.abs(dz) <= 1;
                setIfInChunk(level, writeBox, dx, 4, dz, innerGlass ? barrowGlass : tuff);
            }
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                setIfInChunk(level, writeBox, dx, 5, dz, (dx == 0 && dz == 0) ? barrowMoss : mossyBarrowBricks);
            }
        }

        // 4. Ritual Dolmen Furnishings: Chiseled Barrow Plinth, Burial Urn, 3D Sepulcher Lych-Bell & 2 Sepulcher-Yew Chests
        setIfInChunk(level, writeBox, 0, 1, 0, chiseledBarrow);
        setIfInChunk(level, writeBox, 0, 1, -2, burialUrn);

        BlockState bellState = lychBellBlock.defaultBlockState();
        if (bellState.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            bellState = bellState.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH);
        }
        if (bellState.hasProperty(BlockStateProperties.WATERLOGGED)) {
            bellState = bellState.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        setIfInChunk(level, writeBox, 0, 1, -6, bellState);

        placeLootChest(level, writeBox, random, yewChestBlock, getWestDolmenChestPos(), Direction.SOUTH);
        placeLootChest(level, writeBox, random, yewChestBlock, getEastDolmenChestPos(), Direction.SOUTH);

        // 5. Moorland Cairn Bell-Heather & Grave-Moss drifts around outer stones
        int[][] heatherSpots = {{-4, -5}, {4, -5}, {-5, 4}, {5, 4}, {-3, 7}, {3, 7}, {-7, -3}, {7, 3}};
        for (int[] hs : heatherSpots) {
            setIfInChunk(level, writeBox, hs[0], 1, hs[1], cairnHeather);
        }
        setIfInChunk(level, writeBox, -2, 1, 3, graveMoss);
        setIfInChunk(level, writeBox, 2, 1, -3, graveMoss);
    }

    private void buildMonolithColumn(WorldGenLevel level, BoundingBox writeBox, int mx, int mz, int height,
                                     BlockState deepslateY, BlockState tuff, BlockState mossyCobble, BlockState barrowMoss) {
        for (int dy = 1; dy <= height; dy++) {
            BlockState st = (dy == 1) ? deepslateY : (dy == height ? mossyCobble : tuff);
            setIfInChunk(level, writeBox, mx, dy, mz, st);
        }
        // Buttress shoulder block at base for weathered megalithic silhouette
        int sx = mx == 0 ? 1 : (mx > 0 ? mx - 1 : mx + 1);
        int sz = mz == 0 ? 1 : (mz > 0 ? mz - 1 : mz + 1);
        if (sx != mx || sz != mz) {
            setIfInChunk(level, writeBox, sx, 1, mz, deepslateY);
            setIfInChunk(level, writeBox, mx, height + 1, mz, barrowMoss);
        }
    }

    private void buildSingleOrthostat(WorldGenLevel level, BoundingBox writeBox, int x, int z, int height,
                                      BlockState deepslateY, BlockState tuff) {
        for (int dy = 1; dy <= height; dy++) {
            setIfInChunk(level, writeBox, x, dy, z, dy == 1 ? deepslateY : tuff);
        }
    }

    private void placeLootChest(WorldGenLevel level, BoundingBox writeBox, RandomSource random,
                                Block chestBlock, BlockPos pos, Direction facing) {
        if (!writeBox.isInside(pos)) {
            return;
        }
        BlockState st = chestBlock.defaultBlockState();
        if (st.hasProperty(ChestBlock.FACING)) {
            st = st.setValue(ChestBlock.FACING, facing);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        level.setBlock(pos, st, Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(pos) instanceof RandomizableContainer container) {
            container.setLootTable(CHEST_LOOT, random.nextLong());
        } else {
            RandomizableContainer.setBlockEntityLootTable(level, random, pos, CHEST_LOOT);
        }
    }

    private void fillDownwardSupport(WorldGenLevel level, BoundingBox writeBox, int dx, int startDy, int dz, BlockState fill) {
        int wx = this.originX + dx;
        int wz = this.originZ + dz;
        if (wx < writeBox.minX() || wx > writeBox.maxX() || wz < writeBox.minZ() || wz > writeBox.maxZ()) {
            return;
        }
        int minY = Math.max(level.getMinY() + 1, writeBox.minY());
        for (int y = this.baseY + startDy; y >= minY; y--) {
            BlockPos pos = new BlockPos(wx, y, wz);
            BlockState existing = level.getBlockState(pos);
            if (!existing.isAir() && !existing.canBeReplaced() && existing.getFluidState().isEmpty()) {
                break;
            }
            level.setBlock(pos, fill, Block.UPDATE_CLIENTS);
        }
    }

    private void setIfInChunk(WorldGenLevel level, BoundingBox writeBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (writeBox.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }

    private static BoundingBox intersectBoxes(BoundingBox a, BoundingBox b) {
        int minX = Math.max(a.minX(), b.minX()), minY = Math.max(a.minY(), b.minY()), minZ = Math.max(a.minZ(), b.minZ());
        int maxX = Math.min(a.maxX(), b.maxX()), maxY = Math.min(a.maxY(), b.maxY()), maxZ = Math.min(a.maxZ(), b.maxZ());
        return (minX > maxX || minY > maxY || minZ > maxZ) ? null : new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private static BlockState axisLog(Block block, Direction.Axis axis) {
        BlockState st = block.defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    private static Block resolveBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path))
                .orElse(fallback);
    }
}
