package ddraig.net.entropica.worldgen.structure.biome30;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.entity.veil_fox.VeilFoxEntity;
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
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Programmatic 3D generator for Biome #30 ({@code 3.30 Mirage Peaks}) Approved Structure D (2 of 2):
 * {@code Sunken Quartz-Vault & Pine Circle} ({@code 26 x 26} footprint: {@code dx = -13..+12, dy = -8..+11, dz = -13..+12}).
 *
 * <ul>
 *   <li>Unlit surface ring of {@code 8} rough {@code Vitreous Crag-Stone} &amp; {@code Calcite} standing stones
 *       ({@code 0} lanterns!) on {@code Podzol}, {@code Coarse Dirt}, &amp; {@code Coarse Gravel} flanked by
 *       {@code 4} hardy {@code Silver-Pine} trees.</li>
 *   <li>Central {@code 5x5} flush {@code entropica:mirage_glass} skylight over a sheltered subterranean
 *       {@code Diorite}, {@code Mirage Taiga-Slate}, &amp; {@code Spruce} / {@code Silver-Pine} optical cellar
 *       reached via wide half-slab steps, containing potted {@code Shimmering Mirage Blossoms} and {@code 3} chests.</li>
 * </ul>
 */
public class SunkenQuartzVaultPiece extends StructurePiece {

