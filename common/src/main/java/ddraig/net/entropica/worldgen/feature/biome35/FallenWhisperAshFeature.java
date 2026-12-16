package ddraig.net.entropica.worldgen.feature.biome35;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #35 Feature #9: Fallen Whisper-Ash Nurse Log ({@code aura_alpine_fallen_whisper_ash}).
 * Wind-toppled horizontal Zephyr Whisper-Ash trunk resting across vanilla grass, coarse dirt, and calcite,
 * sheltering Silver-Star Ferns, Alpine Edelweiss, Aura Wind-Bells, and Aegis-Spire Orchids.
 */
public class FallenWhisperAshFeature extends Feature<NoneFeatureConfiguration> {

    public FallenWhisperAshFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int ox = origin.getX();
        int oz = origin.getZ();
        int baseGy = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (baseGy == Integer.MIN_VALUE) {
            return false;
        }
        if (!AuraAlpineFeatureHelper.isWithinWriteWindow(center, ox - 5, oz - 5)
                || !AuraAlpineFeatureHelper.isWithinWriteWindow(center, ox + 5, oz + 5)) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        int halfLen = 2 + random.nextInt(2); // 5..7 blocks long
        Direction.Axis axis = alongX ? Direction.Axis.X : Direction.Axis.Z;

        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState log = AuraAlpineFeatureHelper.zephyrAshLog(axis);
        BlockState strippedLog = AuraAlpineFeatureHelper.strippedZephyrAshLog(axis);
        BlockState burlWood = AuraAlpineFeatureHelper.zephyrAshWood(Direction.Axis.Y);

        int placed = 0;
        for (int s = -halfLen; s <= halfLen; s++) {
            int x = ox + (alongX ? s : 0);
            int z = oz + (alongX ? 0 : s);
            int gy = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, x, baseGy, z, 2, 3);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 2) {
                continue;
            }

            int bedY = Math.min(baseGy + 1, Math.max(baseGy - 1, gy));
            AuraAlpineFeatureHelper.fillFoundationDown(level, center, cursor, x, bedY, z, dirt, coarseDirt, 3);
            BlockState seg = (s == halfLen) ? strippedLog : (s == -halfLen ? burlWood : log);
            AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, x, bedY + 1, z, seg);
            if (s == -halfLen) {
                AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, x, bedY + 2, z, burlWood);
            }
            placed++;

            for (int side : new int[]{-1, 1}) {
                int sx = x + (alongX ? 0 : side);
                int sz = z + (alongX ? side : 0);
                int sgy = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, sx, baseGy, sz, 2, 3);
                if (sgy != Integer.MIN_VALUE && Math.abs(sgy - baseGy) <= 2) {
                    BlockState bankCap = (random.nextFloat() < 0.25F) ? calcite : grass;
                    AuraAlpineFeatureHelper.fillFoundationDown(level, center, cursor, sx, sgy, sz, dirt, bankCap, 3);
                    if (random.nextFloat() < 0.12F) {
                        String fl = switch (random.nextInt(4)) {
                            case 0 -> "silver_star_fern";
                            case 1 -> "alpine_edelweiss";
                            case 2 -> "aura_wind_bell";
                            default -> "aegis_spire_orchid";
                        };
                        AuraAlpineFeatureHelper.tryPlaceFloraDirect(level, center, cursor, sx, sgy + 1, sz, fl);
                    }
                }
            }
        }
        return placed >= 3;
    }
}
