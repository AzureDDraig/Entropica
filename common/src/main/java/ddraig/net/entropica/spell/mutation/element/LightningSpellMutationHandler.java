package ddraig.net.entropica.spell.mutation.element;

import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.client.particle.TimedTintableParticleOption;
import ddraig.net.entropica.entity.SpellEidolonEntity;
import ddraig.net.entropica.entity.projectile.SpellProjectileEntity;
import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModEffects;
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
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CopperBulbBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;

/**
 * Complete per-part Signature Mutation implementation for <b>Lightning Materia (Base Type #12)</b>
 * (Spellcrafting System Guide Sections 1.2B, 1.7, 2.2, 5.6 &amp; 6.13).
 *
 * <p>Canonical Advantage: <b>Strong against EARTH (+1) and WATER (+1)</b> |
 * <b>Weak against VOID (-1) and WATER (-1)</b> (Mutually volatile with water bodies;
 * wet targets suffer {@code +100%} Conductive Overcharge bonus damage!).</p>
 */
public final class LightningSpellMutationHandler implements MateriaPartMutationHandler {

    public static final int VOLT_SPARK_HEX_COLOR = 0xFFE600;
    public static final int VOLT_PLASMA_CYAN_HEX = 0xB8F4FF;

    private static final double TESLA_SHOTGUN_HALF_CONE_COS = Math.cos(Math.toRadians(30.0D)); // Exact 60° cone (+/- 30°)

