package ddraig.net.entropica.entity.grot;

import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.client.particle.TimedTintableParticleOption;
import ddraig.net.entropica.entity.SpellEidolonEntity;
import ddraig.net.entropica.entity.projectile.SpellProjectileEntity;
import ddraig.net.entropica.registry.ModAttachments;
import ddraig.net.entropica.registry.ModEffects;
import ddraig.net.entropica.registry.ModParticles;
import ddraig.net.entropica.spell.engine.SpellCombatReactionEngine;
import ddraig.net.entropica.spell.engine.SpellExecutionEngine;
import ddraig.net.entropica.spell.engine.SpellLingeringZoneManager;
import ddraig.net.entropica.spell.mutation.element.ApexEschatonSingularityHelper;
import ddraig.net.entropica.spell.mutation.element.DustSpellMutationHandler;
import ddraig.net.entropica.spell.mutation.element.EclipseSpellMutationHandler;
import ddraig.net.entropica.spell.mutation.element.UmbralSpellMutationHandler;
import ddraig.net.entropica.spell.vfx.SpellParticleHelper;
import ddraig.net.entropica.spell.vfx.SpellWorldVfxManager;
import ddraig.net.entropica.util.EntityHelper;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Full-spectrum Ranged Spell Combat Engine for {@link GrotEntity}.
 *
 * <p>Gives every single {@link EssenceType} (all 92 Base, Elemental Fusion, Vital, Ethereal/Paradox,
 * Trinity, Catalyst, Apex, Eschaton, Singularity, Caprine Secret, Resonance, Conceptual Fragment,
 * and Regular typings) a signature 3D spell projectile, flight physics, custom particle wake,
 * and spell-authentic elemental impact effect scaled by the Grot's genetics.</p>
 */
public final class GrotRangedCombatHelper {

    private GrotRangedCombatHelper() {
    }

    // =========================================================================
    // PACKMATE, TAMED & MEDIC TARGETING HELPERS
    // =========================================================================

    public static boolean isFriendlyToGrot(GrotEntity grot, @Nullable Entity other) {
        if (other == null) return false;
        if (other == grot) return true;
        if (!(other instanceof LivingEntity living)) return false;

        // Never treat the Grot's explicit hostile target as friendly (Medic bolts use isMedicPatientForGrot separately)
        if (grot.getTarget() == living && !(living instanceof GrotEntity allyGrot && allyGrot.isTamed() == grot.isTamed())) {
            return false;
        }

        if (!grot.isTamed()) {
            return other instanceof GrotEntity otherGrot && !otherGrot.isTamed();
        }

        Optional<UUID> ownerId = grot.getOwnerUUID();
        if (ownerId.isPresent() && ownerId.get().equals(living.getUUID())) {
            return true;
        }
        if (living instanceof Player) {
            return true;
        }
        if (living instanceof GrotEntity otherGrot && otherGrot.isTamed()) {
            return true;
        }
        if (living instanceof SpellEidolonEntity eid && eid.getOwnerUuid() != null
                && ownerId.map(u -> u.equals(eid.getOwnerUuid())).orElse(false)) {
            return true;
        }
        return (living instanceof TamableAnimal t && t.isTame())
                || (living instanceof AbstractHorse h && h.isTamed())
                || living instanceof AbstractVillager
                || living instanceof AbstractGolem
                || living.isAlliedTo(grot);
    }

    public static boolean isMedicEssenceType(EssenceType type) {
        return switch (type) {
            case NATURE, OVERGROWTH, SPORE, OASIS, VITAE, AURA, SPRING, GENESIS, CELESTIAL, EMPYREAN, APOTHEOSIS -> true;
            default -> false;
        };
    }

    public static boolean isMedicPatientForGrot(GrotEntity medic, @Nullable Entity candidate) {
        return candidate != medic
                && candidate instanceof GrotEntity ally
                && ally.isAlive()
                && ally.isTamed() == medic.isTamed()
                && ally.getHealth() < ally.getMaxHealth() * 0.95F;
    }

    public static boolean isFireAlignedType(EssenceType type) {
        return switch (type) {
            case NETHER, MAGMA, PYRE, SOULFIRE, OBLIVION, AETHER, CATACLYSM, APOTHEOSIS,
                 RADIANT_FIRE, EQUINOX, IGNIS, FERVOR, HEAT -> true;
            default -> false;
        };
    }

    public static boolean isWallPhasingType(EssenceType type) {
        return switch (type) {
            case VOID, NULL_R, NULL_U, WRAITH, ECTO, SHADOW,
                 AETHER, ENTROPIC, CELESTIAL, EMPYREAN, CATACLYSM, TERMINUS,
                 ESCHATON, APOTHEOSIS, ENTROPICA, SINGULARITY -> true;
            default -> false;
        };
    }

    public static boolean isHomingType(EssenceType type) {
        return switch (type) {
            case LIGHTNING, UNDEAD, ASTRAL, SOULFIRE, ECLIPSE, WRAITH,
                 CELESTIAL, EMPYREAN, APOTHEOSIS, ENTROPICA, MEMORY -> true;
            default -> false;
        };
    }

    private static boolean isSilentType(EssenceType type) {
        return switch (type) {
            case UMBRAL, NULL_U, VESPER, UMBRAL_WATER, SILENCE, SHADOW, CONCEALMENT, OBLIVIATE -> true;
            default -> false;
        };
    }

    private static boolean usesFluidArc(EssenceType type) {
        return switch (type) {
            case WATER, FLOW, OASIS, SPRING, ABYSS, UMBRAL_WATER, MIASMA, AMBER, COHESION -> true;
            default -> false;
        };
    }

    private static boolean usesBallisticMortarArc(EssenceType type) {
        return switch (type) {
            case NETHER, MAGMA, PYRE, BARROW, OBLIVION, DENSITY -> true;
            default -> false;
        };
    }

    // =========================================================================
    // GENETIC SCALING, ARCHETYPES & COOLDOWNS
    // =========================================================================

    public static int resolveGrotPotencyTier(GrotEntity grot, EssenceType type) {
        int baseTier = 1 + (grot.getSize() >= 8 ? 3 : (grot.getSize() >= 4 ? 2 : (grot.getSize() >= 2 ? 1 : 0)));
        if (grot.getPurity() >= 20) baseTier++;
        if (grot.getVisFactor() >= 1.25F) baseTier++;

        int familyFloor = switch (type) {
            case ESCHATON, APOTHEOSIS, ENTROPICA -> 5;
            case EMPYREAN, CATACLYSM, TERMINUS, EQUINOX -> 4;
            case AETHER, ENTROPIC, CELESTIAL, PRISMATIC, RADIANT_FIRE, UMBRAL_WATER, CHRONOS, SINGULARITY, PHOTON -> 3;
            case PYRE, PENUMBRA, RIME, SPRING, STATIC, SYLVAN, MIASMA, GENESIS, OBLIVION, CHIMERA -> 2;
            default -> 1;
        };
        return Mth.clamp(Math.max(baseTier, familyFloor), 1, 7);
    }

    public static float resolveBaseBoltDamage(GrotEntity grot, EssenceType type) {
        float genetic = 1.8F
                + (1.30F * grot.getSize() * grot.getVisFactor())
                + (0.45F * grot.getStrengthFactor())
                + (0.05F * grot.getPurity());
        float tierMult = switch (type) {
            case ESCHATON, APOTHEOSIS, ENTROPICA -> 1.35F;
            case EMPYREAN, CATACLYSM, TERMINUS, EQUINOX -> 1.25F;
            case AETHER, ENTROPIC, CELESTIAL, PRISMATIC, RADIANT_FIRE, UMBRAL_WATER -> 1.15F;
            case PYRE, PENUMBRA, RIME, SPRING, STATIC, SYLVAN, MIASMA, GENESIS, OBLIVION -> 1.08F;
            default -> 1.0F;
        };
        return Mth.clamp(genetic * tierMult, 2.0F, 18.0F);
    }

    public static int resolveRangedCooldownTicks(GrotEntity grot, EssenceType type) {
        int base = switch (type) {
            case PHOTON, KINETIC, VOLT, LIGHTNING, RADIANT, DAWN, AURORA, AIR, ETHER, AXIOM -> 44;
            case MAGMA, BARROW, OBLIVION, ABYSS, DENSITY, ESCHATON, APOTHEOSIS, ENTROPICA, CATACLYSM, TERMINUS -> 68;
            default -> 54;
        };
        float speedScale = Mth.clamp(1.0F / Math.max(0.65F, grot.getSpeedFactor()), 0.72F, 1.30F);
        int jitter = grot.getRandom().nextInt(24);
        return Math.max(28, Math.round(base * speedScale) + jitter);
    }

    public static byte resolveGrotBoltArchetype(EssenceType type) {
        return switch (type) {
            case VESPER -> SpellParticleHelper.ARCHETYPE_WIND_SLASH;
            case SILENCE, SHADOW, CONCEALMENT -> SpellParticleHelper.ARCHETYPE_UMBRAL_SNARE;
            case ECTO -> SpellParticleHelper.ARCHETYPE_WRAITH_SKULL;
            case MEMORY -> SpellParticleHelper.ARCHETYPE_UNDEAD_SKULL;
            case GROWTH -> SpellParticleHelper.ARCHETYPE_BRIAR_SEED;
            case PRIMAL -> SpellParticleHelper.ARCHETYPE_OVERGROWTH_BRIAR_POD;
            case COHESION -> SpellParticleHelper.ARCHETYPE_AMBER_BUBBLE_ORB;
            case DESOLATION -> SpellParticleHelper.ARCHETYPE_CHOKING_DUST_POD;
            case RESONANCE, ECHO -> SpellParticleHelper.ARCHETYPE_SOLAR_CROWN;
            case CHRONOS, AXIOM -> SpellParticleHelper.ARCHETYPE_CRYSTALLINE_LANCE;
            case ETHER -> SpellParticleHelper.ARCHETYPE_WIND_SPIRAL;
            case RADIANT_FIRE -> SpellParticleHelper.ARCHETYPE_SOLAR_HORIZON_JAVELIN;
            case EQUINOX -> SpellParticleHelper.ARCHETYPE_SINGULARITY_EQUILIBRIUM_LANCE;
            default -> SpellParticleHelper.resolveProjectileArchetype(type, false, type == EssenceType.PRISMATIC);
        };
    }

    @Nullable
    public static EssenceType resolveSecondaryAccentType(EssenceType type) {
        return switch (type) {
            case STORM -> EssenceType.AIR;
            case GLACIAL, TERMINUS -> EssenceType.FROZEN;
            case MAGMA, OBLIVION -> EssenceType.NETHER;
            case OVERGROWTH, VITAE, EMPYREAN -> EssenceType.NATURE;
            case DUST, DAWN, AUREOLE, AURA -> EssenceType.AIR;
            case SPORE, SYLVAN -> EssenceType.NATURE;
            case TAIGA, AURORA, RIME -> EssenceType.FROZEN;
            case OASIS, VAPOR, ABYSS, SPRING, UMBRAL_WATER -> EssenceType.WATER;
            case BLOOD, ENTROPIC -> EssenceType.VITAE;
            case ECLIPSE, PENUMBRA, VESPER -> EssenceType.UMBRAL;
            case BLIGHT, SOULFIRE, WRAITH, BARROW, MIASMA -> EssenceType.UNDEAD;
            case ASTRAL, STATIC -> EssenceType.LIGHTNING;
            case NULL_R, AEGIS, MIRAGE, GENESIS, CELESTIAL, PRISMATIC, APOTHEOSIS, RADIANT_FIRE -> EssenceType.RADIANT;
            case NULL_U, CATACLYSM, ESCHATON, SINGULARITY, CHRONOS -> EssenceType.VOID;
            case ENTROPICA -> EssenceType.ASTRAL;
            case EQUINOX -> EssenceType.UMBRAL_WATER;
            case PHOTON -> EssenceType.ECHO;
            default -> null;
        };
    }

    private static float resolveLaunchSpeed(EssenceType type) {
        return switch (type) {
            case PHOTON -> 2.55F;
            case CATACLYSM, ESCHATON, APOTHEOSIS, ENTROPICA, TERMINUS, KINETIC, AXIOM -> 2.10F;
            case RADIANT, DAWN, AURORA, NULL_R, RADIANT_FIRE, LIGHTNING, VOLT, AIR, AURA, ETHER, NATURE, OVERGROWTH, PRISMATIC -> 1.85F;
            case NETHER, MAGMA, PYRE, BARROW, OBLIVION, ABYSS, DENSITY, AMBER, SPORE, MIASMA -> 1.32F;
            default -> 1.58F;
        };
    }

