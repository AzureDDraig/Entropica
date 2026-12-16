package ddraig.net.entropica.worldgen.structure.biome46;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.biome46.MirageSunCatcherBlock;
import ddraig.net.entropica.block.entity.MirageSunCatcherBlockEntity;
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
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Biome #46 ({@code 4.46 Shimmering Glade}) Approved Combined Landmark (Option B + C Cellar):
 * {@code Glade Glassblower's Pavilion & Birch-Root Prism Cellar}
 * ({@code entropica:shimmering_glade_glassblower_pavilion}):
 * <ul>
 *   <li>{@code 16x15} sunlit artisan pavilion anchored on a deep {@code Overgrown Stone}, {@code Stone},
 *       and {@code Vitreous Crag-Stone} ({@code entropica:vitreous_stone}) foundation so it never floats.</li>
 *   <li>Above-ground cottage ({@code Structure B}) built of {@code Overgrown Stone} lower walls,
 *       {@code Birch Log} frame pillars, {@code Aureate Pear} gables &amp; overhanging eaves, and a
 *       vaulted {@code Mirage Essence Glass} ({@code entropica:mirage_glass}) central skylight roof.</li>
 *   <li>Ground-floor workshop featuring a stone &amp; {@code Glass Sandstone} glassblowing hearth and chimney
 *       ({@code Blast Furnace} + {@code Furnace}, stacked {@code Glass Sand} &amp; {@code Mirage Glass}),
 *       {@code Amber Nectar} bottling counter ({@code Brewing Stand}, {@code Crafting Table},
 *       {@code Aureate Pear Barrels}, indoor {@code Mirage Sun-Catcher} display block, indoor
 *       {@code Mirage Prism Lanterns}, potted {@code Sun-Dew Prism-Lily}), and {@code 1} ground-floor loot chest.</li>
 *   <li>Flush {@code 2x2} central {@code Mirage Essence Glass} floor window beaming natural sunlight
 *       straight into the cellar below alongside an indoor stone half-slab stairwell descending {@code 6}
 *       blocks underground ({@code baseY - 6}) into a dry, sealed {@code 11x11} {@code Birch-Root & Prism Cellar}
 *       ({@code Structure C}) with vaulted {@code Vitreous Crag-Stone}, {@code Overgrown Calcite},
 *       {@code Overgrown Aureate Calcite}, {@code Birch Log} ceiling ribs, {@code Hanging Roots},
 *       {@code 2} {@code Glowberry Vines}, {@code Aureate Pear Barrels}, {@code Cartography Table} optical
 *       study desk, indoor {@code Mirage Prism Lanterns}, and {@code 2} cellar loot chests.</li>
 *   <li>Strictly {@code 0} {@code essence_receptacle}, {@code 0} {@code materia_echo}, and {@code 0} outdoor lanterns.</li>
 * </ul>
 */
public class ShimmeringGladeGlassblowerPavilionPiece extends StructurePiece {

    public static final String PIECE_ID = "shimmering_glade_glassblower_pavilion_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = ShimmeringGladeGlassblowerPavilionPiece::new;

    public static final ResourceKey<LootTable> LOOT_KEY = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/shimmering_glade_glassblower_pavilion")
    );

    public static final ResourceKey<LootTable> SHIMMERING_GLADE_GLASSBLOWER_PAVILION_LOOT = LOOT_KEY;

    private final int originX;
    private final int baseY;
    private final int originZ;

    public ShimmeringGladeGlassblowerPavilionPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 8, baseY - 8, originZ - 7,
                originX + 7, baseY + 11, originZ + 7
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public ShimmeringGladeGlassblowerPavilionPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 8);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 8);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 7);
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
        BoundingBox writeBox = intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        BlockState grassBlock = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState stoneSlabBottom = configureSlab(Blocks.STONE_SLAB, SlabType.BOTTOM);

        BlockState birchLogY = axisLog(Blocks.BIRCH_LOG, Direction.Axis.Y);
        BlockState birchLogX = axisLog(Blocks.BIRCH_LOG, Direction.Axis.X);
        BlockState birchLogZ = axisLog(Blocks.BIRCH_LOG, Direction.Axis.Z);

        BlockState overgrownStone = resolveBlock("overgrown_stone", Blocks.MOSSY_COBBLESTONE).defaultBlockState();
        BlockState vitreousStone = resolveBlock("vitreous_stone", Blocks.STONE).defaultBlockState();
        BlockState overgrownCalcite = resolveBlock("overgrown_calcite", Blocks.CALCITE).defaultBlockState();
        BlockState overgrownAureateCalcite = resolveBlock("overgrown_aureate_calcite", Blocks.CALCITE).defaultBlockState();
        BlockState vitaeMoss = resolveBlock("vitae_moss", Blocks.MOSS_BLOCK).defaultBlockState();

        BlockState glassSand = resolveBlock("glass_sand", Blocks.SAND).defaultBlockState();
        BlockState glassSandstone = resolveBlock("glass_sandstone", Blocks.SANDSTONE).defaultBlockState();
        BlockState mirageGlass = resolveBlock("mirage_glass", Blocks.TINTED_GLASS).defaultBlockState();
        Block miragePaneBlock = resolveBlock("mirage_glass_pane", Blocks.GLASS_PANE);
        BlockState miragePaneEW = configurePane(miragePaneBlock, Direction.Axis.X);
        BlockState miragePaneNS = configurePane(miragePaneBlock, Direction.Axis.Z);

        BlockState pearPlanks = resolveBlock("aureate_pear_planks", Blocks.BIRCH_PLANKS).defaultBlockState();
        Block pearStairs = resolveBlock("aureate_pear_stairs", Blocks.BIRCH_STAIRS);
        Block pearSlab = resolveBlock("aureate_pear_slab", Blocks.BIRCH_SLAB);
        BlockState pearSlabBottom = configureSlab(pearSlab, SlabType.BOTTOM);
        BlockState pearSlabTop = configureSlab(pearSlab, SlabType.TOP);
        BlockState pearFence = nonWaterlogged(resolveBlock("aureate_pear_fence", Blocks.BIRCH_FENCE).defaultBlockState());
        Block pearDoor = resolveBlock("aureate_pear_door", Blocks.BIRCH_DOOR);

        Block pearBarrelBlock = resolveBlock("aureate_pear_barrel", Blocks.BARREL);
        BlockState barrelUp = configureBarrel(pearBarrelBlock, Direction.UP);
        BlockState barrelSouth = configureBarrel(pearBarrelBlock, Direction.SOUTH);
        BlockState barrelEast = configureBarrel(pearBarrelBlock, Direction.EAST);
        BlockState barrelWest = configureBarrel(pearBarrelBlock, Direction.WEST);

        Block prismLanternBlock = resolveBlock("mirage_prism_lantern", Blocks.LANTERN);
        BlockState indoorHangingLantern = configureLantern(prismLanternBlock, true);
        BlockState indoorStandingLantern = configureLantern(prismLanternBlock, false);

        Block sunCatcherBlock = resolveBlock("mirage_sun_catcher", Blocks.DAYLIGHT_DETECTOR);
        BlockState sunCatcherDisplay = sunCatcherBlock.defaultBlockState();
        if (sunCatcherDisplay.hasProperty(MirageSunCatcherBlock.CHARGE_LEVEL)) {
            sunCatcherDisplay = sunCatcherDisplay.setValue(MirageSunCatcherBlock.CHARGE_LEVEL, 3);
        }

        BlockState pottedPrismLily = resolveBlock(
                "potted_sun_dew_prism_lily",
                resolveBlock("potted_shimmering_mirage_blossom", Blocks.POTTED_AZURE_BLUET)
        ).defaultBlockState();
        BlockState prismLily = resolveBlock("sun_dew_prism_lily", Blocks.AZURE_BLUET).defaultBlockState();
        BlockState mirageBlossom = resolveBlock("shimmering_mirage_blossom", Blocks.OXEYE_DAISY).defaultBlockState();
        BlockState amberBlossom = resolveBlock("amber_nectar_blossom", Blocks.DANDELION).defaultBlockState();

        BlockState blastFurnaceEast = configureLitFurnace(Blocks.BLAST_FURNACE, Direction.EAST);
        BlockState furnaceEast = configureLitFurnace(Blocks.FURNACE, Direction.EAST);
        BlockState craftingTable = Blocks.CRAFTING_TABLE.defaultBlockState();
        BlockState brewingStand = Blocks.BREWING_STAND.defaultBlockState();
        BlockState cartographyTable = Blocks.CARTOGRAPHY_TABLE.defaultBlockState();
        BlockState hangingRoots = nonWaterlogged(Blocks.HANGING_ROOTS.defaultBlockState());
        BlockState glowberryBody = configureVine(Blocks.CAVE_VINES_PLANT, false, false);
        BlockState glowberryTip = configureVine(Blocks.CAVE_VINES, true, true);

        // 1. Clear above-ground volume (16x15 footprint: dx = -8..+7, dz = -7..+7)
        //    and lay deep sealed foundation + subterranean cellar masonry shell (dy = -8..-1)
        for (int dx = -8; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                boolean outerCorner = (dx == -8 || dx == 7) && Math.abs(dz) == 7;
                if (outerCorner) {
                    continue;
                }

                for (int dy = 1; dy <= 11; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }

                boolean inCellarShell = (dx >= -6 && dx <= 6 && dz >= -6 && dz <= 6);
                if (inCellarShell) {
                    for (int dy = -8; dy <= -1; dy++) {
                        int mix = Math.floorMod(dx * 5 + dy * 7 + dz * 11, 5);
                        BlockState shellBlock = switch (mix) {
                            case 0, 1 -> vitreousStone;
                            case 2 -> overgrownStone;
                            case 3 -> overgrownCalcite;
                            default -> (dy >= -3 ? overgrownAureateCalcite : stone);
                        };
                        setIfInChunk(level, writeBox, dx, dy, dz, shellBlock);
                    }
                    fillDownwardSupport(level, writeBox, this.originX, this.baseY, this.originZ,
                            dx, -9, dz, vitreousStone);
                } else {
                    fillDownwardSupport(level, writeBox, this.originX, this.baseY, this.originZ,
                            dx, -1, dz, overgrownStone);
                }

                // Ground-level floor & yard layout at dy = 0
                boolean inCottage = (dx >= -5 && dx <= 5 && dz >= -4 && dz <= 4);
                boolean inChimneyBay = (dx == -6 && dz >= -1 && dz <= 1);
                boolean inPorch = (dx >= -1 && dx <= 1 && dz == -5);
                boolean inWalkway = (dx >= -1 && dx <= 1 && dz >= -7 && dz <= -6);

                if (inChimneyBay) {
                    setIfInChunk(level, writeBox, dx, 0, dz, dz == 0 ? glassSandstone : overgrownStone);
                } else if (inPorch) {
                    setIfInChunk(level, writeBox, dx, 0, dz, dx == 0 ? overgrownAureateCalcite : overgrownStone);
                } else if (inCottage) {
                    boolean framePillar = isCottageFramePillar(dx, dz);
                    boolean outerWall = (Math.abs(dx) == 5 || Math.abs(dz) == 4);
                    if (framePillar) {
                        setIfInChunk(level, writeBox, dx, 0, dz, birchLogY);
                    } else if (outerWall) {
                        setIfInChunk(level, writeBox, dx, 0, dz, ((dx + dz) & 1) == 0 ? overgrownStone : vitreousStone);
                    } else if (dx >= -1 && dx <= 0 && dz >= -1 && dz <= 0) {
                        // Central 2x2 flush Mirage Essence Glass floor skylight directly under the roof skylight!
                        setIfInChunk(level, writeBox, dx, 0, dz, mirageGlass);
                    } else if (dx >= -2 && dx <= 1 && dz >= -2 && dz <= 1) {
                        setIfInChunk(level, writeBox, dx, 0, dz, overgrownAureateCalcite);
                    } else if (dx <= -3 && Math.abs(dz) <= 1) {
                        setIfInChunk(level, writeBox, dx, 0, dz, glassSandstone);
                    } else {
                        setIfInChunk(level, writeBox, dx, 0, dz, pearPlanks);
                    }
                } else if (inWalkway) {
                    setIfInChunk(level, writeBox, dx, 0, dz, ((dx + dz) & 1) == 0 ? glassSandstone : overgrownStone);
                } else {
                    int yardMix = Math.floorMod(dx * 7 + dz * 13, 5);
                    BlockState yardTurf = (yardMix <= 1) ? grassBlock : ((yardMix <= 3) ? vitaeMoss : overgrownStone);
                    setIfInChunk(level, writeBox, dx, 0, dz, yardTurf);
                }
            }
        }

        // 2. Carve & Furnish the Dry, Sealed 11x11 Subterranean Birch-Root & Prism Cellar
        //    (dx = -5..+5, dz = -5..+5, floor at dy = -7, room air dy = -6..-2, ceiling vault dy = -2..-1)
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                // Cellar floor mosaic at dy = -7
                BlockState cellarFloor;
                if (dx >= -1 && dx <= 0 && dz >= -1 && dz <= 0) {
                    // Sunbeam target mosaic directly below the 2x2 floor skylight!
                    cellarFloor = ((dx + dz) & 1) == 0 ? mirageGlass : overgrownAureateCalcite;
                } else if (dx >= -2 && dx <= 1 && dz >= -2 && dz <= 1) {
                    cellarFloor = overgrownAureateCalcite;
                } else if (Math.abs(dx) == 5 || Math.abs(dz) == 5) {
                    cellarFloor = ((dx + dz) & 1) == 0 ? vitreousStone : overgrownCalcite;
                } else {
                    cellarFloor = ((dx + dz) & 1) == 0 ? pearPlanks : overgrownCalcite;
                }
                setIfInChunk(level, writeBox, dx, -7, dz, cellarFloor);

                // Clear 11x11 cellar room volume (dy = -6..-2)
                for (int dy = -6; dy <= -2; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }

                // Ceiling slab at dy = -1: open 2x2 prism shaft under floor skylight, solid vault stone elsewhere
                if (dx >= -1 && dx <= 0 && dz >= -1 && dz <= 0) {
                    setIfInChunk(level, writeBox, dx, -1, dz, air);
                } else {
                    int vaultMix = Math.floorMod(dx * 3 + dz * 7, 3);
                    BlockState ceilingVault = (vaultMix == 0)
                            ? overgrownCalcite
                            : ((vaultMix == 1) ? overgrownAureateCalcite : vitreousStone);
                    setIfInChunk(level, writeBox, dx, -1, dz, ceilingVault);
                }
            }
        }

        // Cellar Birch Log corner & mid-wall support pillars (dy = -6..-2) + Vitreous Crag-Stone corbels
        int[][] cellarPillars = {
                {-5, -5}, {5, -5}, {-5, 5},
                {-5, 0}, {0, -5}, {-5, 3}
        };
        for (int[] p : cellarPillars) {
            for (int dy = -6; dy <= -2; dy++) {
                setIfInChunk(level, writeBox, p[0], dy, p[1], birchLogY);
            }
        }
        // Vaulted Birch Log ceiling ribs at dy = -2 framing the central 2x2 skylight shaft (leaving stairwell headroom clear!)
        for (int dx = -4; dx <= 3; dx++) {
            setIfInChunk(level, writeBox, dx, -2, -3, birchLogX);
            if (dx <= 2) {
                setIfInChunk(level, writeBox, dx, -2, 2, birchLogX);
            }
        }
        for (int dz = -4; dz <= 3; dz++) {
            setIfInChunk(level, writeBox, -3, -2, dz, birchLogZ);
            if (dz <= 2) {
                setIfInChunk(level, writeBox, 2, -2, dz, birchLogZ);
            }
        }

        // Vitreous Crag-Stone & Overgrown Calcite wall arches along West & North cellar walls (dy = -2)
        for (int dz = -4; dz <= 2; dz++) {
            if (dz != 0 && dz != -3 && dz != 2) {
                setIfInChunk(level, writeBox, -5, -2, dz, ((dz & 1) == 0) ? vitreousStone : overgrownCalcite);
            }
        }
        for (int dx = -4; dx <= 3; dx++) {
            if (dx != 0 && dx != -3 && dx != 2) {
                setIfInChunk(level, writeBox, dx, -2, -5, ((dx & 1) == 0) ? overgrownAureateCalcite : vitreousStone);
            }
        }

        // Hanging Roots & 2 Glowberry Vines suspended from solid cellar ceiling blocks / Birch Log ribs
        setIfInChunk(level, writeBox, -4, -2, -4, hangingRoots);
        setIfInChunk(level, writeBox, 3, -2, -4, hangingRoots);
        setIfInChunk(level, writeBox, -4, -2, 1, hangingRoots);
        setIfInChunk(level, writeBox, 1, -2, -2, hangingRoots);
        setIfInChunk(level, writeBox, -2, -3, -3, hangingRoots);

        // Glowberry Vine #1 (1-block berry vine under solid dy = -1 ceiling)
        setIfInChunk(level, writeBox, -2, -2, 1, glowberryTip);
        // Glowberry Vine #2 (2-block natural strand under solid dy = -1 ceiling)
        setIfInChunk(level, writeBox, 1, -2, -4, glowberryBody);
        setIfInChunk(level, writeBox, 1, -3, -4, glowberryTip);

        // 3. Indoor Stone Half-Slab Stairwell Descent from Ground Floor (dy = 0) down to Cellar Floor (dy = -6)
        //    Follows East wall bay (dx = +4, dz = -2..+4) and turns West along South cellar wall (dz = +4, dx = +3..-2)
        //    with >= 2.0-6.5 blocks of full player headroom on every single half-slab step!
        int[][] stairwellSteps = {
                // {dx, dz, stepDy, isHalfSlab, headroomTopDy}
                {4, -2, 0, 1, 3},
                {4, -1, -1, 0, 3},
                {4, 0, -1, 1, 3},
                {4, 1, -2, 0, 3},
                {4, 2, -2, 1, 3},
                {4, 3, -3, 0, 3},
                {4, 4, -3, 1, -1},
                {3, 4, -4, 0, -1},
                {2, 4, -4, 1, -1},
                {1, 4, -5, 0, -1},
                {0, 4, -5, 1, -2},
                {-1, 4, -6, 0, -2},
                {-2, 4, -6, 1, -2}
        };
        for (int i = 0; i < stairwellSteps.length; i++) {
            int sx = stairwellSteps[i][0];
            int sz = stairwellSteps[i][1];
            int sDy = stairwellSteps[i][2];
            boolean halfSlab = (stairwellSteps[i][3] == 1);
            int topAirDy = stairwellSteps[i][4];

            for (int fillDy = -7; fillDy < sDy; fillDy++) {
                BlockState underMasonry = ((fillDy + i) & 1) == 0 ? vitreousStone : overgrownStone;
                setIfInChunk(level, writeBox, sx, fillDy, sz, underMasonry);
            }
            BlockState fullTread = ((i & 1) == 0) ? overgrownCalcite : overgrownAureateCalcite;
            setIfInChunk(level, writeBox, sx, sDy, sz, halfSlab ? stoneSlabBottom : fullTread);

            for (int airDy = sDy + 1; airDy <= topAirDy; airDy++) {
                setIfInChunk(level, writeBox, sx, airDy, sz, air);
            }
        }
        // Top stairwell entry landing at (4, 0, -3) & protective indoor Aureate Pear Fence balustrade
        setIfInChunk(level, writeBox, 4, 0, -3, overgrownStone);
        for (int dz = -2; dz <= 3; dz++) {
            setIfInChunk(level, writeBox, 3, 1, dz, pearFence);
        }

        // 4. Birch-Root & Prism Cellar Furnishings (dy = -6, strictly indoors!)
        //    Aureate Pear Barrels along West cellar wall & East alcove
        setIfInChunk(level, writeBox, -5, -6, -2, barrelEast);
        setIfInChunk(level, writeBox, -5, -6, -1, barrelEast);
        setIfInChunk(level, writeBox, -5, -6, 1, barrelEast);
        setIfInChunk(level, writeBox, -5, -5, -2, barrelEast);
        setIfInChunk(level, writeBox, 3, -6, -3, barrelWest);
        setIfInChunk(level, writeBox, 3, -6, -2, barrelUp);

        //    Optical & Cartography Study Desk along North cellar wall (dz = -5) + indoor Mirage Prism Lanterns
        setIfInChunk(level, writeBox, -2, -6, -5, cartographyTable);
        setIfInChunk(level, writeBox, -1, -6, -5, craftingTable);
        setIfInChunk(level, writeBox, 0, -6, -5, glassSandstone);
        setIfInChunk(level, writeBox, 0, -5, -5, indoorStandingLantern);
        setIfInChunk(level, writeBox, 1, -6, -5, pearPlanks);
        setIfInChunk(level, writeBox, 1, -5, -5, mirageGlass);
        setIfInChunk(level, writeBox, -3, -3, 0, indoorHangingLantern);

        //    2 Stocked Cellar Loot Chests facing South (+Z) into the cellar room
        placeLootChest(level, writeBox, random, Blocks.CHEST, -3, -6, -5, Direction.SOUTH, LOOT_KEY);
        placeLootChest(level, writeBox, random, Blocks.CHEST, 2, -6, -5, Direction.SOUTH, LOOT_KEY);

        // 5. Above-Ground 11x9 Artisan Pavilion Walls (dx = -5..+5, dz = -4..+4, dy = 1..4)
        for (int dy = 1; dy <= 4; dy++) {
            for (int dx = -5; dx <= 5; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    boolean edgeX = (Math.abs(dx) == 5);
                    boolean edgeZ = (Math.abs(dz) == 4);
                    if (!edgeX && !edgeZ) {
                        continue;
                    }

                    // Front North doorway at (0, 1..2, -4)
                    if (dz == -4 && dx == 0 && (dy == 1 || dy == 2)) {
                        continue;
                    }

                    // Vertical Birch Log corner & bay pillars
                    if (isCottageFramePillar(dx, dz)) {
                        setIfInChunk(level, writeBox, dx, dy, dz, birchLogY);
                        continue;
                    }

                    // Horizontal Birch Log wall-plate tie beams at dy = 4
                    if (dy == 4) {
                        setIfInChunk(level, writeBox, dx, dy, dz, edgeZ ? birchLogX : birchLogZ);
                        continue;
                    }

                    // West Glassblowing Hearth & Furnace Hood built into dx = -5, dz = -1..+1
                    if (dx == -5 && Math.abs(dz) <= 1) {
                        if (dy == 1) {
                            if (dz == 0) {
                                setIfInChunk(level, writeBox, dx, dy, dz, blastFurnaceEast);
                            } else if (dz == -1) {
                                setIfInChunk(level, writeBox, dx, dy, dz, furnaceEast);
                            } else {
                                setIfInChunk(level, writeBox, dx, dy, dz, glassSandstone);
                            }
                        } else {
                            setIfInChunk(level, writeBox, dx, dy, dz, dz == 0 ? overgrownStone : glassSandstone);
                        }
                        continue;
                    }

                    // Overgrown Stone & Vitreous Crag-Stone lower masonry walls (dy = 1, plus dy = 2 beside doors/corners)
                    if (dy == 1 || (dy == 2 && dz == -4 && Math.abs(dx) == 1)) {
                        BlockState lowerWall = ((dx + dy + dz) & 1) == 0 ? overgrownStone : vitreousStone;
                        setIfInChunk(level, writeBox, dx, dy, dz, lowerWall);
                        continue;
                    }

                    // Sunlit Mirage Glass Pane artisan windows (dy = 2..3)
                    boolean northSouthWindow = edgeZ && (Math.abs(dx) == 3 || (dz == 4 && dx == 0));
                    boolean eastWestWindow = edgeX && Math.abs(dz) == 2 && !(dx == -5 && dz == -2 && dy == 2);
                    if (northSouthWindow) {
                        setIfInChunk(level, writeBox, dx, dy, dz, miragePaneEW);
                    } else if (eastWestWindow) {
                        setIfInChunk(level, writeBox, dx, dy, dz, miragePaneNS);
                    } else {
                        setIfInChunk(level, writeBox, dx, dy, dz, pearPlanks);
                    }
                }
            }
        }

        // Front Aureate Pear Door & stone-pier timber porch awning (0 outdoor lanterns!)
        placeDoor(level, writeBox, pearDoor, 0, 1, -4, Direction.SOUTH);
        setIfInChunk(level, writeBox, -1, 1, -5, overgrownStone);
        setIfInChunk(level, writeBox, 1, 1, -5, overgrownStone);
        setIfInChunk(level, writeBox, -1, 2, -5, pearFence);
        setIfInChunk(level, writeBox, 1, 2, -5, pearFence);
        setIfInChunk(level, writeBox, -1, 3, -5, configureStair(pearStairs, Direction.EAST, Half.BOTTOM));
        setIfInChunk(level, writeBox, 0, 3, -5, pearSlabBottom);
        setIfInChunk(level, writeBox, 1, 3, -5, configureStair(pearStairs, Direction.WEST, Half.BOTTOM));

        // Exterior Stone & Glass-Sandstone Chimney Stack rising cleanly on the West wall (dx = -6, dz = -1..+1)
        for (int dy = 1; dy <= 3; dy++) {
            setIfInChunk(level, writeBox, -6, dy, -1, ((dy & 1) == 1) ? overgrownStone : cobble);
            setIfInChunk(level, writeBox, -6, dy, 1, ((dy & 1) == 1) ? overgrownStone : cobble);
        }
        setIfInChunk(level, writeBox, -6, 4, -1, stoneSlabBottom);
        setIfInChunk(level, writeBox, -6, 4, 1, stoneSlabBottom);
        for (int dy = 1; dy <= 8; dy++) {
            BlockState flueStone = (dy <= 2) ? glassSandstone : (((dy & 1) == 0) ? cobble : overgrownStone);
            setIfInChunk(level, writeBox, -6, dy, 0, flueStone);
        }
        setIfInChunk(level, writeBox, -6, 9, 0, stoneSlabBottom);

        // 6. Aureate Pear Gables, Overhanging Eaves & Vaulted Mirage Essence Glass Skylight Roof (dy = 5..8)
        for (int sideX : new int[]{-5, 5}) {
            for (int dz = -3; dz <= 3; dz++) {
                setIfInChunk(level, writeBox, sideX, 5, dz, dz == 0 ? birchLogY : pearPlanks);
            }
            for (int dz = -2; dz <= 2; dz++) {
                setIfInChunk(level, writeBox, sideX, 6, dz, Math.abs(dz) <= 1 ? mirageGlass : pearPlanks);
            }
            for (int dz = -1; dz <= 1; dz++) {
                setIfInChunk(level, writeBox, sideX, 7, dz, dz == 0 ? birchLogY : pearPlanks);
            }
        }

        // Interior Birch Log tie-rafter at dx = -2, dy = 4 (supports 1 indoor hanging Mirage Prism Lantern)
        for (int dz = -3; dz <= 3; dz++) {
            if (dz != -1 && dz != 0) {
                setIfInChunk(level, writeBox, -2, 4, dz, birchLogZ);
            }
        }
        setIfInChunk(level, writeBox, -2, 5, 0, birchLogZ);

        // Pitched Aureate Pear Stairs eaves (dz = +-5..+-3) & Vaulted Mirage Essence Glass central skylight (dz = -2..+2)
        for (int dx = -6; dx <= 6; dx++) {
            // Outer overhanging eaves at dy = 5, dz = +-5
            setIfInChunk(level, writeBox, dx, 5, -5, configureStair(pearStairs, Direction.SOUTH, Half.BOTTOM));
            setIfInChunk(level, writeBox, dx, 5, 5, configureStair(pearStairs, Direction.NORTH, Half.BOTTOM));

            // Mid roof slope at dy = 6, dz = +-4
            setIfInChunk(level, writeBox, dx, 6, -4, configureStair(pearStairs, Direction.SOUTH, Half.BOTTOM));
            setIfInChunk(level, writeBox, dx, 6, 4, configureStair(pearStairs, Direction.NORTH, Half.BOTTOM));

            // Upper timber curb at dy = 7, dz = +-3
            setIfInChunk(level, writeBox, dx, 7, -3, configureStair(pearStairs, Direction.SOUTH, Half.BOTTOM));
            setIfInChunk(level, writeBox, dx, 7, 3, configureStair(pearStairs, Direction.NORTH, Half.BOTTOM));

            // Central vaulted Mirage Essence Glass skylight crown across the entire workshop span (dx = -4..+4)!
            if (Math.abs(dx) <= 4) {
                setIfInChunk(level, writeBox, dx, 7, -2, mirageGlass);
                setIfInChunk(level, writeBox, dx, 7, 2, mirageGlass);
                for (int dz = -1; dz <= 1; dz++) {
                    setIfInChunk(level, writeBox, dx, 8, dz, mirageGlass);
                }
            } else {
                // Timber gable bargeboards & ridge finials at dx = +-5, +-6
                setIfInChunk(level, writeBox, dx, 7, -2, configureStair(pearStairs, Direction.SOUTH, Half.BOTTOM));
                setIfInChunk(level, writeBox, dx, 7, 2, configureStair(pearStairs, Direction.NORTH, Half.BOTTOM));
                setIfInChunk(level, writeBox, dx, 8, -1, pearSlabBottom);
                setIfInChunk(level, writeBox, dx, 8, 1, pearSlabBottom);
                if (dx != -6) {
                    setIfInChunk(level, writeBox, dx, 8, 0, pearSlabTop);
                }
            }
        }

        // 7. Ground-Floor Artisan Room Furnishings (dy = 1..4, 100% strictly INDOORS!)
        //    Glassblowing stock beside West hearth (every Glass Sand rests on a solid full block!)
        setIfInChunk(level, writeBox, -4, 1, 2, glassSand);
        setIfInChunk(level, writeBox, -4, 1, 3, glassSandstone);
        setIfInChunk(level, writeBox, -4, 2, 3, glassSand);
        setIfInChunk(level, writeBox, -3, 1, 3, mirageGlass);

        //    Amber Nectar Bottling & Mirage Sun-Catcher Counter along South interior wall (dz = +3, dx = -2..+2)
        setIfInChunk(level, writeBox, -2, 1, 3, craftingTable);
        setIfInChunk(level, writeBox, -2, 2, 3, pottedPrismLily);
        setIfInChunk(level, writeBox, -1, 1, 3, pearPlanks);
        setIfInChunk(level, writeBox, -1, 2, 3, brewingStand);
        setIfInChunk(level, writeBox, 0, 1, 3, glassSandstone);
        placeSunCatcherDisplay(level, writeBox, 0, 2, 3, sunCatcherDisplay, 140);
        setIfInChunk(level, writeBox, 1, 1, 3, barrelUp);
        setIfInChunk(level, writeBox, 1, 2, 3, indoorStandingLantern);
        setIfInChunk(level, writeBox, 2, 1, 3, barrelSouth);

        //    Indoor hanging Mirage Prism Lantern beneath (-2, 5, 0) tie-rafter & 1 Ground-Floor Loot Chest
        setIfInChunk(level, writeBox, -2, 4, 0, indoorHangingLantern);
        placeLootChest(level, writeBox, random, Blocks.CHEST, -4, 1, -3, Direction.EAST, LOOT_KEY);

        // 8. Outdoor Yard Accents: Low Mossy Garden Curbs, Raw Silica Supply Stack & Glade Blooms (0 outdoor lanterns!)
        for (int dx : new int[]{-5, -4, -3, 3, 4, 5}) {
            setIfInChunk(level, writeBox, dx, 1, -5, ((dx & 1) == 0) ? overgrownStone : stoneSlabBottom);
        }
        // Raw Glass Sand & Glass Sandstone artisan pile outside West hearth wall (supported on solid stone!)
        setIfInChunk(level, writeBox, -7, 0, -2, glassSandstone);
        setIfInChunk(level, writeBox, -7, 1, -2, glassSandstone);
        setIfInChunk(level, writeBox, -7, 0, -3, glassSandstone);
        setIfInChunk(level, writeBox, -7, 1, -3, glassSand);
        setIfInChunk(level, writeBox, -6, 0, -3, overgrownStone);
        setIfInChunk(level, writeBox, -6, 1, -3, glassSand);

        // Native Glade Blossoms on guaranteed Grass Block pockets around the pavilion yard
        placeFloraOnGrass(level, writeBox, grassBlock, mirageBlossom, -4, -6);
        placeFloraOnGrass(level, writeBox, grassBlock, prismLily, 4, -6);
        placeFloraOnGrass(level, writeBox, grassBlock, amberBlossom, 6, -3);
        placeFloraOnGrass(level, writeBox, grassBlock, prismLily, 6, 3);
        placeFloraOnGrass(level, writeBox, grassBlock, mirageBlossom, -6, 4);
        placeFloraOnGrass(level, writeBox, grassBlock, amberBlossom, -3, 6);
        placeFloraOnGrass(level, writeBox, grassBlock, prismLily, 3, 6);

        FenceConnectionHelper.connectFencesInBox(level, writeBox);
    }

    private static boolean isCottageFramePillar(int dx, int dz) {
        if (Math.abs(dx) == 5 && Math.abs(dz) == 4) {
            return true;
        }
        if (Math.abs(dz) == 4 && Math.abs(dx) == 2) {
            return true;
        }
        return dx == 5 && dz == 0;
    }

    private void placeSunCatcherDisplay(WorldGenLevel level, BoundingBox writeBox,
                                        int dx, int dy, int dz, BlockState state, int storedMateria) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (!writeBox.isInside(pos)) {
            return;
        }
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(pos) instanceof MirageSunCatcherBlockEntity catcher) {
            catcher.setStoredMateria(storedMateria);
        }
    }

    private void placeFloraOnGrass(WorldGenLevel level, BoundingBox writeBox,
                                   BlockState grassState, BlockState floraState, int dx, int dz) {
        setIfInChunk(level, writeBox, dx, 0, dz, grassState);
        setIfInChunk(level, writeBox, dx, 1, dz, floraState);
    }

    private void placeDoor(WorldGenLevel level, BoundingBox writeBox, Block doorBlock,
                           int dx, int dy, int dz, Direction facing) {
        BlockState base = doorBlock.defaultBlockState();
        if (base.hasProperty(DoorBlock.FACING)) {
            base = base.setValue(DoorBlock.FACING, facing);
        }
        if (base.hasProperty(DoorBlock.HINGE)) {
            base = base.setValue(DoorBlock.HINGE, DoorHingeSide.LEFT);
        }
        if (base.hasProperty(DoorBlock.OPEN)) {
            base = base.setValue(DoorBlock.OPEN, false);
        }
        BlockState lower = base.hasProperty(DoorBlock.HALF) ? base.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER) : base;
        BlockState upper = base.hasProperty(DoorBlock.HALF) ? base.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER) : base;
        setIfInChunkNoShapeUpdate(level, writeBox, dx, dy, dz, lower);
        setIfInChunkNoShapeUpdate(level, writeBox, dx, dy + 1, dz, upper);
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
        st = nonWaterlogged(st);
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

    private void setIfInChunkNoShapeUpdate(WorldGenLevel level, BoundingBox writeBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (writeBox.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    static void fillDownwardSupport(WorldGenLevel level, BoundingBox writeBox,
                                    int originX, int baseY, int originZ,
                                    int dx, int startDy, int dz, BlockState fill) {
        int wx = originX + dx;
        int wz = originZ + dz;
        if (wx < writeBox.minX() || wx > writeBox.maxX() || wz < writeBox.minZ() || wz > writeBox.maxZ()) {
            return;
        }
        int minY = Math.max(level.getMinY() + 1, writeBox.minY());
        for (int y = baseY + startDy; y >= minY; y--) {
            BlockPos pos = new BlockPos(wx, y, wz);
            BlockState existing = level.getBlockState(pos);
            if (!existing.isAir() && !existing.canBeReplaced() && existing.getFluidState().isEmpty()) {
                break;
            }
            level.setBlock(pos, fill, Block.UPDATE_CLIENTS);
        }
    }

    static BoundingBox intersectBoxes(BoundingBox a, BoundingBox b) {
        int minX = Math.max(a.minX(), b.minX());
        int minY = Math.max(a.minY(), b.minY());
        int minZ = Math.max(a.minZ(), b.minZ());
        int maxX = Math.min(a.maxX(), b.maxX());
        int maxY = Math.min(a.maxY(), b.maxY());
        int maxZ = Math.min(a.maxZ(), b.maxZ());
        return (minX > maxX || minY > maxY || minZ > maxZ)
                ? null
                : new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    static BlockState axisLog(Block block, Direction.Axis axis) {
        BlockState st = block.defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    static BlockState configureSlab(Block block, SlabType type) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(SlabBlock.TYPE)) {
            st = st.setValue(SlabBlock.TYPE, type);
        }
        return nonWaterlogged(st);
    }

    static BlockState configureStair(Block block, Direction facing, Half half) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(StairBlock.FACING)) {
            st = st.setValue(StairBlock.FACING, facing);
        }
        if (st.hasProperty(StairBlock.HALF)) {
            st = st.setValue(StairBlock.HALF, half);
        }
        if (st.hasProperty(StairBlock.SHAPE)) {
            st = st.setValue(StairBlock.SHAPE, StairsShape.STRAIGHT);
        }
        return nonWaterlogged(st);
    }

    static BlockState configurePane(Block block, Direction.Axis wallAxis) {
        BlockState st = nonWaterlogged(block.defaultBlockState());
        if (wallAxis == Direction.Axis.X) {
            if (st.hasProperty(CrossCollisionBlock.EAST)) {
                st = st.setValue(CrossCollisionBlock.EAST, true);
            }
            if (st.hasProperty(CrossCollisionBlock.WEST)) {
                st = st.setValue(CrossCollisionBlock.WEST, true);
            }
        } else {
            if (st.hasProperty(CrossCollisionBlock.NORTH)) {
                st = st.setValue(CrossCollisionBlock.NORTH, true);
            }
            if (st.hasProperty(CrossCollisionBlock.SOUTH)) {
                st = st.setValue(CrossCollisionBlock.SOUTH, true);
            }
        }
        return st;
    }

    static BlockState configureBarrel(Block block, Direction facing) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BarrelBlock.FACING)) {
            st = st.setValue(BarrelBlock.FACING, facing);
        }
        return nonWaterlogged(st);
    }

    static BlockState configureLitFurnace(Block block, Direction facing) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(AbstractFurnaceBlock.FACING)) {
            st = st.setValue(AbstractFurnaceBlock.FACING, facing);
        }
        if (st.hasProperty(AbstractFurnaceBlock.LIT)) {
            st = st.setValue(AbstractFurnaceBlock.LIT, true);
        }
        return st;
    }

    static BlockState configureLantern(Block block, boolean hanging) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BlockStateProperties.HANGING)) {
            st = st.setValue(BlockStateProperties.HANGING, hanging);
        }
        return nonWaterlogged(st);
    }

    static BlockState configureVine(Block block, boolean isTip, boolean berries) {
        BlockState st = block.defaultBlockState();
        if (isTip && st.hasProperty(GrowingPlantHeadBlock.AGE)) {
            st = st.setValue(GrowingPlantHeadBlock.AGE, 25);
        }
        if (st.hasProperty(BlockStateProperties.BERRIES)) {
            st = st.setValue(BlockStateProperties.BERRIES, berries);
        }
        return st;
    }

    static BlockState nonWaterlogged(BlockState state) {
        return state.hasProperty(BlockStateProperties.WATERLOGGED)
                ? state.setValue(BlockStateProperties.WATERLOGGED, false)
                : state;
    }

    static Block resolveBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path))
                .orElse(fallback);
    }
}
