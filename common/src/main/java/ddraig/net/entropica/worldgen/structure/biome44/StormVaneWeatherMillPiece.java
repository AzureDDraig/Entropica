package ddraig.net.entropica.worldgen.structure.biome44;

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
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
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
 * Biome #44 ({@code 4.44 Storm-Swept Plains}) Approved Structure B:
 * {@code Storm-Vane Weather-Watch & Turbine Mill} ({@code entropica:storm_vane_weather_mill}):
 * <ul>
 *   <li>{@code 9x9} {@code Andesite} &amp; {@code Overgrown Stone} ground-floor workshop rising into a {@code 7x7}
 *       {@code Zephyr-Ash Planks} &amp; {@code Zephyr-Ash Log} upper weather-watch tower with {@code Storm Glass} windows.</li>
 *   <li>Interior ladder, {@code Weathered Cut Copper} cupola roof crowned with a live {@code Simurgh Wind Turbine}
 *       + {@code Lightning Rod}, and {@code 4} exterior {@code Zephyr-Ash} windmill sail arms facing South.</li>
 *   <li>Indoor {@code Storm Capacitor} ({@code charge_level = 3}), {@code Zephyr-Ash Barrel}s, {@code Crafting Table},
 *       strictly indoor {@code Storm-Ridge Lantern}s, and a {@code Zephyr-Ash Chest}.</li>
 * </ul>
 */
public class StormVaneWeatherMillPiece extends StructurePiece {

    public static final String PIECE_ID = "storm_vane_weather_mill_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = StormVaneWeatherMillPiece::new;

