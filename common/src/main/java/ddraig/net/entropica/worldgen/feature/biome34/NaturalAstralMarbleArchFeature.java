package ddraig.net.entropica.worldgen.feature.biome34;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #34 Feature #9: Natural Astral-Marble Valley Arch ({@code astral_valleys_astral_marble_arch}).
 * Pure-cube raw Astral Marble arch spanning valley trails, draped underneath with 2-block Star-Dew Beard-Moss!
 */
public class NaturalAstralMarbleArchFeature extends Feature<NoneFeatureConfiguration> {

    public NaturalAstralMarbleArchFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int xA = origin.getX() + (alongX ? -3 : 0);
        int zA = origin.getZ() + (alongX ? 0 : -3);
        int xB = origin.getX() + (alongX ? 3 : 0);
        int zB = origin.getZ() + (alongX ? 0 : 3);

        int yA = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, xA, origin.getY(), zA, 4, 6);
        int yB = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, xB, origin.getY(), zB, 4, 6);
        if (yA == Integer.MIN_VALUE || yB == Integer.MIN_VALUE || Math.abs(yA - yB) > 3) {
            return false;
        }
        int baseY = Math.min(yA, yB);
        if (baseY + 8 >= level.getMaxY() - 2) {
            return false;
        }

        BlockState marble = AstralValleysFeatureHelper.astralMarble();
        BlockState impactite = AstralValleysFeatureHelper.astralImpactite();

        for (int s = -3; s <= 3; s++) {
            int px = origin.getX() + (alongX ? s : 0);
            int pz = origin.getZ() + (alongX ? 0 : s);
            int absS = Math.abs(s);

            if (absS == 3) {
                AstralValleysFeatureHelper.fillFoundationDown(level, center, cursor, px, baseY, pz, impactite, marble, 5);
                for (int y = 1; y <= 4; y++) {
                    AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, px, baseY + y, pz, marble);
                }
            } else if (absS == 2) {
                for (int y = 3; y <= 5; y++) {
                    AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, px, baseY + y, pz, marble);
                }
            } else {
                for (int w = -1; w <= 1; w++) {
                    int wx = px + (alongX ? 0 : w);
                    int wz = pz + (alongX ? w : 0);
                    if (w == 0 || absS == 0) {
                        AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, wx, baseY + 5, wz, marble);
                        if (absS == 0 && w == 0) {
                            AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, wx, baseY + 6, wz, marble);
                        }
                    }
                }
                if (random.nextFloat() < 0.85F) {
                    AstralValleysFeatureHelper.tryHangBeardMossStrand(level, center, cursor, random, px, baseY + 4, pz, 1 + random.nextInt(3));
                }
            }
        }
        return true;
    }
}
