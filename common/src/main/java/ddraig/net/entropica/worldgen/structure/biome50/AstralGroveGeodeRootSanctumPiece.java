package ddraig.net.entropica.worldgen.structure.biome50;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.AttunedDisplayVitrineBlock;
import ddraig.net.entropica.block.biome50.StarDewCondenserBlock;
import ddraig.net.entropica.block.entity.AttunedDisplayVitrineBlockEntity;
import ddraig.net.entropica.block.entity.StarDewCondenserBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

/**
 * Biome #50 ({@code 4.50 Astral Grove}) Approved Structure C Piece:
 * {@code Sunken Geode Root-Sanctum & Star-Dew Cellar} ({@code 11x14x11}).
 * <ul>
 *   <li>Above-ground living {@code L2 Constellation Wood} root canopy arch with glowing translucent seafoam
 *       {@code Stripped Constellation Wood} core and translucent seafoam leaves ({@code 0} outdoor hanging lanterns,
 *       {@code 0} {@code Essence Receptacles}, {@code 0} {@code Materia-Echo} wood).</li>
 *   <li>A central {@code 4}-block ladder descends into a subterranean {@code Astral Impactite},
 *       {@code Astral Marble Bricks}, &amp; {@code Stardust Crystal} geode cellar containing a charged
 *       {@code Star-Dew Condenser}, a sunken {@code Liquid Starlight} dew-basin, {@code 1}
 *       {@code Attuned Display Vitrine} holding a random-constellation {@code Completed Star Chart}, and
 *       {@code 2} {@code Constellation Wood Chests} stocked with random-constellation {@code Completed Star Charts},
 *       a random {@code Celestial Journal} ({@code Vol. 1–13}), {@code Liquid Starlight Bucket}, and {@code Stardust Fragments}!</li>
 * </ul>
 */
public class AstralGroveGeodeRootSanctumPiece extends StructurePiece {

    public static final String PIECE_ID = "astral_grove_geode_root_sanctum_piece";
    private static final StructurePieceType FALLBACK_PIECE_TYPE = AstralGroveGeodeRootSanctumPiece::new;

    private final int originX;
    private final int baseY;
    private final int originZ;

    public AstralGroveGeodeRootSanctumPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 5, baseY - 6, originZ - 5,
                originX + 5, baseY + 7, originZ + 5
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public AstralGroveGeodeRootSanctumPiece(StructurePieceSerializationContext ctx, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OX", this.boundingBox.minX() + 5);
        this.baseY = tag.getIntOr("BY", this.boundingBox.minY() + 6);
        this.originZ = tag.getIntOr("OZ", this.boundingBox.minZ() + 5);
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

    private static void setIfInBox(WorldGenLevel level, BoundingBox box, BlockPos pos, BlockState state) {
        if (box.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        Block impactite = AstralGroveAstrolabeRotundaPiece.resolveBlock("astral_impactite", Blocks.BLACKSTONE);
        Block buddingImpactite = AstralGroveAstrolabeRotundaPiece.resolveBlock("budding_astral_impactite", Blocks.AMETHYST_BLOCK);
        Block marbleBricks = AstralGroveAstrolabeRotundaPiece.resolveBlock("astral_marble_bricks", Blocks.QUARTZ_BRICKS);
        Block runedMarble = AstralGroveAstrolabeRotundaPiece.resolveBlock("runed_astral_marble", Blocks.CALCITE);
        Block stardustCrystal = AstralGroveAstrolabeRotundaPiece.resolveBlock("stardust_crystal_block", Blocks.AMETHYST_BLOCK);
        Block stardustCluster = AstralGroveAstrolabeRotundaPiece.resolveBlock("stardust_crystal_cluster", Blocks.AMETHYST_CLUSTER);
        Block constLog = AstralGroveAstrolabeRotundaPiece.resolveBlock("constellation_wood_log", Blocks.SPRUCE_LOG);
        Block strippedConstLog = AstralGroveAstrolabeRotundaPiece.resolveBlock("stripped_constellation_wood_log", Blocks.STRIPPED_WARPED_STEM);
        Block constPlanks = AstralGroveAstrolabeRotundaPiece.resolveBlock("constellation_wood_planks", Blocks.WARPED_PLANKS);
        Block constLeaves = AstralGroveAstrolabeRotundaPiece.resolveBlock("constellation_wood_leaves", Blocks.AZALEA_LEAVES);
        Block constChest = AstralGroveAstrolabeRotundaPiece.resolveBlock("constellation_wood_chest", Blocks.CHEST);
        Block constBarrel = AstralGroveAstrolabeRotundaPiece.resolveBlock("constellation_wood_barrel", Blocks.BARREL);
        Block vitrineBlock = AstralGroveAstrolabeRotundaPiece.resolveBlock("attuned_display_vitrine", Blocks.CHISELED_QUARTZ_BLOCK);
        Block condenserBlock = AstralGroveAstrolabeRotundaPiece.resolveBlock("star_dew_condenser", Blocks.BREWING_STAND);
        Block liquidStarlight = AstralGroveAstrolabeRotundaPiece.resolveBlock("liquid_starlight_block", Blocks.WATER);
        Block auroralMoss = AstralGroveAstrolabeRotundaPiece.resolveBlock("auroral_feather_moss", Blocks.MOSS_BLOCK);

        BlockState logY = constLog.defaultBlockState();
        if (logY.hasProperty(RotatedPillarBlock.AXIS)) {
            logY = logY.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        }
        BlockState coreY = strippedConstLog.defaultBlockState();
        if (coreY.hasProperty(RotatedPillarBlock.AXIS)) {
            coreY = coreY.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        }
        BlockState leavesState = constLeaves.defaultBlockState();
        if (leavesState.hasProperty(LeavesBlock.PERSISTENT)) {
            leavesState = leavesState.setValue(LeavesBlock.PERSISTENT, true);
        }

        // 1. Subterranean Geode Cellar Shell (dy = -6 .. -1, radius ~4.6)
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 4.8D) {
                    continue;
                }
                for (int dy = -6; dy <= -1; dy++) {
                    BlockPos p = new BlockPos(originX + dx, baseY + dy, originZ + dz);
                    if (dy == -6) {
                        setIfInBox(level, chunkBox, p, impactite.defaultBlockState());
                    } else if (dy == -5) {
                        // Walkable cellar floor with central sunken 1x1 Liquid Starlight font at (0, -5, -1)
                        BlockState fl = (dx == 0 && dz == -1)
                                ? liquidStarlight.defaultBlockState()
                                : (d <= 2.4D ? runedMarble.defaultBlockState() : constPlanks.defaultBlockState());
                        setIfInBox(level, chunkBox, p, fl);
                    } else if (dy == -1) {
                        // Cellar ceiling with 1x1 central ladder hatch at (0, -1, +1)
                        if (dx == 0 && dz == 1) {
                            setIfInBox(level, chunkBox, p, Blocks.AIR.defaultBlockState());
                        } else {
                            setIfInBox(level, chunkBox, p, d >= 3.4D ? impactite.defaultBlockState() : marbleBricks.defaultBlockState());
                        }
                    } else if (d >= 3.6D) {
                        // Geode outer walls of Astral Impactite, Budding Impactite & Stardust Crystal veins!
                        int r = random.nextInt(100);
                        BlockState wall = r < 22 ? stardustCrystal.defaultBlockState()
                                : (r < 42 ? buddingImpactite.defaultBlockState() : impactite.defaultBlockState());
                        setIfInBox(level, chunkBox, p, wall);
                    } else {
                        setIfInBox(level, chunkBox, p, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }

        // Inward Stardust Crystal Clusters lighting the cellar ceiling (dy = -2)
        BlockState downCluster = stardustCluster.defaultBlockState();
        if (downCluster.hasProperty(AmethystClusterBlock.FACING)) {
            downCluster = downCluster.setValue(AmethystClusterBlock.FACING, Direction.DOWN);
        }
        if (downCluster.hasProperty(BlockStateProperties.WATERLOGGED)) {
            downCluster = downCluster.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        for (int[] cpos : new int[][]{{-2, -2}, {2, -2}, {-2, 2}, {2, 2}}) {
            setIfInBox(level, chunkBox, new BlockPos(originX + cpos[0], baseY - 2, originZ + cpos[1]), downCluster);
        }

        // 2. Surface Glade Apron & Living L2 Constellation Wood Root Arch (dy = 0 .. +6)
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 4.2D) {
                    continue;
                }
                for (int dy = 1; dy <= 6; dy++) {
                    setIfInBox(level, chunkBox, new BlockPos(originX + dx, baseY + dy, originZ + dz), Blocks.AIR.defaultBlockState());
                }
                BlockPos surfPos = new BlockPos(originX + dx, baseY, originZ + dz);
                if (dx == 0 && dz == 1) {
                    setIfInBox(level, chunkBox, surfPos, Blocks.AIR.defaultBlockState());
                } else if (Math.abs(dx) <= 1 && Math.abs(dz - 1) <= 1) {
                    setIfInBox(level, chunkBox, surfPos, marbleBricks.defaultBlockState());
                } else {
                    setIfInBox(level, chunkBox, surfPos, auroralMoss.defaultBlockState());
                }
            }
        }

        // 4arching L2 Constellation Wood roots converging into a glowing seafoam heartwood keystone & cloud canopy!
        for (int[] rdir : new int[][]{{-3, -2}, {3, -2}, {-3, 3}, {3, 3}}) {
            int sx = rdir[0];
            int sz = rdir[1];
            for (int step = 0; step <= 3; step++) {
                int rx = originX + (int) Math.round(sx * (1.0D - step * 0.28D));
                int rz = originZ + (int) Math.round(sz * (1.0D - step * 0.28D));
                int ry = baseY + 1 + step;
                setIfInBox(level, chunkBox, new BlockPos(rx, ry, rz), step == 3 ? coreY : logY);
            }
        }
        setIfInBox(level, chunkBox, new BlockPos(originX, baseY + 4, originZ), coreY);

        // Translucent seafoam cloud-disc leaf canopy crowning the root arch (dy = 5..6)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                double d = Math.hypot(dx, dz);
                if (d <= 3.1D) {
                    setIfInBox(level, chunkBox, new BlockPos(originX + dx, baseY + 5, originZ + dz), leavesState);
                }
                if (d <= 1.9D) {
                    setIfInBox(level, chunkBox, new BlockPos(originX + dx, baseY + 6, originZ + dz), leavesState);
                }
            }
        }

