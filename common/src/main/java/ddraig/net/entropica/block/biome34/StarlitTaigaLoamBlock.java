package ddraig.net.entropica.block.biome34;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Starlit Taiga-Loam ({@code entropica:starlit_taiga_loam}) — Indigo Needle &amp; Stardust Loam
 * sub-turf and creek-bank soil of {@code 3.34 Astral Valleys} ({@code Light 1}).
 * <ul>
 *   <li>Prevents clashing brown dirt on steep subalpine valley slopes and creek banks.</li>
 *   <li>Sifts in the {@code Copper Silt-Sieve} for {@code Stardust Fragments} and mineral grains.</li>
 *   <li>{@link BonemealableBlock}: sprouts {@code Star-Sparkle Grass Block} when exposed to open air above.</li>
 * </ul>
 */
public class StarlitTaigaLoamBlock extends Block implements BonemealableBlock {

    public static final MapCodec<StarlitTaigaLoamBlock> CODEC = simpleCodec(StarlitTaigaLoamBlock::new);

    private static final DustParticleOptions FAINT_STARDUST_MOTE = new DustParticleOptions(0x7DD3FC, 0.52F);

    private static final ResourceLocation STAR_SPARKLE_GRASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "star_sparkle_grass_block");

    public StarlitTaigaLoamBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(64) == 0 && level.isEmptyBlock(pos.above())) {
            double x = pos.getX() + 0.20D + random.nextDouble() * 0.60D;
            double y = pos.getY() + 1.02D;
            double z = pos.getZ() + 0.20D + random.nextDouble() * 0.60D;
            level.addParticle(FAINT_STARDUST_MOTE, x, y, z, 0.0D, 0.008D, 0.0D);
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return level.getBlockState(pos.above()).isAir();
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        BuiltInRegistries.BLOCK.getOptional(STAR_SPARKLE_GRASS_ID)
                .ifPresent(grass -> level.setBlock(pos, grass.defaultBlockState(), 3));
    }
}
