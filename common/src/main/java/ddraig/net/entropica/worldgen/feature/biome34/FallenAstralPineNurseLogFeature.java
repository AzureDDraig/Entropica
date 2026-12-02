package ddraig.net.entropica.worldgen.feature.biome34;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #34 Feature #7: Fallen Astral-Pine Nurse-Log ({@code astral_valleys_fallen_nurse_log}).
 * Horizontal Astral-Pine trunk colonized by Astral Fungal Shelf-Caps & Silver-Star Ferns.
 */
public class FallenAstralPineNurseLogFeature extends Feature<NoneFeatureConfiguration> {

    public FallenAstralPineNurseLogFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, origin.getX(), origin.getY(), origin.getZ(), 4, 6);
        if (gy == Integer.MIN_VALUE) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        BlockState log = AstralValleysFeatureHelper.astralPineLog(alongX ? Direction.Axis.X : Direction.Axis.Z);
        BlockState loam = AstralValleysFeatureHelper.starlitTaigaLoam();
        BlockState moss = AstralValleysFeatureHelper.auroralFeatherMoss();
        Block shelfCap = BuiltInRegistries.BLOCK.getOptional(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "astral_fungal_shelf_cap")).orElse(null);

        int halfLen = 2 + random.nextInt(2);
        for (int i = -halfLen; i <= halfLen; i++) {
            int lx = origin.getX() + (alongX ? i : 0);
            int lz = origin.getZ() + (alongX ? 0 : i);
            AstralValleysFeatureHelper.fillFoundationDown(level, center, cursor, lx, gy, lz, loam, loam, 3);
            AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, lx, gy + 1, lz, log);
            if (random.nextInt(3) == 0) {
                AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, lx, gy + 2, lz, moss);
            }
            if (shelfCap != null && random.nextBoolean()) {
                Direction side = alongX ? (random.nextBoolean() ? Direction.NORTH : Direction.SOUTH)
                        : (random.nextBoolean() ? Direction.EAST : Direction.WEST);
                int sx = lx + side.getStepX();
                int sz = lz + side.getStepZ();
                if (AstralValleysFeatureHelper.isWithinWriteWindow(center, sx, sz)) {
                    cursor.set(sx, gy + 1, sz);
                    if (level.getBlockState(cursor).isAir()) {
                        BlockState st = shelfCap.defaultBlockState();
                        if (st.hasProperty(HorizontalDirectionalBlock.FACING)) {
                            st = st.setValue(HorizontalDirectionalBlock.FACING, side);
                        }
                        level.setBlock(cursor, st, 2);
                    }
                }
            }
        }

        for (int j = 0; j < 5; j++) {
            int fx = origin.getX() + random.nextInt(7) - 3;
            int fz = origin.getZ() + random.nextInt(7) - 3;
            int fy = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, fx, gy, fz, 2, 2);
            if (fy != Integer.MIN_VALUE) {
                AstralValleysFeatureHelper.tryPlaceFlora(level, center, cursor, fx, fy + 1, fz, "silver_star_fern");
            }
        }
        return true;
    }
}
