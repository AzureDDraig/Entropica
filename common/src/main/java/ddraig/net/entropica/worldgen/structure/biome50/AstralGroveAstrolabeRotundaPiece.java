package ddraig.net.entropica.worldgen.structure.biome50;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.astral.Constellation;
import ddraig.net.entropica.astral.ModConstellations;
import ddraig.net.entropica.block.AstralMirrorBlock;
import ddraig.net.entropica.block.AttunedDisplayVitrineBlock;
import ddraig.net.entropica.block.biome50.StarDewCondenserBlock;
import ddraig.net.entropica.block.entity.AttunedDisplayVitrineBlockEntity;
import ddraig.net.entropica.block.entity.StarDewCondenserBlockEntity;
import ddraig.net.entropica.item.CompletedStarChartItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

import java.util.ArrayList;
import java.util.List;

/**
 * Biome #50 ({@code 4.50 Astral Grove}) Approved Structure A Piece:
 * {@code Star-Gazer's Astrolabe Rotunda} ({@code 13x12x13}).
 * <ul>
 *   <li>Open-oculus {@code Astral Marble} &amp; {@code L1 Astral Wood} stargazing rotunda grounded on a
 *       deep {@code Astral Marble Bricks} plinth ({@code 0} {@code Essence Receptacles}, {@code 0}
 *       {@code Materia-Echo} wood, {@code 0} outdoor hanging lanterns).</li>
 *   <li>Houses an exact {@code 3x3} connected {@code Astral Mirror} ({@code NORTH/SOUTH/EAST/WEST} connected!)
 *       directly beneath the open sky oculus, a {@code Stationary Brass Telescope}, a charged
 *       {@code Star-Dew Condenser}, {@code 2} {@code Attuned Display Vitrines} displaying random-constellation
 *       {@code Completed Star Charts} (or a random {@code Celestial Journal}), and {@code 2} {@code Astral Wood Chests}
 *       stocked with random-constellation {@code Completed Star Charts} + a random {@code Celestial Journal} ({@code Vol. 1–13}).</li>
 * </ul>
 */
public class AstralGroveAstrolabeRotundaPiece extends StructurePiece {

    public static final String PIECE_ID = "astral_grove_astrolabe_rotunda_piece";
    private static final StructurePieceType FALLBACK_PIECE_TYPE = AstralGroveAstrolabeRotundaPiece::new;

    private final int originX;
    private final int baseY;
    private final int originZ;

    public AstralGroveAstrolabeRotundaPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 6, baseY - 4, originZ - 6,
                originX + 6, baseY + 9, originZ + 6
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public AstralGroveAstrolabeRotundaPiece(StructurePieceSerializationContext ctx, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OX", this.boundingBox.minX() + 6);
        this.baseY = tag.getIntOr("BY", this.boundingBox.minY() + 4);
        this.originZ = tag.getIntOr("OZ", this.boundingBox.minZ() + 6);
    }

