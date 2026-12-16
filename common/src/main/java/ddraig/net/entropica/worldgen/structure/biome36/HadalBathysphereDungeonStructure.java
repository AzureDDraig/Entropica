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
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * Biome #36 ({@code 3.36 Cold Abyssal Chasm} — Overworld Caves, Pure {@code Abyss + Taiga} Materia)
 * Multi-Story Subterranean Mega-Dungeon:
 * {@code Integrated Hadal Bathysphere & Root-Panopticon Citadel} ({@code entropica:hadal_bathysphere_dungeon}).
 *
 * <p>Spans {@code 97} blocks West-East ({@code dx = -44..+52}) x {@code 67} blocks North-South
 * ({@code dz = -26..+40}) x {@code 41} blocks vertically ({@code dy = -24..+16}) around subterranean
 * {@code baseY} clamped to {@code [-28, -10]} ({@code mean ≈ -18}), fusing three architectural wings
 * wall-to-wall and floor-to-ceiling around a glowing central bioluminescent chasm:</p>
 * <ul>
 *   <li><b>Upper Story ({@code dy = 0..+16}, Rooms 0..8)</b>: {@code Blue Ice} sluice lock, three
 *       flooded heavy-water {@code Soul Sand} bubble-curtain airlocks, gabled {@code Barrow Black-Pine}
 *       decompression hall, {@code Abyss Glass} tower cistern holding {@code 27} blocks of live
 *       {@code EssenceType.ABYSS} {@code Diluted Essence Fluid}, domed {@code Abyss Glass} bathysphere
 *       rotunda, roofed chasm viaduct gallery, colossal calcified {@code Petrified Stone-Pine} root-crowned
 *       citadel hall, bioluminescent {@code Abyssal Lantern-Cap} spore gallery, and a cracked-slate
 *       false-wall reliquary.</li>
 *   <li><b>Mid Story ({@code dy = -22..0}, Rooms 9..14)</b>: Central bioluminescent chasm shaft cascading
 *       South into the Moon-Pool, wrap-around West &amp; East panoramic {@code Abyss Glass} panopticon
 *       galleries, vertical dual {@code Soul Sand} + {@code Magma Block} diving-bell bubble elevator shaft,
 *       and symmetric enclosed West &amp; East grand staircases.</li>
 *   <li><b>Lower Story ({@code dy = -24..-1}, Rooms 15..17)</b>: Calcified North root undervault &amp;
 *       bridge, roofed Leviathan Moon-Pool Arena guarded by a persistent {@code Glacial Hydra} or
 *       {@code Void Sea Serpent}, and a pressurized ocean-teal {@code Abyss Glass} Grand Diving-Bell
 *       Sanctum housing {@code 3} {@code barrow_pine_chest}s ({@code 8} total chests across the citadel).</li>
 * </ul>
 *
 * <p>All {@code 18} {@link HadalBathysphereDungeonPiece.RoomType} bounding boxes are strictly pairwise-disjoint,
 * all {@code barrow_pine_fence} railings are cleanly connected, and strictly {@code 0} outdoor lanterns exist.</p>
 */
public class HadalBathysphereDungeonStructure extends Structure {

    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "hadal_bathysphere_dungeon");

    public static final MapCodec<HadalBathysphereDungeonStructure> CODEC =
            simpleCodec(HadalBathysphereDungeonStructure::new);

    public HadalBathysphereDungeonStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunkPos = context.chunkPos();
        int midX = chunkPos.getMiddleBlockX();
        int midZ = chunkPos.getMiddleBlockZ();

        int minY = context.heightAccessor().getMinY();
        int maxY = context.heightAccessor().getMaxY();
        int jitter = context.random().nextIntBetweenInclusive(-4, 4);
        int preferredBaseY = Mth.clamp(-18 + jitter, -28, -10);
        int[] candidateBaseYs = new int[]{preferredBaseY, -18, -22, -14, -26, -10};

        // SPIRAL_16 keeps origin within +/-16 of chunk center so all 18 rooms
        // [-44..+52] x [-26..+40] remain strictly within +/-68 < +/-128 blocks of StructureStart's chunk
        for (int i = 0; i < StructureSiteFinder.SPIRAL_16.length; i++) {
            int originX = midX + StructureSiteFinder.SPIRAL_16[i][0];
            int originZ = midZ + StructureSiteFinder.SPIRAL_16[i][1];

            int oceanFloorCenter = context.chunkGenerator().getFirstOccupiedHeight(
                    originX, originZ, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
            int oceanFloorEast = context.chunkGenerator().getFirstOccupiedHeight(
                    originX + 24, originZ, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
            int oceanFloorSouth = context.chunkGenerator().getFirstOccupiedHeight(
                    originX, originZ + 32, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
            int minRoofCoverY = Math.min(oceanFloorCenter, Math.min(oceanFloorEast, oceanFloorSouth));

            for (int rawCandY : candidateBaseYs) {
                int baseY = Mth.clamp(rawCandY, -28, -10);
                if (baseY - 24 <= minY + 3 || baseY + 16 >= maxY - 4) {
                    continue;
                }
                // Keep even the highest Petrified Stone-Pine root crown (baseY + 16) safely underground below terrain / seabed
                if (minRoofCoverY > 0 && baseY + 16 > minRoofCoverY - 4) {
                    continue;
                }
                if (!StructureSiteFinder.isValidStructureBiome(context, originX, baseY, originZ)) {
                    continue;
                }

                final int finalOriginX = originX;
                final int finalBaseY = baseY;
                final int finalOriginZ = originZ;
                // Anchor stubPos at finalBaseY inside the subterranean Cold Abyssal Chasm biome
                BlockPos stubPos = new BlockPos(finalOriginX, finalBaseY, finalOriginZ);

                return Optional.of(new GenerationStub(stubPos, builder -> {
                    for (HadalBathysphereDungeonPiece.RoomType room : HadalBathysphereDungeonPiece.RoomType.values()) {
                        builder.addPiece(new HadalBathysphereDungeonPiece(finalOriginX, finalBaseY, finalOriginZ, room));
                    }
                }));
            }
        }

        return Optional.empty();
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.HADAL_BATHYSPHERE_DUNGEON.isPresent()) {
            return ModStructures.HADAL_BATHYSPHERE_DUNGEON.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getOptional(ID).orElse(StructureType.JIGSAW);
    }
}
