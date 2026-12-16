package ddraig.net.entropica.worldgen.feature.biome40;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #40 Feature #10: Tumbled Orchard Boundary Wall ({@code blighted_orchard_boundary_wall}).
 * Pure-cube rural dry-stone boundary wall of {@code Mossy Cobblestone}, {@code Cobblestone},
 * {@code Tuff}, and {@code Packed Mud} (zero non-cube walls/slabs/stairs!).
 */
public class TumbledOrchardBoundaryWallFeature extends Feature<NoneFeatureConfiguration> {

    public TumbledOrchardBoundaryWallFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        boolean alongX = random.nextBoolean();
        int len = 6 + random.nextInt(3);
        int start = -(len / 2);
        int ox = origin.getX();
        int oz = origin.getZ();

        int anchorY = Biome40FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 8);
        if (anchorY == Integer.MIN_VALUE) {
            return false;
        }

        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState packedMud = Blocks.PACKED_MUD.defaultBlockState();
        BlockState mulch = Biome40FeatureHelper.blightedBarkMulch();
        BlockState bell = Biome40FeatureHelper.blightBlossomBell();

        int placed = 0;
        for (int i = start; i < start + len; i++) {
            if (i == 0 && random.nextInt(3) == 0) {
                continue; // tumbled stile gap
            }
            int wx = ox + (alongX ? i : 0);
            int wz = oz + (alongX ? 0 : i);
            int gy = Biome40FeatureHelper.findGroundYNear(level, center, cursor, wx, anchorY, wz, 2, 2);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - anchorY) > 2) {
                continue;
            }
            int h = (Math.abs(i) == len / 2) ? 2 : (1 + random.nextInt(2));
            for (int y = 1; y <= h; y++) {
                BlockState stone = switch (random.nextInt(4)) {
                    case 0 -> mossyCobble;
                    case 1 -> cobble;
                    case 2 -> tuff;
                    default -> packedMud;
                };
                Biome40FeatureHelper.safeSetSoft(level, center, cursor, wx, gy + y, wz, stone);
            }
            int sideOff = random.nextBoolean() ? 1 : -1;
            int mx = wx + (alongX ? 0 : sideOff);
            int mz = wz + (alongX ? sideOff : 0);
            int mgy = Biome40FeatureHelper.findGroundYNear(level, center, cursor, mx, gy, mz, 1, 2);
            if (mgy != Integer.MIN_VALUE) {
                Biome40FeatureHelper.safeSetBlock(level, center, cursor, mx, mgy, mz, mulch);
                if (random.nextInt(3) == 0) {
                    Biome40FeatureHelper.safeSetSoft(level, center, cursor, mx, mgy + 1, mz, bell);
                }
            }
            placed++;
        }
        return placed >= 3;
    }
}