    private static StructurePieceType resolvePieceType() {
        return BuiltInRegistries.STRUCTURE_PIECE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, PIECE_ID))
                .orElse(FALLBACK_PIECE_TYPE);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag tag) {
        tag.putInt("OX", this.originX);
        tag.putInt("BY", this.baseY);
        tag.putInt("OZ", this.originZ);
    }

    static Block resolveBlock(String path, Block fallback) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path);
        return BuiltInRegistries.BLOCK.getOptional(id).filter(b -> b != Blocks.AIR).orElse(fallback);
    }

    static Item resolveItem(String path, Item fallback) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path);
        return BuiltInRegistries.ITEM.getOptional(id).filter(i -> i != Items.AIR).orElse(fallback);
    }

    public static ItemStack createRandomCompletedStarChart(RandomSource random) {
        Item chartItem = resolveItem("star_chart_completed", Items.PAPER);
        List<Constellation> all = new ArrayList<>(ModConstellations.getAllConstellations());
        if (all.isEmpty()) {
            return new ItemStack(chartItem);
        }
        Constellation chosen = all.get(random.nextInt(all.size()));
        return CompletedStarChartItem.createFor(chartItem, chosen);
    }

    public static ItemStack createRandomCelestialJournal(RandomSource random) {
        int vol = 1 + random.nextInt(13); // Volumes 1..13
        Item journal = resolveItem("celestial_journal_vol" + vol, Items.BOOK);
        return new ItemStack(journal);
    }

    private static void setIfInBox(WorldGenLevel level, BoundingBox box, BlockPos pos, BlockState state) {
        if (box.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        Block marble = resolveBlock("astral_marble", Blocks.CALCITE);
        Block marbleBricks = resolveBlock("astral_marble_bricks", Blocks.QUARTZ_BRICKS);
        Block chiseledMarble = resolveBlock("chiseled_astral_marble", Blocks.CHISELED_QUARTZ_BLOCK);
        Block runedMarble = resolveBlock("runed_astral_marble", Blocks.CALCITE);
        Block mirrorBlock = resolveBlock("astral_mirror", Blocks.TINTED_GLASS);
        Block astralLog = resolveBlock("astral_wood_log", Blocks.DARK_OAK_LOG);
        Block astralPlanks = resolveBlock("astral_wood_planks", Blocks.SPRUCE_PLANKS);
        Block astralSlab = resolveBlock("astral_wood_slab", Blocks.SPRUCE_SLAB);
        Block astralStairs = resolveBlock("astral_wood_stairs", Blocks.SPRUCE_STAIRS);
        Block astralFence = resolveBlock("astral_wood_fence", Blocks.SPRUCE_FENCE);
        Block astralChest = resolveBlock("astral_wood_chest", Blocks.CHEST);
        Block vitrineBlock = resolveBlock("attuned_display_vitrine", Blocks.CHISELED_QUARTZ_BLOCK);
        Block telescopeBlock = resolveBlock("stationary_brass_telescope", Blocks.LECTERN);
        Block condenserBlock = resolveBlock("star_dew_condenser", Blocks.BREWING_STAND);
        Block auroralMoss = resolveBlock("auroral_feather_moss", Blocks.MOSS_BLOCK);
        Block stardustCrystal = resolveBlock("stardust_crystal_block", Blocks.AMETHYST_BLOCK);

        BlockState logY = astralLog.defaultBlockState();
        if (logY.hasProperty(RotatedPillarBlock.AXIS)) {
            logY = logY.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        }

        // 1. Clear interior & above-oculus sky volume + anchor circular rotunda foundation (-4..0)
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 6.2D) {
                    continue;
                }
                for (int dy = 1; dy <= 9; dy++) {
                    setIfInBox(level, chunkBox, new BlockPos(originX + dx, baseY + dy, originZ + dz), Blocks.AIR.defaultBlockState());
                }
                if (d <= 5.4D) {
                    for (int dy = -4; dy <= -1; dy++) {
                        setIfInBox(level, chunkBox, new BlockPos(originX + dx, baseY + dy, originZ + dz), marbleBricks.defaultBlockState());
                    }
                    // Main rotunda floor at dy = 0
                    BlockState floorState;
                    if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
                        // Exact 3x3 connected Astral Mirror embedded directly beneath the open oculus!
                        floorState = mirrorBlock.defaultBlockState();
                        if (floorState.hasProperty(AstralMirrorBlock.NORTH)) {
                            floorState = floorState
                                    .setValue(AstralMirrorBlock.UP, false)
                                    .setValue(AstralMirrorBlock.DOWN, false)
                                    .setValue(AstralMirrorBlock.NORTH, dz > -1)
                                    .setValue(AstralMirrorBlock.SOUTH, dz < 1)
                                    .setValue(AstralMirrorBlock.WEST, dx > -1)
                                    .setValue(AstralMirrorBlock.EAST, dx < 1);
                        }
                        // Solid Chiseled Astral Marble bed underneath the 3x3 mirror
                        setIfInBox(level, chunkBox, new BlockPos(originX + dx, baseY - 1, originZ + dz), chiseledMarble.defaultBlockState());
                    } else if (Math.abs(dx) <= 2 && Math.abs(dz) <= 2) {
                        floorState = runedMarble.defaultBlockState();
                    } else if ((dx + dz) % 2 == 0) {
                        floorState = marble.defaultBlockState();
                    } else {
                        floorState = astralPlanks.defaultBlockState();
                    }
                    setIfInBox(level, chunkBox, new BlockPos(originX + dx, baseY, originZ + dz), floorState);
                } else {
                    // Mossy outer garden apron around the rotunda
                    setIfInBox(level, chunkBox, new BlockPos(originX + dx, baseY - 1, originZ + dz), auroralMoss.defaultBlockState());
                }
            }
        }

        // 2. Entry steps on the South (+Z) facade
        for (int sx = -1; sx <= 1; sx++) {
            BlockState stepStair = astralStairs.defaultBlockState();
            if (stepStair.hasProperty(StairBlock.FACING)) {
                stepStair = stepStair.setValue(StairBlock.FACING, Direction.NORTH).setValue(StairBlock.HALF, Half.BOTTOM);
            }
            setIfInBox(level, chunkBox, new BlockPos(originX + sx, baseY, originZ + 6), stepStair);
            for (int fy = -4; fy <= -1; fy++) {
                setIfInBox(level, chunkBox, new BlockPos(originX + sx, baseY + fy, originZ + 6), marbleBricks.defaultBlockState());
            }
        }

        // 3. 8 Octagonal L1 Astral Wood & Chiseled Astral Marble Columns + Balustrades
        int[][] pillars = {
                {-5, -2}, {-2, -5}, {2, -5}, {5, -2},
                {5, 2}, {2, 5}, {-2, 5}, {-5, 2}
        };
        for (int[] p : pillars) {
            int px = originX + p[0];
            int pz = originZ + p[1];
            setIfInBox(level, chunkBox, new BlockPos(px, baseY + 1, pz), chiseledMarble.defaultBlockState());
            for (int dy = 2; dy <= 4; dy++) {
                setIfInBox(level, chunkBox, new BlockPos(px, baseY + dy, pz), logY);
            }
            setIfInBox(level, chunkBox, new BlockPos(px, baseY + 5, pz), chiseledMarble.defaultBlockState());
        }

        // Low marble & fence balustrade between columns (leaving 4 cardinal archways open!)
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                double d = Math.hypot(dx, dz);
                boolean cardinalDoor = (Math.abs(dx) <= 1 && Math.abs(dz) >= 4) || (Math.abs(dz) <= 1 && Math.abs(dx) >= 4);
                if (!cardinalDoor && d >= 4.6D && d <= 5.4D) {
                    BlockPos wallBase = new BlockPos(originX + dx, baseY + 1, originZ + dz);
                    if (chunkBox.isInside(wallBase) && level.getBlockState(wallBase).isAir()) {
                        setIfInBox(level, chunkBox, wallBase, marbleBricks.defaultBlockState());
                        setIfInBox(level, chunkBox, wallBase.above(), astralFence.defaultBlockState());
                    }
                }
            }
        }

        // 4. Open-Oculus Domed Astral Wood & Astral Marble Roof (leaving a clean 3x3 open sky oculus over the 3x3 Astral Mirror!)
        BlockState bottomSlab = astralSlab.defaultBlockState();
        if (bottomSlab.hasProperty(SlabBlock.TYPE)) {
            bottomSlab = bottomSlab.setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        }
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                double d = Math.hypot(dx, dz);
                if (d >= 3.8D && d <= 5.5D) {
                    setIfInBox(level, chunkBox, new BlockPos(originX + dx, baseY + 5, originZ + dz),
                            d >= 4.8D ? marbleBricks.defaultBlockState() : astralPlanks.defaultBlockState());
                }
                if (d >= 2.2D && d <= 4.1D) {
                    BlockState ring6 = (d <= 2.7D) ? runedMarble.defaultBlockState() : bottomSlab;
                    setIfInBox(level, chunkBox, new BlockPos(originX + dx, baseY + 6, originZ + dz), ring6);
                }
            }
        }
        // 4 small Stardust Crystal corner finials atop the oculus rim (dy = 7) — zero outdoor hanging lanterns!
        for (int[] fin : new int[][]{{-2, -2}, {2, -2}, {-2, 2}, {2, 2}}) {
            setIfInBox(level, chunkBox, new BlockPos(originX + fin[0], baseY + 7, originZ + fin[1]), stardustCrystal.defaultBlockState());
        }

        // 5. Furnishings: Stationary Brass Telescope, Charged Star-Dew Condenser, 2 Attuned Display Vitrines w/ Completed Star Charts, & 2 Astral Wood Chests!
        BlockPos telescopePos = new BlockPos(originX, baseY + 1, originZ - 3);
        BlockState teleState = telescopeBlock.defaultBlockState();
        if (teleState.hasProperty(HorizontalDirectionalBlock.FACING)) {
            teleState = teleState.setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH);
        }
        setIfInBox(level, chunkBox, telescopePos, teleState);

        // Charged I2 Star-Dew Condenser at (+3, +1, 0)
        BlockPos condenserPos = new BlockPos(originX + 3, baseY + 1, originZ);
        BlockState condState = condenserBlock.defaultBlockState();
        if (condState.hasProperty(StarDewCondenserBlock.CHARGE_LEVEL)) {
            condState = condState.setValue(StarDewCondenserBlock.CHARGE_LEVEL, 3);
        }
        setIfInBox(level, chunkBox, condenserPos, condState);
        if (chunkBox.isInside(condenserPos) && level.getBlockEntity(condenserPos) instanceof StarDewCondenserBlockEntity condBe) {
            condBe.setStoredMateria(140);
        }

        // 2 Attuned Display Vitrines at (-3, +1, -2) and (+3, +1, -2):
        // Vitrine 1 ALWAYS displays a Completed Star Chart with a randomly chosen Constellation!
        // Vitrine 2 displays a second random-constellation Completed Star Chart (60%) or a random Celestial Journal (40%)!
        BlockPos vitrinePosA = new BlockPos(originX - 3, baseY + 1, originZ - 2);
        BlockPos vitrinePosB = new BlockPos(originX + 3, baseY + 1, originZ - 2);
        BlockState vitState = vitrineBlock.defaultBlockState();
        if (vitState.hasProperty(AttunedDisplayVitrineBlock.LIT)) {
            vitState = vitState.setValue(AttunedDisplayVitrineBlock.LIT, true);
        }
        setIfInBox(level, chunkBox, vitrinePosA, vitState);
        if (chunkBox.isInside(vitrinePosA) && level.getBlockEntity(vitrinePosA) instanceof AttunedDisplayVitrineBlockEntity vitA) {
            vitA.setDisplayedItem(createRandomCompletedStarChart(random));
        }

        setIfInBox(level, chunkBox, vitrinePosB, vitState);
        if (chunkBox.isInside(vitrinePosB) && level.getBlockEntity(vitrinePosB) instanceof AttunedDisplayVitrineBlockEntity vitB) {
            ItemStack dispB = (random.nextInt(100) < 60)
                    ? createRandomCompletedStarChart(random)
                    : createRandomCelestialJournal(random);
            vitB.setDisplayedItem(dispB);
        }

        // 2 Astral Wood Chests at (-3, +1, +2) and (+3, +1, +2) stocked with random Completed Star Charts + random Celestial Journal + Astral supplies!
        placeAndStockRotundaChest(level, chunkBox, new BlockPos(originX - 3, baseY + 1, originZ + 2),
                astralChest, Direction.EAST, random, true);
        placeAndStockRotundaChest(level, chunkBox, new BlockPos(originX + 3, baseY + 1, originZ + 2),
                astralChest, Direction.WEST, random, false);
    }

    private static void placeAndStockRotundaChest(WorldGenLevel level, BoundingBox chunkBox, BlockPos pos,
                                                  Block chestBlock, Direction facing, RandomSource random, boolean primary) {
        if (!chunkBox.isInside(pos)) {
            return;
        }
        BlockState st = chestBlock.defaultBlockState();
        if (st.hasProperty(ChestBlock.FACING)) {
            st = st.setValue(ChestBlock.FACING, facing);
        }
        level.setBlock(pos, st, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        if (level.getBlockEntity(pos) instanceof Container container) {
            // Guaranteed Completed Star Chart with a randomly chosen Constellation!
            container.setItem(13, createRandomCompletedStarChart(random));
            if (primary || random.nextBoolean()) {
                container.setItem(11, createRandomCompletedStarChart(random));
            }
            // Random Celestial Journal (Vol. 1..13) — guaranteed in primary chest, 55% in secondary chest!
            if (primary || random.nextInt(100) < 55) {
                container.setItem(15, createRandomCelestialJournal(random));
            }
            container.setItem(4, new ItemStack(resolveItem("stardust_fragment", Items.AMETHYST_SHARD), 3 + random.nextInt(4)));
            container.setItem(22, new ItemStack(resolveItem("starlight_draught_ampoule", Items.POTION), 1 + random.nextInt(2)));
            if (primary) {
                container.setItem(10, new ItemStack(resolveItem("star_moss_astrolabe_charm", Items.COMPASS), 1));
            } else {
                container.setItem(10, new ItemStack(resolveItem("mirage_dust", Items.GLOWSTONE_DUST), 2 + random.nextInt(3)));
            }
        }
    }
}
