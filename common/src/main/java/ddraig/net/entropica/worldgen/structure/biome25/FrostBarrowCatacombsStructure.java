package ddraig.net.entropica.worldgen.structure.biome25;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * Biome #25 ({@code 3.25 Frost-Tomb Barrow}) Signature Multi-Piece Subterranean Passage-Grave Dungeon:
 * {@code Grand Frost-Barrow Catacombs} ({@code 156} blocks North-South x {@code 96} blocks West-East x {@code 34} tall,
 * {@code 16} pairwise-disjoint modular rooms, {@code 8} hostile mob spawners, {@code 6} tomb chests,
 * {@code 24+} {@code Ancient Barrow Burial Urns}, {@code 16+} {@code Frost-Draft Trap Stones}, and a
 * persistent {@code Barrow Wight Golem} guarding the open corbelled stone archway into the Inner Burial Chamber).
 *
 * <p>Contains strictly ZERO Core blocks, ZERO Anchor blocks, ZERO portcullises, ZERO keys/locks, and ZERO censers.</p>
 */
public class FrostBarrowCatacombsStructure extends Structure {

    public static final MapCodec<FrostBarrowCatacombsStructure> CODEC =
            simpleCodec(FrostBarrowCatacombsStructure::new);

    public FrostBarrowCatacombsStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunkPos = context.chunkPos();
        int midX = chunkPos.getMiddleBlockX();
        int midZ = chunkPos.getMiddleBlockZ();

        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        int bestX = 0, bestZ = 0, bestBaseY = Integer.MIN_VALUE, bestStubY = 0, bestSlope = Integer.MAX_VALUE;
        for (int i = 0; i < ddraig.net.entropica.worldgen.structure.StructureSiteFinder.SPIRAL_16.length; i++) {
            int ox = midX + ddraig.net.entropica.worldgen.structure.StructureSiteFinder.SPIRAL_16[i][0];
            int oz = midZ + ddraig.net.entropica.worldgen.structure.StructureSiteFinder.SPIRAL_16[i][1];

            int surfaceCenter = context.chunkGenerator().getFirstOccupiedHeight(
                    ox, oz, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            if (!ddraig.net.entropica.worldgen.structure.StructureSiteFinder.isValidStructureBiome(context, ox, surfaceCenter, oz)) {
                continue;
            }

            int entranceX = ox;
            int entranceZ = oz + 62;
            int surfaceEntrance = context.chunkGenerator().getFirstOccupiedHeight(
                    entranceX, entranceZ, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            int floorEntrance = context.chunkGenerator().getFirstOccupiedHeight(
                    entranceX, entranceZ, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());

            if (surfaceEntrance < seaLevel + 1 || surfaceEntrance - floorEntrance > 2) {
                continue;
            }

            int hWest = context.chunkGenerator().getFirstOccupiedHeight(
                    entranceX - 8, entranceZ, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            int hEast = context.chunkGenerator().getFirstOccupiedHeight(
                    entranceX + 8, entranceZ, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            int slope = Math.max(Math.abs(hWest - surfaceEntrance), Math.abs(hEast - surfaceEntrance));
            if (slope > 16) {
                continue;
            }

            int baseY = surfaceEntrance;
            if (baseY + 14 >= context.heightAccessor().getMaxY()
                    || baseY - 24 <= context.heightAccessor().getMinY() + 4) {
                continue;
            }

            if (slope < bestSlope) {
                bestSlope = slope;
                bestX = ox;
                bestZ = oz;
                bestBaseY = baseY;
                bestStubY = surfaceCenter;
                if (slope <= 3) {
                    break;
                }
            }
        }

        if (bestBaseY == Integer.MIN_VALUE) {
            return Optional.empty();
        }

        final int finalOriginX = bestX;
        final int finalBaseY = bestBaseY;
        final int finalOriginZ = bestZ;
        BlockPos stubPos = new BlockPos(finalOriginX, bestStubY, finalOriginZ);
        return Optional.of(new GenerationStub(stubPos, builder -> {
            for (FrostBarrowCatacombsPiece.RoomType room : FrostBarrowCatacombsPiece.RoomType.values()) {
                builder.addPiece(new FrostBarrowCatacombsPiece(finalOriginX, finalBaseY, finalOriginZ, room));
            }
        }));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.FROST_BARROW_CATACOMBS.isPresent()) {
            return ModStructures.FROST_BARROW_CATACOMBS.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "frost_barrow_catacombs"));
    }
}
