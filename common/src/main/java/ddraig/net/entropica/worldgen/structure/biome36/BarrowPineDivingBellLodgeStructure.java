package ddraig.net.entropica.worldgen.structure.biome36;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import ddraig.net.entropica.worldgen.structure.StructureSiteFinder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * Biome #36 ({@code 3.36 Cold Abyssal Chasm} — Overworld Caves, Pure {@code Abyss + Taiga} Materia)
 * Approved Subterranean Landmark Structure A:
 * {@code Barrow-Pine Diving Bell-Lodge} ({@code entropica:barrow_pine_diving_bell_lodge}, {@code 17 x 15 x 11}).
 *
 * <p>Anchors inside deep subterranean caverns and flooded chasm shelves ({@code Y = -46..16}),
 * scanning {@code getBaseColumn} from {@code Y = 18} down to {@code Y = -46} for a {@code >= 6}-block
 * air/water cavern pocket over solid stone/slate (falling back cleanly to {@code Y = -24} if uncarved).
 * Features a straight {@code 90°} {@code Barrow Black-Pine} &amp; {@code Deep-Sea Slate} explorer lodge
 * beside a {@code Blue Ice}-rimmed cavern pool, connected {@code barrow_pine_fence} dock railings,
 * an indoor moon-pool diving hatch over a {@code Soul Sand} bubble column, {@code Abyss Glass} viewing
 * windows, strictly indoor-only lanterns ({@code 0} outdoor lanterns!), and {@code 2} loot chests.</p>
 */
public class BarrowPineDivingBellLodgeStructure extends Structure {

    public static final MapCodec<BarrowPineDivingBellLodgeStructure> CODEC =
            simpleCodec(BarrowPineDivingBellLodgeStructure::new);

    private static final int[][] CAVE_PROBE_OFFSETS = {
            {0, 0},
            {-8, 0}, {8, 0}, {0, -8}, {0, 8},
            {-8, -8}, {8, -8}, {-8, 8}, {8, 8}
    };

    public BarrowPineDivingBellLodgeStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunkPos = context.chunkPos();
        int midX = chunkPos.getMiddleBlockX();
        int midZ = chunkPos.getMiddleBlockZ();
        int minY = context.heightAccessor().getMinY();
        int maxY = context.heightAccessor().getMaxY();

        int chosenX = midX;
        int chosenZ = midZ;
        Integer foundFloorY = null;

        for (int[] offset : CAVE_PROBE_OFFSETS) {
            int cx = midX + offset[0];
            int cz = midZ + offset[1];
            Integer pocketY = scanSubterraneanPocket(context, cx, cz);
            if (pocketY != null && StructureSiteFinder.isValidStructureBiome(context, cx, pocketY + 2, cz)) {
                chosenX = cx;
                chosenZ = cz;
                foundFloorY = pocketY;
                break;
            }
        }

        int baseY;
        if (foundFloorY != null) {
            baseY = Mth.clamp(foundFloorY, -46, 16);
        } else {
            if (!StructureSiteFinder.isValidStructureBiome(context, midX, -22, midZ)
                    || hasLavaHazardNearFallback(context, midX, midZ, -24)) {
                return Optional.empty();
            }
            baseY = -24;
        }

        if (baseY - 8 <= minY || baseY + 13 >= maxY) {
            return Optional.empty();
        }

        final int originX = chosenX;
        final int finalBaseY = baseY;
        final int originZ = chosenZ;
        BlockPos anchorPos = new BlockPos(originX, finalBaseY + 2, originZ);
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new BarrowPineDivingBellLodgePiece(originX, finalBaseY, originZ))));
    }

    private static Integer scanSubterraneanPocket(GenerationContext context, int cx, int cz) {
        NoiseColumn col = context.chunkGenerator().getBaseColumn(
                cx, cz, context.heightAccessor(), context.randomState());
        if (col == null) {
            return null;
        }
        for (int y = 18; y >= -46; y--) {
            BlockState ground = col.getBlock(y);
            if (!isSolidCaveFloor(ground)) {
                continue;
            }
            boolean clearPocket = true;
            for (int dy = 1; dy <= 6; dy++) {
                BlockState above = col.getBlock(y + dy);
                if (!isCaveAirOrWater(above)) {
                    clearPocket = false;
                    break;
                }
            }
            if (clearPocket) {
                return Math.min(y, 16);
            }
        }
        return null;
    }

    private static boolean hasLavaHazardNearFallback(GenerationContext context, int cx, int cz, int fallbackY) {
        NoiseColumn col = context.chunkGenerator().getBaseColumn(
                cx, cz, context.heightAccessor(), context.randomState());
        if (col == null) {
            return false;
        }
        BlockState base = col.getBlock(fallbackY);
        if (base.isAir() && col.getBlock(fallbackY - 4).isAir()) {
            return true;
        }
        for (int y = fallbackY - 4; y <= fallbackY + 8; y++) {
            if (col.getBlock(y).is(Blocks.LAVA)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isSolidCaveFloor(BlockState state) {
        return !state.isAir()
                && state.getFluidState().isEmpty()
                && !state.is(Blocks.BEDROCK)
                && !state.is(Blocks.LAVA);
    }

    private static boolean isCaveAirOrWater(BlockState state) {
        return state.isAir() || state.is(Blocks.WATER);
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.BARROW_PINE_DIVING_BELL_LODGE.isPresent()) {
            return ModStructures.BARROW_PINE_DIVING_BELL_LODGE.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "barrow_pine_diving_bell_lodge"));
    }
}
