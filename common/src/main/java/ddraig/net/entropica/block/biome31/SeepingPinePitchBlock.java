package ddraig.net.entropica.block.biome31;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.biome10.VitaeSpringStoneBlock;
import ddraig.net.entropica.block.biome14.AmberTorchBlock;
import ddraig.net.entropica.block.biome14.OasisDewBasinBlock;
import ddraig.net.entropica.block.biome14.WallAmberTorchBlock;
import ddraig.net.entropica.effect.ResinStrideEffect;
import ddraig.net.entropica.item.biome31.ResinTreadBootsItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

/**
 * Seeping Pine-Pitch ({@code entropica:seeping_pine_pitch}) — sticky natural cognac-amber sap matrix
 * of 3.31 Amber Pine-Vale ({@code Light 3}).
 * <ul>
 *   <li>{@code stepOn}: slows unshielded non-sneaking walkers with {@code Slowness II} ({@code 4s})
 *       and damps upward jump impulses unless warmed by nearby thermal/amber heat sources or protected by
 *       {@link ResinTreadBootsItem} or {@link ResinStrideEffect}.</li>
 *   <li>{@code fallOn}: cushions {@code 40%} of fall damage with a soft resin thud.</li>
 * </ul>
 */
public class SeepingPinePitchBlock extends Block {

    public static final MapCodec<SeepingPinePitchBlock> CODEC = simpleCodec(SeepingPinePitchBlock::new);

    public static final int PITCH_SLOWNESS_TICKS = 80;
    public static final int PITCH_SLOWNESS_AMPLIFIER = 1;
    public static final int HEAT_SCAN_RADIUS = 5;
    public static final int HEAT_SCAN_HEIGHT = 3;

    private static final Set<String> EXEMPT_ENTITY_PATHS = Set.of(
            "amber_weeping_stag",
            "mud_lurker_salamander",
            "bee"
    );

    private static final Set<String> WARMING_MOD_BLOCK_PATHS = Set.of(
            "vitae_spring_stone",
            "amber_torch",
            "wall_amber_torch",
            "oasis_dew_basin"
    );

    public SeepingPinePitchBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (!(level instanceof ServerLevel sl) || !(entity instanceof LivingEntity living)) {
            return;
        }
        if (!living.isAlive() || living.isSpectator()) {
            return;
        }
        if (living instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return;
        }
        if (living.isSteppingCarefully()) {
            return;
        }
        if (isExemptFauna(living)) {
            return;
        }
        if (ResinTreadBootsItem.hasResinTreadBoots(living)
                || ResinStrideEffect.hasResinStride(living)
                || isWarmedByNearbyHeat(sl, pos)) {
            return;
        }

        living.addEffect(new MobEffectInstance(
                MobEffects.SLOWNESS, PITCH_SLOWNESS_TICKS, PITCH_SLOWNESS_AMPLIFIER, false, true, true));

        Vec3 d = living.getDeltaMovement();
        if (d.y > 0.10D) {
            living.setDeltaMovement(d.x * 0.55D, Math.min(d.y, 0.16D), d.z * 0.55D);
            living.hurtMarked = true;
        }
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.playSound(SoundEvents.HONEY_BLOCK_FALL, 1.0F, 1.0F);
        super.fallOn(level, state, pos, entity, fallDistance * 0.60D);
    }

    public static boolean isExemptFauna(LivingEntity living) {
        if (living == null) {
            return false;
        }
        if (living.getType() == EntityType.BEE) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(living.getType());
        return key != null && EXEMPT_ENTITY_PATHS.contains(key.getPath());
    }

    public static boolean isWarmedByNearbyHeat(Level level, BlockPos pos) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = -HEAT_SCAN_HEIGHT; dy <= HEAT_SCAN_HEIGHT; dy++) {
            int y = pos.getY() + dy;
            for (int dx = -HEAT_SCAN_RADIUS; dx <= HEAT_SCAN_RADIUS; dx++) {
                int x = pos.getX() + dx;
                for (int dz = -HEAT_SCAN_RADIUS; dz <= HEAT_SCAN_RADIUS; dz++) {
                    cursor.set(x, y, pos.getZ() + dz);
                    BlockState checkState = level.getBlockState(cursor);
                    if (checkState.isAir()) {
                        continue;
                    }
                    if (isWarmingHeatBlock(checkState)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean isWarmingHeatBlock(BlockState checkState) {
        Block block = checkState.getBlock();
        if (checkState.is(Blocks.CAMPFIRE)
                || block instanceof VitaeSpringStoneBlock
                || block instanceof AmberTorchBlock
                || block instanceof WallAmberTorchBlock
                || block instanceof OasisDewBasinBlock) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(block);
        return key != null
                && Entropica.MODID.equals(key.getNamespace())
                && WARMING_MOD_BLOCK_PATHS.contains(key.getPath());
    }
}
