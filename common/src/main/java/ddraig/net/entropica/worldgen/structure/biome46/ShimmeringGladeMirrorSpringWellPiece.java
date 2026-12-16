package ddraig.net.entropica.worldgen.structure.biome46;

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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Biome #46 ({@code 4.46 Shimmering Glade}) Approved Structure D:
 * {@code Fata-Morgana Mirror-Spring Well & Sun-Dial Arch}
 * ({@code entropica:shimmering_glade_mirror_spring_well}):
 * <ul>
 *   <li>{@code 13x13x11} wayside landmark spanning a calm recessed {@code 5x5} regular clear
 *       {@code Blocks.WATER} mirror-well enclosed by a watertight {@code <= groundY} masonry and
 *       sparkling {@code Glass Sand} ({@code entropica:glass_sand}) collar so zero water spills.</li>
 *   <li>Well floor inlaid with {@code Blocks.GLOWSTONE} completely sealed beneath
 *       {@code Mirage Essence Glass} ({@code entropica:mirage_glass}) and {@code Overgrown Aureate Calcite}
 *       ({@code 0} outdoor lanterns anywhere!).</li>
 *   <li>Rimmed with {@code Shimmering Mirage Blossoms} ({@code entropica:shimmering_mirage_blossom})
 *       and {@code Sun-Dew Prism-Lilies} ({@code entropica:sun_dew_prism_lily}) on solid glade sod.</li>
 *   <li>Spanned by an {@code Overgrown Stone}, {@code Overgrown Aureate Calcite} / {@code Calcite},
 *       {@code Birch Log}, and {@code Aureate Pear Stairs/Slab} arch crowned at its apex by a
 *       {@code 3x3} open-center {@code Mirage Essence Glass} sun-dial oculus ring, with {@code 1}
 *       stocked loot {@code Chest} tucked into the stone arch pedestal.</li>
 *   <li>Strictly {@code 0} {@code essence_receptacle}, {@code 0} {@code materia_echo}, {@code 0} custom fluids,
 *       and {@code 0} outdoor lanterns.</li>
 * </ul>
 */
public class ShimmeringGladeMirrorSpringWellPiece extends StructurePiece {

    public static final String PIECE_ID = "shimmering_glade_mirror_spring_well_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = ShimmeringGladeMirrorSpringWellPiece::new;

