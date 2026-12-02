package ddraig.net.entropica.item.biome29;

import ddraig.net.entropica.block.biome29.GoldenPineBeardBlock;
import ddraig.net.entropica.block.biome29.GoldenSporePolyporeBlock;
import ddraig.net.entropica.block.biome29.GoldenSporePolyporeSlabBlock;
import ddraig.net.entropica.block.biome29.YellowSporePodBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Mycelial Spore-Crook ({@code entropica:mycelial_spore_crook}) — carved Spore-Wood &amp; Golden
 * Polypore forester's crook of 3.29 Spore-Wood Alpine ({@code 1420} durability, {@code +5.0}
 * Attack Damage, {@code -2.4} Attack Speed).
 * <ul>
 *   <li>{@code getDestroySpeed}: {@code 7.5F} on mushroom blocks, {@code golden_spore_polypore},
 *       {@code yellow_spore_pod}, {@code golden_pine_beard}, leaves, and moss.</li>
 *   <li>{@code mineBlock}: cleanly harvests intact polypores, mushroom blocks, spore pods, and
 *       pine-beard even without Silk Touch.</li>
 *   <li>{@code hurtEnemy}: puffs golden spores applying {@code Weakness I} ({@code 60t}) &amp;
 *       {@code Slowness II} ({@code 60t}) to the target and nearby {@link Enemy} foes within {@code 2.5} blocks.</li>
 *   <li>{@code use}: {@code 45}-tick cooldown bouncing Golden Puffball Pod arc up to {@code 18.0} blocks
 *       that bursts in a {@code 3.5}-block golden cloud ({@code 4.0F} magic damage, {@code Slowness II} {@code 80t},
 *       {@code Blindness} {@code 60t} to enemies) while bonemealing {@code 1–2} nearby moss/crops/saplings.</li>
 * </ul>
 */
public class MycelialSporeCrookItem extends Item {

    public static final int DURABILITY = 1420;
    public static final float CROOK_DESTROY_SPEED = 7.5F;
    public static final double MELEE_PUFF_RADIUS = 2.5D;
    public static final int PUFF_COOLDOWN_TICKS = 45;
    public static final double MAX_ARC_DISTANCE = 18.0D;
    public static final double BURST_RADIUS = 3.5D;
    public static final float BURST_DAMAGE = 4.0F;
    public static final int GOLDEN_DUST_COLOR = 0xDAC640;

    private static final Set<String> INTACT_HARVEST_PATHS = Set.of(
            "golden_spore_polypore",
            "glaze_cap_mushroom_block",
            "brown_mushroom_block",
            "red_mushroom_block",
            "yellow_spore_pod",
            "golden_pine_beard"
    );

    public MycelialSporeCrookItem(Properties properties) {
        super(configureProperties(properties));
    }

    public static Properties configureProperties(Properties properties) {
        return properties
                .stacksTo(1)
                .durability(DURABILITY)
                .enchantable(15)
                .rarity(Rarity.UNCOMMON)
                .component(DataComponents.WEAPON, new Weapon(1))
                .attributes(createAttributes());
    }

