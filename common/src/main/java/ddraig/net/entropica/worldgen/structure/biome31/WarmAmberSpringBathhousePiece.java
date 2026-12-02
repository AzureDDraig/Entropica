package ddraig.net.entropica.worldgen.structure.biome31;

import ddraig.net.entropica.Entropica;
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
 * Programmatic 3D generator for Biome #31 ({@code 3.31 Amber Pine-Vale}) Approved Structure B (1 of 2):
 * {@code Warm Amber-Spring Bathhouse & Covered Footbridge}
 * ({@code 26 x 20} orthogonal footprint: {@code dx = -13..+12, dy = -4..+11, dz = -10..+9}).
 *
 * <ul>
 *   <li>Steaming warm mineral spring channel ({@link Blocks#WATER} over glowing
 *       {@code entropica:vitae_spring_stone} &amp; {@link Blocks#TUFF} / {@link Blocks#MOSSY_COBBLESTONE}
 *       embankments) spanned by a straight {@code 90°} covered {@code Amber-Pine} footbridge with
 *       connected {@code amber_pine_fence} railings.</li>
 *   <li>Joined on the east side to a straight-framed {@code Amber-Resin Pine} timber bathhouse pavilion
 *       with terraced warm soaking pools, {@code amber_pine_slab} half-slab steps, steaming
 *       {@code entropica:oasis_dew_basin} centerpiece, {@code entropica:oasis_glass} &amp;
 *       {@code entropica:taiga_glass} skylight roof, indoor {@code entropica:amber_torch} lighting
 *       ({@code 0} outdoor lanterns!), {@code amber_pine_barrel} towel/herb storage, {@code 2}
 *       {@code entropica:amber_pine_chest} loot chests, potted {@code entropica:potted_amber_sundew},
 *       and {@code 1-2} peaceful {@code entropica:mud_lurker_salamander} residents.</li>
 * </ul>
 */
public class WarmAmberSpringBathhousePiece extends StructurePiece {

    private static final ResourceLocation AMBER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_pine_log");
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
    private static final ResourceLocation OASIS_DEW_BASIN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "oasis_dew_basin");
    private static final ResourceLocation OASIS_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "oasis_glass");
    private static final ResourceLocation TAIGA_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "taiga_glass");
    private static final ResourceLocation AMBER_TORCH_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_torch");

    private static final ResourceLocation AURORAL_LILY_PAD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "auroral_lily_pad");
    private static final ResourceLocation AMBER_SUNDEW_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_sundew");
    private static final ResourceLocation AMBER_NECTAR_BLOSSOM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_nectar_blossom");
    private static final ResourceLocation POTTED_AMBER_SUNDEW_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "potted_amber_sundew");
    private static final ResourceLocation MUD_LURKER_SALAMANDER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mud_lurker_salamander");

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/warm_amber_spring_bathhouse")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;
    private boolean spawnedSalamanders;

    public WarmAmberSpringBathhousePiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 13,
                baseY - 4,
                originZ - 10,
                originX + 12,
                baseY + 11,
                originZ + 9
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public WarmAmberSpringBathhousePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 13);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 4);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 10);
        this.spawnedSalamanders = tag.getBooleanOr("SpawnedSalamanders", false);
    }

    private static StructurePieceType resolvePieceType() {
        return BuiltInRegistries.STRUCTURE_PIECE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "warm_amber_spring_bathhouse_piece"))
                .orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putBoolean("SpawnedSalamanders", this.spawnedSalamanders);
    }

    public BlockPos getNorthChangingChestPos() {
        return new BlockPos(this.originX, this.baseY + 2, this.originZ - 7);
    }

    public BlockPos getSouthHerbalChestPos() {
        return new BlockPos(this.originX, this.baseY + 2, this.originZ + 6);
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
        Block pinePlanks = resolveBlock(AMBER_PINE_PLANKS_ID, Blocks.SPRUCE_PLANKS);
        Block pineSlab = resolveBlock(AMBER_PINE_SLAB_ID, Blocks.SPRUCE_SLAB);
        Block pineFence = resolveBlock(AMBER_PINE_FENCE_ID, Blocks.SPRUCE_FENCE);
        Block pineBarrel = resolveBlock(AMBER_PINE_BARREL_ID, Blocks.BARREL);
        Block pineChest = resolveBlock(AMBER_PINE_CHEST_ID, Blocks.CHEST);

        Block pineDuff = resolveBlock(RESINOUS_PINE_DUFF_ID, Blocks.PODZOL);
        Block springStone = resolveBlock(VITAE_SPRING_STONE_ID, Blocks.CALCITE);
        Block dewBasin = resolveBlock(OASIS_DEW_BASIN_ID, Blocks.CAULDRON);
        Block oasisGlass = resolveBlock(OASIS_GLASS_ID, Blocks.YELLOW_STAINED_GLASS);
        Block taigaGlass = resolveBlock(TAIGA_GLASS_ID, Blocks.CYAN_STAINED_GLASS);
        Block amberTorch = resolveBlock(AMBER_TORCH_ID, Blocks.TORCH);

        Block lilyPad = resolveBlock(AURORAL_LILY_PAD_ID, Blocks.LILY_PAD);
        Block sundew = resolveBlock(AMBER_SUNDEW_ID, Blocks.DANDELION);
        Block blossom = resolveBlock(AMBER_NECTAR_BLOSSOM_ID, Blocks.ORANGE_TULIP);
        Block pottedSundew = resolveBlock(POTTED_AMBER_SUNDEW_ID, Blocks.POTTED_DANDELION);

        BlockState logY = pineLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState logX = pineLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
        BlockState logZ = pineLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
        BlockState planks = pinePlanks.defaultBlockState();
        BlockState slabBot = configureSlab(pineSlab, SlabType.BOTTOM, false);
        BlockState slabTop = configureSlab(pineSlab, SlabType.TOP, false);
        BlockState slabSubmerged = configureSlab(pineSlab, SlabType.BOTTOM, true);
        BlockState fence = nonWaterlogged(pineFence.defaultBlockState());

        BlockState duff = pineDuff.defaultBlockState();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState vitae = springStone.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState oGlass = nonWaterlogged(oasisGlass.defaultBlockState());
        BlockState tGlass = nonWaterlogged(taigaGlass.defaultBlockState());
        BlockState torch = nonWaterlogged(amberTorch.defaultBlockState());
        BlockState basinState = configureInfusedBasin(dewBasin);
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Clear air envelope (dy = 1..11) + grounded deep foundation skirt (dy = -4..0) across 26 x 20 footprint
        for (int dx = -13; dx <= 12; dx++) {
            for (int dz = -10; dz <= 9; dz++) {
                for (int dy = 1; dy <= 11; dy++) {
                    setIfInChunk(level, chunkBox, dx, dy, dz, air);
                }
                boolean underCore = (dx >= -11 && dx <= 11 && dz >= -9 && dz <= 8);
                for (int dy = -4; dy <= -1; dy++) {
                    BlockState deep = underCore
                            ? (((dx + dy + dz) & 1) == 0 ? tuff : mossyCobble)
                            : stone;
                    setIfInChunk(level, chunkBox, dx, dy, dz, deep);
                }

                BlockState yardCap;
                if (dx >= -2 && dx <= 11 && dz >= -8 && dz <= 7) {
                    yardCap = ((dx + dz) & 1) == 0 ? tuff : mossyCobble;
                } else if (dx <= -11 && Math.abs(dz) <= 1) {
                    yardCap = ((dx + dz) & 1) == 0 ? cobble : tuff;
                } else {
                    yardCap = ((dx * 3 + dz) % 3 == 0) ? podzol : duff;
                }
                setIfInChunk(level, chunkBox, dx, 0, dz, yardCap);
            }
        }

        // 2. Steaming Warm Mineral Spring Channel on the West Side (dx = -11..-4 embankments, dx = -10..-5 water)
        for (int dz = -10; dz <= 9; dz++) {
            for (int dx = -11; dx <= -4; dx++) {
                boolean rimX = (dx == -11 || dx == -4);
                boolean rimZ = (dz == -10 || dz == 9);
                if (rimX || rimZ) {
                    BlockState embankment = ((dx + dz) & 1) == 0 ? tuff : mossyCobble;
                    setIfInChunk(level, chunkBox, dx, -1, dz, tuff);
                    setIfInChunk(level, chunkBox, dx, 0, dz, embankment);
                    // Natural boulder accents on outer channel shoulders away from the footbridge
                    if (Math.abs(dz) >= 5 && (dx == -11 || dx == -4) && ((dx + dz) % 3 == 0)) {
                        setIfInChunk(level, chunkBox, dx, 1, dz, mossyCobble);
                    }
                } else {
                    boolean deepThread = (dx == -8 || dx == -7) && dz >= -7 && dz <= 6;
                    BlockState bed = ((dx * 5 + dz) % 3 == 0) ? tuff : vitae;
                    if (deepThread) {
                        setIfInChunk(level, chunkBox, dx, -2, dz, vitae);
                        setIfInChunk(level, chunkBox, dx, -1, dz, water);
                    } else {
                        setIfInChunk(level, chunkBox, dx, -1, dz, bed);
                    }
                    setIfInChunk(level, chunkBox, dx, 0, dz, water);
                }
            }
        }

        // Floating Auroral Lily-Pads & warm bank Sundew / Nectar Blossoms (strictly 0 outdoor lanterns!)
        setIfInChunk(level, chunkBox, -8, 1, -6, nonWaterlogged(lilyPad.defaultBlockState()));
        setIfInChunk(level, chunkBox, -7, 1, 5, nonWaterlogged(lilyPad.defaultBlockState()));
        int[][] bankFlora = {{-12, -5}, {-12, 4}, {-3, -6}, {-3, 5}, {12, -4}, {12, 3}};
        for (int i = 0; i < bankFlora.length; i++) {
            BlockState fl = (i % 2 == 0) ? nonWaterlogged(sundew.defaultBlockState()) : nonWaterlogged(blossom.defaultBlockState());
            setIfInChunk(level, chunkBox, bankFlora[i][0], 1, bankFlora[i][1], fl);
        }

        // 3. Straight 90-Degree Covered Amber-Pine Footbridge (dx = -12..-2, dz = -2..+2)
        // Smooth 0.5-block half-slab approach step on the west bank (dx = -12, dy = 1, dz = -1..+1)
        for (int dz = -1; dz <= 1; dz++) {
            setIfInChunk(level, chunkBox, -12, 0, dz, mossyCobble);
            setIfInChunk(level, chunkBox, -12, 1, dz, slabBot);
            for (int dx = -11; dx <= -2; dx++) {
                setIfInChunk(level, chunkBox, dx, 1, dz, planks);
            }
        }

        // Bridge piers anchored down into the spring bed (dx = -11, -7, -3 along dz = -2, +2) + connected fence rails
        int[] bridgePierXs = {-11, -7, -3};
        for (int px : bridgePierXs) {
            for (int dy = -2; dy <= 4; dy++) {
                setIfInChunk(level, chunkBox, px, dy, -2, logY);
                setIfInChunk(level, chunkBox, px, dy, 2, logY);
            }
            for (int dz = -1; dz <= 1; dz++) {
                setIfInChunk(level, chunkBox, px, 4, dz, logZ);
            }
        }
        for (int dx = -11; dx <= -3; dx++) {
            if (dx != -11 && dx != -7 && dx != -3) {
                setIfInChunk(level, chunkBox, dx, 1, -2, planks);
                setIfInChunk(level, chunkBox, dx, 1, 2, planks);
                setIfInChunk(level, chunkBox, dx, 2, -2, fence);
                setIfInChunk(level, chunkBox, dx, 2, 2, fence);
            }
            setIfInChunk(level, chunkBox, dx, 4, -2, logX);
            setIfInChunk(level, chunkBox, dx, 4, 2, logX);
        }
        // Orthogonal stepped slab & plank covered bridge roof (dy = 5..6)
        for (int dx = -11; dx <= -3; dx++) {
            setIfInChunk(level, chunkBox, dx, 5, -3, slabBot);
            setIfInChunk(level, chunkBox, dx, 5, 3, slabBot);
            setIfInChunk(level, chunkBox, dx, 5, -2, planks);
            setIfInChunk(level, chunkBox, dx, 5, 2, planks);
            for (int dz = -1; dz <= 1; dz++) {
                setIfInChunk(level, chunkBox, dx, 6, dz, slabBot);
            }
        }

        // 4. East-Side Straight-Framed Amber-Resin Pine Bathhouse Pavilion (dx = -2..+11, dz = -8..+7)
        for (int dx = -2; dx <= 11; dx++) {
            for (int dz = -8; dz <= 7; dz++) {
                setIfInChunk(level, chunkBox, dx, 1, dz, planks);
            }
        }

        // Exterior plank walls (dy = 2..5)
        for (int dy = 2; dy <= 5; dy++) {
            for (int dx = -2; dx <= 11; dx++) {
                setIfInChunk(level, chunkBox, dx, dy, -8, planks);
                setIfInChunk(level, chunkBox, dx, dy, 7, planks);
            }
            for (int dz = -8; dz <= 7; dz++) {
                setIfInChunk(level, chunkBox, -2, dy, dz, planks);
                setIfInChunk(level, chunkBox, 11, dy, dz, planks);
            }
        }

        // Upright Amber-Pine Log frame columns (dy = 1..6) & horizontal ring beams (dy = 6)
        int[] colXs = {-2, 2, 7, 11};
        int[] colZs = {-8, -2, 2, 7};
        for (int cx : colXs) {
            for (int dy = 1; dy <= 6; dy++) {
                setIfInChunk(level, chunkBox, cx, dy, -8, logY);
                setIfInChunk(level, chunkBox, cx, dy, 7, logY);
            }
        }
        for (int cz : colZs) {
            for (int dy = 1; dy <= 6; dy++) {
                setIfInChunk(level, chunkBox, -2, dy, cz, logY);
                setIfInChunk(level, chunkBox, 11, dy, cz, logY);
            }
        }
        for (int dx = -2; dx <= 11; dx++) {
            setIfInChunk(level, chunkBox, dx, 6, -8, logX);
            setIfInChunk(level, chunkBox, dx, 6, 7, logX);
        }
        for (int dz = -7; dz <= 6; dz++) {
            setIfInChunk(level, chunkBox, -2, 6, dz, logZ);
            setIfInChunk(level, chunkBox, 11, 6, dz, logZ);
        }

        // Open straight bridge entrance (dx = -2, dz = -1..+1, dy = 2..4) + Oasis & Taiga Glass windows
        for (int dz = -1; dz <= 1; dz++) {
            for (int dy = 2; dy <= 4; dy++) {
                setIfInChunk(level, chunkBox, -2, dy, dz, air);
            }
        }
        for (int dy = 3; dy <= 4; dy++) {
            // West river-view windows
            setIfInChunk(level, chunkBox, -2, dy, -5, oGlass);
            setIfInChunk(level, chunkBox, -2, dy, -4, tGlass);
            setIfInChunk(level, chunkBox, -2, dy, 4, tGlass);
            setIfInChunk(level, chunkBox, -2, dy, 5, oGlass);
            // East pine-vale windows
            setIfInChunk(level, chunkBox, 11, dy, -5, tGlass);
            setIfInChunk(level, chunkBox, 11, dy, -4, oGlass);
            setIfInChunk(level, chunkBox, 11, dy, 0, oGlass);
            setIfInChunk(level, chunkBox, 11, dy, 4, oGlass);
            setIfInChunk(level, chunkBox, 11, dy, 5, tGlass);
            // North & South soaking-hall windows
            for (int wx : new int[]{0, 4, 5, 9}) {
                BlockState pane = (wx == 4 || wx == 5) ? oGlass : tGlass;
                setIfInChunk(level, chunkBox, wx, dy, -8, pane);
                setIfInChunk(level, chunkBox, wx, dy, 7, pane);
            }
        }

        // 5. Terraced Warm Soaking Pools & Central Oasis Dew Basin Promenade
        // Central stone promenade between pools (dx = 3..10, dz = -1..0, dy = 1)
        for (int dx = 3; dx <= 10; dx++) {
            for (int dz = -1; dz <= 0; dz++) {
                setIfInChunk(level, chunkBox, dx, 1, dz, (dx == 6 && dz == 0) ? vitae : tuff);
            }
        }
        // Steaming Oasis Dew Basin centerpiece on the central Vitae tile
        setIfInChunk(level, chunkBox, 6, 2, 0, basinState);

        // Upper Warm Soaking Pool (North-East bay: dx = 4..9, dz = -6..-2, water at dy = 1 over Vitae bed at dy = 0)
        for (int dx = 3; dx <= 10; dx++) {
            for (int dz = -7; dz <= -1; dz++) {
                boolean insideUpper = (dx >= 4 && dx <= 9 && dz >= -6 && dz <= -2);
                if (insideUpper) {
                    setIfInChunk(level, chunkBox, dx, 0, dz, ((dx + dz) % 4 == 0) ? tuff : vitae);
                    if (dx == 4 && dz >= -5 && dz <= -3) {
                        // Submerged half-slab wading bench step
                        setIfInChunk(level, chunkBox, dx, 1, dz, slabSubmerged);
                    } else {
                        setIfInChunk(level, chunkBox, dx, 1, dz, water);
                    }
                } else {
                    setIfInChunk(level, chunkBox, dx, 1, dz, tuff);
                }
            }
        }

        // Lower Terraced Soaking Pool (South-East bay: dx = 4..9, dz = 1..5, stepped 1 block lower to dy = 0!)
        for (int dx = 3; dx <= 10; dx++) {
            for (int dz = 1; dz <= 6; dz++) {
                boolean insideLower = (dx >= 4 && dx <= 9 && dz >= 1 && dz <= 5);
                if (insideLower) {
                    setIfInChunk(level, chunkBox, dx, -1, dz, ((dx + dz) % 4 == 0) ? tuff : vitae);
                    setIfInChunk(level, chunkBox, dx, 0, dz, water);
                    setIfInChunk(level, chunkBox, dx, 1, dz, air);
                } else {
                    setIfInChunk(level, chunkBox, dx, 0, dz, tuff);
                    if (dx == 3 && dz >= 2 && dz <= 4) {
                        // Smooth 0.5-block half-slab step down from dy = 1 walkway into lower dy = 0 soaking terrace
                        setIfInChunk(level, chunkBox, dx, 1, dz, slabBot);
                    } else {
                        setIfInChunk(level, chunkBox, dx, 1, dz, tuff);
                    }
                }
            }
        }

        // 6. Changing-Room Screens, Barrels, Potted Amber Sundew, Indoor Amber Torches & 2 Amber-Pine Loot Chests
        setIfInChunk(level, chunkBox, 2, 2, -7, logY);
        setIfInChunk(level, chunkBox, 2, 2, -3, logY);
        for (int dz = -6; dz <= -4; dz++) {
            setIfInChunk(level, chunkBox, 2, 2, dz, fence);
        }
        setIfInChunk(level, chunkBox, 2, 2, 2, logY);
        setIfInChunk(level, chunkBox, 2, 2, 6, logY);
        for (int dz = 3; dz <= 5; dz++) {
            setIfInChunk(level, chunkBox, 2, 2, dz, fence);
        }

        // Indoor Amber Torch lighting atop interior timber posts (strictly 0 outdoor lanterns/torches!)
        setIfInChunk(level, chunkBox, 2, 3, -3, torch);
        setIfInChunk(level, chunkBox, 2, 3, 2, torch);
        int[][] cornerSconces = {{-1, -6}, {-1, 5}, {10, -6}, {10, 5}};
        for (int[] sc : cornerSconces) {
            setIfInChunk(level, chunkBox, sc[0], 2, sc[1], fence);
            setIfInChunk(level, chunkBox, sc[0], 3, sc[1], fence);
            setIfInChunk(level, chunkBox, sc[0], 4, sc[1], torch);
        }

        // Amber-Pine Barrel towel & herb storage racks
        BlockState barrelUp = configureBarrel(pineBarrel, Direction.UP);
        BlockState barrelEast = configureBarrel(pineBarrel, Direction.EAST);
        setIfInChunk(level, chunkBox, -1, 2, -7, barrelEast);
        setIfInChunk(level, chunkBox, -1, 3, -7, barrelUp);
        setIfInChunk(level, chunkBox, -1, 2, 6, barrelEast);
        setIfInChunk(level, chunkBox, 10, 2, -7, barrelUp);
        setIfInChunk(level, chunkBox, 10, 2, 6, barrelUp);

        // Side tables with Potted Amber Sundew
        setIfInChunk(level, chunkBox, -1, 2, -4, slabTop);
        setIfInChunk(level, chunkBox, -1, 3, -4, pottedSundew.defaultBlockState());
        setIfInChunk(level, chunkBox, 10, 2, 0, slabTop);
        setIfInChunk(level, chunkBox, 10, 3, 0, pottedSundew.defaultBlockState());

        // 2 Amber-Pine Loot Chests
        placeLootChest(level, chunkBox, random, pineChest, getNorthChangingChestPos(), Direction.SOUTH);
        placeLootChest(level, chunkBox, random, pineChest, getSouthHerbalChestPos(), Direction.NORTH);

        // 7. Orthogonal Tiered Timber Roof & Framed Oasis + Taiga Glass Skylight (dy = 7..9)
        for (int dx = -3; dx <= 12; dx++) {
            for (int dz = -9; dz <= 8; dz++) {
                boolean eaveRim = (dx == -3 || dx == 12 || dz == -9 || dz == 8);
                if (eaveRim) {
                    setIfInChunk(level, chunkBox, dx, 7, dz, slabBot);
                } else if (dx <= -1 || dx >= 10 || dz <= -7 || dz >= 6) {
                    setIfInChunk(level, chunkBox, dx, 7, dz, planks);
                }
            }
        }
        for (int dx = -1; dx <= 10; dx++) {
            for (int dz = -7; dz <= 6; dz++) {
                boolean midRim = (dx == -1 || dx == 10 || dz == -7 || dz == 6);
                if (midRim) {
                    setIfInChunk(level, chunkBox, dx, 8, dz, slabBot);
                } else if (dx <= 0 || dx >= 9 || dz <= -6 || dz >= 5) {
                    setIfInChunk(level, chunkBox, dx, 8, dz, planks);
                }
            }
        }
        // Skylight monitor frame & Oasis + Taiga Glass skylight bay at dy = 9 (dx = 1..8, dz = -5..+4)
        for (int dx = 1; dx <= 8; dx++) {
            for (int dz = -5; dz <= 4; dz++) {
                boolean frameX = (dx == 1 || dx == 8);
                boolean frameZ = (dz == -5 || dz == 4);
                if (frameX && frameZ) {
                    setIfInChunk(level, chunkBox, dx, 9, dz, logY);
                } else if (frameX) {
                    setIfInChunk(level, chunkBox, dx, 9, dz, logZ);
                } else if (frameZ) {
                    setIfInChunk(level, chunkBox, dx, 9, dz, logX);
                } else {
                    boolean innerGolden = (dx >= 3 && dx <= 6 && dz >= -3 && dz <= 2);
                    setIfInChunk(level, chunkBox, dx, 9, dz, innerGolden ? oGlass : tGlass);
                }
            }
        }

        // 8. Connect all Amber-Pine bridge & bathhouse fences cleanly!
        BoundingBox connectBox = new BoundingBox(
                Math.max(this.boundingBox.minX(), chunkBox.minX() - 1),
                this.boundingBox.minY(),
                Math.max(this.boundingBox.minZ(), chunkBox.minZ() - 1),
                Math.min(this.boundingBox.maxX(), chunkBox.maxX() + 1),
                this.boundingBox.maxY(),
                Math.min(this.boundingBox.maxZ(), chunkBox.maxZ() + 1)
        );
        FenceConnectionHelper.connectFencesInBox(level, connectBox);

        // 9. Spawn 1-2 peaceful Mud-Lurker Salamanders in the warm soaking pool & spring channel
        BlockPos poolSalamanderPos = new BlockPos(this.originX + 6, this.baseY + 1, this.originZ - 4);
        if (!this.spawnedSalamanders && chunkBox.isInside(poolSalamanderPos)) {
            this.spawnedSalamanders = true;
            spawnSalamander(level, poolSalamanderPos);
            BlockPos channelSalamanderPos = new BlockPos(this.originX - 7, this.baseY, this.originZ + 3);
            if (chunkBox.isInside(channelSalamanderPos) && random.nextBoolean()) {
                spawnSalamander(level, channelSalamanderPos);
            }
        }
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

    private static BlockState configureSlab(Block block, SlabType type, boolean waterlogged) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(SlabBlock.TYPE)) {
            st = st.setValue(SlabBlock.TYPE, type);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, waterlogged);
        }
        return st;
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

    private static void spawnSalamander(ServerLevelAccessor level, BlockPos pos) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(MUD_LURKER_SALAMANDER_ID).orElse(null);
        if (type == null) {
            return;
        }
        try {
            if (level.getLevel() == null) {
                return;
            }
            var entity = type.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
            if (entity instanceof Mob mob) {
                mob.snapTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
                mob.setPersistenceRequired();
                level.addFreshEntityWithPassengers(mob);
            }
        } catch (Throwable ignored) {
            // Headless proxy WorldGenLevels do not back full ServerLevel entity instantiation
        }
    }
}
