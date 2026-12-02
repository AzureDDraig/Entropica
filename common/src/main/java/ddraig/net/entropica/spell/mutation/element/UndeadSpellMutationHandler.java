package ddraig.net.entropica.spell.mutation.element;

import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.client.particle.TimedTintableParticleOption;
import ddraig.net.entropica.entity.SpellEidolonEntity;
import ddraig.net.entropica.entity.projectile.SpellProjectileEntity;
import ddraig.net.entropica.network.SpellVfxEventPayload;
import ddraig.net.entropica.registry.ModDataComponents;
import ddraig.net.entropica.registry.ModEffects;
import ddraig.net.entropica.registry.ModItems;
import ddraig.net.entropica.registry.ModParticles;
import ddraig.net.entropica.spell.SpellCoreEffect;
import ddraig.net.entropica.spell.SpellDeliveryForm;
import ddraig.net.entropica.spell.SpellFlowModifier;
import ddraig.net.entropica.spell.apparatus.CastingApparatusState;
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
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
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
 * Complete per-part Signature Mutation implementation for <b>Undead Materia (Base Type #9)</b>
 * (Spellcrafting System Guide Sections 1.2B, 4.1–4.9, 5.1–5.7 &amp; 6.10):
 * <ul>
 *     <li><b>Canonical Advantage</b>: Strong against <b>FROZEN (+1)</b> | Weak against <b>RADIANT (-1)</b>.</li>
 *     <li><b>Projectile</b>: <i>Necrotic Bone-Shard / Skull Missile</i> — fires a chattering 3D bleached skull /
 *     skeletal bone-shard forcing Undead Materia typing (+1 vs Frozen, -1 vs Radiant) that shatters into a circular
 *     3.0m bone-shrapnel burst on entity impact, terrain collision, or max-range airburst and inflicts Wither I for
 *     4.0 seconds (80 ticks).</li>
 *     <li><b>Beam</b>: <i>Siphon Life / Necrotic Drain</i> — channels a sustained, dark shadowy vertebra tether
 *     (rigid ray or flexible 45° locking leash) that continuously drains the victim's life force, inflicting 3.0s
 *     Wither I, dealing Undead Materia damage, and siphoning 25% of actual &gt; 0 damage dealt back into both caster
 *     health and proportional Orbis Cell Undead Materia fuel.</li>
 *     <li><b>Radial Burst</b>: <i>Corpse Explosion / Bone Nova</i> — detonates in a violent circular 360° eruption of
 *     18 jagged curved 3D ribcage spikes (6.0m at Tiers 1–2 scaling up to 17.0m at Tier 10), dealing distance-scaled
 *     Undead Materia damage, inflicting Wither II for 4.0 seconds (80 ticks), and knocking enemies backward.</li>
 *     <li><b>Touch / Strike</b>: <i>Vampiric Touch</i> — channels necrotic energy through a 3D bone-claw melee
 *     strike (forcing Undead Materia conversion and stacking held weapon Materia Advantage), inflicting 3.0s Wither I
 *     and siphoning 30% of damage dealt directly into caster health (+1 hunger / +1.5 saturation overflow at full HP).</li>
 *     <li><b>Aura / Self</b>: <i>Necrotic Shroud</i> — registers defense as Undead (+1 vs Frozen -&gt; 0.50x damage,
 *     -1 vs Radiant -&gt; 1.50x damage), causes unprovoked passive and hostile vanilla Undead mobs to treat the caster
 *     (or Sneak-Anchored sanctuary allies) as friendly every tick, and steadily drains 1 HP/s from living hostiles
 *     within 3 blocks.</li>
 *     <li><b>Glyph / Trap</b>: <i>Corpse Bloom Mine</i> — truly silent and invisible floor trap on plant (1.0s arming
 *     delay, 10m or Tier 5+ indefinite lifetime, 50% Sneak-Right-Click disarm refund, Single-Use / Repeating Sentry
 *     support); triggers a violent 3D skull explosion inflicting Wither II and replacing slain mobs' standard organic
 *     drops directly with 3–5 harvestable Bone Meal strictly on direct mine kills.</li>
 *     <li><b>Cone / Spray</b>: <i>Screaming Skull Swarm (Haunting Banshee Wave)</i> — blasts an exact 60° conical
 *     spray of 14 screaming 3D ethereal skulls, dealing Undead Materia damage, pushing foes back, and panicking both
 *     non-boss Mobs and PvP Players for 2.0 seconds (40 ticks).</li>
 *     <li><b>Rain / Skyfall</b>: <i>Spectral Soul Swarm (Grave Haunt Tempest)</i> — opens a cave-ceiling-adaptive
 *     ghostly aerial rift scaling from 6.0s (120t) &amp; 12m area (6.0m radius) at Tier 1 up to 13.2s (264t) at Tier 10,
 *     where swooping 3D flying spectral skulls and swirling bone shards dive-bomb living enemies, bypass physical
 *     shields, and sap movement speed by an exact 40%.</li>
 *     <li><b>Summon / Eidolon</b>: <i>Cryptguard Eidolon Suite</i> ({@code #4D6453}) — desiccated tombstone green-grey
 *     triad: health-siphoning bone-claw Agent (no death nova), living-only seeking-skull Ossuary Sentry, and
 *     living-taunting Bone-Nova Skeletal Decoy (detonating strictly upon combat destruction, never peaceful expiry).</li>
 *     <li><b>Flow (Slow)</b>: <i>Creeping Tomb-Dust</i> — sluggish creeping fog of grave dust adding +0.4 Materia
 *     Advantage (+1.4 total vs Frozen) and draining an exact 50% movement speed across projectile wakes, non-projectile
 *     Slow casts, and a 3.0s 2.8m impact dust cloud.</li>
 *     <li><b>Blink / Step</b>: <i>Grave-Phasing</i> — teleports safely forward while leaving a persistent 3.0s
 *     clutching 3D skeletal ribcage at departure that roots pursuing enemies and inflicts 2.5s Wither I.</li>
 *     <li><b>Transmute</b>: <i>Necrotic Fossilization</i> — Transmute-only petrification turning wood into fossilized
 *     stone, foliage into dead bushes, mangrove roots/giant mushrooms/coral blocks into Bone Blocks, lush turf into
 *     Coarse Dirt, and 9 Bone Meal/seeds/tiny flora or 3 meat/flesh/fish/crops into 1 solid Bone Block.</li>
 *     <li><b>Affliction</b>: <i>Cadaverous Wither-Blight Hex</i> — immediate 0s-setup milk-immune rotting curse
 *     continuously dealing necrotic damage, locking natural health regeneration, shredding 30% / 45% / 60% Armor
 *     Toughness across Levels I–III, respecting the 30s boss cap, spreading within 5m on death to non-allied living
 *     creatures, and triggering 32m dark-light <i>Necrotic Resonance</i> undead spawns on cursed players.</li>
 *     <li><b>Restoration</b>: <i>Metabolic Transfusion</i> — replaces free baseline Restoration healing by converting
 *     caster saturation and hunger above the 4-hunger floor directly into rapid burst health points.</li>
 * </ul>
 */
public final class UndeadSpellMutationHandler implements MateriaPartMutationHandler {

    /** Canonical Section 6.10 Cryptguard desiccated tombstone green-grey ({@code #4D6453}). */
    public static final int CRYPTGUARD_EIDOLON_HEX_COLOR = 0x4D6453;
    /** Bleached ossuary bone ivory ({@code #E6DFCF}). */
    public static final int BLEACHED_BONE_HEX_COLOR = 0xE6DFCF;
    /** Necrotic ectoplasm soul-green ({@code #5EE088}). */
    public static final int NECROTIC_SOUL_HEX_COLOR = 0x5EE088;

    /** Exact cosine of the 30-degree half-angle for a canonical 60-degree Screaming Skull Swarm cone ({@code cos(30°) = 0.8660254D}). */
    public static final double SCREAMING_SKULL_CONE_HALF_ANGLE_COS = Math.cos(Math.toRadians(30.0D));

    private static final int VFX_SKULL_SHATTER_TICKS = 54;
    private static final int VFX_SIPHON_BEAM_TICKS = 16;
    private static final int VFX_BONE_NOVA_TICKS = 64;
    private static final int VFX_VAMPIRIC_SLASH_TICKS = 52;
    private static final int VFX_CORPSE_MINE_TICKS = 60;
    private static final int VFX_BANSHEE_CONE_TICKS = 56;
    private static final int VFX_CRYPT_SUMMON_TICKS = 56;
    private static final int VFX_RIBCAGE_SNARE_TICKS = 64;

    private static final String TAG_LAST_METABOLIC_TRANSFUSION_TICK = "SpellUndeadMetabolicTick";

    @Override
    public EssenceType materiaType() {
        return EssenceType.UNDEAD;
    }

    @Override
    public @Nullable String resolveFlowTitle(SpellFlowModifier flow) {
        return switch (flow) {
            case SLOW_HEAVY -> "Creeping Tomb-Dust";
            default -> null;
        };
    }

    @Override
    public @Nullable String resolveFlowDescription(SpellFlowModifier flow) {
        return switch (flow) {
            case SLOW_HEAVY -> "Creeping Tomb-Dust: Sluggish, heavy creeping fog of grave dust (+0.4 Materia Advantage, +1.4 total vs Frozen) that drains an exact 50% movement speed across projectile wakes, non-projectile Slow casts, and a 3.0s 2.8m impact dust cloud.";
            default -> null;
        };
    }

    @Override
    public String resolveFormTitle(SpellDeliveryForm form) {
        return switch (form) {
            case PROJECTILE -> "Necrotic Bone-Shard";
            case BEAM -> "Siphon Life";
            case RADIAL_BURST -> "Corpse Explosion (Bone Nova)";
            case TOUCH_STRIKE -> "Vampiric Touch";
            case AURA -> "Necrotic Shroud";
            case GLYPH -> "Corpse Bloom Mine";
            case CONE -> "Screaming Skull Swarm";
            case SKYFALL -> "Spectral Soul Swarm";
            case SUMMON_AGENT, SUMMON_SENTRY, SUMMON_DECOY ->
                    SpellEidolonSpecs.resolveCanonicalBlueprintTitle(materiaType(), form.getSummonArchetype());
        };
    }

    @Override
    public @Nullable String resolveFormDescription(SpellDeliveryForm form) {
        return switch (form) {
            case PROJECTILE -> "Necrotic Bone-Shard / Skull Missile: Fires a flying skeletal shard or cursed skull forcing Undead Materia damage (+1 vs Frozen, -1 vs Radiant) that shatters on entity/block impact or max-range airburst into a 3m bone-shrapnel burst inflicting 4s Wither I.";
            case BEAM -> "Siphon Life / Necrotic Drain: Sustained shadowy tether (including 45-degree lock fallback) inflicting 3s Wither I, dealing Undead Materia damage, and siphoning 25% of real damage dealt back into both caster health and proportional Orbis Cell Undead Materia fuel.";
            case RADIAL_BURST -> "Corpse Explosion / Bone Nova: Violent circular 6m+ 360-degree eruption of 18 jagged ribcage spikes dealing Undead Materia damage, inflicting Wither II for 4s, and knocking enemies backward.";
            case TOUCH_STRIKE -> "Vampiric Touch: Converts melee strikes to Undead Materia damage with held weapon synergy, inflicting 3s Wither I and siphoning 30% of damage dealt as HP (+1 hunger / +1.5 saturation overflow at full HP).";
            case AURA -> "Necrotic Shroud: Registers defense as Undead (0.50x incoming Frozen damage, 1.50x incoming Radiant damage); unprovoked undead monsters treat protected casters and anchored allies as friendly while living hostiles within 3m suffer 1 HP/s drain.";
            case GLYPH -> "Corpse Bloom Mine: Silent, invisible disarmable floor trap (Single-Use or 3-pulse Repeating Sentry) that detonates in a Wither II skull blast replacing slain mobs' standard organic drops directly with 3-5 harvestable Bone Meal.";
            case CONE -> "Screaming Skull Swarm: Blasts an exact 60-degree conical spray of screaming ethereal skulls dealing Undead Materia damage, pushing foes back, and panicking both non-boss Mobs and PvP Players for 2.0s.";
            case SKYFALL -> "Spectral Soul Swarm: Opens a cave-adaptive ghostly aerial rift scaling from 6.0s / 12m area at Tier 1 up to 13.2s at Tier 10 where swooping 3D flying spectral skulls and bones dive-bomb living enemies through shields and sap an exact 40% movement speed.";
            case SUMMON_AGENT -> "Cryptguard Eidolon: Desiccated tombstone green-grey (#4D6453) skeletal warrior attacking with withering bone claws that siphon health on hit without exploding on death.";
            case SUMMON_SENTRY -> "Cryptguard Ossuary Totem: Anchored ossuary turret launching seeking cursed skulls strictly at living targets.";
            case SUMMON_DECOY -> "Bone-Nova Skeletal Effigy: Ghostly skeletal effigy that taunts living mobs within 12m and detonates into a 6-block Bone Nova corpse explosion strictly when destroyed in combat.";
        };
    }

    @Override
    public @Nullable String resolveEffectTitle(SpellCoreEffect effect) {
        return switch (effect) {
            case BLINK -> "Grave-Phasing";
            case TRANSMUTE -> "Necrotic Fossilization";
            case BREAK -> null;
            case AFFLICTION -> "Cadaverous Wither-Blight Hex";
            case RESTORATION -> "Metabolic Transfusion";
            default -> "Necrotic " + effect.getDisplayName();
        };
    }

    @Override
    public @Nullable String resolveEffectDescription(SpellCoreEffect effect) {
        return switch (effect) {
            case BLINK -> "Grave-Phasing: Teleports safely forward while leaving a clutching 3D skeletal ribcage at departure that roots pursuing enemies for 3s and inflicts 2.5s Wither I.";
            case TRANSMUTE -> "Necrotic Fossilization: Petrifies wood into fossilized stone, foliage into dead bushes, coral/giant mushrooms/mangrove roots into Bone Blocks, lush turf into Coarse Dirt, and 9 Bone Meal/seeds/flora or 3 meat/flesh/crops into 1 solid Bone Block.";
            case BREAK -> null;
            case AFFLICTION -> "Cadaverous Wither-Blight Hex: Immediate 0s-setup milk-immune rotting curse dealing continuous necrotic damage, locking natural health regeneration, shredding 30% / 45% / 60% Armor Toughness across Levels I-III (30s boss cap), spreading within 5m on death, and luring dark-light undead within 32m.";
            case RESTORATION -> "Metabolic Transfusion: Replaces free baseline Restoration healing by converting caster saturation and hunger above 4 hunger directly into rapid burst HP healing.";
            default -> null;
        };
    }

    private static boolean slotExecutesHarmVerb(@Nullable SubSpellSlot slot) {
        if (slot == null) return false;
        if (slot.primaryEffect().effect().getRootFamily() == SpellCoreEffect.RootFamily.HARM) {
            return true;
        }
        return slot.secondaryEffect()
                .map(s -> s.effect().getRootFamily() == SpellCoreEffect.RootFamily.HARM)
                .orElse(false);
    }

    private static boolean isCreepingTombDust(SpellAssembly spell, @Nullable EssenceType fallbackMateria) {
        return spell.flowPart().flow() == SpellFlowModifier.SLOW_HEAVY
                && spell.flowPart().mutationEnabled()
                && spell.flowPart().resolveEffectiveMateria(spell.materiaSpecific(), fallbackMateria) == EssenceType.UNDEAD;
    }

    private static boolean isFriendlySummon(Entity entity, @Nullable LivingEntity caster) {
        return entity instanceof SpellEidolonEntity eid
                && caster != null
                && (eid.isOwnedBy(caster) || eid.isFriendlyTo(caster));
    }

    private static boolean isInsideSixtyDegreeCone(Vec3 origin, Vec3 normDir, double maxRange, LivingEntity candidate) {
        Vec3 to = candidate.getBoundingBox().getCenter().subtract(origin);
        double dist = to.length();
        if (dist <= 1.0E-4D || dist > maxRange + 0.4D) {
            return false;
        }
        return to.scale(1.0D / dist).dot(normDir) >= SCREAMING_SKULL_CONE_HALF_ANGLE_COS;
    }

    // =========================================================================
    // PART 1: FLOW MUTATION — CREEPING TOMB-DUST (SLOW)
    // =========================================================================

    @Override
    public float getFlowBonusAdvantageScore(SpellFlowModifier flow, LivingEntity target) {
        // Section 6.10 Creeping Tomb-Dust: +0.4 Materia Advantage score (+1.4 total vs Frozen)!
        return flow == SpellFlowModifier.SLOW_HEAVY ? 0.4F : 0.0F;
    }

    @Override
    public void onProjectileTickFromFlow(
            ServerLevel level,
            SpellProjectileEntity projectile,
            SpellFlowModifier flow
    ) {
        if (flow != SpellFlowModifier.SLOW_HEAVY) {
            return;
        }
        // Creeping Tomb-Dust: sluggish, heavy creeping fog of grave dust draining an exact 50% movement speed along its wake!
        level.sendParticles(ParticleTypes.ASH, projectile.getX(), projectile.getY(), projectile.getZ(),
                6, 0.34D, 0.25D, 0.34D, 0.010D);
        level.sendParticles(
                TimedTintableParticleOption.linear(ModParticles.TINTABLE_MIST.get(), CRYPTGUARD_EIDOLON_HEX_COLOR, 30, 1.45F, 0.16F),
                projectile.getX(), projectile.getY(), projectile.getZ(),
                4, 0.32D, 0.24D, 0.32D, 0.008D
        );

        Entity owner = projectile.getOwner();
        LivingEntity livOwner = owner instanceof LivingEntity l ? l : null;
        SpellAssembly activeSpell = resolveActiveCasterSpell(livOwner);
        if (activeSpell != null && activeSpell.prefix().enforcesZeroEntityHarm()) {
            return;
        }
        boolean wardSafe = activeSpell == null || activeSpell.hasWardFriendlyFireSafeguard();

        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, projectile.getBoundingBox().inflate(2.25D), LivingEntity::isAlive)) {
            if (e == owner || isFriendlySummon(e, livOwner)) continue;
            if (livOwner != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(e, livOwner, wardSafe)) {
                continue;
            }
            // Exact -50% movement speed drain via Attributes.MOVEMENT_SPEED ONLY (never compounding Slowness II)!
            SpellCombatReactionEngine.applyTimedMovementSpeedSap(e, level, 0.50D, 60L);
        }
    }

    @Override
    public void onProjectileImpactOrExpireFromFlow(
            ServerLevel level,
            SpellProjectileEntity projectile,
            @Nullable LivingEntity caster,
            Vec3 impactPos,
            SpellAssembly spell,
            SubSpellSlot slot
    ) {
        if (spell.flowPart().flow() != SpellFlowModifier.SLOW_HEAVY) {
            return;
        }
        final boolean zeroHarm = spell.prefix().enforcesZeroEntityHarm();
        final boolean wardSafe = spell.hasWardFriendlyFireSafeguard();

        // Lingering 3.0s (60t) 2.8m Creeping Tomb-Dust grave-fog pocket at impact/expiry draining an exact 50% speed!
        SpellLingeringZoneManager.registerZone(level, new SpellLingeringZoneManager.ActiveSpellZone(
                caster, impactPos, 2.8D, 60, level.getGameTime(), spell, slot, EssenceType.UNDEAD, 1.0F,
                (srv, zone, elapsed) -> {
                    if (elapsed > zone.maxDurationTicks) return false;
                    if (elapsed % 6 == 0) {
                        srv.sendParticles(
                                TimedTintableParticleOption.linear(ModParticles.TINTABLE_MIST.get(), CRYPTGUARD_EIDOLON_HEX_COLOR, 26, 1.40F, 0.14F),
                                zone.center.x, zone.center.y + 0.35D, zone.center.z,
                                6, 1.15D, 0.30D, 1.15D, 0.01D
                        );
                        srv.sendParticles(ParticleTypes.ASH, zone.center.x, zone.center.y + 0.45D, zone.center.z,
                                6, 1.10D, 0.30D, 1.10D, 0.01D);
                    }
                    if (!zeroHarm && elapsed % 10 == 0) {
                        LivingEntity owner = zone.resolveCaster(srv);
                        double rSq = zone.radius * zone.radius;
                        AABB fogBox = new AABB(
                                zone.center.x - zone.radius, zone.center.y - 1.2D, zone.center.z - zone.radius,
                                zone.center.x + zone.radius, zone.center.y + 2.2D, zone.center.z + zone.radius
                        );
                        for (LivingEntity v : srv.getEntitiesOfClass(LivingEntity.class, fogBox, LivingEntity::isAlive)) {
                            if (v == owner || isFriendlySummon(v, owner)) continue;
                            double dx = v.getX() - zone.center.x;
                            double dz = v.getZ() - zone.center.z;
                            if ((dx * dx + dz * dz) > rSq) continue;
                            if (owner != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(v, owner, wardSafe)) {
                                continue;
                            }
                            // Exact -50% movement speed drain via Attributes.MOVEMENT_SPEED ONLY!
                            SpellCombatReactionEngine.applyTimedMovementSpeedSap(v, srv, 0.50D, 45L);
                        }
                    }
                    return true;
                }
        ));
    }

    // =========================================================================
    // FORM MUTATION 1 — NECROTIC BONE-SHARD / SKULL MISSILE (PROJECTILE)
    // =========================================================================

    @Override
    public void onProjectileTickFromForm(
            ServerLevel level,
            SpellProjectileEntity projectile,
            SubSpellSlot slot
    ) {
        level.sendParticles(ParticleTypes.SOUL, projectile.getX(), projectile.getY(), projectile.getZ(),
                1, 0.05D, 0.05D, 0.05D, 0.01D);
        if (projectile.tickCount % 2 == 0) {
            level.sendParticles(
                    TimedTintableParticleOption.linear(ModParticles.TINTABLE_WISP.get(), NECROTIC_SOUL_HEX_COLOR, 20, 0.75F, 0.06F),
                    projectile.getX(), projectile.getY(), projectile.getZ(),
                    1, 0.06D, 0.06D, 0.06D, 0.01D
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
        Vec3 hitPos = hitEntity.getBoundingBox().getCenter();
        Vec3 normal = projectile.getDeltaMovement().lengthSqr() > 1.0E-4D
                ? projectile.getDeltaMovement().normalize()
                : new Vec3(0.0D, 1.0D, 0.0D);
        LivingEntity directLiv = hitEntity instanceof LivingEntity l ? l : null;
        detonateBoneShardSkullShatter(level, caster, hitPos, normal, directLiv, spell, slot);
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
        Vec3 normal = Vec3.atLowerCornerOf(blockHit.getDirection().getUnitVec3i());
        detonateBoneShardSkullShatter(level, caster, blockHit.getLocation(), normal, null, spell, slot);
    }

    @Override
    public void onProjectileExpiredFromForm(
            ServerLevel level,
            SpellProjectileEntity projectile,
            @Nullable LivingEntity caster,
            SpellAssembly spell,
            SubSpellSlot slot
    ) {
        detonateBoneShardSkullShatter(level, caster, projectile.position(), new Vec3(0.0D, 1.0D, 0.0D), null, spell, slot);
    }

    private static void detonateBoneShardSkullShatter(
            ServerLevel level,
            @Nullable LivingEntity caster,
            Vec3 center,
            Vec3 impactNormal,
            @Nullable LivingEntity directHit,
            SpellAssembly spell,
            SubSpellSlot slot
    ) {
        int tier = spell.getEffectiveTier();
        boolean tombDust = isCreepingTombDust(spell, EssenceType.UNDEAD);
        boolean hasHarm = slotExecutesHarmVerb(slot);
        boolean wardSafe = spell.hasWardFriendlyFireSafeguard();
        float flawPot = spell.flawProfile().getPotencyMultiplier();

        // Lingering 54-tick 3D exploding cursed skull + 10 flying bleached bone shrapnel splinters & #5EE088 ring!
        SpellWorldVfxManager.broadcast(
                level, SpellVfxEventPayload.VFX_PROJECTILE_IMPACT,
                center, impactNormal, EssenceType.UNDEAD, null,
                1.65F, VFX_SKULL_SHATTER_TICKS, tier
        );
        level.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()),
                center.x, center.y, center.z, 24, 0.48D, 0.40D, 0.48D, 0.14D
        );
        level.sendParticles(ParticleTypes.SOUL, center.x, center.y + 0.15D, center.z,
                10, 0.35D, 0.35D, 0.35D, 0.05D);
        level.playSound(null, BlockPos.containing(center), SoundEvents.SKELETON_HURT, SoundSource.PLAYERS, 0.90F, 0.82F);
        level.playSound(null, BlockPos.containing(center), SoundEvents.BONE_BLOCK_BREAK, SoundSource.PLAYERS, 0.88F, 0.92F);

        if (spell.prefix().enforcesZeroEntityHarm()) {
            return;
        }

        // 1. Direct struck target impact + Wither I for 4.0s (80t)
        if (directHit != null && directHit.isAlive()
                && !isFriendlySummon(directHit, caster)
                && (caster == null || !SpellCombatReactionEngine.isProtectedFromOffensiveSpell(directHit, caster, wardSafe))) {
            directHit.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
            if (!hasHarm) {
                float baseShardDmg = Math.max(3.4F, MateriaStageTable.getBaseCombatDamageHp(tier) * 0.75F) * flawPot;
                SpellCombatReactionEngine.hurtWithUndeadMateriaAdvantage(
                        level, directHit, caster, baseShardDmg, tombDust, false, false, true
                );
            }
        }

        // 2. Circular 3.0m bone-shrapnel burst splintering into surrounding enemies!
        double shrapnelRad = 3.0D;
        double shrapnelRadSq = shrapnelRad * shrapnelRad;
        float shrapnelBase = Math.max(2.2F + tier * 0.85F, MateriaStageTable.getBaseCombatDamageHp(tier) * 0.36F) * flawPot;
        AABB shrapnelBox = new AABB(
                center.x - shrapnelRad, center.y - 2.2D, center.z - shrapnelRad,
                center.x + shrapnelRad, center.y + 2.5D, center.z + shrapnelRad
        );
        for (LivingEntity adj : level.getEntitiesOfClass(LivingEntity.class, shrapnelBox, LivingEntity::isAlive)) {
            if (adj == caster || adj == directHit || isFriendlySummon(adj, caster)) continue;
            double dx = adj.getX() - center.x;
            double dz = adj.getZ() - center.z;
            double distSq = dx * dx + dz * dz;
            if (distSq > shrapnelRadSq) continue;
            if (caster != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(adj, caster, wardSafe)) {
                continue;
            }
            double dist = Math.sqrt(distSq);
            float falloff = (float) Mth.clamp(1.0D - (dist / shrapnelRad) * 0.67D, 0.33D, 1.0D);
            adj.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
            SpellCombatReactionEngine.hurtWithUndeadMateriaAdvantage(
                    level, adj, caster, shrapnelBase * falloff, tombDust, false, false, true
            );
        }
    }

    // =========================================================================
    // FORM MUTATION 2 — SIPHON LIFE / NECROTIC DRAIN (BEAM)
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
        // Section 6.10 Siphon Life / Necrotic Drain:
        // Sustained dark shadowy tether wrapped in 3D vertebrae rings (rigid ray or flexible 45° locking tether)
        // that drains the victim's life force, inflicting 3.0s Wither I, dealing Undead Materia damage, and
        // siphoning 25% of actual > 0 damage dealt back into BOTH caster health AND Orbis Cell Undead Materia fuel!
        int tier = spell.getEffectiveTier();
        boolean tombDust = isCreepingTombDust(spell, fallbackMateria);
        boolean hasHarm = slotExecutesHarmVerb(slot);
        boolean wardSafe = spell.hasWardFriendlyFireSafeguard();
        boolean zeroHarm = spell.prefix().enforcesZeroEntityHarm();
        float flawPot = spell.flawProfile().getPotencyMultiplier();
        float baseBeamDmg = MateriaStageTable.getBaseCombatDamageHp(tier) * Math.max(0.35F, apparatusPotency) * flawPot;

        Vec3 normDir = direction.lengthSqr() > 1.0E-4D ? direction.normalize() : caster.getLookAngle().normalize();
        Vec3 muzzle = caster.getEyePosition().subtract(0.0D, 0.18D, 0.0D).add(normDir.scale(0.35D));
        Vec3 beamEnd = blockHit.getType() == HitResult.Type.BLOCK
                ? blockHit.getLocation()
                : muzzle.add(normDir.scale(maxReach));

        Set<UUID> directRaycastIds = new HashSet<>();
        for (LivingEntity direct : hitEntities) {
            if (direct != null) {
                directRaycastIds.add(direct.getUUID());
            }
        }

        // Flexible 45° locking tether support (Section 4.2): stays latched onto target while strafing!
        List<LivingEntity> targets = new ArrayList<>(hitEntities);
        if (targets.isEmpty() && !zeroHarm) {
            double coneHalfSpan = Math.max(1.30D, maxReach * 0.75D);
            AABB corridor = new AABB(muzzle, beamEnd).inflate(coneHalfSpan);
            LivingEntity bestFallback = null;
            double bestScore = Double.MAX_VALUE;
            for (LivingEntity cand : level.getEntitiesOfClass(LivingEntity.class, corridor, LivingEntity::isAlive)) {
                if (cand == caster || isFriendlySummon(cand, caster)) continue;
                if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(cand, caster, wardSafe)) {
                    continue;
                }
                Vec3 toCand = cand.getBoundingBox().getCenter().subtract(muzzle);
                double len = toCand.length();
                if (len <= maxReach + 0.5D && len > 1.0E-4D
                        && toCand.scale(1.0D / len).dot(normDir) >= 0.707D
                        && caster.hasLineOfSight(cand)) {
                    double rayDist = distanceToRaySegment(cand.getBoundingBox().getCenter(), muzzle, normDir, maxReach);
                    if (rayDist < bestScore) {
                        bestScore = rayDist;
                        bestFallback = cand;
                    }
                }
            }
            if (bestFallback != null) {
                targets.add(bestFallback);
            }
        }

        Vec3 visualEnd = !targets.isEmpty()
                ? targets.getFirst().getBoundingBox().getCenter()
                : beamEnd;

        SpellWorldVfxManager.broadcast(
                level, SpellVfxEventPayload.VFX_BEAM,
                muzzle, visualEnd, EssenceType.UNDEAD, null,
                0.28F + tier * 0.02F, VFX_SIPHON_BEAM_TICKS, tier
        );

        if (zeroHarm) {
            return;
        }

        Set<UUID> seen = new HashSet<>();
        boolean drainedAny = false;
        for (LivingEntity hit : targets) {
            if (!hit.isAlive() || !seen.add(hit.getUUID())) continue;
            if (isFriendlySummon(hit, caster)
                    || SpellCombatReactionEngine.isProtectedFromOffensiveSpell(hit, caster, wardSafe)) {
                continue;
            }
            drainedAny = true;
            boolean inDirectRaycast = directRaycastIds.contains(hit.getUUID());

            // 3.0s (60t) Wither I on tethered victims
            hit.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));

            // Stream glowing #5EE088 soul orbs along the tether from the victim straight back into the caster!
            Vec3 fromVictim = hit.getBoundingBox().getCenter();
            Vec3 toCaster = caster.getBoundingBox().getCenter();
            Vec3 span = toCaster.subtract(fromVictim);
            Vec3 flowVel = span.lengthSqr() > 1.0E-4D ? span.normalize().scale(0.18D) : Vec3.ZERO;
            for (int i = 1; i <= 4; i++) {
                Vec3 pt = fromVictim.lerp(toCaster, i * 0.22D);
                level.sendParticles(
                        TimedTintableParticleOption.linear(ModParticles.TINTABLE_WISP.get(), NECROTIC_SOUL_HEX_COLOR, 20, 0.86F, 0.06F),
                        pt.x, pt.y, pt.z, 1, 0.05D, 0.05D, 0.05D, 0.01D
                );
            }
            level.sendParticles(ParticleTypes.SOUL, fromVictim.x + flowVel.x, fromVictim.y + flowVel.y, fromVictim.z + flowVel.z,
                    2, 0.12D, 0.15D, 0.12D, 0.02D);

            // When caught by the wider 45° tether fallback (!inDirectRaycast), deliver the slotted sub-spell!
            // If Harm is slotted, applyElementalHarm executes with undeadBeamSiphon = true (25% HP + fuel on > 0 actual damage).
            if (!inDirectRaycast) {
                SpellExecutionEngine.deliverSubSpellOnEntity(
                        level, caster, hit, normDir, spell, slot, fallbackMateria, apparatusPotency
                );
            }

            // Standalone Undead beam hit & 25% HP + Orbis Cell fuel siphon when Harm is not slotted!
            if (!hasHarm && hit.isAlive()) {
                float prePool = hit.getHealth() + hit.getAbsorptionAmount();
                float preWard = EntityHelper.getPersistentData(hit).getFloat("SpellWardHp").orElse(0.0F);
                float rawDealt = SpellCombatReactionEngine.hurtWithUndeadMateriaAdvantage(
                        level, hit, caster, Math.max(2.0F, baseBeamDmg * 0.70F), tombDust, false, false
                );
                float actualDealt = 0.0F;
                if (rawDealt > 0.0F) {
                    float postPool = hit.isAlive() ? (hit.getHealth() + hit.getAbsorptionAmount()) : 0.0F;
                    float postWard = EntityHelper.getPersistentData(hit).getFloat("SpellWardHp").orElse(0.0F);
                    actualDealt = Math.max(0.0F, (prePool - postPool) + Math.max(0.0F, preWard - postWard));
                }
                if (actualDealt > 0.0F && caster.isAlive()) {
                    float siphonHeal = actualDealt * 0.25F;
                    SpellCombatReactionEngine.notifyMagicalHeal(caster, siphonHeal);
                    caster.heal(siphonHeal);
                    if (caster instanceof Player player) {
                        float dmgRatio = Math.clamp(
                                actualDealt / Math.max(1.0F, MateriaStageTable.getBaseCombatDamageHp(tier)),
                                0.05F, 2.50F
                        );
                        long fuelRestore = Math.max(1L, Math.round(MateriaStageTable.getBaseMfumCastCost(tier) * 0.25F * dmgRatio));
                        SpellFuelService.restorePlayerMateriaFuel(player, EssenceType.UNDEAD, fuelRestore);
                    }
                }
            }
        }
        if (drainedAny) {
            level.playSound(null, caster.blockPosition(), SoundEvents.WITHER_AMBIENT, SoundSource.PLAYERS, 0.42F, 1.45F);
        }
    }

    // =========================================================================
    // FORM MUTATION 3 — CORPSE EXPLOSION / BONE NOVA (RADIAL BURST)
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
        // Section 6.10 Corpse Explosion / Bone Nova:
        // Violent circular 360-degree eruption of 18 jagged curved 3D ribcage spikes in a 6-block+ radius
        // (6.0m at Tiers 1-2 scaling up to 17.0m at Tier 10), dealing Undead Materia damage,
        // inflicting Wither II for 4.0s (80t), and knocking enemies backward!
        double effRadius = Math.max(6.0D, radius);
        double effRadiusSq = effRadius * effRadius;
        int tier = spell.getEffectiveTier();
        boolean tombDust = isCreepingTombDust(spell, fallbackMateria);
        boolean hasHarm = slotExecutesHarmVerb(slot);
        boolean wardSafe = spell.hasWardFriendlyFireSafeguard();
        float flawPot = spell.flawProfile().getPotencyMultiplier();
        float baseNovaDmg = MateriaStageTable.getBaseCombatDamageHp(tier) * Math.max(0.40F, apparatusPotency) * 0.78F * flawPot;

        // Lingering 64-tick (3.2s) 3D eruption of 18 curved bleached ribcage spikes & #5EE088 necrotic shock-rings!
        SpellWorldVfxManager.broadcast(
                level, SpellVfxEventPayload.VFX_RADIAL_NOVA,
                center, new Vec3(0.0D, 1.0D, 0.0D),
                EssenceType.UNDEAD, null, (float) effRadius, VFX_BONE_NOVA_TICKS, tier
        );

        if (!spell.prefix().enforcesZeroEntityHarm()) {
            AABB box = new AABB(
                    center.x - effRadius, center.y - 2.2D, center.z - effRadius,
                    center.x + effRadius, center.y + 3.2D, center.z + effRadius
            );
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive)) {
                if (entity == caster || isFriendlySummon(entity, caster)) continue;
                double dx = entity.getX() - center.x;
                double dz = entity.getZ() - center.z;
                double distSq = dx * dx + dz * dz;
                if (distSq > effRadiusSq) continue;
                if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(entity, caster, wardSafe)) {
                    continue;
                }

                double dist = Math.sqrt(distSq);
                float falloff = (float) Mth.clamp(1.0D - (dist / Math.max(1.0D, effRadius)) * 0.67D, 0.33D, 1.0D);
                entity.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));

                if (!hasHarm) {
                    SpellCombatReactionEngine.hurtWithUndeadMateriaAdvantage(
                            level, entity, caster, Math.max(3.0F, baseNovaDmg * falloff), tombDust, false, false, true
                    );
                } else if (dist > radius) {
                    SpellExecutionEngine.deliverSubSpellOnEntity(
                            level, caster, entity, direction, spell, slot, fallbackMateria, apparatusPotency * falloff
                    );
                }

                if (!SpellCombatReactionEngine.isBossEntity(level, entity)) {
                    Vec3 delta = entity.position().subtract(center);
                    Vec3 horiz = new Vec3(delta.x, 0.0D, delta.z);
                    Vec3 push = horiz.lengthSqr() > 1.0E-4D ? horiz.normalize() : new Vec3(1.0D, 0.0D, 0.0D);
                    SpellExecutionEngine.applySyncedMotion(entity, new Vec3(push.x * 1.25D, 0.42D, push.z * 1.25D));
                } else if (!hasHarm) {
                    // Section 5.2 Boss Kinetic Compensation!
                    SpellCombatReactionEngine.hurtWithUndeadMateriaAdvantage(
                            level, entity, caster, (2.2F + tier * 0.75F) * falloff, tombDust, false, false, true
                    );
                }
            }
        }

        level.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()),
                center.x, center.y + 0.45D, center.z, 38, 1.85D, 0.55D, 1.85D, 0.14D
        );
        level.sendParticles(ParticleTypes.SOUL, center.x, center.y + 0.55D, center.z,
                20, 1.65D, 0.50D, 1.65D, 0.05D);
        level.playSound(null, BlockPos.containing(center), SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 0.85F, 1.15F);
        level.playSound(null, BlockPos.containing(center), SoundEvents.BONE_BLOCK_BREAK, SoundSource.PLAYERS, 1.0F, 0.75F);
    }

    // =========================================================================
    // FORM MUTATION 4 — VAMPIRIC TOUCH (TOUCH / MELEE STRIKE)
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
        // Section 6.10 Vampiric Touch:
        // Melee strike channels necrotic energy (stacking held weapon Materia Advantage & 50% sweeping cleave!),
        // inflicting 3.0s (60t) Wither I and siphoning 30% of damage dealt directly into caster HP
        // (+1 hunger / +1.5 saturation overflow when already at full HP)!
        int tier = spell.getEffectiveTier();
        Vec3 normDir = direction.lengthSqr() > 1.0E-4D ? direction.normalize() : caster.getLookAngle().normalize();
        double reach = Math.max(2.6D, SpellDeliveryForm.getCombatRadiusBlocks(SpellDeliveryForm.TOUCH_STRIKE, tier));

        // Lingering 52-tick 3D bone-claw necrotic crescent slash!
        SpellWorldVfxManager.broadcast(
                level, SpellVfxEventPayload.VFX_CRESCENT_SLASH,
                caster.getEyePosition().subtract(0.0D, 0.25D, 0.0D), normDir,
                EssenceType.UNDEAD, null, (float) reach, VFX_VAMPIRIC_SLASH_TICKS, tier
        );

        if (hitEntities.isEmpty() || spell.prefix().enforcesZeroEntityHarm()) {
            return;
        }

        boolean tombDust = isCreepingTombDust(spell, fallbackMateria);
        boolean alreadySiphonedViaHarm = slotExecutesHarmVerb(slot);
        boolean wardSafe = spell.hasWardFriendlyFireSafeguard();
        float flawPot = spell.flawProfile().getPotencyMultiplier();
        float baseTouchDmg = MateriaStageTable.getBaseCombatDamageHp(tier) * Math.max(0.45F, apparatusPotency) * flawPot;
        boolean alreadyFullHp = caster.getHealth() >= caster.getMaxHealth() - 0.1F;
        boolean landed = false;
        boolean dealtAnyHarm = false;
        float totalHeal = 0.0F;

        Set<UUID> seen = new HashSet<>();
        int strikeIdx = 0;
        for (LivingEntity hit : hitEntities) {
            if (hit == null || !hit.isAlive() || hit == caster || !seen.add(hit.getUUID())) {
                continue;
            }
            if (isFriendlySummon(hit, caster)
                    || SpellCombatReactionEngine.isProtectedFromOffensiveSpell(hit, caster, wardSafe)) {
                continue;
            }
            float cleaveScale = (strikeIdx++ == 0) ? 1.0F : 0.50F;
            hit.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
            landed = true;

            if (!alreadySiphonedViaHarm) {
                float prePool = hit.getHealth() + hit.getAbsorptionAmount();
                float preWard = EntityHelper.getPersistentData(hit).getFloat("SpellWardHp").orElse(0.0F);
                float rawDealt = SpellCombatReactionEngine.hurtWithUndeadMateriaAdvantage(
                        level, hit, caster, Math.max(2.5F, baseTouchDmg * 0.75F) * cleaveScale, tombDust, true, false
                );
                if (rawDealt > 0.0F) {
                    float postPool = hit.isAlive() ? (hit.getHealth() + hit.getAbsorptionAmount()) : 0.0F;
                    float postWard = EntityHelper.getPersistentData(hit).getFloat("SpellWardHp").orElse(0.0F);
                    float actualDealt = Math.max(0.0F, (prePool - postPool) + Math.max(0.0F, preWard - postWard));
                    if (actualDealt > 0.0F) {
                        totalHeal += actualDealt * 0.30F;
                        dealtAnyHarm = true;
                    }
                }
            } else if (!hit.isInvulnerable()) {
                dealtAnyHarm = true;
            }
        }

        if (totalHeal > 0.0F && caster.isAlive()) {
            SpellCombatReactionEngine.notifyMagicalHeal(caster, totalHeal);
            caster.heal(totalHeal);
        }
        if (alreadyFullHp && dealtAnyHarm && caster instanceof Player player && caster.isAlive()) {
            FoodData fd = player.getFoodData();
            int nextFood = Math.min(20, fd.getFoodLevel() + 1);
            fd.setFoodLevel(nextFood);
            fd.setSaturation(Math.min((float) nextFood, fd.getSaturationLevel() + 1.5F));
        }

        if (landed) {
            level.sendParticles(
                    TimedTintableParticleOption.linear(ModParticles.TINTABLE_WISP.get(), NECROTIC_SOUL_HEX_COLOR, 24, 0.92F, 0.08F),
                    caster.getX(), caster.getY(0.85D), caster.getZ(), 9, 0.32D, 0.32D, 0.32D, 0.03D
            );
            level.sendParticles(ParticleTypes.HEART, caster.getX(), caster.getY(1.05D), caster.getZ(),
                    3, 0.25D, 0.25D, 0.25D, 0.02D);
            level.playSound(null, caster.blockPosition(), SoundEvents.WITHER_HURT, SoundSource.PLAYERS, 0.55F, 1.30F);
        }
    }

    // =========================================================================
    // FORM MUTATION 5 — NECROTIC SHROUD (AURA / SELF)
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
        // Section 6.10 Necrotic Shroud:
        // Registers defense as Undead (+1 vs Frozen -> 50% damage, -1 vs Radiant -> 150% damage),
        // causes passive and hostile vanilla Undead mobs to treat the caster as friendly every tick,
        // and steadily drains 1 HP/s from all living hostile creatures within 3 blocks!
        int tier = spell.getEffectiveTier();
        int dur = 240 + tier * 40;
        long now = level.getGameTime();
        CompoundTag data = EntityHelper.getPersistentData(caster);
        data.putLong(SpellLingeringZoneManager.TAG_UNDEAD_SHROUD_UNTIL, now + dur);
        data.putInt("SpellWardTier", tier);

        // Immediately calm unprovoked nearby Undead mobs on activation!
        for (Mob mob : level.getEntitiesOfClass(Mob.class, caster.getBoundingBox().inflate(20.0D), LivingEntity::isAlive)) {
            if (!mob.getType().is(EntityTypeTags.UNDEAD)) continue;
            if (mob.getLastHurtByMob() == caster || caster.getLastHurtMob() == mob) continue;
            if (mob instanceof NeutralMob neutral) {
                neutral.stopBeingAngry();
                neutral.setPersistentAngerTarget(null);
            }
            mob.setTarget(null);
            mob.setAggressive(false);
            mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
            mob.getBrain().eraseMemory(MemoryModuleType.ANGRY_AT);
        }

        SpellCombatReactionEngine.syncEntityBarrierState(level, caster, 0.75F, null);
        SpellWorldVfxManager.broadcast(
                level, SpellVfxEventPayload.VFX_ARCANE_SEAL,
                caster.position().add(0.0D, 0.04D, 0.0D), new Vec3(0.0D, 1.0D, 0.0D),
                EssenceType.UNDEAD, null, 3.0F, 54, tier
        );
        level.sendParticles(ParticleTypes.SOUL, caster.getX(), caster.getY(0.8D), caster.getZ(),
                18, 0.55D, 0.55D, 0.55D, 0.03D);
        level.sendParticles(
                TimedTintableParticleOption.linear(ModParticles.TINTABLE_WISP.get(), NECROTIC_SOUL_HEX_COLOR, 30, 1.05F, 0.10F),
                caster.getX(), caster.getY(0.85D), caster.getZ(), 12, 0.65D, 0.50D, 0.65D, 0.02D
        );
        level.playSound(null, caster.blockPosition(), SoundEvents.WITHER_AMBIENT, SoundSource.PLAYERS, 0.65F, 0.85F);
    }

    // =========================================================================
    // FORM MUTATION 6 — CORPSE BLOOM MINE (GLYPH / TRAP)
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
        // Section 4.6 & 6.10 Corpse Bloom Mine:
        // - Truly invisible and silent floor trap on plant (1.0s arming delay, 10m or Tier 5+ indefinite lifetime,
        //   50% Sneak-Right-Click disarm refund via .markDisarmableGlyph())
        // - Supports both Single-Use Detonator (100%) and Repeating Glyphic Sentry (3 pulses @ 60%, 2s re-arm)
        // - Triggers a violent 3D skull explosion inflicting Wither II and converting slain mobs' organic drops
        //   directly into 3-5 Bone Meal strictly on direct mine kills!
        int tier = spell.getEffectiveTier();
        int maxWaitTicks = tier >= 5 ? Integer.MAX_VALUE : 12_000;
        BlockPos surfaceBlock = findGroundSurfaceNear(level, BlockPos.containing(glyphCenter));
        Vec3 snappedCenter = new Vec3(glyphCenter.x, surfaceBlock.getY() + 1.02D, glyphCenter.z);
        double padRad = Math.max(2.6D, radius);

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
        double trigRad = 2.2D;
        double trigRadSq = trigRad * trigRad;

        // Completely invisible and silent when planted!
        SpellLingeringZoneManager.registerZone(level, new SpellLingeringZoneManager.ActiveSpellZone(
                caster, snappedCenter, padRad, maxWaitTicks, level.getGameTime(), spell, slot, fallbackMateria, apparatusPotency,
                (srv, zone, elapsed) -> {
                    if (elapsed > zone.maxDurationTicks) return false;
                    if (elapsed < 20) return true; // 1.0s arming delay

                    LivingEntity owner = zone.resolveCaster(srv);
                    long now = srv.getGameTime();
                    if (repeatingSentry && now < cooldownUntilTick[0]) {
                        return true;
                    }

                    boolean safeWard = zone.spell != null && zone.spell.hasWardFriendlyFireSafeguard();
                    boolean zeroHarm = zone.spell != null && zone.spell.prefix().enforcesZeroEntityHarm();

                    AABB triggerBox = new AABB(
                            zone.center.x - trigRad, zone.center.y - 1.0D, zone.center.z - trigRad,
                            zone.center.x + trigRad, zone.center.y + 2.3D, zone.center.z + trigRad
                    );
                    List<LivingEntity> stepped = srv.getEntitiesOfClass(LivingEntity.class, triggerBox, e -> {
                        if (!e.isAlive() || e == owner) return false;
                        if (isFriendlySummon(e, owner)) return false;
                        if (owner != null && e.isAlliedTo(owner)) return false;
                        if (owner != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(e, owner, safeWard)) {
                            return false;
                        }
                        double dx = e.getX() - zone.center.x;
                        double dz = e.getZ() - zone.center.z;
                        return (dx * dx + dz * dz) <= trigRadSq;
                    });
                    if (stepped.isEmpty()) return true;

                    float pulseScale = repeatingSentry ? 0.60F : 1.0F;
                    double blastRad = Math.max(4.0D, zone.radius + 1.2D);
                    double blastRadSq = blastRad * blastRad;
                    AABB blastBox = new AABB(
                            zone.center.x - blastRad, zone.center.y - 1.5D, zone.center.z - blastRad,
                            zone.center.x + blastRad, zone.center.y + 3.2D, zone.center.z + blastRad
                    );
                    long immediateKillWindow = now + 2L;
                    boolean hasHarm = slotExecutesHarmVerb(zone.slot);
                    boolean tombDust = zone.spell != null && isCreepingTombDust(zone.spell, zone.fallbackMateria);
                    float flawPot = zone.spell != null ? zone.spell.flawProfile().getPotencyMultiplier() : 1.0F;
                    float baseMineDmg = Math.max(4.8F + tier * 1.40F,
                            MateriaStageTable.getBaseCombatDamageHp(tier) * Math.max(0.50F, zone.apparatusPotency)) * flawPot * pulseScale;

                    // Violent 60-tick 3D skull & ribcage explosion!
                    SpellWorldVfxManager.broadcast(
                            srv, SpellVfxEventPayload.VFX_RADIAL_NOVA,
                            zone.center, new Vec3(0.0D, 1.0D, 0.0D),
                            EssenceType.UNDEAD, null, (float) blastRad, VFX_CORPSE_MINE_TICKS, tier
                    );
                    SpellWorldVfxManager.broadcast(
                            srv, SpellVfxEventPayload.VFX_PROJECTILE_IMPACT,
                            zone.center.add(0.0D, 0.55D, 0.0D), new Vec3(0.0D, 1.0D, 0.0D),
                            EssenceType.UNDEAD, null, 2.35F, VFX_CORPSE_MINE_TICKS, tier
                    );
                    srv.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, zone.center.x, zone.center.y + 0.6D, zone.center.z,
                            30, 0.95D, 0.55D, 0.95D, 0.07D);
                    srv.sendParticles(
                            new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()),
                            zone.center.x, zone.center.y + 0.5D, zone.center.z, 36, 1.0D, 0.5D, 1.0D, 0.15D
                    );
                    srv.playSound(null, BlockPos.containing(zone.center), SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 0.95F, 0.95F);
                    srv.playSound(null, BlockPos.containing(zone.center), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.72F, 1.25F);

                    for (LivingEntity v : srv.getEntitiesOfClass(LivingEntity.class, blastBox, LivingEntity::isAlive)) {
                        if (v == owner || isFriendlySummon(v, owner)) continue;
                        double dx = v.getX() - zone.center.x;
                        double dz = v.getZ() - zone.center.z;
                        if ((dx * dx + dz * dz) > blastRadSq) continue;
                        if (owner != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(v, owner, safeWard)) {
                            continue;
                        }

                        CompoundTag vData = EntityHelper.getPersistentData(v);
                        if (!zeroHarm) {
                            // Stamp strictly for immediate detonation resolution; SpellCombatReactionEngine replaces
                            // slain mobs' organic drops with 3-5 Bone Meal once on direct mine kills!
                            vData.putLong(SpellLingeringZoneManager.TAG_CORPSE_BLOOM_BONEMEAL_UNTIL, immediateKillWindow);
                            v.addEffect(new MobEffectInstance(MobEffects.WITHER, (int) (90 * pulseScale), 1));
                        }

                        if (zone.spell != null && zone.slot != null) {
                            SpellExecutionEngine.deliverSubSpellOnEntity(
                                    srv, owner, v, new Vec3(0.0D, 1.0D, 0.0D),
                                    zone.spell, zone.slot, zone.fallbackMateria, zone.apparatusPotency * pulseScale
                            );
                        }
                        if (!zeroHarm && !hasHarm && v.isAlive()) {
                            SpellCombatReactionEngine.hurtWithUndeadMateriaAdvantage(
                                    srv, v, owner, baseMineDmg, tombDust, false, false, true
                            );
                        }
                        if (v.isAlive() && !v.isDeadOrDying()) {
                            vData.remove(SpellLingeringZoneManager.TAG_CORPSE_BLOOM_BONEMEAL_UNTIL);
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
    // FORM MUTATION 7 — SCREAMING SKULL SWARM (CONE / SPRAY)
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
        // Section 6.10 Screaming Skull Swarm (Haunting Banshee Wave):
        // Blasts an exact 60° conical spray of 14 screaming 3D ethereal skulls in front of the caster;
        // deals Undead Materia damage, pushes foes back, and panics both non-boss Mobs and PvP Players for 2.0s (40t)!
        int tier = spell.getEffectiveTier();
        Vec3 normDir = direction.lengthSqr() > 1.0E-4D ? direction.normalize() : caster.getLookAngle().normalize();
        double effRange = Math.max(8.0D, coneRange);
        Vec3 origin = caster.getEyePosition().subtract(0.0D, 0.20D, 0.0D);

        // Lingering 56-tick 3D wave of 14 screaming skulls & #5EE088 banshee sonic shock-rings!
        SpellWorldVfxManager.broadcast(
                level, SpellVfxEventPayload.VFX_VORTEX_CONE,
                origin, normDir, EssenceType.UNDEAD, null,
                (float) effRange, VFX_BANSHEE_CONE_TICKS, tier
        );
        level.playSound(null, caster.blockPosition(), SoundEvents.GHAST_SCREAM, SoundSource.PLAYERS, 0.72F, 1.35F);
        level.playSound(null, caster.blockPosition(), SoundEvents.WITHER_AMBIENT, SoundSource.PLAYERS, 0.55F, 1.55F);

        if (spell.prefix().enforcesZeroEntityHarm()) {
            return;
        }

        boolean tombDust = isCreepingTombDust(spell, fallbackMateria);
        boolean hasHarm = slotExecutesHarmVerb(slot);
        boolean wardSafe = spell.hasWardFriendlyFireSafeguard();
        float flawPot = spell.flawProfile().getPotencyMultiplier();
        float baseConeDmg = MateriaStageTable.getBaseCombatDamageHp(tier) * Math.max(0.40F, apparatusPotency) * 0.75F * flawPot;

        Set<UUID> seen = new HashSet<>();
        List<LivingEntity> candidates = new ArrayList<>();
        for (LivingEntity hit : hitTargets) {
            if (hit != null && hit.isAlive() && hit != caster && isInsideSixtyDegreeCone(origin, normDir, effRange, hit)) {
                candidates.add(hit);
            }
        }
        AABB coneBox = caster.getBoundingBox().expandTowards(normDir.scale(effRange)).inflate(effRange * 0.55D);
        for (LivingEntity cand : level.getEntitiesOfClass(LivingEntity.class, coneBox, LivingEntity::isAlive)) {
            if (cand == caster) continue;
            if (isInsideSixtyDegreeCone(origin, normDir, effRange, cand)) {
                candidates.add(cand);
            }
        }

        for (LivingEntity hit : candidates) {
            if (!hit.isAlive() || !seen.add(hit.getUUID())) continue;
            if (isFriendlySummon(hit, caster)
                    || SpellCombatReactionEngine.isProtectedFromOffensiveSpell(hit, caster, wardSafe)) {
                continue;
            }
            if (!hasHarm) {
                SpellCombatReactionEngine.hurtWithUndeadMateriaAdvantage(
                        level, hit, caster, Math.max(2.5F, baseConeDmg), tombDust, false, false, true
                );
            } else if (!hitTargets.contains(hit)) {
                SpellExecutionEngine.deliverSubSpellOnEntity(
                        level, caster, hit, normDir, spell, slot, fallbackMateria, apparatusPotency
                );
            }
            if (!SpellCombatReactionEngine.isBossEntity(level, hit)) {
                SpellExecutionEngine.applySyncedMotion(hit, new Vec3(normDir.x * 1.25D, 0.32D, normDir.z * 1.25D));
                SpellLingeringZoneManager.applyFearFlee(hit, caster.position(), 40);
            }
            level.sendParticles(ParticleTypes.SOUL, hit.getX(), hit.getY(0.95D), hit.getZ(),
                    6, 0.25D, 0.30D, 0.25D, 0.03D);
        }
    }

    // =========================================================================
    // FORM MUTATION 8 — SPECTRAL SOUL SWARM (SKYFALL)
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
        // Section 6.10 Spectral Soul Swarm (Grave Haunt Tempest):
        // Opens a cave-ceiling-adaptive ghostly aerial rift scaling from 6.0s (120t) & 12m area (6.0m radius) at Tier 1
        // up to 13.2s (264t) at Tier 10, where swooping 3D flying spectral skulls and swirling bone shards dive-bomb
        // living enemies, bypass physical shields, and sap target movement speed by an exact 40%!
        int tier = spell.getEffectiveTier();
        int swarmDurationTicks = resolveSpectralSoulSwarmDurationTicks(tier);
        double hauntRad = resolveSpectralSoulSwarmRadius(tier, radius);
        BlockPos surfacePos = findGroundSurfaceNear(level, BlockPos.containing(impactCenter));
        Vec3 anchoredCenter = new Vec3(impactCenter.x, surfacePos.getY() + 1.0D, impactCenter.z);
        double riftClearance = probeOverheadClearance(level, BlockPos.containing(anchoredCenter), 9);

        // Broadcast tier-synced cave-adaptive ghostly aerial rift & swooping 3D spectral skulls & swirling bones!
        SpellWorldVfxManager.broadcast(
                level, SpellVfxEventPayload.VFX_SKYFALL_PILLAR,
                anchoredCenter, new Vec3(0.0D, -1.0D, 0.0D),
                EssenceType.UNDEAD, null, (float) hauntRad, swarmDurationTicks + 12, tier
        );
        level.playSound(null, BlockPos.containing(anchoredCenter), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.55F, 1.55F);

        SpellLingeringZoneManager.registerZone(level, new SpellLingeringZoneManager.ActiveSpellZone(
                caster, anchoredCenter, hauntRad, swarmDurationTicks, level.getGameTime(), spell, slot, fallbackMateria, apparatusPotency,
                (srv, zone, elapsed) -> {
                    if (elapsed > zone.maxDurationTicks) return false;
                    if (elapsed % 5 == 0) {
                        double topY = zone.center.y + Math.max(2.4D, riftClearance - 0.6D);
                        srv.sendParticles(ParticleTypes.SOUL, zone.center.x, topY, zone.center.z,
                                14, zone.radius * 0.52D, 1.1D, zone.radius * 0.52D, 0.04D);
                        srv.sendParticles(
                                TimedTintableParticleOption.linear(ModParticles.TINTABLE_WISP.get(), NECROTIC_SOUL_HEX_COLOR, 26, 1.05F, 0.10F),
                                zone.center.x, topY - 0.6D, zone.center.z,
                                9, zone.radius * 0.48D, 1.0D, zone.radius * 0.48D, 0.02D
                        );
                    }

                    // Swooping spectral skull dive-bomb wave every 15 ticks!
                    if (elapsed % 15 == 0) {
                        LivingEntity owner = zone.resolveCaster(srv);
                        boolean zeroHarm = zone.spell != null && zone.spell.prefix().enforcesZeroEntityHarm();
                        boolean safeWard = zone.spell != null && zone.spell.hasWardFriendlyFireSafeguard();
                        boolean hasHarm = slotExecutesHarmVerb(zone.slot);
                        boolean tombDust = zone.spell != null && isCreepingTombDust(zone.spell, zone.fallbackMateria);
                        float flawPot = zone.spell != null ? zone.spell.flawProfile().getPotencyMultiplier() : 1.0F;
                        float waveDmg = Math.max(2.4F + tier * 0.65F,
                                MateriaStageTable.getBaseCombatDamageHp(tier) * Math.max(0.35F, zone.apparatusPotency) * 0.34F) * flawPot;
                        double rSq = zone.radius * zone.radius;
                        AABB area = new AABB(
                                zone.center.x - zone.radius, zone.center.y - 2.5D, zone.center.z - zone.radius,
                                zone.center.x + zone.radius, zone.center.y + Math.max(5.0D, riftClearance + 0.5D), zone.center.z + zone.radius
                        );
                        boolean struckAny = false;
                        for (LivingEntity v : srv.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && e != owner)) {
                            // Swooping spectral skulls strictly dive-bomb LIVING enemies!
                            if (v.getType().is(EntityTypeTags.UNDEAD)) continue;
                            if (isFriendlySummon(v, owner)) continue;
                            double dx = v.getX() - zone.center.x;
                            double dz = v.getZ() - zone.center.z;
                            double distSq = dx * dx + dz * dz;
                            if (distSq > rSq) continue;
                            if (owner != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(v, owner, safeWard)) {
                                continue;
                            }

                            double dist = Math.sqrt(distSq);
                            float falloff = (float) Mth.clamp(1.0D - (dist / Math.max(1.0D, zone.radius)) * 0.67D, 0.33D, 1.0D);

                            if (!zeroHarm) {
                                // Ignore physical shields!
                                if (v.isBlocking()) {
                                    if (v instanceof Player p) {
                                        ItemStack shield = p.getUseItem();
                                        p.stopUsingItem();
                                        if (!shield.isEmpty()) {
                                            p.getCooldowns().addCooldown(shield, 80);
                                        }
                                    } else {
                                        v.stopUsingItem();
                                    }
                                }

                                // Sap target movement speed by an exact 40% ONLY (never compounding Slowness II)!
                                SpellCombatReactionEngine.applyTimedMovementSpeedSap(v, srv, 0.40D, 50L);
                            }

                            if (zone.spell != null && zone.slot != null) {
                                SpellExecutionEngine.deliverSubSpellOnEntity(
                                        srv, owner, v, new Vec3(0.0D, -1.0D, 0.0D),
                                        zone.spell, zone.slot, zone.fallbackMateria, zone.apparatusPotency * 0.34F * falloff
                                );
                            }
                            if (!zeroHarm && !hasHarm && v.isAlive()) {
                                SpellCombatReactionEngine.hurtWithUndeadMateriaAdvantage(
                                        srv, v, owner, waveDmg * falloff, tombDust, false, true
                                );
                            }
                            if (!zeroHarm) {
                                srv.sendParticles(ParticleTypes.SOUL, v.getX(), v.getY(0.9D), v.getZ(),
                                        5, 0.22D, 0.35D, 0.22D, 0.03D);
                                struckAny = true;
                            }
                        }
                        if (struckAny) {
                            srv.playSound(null, BlockPos.containing(zone.center), SoundEvents.PHANTOM_SWOOP, SoundSource.PLAYERS, 0.68F, 0.85F);
                        }
                    }
                    return true;
                }
        ));
        return true;
    }

    // =========================================================================
    // FORM MUTATION 9 — CRYPTGUARD EIDOLON SUITE (AGENT / SENTRY / DECOY)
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
        tag.putString("SpellEidolonMateria", EssenceType.UNDEAD.name());
        tag.putInt("SpellEidolonTintRGB", CRYPTGUARD_EIDOLON_HEX_COLOR);

        SpellWorldVfxManager.broadcast(
                level, SpellVfxEventPayload.VFX_SUMMON_PILLAR,
                spawnPos, new Vec3(0.0D, 1.0D, 0.0D),
                EssenceType.UNDEAD, null, (float) Math.max(1.80D, radius * 0.60D), VFX_CRYPT_SUMMON_TICKS, tier
        );
        level.sendParticles(ParticleTypes.SOUL, spawnPos.x, spawnPos.y + 0.85D, spawnPos.z,
                24, 0.50D, 0.60D, 0.50D, 0.05D);
        level.sendParticles(
                TimedTintableParticleOption.linear(ModParticles.TINTABLE_WISP.get(), NECROTIC_SOUL_HEX_COLOR, 32, 1.05F, 0.08F),
                spawnPos.x, spawnPos.y + 0.95D, spawnPos.z, 14, 0.45D, 0.55D, 0.45D, 0.02D
        );
        level.playSound(null, BlockPos.containing(spawnPos), SoundEvents.BONE_BLOCK_PLACE, SoundSource.PLAYERS, 0.85F, 0.82F);
    }

    // =========================================================================
    // PART 3: CORE EFFECT SYNERGIES — GRAVE-PHASING, FOSSILIZATION, HEX & TRANSFUSION
    // =========================================================================

    @Override
    public void onBlinkCast(
            ServerLevel level,
            LivingEntity caster,
            Vec3 departurePos,
            Vec3 arrivalPos,
            int potencyTier
    ) {
        // Section 6.10 Grave-Phasing:
        // Teleports the caster safely forward, leaving a clutching 3D root cage of 12 skeletal ribs at the departure
        // point that roots pursuing enemies for 3.0 seconds (60 ticks) and inflicts 2.5s (50t) Wither I!
        double cageRadius = 2.8D;
        SpellAssembly activeSpell = resolveActiveCasterSpell(caster);
        final boolean zeroHarm = activeSpell != null && activeSpell.prefix().enforcesZeroEntityHarm();
        final boolean wardSafeguard = resolveActiveCasterWardSafeguard(caster, activeSpell);

        SpellWorldVfxManager.broadcastWardShell(level, departurePos, cageRadius, EssenceType.UNDEAD, null, VFX_RIBCAGE_SNARE_TICKS, potencyTier);
        SpellWorldVfxManager.broadcastArcaneSeal(level, departurePos, cageRadius + 0.4D, EssenceType.UNDEAD, null, VFX_RIBCAGE_SNARE_TICKS, potencyTier);

        if (!zeroHarm) {
            rootPursuersInDepartureRibcage(level, caster, departurePos, cageRadius, 60, potencyTier, wardSafeguard);

            // Active 3.0s (60t) departure Ribcage Snare Zone so chasers running into the ribs after cast also get clutched!
            SpellLingeringZoneManager.registerZone(level, new SpellLingeringZoneManager.ActiveSpellZone(
                    caster, departurePos, cageRadius, 60, level.getGameTime(), activeSpell, null, EssenceType.UNDEAD, 1.0F,
                    (srv, zone, elapsed) -> {
                        if (elapsed > zone.maxDurationTicks) return false;
                        if (elapsed > 0 && elapsed % 10 == 0) {
                            LivingEntity owner = zone.resolveCaster(srv);
                            int remTicks = Math.max(20, zone.maxDurationTicks - elapsed);
                            rootPursuersInDepartureRibcage(srv, owner, zone.center, zone.radius, remTicks, potencyTier, wardSafeguard);
                        }
                        return true;
                    }
            ));
        }

        level.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()),
                departurePos.x, departurePos.y + 0.5D, departurePos.z, 24, 0.65D, 0.45D, 0.65D, 0.08D
        );
        level.sendParticles(ParticleTypes.SOUL, departurePos.x, departurePos.y + 0.6D, departurePos.z,
                18, 0.55D, 0.50D, 0.55D, 0.04D);
        level.sendParticles(
                TimedTintableParticleOption.linear(ModParticles.TINTABLE_WISP.get(), NECROTIC_SOUL_HEX_COLOR, 28, 0.98F, 0.08F),
                arrivalPos.x, arrivalPos.y + 0.9D, arrivalPos.z, 16, 0.40D, 0.55D, 0.40D, 0.02D
        );
        level.playSound(null, BlockPos.containing(departurePos), SoundEvents.BONE_BLOCK_PLACE, SoundSource.PLAYERS, 0.95F, 0.78F);
        level.playSound(null, BlockPos.containing(arrivalPos), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 0.75F, 0.85F);
    }

    private static void rootPursuersInDepartureRibcage(
            ServerLevel level,
            @Nullable LivingEntity caster,
            Vec3 center,
            double radius,
            int rootTicks,
            int tier,
            boolean wardSafeguard
    ) {
        double reach = radius + 0.4D;
        double reachSq = reach * reach;
        AABB box = new AABB(
                center.x - reach, center.y - 1.5D, center.z - reach,
                center.x + reach, center.y + 2.8D, center.z + reach
        );
        long noJumpUntil = level.getGameTime() + rootTicks;
        for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive)) {
            if (foe == caster || isFriendlySummon(foe, caster)) continue;
            if (caster != null && foe.isAlliedTo(caster)) continue;
            double dx = foe.getX() - center.x;
            double dz = foe.getZ() - center.z;
            if ((dx * dx + dz * dz) > reachSq) continue;
            if (caster != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, caster, wardSafeguard)) {
                continue;
            }
            foe.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, rootTicks, 6));
            foe.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.INERTIAL_ANCHOR.get()), rootTicks, 0));
            foe.addEffect(new MobEffectInstance(MobEffects.WITHER, 50, 0));
            EntityHelper.getPersistentData(foe).putLong(SpellLingeringZoneManager.TAG_NO_JUMP_UNTIL, noJumpUntil);
            if (!SpellCombatReactionEngine.isBossEntity(level, foe)) {
                SpellExecutionEngine.applySyncedMotion(foe, new Vec3(0.0D, Math.min(0.0D, foe.getDeltaMovement().y), 0.0D));
                if (foe instanceof Mob mob) {
                    mob.getNavigation().stop();
                }
            }
            SpellWorldVfxManager.broadcastWardShell(
                    level, foe.position(), Math.max(0.85D, foe.getBbWidth() * 0.90D), EssenceType.UNDEAD, null,
                    Math.min(55, rootTicks), tier
            );
        }
    }

    @Override
    public boolean onTransmuteBlock(
            ServerLevel level,
            @Nullable LivingEntity caster,
            BlockPos pos,
            BlockState state,
            int potencyTier
    ) {
        // Section 5.5 & 6.10 Necrotic Fossilization:
        // Petrifies organic wood into fossilized stone, dries foliage into dead bushes, ossifies roots/mushrooms/coral
        // into Bone Blocks, desiccates turf into Coarse Dirt, and transmutes organic dropped items into Bone Blocks
        // using 9:1 / 3:1 ratios (strictly preserving containers)!
        boolean didAny = false;
        AABB itemArea = new AABB(pos).inflate(2.25D);
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, itemArea, Entity::isAlive)) {
            if (onTransmuteDroppedItem(level, caster, item, potencyTier)) {
                didAny = true;
            }
        }

        if (SpellExecutionEngine.isProtectedBlockOrContainer(level, pos, state)) {
            return didAny;
        }

        // 1. Logs & tree trunks petrify into Fossilized Stone (Polished Basalt preserving grain axis!)
        if (state.is(BlockTags.LOGS) || state.is(Blocks.BAMBOO_BLOCK)) {
            BlockState fossilStone = Blocks.POLISHED_BASALT.defaultBlockState();
            if (state.hasProperty(RotatedPillarBlock.AXIS) && fossilStone.hasProperty(RotatedPillarBlock.AXIS)) {
                fossilStone = fossilStone.setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS));
            }
            level.setBlockAndUpdate(pos, fossilStone);
            level.sendParticles(ParticleTypes.ASH, pos.getX() + 0.5D, pos.getY() + 0.6D, pos.getZ() + 0.5D, 8, 0.3D, 0.3D, 0.3D, 0.02D);
            level.playSound(null, pos, SoundEvents.BASALT_PLACE, SoundSource.PLAYERS, 0.70F, 0.85F);
            return true;
        }

        // 2. Living roots, coral, and giant mushrooms ossify into solid Bone Blocks!
        if (state.is(Blocks.MANGROVE_ROOTS)
                || state.is(Blocks.MUDDY_MANGROVE_ROOTS)
                || state.is(Blocks.MUSHROOM_STEM)
                || state.is(Blocks.BROWN_MUSHROOM_BLOCK)
                || state.is(Blocks.RED_MUSHROOM_BLOCK)
                || state.is(BlockTags.CORAL_BLOCKS)) {
            level.setBlockAndUpdate(pos, Blocks.BONE_BLOCK.defaultBlockState());
            level.sendParticles(ParticleTypes.ASH, pos.getX() + 0.5D, pos.getY() + 0.6D, pos.getZ() + 0.5D, 8, 0.3D, 0.3D, 0.3D, 0.02D);
            level.playSound(null, pos, SoundEvents.BONE_BLOCK_PLACE, SoundSource.PLAYERS, 0.68F, 0.85F);
            return true;
        }

        // 3. Planks / wooden stairs / slabs / fences petrify into Tuff stone!
        if (state.is(BlockTags.PLANKS)
                || state.is(BlockTags.WOODEN_SLABS)
                || state.is(BlockTags.WOODEN_STAIRS)
                || state.is(BlockTags.WOODEN_FENCES)) {
            level.setBlockAndUpdate(pos, Blocks.TUFF.defaultBlockState());
            level.sendParticles(ParticleTypes.ASH, pos.getX() + 0.5D, pos.getY() + 0.6D, pos.getZ() + 0.5D, 8, 0.3D, 0.3D, 0.3D, 0.02D);
            level.playSound(null, pos, SoundEvents.TUFF_PLACE, SoundSource.PLAYERS, 0.65F, 0.85F);
            return true;
        }

        // 4. Foliage, flowers, crops, saplings, and leaves dry into Dead Bushes!
        if (state.is(BlockTags.LEAVES)
                || state.is(BlockTags.FLOWERS)
                || state.is(BlockTags.SAPLINGS)
                || state.is(BlockTags.CROPS)
                || state.is(Blocks.SHORT_GRASS)
                || state.is(Blocks.TALL_GRASS)
                || state.is(Blocks.FERN)
                || state.is(Blocks.LARGE_FERN)
                || state.is(Blocks.VINE)
                || state.is(Blocks.BAMBOO)
                || state.is(Blocks.SWEET_BERRY_BUSH)
                || state.is(Blocks.MOSS_CARPET)) {
            BlockState dead = Blocks.DEAD_BUSH.defaultBlockState();
            if (dead.canSurvive(level, pos)) {
                level.setBlockAndUpdate(pos, dead);
            } else {
                level.removeBlock(pos, false);
                Block.popResource(level, pos, new ItemStack(Items.DEAD_BUSH, 1));
            }
            level.sendParticles(ParticleTypes.ASH, pos.getX() + 0.5D, pos.getY() + 0.4D, pos.getZ() + 0.5D, 6, 0.25D, 0.25D, 0.25D, 0.02D);
            return true;
        }

        // 5. Lush turf desiccates into Coarse Dirt!
        if (state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.MYCELIUM)
                || state.is(Blocks.MOSS_BLOCK)) {
            level.setBlockAndUpdate(pos, Blocks.COARSE_DIRT.defaultBlockState());
            return true;
        }
        return didAny;
    }

    @Override
    public boolean onTransmuteDroppedItem(
            ServerLevel level,
            @Nullable LivingEntity caster,
            ItemEntity itemEntity,
            int potencyTier
    ) {
        // Section 5.5 & 6.10 Necrotic Fossilization:
        // Transmutes organic items into solid Bone Blocks at 9:1 (Bone Meal, seeds, saplings, flowers, kelp, berries,
        // tiny flora) or 3:1 (meat, rotten flesh, fish, spider eyes, crops), leaving < 9 or < 3 remainders untouched!
        ItemStack stack = itemEntity.getItem();
        if (stack.isEmpty() || stack.is(Items.BONE_BLOCK)) {
            return false;
        }
        int itemsPerBlock = resolveOrganicItemsPerBoneBlock(stack);
        if (itemsPerBlock <= 0) {
            return false;
        }
        int count = stack.getCount();
        if (count < itemsPerBlock) {
            return false;
        }

        int boneBlocks = count / itemsPerBlock;
        int remainder = count % itemsPerBlock;
        int consumed = boneBlocks * itemsPerBlock;
        ItemStack remainderStack = remainder > 0 ? stack.copyWithCount(remainder) : ItemStack.EMPTY;

        itemEntity.setItem(new ItemStack(Items.BONE_BLOCK, boneBlocks));
        if (!remainderStack.isEmpty()) {
            ItemEntity remEntity = new ItemEntity(
                    level, itemEntity.getX(), itemEntity.getY(), itemEntity.getZ(), remainderStack
            );
            remEntity.setDefaultPickUpDelay();
            level.addFreshEntity(remEntity);
        }

        refundSubLinearBatchFuelDiscount(caster, potencyTier, consumed);
        level.sendParticles(ParticleTypes.SOUL, itemEntity.getX(), itemEntity.getY(0.3D), itemEntity.getZ(),
                8, 0.20D, 0.20D, 0.20D, 0.03D);
        level.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()),
                itemEntity.getX(), itemEntity.getY(0.3D), itemEntity.getZ(), 12, 0.22D, 0.22D, 0.22D, 0.06D
        );
        level.playSound(null, itemEntity.blockPosition(), SoundEvents.BONE_BLOCK_PLACE, SoundSource.PLAYERS, 0.65F, 0.90F);
        return true;
    }

    @Override
    public boolean onPersistentHexTick(ServerLevel level, LivingEntity target, int potencyTier) {
        // Section 5.6 & 6.10 Cadaverous Wither-Blight Hex:
        // Persistent milk-immune rotting curse clinging until cleansed via Restoration/Radiant magic or caster defeat;
        // continuously deals necrotic damage, permanently disables natural health regeneration, shreds 30% / 45% / 60%
        // Armor Toughness across Levels I-III, spreads within 5m on death, and triggers Necrotic Resonance on players!
        int stackLevel = SpellCombatReactionEngine.getHexStackLevel(target);
        float mult = SpellCombatReactionEngine.getHexStackMultiplier(target);
        double toughnessShred = resolveCadaverousToughnessShred(stackLevel);
        if (target.hasEffect(MobEffects.REGENERATION)) {
            target.removeEffect(MobEffects.REGENERATION);
        }
        target.addEffect(new MobEffectInstance(MobEffects.WITHER, 40, 1, true, false));
        SpellCombatReactionEngine.applyPercentageArmorShred(target, level, 0.0D, toughnessShred, 45L);

        LivingEntity hexCaster = SpellCombatReactionEngine.resolveHexCaster(level, target);
        SpellCombatReactionEngine.hurtWithUndeadMateriaAdvantage(
                level, target, hexCaster, (1.40F + potencyTier * 0.58F) * mult, false, false, false
        );

        level.sendParticles(ParticleTypes.SOUL, target.getX(), target.getY(0.70D), target.getZ(),
                4, 0.25D, 0.30D, 0.25D, 0.025D);
        level.sendParticles(
                TimedTintableParticleOption.linear(ModParticles.TINTABLE_WISP.get(), CRYPTGUARD_EIDOLON_HEX_COLOR, 26, 0.88F, 0.08F),
                target.getX(), target.getY(0.82D), target.getZ(), 3, 0.28D, 0.32D, 0.28D, 0.015D
        );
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
        // Section 5.7 & 6.10 Metabolic Transfusion:
        // Replaces free baseline Restoration healing by converting caster food saturation and hunger points
        // above the 4-hunger floor directly into burst HP healing (0 healing if a survival player has <= 4 hunger
        // and <= 0 saturation; creative players and non-player living casters convert cleanly once)!
        if (effect != SpellCoreEffect.RESTORATION || caster == null) {
            return;
        }
        if (target.getType().is(EntityTypeTags.UNDEAD)
                && target != caster
                && !target.isAlliedTo(caster)
                && !isFriendlySummon(target, caster)) {
            return;
        }

        long now = level.getGameTime();
        CompoundTag targetData = EntityHelper.getPersistentData(target);
        if (targetData.getLong(TAG_LAST_METABOLIC_TRANSFUSION_TICK).orElse(-1L) == now) {
            return;
        }

        float missingHp = Math.max(0.0F, target.getMaxHealth() - target.getHealth());
        int clampedTier = Math.clamp(potencyTier, 1, 10);
        float transfusionHeal = 0.0F;

        if (caster instanceof Player player) {
            boolean creative = player.isCreative() || player.getAbilities().instabuild;
            if (missingHp <= 0.05F && !creative) {
                return;
            }
            FoodData food = player.getFoodData();
            float sat = food.getSaturationLevel();
            int foodLvl = food.getFoodLevel();

            if (creative) {
                transfusionHeal = 8.5F + clampedTier * 1.6F;
            } else {
                if (sat > 0.0F) {
                    float consumedSat = Math.min(6.0F, sat);
                    food.setSaturation(Math.max(0.0F, sat - consumedSat));
                    transfusionHeal += consumedSat * (1.70F + clampedTier * 0.18F);
                }
                if (foodLvl > 4) {
                    int consumedFood = Math.min(4, foodLvl - 4);
                    food.setFoodLevel(foodLvl - consumedFood);
                    transfusionHeal += consumedFood * (1.85F + clampedTier * 0.38F);
                }
            }
        } else if (caster.isAlive() && missingHp > 0.05F) {
            transfusionHeal = 4.0F + clampedTier * 1.10F;
        }

        if (transfusionHeal > 0.0F) {
            targetData.putLong(TAG_LAST_METABOLIC_TRANSFUSION_TICK, now);
            SpellCombatReactionEngine.notifyMagicalHeal(target, transfusionHeal);
            target.heal(transfusionHeal);
            SpellWorldVfxManager.broadcast(
                    level, SpellVfxEventPayload.VFX_ARCANE_SEAL,
                    target.position().add(0.0D, 0.04D, 0.0D), new Vec3(0.0D, 1.0D, 0.0D),
                    EssenceType.UNDEAD, null, 1.85F, 48, clampedTier
            );
            level.sendParticles(ParticleTypes.HEART, target.getX(), target.getY(1.0D), target.getZ(),
                    6, 0.32D, 0.35D, 0.32D, 0.03D);
            level.sendParticles(
                    TimedTintableParticleOption.linear(ModParticles.TINTABLE_WISP.get(), NECROTIC_SOUL_HEX_COLOR, 28, 0.98F, 0.08F),
                    target.getX(), target.getY(0.85D), target.getZ(), 12, 0.35D, 0.40D, 0.35D, 0.02D
            );
            level.playSound(null, target.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 0.80F, 1.35F);
            if (caster instanceof Player player) {
                player.displayClientMessage(
                        Component.literal(String.format("§2✦ Metabolic Transfusion §7— §a+%.1f HP §7converted from hunger reserves!", transfusionHeal)),
                        true
                );
            }
        }
    }

    // =========================================================================
    // PUBLIC UNDEAD SKYFALL, FOSSILIZATION & HEX HELPERS
    // =========================================================================

    /**
     * Tier-scaled Spectral Soul Swarm duration across Spell Tiers 1–10:
     * {@code 120} ticks ({@code 6.0s}) at Tier 1 up to {@code 264} ticks ({@code 13.2s}) at Tier 10.
     */
    public static int resolveSpectralSoulSwarmDurationTicks(int tier) {
        return 120 + (Math.clamp(tier, 1, 10) - 1) * 16;
    }

    /**
     * Tier-scaled Spectral Soul Swarm circular radius across Spell Tiers 1–10:
     * {@code 6.0D} ({@code 12.0m} diameter) at Tier 1 scaling up across Tiers 1–10.
     */
    public static double resolveSpectralSoulSwarmRadius(int tier) {
        return resolveSpectralSoulSwarmRadius(tier, 0.0D);
    }

    /**
     * Tier-scaled Spectral Soul Swarm circular radius across Spell Tiers 1–10:
     * {@code 6.0D} ({@code 12.0m} diameter) at Tier 1 up to {@code 16.8D+} at Tier 10 (or {@code baseRadius} if wider).
     */
    public static double resolveSpectralSoulSwarmRadius(int tier, double baseRadius) {
        return Math.max(6.0D + (Math.clamp(tier, 1, 10) - 1) * 1.2D, baseRadius);
    }

    /**
     * Resolves the number of dropped organic items required to ossify into {@code 1} solid {@link Items#BONE_BLOCK}
     * under <i>Necrotic Fossilization</i>:
     * <ul>
     *     <li>{@code 9} — {@code Bone Meal}, seeds, saplings, flowers, kelp, berries, leaves, and tiny flora</li>
     *     <li>{@code 3} — raw/cooked meat, rotten flesh, fish, spider eyes, bones, leather, and crops</li>
     *     <li>{@code 0} — non-organic or already-ossified items (not transmutable)</li>
     * </ul>
     */
    public static int resolveOrganicItemsPerBoneBlock(ItemStack stack) {
        if (stack == null || stack.isEmpty() || stack.is(Items.BONE_BLOCK)) {
            return 0;
        }
        String itemPath = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();

        // 1. 9:1 Tiny Organic / Flora / Seed / Bone Meal tier (checked BEFORE Food component so berries & dried kelp stay 9:1!)
        if (stack.is(Items.BONE_MEAL)
                || stack.is(Items.WHEAT_SEEDS)
                || stack.is(Items.MELON_SEEDS)
                || stack.is(Items.PUMPKIN_SEEDS)
                || stack.is(Items.BEETROOT_SEEDS)
                || stack.is(Items.TORCHFLOWER_SEEDS)
                || stack.is(Items.PITCHER_POD)
                || stack.is(Items.COCOA_BEANS)
                || stack.is(Items.NETHER_WART)
                || stack.is(Items.SWEET_BERRIES)
                || stack.is(Items.GLOW_BERRIES)
                || stack.is(Items.KELP)
                || stack.is(Items.DRIED_KELP)
                || stack.is(Items.SEAGRASS)
                || stack.is(Items.SEA_PICKLE)
                || stack.is(Items.MANGROVE_PROPAGULE)
                || stack.is(Items.BAMBOO)
                || stack.is(Items.AZALEA)
                || stack.is(Items.FLOWERING_AZALEA)
                || stack.is(Items.SHORT_GRASS)
                || stack.is(Items.TALL_GRASS)
                || stack.is(Items.FERN)
                || stack.is(Items.LARGE_FERN)
                || stack.is(Items.VINE)
                || stack.is(Items.GLOW_LICHEN)
                || stack.is(Items.LILY_PAD)
                || stack.is(Items.MOSS_CARPET)
                || stack.is(Items.PINK_PETALS)
                || stack.is(Items.HANGING_ROOTS)
                || stack.is(Items.SMALL_DRIPLEAF)
                || stack.is(Items.BIG_DRIPLEAF)
                || stack.is(Items.SPORE_BLOSSOM)
                || stack.is(Items.SUGAR_CANE)
                || stack.is(Items.RED_MUSHROOM)
                || stack.is(Items.BROWN_MUSHROOM)
                || stack.is(Items.CRIMSON_FUNGUS)
                || stack.is(Items.WARPED_FUNGUS)
                || stack.is(Items.CRIMSON_ROOTS)
                || stack.is(Items.WARPED_ROOTS)
                || stack.is(Items.NETHER_SPROUTS)
                || stack.is(Items.FEATHER)
                || stack.is(Items.RABBIT_HIDE)
                || stack.is(Items.DANDELION)
                || stack.is(Items.POPPY)
                || stack.is(Items.BLUE_ORCHID)
                || stack.is(Items.ALLIUM)
                || stack.is(Items.AZURE_BLUET)
                || stack.is(Items.RED_TULIP)
                || stack.is(Items.ORANGE_TULIP)
                || stack.is(Items.WHITE_TULIP)
                || stack.is(Items.PINK_TULIP)
                || stack.is(Items.OXEYE_DAISY)
                || stack.is(Items.CORNFLOWER)
                || stack.is(Items.LILY_OF_THE_VALLEY)
                || stack.is(Items.WITHER_ROSE)
                || stack.is(Items.TORCHFLOWER)
                || stack.is(Items.SUNFLOWER)
                || stack.is(Items.LILAC)
                || stack.is(Items.ROSE_BUSH)
                || stack.is(Items.PEONY)
                || stack.is(Items.PITCHER_PLANT)
                || stack.is(ItemTags.VILLAGER_PLANTABLE_SEEDS)
                || stack.is(ItemTags.SAPLINGS)
                || stack.is(ItemTags.FLOWERS)
                || stack.is(ItemTags.SMALL_FLOWERS)
                || stack.is(ItemTags.LEAVES)
                || itemPath.endsWith("_seeds")
                || itemPath.endsWith("_sapling")
                || itemPath.endsWith("_leaves")) {
            return 9;
        }
        if (stack.getItem() instanceof BlockItem bi) {
            BlockState defaultState = bi.getBlock().defaultBlockState();
            if (defaultState.is(BlockTags.FLOWERS)
                    || defaultState.is(BlockTags.SAPLINGS)
                    || defaultState.is(BlockTags.LEAVES)) {
                return 9;
            }
        }

        // 2. 3:1 Meat / Flesh / Fish / Spider Eyes / Crops tier
        boolean isModFowl = "raw_aurorafowl".equals(itemPath)
                || "cooked_aurorafowl".equals(itemPath)
                || (ModItems.RAW_AURORAFOWL.isPresent() && stack.is(ModItems.RAW_AURORAFOWL.get()))
                || (ModItems.COOKED_AURORAFOWL.isPresent() && stack.is(ModItems.COOKED_AURORAFOWL.get()));
        if (isModFowl
                || stack.is(Items.BEEF)
                || stack.is(Items.COOKED_BEEF)
                || stack.is(Items.PORKCHOP)
                || stack.is(Items.COOKED_PORKCHOP)
                || stack.is(Items.MUTTON)
                || stack.is(Items.COOKED_MUTTON)
                || stack.is(Items.CHICKEN)
                || stack.is(Items.COOKED_CHICKEN)
                || stack.is(Items.RABBIT)
                || stack.is(Items.COOKED_RABBIT)
                || stack.is(Items.COD)
                || stack.is(Items.COOKED_COD)
                || stack.is(Items.SALMON)
                || stack.is(Items.COOKED_SALMON)
                || stack.is(Items.TROPICAL_FISH)
                || stack.is(Items.PUFFERFISH)
                || stack.is(Items.ROTTEN_FLESH)
                || stack.is(Items.SPIDER_EYE)
                || stack.is(Items.FERMENTED_SPIDER_EYE)
                || stack.is(Items.BONE)
                || stack.is(Items.LEATHER)
                || stack.is(Items.SLIME_BALL)
                || stack.is(Items.PHANTOM_MEMBRANE)
                || stack.is(Items.INK_SAC)
                || stack.is(Items.GLOW_INK_SAC)
                || stack.is(Items.EGG)
                || stack.is(Items.WHEAT)
                || stack.is(Items.CARROT)
                || stack.is(Items.POTATO)
                || stack.is(Items.BAKED_POTATO)
                || stack.is(Items.POISONOUS_POTATO)
                || stack.is(Items.BEETROOT)
                || stack.is(Items.MELON_SLICE)
                || stack.is(Items.APPLE)
                || stack.is(Items.CHORUS_FRUIT)
                || stack.is(Items.CACTUS)
                || stack.is(Items.PUMPKIN)
                || stack.is(Items.MELON)
                || stack.is(ItemTags.MEAT)
                || stack.is(ItemTags.FISHES)
                || (stack.has(DataComponents.FOOD)
                        && !stack.is(Items.GOLDEN_APPLE)
                        && !stack.is(Items.ENCHANTED_GOLDEN_APPLE)
                        && !stack.is(Items.GOLDEN_CARROT))) {
            return 3;
        }
        return 0;
    }

    /**
     * Cadaverous Wither-Blight Hex Armor Toughness shred fraction across Hex Levels I–III ({@code stackCount} 1–3):
     * {@code 0.30D} ({@code 30%}), {@code 0.45D} ({@code 45%}), {@code 0.60D} ({@code 60%}).
     */
    public static double resolveCadaverousToughnessShred(int stackCount) {
        return switch (Math.clamp(stackCount, 1, 3)) {
            case 1 -> 0.30D;
            case 2 -> 0.45D;
            default -> 0.60D;
        };
    }

    // =========================================================================
    // INTERNAL HELPERS
    // =========================================================================

    @Nullable
    private static SpellAssembly resolveActiveCasterSpell(@Nullable LivingEntity caster) {
        if (caster == null) {
            return null;
        }
        for (ItemStack held : List.of(caster.getMainHandItem(), caster.getOffhandItem())) {
            if (held.isEmpty()) continue;
            CastingApparatusState appState = held.get(ModDataComponents.CASTING_APPARATUS_STATE.get());
            if (appState != null) {
                Optional<SpellAssembly> active = appState.getActiveSpell();
                if (active.isPresent()) {
                    return active.get();
                }
            }
            SpellAssembly directSpell = held.get(ModDataComponents.SPELL_ASSEMBLY.get());
            if (directSpell != null) {
                return directSpell;
            }
        }
        return null;
    }

    private static boolean resolveActiveCasterWardSafeguard(@Nullable LivingEntity caster, @Nullable SpellAssembly activeSpell) {
        if (caster != null) {
            CompoundTag data = EntityHelper.getPersistentData(caster);
            if (data.contains(SpellLingeringZoneManager.TAG_AIR_BLINK_WARD_SAFE)) {
                return data.getBoolean(SpellLingeringZoneManager.TAG_AIR_BLINK_WARD_SAFE).orElse(false);
            }
        }
        return activeSpell != null && activeSpell.hasWardFriendlyFireSafeguard();
    }

    private static void refundSubLinearBatchFuelDiscount(@Nullable LivingEntity caster, int potencyTier, int batchCount) {
        if (!(caster instanceof Player player) || batchCount <= 1) {
            return;
        }
        double discountFrac = Math.min(0.30D, 0.06D + (Math.min(64, batchCount) / 64.0D) * 0.24D);
        long baseCastMfum = MateriaStageTable.getBaseMfumCastCost(Math.clamp(potencyTier, 1, 10));
        long refund = Math.max(1L, Math.round(baseCastMfum * discountFrac));
        SpellFuelService.restorePlayerMateriaFuel(player, EssenceType.UNDEAD, refund);
    }

    private static double distanceToRaySegment(Vec3 point, Vec3 rayStart, Vec3 rayDirNorm, double rayLen) {
        Vec3 rel = point.subtract(rayStart);
        double proj = Math.clamp(rel.dot(rayDirNorm), 0.0D, rayLen);
        Vec3 closest = rayStart.add(rayDirNorm.scale(proj));
        return point.distanceTo(closest);
    }

    private static BlockPos findGroundSurfaceNear(ServerLevel level, BlockPos start) {
        for (int dy = 1; dy >= -4; dy--) {
            BlockPos check = start.offset(0, dy, 0);
            BlockState bs = level.getBlockState(check);
            BlockState above = level.getBlockState(check.above());
            if ((!bs.isAir() && !bs.getCollisionShape(level, check).isEmpty())
                    && (above.isAir() || above.getCollisionShape(level, check.above()).isEmpty())) {
                return check;
            }
        }
        return start.below();
    }

    private static double probeOverheadClearance(ServerLevel level, BlockPos groundAir, int maxScan) {
        for (int dy = 3; dy <= maxScan; dy++) {
            BlockPos p = groundAir.above(dy);
            BlockState bs = level.getBlockState(p);
            if (!bs.isAir() && !bs.getCollisionShape(level, p).isEmpty()) {
                return Math.max(3.2D, dy - 0.35D);
            }
        }
        return maxScan;
    }
}