    public static final ResourceKey<LootTable> STORM_VANE_WEATHER_MILL_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/storm_vane_weather_mill")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public StormVaneWeatherMillPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 7, baseY - 4, originZ - 7,
                originX + 7, baseY + 15, originZ + 7
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public StormVaneWeatherMillPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 7);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 4);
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
        BoundingBox writeBox = ZephyrGaleObeliskPiece.intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState polishedAndesite = Blocks.POLISHED_ANDESITE.defaultBlockState();
        BlockState grassBlock = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState weatheredCutCopper = Blocks.WEATHERED_CUT_COPPER.defaultBlockState();
        BlockState bottomWeatheredCopperSlab = Blocks.WEATHERED_CUT_COPPER_SLAB.defaultBlockState()
                .setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        BlockState lightningRod = Blocks.LIGHTNING_ROD.defaultBlockState();
        BlockState chain = Blocks.IRON_CHAIN.defaultBlockState();
        BlockState craftingTable = Blocks.CRAFTING_TABLE.defaultBlockState();
        BlockState cartographyTable = Blocks.CARTOGRAPHY_TABLE.defaultBlockState();
        BlockState ladderEast = Blocks.LADDER.defaultBlockState()
                .setValue(LadderBlock.FACING, Direction.EAST)
                .setValue(LadderBlock.WATERLOGGED, false);

        BlockState overgrownStone = ZephyrGaleObeliskPiece.resolveBlock("overgrown_stone", Blocks.STONE).defaultBlockState();
        Block ashLogBlock = ZephyrGaleObeliskPiece.resolveBlock("zephyr_ash_log", Blocks.BIRCH_LOG);
        BlockState ashLogY = ZephyrGaleObeliskPiece.axisLog(ashLogBlock, Direction.Axis.Y);
        BlockState ashLogX = ZephyrGaleObeliskPiece.axisLog(ashLogBlock, Direction.Axis.X);
        BlockState ashLogZ = ZephyrGaleObeliskPiece.axisLog(ashLogBlock, Direction.Axis.Z);
        BlockState ashPlanks = ZephyrGaleObeliskPiece.resolveBlock("zephyr_ash_planks", Blocks.BIRCH_PLANKS).defaultBlockState();
        BlockState ashFence = ZephyrGaleObeliskPiece.resolveBlock("zephyr_ash_fence", Blocks.BIRCH_FENCE).defaultBlockState();
        BlockState ashBarrel = ZephyrGaleObeliskPiece.uprightBarrel(
                ZephyrGaleObeliskPiece.resolveBlock("zephyr_ash_barrel", Blocks.BARREL));
        Block ashChest = ZephyrGaleObeliskPiece.resolveBlock("zephyr_ash_chest", Blocks.CHEST);

        BlockState stormGlass = ZephyrGaleObeliskPiece.resolveBlock("storm_glass", Blocks.CYAN_STAINED_GLASS).defaultBlockState();
        BlockState chargedFulgurite = ZephyrGaleObeliskPiece.resolveBlock("charged_fulgurite", Blocks.SEA_LANTERN).defaultBlockState();
        BlockState indoorLantern = ZephyrGaleObeliskPiece.hangingLantern(
                ZephyrGaleObeliskPiece.resolveBlock("storm_ridge_lantern", Blocks.LANTERN));
        Block capacitorBlock = ZephyrGaleObeliskPiece.resolveBlock("storm_capacitor", Blocks.COPPER_BULB);
        BlockState chargedCapacitor = ZephyrGaleObeliskPiece.withIntProperty(
                capacitorBlock.defaultBlockState(), "charge_level", 3);
        BlockState turbineState = ZephyrGaleObeliskPiece.resolveBlock("simurgh_wind_turbine", Blocks.LIGHTNING_ROD).defaultBlockState();
        BlockState zephyrGlassGrass = ZephyrGaleObeliskPiece.resolveBlock("zephyr_glass_grass", Blocks.FERN).defaultBlockState();

        // 1. Foundation apron & clear air volume (dy = 0..14)
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                if (cheb == 6 && Math.abs(dx) > 4 && Math.abs(dz) > 4) {
                    continue;
                }
                if (cheb <= 5) {
                    ZephyrGaleObeliskPiece.fillDownwardSupport(
                            level, writeBox, this.originX, this.baseY, this.originZ,
                            dx, -1, dz, cheb == 5 ? overgrownStone : andesite);
                }
                for (int dy = 1; dy <= 14; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }
                if (cheb <= 3) {
                    setIfInChunk(level, writeBox, dx, 0, dz, (dx == 0 && dz == 0) ? chargedFulgurite : polishedAndesite);
                } else if (cheb == 4) {
                    setIfInChunk(level, writeBox, dx, 0, dz, overgrownStone);
                } else if (cheb == 5) {
                    if (dx == 0 && dz == -5) {
                        setIfInChunk(level, writeBox, dx, 0, dz, polishedAndesite);
                    } else {
                        boolean mossy = ((dx * 7 + dz * 13) & 3) == 0;
                        setIfInChunk(level, writeBox, dx, 0, dz, mossy ? overgrownStone : grassBlock);
                        if (!mossy && ((dx + dz) & 3) == 1 && dz < 3) {
                            setIfInChunk(level, writeBox, dx, 1, dz, zephyrGlassGrass);
                        }
                    }
                }
            }
        }

        // 2. 9x9 Andesite & Overgrown Stone Ground-Floor Workshop (dx = -4..4, dz = -4..4, dy = 1..4)
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                if (cheb == 4) {
                    boolean corner = Math.abs(dx) == 4 && Math.abs(dz) == 4;
                    if (corner) {
                        for (int dy = 1; dy <= 3; dy++) {
                            setIfInChunk(level, writeBox, dx, dy, dz, ashLogY);
                        }
                        setIfInChunk(level, writeBox, dx, 4, dz, polishedAndesite);
                        continue;
                    }
                    // Leeward North workshop doorway (dx = 0, dz = -4, dy = 1..2)
                    if (dz == -4 && dx == 0) {
                        setIfInChunk(level, writeBox, dx, 0, dz, polishedAndesite);
                        setIfInChunk(level, writeBox, dx, 1, dz, air);
                        setIfInChunk(level, writeBox, dx, 2, dz, air);
                        setIfInChunk(level, writeBox, dx, 3, dz, ashLogX);
                        setIfInChunk(level, writeBox, dx, 4, dz,
                                ZephyrGaleObeliskPiece.stair(Blocks.POLISHED_ANDESITE_STAIRS, Direction.SOUTH, Half.BOTTOM));
                        continue;
                    }
                    if (dz == -4 && Math.abs(dx) == 1) {
                        for (int dy = 1; dy <= 3; dy++) {
                            setIfInChunk(level, writeBox, dx, dy, dz, ashLogY);
                        }
                        setIfInChunk(level, writeBox, dx, 4, dz,
                                ZephyrGaleObeliskPiece.stair(Blocks.POLISHED_ANDESITE_STAIRS, Direction.SOUTH, Half.BOTTOM));
                        continue;
                    }

                    boolean window = ((Math.abs(dx) == 4 && Math.abs(dz) <= 1) || (dz == 4 && Math.abs(dx) == 2));
                    for (int dy = 1; dy <= 3; dy++) {
                        if (window && (dy == 2 || dy == 3)) {
                            setIfInChunk(level, writeBox, dx, dy, dz, stormGlass);
                        } else if (dy == 1) {
                            setIfInChunk(level, writeBox, dx, dy, dz, overgrownStone);
                        } else {
                            setIfInChunk(level, writeBox, dx, dy, dz, ((dx + dz + dy) % 3 == 0) ? overgrownStone : andesite);
                        }
                    }
                    Direction inward = (dz == -4) ? Direction.SOUTH
                            : (dz == 4 ? Direction.NORTH : (dx == -4 ? Direction.EAST : Direction.WEST));
                    setIfInChunk(level, writeBox, dx, 4, dz,
                            ZephyrGaleObeliskPiece.stair(Blocks.POLISHED_ANDESITE_STAIRS, inward, Half.BOTTOM));
                } else {
                    // Upper tower floor deck at dy = 4 (leaving ladder hatch open at (-2, 4, 0))
                    if (!(dx == -2 && dz == 0)) {
                        setIfInChunk(level, writeBox, dx, 4, dz, (Math.abs(dx) == 3 || Math.abs(dz) == 3) ? ashLogX : ashPlanks);
                    }
                }
            }
        }

        // 3. 7x7 Zephyr-Ash Planks & Zephyr-Ash Log Upper Weather-Watch Tower (dx = -3..3, dz = -3..3, dy = 5..9)
        for (int dy = 5; dy <= 9; dy++) {
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                    if (cheb < 3) {
                        continue;
                    }
                    boolean corner = Math.abs(dx) == 3 && Math.abs(dz) == 3;
                    if (corner) {
                        setIfInChunk(level, writeBox, dx, dy, dz, ashLogY);
                    } else if (dy == 9) {
                        setIfInChunk(level, writeBox, dx, dy, dz, (dz == -3 || dz == 3) ? ashLogX : ashLogZ);
                    } else if (dx == -3 && dz == 0) {
                        // Solid Zephyr-Ash Log spine backing the interior ladder!
                        setIfInChunk(level, writeBox, dx, dy, dz, ashLogY);
                    } else if (dz == 3 && dx == 0 && dy == 8) {
                        // Horizontal rotor drive-axle bearing through South wall!
                        setIfInChunk(level, writeBox, dx, dy, dz, ashLogZ);
                    } else {
                        boolean northEastWindow = ((dz == -3 && Math.abs(dx) <= 1) || (dx == 3 && Math.abs(dz) <= 1))
                                && (dy >= 6 && dy <= 8);
                        boolean westSouthWindow = ((dx == -3 && Math.abs(dz) == 1) || (dz == 3 && Math.abs(dx) == 1))
                                && (dy >= 6 && dy <= 8);
                        setIfInChunk(level, writeBox, dx, dy, dz, (northEastWindow || westSouthWindow) ? stormGlass : ashPlanks);
                    }
                }
            }
        }

        // Solid interior ladder spine from dy = 1..4 at (-3, dy, 0) + continuous interior ladder at (-2, 1..5, 0)
        for (int dy = 1; dy <= 4; dy++) {
            setIfInChunk(level, writeBox, -3, dy, 0, ashLogY);
        }
        for (int dy = 1; dy <= 5; dy++) {
            setIfInChunk(level, writeBox, -2, dy, 0, ladderEast);
        }

        // 4. Weathered Cut Copper Cupola Roof (dy = 10..13) Crowned with Simurgh Wind Turbine + Lightning Rod
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                if (cheb == 3) {
                    setIfInChunk(level, writeBox, dx, 10, dz, bottomWeatheredCopperSlab);
                } else {
                    setIfInChunk(level, writeBox, dx, 10, dz, weatheredCutCopper);
                }
                if (cheb <= 2) {
                    setIfInChunk(level, writeBox, dx, 11, dz,
                            (Math.abs(dx) == 2 && Math.abs(dz) == 2) ? bottomWeatheredCopperSlab : weatheredCutCopper);
                }
                if (cheb <= 1) {
                    setIfInChunk(level, writeBox, dx, 12, dz, weatheredCutCopper);
                }
            }
        }
        BlockPos turbinePos = new BlockPos(this.originX, this.baseY + 13, this.originZ);
        if (writeBox.isInside(turbinePos)) {
            level.setBlock(turbinePos, turbineState, Block.UPDATE_CLIENTS);
            try {
                level.scheduleTick(turbinePos, turbineState.getBlock(), 4);
            } catch (Throwable ignored) {
            }
        }
        setIfInChunk(level, writeBox, 0, 13, -1, lightningRod);

        // 5. 4 Exterior Zephyr-Ash Windmill Sail Arms Facing South (dz = 4, hub at (0, 8, 4))
        setIfInChunk(level, writeBox, 0, 8, 2, ashLogZ);
        setIfInChunk(level, writeBox, 0, 8, 4, ashLogZ);
        setIfInChunk(level, writeBox, 0, 8, 5, weatheredCutCopper);

        // Top Sail Arm (dy = 9..13)
        for (int dy = 9; dy <= 13; dy++) {
            setIfInChunk(level, writeBox, 0, dy, 4, ashLogY);
            setIfInChunk(level, writeBox, 1, dy, 4, ashFence);
        }
        // Bottom Sail Arm (dy = 3..7)
        for (int dy = 3; dy <= 7; dy++) {
            setIfInChunk(level, writeBox, 0, dy, 4, ashLogY);
            setIfInChunk(level, writeBox, -1, dy, 4, ashFence);
        }
        // East Sail Arm (dx = 1..5)
        for (int dx = 1; dx <= 5; dx++) {
            setIfInChunk(level, writeBox, dx, 8, 4, ashLogX);
            setIfInChunk(level, writeBox, dx, 7, 4, ashFence);
        }
        // West Sail Arm (dx = -5..-1)
        for (int dx = -5; dx <= -1; dx++) {
            setIfInChunk(level, writeBox, dx, 8, 4, ashLogX);
            setIfInChunk(level, writeBox, dx, 9, 4, ashFence);
        }

        // 6. Central Conductive Drive-Column, Indoor Storm Capacitor (charge_level = 3), Barrels, Crafting Table & Chest
        setIfInChunk(level, writeBox, 0, 1, 0, chargedCapacitor);
        setIfInChunk(level, writeBox, 0, 2, 0, chain);
        setIfInChunk(level, writeBox, 0, 3, 0, chain);
        setIfInChunk(level, writeBox, 0, 4, 0, chargedFulgurite);
        for (int dy = 5; dy <= 9; dy++) {
            setIfInChunk(level, writeBox, 0, dy, 0, dy == 8 ? chargedFulgurite : chain);
        }
        setIfInChunk(level, writeBox, 0, 8, 1, chain);

        // Workshop & observation furnishings
        setIfInChunk(level, writeBox, -3, 1, 2, ashBarrel);
        setIfInChunk(level, writeBox, -3, 1, 3, ashBarrel);
        setIfInChunk(level, writeBox, -2, 1, 3, ashBarrel);
        setIfInChunk(level, writeBox, 3, 1, 3, craftingTable);
        setIfInChunk(level, writeBox, 2, 5, -2, cartographyTable);
        setIfInChunk(level, writeBox, 2, 5, 2, ashBarrel);

        // Strictly INDOOR Storm-Ridge Lanterns (zero outdoor lanterns!)
        setIfInChunk(level, writeBox, -2, 3, -2, indoorLantern);
        setIfInChunk(level, writeBox, 2, 3, 2, indoorLantern);
        setIfInChunk(level, writeBox, 0, 9, -1, indoorLantern);

        ZephyrGaleObeliskPiece.placeChest(
                level, writeBox, random, ashChest,
                this.originX, this.baseY, this.originZ,
                2, 1, -3, Direction.SOUTH, STORM_VANE_WEATHER_MILL_LOOT);

        FenceConnectionHelper.connectFencesInBox(level, writeBox);
    }

    private void setIfInChunk(WorldGenLevel level, BoundingBox writeBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (writeBox.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }
}