    private static final EquipmentSlot[] WORN_ARMOR_SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
    };

    private static final Set<String> METALLIC_ARMOR_MATERIAL_TOKENS = Set.of(
            "iron", "chainmail", "gold", "golden", "gilded", "netherite", "copper",
            "bronze", "steel", "silver", "tin", "lead", "brass", "electrum",
            "cobalt", "titanium", "tungsten", "platinum", "zinc", "nickel",
            "aluminum", "aluminium", "osmium", "uranium", "mithril", "mythril",
            "orichalcum", "arcanite", "aegis", "hematite", "sanguine", "sanguinite",
            "bismuth", "crampons"
    );

    private static final Set<String> WEARABLE_ARMOR_PIECE_TOKENS = Set.of(
            "helmet", "helm", "chestplate", "cuirass", "breastplate", "tunic",
            "leggings", "greaves", "legguards", "pants", "boots", "sabatons",
            "treads", "shoes", "crampons", "armor", "armour", "mail", "plate"
    );

    @Override
    public EssenceType materiaType() {
        return EssenceType.LIGHTNING;
    }

    // =========================================================================
    // CANONICAL TITLES & DESCRIPTIONS (GUIDE SECTION 6.13)
    // =========================================================================

    @Override
    public @Nullable String resolveFlowTitle(SpellFlowModifier flow) {
        return switch (flow) {
            case CHAIN_LEAP -> "Supercharged Forked Chains";
            default -> null;
        };
    }

    @Override
    public @Nullable String resolveFlowDescription(SpellFlowModifier flow) {
        return switch (flow) {
            case CHAIN_LEAP -> "Leaping chains jump with near-instant speed and fork exponentially at each leap (1 -> 2 -> 4 targets, doubling further into 8 and 16 branches at higher Tiers), with jump distance boosted by +50% across wet mobs or water surfaces.";
            default -> null;
        };
    }

    @Override
    public String resolveFormTitle(SpellDeliveryForm form) {
        return switch (form) {
            case PROJECTILE -> "Plasma Bolt (Ball Lightning)";
            case BEAM -> "Continuous Tesla Arc";
            case RADIAL_BURST -> "Static EMP Nova";
            case TOUCH_STRIKE -> "Overcharge Discharge Strike";
            case AURA -> "Static Shroud (Living Lightning Rod)";
            case GLYPH -> "Tesla Arc Mine";
            case CONE -> "Forked Arc Fan (Tesla Shotgun)";
            case SKYFALL -> "Thunderstorm Skyfall (Bolt Barrage)";
            case SUMMON_AGENT, SUMMON_SENTRY, SUMMON_DECOY ->
                    SpellEidolonSpecs.resolveCanonicalBlueprintTitle(materiaType(), form.getSummonArchetype());
        };
    }

    @Override
    public String resolveFormDescription(SpellDeliveryForm form) {
        return switch (form) {
            case PROJECTILE -> "Fires a high-velocity sphere of crackling electricity (#FFE600) with near-instant flight speed; stuns the direct target for 1.0s, electrifies struck water pools, and discharges bonus shock sparks to wet or metal-armored mobs within 3 blocks.";
            case BEAM -> "Channels a sustained, blinding electric beam (#FFE600) that delivers rapid shock ticks to stagger movement and conducts rapidly through every water pool and wet entity along its line.";
            case RADIAL_BURST -> "Detonates in a brilliant 360-degree electric burst (tier-scaled 6m+ radius) that shocks all nearby mobs, locks their movement in place for 1.5s, and delivers a momentary level-15 pulse to adjacent redstone components.";
            case TOUCH_STRIKE -> "Melee strike shocks the target with high-voltage plasma, stunning them for 1.0s, arcing secondary shock sparks within 3 blocks, and granting the caster an exact +45% attack speed boost for 15s.";
            case AURA -> "Surrounds the caster in crackling electricity (#FFE600); grants +30% sprint speed while sprinting, retaliates against melee attackers with a 0.5s shock stun, and safely absorbs vanilla lightning strikes into 100% full Materia fuel.";
            case GLYPH -> "Surface-snapped electric trap (1.0s arming, 50% Sneak-Right-Click disarm refund) that paralyzes the triggering mob + up to 3 nearby foes within 4 blocks for 2.0s while powering adjacent redstone components for 4.0s.";
            case CONE -> "Unleashes an exact 60-degree spread of branching electrical arcs; shocks all enemies in the cone with a 1.0s stun, and conducts across water pools or during rain to extend its cone reach by +50% at full potency.";
            case SKYFALL -> "Summons a crackling stormcloud overhead (scaling from 12m diameter / 10s at Tier 1 up to 30m diameter / 19s at Tier 10) that repeatedly strikes enemies with lightning bolts, staggering mobs and electrifying water pools.";
            case SUMMON_AGENT -> "Summons an electric gold-yellow (#FFE600) Volt-Spark Agent that slashes with plasma arc-blades and leaves an electrified floor-spark trail behind as it runs.";
            case SUMMON_SENTRY -> "Anchors a high-voltage Tesla Coil Volt-Spark Sentry (#FFE600) that fires rapid homing Ball-Lightning orbs.";
            case SUMMON_DECOY -> "Conjures a crackling Volt-Spark Decoy (#FFE600) that taunts hostiles, live-shocks any entity passing through its body, and detonates into an EMP burst strictly upon combat destruction.";
        };
    }

    @Override
    public @Nullable String resolveEffectTitle(SpellCoreEffect effect) {
        return switch (effect) {
            case BLINK -> "Thunderstep";
            case TRANSMUTE -> "Galvanic Electrolysis & Smelting";
            case BREAK -> null;
            case AFFLICTION -> "Galvanic Overcharge Hex";
            case KINETIC -> "Magnetic Railgun";
            default -> "Voltaic " + effect.getDisplayName();
        };
    }

    @Override
    public @Nullable String resolveEffectDescription(SpellCoreEffect effect) {
        return switch (effect) {
            case BLINK -> "Instantly teleports the caster with a thunderclap, leaving a persistent electrified arc line between departure and arrival that shocks hostile entities crossing it.";
            case TRANSMUTE -> "Auto-smelts metallic ores and raw metals, manages copper oxidation and wax states, and fuses sand into fulgurite glass.";
            case BREAK -> null;
            case AFFLICTION -> "Persistent milk-immune electrical seizure curse (cleansed by Earth/Grounding magic, Restoration, or caster defeat): cuts attack and movement speed by 40%, disables shield blocking, and periodically arcs shock sparks to adjacent allies.";
            case KINETIC -> "Acts as an electromagnetic railgun, flinging metallic-armored entities with extreme velocity or launching the caster horizontally forward.";
            default -> "Infuses the spell effect with high-voltage Lightning Materia (+1 vs Earth & Water, +100% Conductive Overcharge vs wet targets, -1 vs Void).";
        };
    }

    // =========================================================================
    // PART 1: FLOW MUTATIONS — SUPERCHARGED FORKED CHAINS (FLOW: CHAINS ONLY)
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
        // Section 6.13 Supercharged Forked Chains:
        // SpellExecutionEngine handles Tier-scaled exponential forking (1 -> 2 -> 4 -> 8 -> 16)
        // and +50% (18m) jump distance across wet mobs or water surfaces via hasWaterAlongArc.
        // Emit crisp high-voltage spark burst & crackle on each leap (0 unlisted stun or pool AoE)!
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                toTarget.getX(), toTarget.getY(0.7D), toTarget.getZ(),
                16, 0.28D, 0.38D, 0.28D, 0.12D);
        level.playSound(null, toTarget.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.45F, 1.75F);
    }

    /**
     * Returns {@code true} if the chain arc between {@code from} and {@code to} passes over or through
     * a water surface block (granting the {@code +50%} jump-range boost in {@code SpellExecutionEngine}).
     */
    public static boolean hasWaterAlongArc(ServerLevel level, Vec3 from, Vec3 to) {
        Vec3 span = to.subtract(from);
        double len = span.length();
        if (len < 0.5D) return false;
        int samples = Math.clamp((int) Math.ceil(len / 1.5D), 2, 14);
        for (int i = 0; i <= samples; i++) {
            double t = i / (double) samples;
            Vec3 pt = from.add(span.scale(t));
            BlockPos bp = BlockPos.containing(pt);
            for (int dy = -2; dy <= 1; dy++) {
                if (isWaterConductiveBlock(level.getBlockState(bp.offset(0, dy, 0)))) {
                    return true;
                }
            }
        }
        return false;
    }

    // =========================================================================
    // PART 2: DELIVERY FORM MUTATIONS (ALL 9 LIGHTNING FORMS)
    // =========================================================================

    @Override
    public void onProjectileSpawnedFromForm(
            ServerLevel level,
            SpellProjectileEntity projectile,
            LivingEntity caster,
            SpellAssembly spell,
            SubSpellSlot slot
    ) {
        // Section 6.13 Plasma Bolt (Ball Lightning): zero gravity drop + near-instant flight speed!
        projectile.setNoGravity(true);
        Vec3 vel = projectile.getDeltaMovement();
        double speed = vel.length();
        if (speed > 1.0E-4D) {
            double boosted = Math.min(3.55D, Math.max(2.65D, speed * 1.85D));
            projectile.setDeltaMovement(vel.scale(boosted / speed));
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                projectile.getX(), projectile.getY(), projectile.getZ(),
                10, 0.16D, 0.16D, 0.16D, 0.10D);
        level.playSound(null, caster.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.55F, 1.80F);
    }

    @Override
    public void onProjectileTickFromForm(ServerLevel level, SpellProjectileEntity projectile, SubSpellSlot slot) {
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                projectile.getX(), projectile.getY(), projectile.getZ(),
                4, 0.12D, 0.12D, 0.12D, 0.08D);
        if ((projectile.tickCount & 1) == 0) {
            level.sendParticles(
                    TimedTintableParticleOption.linear(ModParticles.TINTABLE_ARC.get(), VOLT_SPARK_HEX_COLOR, 14, 0.78F, 0.12F),
                    projectile.getX(), projectile.getY(), projectile.getZ(),
                    1, 0.08D, 0.08D, 0.08D, 0.01D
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
        // Section 6.13 Plasma Bolt (Ball Lightning):
        // Stuns primary target for exact 1.0s (20t) and discharges bonus shock sparks (damage only, 0 stun)
        // to wet or metallic-armored mobs within 3.0m!
        int tier = spell.getEffectiveTier();
        Vec3 impactPos = hitEntity.getBoundingBox().getCenter();
        SpellWorldVfxManager.broadcastProjectileImpact(
                level, impactPos, new Vec3(0.0D, 1.0D, 0.0D), EssenceType.LIGHTNING, null, 1.20F, tier
        );

        if (hitEntity instanceof LivingEntity primary && !spell.prefix().enforcesZeroEntityHarm()) {
            boolean wardSafe = spell.hasWardFriendlyFireSafeguard();
            if (!isFriendlySummon(primary, caster)
                    && (caster == null || !SpellCombatReactionEngine.isProtectedFromOffensiveSpell(primary, caster, wardSafe))) {
                if (primary.isAlive()) {
                    applyParalysisStun(primary, 20);
                    if (!slotExecutesHarmVerb(slot)) {
                        float boltDmg = MateriaStageTable.getBaseCombatDamageHp(tier) * 0.50F * spell.flawProfile().getPotencyMultiplier();
                        SpellCombatReactionEngine.hurtWithLightningMateriaAdvantage(level, primary, caster, boltDmg, false, true);
                    }
                }
            }
            arcSecondarySparks(
                    level, caster, primary, 3.0D,
                    (2.8F + tier * 0.65F) * spell.flawProfile().getPotencyMultiplier(),
                    true, false, wardSafe, tier
            );
        }

        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, impactPos.x, impactPos.y, impactPos.z,
                26, 0.35D, 0.35D, 0.35D, 0.14D);
        level.playSound(null, BlockPos.containing(impactPos), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.70F, 1.60F);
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
        // Section 6.13 Plasma Bolt (Ball Lightning) block impact (Decision A1):
        // Electrifies struck connected water pools and arcs bonus shock damage (0 stun) to wet or metallic-armored
        // mobs within 3.0m, with 0 Materia battery / machine recharging!
        int tier = spell.getEffectiveTier();
        BlockPos hitPos = blockHit.getBlockPos();
        Vec3 loc = blockHit.getLocation();
        Vec3 normal = Vec3.atLowerCornerOf(blockHit.getDirection().getUnitVec3i());
        boolean wardSafe = spell.hasWardFriendlyFireSafeguard();
        boolean allowHarm = !spell.prefix().enforcesZeroEntityHarm();
        float flawPot = spell.flawProfile().getPotencyMultiplier();

        SpellWorldVfxManager.broadcastProjectileImpact(level, loc, normal, EssenceType.LIGHTNING, null, 1.05F, tier);
        electrifyConnectedWaterPool(
                level, caster, hitPos,
                (2.5F + tier * 0.60F) * flawPot, wardSafe, allowHarm, new HashSet<>()
        );

        if (allowHarm) {
            float sparkDmg = (2.4F + tier * 0.55F) * flawPot;
            for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, new AABB(loc, loc).inflate(3.0D), LivingEntity::isAlive)) {
                if (other == caster || isFriendlySummon(other, caster) || other.position().distanceTo(loc) > 3.2D) continue;
                if (caster != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(other, caster, wardSafe)) {
                    continue;
                }
                if (SpellLingeringZoneManager.isEntityWetOrSoaked(other) || isWearingMetallicArmor(other)) {
                    SpellCombatReactionEngine.hurtWithLightningMateriaAdvantage(level, other, caster, sparkDmg, false, true);
                    SpellWorldVfxManager.broadcastChainArc(
                            level, loc, other.getBoundingBox().getCenter(), EssenceType.LIGHTNING, null, tier
                    );
                }
            }
        }

        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, loc.x, loc.y + 0.1D, loc.z, 20, 0.28D, 0.25D, 0.28D, 0.12D);
        level.playSound(null, hitPos, SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.60F, 1.65F);
    }

    // =========================================================================
    // FORM MUTATION 2 — CONTINUOUS TESLA ARC (BEAM)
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
        // Section 6.13 Continuous Tesla Arc (#FFE600):
        // SpellExecutionEngine owns the single beam VFX slice per pulse.
        // Delivers tight channel-bound electric stagger (6t paralysis + 18t blindness) and conducts
        // through EVERY distinct water pool intersected along the entire beam length!
        int tier = spell.getEffectiveTier();
        boolean hasHarm = slotExecutesHarmVerb(slot);
        boolean allowHarm = !spell.prefix().enforcesZeroEntityHarm();
        float flawPot = spell.flawProfile().getPotencyMultiplier();
        float arcDmg = MateriaStageTable.getBaseCombatDamageHp(tier) * Math.max(0.25F, apparatusPotency) * 0.65F * flawPot;
        boolean wardSafe = spell.hasWardFriendlyFireSafeguard();

        Vec3 normDir = direction.lengthSqr() > 1.0E-4D ? direction.normalize() : caster.getLookAngle().normalize();
        Vec3 muzzle = caster.getEyePosition().subtract(0.0D, 0.18D, 0.0D).add(normDir.scale(0.35D));
        Vec3 endPos = blockHit.getType() == HitResult.Type.BLOCK
                ? blockHit.getLocation()
                : muzzle.add(normDir.scale(maxReach));

        if (allowHarm) {
            Set<UUID> seen = new HashSet<>();
            for (LivingEntity hit : hitEntities) {
                if (!hit.isAlive() || hit == caster || !seen.add(hit.getUUID()) || isFriendlySummon(hit, caster)) continue;
                if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(hit, caster, wardSafe)) continue;

                applyParalysisStun(hit, 6);
                hit.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 18, 0));
                if (!SpellCombatReactionEngine.isBossEntity(level, hit)) {
                    Vec3 v = hit.getDeltaMovement();
                    hit.setDeltaMovement(v.x * 0.18D, Math.min(0.08D, v.y), v.z * 0.18D);
                    hit.hasImpulse = true;
                }
                if (!hasHarm) {
                    SpellCombatReactionEngine.hurtWithLightningMateriaAdvantage(level, hit, caster, arcDmg, false, false);
                }
                if (SpellLingeringZoneManager.isEntityWetOrSoaked(hit)) {
                    arcSecondarySparks(level, caster, hit, 5.0D, (2.2F + tier * 0.55F) * flawPot, false, false, wardSafe, tier);
                }
            }
        }

        // Scan the ENTIRE beam length and electrify every distinct water pool along its line!
        double beamLen = Math.min(maxReach, muzzle.distanceTo(endPos) + 0.5D);
        Set<BlockPos> conductedPoolBlocks = new HashSet<>();
        for (double d = 1.0D; d <= beamLen; d += 1.0D) {
            Vec3 pt = muzzle.add(normDir.scale(d));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pt.x, pt.y, pt.z, 2, 0.08D, 0.08D, 0.08D, 0.05D);
            BlockPos bp = BlockPos.containing(pt);
            if (isWaterConductiveBlock(level.getBlockState(bp)) || isWaterConductiveBlock(level.getBlockState(bp.below()))) {
                electrifyConnectedWaterPool(
                        level, caster, bp, (2.4F + tier * 0.55F) * flawPot,
                        wardSafe, allowHarm, conductedPoolBlocks
                );
            }
        }
        if (level.getGameTime() % 6L == 0L) {
            level.playSound(null, caster.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.40F, 1.85F);
        }
    }

    // =========================================================================
    // FORM MUTATION 3 — STATIC EMP NOVA (RADIAL BURST)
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
        // Section 6.13 Static EMP Nova (Decision A2):
        // Brilliant 360-degree electric burst (tier-scaled 6.0m..17.0m radius) shocking all nearby mobs,
        // locking movement in place for exact 1.5s (30t), and pulsing adjacent redstone components at level 15 for 1.0s!
        int tier = spell.getEffectiveTier();
        double r = Math.max(6.0D, radius);
        boolean hasHarm = slotExecutesHarmVerb(slot);
        boolean allowHarm = !spell.prefix().enforcesZeroEntityHarm();
        boolean wardSafe = spell.hasWardFriendlyFireSafeguard();
        float empDmg = MateriaStageTable.getBaseCombatDamageHp(tier)
                * Math.max(0.45F, apparatusPotency) * 0.60F * spell.flawProfile().getPotencyMultiplier();

        SpellWorldVfxManager.broadcastRadialNova(level, center, r, EssenceType.LIGHTNING, null, tier);

        if (allowHarm) {
            AABB box = new AABB(center.x - r, center.y - 2.0D, center.z - r, center.x + r, center.y + 3.0D, center.z + r);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive)) {
                if (e == caster || isFriendlySummon(e, caster) || e.position().distanceTo(center) > r + 0.5D) continue;
                if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(e, caster, wardSafe)) continue;

                applyParalysisStun(e, 30);
                e.addEffect(new MobEffectInstance(
                        BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.INERTIAL_ANCHOR.get()), 30, 0));
                if (!SpellCombatReactionEngine.isBossEntity(level, e)) {
                    e.setDeltaMovement(0.0D, Math.min(0.0D, e.getDeltaMovement().y), 0.0D);
                    e.hasImpulse = true;
                }
                if (!hasHarm) {
                    SpellCombatReactionEngine.hurtWithLightningMateriaAdvantage(level, e, caster, empDmg, false, true);
                }
            }
        }

        BlockPos centerPos = BlockPos.containing(center);
        maintainRedstonePowerZone(level, caster, centerPos, 6, 20);

        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y + 0.85D, center.z,
                56, r * 0.45D, 0.55D, r * 0.45D, 0.16D);
        level.playSound(null, centerPos, SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.90F, 1.35F);
    }

    // =========================================================================
    // FORM MUTATION 4 — OVERCHARGE DISCHARGE STRIKE (TOUCH / STRIKE)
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
        // Section 6.13 Overcharge Discharge Strike:
        // Shocks target with high-voltage plasma, stuns for exact 1.0s (20t), arcs secondary shock sparks
        // within 3.0m (damage only), and grants caster exact +45% attack speed for 15.0s (300t) ONLY when a valid target is hit!
        int tier = spell.getEffectiveTier();
        boolean hasHarm = slotExecutesHarmVerb(slot);
        boolean wardSafe = spell.hasWardFriendlyFireSafeguard();
        float flawPot = spell.flawProfile().getPotencyMultiplier();
        float strikeDmg = MateriaStageTable.getBaseCombatDamageHp(tier) * Math.max(0.45F, apparatusPotency) * flawPot;
        Vec3 slashDir = direction.lengthSqr() > 1.0E-4D ? direction.normalize() : caster.getLookAngle().normalize();

        SpellWorldVfxManager.broadcastCrescentSlash(
                level, caster.getEyePosition().subtract(0.0D, 0.28D, 0.0D), slashDir, 2.85D, EssenceType.LIGHTNING, null, tier
        );

        if (spell.prefix().enforcesZeroEntityHarm() || hitEntities.isEmpty()) {
            return;
        }

        boolean struckAny = false;
        Set<UUID> seen = new HashSet<>();
        for (LivingEntity hit : hitEntities) {
            if (hit == null || hit == caster || !seen.add(hit.getUUID()) || isFriendlySummon(hit, caster)) continue;
            if (!hit.isAlive() && hit.deathTime > 1) continue;
            if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(hit, caster, wardSafe)) continue;

            if (!hasHarm && hit.isAlive()) {
                SpellCombatReactionEngine.hurtWithLightningMateriaAdvantage(level, hit, caster, strikeDmg, true, true);
            }
            applyOverchargeStrikeEffects(level, caster, hit, tier, flawPot, wardSafe);
            struckAny = true;
        }

        if (struckAny) {
            level.playSound(null, caster.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.70F, 1.55F);
        }
    }

    /**
     * Applies canonical <i>Overcharge Discharge Strike</i> on-hit effects when a direct or primed melee Touch strike
     * lands on a valid foe: {@code 1.0s} ({@code 20t}) paralysis stun on {@code target}, {@code 3.0m} secondary shock
     * sparks (damage only, {@code 0} stun), and exact {@code +45%} attack speed on {@code caster} for {@code 15.0s} ({@code 300t}).
     */
    public static void applyOverchargeStrikeEffects(
            ServerLevel level,
            LivingEntity caster,
            LivingEntity target,
            int tier,
            float flawPotencyMult,
            boolean wardSafe
    ) {
        if (target == null || target == caster || isFriendlySummon(target, caster)) return;
        if (caster != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(target, caster, wardSafe)) {
            return;
        }

        int effectiveTier = Math.max(1, tier);
        if (target.isAlive()) {
            applyParalysisStun(target, 20);
        }
        arcSecondarySparks(
                level, caster, target, 3.0D,
                (2.8F + effectiveTier * 0.65F) * flawPotencyMult,
                false, false, wardSafe, effectiveTier
        );
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY(0.75D), target.getZ(),
                18, 0.30D, 0.40D, 0.30D, 0.14D);

        if (caster != null && caster.isAlive()) {
            SpellCombatReactionEngine.applyTimedAttackSpeedBuff(caster, level, 0.45D, 300L);
        }
    }

    // =========================================================================
    // FORM MUTATION 5 — STATIC SHROUD / LIVING LIGHTNING ROD (AURA / SELF)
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
        // Section 6.13 Static Shroud (Living Lightning Rod) (Decision A3):
        // - Surrounds caster in crackling #FFE600 electricity
        // - Grants +30% sprint speed strictly while sprinting (SpellLingeringZoneManager)
        // - Retaliates against melee attackers with exact 0.5s (10t) shock stun (SpellCombatReactionEngine)
        // - Safely absorbs vanilla lightning strikes into 100% full Orbis Cell Materia fuel restoration!
        int tier = spell.getEffectiveTier();
        int dur = 200 + tier * 40;
        long now = level.getGameTime();

        CompoundTag data = EntityHelper.getPersistentData(caster);
        data.putLong(SpellLingeringZoneManager.TAG_LIGHTNING_SHROUD_UNTIL, now + dur);
        data.putInt("SpellWardTier", tier);

        SpellCombatReactionEngine.syncEntityBarrierState(level, caster, 0.80F, null);
        SpellWorldVfxManager.broadcastWardShell(
                level, caster.position(), Math.max(1.35D, caster.getBbWidth() * 1.35D),
                EssenceType.LIGHTNING, null, Math.min(dur, 120), tier
        );
        SpellWorldVfxManager.broadcastArcaneSeal(
                level, caster.position().add(0.0D, 0.04D, 0.0D), 2.6D, EssenceType.LIGHTNING, null, 52, tier
        );

        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, caster.getX(), caster.getY(0.8D), caster.getZ(),
                32, 0.48D, 0.65D, 0.48D, 0.14D);
        level.playSound(null, caster.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.65F, 1.65F);
    }

    // =========================================================================
    // FORM MUTATION 6 — TESLA ARC MINE (GLYPH / TRAP)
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
        // Section 4.6 & 6.13 Tesla Arc Mine (Decision A4):
        // - Surface-snapped electric trap (1.0s arming, 10m or Tier 5+ indefinite lifetime, 50% Sneak-Right-Click disarm refund)
        // - Supports Single-Use Detonator (100%) and Repeating Glyphic Sentry (3 pulses @ 60%, 2.0s re-arm)
        // - Paralyzes triggering mob (guaranteed victim #1) + up to 3 closest other foes within 4.0m (4 total) for 2.0s (40t)
        // - Harm-gated damage: 0 standalone HP damage unless Harm is slotted via deliverSubSpellOnEntity
        // - Powers adjacent redstone wire & components cleanly at level 15 for 4.0s (80t)!
        int tier = spell.getEffectiveTier();
        int maxWaitTicks = tier >= 5 ? Integer.MAX_VALUE : 12_000;
        BlockPos surfaceBlock = findGroundSurfaceNear(level, BlockPos.containing(glyphCenter));
        Vec3 snappedCenter = new Vec3(glyphCenter.x, surfaceBlock.getY() + 1.02D, glyphCenter.z);
        double padRad = Math.max(2.2D, Math.min(3.5D, radius));
        double padRadSq = padRad * padRad;

        String formSubMode = slot.formPart().subMode();
        String subMode = (formSubMode != null && !formSubMode.isBlank()) ? formSubMode : slot.primaryEffect().subMode();
        String normalizedSub = subMode == null ? "" : subMode.toLowerCase(Locale.ROOT);
        final boolean repeatingSentry = normalizedSub.contains("repeat") || normalizedSub.contains("sentry");
        final int[] pulsesRemaining = {repeatingSentry ? 3 : 1};
        final long[] cooldownUntilTick = {0L};

        SpellWorldVfxManager.broadcastArcaneSeal(level, snappedCenter, 2.2D, EssenceType.LIGHTNING, null, 52, tier);
        level.sendParticles(
                TimedTintableParticleOption.linear(ModParticles.RUNE_SOWILO.get(), VOLT_SPARK_HEX_COLOR, 32, 0.90F, 0.04F),
                snappedCenter.x, snappedCenter.y + 0.08D, snappedCenter.z, 5, 0.45D, 0.05D, 0.45D, 0.005D
        );
        level.playSound(null, BlockPos.containing(snappedCenter), SoundEvents.COPPER_PLACE, SoundSource.PLAYERS, 0.80F, 1.20F);

        SpellLingeringZoneManager.registerZone(level, new SpellLingeringZoneManager.ActiveSpellZone(
                caster, snappedCenter, 4.0D, maxWaitTicks, level.getGameTime(), spell, slot, fallbackMateria, apparatusPotency,
                (srv, zone, elapsed) -> {
                    if (elapsed > zone.maxDurationTicks || pulsesRemaining[0] <= 0) return false;
                    if (elapsed % 22 == 0) {
                        srv.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                                zone.center.x, zone.center.y + 0.08D, zone.center.z, 3, 0.40D, 0.05D, 0.40D, 0.03D);
                    }
                    if (elapsed < 20) return true; // 1.0s arming delay (Section 4.6)

                    LivingEntity owner = zone.resolveCaster(srv);
                    long now = srv.getGameTime();
                    if (repeatingSentry && now < cooldownUntilTick[0]) {
                        return true;
                    }

                    boolean wardSafe = zone.spell != null && zone.spell.hasWardFriendlyFireSafeguard();
                    boolean allowHarm = zone.spell == null || !zone.spell.prefix().enforcesZeroEntityHarm();

                    AABB triggerBox = new AABB(
                            zone.center.x - padRad, zone.center.y - 1.0D, zone.center.z - padRad,
                            zone.center.x + padRad, zone.center.y + 2.2D, zone.center.z + padRad
                    );
                    List<LivingEntity> stepped = srv.getEntitiesOfClass(LivingEntity.class, triggerBox, e -> {
                        if (!e.isAlive() || e == owner || isFriendlySummon(e, owner)) return false;
                        if (owner != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(e, owner, wardSafe)) {
                            return false;
                        }
                        double dx = e.getX() - zone.center.x;
                        double dz = e.getZ() - zone.center.z;
                        return dx * dx + dz * dz <= padRadSq;
                    });
                    if (stepped.isEmpty()) return true;

                    stepped.sort(Comparator.comparingDouble(e -> e.position().distanceToSqr(zone.center)));
                    LivingEntity primaryTriggerVictim = stepped.getFirst();

                    float pulseScale = repeatingSentry ? 0.60F : 1.0F;
                    int stunTicks = repeatingSentry ? 24 : 40; // Exact 2.0s (40t) on Single-Use, 1.2s (24t) on Repeating!

                    SpellWorldVfxManager.broadcastRadialNova(srv, zone.center, 4.0D, EssenceType.LIGHTNING, null, tier);

                    List<LivingEntity> otherCandidates = srv.getEntitiesOfClass(
                            LivingEntity.class,
                            new AABB(zone.center.x - 4.0D, zone.center.y - 1.8D, zone.center.z - 4.0D,
                                    zone.center.x + 4.0D, zone.center.y + 3.0D, zone.center.z + 4.0D),
                            e -> e.isAlive()
                                    && e != owner
                                    && e != primaryTriggerVictim
                                    && !isFriendlySummon(e, owner)
                                    && e.position().distanceTo(zone.center) <= 4.35D
                                    && (owner == null || !SpellCombatReactionEngine.isProtectedFromOffensiveSpell(e, owner, wardSafe))
                    );
                    otherCandidates.sort(Comparator.comparingDouble(e -> e.position().distanceToSqr(zone.center)));

                    List<LivingEntity> victims = new ArrayList<>(4);
                    victims.add(primaryTriggerVictim);
                    for (LivingEntity cand : otherCandidates) {
                        if (victims.size() >= 4) break;
                        victims.add(cand);
                    }

                    for (LivingEntity v : victims) {
                        if (allowHarm) {
                            applyParalysisStun(v, stunTicks);
                        }
                        SpellWorldVfxManager.broadcastChainArc(
                                srv, zone.center.add(0.0D, 0.25D, 0.0D), v.getBoundingBox().getCenter(),
                                EssenceType.LIGHTNING, null, tier
                        );
                        if (zone.spell != null && zone.slot != null) {
                            SpellExecutionEngine.deliverSubSpellOnEntity(
                                    srv, owner, v, Vec3.ZERO, zone.spell, zone.slot, zone.fallbackMateria, zone.apparatusPotency * pulseScale
                            );
                        }
                    }

                    // Power adjacent redstone wire & components cleanly for 4.0 seconds (80t)!
                    maintainRedstonePowerZone(srv, owner, BlockPos.containing(zone.center), 4, 80);
                    srv.sendParticles(ParticleTypes.ELECTRIC_SPARK, zone.center.x, zone.center.y + 0.55D, zone.center.z,
                            44, 1.25D, 0.55D, 1.25D, 0.16D);
                    srv.playSound(null, BlockPos.containing(zone.center), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.85F, 1.45F);

                    pulsesRemaining[0]--;
                    if (repeatingSentry && pulsesRemaining[0] > 0) {
                        cooldownUntilTick[0] = now + 40L; // 2.0s re-arm delay
                        return true;
                    }
                    return false;
                }
        ).markDisarmableGlyph());
        return true;
    }

    // =========================================================================
    // FORM MUTATION 7 — FORKED ARC FAN / TESLA SHOTGUN (CONE / SPRAY)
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
        // Section 6.13 Forked Arc Fan (Tesla Shotgun) (Decision A5):
        // Exact 60-degree cone (+/- 30 deg) of branching electrical arcs shocking all enemies in the cone
        // with a 1.0s (20t) stun and conducting across water pools / wet entities / rain in the full 60-degree
        // cone volume to extend reach by +50% at full 100% (1.0x) damage & potency!
        int tier = spell.getEffectiveTier();
        Vec3 normDir = direction.lengthSqr() > 1.0E-4D ? direction.normalize() : caster.getLookAngle().normalize();
        Vec3 eye = caster.getEyePosition().subtract(0.0D, 0.18D, 0.0D);
        double baseRange = Math.max(5.5D, coneRange);
        boolean wardSafe = spell.hasWardFriendlyFireSafeguard();
        boolean allowHarm = !spell.prefix().enforcesZeroEntityHarm();
        boolean hasHarm = slotExecutesHarmVerb(slot);
        float flawPot = spell.flawProfile().getPotencyMultiplier();

        List<Vec3> fanRays = buildSixtyDegreeConeSampleRays(normDir);
        boolean conductiveExtension = level.isRaining() || caster.isInWaterOrRain();

        if (!conductiveExtension) {
            AABB baseConeBox = caster.getBoundingBox().expandTowards(normDir.scale(baseRange)).inflate(baseRange * 0.65D);
            for (LivingEntity cand : level.getEntitiesOfClass(LivingEntity.class, baseConeBox, LivingEntity::isAlive)) {
                if (cand != caster
                        && isInsideSixtyDegreeCone(eye, normDir, baseRange, cand)
                        && SpellLingeringZoneManager.isEntityWetOrSoaked(cand)) {
                    conductiveExtension = true;
                    break;
                }
            }
        }
        if (!conductiveExtension) {
            outerScan:
            for (Vec3 rayDir : fanRays) {
                for (double d = 1.0D; d <= baseRange; d += 1.25D) {
                    BlockPos probe = BlockPos.containing(eye.add(rayDir.scale(d)));
                    if (isWaterConductiveBlock(level.getBlockState(probe))
                            || isWaterConductiveBlock(level.getBlockState(probe.below()))) {
                        conductiveExtension = true;
                        break outerScan;
                    }
                }
            }
        }

        double effectiveRange = conductiveExtension ? baseRange * 1.50D : baseRange;
        SpellWorldVfxManager.broadcastVortexCone(level, eye, normDir, effectiveRange, EssenceType.LIGHTNING, null, tier);

        float shotgunDmg = MateriaStageTable.getBaseCombatDamageHp(tier)
                * Math.max(0.45F, apparatusPotency) * 0.65F * flawPot;

        Set<UUID> alreadyDelivered = new HashSet<>();
        for (LivingEntity hit : hitTargets) {
            if (hit == null || hit == caster || isFriendlySummon(hit, caster)) continue;
            if (!isInsideSixtyDegreeCone(eye, normDir, effectiveRange, hit)) continue;
            if (!alreadyDelivered.add(hit.getUUID())) continue;
            if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(hit, caster, wardSafe)) continue;
            if (allowHarm && hit.isAlive()) {
                applyParalysisStun(hit, 20);
                if (!hasHarm) {
                    SpellCombatReactionEngine.hurtWithLightningMateriaAdvantage(level, hit, caster, shotgunDmg, false, true);
                }
            }
        }

        // Sweep full 60-degree cone up to effectiveRange at full 100% (1.0x) potency & damage!
        AABB coneBox = caster.getBoundingBox().expandTowards(normDir.scale(effectiveRange)).inflate(effectiveRange * 0.65D);
        for (LivingEntity extra : level.getEntitiesOfClass(LivingEntity.class, coneBox, LivingEntity::isAlive)) {
            if (extra == caster || isFriendlySummon(extra, caster) || !alreadyDelivered.add(extra.getUUID())) continue;
            if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(extra, caster, wardSafe)) continue;
            if (!isInsideSixtyDegreeCone(eye, normDir, effectiveRange, extra)) continue;

            if (allowHarm) {
                applyParalysisStun(extra, 20);
            }
            SpellExecutionEngine.deliverSubSpellOnEntity(
                    level, caster, extra, normDir, spell, slot, fallbackMateria, apparatusPotency
            );
            if (allowHarm && !hasHarm && extra.isAlive()) {
                SpellCombatReactionEngine.hurtWithLightningMateriaAdvantage(level, extra, caster, shotgunDmg, false, true);
            }
        }

        // Conduct into all distinct water pools inside the 60-degree cone volume!
        Set<BlockPos> conductedPoolBlocks = new HashSet<>();
        float poolDmg = (2.4F + tier * 0.55F) * flawPot;
        for (Vec3 rayDir : fanRays) {
            for (double d = 1.25D; d <= effectiveRange; d += 1.75D) {
                BlockPos bp = BlockPos.containing(eye.add(rayDir.scale(d)));
                if (isWaterConductiveBlock(level.getBlockState(bp))
                        || isWaterConductiveBlock(level.getBlockState(bp.below()))) {
                    electrifyConnectedWaterPool(level, caster, bp, poolDmg, wardSafe, allowHarm, conductedPoolBlocks);
                }
            }
        }

        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                eye.x + normDir.x * 2.5D, eye.y + normDir.y * 2.5D, eye.z + normDir.z * 2.5D,
                40, 0.90D, 0.45D, 0.90D, 0.18D);
        level.playSound(null, caster.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.80F, 1.55F);
    }

    // =========================================================================
    // FORM MUTATION 8 — THUNDERSTORM SKYFALL / BOLT BARRAGE (RAIN / SKYFALL)
    // =========================================================================

    /**
     * Canonical Tier-scaled storm radius for <i>Thunderstorm Skyfall</i> (Decision A6):
     * {@code 6.0m} radius ({@code 12.0m} diameter) at Tier 1 up to {@code 15.0m} radius ({@code 30.0m} diameter) at Tier 10.
     */
    public static double resolveThunderstormRadius(int tier) {
        return 6.0D + (Math.clamp(tier, 1, 10) - 1) * 1.0D;
    }

    /**
     * Canonical Tier-scaled storm duration for <i>Thunderstorm Skyfall</i> (Decision A6):
     * {@code 200t} ({@code 10.0s}) at Tier 1, {@code 300t} ({@code 15.0s}) at Tier 6, {@code 380t} ({@code 19.0s}) at Tier 10.
     */
    public static int resolveThunderstormDurationTicks(int tier) {
        return 200 + (Math.clamp(tier, 1, 10) - 1) * 20;
    }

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
        // Section 6.13 Thunderstorm Skyfall (Bolt Barrage) (Decision A6):
        // Summons a crackling stormcloud overhead synced to resolveThunderstormRadius(tier) and
        // resolveThunderstormDurationTicks(tier), striking enemies with lightning bolts, staggering mobs (20t),
        // and electrifying water pools!
        int tier = spell.getEffectiveTier();
        double r = resolveThunderstormRadius(tier);
        int stormDuration = resolveThunderstormDurationTicks(tier);

        SpellWorldVfxManager.broadcastSkyfallPillar(level, impactCenter, r, EssenceType.LIGHTNING, null, stormDuration, tier);
        level.playSound(null, BlockPos.containing(impactCenter), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.90F, 1.15F);

        SpellLingeringZoneManager.registerZone(level, new SpellLingeringZoneManager.ActiveSpellZone(
                caster, impactCenter, r, stormDuration, level.getGameTime(), spell, slot, fallbackMateria, apparatusPotency,
                (srv, zone, elapsed) -> {
                    if (elapsed > zone.maxDurationTicks) return false;
                    BlockPos floorPos = BlockPos.containing(zone.center);
                    double ceilingH = probeOverheadClearance(srv, floorPos, 10);

                    if (elapsed % 6 == 0) {
                        srv.sendParticles(ParticleTypes.CLOUD,
                                zone.center.x, zone.center.y + ceilingH - 0.5D, zone.center.z,
                                10, zone.radius * 0.50D, 0.35D, zone.radius * 0.50D, 0.02D);
                        srv.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                                zone.center.x, zone.center.y + ceilingH - 0.9D, zone.center.z,
                                14, zone.radius * 0.50D, 0.55D, zone.radius * 0.50D, 0.10D);
                    }

                    if (elapsed % 20 == 0) {
                        LivingEntity owner = zone.resolveCaster(srv);
                        boolean wardSafe = zone.spell != null && zone.spell.hasWardFriendlyFireSafeguard();
                        boolean allowHarm = zone.spell == null || !zone.spell.prefix().enforcesZeroEntityHarm();
                        boolean hasHarm = slotExecutesHarmVerb(zone.slot);
                        float flawPot = zone.spell != null ? zone.spell.flawProfile().getPotencyMultiplier() : 1.0F;
                        float boltDmg = Math.max(2.8F + tier * 0.75F,
                                MateriaStageTable.getBaseCombatDamageHp(tier) * Math.max(0.35F, zone.apparatusPotency) * 0.55F * flawPot);

                        AABB area = new AABB(
                                zone.center.x - zone.radius, zone.center.y - 2.0D, zone.center.z - zone.radius,
                                zone.center.x + zone.radius, zone.center.y + ceilingH + 0.5D, zone.center.z + zone.radius
                        );
                        double rSq = (zone.radius + 0.5D) * (zone.radius + 0.5D);
                        List<LivingEntity> candidates = srv.getEntitiesOfClass(LivingEntity.class, area, e -> {
                            if (!e.isAlive() || e == owner || isFriendlySummon(e, owner)) return false;
                            double dx = e.getX() - zone.center.x;
                            double dz = e.getZ() - zone.center.z;
                            if (dx * dx + dz * dz > rSq) return false;
                            return owner == null || !SpellCombatReactionEngine.isProtectedFromOffensiveSpell(e, owner, wardSafe);
                        });

                        Vec3 boltPos;
                        LivingEntity victim = null;
                        if (!candidates.isEmpty()) {
                            victim = candidates.get(srv.random.nextInt(candidates.size()));
                            boltPos = victim.position();
                        } else {
                            double ang = srv.random.nextDouble() * Math.PI * 2.0D;
                            double dist = Math.sqrt(srv.random.nextDouble()) * zone.radius;
                            boltPos = zone.center.add(Math.cos(ang) * dist, 0.0D, Math.sin(ang) * dist);
                        }

                        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(srv, EntitySpawnReason.TRIGGERED);
                        if (bolt != null) {
                            bolt.setPos(boltPos.x, boltPos.y, boltPos.z);
                            bolt.setVisualOnly(true);
                            EntityHelper.getPersistentData(bolt).putBoolean("SpellStaticShroudAbsorbed", true);
                            srv.addFreshEntity(bolt);
                        }
                        SpellWorldVfxManager.broadcastChainArc(
                                srv, new Vec3(boltPos.x, zone.center.y + ceilingH - 0.3D, boltPos.z),
                                boltPos.add(0.0D, 0.35D, 0.0D), EssenceType.LIGHTNING, null, tier
                        );

                        if (victim != null) {
                            if (allowHarm) {
                                applyParalysisStun(victim, 20);
                            }
                            if (zone.spell != null && zone.slot != null) {
                                SpellExecutionEngine.deliverSubSpellOnEntity(
                                        srv, owner, victim, new Vec3(0.0D, -1.0D, 0.0D),
                                        zone.spell, zone.slot, zone.fallbackMateria, zone.apparatusPotency * 0.65F
                                );
                            }
                            if (allowHarm && !hasHarm && victim.isAlive()) {
                                SpellCombatReactionEngine.hurtWithLightningMateriaAdvantage(srv, victim, owner, boltDmg, false, true);
                            }
                            if (allowHarm && SpellLingeringZoneManager.isEntityWetOrSoaked(victim)) {
                                arcSecondarySparks(srv, owner, victim, 4.5D, boltDmg * 0.60F, false, false, wardSafe, tier);
                            }
                        }

                        // Electrify connected water pools struck by the bolt!
                        BlockPos strikeBp = BlockPos.containing(boltPos);
                        electrifyConnectedWaterPool(
                                srv, owner, strikeBp, (3.2F + tier * 0.65F) * flawPot,
                                wardSafe, allowHarm, new HashSet<>()
                        );
                    }
                    return true;
                }
        ));
        return true;
    }

    // =========================================================================
    // FORM MUTATION 9 — VOLT-SPARK CONSTRUCT SUITE (SUMMON TRIAD)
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
        tag.putString("SpellEidolonMateria", EssenceType.LIGHTNING.name());
        tag.putInt("SpellEidolonTintRGB", VOLT_SPARK_HEX_COLOR);

        SpellWorldVfxManager.broadcastSummonPillar(level, spawnPos, 1.35D, EssenceType.LIGHTNING, null, tier);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, spawnPos.x, spawnPos.y + 0.85D, spawnPos.z,
                32, 0.48D, 0.65D, 0.48D, 0.15D);
        level.playSound(null, BlockPos.containing(spawnPos), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.65F, 1.55F);
    }

    // =========================================================================
    // PART 3: CORE EFFECT MUTATIONS — THUNDERSTEP, ELECTROLYSIS, HEX, RAILGUN
    // =========================================================================

    @Override
    public void onBlinkCast(ServerLevel level, LivingEntity caster, Vec3 departurePos, Vec3 arrivalPos, int potencyTier) {
        // Section 6.13 Thunderstep (Decision A9):
        // Instantly teleports the caster with a thunderclap, leaving a persistent electrified arc line
        // checked EVERY tick (1t) with a 15t per-entity cooldown that shocks crossing hostiles (0 stun, ally/pet-safe)!
        int tier = Math.max(1, potencyTier);
        SpellWorldVfxManager.broadcastBlinkRift(level, departurePos, arrivalPos, EssenceType.LIGHTNING, tier);
        SpellWorldVfxManager.broadcastChainArc(
                level, departurePos.add(0.0D, 0.9D, 0.0D), arrivalPos.add(0.0D, 0.9D, 0.0D),
                EssenceType.LIGHTNING, null, tier
        );
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, departurePos.x, departurePos.y + 0.9D, departurePos.z,
                26, 0.35D, 0.55D, 0.35D, 0.14D);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, arrivalPos.x, arrivalPos.y + 0.9D, arrivalPos.z,
                26, 0.35D, 0.55D, 0.35D, 0.14D);
        level.playSound(null, BlockPos.containing(departurePos), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.85F, 1.35F);
        level.playSound(null, BlockPos.containing(arrivalPos), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.85F, 1.50F);

        Vec3 span = arrivalPos.subtract(departurePos);
        double segLen = span.length();
        if (segLen < 0.25D) return;
        Vec3 normDir = span.scale(1.0D / segLen);
        Vec3 mid = departurePos.add(arrivalPos).scale(0.5D);
        double halfLen = segLen * 0.5D + 1.5D;
        Vec3 arcStart = departurePos.add(0.0D, 0.85D, 0.0D);
        Vec3 arcEnd = arrivalPos.add(0.0D, 0.85D, 0.0D);
        AABB lineBox = new AABB(departurePos, arrivalPos).inflate(1.35D);
        final Map<UUID, Long> nextShockTickByEntity = new HashMap<>();

        SpellAssembly dummy = SpellAssembly.createMagicMissileStarter(tier);
        SpellLingeringZoneManager.registerZone(level, new SpellLingeringZoneManager.ActiveSpellZone(
                caster, mid, halfLen, 80, level.getGameTime(), dummy, dummy.subSpells().getFirst(), EssenceType.LIGHTNING, 1.0F,
                (srv, zone, elapsed) -> {
                    if (elapsed > zone.maxDurationTicks) return false;
                    if (elapsed % 8 == 0) {
                        SpellWorldVfxManager.broadcastChainArc(srv, arcStart, arcEnd, EssenceType.LIGHTNING, null, tier);
                        for (double d = 0.0D; d <= segLen; d += 1.5D) {
                            Vec3 pt = departurePos.add(normDir.scale(d));
                            srv.sendParticles(ParticleTypes.ELECTRIC_SPARK, pt.x, pt.y + 0.85D, pt.z,
                                    2, 0.10D, 0.15D, 0.10D, 0.05D);
                        }
                    }

                    long now = srv.getGameTime();
                    LivingEntity owner = zone.resolveCaster(srv);
                    for (LivingEntity crosser : srv.getEntitiesOfClass(LivingEntity.class, lineBox, LivingEntity::isAlive)) {
                        if (crosser == owner || isFriendlySummon(crosser, owner)) continue;
                        if (owner != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(crosser, owner, true)) {
                            continue;
                        }
                        if (now < nextShockTickByEntity.getOrDefault(crosser.getUUID(), 0L)) {
                            continue;
                        }

                        double distToArc = distanceToRaySegment(crosser.getBoundingBox().getCenter(), arcStart, normDir, segLen);
                        boolean clipped = crosser.getBoundingBox().inflate(0.45D).clip(arcStart, arcEnd).isPresent();
                        if (distToArc <= 1.20D || clipped) {
                            nextShockTickByEntity.put(crosser.getUUID(), now + 15L);
                            SpellCombatReactionEngine.hurtWithLightningMateriaAdvantage(
                                    srv, crosser, owner, 2.4F + tier * 0.60F, false, true
                            );
                            srv.sendParticles(ParticleTypes.ELECTRIC_SPARK, crosser.getX(), crosser.getY(0.7D), crosser.getZ(),
                                    10, 0.22D, 0.32D, 0.22D, 0.10D);
                        }
                    }
                    return true;
                }
        ));
    }

    @Override
    public boolean onTransmuteBlock(ServerLevel level, @Nullable LivingEntity caster, BlockPos pos, BlockState state, int potencyTier) {
        // Section 6.13 Galvanic Electrolysis & Smelting (Transmute-only, Decision A10):
        // - Fuses Sand & Red Sand into Fulgurite Block (entropica:fulgurite_block)
        // - Manages Copper oxidation & wax states (de-wax / de-oxidize by default; oxidize forward when sneaking!)
        // - Auto-smelts strictly metallic ores & raw metal blocks (0 cobblestone/wood/clay/food smelting, 0 battery charging!)
        boolean didAny = false;
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2.25D), Entity::isAlive)) {
            if (onTransmuteDroppedItem(level, caster, item, potencyTier)) {
                didAny = true;
            }
        }

        if (SpellExecutionEngine.isProtectedBlockOrContainer(level, pos, state)) {
            return didAny;
        }

        // 1. Fuse Sand / Red Sand into Fulgurite Block!
        if (state.is(Blocks.SAND) || state.is(Blocks.RED_SAND)) {
            level.setBlockAndUpdate(pos, ModBlocks.FULGURITE_BLOCK.get().defaultBlockState());
            emitGalvanicTransmuteVfx(level, pos);
            return true;
        }

        // 2. Manage Copper Oxidation & Wax States!
        if (caster != null && caster.isShiftKeyDown()) {
            Optional<BlockState> oxidizedNext = WeatheringCopper.getNext(state.getBlock()).map(b -> b.withPropertiesOf(state));
            if (oxidizedNext.isPresent()) {
                level.setBlockAndUpdate(pos, oxidizedNext.get());
                level.sendParticles(ParticleTypes.WAX_ON, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                        10, 0.3D, 0.3D, 0.3D, 0.05D);
                emitGalvanicTransmuteVfx(level, pos);
                return true;
            }
        }
        Block unwaxedBlock = HoneycombItem.WAX_OFF_BY_BLOCK.get().get(state.getBlock());
        if (unwaxedBlock != null) {
            level.setBlockAndUpdate(pos, unwaxedBlock.withPropertiesOf(state));
            level.sendParticles(ParticleTypes.WAX_OFF, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    10, 0.3D, 0.3D, 0.3D, 0.05D);
            emitGalvanicTransmuteVfx(level, pos);
            return true;
        }
        Optional<BlockState> deoxidized = WeatheringCopper.getPrevious(state);
        if (deoxidized.isPresent()) {
            level.setBlockAndUpdate(pos, deoxidized.get());
            level.sendParticles(ParticleTypes.SCRAPE, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    12, 0.3D, 0.3D, 0.3D, 0.05D);
            emitGalvanicTransmuteVfx(level, pos);
            return true;
        }

        // 3. Raw Metal Storage Blocks -> Smelted Metal Blocks!
        if (state.is(Blocks.RAW_IRON_BLOCK)) {
            level.setBlockAndUpdate(pos, Blocks.IRON_BLOCK.defaultBlockState());
            emitGalvanicTransmuteVfx(level, pos);
            return true;
        }
        if (state.is(Blocks.RAW_COPPER_BLOCK)) {
            level.setBlockAndUpdate(pos, Blocks.COPPER_BLOCK.defaultBlockState());
            emitGalvanicTransmuteVfx(level, pos);
            return true;
        }
        if (state.is(Blocks.RAW_GOLD_BLOCK)) {
            level.setBlockAndUpdate(pos, Blocks.GOLD_BLOCK.defaultBlockState());
            emitGalvanicTransmuteVfx(level, pos);
            return true;
        }

        // 4. Auto-smelt strictly metallic ore blocks in-world!
        float hardness = state.getDestroySpeed(level, pos);
        if (hardness >= 0.0F && (state.is(Blocks.ANCIENT_DEBRIS) || hardness <= 4.5F + potencyTier * 5.0F)) {
            BlockEntity be = level.getBlockEntity(pos);
            ItemStack tool = new ItemStack(Items.NETHERITE_PICKAXE);
            List<ItemStack> drops = Block.getDrops(state, level, pos, be, caster, tool);
            List<ItemStack> smeltedOutputs = new ArrayList<>();
            boolean smeltedAny = false;
            for (ItemStack d : drops) {
                ItemStack res = NetherSpellMutationHandler.trySmeltStack(level, d);
                if (isMetallicSmeltableOutput(d, res)) {
                    smeltedAny = true;
                    smeltedOutputs.add(res);
                } else {
                    smeltedOutputs.add(d);
                }
            }
            if (smeltedAny) {
                level.removeBlock(pos, false);
                for (ItemStack out : smeltedOutputs) {
                    Block.popResource(level, pos, out);
                }
                emitGalvanicTransmuteVfx(level, pos);
                return true;
            }
        }
        return didAny;
    }

    @Override
    public boolean onTransmuteDroppedItem(ServerLevel level, @Nullable LivingEntity caster, ItemEntity itemEntity, int potencyTier) {
        ItemStack in = itemEntity.getItem();
        if (in.isEmpty()) return false;
        int count = in.getCount();

        if (in.is(Items.SAND) || in.is(Items.RED_SAND)) {
            itemEntity.setItem(new ItemStack(ModBlocks.FULGURITE_BLOCK.get().asItem(), count));
            refundSubLinearBatchFuelDiscount(caster, potencyTier, count);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, itemEntity.getX(), itemEntity.getY(0.3D), itemEntity.getZ(),
                    10, 0.2D, 0.2D, 0.2D, 0.08D);
            return true;
        }
        if (in.is(Items.RAW_IRON_BLOCK)) {
            itemEntity.setItem(new ItemStack(Items.IRON_BLOCK, count));
            refundSubLinearBatchFuelDiscount(caster, potencyTier, count);
            return true;
        }
        if (in.is(Items.RAW_COPPER_BLOCK)) {
            itemEntity.setItem(new ItemStack(Items.COPPER_BLOCK, count));
            refundSubLinearBatchFuelDiscount(caster, potencyTier, count);
            return true;
        }
        if (in.is(Items.RAW_GOLD_BLOCK)) {
            itemEntity.setItem(new ItemStack(Items.GOLD_BLOCK, count));
            refundSubLinearBatchFuelDiscount(caster, potencyTier, count);
            return true;
        }

        ItemStack smelted = NetherSpellMutationHandler.trySmeltStack(level, in);
        if (isMetallicSmeltableOutput(in, smelted)) {
            itemEntity.setItem(smelted);
            refundSubLinearBatchFuelDiscount(caster, potencyTier, count);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, itemEntity.getX(), itemEntity.getY(0.3D), itemEntity.getZ(),
                    10, 0.2D, 0.2D, 0.2D, 0.08D);
            return true;
        }
        return false;
    }

    /**
     * Returns {@code true} strictly when {@code input} is a metallic ore, raw metal, or Ancient Debris
     * and {@code smeltedOutput} is a distinct refined metal output ({@code ingot}, {@code nugget}, or
     * {@code netherite_scrap}), rejecting stone, charcoal, bricks, glass, dyes, and cooked food.
     */
    public static boolean isMetallicSmeltableOutput(ItemStack input, ItemStack smeltedOutput) {
        if (input == null || smeltedOutput == null || input.isEmpty() || smeltedOutput.isEmpty() || smeltedOutput == input) {
            return false;
        }
        ResourceLocation inId = BuiltInRegistries.ITEM.getKey(input.getItem());
        ResourceLocation outId = BuiltInRegistries.ITEM.getKey(smeltedOutput.getItem());
        if (inId == null || outId == null || inId.equals(outId)) {
            return false;
        }
        String inPath = inId.getPath().toLowerCase(Locale.ROOT);
        String outPath = outId.getPath().toLowerCase(Locale.ROOT);

        boolean validMetalOutput = outPath.contains("ingot")
                || outPath.contains("nugget")
                || outPath.contains("netherite_scrap");
        if (!validMetalOutput) {
            return false;
        }

        return inPath.equals("ancient_debris")
                || inPath.startsWith("raw_")
                || inPath.endsWith("_raw")
                || inPath.endsWith("_ore")
                || inPath.contains("_ore_")
                || inPath.startsWith("crushed_");
    }

    @Override
    public boolean onPersistentHexTick(ServerLevel level, LivingEntity target, int potencyTier) {
        // Section 5.6 & 6.13 Galvanic Overcharge Hex (Decision A11):
        // - Persistent milk-immune electrical seizure curse (cleansed by Earth/Grounding magic, Restoration, or caster defeat)
        // - Cuts attack and movement speed by an exact 40% (0.40D, NO stacked Slowness potion!)
        // - Disables shield blocking
        // - Periodically deals seizure shock damage and arcs sparks to adjacent allies of the cursed victim (sparing hexCaster's allies/pets)!
        float mult = SpellCombatReactionEngine.getHexStackMultiplier(target);
        SpellCombatReactionEngine.applyTimedMovementSpeedSap(target, level, 0.40D, 42L);
        SpellCombatReactionEngine.applyTimedAttackDebuff(target, level, 0.0D, 0.40D, 42L);

        if (target instanceof Player player && player.isBlocking()) {
            ItemStack shield = player.getUseItem();
            player.stopUsingItem();
            if (!shield.isEmpty()) {
                player.getCooldowns().addCooldown(shield, 100);
            }
        } else if (target.isBlocking() || (target.isUsingItem() && target.getUseItem().is(Items.SHIELD))) {
            target.stopUsingItem();
        }

        LivingEntity hexCaster = SpellCombatReactionEngine.resolveHexCaster(level, target);
        float seizureDmg = (1.25F + potencyTier * 0.45F) * mult;
        SpellCombatReactionEngine.hurtWithLightningMateriaAdvantage(level, target, hexCaster, seizureDmg, false, false);

        boolean targetIsHostileMob = target instanceof Enemy;
        Vec3 targetMid = target.getBoundingBox().getCenter();
        for (LivingEntity adj : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(3.8D), LivingEntity::isAlive)) {
            if (adj == target || adj == hexCaster || isFriendlySummon(adj, hexCaster)) continue;
            if (hexCaster != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(adj, hexCaster, true)) {
                continue;
            }
            boolean sameFactionAsVictim = targetIsHostileMob
                    ? (adj instanceof Enemy)
                    : (adj.isAlliedTo(target) || (!(adj instanceof Enemy) && (adj instanceof Player || target instanceof Player)));
            if (!sameFactionAsVictim) continue;

            SpellCombatReactionEngine.hurtWithLightningMateriaAdvantage(
                    level, adj, hexCaster, (1.05F + potencyTier * 0.38F) * mult, false, true
            );
            SpellWorldVfxManager.broadcastChainArc(
                    level, targetMid, adj.getBoundingBox().getCenter(), EssenceType.LIGHTNING, null, Math.max(1, potencyTier)
            );
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, adj.getX(), adj.getY(0.7D), adj.getZ(),
                    8, 0.22D, 0.32D, 0.22D, 0.09D);
        }

        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY(0.75D), target.getZ(),
                8, 0.28D, 0.38D, 0.28D, 0.08D);
        return true;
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
        if (effect == SpellCoreEffect.KINETIC) {
            // Section 6.13 Magnetic Railgun (Decision A12):
            // Launches the caster horizontally forward OR flings metallic-armored entities with extreme velocity!
            if (target == caster) {
                fireMagneticRailgunCasterLaunch(level, caster, direction, potencyTier);
                return;
            }
            if (spell.prefix().enforcesZeroEntityHarm()
                    || isFriendlySummon(target, caster)
                    || SpellCombatReactionEngine.isBossEntity(level, target)) {
                return;
            }
            if (caster != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(
                    target, caster, spell.hasWardFriendlyFireSafeguard())) {
                return;
            }

            Vec3 horiz = new Vec3(direction.x, 0.0D, direction.z);
            if (horiz.lengthSqr() < 1.0E-4D && caster != null) {
                Vec3 fromCaster = target.position().subtract(caster.position());
                horiz = new Vec3(fromCaster.x, 0.0D, fromCaster.z);
            }
            Vec3 launchDir = horiz.lengthSqr() > 1.0E-4D ? horiz.normalize() : new Vec3(0.0D, 0.0D, 1.0D);

            boolean metallic = isWearingMetallicArmor(target);
            double horizVel = metallic ? (2.65D + potencyTier * 0.18D) : (1.15D + potencyTier * 0.08D);
            double vertVel = metallic ? 0.46D : 0.28D;
            SpellExecutionEngine.applySyncedMotion(target, new Vec3(launchDir.x * horizVel, vertVel, launchDir.z * horizVel));

            if (caster != null) {
                SpellWorldVfxManager.broadcastChainArc(
                        level, caster.getBoundingBox().getCenter(), target.getBoundingBox().getCenter(),
                        EssenceType.LIGHTNING, null, Math.max(1, potencyTier)
                );
            }
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY(0.7D), target.getZ(),
                    26, 0.35D, 0.38D, 0.35D, 0.16D);
            level.playSound(null, target.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.75F, 1.50F);
        }
    }

    /**
     * Launches {@code caster} horizontally forward like an electromagnetic railgun slug with brief fall-damage cushion!
     */
    public static void fireMagneticRailgunCasterLaunch(
            ServerLevel level,
            LivingEntity caster,
            Vec3 aimDir,
            int potencyTier
    ) {
        Vec3 horiz = new Vec3(aimDir.x, 0.0D, aimDir.z);
        if (horiz.lengthSqr() < 1.0E-4D) {
            Vec3 look = caster.getLookAngle();
            horiz = new Vec3(look.x, 0.0D, look.z);
        }
        Vec3 launchDir = horiz.lengthSqr() > 1.0E-4D ? horiz.normalize() : new Vec3(0.0D, 0.0D, 1.0D);
        double speed = 2.25D + Math.clamp(potencyTier, 1, 10) * 0.14D;

        Vec3 origin = caster.position().add(0.0D, 0.85D, 0.0D);
        SpellExecutionEngine.applySyncedMotion(caster, new Vec3(launchDir.x * speed, 0.32D, launchDir.z * speed));
        caster.resetFallDistance();

        SpellWorldVfxManager.broadcastProjectileImpact(
                level, origin, launchDir, EssenceType.LIGHTNING, null, 1.35F, Math.max(1, potencyTier)
        );
        SpellWorldVfxManager.broadcastChainArc(
                level, origin, origin.add(launchDir.scale(4.5D)), EssenceType.LIGHTNING, null, Math.max(1, potencyTier)
        );
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, caster.getX(), caster.getY(0.7D), caster.getZ(),
                28, 0.35D, 0.35D, 0.35D, 0.16D);
        level.playSound(null, caster.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.75F, 1.65F);

        // Cushion fall distance for 3.0s after horizontal railgun launch!
        SpellLingeringZoneManager.registerZone(level, new SpellLingeringZoneManager.ActiveSpellZone(
                caster, caster.position(), 1.5D, 60, level.getGameTime(),
                null, null, EssenceType.LIGHTNING, 1.0F,
                (srv, zone, elapsed) -> {
                    LivingEntity owner = zone.resolveCaster(srv);
                    if (owner == null || !owner.isAlive() || elapsed > zone.maxDurationTicks) return false;
                    owner.resetFallDistance();
                    return !owner.onGround() || elapsed < 10;
                }
        ));
    }

    /**
     * Static-lineage machine recharging utility (preserved for {@link StaticSpellMutationHandler};
     * returns {@code false} for {@link EssenceType#LIGHTNING} per Decisions A1 &amp; A10).
     */
    public static boolean tryMachineRecharging(
            ServerLevel level,
            BlockPos pos,
            EssenceType materia,
            int tier
    ) {
        if (materia == EssenceType.LIGHTNING) {
            return false;
        }
        if (SpellFuelService.chargePlacedMateriaBatteryOrMachine(level, pos, materia, tier)) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    pos.getX() + 0.5D, pos.getY() + 0.65D, pos.getZ() + 0.5D,
                    18, 0.32D, 0.32D, 0.32D, 0.10D);
            level.playSound(null, pos, SoundEvents.COPPER_BULB_TURN_ON, SoundSource.BLOCKS, 0.85F, 1.35F);
            return true;
        }
        BlockState bs = level.getBlockState(pos);
        if (bs.is(Blocks.REDSTONE_WIRE) || bs.is(Blocks.REDSTONE_LAMP)
                || bs.getBlock() instanceof CopperBulbBlock
                || bs.is(Blocks.POWERED_RAIL) || bs.is(Blocks.ACTIVATOR_RAIL)
                || bs.is(Blocks.LIGHTNING_ROD)) {
            if (bs.getBlock() instanceof CopperBulbBlock && bs.hasProperty(CopperBulbBlock.LIT)) {
                level.setBlockAndUpdate(pos, bs.setValue(CopperBulbBlock.LIT, !bs.getValue(CopperBulbBlock.LIT)));
            } else {
                maintainRedstonePowerZone(level, null, pos, 2, 40);
            }
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    pos.getX() + 0.5D, pos.getY() + 0.55D, pos.getZ() + 0.5D,
                    14, 0.28D, 0.28D, 0.28D, 0.08D);
            level.playSound(null, pos, SoundEvents.COPPER_BULB_TURN_ON, SoundSource.BLOCKS, 0.75F, 1.40F);
            return true;
        }
        return false;
    }

    // =========================================================================
    // TRUE METALLIC ARMOR DETECTION, WATER CONDUCTION & REDSTONE HELPERS
    // =========================================================================

    private static void applyParalysisStun(LivingEntity target, int durationTicks) {
        target.addEffect(new MobEffectInstance(
                BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.PARALYZED.get()), durationTicks, 0));
    }

    public static boolean isWearingMetallicArmor(LivingEntity entity) {
        return isWearingOrHoldingMetalEquipment(entity);
    }

    public static boolean isWearingOrHoldingMetalEquipment(LivingEntity entity) {
        if (entity == null) return false;
        if (entity instanceof IronGolem) return true;
        for (EquipmentSlot slot : WORN_ARMOR_SLOTS) {
            ItemStack stack = entity.getItemBySlot(slot);
            if (stack.isEmpty()) continue;
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (id != null && isMetallicArmorItemId(id.getPath())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns {@code true} strictly when {@code itemPath} identifies a worn metallic armor item
     * (never matching Diamond, Leather, Turtle Shell, Shields, or hand-held tools/weapons).
     */
    public static boolean isMetallicArmorItemId(String itemPath) {
        if (itemPath == null || itemPath.isBlank()) return false;
        String local = itemPath.toLowerCase(Locale.ROOT);
        int colonIdx = local.indexOf(':');
        if (colonIdx >= 0) {
            local = local.substring(colonIdx + 1);
        }
        String[] tokens = local.split("[_\\-/]");
        boolean hasMetalMaterial = false;
        boolean hasArmorPiece = false;
        for (String token : tokens) {
            if (token.isEmpty()) continue;
            if (METALLIC_ARMOR_MATERIAL_TOKENS.contains(token)) {
                hasMetalMaterial = true;
            }
            if (WEARABLE_ARMOR_PIECE_TOKENS.contains(token)) {
                hasArmorPiece = true;
            }
        }
        return hasMetalMaterial && hasArmorPiece;
    }

    private static void arcSecondarySparks(
            ServerLevel level,
            @Nullable LivingEntity caster,
            LivingEntity origin,
            double radius,
            float damage,
            boolean requireWetOrMetalArmor,
            boolean stunSecondary,
            boolean wardSafeguard,
            int tier
    ) {
        Vec3 originMid = origin.getBoundingBox().getCenter();
        for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, origin.getBoundingBox().inflate(radius), LivingEntity::isAlive)) {
            if (other == origin || other == caster || isFriendlySummon(other, caster) || origin.distanceTo(other) > radius + 0.45D) {
                continue;
            }
            if (caster != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(other, caster, wardSafeguard)) {
                continue;
            }
            if (requireWetOrMetalArmor
                    && !SpellLingeringZoneManager.isEntityWetOrSoaked(other)
                    && !isWearingMetallicArmor(other)) {
                continue;
            }
            SpellCombatReactionEngine.hurtWithLightningMateriaAdvantage(level, other, caster, damage, false, true);
            if (stunSecondary && other.isAlive()) {
                applyParalysisStun(other, 12);
            }
            SpellWorldVfxManager.broadcastChainArc(
                    level, originMid, other.getBoundingBox().getCenter(), EssenceType.LIGHTNING, null, tier
            );
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, other.getX(), other.getY(0.7D), other.getZ(),
                    12, 0.25D, 0.35D, 0.25D, 0.10D);
        }
    }

    private static boolean isWaterConductiveBlock(BlockState bs) {
        return bs.is(Blocks.WATER)
                || bs.is(Blocks.BUBBLE_COLUMN)
                || (bs.hasProperty(BlockStateProperties.WATERLOGGED) && bs.getValue(BlockStateProperties.WATERLOGGED));
    }

    /**
     * Conducts high-voltage electricity through a connected body of water (BFS up to 48 water blocks per distinct pool),
     * skipping any pool already present in {@code conductedPoolBlocks}, and shocks submerged entities touching that pool!
     */
    private static void electrifyConnectedWaterPool(
            ServerLevel level,
            @Nullable LivingEntity caster,
            BlockPos strikePos,
            float shockDamage,
            boolean wardSafeguard,
            boolean allowEntityHarm,
            Set<BlockPos> conductedPoolBlocks
    ) {
        BlockPos seedWater = null;
        for (BlockPos p : BlockPos.betweenClosed(strikePos.offset(-2, -1, -2), strikePos.offset(2, 1, 2))) {
            if (isWaterConductiveBlock(level.getBlockState(p))) {
                seedWater = p.immutable();
                break;
            }
        }
        if (seedWater == null || conductedPoolBlocks.contains(seedWater)) {
            return;
        }

        Set<BlockPos> poolBlocks = new HashSet<>();
        Queue<BlockPos> queue = new ArrayDeque<>();
        queue.add(seedWater);
        poolBlocks.add(seedWater);
        conductedPoolBlocks.add(seedWater);

        while (!queue.isEmpty() && poolBlocks.size() < 48) {
            BlockPos cur = queue.poll();
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    cur.getX() + 0.5D, cur.getY() + 0.95D, cur.getZ() + 0.5D,
                    3, 0.35D, 0.08D, 0.35D, 0.08D);
            for (Direction dir : Direction.values()) {
                BlockPos nb = cur.relative(dir);
                if (poolBlocks.size() >= 48 || poolBlocks.contains(nb)) continue;
                if (isWaterConductiveBlock(level.getBlockState(nb))) {
                    BlockPos imm = nb.immutable();
                    poolBlocks.add(imm);
                    conductedPoolBlocks.add(imm);
                    queue.add(imm);
                }
            }
        }

        if (!allowEntityHarm) {
            return;
        }

        AABB poolBounds = new AABB(strikePos).inflate(8.5D);
        for (LivingEntity submerged : level.getEntitiesOfClass(LivingEntity.class, poolBounds, LivingEntity::isAlive)) {
            if (submerged == caster || isFriendlySummon(submerged, caster)) continue;
            if (caster != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(submerged, caster, wardSafeguard)) {
                continue;
            }
            if (submerged.isInWater()
                    || poolBlocks.contains(submerged.blockPosition())
                    || poolBlocks.contains(submerged.blockPosition().below())) {
                SpellCombatReactionEngine.hurtWithLightningMateriaAdvantage(level, submerged, caster, shockDamage, false, true);
                applyParalysisStun(submerged, 20);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, submerged.getX(), submerged.getY(0.7D), submerged.getZ(),
                        14, 0.30D, 0.35D, 0.30D, 0.12D);
            }
        }
    }

    /**
     * Actively energizes adjacent redstone wires and redstone-responsive mechanisms at level 15 for {@code durationTicks}
     * (20t = 1.0s on <i>Static EMP Nova</i>, 80t = 4.0s on <i>Tesla Arc Mine</i>), snapshotting prior states and
     * recalculating natural redstone signals upon expiry so naturally-powered wires are never clobbered to 0!
     */
    private static void maintainRedstonePowerZone(
            ServerLevel level,
            @Nullable LivingEntity owner,
            BlockPos center,
            int rad,
            int durationTicks
    ) {
        List<BlockPos> affected = new ArrayList<>();
        Map<BlockPos, Integer> initialWirePower = new HashMap<>();
        Map<BlockPos, Boolean> initialOpenState = new HashMap<>();

        for (BlockPos p : BlockPos.betweenClosed(center.offset(-rad, -1, -rad), center.offset(rad, 2, rad))) {
            BlockState bs = level.getBlockState(p);
            Block block = bs.getBlock();
            if (bs.is(Blocks.REDSTONE_WIRE) && bs.hasProperty(RedStoneWireBlock.POWER)) {
                BlockPos imm = p.immutable();
                affected.add(imm);
                initialWirePower.put(imm, bs.getValue(RedStoneWireBlock.POWER));
            } else if (block instanceof DoorBlock && bs.hasProperty(DoorBlock.HALF)) {
                if (bs.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER) {
                    BlockPos imm = p.immutable();
                    affected.add(imm);
                    initialOpenState.put(imm, bs.getValue(DoorBlock.OPEN));
                }
            } else if (block instanceof TrapDoorBlock && bs.hasProperty(TrapDoorBlock.OPEN)) {
                BlockPos imm = p.immutable();
                affected.add(imm);
                initialOpenState.put(imm, bs.getValue(TrapDoorBlock.OPEN));
            } else if (block instanceof FenceGateBlock && bs.hasProperty(FenceGateBlock.OPEN)) {
                BlockPos imm = p.immutable();
                affected.add(imm);
                initialOpenState.put(imm, bs.getValue(FenceGateBlock.OPEN));
            } else if (bs.is(Blocks.REDSTONE_LAMP)
                    || bs.is(Blocks.POWERED_RAIL)
                    || bs.is(Blocks.ACTIVATOR_RAIL)
                    || block instanceof NoteBlock
                    || block instanceof BellBlock
                    || block instanceof DispenserBlock
                    || block instanceof PistonBaseBlock
                    || block instanceof CopperBulbBlock) {
                affected.add(p.immutable());
            }
        }
        if (affected.isEmpty()) return;

        applyRedstonePulseStep(level, owner, affected, initialWirePower, initialOpenState, true, true);
        SpellLingeringZoneManager.registerZone(level, new SpellLingeringZoneManager.ActiveSpellZone(
                owner, Vec3.atCenterOf(center), rad, durationTicks, level.getGameTime(),
                null, null, EssenceType.LIGHTNING, 1.0F,
                (srv, zone, elapsed) -> {
                    if (elapsed < zone.maxDurationTicks) {
                        if (elapsed % 4 == 0) {
                            applyRedstonePulseStep(srv, zone.resolveCaster(srv), affected, initialWirePower, initialOpenState, true, false);
                        }
                        return true;
                    }
                    applyRedstonePulseStep(srv, zone.resolveCaster(srv), affected, initialWirePower, initialOpenState, false, false);
                    return false;
                }
        ));
    }

    private static void applyRedstonePulseStep(
            ServerLevel level,
            @Nullable LivingEntity owner,
            List<BlockPos> positions,
            Map<BlockPos, Integer> initialWirePower,
            Map<BlockPos, Boolean> initialOpenState,
            boolean energized,
            boolean initialRisingEdge
    ) {
        if (!energized) {
            // Step 1 on expiry: clear energized wire power so wires inside the zone do not self-sustain each other,
            // then trigger vanilla neighbor signal recalculation to restore any natural Torch/Block/Lever power!
            List<BlockPos> wires = new ArrayList<>();
            for (BlockPos p : positions) {
                if (!level.isLoaded(p)) continue;
                BlockState bs = level.getBlockState(p);
                if (bs.is(Blocks.REDSTONE_WIRE) && bs.hasProperty(RedStoneWireBlock.POWER)) {
                    wires.add(p);
                    level.setBlock(p, bs.setValue(RedStoneWireBlock.POWER, 0), Block.UPDATE_CLIENTS);
                }
            }
            for (BlockPos wp : wires) {
                BlockState cur = level.getBlockState(wp);
                if (cur.is(Blocks.REDSTONE_WIRE)) {
                    cur.handleNeighborChanged(level, wp, Blocks.STONE, null, false);
                    level.updateNeighborsAt(wp, cur.getBlock());
                    if (level.getBlockState(wp).is(Blocks.REDSTONE_WIRE)
                            && level.getBlockState(wp).getValue(RedStoneWireBlock.POWER) == 0
                            && initialWirePower.getOrDefault(wp, 0) > 0
                            && level.hasNeighborSignal(wp)) {
                        cur.handleNeighborChanged(level, wp, Blocks.REDSTONE_BLOCK, null, false);
                    }
                }
            }
        }

        for (BlockPos p : positions) {
            if (!level.isLoaded(p)) continue;
            BlockState bs = level.getBlockState(p);
            Block block = bs.getBlock();

            if (bs.is(Blocks.REDSTONE_WIRE) && bs.hasProperty(RedStoneWireBlock.POWER)) {
                if (energized && bs.getValue(RedStoneWireBlock.POWER) < 15) {
                    level.setBlock(p, bs.setValue(RedStoneWireBlock.POWER, 15), Block.UPDATE_ALL);
                    level.updateNeighborsAt(p, block);
                }
            } else if (bs.is(Blocks.REDSTONE_LAMP) && bs.hasProperty(BlockStateProperties.LIT)) {
                boolean targetLit = energized || level.hasNeighborSignal(p);
                if (bs.getValue(BlockStateProperties.LIT) != targetLit) {
                    level.setBlock(p, bs.setValue(BlockStateProperties.LIT, targetLit), Block.UPDATE_ALL);
                }
            } else if ((bs.is(Blocks.POWERED_RAIL) || bs.is(Blocks.ACTIVATOR_RAIL))
                    && bs.hasProperty(PoweredRailBlock.POWERED)) {
                boolean targetPowered = energized || level.hasNeighborSignal(p);
                if (bs.getValue(PoweredRailBlock.POWERED) != targetPowered) {
                    level.setBlock(p, bs.setValue(PoweredRailBlock.POWERED, targetPowered), Block.UPDATE_ALL);
                }
            } else if (block instanceof NoteBlock && bs.hasProperty(NoteBlock.POWERED)) {
                if (energized) {
                    if (initialRisingEdge && !bs.getValue(NoteBlock.POWERED)) {
                        level.setBlock(p, bs.setValue(NoteBlock.POWERED, true), Block.UPDATE_CLIENTS);
                        if (level.getBlockState(p.above()).isAir()) {
                            level.blockEvent(p, block, 0, 0);
                        }
                    }
                } else {
                    boolean nat = level.hasNeighborSignal(p);
                    if (bs.getValue(NoteBlock.POWERED) != nat) {
                        level.setBlock(p, bs.setValue(NoteBlock.POWERED, nat), Block.UPDATE_CLIENTS);
                    }
                }
            } else if (block instanceof BellBlock bell && bs.hasProperty(BellBlock.POWERED)) {
                if (energized) {
                    if (initialRisingEdge && !bs.getValue(BellBlock.POWERED)) {
                        level.setBlock(p, bs.setValue(BellBlock.POWERED, true), Block.UPDATE_CLIENTS);
                        bell.attemptToRing(owner, level, p, null);
                    }
                } else {
                    boolean nat = level.hasNeighborSignal(p);
                    if (bs.getValue(BellBlock.POWERED) != nat) {
                        level.setBlock(p, bs.setValue(BellBlock.POWERED, nat), Block.UPDATE_CLIENTS);
                    }
                }
            } else if (block instanceof DispenserBlock && bs.hasProperty(DispenserBlock.TRIGGERED)) {
                if (energized) {
                    if (initialRisingEdge && !bs.getValue(DispenserBlock.TRIGGERED)) {
                        level.setBlock(p, bs.setValue(DispenserBlock.TRIGGERED, true), Block.UPDATE_CLIENTS);
                        level.scheduleTick(p, block, 4);
                    }
                } else {
                    boolean nat = level.hasNeighborSignal(p);
                    if (bs.getValue(DispenserBlock.TRIGGERED) != nat) {
                        level.setBlock(p, bs.setValue(DispenserBlock.TRIGGERED, nat), Block.UPDATE_CLIENTS);
                    }
                }
            } else if (block instanceof DoorBlock door && bs.hasProperty(DoorBlock.OPEN) && bs.hasProperty(DoorBlock.POWERED)) {
                if (energized) {
                    if (!bs.getValue(DoorBlock.OPEN) || !bs.getValue(DoorBlock.POWERED)) {
                        door.setOpen(owner, level, bs, p, true);
                        BlockState cur = level.getBlockState(p);
                        if (cur.getBlock() == door && !cur.getValue(DoorBlock.POWERED)) {
                            level.setBlock(p, cur.setValue(DoorBlock.POWERED, true), Block.UPDATE_CLIENTS);
                        }
                    }
                } else {
                    boolean nat = level.hasNeighborSignal(p) || level.hasNeighborSignal(p.above());
                    boolean keepOpen = nat || initialOpenState.getOrDefault(p, false);
                    door.setOpen(owner, level, bs, p, keepOpen);
                    BlockState cur = level.getBlockState(p);
                    if (cur.getBlock() == door && cur.getValue(DoorBlock.POWERED) != nat) {
                        level.setBlock(p, cur.setValue(DoorBlock.POWERED, nat), Block.UPDATE_CLIENTS);
                    }
                }
            } else if (block instanceof TrapDoorBlock && bs.hasProperty(TrapDoorBlock.OPEN) && bs.hasProperty(TrapDoorBlock.POWERED)) {
                if (energized) {
                    if (!bs.getValue(TrapDoorBlock.OPEN) || !bs.getValue(TrapDoorBlock.POWERED)) {
                        level.setBlock(p, bs.setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.POWERED, true), Block.UPDATE_ALL);
                    }
                } else {
                    boolean nat = level.hasNeighborSignal(p);
                    boolean keepOpen = nat || initialOpenState.getOrDefault(p, false);
                    level.setBlock(p, bs.setValue(TrapDoorBlock.POWERED, nat).setValue(TrapDoorBlock.OPEN, keepOpen), Block.UPDATE_ALL);
                }
            } else if (block instanceof FenceGateBlock && bs.hasProperty(FenceGateBlock.OPEN) && bs.hasProperty(FenceGateBlock.POWERED)) {
                if (energized) {
                    if (!bs.getValue(FenceGateBlock.OPEN) || !bs.getValue(FenceGateBlock.POWERED)) {
                        level.setBlock(p, bs.setValue(FenceGateBlock.OPEN, true).setValue(FenceGateBlock.POWERED, true), Block.UPDATE_ALL);
                    }
                } else {
                    boolean nat = level.hasNeighborSignal(p);
                    boolean keepOpen = nat || initialOpenState.getOrDefault(p, false);
                    level.setBlock(p, bs.setValue(FenceGateBlock.POWERED, nat).setValue(FenceGateBlock.OPEN, keepOpen), Block.UPDATE_ALL);
                }
            } else if (block instanceof PistonBaseBlock && bs.hasProperty(PistonBaseBlock.EXTENDED) && bs.hasProperty(PistonBaseBlock.FACING)) {
                Direction facing = bs.getValue(PistonBaseBlock.FACING);
                if (energized) {
                    if (initialRisingEdge && !bs.getValue(PistonBaseBlock.EXTENDED)) {
                        if (level.hasNeighborSignal(p)) {
                            level.blockEvent(p, block, PistonBaseBlock.TRIGGER_EXTEND, facing.get3DDataValue());
                        } else {
                            BlockPos tempPowerPos = findAdjacentAirExcludingFace(level, p, facing);
                            if (tempPowerPos != null) {
                                BlockState prevAir = level.getBlockState(tempPowerPos);
                                level.setBlock(tempPowerPos, Blocks.REDSTONE_BLOCK.defaultBlockState(), 0);
                                try {
                                    bs.triggerEvent(level, p, PistonBaseBlock.TRIGGER_EXTEND, facing.get3DDataValue());
                                } finally {
                                    if (level.getBlockState(tempPowerPos).is(Blocks.REDSTONE_BLOCK)) {
                                        level.setBlock(tempPowerPos, prevAir, 0);
                                    }
                                }
                            }
                        }
                    }
                } else if (bs.getValue(PistonBaseBlock.EXTENDED) && !level.hasNeighborSignal(p)) {
                    level.blockEvent(p, block, PistonBaseBlock.TRIGGER_CONTRACT, facing.get3DDataValue());
                }
            } else if (block instanceof CopperBulbBlock && bs.hasProperty(CopperBulbBlock.POWERED) && bs.hasProperty(CopperBulbBlock.LIT)) {
                if (energized) {
                    if (initialRisingEdge && !bs.getValue(CopperBulbBlock.POWERED)) {
                        boolean newLit = !bs.getValue(CopperBulbBlock.LIT);
                        level.setBlock(p, bs.setValue(CopperBulbBlock.POWERED, true).setValue(CopperBulbBlock.LIT, newLit), Block.UPDATE_ALL);
                        level.playSound(null, p, newLit ? SoundEvents.COPPER_BULB_TURN_ON : SoundEvents.COPPER_BULB_TURN_OFF,
                                SoundSource.BLOCKS, 1.0F, 1.0F);
                    }
                } else {
                    boolean nat = level.hasNeighborSignal(p);
                    if (bs.getValue(CopperBulbBlock.POWERED) != nat) {
                        level.setBlock(p, bs.setValue(CopperBulbBlock.POWERED, nat), Block.UPDATE_ALL);
                    }
                }
            }
        }
    }

    private static @Nullable BlockPos findAdjacentAirExcludingFace(ServerLevel level, BlockPos pos, Direction excludedFace) {
        for (Direction dir : Direction.values()) {
            if (dir == excludedFace) continue;
            BlockPos adj = pos.relative(dir);
            if (level.getBlockState(adj).isAir()) {
                return adj;
            }
        }
        return null;
    }

    private static boolean isInsideSixtyDegreeCone(Vec3 origin, Vec3 normDir, double maxRange, LivingEntity candidate) {
        Vec3 toCenter = candidate.getBoundingBox().getCenter().subtract(origin);
        double dist = toCenter.length();
        if (dist <= 1.0E-4D || dist > maxRange + 0.5D) {
            return false;
        }
        return toCenter.scale(1.0D / dist).dot(normDir) >= TESLA_SHOTGUN_HALF_CONE_COS;
    }

    private static List<Vec3> buildSixtyDegreeConeSampleRays(Vec3 normDir) {
        List<Vec3> rays = new ArrayList<>(21);
        rays.add(normDir);

        Vec3 refUp = Math.abs(normDir.y) > 0.92D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 right = normDir.cross(refUp).normalize();
        Vec3 up = right.cross(normDir).normalize();

        double innerTheta = Math.toRadians(15.0D);
        double cosInner = Math.cos(innerTheta);
        double sinInner = Math.sin(innerTheta);
        for (int i = 0; i < 8; i++) {
            double phi = (Math.PI * 2.0D * i) / 8.0D;
            Vec3 radial = right.scale(Math.cos(phi)).add(up.scale(Math.sin(phi)));
            rays.add(normDir.scale(cosInner).add(radial.scale(sinInner)).normalize());
        }

        double outerTheta = Math.toRadians(28.5D);
        double cosOuter = Math.cos(outerTheta);
        double sinOuter = Math.sin(outerTheta);
        for (int i = 0; i < 12; i++) {
            double phi = (Math.PI * 2.0D * i) / 12.0D;
            Vec3 radial = right.scale(Math.cos(phi)).add(up.scale(Math.sin(phi)));
            rays.add(normDir.scale(cosOuter).add(radial.scale(sinOuter)).normalize());
        }
        return rays;
    }

    private static boolean isFriendlySummon(Entity entity, @Nullable LivingEntity caster) {
        return entity instanceof SpellEidolonEntity eid
                && caster != null
                && (eid.isOwnedBy(caster) || eid.isFriendlyTo(caster));
    }

    private static void emitGalvanicTransmuteVfx(ServerLevel level, BlockPos pos) {
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                pos.getX() + 0.5D, pos.getY() + 0.55D, pos.getZ() + 0.5D,
                14, 0.28D, 0.28D, 0.28D, 0.09D);
        level.playSound(null, pos, SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.45F, 1.75F);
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
            SpellFuelService.restorePlayerMateriaFuel(player, EssenceType.LIGHTNING, refundMfum);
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
