package ddraig.net.entropica.worldgen.structure.biome45;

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
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.SlabBlock;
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
 * Biome #45 ({@code 4.45 Spore Orchard}) Approved Structure C:
 * {@code Hollow Giant-Stump Mushroom Cellar} ({@code entropica:spore_orchard_giant_stump_cellar}):
 * <ul>
 *   <li>Massive ancient hollowed-out {@code Spore-Wood} tree stump ({@code 9x9} core flaring to {@code 13x13}
 *       gnarled {@code spore_wood_log} &amp; {@code spore_wood} buttress roots anchored deep into terrain,
 *       with a jagged snapped-off rim {@code 5-7} blocks above {@code baseY}).</li>
 *   <li>Outer and inner bark ringed with climbable horizontal {@code golden_spore_polypore} shelves,
 *       glowing {@code spore_fungal_shelf_cap} brackets, {@code vitae_moss}, and floor mushrooms around the roots.</li>
 *   <li>Upper {@code Spore-Wood Planks} rim landing inside the hollow heartwood shaft and a continuous
 *       {@code Blocks.LADDER} descending to {@code baseY - 6} into a dry, vaulted {@code 9x9} underground
 *       {@code Mushroom-Curing Cellar}.</li>
 *   <li>Cellar furnished with {@code Overgrown Stone}, {@code Mossy Cobblestone}, and {@code Stone} walls,
 *       {@code Spore-Wood Log} support posts &amp; {@code Spore-Wood Slab} ceiling beams, recessed
 *       {@code mycelial_taiga_loam} mushroom-curing beds growing {@code verdant_parasol_mushroom},
 *       {@code yellow_spore_pod}, and {@code spore_burst_puffball}, {@code 4x Barrel}, {@code Crafting Table},
 *       {@code Spore-Warden Lantern} + {@code verdant_parasol_gill_block} lighting, and {@code 2} stocked loot {@code Chest}s.</li>
 * </ul>
 */
public class SporeOrchardGiantStumpCellarPiece extends StructurePiece {

    public static final String PIECE_ID = "spore_orchard_giant_stump_cellar_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = SporeOrchardGiantStumpCellarPiece::new;