    public static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder()
                .add(
                        Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 5.0D, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                )
                .add(
                        Attributes.ATTACK_SPEED,
                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.4D, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                )
                .build();
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (isCrookHarvestTarget(state)) {
            return CROOK_DESTROY_SPEED;
        }
        return 1.0F;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return isCrookHarvestTarget(state);
    }

    public static boolean isCrookHarvestTarget(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        Block block = state.getBlock();
        if (block instanceof HugeMushroomBlock
                || block instanceof GoldenSporePolyporeBlock
                || block instanceof GoldenSporePolyporeSlabBlock
                || block instanceof YellowSporePodBlock
                || block instanceof GoldenPineBeardBlock
                || block instanceof LeavesBlock
                || state.is(Blocks.MUSHROOM_STEM)
                || state.is(Blocks.BROWN_MUSHROOM_BLOCK)
                || state.is(Blocks.RED_MUSHROOM_BLOCK)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.MOSS_CARPET)
                || state.is(Blocks.PALE_MOSS_BLOCK)
                || state.is(Blocks.PALE_MOSS_CARPET)) {
            return true;
        }

        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(block);
        if (key != null) {
            String path = key.getPath();
            if (INTACT_HARVEST_PATHS.contains(path)
                    || path.contains("mushroom")
                    || path.contains("_cap_block")
                    || path.contains("_gill_block")
                    || path.contains("_pore_block")
                    || path.contains("_tube_block")
                    || path.contains("polypore")
                    || path.contains("leaves")
                    || path.contains("moss")) {
                return true;
            }
        }

        try {
            return state.is(BlockTags.LEAVES);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    public static boolean isIntactBonusHarvestTarget(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        Block block = state.getBlock();
        if (block instanceof GoldenSporePolyporeBlock
                || block instanceof YellowSporePodBlock
                || block instanceof GoldenPineBeardBlock
                || state.is(Blocks.BROWN_MUSHROOM_BLOCK)
                || state.is(Blocks.RED_MUSHROOM_BLOCK)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(block);
        return key != null && INTACT_HARVEST_PATHS.contains(key.getPath());
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miningEntity) {
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            if (state.getDestroySpeed(level, pos) != 0.0F) {
                stack.hurtAndBreak(1, miningEntity, EquipmentSlot.MAINHAND);
            }
            if (isIntactBonusHarvestTarget(state) && !hasSilkTouch(serverLevel, stack)) {
                Item intactItem = state.getBlock().asItem();
                if (intactItem != Items.AIR) {
                    Block.popResource(serverLevel, pos, new ItemStack(intactItem));
                }
            }
        }
        return true;
    }

    private static boolean hasSilkTouch(ServerLevel level, ItemStack tool) {
        if (tool == null || tool.isEmpty()) {
            return false;
        }
        try {
            if (EnchantmentHelper.hasTag(tool, EnchantmentTags.PREVENTS_ICE_MELTING)) {
                return true;
            }
        } catch (IllegalStateException ignored) {
        }
        return level.registryAccess()
                .lookup(Registries.ENCHANTMENT)
                .flatMap(reg -> reg.get(Enchantments.SILK_TOUCH))
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, tool) > 0)
                .orElse(false);
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.hurtEnemy(stack, target, attacker);
        if (!(target.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));

        serverLevel.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                12, 0.30D, 0.25D, 0.30D, 0.03D);
        serverLevel.sendParticles(new DustParticleOptions(GOLDEN_DUST_COLOR, 0.85F),
                target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                8, 0.25D, 0.20D, 0.25D, 0.02D);
        serverLevel.playSound(null, target.blockPosition(),
                SoundEvents.PUFFER_FISH_BLOW_OUT, SoundSource.PLAYERS, 0.55F, 1.25F);

        double maxDistSq = (MELEE_PUFF_RADIUS + 0.5D) * (MELEE_PUFF_RADIUS + 0.5D);
        AABB puffBox = target.getBoundingBox().inflate(MELEE_PUFF_RADIUS);
        List<LivingEntity> nearbyFoes = serverLevel.getEntitiesOfClass(LivingEntity.class, puffBox,
                e -> e != attacker && e != target && isValidHostileTarget(e, attacker) && e.distanceToSqr(target) <= maxDistSq);
        for (LivingEntity foe : nearbyFoes) {
            foe.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
            foe.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));
        }
    }

    public static boolean isValidHostileTarget(LivingEntity candidate, LivingEntity attacker) {
        if (candidate == null || !candidate.isAlive() || candidate.isSpectator()) {
            return false;
        }
        if (attacker != null && candidate.isAlliedTo(attacker)) {
            return false;
        }
        if (candidate instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return false;
        }
        if (candidate instanceof TamableAnimal tamable && tamable.isTame()) {
            return false;
        }
        if (candidate instanceof OwnableEntity ownable && ownable.getOwner() != null) {
            return false;
        }
        if (candidate instanceof Enemy) {
            return true;
        }
        if (attacker != null && candidate instanceof Mob mob && mob.getTarget() == attacker) {
            return true;
        }
        return candidate instanceof NeutralMob neutral && neutral.isAngry();
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }

        player.getCooldowns().addCooldown(stack, PUFF_COOLDOWN_TICKS);

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            launchBouncingPuffballArc(serverLevel, player);

            EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
            if (!player.isCreative()) {
                stack.hurtAndBreak(1, player, slot);
            }
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }

    public static Vec3 launchBouncingPuffballArc(ServerLevel level, Player player) {
        Vec3 look = player.getLookAngle();
        if (look.lengthSqr() < 1.0E-4D) {
            look = new Vec3(0.0D, 0.0D, 1.0D);
        } else {
            look = look.normalize();
        }

        Vec3 currentPos = player.getEyePosition().add(look.scale(0.65D));
        Vec3 stepVel = look.scale(0.55D);
        double traveled = 0.0D;
        boolean bounced = false;

        level.playSound(null, player.blockPosition(),
                SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.75F, 0.88F);

        while (traveled < MAX_ARC_DISTANCE) {
            stepVel = new Vec3(stepVel.x, stepVel.y - 0.016D, stepVel.z);
            Vec3 nextPos = currentPos.add(stepVel);
            double stepDist = currentPos.distanceTo(nextPos);
            traveled += Math.max(0.1D, stepDist);

            level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                    nextPos.x, nextPos.y, nextPos.z, 1, 0.04D, 0.04D, 0.04D, 0.01D);
            if (((int) (traveled * 2.0D)) % 2 == 0) {
                level.sendParticles(new DustParticleOptions(GOLDEN_DUST_COLOR, 0.75F),
                        nextPos.x, nextPos.y, nextPos.z, 1, 0.03D, 0.03D, 0.03D, 0.01D);
            }

            // Direct hit check against hostile foes along the arc
            AABB stepBox = new AABB(nextPos, nextPos).inflate(0.45D);
            List<LivingEntity> hitFoes = level.getEntitiesOfClass(LivingEntity.class, stepBox,
                    e -> e != player && isValidHostileTarget(e, player));
            if (!hitFoes.isEmpty()) {
                currentPos = nextPos;
                break;
            }

            BlockPos blockPos = BlockPos.containing(nextPos);
            if (!level.isLoaded(blockPos)) {
                break;
            }
            BlockState hitState = level.getBlockState(blockPos);
            if (!hitState.getCollisionShape(level, blockPos).isEmpty()) {
                if (!bounced && traveled < MAX_ARC_DISTANCE * 0.80D) {
                    bounced = true;
                    // Bounce off ground/surface once and continue forward
                    boolean verticalClear = level.getBlockState(BlockPos.containing(currentPos.x, currentPos.y + 0.55D, currentPos.z))
                            .getCollisionShape(level, BlockPos.containing(currentPos.x, currentPos.y + 0.55D, currentPos.z)).isEmpty();
                    if (verticalClear) {
                        stepVel = new Vec3(stepVel.x * 0.82D, Math.max(0.20D, Math.abs(stepVel.y) * 0.78D), stepVel.z * 0.82D);
                    } else {
                        stepVel = stepVel.scale(-0.65D);
                    }
                    level.playSound(null, blockPos, SoundEvents.SLIME_SQUISH_SMALL, SoundSource.PLAYERS, 0.55F, 1.25F);
                    level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                            currentPos.x, currentPos.y, currentPos.z, 5, 0.16D, 0.10D, 0.16D, 0.02D);
                    continue;
                } else {
                    break;
                }
            }

            currentPos = nextPos;
        }

        detonateGoldenSporeBurst(level, player, currentPos);
        return currentPos;
    }

    private static void detonateGoldenSporeBurst(ServerLevel level, Player player, Vec3 impactPos) {
        BlockPos impactBlockPos = BlockPos.containing(impactPos);
        level.playSound(null, impactBlockPos, SoundEvents.PUFFER_FISH_BLOW_OUT, SoundSource.PLAYERS, 0.85F, 1.05F);
        level.playSound(null, impactBlockPos, SoundEvents.SHROOMLIGHT_PLACE, SoundSource.PLAYERS, 0.75F, 1.25F);

        level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                impactPos.x, impactPos.y + 0.25D, impactPos.z,
                26, 1.15D, 0.65D, 1.15D, 0.05D);
        level.sendParticles(new DustParticleOptions(GOLDEN_DUST_COLOR, 1.15F),
                impactPos.x, impactPos.y + 0.25D, impactPos.z,
                20, 1.05D, 0.55D, 1.05D, 0.04D);

        double maxDistSq = (BURST_RADIUS + 0.5D) * (BURST_RADIUS + 0.5D);
        AABB burstBox = new AABB(impactPos, impactPos).inflate(BURST_RADIUS);
        List<LivingEntity> foes = level.getEntitiesOfClass(LivingEntity.class, burstBox,
                e -> e != player && isValidHostileTarget(e, player) && e.distanceToSqr(impactPos) <= maxDistSq);

        for (LivingEntity foe : foes) {
            foe.hurtServer(level, level.damageSources().indirectMagic(player, player), BURST_DAMAGE);
            foe.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 1));
            foe.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
        }

        // Gently bonemeal 1–2 nearby moss, crop, or sapling blocks
        int targetNurtures = 1 + level.random.nextInt(2);
        int nurtured = 0;
        for (int attempt = 0; attempt < 18 && nurtured < targetNurtures; attempt++) {
            BlockPos checkPos = impactBlockPos.offset(
                    level.random.nextInt(7) - 3,
                    level.random.nextInt(5) - 2,
                    level.random.nextInt(7) - 3
            );
            if (!level.isLoaded(checkPos)) {
                continue;
            }
            BlockState checkState = level.getBlockState(checkPos);
            if (isNurturableFloraBlock(checkState)
                    && checkState.getBlock() instanceof BonemealableBlock growable
                    && growable.isValidBonemealTarget(level, checkPos, checkState)
                    && growable.isBonemealSuccess(level, level.random, checkPos, checkState)) {
                growable.performBonemeal(level, level.random, checkPos, checkState);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        checkPos.getX() + 0.5D, checkPos.getY() + 0.5D, checkPos.getZ() + 0.5D,
                        4, 0.25D, 0.20D, 0.25D, 0.02D);
                nurtured++;
            }
        }
    }

    private static boolean isNurturableFloraBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        Block block = state.getBlock();
        if (block instanceof CropBlock
                || block instanceof SaplingBlock
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.PALE_MOSS_BLOCK)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(block);
        if (key != null) {
            String path = key.getPath();
            if (path.contains("moss") || path.endsWith("_sapling") || "silver_wintergreen".equals(path)) {
                return true;
            }
        }
        try {
            return state.is(BlockTags.CROPS) || state.is(BlockTags.SAPLINGS);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Harvest & Sweep: Fast-harvests intact polypores, mushroom blocks & spore pods; hits puff Weakness & Slowness II.")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Right-Click (2.25s CD): Launches a bouncing Golden Puffball Pod that blinds enemies and nurtures moss & saplings!")
                .withStyle(ChatFormatting.YELLOW));
    }
}
