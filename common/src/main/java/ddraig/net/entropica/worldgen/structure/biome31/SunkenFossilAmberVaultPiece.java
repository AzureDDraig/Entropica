package ddraig.net.entropica.worldgen.structure.biome31;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.amber_weeping_stag.AmberStagVariant;
import ddraig.net.entropica.entity.amber_weeping_stag.AmberWeepingStagEntity;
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
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Programmatic 3D generator for Biome #31 ({@code 3.31 Amber Pine-Vale}) Approved Structure D (2 of 2):
 * {@code Sunken Fossil-Amber Vault & Standing-Stone Glade}
 * ({@code 26 x 26} orthogonal footprint: {@code dx = -13..+12, dy = -8..+12, dz = -13..+12}).
 *
 * <ul>
 *   <li>Unlit surface ring ({@code 0} outdoor lanterns!) of {@code 8} natural
 *       {@link Blocks#MOSSY_COBBLESTONE} &amp; {@link Blocks#TUFF} standing stones ({@code 1x1x1}
 *       blocks, {@code 0} bricks!) on {@code entropica:resinous_pine_duff} &amp; {@link Blocks#PODZOL}
 *       with {@code entropica:amber_sundew} blooms, flanked by {@code 4} corner {@code 1x1}
 *       {@code Amber-Resin Pines}.</li>
 *   <li>Central flush {@code 5x5} {@code entropica:oasis_glass} skylight over a warm subterranean
 *       {@code amber_pine_log}, {@code amber_pine_planks}, {@link Blocks#TUFF}, and
 *       {@link Blocks#COBBLESTONE} apothecary vault ({@code 3} chambers: main skylight hall +
 *       {@code 2} side alcoves) reached via wide {@link Blocks#COBBLESTONE_SLAB} &amp;
 *       {@code amber_pine_slab} half-slab steps, lit indoors by {@code entropica:amber_torch} &amp;
 *       {@code entropica:oasis_dew_basin}, furnished with {@code amber_pine_barrel} racks, potted
 *       {@code entropica:potted_amber_sundew}, {@code 2} {@code entropica:amber_pine_chest} loot chests,
 *       and a peaceful {@code entropica:overgrowth_ovis} (or {@code entropica:amber_weeping_stag})
 *       spawned on the glade above.</li>
 * </ul>
 */
public class SunkenFossilAmberVaultPiece extends StructurePiece {

    private static final ResourceLocation AMBER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_pine_log");
    private static final ResourceLocation AMBER_PINE_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_pine_leaves");
    private static final ResourceLocation AMBER_PINE_PLANKS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_pine_planks");
    private static final ResourceLocation AMBER_PINE_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_pine_slab");
    private static final ResourceLocation AMBER_PINE_FENCE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_pine_fence");
    private static final ResourceLocation AMBER_PINE_BARREL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_pine_barrel");
    private static final ResourceLocation AMBER_PINE_CHEST_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_pine_chest");

    private static final ResourceLocation RESINOUS_PINE_DUFF_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "resinous_pine_duff");
    private static final ResourceLocation VITAE_SPRING_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vitae_spring_stone");
    private static final ResourceLocation AMBER_RESIN_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_resin_block");
    private static final ResourceLocation OASIS_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "oasis_glass");
    private static final ResourceLocation OASIS_DEW_BASIN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "oasis_dew_basin");
    private static final ResourceLocation AMBER_TORCH_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_torch");

    private static final ResourceLocation AMBER_SUNDEW_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_sundew");
    private static final ResourceLocation POTTED_AMBER_SUNDEW_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "potted_amber_sundew");

    private static final ResourceLocation OVERGROWTH_OVIS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrowth_ovis");
    private static final ResourceLocation AMBER_WEEPING_STAG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_weeping_stag");

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/sunken_fossil_amber_vault")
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
    private boolean spawnedGladeGrazer;

    public SunkenFossilAmberVaultPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 13,
                baseY - 8,
                originZ - 13,
                originX + 12,
                baseY + 12,
                originZ + 12
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public SunkenFossilAmberVaultPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 13);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 8);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 13);
        this.spawnedGladeGrazer = tag.getBooleanOr("SpawnedGladeGrazer", false);
    }

    private static StructurePieceType resolvePieceType() {
        return BuiltInRegistries.STRUCTURE_PIECE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sunken_fossil_amber_vault_piece"))
                .orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putBoolean("SpawnedGladeGrazer", this.spawnedGladeGrazer);
    }

    public BlockPos getWestAlcoveChestPos() {
        return new BlockPos(this.originX - 8, this.baseY - 5, this.originZ);
    }

    public BlockPos getEastAlcoveChestPos() {
        return new BlockPos(this.originX + 8, this.baseY - 5, this.originZ);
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
        Block pineLog = resolveBlock(AMBER_PINE_LOG_ID, Blocks.SPRUCE_LOG);
        Block pineLeaves = resolveBlock(AMBER_PINE_LEAVES_ID, Blocks.SPRUCE_LEAVES);
        Block pinePlanks = resolveBlock(AMBER_PINE_PLANKS_ID, Blocks.SPRUCE_PLANKS);
        Block pineSlab = resolveBlock(AMBER_PINE_SLAB_ID, Blocks.SPRUCE_SLAB);
        Block pineFence = resolveBlock(AMBER_PINE_FENCE_ID, Blocks.SPRUCE_FENCE);
        Block pineBarrel = resolveBlock(AMBER_PINE_BARREL_ID, Blocks.BARREL);
        Block pineChest = resolveBlock(AMBER_PINE_CHEST_ID, Blocks.CHEST);

        Block pineDuff = resolveBlock(RESINOUS_PINE_DUFF_ID, Blocks.PODZOL);
        Block springStone = resolveBlock(VITAE_SPRING_STONE_ID, Blocks.CALCITE);
        Block amberResin = resolveBlock(AMBER_RESIN_BLOCK_ID, Blocks.HONEY_BLOCK);
        Block oasisGlass = resolveBlock(OASIS_GLASS_ID, Blocks.YELLOW_STAINED_GLASS);
        Block dewBasin = resolveBlock(OASIS_DEW_BASIN_ID, Blocks.CAULDRON);
        Block amberTorch = resolveBlock(AMBER_TORCH_ID, Blocks.TORCH);

        Block sundew = resolveBlock(AMBER_SUNDEW_ID, Blocks.DANDELION);
        Block pottedSundew = resolveBlock(POTTED_AMBER_SUNDEW_ID, Blocks.POTTED_DANDELION);

        BlockState logY = pineLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState logX = pineLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
        BlockState logZ = pineLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
        BlockState leaves = configureLeaves(pineLeaves);
        BlockState planks = pinePlanks.defaultBlockState();
        BlockState pineSlabBot = bottomSlab(pineSlab);
        BlockState pineSlabTop = topSlab(pineSlab);
        BlockState cobbleSlabBot = bottomSlab(Blocks.COBBLESTONE_SLAB);
        BlockState fence = nonWaterlogged(pineFence.defaultBlockState());

        BlockState duff = pineDuff.defaultBlockState();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState vitae = springStone.defaultBlockState();
        BlockState resin = nonWaterlogged(amberResin.defaultBlockState());
        BlockState glass = nonWaterlogged(oasisGlass.defaultBlockState());
        BlockState basinState = configureInfusedBasin(dewBasin);
        BlockState torch = nonWaterlogged(amberTorch.defaultBlockState());
        BlockState sundewState = nonWaterlogged(sundew.defaultBlockState());
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Surface Pine & Standing-Stone Glade (dy = -8..0 foundation + clear surface sky dy = 1..12)
        for (int dx = -12; dx <= 12; dx++) {
            for (int dz = -12; dz <= 12; dz++) {
                double r = Math.hypot(dx, dz);
                if (r <= 12.2D) {
                    for (int dy = 1; dy <= 11; dy++) {
                        setIfInChunk(level, chunkBox, dx, dy, dz, air);
                    }
                    for (int dy = -8; dy <= -1; dy++) {
                        setIfInChunk(level, chunkBox, dx, dy, dz, dy >= -2 ? tuff : stone);
                    }
                    BlockState surf;
                    if (r <= 4.2D) {
                        surf = tuff;
                    } else if (r <= 8.0D) {
                        surf = ((dx + dz) & 1) == 0 ? duff : mossyCobble;
                    } else {
                        surf = ((dx * 3 + dz) % 3 == 0) ? podzol : duff;
                    }
                    setIfInChunk(level, chunkBox, dx, 0, dz, surf);
                }
            }
        }

        // 2. Subterranean Three-Chamber Apothecary Vault (dy = -6..-1)
        //    - Chamber 1 (Central Skylight Hall): dx = -4..+4, dz = -5..+5
        //    - Chamber 2 (West Fossil-Amber Alcove): dx = -9..-5, dz = -3..+3 (archway at dx = -4, dz = -1..+1)
        //    - Chamber 3 (East Herbalist Alcove): dx = +5..+9, dz = -3..+3 (archway at dx = +4, dz = -1..+1)

        // Chamber 1: Central Skylight Hall (dx = -4..+4, dz = -5..+5)
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                boolean wallX = Math.abs(dx) == 4;
                boolean wallZ = Math.abs(dz) == 5;
                boolean corner = wallX && wallZ;

                BlockState hallFloor;
                if (dx == 0 && dz == 0) {
                    hallFloor = vitae;
                } else if (Math.abs(dx) <= 2 && Math.abs(dz) <= 2) {
                    hallFloor = ((dx + dz) & 1) == 0 ? tuff : planks;
                } else {
                    hallFloor = planks;
                }
                setIfInChunk(level, chunkBox, dx, -6, dz, hallFloor);

                for (int dy = -5; dy <= -1; dy++) {
                    if (corner) {
                        setIfInChunk(level, chunkBox, dx, dy, dz, logY);
                    } else if (wallX || wallZ) {
                        boolean southDoor = (dz == 5 && Math.abs(dx) <= 1 && dy <= -2);
                        boolean sideArch = (wallX && Math.abs(dz) <= 1 && dy <= -2);
                        if (southDoor || sideArch) {
                            setIfInChunk(level, chunkBox, dx, dy, dz, air);
                        } else if (wallX && Math.abs(dz) == 2 && dy <= -2) {
                            setIfInChunk(level, chunkBox, dx, dy, dz, logY);
                        } else if (dy == -1) {
                            setIfInChunk(level, chunkBox, dx, dy, dz, wallZ ? logX : logZ);
                        } else if (dz == -5 && Math.abs(dx) <= 1 && (dy == -4 || dy == -3)) {
                            // Fossilized Amber Resin specimen display inlaid into the north wall
                            setIfInChunk(level, chunkBox, dx, dy, dz, resin);
                        } else {
                            setIfInChunk(level, chunkBox, dx, dy, dz, ((dx + dy + dz) & 1) == 0 ? tuff : cobble);
                        }
                    } else {
                        setIfInChunk(level, chunkBox, dx, dy, dz, air);
                    }
                }
            }
        }

        // Chambers 2 & 3: West & East Side Alcoves (dx = -9..-5 and dx = +5..+9, dz = -3..+3)
        for (int sideSign : new int[]{-1, 1}) {
            int minX = (sideSign < 0) ? -9 : 5;
            int maxX = (sideSign < 0) ? -5 : 9;
            int outerWallX = sideSign * 9;

            for (int dx = minX; dx <= maxX; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    boolean isOuterX = (dx == outerWallX);
                    boolean isWallZ = (Math.abs(dz) == 3);
                    boolean corner = isOuterX && isWallZ;

                    setIfInChunk(level, chunkBox, dx, -6, dz,
                            (Math.abs(dz) <= 1 && Math.abs(dx) <= 7) ? planks : tuff);
                    // Solid Tuff ceiling beam layer at dy = -1 under the surface glade soil
                    setIfInChunk(level, chunkBox, dx, -1, dz,
                            isWallZ ? logX : (isOuterX ? logZ : tuff));

                    for (int dy = -5; dy <= -2; dy++) {
                        if (corner) {
                            setIfInChunk(level, chunkBox, dx, dy, dz, logY);
                        } else if (isOuterX || isWallZ) {
                            if (isOuterX && dz == 0 && (dy == -4 || dy == -3)) {
                                setIfInChunk(level, chunkBox, dx, dy, dz, resin);
                            } else {
                                setIfInChunk(level, chunkBox, dx, dy, dz, ((dx + dy + dz) & 1) == 0 ? tuff : cobble);
                            }
                        } else {
                            setIfInChunk(level, chunkBox, dx, dy, dz, air);
                        }
                    }
                }
            }
        }

        // 3. Central Vault Ceiling & Flush 5x5 Overhead Oasis Glass Skylight at dy = 0
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                if (Math.abs(dx) <= 2 && Math.abs(dz) <= 2) {
                    setIfInChunk(level, chunkBox, dx, 0, dz, glass);
                } else if (Math.abs(dx) == 3 && Math.abs(dz) <= 3 || Math.abs(dz) == 3 && Math.abs(dx) <= 3) {
                    setIfInChunk(level, chunkBox, dx, 0, dz, Math.abs(dz) == 3 ? logX : logZ);
                } else {
                    setIfInChunk(level, chunkBox, dx, 0, dz, tuff);
                }
            }
        }

        // 4. Wide Half-Slab Descending Stairwell on the South Side (dx = -1..+1, dz = 5..10)
        //    Alternates Cobblestone Slab & Amber-Pine Slab half-steps smoothly from surface dy = 0 down to dy = -6
        for (int step = 0; step < 6; step++) {
            int dz = 10 - step;
            int fullY = -1 - step;
            for (int dx = -2; dx <= 2; dx++) {
                if (Math.abs(dx) == 2) {
                    for (int wy = fullY; wy <= 0; wy++) {
                        setIfInChunk(level, chunkBox, dx, wy, dz, wy == 0 ? mossyCobble : (wy % 2 == 0 ? tuff : cobble));
                    }
                    setIfInChunk(level, chunkBox, dx, 1, dz, fence);
                } else {
                    BlockState fullTread = (step % 2 == 0) ? cobble : planks;
                    setIfInChunk(level, chunkBox, dx, fullY, dz, fullTread);
                    if (step < 5) {
                        BlockState halfTread = (step % 2 == 0) ? cobbleSlabBot : pineSlabBot;
                        setIfInChunk(level, chunkBox, dx, fullY + 1, dz, halfTread);
                    }
                    for (int clearY = fullY + (step < 5 ? 2 : 1); clearY <= 3; clearY++) {
                        setIfInChunk(level, chunkBox, dx, clearY, dz, air);
                    }
                }
            }
        }
        // Connect north end of stairwell fence railings cleanly to two Amber-Pine Log posts at dz = 4
        setIfInChunk(level, chunkBox, -2, 1, 4, logY);
        setIfInChunk(level, chunkBox, 2, 1, 4, logY);

        // 5. Unlit Surface Ring of 8 Natural Mossy Cobblestone & Tuff Standing Stones (1x1x1 blocks, 0 bricks, 0 lanterns!)
        for (int[] st : STANDING_STONES) {
            int sx = st[0];
            int sz = st[1];
            int h = st[2];
            setIfInChunk(level, chunkBox, sx, 0, sz, tuff);
            for (int dy = 1; dy <= h; dy++) {
                BlockState body = (dy == h) ? tuff : (dy == 1 ? mossyCobble : ((dy & 1) == 0 ? tuff : mossyCobble));
                setIfInChunk(level, chunkBox, sx, dy, sz, body);
            }
            // Pure 1x1x1 natural Mossy Cobblestone shoulder block at the foot of each megalith
            int buttressX = sx + (sx >= 0 ? -1 : 1);
            setIfInChunk(level, chunkBox, buttressX, 0, sz, duff);
            setIfInChunk(level, chunkBox, buttressX, 1, sz, mossyCobble);
        }

        // 6. Four Corner 1x1 Amber-Resin Pines + Surface Amber Sundew Blooms
        for (int[] tp : CORNER_PINES) {
            placeCornerAmberPine(level, chunkBox, tp[0], tp[1], logY, leaves, duff);
        }
        int[][] sundewSpots = {
                {-8, -4}, {8, -4}, {-8, 4}, {8, 4},
                {-4, -8}, {4, -8}, {-5, 9}, {5, 9}
        };
        for (int[] sp : sundewSpots) {
            setIfInChunk(level, chunkBox, sp[0], 1, sp[1], sundewState);
        }

        // 7. Subterranean Apothecary Furnishings, Oasis Dew Basin, Indoor Amber Torches, Barrels, Potted Sundew & 2 Chests
        // Central steaming Oasis Dew Basin beneath the 5x5 skylight
        setIfInChunk(level, chunkBox, 0, -5, 0, basinState);

        // Indoor Amber Torch sconces (strictly subterranean dy <= -3, 0 surface lights!)
        int[][] vaultSconces = {
                {-3, -4}, {3, -4}, {-3, 4}, {3, 4},
                {-7, -2}, {-7, 2}, {7, -2}, {7, 2}
        };
        for (int[] sc : vaultSconces) {
            setIfInChunk(level, chunkBox, sc[0], -5, sc[1], fence);
            setIfInChunk(level, chunkBox, sc[0], -4, sc[1], torch);
        }

        // Amber-Pine Barrel racks & Apothecary benches with Potted Amber Sundew
        BlockState barrelSouth = configureBarrel(pineBarrel, Direction.SOUTH);
        BlockState barrelUp = configureBarrel(pineBarrel, Direction.UP);
        setIfInChunk(level, chunkBox, -2, -5, -4, barrelSouth);
        setIfInChunk(level, chunkBox, 2, -5, -4, barrelSouth);
        setIfInChunk(level, chunkBox, 0, -5, -4, pineSlabTop);
        setIfInChunk(level, chunkBox, 0, -4, -4, pottedSundew.defaultBlockState());

        // West Fossil-Amber Alcove furnishings
        setIfInChunk(level, chunkBox, -8, -5, -2, barrelUp);
        setIfInChunk(level, chunkBox, -8, -4, -2, barrelUp);
        setIfInChunk(level, chunkBox, -8, -5, 2, pineSlabTop);
        setIfInChunk(level, chunkBox, -8, -4, 2, pottedSundew.defaultBlockState());

        // East Herbalist Alcove furnishings
        setIfInChunk(level, chunkBox, 8, -5, -2, Blocks.BREWING_STAND.defaultBlockState());
        setIfInChunk(level, chunkBox, 8, -5, 2, barrelUp);
        setIfInChunk(level, chunkBox, 6, -5, -2, pineSlabTop);
        setIfInChunk(level, chunkBox, 6, -4, -2, pottedSundew.defaultBlockState());

        // 2 Amber-Pine Loot Chests (West & East Alcoves)
        placeLootChest(level, chunkBox, random, pineChest, getWestAlcoveChestPos(), Direction.EAST);
        placeLootChest(level, chunkBox, random, pineChest, getEastAlcoveChestPos(), Direction.WEST);

        // 8. Connect all Amber-Pine stairwell & interior fences cleanly!
        BoundingBox connectBox = new BoundingBox(
                Math.max(this.boundingBox.minX(), chunkBox.minX() - 1),
                this.boundingBox.minY(),
                Math.max(this.boundingBox.minZ(), chunkBox.minZ() - 1),
                Math.min(this.boundingBox.maxX(), chunkBox.maxX() + 1),
                this.boundingBox.maxY(),
                Math.min(this.boundingBox.maxZ(), chunkBox.maxZ() + 1)
        );
        FenceConnectionHelper.connectFencesInBox(level, connectBox);

        // 9. Spawn 1 peaceful Overgrowth Ovis (or Amber Weeping Stag) on the standing-stone glade above
        BlockPos grazerPos = new BlockPos(this.originX - 4, this.baseY + 1, this.originZ - 5);
        if (!this.spawnedGladeGrazer && chunkBox.isInside(grazerPos)) {
            this.spawnedGladeGrazer = true;
            spawnGladeGrazer(level, random, grazerPos);
        }
    }

    private void placeCornerAmberPine(
            WorldGenLevel level, BoundingBox chunkBox, int tx, int tz,
            BlockState logY, BlockState leaves, BlockState duff
    ) {
        setIfInChunk(level, chunkBox, tx, 0, tz, duff);
        for (int dy = 1; dy <= 8; dy++) {
            setIfInChunk(level, chunkBox, tx, dy, tz, logY);
        }
        for (int dy = 3; dy <= 9; dy++) {
            int rad = (dy == 4 || dy == 6) ? 2 : (dy <= 8 ? 1 : 0);
            for (int lx = -rad; lx <= rad; lx++) {
                for (int lz = -rad; lz <= rad; lz++) {
                    if (lx == 0 && lz == 0 && dy <= 8) {
                        continue;
                    }
                    if (rad == 2 && Math.abs(lx) == 2 && Math.abs(lz) == 2) {
                        continue;
                    }
                    setIfInChunk(level, chunkBox, tx + lx, dy, tz + lz, leaves);
                }
            }
        }
        setIfInChunk(level, chunkBox, tx, 10, tz, leaves);
    }

    private static BlockState configureLeaves(Block block) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, false);
        }
        if (st.hasProperty(LeavesBlock.DISTANCE)) {
            st = st.setValue(LeavesBlock.DISTANCE, 1);
        }
        return nonWaterlogged(st);
    }

    private void setIfInChunk(WorldGenLevel level, BoundingBox chunkBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (chunkBox.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }

    private void placeLootChest(
            WorldGenLevel level, BoundingBox chunkBox, RandomSource random,
            Block chestBlock, BlockPos pos, Direction facing
    ) {
        if (!chunkBox.isInside(pos)) {
            return;
        }
        BlockState chestState = chestBlock.defaultBlockState();
        if (chestState.hasProperty(ChestBlock.FACING)) {
            chestState = chestState.setValue(ChestBlock.FACING, facing);
        }
        chestState = nonWaterlogged(chestState);
        level.setBlock(pos, chestState, Block.UPDATE_CLIENTS);
        RandomizableContainer.setBlockEntityLootTable(level, random, pos, CHEST_LOOT);
    }

    private static BlockState bottomSlab(Block block) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(SlabBlock.TYPE)) {
            st = st.setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        }
        return nonWaterlogged(st);
    }

    private static BlockState topSlab(Block block) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(SlabBlock.TYPE)) {
            st = st.setValue(SlabBlock.TYPE, SlabType.TOP);
        }
        return nonWaterlogged(st);
    }

    private static BlockState configureBarrel(Block block, Direction facing) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BarrelBlock.FACING)) {
            st = st.setValue(BarrelBlock.FACING, facing);
        }
        return nonWaterlogged(st);
    }

    private static BlockState configureInfusedBasin(Block block) {
        BlockState st = block.defaultBlockState();
        Property<?> infused = st.getBlock().getStateDefinition().getProperty("infused");
        if (infused instanceof BooleanProperty bp) {
            st = st.setValue(bp, true);
        }
        return nonWaterlogged(st);
    }

    private static BlockState nonWaterlogged(BlockState state) {
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            return state.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return state;
    }

    private static Block resolveBlock(ResourceLocation id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }

    private static void spawnGladeGrazer(ServerLevelAccessor level, RandomSource random, BlockPos pos) {
        EntityType<?> primary = random.nextBoolean()
                ? BuiltInRegistries.ENTITY_TYPE.getOptional(OVERGROWTH_OVIS_ID).orElse(null)
                : BuiltInRegistries.ENTITY_TYPE.getOptional(AMBER_WEEPING_STAG_ID).orElse(null);
        if (primary == null) {
            primary = BuiltInRegistries.ENTITY_TYPE.getOptional(OVERGROWTH_OVIS_ID)
                    .orElseGet(() -> BuiltInRegistries.ENTITY_TYPE.getOptional(AMBER_WEEPING_STAG_ID).orElse(null));
        }
        if (primary == null) {
            return;
        }
        try {
            if (level.getLevel() == null) {
                return;
            }
            var entity = primary.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
            if (entity instanceof Mob mob) {
                if (mob instanceof AmberWeepingStagEntity stag) {
                    stag.setVariant(AmberStagVariant.AMBER);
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
