package ddraig.net.entropica.spell.mutation.element;

import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.client.particle.TimedTintableParticleOption;
import ddraig.net.entropica.entity.SpellEidolonEntity;
import ddraig.net.entropica.entity.projectile.SpellProjectileEntity;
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
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Complete per-part Signature Mutation implementation for <b>Magma Materia (Tier 1 Elemental Fusion #13: Earth + Nether)</b>
 * (Spellcrafting System Guide Sections 1.2, 2.2, 4.1–4.9, 5.1–5.6 &amp; 6.14).
 *
 * <p>Canonical Advantage: <b>Strong against FROZEN (+1) and NATURE (+1)</b> |
 * <b>Weak against AIR (-1) and WATER (-1)</b>
 * (Dominance: {@code magma_earth_dom} computed automatically by the Materia interaction engine;
 * Tier 1 Elemental Fusion: {@code 10%} base physical armor bypass &amp; {@code 1} base armor shred point).</p>
 */
public final class MagmaSpellMutationHandler implements MateriaPartMutationHandler {

    public static final int MAGMA_BRUTE_HEX_COLOR = 0xB83C08;
    public static final int MAGMA_INCANDESCENT_GOLD_HEX = 0xFFD15C;
    public static final int MAGMA_OBSIDIAN_CRUST_HEX = 0x2A1712;

    private static final double PYROCLASTIC_SURGE_HALF_CONE_COS = Math.cos(Math.toRadians(30.0D)); // Exact 60° cone (+/- 30°)
    private static final Set<GlobalPos> ACTIVE_TEMP_GROUND_CRUSTS = ConcurrentHashMap.newKeySet();

    @Override
    public EssenceType materiaType() {
        return EssenceType.MAGMA;
    }

    // =========================================================================
    // CANONICAL TITLES & DESCRIPTIONS (GUIDE SECTION 6.14)
    // =========================================================================

    @Override
    public @Nullable String resolveFlowTitle(SpellFlowModifier flow) {
        return switch (flow) {
            case DOUBLE_BIFURCATE, TRIPLE_TRIFURCATE, OCTUPLE_DOME -> "Pyroclastic Split Flow";
            default -> null;
        };
    }

    @Override
    public @Nullable String resolveFlowDescription(SpellFlowModifier flow) {
        return switch (flow) {
            case DOUBLE_BIFURCATE, TRIPLE_TRIFURCATE, OCTUPLE_DOME ->
                    "When bifurcating or splitting into multiple projectiles, each split point erupts in a volcanic pop that sets adjacent enemies ablaze.";
            default -> null;
        };
    }

    @Override
    public String resolveFormTitle(SpellDeliveryForm form) {
        return switch (form) {
            case PROJECTILE -> "Molten Magma Boulder";
            case BEAM -> "Pyroclastic Lavastream";
            case RADIAL_BURST -> "Caldera Shockwave Nova";
            case TOUCH_STRIKE -> "Volcanic Slag Cleave";
            case AURA -> "Igneous Armor Mantle";
            case GLYPH -> "Volcanic Vent Geyser Trap";
            case CONE -> "Pyroclastic Surge";
            case SKYFALL -> "Volcanic Meteorite Bombardment";
            case SUMMON_AGENT, SUMMON_SENTRY, SUMMON_DECOY ->
                    SpellEidolonSpecs.resolveCanonicalBlueprintTitle(materiaType(), form.getSummonArchetype());
        };
    }

    @Override
    public String resolveFormDescription(SpellDeliveryForm form) {
        return switch (form) {
            case PROJECTILE ->
                    "Lobs a heavy 3D fractured magma boulder (#B83C08) with a slight gravity arc; on impact or mid-air expiry, bursts into molten lava splatter, sets entities ablaze for 6s, auto-smelts nearby loose items, and places a new temporary 1-block magma crust on the ground.";
            case BEAM ->
                    "Channels a sustained piercing torrent of liquid magma (#B83C08) that ignites enemies in unquenchable fire, melts snow or ice into steam or water, vaporizes water in its path, bores a 1x1 tunnel through natural stone and dirt across its full reach, and auto-smelts mined raw ores into ingots.";
            case RADIAL_BURST ->
                    "Detonates in an explosive 360-degree volcanic eruption (tier-scaled 6m+ radius) that knocks mobs backward, sets enemies ablaze, and turns floor blocks across the radius into temporary contained lava and magma crusts at random.";
            case TOUCH_STRIKE ->
                    "Melee strike cleaves targets in molten slag across direct and primed swings, setting them ablaze for 6s, shredding target Armor Toughness by 30% for 4s, and automatically smelting slain mob drops and nearby loose floor items.";
            case AURA ->
                    "Coats the caster in thick obsidian/pumice plates granting +4 Armor, 50% knockback resistance, and 100% fire, lava, and hot-floor immunity (-10% move speed), while radiating heat in a 4-block radius that melts snow/ice into steam/water and vaporizes adjacent water sources into steam.";
            case GLYPH ->
                    "Surface-snapped volcanic vent trap (1.0s arming, 50% Sneak-Right-Click disarm refund) that erupts in a vertical column of molten lava and steam for 3s, launching triggering mobs 8 blocks upward, igniting them, and turning a 3x3 floor into temporary contained lava and magma crusts.";
            case CONE ->
                    "Sprays an exact 60-degree cone of molten lava splatter and burning pumice; deals surge damage, pushes enemies backward, ignites struck mobs in fire, turns water sources into obsidian and flowing water into cobblestone, melts snow and ice into steam and water, and auto-smelts loose items in the cone.";
            case SKYFALL ->
                    "Calls down a cave-ready barrage of exploding molten magma boulders over 6s across a tier-scaled 12m+ area; repeatedly staggers mobs with heavy impact impulses, leaves natural lingering fires across the zone, vaporizes water pools, melts snow and ice, and auto-smelts loose raw items on the ground.";
            case SUMMON_AGENT ->
                    "Summons a molten volcanic red-orange (#B83C08) Magma-Brute Agent with lava drip particles that delivers ground-shaking magma punches, leaves burning footprints, and detonates into an explosive 6-block Caldera Shockwave Nova upon combat destruction.";
            case SUMMON_SENTRY ->
                    "Anchors a Volcanic Magma Mortar (#B83C08) that lobs arcing molten magma boulders at range, setting foes ablaze and placing a temporary 1-block magma crust on the ground.";
            case SUMMON_DECOY ->
                    "Conjures a glowing Caldera Nova Effigy (#B83C08) that taunts nearby hostiles without melee hit retaliation and detonates into an explosive 6-block Caldera Shockwave Nova strictly upon combat destruction.";
        };
    }

    @Override
    public @Nullable String resolveEffectTitle(SpellCoreEffect effect) {
        return switch (effect) {
            case BLINK -> "Caldera Step";
            case TRANSMUTE -> "Igneous Forging";
            case BREAK -> null;
            case AFFLICTION -> "Molten Slag Encasement Hex";
            case KINETIC -> "Volcanic Eruption Blast";
            default -> "Volcanic " + effect.getDisplayName();
        };
    }

    @Override
    public @Nullable String resolveEffectDescription(SpellCoreEffect effect) {
        return switch (effect) {
            case BLINK ->
                    "Teleports the caster up to 16 blocks along line of sight, leaving a temporary pool of contained molten lava and magma crusts at departure and arriving with an explosive volcanic fire shockwave.";
            case TRANSMUTE ->
                    "Auto-smelts raw ores into ingots, turns water sources into solid obsidian and flowing water into magma blocks, and melts natural stone blocks into magma blocks.";
            case BREAK -> null;
            case AFFLICTION ->
                    "Persistent milk-immune volcanic slag curse (cleansed strictly via pure Water magic, Restoration magic, or caster defeat): locks natural health regeneration, permanently sets the target ablaze in unquenchable fire even underwater, shreds 3 flat Armor and 40% Armor Toughness, and cuts movement speed by 30%.";
            case KINETIC ->
                    "Unleashes a massive concussive upward volcanic blast, launching mobs 12 blocks airborne and setting them ablaze for 5s.";
            default ->
                    "Infuses the spell effect with Tier 1 Fusion Magma Materia (+1 vs Frozen & Nature, -1 vs Air & Water, 10% armor bypass).";
        };
    }

    // =========================================================================
    // PART 1: FLOW MUTATIONS — PYROCLASTIC SPLIT FLOW (A12)
    // =========================================================================

    @Override
    public void onFlowMultiCastOrigin(
            ServerLevel level,
            LivingEntity caster,
            SpellFlowModifier flow,
            int branchCount,
            SpellAssembly spell
    ) {
        // Section 6.14 Pyroclastic Split Flow (A12):
        // Trigger strictly on actual bifurcation/trifurcation/omnication split flows (never on ORBIT_SATELLITE or SINGLE)!
        if (flow == SpellFlowModifier.DOUBLE_BIFURCATE
                || flow == SpellFlowModifier.TRIPLE_TRIFURCATE
                || flow == SpellFlowModifier.OCTUPLE_DOME) {
            Vec3 muzzle = caster.position().add(0.0D, caster.getBbHeight() * 0.62D, 0.0D)
                    .add(caster.getLookAngle().normalize().scale(0.55D));
            eruptVolcanicSplitPop(level, caster, muzzle, spell);
        }
    }

    @Override
    public void onProjectileImpactOrExpireFromFlow(
            ServerLevel level,
            SpellProjectileEntity projectile,
            @Nullable LivingEntity caster,
            Vec3 splitOrigin,
            SpellAssembly spell,
            SubSpellSlot slot
    ) {
        // No-op (A12): volcanic split pops trigger strictly at actual split points via onFlowMultiCastOrigin
        // and SpellExecutionEngine's mid-flight carrier split hook calling eruptVolcanicSplitPop directly.
    }

    /**
     * Erupts a localized volcanic split pop at an actual projectile bifurcation/split point ({@code A12}),
     * setting unprotected foes within {@code 3.0m} ablaze for {@code 5s} with {@code 0} direct pop damage
     * and {@code 0} item auto-smelting.
     */
    public static void eruptVolcanicSplitPop(
            ServerLevel level,
            @Nullable LivingEntity caster,
            Vec3 center,
            SpellAssembly spell
    ) {
        int tier = spell.getEffectiveTier();
        boolean wardSafeguard = spell.hasWardFriendlyFireSafeguard();

        SpellWorldVfxManager.broadcastProjectileImpact(
                level, center, new Vec3(0.0D, 1.0D, 0.0D), EssenceType.MAGMA, EssenceType.EARTH, 1.25F, tier
        );
        level.sendParticles(ParticleTypes.LAVA, center.x, center.y, center.z, 16, 0.45D, 0.35D, 0.45D, 0.08D);
        level.sendParticles(
                TimedTintableParticleOption.linear(ModParticles.TINTABLE_EMBER.get(), MAGMA_BRUTE_HEX_COLOR, 22, 0.95F, 0.06F),
                center.x, center.y, center.z, 10, 0.40D, 0.30D, 0.40D, 0.04D
        );
        level.playSound(null, BlockPos.containing(center), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.78F, 0.82F);

        if (spell.prefix().enforcesZeroEntityHarm()) {
            return;
        }

        AABB box = new AABB(
                center.x - 3.0D, center.y - 1.5D, center.z - 3.0D,
                center.x + 3.0D, center.y + 2.2D, center.z + 3.0D
        );
        for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive)) {
            if (foe == caster || isFriendlySummon(foe, caster) || foe.position().distanceTo(center) > 3.0D) continue;
            if (caster != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, caster, wardSafeguard)) {
                continue;
            }
            foe.igniteForSeconds(5);
        }
    }

    // =========================================================================
    // PART 2: DELIVERY FORM MUTATIONS (ALL 9 MAGMA FORMS)
    // =========================================================================

    @Override
    public void onProjectileSpawnedFromForm(
            ServerLevel level,
            SpellProjectileEntity projectile,
            LivingEntity caster,
            SpellAssembly spell,
            SubSpellSlot slot
    ) {
        // Section 6.14 Molten Magma Boulder: lobbed projectile with slight gravity arc!
        projectile.setNoGravity(false);
        Vec3 v = projectile.getDeltaMovement();
        projectile.setDeltaMovement(v.x * 0.94D, v.y + 0.13D, v.z * 0.94D);
        level.sendParticles(ParticleTypes.LAVA, projectile.getX(), projectile.getY(), projectile.getZ(),
                8, 0.14D, 0.14D, 0.14D, 0.05D);
        level.playSound(null, caster.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.70F, 0.76F);
    }

    @Override
    public void onProjectileTickFromForm(ServerLevel level, SpellProjectileEntity projectile, SubSpellSlot slot) {
        level.sendParticles(ParticleTypes.DRIPPING_LAVA, projectile.getX(), projectile.getY(), projectile.getZ(),
                2, 0.10D, 0.10D, 0.10D, 0.01D);
        level.sendParticles(ParticleTypes.FLAME, projectile.getX(), projectile.getY(), projectile.getZ(),
                2, 0.08D, 0.08D, 0.08D, 0.01D);
        if ((projectile.tickCount & 1) == 0) {
            level.sendParticles(
                    TimedTintableParticleOption.linear(ModParticles.TINTABLE_EMBER.get(), MAGMA_BRUTE_HEX_COLOR, 16, 0.88F, 0.08F),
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
        splatterMoltenBoulder(
                level, caster, hitEntity.getBoundingBox().getCenter(), new Vec3(0.0D, 1.0D, 0.0D),
                BlockPos.containing(hitEntity.position()), spell, slot
        );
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
        BlockPos nearPos = blockHit.getBlockPos().relative(blockHit.getDirection());
        splatterMoltenBoulder(
                level, caster, blockHit.getLocation(), normal,
                nearPos, spell, slot
        );
    }

    @Override
    public void onProjectileExpiredFromForm(
            ServerLevel level,
            SpellProjectileEntity projectile,
            @Nullable LivingEntity caster,
            SpellAssembly spell,
            SubSpellSlot slot
    ) {
        splatterMoltenBoulder(
                level, caster, projectile.position(), new Vec3(0.0D, 1.0D, 0.0D),
                BlockPos.containing(projectile.position()), spell, slot
        );
    }

    private static void splatterMoltenBoulder(
            ServerLevel level,
            @Nullable LivingEntity caster,
            Vec3 center,
            Vec3 normal,
            BlockPos nearPos,
            SpellAssembly spell,
            SubSpellSlot slot
    ) {
        int tier = spell.getEffectiveTier();
        boolean wardSafeguard = spell.hasWardFriendlyFireSafeguard();
        boolean hasHarm = slotExecutesHarmVerb(slot);
        boolean allowHarm = !spell.prefix().enforcesZeroEntityHarm();
        float splashDmg = MateriaStageTable.getBaseCombatDamageHp(tier) * 0.48F * spell.flawProfile().getPotencyMultiplier();

        SpellWorldVfxManager.broadcastProjectileImpact(
                level, center, normal, EssenceType.MAGMA, EssenceType.EARTH, 1.45F, tier
        );
        level.sendParticles(ParticleTypes.LAVA, center.x, center.y + 0.2D, center.z,
                18, 0.48D, 0.36D, 0.48D, 0.08D);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MAGMA_BLOCK.defaultBlockState()),
                center.x, center.y + 0.15D, center.z, 14, 0.42D, 0.30D, 0.42D, 0.12D);
        level.playSound(null, BlockPos.containing(center), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.65F, 0.88F);
        alertHostilesToVolcanicBlast(level, caster, center, spell);

        AABB box = new AABB(
                center.x - 2.6D, center.y - 1.5D, center.z - 2.6D,
                center.x + 2.6D, center.y + 2.2D, center.z + 2.6D
        );
        NetherSpellMutationHandler.autoSmeltDroppedItems(level, box);
        if (allowHarm) {
            for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive)) {
                if (victim == caster || isFriendlySummon(victim, caster) || victim.position().distanceTo(center) > 2.85D) continue;
                if (caster != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(victim, caster, wardSafeguard)) {
                    continue;
                }
                victim.igniteForSeconds(6);
                if (!hasHarm) {
                    SpellCombatReactionEngine.hurtWithMagmaMateriaAdvantage(level, victim, caster, splashDmg, false, true);
                }
            }
        }

        // Place a NEW temporary 1-block magma crust on top of solid ground below (restoring cleanly after 80 ticks = 4.0s)!
        placeTemporaryGroundTopMagmaCrust(level, caster, nearPos, 80);
    }

    /**
     * Places a new temporary {@link Blocks#MAGMA_BLOCK} crust on top of the solid ground beneath {@code nearPos}
     * without overwriting existing solid terrain blocks ({@code A1, A10}), removing it after {@code durationTicks}.
     */
    public static boolean placeTemporaryGroundTopMagmaCrust(
            ServerLevel level,
            @Nullable LivingEntity caster,
            BlockPos nearPos,
            int durationTicks
    ) {
        if (nearPos == null) {
            return false;
        }

        BlockPos scanStart = nearPos;
        BlockState startState = level.getBlockState(nearPos);
        if (isSolidGroundForMagmaCrust(level, nearPos, startState)) {
            BlockState oneAbove = level.getBlockState(nearPos.above());
            if (oneAbove.isAir() || oneAbove.canBeReplaced()) {
                for (int up = 1; up <= 2; up++) {
                    BlockPos upPos = nearPos.above(up);
                    BlockState upState = level.getBlockState(upPos);
                    if (upState.isAir() || upState.canBeReplaced()) {
                        scanStart = upPos;
                        break;
                    }
                }
            }
        }

        BlockPos chosenPlacePos = null;
        BlockState chosenPrevTop = null;
        for (int down = 0; down <= 12; down++) {
            BlockPos placePos = scanStart.below(down);
            BlockPos groundPos = placePos.below();
            BlockState groundState = level.getBlockState(groundPos);
            if (!isSolidGroundForMagmaCrust(level, groundPos, groundState)) {
                continue;
            }
            BlockState prevAtTop = level.getBlockState(placePos);
            if ((prevAtTop.isAir() || prevAtTop.canBeReplaced())
                    && !prevAtTop.is(Blocks.MAGMA_BLOCK)
                    && !prevAtTop.is(Blocks.LAVA)
                    && !SpellExecutionEngine.isUnbreakableOrBlockEntity(level, placePos, prevAtTop)) {
                chosenPlacePos = placePos.immutable();
                chosenPrevTop = prevAtTop;
                break;
            }
        }

        if (chosenPlacePos == null || chosenPrevTop == null) {
            return false;
        }

        final BlockPos targetPos = chosenPlacePos;
        final BlockState restoreState = (chosenPrevTop.is(Blocks.WATER) && chosenPrevTop.getFluidState().isSource())
                ? chosenPrevTop
                : Blocks.AIR.defaultBlockState();
        final GlobalPos trackedKey = GlobalPos.of(level.dimension(), targetPos);
        ACTIVE_TEMP_GROUND_CRUSTS.add(trackedKey);

        level.setBlockAndUpdate(targetPos, Blocks.MAGMA_BLOCK.defaultBlockState());
        int zoneDuration = Math.max(20, durationTicks);
        SpellLingeringZoneManager.registerZone(level, new SpellLingeringZoneManager.ActiveSpellZone(
                caster, Vec3.atCenterOf(targetPos), 1.4D, zoneDuration, level.getGameTime(),
                null, null, EssenceType.MAGMA, 1.0F,
                (srv, zone, elapsed) -> {
                    if (elapsed < zone.maxDurationTicks) {
                        return true;
                    }
                    ACTIVE_TEMP_GROUND_CRUSTS.remove(trackedKey);
                    if (srv.getBlockState(targetPos).is(Blocks.MAGMA_BLOCK)) {
                        srv.setBlockAndUpdate(targetPos, restoreState);
                    }
                    return false;
                }
        ));
        return true;
    }

    private static boolean isSolidGroundForMagmaCrust(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.isAir() || state.getBlock() instanceof LiquidBlock || state.is(Blocks.BUBBLE_COLUMN)) {
            return false;
        }
        if (state.is(Blocks.MAGMA_BLOCK) && ACTIVE_TEMP_GROUND_CRUSTS.contains(GlobalPos.of(level.dimension(), pos))) {
            return false;
        }
        return !state.getCollisionShape(level, pos).isEmpty();
    }

    // =========================================================================
    // FORM MUTATION 2 — PYROCLASTIC LAVASTREAM (BEAM — A2)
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
        // Section 6.14 Pyroclastic Lavastream (#B83C08, A2):
        // - Sustained piercing torrent of liquid magma igniting enemies in unquenchable fire (0 mob/floor auto-smelt)
        // - Melts ice or snow blocks along its path into water or steam & vaporizes water in its path
        // - Bores a 1x1 tunnel through natural stone, dirt, and ores across the full beam reach
        // - Auto-smelts ONLY mined raw ore drops into ingots!
        long now = level.getGameTime();
        int tier = spell.getEffectiveTier();
        boolean wardSafe = spell.hasWardFriendlyFireSafeguard();
        boolean hasHarm = slotExecutesHarmVerb(slot);
        boolean allowHarm = !spell.prefix().enforcesZeroEntityHarm();
        float flawPot = spell.flawProfile().getPotencyMultiplier();
        float beamDmg = MateriaStageTable.getBaseCombatDamageHp(tier)
                * Math.max(0.25F, apparatusPotency) * 0.65F * flawPot;

        Vec3 normDir = direction.lengthSqr() > 1.0E-4D ? direction.normalize() : caster.getLookAngle().normalize();
        Vec3 eye = caster.getEyePosition();
        Vec3 muzzle = eye.subtract(0.0D, 0.18D, 0.0D).add(normDir.scale(0.38D));

        // 1. Ignite struck entities in unquenchable fire & apply Magma Materia damage if HARM is not already slotted
        if (allowHarm) {
            Set<UUID> seen = new HashSet<>();
            for (LivingEntity hit : hitEntities) {
                if (!hit.isAlive() || hit == caster || isFriendlySummon(hit, caster) || !seen.add(hit.getUUID())) continue;
                if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(hit, caster, wardSafe)) continue;
                hit.igniteForSeconds(6);
                EntityHelper.getPersistentData(hit).putLong(SpellLingeringZoneManager.TAG_UNQUENCHABLE_FIRE_UNTIL, now + 120L);
                if (!hasHarm) {
                    SpellCombatReactionEngine.hurtWithMagmaMateriaAdvantage(level, hit, caster, beamDmg, false, false);
                }
            }
        }

        // 2. Bore a 1x1 tunnel through natural stone, dirt, and ores across the full beam reach!
        double maxBoreDist = maxReach;
        ItemStack pickaxeContext = new ItemStack(Items.NETHERITE_PICKAXE);
        Set<BlockPos> visitedBlocks = new HashSet<>();
        double furthestVisualDist = blockHit.getType() == HitResult.Type.BLOCK
                ? eye.distanceTo(blockHit.getLocation())
                : maxReach;

        int blocksBoredThisPulse = 0;
        int maxBorePerPulse = 4 + tier; // Smooth progressive boring while channeling without lag spikes!
        for (double dist = 0.85D; dist <= maxBoreDist; dist += 0.65D) {
            BlockPos p = BlockPos.containing(eye.add(normDir.scale(dist)));
            if (!visitedBlocks.add(p.immutable())) continue;

            BlockState bs = level.getBlockState(p);
            if (bs.isAir()) continue;
            if (SpellExecutionEngine.isProtectedBlockOrContainer(level, p, bs)) {
                furthestVisualDist = Math.min(furthestVisualDist, dist);
                break;
            }

            // Melt snow into steam & ice into water (or steam in ultrawarm dimensions)!
            if (bs.is(Blocks.SNOW) || bs.is(Blocks.SNOW_BLOCK) || bs.is(Blocks.POWDER_SNOW)) {
                level.removeBlock(p, false);
                level.sendParticles(ParticleTypes.CLOUD, p.getX() + 0.5D, p.getY() + 0.5D, p.getZ() + 0.5D,
                        5, 0.22D, 0.22D, 0.22D, 0.025D);
                furthestVisualDist = Math.max(furthestVisualDist, dist);
                continue;
            }
            if (bs.is(BlockTags.ICE) || bs.is(Blocks.ICE) || bs.is(Blocks.FROSTED_ICE)
                    || bs.is(Blocks.PACKED_ICE) || bs.is(Blocks.BLUE_ICE)) {
                if (level.dimensionType().ultraWarm()) {
                    level.removeBlock(p, false);
                } else {
                    level.setBlockAndUpdate(p, Blocks.WATER.defaultBlockState());
                }
                level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, p.getX() + 0.5D, p.getY() + 0.5D, p.getZ() + 0.5D,
                        5, 0.22D, 0.22D, 0.22D, 0.025D);
                furthestVisualDist = Math.max(furthestVisualDist, dist);
                continue;
            }

            // Vaporize surface water blocks directly in the 1x1 lavastream path into steam!
            if (bs.is(Blocks.WATER)) {
                level.removeBlock(p, false);
                level.sendParticles(ParticleTypes.CLOUD, p.getX() + 0.5D, p.getY() + 0.55D, p.getZ() + 0.5D,
                        4, 0.20D, 0.20D, 0.20D, 0.02D);
                furthestVisualDist = Math.max(furthestVisualDist, dist);
                continue;
            }

            float hardness = bs.getDestroySpeed(level, p);
            if (hardness < 0.0F) {
                furthestVisualDist = Math.min(furthestVisualDist, dist);
                break; // Unbreakable (e.g. Bedrock) stops the lavastream!
            }

            if (isLavastreamBoreableBlock(bs, hardness, tier) && blocksBoredThisPulse < maxBorePerPulse) {
                List<ItemStack> drops = Block.getDrops(bs, level, p, level.getBlockEntity(p), caster, pickaxeContext);
                level.removeBlock(p, false);
                for (ItemStack d : drops) {
                    if (!d.isEmpty()) {
                        Block.popResource(level, p, trySmeltRawOreDropOnly(level, d));
                    }
                }
                level.sendParticles(ParticleTypes.LAVA, p.getX() + 0.5D, p.getY() + 0.5D, p.getZ() + 0.5D,
                        5, 0.20D, 0.20D, 0.20D, 0.04D);
                level.playSound(null, p, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 0.55F, 0.78F);
                blocksBoredThisPulse++;
                furthestVisualDist = Math.max(furthestVisualDist, dist);
            } else {
                furthestVisualDist = Math.min(furthestVisualDist, dist);
                break;
            }
        }

        if (now % 6L == 0L) {
            level.playSound(null, caster.blockPosition(), SoundEvents.LAVA_POP, SoundSource.PLAYERS, 0.70F, 0.85F);
        }
    }

    /**
     * Returns {@code true} strictly for raw ore blocks (vanilla &amp; modded) eligible for lavastream boring
     * and {@code Igneous Forging} ore auto-smelting ({@code A2, A14}).
     */
    public static boolean isRawOreBlock(BlockState bs) {
        if (bs == null || bs.isAir()) {
            return false;
        }
        if (bs.is(BlockTags.COAL_ORES)
                || bs.is(BlockTags.IRON_ORES)
                || bs.is(BlockTags.COPPER_ORES)
                || bs.is(BlockTags.GOLD_ORES)
                || bs.is(BlockTags.REDSTONE_ORES)
                || bs.is(BlockTags.LAPIS_ORES)
                || bs.is(BlockTags.DIAMOND_ORES)
                || bs.is(BlockTags.EMERALD_ORES)
                || bs.is(Blocks.NETHER_QUARTZ_ORE)
                || bs.is(Blocks.NETHER_GOLD_ORE)
                || bs.is(Blocks.ANCIENT_DEBRIS)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(bs.getBlock()).getPath().toLowerCase(Locale.ROOT);
        return path.endsWith("_ore") || path.endsWith("_ores");
    }

    /**
     * Returns {@code true} strictly for raw ore drops and ore block items ({@code A2, A14}),
     * explicitly rejecting stone, cobblestone, sand, clay, logs, wood, machines, and raw meats/foods.
     */
    public static boolean isRawOreDropItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (stack.is(ItemTags.MEAT) || stack.is(ItemTags.FISHES) || stack.has(DataComponents.FOOD)) {
            return false;
        }
        if (stack.is(Items.RAW_IRON)
                || stack.is(Items.RAW_COPPER)
                || stack.is(Items.RAW_GOLD)
                || stack.is(Items.ANCIENT_DEBRIS)) {
            return true;
        }
        if (stack.getItem() instanceof BlockItem blockItem) {
            return isRawOreBlock(blockItem.getBlock().defaultBlockState());
        }
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().toLowerCase(Locale.ROOT);
        if (path.equals("raw_rubber")
                || path.equals("raw_materia_readout")
                || path.equals("raw_aurorafowl")
                || path.equals("raw_mammot_meat")
                || path.contains("meat")
                || path.contains("beef")
                || path.contains("pork")
                || path.contains("chicken")
                || path.contains("mutton")
                || path.contains("rabbit")
                || path.contains("cod")
                || path.contains("salmon")
                || path.contains("fowl")) {
            return false;
        }
        return path.startsWith("raw_") || path.endsWith("_ore") || path.endsWith("_ores");
    }

    /**
     * Smelts {@code drop} ONLY when {@link #isRawOreDropItem(ItemStack)} is {@code true},
     * leaving cobblestone, dirt, sandstone, and other terrain drops unsmelted ({@code A2, A14}).
     */
    public static ItemStack trySmeltRawOreDropOnly(ServerLevel level, ItemStack drop) {
        if (drop == null || drop.isEmpty() || !isRawOreDropItem(drop)) {
            return drop;
        }
        return NetherSpellMutationHandler.trySmeltStack(level, drop);
    }

    /**
     * Returns {@code true} strictly when {@code bs} is natural stone, dirt, or a raw ore block within
     * the tier hardness limit ({@code A2}), never matching crafted building blocks such as planks, logs,
     * glass, bricks, stone bricks, terracotta, metal blocks, or obsidian.
     */
    public static boolean isLavastreamBoreableBlock(BlockState bs, float hardness, int tier) {
        if (bs == null || bs.isAir()) {
            return false;
        }
        if (hardness < 0.0F || hardness > 4.5F + tier * 2.0F) {
            return false;
        }
        if (bs.is(Blocks.OBSIDIAN)
                || bs.is(Blocks.CRYING_OBSIDIAN)
                || bs.is(Blocks.REINFORCED_DEEPSLATE)
                || bs.is(Blocks.BEDROCK)) {
            return false;
        }
        return bs.is(BlockTags.BASE_STONE_OVERWORLD)
                || bs.is(BlockTags.BASE_STONE_NETHER)
                || bs.is(Blocks.COBBLESTONE)
                || bs.is(Blocks.COBBLED_DEEPSLATE)
                || bs.is(Blocks.MOSSY_COBBLESTONE)
                || bs.is(Blocks.CALCITE)
                || bs.is(Blocks.DRIPSTONE_BLOCK)
                || bs.is(Blocks.BASALT)
                || bs.is(Blocks.SMOOTH_BASALT)
                || bs.is(Blocks.BLACKSTONE)
                || bs.is(Blocks.SANDSTONE)
                || bs.is(Blocks.RED_SANDSTONE)
                || bs.is(BlockTags.DIRT)
                || isRawOreBlock(bs);
    }

    // =========================================================================
    // FORM MUTATION 3 — CALDERA SHOCKWAVE NOVA (RADIAL BURST — A3)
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
        // Section 6.14 Caldera Shockwave Nova (A3):
        // Explosive 360-degree volcanic eruption (tier-scaled 6m+ radius) knocking mobs backward,
        // setting enemies ablaze (Harm-gated HP damage, 0 item auto-smelting), and turning floor blocks
        // across the full eruption radius into temporary contained lava / magma crusts at random!
        int tier = spell.getEffectiveTier();
        double r = Math.max(6.0D, radius);
        boolean wardSafe = spell.hasWardFriendlyFireSafeguard();
        boolean allowHarm = !spell.prefix().enforcesZeroEntityHarm();

        SpellWorldVfxManager.broadcastRadialNova(level, center, r, EssenceType.MAGMA, EssenceType.EARTH, tier);
        SpellWorldVfxManager.broadcastGeyserPlume(level, center, 1.8D, 3.8D, EssenceType.MAGMA, EssenceType.NETHER, 36, tier);

        if (allowHarm) {
            AABB box = new AABB(center.x - r, center.y - 2.0D, center.z - r, center.x + r, center.y + 3.0D, center.z + r);
            for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive)) {
                if (foe == caster || isFriendlySummon(foe, caster) || foe.position().distanceTo(center) > r + 0.5D) continue;
                if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, caster, wardSafe)) continue;

                foe.igniteForSeconds(6);
                if (!SpellCombatReactionEngine.isBossEntity(level, foe)) {
                    Vec3 away = foe.position().subtract(center);
                    Vec3 horiz = new Vec3(away.x, 0.0D, away.z);
                    Vec3 push = horiz.lengthSqr() > 1.0E-4D ? horiz.normalize() : new Vec3(1.0D, 0.0D, 0.0D);
                    SpellExecutionEngine.applySyncedMotion(foe, new Vec3(push.x * 1.35D, 0.45D, push.z * 1.35D));
                }
            }
        }

        // Turn random floor blocks across the full eruption radius into contained molten Lava (flush in solid floor)
        // or Magma Block crusts on exposed ledges, restoring 100% cleanly after 100 ticks (5.0s)!
        Map<BlockPos, BlockState> moltenFloor = new LinkedHashMap<>();
        BlockPos cPos = findGroundSurfaceNear(level, BlockPos.containing(center));
        int scanR = (int) Math.ceil(r);
        double maxDistSq = (r + 0.25D) * (r + 0.25D);
        for (int dx = -scanR; dx <= scanR; dx++) {
            for (int dz = -scanR; dz <= scanR; dz++) {
                if ((dx * dx + dz * dz) > maxDistSq) continue;
                if (level.random.nextFloat() >= 0.28F) continue;
                BlockPos floorCell = findGroundSurfaceNear(level, cPos.offset(dx, 1, dz));
                BlockState bs = level.getBlockState(floorCell);
                if (bs.isSolidRender()
                        && level.getBlockState(floorCell.above()).isAir()
                        && !bs.is(Blocks.MAGMA_BLOCK)
                        && !bs.is(Blocks.LAVA)
                        && !SpellExecutionEngine.isProtectedBlockOrContainer(level, floorCell, bs)) {
                    moltenFloor.put(floorCell.immutable(), bs);
                }
            }
        }
        if (!moltenFloor.isEmpty()) {
            Set<BlockPos> cellSet = moltenFloor.keySet();
            for (BlockPos imm : cellSet) {
                boolean contained = isContainedFloorLavaCell(level, imm, cellSet);
                level.setBlockAndUpdate(imm, (contained ? Blocks.LAVA : Blocks.MAGMA_BLOCK).defaultBlockState());
            }
            SpellLingeringZoneManager.registerZone(level, new SpellLingeringZoneManager.ActiveSpellZone(
                    caster, center, r, 100, level.getGameTime(), null, null, EssenceType.MAGMA, 1.0F,
                    (srv, zone, elapsed) -> {
                        if (elapsed < zone.maxDurationTicks) {
                            return true;
                        }
                        moltenFloor.forEach((pos, orig) -> {
                            BlockState cur = srv.getBlockState(pos);
                            if (cur.is(Blocks.MAGMA_BLOCK) || cur.is(Blocks.LAVA)
                                    || cur.is(Blocks.OBSIDIAN) || cur.is(Blocks.COBBLESTONE)) {
                                srv.setBlockAndUpdate(pos, orig);
                            }
                        });
                        return false;
                    }
            ));
        }

        alertHostilesToVolcanicBlast(level, caster, center, spell);
        level.sendParticles(ParticleTypes.LAVA, center.x, center.y + 0.55D, center.z, 38, 2.2D, 0.55D, 2.2D, 0.10D);
        level.playSound(null, BlockPos.containing(center), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.95F, 0.74F);
    }

    // =========================================================================
    // FORM MUTATION 4 — VOLCANIC SLAG CLEAVE (TOUCH / STRIKE — A4)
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
        // Section 6.14 Volcanic Slag Cleave (A4):
        // Coats all cleaved targets in molten slag at full 100% potency across direct & primed swings,
        // setting them ablaze for 6s, shredding Armor Toughness by 30% for 4s (80t), and auto-smelting
        // both slain mob drops and nearby loose floor items!
        int tier = spell.getEffectiveTier();
        boolean wardSafe = spell.hasWardFriendlyFireSafeguard();
        boolean hasHarm = slotExecutesHarmVerb(slot);
        boolean allowHarm = !spell.prefix().enforcesZeroEntityHarm();
        float fullPotency = Math.max(0.45F, apparatusPotency) * spell.flawProfile().getPotencyMultiplier();
        Vec3 slashDir = direction.lengthSqr() > 1.0E-4D ? direction.normalize() : caster.getLookAngle().normalize();

        SpellWorldVfxManager.broadcastCrescentSlash(
                level, caster.getEyePosition().subtract(0.0D, 0.28D, 0.0D),
                slashDir, 2.95D, EssenceType.MAGMA, EssenceType.EARTH, tier
        );

        for (LivingEntity hit : hitEntities) {
            if (hit == null || hit == caster || isFriendlySummon(hit, caster)) continue;
            if (!allowHarm) {
                NetherSpellMutationHandler.autoSmeltDroppedItems(level, hit.getBoundingBox().inflate(2.5D));
                continue;
            }
            applyVolcanicSlagStrikeEffects(level, caster, hit, tier, fullPotency, wardSafe, !hasHarm);
        }
        level.playSound(null, caster.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.78F, 0.75F);
    }

    /**
     * Shared {@code Volcanic Slag Cleave} rider ({@code A4}) invoked across both direct Touch casts
     * and primed physical melee swings in {@code SpellCombatReactionEngine}.
     */
    public static void applyVolcanicSlagStrikeEffects(
            ServerLevel level,
            @Nullable LivingEntity caster,
            LivingEntity target,
            int tier,
            float flawPotency,
            boolean wardSafe,
            boolean dealBonusSlagDamage
    ) {
        if (target == null || target == caster || isFriendlySummon(target, caster)) {
            return;
        }
        if (caster != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(target, caster, wardSafe)) {
            return;
        }

        if (!target.isAlive()) {
            NetherSpellMutationHandler.autoSmeltDroppedItems(level, target.getBoundingBox().inflate(2.5D));
            level.sendParticles(ParticleTypes.LAVA, target.getX(), target.getY(0.75D), target.getZ(),
                    14, 0.30D, 0.35D, 0.30D, 0.06D);
            return;
        }

        long now = level.getGameTime();
        EntityHelper.getPersistentData(target).putLong(SpellLingeringZoneManager.TAG_NETHER_AUTO_SMELT_UNTIL, now + 100L);
        EntityHelper.getPersistentData(target).putLong(SpellLingeringZoneManager.TAG_UNQUENCHABLE_FIRE_UNTIL, now + 120L);
        target.igniteForSeconds(6);
        SpellCombatReactionEngine.applyPercentageArmorShred(target, level, 0.0D, 0.30D, 80L);

        if (dealBonusSlagDamage) {
            float strikeDmg = MateriaStageTable.getBaseCombatDamageHp(Math.clamp(tier, 1, 10)) * flawPotency;
            SpellCombatReactionEngine.hurtWithMagmaMateriaAdvantage(level, target, caster, strikeDmg, true, true);
        }

        NetherSpellMutationHandler.autoSmeltDroppedItems(level, target.getBoundingBox().inflate(2.5D));
        level.sendParticles(ParticleTypes.LAVA, target.getX(), target.getY(0.75D), target.getZ(),
                14, 0.30D, 0.35D, 0.30D, 0.06D);
    }

    // =========================================================================
    // FORM MUTATION 5 — IGNEOUS ARMOR MANTLE (AURA / SELF — A5)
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
        // Section 6.14 Igneous Armor Mantle (A5):
        // Coats caster in thick obsidian/pumice plates granting +4 Armor, 50% knockback resistance,
        // 100% fire/lava/hot-floor immunity, and a minor -10% movement speed penalty, while radiating
        // intense heat in a 4-block radius that melts snow/ice and vaporizes adjacent water sources into steam!
        int tier = spell.getEffectiveTier();
        int dur = 200 + tier * 40;
        long now = level.getGameTime();

        CompoundTag data = EntityHelper.getPersistentData(caster);
        data.putLong(SpellLingeringZoneManager.TAG_MAGMA_MANTLE_UNTIL, now + dur);
        data.putInt("SpellWardTier", tier);

        caster.clearFire();
        caster.setTicksFrozen(0);
        SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(caster, level, 4.0D, 0.0D, 0.50D, -0.10D, dur);
        SpellCombatReactionEngine.syncEntityBarrierState(level, caster, 0.85F, null);

        SpellWorldVfxManager.broadcastWardShell(
                level, caster.position(), Math.max(1.38D, caster.getBbWidth() * 1.40D),
                EssenceType.MAGMA, EssenceType.EARTH, Math.min(dur, 120), tier
        );
        SpellWorldVfxManager.broadcastArcaneSeal(
                level, caster.position().add(0.0D, 0.04D, 0.0D), 4.0D, EssenceType.MAGMA, EssenceType.EARTH, 52, tier
        );
        level.sendParticles(ParticleTypes.LAVA, caster.getX(), caster.getY(0.8D), caster.getZ(),
                24, 0.45D, 0.55D, 0.45D, 0.06D);
        level.playSound(null, caster.blockPosition(), SoundEvents.BASALT_PLACE, SoundSource.PLAYERS, 0.90F, 0.72F);
        level.playSound(null, caster.blockPosition(), SoundEvents.LAVA_POP, SoundSource.PLAYERS, 0.75F, 0.85F);

        radiateIgneousMantleHeat(level, caster.position());
    }

    /**
     * Radiates {@code Igneous Armor Mantle} thermal heat around {@code center} ({@code A5}):
     * uncapped snow &amp; ice melting across the full {@code 4.0m} radius ({@code distSq <= 16.25D}),
     * and water source / bubble column vaporization strictly within immediate adjacent range
     * {@code <= 1.5m} ({@code distSq <= 2.60D}).
     */
    public static void radiateIgneousMantleHeat(ServerLevel level, Vec3 center) {
        BlockPos origin = BlockPos.containing(center);
        boolean ultraWarm = level.dimensionType().ultraWarm();
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-4, -4, -4), origin.offset(4, 4, 4))) {
            Vec3 cellCenter = Vec3.atCenterOf(p);
            double distSq = cellCenter.distanceToSqr(center);
            if (distSq > 16.25D) {
                continue;
            }
            BlockState bs = level.getBlockState(p);
            if (bs.isAir() || SpellExecutionEngine.isProtectedBlockOrContainer(level, p, bs)) {
                continue;
            }

            if (bs.is(Blocks.SNOW) || bs.is(Blocks.SNOW_BLOCK) || bs.is(Blocks.POWDER_SNOW)) {
                level.removeBlock(p, false);
                level.sendParticles(ParticleTypes.CLOUD, cellCenter.x, cellCenter.y, cellCenter.z,
                        4, 0.20D, 0.20D, 0.20D, 0.02D);
                continue;
            }

            if (bs.is(BlockTags.ICE) || bs.is(Blocks.ICE) || bs.is(Blocks.FROSTED_ICE)
                    || bs.is(Blocks.PACKED_ICE) || bs.is(Blocks.BLUE_ICE)) {
                if (ultraWarm) {
                    level.removeBlock(p, false);
                } else {
                    level.setBlockAndUpdate(p, Blocks.WATER.defaultBlockState());
                }
                level.sendParticles(ParticleTypes.CLOUD, cellCenter.x, cellCenter.y, cellCenter.z,
                        4, 0.20D, 0.20D, 0.20D, 0.02D);
                continue;
            }

            if (distSq <= 2.60D
                    && ((bs.is(Blocks.WATER) && bs.getFluidState().isSource()) || bs.is(Blocks.BUBBLE_COLUMN))) {
                level.removeBlock(p, false);
                level.sendParticles(ParticleTypes.CLOUD, cellCenter.x, cellCenter.y + 0.1D, cellCenter.z,
                        5, 0.22D, 0.22D, 0.22D, 0.025D);
            }
        }
    }

    // =========================================================================
    // FORM MUTATION 6 — VOLCANIC VENT GEYSER TRAP (GLYPH / TRAP — A6)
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
        // Section 4.6 & 6.14 Volcanic Vent Geyser Trap (A6):
        // - Surface-snapped volcanic vent trap (1.0s arming, 10m or Tier 5+ indefinite lifetime, 50% Sneak-Right-Click disarm refund)
        // - Supports Single-Use Detonator (100%) and Repeating Glyphic Sentry (3 pulses @ 60%, read from slot.formPart().subMode())
        // - Harm-gated HP damage (0 standalone initial/tick HP damage unless Harm is slotted, 0 item auto-smelting)
        // - Erupts in a vertical column of molten lava & steam for 3.0s (60t), launches triggering mobs 8 blocks upward,
        //   ignites them in fire, and turns a 3x3 ground area into temporary contained lava/magma blocks!
        int tier = spell.getEffectiveTier();
        int maxWaitTicks = tier >= 5 ? Integer.MAX_VALUE : 12_000;
        BlockPos surfaceBlock = findGroundSurfaceNear(level, BlockPos.containing(glyphCenter));
        Vec3 snappedCenter = new Vec3(glyphCenter.x, surfaceBlock.getY() + 1.02D, glyphCenter.z);
        double padRad = Math.max(2.0D, Math.min(3.2D, radius));

        String subMode = slot.formPart().subMode();
        String normalizedSub = subMode == null ? "" : subMode.toLowerCase(Locale.ROOT);
        final boolean repeatingSentry = normalizedSub.contains("repeat") || normalizedSub.contains("sentry");
        final int[] pulsesRemaining = {repeatingSentry ? 3 : 1};
        final long[] cooldownUntilTick = {0L};

        SpellWorldVfxManager.broadcastArcaneSeal(level, snappedCenter, 2.2D, EssenceType.MAGMA, EssenceType.EARTH, 52, tier);
        level.sendParticles(
                TimedTintableParticleOption.linear(ModParticles.RUNE_KENAZ.get(), MAGMA_BRUTE_HEX_COLOR, 32, 0.90F, 0.04F),
                snappedCenter.x, snappedCenter.y + 0.08D, snappedCenter.z, 5, 0.45D, 0.05D, 0.45D, 0.005D
        );
        level.playSound(null, BlockPos.containing(snappedCenter), SoundEvents.BASALT_PLACE, SoundSource.PLAYERS, 0.85F, 0.78F);

        SpellLingeringZoneManager.registerZone(level, new SpellLingeringZoneManager.ActiveSpellZone(
                caster, snappedCenter, 2.5D, maxWaitTicks, level.getGameTime(), spell, slot, fallbackMateria, apparatusPotency,
                (srv, zone, elapsed) -> {
                    if (elapsed > zone.maxDurationTicks || pulsesRemaining[0] <= 0) return false;
                    if (elapsed % 20 == 0) {
                        srv.sendParticles(ParticleTypes.DRIPPING_LAVA,
                                zone.center.x, zone.center.y + 0.08D, zone.center.z, 3, 0.35D, 0.05D, 0.35D, 0.01D);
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
                    List<LivingEntity> stepped = srv.getEntitiesOfClass(LivingEntity.class, triggerBox, e ->
                            e.isAlive()
                                    && e != owner
                                    && !isFriendlySummon(e, owner)
                                    && (owner == null || !SpellCombatReactionEngine.isProtectedFromOffensiveSpell(e, owner, wardSafe))
                    );
                    if (stepped.isEmpty()) return true;

                    float pulseScale = repeatingSentry ? 0.60F : 1.0F;
                    boolean hasHarm = slotExecutesHarmVerb(zone.slot);
                    float flawPot = zone.spell != null ? zone.spell.flawProfile().getPotencyMultiplier() : 1.0F;

                    // 1. Convert 3x3 ground area into contained molten Lava (flush in solid basin) / Magma Block rim!
                    Map<BlockPos, BlockState> savedFloor = new LinkedHashMap<>();
                    BlockPos floorCenter = findGroundSurfaceNear(srv, BlockPos.containing(zone.center));
                    for (BlockPos p : BlockPos.betweenClosed(floorCenter.offset(-1, 0, -1), floorCenter.offset(1, 0, 1))) {
                        BlockState bs = srv.getBlockState(p);
                        if (bs.isSolidRender()
                                && srv.getBlockState(p.above()).isAir()
                                && !bs.is(Blocks.MAGMA_BLOCK)
                                && !bs.is(Blocks.LAVA)
                                && !SpellExecutionEngine.isProtectedBlockOrContainer(srv, p, bs)) {
                            savedFloor.put(p.immutable(), bs);
                        }
                    }
                    if (!savedFloor.isEmpty()) {
                        Set<BlockPos> basinSet = savedFloor.keySet();
                        for (BlockPos imm : basinSet) {
                            boolean contained = isContainedFloorLavaCell(srv, imm, basinSet);
                            srv.setBlockAndUpdate(imm, (contained ? Blocks.LAVA : Blocks.MAGMA_BLOCK).defaultBlockState());
                        }
                    }

                    // 2. Broadcast 3-second (60t) 8-block vertical molten lava & steam geyser column!
                    SpellWorldVfxManager.broadcastGeyserPlume(
                            srv, zone.center, 1.85D, 8.2D, EssenceType.MAGMA, EssenceType.NETHER, 60, tier
                    );
                    SpellWorldVfxManager.broadcastRadialNova(
                            srv, zone.center, 3.0D, EssenceType.MAGMA, EssenceType.EARTH, tier
                    );

                    // 3. Launch triggering mobs 8 blocks upward (vy = 1.21 -> ~8.3m apex in 0.08g physics) & ignite!
                    for (LivingEntity v : stepped) {
                        if (allowHarm) {
                            v.igniteForSeconds(6);
                            if (!SpellCombatReactionEngine.isBossEntity(srv, v)) {
                                Vec3 cur = v.getDeltaMovement();
                                SpellExecutionEngine.applySyncedMotion(v, new Vec3(cur.x * 0.30D, 1.21D, cur.z * 0.30D));
                            }
                        }
                        if (zone.spell != null && zone.slot != null) {
                            SpellExecutionEngine.deliverSubSpellOnEntity(
                                    srv, owner, v, new Vec3(0.0D, 1.0D, 0.0D),
                                    zone.spell, zone.slot, zone.fallbackMateria, zone.apparatusPotency * pulseScale
                            );
                        }
                    }
                    srv.playSound(null, BlockPos.containing(zone.center), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.90F, 0.82F);

                    // 4. Sustain the vertical column of molten lava and steam for 3.0 seconds (60 ticks), then restore the 3x3 floor!
                    SpellLingeringZoneManager.registerZone(srv, new SpellLingeringZoneManager.ActiveSpellZone(
                            owner, zone.center, 2.2D, 60, now, zone.spell, zone.slot, EssenceType.MAGMA, pulseScale,
                            (vsrv, vzone, velapsed) -> {
                                if (velapsed >= vzone.maxDurationTicks) {
                                    savedFloor.forEach((pos, orig) -> {
                                        BlockState cur = vsrv.getBlockState(pos);
                                        if (cur.is(Blocks.MAGMA_BLOCK) || cur.is(Blocks.LAVA)
                                                || cur.is(Blocks.OBSIDIAN) || cur.is(Blocks.COBBLESTONE)) {
                                            vsrv.setBlockAndUpdate(pos, orig);
                                        }
                                    });
                                    return false;
                                }
                                if (velapsed % 5 == 0) {
                                    vsrv.sendParticles(ParticleTypes.LAVA, vzone.center.x, vzone.center.y + 2.2D, vzone.center.z,
                                            10, 0.40D, 2.2D, 0.40D, 0.07D);
                                    vsrv.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, vzone.center.x, vzone.center.y + 2.8D, vzone.center.z,
                                            8, 0.45D, 2.0D, 0.45D, 0.04D);
                                    vsrv.sendParticles(ParticleTypes.CLOUD, vzone.center.x, vzone.center.y + 3.4D, vzone.center.z,
                                            6, 0.48D, 1.8D, 0.48D, 0.05D);
                                }
                                if (velapsed > 0 && velapsed % 12 == 0
                                        && (zone.spell == null || !zone.spell.prefix().enforcesZeroEntityHarm())) {
                                    LivingEntity gOwner = vzone.resolveCaster(vsrv);
                                    AABB column = new AABB(
                                            vzone.center.x - 1.85D, vzone.center.y - 1.0D, vzone.center.z - 1.85D,
                                            vzone.center.x + 1.85D, vzone.center.y + 8.5D, vzone.center.z + 1.85D
                                    );
                                    for (LivingEntity inCol : vsrv.getEntitiesOfClass(LivingEntity.class, column, e -> e.isAlive() && e != gOwner)) {
                                        if (isFriendlySummon(inCol, gOwner)) continue;
                                        if (gOwner != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(inCol, gOwner, wardSafe)) {
                                            continue;
                                        }
                                        inCol.igniteForSeconds(5);
                                        if (hasHarm && (zone.spell == null || !zone.spell.prefix().enforcesZeroEntityHarm())) {
                                            SpellCombatReactionEngine.hurtWithMagmaMateriaAdvantage(
                                                    vsrv, inCol, gOwner, (2.2F + tier * 0.60F) * flawPot * pulseScale, false, false
                                            );
                                        }
                                        if (!SpellCombatReactionEngine.isBossEntity(vsrv, inCol) && inCol.getDeltaMovement().y < 0.82D) {
                                            Vec3 cv = inCol.getDeltaMovement();
                                            SpellExecutionEngine.applySyncedMotion(inCol, new Vec3(cv.x * 0.35D, 0.92D, cv.z * 0.35D));
                                        }
                                    }
                                }
                                return true;
                            }
                    ));

                    pulsesRemaining[0]--;
                    if (repeatingSentry && pulsesRemaining[0] > 0) {
                        cooldownUntilTick[0] = now + 80L; // Re-arm cleanly right after the 3.0s (60t) geyser + 1.0s settle!
                        return true;
                    }
                    return false;
                }
        ).markDisarmableGlyph());
        return true;
    }

    // =========================================================================
    // FORM MUTATION 7 — PYROCLASTIC SURGE (CONE / SPRAY — A7)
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
        // Section 6.14 Pyroclastic Surge (A7):
        // Exact 60-degree cone (+/- 30 deg) of molten lava splatter and burning pumice across full tier-scaled reach;
        // deals surge damage (when Harm is not already slotted), pushes enemies backward, ignites struck mobs in fire,
        // turns water sources into obsidian and flowing water into cobblestone, melts snow/ice into steam/water,
        // and auto-smelts loose dropped items strictly inside the 60-degree cone!
        int tier = spell.getEffectiveTier();
        Vec3 normDir = direction.lengthSqr() > 1.0E-4D ? direction.normalize() : caster.getLookAngle().normalize();
        Vec3 eye = caster.getEyePosition().subtract(0.0D, 0.20D, 0.0D);
        double reach = Math.max(6.0D, coneRange);
        double cosHalfCone = PYROCLASTIC_SURGE_HALF_CONE_COS;
        boolean wardSafe = spell.hasWardFriendlyFireSafeguard();
        boolean hasHarm = slotExecutesHarmVerb(slot);
        boolean allowHarm = !spell.prefix().enforcesZeroEntityHarm();
        float surgeDmg = MateriaStageTable.getBaseCombatDamageHp(tier)
                * Math.max(0.40F, apparatusPotency) * 0.65F * spell.flawProfile().getPotencyMultiplier();

        SpellWorldVfxManager.broadcastVortexCone(
                level, eye, normDir, reach, EssenceType.MAGMA, EssenceType.EARTH, tier
        );

        // 1. Filter ALL hitTargets + extra entities strictly to the exact 60-degree cone across the full reach
        Set<UUID> struckIds = new HashSet<>();
        AABB coneBox = caster.getBoundingBox().expandTowards(normDir.scale(reach)).inflate(reach * 0.65D);

        for (LivingEntity hit : hitTargets) {
            if (hit == null || !hit.isAlive() || hit == caster || isFriendlySummon(hit, caster)) continue;
            if (!isInsideSixtyDegreeCone(eye, normDir, reach, hit)) continue;
            if (!struckIds.add(hit.getUUID())) continue;
            if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(hit, caster, wardSafe)) continue;

            if (allowHarm) {
                hit.igniteForSeconds(6);
                if (!SpellCombatReactionEngine.isBossEntity(level, hit)) {
                    SpellExecutionEngine.applySyncedMotion(hit, new Vec3(normDir.x * 1.22D, 0.36D, normDir.z * 1.22D));
                }
                if (!hasHarm) {
                    SpellCombatReactionEngine.hurtWithMagmaMateriaAdvantage(level, hit, caster, surgeDmg, false, true);
                }
            }
        }

        for (LivingEntity extra : level.getEntitiesOfClass(LivingEntity.class, coneBox, LivingEntity::isAlive)) {
            if (extra == caster || isFriendlySummon(extra, caster) || !struckIds.add(extra.getUUID())) continue;
            if (!isInsideSixtyDegreeCone(eye, normDir, reach, extra)) continue;
            if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(extra, caster, wardSafe)) continue;

            if (allowHarm) {
                extra.igniteForSeconds(6);
                if (!SpellCombatReactionEngine.isBossEntity(level, extra)) {
                    SpellExecutionEngine.applySyncedMotion(extra, new Vec3(normDir.x * 1.22D, 0.36D, normDir.z * 1.22D));
                }
            }
            SpellExecutionEngine.deliverSubSpellOnEntity(
                    level, caster, extra, normDir, spell, slot, fallbackMateria, apparatusPotency
            );
            if (allowHarm && !hasHarm && extra.isAlive()) {
                SpellCombatReactionEngine.hurtWithMagmaMateriaAdvantage(level, extra, caster, surgeDmg, false, true);
            }
        }

        // 2. Sweep the exact 60-degree 3D cone volume across full uncapped reach:
        //    water sources -> Obsidian, flowing water -> Cobblestone, snow -> steam, ice -> Water (or steam in ultraWarm)!
        int boxR = (int) Math.ceil(reach);
        BlockPos originBlock = BlockPos.containing(eye);
        boolean ultraWarm = level.dimensionType().ultraWarm();
        boolean quenchedWater = false;
        for (BlockPos p : BlockPos.betweenClosed(
                originBlock.offset(-boxR, -boxR, -boxR),
                originBlock.offset(boxR, boxR, boxR))) {
            Vec3 cellCenter = Vec3.atCenterOf(p);
            Vec3 rel = cellCenter.subtract(eye);
            double dist = rel.length();
            if (dist < 0.5D || dist > reach + 0.6D) continue;
            if (rel.scale(1.0D / dist).dot(normDir) < cosHalfCone) continue;

            BlockState bs = level.getBlockState(p);
            if (bs.isAir() || SpellExecutionEngine.isProtectedBlockOrContainer(level, p, bs)) continue;

            if (bs.is(Blocks.WATER)) {
                boolean isSource = bs.getFluidState().isSource();
                level.setBlockAndUpdate(p, (isSource ? Blocks.OBSIDIAN : Blocks.COBBLESTONE).defaultBlockState());
                level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        cellCenter.x, cellCenter.y + 0.35D, cellCenter.z, 3, 0.18D, 0.20D, 0.18D, 0.02D);
                quenchedWater = true;
            } else if (bs.is(Blocks.SNOW) || bs.is(Blocks.SNOW_BLOCK) || bs.is(Blocks.POWDER_SNOW)) {
                level.removeBlock(p, false);
                level.sendParticles(ParticleTypes.CLOUD,
                        cellCenter.x, cellCenter.y + 0.25D, cellCenter.z, 3, 0.18D, 0.18D, 0.18D, 0.02D);
            } else if (bs.is(BlockTags.ICE) || bs.is(Blocks.ICE) || bs.is(Blocks.FROSTED_ICE)
                    || bs.is(Blocks.PACKED_ICE) || bs.is(Blocks.BLUE_ICE)) {
                if (ultraWarm) {
                    level.removeBlock(p, false);
                } else {
                    level.setBlockAndUpdate(p, Blocks.WATER.defaultBlockState());
                }
                level.sendParticles(ParticleTypes.CLOUD,
                        cellCenter.x, cellCenter.y + 0.25D, cellCenter.z, 4, 0.20D, 0.20D, 0.20D, 0.02D);
                quenchedWater = true;
            }
        }

        // 3. Auto-smelt loose ItemEntity stacks strictly inside the exact 60-degree cone!
        for (ItemEntity itemEntity : level.getEntitiesOfClass(ItemEntity.class, coneBox, ItemEntity::isAlive)) {
            if (!isInsideSixtyDegreeCone(eye, normDir, reach, itemEntity)) continue;
            ItemStack in = itemEntity.getItem();
            ItemStack smelted = NetherSpellMutationHandler.trySmeltStack(level, in);
            if (smelted != in) {
                itemEntity.setItem(smelted);
                level.sendParticles(ParticleTypes.FLAME, itemEntity.getX(), itemEntity.getY() + 0.2D, itemEntity.getZ(),
                        6, 0.12D, 0.12D, 0.12D, 0.02D);
            }
        }

        if (quenchedWater) {
            level.playSound(null, caster.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.75F, 1.10F);
        }
        level.sendParticles(ParticleTypes.LAVA,
                eye.x + normDir.x * 2.4D, eye.y + normDir.y * 2.4D, eye.z + normDir.z * 2.4D,
                28, 0.85D, 0.45D, 0.85D, 0.08D);
        level.playSound(null, caster.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.85F, 0.72F);
    }

    private static boolean isInsideSixtyDegreeCone(Vec3 origin, Vec3 normDir, double maxRange, Entity candidate) {
        Vec3 toCenter = candidate.getBoundingBox().getCenter().subtract(origin);
        double dist = toCenter.length();
        if (dist <= 1.0E-4D || dist > maxRange + 0.6D) {
            return false;
        }
        return toCenter.scale(1.0D / dist).dot(normDir) >= PYROCLASTIC_SURGE_HALF_CONE_COS;
    }

    // =========================================================================
    // FORM MUTATION 8 — VOLCANIC METEORITE BOMBARDMENT (RAIN / SKYFALL — A8)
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
        // Section 4.8 & 6.14 Volcanic Meteorite Bombardment (A8):
        // Cave-ceiling-adaptive barrage of exploding molten magma boulders over 6.0 seconds (120t)
        // across the full tier-scaled radius (6.0m+ -> 12m+ diameter); repeatedly staggers mobs with heavy
        // impact impulses (Harm-gated HP damage, 0 mob-kill auto-smelt tag), leaves surface fires burning
        // naturally after the bombardment ends, vaporizes water pools & snow/ice across the full radius,
        // and auto-smelts loose dropped items on the ground inside rSq!
        int tier = spell.getEffectiveTier();
        double r = Math.max(6.0D, radius);
        BlockPos groundPos = findGroundSurfaceNear(level, BlockPos.containing(impactCenter));
        Vec3 anchoredGround = new Vec3(impactCenter.x, groundPos.getY() + 1.0D, impactCenter.z);
        double riftClearance = probeOverheadClearance(level, groundPos.above(), 10);

        SpellWorldVfxManager.broadcastSkyfallPillar(
                level, anchoredGround, r, EssenceType.MAGMA, EssenceType.EARTH, 120, tier
        );
        final int[] placedFires = {0};

        SpellLingeringZoneManager.registerZone(level, new SpellLingeringZoneManager.ActiveSpellZone(
                caster, anchoredGround, r, 120, level.getGameTime(), spell, slot, fallbackMateria, apparatusPotency,
                (srv, zone, elapsed) -> {
                    if (elapsed > zone.maxDurationTicks) {
                        // Leave placed surface Blocks.FIRE burning naturally after the 6.0s bombardment ends (A8)!
                        return false;
                    }

                    boolean zeroHarm = zone.spell != null && zone.spell.prefix().enforcesZeroEntityHarm();

                    // Visual falling magma boulders crashing inside the cave/sky clearance every 6 ticks
                    if (elapsed % 6 == 0) {
                        double ang = srv.random.nextDouble() * Math.PI * 2.0D;
                        double dist = Math.sqrt(srv.random.nextDouble()) * (zone.radius * 0.90D);
                        Vec3 strikeSpot = zone.center.add(Math.cos(ang) * dist, 0.05D, Math.sin(ang) * dist);
                        SpellWorldVfxManager.broadcastProjectileImpact(
                                srv, strikeSpot, new Vec3(0.0D, 1.0D, 0.0D), EssenceType.MAGMA, EssenceType.EARTH, 1.35F, tier
                        );
                        srv.sendParticles(ParticleTypes.LAVA,
                                zone.center.x, zone.center.y + Math.min(5.5D, riftClearance * 0.72D), zone.center.z,
                                12, zone.radius * 0.50D, 0.85D, zone.radius * 0.50D, 0.08D);
                        BlockPos fireCand = BlockPos.containing(strikeSpot);
                        BlockState fireCandState = srv.getBlockState(fireCand);
                        if (!zeroHarm
                                && placedFires[0] < 28
                                && fireCandState.isAir()
                                && !SpellExecutionEngine.isUnbreakableOrBlockEntity(srv, fireCand, fireCandState)
                                && srv.getBlockState(fireCand.below()).isSolidRender()
                                && srv.random.nextFloat() < 0.45F) {
                            srv.setBlockAndUpdate(fireCand, Blocks.FIRE.defaultBlockState());
                            placedFires[0]++;
                        }
                    }

                    // Heavy bombardment wave every 15 ticks (8 waves over 6.0s)
                    if (elapsed % 15 == 0) {
                        LivingEntity owner = zone.resolveCaster(srv);
                        boolean wardSafe = zone.spell != null && zone.spell.hasWardFriendlyFireSafeguard();

                        // Vaporize water pools & melt snow/ice across the full tier-scaled bombardment zone!
                        BlockPos cPos = BlockPos.containing(zone.center);
                        int br = (int) Math.ceil(zone.radius);
                        double rSq = (zone.radius + 0.5D) * (zone.radius + 0.5D);
                        for (BlockPos p : BlockPos.betweenClosed(cPos.offset(-br, -2, -br), cPos.offset(br, 2, br))) {
                            double bdx = (p.getX() + 0.5D) - zone.center.x;
                            double bdz = (p.getZ() + 0.5D) - zone.center.z;
                            if ((bdx * bdx + bdz * bdz) > rSq) continue;
                            BlockState bs = srv.getBlockState(p);
                            if (bs.isAir() || SpellExecutionEngine.isProtectedBlockOrContainer(srv, p, bs)) continue;
                            if (bs.is(Blocks.WATER) || bs.is(Blocks.BUBBLE_COLUMN)) {
                                srv.removeBlock(p, false);
                                srv.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                                        p.getX() + 0.5D, p.getY() + 0.5D, p.getZ() + 0.5D, 3, 0.2D, 0.2D, 0.2D, 0.02D);
                            } else if (bs.is(Blocks.SNOW) || bs.is(Blocks.SNOW_BLOCK) || bs.is(Blocks.POWDER_SNOW)
                                    || bs.is(BlockTags.ICE) || bs.is(Blocks.ICE) || bs.is(Blocks.FROSTED_ICE)
                                    || bs.is(Blocks.PACKED_ICE) || bs.is(Blocks.BLUE_ICE)) {
                                srv.removeBlock(p, false);
                            }
                        }

                        AABB area = new AABB(
                                zone.center.x - zone.radius, zone.center.y - 2.0D, zone.center.z - zone.radius,
                                zone.center.x + zone.radius, zone.center.y + Math.max(4.5D, riftClearance), zone.center.z + zone.radius
                        );
                        for (ItemEntity itemEntity : srv.getEntitiesOfClass(ItemEntity.class, area, ItemEntity::isAlive)) {
                            double idx = itemEntity.getX() - zone.center.x;
                            double idz = itemEntity.getZ() - zone.center.z;
                            if ((idx * idx + idz * idz) <= rSq) {
                                NetherSpellMutationHandler.autoSmeltDroppedItems(srv, itemEntity.getBoundingBox().inflate(0.05D));
                            }
                        }

                        for (LivingEntity v : srv.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && e != owner)) {
                            if (isFriendlySummon(v, owner)) continue;
                            double dx = v.getX() - zone.center.x;
                            double dz = v.getZ() - zone.center.z;
                            if ((dx * dx + dz * dz) > rSq) continue;
                            if (owner != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(v, owner, wardSafe)) {
                                continue;
                            }
                            if (!zeroHarm) {
                                v.igniteForSeconds(6);
                                // Stagger mobs with heavy concussive meteorite impact impulse!
                                if (!SpellCombatReactionEngine.isBossEntity(srv, v)) {
                                    double jx = (srv.random.nextDouble() - 0.5D) * 0.48D;
                                    double jz = (srv.random.nextDouble() - 0.5D) * 0.48D;
                                    double jy = v.onGround() ? 0.34D : -0.45D;
                                    SpellExecutionEngine.applySyncedMotion(v, new Vec3(jx, jy, jz));
                                }
                            }
                            if (zone.spell != null && zone.slot != null) {
                                SpellExecutionEngine.deliverSubSpellOnEntity(
                                        srv, owner, v, new Vec3(0.0D, -1.0D, 0.0D),
                                        zone.spell, zone.slot, zone.fallbackMateria, zone.apparatusPotency * 0.42F
                                );
                            }
                        }
                        srv.playSound(null, cPos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.72F, 0.78F);
                    }
                    return true;
                }
        ));
        return true;
    }

    // =========================================================================
    // FORM MUTATION 9 — MAGMA-BRUTE EIDOLON SUITE (#B83C08 — A9, A10, A11)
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
        CompoundTag tag = EntityHelper.getPersistentData(summonEntity);
        tag.putString("SpellEidolonMateria", EssenceType.MAGMA.name());
        tag.putInt("SpellEidolonTintRGB", MAGMA_BRUTE_HEX_COLOR);

        SpellWorldVfxManager.broadcastSummonPillar(
                level, spawnPos, Math.max(1.35D, radius), EssenceType.MAGMA, EssenceType.EARTH, spell.getEffectiveTier()
        );
        level.sendParticles(ParticleTypes.LAVA, spawnPos.x, spawnPos.y + 0.8D, spawnPos.z, 26, 0.45D, 0.55D, 0.45D, 0.08D);
        level.sendParticles(ParticleTypes.DRIPPING_LAVA, spawnPos.x, spawnPos.y + 1.0D, spawnPos.z, 14, 0.40D, 0.50D, 0.40D, 0.02D);
        level.playSound(null, BlockPos.containing(spawnPos), SoundEvents.BASALT_PLACE, SoundSource.PLAYERS, 0.90F, 0.72F);
    }

    // =========================================================================
    // PART 3: CORE EFFECT MUTATIONS (BLINK, TRANSMUTE, AFFLICTION, KINETIC)
    // =========================================================================

    @Override
    public void onBlinkCast(
            ServerLevel level,
            LivingEntity caster,
            Vec3 departurePos,
            Vec3 arrivalPos,
            int potencyTier
    ) {
        // Section 6.14 Caldera Step (A13):
        // Teleports caster up to 16m along line of sight, leaving a 5-cell temporary pool of contained lava / magma crusts
        // at departure (restoring cleanly after 80t = 4.0s) and arriving with a 4.0m explosive volcanic fire shockwave!
        BlockPos depFloor = findGroundSurfaceNear(level, BlockPos.containing(departurePos));
        Map<BlockPos, BlockState> savedPool = new LinkedHashMap<>();
        for (BlockPos p : BlockPos.betweenClosed(depFloor.offset(-1, 0, -1), depFloor.offset(1, 0, 1))) {
            if (p.distManhattan(depFloor) > 1) continue; // 5-cell volcanic cross pool at departure!
            BlockState prev = level.getBlockState(p);
            if (prev.isSolidRender()
                    && level.getBlockState(p.above()).isAir()
                    && !prev.is(Blocks.MAGMA_BLOCK)
                    && !prev.is(Blocks.LAVA)
                    && !SpellExecutionEngine.isProtectedBlockOrContainer(level, p, prev)) {
                savedPool.put(p.immutable(), prev);
            }
        }
        if (!savedPool.isEmpty()) {
            Set<BlockPos> poolSet = savedPool.keySet();
            for (BlockPos imm : poolSet) {
                boolean contained = isContainedFloorLavaCell(level, imm, poolSet);
                level.setBlockAndUpdate(imm, (contained ? Blocks.LAVA : Blocks.MAGMA_BLOCK).defaultBlockState());
            }
            SpellLingeringZoneManager.registerZone(level, new SpellLingeringZoneManager.ActiveSpellZone(
                    caster, departurePos, 1.8D, 80, level.getGameTime(), null, null, EssenceType.MAGMA, 1.0F,
                    (srv, zone, elapsed) -> {
                        if (elapsed < zone.maxDurationTicks) {
                            return true;
                        }
                        savedPool.forEach((pos, orig) -> {
                            BlockState cur = srv.getBlockState(pos);
                            if (cur.is(Blocks.MAGMA_BLOCK) || cur.is(Blocks.LAVA)
                                    || cur.is(Blocks.OBSIDIAN) || cur.is(Blocks.COBBLESTONE)) {
                                srv.setBlockAndUpdate(pos, orig);
                            }
                        });
                        return false;
                    }
            ));
        }
        SpellWorldVfxManager.broadcastGeyserPlume(
                level, departurePos, 1.25D, 2.8D, EssenceType.MAGMA, EssenceType.NETHER, 28, potencyTier
        );

        // Arrival explosive volcanic fire shockwave (0 item auto-smelting, guarded by SpellBlinkZeroHarm)!
        SpellWorldVfxManager.broadcastRadialNova(
                level, arrivalPos.add(0.0D, 0.08D, 0.0D), 4.0D, EssenceType.MAGMA, EssenceType.EARTH, potencyTier
        );
        level.sendParticles(ParticleTypes.LAVA, arrivalPos.x, arrivalPos.y + 0.8D, arrivalPos.z,
                30, 0.85D, 0.50D, 0.85D, 0.09D);

        boolean zeroHarm = caster != null && EntityHelper.getPersistentData(caster).getBoolean("SpellBlinkZeroHarm").orElse(false);
        if (!zeroHarm) {
            float shockDmg = 3.4F + potencyTier * 1.20F;
            AABB arrivalBox = new AABB(
                    arrivalPos.x - 4.0D, arrivalPos.y - 2.0D, arrivalPos.z - 4.0D,
                    arrivalPos.x + 4.0D, arrivalPos.y + 3.0D, arrivalPos.z + 4.0D
            );
            for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, arrivalBox, LivingEntity::isAlive)) {
                if (foe == caster || isFriendlySummon(foe, caster) || foe.position().distanceTo(arrivalPos) > 4.25D) continue;
                if (caster != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, caster, true)) continue;
                foe.igniteForSeconds(6);
                SpellCombatReactionEngine.hurtWithMagmaMateriaAdvantage(level, foe, caster, shockDmg, false, true);
                if (!SpellCombatReactionEngine.isBossEntity(level, foe)) {
                    Vec3 away = foe.position().subtract(arrivalPos);
                    Vec3 horiz = new Vec3(away.x, 0.0D, away.z);
                    Vec3 push = horiz.lengthSqr() > 1.0E-4D ? horiz.normalize() : new Vec3(1.0D, 0.0D, 0.0D);
                    SpellExecutionEngine.applySyncedMotion(foe, new Vec3(push.x * 1.20D, 0.42D, push.z * 1.20D));
                }
            }
        }
        level.playSound(null, BlockPos.containing(arrivalPos), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.88F, 0.82F);
    }

    @Override
    public boolean onTransmuteBlock(
            ServerLevel level,
            @Nullable LivingEntity caster,
            BlockPos pos,
            BlockState state,
            int potencyTier
    ) {
        // Section 6.14 Igneous Forging (A14 — exclusive to TRANSMUTE):
        // - Container-safe (enforced before and inside handler)
        // - Turns water sources into solid Obsidian and flowing water into Magma Blocks
        // - Auto-smelts strictly raw ore blocks into ingots
        // - Melts natural stone blocks into glowing Magma Blocks
        // (No Ice -> Water, Sand -> Glass, or Clay/Mud -> Terracotta!)
        if (state.isAir() || SpellExecutionEngine.isProtectedBlockOrContainer(level, pos, state)) {
            return false;
        }

        // 1. Water -> Solid Obsidian (source) or Magma Block (flowing)
        if (state.is(Blocks.WATER) || state.is(Blocks.BUBBLE_COLUMN)) {
            boolean isSource = state.is(Blocks.BUBBLE_COLUMN)
                    || state.getFluidState().isSource()
                    || (state.hasProperty(LiquidBlock.LEVEL) && state.getValue(LiquidBlock.LEVEL) == 0);
            level.setBlockAndUpdate(pos, (isSource ? Blocks.OBSIDIAN : Blocks.MAGMA_BLOCK).defaultBlockState());
            emitIgneousForgeVfx(level, pos, true);
            return true;
        }

        // 2. Auto-smelt strictly raw ore blocks in-world using trySmeltRawOreDropOnly!
        if (isRawOreBlock(state)) {
            float hardness = state.getDestroySpeed(level, pos);
            if (hardness >= 0.0F && (state.is(Blocks.ANCIENT_DEBRIS) || hardness <= 4.5F + potencyTier * 5.0F)) {
                List<ItemStack> drops = Block.getDrops(
                        state, level, pos, level.getBlockEntity(pos), caster, new ItemStack(Items.NETHERITE_PICKAXE)
                );
                List<ItemStack> forgedDrops = new ArrayList<>(drops.size());
                boolean smeltedAny = false;
                for (ItemStack d : drops) {
                    ItemStack res = trySmeltRawOreDropOnly(level, d);
                    if (res != d) {
                        smeltedAny = true;
                    }
                    forgedDrops.add(res);
                }
                if (!smeltedAny) {
                    ItemStack selfStack = new ItemStack(state.getBlock().asItem());
                    ItemStack selfSmelted = trySmeltRawOreDropOnly(level, selfStack);
                    if (!selfStack.isEmpty() && selfSmelted != selfStack) {
                        forgedDrops.clear();
                        forgedDrops.add(selfSmelted);
                        smeltedAny = true;
                    }
                }
                if (smeltedAny) {
                    level.removeBlock(pos, false);
                    for (ItemStack out : forgedDrops) {
                        if (!out.isEmpty()) {
                            Block.popResource(level, pos, out);
                        }
                    }
                    emitIgneousForgeVfx(level, pos, false);
                    return true;
                }
            }
        }

        // 3. Melt natural stone-family blocks directly into glowing Magma Blocks!
        if (state.is(Blocks.STONE)
                || state.is(Blocks.COBBLESTONE)
                || state.is(Blocks.SMOOTH_STONE)
                || state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.COBBLED_DEEPSLATE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.DIORITE)
                || state.is(Blocks.GRANITE)
                || state.is(Blocks.BASALT)
                || state.is(Blocks.SMOOTH_BASALT)
                || state.is(Blocks.BLACKSTONE)
                || state.is(Blocks.NETHERRACK)) {
            level.setBlockAndUpdate(pos, Blocks.MAGMA_BLOCK.defaultBlockState());
            emitIgneousForgeVfx(level, pos, false);
            return true;
        }

        return false;
    }

    @Override
    public boolean onTransmuteDroppedItem(
            ServerLevel level,
            @Nullable LivingEntity caster,
            ItemEntity itemEntity,
            int potencyTier
    ) {
        ItemStack in = itemEntity.getItem();
        if (in.isEmpty()) return false;
        int count = in.getCount();

        // 1. Water bucket -> Solid Obsidian + Empty Bucket!
        if (in.is(Items.WATER_BUCKET)) {
            itemEntity.setItem(new ItemStack(Items.OBSIDIAN, count));
            Block.popResource(level, itemEntity.blockPosition(), new ItemStack(Items.BUCKET, count));
            refundSubLinearBatchFuelDiscount(caster, potencyTier, count);
            emitIgneousForgeVfx(level, itemEntity.blockPosition(), true);
            return true;
        }

        // 2. Natural stone-family items -> Magma Block stacks!
        if (in.is(Items.STONE)
                || in.is(Items.COBBLESTONE)
                || in.is(Items.SMOOTH_STONE)
                || in.is(Items.DEEPSLATE)
                || in.is(Items.COBBLED_DEEPSLATE)
                || in.is(Items.TUFF)
                || in.is(Items.ANDESITE)
                || in.is(Items.DIORITE)
                || in.is(Items.GRANITE)
                || in.is(Items.BASALT)
                || in.is(Items.SMOOTH_BASALT)
                || in.is(Items.BLACKSTONE)
                || in.is(Items.NETHERRACK)) {
            itemEntity.setItem(new ItemStack(Items.MAGMA_BLOCK, count));
            refundSubLinearBatchFuelDiscount(caster, potencyTier, count);
            emitIgneousForgeVfx(level, itemEntity.blockPosition(), false);
            return true;
        }

        // 3. Strictly raw ore items -> Smelted ingots with up to 30% bulk fuel discount (A14)!
        if (isRawOreDropItem(in)) {
            ItemStack smelted = trySmeltRawOreDropOnly(level, in);
            if (smelted != in) {
                itemEntity.setItem(smelted);
                refundSubLinearBatchFuelDiscount(caster, potencyTier, count);
                emitIgneousForgeVfx(level, itemEntity.blockPosition(), false);
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean onPersistentHexTick(ServerLevel level, LivingEntity target, int potencyTier) {
        // Section 6.14 Molten Slag Encasement Hex (A15):
        // - Persistent milk-immune volcanic slag curse (cleansed strictly via pure Water magic, Restoration magic, or caster defeat)
        // - Natural health regeneration locked (SpellCombatReactionEngine.isRegenLockingHex)
        // - Permanently sets target ablaze in unquenchable fire (even underwater!)
        // - Shreds 3.0 * mult flat physical Armor & 40% Armor Toughness
        // - Cuts movement speed by an exact 30% on both players and monsters!
        long now = level.getGameTime();
        float mult = SpellCombatReactionEngine.getHexStackMultiplier(target);
        LivingEntity hexCaster = SpellCombatReactionEngine.resolveHexCaster(level, target);

        target.igniteForSeconds(4);
        EntityHelper.getPersistentData(target).putLong(SpellLingeringZoneManager.TAG_UNQUENCHABLE_FIRE_UNTIL, now + 45L);
        SpellCombatReactionEngine.applyTimedAttributeShred(target, level, 3.0D * mult, 0.0D, 45L);
        SpellCombatReactionEngine.applyPercentageArmorShred(target, level, 0.0D, Math.min(0.85D, 0.40D * mult), 45L);
        SpellCombatReactionEngine.applyTimedMovementSpeedSap(target, level, Math.min(0.75D, 0.30D * mult), 45L);

        SpellCombatReactionEngine.hurtWithMagmaMateriaAdvantage(
                level, target, hexCaster, (1.70F + potencyTier * 0.60F) * mult, false, true
        );

        level.sendParticles(ParticleTypes.DRIPPING_LAVA, target.getX(), target.getY(0.8D), target.getZ(),
                7, 0.28D, 0.38D, 0.28D, 0.02D);
        level.sendParticles(
                TimedTintableParticleOption.linear(ModParticles.RUNE_KENAZ.get(), MAGMA_BRUTE_HEX_COLOR, 24, 0.90F, 0.04F),
                target.getX(), target.getY(0.95D), target.getZ(), 2, 0.22D, 0.25D, 0.22D, 0.01D
        );
        if (target.isInWaterOrRain()) {
            level.sendParticles(ParticleTypes.BUBBLE_POP, target.getX(), target.getY(0.6D), target.getZ(),
                    6, 0.25D, 0.30D, 0.25D, 0.03D);
            level.sendParticles(ParticleTypes.CLOUD, target.getX(), target.getY(0.85D), target.getZ(),
                    4, 0.22D, 0.25D, 0.22D, 0.02D);
        }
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
        if (effect != SpellCoreEffect.KINETIC) {
            return;
        }
        if (target == caster) {
            // Self-targeted Volcanic Eruption Blast: launches caster 12 blocks upward!
            SpellWorldVfxManager.broadcastGeyserPlume(
                    level, caster.position(), 1.65D, 6.5D, EssenceType.MAGMA, EssenceType.NETHER, 32, potencyTier
            );
            SpellExecutionEngine.applySyncedMotion(caster, new Vec3(
                    caster.getDeltaMovement().x * 0.5D, 1.50D, caster.getDeltaMovement().z * 0.5D
            ));
            level.sendParticles(ParticleTypes.LAVA, caster.getX(), caster.getY(0.2D), caster.getZ(),
                    18, 0.45D, 0.35D, 0.45D, 0.08D);
            level.playSound(null, caster.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.85F, 0.85F);
            return;
        }
        if (isFriendlySummon(target, caster)) {
            return;
        }
        if (caster != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(
                target, caster, spell.hasWardFriendlyFireSafeguard())) {
            return;
        }
        boolean allowHarm = !spell.prefix().enforcesZeroEntityHarm();
        // Direct entity hit: SpellExecutionEngine ALREADY dealt boss blunt-trauma damage, so dealBossTraumaDamage = false (A16)!
        launchEntityWithVolcanicEruption(level, caster, target, potencyTier, allowHarm, false);
    }

    /**
     * Called from {@code SpellExecutionEngine.executeSingleEffectOnBlock} when a Magma-mutated {@code KINETIC}
     * spell strikes terrain ({@code A16}), unleashing an upward volcanic blast that launches nearby mobs 12 blocks
     * airborne and sets them ablaze for 5s (with 1 single trauma hit + 5s fire on bosses, and 0 item auto-smelting).
     */
    public static void eruptVolcanicKineticBlastAt(
            ServerLevel level,
            @Nullable LivingEntity caster,
            Vec3 origin,
            int potencyTier,
            SpellAssembly spell
    ) {
        double blastRadius = 3.8D;
        boolean wardSafe = spell.hasWardFriendlyFireSafeguard();
        boolean allowHarm = !spell.prefix().enforcesZeroEntityHarm();

        SpellWorldVfxManager.broadcastGeyserPlume(
                level, origin, 2.0D, 8.5D, EssenceType.MAGMA, EssenceType.NETHER, 36, potencyTier
        );
        SpellWorldVfxManager.broadcastRadialNova(
                level, origin.add(0.0D, 0.08D, 0.0D), blastRadius, EssenceType.MAGMA, EssenceType.EARTH, potencyTier
        );
        level.sendParticles(ParticleTypes.LAVA, origin.x, origin.y + 0.5D, origin.z,
                26, 1.1D, 0.5D, 1.1D, 0.09D);
        level.playSound(null, BlockPos.containing(origin), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.90F, 0.80F);

        AABB box = new AABB(
                origin.x - blastRadius, origin.y - 1.5D, origin.z - blastRadius,
                origin.x + blastRadius, origin.y + 3.5D, origin.z + blastRadius
        );
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive)) {
            if (living.position().distanceTo(origin) > blastRadius + 0.5D) continue;
            if (living == caster) {
                // Rocket-launch caster if aimed right beneath their own feet!
                if (living.position().distanceToSqr(origin) <= 9.0D) {
                    SpellExecutionEngine.applySyncedMotion(living, new Vec3(
                            living.getDeltaMovement().x * 0.5D, 1.50D, living.getDeltaMovement().z * 0.5D
                    ));
                }
                continue;
            }
            if (isFriendlySummon(living, caster)) continue;
            if (caster != null && SpellCombatReactionEngine.isProtectedFromOffensiveSpell(living, caster, wardSafe)) {
                continue;
            }
            launchEntityWithVolcanicEruption(level, caster, living, potencyTier, allowHarm, allowHarm);
        }
    }

    private static void launchEntityWithVolcanicEruption(
            ServerLevel level,
            @Nullable LivingEntity caster,
            LivingEntity target,
            int potencyTier,
            boolean allowEntityHarm,
            boolean dealBossTraumaDamage
    ) {
        if (SpellCombatReactionEngine.isBossEntity(level, target)) {
            if (allowEntityHarm) {
                target.igniteForSeconds(5);
                if (dealBossTraumaDamage) {
                    SpellCombatReactionEngine.hurtWithMagmaMateriaAdvantage(
                            level, target, caster, 5.0F + potencyTier * 2.2F, false, true
                    );
                }
            }
            SpellWorldVfxManager.broadcastGeyserPlume(
                    level, target.position(), 1.35D, 6.5D, EssenceType.MAGMA, EssenceType.NETHER, 28, potencyTier
            );
            level.sendParticles(ParticleTypes.LAVA, target.getX(), target.getY(0.25D), target.getZ(),
                    18, 0.38D, 0.35D, 0.38D, 0.08D);
            level.playSound(null, target.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.80F, 0.84F);
            return;
        }
        // vy = 1.50D reaches ~12.15 blocks vertical apex in Minecraft 0.08g / 0.98-drag physics!
        Vec3 cur = target.getDeltaMovement();
        SpellExecutionEngine.applySyncedMotion(target, new Vec3(cur.x * 0.30D, 1.50D, cur.z * 0.30D));
        if (allowEntityHarm) {
            target.igniteForSeconds(5);
        }
        SpellWorldVfxManager.broadcastGeyserPlume(
                level, target.position(), 1.35D, 6.5D, EssenceType.MAGMA, EssenceType.NETHER, 28, potencyTier
        );
        level.sendParticles(ParticleTypes.LAVA, target.getX(), target.getY(0.25D), target.getZ(),
                18, 0.38D, 0.35D, 0.38D, 0.08D);
        level.playSound(null, target.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.80F, 0.84F);
    }

    // =========================================================================
    // INTERNAL SHARED VOLCANIC HELPERS
    // =========================================================================

    private static boolean isFriendlySummon(Entity entity, @Nullable LivingEntity caster) {
        return entity instanceof SpellEidolonEntity eid
                && caster != null
                && (eid.isOwnedBy(caster) || eid.isFriendlyTo(caster));
    }

    private static boolean isContainedFloorLavaCell(ServerLevel level, BlockPos cell, Set<BlockPos> basinSet) {
        if (!level.getBlockState(cell.below()).isSolidRender()) {
            return false;
        }
        for (Direction horiz : Direction.Plane.HORIZONTAL) {
            BlockPos adj = cell.relative(horiz);
            if (!basinSet.contains(adj) && !level.getBlockState(adj).isSolidRender()) {
                return false;
            }
        }
        return true;
    }

    private static void emitIgneousForgeVfx(ServerLevel level, BlockPos pos, boolean steamQuench) {
        level.sendParticles(ParticleTypes.LAVA,
                pos.getX() + 0.5D, pos.getY() + 0.55D, pos.getZ() + 0.5D,
                10, 0.24D, 0.24D, 0.24D, 0.05D);
        if (steamQuench) {
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    pos.getX() + 0.5D, pos.getY() + 0.65D, pos.getZ() + 0.5D,
                    8, 0.25D, 0.28D, 0.25D, 0.03D);
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.70F, 1.15F);
        } else {
            level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.65F, 0.88F);
        }
    }

    private static void refundSubLinearBatchFuelDiscount(@Nullable LivingEntity caster, int tier, int stackCount) {
        if (!(caster instanceof Player player) || stackCount <= 1) return;
        float discountFrac = Math.min(0.30F, 0.04F * (stackCount - 1));
        long refundMfum = Math.round(MateriaStageTable.getBaseMfumCastCost(tier) * discountFrac);
        if (refundMfum > 0L) {
            SpellFuelService.restorePlayerMateriaFuel(player, EssenceType.MAGMA, refundMfum);
        }
    }

    private static void alertHostilesToVolcanicBlast(
            ServerLevel level,
            @Nullable LivingEntity caster,
            Vec3 origin,
            SpellAssembly spell
    ) {
        if (caster == null || spell.prefix().enforcesZeroEntityHarm()) return;
        for (SubSpellSlot s : spell.subSpells()) {
            EssenceType pMat = s.primaryEffect().resolveEffectiveMateria(spell.materiaSpecific(), null);
            EssenceType sMat = s.secondaryEffect().map(sec -> sec.resolveEffectiveMateria(spell.materiaSpecific(), null)).orElse(null);
            if (pMat == EssenceType.UMBRAL || pMat == EssenceType.SILENCE
                    || sMat == EssenceType.UMBRAL || sMat == EssenceType.SILENCE) {
                return;
            }
        }
        AABB alertBox = new AABB(origin, origin).inflate(24.0D);
        for (Mob mob : level.getEntitiesOfClass(Mob.class, alertBox, LivingEntity::isAlive)) {
            if (mob instanceof Monster && mob.getTarget() == null && !mob.isAlliedTo(caster)) {
                if (mob.distanceToSqr(origin) <= 576.0D) {
                    mob.setTarget(caster);
                }
            }
        }
    }

    private static boolean slotExecutesHarmVerb(@Nullable SubSpellSlot slot) {
        if (slot == null) return false;
        if (slot.primaryEffect().effect().getRootFamily() == SpellCoreEffect.RootFamily.HARM) return true;
        return slot.secondaryEffect()
                .map(s -> s.effect().getRootFamily() == SpellCoreEffect.RootFamily.HARM)
                .orElse(false);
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
}