    public static final ResourceKey<LootTable> LOOT_KEY = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/spore_orchard_giant_stump_cellar")
    );

    public static final ResourceKey<LootTable> SPORE_ORCHARD_GIANT_STUMP_CELLAR_LOOT = LOOT_KEY;

    private final int originX;
    private final int baseY;
    private final int originZ;

    public SporeOrchardGiantStumpCellarPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 8, baseY - 8, originZ - 8,
                originX + 8, baseY + 9, originZ + 8
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public SporeOrchardGiantStumpCellarPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 8);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 8);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 8);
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
        BoundingBox writeBox = SporeOrchardParasolStillHousePiece.intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState craftingTable = Blocks.CRAFTING_TABLE.defaultBlockState();
        BlockState barrelNorth = SporeOrchardParasolStillHousePiece.configureBarrel(Blocks.BARREL, Direction.NORTH);
        BlockState ladderSouth = Blocks.LADDER.defaultBlockState()
                .setValue(LadderBlock.FACING, Direction.SOUTH)
                .setValue(LadderBlock.WATERLOGGED, false);

        BlockState overgrownStone = SporeOrchardParasolStillHousePiece
                .resolveBlock("overgrown_stone", Blocks.MOSSY_COBBLESTONE).defaultBlockState();
        BlockState vitaeMoss = SporeOrchardParasolStillHousePiece
                .resolveBlock("vitae_moss", Blocks.MOSS_BLOCK).defaultBlockState();
        BlockState mycelialLoam = SporeOrchardParasolStillHousePiece
                .resolveBlock("mycelial_taiga_loam", Blocks.PODZOL).defaultBlockState();

        Block sporeLogBlock = SporeOrchardParasolStillHousePiece.resolveBlock("spore_wood_log", Blocks.SPRUCE_LOG);
        Block sporeWoodBlock = SporeOrchardParasolStillHousePiece.resolveBlock("spore_wood", sporeLogBlock);
        BlockState sporeLogY = SporeOrchardParasolStillHousePiece.axisLog(sporeLogBlock, Direction.Axis.Y);
        BlockState sporeLogX = SporeOrchardParasolStillHousePiece.axisLog(sporeLogBlock, Direction.Axis.X);
        BlockState sporeLogZ = SporeOrchardParasolStillHousePiece.axisLog(sporeLogBlock, Direction.Axis.Z);
        BlockState sporeWoodY = SporeOrchardParasolStillHousePiece.axisLog(sporeWoodBlock, Direction.Axis.Y);

        BlockState sporePlanks = SporeOrchardParasolStillHousePiece
                .resolveBlock("spore_wood_planks", Blocks.SPRUCE_PLANKS).defaultBlockState();
        Block sporeStairs = SporeOrchardParasolStillHousePiece.resolveBlock("spore_wood_stairs", Blocks.SPRUCE_STAIRS);
        Block sporeSlab = SporeOrchardParasolStillHousePiece.resolveBlock("spore_wood_slab", Blocks.SPRUCE_SLAB);
        BlockState sporeSlabBottom = SporeOrchardParasolStillHousePiece.configureSlab(sporeSlab, SlabType.BOTTOM);
        BlockState sporeSlabTop = SporeOrchardParasolStillHousePiece.configureSlab(sporeSlab, SlabType.TOP);
        BlockState sporeFence = SporeOrchardParasolStillHousePiece.nonWaterlogged(
                SporeOrchardParasolStillHousePiece.resolveBlock("spore_wood_fence", Blocks.SPRUCE_FENCE).defaultBlockState());

        BlockState goldenPolypore = SporeOrchardParasolStillHousePiece
                .resolveBlock("golden_spore_polypore", Blocks.SHROOMLIGHT).defaultBlockState();
        Block polyporeSlabBlock = SporeOrchardParasolStillHousePiece
                .resolveBlock("golden_spore_polypore_slab", sporeSlab);
        BlockState polyporeSlabBottom = SporeOrchardParasolStillHousePiece.configureSlab(polyporeSlabBlock, SlabType.BOTTOM);
        BlockState polyporeSlabTop = SporeOrchardParasolStillHousePiece.configureSlab(polyporeSlabBlock, SlabType.TOP);

        Block shelfCapBlock = SporeOrchardParasolStillHousePiece.resolveBlock("spore_fungal_shelf_cap", Blocks.AIR);

        BlockState parasolGill = SporeOrchardParasolStillHousePiece
                .resolveBlock("verdant_parasol_gill_block", Blocks.SHROOMLIGHT).defaultBlockState();
        Block lanternBlock = SporeOrchardParasolStillHousePiece.resolveBlock("spore_warden_lantern", Blocks.LANTERN);
        BlockState hangingWardenLantern = SporeOrchardParasolStillHousePiece.configureLantern(lanternBlock, true);
        BlockState standingWardenLantern = SporeOrchardParasolStillHousePiece.configureLantern(lanternBlock, false);

        BlockState parasolMushroom = SporeOrchardParasolStillHousePiece
                .resolveBlock("verdant_parasol_mushroom", Blocks.BROWN_MUSHROOM).defaultBlockState();
        BlockState yellowSporePod = SporeOrchardParasolStillHousePiece
                .resolveBlock("yellow_spore_pod", Blocks.BROWN_MUSHROOM).defaultBlockState();
        BlockState sporeBurstPuffball = SporeOrchardParasolStillHousePiece
                .resolveBlock("spore_burst_puffball", Blocks.RED_MUSHROOM).defaultBlockState();

        // 1. Clear above-ground air envelope & lay orchard turf collar + sealed subterranean masonry shell
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                if (Math.abs(dx) == 7 && Math.abs(dz) == 7) {
                    continue;
                }
                for (int dy = 1; dy <= 8; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }

                if (Math.abs(dx) <= 5 && Math.abs(dz) <= 5) {
                    // Sealed outer masonry envelope around the 9x9 underground Mushroom-Curing Cellar
                    for (int dy = -8; dy <= -1; dy++) {
                        int mix = Math.floorMod(dx * 5 + dy * 7 + dz * 11, 3);
                        BlockState masonry = (mix == 0) ? overgrownStone : ((mix == 1) ? mossyCobble : stone);
                        setIfInChunk(level, writeBox, dx, dy, dz, masonry);
                    }
                } else {
                    SporeOrchardParasolStillHousePiece.fillDownwardSupport(
                            level, writeBox, this.originX, this.baseY, this.originZ,
                            dx, -1, dz, overgrownStone);
                }

                // Default forest-floor ground ring at dy = 0 (overridden inside stump & roots below)
                int groundMix = Math.floorMod(dx * 3 + dz * 9, 4);
                BlockState turf = (groundMix <= 1) ? vitaeMoss : ((groundMix == 2) ? mycelialLoam : overgrownStone);
                setIfInChunk(level, writeBox, dx, 0, dz, turf);
            }
        }

        // 2. Carve & Build the Dry, Vaulted 9x9 Underground Mushroom-Curing Cellar (dx = -4..+4, dz = -4..+4, dy = -7..-1)
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                boolean westBed = (dx <= -3 && Math.abs(dz) <= 2);
                boolean eastBed = (dx >= 3 && Math.abs(dz) <= 2);
                boolean centerAisle = (Math.abs(dx) <= 1 && Math.abs(dz) <= 3);

                // Cellar floor & recessed Mycelial Taiga Loam mushroom-curing beds at dy = -7
                if (westBed || eastBed) {
                    setIfInChunk(level, writeBox, dx, -7, dz, mycelialLoam);
                } else if (centerAisle) {
                    setIfInChunk(level, writeBox, dx, -7, dz, sporePlanks);
                } else {
                    setIfInChunk(level, writeBox, dx, -7, dz, ((dx + dz) & 1) == 0 ? overgrownStone : mossyCobble);
                }

                // Clear 9x9 cellar chamber air (dy = -6..-2)
                for (int dy = -6; dy <= -2; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }

                // Recessed mushroom-curing bed timber curbs at dy = -6 (dx = +-2, dz = -2..+2)
                if (Math.abs(dx) == 2 && Math.abs(dz) <= 2) {
                    setIfInChunk(level, writeBox, dx, -6, dz, sporeSlabBottom);
                }

                // Vaulted ceiling ribs & perimeter corbels at dy = -2
                boolean cornerPost = (Math.abs(dx) == 3 && Math.abs(dz) == 3);
                boolean ladderShaft = (dx == 0 && dz == -3);
                boolean northLadderPost = (dx == 0 && dz == -4);

                if (cornerPost || northLadderPost) {
                    for (int dy = -6; dy <= -2; dy++) {
                        setIfInChunk(level, writeBox, dx, dy, dz, sporeLogY);
                    }
                } else if (!ladderShaft) {
                    boolean beamRib = (dz == 0 || Math.abs(dz) == 3 || Math.abs(dx) == 3);
                    boolean outerVaultEdge = (Math.abs(dx) == 4 || Math.abs(dz) == 4);
                    if (dx == 0 && dz == 0) {
                        setIfInChunk(level, writeBox, dx, -2, dz, sporeLogX);
                    } else if (beamRib || outerVaultEdge) {
                        setIfInChunk(level, writeBox, dx, -2, dz, sporeSlabTop);
                    }
                }

                // Bioluminescent Verdant Parasol Gill ceiling coffers at dy = -1
                if (Math.abs(dx) == 2 && (dz == -1 || dz == 2)) {
                    setIfInChunk(level, writeBox, dx, -1, dz, parasolGill);
                }
            }
        }
        // Keep 1x1 ladder hatch open through the dy = -1 vault crown
        setIfInChunk(level, writeBox, 0, -1, -3, air);
        setIfInChunk(level, writeBox, 0, -1, -4, sporeLogY);

        // Plant recessed mushroom-curing beds at dy = -6 (all sitting directly on Mycelial Taiga Loam!)
        BlockState[] cellarCrops = {parasolMushroom, yellowSporePod, sporeBurstPuffball};
        for (int dz = -2; dz <= 2; dz++) {
            setIfInChunk(level, writeBox, -4, -6, dz, cellarCrops[Math.floorMod(dz + 2, 3)]);
            if ((dz & 1) == 0) {
                setIfInChunk(level, writeBox, -3, -6, dz, cellarCrops[Math.floorMod(dz + 3, 3)]);
            }
            setIfInChunk(level, writeBox, 4, -6, dz, cellarCrops[Math.floorMod(dz + 4, 3)]);
            if ((dz & 1) == 0) {
                setIfInChunk(level, writeBox, 3, -6, dz, cellarCrops[Math.floorMod(dz + 1, 3)]);
            }
        }

        // Cellar Furnishings: 4x Barrel, Crafting Table, Warm Lanterns & 2x Stocked Loot Chests
        setIfInChunk(level, writeBox, -2, -6, 4, barrelNorth);
        setIfInChunk(level, writeBox, -1, -6, 4, barrelNorth);
        setIfInChunk(level, writeBox, 0, -6, 4, craftingTable);
        setIfInChunk(level, writeBox, 0, -5, 4, standingWardenLantern);
        setIfInChunk(level, writeBox, 1, -6, 4, barrelNorth);
        setIfInChunk(level, writeBox, 2, -6, 4, barrelNorth);
        setIfInChunk(level, writeBox, 0, -3, 0, hangingWardenLantern);

        placeLootChest(level, writeBox, random, Blocks.CHEST, -2, -6, -4, Direction.SOUTH, LOOT_KEY);
        placeLootChest(level, writeBox, random, Blocks.CHEST, 2, -6, -4, Direction.SOUTH, LOOT_KEY);

        // 3. Massive Hollowed-Out 9x9 Spore-Wood Stump Core (dx = -4..+4, dz = -4..+4)
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                boolean outerRing = (Math.abs(dx) == 4 && Math.abs(dz) <= 3)
                        || (Math.abs(dz) == 4 && Math.abs(dx) <= 3)
                        || (Math.abs(dx) == 3 && Math.abs(dz) == 3);
                boolean flareCorner = (Math.abs(dx) == 4 && Math.abs(dz) == 3)
                        || (Math.abs(dx) == 3 && Math.abs(dz) == 4);

                if (outerRing) {
                    boolean westEntryCleft = (dx == -4 && dz == -2);
                    int rimHeight = westEntryCleft
                            ? 3
                            : (5 + Math.floorMod(dx * 5 + dz * 11 + dx * dz, 3)); // Jagged 5..7 blocks above baseY!

                    setIfInChunk(level, writeBox, dx, 0, dz, flareCorner ? sporeWoodY : sporeLogY);
                    for (int dy = 1; dy <= rimHeight; dy++) {
                        if (westEntryCleft && dy == 3) {
                            setIfInChunk(level, writeBox, dx, dy, dz, goldenPolypore);
                        } else {
                            boolean gnarledBark = flareCorner || (dy == 1 && ((dx + dz) & 1) == 0);
                            setIfInChunk(level, writeBox, dx, dy, dz, gnarledBark ? sporeWoodY : sporeLogY);
                        }
                    }
                    // Draped Vitae Moss patches on select weathered rim tips
                    if (!westEntryCleft && rimHeight == 5 && ((dx + dz) & 1) == 0) {
                        setIfInChunk(level, writeBox, dx, rimHeight + 1, dz, vitaeMoss);
                    }
                } else if (Math.abs(dx) <= 3 && Math.abs(dz) <= 3) {
                    // Hollow heartwood interior bottom at dy = 0
                    if (dx == 0 && dz == -3) {
                        setIfInChunk(level, writeBox, dx, 0, dz, air);
                    } else if (Math.abs(dx) <= 1 && dz >= -3 && dz <= -2) {
                        setIfInChunk(level, writeBox, dx, 0, dz, sporePlanks);
                    } else {
                        boolean loamPatch = ((dx + dz) & 1) == 0;
                        setIfInChunk(level, writeBox, dx, 0, dz, loamPatch ? mycelialLoam : vitaeMoss);
                        if (loamPatch && dz >= 1 && Math.abs(dx) <= 1) {
                            setIfInChunk(level, writeBox, dx, 1, dz, (dx == 0) ? parasolMushroom : yellowSporePod);
                        }
                    }
                }
            }
        }

        // 4. Flaring 13x13 Gnarled Spore-Wood Buttress Roots Anchored Deep Into Terrain
        //    Diagonal root buttresses out to (+-5, +-5)
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                placeAnchoredRootColumn(level, writeBox, sx * 4, sz * 4, 3, sporeWoodY);
                placeAnchoredRootColumn(level, writeBox, sx * 5, sz * 4, 1, sporeWoodY);
                placeAnchoredRootColumn(level, writeBox, sx * 4, sz * 5, 1, sporeWoodY);
                placeAnchoredRootColumn(level, writeBox, sx * 5, sz * 5, 0, sporeWoodY);
                if (sx == sz) {
                    setIfInChunk(level, writeBox, sx * 5, 1, sz * 5, vitaeMoss);
                }
            }
        }
        //    Cardinal gnarled buttress roots flaring out to +-6 (13x13 total root span!)
        //    North buttress
        placeAnchoredRootColumn(level, writeBox, 0, -5, 2, sporeWoodY);
        placeAnchoredRootColumn(level, writeBox, -1, -5, 1, sporeLogZ);
        placeAnchoredRootColumn(level, writeBox, 0, -6, 1, sporeLogZ);
        //    South buttress
        placeAnchoredRootColumn(level, writeBox, 0, 5, 2, sporeWoodY);
        placeAnchoredRootColumn(level, writeBox, 1, 5, 1, sporeLogZ);
        placeAnchoredRootColumn(level, writeBox, 0, 6, 1, sporeLogZ);
        //    East buttress
        placeAnchoredRootColumn(level, writeBox, 5, 0, 2, sporeWoodY);
        placeAnchoredRootColumn(level, writeBox, 5, -1, 1, sporeLogX);
        placeAnchoredRootColumn(level, writeBox, 6, 0, 1, sporeLogX);
        //    West buttress (feeds smoothly into the outer Golden Spore Polypore bracket climb!)
        placeAnchoredRootColumn(level, writeBox, -5, 2, 0, sporeWoodY);
        placeAnchoredRootColumn(level, writeBox, -6, 2, 0, sporeLogX);
        placeAnchoredRootColumn(level, writeBox, -6, 1, 0, sporeWoodY);

        // 5. Upper Spore-Wood Planks Rim Landing Inside the Hollow Stump (dy = 3) & Continuous Ladder to baseY - 6
        for (int dx = -3; dx <= 2; dx++) {
            for (int dz = -3; dz <= -1; dz++) {
                if (Math.abs(dx) == 3 && Math.abs(dz) == 3) {
                    continue; // Solid bark corner
                }
                if (dx == 0 && dz == -3) {
                    continue; // Continuous ladder shaft
                }
                setIfInChunk(level, writeBox, dx, 3, dz, sporePlanks);
            }
        }
        // Supporting corbels under the rim landing & safety fence rail + beacon lantern
        setIfInChunk(level, writeBox, -2, 2, -3,
                SporeOrchardParasolStillHousePiece.configureStair(sporeStairs, Direction.NORTH, Half.TOP));
        setIfInChunk(level, writeBox, 2, 2, -3,
                SporeOrchardParasolStillHousePiece.configureStair(sporeStairs, Direction.NORTH, Half.TOP));
        for (int dx = -2; dx <= 2; dx++) {
            setIfInChunk(level, writeBox, dx, 4, -1, sporeFence);
        }
        setIfInChunk(level, writeBox, 2, 4, -3, standingWardenLantern);

        // Continuous Blocks.LADDER descending from the upper rim landing (baseY + 3) down 6 blocks below ground (baseY - 6)
        for (int dy = 3; dy >= -6; dy--) {
            setIfInChunk(level, writeBox, 0, dy, -3, ladderSouth);
        }

        // 6. Climbable Outer & Inner Golden Spore Polypore Shelves + Spore Fungal Shelf Cap Brackets
        //    Climbable spiral polypore shelf path up the West bark into the (-4, 3, -2) rim cleft
        setIfInChunk(level, writeBox, -5, 1, 2, polyporeSlabBottom);
        setIfInChunk(level, writeBox, -5, 1, 1, goldenPolypore);
        setIfInChunk(level, writeBox, -5, 2, 0, polyporeSlabBottom);
        setIfInChunk(level, writeBox, -5, 2, -1, goldenPolypore);
        setIfInChunk(level, writeBox, -5, 3, -2, goldenPolypore);
        SporeOrchardParasolStillHousePiece.fillDownwardSupport(
                level, writeBox, this.originX, this.baseY, this.originZ, -5, 0, 1, sporeWoodY);
        SporeOrchardParasolStillHousePiece.fillDownwardSupport(
                level, writeBox, this.originX, this.baseY, this.originZ, -5, 0, 0, overgrownStone);
        SporeOrchardParasolStillHousePiece.fillDownwardSupport(
                level, writeBox, this.originX, this.baseY, this.originZ, -5, 0, -1, overgrownStone);
        SporeOrchardParasolStillHousePiece.fillDownwardSupport(
                level, writeBox, this.originX, this.baseY, this.originZ, -5, 0, -2, overgrownStone);

        //    Additional horizontal Golden Spore Polypore shelves around outer & inner bark
        setIfInChunk(level, writeBox, 5, 2, 1, goldenPolypore);
        setIfInChunk(level, writeBox, 5, 2, 2, polyporeSlabTop);
        setIfInChunk(level, writeBox, 1, 3, -5, goldenPolypore);
        setIfInChunk(level, writeBox, 2, 3, -5, polyporeSlabTop);
        setIfInChunk(level, writeBox, -1, 2, 5, goldenPolypore);
        setIfInChunk(level, writeBox, -2, 2, 5, polyporeSlabTop);
        //    Inner hollow-shaft polypore brackets
        setIfInChunk(level, writeBox, 0, 2, 3, goldenPolypore);
        setIfInChunk(level, writeBox, 2, 3, 2, polyporeSlabTop);
        setIfInChunk(level, writeBox, -2, 2, 2, polyporeSlabTop);

        //    Glowing Spore Fungal Shelf Cap brackets firmly attached to outer & inner Spore-Wood bark
        if (shelfCapBlock != Blocks.AIR) {
            // Outer bark brackets (facing outward away from +-4 trunk wall)
            placeShelfBracket(level, writeBox, shelfCapBlock, -2, 3, -5, Direction.NORTH);
            placeShelfBracket(level, writeBox, shelfCapBlock, 2, 4, -5, Direction.NORTH);
            placeShelfBracket(level, writeBox, shelfCapBlock, 5, 3, -2, Direction.EAST);
            placeShelfBracket(level, writeBox, shelfCapBlock, 5, 4, 1, Direction.EAST);
            placeShelfBracket(level, writeBox, shelfCapBlock, -2, 4, 5, Direction.SOUTH);
            placeShelfBracket(level, writeBox, shelfCapBlock, 2, 3, 5, Direction.SOUTH);
            placeShelfBracket(level, writeBox, shelfCapBlock, -5, 4, 1, Direction.WEST);

            // Inner hollow bark brackets (facing inward away from +-4 trunk wall)
            placeShelfBracket(level, writeBox, shelfCapBlock, -1, 3, 3, Direction.NORTH);
            placeShelfBracket(level, writeBox, shelfCapBlock, 1, 4, 3, Direction.NORTH);
            placeShelfBracket(level, writeBox, shelfCapBlock, 3, 2, 0, Direction.WEST);
            placeShelfBracket(level, writeBox, shelfCapBlock, 3, 4, 1, Direction.WEST);
            placeShelfBracket(level, writeBox, shelfCapBlock, -3, 2, 1, Direction.EAST);
            placeShelfBracket(level, writeBox, shelfCapBlock, -3, 4, 1, Direction.EAST);
        }

        // 7. Forest-Floor Mushrooms Nestled Between the Buttress Roots on Mycelial Taiga Loam
        placeRootMushroom(level, writeBox, mycelialLoam, parasolMushroom, -6, -3);
        placeRootMushroom(level, writeBox, mycelialLoam, yellowSporePod, -3, -6);
        placeRootMushroom(level, writeBox, mycelialLoam, sporeBurstPuffball, 3, -6);
        placeRootMushroom(level, writeBox, mycelialLoam, parasolMushroom, 6, -3);
        placeRootMushroom(level, writeBox, mycelialLoam, yellowSporePod, 6, 3);
        placeRootMushroom(level, writeBox, mycelialLoam, sporeBurstPuffball, 3, 6);
        placeRootMushroom(level, writeBox, mycelialLoam, parasolMushroom, -3, 6);
        placeRootMushroom(level, writeBox, mycelialLoam, yellowSporePod, -6, 4);

        FenceConnectionHelper.connectFencesInBox(level, writeBox);
    }

    private void placeAnchoredRootColumn(WorldGenLevel level, BoundingBox writeBox,
                                         int dx, int dz, int topDy, BlockState rootState) {
        for (int dy = 0; dy <= topDy; dy++) {
            setIfInChunk(level, writeBox, dx, dy, dz, rootState);
        }
        SporeOrchardParasolStillHousePiece.fillDownwardSupport(
                level, writeBox, this.originX, this.baseY, this.originZ, dx, -1, dz, rootState);
    }

    private void placeShelfBracket(WorldGenLevel level, BoundingBox writeBox, Block shelfBlock,
                                   int dx, int dy, int dz, Direction outwardFacing) {
        BlockState st = shelfBlock.defaultBlockState();
        if (st.hasProperty(HorizontalDirectionalBlock.FACING)) {
            st = st.setValue(HorizontalDirectionalBlock.FACING, outwardFacing);
        }
        setIfInChunk(level, writeBox, dx, dy, dz, st);
    }

    private void placeRootMushroom(WorldGenLevel level, BoundingBox writeBox,
                                   BlockState loamState, BlockState mushroomState, int dx, int dz) {
        setIfInChunk(level, writeBox, dx, 0, dz, loamState);
        setIfInChunk(level, writeBox, dx, 1, dz, mushroomState);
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
        st = SporeOrchardParasolStillHousePiece.nonWaterlogged(st);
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
