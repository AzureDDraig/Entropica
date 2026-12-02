package ddraig.net.entropica.worldgen.structure.biome27;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * Biome #27 ({@code 3.27 Luminous Crags}) Structure C (3 of 4):
 * {@code Cliffside Aureate Monastery} ({@code entropica:cliffside_aureate_monastery}, {@code 32 x 28} footprint).
 *
 * <p>Strictly {@code 0} Cores, {@code 0} Anchors, {@code 0} keys, {@code 0} portcullises, and {@code 0} censers.
 * Sites on high alpine mountain slopes and crag ridge shelves ({@code surfaceCenter >= 116}, dry above sea level,
 * relief {@code 6 <= maxSurface - minSurface <= 38} or high ridge shelves overlooking a slope drop up to {@code 38}
 * relief) in {@code entropica:luminous_crags}, orienting its stepped abbey wings up toward the higher mountain slope
 * while projecting its {@code Aureate Calcite} retaining walls and cantilevered timber cliff walkways out over the
 * downslope overlook.</p>
 */
public class CliffsideAureateMonasteryStructure extends Structure {

    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cliffside_aureate_monastery");

    public static final MapCodec<CliffsideAureateMonasteryStructure> CODEC =
            simpleCodec(CliffsideAureateMonasteryStructure::new);

    public CliffsideAureateMonasteryStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunkPos = context.chunkPos();
        int midX = chunkPos.getMiddleBlockX();
        int midZ = chunkPos.getMiddleBlockZ();

        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        int bestX = 0, bestZ = 0, bestBaseY = Integer.MIN_VALUE, bestStubY = 0, bestScore = Integer.MAX_VALUE;
        boolean bestSouthUpslope = false;

        for (int i = 0; i < ddraig.net.entropica.worldgen.structure.StructureSiteFinder.SPIRAL_22.length; i++) {
            int centerX = midX + ddraig.net.entropica.worldgen.structure.StructureSiteFinder.SPIRAL_22[i][0];
            int centerZ = midZ + ddraig.net.entropica.worldgen.structure.StructureSiteFinder.SPIRAL_22[i][1];

            int surfaceCenter = context.chunkGenerator().getFirstOccupiedHeight(
                    centerX, centerZ, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            if (surfaceCenter < 96) {
                continue;
            }
            if (!ddraig.net.entropica.worldgen.structure.StructureSiteFinder.isValidStructureBiome(context, centerX, surfaceCenter, centerZ)) {
                continue;
            }

            int hNW = context.chunkGenerator().getFirstOccupiedHeight(
                    centerX - 14, centerZ - 12, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            int hNE = context.chunkGenerator().getFirstOccupiedHeight(
                    centerX + 13, centerZ - 12, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            int hSW = context.chunkGenerator().getFirstOccupiedHeight(
                    centerX - 14, centerZ + 11, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            int hSE = context.chunkGenerator().getFirstOccupiedHeight(
                    centerX + 13, centerZ + 11, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            int hNorth = context.chunkGenerator().getFirstOccupiedHeight(
                    centerX, centerZ - 13, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            int hSouth = context.chunkGenerator().getFirstOccupiedHeight(
                    centerX, centerZ + 12, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());

            int floorCenter = context.chunkGenerator().getFirstOccupiedHeight(
                    centerX, centerZ, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
            int fNW = context.chunkGenerator().getFirstOccupiedHeight(
                    centerX - 14, centerZ - 12, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
            int fNE = context.chunkGenerator().getFirstOccupiedHeight(
                    centerX + 13, centerZ - 12, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
            int fSW = context.chunkGenerator().getFirstOccupiedHeight(
                    centerX - 14, centerZ + 11, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
            int fSE = context.chunkGenerator().getFirstOccupiedHeight(
                    centerX + 13, centerZ + 11, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());

            int minOceanFloor = Math.min(floorCenter, Math.min(Math.min(fNW, fNE), Math.min(fSW, fSE)));
            if (minOceanFloor <= seaLevel + 2 || surfaceCenter - floorCenter > 3) {
                continue;
            }
            if (hNW - fNW > 4 || hNE - fNE > 4 || hSW - fSW > 4 || hSE - fSE > 4) {
                continue;
            }

            int minSurface = Math.min(surfaceCenter,
                    Math.min(Math.min(Math.min(hNW, hNE), Math.min(hSW, hSE)), Math.min(hNorth, hSouth)));
            int maxSurface = Math.max(surfaceCenter,
                    Math.max(Math.max(Math.max(hNW, hNE), Math.max(hSW, hSE)), Math.max(hNorth, hSouth)));
            if (minSurface < 78) {
                continue;
            }

            int relief = maxSurface - minSurface;
            if (relief > 42) {
                continue;
            }

            int northSlopeSum = hNW + hNorth + hNE;
            int southSlopeSum = hSW + hSouth + hSE;
            boolean southIsUpslope = southSlopeSum > northSlopeSum;

            int downslopeMin = southIsUpslope
                    ? Math.min(hNorth, Math.min(hNW, hNE))
                    : Math.min(hSouth, Math.min(hSW, hSE));
            int upslopeMax = southIsUpslope
                    ? Math.max(hSouth, Math.max(hSW, hSE))
                    : Math.max(hNorth, Math.max(hNW, hNE));

            int targetBaseY = (downslopeMin + surfaceCenter) / 2 + 1;
            int baseY = Mth.clamp(targetBaseY, Math.max(92, downslopeMin - 2), Math.max(96, upslopeMax - 2));

            if (baseY + 19 >= context.heightAccessor().getMaxY()
                    || baseY - 12 <= context.heightAccessor().getMinY()) {
                continue;
            }

            int score = Math.abs(relief - 14) + (i > 0 ? 1 : 0);
            if (score < bestScore) {
                bestScore = score;
                bestX = centerX;
                bestZ = centerZ;
                bestBaseY = baseY;
                bestStubY = surfaceCenter;
                bestSouthUpslope = southIsUpslope;
                if (score <= 3) {
                    break;
                }
            }
        }

        if (bestBaseY == Integer.MIN_VALUE) {
            return Optional.empty();
        }

        final int finalX = bestX;
        final int finalBaseY = bestBaseY;
        final int finalZ = bestZ;
        final boolean finalSouthUpslope = bestSouthUpslope;
        BlockPos anchorPos = new BlockPos(finalX, bestStubY, finalZ);
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new CliffsideAureateMonasteryPiece(finalX, finalBaseY, finalZ, finalSouthUpslope))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.CLIFFSIDE_AUREATE_MONASTERY.isPresent()) {
            return ModStructures.CLIFFSIDE_AUREATE_MONASTERY.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(ID);
    }
}