        // 3. Ladder Shaft descending 4 blocks from surface (0, 0, +1) down to cellar floor (0, -4, +1) against solid backing pillar at (0, dy, +2)!
        BlockState ladderNorth = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH);
        for (int dy = -4; dy <= 0; dy++) {
            setIfInBox(level, chunkBox, new BlockPos(originX, baseY + dy, originZ + 2), marbleBricks.defaultBlockState());
            setIfInBox(level, chunkBox, new BlockPos(originX, baseY + dy, originZ + 1), ladderNorth);
        }

        // 4. Cellar Furnishings: Charged Star-Dew Condenser, 1 Attuned Display Vitrine w/ Completed Star Chart, Barrels & 2 Constellation Wood Chests!
        BlockPos condenserPos = new BlockPos(originX, baseY - 4, originZ - 3);
        BlockState condState = condenserBlock.defaultBlockState();
        if (condState.hasProperty(StarDewCondenserBlock.CHARGE_LEVEL)) {
            condState = condState.setValue(StarDewCondenserBlock.CHARGE_LEVEL, 3);
        }
        setIfInBox(level, chunkBox, condenserPos, condState);
        if (chunkBox.isInside(condenserPos) && level.getBlockEntity(condenserPos) instanceof StarDewCondenserBlockEntity condBe) {
            condBe.setStoredMateria(125);
        }

        BlockPos vitrinePos = new BlockPos(originX - 2, baseY - 4, originZ - 2);
        BlockState vitState = vitrineBlock.defaultBlockState();
        if (vitState.hasProperty(AttunedDisplayVitrineBlock.LIT)) {
            vitState = vitState.setValue(AttunedDisplayVitrineBlock.LIT, true);
        }
        setIfInBox(level, chunkBox, vitrinePos, vitState);
        if (chunkBox.isInside(vitrinePos) && level.getBlockEntity(vitrinePos) instanceof AttunedDisplayVitrineBlockEntity vitBe) {
            vitBe.setDisplayedItem(AstralGroveAstrolabeRotundaPiece.createRandomCompletedStarChart(random));
        }

        setIfInBox(level, chunkBox, new BlockPos(originX + 2, baseY - 4, originZ - 2), constBarrel.defaultBlockState());

        placeAndStockCellarChest(level, chunkBox, new BlockPos(originX - 3, baseY - 4, originZ),
                constChest, Direction.EAST, random, true);
        placeAndStockCellarChest(level, chunkBox, new BlockPos(originX + 3, baseY - 4, originZ),
                constChest, Direction.WEST, random, false);
    }

    private static void placeAndStockCellarChest(WorldGenLevel level, BoundingBox chunkBox, BlockPos pos,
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
            container.setItem(13, AstralGroveAstrolabeRotundaPiece.createRandomCompletedStarChart(random));
            if (primary || random.nextInt(100) < 65) {
                container.setItem(15, AstralGroveAstrolabeRotundaPiece.createRandomCelestialJournal(random));
            }
            container.setItem(4, new ItemStack(AstralGroveAstrolabeRotundaPiece.resolveItem("stardust_fragment", Items.AMETHYST_SHARD), 3 + random.nextInt(4)));
            if (primary) {
                container.setItem(11, new ItemStack(AstralGroveAstrolabeRotundaPiece.resolveItem("liquid_starlight_bucket", Items.WATER_BUCKET), 1));
            } else {
                container.setItem(11, new ItemStack(AstralGroveAstrolabeRotundaPiece.resolveItem("starlight_draught_ampoule", Items.POTION), 1 + random.nextInt(2)));
            }
            container.setItem(22, new ItemStack(AstralGroveAstrolabeRotundaPiece.resolveItem("mirage_dust", Items.GLOWSTONE_DUST), 1 + random.nextInt(3)));
        }
    }
}