    public static final ResourceKey<LootTable> LOOT_KEY = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/shimmering_glade_mirror_spring_well")
    );

    public static final ResourceKey<LootTable> SHIMMERING_GLADE_MIRROR_SPRING_WELL_LOOT = LOOT_KEY;

    private final int originX;
    private final int baseY;
    private final int originZ;

    public ShimmeringGladeMirrorSpringWellPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 6, baseY - 3, originZ - 6,
                originX + 6, baseY + 9, originZ + 6
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public ShimmeringGladeMirrorSpringWellPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 6);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 3);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 6);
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

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox writeBox = ShimmeringGladeGlassblowerPavilionPiece.intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState glowstone = Blocks.GLOWSTONE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState grassBlock = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState stoneSlabBottom = ShimmeringGladeGlassblowerPavilionPiece.configureSlab(Blocks.STONE_SLAB, SlabType.BOTTOM);

        BlockState birchLogY = ShimmeringGladeGlassblowerPavilionPiece.axisLog(Blocks.BIRCH_LOG, Direction.Axis.Y);

        BlockState overgrownStone = ShimmeringGladeGlassblowerPavilionPiece
                .resolveBlock("overgrown_stone", Blocks.MOSSY_COBBLESTONE).defaultBlockState();
        BlockState vitreousStone = ShimmeringGladeGlassblowerPavilionPiece
                .resolveBlock("vitreous_stone", Blocks.STONE).defaultBlockState();
        BlockState overgrownCalcite = ShimmeringGladeGlassblowerPavilionPiece
                .resolveBlock("overgrown_calcite", Blocks.CALCITE).defaultBlockState();
        BlockState overgrownAureateCalcite = ShimmeringGladeGlassblowerPavilionPiece
                .resolveBlock("overgrown_aureate_calcite", Blocks.CALCITE).defaultBlockState();
        BlockState vitaeMoss = ShimmeringGladeGlassblowerPavilionPiece
                .resolveBlock("vitae_moss", Blocks.MOSS_BLOCK).defaultBlockState();

        BlockState glassSand = ShimmeringGladeGlassblowerPavilionPiece
                .resolveBlock("glass_sand", Blocks.SAND).defaultBlockState();
        BlockState glassSandstone = ShimmeringGladeGlassblowerPavilionPiece
                .resolveBlock("glass_sandstone", Blocks.SANDSTONE).defaultBlockState();
        BlockState mirageGlass = ShimmeringGladeGlassblowerPavilionPiece
                .resolveBlock("mirage_glass", Blocks.TINTED_GLASS).defaultBlockState();

        Block pearStairs = ShimmeringGladeGlassblowerPavilionPiece
                .resolveBlock("aureate_pear_stairs", Blocks.BIRCH_STAIRS);
        Block pearSlab = ShimmeringGladeGlassblowerPavilionPiece
                .resolveBlock("aureate_pear_slab", Blocks.BIRCH_SLAB);
        BlockState pearSlabBottom = ShimmeringGladeGlassblowerPavilionPiece.configureSlab(pearSlab, SlabType.BOTTOM);

        BlockState mirageBlossom = ShimmeringGladeGlassblowerPavilionPiece
                .resolveBlock("shimmering_mirage_blossom", Blocks.OXEYE_DAISY).defaultBlockState();
        BlockState prismLily = ShimmeringGladeGlassblowerPavilionPiece
                .resolveBlock("sun_dew_prism_lily", Blocks.AZURE_BLUET).defaultBlockState();
        BlockState amberBlossom = ShimmeringGladeGlassblowerPavilionPiece
                .resolveBlock("amber_nectar_blossom", Blocks.DANDELION).defaultBlockState();

        // 1. Clear 13x13x11 air envelope, anchor deep terrain support, and build the watertight 5x5 Mirror-Well
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                if (Math.abs(dx) == 6 && Math.abs(dz) == 6) {
                    continue;
                }

                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                for (int dy = 1; dy <= 9; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }

                // Anchor foundation into any glade slope so the well collar and meadow apron never float
                ShimmeringGladeGlassblowerPavilionPiece.fillDownwardSupport(
                        level, writeBox, this.originX, this.baseY, this.originZ,
                        dx, -4, dz, overgrownStone);

                if (cheb <= 2) {
                    // Recessed 5x5 Mirror-Well Basin:
                    //   dy = -3: Glowstone prism nodes sealed inside Vitreous Crag-Stone & Overgrown Calcite
                    //   dy = -2: Mirage Essence Glass sealing all Glowstone nodes + Overgrown Aureate Calcite corners
                    //   dy = -1..0: Calm regular clear Blocks.WATER (<= baseY!)
                    boolean glowNode = (dx == 0 && dz == 0) || (Math.abs(dx) == 1 && Math.abs(dz) == 1);
                    boolean glassFloor = glowNode || (Math.abs(dx) + Math.abs(dz) <= 2);

                    setIfInChunk(level, writeBox, dx, -3, dz, glowNode ? glowstone : vitreousStone);
                    setIfInChunk(level, writeBox, dx, -2, dz, glassFloor ? mirageGlass : overgrownAureateCalcite);
                    setIfInChunk(level, writeBox, dx, -1, dz, water);
                    setIfInChunk(level, writeBox, dx, 0, dz, water);
                } else if (cheb == 3) {
                    // Watertight solid full-block collar at dy = -3..0 (0 gaps, solid Glass Sandstone under Glass Sand!)
                    setIfInChunk(level, writeBox, dx, -3, dz, vitreousStone);
                    setIfInChunk(level, writeBox, dx, -2, dz, overgrownStone);
                    setIfInChunk(level, writeBox, dx, -1, dz, glassSandstone);

                    boolean archFooting = (Math.abs(dx) == 3 && Math.abs(dz) <= 1);
                    boolean cornerCap = (Math.abs(dx) == 3 && Math.abs(dz) == 3);
                    if (archFooting) {
                        setIfInChunk(level, writeBox, dx, 0, dz, dz == 0 ? overgrownAureateCalcite : overgrownStone);
                    } else if (cornerCap) {
                        setIfInChunk(level, writeBox, dx, 0, dz, overgrownAureateCalcite);
                    } else {
                        setIfInChunk(level, writeBox, dx, 0, dz, glassSand);
                    }
                } else if (cheb == 4) {
                    setIfInChunk(level, writeBox, dx, -3, dz, overgrownStone);
                    setIfInChunk(level, writeBox, dx, -2, dz, overgrownStone);
                    setIfInChunk(level, writeBox, dx, -1, dz, glassSandstone);

                    boolean archButtress = (Math.abs(dx) == 4 && Math.abs(dz) <= 1);
                    boolean cardinalSandStep = (dx == 0 && Math.abs(dz) == 4);
                    if (archButtress) {
                        setIfInChunk(level, writeBox, dx, 0, dz, dz == 0 ? overgrownStone : overgrownCalcite);
                    } else if (cardinalSandStep) {
                        setIfInChunk(level, writeBox, dx, 0, dz, glassSand);
                    } else {
                        int mix = Math.floorMod(dx * 5 + dz * 9, 4);
                        BlockState apron = (mix == 0) ? overgrownAureateCalcite
                                : ((mix == 1) ? overgrownStone : ((mix == 2) ? vitaeMoss : grassBlock));
                        setIfInChunk(level, writeBox, dx, 0, dz, apron);
                    }
                } else {
                    setIfInChunk(level, writeBox, dx, -3, dz, overgrownStone);
                    setIfInChunk(level, writeBox, dx, -2, dz, overgrownStone);
                    setIfInChunk(level, writeBox, dx, -1, dz, overgrownStone);

                    int outerMix = Math.floorMod(dx * 7 + dz * 11, 4);
                    BlockState meadow = (outerMix <= 1) ? grassBlock : ((outerMix == 2) ? vitaeMoss : overgrownStone);
                    setIfInChunk(level, writeBox, dx, 0, dz, meadow);
                }
            }
        }

        // 2. Wayside Stone & Calcite Arch Pedestals, Twin Birch Log Columns, Aureate Pear Arch Shoulders
        //    & Apex 3x3 Open-Center Mirage Essence Glass Sun-Dial Oculus Ring (dx = -4..+4, dz = -1..+1, dy = 1..8)
        for (int side : new int[]{-1, 1}) {
            int colX = side * 3;
            int buttressX = side * 4;
            Direction inwardDir = (side < 0) ? Direction.EAST : Direction.WEST;
            Direction outwardDir = inwardDir.getOpposite();

            // Outer Overgrown Stone & Calcite buttress footing (dx = +-4)
            setIfInChunk(level, writeBox, buttressX, 1, 0, overgrownStone);
            setIfInChunk(level, writeBox, buttressX, 1, -1, stoneSlabBottom);
            setIfInChunk(level, writeBox, buttressX, 1, 1, stoneSlabBottom);
            setIfInChunk(level, writeBox, buttressX, 2, 0,
                    ShimmeringGladeGlassblowerPavilionPiece.configureStair(Blocks.STONE_STAIRS, inwardDir, Half.BOTTOM));

            // Inner stone & calcite column plinth (dx = +-3, dy = 1)
            setIfInChunk(level, writeBox, colX, 1, 0, overgrownAureateCalcite);
            setIfInChunk(level, writeBox, colX, 1, 1, calcite);
            if (side > 0) {
                setIfInChunk(level, writeBox, colX, 1, -1, overgrownStone);
            }

            // Vertical Birch Log arch pillar (dy = 2..4) & Overgrown Aureate Calcite impost capital (dy = 5)
            for (int dy = 2; dy <= 4; dy++) {
                setIfInChunk(level, writeBox, colX, dy, 0, birchLogY);
            }
            setIfInChunk(level, writeBox, colX, 5, 0, overgrownAureateCalcite);

            // Curving Aureate Pear Stairs & Slab arch shoulder (dx = +-3..+-2, dy = 6..7)
            int shoulderX = side * 2;
            setIfInChunk(level, writeBox, colX, 6, 0,
                    ShimmeringGladeGlassblowerPavilionPiece.configureStair(pearStairs, inwardDir, Half.BOTTOM));
            setIfInChunk(level, writeBox, shoulderX, 6, 0,
                    ShimmeringGladeGlassblowerPavilionPiece.configureStair(pearStairs, outwardDir, Half.TOP));
            setIfInChunk(level, writeBox, shoulderX, 7, 0,
                    ShimmeringGladeGlassblowerPavilionPiece.configureStair(pearStairs, inwardDir, Half.BOTTOM));
        }

        // Apex Circular 3x3 Open-Center Mirage Essence Glass Sun-Dial Oculus Ring (dx = -1..+1, dy = 6..8, dz = 0)
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 6; dy <= 8; dy++) {
                if (dx == 0 && dy == 7) {
                    // Open 1x1 sun-dial aperture at the center of the 3x3 Mirage Glass ring!
                    setIfInChunk(level, writeBox, dx, dy, 0, air);
                } else {
                    setIfInChunk(level, writeBox, dx, dy, 0, mirageGlass);
                }
            }
        }
        // Subtle Aureate Pear Slab sun-dial crest cap above the oculus keystone
        setIfInChunk(level, writeBox, 0, 9, 0, pearSlabBottom);

        // 3. Stocked Loot Chest Tucked Snugly into the West Stone Arch Pedestal (-3, 1, -1)
        placeLootChest(level, writeBox, random, Blocks.CHEST, -3, 1, -1, Direction.EAST, LOOT_KEY);

        // 4. Shimmering Mirage Blossoms & Sun-Dew Prism-Lilies Rimming the Mirror-Well (on guaranteed Grass Blocks!)
        placeRimFlora(level, writeBox, grassBlock, mirageBlossom, -2, -4);
        placeRimFlora(level, writeBox, grassBlock, prismLily, 2, -4);
        placeRimFlora(level, writeBox, grassBlock, prismLily, -2, 4);
        placeRimFlora(level, writeBox, grassBlock, mirageBlossom, 2, 4);
        placeRimFlora(level, writeBox, grassBlock, mirageBlossom, -4, -3);
        placeRimFlora(level, writeBox, grassBlock, prismLily, 4, -3);
        placeRimFlora(level, writeBox, grassBlock, amberBlossom, -4, 3);
        placeRimFlora(level, writeBox, grassBlock, prismLily, 4, 3);
        placeRimFlora(level, writeBox, grassBlock, mirageBlossom, 0, -5);
        placeRimFlora(level, writeBox, grassBlock, amberBlossom, 0, 5);
    }

    private void placeRimFlora(WorldGenLevel level, BoundingBox writeBox,
                               BlockState grassState, BlockState floraState, int dx, int dz) {
        setIfInChunk(level, writeBox, dx, 0, dz, grassState);
        setIfInChunk(level, writeBox, dx, 1, dz, floraState);
    }

    private void placeLootChest(WorldGenLevel level, BoundingBox writeBox, RandomSource random,
                                Block chestBlock, int dx, int dy, int dz,
                                Direction facing, ResourceKey<LootTable> lootTable) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (!writeBox.isInside(pos)) {
            return;
        }
        BlockState st = chestBlock.defaultBlockState();
        if (st.hasProperty(ChestBlock.FACING)) {
            st = st.setValue(ChestBlock.FACING, facing);
        }
        st = ShimmeringGladeGlassblowerPavilionPiece.nonWaterlogged(st);
        level.setBlock(pos, st, Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(pos) instanceof RandomizableContainer container) {
            container.setLootTable(lootTable, random.nextLong());
        } else {
            RandomizableContainer.setBlockEntityLootTable(level, random, pos, lootTable);
        }
    }

    private void setIfInChunk(WorldGenLevel level, BoundingBox writeBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (writeBox.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }
}