    private static int resolveBonusPierces(EssenceType type) {
        return switch (type) {
            case ESCHATON, APOTHEOSIS, ENTROPICA, PHOTON -> 2;
            case AURORA, RIME, DAWN, GLACIAL, OVERGROWTH, TAIGA, BLOOD, BLIGHT, NULL_R, AXIOM, TERMINUS, CATACLYSM -> 1;
            default -> 0;
        };
    }

    private static int resolveBounces(EssenceType type) {
        return switch (type) {
            case PRISMATIC -> 3;
            case ECHO -> 1;
            default -> 0;
        };
    }

    // =========================================================================
    // LAUNCHING RANGED SPELL ATTACKS & MEDIC BOLTS
    // =========================================================================

    public static void fireRangedSpellAttack(ServerLevel level, GrotEntity grot, LivingEntity target) {
        EssenceType type = grot.getEssenceType();
        int tier = resolveGrotPotencyTier(grot, type);
        float baseDamage = resolveBaseBoltDamage(grot, type);

        Vec3 muzzleOrigin = new Vec3(
                grot.getX(),
                grot.getY() + grot.getBbHeight() * 0.65D,
                grot.getZ()
        );
        Vec3 targetAim = new Vec3(
                target.getX(),
                target.getY() + target.getBbHeight() * 0.55D,
                target.getZ()
        );
        Vec3 rawSpan = targetAim.subtract(muzzleOrigin);
        double horizDist = Math.hypot(rawSpan.x, rawSpan.z);

        // Compensate gently for gravity on arcing fluid & mortar projectiles
        double arcCompensation = 0.0D;
        if (usesBallisticMortarArc(type)) {
            arcCompensation = Math.min(2.6D, horizDist * 0.16D);
        } else if (usesFluidArc(type)) {
            arcCompensation = Math.min(1.1D, horizDist * 0.05D);
        }
        Vec3 dir = rawSpan.add(0.0D, arcCompensation, 0.0D);
        dir = dir.lengthSqr() > 1.0E-4D ? dir.normalize() : grot.getLookAngle().normalize();

        double forwardOffset = (grot.getBbWidth() * 0.55D) + 0.28D;
        Vec3 spawnPos = muzzleOrigin.add(dir.scale(forwardOffset));

        if (!isSilentType(type)) {
            SpellParticleHelper.spawnCastMuzzleBurst(level, muzzleOrigin, dir, type, resolveSecondaryAccentType(type), tier);
            playLaunchSound(level, grot, type);
        } else {
            level.playSound(null, grot.blockPosition(), SoundEvents.WOOL_STEP, SoundSource.HOSTILE, 0.35F, 0.75F);
        }

        // Subtle slime-cast recoil hop on ground
        if (grot.onGround()) {
            grot.setDeltaMovement(grot.getDeltaMovement().add(-dir.x * 0.08D, 0.12D, -dir.z * 0.08D));
            grot.hasImpulse = true;
        }

        spawnConfiguredGrotBolt(level, grot, spawnPos, dir, type, tier, baseDamage, false, target.getUUID(), false);

        // Smart / Large Grot Tactical Spell Flair:
        // 1. High-intelligence Void / Shadow / Concealment Grots blink-step sideways on cast to evade return fire!
        if (grot.getIntelligence() >= 12
                && (type == EssenceType.VOID || type == EssenceType.SHADOW || type == EssenceType.CONCEALMENT || type == EssenceType.NULL_U)
                && grot.getRandom().nextFloat() < 0.45F) {
            Vec3 side = new Vec3(-dir.z, 0.0D, dir.x).scale(grot.getRandom().nextBoolean() ? 2.5D : -2.5D);
            grot.randomTeleport(grot.getX() + side.x, grot.getY() + 0.2D, grot.getZ() + side.z, true);
            if (!isSilentType(type)) {
                level.playSound(null, grot.blockPosition(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.HOSTILE, 0.65F, 1.35F);
            }
        }

        // 2. Large (Size >= 4) or Mastermind (Int >= 16) Storm / Spore / Chimera / Taiga Grots fire bifurcated flank bolts!
        if ((grot.getSize() >= 4 || grot.getIntelligence() >= 16)
                && (type == EssenceType.STORM || type == EssenceType.SPORE || type == EssenceType.CHIMERA || type == EssenceType.TAIGA)) {
            for (float yawDeg : new float[]{-14.0F, 14.0F}) {
                Vec3 flankDir = dir.yRot((float) Math.toRadians(yawDeg)).normalize();
                spawnConfiguredGrotBolt(level, grot, spawnPos, flankDir, type, Math.max(1, tier - 1), baseDamage * 0.45F, false, null, true);
            }
        }
    }

    public static void fireRangedMedicBolt(ServerLevel level, GrotEntity medic, GrotEntity patient) {
        EssenceType type = medic.getEssenceType();
        int tier = resolveGrotPotencyTier(medic, type);
        float healAmount = 4.0F + (2.0F * medic.getSize() * medic.getVisFactor());

        Vec3 muzzleOrigin = new Vec3(medic.getX(), medic.getY() + medic.getBbHeight() * 0.65D, medic.getZ());
        Vec3 aim = new Vec3(patient.getX(), patient.getY() + patient.getBbHeight() * 0.55D, patient.getZ()).subtract(muzzleOrigin);
        Vec3 dir = aim.lengthSqr() > 1.0E-4D ? aim.normalize() : medic.getLookAngle().normalize();
        Vec3 spawnPos = muzzleOrigin.add(dir.scale((medic.getBbWidth() * 0.55D) + 0.25D));

        SpellParticleHelper.spawnCastMuzzleBurst(level, muzzleOrigin, dir, type, EssenceType.VITAE, tier);
        level.playSound(null, medic.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 0.85F, 1.45F);

        SpellProjectileEntity bolt = new SpellProjectileEntity(level, medic);
        bolt.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        bolt.configureAsGrotBolt(type, EssenceType.VITAE, resolveGrotBoltArchetype(type), tier, healAmount, true, patient.getUUID());
        bolt.setNoGravity(true);
        bolt.setHomingGuidance(true);
        bolt.setWallPhasing(true);
        bolt.shoot(dir.x, dir.y, dir.z, 1.55F, 0.0F);
        level.addFreshEntity(bolt);
    }

    private static SpellProjectileEntity spawnConfiguredGrotBolt(
            ServerLevel level,
            GrotEntity grot,
            Vec3 spawnPos,
            Vec3 dir,
            EssenceType type,
            int tier,
            float damage,
            boolean medicBolt,
            @Nullable UUID targetUuid,
            boolean splitChild
    ) {
        SpellProjectileEntity bolt = new SpellProjectileEntity(level, grot);
        bolt.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        bolt.configureAsGrotBolt(
                type,
                resolveSecondaryAccentType(type),
                resolveGrotBoltArchetype(type),
                tier,
                damage,
                medicBolt,
                targetUuid
        );
        bolt.setSplitChild(splitChild);
        bolt.setMaxTravelDistance(splitChild ? 10.0D : 22.0D);
        bolt.setMaxFlightTicks(splitChild ? 26 : 65);

        if (isSilentType(type)) {
            bolt.setSilent(true);
        }
        if (isWallPhasingType(type)) {
            bolt.setWallPhasing(true);
        }
        if (isHomingType(type)) {
            bolt.setHomingGuidance(true);
        }
        if (!splitChild) {
            int pierces = resolveBonusPierces(type);
            if (pierces > 0) bolt.addBonusPierces(pierces);
            int bounces = resolveBounces(type);
            if (bounces > 0) bolt.setRemainingBounces(bounces);
        }

        float speed = resolveLaunchSpeed(type) * (splitChild ? 0.82F : 1.0F);
        if (usesBallisticMortarArc(type) && !splitChild) {
            bolt.setNoGravity(false);
            bolt.shoot(dir.x, dir.y, dir.z, speed, 0.8F);
        } else if (usesFluidArc(type) && !splitChild) {
            bolt.shoot(dir.x, dir.y, dir.z, speed, 0.5F);
            bolt.enableSlightFluidArc(type == EssenceType.ABYSS || type == EssenceType.AMBER);
        } else {
            bolt.setNoGravity(true);
            bolt.shoot(dir.x, dir.y, dir.z, speed, splitChild ? 1.5F : 0.4F);
        }

        level.addFreshEntity(bolt);
        return bolt;
    }

    private static void spawnImpactSplitChildren(
            ServerLevel level,
            SpellProjectileEntity parent,
            GrotEntity grot,
            EssenceType type,
            Vec3 origin,
            int count,
            float spreadDegrees
    ) {
        if (parent.isSplitChild()) return;
        Vec3 baseDir = parent.getDeltaMovement().lengthSqr() > 1.0E-4D
                ? parent.getDeltaMovement().normalize()
                : new Vec3(0.0D, 0.25D, 1.0D).normalize();
        int tier = Math.max(1, parent.getVisualPotencyTier() - 1);
        float childDmg = Math.max(1.5F, parent.getGrotBaseDamage() * 0.42F);
        for (int i = 0; i < count; i++) {
            float offset = count == 1 ? 0.0F : (-spreadDegrees + (2.0F * spreadDegrees * i / (count - 1)));
            Vec3 rotated = baseDir.yRot((float) Math.toRadians(offset));
            Vec3 dir = new Vec3(rotated.x, Math.max(0.14D, rotated.y + 0.12D), rotated.z).normalize();
            spawnConfiguredGrotBolt(level, grot, origin.add(dir.scale(0.35D)), dir, type, tier, childDmg, false, null, true);
        }
    }

    // =========================================================================
    // IN-FLIGHT TICK, HOMING & BOUNCE LOGIC
    // =========================================================================

    public static void steerGrotProjectile(ServerLevel level, SpellProjectileEntity proj) {
        Vec3 curVel = proj.getDeltaMovement();
        double speed = curVel.length();
        if (speed < 0.05D) return;

        GrotEntity grotOwner = proj.getOwner() instanceof GrotEntity g ? g : null;

        UUID assignedId = proj.getAssignedTargetUuid();
        if (assignedId != null) {
            Entity assigned = level.getEntity(assignedId);
            if (assigned instanceof LivingEntity liv
                    && liv.isAlive()
                    && !proj.hasAlreadyHitEntity(liv.getUUID())
                    && !(liv instanceof Player p && (p.isCreative() || p.isSpectator()))) {
                Vec3 desired = liv.getEyePosition().subtract(proj.position()).normalize().scale(speed);
                Vec3 blended = curVel.scale(0.74D).add(desired.scale(0.26D)).normalize().scale(speed);
                proj.setDeltaMovement(blended);
                proj.hasImpulse = true;
                return;
            }
            proj.setAssignedTargetUuid(null);
        }

        if (proj.isGrotMedicBolt() || grotOwner == null) {
            return;
        }

        List<LivingEntity> candidates = level.getEntitiesOfClass(
                LivingEntity.class,
                proj.getBoundingBox().inflate(8.0D),
                e -> e.isAlive()
                        && !proj.hasAlreadyHitEntity(e.getUUID())
                        && !isFriendlyToGrot(grotOwner, e)
                        && (e == grotOwner.getTarget()
                            || (!grotOwner.isTamed() && e instanceof Player p && !p.isCreative() && !p.isSpectator())
                            || (grotOwner.isTamed() && e instanceof Enemy))
        );
        if (candidates.isEmpty()) return;
        candidates.sort(Comparator.comparingDouble(proj::distanceToSqr));
        LivingEntity best = candidates.getFirst();
        Vec3 desired = best.getEyePosition().subtract(proj.position()).normalize().scale(speed);
        Vec3 blended = curVel.scale(0.76D).add(desired.scale(0.24D)).normalize().scale(speed);
        proj.setDeltaMovement(blended);
        proj.hasImpulse = true;
    }

    public static void redirectGrotBounce(ServerLevel level, SpellProjectileEntity proj, Vec3 fallbackDir) {
        double speed = Math.max(0.95D, proj.getDeltaMovement().length());
        GrotEntity grotOwner = proj.getOwner() instanceof GrotEntity g ? g : null;
        if (grotOwner != null) {
            List<LivingEntity> candidates = level.getEntitiesOfClass(
                    LivingEntity.class,
                    proj.getBoundingBox().inflate(8.5D),
                    e -> e.isAlive()
                            && !proj.hasAlreadyHitEntity(e.getUUID())
                            && !isFriendlyToGrot(grotOwner, e)
                            && (e == grotOwner.getTarget()
                                || (!grotOwner.isTamed() && e instanceof Player p && !p.isCreative() && !p.isSpectator())
                                || (grotOwner.isTamed() && e instanceof Enemy))
            );
            if (!candidates.isEmpty()) {
                candidates.sort(Comparator.comparingDouble(proj::distanceToSqr));
                LivingEntity next = candidates.getFirst();
                proj.setAssignedTargetUuid(next.getUUID());
                Vec3 aim = next.getEyePosition().subtract(proj.position()).normalize().scale(speed);
                proj.setDeltaMovement(aim);
                proj.hasImpulse = true;
                return;
            }
        }
        if (fallbackDir.lengthSqr() > 1.0E-4D) {
            proj.setDeltaMovement(fallbackDir.normalize().scale(speed));
            proj.hasImpulse = true;
        }
    }

    public static void onProjectileTick(ServerLevel level, SpellProjectileEntity proj) {
        if (proj.isGrotMedicBolt()) {
            if ((proj.tickCount & 1) == 0) {
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, proj.getX(), proj.getY(), proj.getZ(), 1, 0.08D, 0.08D, 0.08D, 0.01D);
            }
            return;
        }

        EssenceType type = proj.getGrotEssenceType();
        GrotEntity grotOwner = proj.getOwner() instanceof GrotEntity g ? g : null;

        // 1. Air / Slipstream Projectile Deflection along flight
        if ((type == EssenceType.AIR || type == EssenceType.AURA || type == EssenceType.ETHER || type == EssenceType.STORM)
                && proj.tickCount % 2 == 0) {
            for (Projectile incoming : level.getEntitiesOfClass(
                    Projectile.class,
                    proj.getBoundingBox().inflate(1.55D),
                    p -> p != proj && p.isAlive() && (grotOwner == null || p.getOwner() != grotOwner))) {
                if (incoming.getOwner() instanceof GrotEntity g && grotOwner != null && g.isTamed() == grotOwner.isTamed()) {
                    continue;
                }
                Vec3 push = incoming.position().subtract(proj.position());
                Vec3 away = (push.lengthSqr() > 1.0E-4D ? push.normalize() : new Vec3(0.0D, 0.5D, 0.0D)).scale(0.85D);
                incoming.setDeltaMovement(away.x, Math.max(0.25D, away.y), away.z);
                incoming.hasImpulse = true;
                level.sendParticles(ParticleTypes.GUST, incoming.getX(), incoming.getY(), incoming.getZ(), 1, 0.05D, 0.05D, 0.05D, 0.01D);
            }
        }

        // 2. Earth Quake Spire Ground-Hugging Fault Line
        if (type == EssenceType.EARTH) {
            BlockPos curPos = proj.blockPosition();
            BlockPos ground = null;
            for (int dy = -1; dy <= 12; dy++) {
                BlockPos check = curPos.below(dy);
                if (!level.getBlockState(check).getCollisionShape(level, check).isEmpty()
                        && level.getBlockState(check.above()).getCollisionShape(level, check.above()).isEmpty()) {
                    ground = check;
                    break;
                }
            }
            if (ground != null) {
                double targetY = ground.getY() + 1.18D;
                double nextY = proj.getY() + (targetY - proj.getY()) * 0.60D;
                Vec3 v = proj.getDeltaMovement();
                Vec3 horiz = new Vec3(v.x, 0.0D, v.z);
                if (horiz.lengthSqr() > 1.0E-4D) {
                    double spd = Math.max(horiz.length(), v.length() * 0.95D);
                    Vec3 hn = horiz.normalize();
                    proj.setDeltaMovement(hn.x * spd, 0.0D, hn.z * spd);
                    proj.hasImpulse = true;
                }
                proj.setPos(proj.getX(), nextY, proj.getZ());
                BlockState bs = level.getBlockState(ground);
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, bs.isAir() ? Blocks.STONE.defaultBlockState() : bs),
                        proj.getX(), ground.getY() + 1.08D, proj.getZ(), 2, 0.14D, 0.04D, 0.14D, 0.04D);
            }
        }

        // 3. Cryogenic Water Temporary Frost-Glaze & Projectile Chill
        if (proj.isInWater() && (type == EssenceType.FROZEN || type == EssenceType.GLACIAL
                || type == EssenceType.RIME || type == EssenceType.TERMINUS || type == EssenceType.FROST)) {
            freezeWaterTemporarily(level, proj.blockPosition(), 1);
        }

        // 4. Void / Singularity / Black-Hole Wake Pull
        if ((type == EssenceType.VOID || type == EssenceType.NULL_U || type == EssenceType.ESCHATON
                || type == EssenceType.SINGULARITY || type == EssenceType.VACUUM)
                && proj.tickCount % 3 == 0) {
            for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, proj.getBoundingBox().inflate(2.4D), LivingEntity::isAlive)) {
                if (grotOwner != null && isFriendlyToGrot(grotOwner, foe)) continue;
                if (foe instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
                Vec3 tug = proj.position().subtract(foe.position()).scale(0.16D);
                foe.setDeltaMovement(foe.getDeltaMovement().add(tug.x, 0.04D, tug.z));
                foe.hasImpulse = true;
            }
        }
    }

    public static void onProjectileExpired(ServerLevel level, SpellProjectileEntity proj) {
        if (proj.isGrotMedicBolt()) return;
        EssenceType type = proj.getGrotEssenceType();
        GrotEntity grotOwner = proj.getOwner() instanceof GrotEntity g ? g : null;
        if (grotOwner != null && !proj.isSplitChild()
                && (type == EssenceType.TAIGA || type == EssenceType.VAPOR || type == EssenceType.OASIS)) {
            spawnImpactSplitChildren(level, proj, grotOwner, type, proj.position(), 2, 22.0F);
        }
    }

    // =========================================================================
    // ENTITY & BLOCK IMPACT DISPATCH (ALL 92 ESSENCE TYPES!)
    // =========================================================================

    public static void onProjectileHitEntity(ServerLevel level, SpellProjectileEntity proj, Entity hit) {
        GrotEntity grot = proj.getOwner() instanceof GrotEntity g ? g : null;
        EssenceType type = proj.getGrotEssenceType();
        int tier = proj.getVisualPotencyTier();
        Vec3 impactPos = hit.position().add(0.0D, hit.getBbHeight() * 0.5D, 0.0D);

        if (proj.isGrotMedicBolt()) {
            if (hit instanceof GrotEntity ally && ally.isAlive()) {
                float healAmt = proj.getGrotBaseDamage();
                ally.heal(healAmt);
                ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0));
                if (type == EssenceType.OASIS || type == EssenceType.SPRING) {
                    ally.clearFire();
                    ally.setTicksFrozen(0);
                    ally.addEffect(new MobEffectInstance(holder(ModEffects.OASIS_RENEWAL), 120, 0));
                } else if (type == EssenceType.SPORE) {
                    ally.addEffect(new MobEffectInstance(holder(ModEffects.SPORE_CLARITY), 120, 0));
                } else if (type == EssenceType.AURA) {
                    ally.addEffect(new MobEffectInstance(holder(ModEffects.AURA_CREST), 120, 0));
                } else if (type == EssenceType.CELESTIAL || type == EssenceType.EMPYREAN || type == EssenceType.APOTHEOSIS || type == EssenceType.GENESIS) {
                    ally.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 160, 0));
                }
                level.sendParticles(ParticleTypes.HEART, ally.getX(), ally.getY(0.8D), ally.getZ(), 5, 0.25D, 0.25D, 0.25D, 0.02D);
                SpellParticleHelper.spawnImpactBurst(level, impactPos, type, EssenceType.VITAE, 1.1D, tier);
                level.playSound(null, ally.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 0.85F, 1.55F);
            }
            return;
        }

        Vec3 travel = proj.getDeltaMovement().lengthSqr() > 1.0E-4D
                ? proj.getDeltaMovement().normalize()
                : new Vec3(0.0D, 0.15D, 1.0D).normalize();

        if (!isSilentType(type)) {
            SpellWorldVfxManager.broadcastProjectileImpact(
                    level, impactPos, travel.scale(-1.0D), type, resolveSecondaryAccentType(type),
                    proj.isSplitChild() ? 0.72F : 1.05F, tier
            );
            SpellParticleHelper.spawnImpactBurst(
                    level, impactPos, type, resolveSecondaryAccentType(type),
                    proj.isSplitChild() ? 0.85D : 1.35D, tier
            );
        }

        if (hit instanceof LivingEntity target && target.isAlive()) {
            applyTypedSpellImpact(level, proj, grot, target, impactPos, travel, type, tier, proj.getGrotBaseDamage());
        }
    }

    public static void onProjectileHitBlock(ServerLevel level, SpellProjectileEntity proj, BlockHitResult blockHit) {
        if (proj.isGrotMedicBolt()) return;
        GrotEntity grot = proj.getOwner() instanceof GrotEntity g ? g : null;
        EssenceType type = proj.getGrotEssenceType();
        int tier = proj.getVisualPotencyTier();
        Vec3 hitPos = blockHit.getLocation();
        Vec3 normal = Vec3.atLowerCornerOf(blockHit.getDirection().getUnitVec3i());
        Vec3 travel = proj.getDeltaMovement().lengthSqr() > 1.0E-4D
                ? proj.getDeltaMovement().normalize()
                : new Vec3(0.0D, -1.0D, 0.0D);

        if (!isSilentType(type)) {
            SpellWorldVfxManager.broadcastProjectileImpact(
                    level, hitPos, normal, type, resolveSecondaryAccentType(type),
                    proj.isSplitChild() ? 0.70F : 1.05F, tier
            );
            SpellParticleHelper.spawnImpactBurst(
                    level, hitPos, type, resolveSecondaryAccentType(type),
                    proj.isSplitChild() ? 0.85D : 1.35D, tier
            );
        }

        // Splash-capable & zone-spawning typings also trigger radial/environmental effects on block impact!
        switch (type) {
            case WATER, STORM, FLOW -> {
                extinguishOpenFlames(level, blockHit.getBlockPos(), 2);
                splashAoEDamage(level, grot, hitPos, 2.2D, type, proj.getGrotBaseDamage() * 0.65F, foe -> {
                    foe.clearFire();
                    SpellLingeringZoneManager.applySoaked(foe, 140);
                });
            }
            case FROZEN, GLACIAL, RIME, TERMINUS, FROST -> {
                freezeWaterTemporarily(level, blockHit.getBlockPos(), 2);
                splashAoEDamage(level, grot, hitPos, 2.0D, type, proj.getGrotBaseDamage() * 0.60F, foe ->
                        foe.setTicksFrozen(Math.min(foe.getTicksRequiredToFreeze() + 50, foe.getTicksFrozen() + 60)));
            }
            case NETHER, MAGMA, PYRE, OBLIVION, CATACLYSM, RADIANT_FIRE -> {
                level.sendParticles(ParticleTypes.LAVA, hitPos.x, hitPos.y + 0.2D, hitPos.z, 8, 0.35D, 0.2D, 0.35D, 0.04D);
                splashAoEDamage(level, grot, hitPos, 2.3D, type, proj.getGrotBaseDamage() * 0.68F, foe -> foe.igniteForSeconds(4));
                if (grot != null && type == EssenceType.MAGMA && grot.getSize() >= 2) {
                    spawnImpactSplitChildren(level, proj, grot, type, hitPos, 2, 32.0F);
                }
            }
            case SPORE, MIASMA -> spawnTemporaryToxicCloud(level, grot, hitPos, type, 60);
            case VOID, NULL_U, SINGULARITY, VACUUM, ESCHATON, UMBRAL_WATER, ABYSS -> {
                SpellWorldVfxManager.broadcastVacuumSphere(level, hitPos.add(0.0D, 0.35D, 0.0D), 2.8D, true, type, resolveSecondaryAccentType(type), 36, tier);
                pullHostilesToward(level, grot, hitPos, 3.2D, 0.52D);
            }
            case NULL_R, APOTHEOSIS, ENTROPICA, EQUINOX -> {
                SpellWorldVfxManager.broadcastRadialNova(level, hitPos.add(0.0D, 0.2D, 0.0D), 2.6D, type, resolveSecondaryAccentType(type), tier);
                splashAoEDamage(level, grot, hitPos, 2.5D, type, proj.getGrotBaseDamage() * 0.65F, foe ->
                        foe.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 45, 0)));
            }
            case GROWTH -> bonemealFloraSafely(level, blockHit.getBlockPos());
            case HEAT -> meltSnowSafely(level, blockHit.getBlockPos(), 1);
            case OASIS, SPRING, GENESIS -> healNearbyAlliedGrots(level, grot, hitPos, 3.5D, 3.0F);
            default -> {
                // Near-miss 55% splash within 1.6m so aimed Grot bolts hitting right at a target's feet still graze!
                if (!proj.isSplitChild()) {
                    splashAoEDamage(level, grot, hitPos, 1.6D, type, proj.getGrotBaseDamage() * 0.55F, foe ->
                            pushTarget(level, foe, travel, 0.25D, 0.14D));
                }
            }
        }
    }

    /**
     * Exhaustive 92-case Materia Spell Impact Engine — every single {@link EssenceType} enum value
     * has its own explicit, spell-authentic ranged effect!
     */
    private static void applyTypedSpellImpact(
            ServerLevel level,
            SpellProjectileEntity proj,
            @Nullable GrotEntity grot,
            LivingEntity target,
            Vec3 impactPos,
            Vec3 travel,
            EssenceType type,
            int tier,
            float baseDamage
    ) {
        switch (type) {
            // =================================================================
            // 1. REGULAR
            // =================================================================
            case REGULAR -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.REGULAR, baseDamage, false);
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 50, 0));
                pushTarget(level, target, travel, 0.42D, 0.20D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.HOSTILE, 0.75F, 1.25F);
            }

            // =================================================================
            // 2–13. PRIMORDIAL BASE TYPES (Sections 6.2 – 6.13)
            // =================================================================
            case AIR -> {
                // Turbulence Spiral: howling gale launch + fire extinguish!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.AIR, baseDamage, true);
                target.clearFire();
                pushTarget(level, target, travel, 1.05D, 0.58D);
                SpellWorldVfxManager.broadcastGeyserPlume(level, target.position(), 1.2D, 3.2D, EssenceType.AIR, null, 40, tier);
                level.sendParticles(ParticleTypes.GUST, impactPos.x, impactPos.y, impactPos.z, 3, 0.25D, 0.20D, 0.25D, 0.02D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.HOSTILE, 0.85F, 1.15F);
            }
            case WATER -> {
                // Hydro-Cannon Slug: soaking splash + douse fire + hydro pushback!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.WATER, baseDamage, true);
                target.clearFire();
                SpellLingeringZoneManager.applySoaked(target, 160);
                extinguishOpenFlames(level, target.blockPosition(), 2);
                pushTarget(level, target, travel, 0.68D, 0.24D);
                level.sendParticles(ParticleTypes.SPLASH, impactPos.x, impactPos.y, impactPos.z, 18, 0.45D, 0.30D, 0.45D, 0.08D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.HOSTILE, 0.75F, 1.25F);
            }
            case NATURE -> {
                // Thorned Briar Seed: Nature puncture + Poison + 1.5s Briar Root!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.NATURE, baseDamage, true);
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
                applyBriarRoot(level, target, 30);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.HOSTILE, 0.85F, 0.85F);
            }
            case EARTH -> {
                // Quake Spire: fault-line stone spike shreds 2 Armor & pops target upward!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.EARTH, baseDamage * 1.08F, true);
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 2.0D, 0.0D, 120L);
                launchTargetUpward(level, target, 0.68D);
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.POINTED_DRIPSTONE.defaultBlockState()),
                        impactPos.x, target.getY() + 0.15D, impactPos.z, 16, 0.30D, 0.20D, 0.30D, 0.08D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.DRIPSTONE_BLOCK_BREAK, SoundSource.HOSTILE, 0.85F, 0.82F);
            }
            case FROZEN -> {
                // Cryo-Shard: Powder-Snow freeze buildup + 50% movement speed sap!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.FROZEN, baseDamage, true);
                addFreezeTicks(target, 90);
                SpellCombatReactionEngine.applyTimedMovementSpeedSap(target, level, 0.50D, 60L);
                freezeWaterTemporarily(level, target.blockPosition(), 1);
                level.sendParticles(ParticleTypes.SNOWFLAKE, impactPos.x, impactPos.y, impactPos.z, 12, 0.30D, 0.30D, 0.30D, 0.04D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 0.75F, 1.45F);
            }
            case NETHER -> {
                // Netherfire Comet: fiery blast splash + 5s ignition!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.NETHER, baseDamage * 1.08F, true);
                target.igniteForSeconds(5);
                splashAoEDamage(level, grot, impactPos, 2.2D, EssenceType.NETHER, baseDamage * 0.45F, foe -> {
                    if (foe != target) foe.igniteForSeconds(3);
                });
                level.sendParticles(ParticleTypes.FLAME, impactPos.x, impactPos.y, impactPos.z, 16, 0.45D, 0.35D, 0.45D, 0.06D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 0.80F, 1.15F);
            }
            case RADIANT -> {
                // Dawn Star Bolt: reveals stealth, flashes Blindness, and smites Undead!
                float smite = target.getType().is(EntityTypeTags.UNDEAD) ? 1.35F : 1.0F;
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.RADIANT, baseDamage * smite, true);
                target.removeEffect(MobEffects.INVISIBILITY);
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 35, 0));
                if (target.getType().is(EntityTypeTags.UNDEAD)) {
                    target.igniteForSeconds(5);
                }
                level.sendParticles(ParticleTypes.END_ROD, impactPos.x, impactPos.y, impactPos.z, 14, 0.30D, 0.30D, 0.30D, 0.06D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 0.85F, 1.50F);
            }
            case UMBRAL -> {
                // Shadow Snare Needle: silent shadow pin + Blindness!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.UMBRAL, baseDamage, true);
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                UmbralSpellMutationHandler.pinEntityShadowToFloor(level, target, 36, tier);
                level.sendParticles(ParticleTypes.SQUID_INK, impactPos.x, impactPos.y, impactPos.z, 8, 0.25D, 0.25D, 0.25D, 0.03D);
            }
            case UNDEAD -> {
                // Ossuary Cursed Skull: shattering bone skull + Wither + Hunger!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.UNDEAD, baseDamage, true);
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 70, 0));
                target.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 0));
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()),
                        impactPos.x, impactPos.y, impactPos.z, 14, 0.30D, 0.28D, 0.30D, 0.08D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.SKELETON_HURT, SoundSource.HOSTILE, 0.75F, 0.85F);
            }
            case VOID -> {
                // Singularity Rift Orb: inward vacuum implosion + Void Tear!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.VOID, baseDamage, true);
                target.addEffect(new MobEffectInstance(holder(ModEffects.VOID_TEAR), 60, 0));
                SpellWorldVfxManager.broadcastVacuumSphere(level, impactPos, 2.6D, true, EssenceType.VOID, null, 36, tier);
                pullHostilesToward(level, grot, impactPos, 3.0D, 0.55D);
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, impactPos.x, impactPos.y, impactPos.z, 14, 0.28D, 0.28D, 0.28D, 0.06D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.75F, 0.80F);
            }
            case ARID -> {
                // Desiccating Dust-Devil Dart: sandstone grit Blindness + Hunger desiccation + gust push!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.ARID, baseDamage, true);
                target.clearFire();
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 45, 0));
                target.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 1));
                pushTarget(level, target, travel, 0.85D, 0.28D);
                level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SANDSTONE.defaultBlockState()),
                        impactPos.x, impactPos.y, impactPos.z, 16, 0.32D, 0.28D, 0.32D, 0.08D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.SAND_BREAK, SoundSource.HOSTILE, 0.85F, 0.92F);
            }
            case LIGHTNING -> {
                // Voltaic Ball-Lightning: Paralyzed stun + bonus vs wet + 1-target chain arc!
                float wetMult = SpellLingeringZoneManager.isEntityWetOrSoaked(target) ? 1.45F : 1.0F;
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.LIGHTNING, baseDamage * wetMult, true);
                target.addEffect(new MobEffectInstance(holder(ModEffects.PARALYZED), 20, 0));
                chainElectricArc(level, grot, target, EssenceType.LIGHTNING, tier, baseDamage * 0.55F, 1);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, impactPos.x, impactPos.y, impactPos.z, 16, 0.30D, 0.28D, 0.30D, 0.12D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.HOSTILE, 0.55F, 1.65F);
            }

            // =================================================================
            // 14–21. TIER 1 ELEMENTAL FUSIONS (Sections 6.14 – 6.21)
            // =================================================================
            case MAGMA -> {
                // Pyroclastic Magma Boulder: molten splatter, 6s fire, 2 Armor shred & ember split!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.MAGMA, baseDamage * 1.10F, true);
                target.igniteForSeconds(6);
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 2.0D, 0.0D, 100L);
                level.sendParticles(ParticleTypes.LAVA, impactPos.x, impactPos.y, impactPos.z, 14, 0.45D, 0.30D, 0.45D, 0.07D);
                if (grot != null && grot.getSize() >= 2 && !proj.isSplitChild()) {
                    spawnImpactSplitChildren(level, proj, grot, EssenceType.MAGMA, impactPos, 2, 30.0F);
                }
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 0.65F, 1.15F);
            }
            case STORM -> {
                // Tempest Squall Vortex: heavy squall knockback, Soaked, fire douse & static pop if wet!
                boolean alreadyWet = SpellLingeringZoneManager.isEntityWetOrSoaked(target);
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.STORM, baseDamage * (alreadyWet ? 1.25F : 1.0F), true);
                target.clearFire();
                SpellLingeringZoneManager.applySoaked(target, 180);
                pushTarget(level, target, travel, 1.15D, 0.38D);
                if (alreadyWet) {
                    target.addEffect(new MobEffectInstance(holder(ModEffects.PARALYZED), 16, 0));
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, impactPos.x, impactPos.y, impactPos.z, 10, 0.3D, 0.3D, 0.3D, 0.1D);
                }
                level.sendParticles(ParticleTypes.SPLASH, impactPos.x, impactPos.y, impactPos.z, 16, 0.45D, 0.35D, 0.45D, 0.10D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.HOSTILE, 0.85F, 0.90F);
            }
            case GLACIAL -> {
                // Glacial Ice-Lance: triple freeze buildup on wet targets + Slowness III + 60% speed sap!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.GLACIAL, baseDamage * 1.05F, true);
                int freezeAdd = SpellLingeringZoneManager.isEntityWetOrSoaked(target) ? 165 : 70;
                addFreezeTicks(target, freezeAdd);
                SpellCombatReactionEngine.applyTimedMovementSpeedSap(target, level, 0.60D, 60L);
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2));
                level.sendParticles(ParticleTypes.SNOWFLAKE, impactPos.x, impactPos.y, impactPos.z, 14, 0.30D, 0.30D, 0.30D, 0.05D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 0.85F, 1.30F);
            }
            case OVERGROWTH -> {
                // Strangling Briar Pod: 2.0s root snare + botanical sap mend to Grot!
                float dealt = SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.OVERGROWTH, baseDamage, true);
                applyBriarRoot(level, target, 40);
                if (grot != null && dealt > 0.0F) {
                    grot.heal(Math.max(1.0F, dealt * 0.25F));
                }
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.VINE_STEP, SoundSource.HOSTILE, 0.95F, 0.80F);
            }
            case DUST -> {
                // Abrasive Choking Pod: Blindness + Haze + stacking Armor Erosion!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.DUST, baseDamage, true);
                target.clearFire();
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0));
                target.addEffect(new MobEffectInstance(holder(ModEffects.HAZE), 80, 0));
                DustSpellMutationHandler.stackArmorErosionPublic(target, 2, 120);
                pushTarget(level, target, travel, 0.75D, 0.25D);
                level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
                        impactPos.x, impactPos.y, impactPos.z, 18, 0.35D, 0.30D, 0.35D, 0.08D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.SAND_BREAK, SoundSource.HOSTILE, 0.85F, 1.15F);
            }
            case SPORE -> {
                // Mycelial Puffball Pod: Poison + Nausea + 3s lingering toxic spore cloud!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.SPORE, baseDamage, true);
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 70, 1));
                target.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 70, 0));
                if (!proj.isSplitChild()) {
                    spawnTemporaryToxicCloud(level, grot, impactPos, EssenceType.SPORE, 60);
                }
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.SPORE_BLOSSOM_PLACE, SoundSource.HOSTILE, 0.85F, 1.15F);
            }
            case TAIGA -> {
                // Hardened Frost-Resin Spike: boreal chill + sticky sap pin!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.TAIGA, baseDamage, true);
                addFreezeTicks(target, 65);
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 55, 2));
                EntityHelper.getPersistentData(target).putLong(SpellLingeringZoneManager.TAG_TAIGA_SAP_PIN_UNTIL, level.getGameTime() + 45L);
                EntityHelper.getPersistentData(target).putLong(SpellLingeringZoneManager.TAG_NO_JUMP_UNTIL, level.getGameTime() + 45L);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.HOSTILE, 0.85F, 1.10F);
            }
            case OASIS -> {
                // Succulent Reservoir Seed: soaking hydro hit + Oasis splash mend for nearby packmates!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.OASIS, baseDamage, true);
                target.clearFire();
                SpellLingeringZoneManager.applySoaked(target, 140);
                pushTarget(level, target, travel, 0.55D, 0.22D);
                healNearbyAlliedGrots(level, grot, impactPos, 4.0D, 2.5F);
                level.sendParticles(ParticleTypes.SPLASH, impactPos.x, impactPos.y, impactPos.z, 12, 0.35D, 0.25D, 0.35D, 0.06D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.BUCKET_EMPTY, SoundSource.HOSTILE, 0.70F, 1.35F);
            }

            // =================================================================
            // 22–25. VITAL FUSIONS (Sections 6.22 – 6.25)
            // =================================================================
            case VITAE -> {
                // Cellular Pulse Helix: Weakness + Vitae disorientation + cellular self/pack mend!
                float dealt = SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.VITAE, baseDamage, true);
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 70, 0));
                EntityHelper.getPersistentData(target).putLong(SpellLingeringZoneManager.TAG_VITAE_DISORIENTED_UNTIL, level.getGameTime() + 60L);
                if (grot != null && dealt > 0.0F) {
                    grot.heal(Math.max(1.5F, dealt * 0.30F));
                    level.sendParticles(ParticleTypes.HEART, grot.getX(), grot.getY(0.8D), grot.getZ(), 2, 0.2D, 0.2D, 0.2D, 0.02D);
                }
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 0.75F, 1.40F);
            }
            case BLOOD -> {
                // Sanguine Coagulation Needle: Bleeding hemorrhage + 35% vampiric lifesteal to Grot!
                float dealt = SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.BLOOD, baseDamage * 1.05F, true);
                target.addEffect(new MobEffectInstance(holder(ModEffects.BLEEDING), 80, 0));
                if (grot != null && dealt > 0.0F) {
                    grot.heal(dealt * 0.35F);
                    grot.addEffect(new MobEffectInstance(holder(ModEffects.SANGUINE_VIGOR), 100, 0));
                }
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.TRIDENT_HIT, SoundSource.HOSTILE, 0.75F, 1.35F);
            }
            case AURA -> {
                // Prana Slipstream Spiral: chakra wind push + grants Aura Crest agility to Grot!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.AURA, baseDamage, true);
                pushTarget(level, target, travel, 0.90D, 0.36D);
                if (grot != null) {
                    grot.addEffect(new MobEffectInstance(holder(ModEffects.AURA_CREST), 100, 0));
                }
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.HOSTILE, 0.75F, 1.35F);
            }
            case AMBER -> {
                // Fossilizing Resin Globule: sticky resin Slowness III + jump-lock + Amber Absorption carapace!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.AMBER, baseDamage, true);
                SpellCombatReactionEngine.applyTimedMovementSpeedSap(target, level, 0.50D, 60L);
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 65, 2));
                EntityHelper.getPersistentData(target).putLong(SpellLingeringZoneManager.TAG_NO_JUMP_UNTIL, level.getGameTime() + 65L);
                if (grot != null) {
                    grot.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 120, 0));
                }
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.HONEY_BLOCK_PLACE, SoundSource.HOSTILE, 0.85F, 0.95F);
            }

            // =================================================================
            // 26–41. ETHEREAL & PARADOX FUSIONS (Sections 6.26 – 6.39 + Aureole & Vesper)
            // =================================================================
            case ECLIPSE -> {
                // Penumbra Crescent Scythe: purges beneficial buff + Blindness + Glowing!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.ECLIPSE, baseDamage * 1.05F, true);
                purgeOneBeneficialEffect(target);
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0));
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.HOSTILE, 0.65F, 1.45F);
            }
            case BLIGHT -> {
                // Necro-Spore Blight Pod: Poison II + Wither I + 1.5 Armor shred!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.BLIGHT, baseDamage, true);
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 65, 1));
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 50, 0));
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 1.5D, 0.0D, 100L);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.BOGGED_HURT, SoundSource.HOSTILE, 0.75F, 0.90F);
            }
            case ASTRAL -> {
                // Starfall Comet Bolt: brief Paralyzed spark + low-gravity Weightlessness pop!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.ASTRAL, baseDamage * 1.05F, true);
                target.addEffect(new MobEffectInstance(holder(ModEffects.PARALYZED), 15, 0));
                target.addEffect(new MobEffectInstance(holder(ModEffects.WEIGHTLESSNESS), 45, 0));
                launchTargetUpward(level, target, 0.46D);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, impactPos.x, impactPos.y, impactPos.z, 12, 0.28D, 0.28D, 0.28D, 0.08D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.AMETHYST_CLUSTER_HIT, SoundSource.HOSTILE, 0.85F, 1.35F);
            }
            case SOULFIRE -> {
                // Soulflame Seeking Skull: cyan Soulfire burn + 25% soul-siphon heal to Grot!
                float dealt = SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.SOULFIRE, baseDamage * 1.05F, true);
                target.igniteForSeconds(5);
                EntityHelper.getPersistentData(target).putLong(SpellLingeringZoneManager.TAG_SOULFIRE_BURN_UNTIL, level.getGameTime() + 100L);
                if (grot != null && dealt > 0.0F) {
                    grot.heal(dealt * 0.25F);
                }
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, impactPos.x, impactPos.y, impactPos.z, 14, 0.28D, 0.30D, 0.28D, 0.04D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.SOUL_ESCAPE.value(), SoundSource.HOSTILE, 0.85F, 1.15F);
            }
            case VAPOR -> {
                // Superheated Geyser Orb: scalding steam Blindness + Soaked + geyser updraft pop!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.VAPOR, baseDamage, true);
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0));
                SpellLingeringZoneManager.applySoaked(target, 130);
                launchTargetUpward(level, target, 0.50D);
                level.sendParticles(ParticleTypes.CLOUD, impactPos.x, impactPos.y, impactPos.z, 16, 0.40D, 0.35D, 0.40D, 0.05D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 0.80F, 1.35F);
            }
            case NULL_R -> {
                // White-Hole Repulsion Orb: buff purge + Blindness flash + violent outward repulsion!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.NULL_R, baseDamage * 1.08F, true);
                purgeOneBeneficialEffect(target);
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0));
                pushTarget(level, target, travel, 1.20D, 0.36D);
                level.sendParticles(ParticleTypes.END_ROD, impactPos.x, impactPos.y, impactPos.z, 14, 0.28D, 0.28D, 0.28D, 0.05D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 0.70F, 1.65F);
            }
            case NULL_U -> {
                // Black-Hole Erasure Orb: silent inward pull + Blindness + Arcane Silence!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.NULL_U, baseDamage * 1.08F, true);
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 55, 0));
                SpellLingeringZoneManager.applyArcaneSilence(target, 55);
                pushTarget(level, target, travel.scale(-1.0D), 0.78D, 0.20D);
                level.sendParticles(ParticleTypes.SQUID_INK, impactPos.x, impactPos.y, impactPos.z, 10, 0.25D, 0.25D, 0.25D, 0.03D);
            }
            case DAWN -> {
                // Solar Horizon Javelin: sunrise knockback + Glowing reveal + Undead ignition!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.DAWN, baseDamage * 1.05F, true);
                target.removeEffect(MobEffects.INVISIBILITY);
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
                if (target.getType().is(EntityTypeTags.UNDEAD)) {
                    target.igniteForSeconds(5);
                }
                pushTarget(level, target, travel, 1.15D, 0.36D);
                level.sendParticles(ParticleTypes.END_ROD, impactPos.x, impactPos.y, impactPos.z, 12, 0.26D, 0.26D, 0.26D, 0.04D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.TRIDENT_RETURN, SoundSource.HOSTILE, 0.75F, 1.45F);
            }
            case AUREOLE -> {
                // Luminous Halo Chakram: sunlit Levitation lift + Glowing + 1.5 Armor shred + Undead smite!
                float smite = target.getType().is(EntityTypeTags.UNDEAD) ? 1.35F : 1.0F;
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.AUREOLE, baseDamage * smite, true);
                target.removeEffect(MobEffects.INVISIBILITY);
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
                target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 22, 0));
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 1.5D, 0.0D, 100L);
                if (target.getType().is(EntityTypeTags.UNDEAD)) target.igniteForSeconds(4);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 0.80F, 1.60F);
            }
            case VESPER -> {
                // Eventide Dusk Wind-Blade: silent twilight hush + Slowness II + Blindness + aggro break!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.VESPER, baseDamage, true);
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 70, 1));
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 45, 0));
                target.addEffect(new MobEffectInstance(holder(ModEffects.DAMPENING), 80, 0));
                if (target instanceof Mob mob && mob.getTarget() == grot) {
                    mob.setTarget(null);
                }
            }
            case ABYSS -> {
                // Crushing Trench Depth-Charge: Gravitational Crush + Soaked + Blindness + undertow pull!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.ABYSS, baseDamage * 1.06F, true);
                target.addEffect(new MobEffectInstance(holder(ModEffects.GRAVITATIONAL_CRUSH), 45, 0));
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 55, 0));
                SpellLingeringZoneManager.applySoaked(target, 140);
                pushTarget(level, target, travel.scale(-1.0D), 0.65D, 0.16D);
                level.sendParticles(ParticleTypes.SQUID_INK, impactPos.x, impactPos.y, impactPos.z, 10, 0.25D, 0.25D, 0.25D, 0.03D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 0.45F, 1.45F);
            }
            case AEGIS -> {
                // Gilded Pavise Battering Bolt: 2 Armor shred + shield bash knockback + Bastion Poise to Grot!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.AEGIS, baseDamage * 1.06F, true);
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 2.0D, 0.0D, 100L);
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 45, 2));
                pushTarget(level, target, travel, 0.95D, 0.28D);
                if (grot != null) {
                    grot.addEffect(new MobEffectInstance(holder(ModEffects.BASTION_POISE), 100, 0));
                }
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.SHIELD_BLOCK.value(), SoundSource.HOSTILE, 0.85F, 1.15F);
            }
            case AURORA -> {
                // Boreal Ribbon Lance: Glowing + Paralyzed aurora lock + deep freeze!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.AURORA, baseDamage * 1.06F, true);
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
                target.addEffect(new MobEffectInstance(holder(ModEffects.PARALYZED), 25, 0));
                addFreezeTicks(target, 80);
                level.sendParticles(ParticleTypes.SNOWFLAKE, impactPos.x, impactPos.y, impactPos.z, 10, 0.25D, 0.25D, 0.25D, 0.04D);
                level.sendParticles(ParticleTypes.END_ROD, impactPos.x, impactPos.y, impactPos.z, 8, 0.25D, 0.25D, 0.25D, 0.04D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 0.85F, 1.45F);
            }
            case MIRAGE -> {
                // Refractive Sand Javelin: Double Vision + Blindness + Mirage confusion + Grot Mirage Phasing!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.MIRAGE, baseDamage, true);
                target.addEffect(new MobEffectInstance(holder(ModEffects.DOUBLE_VISION), 80, 0));
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 45, 0));
                SpellLingeringZoneManager.applyMirageTraitorFrenzy(target, 60);
                if (grot != null) {
                    grot.addEffect(new MobEffectInstance(holder(ModEffects.MIRAGE_PHASING), 80, 0));
                }
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.HOSTILE, 0.75F, 1.35F);
            }
            case WRAITH -> {
                // Phantasmal Wraith Skull: wall-phasing spectral curse with Arcane Silence + Wither + Slowness!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.WRAITH, baseDamage * 1.05F, true);
                SpellLingeringZoneManager.applyArcaneSilence(target, 60);
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.PHANTOM_BITE, SoundSource.HOSTILE, 0.75F, 0.90F);
            }
            case BARROW -> {
                // Crypt Tombstone Boulder: 2.5 Armor shred + Slowness II + Mining Fatigue!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.BARROW, baseDamage * 1.08F, true);
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 2.5D, 0.0D, 110L);
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 65, 1));
                target.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 80, 0));
                pushTarget(level, target, travel, 0.70D, 0.22D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.DEEPSLATE_BRICKS_BREAK, SoundSource.HOSTILE, 0.90F, 0.80F);
            }

            // =================================================================
            // 42–50. TIER 3 TRINITY FUSIONS (Sections 6.40 – 6.48)
            // =================================================================
            case PYRE -> {
                // Unquenchable Hearthfire Orb: roaring wildfire splash + water-proof Unquenchable Fire + 2 Armor shred!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.PYRE, baseDamage * 1.10F, true);
                target.igniteForSeconds(5);
                EntityHelper.getPersistentData(target).putLong(SpellLingeringZoneManager.TAG_UNQUENCHABLE_FIRE_UNTIL, level.getGameTime() + 100L);
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 2.0D, 0.0D, 100L);
                level.sendParticles(ParticleTypes.FLAME, impactPos.x, impactPos.y, impactPos.z, 18, 0.45D, 0.35D, 0.45D, 0.07D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 0.85F, 0.85F);
            }
            case PENUMBRA -> {
                // Total Eclipse Bolt: Blindness + buff purge + gravitational twilight pull!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.PENUMBRA, baseDamage * 1.08F, true);
                purgeOneBeneficialEffect(target);
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
                pushTarget(level, target, travel.scale(-1.0D), 0.60D, 0.18D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.HOSTILE, 0.65F, 1.40F);
            }
            case RIME -> {
                // Hoarfrost Permafrost Javelin: solid permafrost root + heavy freeze ticks!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.RIME, baseDamage * 1.08F, true);
                addFreezeTicks(target, 95);
                applyBriarRoot(level, target, 35);
                level.sendParticles(ParticleTypes.SNOWFLAKE, impactPos.x, impactPos.y, impactPos.z, 16, 0.35D, 0.30D, 0.35D, 0.05D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 0.85F, 1.55F);
            }
            case SPRING -> {
                // Vernal Aquifer Orb: Soaked + Undead smite (1.4x) + soothing Regeneration splash for packmates!
                float smite = target.getType().is(EntityTypeTags.UNDEAD) ? 1.40F : 1.0F;
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.SPRING, baseDamage * smite, true);
                SpellLingeringZoneManager.applySoaked(target, 150);
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 1));
                healNearbyAlliedGrots(level, grot, impactPos, 4.5D, 3.5F);
                level.sendParticles(ParticleTypes.CHERRY_LEAVES, impactPos.x, impactPos.y, impactPos.z, 10, 0.35D, 0.30D, 0.35D, 0.04D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.PLAYER_SPLASH, SoundSource.HOSTILE, 0.70F, 1.40F);
            }
            case STATIC -> {
                // Dielectric Mortar Orb: Paralyzed stun + 2-target chain lightning arcs!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.STATIC, baseDamage * 1.08F, true);
                target.addEffect(new MobEffectInstance(holder(ModEffects.PARALYZED), 25, 0));
                chainElectricArc(level, grot, target, EssenceType.STATIC, tier, baseDamage * 0.55F, 2);
                if (grot != null) {
                    grot.addEffect(new MobEffectInstance(holder(ModEffects.GALVANIC_SURGE), 100, 0));
                }
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 0.50F, 1.70F);
            }
            case SYLVAN -> {
                // Elderwood Sun-Javelin: roots target + 2 Armor shred + Undead smite!
                float smite = target.getType().is(EntityTypeTags.UNDEAD) ? 1.40F : 1.0F;
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.SYLVAN, baseDamage * smite, true);
                applyBriarRoot(level, target, 40);
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 2.0D, 0.0D, 110L);
                level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, impactPos.x, impactPos.y, impactPos.z, 12, 0.45D, 0.30D, 0.45D, 0.04D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.WOOD_BREAK, SoundSource.HOSTILE, 0.80F, 1.10F);
            }
            case MIASMA -> {
                // Swampland Gas Pod: buff strip + toxic geyser launch + Poison II + Nausea + lingering miasma!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.MIASMA, baseDamage * 1.08F, true);
                purgeOneBeneficialEffect(target);
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 70, 1));
                target.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 70, 0));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 70, 0));
                launchTargetUpward(level, target, 0.55D);
                if (!proj.isSplitChild()) {
                    spawnTemporaryToxicCloud(level, grot, impactPos, EssenceType.MIASMA, 60);
                }
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, SoundSource.HOSTILE, 0.85F, 0.85F);
            }
            case GENESIS -> {
                // Primordial Dawn-Tear: 2 Armor shred + dark/undead smite + pack Regeneration pulse!
                float smite = ApexEschatonSingularityHelper.isDarkUndeadOrAbyssal(target) ? 1.40F : 1.0F;
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.GENESIS, baseDamage * smite, true);
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 2.0D, 0.0D, 110L);
                healNearbyAlliedGrots(level, grot, impactPos, 5.0D, 4.0F);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 0.55F, 1.65F);
            }
            case OBLIVION -> {
                // Stygian Annihilation Skull: Wither II + Unquenchable Fire + 2.5 Armor shred!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.OBLIVION, baseDamage * 1.12F, true);
                target.igniteForSeconds(5);
                EntityHelper.getPersistentData(target).putLong(SpellLingeringZoneManager.TAG_UNQUENCHABLE_FIRE_UNTIL, level.getGameTime() + 100L);
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 65, 1));
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 2.5D, 0.0D, 120L);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, impactPos.x, impactPos.y, impactPos.z, 12, 0.45D, 0.30D, 0.45D, 0.04D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.WITHER_SHOOT, SoundSource.HOSTILE, 0.65F, 0.85F);
            }

            // =================================================================
            // 51–52. CATALYSTS (Sections 6.49 & 6.53)
            // =================================================================
            case CHIMERA -> {
                // Polymorphic Flux Bolt: rolls 2 distinct chaotic elemental surges on impact!
                EssenceType[] pool = {EssenceType.NETHER, EssenceType.FROZEN, EssenceType.LIGHTNING, EssenceType.AIR, EssenceType.NATURE, EssenceType.VOID};
                int idxA = level.random.nextInt(pool.length);
                int idxB = (idxA + 1 + level.random.nextInt(pool.length - 1)) % pool.length;
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, pool[idxA], baseDamage * 1.08F, true);
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 2.0D, 0.0D, 100L);
                applyChimeraSubEffect(level, target, travel, pool[idxA]);
                applyChimeraSubEffect(level, target, travel, pool[idxB]);
                level.sendParticles(ParticleTypes.ENCHANTED_HIT, impactPos.x, impactPos.y, impactPos.z, 16, 0.35D, 0.35D, 0.35D, 0.08D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 0.85F, 1.20F);
            }
            case PRISMATIC -> {
                // Oscillating Light-Disc Chakram: ricochets up to 3 times, shredding 2 Armor & blinding on final flash!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.PRISMATIC, baseDamage * 1.08F, true);
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 2.0D, 0.0D, 120L);
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 90, 0));
                if (proj.getRemainingBounces() <= 0) {
                    SpellWorldVfxManager.broadcastRadialNova(level, impactPos, 3.0D, EssenceType.PRISMATIC, EssenceType.RADIANT, tier);
                    target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 45, 0));
                    healNearbyAlliedGrots(level, grot, impactPos, 5.0D, 4.0F);
                }
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 0.85F, 1.55F);
            }

            // =================================================================
            // 53–61. APEX (Tier 4), ESCHATON (Tier 5) & SINGULARITY (Tier 6)
            // =================================================================
            case AETHER -> {
                // Fourfold Elemental Meteorite: Soaked + scorch + Levitation updraft + 2.5 Armor shred!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.AETHER, baseDamage, true);
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 2.5D, 0.0D, 120L);
                SpellLingeringZoneManager.applySoaked(target, 120);
                target.igniteForSeconds(3);
                target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 28, 0));
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.HOSTILE, 0.85F, 1.05F);
            }
            case ENTROPIC -> {
                // Sanguine-Void Decay Orb: Wither II + Bleeding + 2.5 Armor shred + 30% lifesteal!
                float dealt = SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.ENTROPIC, baseDamage, true);
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 2.5D, 0.0D, 120L);
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 65, 1));
                target.addEffect(new MobEffectInstance(holder(ModEffects.BLEEDING), 70, 0));
                pushTarget(level, target, travel.scale(-1.0D), 0.55D, 0.16D);
                if (grot != null && dealt > 0.0F) grot.heal(dealt * 0.30F);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.WITHER_HURT, SoundSource.HOSTILE, 0.65F, 0.85F);
            }
            case CELESTIAL -> {
                // Solar-Prana Singularity Dart: Blindness + 2.5 Armor shred + Celestial smite & Grot mend!
                float smite = ApexEschatonSingularityHelper.isDarkUndeadOrAbyssal(target) ? 1.40F : 1.0F;
                float dealt = SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.CELESTIAL, baseDamage * smite, true);
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 2.5D, 0.0D, 120L);
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 55, 0));
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 90, 0));
                if (grot != null && dealt > 0.0F) grot.heal(Math.max(2.0F, dealt * 0.25F));
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.AMETHYST_CLUSTER_HIT, SoundSource.HOSTILE, 0.85F, 1.55F);
            }
            case EMPYREAN -> {
                // World-Tree Canopy Pod: 3 Armor shred + 2.2s root + pack Absorption shield!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.EMPYREAN, baseDamage, true);
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 3.0D, 0.0D, 130L);
                applyBriarRoot(level, target, 44);
                if (grot != null) {
                    grot.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 160, 0));
                }
                level.sendParticles(ParticleTypes.CHERRY_LEAVES, impactPos.x, impactPos.y, impactPos.z, 14, 0.45D, 0.30D, 0.45D, 0.04D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 0.85F, 1.25F);
            }
            case CATACLYSM -> {
                // Hellfire Railgun Slug: 3 Armor shred + Unquenchable Fire + volcanic-void burst!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.CATACLYSM, baseDamage, true);
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 3.0D, 0.0D, 130L);
                target.igniteForSeconds(5);
                EntityHelper.getPersistentData(target).putLong(SpellLingeringZoneManager.TAG_UNQUENCHABLE_FIRE_UNTIL, level.getGameTime() + 100L);
                level.sendParticles(ParticleTypes.LAVA, impactPos.x, impactPos.y, impactPos.z, 10, 0.35D, 0.25D, 0.35D, 0.05D);
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, impactPos.x, impactPos.y, impactPos.z, 10, 0.35D, 0.25D, 0.35D, 0.04D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 0.70F, 0.90F);
            }
            case TERMINUS -> {
                // Absolute-Zero Permafrost Lance: radial frost nova + 3 Armor shred + deep freeze!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.TERMINUS, baseDamage, true);
                SpellWorldVfxManager.broadcastRadialNova(level, impactPos, 2.4D, EssenceType.TERMINUS, EssenceType.FROZEN, tier);
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 3.0D, 0.0D, 130L);
                target.clearFire();
                addFreezeTicks(target, 120);
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 3));
                level.sendParticles(ParticleTypes.SNOWFLAKE, impactPos.x, impactPos.y, impactPos.z, 16, 0.38D, 0.28D, 0.38D, 0.05D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 0.85F, 1.65F);
            }
            case ESCHATON -> {
                // Event-Horizon Singularity Dart: non-griefing Event Horizon vacuum nova + 4 Armor shred + Gravitational Crush!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.ESCHATON, baseDamage, true);
                SpellWorldVfxManager.broadcastRadialNova(level, impactPos, 2.8D, EssenceType.ESCHATON, EssenceType.VOID, tier);
                SpellWorldVfxManager.broadcastVacuumSphere(level, impactPos, 3.2D, true, EssenceType.ESCHATON, EssenceType.UMBRAL, 40, tier);
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 4.0D, 0.0D, 150L);
                target.addEffect(new MobEffectInstance(holder(ModEffects.GRAVITATIONAL_CRUSH), 50, 0));
                target.addEffect(new MobEffectInstance(holder(ModEffects.VOID_TEAR), 60, 0));
                pullHostilesToward(level, grot, impactPos, 3.6D, 0.65D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 0.50F, 1.50F);
            }
            case APOTHEOSIS -> {
                // Seeking Crown of Dawn: White-Hole Dawn Nova + 4 Armor shred + Blindness + Grot heal!
                float dealt = SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.APOTHEOSIS, baseDamage, true);
                SpellWorldVfxManager.broadcastRadialNova(level, impactPos, 2.8D, EssenceType.APOTHEOSIS, EssenceType.RADIANT, tier);
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 4.0D, 0.0D, 150L);
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 55, 0));
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
                if (ApexEschatonSingularityHelper.isDarkUndeadOrAbyssal(target)) {
                    target.igniteForSeconds(5);
                }
                if (grot != null && dealt > 0.0F) {
                    grot.heal(Math.max(3.0F, dealt * 0.35F));
                }
                level.sendParticles(ParticleTypes.END_ROD, impactPos.x, impactPos.y, impactPos.z, 18, 0.40D, 0.35D, 0.40D, 0.06D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 0.70F, 1.55F);
            }
            case ENTROPICA -> {
                // True Equilibrium Lance: Dual-Polarity Horizon Nova + 4 Armor shred + buff purge + equilibrium mend!
                float dealt = SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.ENTROPICA, baseDamage, true);
                SpellWorldVfxManager.broadcastRadialNova(level, impactPos, 3.0D, EssenceType.ENTROPICA, EssenceType.ASTRAL, tier);
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 4.0D, 0.0D, 160L);
                purgeOneBeneficialEffect(target);
                pushTarget(level, target, travel.scale(-1.0D), 0.65D, 0.20D);
                if (grot != null && dealt > 0.0F) {
                    grot.heal(Math.max(2.5F, dealt * 0.30F));
                }
                level.sendParticles(ParticleTypes.END_ROD, impactPos.x, impactPos.y, impactPos.z, 10, 0.35D, 0.30D, 0.35D, 0.05D);
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, impactPos.x, impactPos.y, impactPos.z, 10, 0.35D, 0.30D, 0.35D, 0.05D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.HOSTILE, 0.55F, 1.50F);
            }

            // =================================================================
            // 62–64. CAPRINE SECRET FUSIONS
            // =================================================================
            case RADIANT_FIRE -> {
                // Solar Prominence Lance: sunfire sear + 2.5 Armor shred + 1.5x Steam-Cavitation shockwave if target is wet!
                boolean wet = SpellLingeringZoneManager.isEntityWetOrSoaked(target);
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.RADIANT_FIRE, baseDamage * (wet ? 1.50F : 1.08F), true);
                target.igniteForSeconds(5);
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 2.5D, 0.0D, 120L);
                if (wet) {
                    SpellWorldVfxManager.broadcastRadialNova(level, impactPos, 2.6D, EssenceType.RADIANT_FIRE, EssenceType.VAPOR, tier);
                    level.sendParticles(ParticleTypes.CLOUD, impactPos.x, impactPos.y, impactPos.z, 18, 0.45D, 0.35D, 0.45D, 0.06D);
                    pushTarget(level, target, travel, 1.10D, 0.40D);
                }
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 0.80F, 1.35F);
            }
            case UMBRAL_WATER -> {
                // Abyssal Cavitation Vortex Orb: silent undertow pull + Abyssal Soak + Blindness + 2.5 Armor shred!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.UMBRAL_WATER, baseDamage * 1.08F, true);
                SpellLingeringZoneManager.applySoaked(target, 160);
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 55, 0));
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 2.5D, 0.0D, 120L);
                pullHostilesToward(level, grot, impactPos, 3.0D, 0.55D);
                level.sendParticles(ParticleTypes.SQUID_INK, impactPos.x, impactPos.y, impactPos.z, 10, 0.30D, 0.25D, 0.30D, 0.03D);
            }
            case EQUINOX -> {
                // Phase-Inversion Lance-Orb: inward pull + Steam-Cavitation Nova + 3 Armor shred + Soaked & Sunfire!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.EQUINOX, baseDamage * 1.12F, true);
                SpellWorldVfxManager.broadcastRadialNova(level, impactPos, 2.8D, EssenceType.EQUINOX, EssenceType.RADIANT_FIRE, tier);
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 3.0D, 0.0D, 130L);
                SpellLingeringZoneManager.applySoaked(target, 120);
                target.igniteForSeconds(4);
                pushTarget(level, target, travel, 0.85D, 0.34D);
                level.sendParticles(ParticleTypes.CLOUD, impactPos.x, impactPos.y, impactPos.z, 14, 0.40D, 0.30D, 0.40D, 0.05D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 0.85F, 1.20F);
            }

            // =================================================================
            // 65–67. RESONANCE CO-FISSION TYPES
            // =================================================================
            case CHRONOS -> {
                // Temporal Stasis Bolt: time-dilation Slowness IV + Mining Fatigue II + Inertial Anchor + Grot Speed!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.CHRONOS, baseDamage * 1.08F, true);
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 3));
                target.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 70, 1));
                target.addEffect(new MobEffectInstance(holder(ModEffects.INERTIAL_ANCHOR), 30, 0));
                if (grot != null) {
                    grot.addEffect(new MobEffectInstance(MobEffects.SPEED, 100, 1));
                }
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 0.70F, 1.50F);
            }
            case SINGULARITY -> {
                // Micro-Singularity Collapse Orb: 3.5m gravity collapse + Gravitational Crush!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.SINGULARITY, baseDamage * 1.10F, true);
                SpellWorldVfxManager.broadcastVacuumSphere(level, impactPos, 3.2D, true, EssenceType.SINGULARITY, EssenceType.VOID, 38, tier);
                target.addEffect(new MobEffectInstance(holder(ModEffects.GRAVITATIONAL_CRUSH), 50, 0));
                pullHostilesToward(level, grot, impactPos, 3.5D, 0.62D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.HOSTILE, 0.75F, 0.75F);
            }
            case PHOTON -> {
                // Laser-Speed Photon Lance: near-lightspeed flash stripping stealth + Blindness + Glowing!
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.PHOTON, baseDamage * 1.08F, true);
                target.removeEffect(MobEffects.INVISIBILITY);
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 45, 0));
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0));
                level.sendParticles(ParticleTypes.END_ROD, impactPos.x, impactPos.y, impactPos.z, 16, 0.25D, 0.25D, 0.25D, 0.08D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 0.85F, 1.85F);
            }

            // =================================================================
            // 68–92. SUB-MATERIA CONCEPTUAL FRAGMENTS (All 25 Fragments!)
            // =================================================================
            case ETHER -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.ETHER, baseDamage, true);
                target.addEffect(new MobEffectInstance(holder(ModEffects.WEIGHTLESSNESS), 55, 0));
                pushTarget(level, target, travel, 0.80D, 0.42D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.BREEZE_SHOOT, SoundSource.HOSTILE, 0.75F, 1.35F);
            }
            case RESONANCE -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.RESONANCE, baseDamage, true);
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 2.0D, 0.0D, 100L);
                target.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 60, 0));
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 0.90F, 1.15F);
            }
            case GRAVITY -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.GRAVITY, baseDamage, true);
                target.addEffect(new MobEffectInstance(holder(ModEffects.GRAVITATIONAL_CRUSH), 55, 0));
                if (!target.onGround()) {
                    SpellExecutionEngine.applySyncedMotion(target, new Vec3(target.getDeltaMovement().x * 0.25D, -1.15D, target.getDeltaMovement().z * 0.25D));
                }
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.40F, 0.75F);
            }
            case DENSITY -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.DENSITY, baseDamage * 1.10F, true);
                target.addEffect(new MobEffectInstance(holder(ModEffects.INERTIAL_ANCHOR), 45, 0));
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 55, 2));
                pushTarget(level, target, travel, 0.90D, 0.15D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.MACE_SMASH_GROUND, SoundSource.HOSTILE, 0.65F, 1.10F);
            }
            case FLOW -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.FLOW, baseDamage, true);
                target.clearFire();
                SpellLingeringZoneManager.applySoaked(target, 140);
                pushTarget(level, target, travel, 0.85D, 0.26D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.BOAT_PADDLE_WATER, SoundSource.HOSTILE, 0.85F, 1.25F);
            }
            case COHESION -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.COHESION, baseDamage, true);
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 65, 2));
                EntityHelper.getPersistentData(target).putLong(SpellLingeringZoneManager.TAG_NO_JUMP_UNTIL, level.getGameTime() + 60L);
                if (grot != null) grot.heal(1.5F);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 0.85F, 1.25F);
            }
            case IGNIS -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.IGNIS, baseDamage, true);
                target.igniteForSeconds(5);
                level.sendParticles(ParticleTypes.FLAME, impactPos.x, impactPos.y, impactPos.z, 12, 0.30D, 0.30D, 0.30D, 0.05D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 0.75F, 1.30F);
            }
            case FERVOR -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.FERVOR, baseDamage, true);
                target.igniteForSeconds(4);
                if (grot != null) {
                    grot.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 100, 0));
                    grot.addEffect(new MobEffectInstance(MobEffects.SPEED, 100, 0));
                }
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 0.75F, 1.40F);
            }
            case VACUUM -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.VACUUM, baseDamage, true);
                target.clearFire();
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 65, 0));
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 1));
                pullHostilesToward(level, grot, impactPos, 2.8D, 0.50D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.BREEZE_INHALE, SoundSource.HOSTILE, 0.85F, 0.80F);
            }
            case GROWTH -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.GROWTH, baseDamage, true);
                applyBriarRoot(level, target, 28);
                bonemealFloraSafely(level, target.blockPosition());
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.BONE_MEAL_USE, SoundSource.HOSTILE, 0.85F, 1.15F);
            }
            case PRIMAL -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.PRIMAL, baseDamage * 1.08F, true);
                target.addEffect(new MobEffectInstance(holder(ModEffects.BLEEDING), 65, 0));
                pushTarget(level, target, travel, 0.75D, 0.28D);
                if (grot != null) grot.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 80, 0));
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.FOX_BITE, SoundSource.HOSTILE, 0.85F, 0.85F);
            }
            case SILENCE -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.SILENCE, baseDamage, true);
                SpellLingeringZoneManager.applyArcaneSilence(target, 70);
                target.addEffect(new MobEffectInstance(holder(ModEffects.DAMPENING), 80, 0));
            }
            case OBLIVIATE -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.OBLIVIATE, baseDamage, true);
                purgeOneBeneficialEffect(target);
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0));
                target.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 60, 0));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
                if (target instanceof Mob mob && mob.getTarget() == grot) mob.setTarget(null);
            }
            case SHADOW -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.SHADOW, baseDamage, true);
                target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 65, 0));
                if (grot != null) grot.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 40, 0, false, false));
            }
            case CONCEALMENT -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.CONCEALMENT, baseDamage, true);
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 45, 0));
                if (grot != null) grot.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 60, 0, false, false));
            }
            case MEMORY -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.MEMORY, baseDamage, true);
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
                target.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 60, 0));
                if (grot != null && grot.getIntelligence() < 20 && grot.getRandom().nextFloat() < 0.20F) {
                    grot.setIntelligence(grot.getIntelligence() + 1);
                }
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.HOSTILE, 0.65F, 1.35F);
            }
            case ECTO -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.ECTO, baseDamage, true);
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 45, 0));
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.SOUL_ESCAPE.value(), SoundSource.HOSTILE, 0.80F, 1.40F);
            }
            case STASIS -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.STASIS, baseDamage, true);
                target.addEffect(new MobEffectInstance(holder(ModEffects.PARALYZED), 24, 0));
                target.addEffect(new MobEffectInstance(holder(ModEffects.INERTIAL_ANCHOR), 35, 0));
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.GLASS_HIT, SoundSource.HOSTILE, 0.85F, 1.65F);
            }
            case FROST -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.FROST, baseDamage, true);
                addFreezeTicks(target, 110);
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 55, 1));
                level.sendParticles(ParticleTypes.SNOWFLAKE, impactPos.x, impactPos.y, impactPos.z, 12, 0.28D, 0.28D, 0.28D, 0.04D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.POWDER_SNOW_BREAK, SoundSource.HOSTILE, 0.90F, 1.25F);
            }
            case KINETIC -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.KINETIC, baseDamage, true);
                pushTarget(level, target, travel, 1.35D, 0.44D);
                level.sendParticles(ParticleTypes.CRIT, impactPos.x, impactPos.y, impactPos.z, 12, 0.30D, 0.30D, 0.30D, 0.12D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.HOSTILE, 0.85F, 1.45F);
            }
            case VOLT -> {
                float wetMult = SpellLingeringZoneManager.isEntityWetOrSoaked(target) ? 1.40F : 1.0F;
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.VOLT, baseDamage * wetMult, true);
                target.addEffect(new MobEffectInstance(holder(ModEffects.PARALYZED), 16, 0));
                if (grot != null) grot.addEffect(new MobEffectInstance(holder(ModEffects.GALVANIC_SURGE), 80, 0));
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, impactPos.x, impactPos.y, impactPos.z, 12, 0.28D, 0.28D, 0.28D, 0.10D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.TRIDENT_RETURN, SoundSource.HOSTILE, 0.70F, 1.75F);
            }
            case HEAT -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.HEAT, baseDamage, true);
                target.igniteForSeconds(4);
                target.addEffect(new MobEffectInstance(holder(ModEffects.HAZE), 65, 0));
                meltSnowSafely(level, target.blockPosition(), 1);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 0.70F, 1.25F);
            }
            case DESOLATION -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.DESOLATION, baseDamage, true);
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 55, 0));
                target.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 1));
                DustSpellMutationHandler.stackArmorErosionPublic(target, 2, 110);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.SAND_BREAK, SoundSource.HOSTILE, 0.85F, 0.75F);
            }
            case AXIOM -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.AXIOM, baseDamage * 1.08F, true);
                purgeOneBeneficialEffect(target);
                SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 2.0D, 0.0D, 110L);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.HOSTILE, 0.85F, 1.65F);
            }
            case ECHO -> {
                SpellCombatReactionEngine.hurtWithGrotMateria(level, target, grot, EssenceType.ECHO, baseDamage, true);
                SpellWorldVfxManager.broadcastRadialNova(level, impactPos, 1.8D, EssenceType.ECHO, EssenceType.RESONANCE, tier);
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 70, 0));
                pushTarget(level, target, travel, 0.60D, 0.24D);
                level.playSound(null, BlockPos.containing(impactPos), SoundEvents.ALLAY_AMBIENT_WITH_ITEM, SoundSource.HOSTILE, 0.85F, 1.35F);
            }
        }

        // Low-probability signature Materia Toxicity buildup on pure high-purity Grot ranged hits (mirrors melee)
        if (grot != null && grot.getPurity() >= 18 && grot.getRandom().nextFloat() < 0.15F) {
            target.addEffect(new MobEffectInstance(holder(ModEffects.MATERIA_TOXICITY), 120, 0));
            ModAttachments.setToxicitySource(target, type.name());
        }
    }

    // =========================================================================
    // SHARED ELEMENTAL UTILITY PRIMITIVES
    // =========================================================================

    private static Holder<MobEffect> holder(RegistrySupplier<MobEffect> supplier) {
        try {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(supplier.get());
        } catch (Throwable ignored) {
            return supplier;
        }
    }

    private static void pushTarget(ServerLevel level, LivingEntity target, Vec3 dir, double horizStrength, double verticalLift) {
        if (SpellCombatReactionEngine.isBossEntity(level, target)) return;
        Vec3 cur = target.getDeltaMovement();
        SpellExecutionEngine.applySyncedMotion(target, new Vec3(
                cur.x * 0.35D + dir.x * horizStrength,
                Math.max(cur.y, verticalLift),
                cur.z * 0.35D + dir.z * horizStrength
        ));
    }

    private static void launchTargetUpward(ServerLevel level, LivingEntity target, double upwardVelocity) {
        if (SpellCombatReactionEngine.isBossEntity(level, target)) return;
        Vec3 cur = target.getDeltaMovement();
        SpellExecutionEngine.applySyncedMotion(target, new Vec3(cur.x * 0.4D, Math.max(cur.y, upwardVelocity), cur.z * 0.4D));
    }

    private static void applyBriarRoot(ServerLevel level, LivingEntity target, int durationTicks) {
        if (SpellCombatReactionEngine.isBossEntity(level, target)) return;
        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, durationTicks, 5));
        target.addEffect(new MobEffectInstance(holder(ModEffects.INERTIAL_ANCHOR), durationTicks, 0));
        EntityHelper.getPersistentData(target).putLong(SpellLingeringZoneManager.TAG_NO_JUMP_UNTIL, level.getGameTime() + durationTicks);
        target.setDeltaMovement(0.0D, Math.min(0.0D, target.getDeltaMovement().y), 0.0D);
        target.hasImpulse = true;
        level.sendParticles(TimedTintableParticleOption.linear(ModParticles.TINTABLE_LEAF.get(), 0x2CE668, 22, 0.95F, 0.06F),
                target.getX(), target.getY(0.25D), target.getZ(), 8, 0.30D, 0.18D, 0.30D, 0.03D);
    }

    private static void addFreezeTicks(LivingEntity target, int addTicks) {
        if (target.canFreeze()) {
            target.setTicksFrozen(Math.min(target.getTicksRequiredToFreeze() + 80, target.getTicksFrozen() + addTicks));
        }
    }

    private static void purgeOneBeneficialEffect(LivingEntity target) {
        for (MobEffectInstance eff : new ArrayList<>(target.getActiveEffects())) {
            if (eff.getEffect().value().isBeneficial()) {
                target.removeEffect(eff.getEffect());
                return;
            }
        }
    }

    private static void applyChimeraSubEffect(ServerLevel level, LivingEntity target, Vec3 travel, EssenceType rolled) {
        switch (rolled) {
            case NETHER -> target.igniteForSeconds(4);
            case FROZEN -> {
                addFreezeTicks(target, 70);
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 1));
            }
            case LIGHTNING -> target.addEffect(new MobEffectInstance(holder(ModEffects.PARALYZED), 16, 0));
            case AIR -> pushTarget(level, target, travel, 0.95D, 0.42D);
            case NATURE -> {
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 50, 0));
                applyBriarRoot(level, target, 24);
            }
            default -> pushTarget(level, target, travel.scale(-1.0D), 0.65D, 0.18D);
        }
    }

    private static void chainElectricArc(
            ServerLevel level,
            @Nullable GrotEntity grot,
            LivingEntity primaryHit,
            EssenceType type,
            int tier,
            float arcDamage,
            int maxJumps
    ) {
        int jumps = 0;
        for (LivingEntity near : level.getEntitiesOfClass(LivingEntity.class, primaryHit.getBoundingBox().inflate(4.5D), LivingEntity::isAlive)) {
            if (near == primaryHit || (grot != null && isFriendlyToGrot(grot, near))) continue;
            if (near instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            SpellWorldVfxManager.broadcastChainArc(level, primaryHit.getEyePosition(), near.getEyePosition(), type, EssenceType.LIGHTNING, tier);
            SpellCombatReactionEngine.hurtWithGrotMateria(level, near, grot, type, arcDamage, true);
            near.addEffect(new MobEffectInstance(holder(ModEffects.PARALYZED), 12, 0));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, near.getX(), near.getY(0.7D), near.getZ(), 8, 0.2D, 0.2D, 0.2D, 0.06D);
            if (++jumps >= maxJumps) break;
        }
    }

    private static void pullHostilesToward(ServerLevel level, @Nullable GrotEntity grot, Vec3 center, double radius, double strength) {
        AABB box = new AABB(center, center).inflate(radius);
        for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive)) {
            if (grot != null && isFriendlyToGrot(grot, foe)) continue;
            if (foe instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            if (SpellCombatReactionEngine.isBossEntity(level, foe)) continue;
            Vec3 span = center.subtract(foe.position());
            if (span.lengthSqr() > 0.04D && span.lengthSqr() <= radius * radius) {
                Vec3 inward = span.normalize().scale(strength);
                SpellExecutionEngine.applySyncedMotion(foe, new Vec3(inward.x, 0.20D, inward.z));
            }
        }
    }

    @FunctionalInterface
    private interface SplashConsumer {
        void accept(LivingEntity foe);
    }

    private static void splashAoEDamage(
            ServerLevel level,
            @Nullable GrotEntity grot,
            Vec3 center,
            double radius,
            EssenceType type,
            float damage,
            SplashConsumer extraEffect
    ) {
        AABB box = new AABB(center, center).inflate(radius);
        for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive)) {
            if (grot != null && isFriendlyToGrot(grot, foe)) continue;
            if (foe instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            if (foe.position().distanceToSqr(center) > radius * radius) continue;
            SpellCombatReactionEngine.hurtWithGrotMateria(level, foe, grot, type, damage, false);
            extraEffect.accept(foe);
        }
    }

    private static void healNearbyAlliedGrots(ServerLevel level, @Nullable GrotEntity grot, Vec3 center, double radius, float healAmount) {
        if (grot == null) return;
        AABB box = new AABB(center, center).inflate(radius);
        for (GrotEntity ally : level.getEntitiesOfClass(GrotEntity.class, box, LivingEntity::isAlive)) {
            if (ally.isTamed() != grot.isTamed()) continue;
            ally.heal(healAmount);
            ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0));
            level.sendParticles(ParticleTypes.HEART, ally.getX(), ally.getY(0.8D), ally.getZ(), 2, 0.2D, 0.2D, 0.2D, 0.02D);
        }
    }

    private static void spawnTemporaryToxicCloud(
            ServerLevel level,
            @Nullable GrotEntity grot,
            Vec3 center,
            EssenceType type,
            int durationTicks
    ) {
        int color = type == EssenceType.MIASMA ? 0x225C7C : 0x248F34;
        SpellLingeringZoneManager.registerZone(level, new SpellLingeringZoneManager.ActiveSpellZone(
                grot, center, 2.2D, durationTicks, level.getGameTime(), null, null, type, 1.0F,
                (lvl, z, el) -> {
                    if (el % 10 == 0) {
                        lvl.sendParticles(
                                TimedTintableParticleOption.linear(ModParticles.TINTABLE_SPORE.get(), color, 22, 0.85F, 0.06F),
                                z.center.x, z.center.y + 0.4D, z.center.z, 7, 0.95D, 0.35D, 0.95D, 0.03D
                        );
                        LivingEntity owner = z.resolveCaster(lvl);
                        GrotEntity gOwner = owner instanceof GrotEntity g ? g : null;
                        AABB area = new AABB(z.center, z.center).inflate(2.2D, 1.4D, 2.2D);
                        for (LivingEntity foe : lvl.getEntitiesOfClass(LivingEntity.class, area, LivingEntity::isAlive)) {
                            if (gOwner != null && isFriendlyToGrot(gOwner, foe)) continue;
                            if (foe instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
                            foe.addEffect(new MobEffectInstance(MobEffects.POISON, 50, 0));
                            foe.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 50, 0));
                        }
                    }
                    return el < z.maxDurationTicks;
                }
        ));
    }

    private static void freezeWaterTemporarily(ServerLevel level, BlockPos center, int radius) {
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-radius, -1, -radius), center.offset(radius, 0, radius))) {
            BlockState ws = level.getBlockState(p);
            if (ws.is(Blocks.WATER) && ws.getFluidState().isSource() && level.getBlockState(p.above()).isAir()) {
                level.setBlockAndUpdate(p, Blocks.FROSTED_ICE.defaultBlockState());
                level.scheduleTick(p, Blocks.FROSTED_ICE, Mth.nextInt(level.random, 60, 120));
            }
        }
    }

    private static void extinguishOpenFlames(ServerLevel level, BlockPos center, int radius) {
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-radius, -1, -radius), center.offset(radius, 1, radius))) {
            if (level.getBlockState(p).getBlock() instanceof BaseFireBlock) {
                level.removeBlock(p, false);
            }
        }
    }

    private static void meltSnowSafely(ServerLevel level, BlockPos center, int radius) {
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-radius, -1, -radius), center.offset(radius, 1, radius))) {
            BlockState bs = level.getBlockState(p);
            if (bs.is(Blocks.SNOW) || bs.is(Blocks.FROSTED_ICE)) {
                if (bs.is(Blocks.FROSTED_ICE)) {
                    level.setBlockAndUpdate(p, Blocks.WATER.defaultBlockState());
                } else {
                    level.removeBlock(p, false);
                }
            }
        }
    }

    private static void bonemealFloraSafely(ServerLevel level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState bs = level.getBlockState(below);
        if (bs.is(Blocks.DIRT) && level.getBlockState(pos).isAir()) {
            level.setBlockAndUpdate(below, Blocks.GRASS_BLOCK.defaultBlockState());
        } else if (level.getBlockState(pos).getBlock() instanceof BonemealableBlock growable
                && !(level.getBlockState(pos).is(Blocks.GRASS_BLOCK))) {
            if (growable.isValidBonemealTarget(level, pos, level.getBlockState(pos))) {
                growable.performBonemeal(level, level.random, pos, level.getBlockState(pos));
            }
        }
    }

    private static void playLaunchSound(ServerLevel level, GrotEntity grot, EssenceType type) {
        switch (type) {
            case AIR, AURA, ETHER, STORM, DUST, ARID, KINETIC ->
                    grot.playSound(SoundEvents.BREEZE_SHOOT, 0.85F, 1.15F);
            case WATER, FLOW, OASIS, SPRING, ABYSS ->
                    grot.playSound(SoundEvents.BUCKET_EMPTY, 0.75F, 1.35F);
            case VAPOR, EQUINOX ->
                    grot.playSound(SoundEvents.FIRE_EXTINGUISH, 0.75F, 1.40F);
            case NETHER, MAGMA, PYRE, IGNIS, FERVOR, HEAT, RADIANT_FIRE, CATACLYSM, OBLIVION ->
                    grot.playSound(SoundEvents.BLAZE_SHOOT, 0.85F, 1.05F);
            case FROZEN, GLACIAL, TAIGA, RIME, TERMINUS, FROST, STASIS ->
                    grot.playSound(SoundEvents.AMETHYST_CLUSTER_HIT, 0.85F, 1.55F);
            case LIGHTNING, STATIC, ASTRAL, VOLT ->
                    grot.playSound(SoundEvents.TRIDENT_RETURN, 0.75F, 1.65F);
            case RADIANT, DAWN, AUREOLE, AURORA, GENESIS, CELESTIAL, PRISMATIC, APOTHEOSIS, PHOTON, RESONANCE, ECHO, AXIOM ->
                    grot.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.85F, 1.45F);
            case UNDEAD, SOULFIRE, WRAITH, BLIGHT, MIASMA, ENTROPIC, ECTO, DESOLATION ->
                    grot.playSound(SoundEvents.WITHER_SHOOT, 0.55F, 1.35F);
            case VOID, NULL_R, NULL_U, PENUMBRA, ESCHATON, ENTROPICA, SINGULARITY, VACUUM, CHRONOS ->
                    grot.playSound(SoundEvents.CHORUS_FRUIT_TELEPORT, 0.75F, 1.35F);
            case EARTH, BARROW, AEGIS, GRAVITY, DENSITY ->
                    grot.playSound(SoundEvents.STONE_BREAK, 0.85F, 0.85F);
            default ->
                    grot.playSound(SoundEvents.SLIME_JUMP, 0.85F, 1.40F);
        }
    }
}