    private static final ResourceLocation SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_log");
    private static final ResourceLocation SILVER_PINE_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_leaves");
    private static final ResourceLocation SILVER_PINE_PLANKS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_planks");
    private static final ResourceLocation SILVER_PINE_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_slab");
    private static final ResourceLocation SILVER_PINE_FENCE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_fence");
    private static final ResourceLocation MIRAGE_STRATA_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mirage_strata_stone");
    private static final ResourceLocation MIRAGE_STRATA_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mirage_strata_slab");
    private static final ResourceLocation VITREOUS_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vitreous_stone");
    private static final ResourceLocation MIRAGE_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mirage_glass");
    private static final ResourceLocation COARSE_GRAVEL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "coarse_gravel");
    private static final ResourceLocation SILVER_WINTERGREEN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_wintergreen");
    private static final ResourceLocation BLOSSOM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "shimmering_mirage_blossom");
    private static final ResourceLocation POTTED_BLOSSOM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "potted_shimmering_mirage_blossom");
    private static final ResourceLocation VEIL_FOX_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "veil_fox");

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/sunken_quartz_vault")
    );

    private static final int[][] STANDING_STONES = {
            {0, -9, 5}, {6, -6, 4}, {9, 0, 5}, {6, 6, 4},
            {-6, 6, 4}, {-9, 0, 5}, {-6, -6, 4}, {0, 11, 3}
    };

    private static final int[][] CORNER_PINES = {
            {-10, -9}, {10, -9}, {-10, 9}, {10, 9}
    };

    private final int originX;
    private final int baseY;
    private final int originZ;
    private boolean spawnedFox;

    public SunkenQuartzVaultPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 13,
                baseY - 8,
                originZ - 13,
                originX + 12,
                baseY + 11,
                originZ + 12
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public SunkenQuartzVaultPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 13);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 8);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 13);
        this.spawnedFox = tag.getBooleanOr("SpawnedFox", false);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.SUNKEN_QUARTZ_VAULT_PIECE.isPresent()) {
            return ModStructures.SUNKEN_QUARTZ_VAULT_PIECE.get();
        }
        return BuiltInRegistries.STRUCTURE_PIECE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sunken_quartz_vault_piece"))
                .orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putBoolean("SpawnedFox", this.spawnedFox);
    }

    public BlockPos getNorthVaultChestPos() {
        return new BlockPos(this.originX, this.baseY - 5, this.originZ - 5);
    }

    public BlockPos getWestVaultChestPos() {
        return new BlockPos(this.originX - 5, this.baseY - 5, this.originZ);
    }

    public BlockPos getEastVaultChestPos() {
        return new BlockPos(this.originX + 5, this.baseY - 5, this.originZ);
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
        Block pineLog = resolveBlock(SILVER_PINE_LOG_ID, Blocks.SPRUCE_LOG);
        Block pineLeaves = resolveBlock(SILVER_PINE_LEAVES_ID, Blocks.SPRUCE_LEAVES);
        Block pinePlanks = resolveBlock(SILVER_PINE_PLANKS_ID, Blocks.SPRUCE_PLANKS);
        Block pineSlab = resolveBlock(SILVER_PINE_SLAB_ID, Blocks.SPRUCE_SLAB);
        Block pineFence = resolveBlock(SILVER_PINE_FENCE_ID, Blocks.SPRUCE_FENCE);
        Block strataStone = resolveBlock(MIRAGE_STRATA_STONE_ID, Blocks.DIORITE);
        Block strataSlab = resolveBlock(MIRAGE_STRATA_SLAB_ID, Blocks.DIORITE_SLAB);
        Block vitreousStone = resolveBlock(VITREOUS_STONE_ID, Blocks.CALCITE);
        Block mirageGlass = resolveBlock(MIRAGE_GLASS_ID, Blocks.TINTED_GLASS);
        Block coarseGravel = resolveBlock(COARSE_GRAVEL_ID, Blocks.GRAVEL);
        Block wintergreen = resolveBlock(SILVER_WINTERGREEN_ID, Blocks.FERN);
        Block blossom = resolveBlock(BLOSSOM_ID, Blocks.AZURE_BLUET);
        Block pottedBlossom = resolveBlock(POTTED_BLOSSOM_ID, Blocks.POTTED_AZURE_BLUET);

        BlockState logY = pineLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState logX = pineLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
        BlockState logZ = pineLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
        BlockState leaves = configureLeaves(pineLeaves);
        BlockState planks = pinePlanks.defaultBlockState();
        BlockState sprucePlanks = Blocks.SPRUCE_PLANKS.defaultBlockState();
        BlockState pineSlabTop = topSlab(pineSlab);
        BlockState fence = pineFence.defaultBlockState();
        BlockState strata = strataStone.defaultBlockState();
        BlockState strataSlabBot = bottomSlab(strataSlab);
        BlockState vitreous = vitreousStone.defaultBlockState();
        BlockState glass = mirageGlass.defaultBlockState();
        BlockState gravel = coarseGravel.defaultBlockState();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState diorite = Blocks.DIORITE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Surface Pine & Standing-Stone Clearing (dy = -7..0 foundation + clear surface sky)
        for (int dx = -12; dx <= 12; dx++) {
            for (int dz = -12; dz <= 12; dz++) {
                double r = Math.hypot(dx, dz);
                if (r <= 12.2D) {
                    for (int dy = 1; dy <= 10; dy++) {
                        setIfInChunk(level, chunkBox, dx, dy, dz, air);
                    }
                    for (int dy = -8; dy <= -1; dy++) {
                        setIfInChunk(level, chunkBox, dx, dy, dz, dy >= -2 ? diorite : stone);
                    }
                    BlockState surf;
                    if (r <= 4.2D) {
                        surf = calcite;
                    } else if (r <= 7.8D) {
                        surf = ((dx + dz) & 1) == 0 ? gravel : mossyCobble;
                    } else {
                        surf = ((dx * 3 + dz) % 3 == 0) ? coarseDirt : podzol;
                    }
                    setIfInChunk(level, chunkBox, dx, 0, dz, surf);
                }
            }
        }

        // 2. Subterranean Optical Quartz-Vault Cellar (dx = -6..+6, dz = -6..+6, dy = -6..-1)
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                boolean wallX = Math.abs(dx) == 6;
                boolean wallZ = Math.abs(dz) == 6;
                boolean corner = wallX && wallZ;
                // Vault floor at dy = -6
                BlockState cellarFloor = (Math.abs(dx) <= 2 && Math.abs(dz) <= 2)
                        ? calcite
                        : (((dx + dz) & 1) == 0 ? sprucePlanks : planks);
                setIfInChunk(level, chunkBox, dx, -6, dz, cellarFloor);

                for (int dy = -5; dy <= -1; dy++) {
                    if (corner) {
                        setIfInChunk(level, chunkBox, dx, dy, dz, logY);
                    } else if (wallX || wallZ) {
                        // South stairwell doorway opening (dz == 6, dx in -1..1, dy in -5..-2)
                        if (dz == 6 && Math.abs(dx) <= 1 && dy <= -2) {
                            setIfInChunk(level, chunkBox, dx, dy, dz, air);
                        } else if (dy == -1) {
                            setIfInChunk(level, chunkBox, dx, dy, dz, wallZ ? logX : logZ);
                        } else {
                            setIfInChunk(level, chunkBox, dx, dy, dz, dy == -3 ? vitreous : strata);
                        }
                    } else {
                        setIfInChunk(level, chunkBox, dx, dy, dz, air);
                    }
                }
            }
        }

        // 3. Vault Ceiling & Flush 5x5 Overhead Mirage Glass Skylight at dy = 0 (clears Double Vision inside!)
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                if (Math.abs(dx) <= 2 && Math.abs(dz) <= 2) {
                    setIfInChunk(level, chunkBox, dx, 0, dz, glass);
                } else if (Math.abs(dx) == 3 && Math.abs(dz) <= 3 || Math.abs(dz) == 3 && Math.abs(dx) <= 3) {
                    setIfInChunk(level, chunkBox, dx, 0, dz, Math.abs(dz) == 3 ? logX : logZ);
                } else {
                    setIfInChunk(level, chunkBox, dx, 0, dz, strata);
                }
            }
        }

        // 4. Wide Half-Slab Descending Stairwell on the South Side (dx = -1..+1, dz = 4..10)
        // Smooth 0.5-block descent from surface (dy = 0 at dz = 10) down to cellar floor (dy = -6 at dz = 5)
        for (int step = 0; step < 6; step++) {
            int dz = 10 - step;
            int fullY = -1 - step;
            for (int dx = -2; dx <= 2; dx++) {
                if (Math.abs(dx) == 2) {
                    // Retaining walls + connected fence guardrail at surface level (dy = 1)
                    for (int wy = fullY; wy <= 0; wy++) {
                        setIfInChunk(level, chunkBox, dx, wy, dz, wy == 0 ? strata : diorite);
                    }
                    setIfInChunk(level, chunkBox, dx, 1, dz, fence);
                } else {
                    setIfInChunk(level, chunkBox, dx, fullY, dz, strata);
                    // Half-slab step on front half of tread for smooth half-slab stepping
                    if (step < 5) {
                        setIfInChunk(level, chunkBox, dx, fullY + 1, dz, strataSlabBot);
                    }
                    for (int clearY = fullY + (step < 5 ? 2 : 1); clearY <= 3; clearY++) {
                        // Keep skylight intact at dz <= 2, stairwell is dz = 5..10
                        setIfInChunk(level, chunkBox, dx, clearY, dz, air);
                    }
                }
            }
        }
        // Connect north end of stairwell railings cleanly to two pine posts at dz = 4
        setIfInChunk(level, chunkBox, -2, 1, 4, logY);
        setIfInChunk(level, chunkBox, 2, 1, 4, logY);

        // 5. Unlit Ring of 8 Rough Vitreous Crag-Stone & Calcite Standing Stones (0 lanterns!)
        for (int[] st : STANDING_STONES) {
            int sx = st[0];
            int sz = st[1];
            int h = st[2];
            setIfInChunk(level, chunkBox, sx, 0, sz, strata);
            for (int dy = 1; dy <= h; dy++) {
                BlockState body = (dy == h) ? vitreous : (dy == 1 ? mossyCobble : ((dy & 1) == 0 ? calcite : vitreous));
                setIfInChunk(level, chunkBox, sx, dy, sz, body);
            }
            // Flanking stone base buttresses
            setIfInChunk(level, chunkBox, sx + (sx >= 0 ? -1 : 1), 1, sz, strataSlabBot);
        }

        // 6. Four Hardy Corner Silver-Pine Trees + Pure Taiga/Mirage Ground Cover (0 sedge!)
        for (int[] tp : CORNER_PINES) {
            placeCornerSilverPine(level, chunkBox, tp[0], tp[1], logY, leaves);
        }
        int[][] floraSpots = {{-8, -4}, {8, -4}, {-8, 4}, {8, 4}, {-4, -8}, {4, -8}};
        for (int i = 0; i < floraSpots.length; i++) {
            BlockState fl = (i % 2 == 0) ? blossom.defaultBlockState() : wintergreen.defaultBlockState();
            setIfInChunk(level, chunkBox, floraSpots[i][0], 1, floraSpots[i][1], fl);
        }

        // 7. Subterranean Cellar Furnishings, Potted Blossoms (Light 7 natural illumination) & 3 Loot Chests
        setIfInChunk(level, chunkBox, 0, -5, 0, calcite);
        setIfInChunk(level, chunkBox, 0, -4, 0, pottedBlossom.defaultBlockState());
        setIfInChunk(level, chunkBox, -4, -5, -4, Blocks.BOOKSHELF.defaultBlockState());
        setIfInChunk(level, chunkBox, -4, -4, -4, pineSlabTop);
        setIfInChunk(level, chunkBox, -4, -3, -4, pottedBlossom.defaultBlockState());
        setIfInChunk(level, chunkBox, 4, -5, -4, Blocks.BREWING_STAND.defaultBlockState());
        setIfInChunk(level, chunkBox, 4, -5, 4, pineSlabTop);
        setIfInChunk(level, chunkBox, 4, -4, 4, pottedBlossom.defaultBlockState());

        placeLootChest(level, chunkBox, random, getNorthVaultChestPos(), Direction.SOUTH);
        placeLootChest(level, chunkBox, random, getWestVaultChestPos(), Direction.EAST);
        placeLootChest(level, chunkBox, random, getEastVaultChestPos(), Direction.WEST);

        // 8. Connect all Silver-Pine stairwell fences cleanly
        BoundingBox connectBox = new BoundingBox(
                Math.max(this.boundingBox.minX(), chunkBox.minX() - 1),
                this.boundingBox.minY(),
                Math.max(this.boundingBox.minZ(), chunkBox.minZ() - 1),
                Math.min(this.boundingBox.maxX(), chunkBox.maxX() + 1),
                this.boundingBox.maxY(),
                Math.min(this.boundingBox.maxZ(), chunkBox.maxZ() + 1)
        );
        FenceConnectionHelper.connectFencesInBox(level, connectBox);

        // 9. Spawn 1 wild Mirage-attuned Veil Fox near the pine ring
        BlockPos foxPos = new BlockPos(this.originX - 4, this.baseY + 1, this.originZ - 5);
        if (!this.spawnedFox && chunkBox.isInside(foxPos)) {
            this.spawnedFox = true;
            spawnMirageVeilFox(level, foxPos);
        }
    }

    private void placeCornerSilverPine(WorldGenLevel level, BoundingBox chunkBox, int tx, int tz,
                                       BlockState logY, BlockState leaves) {
        setIfInChunk(level, chunkBox, tx, 0, tz, Blocks.PODZOL.defaultBlockState());
        for (int dy = 1; dy <= 7; dy++) {
            setIfInChunk(level, chunkBox, tx, dy, tz, logY);
        }
        for (int dy = 3; dy <= 8; dy++) {
            int rad = (dy == 3 || dy == 5) ? 2 : (dy <= 7 ? 1 : 0);
            for (int lx = -rad; lx <= rad; lx++) {
                for (int lz = -rad; lz <= rad; lz++) {
                    if (lx == 0 && lz == 0 && dy <= 7) {
                        continue;
                    }
                    if (rad == 2 && Math.abs(lx) == 2 && Math.abs(lz) == 2) {
                        continue;
                    }
                    setIfInChunk(level, chunkBox, tx + lx, dy, tz + lz, leaves);
                }
            }
        }
    }

    private static BlockState configureLeaves(Block block) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, false);
        }
        if (st.hasProperty(LeavesBlock.DISTANCE)) {
            st = st.setValue(LeavesBlock.DISTANCE, 1);
        }
        return st;
    }

    private void setIfInChunk(WorldGenLevel level, BoundingBox chunkBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (chunkBox.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }

    private void placeLootChest(WorldGenLevel level, BoundingBox chunkBox, RandomSource random, BlockPos pos, Direction facing) {
        if (!chunkBox.isInside(pos)) {
            return;
        }
        BlockState chestState = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing);
        level.setBlock(pos, chestState, Block.UPDATE_CLIENTS);
        RandomizableContainer.setBlockEntityLootTable(level, random, pos, CHEST_LOOT);
    }

    private static BlockState bottomSlab(Block block) {
        BlockState st = block.defaultBlockState();
        return st.hasProperty(SlabBlock.TYPE) ? st.setValue(SlabBlock.TYPE, SlabType.BOTTOM) : st;
    }

    private static BlockState topSlab(Block block) {
        BlockState st = block.defaultBlockState();
        return st.hasProperty(SlabBlock.TYPE) ? st.setValue(SlabBlock.TYPE, SlabType.TOP) : st;
    }

    private static Block resolveBlock(ResourceLocation id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }

    private static void spawnMirageVeilFox(ServerLevelAccessor level, BlockPos pos) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(VEIL_FOX_ID).orElse(null);
        if (type == null) {
            return;
        }
        try {
            var entity = type.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
            if (entity instanceof Mob mob) {
                if (mob instanceof VeilFoxEntity vf) {
                    vf.setEssenceType(EssenceType.MIRAGE);
                }
                mob.snapTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
                mob.setPersistenceRequired();
                level.addFreshEntityWithPassengers(mob);
            }
        } catch (Throwable ignored) {
            // Headless proxy WorldGenLevels do not back full ServerLevel entity instantiation
        }
    }
}
