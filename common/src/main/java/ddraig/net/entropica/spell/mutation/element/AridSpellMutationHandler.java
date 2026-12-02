package ddraig.net.entropica.spell.mutation.element;

import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.client.particle.TimedTintableParticleOption;
import ddraig.net.entropica.entity.SpellEidolonEntity;
import ddraig.net.entropica.entity.projectile.SpellProjectileEntity;
import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModItems;
import ddraig.net.entropica.registry.ModParticles;
import ddraig.net.entropica.spell.SpellCoreEffect;
import ddraig.net.entropica.spell.SpellDeliveryForm;
import ddraig.net.entropica.spell.SpellFlowModifier;
import ddraig.net.entropica.spell.assembly.SpellAssembly;
import ddraig.net.entropica.spell.assembly.SubSpellSlot;
import ddraig.net.entropica.spell.engine.SpellCombatReactionEngine;
import ddraig.net.entropica.spell.engine.SpellEidolonSpecs;
import ddraig.net.entropica.spell.engine.SpellExecutionEngine;
import ddraig.net.entropica.spell.engine.SpellLingeringZoneManager;
import ddraig.net.entropica.spell.fuel.MateriaStageTable;
import ddraig.net.entropica.spell.fuel.SpellFuelService;
import ddraig.net.entropica.spell.mutation.handler.MateriaPartMutationHandler;
import ddraig.net.entropica.spell.vfx.SpellWorldVfxManager;
import ddraig.net.entropica.util.EntityHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Complete per-part Signature Mutation implementation for <b>Arid Materia (Base Type #11)</b>
 * (Spellcrafting System Guide Sections 5.6 &amp; 6.12).
 *
 * <p>Canonical Advantage: <b>Strong against WATER (+1)</b> | <b>Weak against WATER (-1)</b>
 * (Symmetric mutually volatile clash: Arid attacks deal +1 bonus to Water/soaked targets while flash-drying wet status,
 * and incoming Water spells deal +1 bonus against Arid targets and {@code Sandstorm Veil} casters).</p>
 */
public final class AridSpellMutationHandler implements MateriaPartMutationHandler {

    /** Canonical Section 6.12 bleached dune-sandstone palette ({@code #C2B28F}). */
    public static final int DUNE_DERVISH_HEX_COLOR = 0xC2B28F;
    public static final int ARID_SUNLIT_IVORY_HEX = 0xF5E4BE;
    public static final int ARID_TERRACOTTA_GRIT_HEX = 0x9C7A4C;

    /** Exact cosine of the 30-degree half-angle for a canonical 60-degree Sandblast Blunderbuss Wave cone ({@code cos(30°) = 0.8660254D}). */
    public static final double SANDBLAST_CONE_HALF_ANGLE_COS = Math.cos(Math.toRadians(30.0D));

    /** Unified persistent entity flag ensuring lethal mummification strikes spawn 1–2 Sand strictly once. */
    public static final String TAG_LOOT_SAND_SPAWNED = "SpellAridSandSpawned";

    /** Marks Mirage Step departure decoys as harmless distraction-only mirages (vanish cleanly on expiry, non-damaging Blindness if broken). */
    public static final String TAG_MIRAGE_DISTRACTION_ONLY = "SpellAridMirageDistractionOnly";

    private static final String TAG_LAST_MINERAL_CAUTERIZATION_TICK = "SpellAridCauterizeTick";

    @Override
    public EssenceType materiaType() {
        return EssenceType.ARID;
    }

    // =========================================================================
    // CANONICAL TITLES & DESCRIPTIONS (GUIDE SECTION 6.12)
    // =========================================================================

    @Override
    public @Nullable String resolveFlowTitle(SpellFlowModifier flow) {
        return switch (flow) {
            case CHAIN_LEAP -> "Sirocco Leaping Chains";
            default -> null;
        };
    }

    @Override
    public @Nullable String resolveFlowDescription(SpellFlowModifier flow) {
        return switch (flow) {
            case CHAIN_LEAP -> "Chains jump between targets along swirling desert dust threads (#C2B28F); each jump kicks up a mini-sand plume that blinds the struck mob for 1.5s and sweeps loose items along every jump path straight to the caster.";
            default -> null;
        };
    }

    @Override
    public String resolveFormTitle(SpellDeliveryForm form) {
        return switch (form) {
            case PROJECTILE -> "Dust Devil Missile";
            case BEAM -> "Sirocco Sandstream";
            case RADIAL_BURST -> "Haboob Sandstorm Nova";
            case TOUCH_STRIKE -> "Desiccating Mummification Strike";
            case AURA -> "Sandstorm Veil";
            case GLYPH -> "Desiccation Siphon Sigil";
            case CONE -> "Sandblast Blunderbuss Wave";
            case SKYFALL -> "Haboob Sandstorm Downpour";
            case SUMMON_AGENT, SUMMON_SENTRY, SUMMON_DECOY ->
                    SpellEidolonSpecs.resolveCanonicalBlueprintTitle(materiaType(), form.getSummonArchetype());
        };
    }

    @Override
    public String resolveFormDescription(SpellDeliveryForm form) {
        return switch (form) {
            case PROJECTILE -> "Fires a miniature swirling desert vortex (#C2B28F) that launches struck mobs 3 blocks backward upon collision and leaves a swirling sand particle trail.";
            case BEAM -> "Channels a continuous high-pressure jet of abrasive desert sand (#C2B28F) that steadily repels enemies with pushback velocity, inflicts Blindness while channeled, and douses surface fire along its entire reach.";
            case RADIAL_BURST -> "Detonates in an explosive 360-degree desert dust burst (tier-scaled 6m+ circular radius) that knocks mobs backward, blinds hostiles for 3s, extinguishes fires, and dries water pools into Sandstone or Packed Mud.";
            case TOUCH_STRIKE -> "Melee strike discharges parched arid energy, inflicting Slowness II and Hunger for 4s; killing an animal or mob directly with this strike causes it to drop dried cured meat and 1-2 Sand.";
            case AURA -> "Cloaks the caster in a swirling dust cloud (#C2B28F); cuts mob detection range by 50%, deflects incoming hostile arrows every tick, and forms temporary dry sandstone crusts underfoot over water.";
            case GLYPH -> "Surface-snapped desert trap (1.0s arming, 50% Sneak-Right-Click disarm refund) releasing a 4-block burst of parched mineral dust against living creatures that inflicts severe Slowness and drains hunger points.";
            case CONE -> "Sprays an exact 60-degree cone of coarse abrasive sand and sharp sandstone shrapnel; knocks enemies back, inflicts Blindness for 2s, scours grass into dry sand/dirt, strips barked logs, and petrifies unstrippable logs into Petrified Log or Petrified Wood.";
            case SKYFALL -> "Conjures a swirling desert dust storm scaling from 6.0s / 12m diameter at Tier 1 up to 13.2s at Tier 10; pelts enemies with abrasive grit, inflicts Blindness and exact 30% Slowness, dries water source blocks, and breaks leaf blocks into sticks.";
            case SUMMON_AGENT -> "Summons a bleached dune-sandstone (#C2B28F) Dune-Dervish Agent that attacks rapidly with twin sandblades.";
            case SUMMON_SENTRY -> "Anchors a carved Sandstone Obelisk Sentry (#C2B28F) that fires high-velocity sand slugs with heavy knockback and blinding grit.";
            case SUMMON_DECOY -> "Conjures a shimmering Heat Mirage Decoy (#C2B28F) that emits swirling dust whirls, taunts hostiles, and explodes into a blinding 5-block dust blast strictly upon combat destruction.";
        };
    }

    @Override
    public @Nullable String resolveEffectTitle(SpellCoreEffect effect) {
        return switch (effect) {
            case BLINK -> "Mirage Step";
            case TRANSMUTE -> "Petrofaction & Desiccation";
            case BREAK -> null;
            case AFFLICTION -> "Desiccation Mummification Hex";
            case RESTORATION -> "Mineral Cauterization";
            default -> "Desiccated " + effect.getDisplayName();
        };
    }

    @Override
    public @Nullable String resolveEffectDescription(SpellCoreEffect effect) {
        return switch (effect) {
            case BLINK -> "Dissolves the caster into a swirl of desert dust, reforming at the target location and leaving a 4.0s distraction-only Heat Mirage Decoy at departure that vanishes harmlessly on expiry or puffs non-damaging Blindness if broken.";
            case TRANSMUTE -> "Dries mud into clay, dries wet sponges, compacts sand into sandstone, dries farmland and turf into dirt, bakes clay/packed mud into terracotta, evaporates water, cures dropped meat/rotten flesh, and petrifies unstrippable logs into Petrified Log or Petrified Wood.";
            case BREAK -> null;
            case AFFLICTION -> "Immediate 0s-setup milk-immune dehydrating curse (cleansed strictly via Water or Restoration magic or caster defeat): inflicts Hunger III, Slowness II/III/IV, disables natural health regen, doubles fire damage (30s boss cap), and applies monster-melee Desiccated Fragility (25%/35%/50% armor bypass & +30%/+45%/+60% knockback).";
            case RESTORATION -> "Replaces baseline healing by cauterizing open wounds with desert minerals, strictly costing 16 hunger points in Survival to grant rapid burst healing and +2.0 Armor Toughness.";
            default -> null;
        };
    }

    // =========================================================================
    // PART 1: FLOW MUTATIONS — SIROCCO LEAPING CHAINS (CHAIN_LEAP ONLY)
    // =========================================================================

    @Override
    public void onChainLeapStep(
            ServerLevel level,
            LivingEntity caster,
            LivingEntity fromTarget,
            LivingEntity toTarget,
            SpellAssembly spell,
            SubSpellSlot slot
    ) {
        if (spell.flowPart().flow() != SpellFlowModifier.CHAIN_LEAP) {
            return;
        }
        // Section 6.12 Sirocco Leaping Chains:
        // - Jumps between targets along 3D swirling #C2B28F dust threads
        // - Kicks up a mini-sand plume blinding struck mob for exact 1.5s (30t)
        // - Collects loose items along the flight path straight to the caster!
        int tier = spell.getEffectiveTier();
        Vec3 fromCenter = fromTarget.getBoundingBox().getCenter();
        Vec3 toCenter = toTarget.getBoundingBox().getCenter();

        SpellWorldVfxManager.broadcastChainArc(
                level, fromCenter, toCenter, EssenceType.ARID, null, tier
        );

        if (!spell.prefix().enforcesZeroEntityHarm()
                && !isFriendlySummon(toTarget, caster)
                && !SpellCombatReactionEngine.isProtectedFromOffensiveSpell(toTarget, caster, spell.hasWardFriendlyFireSafeguard())) {
            toTarget.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0));
        }

        BlockParticleOption sandDust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
        level.sendParticles(sandDust, toTarget.getX(), toTarget.getY(0.65D), toTarget.getZ(), 18, 0.34D, 0.42D, 0.34D, 0.06D);
        level.sendParticles(
                TimedTintableParticleOption.linear(ModParticles.TINTABLE_VORTEX.get(), DUNE_DERVISH_HEX_COLOR, 22, 0.90F, 0.14F),
                toTarget.getX(), toTarget.getY(0.55D), toTarget.getZ(), 6, 0.28D, 0.32D, 0.28D, 0.02D
        );
        level.playSound(null, toTarget.blockPosition(), SoundEvents.SAND_STEP, SoundSource.PLAYERS, 0.75F, 1.15F);

        sweepLooseItemsAlongJumpPath(level, caster, fromCenter, toCenter);
    }

    @Override
    public void onFlowMultiCastOrigin(
            ServerLevel level,
            LivingEntity caster,
            SpellFlowModifier flow,
            int branchCount,
            SpellAssembly spell
    ) {
        if (flow != SpellFlowModifier.CHAIN_LEAP) {
            return;
        }
        BlockParticleOption sandDust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
        level.sendParticles(sandDust, caster.getX(), caster.getEyeY() - 0.2D, caster.getZ(),
                8 + branchCount * 2, 0.30D, 0.22D, 0.30D, 0.05D);
    }

    @Override
    public void onProjectileHitEntityFromFlow(
            ServerLevel level,
            SpellProjectileEntity projectile,
            @Nullable LivingEntity caster,
            Entity hitEntity,
            SpellAssembly spell,
            SubSpellSlot slot
    ) {
        if (spell.flowPart().flow() != SpellFlowModifier.CHAIN_LEAP) {
            return;
        }
        if (caster != null) {
            sweepLooseItemsAlongJumpPath(
                    level,
                    caster,
                    caster.getBoundingBox().getCenter(),
                    hitEntity.getBoundingBox().getCenter()
            );
        }
        if (hitEntity instanceof LivingEntity living && living.isAlive() && !spell.prefix().enforcesZeroEntityHarm()) {
            if (!isFriendlySummon(living, caster)
                    && (caster == null || !SpellCombatReactionEngine.isProtectedFromOffensiveSpell(
                            living, caster, spell.hasWardFriendlyFireSafeguard()))) {
                living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0));
            }
        }
    }

    /**
     * Sweeps loose {@link ItemEntity} stacks along a chain-leap flight segment straight to {@code caster}.
     */
    public static void sweepLooseItemsAlongJumpPath(
            ServerLevel level,
            LivingEntity caster,
            Vec3 fromCenter,
            Vec3 toCenter
    ) {
        Vec3 segSpan = toCenter.subtract(fromCenter);
        double segLen = segSpan.length();
        Vec3 segDir = segLen > 1.0E-4D ? segSpan.scale(1.0D / segLen) : new Vec3(0.0D, 0.0D, 1.0D);
        AABB pathBox = new AABB(fromCenter, toCenter).inflate(2.25D);
        Vec3 casterGoal = caster.position().add(0.0D, 0.55D, 0.0D);

        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, pathBox, Entity::isAlive)) {
            if (distanceToRaySegment(item.position(), fromCenter, segDir, segLen) <= 2.25D) {
                Vec3 toCaster = casterGoal.subtract(item.position());
                double dist = toCaster.length();
                item.setNoPickUpDelay();
                if (dist <= 3.5D) {
                    item.teleportTo(casterGoal.x, casterGoal.y, casterGoal.z);
                } else {
                    item.setDeltaMovement(toCaster.scale(1.0D / dist).scale(Math.min(1.15D, 0.55D + dist * 0.08D)));
                    item.hasImpulse = true;
                }
            }
        }
    }

    // =========================================================================
    // PART 2: DELIVERY FORM MUTATIONS (ALL 9 ARID FORMS)
    // =========================================================================

    @Override
    public void onProjectileSpawnedFromForm(
            ServerLevel level,
            SpellProjectileEntity projectile,
            LivingEntity caster,
            SpellAssembly spell,
            SubSpellSlot slot
    ) {
        BlockParticleOption sandDust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
        level.sendParticles(sandDust, projectile.getX(), projectile.getY(), projectile.getZ(), 8, 0.18D, 0.18D, 0.18D, 0.05D);
        level.playSound(null, caster.blockPosition(), SoundEvents.SAND_PLACE, SoundSource.PLAYERS, 0.65F, 1.30F);
    }

    @Override
    public void onProjectileTickFromForm(ServerLevel level, SpellProjectileEntity projectile, SubSpellSlot slot) {
        BlockParticleOption sandDust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
        level.sendParticles(sandDust, projectile.getX(), projectile.getY(), projectile.getZ(), 3, 0.14D, 0.14D, 0.14D, 0.02D);
        if ((projectile.tickCount & 1) == 0) {
            level.sendParticles(
                    TimedTintableParticleOption.linear(ModParticles.TINTABLE_VORTEX.get(), DUNE_DERVISH_HEX_COLOR, 18, 0.72F, 0.14F),
                    projectile.getX(), projectile.getY(), projectile.getZ(), 1, 0.08D, 0.08D, 0.08D, 0.01D
            );
        }
    }

    @Override
    public void onProjectileHitEntityFromForm(
            ServerLevel level,
            SpellProjectileEntity projectile,
            @Nullable LivingEntity caster,
            Entity hitEntity,
            SpellAssembly spell,
            SubSpellSlot slot
    ) {
        // Section 6.12 Dust Devil Missile:
        // Miniature swirling desert vortex (#C2B28F) launching struck mobs 3 blocks backward upon collision
        // with swirling sand trail (0 standalone damage unless Harm is slotted, and 0 fire extinguishing)!
        int tier = spell.getEffectiveTier();
        Vec3 impactPos = hitEntity.getBoundingBox().getCenter();
        SpellWorldVfxManager.broadcastProjectileImpact(
                level, impactPos, new Vec3(0.0D, 1.0D, 0.0D), EssenceType.ARID, null, 1.20F, tier
        );

        if (hitEntity instanceof LivingEntity living && living.isAlive() && !spell.prefix().enforcesZeroEntityHarm()) {
            if (!isFriendlySummon(living, caster)
                    && (caster == null || !SpellCombatReactionEngine.isProtectedFromOffensiveSpell(
                            living, caster, spell.hasWardFriendlyFireSafeguard()))) {
                if (!SpellCombatReactionEngine.isBossEntity(level, living)) {
                    Vec3 knock = projectile.getDeltaMovement();
                    Vec3 horiz = new Vec3(knock.x, 0.0D, knock.z);
                    if (horiz.lengthSqr() < 1.0E-4D && caster != null) {
                        horiz = living.position().subtract(caster.position());
                        horiz = new Vec3(horiz.x, 0.0D, horiz.z);
                    }
                    if (horiz.lengthSqr() > 1.0E-6D) {
                        // ~1.30 horizontal + 0.38 vertical reliably launches mobs ~3 blocks backward!
                        Vec3 push = horiz.normalize().scale(1.30D);
                        SpellExecutionEngine.applySyncedMotion(living, new Vec3(push.x, 0.38D, push.z));
                    }
                }
            }
        }

        BlockParticleOption sandDust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
        level.sendParticles(sandDust, projectile.getX(), projectile.getY(0.5D), projectile.getZ(), 24, 0.38D, 0.38D, 0.38D, 0.09D);
        level.playSound(null, BlockPos.containing(impactPos), SoundEvents.SAND_BREAK, SoundSource.PLAYERS, 0.85F, 0.90F);
    }

    @Override
    public void onProjectileHitBlockFromForm(
            ServerLevel level,
            SpellProjectileEntity projectile,
            @Nullable LivingEntity caster,
            BlockHitResult blockHit,
            SpellAssembly spell,
            SubSpellSlot slot
    ) {
        BlockPos hitPos = blockHit.getBlockPos();
        Vec3 loc = blockHit.getLocation();
        Vec3 normal = Vec3.atLowerCornerOf(blockHit.getDirection().getUnitVec3i());
        SpellWorldVfxManager.broadcastProjectileImpact(
                level, loc, normal, EssenceType.ARID, null, 1.05F, spell.getEffectiveTier()
        );
        BlockParticleOption sandDust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SANDSTONE.defaultBlockState());
        level.sendParticles(sandDust, loc.x, loc.y + 0.1D, loc.z, 18, 0.28D, 0.22D, 0.28D, 0.07D);
        level.playSound(null, hitPos, SoundEvents.SAND_BREAK, SoundSource.PLAYERS, 0.75F, 0.95F);
    }

    // =========================================================================
    // FORM MUTATION 2 — SIROCCO SANDSTREAM (BEAM)
    // =========================================================================

    @Override
    public void onBeamFormCast(
            ServerLevel level,
            LivingEntity caster,
            Vec3 direction,
            double maxReach,
            List<LivingEntity> hitEntities,
            BlockHitResult blockHit,
            SpellAssembly spell,
            SubSpellSlot slot,
            @Nullable EssenceType fallbackMateria,
            float apparatusPotency
    ) {
        // Section 6.12 Sirocco Sandstream (#C2B28F):
        // Continuous high-pressure jet of abrasive desert sand steadily repelling enemies with pushback velocity,
        // inflicting channel-tight Blindness (18t) while channeled, and dousing surface fire along the entire beam reach!
        int tier = spell.getEffectiveTier();
        boolean zeroHarm = spell.prefix().enforcesZeroEntityHarm();
        boolean hasHarm = slotExecutesHarmVerb(slot);
        float flawPot = spell.flawProfile().getPotencyMultiplier();
        float beamDmg = MateriaStageTable.getBaseCombatDamageHp(tier) * Math.max(0.25F, apparatusPotency) * 0.65F * flawPot;

        Vec3 normDir = direction.lengthSqr() > 1.0E-4D ? direction.normalize() : caster.getLookAngle().normalize();
        Vec3 muzzle = caster.getEyePosition().subtract(0.0D, 0.18D, 0.0D).add(normDir.scale(0.35D));
        Vec3 endPos = blockHit.getType() == HitResult.Type.BLOCK
                ? blockHit.getLocation()
                : muzzle.add(normDir.scale(maxReach));

        Vec3 horizDir = new Vec3(normDir.x, 0.0D, normDir.z);
        Vec3 push = horizDir.lengthSqr() > 1.0E-4D
                ? horizDir.normalize().scale(0.88D)
                : normDir.scale(0.88D);

        Set<UUID> seen = new HashSet<>();
        for (LivingEntity hit : hitEntities) {
            if (!hit.isAlive() || hit == caster || !seen.add(hit.getUUID()) || isFriendlySummon(hit, caster)) continue;
            if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(hit, caster, spell.hasWardFriendlyFireSafeguard())) {
                continue;
            }
            hit.clearFire();
            if (!zeroHarm) {
                hit.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 18, 0));
                if (!SpellCombatReactionEngine.isBossEntity(level, hit)) {
                    SpellExecutionEngine.applySyncedMotion(hit, new Vec3(push.x, Math.max(0.20D, hit.getDeltaMovement().y), push.z));
                }
                if (!hasHarm) {
                    SpellCombatReactionEngine.hurtWithAridMateriaAdvantage(level, hit, caster, beamDmg, false, false);
                }
            }
        }

        double effectiveLen = Math.min(maxReach, muzzle.distanceTo(endPos) + 0.75D);
        BlockParticleOption sandDust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
        for (double d = 1.0D; d <= effectiveLen; d += 1.25D) {
            Vec3 pt = muzzle.add(normDir.scale(d));
            extinguishFireAround(level, BlockPos.containing(pt), 1);
            if (((int) d & 1) == 0) {
                level.sendParticles(sandDust, pt.x, pt.y, pt.z, 2, 0.14D, 0.14D, 0.14D, 0.03D);
            }
        }
        if (level.getGameTime() % 6L == 0L) {
            level.playSound(null, caster.blockPosition(), SoundEvents.SAND_STEP, SoundSource.PLAYERS, 0.65F, 0.80F);
        }
    }

    // =========================================================================
    // FORM MUTATION 3 — HABOOB SANDSTORM NOVA (RADIAL BURST)
    // =========================================================================

    @Override
    public void onRadialBurstFormCast(
            ServerLevel level,
            LivingEntity caster,
            Vec3 center,
            double radius,
            Vec3 direction,
            SpellAssembly spell,
            SubSpellSlot slot,
            @Nullable EssenceType fallbackMateria,
            float apparatusPotency
    ) {
        // Section 6.12 Haboob Sandstorm Nova:
        // Explosive 360° desert dust burst (tier-scaled circular radius: 6.0m at T1-2 up to 17.0m at T10)
        // knocking mobs backward, blinding hostiles ONLY for 3s (60t), extinguishing fires, and drying water pools
        // into Sandstone (50%) or Packed Mud (50%) across the full circular radius!
        int tier = spell.getEffectiveTier();
        double r = Math.max(6.0D, radius);
        double rSq = (r + 0.45D) * (r + 0.45D);
        boolean zeroHarm = spell.prefix().enforcesZeroEntityHarm();
        boolean hasHarm = slotExecutesHarmVerb(slot);
        boolean safeWard = spell.hasWardFriendlyFireSafeguard();
        float novaDmg = MateriaStageTable.getBaseCombatDamageHp(tier)
                * Math.max(0.45F, apparatusPotency) * 0.60F * spell.flawProfile().getPotencyMultiplier();

        SpellWorldVfxManager.broadcastRadialNova(level, center, r, EssenceType.ARID, null, tier);

        AABB box = new AABB(center.x - r, center.y - 2.0D, center.z - r, center.x + r, center.y + 3.0D, center.z + r);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive)) {
            if (e == caster || isFriendlySummon(e, caster)) continue;
            double dx = e.getX() - center.x;
            double dz = e.getZ() - center.z;
            if (dx * dx + dz * dz > (r + 0.5D) * (r + 0.5D)) continue;
            if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(e, caster, safeWard)) {
                continue;
            }
            e.clearFire();
            if (!zeroHarm) {
                if (isHostileEntity(e, caster)) {
                    e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                }
                if (!SpellCombatReactionEngine.isBossEntity(level, e)) {
                    Vec3 away = e.position().subtract(center);
                    Vec3 horiz = new Vec3(away.x, 0.0D, away.z);
                    Vec3 dir = horiz.lengthSqr() > 1.0E-4D ? horiz.normalize() : new Vec3(1.0D, 0.0D, 0.0D);
                    SpellExecutionEngine.applySyncedMotion(e, new Vec3(dir.x * 1.22D, 0.38D, dir.z * 1.22D));
                }
                if (!hasHarm) {
                    SpellCombatReactionEngine.hurtWithAridMateriaAdvantage(level, e, caster, novaDmg, false, true);
                }
            }
        }

        BlockPos cPos = BlockPos.containing(center);
        int br = (int) Math.ceil(r);
        for (BlockPos p : BlockPos.betweenClosed(cPos.offset(-br, -2, -br), cPos.offset(br, 2, br))) {
            double dx = (p.getX() + 0.5D) - center.x;
            double dz = (p.getZ() + 0.5D) - center.z;
            if (dx * dx + dz * dz > rSq) continue;
            BlockState bs = level.getBlockState(p);
            if (SpellExecutionEngine.isProtectedBlockOrContainer(level, p, bs)) continue;
            if (bs.is(BlockTags.FIRE)) {
                level.removeBlock(p, false);
            } else if (bs.is(Blocks.WATER) || bs.is(Blocks.BUBBLE_COLUMN)) {
                // Dry shallow/bed water blocks into Sandstone (50%) or Packed Mud (50%), and evaporate upper water layers cleanly!
                BlockState below = level.getBlockState(p.below());
                if (!below.isAir() && !below.is(Blocks.WATER) && !below.is(Blocks.BUBBLE_COLUMN)) {
                    level.setBlockAndUpdate(p, level.random.nextBoolean()
                            ? Blocks.SANDSTONE.defaultBlockState()
                            : Blocks.PACKED_MUD.defaultBlockState());
                } else {
                    level.removeBlock(p, false);
                }
            } else if (bs.is(Blocks.WET_SPONGE)) {
                level.setBlockAndUpdate(p, Blocks.SPONGE.defaultBlockState());
            } else if (bs.is(Blocks.MUD)) {
                level.setBlockAndUpdate(p, Blocks.PACKED_MUD.defaultBlockState());
            }
        }

        BlockParticleOption sandDust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
        level.sendParticles(sandDust, center.x, center.y + 0.85D, center.z, 52, r * 0.45D, 0.65D, r * 0.45D, 0.12D);
        level.sendParticles(
                TimedTintableParticleOption.linear(ModParticles.TINTABLE_VORTEX.get(), DUNE_DERVISH_HEX_COLOR, 28, 1.15F, 0.18F),
                center.x, center.y + 0.65D, center.z, 18, r * 0.35D, 0.45D, r * 0.35D, 0.03D
        );
        level.playSound(null, cPos, SoundEvents.SAND_BREAK, SoundSource.PLAYERS, 1.0F, 0.72F);
        level.playSound(null, cPos, SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.PLAYERS, 0.75F, 0.85F);
    }

    // =========================================================================
    // FORM MUTATION 4 — DESICCATING MUMMIFICATION STRIKE (TOUCH / STRIKE)
    // =========================================================================

    @Override
    public void onTouchStrikeFormCast(
            ServerLevel level,
            LivingEntity caster,
            Vec3 direction,
            List<LivingEntity> hitEntities,
            SpellAssembly spell,
            SubSpellSlot slot,
            @Nullable EssenceType fallbackMateria,
            float apparatusPotency
    ) {
        // Section 6.12 Desiccating Mummification Strike:
        // Inflicts Slowness II and Hunger for 4s (80t) on struck living targets; killing an animal or mob
        // directly with this strike causes it to drop dried cured meat and 1-2 Sand strictly once!
        int tier = spell.getEffectiveTier();
        long now = level.getGameTime();
        long immediateMummifyUntil = now + 2L;
        Vec3 slashDir = direction.lengthSqr() > 1.0E-4D ? direction.normalize() : caster.getLookAngle().normalize();

        SpellWorldVfxManager.broadcastCrescentSlash(
                level, caster.getEyePosition().subtract(0.0D, 0.28D, 0.0D), slashDir, 2.85D, EssenceType.ARID, null, tier
        );

        if (spell.prefix().enforcesZeroEntityHarm()) {
            for (LivingEntity hit : hitEntities) {
                if (hit != null) {
                    EntityHelper.getPersistentData(hit).remove(SpellLingeringZoneManager.TAG_ARID_MUMMIFY_DROPS_UNTIL);
                }
            }
            return;
        }

        boolean safeWard = spell.hasWardFriendlyFireSafeguard();
        BlockParticleOption sandDust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SANDSTONE.defaultBlockState());
        Set<UUID> seen = new HashSet<>();
        for (LivingEntity hit : hitEntities) {
            if (hit == null || hit == caster || !seen.add(hit.getUUID())) continue;
            CompoundTag data = EntityHelper.getPersistentData(hit);
            if (isFriendlySummon(hit, caster)
                    || SpellCombatReactionEngine.isProtectedFromOffensiveSpell(hit, caster, safeWard)) {
                data.remove(SpellLingeringZoneManager.TAG_ARID_MUMMIFY_DROPS_UNTIL);
                continue;
            }

            // Scope mummification loot conversion strictly to the immediate killing blow!
            data.putLong(SpellLingeringZoneManager.TAG_ARID_MUMMIFY_DROPS_UNTIL, immediateMummifyUntil);

            if (hit.isAlive() && !hit.isDeadOrDying()) {
                hit.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 1));
                hit.addEffect(new MobEffectInstance(MobEffects.HUNGER, 80, 0));
                data.remove(SpellLingeringZoneManager.TAG_ARID_MUMMIFY_DROPS_UNTIL);
            } else {
                desiccateFreshNearbyLoot(level, hit);
            }

            level.sendParticles(sandDust, hit.getX(), hit.getY(0.7D), hit.getZ(), 18, 0.30D, 0.40D, 0.30D, 0.07D);
        }
        level.playSound(null, caster.blockPosition(), SoundEvents.SAND_BREAK, SoundSource.PLAYERS, 0.90F, 0.85F);
    }

    /**
     * Converts raw animal/mob drops into dried cured meat equivalents for <i>Desiccating Mummification Strike</i>
     * (invoked both by {@code MobDropHandler} during loot generation and by {@link #desiccateFreshNearbyLoot}).
     */
    public static ItemStack desiccateRawDropToCuredMeat(ServerLevel level, ItemStack raw) {
        if (raw.isEmpty()) return raw;
        int count = raw.getCount();

        if (raw.is(Items.BEEF)) return new ItemStack(Items.COOKED_BEEF, count);
        if (raw.is(Items.PORKCHOP)) return new ItemStack(Items.COOKED_PORKCHOP, count);
        if (raw.is(Items.CHICKEN)) return new ItemStack(Items.COOKED_CHICKEN, count);
        if (raw.is(Items.MUTTON)) return new ItemStack(Items.COOKED_MUTTON, count);
        if (raw.is(Items.RABBIT)) return new ItemStack(Items.COOKED_RABBIT, count);
        if (raw.is(Items.COD)) return new ItemStack(Items.COOKED_COD, count);
        if (raw.is(Items.SALMON)) return new ItemStack(Items.COOKED_SALMON, count);
        if (ModItems.RAW_AURORAFOWL.isPresent() && raw.is(ModItems.RAW_AURORAFOWL.get())) {
            return new ItemStack(ModItems.COOKED_AURORAFOWL.get(), count);
        }
        if (raw.is(Items.ROTTEN_FLESH)) return new ItemStack(Items.COOKED_BEEF, count);
        if (raw.is(Items.KELP)) return new ItemStack(Items.DRIED_KELP, count);
        if (raw.is(Items.WET_SPONGE)) return new ItemStack(Items.SPONGE, count);

        if (raw.is(ItemTags.MEAT) || raw.is(ItemTags.FISHES) || raw.has(DataComponents.FOOD)) {
            Optional<RecipeHolder<SmeltingRecipe>> smelted = level.recipeAccess()
                    .getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(raw.copyWithCount(1)), level);
            if (smelted.isPresent()) {
                ItemStack out = smelted.get().value().assemble(new SingleRecipeInput(raw.copyWithCount(1)), level.registryAccess());
                if (!out.isEmpty()) {
                    out.setCount(Math.min(out.getMaxStackSize(), count * Math.max(1, out.getCount())));
                    return out;
                }
            }
        }
        return raw;
    }

    /**
     * Sweeps freshly spawned loot entities around {@code slainEntity} when a direct lethal hit kills an animal/mob,
     * converting raw drops into cured meat and spawning 1–2 desiccated Sand strictly once per slain creature.
     */
    public static void desiccateFreshNearbyLoot(ServerLevel level, LivingEntity slainEntity) {
        AABB dropBox = slainEntity.getBoundingBox().inflate(2.4D);
        for (ItemEntity itemEntity : level.getEntitiesOfClass(ItemEntity.class, dropBox, Entity::isAlive)) {
            if (itemEntity.getAge() <= 5) {
                ItemStack stack = itemEntity.getItem();
                ItemStack cured = desiccateRawDropToCuredMeat(level, stack);
                if (cured != stack && !cured.isEmpty()) {
                    itemEntity.setItem(cured);
                }
            }
        }

        CompoundTag data = EntityHelper.getPersistentData(slainEntity);
        if (!data.getBoolean("SpellAridSandSpawned").orElse(false)) {
            data.putBoolean("SpellAridSandSpawned", true);
            ItemEntity sandDrop = new ItemEntity(
                    level,
                    slainEntity.getX(),
                    slainEntity.getY() + 0.25D,
                    slainEntity.getZ(),
                    new ItemStack(Items.SAND, 1 + level.random.nextInt(2))
            );
            sandDrop.setDefaultPickUpDelay();
            level.addFreshEntity(sandDrop);
        }

        BlockParticleOption sandDust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
        level.sendParticles(sandDust, slainEntity.getX(), slainEntity.getY(0.5D), slainEntity.getZ(),
                20, 0.35D, 0.35D, 0.35D, 0.06D);
    }

    // =========================================================================
    // FORM MUTATION 5 — SANDSTORM VEIL (AURA / SELF)
    // =========================================================================

    @Override
    public void onAuraFormCast(
            ServerLevel level,
            LivingEntity caster,
            double radius,
            SpellAssembly spell,
            SubSpellSlot slot,
            @Nullable EssenceType fallbackMateria,
            float apparatusPotency
    ) {
        // Section 6.12 Sandstorm Veil (#C2B28F):
        // - Cuts hostile mob AI detection range by an exact 50% (CommonLivingEntityMixin)
        // - Deflects incoming hostile arrows every tick & forms temporary dry sandstone crusts over water (SpellLingeringZoneManager)
        // - Registers Arid defensive affinity (mutually volatile clash: 1.50x incoming Water damage)
        int tier = spell.getEffectiveTier();
        int dur = 200 + tier * 40;
        long now = level.getGameTime();

        CompoundTag data = EntityHelper.getPersistentData(caster);
        data.putLong(SpellLingeringZoneManager.TAG_ARID_VEIL_UNTIL, now + dur);
        data.putInt("SpellWardTier", tier);

        SpellCombatReactionEngine.syncEntityBarrierState(level, caster, 0.75F, null);
        SpellWorldVfxManager.broadcastWardShell(
                level, caster.position(), Math.max(1.35D, caster.getBbWidth() * 1.35D),
                EssenceType.ARID, null, Math.min(dur, 120), tier
        );
        SpellWorldVfxManager.broadcastArcaneSeal(
                level, caster.position().add(0.0D, 0.04D, 0.0D), 2.6D, EssenceType.ARID, null, 52, tier
        );

        BlockParticleOption sandDust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
        level.sendParticles(sandDust, caster.getX(), caster.getY(0.8D), caster.getZ(), 30, 0.55D, 0.65D, 0.55D, 0.08D);
        level.sendParticles(
                TimedTintableParticleOption.linear(ModParticles.TINTABLE_MIST.get(), DUNE_DERVISH_HEX_COLOR, 32, 1.05F, 0.10F),
                caster.getX(), caster.getY(0.85D), caster.getZ(), 14, 0.55D, 0.55D, 0.55D, 0.02D
        );
        level.playSound(null, caster.blockPosition(), SoundEvents.SAND_PLACE, SoundSource.PLAYERS, 0.85F, 0.90F);
    }

    // =========================================================================
    // FORM MUTATION 6 — DESICCATION SIPHON SIGIL (GLYPH / TRAP)
    // =========================================================================

    @Override
    public boolean onGlyphFormCast(
            ServerLevel level,
            LivingEntity caster,
            Vec3 glyphCenter,
            double radius,
            SpellAssembly spell,
            SubSpellSlot slot,
            @Nullable EssenceType fallbackMateria,
            float apparatusPotency
    ) {
        // Section 4.6 & 6.12 Desiccation Siphon Sigil:
        // - Surface-snapped desert trap (1.0s arming, 10m or Tier 5+ indefinite lifetime, 50% Sneak-Right-Click disarm refund)
        // - Supports Single-Use Detonator (100%) and Repeating Glyphic Sentry (3 pulses @ 60%, 2.0s re-arm)
        // - Releases a circular 4.0m burst of parched mineral dust against living targets (skipping Undead),
        //   dealing 0 standalone explosion damage (unless Harm is slotted), draining player hunger, and applying
        //   Weakness I + severe Slowness to living non-player mobs!
        int tier = spell.getEffectiveTier();
        int maxWaitTicks = tier >= 5 ? Integer.MAX_VALUE : 12_000;
        BlockPos surfaceBlock = findGroundSurfaceNear(level, BlockPos.containing(glyphCenter));
        Vec3 snappedCenter = new Vec3(glyphCenter.x, surfaceBlock.getY() + 1.02D, glyphCenter.z);
        double padRad = Math.max(2.4D, Math.min(4.0D, radius));
        double padRadSq = padRad * padRad;

        String formSubMode = slot.formPart().subMode();
        String effSubMode = slot.primaryEffect().subMode();
        String normalizedFormSub = formSubMode == null ? "" : formSubMode.toLowerCase(Locale.ROOT);
        String normalizedEffSub = effSubMode == null ? "" : effSubMode.toLowerCase(Locale.ROOT);
        final boolean repeatingSentry = normalizedFormSub.contains("repeat")
                || normalizedFormSub.contains("sentry")
                || normalizedEffSub.contains("repeat")
                || normalizedEffSub.contains("sentry");
        final int[] pulsesRemaining = {repeatingSentry ? 3 : 1};
        final long[] cooldownUntilTick = {0L};

        SpellWorldVfxManager.broadcastArcaneSeal(level, snappedCenter, 2.2D, EssenceType.ARID, null, 52, tier);
        level.sendParticles(
                TimedTintableParticleOption.linear(ModParticles.RUNE_FEHU.get(), DUNE_DERVISH_HEX_COLOR, 32, 0.90F, 0.04F),
                snappedCenter.x, snappedCenter.y + 0.08D, snappedCenter.z, 5, 0.45D, 0.05D, 0.45D, 0.005D
        );
        level.playSound(null, BlockPos.containing(snappedCenter), SoundEvents.STONE_PLACE, SoundSource.PLAYERS, 0.80F, 0.95F);

        SpellLingeringZoneManager.registerZone(level, new SpellLingeringZoneManager.ActiveSpellZone(
                caster, snappedCenter, 4.0D, maxWaitTicks, level.getGameTime(), spell, slot, fallbackMateria, apparatusPotency,
                (srv, zone, elapsed) -> {
                    if (elapsed > zone.maxDurationTicks || pulsesRemaining[0] <= 0) return false;
                    if (elapsed % 24 == 0) {
                        srv.sendParticles(
                                TimedTintableParticleOption.linear(ModParticles.RUNE_FEHU.get(), DUNE_DERVISH_HEX_COLOR, 26, 0.82F, 0.03F),
                                zone.center.x, zone.center.y + 0.06D, zone.center.z, 2, 0.55D, 0.03D, 0.55D, 0.002D
                        );
                    }
                    if (elapsed < 20) return true; // 1.0s arming delay (Section 4.6)

                    LivingEntity owner = zone.resolveCaster(srv);
                    long now = srv.getGameTime();
                    if (repeatingSentry && now < cooldownUntilTick[0]) {
                        return true;
                    }

                    boolean safeWard = zone.spell != null && zone.spell.hasWardFriendlyFireSafeguard();
                    boolean zeroHarm = zone.spell != null && zone.spell.prefix().enforcesZeroEntityHarm();

                    AABB triggerBox = new AABB(
                            zone.center.x - padRad, zone.center.y - 1.0D, zone.center.z - padRad,
                            zone.center.x + padRad, zone.center.y + 2.2D, zone.center.z + padRad
                    );
                    List<LivingEntity> stepped = srv.getEntitiesOfClass(LivingEntity.class, triggerBox, e -> {
                        if (!e.isAlive() || e == owner) return false;
                        if (e.getType().is(EntityTypeTags.UNDEAD)) return false;
                        if (isFriendlySummon(e, owner)) return false;
                        if (owner != null && e.isAlliedTo(owner)) return false;
                        if (owner != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(e, owner, safeWard)) {
                            return false;
                        }
                        double dx = e.getX() - zone.center.x;
                        double dz = e.getZ() - zone.center.z;
                        return (dx * dx + dz * dz) <= padRadSq;
                    });
                    if (stepped.isEmpty()) return true;

                    float pulseScale = repeatingSentry ? 0.60F : 1.0F;
                    int debuffDur = Math.max(60, Math.round((100 + tier * 15) * pulseScale));
                    int hungerDrain = Math.max(3, Math.round((6 + tier / 2.0F) * pulseScale));
                    double siphonRad = 4.0D;
                    double siphonRadSq = siphonRad * siphonRad;

                    SpellWorldVfxManager.broadcastRadialNova(srv, zone.center, siphonRad, EssenceType.ARID, null, tier);
                    SpellWorldVfxManager.broadcastTornadoVortex(srv, zone.center, 2.2D, 4.5D, EssenceType.ARID, null, 60, tier);
                    BlockParticleOption sandDust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SANDSTONE.defaultBlockState());
                    srv.sendParticles(sandDust, zone.center.x, zone.center.y + 0.65D, zone.center.z, 44, 1.45D, 0.55D, 1.45D, 0.12D);
                    srv.playSound(null, BlockPos.containing(zone.center), SoundEvents.SAND_BREAK, SoundSource.PLAYERS, 1.0F, 0.70F);

                    AABB siphonBox = new AABB(
                            zone.center.x - siphonRad, zone.center.y - 2.0D, zone.center.z - siphonRad,
                            zone.center.x + siphonRad, zone.center.y + 3.2D, zone.center.z + siphonRad
                    );
                    for (LivingEntity target : srv.getEntitiesOfClass(LivingEntity.class, siphonBox, LivingEntity::isAlive)) {
                        if (target == owner || isFriendlySummon(target, owner)) continue;
                        if (target.getType().is(EntityTypeTags.UNDEAD)) continue;
                        double dx = target.getX() - zone.center.x;
                        double dz = target.getZ() - zone.center.z;
                        if (dx * dx + dz * dz > siphonRadSq) continue;
                        if (owner != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(target, owner, safeWard)) {
                            continue;
                        }

                        if (!zeroHarm) {
                            // Severe Slowness (Slowness III + 45% transient speed sap) & Hunger point drain!
                            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, debuffDur, 2));
                            target.addEffect(new MobEffectInstance(MobEffects.HUNGER, debuffDur, 2));
                            SpellCombatReactionEngine.applyTimedMovementSpeedSap(target, srv, 0.45D * pulseScale, debuffDur);

                            if (target instanceof Player player) {
                                if (!player.getAbilities().invulnerable && !player.getAbilities().instabuild) {
                                    FoodData food = player.getFoodData();
                                    int nextFood = Math.max(0, food.getFoodLevel() - hungerDrain);
                                    food.setFoodLevel(nextFood);
                                    food.setSaturation(Math.max(0.0F, Math.min((float) nextFood, food.getSaturationLevel() - hungerDrain)));
                                }
                            } else {
                                // Living non-player mobs suffer parched metabolic exhaustion (Weakness I)!
                                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, debuffDur, 0));
                            }
                        }

                        if (zone.spell != null && zone.slot != null) {
                            SpellExecutionEngine.deliverSubSpellOnEntity(
                                    srv, owner, target, Vec3.ZERO, zone.spell, zone.slot, zone.fallbackMateria, zone.apparatusPotency * pulseScale
                            );
                        }
                    }

                    if (repeatingSentry) {
                        int rem = pulsesRemaining[0] - 1;
                        pulsesRemaining[0] = rem;
                        if (rem > 0) {
                            cooldownUntilTick[0] = now + 40L; // 2.0s re-arm delay (Section 4.6)
                            return true;
                        }
                    }
                    return false;
                }
        ).markDisarmableGlyph());
        return true;
    }

    // =========================================================================
    // FORM MUTATION 7 — SANDBLAST BLUNDERBUSS WAVE (CONE / SPRAY)
    // =========================================================================

    @Override
    public void onConeFormCast(
            ServerLevel level,
            LivingEntity caster,
            Vec3 direction,
            double coneRange,
            List<LivingEntity> hitTargets,
            SpellAssembly spell,
            SubSpellSlot slot,
            @Nullable EssenceType fallbackMateria,
            float apparatusPotency
    ) {
        // Section 6.12 Sandblast Blunderbuss Wave:
        // Exact 60-degree cone of coarse abrasive sand & sharp sandstone shrapnel:
        // - Heavy pushback knockback & Blindness for 2s (40t)
        // - Scours grass off dirt into dry Sand / Dirt
        // - Strips bark off barked logs while leaving already-stripped logs untouched, and petrifies unstrippable logs into Petrified Log / Petrified Wood!
        int tier = spell.getEffectiveTier();
        double range = Math.max(5.5D, coneRange);
        Vec3 normDir = direction.lengthSqr() > 1.0E-4D ? direction.normalize() : caster.getLookAngle().normalize();
        Vec3 originEye = caster.getEyePosition().subtract(0.0D, 0.20D, 0.0D);
        boolean zeroHarm = spell.prefix().enforcesZeroEntityHarm();
        boolean hasHarm = slotExecutesHarmVerb(slot);
        boolean safeWard = spell.hasWardFriendlyFireSafeguard();
        float shrapnelDmg = MateriaStageTable.getBaseCombatDamageHp(tier)
                * Math.max(0.45F, apparatusPotency) * 0.65F * spell.flawProfile().getPotencyMultiplier();

        SpellWorldVfxManager.broadcastVortexCone(level, originEye, normDir, range, EssenceType.ARID, null, tier);

        // Enforce exact 60-degree cone (+/- 30 deg -> cos(30 deg) = 0.8660254D) across both hitTargets and area sweep!
        List<LivingEntity> candidates = new ArrayList<>();
        for (LivingEntity hit : hitTargets) {
            if (hit != null && hit.isAlive() && hit != caster && isInsideSixtyDegreeCone(originEye, normDir, range, hit)) {
                candidates.add(hit);
            }
        }
        AABB entityBox = caster.getBoundingBox().expandTowards(normDir.scale(range)).inflate(range * 0.65D);
        for (LivingEntity cand : level.getEntitiesOfClass(LivingEntity.class, entityBox, LivingEntity::isAlive)) {
            if (cand != caster && isInsideSixtyDegreeCone(originEye, normDir, range, cand)) {
                candidates.add(cand);
            }
        }

        Set<UUID> seen = new HashSet<>();
        for (LivingEntity cand : candidates) {
            if (!cand.isAlive() || !seen.add(cand.getUUID()) || isFriendlySummon(cand, caster)) continue;
            if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(cand, caster, safeWard)) {
                continue;
            }
            if (!zeroHarm) {
                cand.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0));
                if (!SpellCombatReactionEngine.isBossEntity(level, cand)) {
                    SpellExecutionEngine.applySyncedMotion(cand, new Vec3(normDir.x * 1.40D, 0.38D, normDir.z * 1.40D));
                }
                if (!hasHarm) {
                    SpellCombatReactionEngine.hurtWithAridMateriaAdvantage(level, cand, caster, shrapnelDmg, false, true);
                } else if (!hitTargets.contains(cand)) {
                    SpellExecutionEngine.deliverSubSpellOnEntity(
                            level, caster, cand, normDir, spell, slot, fallbackMateria, apparatusPotency
                    );
                }
            }
        }

        int blockReach = (int) Math.ceil(range);
        BlockPos startBp = BlockPos.containing(originEye);
        double rangeSq = (range + 0.5D) * (range + 0.5D);
        for (BlockPos p : BlockPos.betweenClosed(
                startBp.offset(-blockReach, -2, -blockReach),
                startBp.offset(blockReach, 3, blockReach))) {
            Vec3 toBlock = Vec3.atCenterOf(p).subtract(originEye);
            double dSq = toBlock.lengthSqr();
            if (dSq < 0.5D || dSq > rangeSq) continue;
            if (toBlock.scale(1.0D / Math.sqrt(dSq)).dot(normDir) < SANDBLAST_CONE_HALF_ANGLE_COS) continue;

            BlockState bs = level.getBlockState(p);
            if (bs.isAir() || SpellExecutionEngine.isProtectedBlockOrContainer(level, p, bs)) continue;

            if (bs.is(Blocks.GRASS_BLOCK) || bs.is(Blocks.PODZOL) || bs.is(Blocks.MYCELIUM)
                    || bs.is(Blocks.MOSS_BLOCK) || bs.is(Blocks.ROOTED_DIRT) || bs.is(Blocks.FARMLAND)) {
                level.setBlockAndUpdate(p, level.random.nextBoolean()
                        ? Blocks.SAND.defaultBlockState()
                        : Blocks.DIRT.defaultBlockState());
            } else if (bs.is(BlockTags.LOGS) || isLogOrWoodPillarBlock(bs)) {
                stripOrPetrifyLog(level, p, bs);
            }
        }

        BlockParticleOption sandDust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SANDSTONE.defaultBlockState());
        level.sendParticles(sandDust,
                originEye.x + normDir.x * 2.4D,
                originEye.y + normDir.y * 2.4D,
                originEye.z + normDir.z * 2.4D,
                42, 0.95D, 0.55D, 0.95D, 0.16D);
        level.playSound(null, caster.blockPosition(), SoundEvents.SAND_BREAK, SoundSource.PLAYERS, 1.0F, 0.80F);
        level.playSound(null, caster.blockPosition(), SoundEvents.BREEZE_SHOOT, SoundSource.PLAYERS, 0.80F, 0.75F);
    }

    // =========================================================================
    // FORM MUTATION 8 — HABOOB SANDSTORM DOWNPOUR (RAIN / SKYFALL)
    // =========================================================================

    @Override
    public boolean onSkyfallFormCast(
            ServerLevel level,
            LivingEntity caster,
            Vec3 impactCenter,
            double radius,
            SpellAssembly spell,
            SubSpellSlot slot,
            @Nullable EssenceType fallbackMateria,
            float apparatusPotency
    ) {
        // Section 6.12 Haboob Sandstorm Downpour:
        // Swirling desert dust storm scaling from 6.0s (120t) & 12.0m diameter (6.0m radius) at Tier 1
        // up to 13.2s (264t) at Tier 10; pelts enemies with abrasive grit, inflicts Blindness and exact 30%
        // movement speed sap, dries water source blocks, and breaks leaf blocks into sticks across the full storm radius!
        int tier = spell.getEffectiveTier();
        int stormTicks = resolveHaboobDownpourDurationTicks(tier);
        double r = resolveHaboobDownpourRadius(tier, radius);

        SpellWorldVfxManager.broadcastSkyfallPillar(level, impactCenter, r, EssenceType.ARID, null, stormTicks, tier);
        level.playSound(null, BlockPos.containing(impactCenter), SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.PLAYERS, 1.0F, 0.68F);

        SpellLingeringZoneManager.registerZone(level, new SpellLingeringZoneManager.ActiveSpellZone(
                caster, impactCenter, r, stormTicks, level.getGameTime(), spell, slot, fallbackMateria, apparatusPotency,
                (srv, zone, elapsed) -> {
                    if (elapsed > zone.maxDurationTicks) return false;
                    BlockPos groundFloor = BlockPos.containing(zone.center);
                    double ceilingH = probeOverheadClearance(srv, groundFloor, 9);

                    if (elapsed % 4 == 0) {
                        BlockParticleOption sandDust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
                        srv.sendParticles(sandDust,
                                zone.center.x, zone.center.y + ceilingH * 0.55D, zone.center.z,
                                30, zone.radius * 0.55D, ceilingH * 0.35D, zone.radius * 0.55D, 0.10D);
                    }

                    if (elapsed % 15 == 0) {
                        LivingEntity owner = zone.resolveCaster(srv);
                        int br = (int) Math.ceil(zone.radius);
                        int topY = Math.max(2, (int) Math.ceil(ceilingH));
                        double rSq = (zone.radius + 0.5D) * (zone.radius + 0.5D);

                        for (BlockPos p : BlockPos.betweenClosed(groundFloor.offset(-br, -1, -br), groundFloor.offset(br, topY, br))) {
                            double dx = (p.getX() + 0.5D) - zone.center.x;
                            double dz = (p.getZ() + 0.5D) - zone.center.z;
                            if (dx * dx + dz * dz > rSq) continue;

                            BlockState bs = srv.getBlockState(p);
                            if (bs.isAir() || SpellExecutionEngine.isProtectedBlockOrContainer(srv, p, bs)) continue;
                            if ((bs.is(Blocks.WATER) && bs.getFluidState().isSource()) || bs.is(Blocks.BUBBLE_COLUMN)) {
                                srv.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                            } else if (bs.is(BlockTags.LEAVES) && srv.random.nextFloat() < 0.45F) {
                                srv.removeBlock(p, false);
                                Block.popResource(srv, p, new ItemStack(Items.STICK, 1 + srv.random.nextInt(2)));
                            }
                        }

                        boolean zeroHarm = zone.spell != null && zone.spell.prefix().enforcesZeroEntityHarm();
                        boolean safeWard = zone.spell != null && zone.spell.hasWardFriendlyFireSafeguard();
                        boolean hasHarm = slotExecutesHarmVerb(zone.slot);
                        float flawPot = zone.spell != null ? zone.spell.flawProfile().getPotencyMultiplier() : 1.0F;
                        float gritDmg = Math.max(1.5F,
                                MateriaStageTable.getBaseCombatDamageHp(tier) * Math.max(0.35F, zone.apparatusPotency) * 0.32F * flawPot);

                        AABB area = new AABB(
                                zone.center.x - zone.radius, zone.center.y - 2.0D, zone.center.z - zone.radius,
                                zone.center.x + zone.radius, zone.center.y + ceilingH + 0.5D, zone.center.z + zone.radius
                        );
                        for (LivingEntity v : srv.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && e != owner)) {
                            if (isFriendlySummon(v, owner)) continue;
                            double dx = v.getX() - zone.center.x;
                            double dz = v.getZ() - zone.center.z;
                            if (dx * dx + dz * dz > rSq) continue;
                            if (owner != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(v, owner, safeWard)) {
                                continue;
                            }

                            if (!zeroHarm) {
                                v.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0));
                                // Exact 30% movement speed sap (Guide Section 6.12)!
                                SpellCombatReactionEngine.applyTimedMovementSpeedSap(v, srv, 0.30D, 25L);
                            }

                            if (zone.spell != null && zone.slot != null) {
                                SpellExecutionEngine.deliverSubSpellOnEntity(
                                        srv, owner, v, new Vec3(0.0D, -1.0D, 0.0D),
                                        zone.spell, zone.slot, zone.fallbackMateria, zone.apparatusPotency * 0.35F
                                );
                            }
                            if (!zeroHarm && !hasHarm && v.isAlive()) {
                                SpellCombatReactionEngine.hurtWithAridMateriaAdvantage(srv, v, owner, gritDmg, false, true);
                            }
                        }
                        srv.playSound(null, groundFloor, SoundEvents.SAND_STEP, SoundSource.PLAYERS, 0.70F, 0.75F);
                    }
                    return true;
                }
        ));
        return true;
    }

    /**
     * Tier-scaled <i>Haboob Sandstorm Downpour</i> duration in ticks across Spell Tiers 1–10:
     * {@code 120} ticks ({@code 6.0s}) at Tier 1 up to {@code 264} ticks ({@code 13.2s}) at Tier 10.
     */
    public static int resolveHaboobDownpourDurationTicks(int tier) {
        return 120 + (Math.clamp(tier, 1, 10) - 1) * 16;
    }

    /**
     * Tier-scaled <i>Haboob Sandstorm Downpour</i> circular radius across Spell Tiers 1–10:
     * {@code 6.0D} ({@code 12.0m} diameter) at Tier 1 scaling upward across Tiers 1–10.
     */
    public static double resolveHaboobDownpourRadius(int tier) {
        return resolveHaboobDownpourRadius(tier, 0.0D);
    }

    /**
     * Tier-scaled <i>Haboob Sandstorm Downpour</i> circular radius across Spell Tiers 1–10:
     * {@code 6.0D} ({@code 12.0m} diameter) at Tier 1 up to {@code 16.8D+} at Tier 10 (or {@code baseRadius} if wider).
     */
    public static double resolveHaboobDownpourRadius(int tier, double baseRadius) {
        return Math.max(6.0D + (Math.clamp(tier, 1, 10) - 1) * 1.2D, baseRadius);
    }

    // =========================================================================
    // FORM MUTATION 9 — DUNE-DERVISH EIDOLON SUITE (SUMMON TRIAD)
    // =========================================================================

    @Override
    public void onSummonFormSpawned(
            ServerLevel level,
            LivingEntity caster,
            Entity summonEntity,
            Vec3 spawnPos,
            double radius,
            SpellAssembly spell,
            SubSpellSlot slot
    ) {
        int tier = spell.getEffectiveTier();
        CompoundTag tag = EntityHelper.getPersistentData(summonEntity);
        tag.putString("SpellEidolonMateria", EssenceType.ARID.name());
        tag.putInt("SpellEidolonTintRGB", DUNE_DERVISH_HEX_COLOR);

        SpellWorldVfxManager.broadcastSummonPillar(level, spawnPos, 1.35D, EssenceType.ARID, null, tier);

        BlockParticleOption sandDust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SANDSTONE.defaultBlockState());
        level.sendParticles(sandDust, spawnPos.x, spawnPos.y + 0.85D, spawnPos.z, 28, 0.48D, 0.65D, 0.48D, 0.08D);
        level.playSound(null, BlockPos.containing(spawnPos), SoundEvents.STONE_PLACE, SoundSource.PLAYERS, 0.90F, 0.90F);
    }

    // =========================================================================
    // PART 3: CORE EFFECT MUTATIONS — MIRAGE STEP, PETROFACTION, HEX, CAUTERIZE
    // =========================================================================

    @Override
    public void onBlinkCast(ServerLevel level, LivingEntity caster, Vec3 departurePos, Vec3 arrivalPos, int potencyTier) {
        // Section 6.12 Mirage Step:
        // Dissolves the caster into a swirl of desert dust, reforming at the target location and leaving
        // a 4.0s distraction-only 3D Heat Mirage Decoy at departure (vanishes harmlessly on expiry; non-damaging Blindness if broken)!
        int tier = Math.max(1, potencyTier);
        SpellWorldVfxManager.broadcastBlinkRift(level, departurePos, arrivalPos, EssenceType.ARID, tier);
        SpellWorldVfxManager.broadcastTornadoVortex(level, departurePos, 1.85D, 4.5D, EssenceType.ARID, null, 60, tier);
        SpellWorldVfxManager.broadcastTornadoVortex(level, arrivalPos, 1.85D, 4.5D, EssenceType.ARID, null, 60, tier);

        BlockParticleOption sandDust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
        level.sendParticles(sandDust, departurePos.x, departurePos.y + 0.95D, departurePos.z, 28, 0.38D, 0.65D, 0.38D, 0.08D);
        level.sendParticles(sandDust, arrivalPos.x, arrivalPos.y + 0.95D, arrivalPos.z, 24, 0.38D, 0.65D, 0.38D, 0.08D);
        level.playSound(null, BlockPos.containing(departurePos), SoundEvents.SAND_BREAK, SoundSource.PLAYERS, 0.85F, 0.95F);
        level.playSound(null, BlockPos.containing(arrivalPos), SoundEvents.SAND_PLACE, SoundSource.PLAYERS, 0.85F, 1.10F);

        float mirageHp = 10.0F + tier * 3.0F;
        SpellEidolonEntity mirageDecoy = SpellEidolonEntity.spawnShortLivedDecoy(
                level, caster, departurePos, EssenceType.ARID, mirageHp, 80, "Heat Mirage Decoy", null
        );
        if (mirageDecoy != null) {
            EntityHelper.getPersistentData(mirageDecoy).putBoolean("SpellAridMirageDistractionOnly", true);
        }
        for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(BlockPos.containing(departurePos)).inflate(9.0D), LivingEntity::isAlive)) {
            if (mob == mirageDecoy || mob.isAlliedTo(caster) || isFriendlySummon(mob, caster)) continue;
            if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(mob, caster, true)) continue;
            if (mob instanceof Monster || mob.getTarget() == caster) {
                mob.setTarget(mirageDecoy);
            }
        }
    }

    @Override
    public boolean onTransmuteBlock(ServerLevel level, @Nullable LivingEntity caster, BlockPos pos, BlockState state, int potencyTier) {
        // Section 6.12 Petrofaction & Desiccation (Transmute-only):
        // Dries mud into clay, dries wet sponges, compacts sand into sandstone, dries farmland/turf into dirt,
        // bakes clay/packed mud into terracotta, evaporates water, and petrifies unstrippable logs into
        // ModBlocks.PETRIFIED_LOG / ModBlocks.PETRIFIED_WOOD while leaving already-stripped logs untouched!
        boolean didAny = false;
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2.25D), Entity::isAlive)) {
            if (onTransmuteDroppedItem(level, caster, item, potencyTier)) {
                didAny = true;
            }
        }

        if (SpellExecutionEngine.isProtectedBlockOrContainer(level, pos, state)) {
            return didAny;
        }

        if (state.is(Blocks.MUD)) {
            level.setBlockAndUpdate(pos, Blocks.CLAY.defaultBlockState());
            emitDesiccationVfx(level, pos);
            return true;
        }
        if (state.is(Blocks.MUDDY_MANGROVE_ROOTS)) {
            level.setBlockAndUpdate(pos, Blocks.MANGROVE_ROOTS.defaultBlockState());
            emitDesiccationVfx(level, pos);
            return true;
        }
        if (state.is(Blocks.PACKED_MUD) || state.is(Blocks.CLAY)) {
            level.setBlockAndUpdate(pos, Blocks.TERRACOTTA.defaultBlockState());
            emitDesiccationVfx(level, pos);
            return true;
        }
        if (state.is(Blocks.WET_SPONGE)) {
            level.setBlockAndUpdate(pos, Blocks.SPONGE.defaultBlockState());
            emitDesiccationVfx(level, pos);
            return true;
        }
        if (state.is(Blocks.SAND)) {
            level.setBlockAndUpdate(pos, Blocks.SANDSTONE.defaultBlockState());
            emitDesiccationVfx(level, pos);
            return true;
        }
        if (state.is(Blocks.RED_SAND)) {
            level.setBlockAndUpdate(pos, Blocks.RED_SANDSTONE.defaultBlockState());
            emitDesiccationVfx(level, pos);
            return true;
        }
        if (state.is(Blocks.FARMLAND) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.PODZOL)
                || state.is(Blocks.MYCELIUM) || state.is(Blocks.MOSS_BLOCK) || state.is(Blocks.ROOTED_DIRT)) {
            level.setBlockAndUpdate(pos, Blocks.DIRT.defaultBlockState());
            emitDesiccationVfx(level, pos);
            return true;
        }
        if (state.is(Blocks.WATER) || state.is(Blocks.BUBBLE_COLUMN)) {
            level.removeBlock(pos, false);
            emitDesiccationVfx(level, pos);
            return true;
        }
        if (state.is(BlockTags.WOODEN_SLABS)) {
            petrifyWoodenSlab(level, pos, state);
            emitDesiccationVfx(level, pos);
            return true;
        }
        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (isPetrifiedLogOrWood(state, blockId) || isAlreadyStrippedLogPath(blockId.getPath())) {
            // Leave already-stripped & already-petrified logs untouched without falling through to organic-char fallback!
            return true;
        }
        if (state.is(BlockTags.LOGS) || isLogOrWoodPillarBlock(state)) {
            boolean changed = stripOrPetrifyLog(level, pos, state);
            if (changed) {
                emitDesiccationVfx(level, pos);
            }
            return changed || didAny;
        }
        return didAny;
    }

    @Override
    public boolean onTransmuteDroppedItem(ServerLevel level, @Nullable LivingEntity caster, ItemEntity itemEntity, int potencyTier) {
        ItemStack stack = itemEntity.getItem();
        if (stack.isEmpty()) return false;
        int count = stack.getCount();
        ItemStack result = ItemStack.EMPTY;

        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String itemPath = itemId.getPath();
        if (isPetrifiedLogOrWoodItem(stack, itemId) || isAlreadyStrippedLogPath(itemPath)) {
            // Leave already-stripped & already-petrified log items untouched without charring into Charcoal!
            return true;
        }

        if (stack.is(Items.WET_SPONGE)) {
            result = new ItemStack(Items.SPONGE, count);
        } else if (stack.is(Items.MUD)) {
            result = new ItemStack(Items.CLAY, count);
        } else if (stack.is(Items.CLAY_BALL)) {
            result = new ItemStack(Items.BRICK, count);
        } else if (stack.is(Items.CLAY) || stack.is(Items.PACKED_MUD)) {
            result = new ItemStack(Items.TERRACOTTA, count);
        } else if (stack.is(Items.SAND)) {
            result = new ItemStack(Items.SANDSTONE, count);
        } else if (stack.is(Items.RED_SAND)) {
            result = new ItemStack(Items.RED_SANDSTONE, count);
        } else if (stack.is(Items.ROTTEN_FLESH)) {
            result = new ItemStack(Items.LEATHER, count);
        } else if (stack.is(Items.KELP)) {
            result = new ItemStack(Items.DRIED_KELP, count);
        } else if (stack.is(Items.WATER_BUCKET)) {
            result = new ItemStack(Items.BUCKET, count);
        } else if (stack.is(ItemTags.WOODEN_SLABS)) {
            result = new ItemStack(Items.PETRIFIED_OAK_SLAB, count);
        } else if (stack.is(ItemTags.LOGS) || isLogOrWoodItemPath(itemPath)) {
            Optional<Item> strippedOpt = BuiltInRegistries.ITEM.getOptional(
                    ResourceLocation.fromNamespaceAndPath(itemId.getNamespace(), "stripped_" + itemPath)
            );
            if (strippedOpt.isPresent()) {
                result = new ItemStack(strippedOpt.get(), count);
            } else {
                boolean sixSidedWood = itemPath.endsWith("_wood") || itemPath.endsWith("_hyphae");
                Item petrifiedItem = resolvePetrifiedLogOrWoodItem(sixSidedWood);
                if (petrifiedItem != null) {
                    result = new ItemStack(petrifiedItem, count);
                }
            }
        } else {
            ItemStack cured = desiccateRawDropToCuredMeat(level, stack);
            if (cured != stack) {
                result = cured;
            }
        }

        if (!result.isEmpty()) {
            itemEntity.setItem(result);
            refundSubLinearBatchFuelDiscount(caster, potencyTier, count);
            BlockParticleOption sandDust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SANDSTONE.defaultBlockState());
            level.sendParticles(sandDust, itemEntity.getX(), itemEntity.getY(0.3D), itemEntity.getZ(), 10, 0.20D, 0.20D, 0.20D, 0.05D);
            level.playSound(null, itemEntity.blockPosition(), SoundEvents.STONE_PLACE, SoundSource.PLAYERS, 0.55F, 1.15F);
            return true;
        }
        return false;
    }

    @Override
    public boolean onPersistentHexTick(ServerLevel level, LivingEntity target, int potencyTier) {
        // Section 5.6 & 6.12 Desiccation Mummification Hex:
        // - Persistent milk-immune dehydrating curse (cleansed strictly via Water or Restoration magic or caster defeat)
        // - Deals 0 continuous HP tick damage!
        // - Inflicts Hunger III, scales Slowness II / III / IV across Hex Levels I–III, and locks natural health regeneration
        // - Doubles incoming Fire damage (2.0x) and applies monster-melee Desiccated Fragility (25%/35%/50% bypass & 1.30x/1.45x/1.60x knockback)!
        int stackCount = SpellCombatReactionEngine.getHexStackLevel(target);
        int slownessAmp = resolveDesiccationHexSlownessAmplifier(stackCount);
        if (target.hasEffect(MobEffects.REGENERATION)) {
            target.removeEffect(MobEffects.REGENERATION);
        }
        target.addEffect(new MobEffectInstance(MobEffects.HUNGER, 38, 2, true, true));
        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 38, slownessAmp, true, true));

        BlockParticleOption sandDust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
        level.sendParticles(sandDust, target.getX(), target.getY(0.7D), target.getZ(), 6, 0.25D, 0.35D, 0.25D, 0.04D);
        return true;
    }

    /**
     * Scales <i>Desiccation Mummification Hex</i> Slowness amplifier across Hex Levels I–III ({@code stackCount} 1–3):
     * {@code Slowness II} ({@code amp 1}), {@code Slowness III} ({@code amp 2}), {@code Slowness IV} ({@code amp 3}).
     */
    public static int resolveDesiccationHexSlownessAmplifier(int stackCount) {
        return Math.clamp(stackCount, 1, 3);
    }

    /**
     * Scales monster-melee <i>Desiccated Fragility</i> physical armor bypass fraction across Hex Levels I–III ({@code stackCount} 1–3):
     * {@code 0.25F} ({@code 25%}), {@code 0.35F} ({@code 35%}), {@code 0.50F} ({@code 50%}).
     */
    public static float resolveDesiccatedArmorBypassFraction(int stackCount) {
        return switch (Math.clamp(stackCount, 1, 3)) {
            case 1 -> 0.25F;
            case 2 -> 0.35F;
            default -> 0.50F;
        };
    }

    /**
     * Scales monster-melee <i>Desiccated Fragility</i> knockback multiplier across Hex Levels I–III ({@code stackCount} 1–3):
     * {@code 1.30F} ({@code +30%}), {@code 1.45F} ({@code +45%}), {@code 1.60F} ({@code +60%}).
     */
    public static float resolveDesiccatedKnockbackMultiplier(int stackCount) {
        return switch (Math.clamp(stackCount, 1, 3)) {
            case 1 -> 1.30F;
            case 2 -> 1.45F;
            default -> 1.60F;
        };
    }

    @Override
    public void onEffectAppliedToEntity(
            ServerLevel level,
            @Nullable LivingEntity caster,
            LivingEntity target,
            Vec3 direction,
            SpellCoreEffect effect,
            int potencyTier,
            SpellAssembly spell
    ) {
        if (effect == SpellCoreEffect.RESTORATION) {
            performMineralCauterization(level, caster, target, potencyTier);
        }
    }

    /**
     * Checks whether a player has sufficient hunger reserves (strict {@code >= 16} in Survival/Adventure,
     * or Creative {@code instabuild}) to execute <i>Mineral Cauterization</i>.
     */
    public static boolean canPerformMineralCauterization(int foodLevel, boolean instabuild) {
        return instabuild || foodLevel >= 16;
    }

    /**
     * Executes Section 6.12 <i>Mineral Cauterization</i>: requires {@code >= 16} hunger points in Survival/Adventure,
     * deducts an exact {@code 16} hunger points (clamping saturation only to {@code Math.min(saturation, newFoodLevel)}),
     * heals burst HP, and grants {@code +2.0} Armor Toughness.
     *
     * @return {@code true} if wounds were cauterized, or {@code false} if blocked (e.g. {@code < 16} Survival hunger).
     */
    public static boolean performMineralCauterization(
            ServerLevel level,
            @Nullable LivingEntity caster,
            LivingEntity target,
            int potencyTier
    ) {
        if (target.getType().is(EntityTypeTags.UNDEAD)
                && target != caster
                && (caster == null || (!target.isAlliedTo(caster) && !isFriendlySummon(target, caster)))) {
            return false;
        }

        long now = level.getGameTime();
        CompoundTag targetData = EntityHelper.getPersistentData(target);
        if (targetData.getLong(TAG_LAST_MINERAL_CAUTERIZATION_TICK).orElse(-1L) == now) {
            return false;
        }

        Player hungerPayer = target instanceof Player tp ? tp : (caster instanceof Player cp ? cp : null);
        if (hungerPayer != null) {
            boolean instabuild = hungerPayer.getAbilities().instabuild;
            FoodData foodData = hungerPayer.getFoodData();
            int currentFood = foodData.getFoodLevel();
            if (!canPerformMineralCauterization(currentFood, instabuild)) {
                targetData.putLong(TAG_LAST_MINERAL_CAUTERIZATION_TICK, now);
                hungerPayer.displayClientMessage(
                        Component.literal("§6[Mineral Cauterization] §7Insufficient hunger (" + currentFood + "/16 required) to cauterize wounds!"),
                        true
                );
                return false;
            }
            if (!instabuild) {
                int newFoodLevel = currentFood - 16;
                foodData.setFoodLevel(newFoodLevel);
                foodData.setSaturation(Math.min(foodData.getSaturationLevel(), (float) newFoodLevel));
            }
        }

        targetData.putLong(TAG_LAST_MINERAL_CAUTERIZATION_TICK, now);

        int clampedTier = Math.clamp(potencyTier, 1, 10);
        float healAmt = 7.0F + clampedTier * 1.75F;
        int buffDur = 200 + clampedTier * 30;

        SpellCombatReactionEngine.notifyMagicalHeal(target, healAmt);
        target.heal(healAmt);
        SpellCombatReactionEngine.applyTimedDefenseBuff(target, level, 2.0D, 0.0D, buffDur);

        BlockParticleOption sandDust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SANDSTONE.defaultBlockState());
        level.sendParticles(sandDust, target.getX(), target.getY(0.8D), target.getZ(), 20, 0.32D, 0.45D, 0.32D, 0.06D);
        level.sendParticles(ParticleTypes.HEART, target.getX(), target.getY(1.05D), target.getZ(),
                Math.min(6, 2 + clampedTier / 2), 0.30D, 0.25D, 0.30D, 0.02D);
        level.playSound(null, target.blockPosition(), SoundEvents.STONE_PLACE, SoundSource.PLAYERS, 0.85F, 1.20F);
        return true;
    }

    // =========================================================================
    // SHARED BLOCK, PETROFACTION & FUEL HELPERS
    // =========================================================================

    /**
     * Resolves the resulting stripped or petrified {@link BlockState} for <i>Sandblast Blunderbuss Wave</i>
     * and <i>Petrofaction &amp; Desiccation</i>:
     * <ol>
     *     <li>If {@code state} is already {@link ModBlocks#PETRIFIED_LOG} / {@link ModBlocks#PETRIFIED_WOOD}
     *         OR is an already-stripped log/wood/stem/hyphae, returns {@code null} (left untouched!).</li>
     *     <li>If {@code state} has a stripped variant, returns that stripped {@link BlockState} preserving
     *         {@link RotatedPillarBlock#AXIS}.</li>
     *     <li>Otherwise, if {@code state} is an unstrippable log/wood ({@link BlockTags#LOGS}), returns
     *         {@link ModBlocks#PETRIFIED_WOOD} for {@code _wood} / {@code _hyphae} blocks or
     *         {@link ModBlocks#PETRIFIED_LOG} otherwise, preserving {@link RotatedPillarBlock#AXIS}.</li>
     * </ol>
     */
    public static @Nullable BlockState resolveStripOrPetrifyState(BlockState state) {
        if (state == null || state.isAir()) {
            return null;
        }
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        String path = id.getPath();

        // 1. Leave Petrified Log / Petrified Wood and already-stripped logs/woods/stems/hyphae untouched!
        if (isPetrifiedLogOrWood(state, id) || isAlreadyStrippedLogPath(path)) {
            return null;
        }

        Direction.Axis axis = state.hasProperty(RotatedPillarBlock.AXIS)
                ? state.getValue(RotatedPillarBlock.AXIS)
                : Direction.Axis.Y;

        // 2. Barked log/wood/stem/hyphae with a stripped variant -> stripped variant preserving AXIS!
        ResourceLocation strippedId = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "stripped_" + path);
        Optional<Block> strippedOpt = BuiltInRegistries.BLOCK.getOptional(strippedId);
        if (strippedOpt.isPresent()) {
            BlockState strippedState = strippedOpt.get().defaultBlockState();
            if (strippedState.hasProperty(RotatedPillarBlock.AXIS)) {
                strippedState = strippedState.setValue(RotatedPillarBlock.AXIS, axis);
            }
            return strippedState;
        }

        // 3. Unstrippable log/wood (no stripped variant) -> ModBlocks.PETRIFIED_WOOD or ModBlocks.PETRIFIED_LOG preserving AXIS!
        if (state.is(BlockTags.LOGS) || isLogOrWoodPillarBlock(state)) {
            boolean sixSidedWood = path.endsWith("_wood") || path.endsWith("_hyphae");
            Block petrifiedBlock = resolvePetrifiedLogOrWoodBlock(sixSidedWood);
            if (petrifiedBlock == null) {
                return null;
            }
            BlockState petrifiedState = petrifiedBlock.defaultBlockState();
            if (petrifiedState.hasProperty(RotatedPillarBlock.AXIS)) {
                petrifiedState = petrifiedState.setValue(RotatedPillarBlock.AXIS, axis);
            }
            return petrifiedState;
        }

        return null;
    }

    /**
     * Strips bark off {@code state} if a stripped variant exists, leaves already-stripped logs untouched,
     * and petrifies unstrippable logs into {@link ModBlocks#PETRIFIED_LOG} or {@link ModBlocks#PETRIFIED_WOOD}
     * preserving {@link RotatedPillarBlock#AXIS}.
     */
    public static boolean stripOrPetrifyLog(ServerLevel level, BlockPos pos, BlockState state) {
        BlockState next = resolveStripOrPetrifyState(state);
        if (next == null || next == state) {
            return false;
        }
        level.setBlockAndUpdate(pos, next);
        return true;
    }

    private static boolean isAlreadyStrippedLogPath(String path) {
        return path.startsWith("stripped_") || path.contains("_stripped_") || path.endsWith("_stripped");
    }

    private static boolean isLogOrWoodPillarBlock(BlockState state) {
        if (!(state.getBlock() instanceof RotatedPillarBlock)) {
            return false;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if ("petrified_log".equals(path) || "petrified_wood".equals(path)) {
            return false;
        }
        return isLogOrWoodItemPath(path);
    }

    private static boolean isLogOrWoodItemPath(String path) {
        if ("petrified_log".equals(path) || "petrified_wood".equals(path)) {
            return false;
        }
        return path.endsWith("_log")
                || path.endsWith("_wood")
                || path.endsWith("_stem")
                || path.endsWith("_hyphae");
    }

    private static boolean isPetrifiedLogOrWood(BlockState state, ResourceLocation id) {
        String path = id.getPath();
        if ("petrified_log".equals(path) || "petrified_wood".equals(path)) {
            return true;
        }
        if ("minecraft".equals(id.getNamespace())) {
            return false;
        }
        try {
            return (ModBlocks.PETRIFIED_LOG.isPresent() && state.is(ModBlocks.PETRIFIED_LOG.get()))
                    || (ModBlocks.PETRIFIED_WOOD.isPresent() && state.is(ModBlocks.PETRIFIED_WOOD.get()));
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Nullable
    private static Block resolvePetrifiedLogOrWoodBlock(boolean sixSidedWood) {
        ResourceLocation targetId = ResourceLocation.fromNamespaceAndPath(
                "entropica", sixSidedWood ? "petrified_wood" : "petrified_log"
        );
        Optional<Block> fromRegistry = BuiltInRegistries.BLOCK.getOptional(targetId);
        if (fromRegistry.isPresent()) {
            return fromRegistry.get();
        }
        try {
            var supplier = sixSidedWood ? ModBlocks.PETRIFIED_WOOD : ModBlocks.PETRIFIED_LOG;
            if (supplier.isPresent()) {
                return supplier.get();
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean isPetrifiedLogOrWoodItem(ItemStack stack, ResourceLocation id) {
        String path = id.getPath();
        if ("petrified_log".equals(path) || "petrified_wood".equals(path)) {
            return true;
        }
        if ("minecraft".equals(id.getNamespace())) {
            return false;
        }
        try {
            return (ModItems.PETRIFIED_LOG_ITEM.isPresent() && stack.is(ModItems.PETRIFIED_LOG_ITEM.get()))
                    || (ModItems.PETRIFIED_WOOD_ITEM.isPresent() && stack.is(ModItems.PETRIFIED_WOOD_ITEM.get()));
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Nullable
    private static Item resolvePetrifiedLogOrWoodItem(boolean sixSidedWood) {
        ResourceLocation targetId = ResourceLocation.fromNamespaceAndPath(
                "entropica", sixSidedWood ? "petrified_wood" : "petrified_log"
        );
        Optional<Item> fromRegistry = BuiltInRegistries.ITEM.getOptional(targetId);
        if (fromRegistry.isPresent()) {
            return fromRegistry.get();
        }
        try {
            var supplier = sixSidedWood ? ModItems.PETRIFIED_WOOD_ITEM : ModItems.PETRIFIED_LOG_ITEM;
            if (supplier.isPresent()) {
                return supplier.get();
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void petrifyWoodenSlab(ServerLevel level, BlockPos pos, BlockState state) {
        BlockState petrifiedSlab = Blocks.PETRIFIED_OAK_SLAB.defaultBlockState();
        if (state.hasProperty(SlabBlock.TYPE) && petrifiedSlab.hasProperty(SlabBlock.TYPE)) {
            SlabType slabType = state.getValue(SlabBlock.TYPE);
            petrifiedSlab = petrifiedSlab.setValue(SlabBlock.TYPE, slabType);
        }
        if (petrifiedSlab.hasProperty(SlabBlock.WATERLOGGED)) {
            petrifiedSlab = petrifiedSlab.setValue(SlabBlock.WATERLOGGED, false);
        }
        level.setBlockAndUpdate(pos, petrifiedSlab);
    }

    private static void emitDesiccationVfx(ServerLevel level, BlockPos pos) {
        BlockParticleOption sandDust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SANDSTONE.defaultBlockState());
        level.sendParticles(sandDust, pos.getX() + 0.5D, pos.getY() + 0.55D, pos.getZ() + 0.5D,
                12, 0.28D, 0.28D, 0.28D, 0.05D);
        level.playSound(null, pos, SoundEvents.STONE_PLACE, SoundSource.PLAYERS, 0.55F, 1.05F);
    }

    private static void extinguishFireAround(ServerLevel level, BlockPos center, int rad) {
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-rad, -1, -rad), center.offset(rad, 1, rad))) {
            if (level.getBlockState(p).is(BlockTags.FIRE)) {
                level.removeBlock(p, false);
            }
        }
    }

    private static boolean isFriendlySummon(Entity entity, @Nullable LivingEntity caster) {
        return entity instanceof SpellEidolonEntity eid
                && caster != null
                && (eid.isOwnedBy(caster) || eid.isFriendlyTo(caster));
    }

    private static boolean isHostileEntity(LivingEntity entity, @Nullable LivingEntity caster) {
        if (caster != null && (entity == caster
                || entity.isAlliedTo(caster)
                || isFriendlySummon(entity, caster)
                || SpellExecutionEngine.isFriendlyAllyForOasis(caster, entity))) {
            return false;
        }
        if (entity instanceof Enemy) {
            return true;
        }
        if (entity instanceof Mob mob && mob.getTarget() != null) {
            LivingEntity mobTarget = mob.getTarget();
            if (caster == null || mobTarget == caster || mobTarget.isAlliedTo(caster) || isFriendlySummon(mobTarget, caster)) {
                return true;
            }
        }
        return entity instanceof Player player
                && caster != null
                && entity != caster
                && !player.isCreative()
                && !player.isSpectator();
    }

    private static boolean isInsideSixtyDegreeCone(Vec3 origin, Vec3 normDir, double maxRange, LivingEntity candidate) {
        Vec3 to = candidate.getBoundingBox().getCenter().subtract(origin);
        double dist = to.length();
        if (dist <= 1.0E-4D || dist > maxRange + 0.5D) {
            return false;
        }
        return to.scale(1.0D / dist).dot(normDir) >= SANDBLAST_CONE_HALF_ANGLE_COS;
    }

    private static boolean slotExecutesHarmVerb(@Nullable SubSpellSlot slot) {
        if (slot == null) return false;
        if (slot.primaryEffect().effect().getRootFamily() == SpellCoreEffect.RootFamily.HARM) return true;
        return slot.secondaryEffect()
                .map(s -> s.effect().getRootFamily() == SpellCoreEffect.RootFamily.HARM)
                .orElse(false);
    }

    private static void refundSubLinearBatchFuelDiscount(@Nullable LivingEntity caster, int tier, int stackCount) {
        if (!(caster instanceof Player player) || stackCount <= 1) return;
        float discountFrac = Math.min(0.30F, 0.04F * (stackCount - 1));
        long refundMfum = Math.round(MateriaStageTable.getBaseMfumCastCost(tier) * discountFrac);
        if (refundMfum > 0L) {
            SpellFuelService.restorePlayerMateriaFuel(player, EssenceType.ARID, refundMfum);
        }
    }

    private static BlockPos findGroundSurfaceNear(ServerLevel level, BlockPos start) {
        if (!level.getBlockState(start).getCollisionShape(level, start).isEmpty()) {
            for (int up = 1; up <= 4; up++) {
                BlockPos above = start.above(up);
                if (level.getBlockState(above).getCollisionShape(level, above).isEmpty()) {
                    return above.below();
                }
            }
            return start;
        }
        for (int down = 1; down <= 8; down++) {
            BlockPos below = start.below(down);
            if (!level.getBlockState(below).getCollisionShape(level, below).isEmpty()) {
                return below;
            }
        }
        return start.below();
    }

    private static double probeOverheadClearance(ServerLevel level, BlockPos groundFloor, int maxProbe) {
        for (int dy = 4; dy <= maxProbe; dy++) {
            BlockPos check = groundFloor.above(dy);
            if (!level.getBlockState(check).getCollisionShape(level, check).isEmpty()) {
                return Math.max(3.6D, dy - 0.55D);
            }
        }
        return maxProbe;
    }

    private static double distanceToRaySegment(Vec3 point, Vec3 segStart, Vec3 normDir, double maxLen) {
        Vec3 rel = point.subtract(segStart);
        double proj = Mth.clamp(rel.dot(normDir), 0.0D, maxLen);
        return point.distanceTo(segStart.add(normDir.scale(proj)));
    }
}
