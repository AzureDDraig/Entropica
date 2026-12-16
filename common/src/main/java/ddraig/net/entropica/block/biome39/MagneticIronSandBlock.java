package ddraig.net.entropica.block.biome39;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ColorRGBA;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Magnetic Iron-Sand ({@code entropica:magnetic_iron_sand}) — dark magnetite black-sand of
 * {@code 4.39 Static Steppe}. Obeys gravity like vanilla sand and gently pulls loose metallic
 * item drops within {@code 1.75} blocks horizontally toward its surface center.
 */
public class MagneticIronSandBlock extends ColoredFallingBlock {

    public static final ColorRGBA DUST_COLOR = new ColorRGBA(0x2B2F36);
    public static final double MAGNETIC_PULL_RADIUS = 1.75D;

    public MagneticIronSandBlock(Properties properties) {
        super(DUST_COLOR, properties);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (!level.isClientSide()) {
            pullNearbyMetallicItems(level, pos);
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        pullNearbyMetallicItems(level, pos);
    }

    public static int pullNearbyMetallicItems(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return 0;
        }
        AABB box = new AABB(pos).inflate(MAGNETIC_PULL_RADIUS, 1.35D, MAGNETIC_PULL_RADIUS);
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, box,
                ie -> ie != null && ie.isAlive() && isMetallicItemStack(ie.getItem()));
        if (items.isEmpty()) {
            return 0;
        }
        double cx = pos.getX() + 0.5D;
        double cz = pos.getZ() + 0.5D;
        int pulled = 0;
        for (ItemEntity item : items) {
            double dx = cx - item.getX();
            double dz = cz - item.getZ();
            double distSq = dx * dx + dz * dz;
            if (distSq > 0.01D && distSq <= (MAGNETIC_PULL_RADIUS * MAGNETIC_PULL_RADIUS)) {
                double dist = Math.sqrt(distSq);
                Vec3 cur = item.getDeltaMovement();
                double pull = 0.085D;
                item.setDeltaMovement(
                        cur.x * 0.75D + (dx / dist) * pull,
                        cur.y,
                        cur.z * 0.75D + (dz / dist) * pull
                );
                item.hurtMarked = true;
                pulled++;
            }
        }
        if (pulled > 0 && level instanceof ServerLevel serverLevel && serverLevel.random.nextInt(3) == 0) {
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    cx, pos.getY() + 1.05D, cz, 2, 0.22D, 0.06D, 0.22D, 0.01D);
        }
        return pulled;
    }

    public static boolean isMetallicItemStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (stack.is(Items.IRON_NUGGET)
                || stack.is(Items.RAW_IRON)
                || stack.is(Items.IRON_INGOT)
                || stack.is(Items.RAW_COPPER)
                || stack.is(Items.COPPER_INGOT)
                || stack.is(Items.GOLD_NUGGET)
                || stack.is(Items.RAW_GOLD)
                || stack.is(Items.GOLD_INGOT)
                || stack.is(Items.NETHERITE_SCRAP)) {
            return true;
        }
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return path.contains("iron")
                || path.contains("copper")
                || path.contains("fulgurite_shard")
                || path.contains("lodestone");
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(28) == 0 && level.getBlockState(pos.above()).isAir()) {
            level.addParticle(
                    ParticleTypes.ELECTRIC_SPARK,
                    pos.getX() + 0.2D + random.nextDouble() * 0.6D,
                    pos.getY() + 1.03D,
                    pos.getZ() + 0.2D + random.nextDouble() * 0.6D,
                    0.0D, 0.01D, 0.0D
            );
        }
    }
}
