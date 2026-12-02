package ddraig.net.entropica.worldgen.structure.biome30;

import ddraig.net.entropica.Entropica;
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
import net.minecraft.world.level.block.LadderBlock;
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
 * Programmatic 3D generator for Biome #30 ({@code 3.30 Mirage Peaks}) Approved Structure C (1 of 2):
 * {@code Summit Heliostat Lookout} ({@code 22 x 22} footprint: {@code dx = -11..+10, dy = -6..+20, dz = -11..+10}).
 *
 * <ul>
 *   <li>Pure {@code Mirage + Taiga} cold-alpine palette: {@code Diorite}, {@code Stone}, {@code Calcite},
 *       {@code Mirage Taiga-Slate} ({@code mirage_strata_stone} &amp; {@code mirage_strata_slab}),
 *       {@code Vitreous Crag-Stone}, {@code Silver-Pine} timber framing, and existing {@code entropica:mirage_glass}.</li>
 *   <li>{@code 0} Aegis blocks, {@code 0} outdoor lanterns, straight {@code 90°} framing, half-slab steps,
 *       and {@link FenceConnectionHelper} connected {@code Silver-Pine} fence railings.</li>
 *   <li>Central {@code 5x5} overhead {@code Mirage Glass} skylight canopy shades the upper gallery and
 *       lower study chamber ({@code 2} chests) to clear {@code Double Vision} naturally.</li>
 * </ul>
 */
public class SummitHeliostatLookoutPiece extends StructurePiece {

