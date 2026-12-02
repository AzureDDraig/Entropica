package ddraig.net.entropica.block.biome30;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.effect.PolarizedSightEffect;
import ddraig.net.entropica.entity.mirage_fata_sprite.MirageFataSpriteEntity;
import ddraig.net.entropica.entity.silica_glass_scarab.SilicaGlassScarabEntity;
import ddraig.net.entropica.entity.veil_fox.VeilFoxAfterimageEntity;
import ddraig.net.entropica.entity.veil_fox.VeilFoxEntity;
import ddraig.net.entropica.item.biome13.MirageVeilGogglesItem;
import ddraig.net.entropica.item.biome30.MirageStepBootsItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Vitreous Crag-Stone ({@code entropica:vitreous_stone}) — cold alpine silica-calcite crag rock
 * of 3.30 Mirage Peaks ({@code Light 0}).
 * <p>
 * Sprinting across exposed crag facets in bright open sunlight inflicts {@code 5s} ({@code 100} ticks)
 * of {@code Double Vision} from harsh alpine glare unless shielded by {@link MirageStepBootsItem},
 * {@link MirageVeilGogglesItem}, {@link PolarizedSightEffect}, or overhead {@code entropica:mirage_glass}.
 */
public class VitreousStoneBlock extends Block {

    public static final MapCodec<VitreousStoneBlock> CODEC = simpleCodec(VitreousStoneBlock::new);
    public static final int GLARE_DOUBLE_VISION_TICKS = 100;
    public static final int OVERHEAD_MIRAGE_GLASS_SCAN_HEIGHT = 12;

    private static final ResourceLocation DOUBLE_VISION_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "double_vision");

    public VitreousStoneBlock(Properties properties) {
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
        if (living instanceof Player player && player.isCreative()) {
            return;
        }
        if (isNativeMirageCragFauna(living)) {
            return;
        }
        if (!living.isSprinting()) {
            return;
        }

        BlockPos abovePos = pos.above();
        if (!sl.isBrightOutside()
                || sl.isRaining()
                || sl.getBrightness(LightLayer.SKY, abovePos) < 13
                || !sl.canSeeSky(abovePos)) {
            return;
        }

        if (MirageStepBootsItem.hasMirageStepBoots(living)
                || MirageVeilGogglesItem.hasMirageVeilGoggles(living)
                || PolarizedSightEffect.hasPolarizedSight(living)
                || hasMirageGlassOverhead(sl, pos)) {
            return;
        }

        BuiltInRegistries.MOB_EFFECT.get(DOUBLE_VISION_ID).ifPresent(holder ->
                living.addEffect(new MobEffectInstance(holder, GLARE_DOUBLE_VISION_TICKS, 0, false, true, true))
        );
    }

    public static boolean isNativeMirageCragFauna(LivingEntity living) {
        return living instanceof VeilFoxEntity
                || living instanceof VeilFoxAfterimageEntity
                || living instanceof MirageFataSpriteEntity
                || living instanceof SilicaGlassScarabEntity;
    }

    public static boolean hasMirageGlassOverhead(Level level, BlockPos pos) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = 1; dy <= OVERHEAD_MIRAGE_GLASS_SCAN_HEIGHT; dy++) {
            cursor.set(pos.getX(), pos.getY() + dy, pos.getZ());
            BlockState checkState = level.getBlockState(cursor);
            if (checkState.isAir()) {
                continue;
            }
            ResourceLocation key = BuiltInRegistries.BLOCK.getKey(checkState.getBlock());
            if (key != null && Entropica.MODID.equals(key.getNamespace())) {
                String path = key.getPath();
                if ("mirage_glass".equals(path) || path.startsWith("mirage_glass_")) {
                    return true;
                }
            }
        }
        return false;
    }
}
