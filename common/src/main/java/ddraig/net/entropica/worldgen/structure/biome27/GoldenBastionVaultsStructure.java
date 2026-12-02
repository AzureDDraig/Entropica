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
 * Biome #27 ({@code 3.27 Luminous Crags}) Structure B (2 of 4):
 * {@code Vaults of the Golden Bastion} ({@code entropica:golden_bastion_vaults}).
 *
 * <p>Sites inside high mountain peaks ({@code surfaceCenter >= 124}) in {@code entropica:luminous_crags},
 * anchoring its {@code 136 x 92} modular {@code 14}-room mountain bastion hall deep within the crag mass
 * ({@code baseY = Mth.clamp(..., 84, 152)}), with a crystal-framed cliffside/slope gallery vestibule and
 * grand staircase ascending cleanly toward the South mountain slope.</p>
 *
 * <p>Strictly {@code 0} Cores, {@code 0} Anchors, {@code 0} keys, {@code 0} portcullises, and {@code 0} censers.
 * Contains {@code 6} loot chests ({@code 4} cache + {@code 2} treasury) and {@code 4} mountain bastion spawners.</p>
 */
public class GoldenBastionVaultsStructure extends Structure {

    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "golden_bastion_vaults");

    public static final MapCodec<GoldenBastionVaultsStructure> CODEC =
            simpleCodec(GoldenBastionVaultsStructure::new);

    public GoldenBastionVaultsStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunkPos = context.chunkPos();
        int midX = chunkPos.getMiddleBlockX();
        int midZ = chunkPos.getMiddleBlockZ();

        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        for (int i = 0; i < ddraig.net.entropica.worldgen.structure.StructureSiteFinder.SPIRAL_16.length; i++) {
            int originX = midX + ddraig.net.entropica.worldgen.structure.StructureSiteFinder.SPIRAL_16[i][0];
            int originZ = midZ + ddraig.net.entropica.worldgen.structure.StructureSiteFinder.SPIRAL_16[i][1];

            int surfaceCenter = context.chunkGenerator().getFirstOccupiedHeight(
                    originX, originZ, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            if (surfaceCenter < 98) {
                continue;
            }
            if (!ddraig.net.entropica.worldgen.structure.StructureSiteFinder.isValidStructureBiome(context, originX, surfaceCenter, originZ)) {
                continue;
            }

            int floorCenter = context.chunkGenerator().getFirstOccupiedHeight(
                    originX, originZ, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
            if (floorCenter <= seaLevel + 4 || surfaceCenter - floorCenter > 4) {
                continue;
            }

            int surfaceNorth = context.chunkGenerator().getFirstOccupiedHeight(
                    originX, originZ - 48, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            int surfaceWest = context.chunkGenerator().getFirstOccupiedHeight(
                    originX - 36, originZ, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            int surfaceEast = context.chunkGenerator().getFirstOccupiedHeight(
                    originX + 36, originZ, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            if (surfaceNorth < 84 || surfaceWest < 82 || surfaceEast < 82) {
                continue;
            }

            int surfaceSouth = context.chunkGenerator().getFirstOccupiedHeight(
                    originX, originZ + 60, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            int floorSouth = context.chunkGenerator().getFirstOccupiedHeight(
                    originX, originZ + 60, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
            if (floorSouth <= seaLevel + 1 || surfaceSouth - floorSouth > 4) {
                continue;
            }

            int targetFromPeak = surfaceCenter - 30;
            int targetFromSlope = surfaceSouth - 16;
            int rawBaseY = Math.min(targetFromPeak, Math.max(targetFromPeak - 10, targetFromSlope));
            int baseY = Mth.clamp(rawBaseY, 68, 152);

            int minInteriorRoofCover = Math.min(surfaceCenter, surfaceNorth);
            if (baseY + 20 > minInteriorRoofCover) {
                baseY = Math.max(68, minInteriorRoofCover - 22);
            }
            if (baseY + 33 >= context.heightAccessor().getMaxY()
                    || baseY - 10 <= context.heightAccessor().getMinY() + 4) {
                continue;
            }

            final int finalOriginX = originX;
            final int finalBaseY = baseY;
            final int finalOriginZ = originZ;
            BlockPos stubPos = new BlockPos(finalOriginX, surfaceCenter, finalOriginZ);

            return Optional.of(new GenerationStub(stubPos, builder -> {
                for (GoldenBastionVaultsPiece.RoomType room : GoldenBastionVaultsPiece.RoomType.values()) {
                    builder.addPiece(new GoldenBastionVaultsPiece(finalOriginX, finalBaseY, finalOriginZ, room));
                }
            }));
        }
        return Optional.empty();
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.GOLDEN_BASTION_VAULTS.isPresent()) {
            return ModStructures.GOLDEN_BASTION_VAULTS.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(ID);
    }
}
