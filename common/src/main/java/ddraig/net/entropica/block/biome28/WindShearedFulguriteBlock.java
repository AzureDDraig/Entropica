package ddraig.net.entropica.block.biome28;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;

/**
 * Wind-Sheared Fulgurite ({@code entropica:wind_sheared_fulgurite}) — solid glassy lightning-fused
 * storm rock sculpted by alpine gales in 3.28 Storm-Swept Ridges ({@code Redstone 4}, {@code Light 3}).
 */
public class WindShearedFulguriteBlock extends Block {
    public static final MapCodec<WindShearedFulguriteBlock> CODEC = simpleCodec(WindShearedFulguriteBlock::new);

    private static final ResourceLocation CHARGED_FULGURITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "charged_fulgurite");

    private static final Set<String> LIGHTNING_CONVERTIBLE_MOD_BLOCKS = Set.of(
            "zephyr_ice",
            "fulgurite_ice",
            "fulgurite_block",
            "wind_sheared_fulgurite"
    );

    public WindShearedFulguriteBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 4;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return 4;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(10) != 0) {
            return;
        }
        BlockPos above = pos.above();
        if (level.getBlockState(above).isCollisionShapeFullBlock(level, above)) {
            return;
        }

        double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
        double y = pos.getY() + 1.03D;
        double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
        double vx = (random.nextDouble() - 0.5D) * 0.025D;
        double vy = 0.012D + random.nextDouble() * 0.02D;
        double vz = (random.nextDouble() - 0.5D) * 0.025D;
        level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z, vx, vy, vz);
    }

    /**
     * Scans a small {@code r = 2} splash around a lightning strike {@code center} and vitrifies/charges
     * Packed Ice, Blue Ice, Ice, Zephyr Ice, Fulgurite Ice, Fulgurite Block, or Wind-Sheared Fulgurite
     * into {@code entropica:charged_fulgurite} ({@code 100%} chance at center, {@code 45%} on outer ring).
     */
    public static int tryChargeBlockFromLightning(ServerLevel level, BlockPos center) {
        if (level == null || center == null) {
            return 0;
        }
        Block chargedFulgurite = BuiltInRegistries.BLOCK.getOptional(CHARGED_FULGURITE_ID).orElse(null);
        if (chargedFulgurite == null) {
            return 0;
        }

        BlockState chargedState = chargedFulgurite.defaultBlockState();
        int converted = 0;

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int horizDistSq = dx * dx + dz * dz;
                if (horizDistSq > 4) {
                    continue;
                }
                boolean isCenterColumn = (dx == 0 && dz == 0);
                for (int dy = -2; dy <= 1; dy++) {
                    BlockPos checkPos = center.offset(dx, dy, dz);
                    BlockState existing = level.getBlockState(checkPos);
                    if (!isConvertibleByLightning(existing)) {
                        continue;
                    }
                    boolean shouldConvert = (isCenterColumn && dy >= -1 && dy <= 0)
                            || level.random.nextFloat() < 0.45F;
                    if (shouldConvert) {
                        level.setBlock(checkPos, chargedState, 3);
                        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                                checkPos.getX() + 0.5D, checkPos.getY() + 1.05D, checkPos.getZ() + 0.5D,
                                8, 0.30D, 0.25D, 0.30D, 0.05D);
                        converted++;
                    }
                }
            }
        }
        return converted;
    }

    public static boolean isConvertibleByLightning(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.PACKED_ICE) || state.is(Blocks.BLUE_ICE) || state.is(Blocks.ICE)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return Entropica.MODID.equals(key.getNamespace())
                && LIGHTNING_CONVERTIBLE_MOD_BLOCKS.contains(key.getPath());
    }
}
