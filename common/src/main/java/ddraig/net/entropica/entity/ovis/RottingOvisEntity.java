package ddraig.net.entropica.entity.ovis;

import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.item.EssenceItem;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Rotting Back Ovis ({@code entropica:rotting_ovis}) — Blight-cankered orchard variant of the
 * Overgrowth Ovis native to {@code 4.40 Blighted Orchard}, bearing a crusted bark-and-shelf-fungus
 * saddle plate over exposed pale ribs.
 */
public class RottingOvisEntity extends AbstractOvisEntity {

    public RottingOvisEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 56.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.ATTACK_DAMAGE, 4.5D)
                .add(Attributes.ARMOR, 4.0D);
    }

    @Override
    public Item getPlateItem() {
        return ModItems.BLIGHT_FUNGAL_CAP.get();
    }

    @Override
    public EssenceType getSecondaryEssenceType() {
        return EssenceType.BLIGHT;
    }

    @Override
    protected void onChargeImpact(LivingEntity target) {
        target.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0), this);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() && !this.isSheared() && this.random.nextFloat() < 0.14F) {
            double ox = this.getX() + (this.random.nextDouble() - 0.5D) * 0.7D;
            double oy = this.getY() + 0.95D + this.random.nextDouble() * 0.3D;
            double oz = this.getZ() + (this.random.nextDouble() - 0.5D) * 0.7D;
            this.level().addParticle(ParticleTypes.SPORE_BLOSSOM_AIR, ox, oy, oz, 0.0D, -0.02D, 0.0D);
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if ((held.getItem().toString().toLowerCase().contains("shears") || held.is(Items.SHEARS)) && !this.isSheared()) {
            if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
                this.setSheared(true);
                this.shearCooldown = 24000;
                held.hurtAndBreak(1, player, getEquipmentSlotForItem(held));

                int capCount = 1 + this.random.nextInt(2);
                this.spawnAtLocation(serverLevel, new ItemStack(ModItems.BLIGHT_FUNGAL_CAP.get(), capCount));
                if (ModItems.BLIGHTED_BARK_FLAKES.isBound()) {
                    int barkCount = 1 + this.random.nextInt(2);
                    this.spawnAtLocation(serverLevel, new ItemStack(ModItems.BLIGHTED_BARK_FLAKES.get(), barkCount));
                }
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.0F, 0.85F);
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel serverLevel, DamageSource damageSource, boolean recentlyHit) {
        this.spawnAtLocation(serverLevel, new ItemStack(Items.ROTTEN_FLESH, 1 + this.random.nextInt(3)));
        if (!this.isSheared()) {
            this.spawnAtLocation(serverLevel, new ItemStack(ModItems.BLIGHT_FUNGAL_CAP.get(), 1 + this.random.nextInt(2)));
        }
        if (ModItems.BLIGHTED_BARK_FLAKES.isBound()) {
            this.spawnAtLocation(serverLevel, new ItemStack(ModItems.BLIGHTED_BARK_FLAKES.get(), 1 + this.random.nextInt(2)));
        }

        ItemStack overgrowthEssence = new ItemStack(ModItems.AVERAGE_ESSENCE.get(), 1 + this.random.nextInt(2));
        EssenceItem.setEssenceType(overgrowthEssence, EssenceType.OVERGROWTH);
        this.spawnAtLocation(serverLevel, overgrowthEssence);

        ItemStack blightEssence = new ItemStack(ModItems.AVERAGE_ESSENCE.get(), 1 + this.random.nextInt(2));
        EssenceItem.setEssenceType(blightEssence, EssenceType.BLIGHT);
        this.spawnAtLocation(serverLevel, blightEssence);
    }
}