    private static final ResourceLocation SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_log");
    private static final ResourceLocation STRIPPED_SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "stripped_silver_pine_log");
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
    private static final ResourceLocation MIRAGE_GLASS_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mirage_glass_slab");
    private static final ResourceLocation POTTED_BLOSSOM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "potted_shimmering_mirage_blossom");
    private static final ResourceLocation MIRAGE_FATA_SPRITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mirage_fata_sprite");

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/summit_heliostat_lookout")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;
    private boolean spawnedSprite;

    public SummitHeliostatLookoutPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 11,
                baseY - 6,
                originZ - 11,
                originX + 10,
                baseY + 20,
                originZ + 10
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public SummitHeliostatLookoutPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 11);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 6);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 11);
        this.spawnedSprite = tag.getBooleanOr("SpawnedSprite", false);
    }

    private static StructurePieceType resolvePieceType() {
        if (ModStructures.SUMMIT_HELIOSTAT_LOOKOUT_PIECE.isPresent()) {
            return ModStructures.SUMMIT_HELIOSTAT_LOOKOUT_PIECE.get();
        }
        return BuiltInRegistries.STRUCTURE_PIECE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "summit_heliostat_lookout_piece"))
                .orElseThrow();
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OriginX", this.originX);
        tag.putInt("BaseY", this.baseY);
        tag.putInt("OriginZ", this.originZ);
        tag.putBoolean("SpawnedSprite", this.spawnedSprite);
    }

    public BlockPos getStudyChestPos() {
        return new BlockPos(this.originX - 4, this.baseY + 2, this.originZ - 4);
    }

    public BlockPos getGalleryChestPos() {
        return new BlockPos(this.originX + 4, this.baseY + 8, this.originZ - 4);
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
        Block strippedLog = resolveBlock(STRIPPED_SILVER_PINE_LOG_ID, Blocks.STRIPPED_SPRUCE_LOG);
        Block pinePlanks = resolveBlock(SILVER_PINE_PLANKS_ID, Blocks.SPRUCE_PLANKS);
        Block pineSlab = resolveBlock(SILVER_PINE_SLAB_ID, Blocks.SPRUCE_SLAB);
        Block pineFence = resolveBlock(SILVER_PINE_FENCE_ID, Blocks.SPRUCE_FENCE);
        Block strataStone = resolveBlock(MIRAGE_STRATA_STONE_ID, Blocks.DIORITE);
        Block strataSlab = resolveBlock(MIRAGE_STRATA_SLAB_ID, Blocks.DIORITE_SLAB);
        Block vitreousStone = resolveBlock(VITREOUS_STONE_ID, Blocks.CALCITE);
        Block mirageGlass = resolveBlock(MIRAGE_GLASS_ID, Blocks.TINTED_GLASS);
        Block mirageGlassSlab = resolveBlock(MIRAGE_GLASS_SLAB_ID, pineSlab);
        Block pottedBlossom = resolveBlock(POTTED_BLOSSOM_ID, Blocks.POTTED_AZURE_BLUET);

        BlockState logY = pineLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState logX = pineLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
        BlockState logZ = pineLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
        BlockState stripX = strippedLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
        BlockState stripZ = strippedLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
        BlockState planks = pinePlanks.defaultBlockState();
        BlockState pineSlabBot = bottomSlab(pineSlab);
        BlockState pineSlabTop = topSlab(pineSlab);
        BlockState strata = strataStone.defaultBlockState();
        BlockState strataSlabBot = bottomSlab(strataSlab);
        BlockState vitreous = vitreousStone.defaultBlockState();
        BlockState glass = mirageGlass.defaultBlockState();
        BlockState glassSlabBot = bottomSlab(mirageGlassSlab);
        BlockState fence = pineFence.defaultBlockState();
        BlockState diorite = Blocks.DIORITE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Clear upper air pocket & build solid cold-alpine stone plinth (-6..+1)
        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -9; dz <= 9; dz++) {
                int dist = Math.max(Math.abs(dx), Math.abs(dz));
                if (dist <= 8) {
                    for (int dy = 2; dy <= 19; dy++) {
                        setIfInChunk(level, chunkBox, dx, dy, dz, air);
                    }
                }
                if (dist <= 8) {
                    for (int dy = -6; dy <= 0; dy++) {
                        BlockState fnd = (dy == 0)
                                ? (dist >= 7 ? strata : (dist % 2 == 0 ? diorite : stone))
                                : (dy >= -2 ? diorite : stone);
                        setIfInChunk(level, chunkBox, dx, dy, dz, fnd);
                    }
                }
                // Raised main tower terrace at dy = 1 (-6..+6)
                if (dist <= 6) {
                    BlockState floor = (Math.abs(dx) <= 1 && Math.abs(dz) <= 1)
                            ? calcite
                            : (dist == 6 ? strata : planks);
                    setIfInChunk(level, chunkBox, dx, 1, dz, floor);
                }
            }
        }

        // 2. Stepped half-slab approach on south face (dz = 7..10, dx = -2..+2)
        for (int dx = -2; dx <= 2; dx++) {
            setIfInChunk(level, chunkBox, dx, 0, 9, diorite);
            setIfInChunk(level, chunkBox, dx, 0, 10, stone);
            setIfInChunk(level, chunkBox, dx, 0, 10, strataSlabBot);
            setIfInChunk(level, chunkBox, dx, 1, 7, strata);
            setIfInChunk(level, chunkBox, dx, 1, 8, strataSlabBot);
            for (int dy = -5; dy <= -1; dy++) {
                setIfInChunk(level, chunkBox, dx, dy, 9, stone);
                setIfInChunk(level, chunkBox, dx, dy, 10, stone);
            }
        }
        // Connected fence posts flanking the half-slab entry steps (0 outdoor lanterns!)
        for (int dz = 7; dz <= 9; dz++) {
            int fy = (dz == 7) ? 2 : 1;
            setIfInChunk(level, chunkBox, -2, fy, dz, fence);
            setIfInChunk(level, chunkBox, 2, fy, dz, fence);
        }

        // 3. Lower Sheltered Study Chamber (dy = 2..6, dx/dz = -5..+5)
        for (int dy = 2; dy <= 6; dy++) {
            for (int dx = -5; dx <= 5; dx++) {
                for (int dz = -5; dz <= 5; dz++) {
                    boolean corner = Math.abs(dx) == 5 && Math.abs(dz) == 5;
                    boolean wallX = Math.abs(dx) == 5;
                    boolean wallZ = Math.abs(dz) == 5;
                    if (corner) {
                        setIfInChunk(level, chunkBox, dx, dy, dz, logY);
                    } else if (wallX || wallZ) {
                        // South doorway opening (dz == 5, dx in -1..1, dy in 2..4)
                        if (dz == 5 && Math.abs(dx) <= 1 && dy <= 4) {
                            setIfInChunk(level, chunkBox, dx, dy, dz, air);
                        } else if (dy == 6) {
                            setIfInChunk(level, chunkBox, dx, dy, dz, wallZ ? logX : logZ);
                        } else if ((dy == 3 || dy == 4) && (Math.abs(dx) <= 1 || Math.abs(dz) <= 1)) {
                            // Mirage Glass study windows filtering mountain glare
                            setIfInChunk(level, chunkBox, dx, dy, dz, glass);
                        } else {
                            setIfInChunk(level, chunkBox, dx, dy, dz, dy == 2 ? strata : diorite);
                        }
                    }
                }
            }
        }

        // 4. Second-Level Lookout Gallery Deck (dy = 7) with open 3x3 central heliostat light shaft!
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                int dist = Math.max(Math.abs(dx), Math.abs(dz));
                if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
                    // Central vertical light shaft framed by Mirage Glass floor ring at radius 1 border
                    setIfInChunk(level, chunkBox, dx, 7, dz, air);
                } else if (dx == -4 && dz == 3) {
                    // Ladder hatch opening
                    setIfInChunk(level, chunkBox, dx, 7, dz, air);
                } else if (dist == 6) {
                    setIfInChunk(level, chunkBox, dx, 7, dz, (Math.abs(dx) == 6 && Math.abs(dz) == 6) ? logY : pineSlabTop);
                } else if (Math.abs(dx) == 2 && Math.abs(dz) <= 2 || Math.abs(dz) == 2 && Math.abs(dx) <= 2) {
                    setIfInChunk(level, chunkBox, dx, 7, dz, stripX);
                } else {
                    setIfInChunk(level, chunkBox, dx, 7, dz, planks);
                }
            }
        }

        // Interior ladder on north face of south-west pillar (x = -4, z = 4 -> ladder at (-4, dy, 3) facing NORTH against (-4, dy, 4))
        for (int dy = 2; dy <= 7; dy++) {
            setIfInChunk(level, chunkBox, -4, dy, 4, logY);
            BlockState ladder = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH);
            setIfInChunk(level, chunkBox, -4, dy, 3, ladder);
        }

        // 5. Gallery Connected Fence Balustrade (dy = 8 around perimeter dist == 6) & Corner Timber Posts (dy = 8..13)
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                boolean outerX = Math.abs(dx) == 6;
                boolean outerZ = Math.abs(dz) == 6;
                boolean corner = outerX && outerZ;
                if (corner) {
                    for (int dy = 8; dy <= 13; dy++) {
                        setIfInChunk(level, chunkBox, dx, dy, dz, logY);
                    }
                } else if (outerX || outerZ) {
                    setIfInChunk(level, chunkBox, dx, 8, dz, fence);
                }
            }
        }
        // Fence curb around the central 3x3 heliostat light well on the gallery floor (dy = 8, dist == 2, open on south dx == 0)
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) == 2 && !(dz == 2 && dx == 0)) {
                    setIfInChunk(level, chunkBox, dx, 8, dz, fence);
                }
            }
        }

        // 6. Straight 90-degree Roof Eaves & Full Overhead Mirage Glass Skylight Canopy (dy = 13..16)
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                int dist = Math.max(Math.abs(dx), Math.abs(dz));
                if (dist == 7) {
                    setIfInChunk(level, chunkBox, dx, 13, dz, pineSlabBot);
                } else if (dist == 6) {
                    setIfInChunk(level, chunkBox, dx, 13, dz, Math.abs(dz) == 6 ? logX : logZ);
                    setIfInChunk(level, chunkBox, dx, 14, dz, strataSlabBot);
                } else if (dist == 5) {
                    setIfInChunk(level, chunkBox, dx, 14, dz, planks);
                } else if (dist == 4) {
                    setIfInChunk(level, chunkBox, dx, 14, dz, Math.abs(dz) == 4 ? stripX : stripZ);
                    setIfInChunk(level, chunkBox, dx, 15, dz, pineSlabBot);
                } else {
                    // Wide 7x7 Mirage Glass skylight dome (dist <= 3) casting glare-clearing shade across the entire lookout!
                    setIfInChunk(level, chunkBox, dx, 15, dz, glass);
                    if (dist <= 1) {
                        setIfInChunk(level, chunkBox, dx, 16, dz, glassSlabBot);
                    }
                }
            }
        }

        // Central Vitreous & Calcite heliostat sun-pedestal on the ground floor directly under the skylight shaft
        setIfInChunk(level, chunkBox, 0, 2, 0, calcite);
        setIfInChunk(level, chunkBox, 0, 3, 0, vitreous);
        setIfInChunk(level, chunkBox, 0, 4, 0, glass);

        // Study & Gallery furnishings (0 outdoor lanterns! Natural Blossom floral glow inside!)
        setIfInChunk(level, chunkBox, 4, 2, -4, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        setIfInChunk(level, chunkBox, 4, 2, -3, pineSlabTop);
        setIfInChunk(level, chunkBox, 4, 3, -3, pottedBlossom.defaultBlockState());
        setIfInChunk(level, chunkBox, -4, 8, -4, pineSlabTop);
        setIfInChunk(level, chunkBox, -4, 9, -4, pottedBlossom.defaultBlockState());

        // 7. Place 2 Loot Chests (Ground Study + Upper Gallery)
        placeLootChest(level, chunkBox, random, getStudyChestPos(), Direction.SOUTH);
        placeLootChest(level, chunkBox, random, getGalleryChestPos(), Direction.SOUTH);

        // 8. Connect all Silver-Pine fences cleanly across the chunk box
        BoundingBox connectBox = new BoundingBox(
                Math.max(this.boundingBox.minX(), chunkBox.minX() - 1),
                this.boundingBox.minY(),
                Math.max(this.boundingBox.minZ(), chunkBox.minZ() - 1),
                Math.min(this.boundingBox.maxX(), chunkBox.maxX() + 1),
                this.boundingBox.maxY(),
                Math.min(this.boundingBox.maxZ(), chunkBox.maxZ() + 1)
        );
        FenceConnectionHelper.connectFencesInBox(level, connectBox);

        // 9. Spawn 1 peaceful Mirage Fata-Sprite inside the skylight gallery
        BlockPos spritePos = new BlockPos(this.originX, this.baseY + 9, this.originZ + 3);
        if (!this.spawnedSprite && chunkBox.isInside(spritePos)) {
            this.spawnedSprite = true;
            spawnMob(level, spritePos, MIRAGE_FATA_SPRITE_ID);
        }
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

    private static void spawnMob(ServerLevelAccessor level, BlockPos pos, ResourceLocation id) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
        if (type == null) {
            return;
        }
        try {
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
