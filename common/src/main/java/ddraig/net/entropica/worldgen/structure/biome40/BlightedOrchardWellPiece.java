package ddraig.net.entropica.worldgen.structure.biome40;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.block.entity.DilutedEssenceFluidBlockEntity;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Pure-cube compact rural orchard well ({@code entropica:blighted_orchard_well}):
 * <ul>
 *   <li>Zero {@code materia_echo} wood and zero {@code necrotic_soil}.</li>
 *   <li>Zero stairs, slabs, fences, walls, or outdoor lanterns (100% pure cubes).</li>
 *   <li>Watertight {@code Mossy Stone Bricks} well shaft ({@code dy = -3..0}) filled with
 *       {@link EssenceType#BLIGHT} {@code DilutedEssenceFluidBlock}, sheltered by a 4-post
 *       {@code Blight-Thorn} roof with {@code Blight Fungal Cap Block} accents + 1 loot chest.</li>
 * </ul>
 */
public class BlightedOrchardWellPiece extends StructurePiece {

    public static final String PIECE_ID = "blighted_orchard_well_piece";

    private static final StructurePieceType FALLBACK_PIECE_TYPE = BlightedOrchardWellPiece::new;

    private static final ResourceKey<LootTable> CHEST_LOOT = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/blighted_orchard_well")
    );

    private final int originX;
    private final int baseY;
    private final int originZ;

    public BlightedOrchardWellPiece(int originX, int baseY, int originZ) {
        super(resolvePieceType(), 0, new BoundingBox(
                originX - 4, baseY - 4, originZ - 4,
                originX + 4, baseY + 7, originZ + 4
        ));
        this.originX = originX;
        this.baseY = baseY;
        this.originZ = originZ;
    }

    public BlightedOrchardWellPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(resolvePieceType(), tag);
        this.originX = tag.getIntOr("OriginX", this.boundingBox.minX() + 4);
        this.baseY = tag.getIntOr("BaseY", this.boundingBox.minY() + 4);
        this.originZ = tag.getIntOr("OriginZ", this.boundingBox.minZ() + 4);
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

    public BlockPos getWellsideChestPos() {
        return new BlockPos(this.originX + 3, this.baseY + 1, this.originZ);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BoundingBox writeBox = BlightedOrchardCottagePiece.intersectBoxes(this.boundingBox, chunkBox);
        if (writeBox == null) {
            return;
        }

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState mossyBricks = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        BlockState stoneBricks = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState mudBricks = Blocks.MUD_BRICKS.defaultBlockState();

        Block thornLogBlock = BlightedOrchardCottagePiece.resolveBlock("blight_thorn_log", Blocks.DARK_OAK_LOG);
        Block strippedThornLogBlock = BlightedOrchardCottagePiece.resolveBlock("stripped_blight_thorn_log", Blocks.STRIPPED_DARK_OAK_LOG);
        Block thornPlanksBlock = BlightedOrchardCottagePiece.resolveBlock("blight_thorn_planks", Blocks.SPRUCE_PLANKS);
        Block thornBarrelBlock = BlightedOrchardCottagePiece.resolveBlock("blight_thorn_barrel", Blocks.BARREL);
        Block thornChestBlock = BlightedOrchardCottagePiece.resolveBlock("blight_thorn_chest", Blocks.CHEST);

        BlockState thornLogY = BlightedOrchardCottagePiece.axisLog(thornLogBlock, Direction.Axis.Y);
        BlockState strippedLogX = BlightedOrchardCottagePiece.axisLog(strippedThornLogBlock, Direction.Axis.X);
        BlockState thornPlanks = thornPlanksBlock.defaultBlockState();

        BlockState barkMulch = BlightedOrchardCottagePiece.resolveBlock("blighted_bark_mulch", Blocks.PODZOL).defaultBlockState();
        BlockState fungiCapBlock = BlightedOrchardCottagePiece.resolveBlock("blight_fungal_cap_block", Blocks.MOSS_BLOCK).defaultBlockState();
        BlockState blossomBell = BlightedOrchardCottagePiece.resolveBlock("blight_blossom_bell", Blocks.DANDELION).defaultBlockState();
        BlockState essenceState = BlightedOrchardCottagePiece.resolveBlock("diluted_essence_fluid_block", Blocks.WATER).defaultBlockState();

        // 7x7 Paved Apron & Support (dx, dz in -3..+3)
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                BlightedOrchardCottagePiece.fillDownwardSupport(level, writeBox, this.originX, this.baseY, this.originZ, dx, -1, dz, dirt);
                for (int dy = 1; dy <= 6; dy++) {
                    setIfInChunk(level, writeBox, dx, dy, dz, air);
                }
                if (Math.abs(dx) <= 3 && Math.abs(dz) <= 3) {
                    setIfInChunk(level, writeBox, dx, 0, dz, ((dx + dz) & 1) == 0 ? mossyBricks : mudBricks);
                } else {
                    setIfInChunk(level, writeBox, dx, 0, dz, barkMulch);
                }
            }
        }

        // Watertight 5x5 Well Shaft (dx, dz in -2..+2, dy = -3..+1) holding 3x3 Blight Diluted Essence
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                boolean rim = (Math.abs(dx) == 2 || Math.abs(dz) == 2);
                setIfInChunk(level, writeBox, dx, -3, dz, mossyBricks);
                for (int dy = -2; dy <= 0; dy++) {
                    if (rim) {
                        setIfInChunk(level, writeBox, dx, dy, dz, ((dx + dy + dz) & 1) == 0 ? mossyBricks : stoneBricks);
                    } else {
                        placeBlightEssenceFluid(level, writeBox, dx, dy, dz, essenceState);
                    }
                }
                if (rim) {
                    setIfInChunk(level, writeBox, dx, 1, dz, mossyBricks);
                }
            }
        }

        // Four Corner Blight-Thorn Posts (dy = 2..3) + Windlass Axle + Pure-Cube Roof (dy = 4..5)
        for (int cx : new int[]{-2, 2}) {
            for (int cz : new int[]{-2, 2}) {
                setIfInChunk(level, writeBox, cx, 2, cz, thornLogY);
                setIfInChunk(level, writeBox, cx, 3, cz, thornLogY);
            }
        }
        for (int dx = -1; dx <= 1; dx++) {
            setIfInChunk(level, writeBox, dx, 3, 0, strippedLogX);
        }

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (Math.abs(dx) == 3 && Math.abs(dz) == 3) {
                    continue;
                }
                setIfInChunk(level, writeBox, dx, 4, dz, ((dx + dz) % 4 == 0) ? fungiCapBlock : thornPlanks);
            }
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                setIfInChunk(level, writeBox, dx, 5, dz, (dx == 0 && dz == 0) ? fungiCapBlock : thornPlanks);
            }
        }

        // Wellside Blight-Thorn Barrel, Loot Chest & Blight-Blossom Bells
        setIfInChunk(level, writeBox, -3, 1, 0, BlightedOrchardCottagePiece.configureBarrel(thornBarrelBlock, Direction.UP));
        BlightedOrchardCottagePiece.placeLootChest(level, writeBox, random, thornChestBlock, getWellsideChestPos(), Direction.EAST, CHEST_LOOT);
        setIfInChunk(level, writeBox, -4, 1, -2, blossomBell);
        setIfInChunk(level, writeBox, 4, 1, 2, blossomBell);
    }

    private void placeBlightEssenceFluid(WorldGenLevel level, BoundingBox writeBox,
                                         int dx, int dy, int dz, BlockState essenceState) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (!writeBox.isInside(pos)) {
            return;
        }
        level.setBlock(pos, essenceState, Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(pos) instanceof DilutedEssenceFluidBlockEntity be) {
            be.setEssenceType(EssenceType.BLIGHT);
            be.addCharge(64);
        }
    }

    private void setIfInChunk(WorldGenLevel level, BoundingBox writeBox, int dx, int dy, int dz, BlockState state) {
        BlockPos pos = new BlockPos(this.originX + dx, this.baseY + dy, this.originZ + dz);
        if (writeBox.isInside(pos)) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }
}
