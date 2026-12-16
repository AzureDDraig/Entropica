package ddraig.net.entropica.spell.engine;

import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.client.particle.TimedTintableParticleOption;
import ddraig.net.entropica.entity.SpellEidolonEntity;
import ddraig.net.entropica.registry.ModEffects;
import ddraig.net.entropica.registry.ModParticles;
import ddraig.net.entropica.spell.assembly.SpellAssembly;
import ddraig.net.entropica.spell.assembly.SubSpellSlot;
import ddraig.net.entropica.spell.vfx.SpellWorldVfxManager;
import ddraig.net.entropica.util.EntityHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.SpellcasterIllager;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;

/**
 * Manages active in-world lingering spell zones (proximity Glyph Mines, multi-second Skyfall
 * vortices/tempests, vine tethers, temporary ice/briar/moss constructs) and active elemental
 * Shroud Auras & lingering spatial debuffs on entities.
 */
public final class SpellLingeringZoneManager {

    // Base #1 Air
    public static final String TAG_AIR_SLIPSTREAM_UNTIL = "SpellAirSlipstreamUntil";
    public static final String TAG_AIR_SLIPSTREAM_WARD_SAFE = "SpellAirSlipstreamWardSafe";
    public static final String TAG_AIR_SPRINT_CHARGE = "SpellAirSprintCharge";
    public static final String TAG_AIR_GUST_SHIELD_UNTIL = "SpellAirGustShieldUntil";
    public static final String TAG_AIR_TRAMPOLINE_CUSHION_UNTIL = "SpellAirTrampolineCushionUntil";
    public static final String TAG_AIR_BLINK_WARD_SAFE = "SpellAirBlinkWardSafe";
    private static final String TAG_AIR_TRAMPOLINE_DESCENDING = "SpellAirTrampolineDescending";

    // Base #2 Water
    public static final String TAG_SOAKED_UNTIL = "SpellWaterSoakedUntil";
    public static final String TAG_SOAKED_APPLIED_TICK = "SpellWaterSoakedAppliedTick";
    public static final String TAG_WATER_SHROUD_UNTIL = "SpellWaterOceanicShroudUntil";

    // Base #3 Nature
    public static final String TAG_NATURE_MANTLE_UNTIL = "SpellNatureSylvanMantleUntil";
    public static final String TAG_NATURE_SYLVAN_UNTIL = TAG_NATURE_MANTLE_UNTIL;
    private static final String TAG_NATURE_MANTLE_LAST_X = "SpellNatureMantleLastX";
    private static final String TAG_NATURE_MANTLE_LAST_Z = "SpellNatureMantleLastZ";
    private static final Set<Long> SYLVAN_TRAIL_BLOOMS = ConcurrentHashMap.newKeySet();
    private static final ResourceLocation MOD_SYLVAN_MANTLE_FOLIAGE_SPEED =
            ResourceLocation.fromNamespaceAndPath("entropica", "sylvan_mantle_foliage_speed");

    // Base #4 Earth
    public static final String TAG_EARTH_DEFENSE_UNTIL = "SpellEarthDefenseUntil";

    // Base #5 Frozen
    public static final String TAG_FROZEN_SPIKES_UNTIL = "SpellFrozenSpikesUntil";
    public static final String TAG_FROZEN_STASIS_UNTIL = "SpellFrozenStasisUntil";
    public static final String TAG_FROZEN_ICE_STASIS_UNTIL = "entropica_frozen_ice_stasis_until";
    public static final String TAG_FROZEN_STASIS_SKID_UNTIL = "SpellFrozenStasisSkidUntil";
    public static final String TAG_FROZEN_STASIS_SHATTER_PENDING = "SpellFrozenStasisShatterPending";
    public static final String TAG_FROZEN_STASIS_YAW = "SpellFrozenStasisYaw";
    public static final String TAG_FROZEN_STASIS_PITCH = "SpellFrozenStasisPitch";
    public static final String TAG_CHILLED_SWING_UNTIL = "SpellFrozenChilledSwingUntil";
    public static final String TAG_CHILLED_SWING_NEXT_ALLOWED = "SpellFrozenChilledSwingNextAllowed";

    // Base #6 Nether
    public static final String TAG_NETHER_SHROUD_UNTIL = "SpellNetherImmolationUntil";
    public static final String TAG_NETHER_IMMOLATION_UNTIL = TAG_NETHER_SHROUD_UNTIL;
    public static final String TAG_UNQUENCHABLE_FIRE_UNTIL = "SpellNetherUnquenchableUntil";
    public static final String TAG_NETHER_AUTO_SMELT_UNTIL = "SpellNetherAutoSmeltUntil";
    public static final String TAG_NETHER_TETHER_TARGET_UUID = "SpellNetherTetherTargetUUID";
    public static final String TAG_NETHER_TETHER_UNTIL = "SpellNetherTetherUntil";

    // Base #7 Radiant
    public static final String TAG_RADIANT_SHROUD_UNTIL = "SpellRadiantPacifyUntil";
    public static final String TAG_RADIANT_PURIFY_DROPS_UNTIL = "SpellRadiantPurifyDropsUntil";
    public static final String TAG_RADIANT_HALO_REVEAL_UNTIL = "SpellRadiantHaloRevealUntil";
    public static final String TAG_RADIANT_BORING_COUNTER = "SpellRadiantBoringCounter";

    // Base #8 Umbral
    public static final String TAG_UMBRAL_SHROUD_UNTIL = "SpellUmbralStealthUntil";
    public static final String TAG_UMBRAL_CHAIN_GROUP = "SpellUmbralChainGroup";
    public static final String TAG_UMBRAL_CHAIN_UNTIL = "SpellUmbralChainUntil";
    public static final String TAG_UMBRAL_CHAIN_CASTER = "SpellUmbralChainCaster";
    public static final String TAG_UMBRAL_SNARE_UNTIL = "SpellUmbralSnareUntil";
    public static final String TAG_UMBRAL_SNARE_X = "SpellUmbralSnareX";
    public static final String TAG_UMBRAL_SNARE_Y = "SpellUmbralSnareY";
    public static final String TAG_UMBRAL_SNARE_Z = "SpellUmbralSnareZ";
    public static final String TAG_UMBRAL_OBFUSCATED_UNTIL = "SpellUmbralObfuscatedUntil";
    public static final String TAG_UMBRAL_WEAKENED_30_UNTIL = "SpellUmbralWeakened30Until";

    // Base #9 Undead
    public static final String TAG_UNDEAD_SHROUD_UNTIL = "SpellUndeadNecroticShroudUntil";
    public static final String TAG_UNDEAD_SHROUD_DRAIN_TICK = "SpellUndeadShroudDrainTick";
    public static final String TAG_CORPSE_BLOOM_BONEMEAL_UNTIL = "SpellUndeadCorpseBloomBoneMealUntil";
    public static final String TAG_UNDEAD_BONE_BLOOM_UNTIL = TAG_CORPSE_BLOOM_BONEMEAL_UNTIL;
    public static final String TAG_FEARED_UNTIL = "SpellUndeadFearedUntil";
    public static final String TAG_FEAR_X = "SpellUndeadFearOriginX";
    public static final String TAG_FEAR_Z = "SpellUndeadFearOriginZ";
    public static final String TAG_ENTANGLING_MIASMA_UNTIL = "SpellEntanglingMiasmaUntil";
    public static final String TAG_ENTANGLING_MIASMA_MAX_HP = "SpellEntanglingMiasmaMaxHp";

    // Base #10 Void
    public static final String TAG_VOID_ZERO_G_UNTIL = "SpellVoidZeroGAuraUntil";
    public static final String TAG_VOID_SHROUD_UNTIL = TAG_VOID_ZERO_G_UNTIL;
    public static final String TAG_VOID_DESTABILIZED_UNTIL = "SpellVoidDestabilizedUntil";
    public static final String TAG_VOID_ANCHOR_X = "SpellVoidAnchorX";
    public static final String TAG_VOID_ANCHOR_Y = "SpellVoidAnchorY";
    public static final String TAG_VOID_ANCHOR_Z = "SpellVoidAnchorZ";
    public static final String TAG_VOID_LAST_POS_X = "SpellVoidLastPosX";
    public static final String TAG_VOID_LAST_POS_Y = "SpellVoidLastPosY";
    public static final String TAG_VOID_LAST_POS_Z = "SpellVoidLastPosZ";
    public static final String TAG_VOID_LAST_VEL_X = "SpellVoidLastVelX";
    public static final String TAG_VOID_LAST_VEL_Y = "SpellVoidLastVelY";
    public static final String TAG_VOID_LAST_VEL_Z = "SpellVoidLastVelZ";
    public static final String TAG_VOID_RUBBERBAND_BYPASS_TICK = "SpellVoidRubberbandBypassTick";

    // Base #11 Arid
    public static final String TAG_ARID_VEIL_UNTIL = "SpellAridSandstormVeilUntil";
    public static final String TAG_ARID_SHROUD_UNTIL = TAG_ARID_VEIL_UNTIL;
    public static final String TAG_ARID_MUMMIFY_DROPS_UNTIL = "SpellAridMummifyDropsUntil";

    // Base #12 Lightning
    public static final String TAG_LIGHTNING_SHROUD_UNTIL = "SpellLightningStaticShroudUntil";

    // Elemental Fusions (#13–#20)
    public static final String TAG_MAGMA_MANTLE_UNTIL = "SpellMagmaIgneousMantleUntil";
    public static final String TAG_STORM_SHROUD_UNTIL = "SpellStormSquallShroudUntil";
    public static final String TAG_GLACIAL_SHROUD_UNTIL = "SpellGlacialCryoShroudUntil";
    public static final String TAG_OVERGROWTH_BASTION_UNTIL = "SpellOvergrowthBastionUntil";
    public static final String TAG_OVERGROWTH_STILL_TICKS = "SpellOvergrowthStillTicks";
    public static final String TAG_OVERGROWTH_LAST_X = "SpellOvergrowthLastX";
    public static final String TAG_OVERGROWTH_LAST_Z = "SpellOvergrowthLastZ";
    public static final String TAG_OVERGROWTH_PHOTOSYNTHESIS_UNTIL = "SpellOvergrowthPhotosynthesisUntil";
    public static final String TAG_OVERGROWTH_BRIAR_ROOT_UNTIL = "SpellOvergrowthBriarRootUntil";
    public static final String TAG_OVERGROWTH_BRIAR_SKID_UNTIL = "SpellOvergrowthBriarSkidUntil";
    public static final String TAG_DUST_VEIL_UNTIL = "SpellDustChalkVeilUntil";
    public static final String TAG_SPORE_MANTLE_UNTIL = "SpellSporeCloudMantleUntil";
    public static final String TAG_SPORE_ORBIT_UNTIL = "SpellSporeOrbitUntil";
    public static final String TAG_SPORE_INFESTED_UNTIL = "SpellSporeInfestedUntil";
    public static final String TAG_SPORE_HYPHAL_WEB_UNTIL = "SpellSporeHyphalWebUntil";
    public static final String TAG_SPORE_CARAPACE_UNTIL = "SpellSporeCarapaceUntil";
    public static final String TAG_SPORE_LAST_TRAIL_POS = "SpellSporeLastTrailPos";
    public static final String TAG_TAIGA_SHROUD_UNTIL = "SpellTaigaSolsticeShroudUntil";
    public static final String TAG_TAIGA_FROST_WALKER_UNTIL = "SpellTaigaFrostWalkerUntil";
    public static final String TAG_TAIGA_COLD_IMMUNE_UNTIL = "SpellTaigaColdImmuneUntil";
    public static final String TAG_TAIGA_BRITTLE_UNTIL = "SpellTaigaBrittleMarkUntil";
    public static final String TAG_TAIGA_SAP_PIN_UNTIL = "SpellTaigaSapPinUntil";
    public static final String TAG_OASIS_CARAPACE_UNTIL = "SpellOasisThornCarapaceUntil";
    public static final String TAG_OASIS_SUNSTROKE_NEXT_JOLT = "SpellOasisSunstrokeNextJolt";

    // Vital Fusions (#21–#24) & Shared Tactical Estados
    public static final String TAG_VITAE_SHROUD_UNTIL = "SpellVitaeOverdriveShroudUntil";
    public static final String TAG_VITAE_OVERCHARGE_UNTIL = "SpellVitaeOverchargeMarkUntil";
    public static final String TAG_VITAE_DEATH_BLOOM_UNTIL = "SpellVitaeDeathBloomUntil";
    public static final String TAG_VITAE_DISORIENTED_UNTIL = "SpellVitaeDisorientedUntil";
    public static final String TAG_VITAE_ARRHYTHMIA_NEXT_JOLT = "SpellVitaeArrhythmiaNextJolt";
    public static final String TAG_BLOOD_CARAPACE_UNTIL = "SpellBloodCrimsonCarapaceUntil";
    public static final String TAG_BLOOD_HEMORRHAGE_UNTIL = "SpellBloodHemorrhageUntil";
    public static final String TAG_BLOOD_HEMORRHAGE_NEXT_TICK = "SpellBloodHemorrhageNextTick";
    public static final String TAG_BLOOD_FEAST_UNTIL = "SpellBloodFeastMarkUntil";
    public static final String TAG_AURA_SHROUD_UNTIL = "SpellAuraChakraShroudUntil";
    public static final String TAG_AMBER_MANTLE_UNTIL = "SpellAmberBastionMantleUntil";
    public static final String TAG_AMBER_FOSSILIZE_UNTIL = "SpellAmberFossilizeMarkUntil";
    public static final String TAG_AMBER_FRAGILE_STATUE_UNTIL = "SpellAmberFragileStatueUntil";
    public static final String TAG_NO_JUMP_UNTIL = "SpellNoJumpPinnedUntil";
    public static final String TAG_PACIFIED_UNTIL = "SpellPacifiedUntil";
    public static final String TAG_CRYO_COCOON_UNTIL = "SpellGlacialCryoCocoonUntil";
    public static final String TAG_SILENT_VIBRATION_UNTIL = "SpellSilentVibrationUntil";
    public static final String TAG_SILENCED_UNTIL = "SpellSilencedUntil";
    public static final String TAG_SILENCED_ANCHOR_X = "SpellSilencedAnchorX";
    public static final String TAG_SILENCED_ANCHOR_Y = "SpellSilencedAnchorY";
    public static final String TAG_SILENCED_ANCHOR_Z = "SpellSilencedAnchorZ";

    // Ethereal & Paradox Fusions (#25–#36)
    public static final String TAG_ECLIPSE_BASTION_UNTIL = "SpellEclipseBastionUntil";
    public static final String TAG_ECLIPSE_CORONA_BURN_UNTIL = "SpellEclipseCoronaBurnUntil";
    public static final String TAG_ECLIPSE_MYOPIA_UNTIL = "SpellEclipseMyopiaUntil";
    public static final String TAG_BLIGHT_CARAPACE_UNTIL = "SpellBlightCarapaceUntil";
    public static final String TAG_BLIGHT_CHAIN_MARK_UNTIL = "SpellBlightChainDeathMarkUntil";
    public static final String TAG_BLIGHT_POD_CONTAGION_UNTIL = "SpellBlightPodContagionUntil";
    public static final String TAG_BLIGHT_CORPSE_SNARE_UNTIL = "SpellBlightCorpseSnareUntil";
    public static final String TAG_BLIGHT_WITHER_ROSE_SNARE_UNTIL = "SpellBlightWitherRoseSnareUntil";
    public static final String TAG_ASTRAL_SHROUD_UNTIL = "SpellAstralStarlightShroudUntil";
    public static final String TAG_SOULFIRE_SHROUD_UNTIL = "SpellSoulfireShroudUntil";
    public static final String TAG_SOULFIRE_BURN_UNTIL = "SpellSoulfireBurnUntil";
    public static final String TAG_SOULFIRE_CHAIN_BURST_UNTIL = "SpellSoulfireChainBurstUntil";
    public static final String TAG_SOULFIRE_CLEAVE_BURST_UNTIL = "SpellSoulfireCleaveBurstUntil";
    public static final String TAG_SOULFIRE_SOULSAND_MARK_UNTIL = "SpellSoulfireSoulSandMarkUntil";
    public static final String TAG_VAPOR_MIST_SHROUD_UNTIL = "SpellVaporMistShroudUntil";
    public static final String TAG_VAPOR_BOIL_DEATH_UNTIL = "SpellVaporBoilDeathUntil";
    public static final String TAG_NULL_R_ORBIT_UNTIL = "SpellNullROrbitUntil";
    public static final String TAG_NULL_R_BASTION_UNTIL = "SpellNullRBastionUntil";
    public static final String TAG_NULL_U_ORBIT_UNTIL = "SpellNullUOrbitUntil";
    public static final String TAG_NULL_U_VEIL_UNTIL = "SpellNullUVeilUntil";
    public static final String TAG_DAWN_ORBIT_UNTIL = "SpellDawnOrbitUntil";
    public static final String TAG_DAWN_SHROUD_UNTIL = "SpellDawnSolarShroudUntil";
    public static final String TAG_ABYSS_ORBIT_UNTIL = "SpellAbyssOrbitUntil";
    public static final String TAG_ABYSS_SHROUD_UNTIL = "SpellAbyssTrenchShroudUntil";
    public static final String TAG_ABYSS_LAND_DROWNING_UNTIL = "SpellAbyssLandDrowningUntil";
    public static final String TAG_AEGIS_ORBIT_UNTIL = "SpellAegisOrbitUntil";
    public static final String TAG_AEGIS_MANTLE_UNTIL = "SpellAegisCitadelMantleUntil";
    public static final String TAG_AEGIS_TETHER_GUARD_UUID = "SpellAegisTetherGuardUUID";
    public static final String TAG_AEGIS_TETHER_UNTIL = "SpellAegisTetherUntil";
    public static final String TAG_AURORA_ORBIT_UNTIL = "SpellAuroraOrbitUntil";
    public static final String TAG_AURORA_MANTLE_UNTIL = "SpellAuroraVeilMantleUntil";
    public static final String TAG_AURORA_BRITTLE_UNTIL = "SpellAuroraBrittleUntil";
    public static final String TAG_MIRAGE_ORBIT_UNTIL = "SpellMirageOrbitUntil";
    public static final String TAG_MIRAGE_SHROUD_UNTIL = "SpellMirageGlamourShroudUntil";
    public static final String TAG_MIRAGE_TRAITOR_UNTIL = "SpellMirageTraitorUntil";
    public static final String TAG_MIRAGE_PARANOIA_CASTER_UUID = "SpellMirageParanoiaCasterUUID";
    public static final String TAG_MIRAGE_PARANOIA_UNTIL = "SpellMirageParanoiaUntil";
    public static final String TAG_MIRAGE_REDIRECT_UUID = "SpellMirageRedirectTargetUUID";
    public static final String TAG_MIRAGE_REDIRECT_UNTIL = "SpellMirageRedirectUntil";

    // Ethereal (#37–#38), Tier 3 Trinity (#39–#47) & Chimera Catalyst (Sec 6.38–6.49)
    public static final String TAG_AI_PATH_DISRUPTED_UNTIL = "SpellAiPathDisruptedUntil";
    public static final String TAG_INTANGIBLE_OFFENSIVE_UNTIL = "SpellWraithIntangibleOffensiveUntil";
    public static final String TAG_INTANGIBLE_CASTER_UNTIL = "SpellWraithIntangibleCasterUntil";
    public static final String TAG_VULNERABLE_25_UNTIL = "SpellVulnerable25Until";
    public static final String TAG_FALL_VULN_50_UNTIL = "SpellFallVuln50Until";

    public static final String TAG_WRAITH_ORBIT_UNTIL = "SpellWraithOrbitUntil";
    public static final String TAG_WRAITH_SHROUD_UNTIL = "SpellWraithSpecterArmorUntil";
    public static final String TAG_BARROW_ORBIT_UNTIL = "SpellBarrowOrbitUntil";
    public static final String TAG_BARROW_SHROUD_UNTIL = "SpellBarrowMiasmaShroudUntil";
    public static final String TAG_PYRE_ORBIT_UNTIL = "SpellPyreOrbitUntil";
    public static final String TAG_PYRE_SHROUD_UNTIL = "SpellPyreHearthShroudUntil";
    public static final String TAG_PYRE_MELEE_BOOST_UNTIL = "SpellPyreMeleeBoostUntil";
    public static final String TAG_PENUMBRA_ORBIT_UNTIL = "SpellPenumbraOrbitUntil";
    public static final String TAG_PENUMBRA_MANTLE_UNTIL = "SpellPenumbraCoronaMantleUntil";
    public static final String TAG_PENUMBRA_SHIMMER_UNTIL = "SpellPenumbraShimmerUntil";
    public static final String TAG_PENUMBRA_SHIMMER_DODGE = "SpellPenumbraShimmerDodgePct";
    public static final String TAG_PENUMBRA_DAZZLE_UNTIL = "SpellPenumbraDazzleUntil";
    public static final String TAG_RIME_ORBIT_UNTIL = "SpellRimeOrbitUntil";
    public static final String TAG_RIME_MANTLE_UNTIL = "SpellRimeHoarfrostMantleUntil";
    public static final String TAG_RIME_FIRE_RES_UNTIL = "SpellRimeHoarfrostFireResUntil";
    public static final String TAG_SPRING_ORBIT_UNTIL = "SpellSpringOrbitUntil";
    public static final String TAG_SPRING_MANTLE_UNTIL = "SpellSpringFountainheadMantleUntil";
    public static final String TAG_SPRING_UNDEAD_STEALTH_UNTIL = "SpellSpringUndeadStealthUntil";
    public static final String TAG_STATIC_ORBIT_UNTIL = "SpellStaticOrbitUntil";
    public static final String TAG_STATIC_SHROUD_UNTIL = "SpellStaticFaradayShroudUntil";
    public static final String TAG_STATIC_SENTRY_IMMUNE_UNTIL = "SpellStaticSentryImmuneUntil";
    public static final String TAG_STATIC_SPRINT_SHOCK_UNTIL = "SpellStaticSprintShockUntil";
    public static final String TAG_STATIC_ARC_SNARE_UNTIL = "SpellStaticArcSnareUntil";
    public static final String TAG_STATIC_ARC_SNARE_GROUP = "SpellStaticArcSnareGroup";
    public static final String TAG_STATIC_ARC_SNARE_CASTER = "SpellStaticArcSnareCaster";
    public static final String TAG_SYLVAN_ORBIT_UNTIL = "SpellSylvanOrbitUntil";
    public static final String TAG_SYLVAN_AEGIS_UNTIL = "SpellSylvanPhotosyntheticAegisUntil";
    public static final String TAG_SYLVAN_AEGIS_HITS = "SpellSylvanPhotosyntheticAegisHits";
    public static final String TAG_SYLVAN_SOLAR_GLIDE_UNTIL = "SpellSylvanSolarGlideUntil";
    public static final String TAG_MIASMA_CARAPACE_UNTIL = "SpellMiasmaMireCarapaceUntil";
    public static final String TAG_MIASMA_SEPTIC_IMMUNE_UNTIL = "SpellMiasmaSepticImmuneUntil";
    public static final String TAG_MIASMA_ASPHYXIA_UNTIL = "SpellMiasmaAsphyxiaUntil";
    public static final String TAG_GENESIS_ORBIT_UNTIL = "SpellGenesisOrbitUntil";
    public static final String TAG_GENESIS_SHROUD_UNTIL = "SpellGenesisAmnioticShroudUntil";
    public static final String TAG_OBLIVION_SHROUD_UNTIL = "SpellOblivionVoidShroudUntil";
    public static final String TAG_OBLIVION_EXTINCTION_ARMOR_UNTIL = "SpellOblivionExtinctionArmorUntil";
    public static final String TAG_OBLIVION_FIRE_FALL_IMMUNE_UNTIL = "SpellOblivionFireFallImmuneUntil";
    public static final String TAG_OBLIVION_CONFLAGRATION_UNTIL = "SpellOblivionConflagrationUntil";
    public static final String TAG_OBLIVION_CONFLAGRATION_MAX_HP = "SpellOblivionConflagrationMaxHp";
    public static final String TAG_CHIMERA_ORBIT_UNTIL = "SpellChimeraOrbitUntil";
    public static final String TAG_CHIMERA_ORBIT_ELEMENT = "SpellChimeraOrbitElement";
    public static final String TAG_CHIMERA_SHROUD_UNTIL = "SpellChimeraFluxShroudUntil";
    public static final String TAG_CHIMERA_PRIMAL_ROAR_UNTIL = "SpellChimeraPrimalRoarUntil";

    // Tier 4 Apex (#48–#50), Prismatic Catalyst (#51), Tier 5 Eschaton (#52–#54) & Tier 6 Singularity (#55–#57)
    public static final String TAG_ARCANE_3D_FLIGHT_UNTIL = "SpellArcane3DFlightUntil";
    public static final String TAG_GRANTED_MAYFLY = "SpellArcaneGrantedMayfly";
    public static final String TAG_ARCANE_WINGS_ACTIVE = "SpellArcaneWingsActive";
    public static final String TAG_ARCANE_WING_PRIMARY = "SpellArcaneWingPrimaryOrd";
    public static final String TAG_ARCANE_WING_SECONDARY = "SpellArcaneWingSecondaryOrd";
    public static final String TAG_ARCANE_WING_TIER = "SpellArcaneWingTier";
    public static final String TAG_COMPLETE_INVULNERABILITY_UNTIL = "SpellCompleteInvulnerabilityUntil";
    public static final String TAG_VOID_IMMUNE_UNTIL = "SpellVoidDamageImmuneUntil";

    public static final String TAG_AETHER_ORBIT_UNTIL = "SpellAetherOrbitUntil";
    public static final String TAG_AETHER_SHROUD_UNTIL = "SpellAetherQuintessenceShroudUntil";
    public static final String TAG_AETHER_AEGIS_UNTIL = "SpellAetherFirmamentAegisUntil";

    public static final String TAG_ENTROPIC_SHROUD_UNTIL = "SpellEntropicEventHorizonMantleUntil";
    public static final String TAG_ENTROPIC_LIFESTEAL_SHROUD_UNTIL = "SpellEntropicLifestealShroudUntil";

    public static final String TAG_CELESTIAL_ORBIT_UNTIL = "SpellCelestialOrbitUntil";
    public static final String TAG_CELESTIAL_SHROUD_UNTIL = "SpellCelestialSupernovaShroudUntil";
    public static final String TAG_CELESTIAL_ASCENDANCE_UNTIL = "SpellCelestialAscendanceShroudUntil";

    public static final String TAG_PRISMATIC_ORBIT_UNTIL = "SpellPrismaticOrbitUntil";
    public static final String TAG_PRISMATIC_SHROUD_UNTIL = "SpellPrismaticDispersionAuraUntil";
    public static final String TAG_PRISMATIC_DEFLECT_SENTRY_UNTIL = "SpellPrismaticSentryReflectUntil";

    public static final String TAG_EMPYREAN_ORBIT_UNTIL = "SpellEmpyreanOrbitUntil";
    public static final String TAG_EMPYREAN_SHROUD_UNTIL = "SpellEmpyreanCanopyMantleUntil";
    public static final String TAG_EMPYREAN_AEGIS_UNTIL = "SpellEmpyreanInfiniteLifeAegisUntil";

    public static final String TAG_CATACLYSM_ORBIT_UNTIL = "SpellCataclysmOrbitUntil";
    public static final String TAG_CATACLYSM_SHROUD_UNTIL = "SpellCataclysmWorldBreakerMantleUntil";

    public static final String TAG_TERMINUS_ORBIT_UNTIL = "SpellTerminusOrbitUntil";
    public static final String TAG_TERMINUS_SHROUD_UNTIL = "SpellTerminusStasisShieldUntil";
    public static final String TAG_TERMINUS_MANTLE_UNTIL = "SpellTerminusGlacialMantleUntil";
    public static final String TAG_TERMINUS_ELIXIR_UNTIL = "SpellTerminusFrostElixirUntil";
    public static final String TAG_TERMINUS_FLASH_SLIDE_FALL_IMMUNE_UNTIL = "SpellTerminusFlashSlideFallImmuneUntil";

    public static final String TAG_ESCHATON_ORBIT_UNTIL = "SpellEschatonOrbitUntil";
    public static final String TAG_ESCHATON_SHROUD_UNTIL = "SpellEschatonOmegaMantleUntil";
    public static final String TAG_ESCHATON_STASIS_ELIXIR_UNTIL = "SpellEschatonStasisElixirUntil";

    public static final String TAG_APOTHEOSIS_ORBIT_UNTIL = "SpellApotheosisOrbitUntil";
    public static final String TAG_APOTHEOSIS_SHROUD_UNTIL = "SpellApotheosisAlphaMantleUntil";

    public static final String TAG_ENTROPICA_ORBIT_UNTIL = "SpellEntropicaOrbitUntil";
    public static final String TAG_ENTROPICA_SHROUD_UNTIL = "SpellEntropicaMantleUntil";
    public static final String TAG_ACTIVE_SPELL_CHANNEL_UNTIL = "SpellActiveChannelUntil";

    @FunctionalInterface
    public interface ZoneTickBehavior {
        /**
         * @return {@code true} to keep the zone alive, or {@code false} to expire/detonate immediately.
         */
        boolean tick(ServerLevel level, ActiveSpellZone zone, int elapsedTicks);
    }

    public static final class ActiveSpellZone {
        public final UUID casterId;
        public Vec3 center;
        public final double radius;
        public final int maxDurationTicks;
        public final long createdGameTime;
        public final SpellAssembly spell;
        public final SubSpellSlot slot;
        @Nullable
        public final EssenceType fallbackMateria;
        public final float apparatusPotency;
        public final ZoneTickBehavior behavior;
        public boolean disarmableGlyph = false;
        public boolean activeAura = false;
        public Vec3 surfaceNormal = new Vec3(0.0D, 1.0D, 0.0D);
        @Nullable
        public BiConsumer<ServerLevel, ActiveSpellZone> onDisarmCallback = null;

        public ActiveSpellZone(
                @Nullable LivingEntity caster,
                Vec3 center,
                double radius,
                int maxDurationTicks,
                long createdGameTime,
                SpellAssembly spell,
                SubSpellSlot slot,
                @Nullable EssenceType fallbackMateria,
                float apparatusPotency,
                ZoneTickBehavior behavior
        ) {
            this.casterId = caster != null ? caster.getUUID() : null;
            this.center = center;
            this.radius = radius;
            this.maxDurationTicks = maxDurationTicks;
            this.createdGameTime = createdGameTime;
            this.spell = spell;
            this.slot = slot;
            this.fallbackMateria = fallbackMateria;
            this.apparatusPotency = apparatusPotency;
            this.behavior = behavior;
        }

        public ActiveSpellZone markDisarmableGlyph() {
            this.disarmableGlyph = true;
            return this;
        }

        public ActiveSpellZone markActiveAura() {
            this.activeAura = true;
            return this;
        }

        public ActiveSpellZone withSurfaceNormal(@Nullable Vec3 normal) {
            if (normal != null && normal.lengthSqr() > 1.0E-4D) {
                this.surfaceNormal = normal.normalize();
            }
            return this;
        }

        public ActiveSpellZone withOnDisarm(BiConsumer<ServerLevel, ActiveSpellZone> callback) {
            this.onDisarmCallback = callback;
            return this;
        }

        @Nullable
        public LivingEntity resolveCaster(ServerLevel level) {
            if (this.casterId == null) return null;
            Entity e = level.getEntity(this.casterId);
            return e instanceof LivingEntity l ? l : null;
        }
    }

    public static int countActiveCasterAuras(ServerLevel level, @Nullable UUID casterId) {
        if (casterId == null) return 0;
        CopyOnWriteArrayList<ActiveSpellZone> list = ZONES_BY_DIMENSION.get(level.dimension());
        if (list == null || list.isEmpty()) return 0;
        long now = level.getGameTime();
        int count = 0;
        for (ActiveSpellZone z : list) {
            if (z.activeAura && casterId.equals(z.casterId) && (now - z.createdGameTime) <= z.maxDurationTicks) {
                count++;
            }
        }
        return count;
    }

    public static void enforceFourAuraCap(ServerLevel level, @Nullable UUID casterId) {
        if (casterId == null) return;
        CopyOnWriteArrayList<ActiveSpellZone> list = ZONES_BY_DIMENSION.get(level.dimension());
        if (list == null || list.isEmpty()) return;
        long now = level.getGameTime();
        while (true) {
            ActiveSpellZone oldest = null;
            int activeCount = 0;
            for (ActiveSpellZone z : list) {
                if (z.activeAura && casterId.equals(z.casterId) && (now - z.createdGameTime) <= z.maxDurationTicks) {
                    activeCount++;
                    if (oldest == null || z.createdGameTime < oldest.createdGameTime) {
                        oldest = z;
                    }
                }
            }
            if (activeCount < 4 || oldest == null) {
                break;
            }
            list.remove(oldest);
        }
    }

    public static void applySurfaceNormalToNewZones(ServerLevel level, int countBefore, Vec3 surfaceNormal) {
        CopyOnWriteArrayList<ActiveSpellZone> list = ZONES_BY_DIMENSION.get(level.dimension());
        if (list == null || list.size() <= countBefore) {
            return;
        }
        for (int i = Math.max(0, countBefore); i < list.size(); i++) {
            list.get(i).withSurfaceNormal(surfaceNormal);
        }
    }

    /**
     * Guide Section 4.6 Safe Disarm: Sneak + Right-Clicking an active owned Glyph safely removes it
     * and refunds 50% of its actual multi-Materia SpellCostBreakdown into the caster's Orbis Cells!
     */
    public static boolean tryDisarmCasterGlyph(ServerLevel level, net.minecraft.world.entity.player.Player player) {
        CopyOnWriteArrayList<ActiveSpellZone> list = ZONES_BY_DIMENSION.get(level.dimension());
        if (list == null || list.isEmpty()) {
            return false;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();

        for (ActiveSpellZone z : list) {
            if (!z.disarmableGlyph || z.casterId == null || !z.casterId.equals(player.getUUID())) {
                continue;
            }
            double distSq = z.center.distanceToSqr(player.position());
            Vec3 toGlyph = z.center.subtract(eye);
            boolean lookingAt = toGlyph.lengthSqr() <= 42.0D
                    && (toGlyph.lengthSqr() < 2.25D || toGlyph.normalize().dot(look) >= 0.72D);
            if (distSq > 16.0D && !lookingAt) {
                continue;
            }
            if (!list.remove(z)) {
                continue;
            }

            if (z.onDisarmCallback != null) {
                z.onDisarmCallback.accept(level, z);
            }
            if (z.spell != null && !player.isCreative()) {
                ddraig.net.entropica.spell.apparatus.CastingApparatusState held = player.getMainHandItem()
                        .get(ddraig.net.entropica.registry.ModDataComponents.CASTING_APPARATUS_STATE.get());
                if (held == null) {
                    held = player.getOffhandItem()
                            .get(ddraig.net.entropica.registry.ModDataComponents.CASTING_APPARATUS_STATE.get());
                }
                ddraig.net.entropica.spell.apparatus.ApparatusType appType = held != null ? held.apparatusType() : null;
                float effBonus = held != null ? held.materialEfficiencyBonus() : 0.0F;
                ddraig.net.entropica.spell.fuel.SpellCostBreakdown breakdown =
                        ddraig.net.entropica.spell.fuel.SpellFuelCalculator.calculateCastCost(
                                z.spell, appType, effBonus, z.fallbackMateria
                        );
                for (Map.Entry<EssenceType, Long> entry : breakdown.totalMfumByType().entrySet()) {
                    long refundMfum = Math.max(1L, Math.round(entry.getValue() * 0.50D));
                    ddraig.net.entropica.spell.fuel.SpellFuelService.restorePlayerMateriaFuel(
                            player, entry.getKey(), refundMfum
                    );
                }
            }
            level.sendParticles(ParticleTypes.END_ROD, z.center.x, z.center.y + 0.35D, z.center.z,
                    14, 0.45D, 0.25D, 0.45D, 0.04D);
            level.playSound(null, BlockPos.containing(z.center), SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.PLAYERS, 0.9F, 1.45F);
            player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal("§b✦ Glyph safely disarmed §7(+50% Materia fuel refunded)"),
                    true
            );
            return true;
        }
        return false;
    }

    private static final Map<ResourceKey<Level>, CopyOnWriteArrayList<ActiveSpellZone>> ZONES_BY_DIMENSION = new ConcurrentHashMap<>();

    private SpellLingeringZoneManager() {
    }

    public static void registerZone(ServerLevel level, ActiveSpellZone zone) {
        ActiveSpellZone toRegister = zone;
        // Section 4.6 Tier 5+ Indefinite Glyph Persistence across standard & mutated glyphs:
        if (toRegister.disarmableGlyph
                && toRegister.spell != null
                && toRegister.spell.getEffectiveTier() >= 5
                && toRegister.maxDurationTicks < Integer.MAX_VALUE) {
            ActiveSpellZone promoted = new ActiveSpellZone(
                    toRegister.resolveCaster(level),
                    toRegister.center,
                    toRegister.radius,
                    Integer.MAX_VALUE,
                    toRegister.createdGameTime,
                    toRegister.spell,
                    toRegister.slot,
                    toRegister.fallbackMateria,
                    toRegister.apparatusPotency,
                    toRegister.behavior
            );
            promoted.disarmableGlyph = toRegister.disarmableGlyph;
            promoted.activeAura = toRegister.activeAura;
            promoted.surfaceNormal = toRegister.surfaceNormal;
            promoted.onDisarmCallback = toRegister.onDisarmCallback;
            toRegister = promoted;
        }
        if (toRegister.spell != null
                && toRegister.spell.flowPart().mutationEnabled()
                && toRegister.spell.flowPart().resolveEffectiveMateria(toRegister.spell.materiaSpecific(), toRegister.fallbackMateria) == EssenceType.AMBER) {
            // Section 6.25 Amber Resinite Viscous Linger Flow: +50% duration on lingering zones/traps + escalating 10%/s up to 50% slow!
            int extendedDuration = toRegister.maxDurationTicks >= 1_000_000_000
                    ? toRegister.maxDurationTicks
                    : Math.max(toRegister.maxDurationTicks + 10, (int) Math.ceil(toRegister.maxDurationTicks * 1.5D));
            ZoneTickBehavior inner = toRegister.behavior;
            ZoneTickBehavior wrapped = (srv, z, elapsed) -> {
                if (elapsed <= z.maxDurationTicks && elapsed % 20 == 0) {
                    LivingEntity owner = z.resolveCaster(srv);
                    long zNow = srv.getGameTime();
                    boolean wardSafe = z.spell != null && z.spell.hasWardFriendlyFireSafeguard();
                    AABB amberBox = new AABB(z.center.x - z.radius, z.center.y - 1.5D, z.center.z - z.radius,
                            z.center.x + z.radius, z.center.y + 2.5D, z.center.z + z.radius);
                    for (LivingEntity foe : srv.getEntitiesOfClass(LivingEntity.class, amberBox, e -> e.isAlive() && e != owner)) {
                        if (SpellExecutionEngine.isFriendlyAllyForOasis(owner, foe)) continue;
                        if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, owner, wardSafe)) continue;
                        CompoundTag fTag = EntityHelper.getPersistentData(foe);
                        long lastLinger = fTag.getLong("SpellAmberLingerLastTick").orElse(0L);
                        int stacks = (zNow - lastLinger <= 32L) ? Math.min(5, fTag.getInt("SpellAmberLingerStacks").orElse(0) + 1) : 1;
                        fTag.putLong("SpellAmberLingerLastTick", zNow);
                        fTag.putInt("SpellAmberLingerStacks", stacks);
                        // Exact escalating 10% slow per second up to 50% max!
                        SpellCombatReactionEngine.applyTimedMovementSpeedSap(foe, srv, stacks * 0.10D, 30L);
                        foe.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, Math.min(2, (stacks - 1) / 2), true, true));
                    }
                }
                return inner.tick(srv, z, elapsed);
            };
            ActiveSpellZone amberZone = new ActiveSpellZone(
                    toRegister.resolveCaster(level),
                    toRegister.center,
                    toRegister.radius,
                    extendedDuration,
                    toRegister.createdGameTime,
                    toRegister.spell,
                    toRegister.slot,
                    toRegister.fallbackMateria,
                    toRegister.apparatusPotency,
                    wrapped
            );
            amberZone.disarmableGlyph = toRegister.disarmableGlyph;
            amberZone.activeAura = toRegister.activeAura;
            amberZone.surfaceNormal = toRegister.surfaceNormal;
            amberZone.onDisarmCallback = toRegister.onDisarmCallback;
            toRegister = amberZone;
        }
        if (toRegister.activeAura && toRegister.casterId != null) {
            enforceFourAuraCap(level, toRegister.casterId);
        }
        ZONES_BY_DIMENSION.computeIfAbsent(level.dimension(), k -> new CopyOnWriteArrayList<>()).add(toRegister);
        if (toRegister.spell != null && toRegister.radius >= 1.5D) {
            EssenceType zoneMat = toRegister.fallbackMateria;
            EssenceType secMat = null;
            if (toRegister.slot != null) {
                final ActiveSpellZone reg = toRegister;
                EssenceType fm = reg.slot.formPart().resolveEffectiveMateria(reg.spell.materiaSpecific(), reg.fallbackMateria);
                EssenceType em = reg.slot.primaryEffect().resolveEffectiveMateria(reg.spell.materiaSpecific(), reg.fallbackMateria);
                zoneMat = fm != EssenceType.REGULAR ? fm : em;
                secMat = reg.slot.secondaryEffect()
                        .map(s -> s.resolveEffectiveMateria(reg.spell.materiaSpecific(), reg.fallbackMateria))
                        .orElse(em != zoneMat ? em : null);
            }
            int tier = toRegister.spell.getEffectiveTier();
            int initialSealTicks = Math.min(54, Math.max(44, toRegister.maxDurationTicks));
            // Section 6.10 Corpse Bloom Mine is an INVISIBLE floor trap until stepped on!
            boolean invisibleUndeadMine = toRegister.disarmableGlyph && zoneMat == EssenceType.UNDEAD;
            if (!invisibleUndeadMine) {
                SpellWorldVfxManager.broadcast(
                        level,
                        ddraig.net.entropica.network.SpellVfxEventPayload.VFX_ARCANE_SEAL,
                        toRegister.center,
                        toRegister.surfaceNormal,
                        zoneMat,
                        secMat,
                        (float) Math.max(1.0D, toRegister.radius),
                        Math.clamp(initialSealTicks, 44, 1200),
                        tier
                );
            }
            // Keep a towering full-duration 3D Orbital Skyfall Pillar & Celestial Sky-Rift alive for the entire storm!
            if (!toRegister.disarmableGlyph
                    && toRegister.radius >= 3.5D
                    && toRegister.slot != null
                    && toRegister.slot.formPart().form() == ddraig.net.entropica.spell.SpellDeliveryForm.SKYFALL
                    && zoneMat != EssenceType.AIR
                    && zoneMat != EssenceType.WATER) {
                int pillarTicks = toRegister.maxDurationTicks > Integer.MAX_VALUE - 14
                        ? Integer.MAX_VALUE
                        : toRegister.maxDurationTicks + 14;
                ddraig.net.entropica.spell.vfx.SpellWorldVfxManager.broadcastSkyfallPillar(
                        level,
                        toRegister.center,
                        toRegister.radius,
                        zoneMat,
                        secMat,
                        pillarTicks,
                        tier
                );
            }
        }
    }

    public static int getActiveZoneCount(ResourceKey<Level> dimension) {
        CopyOnWriteArrayList<ActiveSpellZone> list = ZONES_BY_DIMENSION.get(dimension);
        return list == null ? 0 : list.size();
    }

    public static void registerDimensionZoneRaw(ResourceKey<Level> dimension, ActiveSpellZone zone) {
        ZONES_BY_DIMENSION.computeIfAbsent(dimension, k -> new CopyOnWriteArrayList<>()).add(zone);
    }

    public static void clearDimensionZones(ResourceKey<Level> dimension) {
        ZONES_BY_DIMENSION.remove(dimension);
    }

    public static void clearAllZones() {
        ZONES_BY_DIMENSION.clear();
        SYLVAN_TRAIL_BLOOMS.clear();
    }

    public static void flushAndClearAllZones(net.minecraft.server.MinecraftServer server) {
        if (server != null) {
            for (ServerLevel level : server.getAllLevels()) {
                CopyOnWriteArrayList<ActiveSpellZone> zones = ZONES_BY_DIMENSION.get(level.dimension());
                if (zones == null || zones.isEmpty()) {
                    continue;
                }
                for (ActiveSpellZone zone : zones) {
                    if (zone == null || zone.behavior == null || zone.maxDurationTicks >= Integer.MAX_VALUE) {
                        continue;
                    }
                    try {
                        zone.behavior.tick(level, zone, zone.maxDurationTicks + 1);
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        clearAllZones();
    }

    public static boolean isEntityWetOrSoaked(LivingEntity entity) {
        if (entity.isInWaterOrRain()) return true;
        long now = entity.level().getGameTime();
        return now <= EntityHelper.getPersistentData(entity).getLong(TAG_SOAKED_UNTIL).orElse(0L);
    }

    public static void grantAirTrampolineCushion(LivingEntity entity, int durationTicks) {
        if (entity.level().isClientSide()) return;
        long now = entity.level().getGameTime();
        int clampedTicks = Math.min(140, Math.max(20, durationTicks));
        CompoundTag data = EntityHelper.getPersistentData(entity);
        data.putLong(TAG_AIR_TRAMPOLINE_CUSHION_UNTIL, now + clampedTicks);
        data.putBoolean(TAG_AIR_TRAMPOLINE_DESCENDING, false);
        entity.resetFallDistance();
    }

    public static void applySoaked(LivingEntity entity, int durationTicks) {
        long now = entity.level().getGameTime();
        long until = now + Math.max(20, durationTicks);
        CompoundTag data = EntityHelper.getPersistentData(entity);
        data.putLong(TAG_SOAKED_UNTIL, Math.max(until, data.getLong(TAG_SOAKED_UNTIL).orElse(0L)));
        data.putLong(TAG_SOAKED_APPLIED_TICK, now);
        data.remove(TAG_UNQUENCHABLE_FIRE_UNTIL);
        data.remove(TAG_SOULFIRE_BURN_UNTIL);
        entity.clearFire();
        SpellCombatReactionEngine.checkElementalHexCounterCleanse(entity, EssenceType.WATER);
    }

    public static void applyFearFlee(LivingEntity target, Vec3 fearOrigin, int durationTicks) {
        if (target.level().isClientSide()) return;
        if (target.level() instanceof ServerLevel srv && SpellCombatReactionEngine.isBossEntity(srv, target)) {
            return;
        }
        CompoundTag data = EntityHelper.getPersistentData(target);
        data.putLong(TAG_FEARED_UNTIL, target.level().getGameTime() + Math.max(20, durationTicks));
        data.putDouble(TAG_FEAR_X, fearOrigin.x);
        data.putDouble(TAG_FEAR_Z, fearOrigin.z);
        Vec3 fleeDir = new Vec3(target.getX() - fearOrigin.x, 0.0D, target.getZ() - fearOrigin.z);
        if (fleeDir.lengthSqr() < 1.0E-4D) {
            fleeDir = new Vec3(1.0D, 0.0D, 0.0D);
        }
        Vec3 unitFlee = fleeDir.normalize();
        float fleeYaw = (float) (Math.atan2(unitFlee.z, unitFlee.x) * (180.0D / Math.PI)) - 90.0F;
        if (target instanceof Mob mob) {
            mob.setTarget(null);
            mob.setAggressive(false);
            mob.setYRot(fleeYaw);
            mob.yHeadRot = fleeYaw;
            mob.yBodyRot = fleeYaw;
            if (mob instanceof NeutralMob neutral) {
                neutral.stopBeingAngry();
                neutral.setPersistentAngerTarget(null);
            }
            if (mob instanceof PathfinderMob pfMob) {
                Vec3 dest = pfMob.position().add(unitFlee.scale(8.0D));
                pfMob.getNavigation().moveTo(dest.x, pfMob.getY(), dest.z, 1.45D);
            } else {
                SpellExecutionEngine.applySyncedMotion(mob, new Vec3(unitFlee.x * 0.38D, mob.getDeltaMovement().y, unitFlee.z * 0.38D));
            }
        } else if (target instanceof Player player && !player.isCreative() && !player.isSpectator()) {
            player.setSprinting(false);
            player.setYRot(fleeYaw);
            player.yHeadRot = fleeYaw;
            player.yBodyRot = fleeYaw;
            SpellExecutionEngine.applySyncedMotion(
                    player,
                    new Vec3(unitFlee.x * 0.52D, Math.max(0.24D, player.getDeltaMovement().y), unitFlee.z * 0.52D)
            );
        }
    }

    /**
     * Sustains genuine AI pacification across ticks so hostile/neutral mobs drop aggro and do not immediately re-acquire targets.
     */
    public static void applyPacified(LivingEntity target, int durationTicks) {
        if (target.level().isClientSide()) return;
        long until = target.level().getGameTime() + Math.max(10, durationTicks);
        CompoundTag data = EntityHelper.getPersistentData(target);
        data.putLong(TAG_PACIFIED_UNTIL, Math.max(until, data.getLong(TAG_PACIFIED_UNTIL).orElse(0L)));
        target.setLastHurtByMob(null);
        if (target instanceof Mob mob) {
            mob.setTarget(null);
            mob.setAggressive(false);
        }
        if (target instanceof NeutralMob neutral) {
            neutral.stopBeingAngry();
        }
    }

    /**
     * Clears #5 Frozen Solid Ice Block Stasis on {@code target} and broadcasts a crisp 3D crystalline
     * ice-block shatter (both when stasis naturally expires and when broken early by Thermal Shock / fire).
     */
    public static void clearFrozenStasisAndShatter(
            ServerLevel level,
            LivingEntity target,
            CompoundTag tag,
            @Nullable Vec3 hitOrigin
    ) {
        tag.remove(TAG_FROZEN_STASIS_UNTIL);
        tag.remove(TAG_FROZEN_STASIS_SKID_UNTIL);
        tag.remove(TAG_FROZEN_STASIS_SHATTER_PENDING);
        tag.remove(TAG_FROZEN_STASIS_YAW);
        tag.remove(TAG_FROZEN_STASIS_PITCH);
        target.removeEffect(ddraig.net.entropica.registry.ModEffects.PARALYZED);
        SpellCombatReactionEngine.refreshPostStasisMovementSpeedSap(level, target);

        if (!SpellCombatReactionEngine.syncEntityBarrierState(level, target, 1.25F, hitOrigin)) {
            ddraig.net.entropica.spell.vfx.SpellWardClientManager.broadcastWardShatter(
                    level, target, EssenceType.FROZEN, EssenceType.STASIS, 3, hitOrigin
            );
        }

        Vec3 bodyCenter = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
        ddraig.net.entropica.spell.vfx.SpellWorldVfxManager.broadcastProjectileImpact(
                level, bodyCenter, new Vec3(0.0D, 1.0D, 0.0D),
                EssenceType.FROZEN, null, Math.max(1.05F, target.getBbWidth() * 1.15F), 3
        );
        double spreadX = Math.max(0.32D, target.getBbWidth() * 0.45D);
        double spreadY = Math.max(0.40D, target.getBbHeight() * 0.42D);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()),
                bodyCenter.x, bodyCenter.y, bodyCenter.z, 22, spreadX, spreadY, spreadX, 0.14D);
        level.sendParticles(ParticleTypes.SNOWFLAKE,
                bodyCenter.x, bodyCenter.y, bodyCenter.z, 14, spreadX, spreadY, spreadX, 0.06D);
        level.playSound(null, target.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.85F, 1.25F);
    }

    /**
     * Applies Arcane Silence to players (blocking apparatus spellcasting) and monsters (suppressing Creeper fuse swell,
     * Enderman/Shulker teleports & Shulker bullets, Elder Guardian Mining Fatigue curse, Evoker spells, Witch potion
     * throwing/drinking, Blaze/Ghast fireballs, Breeze wind charges, and Warden sonic booms).
     */
    public static void applyArcaneSilence(LivingEntity target, int durationTicks) {
        if (target.level().isClientSide()) return;
        long until = target.level().getGameTime() + Math.max(10, durationTicks);
        CompoundTag data = EntityHelper.getPersistentData(target);
        data.putLong(TAG_SILENCED_UNTIL, Math.max(until, data.getLong(TAG_SILENCED_UNTIL).orElse(0L)));
        data.putDouble(TAG_SILENCED_ANCHOR_X, target.getX());
        data.putDouble(TAG_SILENCED_ANCHOR_Y, target.getY());
        data.putDouble(TAG_SILENCED_ANCHOR_Z, target.getZ());
        if (target instanceof Mob mob && mob.isUsingItem()) {
            mob.stopUsingItem();
        }
        if (target instanceof Creeper creeper) {
            creeper.setSwellDir(-1);
        } else if (target instanceof SpellcasterIllager spellcaster) {
            spellcaster.setTarget(null);
            spellcaster.setAggressive(false);
        } else if (target instanceof Ghast ghast) {
            ghast.setCharging(false);
            ghast.setAggressive(false);
        } else if (target instanceof Witch witch) {
            witch.setUsingItem(false);
            witch.setAggressive(false);
        } else if (target instanceof ElderGuardian elder) {
            if ((elder.tickCount + elder.getId()) % 1200 == 0 || (elder.tickCount + elder.getId() + 1) % 1200 == 0) {
                elder.tickCount++;
            }
            elder.setAggressive(false);
        } else if (target instanceof Warden warden) {
            warden.getBrain().setMemoryWithExpiry(MemoryModuleType.SONIC_BOOM_COOLDOWN, Unit.INSTANCE, 60L);
        }
    }

    /**
     * Scrambles hostile monster AI into a Paranoid / Traitor frenzy (#36 Mirage), forcing them to drop aggro on
     * the caster and actively pursue & strike nearby monsters!
     */
    public static void applyMirageTraitorFrenzy(LivingEntity target, int durationTicks) {
        if (target.level().isClientSide()) return;
        long until = target.level().getGameTime() + Math.max(20, durationTicks);
        CompoundTag data = EntityHelper.getPersistentData(target);
        data.putLong(TAG_MIRAGE_TRAITOR_UNTIL, Math.max(until, data.getLong(TAG_MIRAGE_TRAITOR_UNTIL).orElse(0L)));
        if (target instanceof Mob mob && target.level() instanceof ServerLevel srv) {
            mob.setTarget(null);
            for (Monster other : srv.getEntitiesOfClass(Monster.class, mob.getBoundingBox().inflate(12.0D))) {
                if (other != mob && other.isAlive()) {
                    mob.setTarget(other);
                    mob.setLastHurtByMob(other);
                    mob.setAggressive(true);
                    break;
                }
            }
        }
    }

    /**
     * Inflicts Benthic Land-Drowning (#33 Abyss), draining oxygen bubbles even on dry land!
     */
    public static void applyAbyssLandDrowning(LivingEntity target, int durationTicks) {
        if (target.level().isClientSide()) return;
        long until = target.level().getGameTime() + Math.max(20, durationTicks);
        CompoundTag data = EntityHelper.getPersistentData(target);
        data.putLong(TAG_ABYSS_LAND_DROWNING_UNTIL, Math.max(until, data.getLong(TAG_ABYSS_LAND_DROWNING_UNTIL).orElse(0L)));
    }

    /**
     * Disrupts hostile mob AI pathfinding for {@code durationTicks} (e.g. 25.0s / 500t on Tier 3 Trinity Cones
     * and Penumbra Contrast-Collapse Hex), forcing afflicted mobs to stumble off-course and lose navigation paths.
     */
    public static void applyAiPathDisruption(LivingEntity target, int durationTicks) {
        if (target.level().isClientSide()) return;
        long until = target.level().getGameTime() + Math.max(20, durationTicks);
        CompoundTag data = EntityHelper.getPersistentData(target);
        data.putLong(TAG_AI_PATH_DISRUPTED_UNTIL, Math.max(until, data.getLong(TAG_AI_PATH_DISRUPTED_UNTIL).orElse(0L)));
        if (target instanceof Mob mob) {
            mob.getNavigation().stop();
        }
    }

    /**
     * Places {@code target} into spectral intangible phase-state (#37 Wraith):
     * either beneficial caster phase-step ({@code casterBeneficial == true}, phasing harmlessly through attacks)
     * or offensive ghost-stasis ({@code casterBeneficial == false}, unable to deal damage or use abilities).
     */
    public static void applyIntangiblePhase(LivingEntity target, int durationTicks, boolean casterBeneficial) {
        if (target.level().isClientSide()) return;
        long until = target.level().getGameTime() + Math.max(10, durationTicks);
        CompoundTag data = EntityHelper.getPersistentData(target);
        if (casterBeneficial) {
            data.putLong(TAG_INTANGIBLE_CASTER_UNTIL, Math.max(until, data.getLong(TAG_INTANGIBLE_CASTER_UNTIL).orElse(0L)));
        } else {
            data.putLong(TAG_INTANGIBLE_OFFENSIVE_UNTIL, Math.max(until, data.getLong(TAG_INTANGIBLE_OFFENSIVE_UNTIL).orElse(0L)));
            applyArcaneSilence(target, durationTicks);
        }
    }

    /**
     * Spawns a collectable 1-heart restorative orb (#42 Spring Healing Dew-Orb / #44 Sylvan Golden Acorn Orb)
     * that any friendly player or summon can step across within 6.0 seconds to absorb {@code healHp} health.
     */
    public static void spawnCollectableHealingOrb(
            ServerLevel level,
            Vec3 pos,
            @Nullable LivingEntity owner,
            float healHp,
            boolean goldenAcorn
    ) {
        registerZone(level, new ActiveSpellZone(
                owner, pos, 1.75D, 120, level.getGameTime(), null, null,
                goldenAcorn ? EssenceType.SYLVAN : EssenceType.SPRING, 1.0F,
                (srv, zone, elapsed) -> {
                    if (elapsed > zone.maxDurationTicks) return false;
                    if (elapsed % 6 == 0) {
                        srv.sendParticles(goldenAcorn ? ParticleTypes.WAX_ON : ParticleTypes.DRIPPING_WATER,
                                zone.center.x, zone.center.y + 0.35D, zone.center.z, 3, 0.15D, 0.15D, 0.15D, 0.02D);
                        srv.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                                zone.center.x, zone.center.y + 0.35D, zone.center.z, 2, 0.18D, 0.18D, 0.18D, 0.02D);
                    }
                    LivingEntity caster = zone.resolveCaster(srv);
                    AABB pickupBox = new AABB(zone.center.x - 1.65D, zone.center.y - 0.8D, zone.center.z - 1.65D,
                            zone.center.x + 1.65D, zone.center.y + 1.8D, zone.center.z + 1.65D);
                    for (LivingEntity cand : srv.getEntitiesOfClass(LivingEntity.class, pickupBox)) {
                        if (!cand.isAlive() || cand instanceof Monster) continue;
                        if (caster != null && cand != caster && !cand.isAlliedTo(caster)
                                && !(cand instanceof net.minecraft.world.entity.player.Player)
                                && !(cand instanceof SpellEidolonEntity eid && eid.isFriendlyTo(caster))) {
                            continue;
                        }
                        if (cand.getHealth() >= cand.getMaxHealth() - 0.05F && elapsed < 20) continue;
                        SpellCombatReactionEngine.notifyMagicalHeal(cand, healHp);
                        cand.heal(healHp);
                        srv.sendParticles(ParticleTypes.HEART, cand.getX(), cand.getY(0.9D), cand.getZ(), 4, 0.25D, 0.25D, 0.25D, 0.03D);
                        srv.playSound(null, cand.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.55F, 1.45F);
                        return false;
                    }
                    return true;
                }
        ));
    }

    /**
     * Temporarily powers redstone lamps and redstone circuitry within {@code radius} (#27 Astral)
     * without permanently altering or griefing player builds!
     */
    public static void pulseTemporaryRedstonePower(ServerLevel level, BlockPos center, int radius, int durationTicks) {
        int r = Math.clamp(radius, 1, 8);
        List<BlockPos> litLamps = new ArrayList<>();
        List<BlockPos> tempTorches = new ArrayList<>();

        for (BlockPos p : BlockPos.betweenClosed(center.offset(-r, -2, -r), center.offset(r, 2, r))) {
            BlockState bs = level.getBlockState(p);
            if (bs.is(Blocks.REDSTONE_LAMP) && bs.hasProperty(net.minecraft.world.level.block.RedstoneLampBlock.LIT)
                    && !bs.getValue(net.minecraft.world.level.block.RedstoneLampBlock.LIT)) {
                level.setBlockAndUpdate(p, bs.setValue(net.minecraft.world.level.block.RedstoneLampBlock.LIT, true));
                litLamps.add(p.immutable());
            } else if ((bs.is(Blocks.REDSTONE_WIRE) || bs.is(Blocks.REPEATER) || bs.is(Blocks.COMPARATOR)
                    || bs.is(Blocks.PISTON) || bs.is(Blocks.STICKY_PISTON) || bs.is(Blocks.NOTE_BLOCK) || bs.is(Blocks.BELL))
                    && tempTorches.size() < 4) {
                BlockPos above = p.above();
                if (level.getBlockState(above).isAir() && Blocks.REDSTONE_TORCH.defaultBlockState().canSurvive(level, above)) {
                    level.setBlockAndUpdate(above, Blocks.REDSTONE_TORCH.defaultBlockState());
                    tempTorches.add(above.immutable());
                }
            }
        }

        if (litLamps.isEmpty() && tempTorches.isEmpty()) {
            return;
        }

        int ticks = Math.max(10, durationTicks);
        registerZone(level, new ActiveSpellZone(
                null, Vec3.atCenterOf(center), r, ticks, level.getGameTime(), null, null, EssenceType.ASTRAL, 1.0F,
                (srv, zone, elapsed) -> {
                    if (elapsed < zone.maxDurationTicks) {
                        return true;
                    }
                    for (BlockPos torchPos : tempTorches) {
                        if (srv.getBlockState(torchPos).is(Blocks.REDSTONE_TORCH)) {
                            srv.removeBlock(torchPos, false);
                        }
                    }
                    for (BlockPos lampPos : litLamps) {
                        BlockState cur = srv.getBlockState(lampPos);
                        if (cur.is(Blocks.REDSTONE_LAMP) && cur.hasProperty(net.minecraft.world.level.block.RedstoneLampBlock.LIT)
                                && !srv.hasNeighborSignal(lampPos)) {
                            srv.setBlockAndUpdate(lampPos, cur.setValue(net.minecraft.world.level.block.RedstoneLampBlock.LIT, false));
                        }
                    }
                    return false;
                }
        ));
    }

    public static void tickDimensionZones(@Nullable ServerLevel level, ResourceKey<Level> dimension, long now) {
        CopyOnWriteArrayList<ActiveSpellZone> zones = ZONES_BY_DIMENSION.get(dimension);
        if (zones == null || zones.isEmpty()) {
            return;
        }
        List<ActiveSpellZone> expired = null;
        for (ActiveSpellZone zone : zones) {
            int elapsed = (int) (now - zone.createdGameTime);
            if (elapsed > zone.maxDurationTicks) {
                // Give behaviors one final cleanup call on expiry when elapsed > maxDurationTicks
                zone.behavior.tick(level, zone, elapsed);
                if (expired == null) {
                    expired = new ArrayList<>(4);
                }
                expired.add(zone);
                continue;
            }
            boolean keepAlive = zone.behavior.tick(level, zone, elapsed);
            if (!keepAlive) {
                if (expired == null) {
                    expired = new ArrayList<>(4);
                }
                expired.add(zone);
            } else if (level != null && zone.spell != null && zone.radius >= 1.5D) {
                EssenceType zoneMat = zone.fallbackMateria;
                EssenceType secMat = null;
                if (zone.slot != null) {
                    EssenceType fm = zone.slot.formPart().resolveEffectiveMateria(zone.spell.materiaSpecific(), zone.fallbackMateria);
                    EssenceType em = zone.slot.primaryEffect().resolveEffectiveMateria(zone.spell.materiaSpecific(), zone.fallbackMateria);
                    zoneMat = fm != EssenceType.REGULAR ? fm : em;
                    secMat = zone.slot.secondaryEffect()
                            .map(s -> s.resolveEffectiveMateria(zone.spell.materiaSpecific(), zone.fallbackMateria))
                            .orElse(em != zoneMat ? em : null);
                }
                boolean invisibleUndeadMine = zone.disarmableGlyph && zoneMat == EssenceType.UNDEAD;
                if (!invisibleUndeadMine && elapsed % 12 == 0) {
                    ddraig.net.entropica.spell.vfx.SpellParticleHelper.spawnZonePerimeterParticles(
                            level, zone.center, zone.radius, zoneMat, elapsed
                    );
                }
                // Seamlessly refresh the 3D surface-oriented Arcane Seal on armed Glyphs & multi-second lingering zones!
                // (Skip Skyfall zones since Skyfall pillars already render a continuous ground target seal without random-seed rotation jumps.)
                boolean isSkyfallZone = !zone.disarmableGlyph
                        && zone.slot != null
                        && zone.slot.formPart().form() == ddraig.net.entropica.spell.SpellDeliveryForm.SKYFALL;
                long remTicks = (long) zone.maxDurationTicks - elapsed;
                if (!invisibleUndeadMine && !isSkyfallZone && elapsed > 0 && elapsed % 40 == 0 && remTicks > 12L) {
                    int remaining = (int) Math.min(52L, Math.max(44L, remTicks));
                    SpellWorldVfxManager.broadcast(
                            level,
                            ddraig.net.entropica.network.SpellVfxEventPayload.VFX_ARCANE_SEAL,
                            zone.center,
                            zone.surfaceNormal,
                            zoneMat,
                            secMat,
                            (float) Math.max(1.0D, zone.radius),
                            remaining,
                            zone.spell.getEffectiveTier()
                    );
                }
            }
        }
        if (expired != null) {
            zones.removeAll(expired);
        }
    }

    public static void tickServerLevel(ServerLevel level) {
        long now = level.getGameTime();
        SpellExecutionEngine.tickPrimedTouchStrikes(level);

        // 1. Tick active lingering Glyph Mines, Skyfall Tempests, Tethers, and Temporary Constructs
        //    (Uses CopyOnWriteArrayList + deferred removal so zones spawning child zones — such as Water's
        //    Whirlpool Geyser Glyph or two-stage Skyfalls — never throw ConcurrentModificationException!)
        tickDimensionZones(level, level.dimension(), now);

        // Snapshot living entities once so any mid-tick loot drop, essence orb, or projectile spawn
        // via level.addFreshEntity(...) cannot mutate ServerLevel's EntityLookup during iteration.
        List<LivingEntity> livingEntities = new ArrayList<>();
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof LivingEntity living && living.isAlive()) {
                livingEntities.add(living);
            }
        }

        // 1.5. Every-tick Solid Ice Block Stasis & Permafrost Sprint-Lock (#5 Frozen — Section 6.6)
        for (LivingEntity living : livingEntities) {
            if (!living.isAlive()) continue;
            CompoundTag fastTag = EntityHelper.getPersistentData(living);

            // Air (#1) Geyser Mine Trampoline Fall-Damage Cushion:
            // Resets fallDistance = 0 every tick for caster & friendly allies until they land on ground after descending or 140 ticks elapse!
            long trampolineUntil = fastTag.getLong(TAG_AIR_TRAMPOLINE_CUSHION_UNTIL).orElse(0L);
            if (trampolineUntil > now) {
                living.resetFallDistance();
                if (!living.onGround() && living.getDeltaMovement().y < -0.02D) {
                    fastTag.putBoolean(TAG_AIR_TRAMPOLINE_DESCENDING, true);
                } else if (fastTag.getBoolean(TAG_AIR_TRAMPOLINE_DESCENDING).orElse(false)
                        && (living.onGround() || living.isInWater() || living.isInLava())) {
                    fastTag.remove(TAG_AIR_TRAMPOLINE_CUSHION_UNTIL);
                    fastTag.remove(TAG_AIR_TRAMPOLINE_DESCENDING);
                }
            } else if (fastTag.contains(TAG_AIR_TRAMPOLINE_DESCENDING)) {
                fastTag.remove(TAG_AIR_TRAMPOLINE_DESCENDING);
            }

            // Permafrost Stasis Hex: strictly lock sprinting on EVERY tick so victims cannot pulse-sprint between hex ticks!
            if (living.isSprinting()
                    && SpellCombatReactionEngine.hasActiveMutatedHexOnEntity(living, now, EssenceType.FROZEN)) {
                living.setSprinting(false);
            }

            long stasisUntil = fastTag.getLong(TAG_FROZEN_STASIS_UNTIL).orElse(0L);
            if (stasisUntil > now) {
                fastTag.putBoolean(TAG_FROZEN_STASIS_SHATTER_PENDING, true);
                living.setSprinting(false);
                if (living.isUsingItem()) {
                    living.stopUsingItem(); // Halt bow/crossbow/trident draw & shield block while frozen solid!
                }
                if (fastTag.contains(TAG_FROZEN_STASIS_YAW)) {
                    float lockedYaw = fastTag.getFloat(TAG_FROZEN_STASIS_YAW).orElse(living.getYRot());
                    living.setYRot(lockedYaw);
                    living.yHeadRot = lockedYaw;
                    living.setYBodyRot(lockedYaw);
                }
                if (fastTag.contains(TAG_FROZEN_STASIS_PITCH)) {
                    living.setXRot(fastTag.getFloat(TAG_FROZEN_STASIS_PITCH).orElse(living.getXRot()));
                }
                // Allow radial Frost Nova knockback to slide for its brief skid window, then lock solid in place!
                long skidUntil = fastTag.getLong(TAG_FROZEN_STASIS_SKID_UNTIL).orElse(0L);
                if (now > skidUntil) {
                    Vec3 curVel = living.getDeltaMovement();
                    double clampedY = curVel.y > 0.0D ? 0.0D : Math.max(-0.45D, curVel.y);
                    living.setDeltaMovement(0.0D, clampedY, 0.0D);
                    living.hasImpulse = true;
                }
                if (living instanceof Mob stasisMob) {
                    stasisMob.getNavigation().stop();
                    stasisMob.setJumping(false);
                    stasisMob.setAggressive(false);
                    if (stasisMob instanceof Creeper creeper) {
                        creeper.setSwellDir(-1);
                    } else if (stasisMob instanceof Warden warden) {
                        warden.getBrain().setMemoryWithExpiry(MemoryModuleType.SONIC_BOOM_COOLDOWN, Unit.INSTANCE, 20L);
                    } else if (stasisMob instanceof Breeze breeze) {
                        breeze.getBrain().setMemoryWithExpiry(MemoryModuleType.BREEZE_SHOOT_COOLDOWN, Unit.INSTANCE, 20L);
                        breeze.getBrain().setMemoryWithExpiry(MemoryModuleType.BREEZE_JUMP_COOLDOWN, Unit.INSTANCE, 20L);
                    }
                }
            } else if (fastTag.getBoolean(TAG_FROZEN_STASIS_SHATTER_PENDING).orElse(false)) {
                clearFrozenStasisAndShatter(level, living, fastTag, null);
            } else if (stasisUntil > 0L) {
                fastTag.remove(TAG_FROZEN_STASIS_UNTIL);
                fastTag.remove(TAG_FROZEN_STASIS_SKID_UNTIL);
                SpellCombatReactionEngine.refreshPostStasisMovementSpeedSap(level, living);
            }

            // Nether (#6) Immolation Shroud — Every-Tick Fire Clearing & Smooth Water-Like Lava Swimming Buoyancy (Section 6.7):
            if (fastTag.getLong(TAG_NETHER_SHROUD_UNTIL).orElse(0L) > now) {
                if (living.isOnFire() || living.getRemainingFireTicks() > 0) {
                    living.clearFire();
                }
                if (living.getTicksFrozen() > 0) {
                    living.setTicksFrozen(0);
                }
                if (living.isInLava()) {
                    living.resetFallDistance();
                    Vec3 v = living.getDeltaMovement();
                    double vx = Math.clamp(v.x * 1.36D, -0.28D, 0.28D);
                    double vz = Math.clamp(v.z * 1.36D, -0.28D, 0.28D);
                    BlockPos chestBlock = BlockPos.containing(living.getX(), living.getY() + living.getBbHeight() * 0.52D, living.getZ());
                    boolean submergedChest = level.getFluidState(chestBlock).is(net.minecraft.tags.FluidTags.LAVA);
                    boolean swimmingUp = v.y > 0.008D
                            || (living.getLookAngle().y > 0.24D && (v.x * v.x + v.z * v.z) > 1.5E-4D);
                    double vy;
                    if (living.isShiftKeyDown()) {
                        vy = Math.max(-0.16D, v.y - 0.045D);
                    } else if (swimmingUp) {
                        vy = living.horizontalCollision ? 0.42D : 0.165D;
                    } else if (submergedChest) {
                        vy = Math.min(0.11D, Math.max(v.y + 0.042D, 0.065D));
                    } else {
                        vy = Math.clamp(v.y * 0.45D + 0.018D, -0.02D, 0.035D);
                    }
                    SpellExecutionEngine.applySyncedMotion(living, new Vec3(vx, vy, vz));
                }
            }

            // Magma (#13) Igneous Armor Mantle — Every-Tick Fire/Freeze Clearing, 2-Tick Heat Aura & Unquenchable Underwater Fire Enforcement (Section 6.14):
            if (fastTag.getLong(TAG_MAGMA_MANTLE_UNTIL).orElse(0L) > now) {
                if (living.isOnFire() || living.getRemainingFireTicks() > 0) {
                    living.clearFire();
                }
                if (living.getTicksFrozen() > 0) {
                    living.setTicksFrozen(0);
                }
                if (living.isInLava()) {
                    living.resetFallDistance();
                }
                if (now % 2L == 0L) {
                    ddraig.net.entropica.spell.mutation.element.MagmaSpellMutationHandler
                            .radiateIgneousMantleHeat(level, living.position());
                }
            }
            if ((fastTag.getLong(TAG_UNQUENCHABLE_FIRE_UNTIL).orElse(0L) > now
                    || fastTag.getLong(TAG_SOULFIRE_BURN_UNTIL).orElse(0L) > now)
                    && (!living.isOnFire() || living.isInWaterOrRain())) {
                living.igniteForSeconds(2);
            }

            // Storm (#14) Atmospheric Downburst & Pinned No-Jump Clamp — Every-Tick Ground Pinning (Section 6.15):
            if (fastTag.getLong(TAG_NO_JUMP_UNTIL).orElse(0L) > now
                    && !SpellCombatReactionEngine.isBossEntity(level, living)) {
                if (living instanceof Mob pinnedMob) {
                    pinnedMob.setJumping(false);
                }
                Vec3 pv = living.getDeltaMovement();
                if (pv.y > 0.01D || !living.onGround()) {
                    SpellExecutionEngine.applySyncedMotion(living, new Vec3(pv.x * 0.25D, Math.min(0.0D, pv.y - 0.18D), pv.z * 0.25D));
                }
            }

            // Storm (#14) Squall-Rider Shroud — Every-Tick Continuous Glider Flight Drift & Slow-Fall (2.0x Speed in Rain/Thunder!):
            if (fastTag.getLong(TAG_STORM_SHROUD_UNTIL).orElse(0L) > now) {
                if ((living.isOnFire() || living.getRemainingFireTicks() > 0)
                        && now > fastTag.getLong(TAG_UNQUENCHABLE_FIRE_UNTIL).orElse(0L)) {
                    living.clearFire();
                }
                living.resetFallDistance();
                boolean creativeFlying = living instanceof net.minecraft.world.entity.player.Player pl && pl.getAbilities().flying;
                if (!living.onGround() && !creativeFlying && !living.isInWater() && !living.isInLava()) {
                    Vec3 v = living.getDeltaMovement();
                    if (!living.isShiftKeyDown()) {
                        boolean stormy = level.isRaining() || level.isThundering();
                        Vec3 look = living.getLookAngle();
                        Vec3 horizLook = new Vec3(look.x, 0.0D, look.z);
                        Vec3 glideDir = horizLook.lengthSqr() > 1.0E-4D ? horizLook.normalize() : Vec3.ZERO;
                        double glidePush = stormy ? 0.088D : 0.044D; // Exact 2.0x glider flight drift acceleration in rain/thunder!
                        double maxHoriz = stormy ? 1.48D : 0.74D;    // Exact 2.0x maximum glider flight speed in rain/thunder!
                        double nx = v.x + glideDir.x * glidePush;
                        double nz = v.z + glideDir.z * glidePush;
                        double hLen = Math.hypot(nx, nz);
                        if (hLen > maxHoriz) {
                            nx = (nx / hLen) * maxHoriz;
                            nz = (nz / hLen) * maxHoriz;
                        }
                        double ny = v.y < -0.075D ? -0.075D : v.y;
                        SpellExecutionEngine.applySyncedMotion(living, new Vec3(nx, ny, nz));
                    }
                }
            }

            // Glacial (#15) Absolute-Zero Cryo-Hex — Every-Tick Sprint & Jump Solid-Ice Stasis Trigger & Fire/Lava Thaw (Section 6.16):
            if (SpellCombatReactionEngine.hasActiveMutatedHexOnEntity(living, now, EssenceType.GLACIAL)) {
                if (living.isInLava()
                        || living.isOnFire()
                        || living.getRemainingFireTicks() > 0
                        || level.getBlockState(living.blockPosition()).getBlock() instanceof net.minecraft.world.level.block.BaseFireBlock) {
                    SpellCombatReactionEngine.checkElementalHexCounterCleanse(living, EssenceType.NETHER);
                    living.setTicksFrozen(0);
                    fastTag.remove("SpellCryoHexWasGrounded");
                    fastTag.remove("SpellCryoHexLockCooldownUntil");
                } else {
                    boolean wasGrounded = fastTag.getBoolean("SpellCryoHexWasGrounded").orElse(living.onGround());
                    fastTag.putBoolean("SpellCryoHexWasGrounded", living.onGround());
                    boolean sprintAttempt = living.isSprinting();
                    if (sprintAttempt) {
                        living.setSprinting(false);
                    }
                    if (now > fastTag.getLong(TAG_FROZEN_STASIS_UNTIL).orElse(0L)) {
                        boolean jumpAttempt = wasGrounded && !living.onGround()
                                && living.getDeltaMovement().y >= 0.32D && living.hurtTime == 0;
                        if (sprintAttempt || jumpAttempt) {
                            ddraig.net.entropica.spell.mutation.element.FrozenSpellMutationHandler.applyIceStasis(
                                    level, null, living, 40, 0, null, null
                            );
                        }
                    }
                }
            } else if (fastTag.contains("SpellCryoHexWasGrounded")) {
                fastTag.remove("SpellCryoHexWasGrounded");
                fastTag.remove("SpellCryoHexLockCooldownUntil");
            }

            // Overgrowth (#16) Strangling Phyto-Bramble Hex — Every-Tick Environmental Fire / Lava Immersion Burn-Away Cleanse (Section 6.17):
            if (SpellCombatReactionEngine.hasActiveMutatedHexOnEntity(living, now, EssenceType.OVERGROWTH)
                    && (living.isInLava()
                        || living.isOnFire()
                        || living.getRemainingFireTicks() > 0
                        || level.getBlockState(living.blockPosition()).getBlock() instanceof net.minecraft.world.level.block.BaseFireBlock)) {
                SpellCombatReactionEngine.checkElementalHexCounterCleanse(living, EssenceType.NETHER);
                fastTag.remove(TAG_SILENCED_UNTIL);
                fastTag.remove("SpellOvergrowthHexLastX");
                fastTag.remove("SpellOvergrowthHexLastZ");
                fastTag.remove("SpellOvergrowthHexBrambleNextTick");
            }

            // Glacial (#15) Permafrost Cryo-Shroud — Every-Tick Frostbite, Powder Snow & Normal-Fire Sanctuary (Section 6.16):
            if (fastTag.getLong(TAG_GLACIAL_SHROUD_UNTIL).orElse(0L) > now) {
                if ((living.isOnFire() || living.getRemainingFireTicks() > 0)
                        && now > fastTag.getLong(TAG_UNQUENCHABLE_FIRE_UNTIL).orElse(0L)) {
                    living.clearFire();
                }
                if (living.getTicksFrozen() > 0) {
                    living.setTicksFrozen(0);
                }
                living.isInPowderSnow = false;
                if (!living.isShiftKeyDown()) {
                    BlockPos fPos = living.blockPosition();
                    if (level.getBlockState(fPos).is(Blocks.POWDER_SNOW)
                            || level.getBlockState(fPos.below()).is(Blocks.POWDER_SNOW)) {
                        living.resetFallDistance();
                        Vec3 v = living.getDeltaMovement();
                        if (v.y < 0.0D) {
                            SpellExecutionEngine.applySyncedMotion(living, new Vec3(v.x, 0.045D, v.z));
                        }
                    }
                }
            }

            // Glacial (#15) Cryo-Cocoon Mending — Every-Tick Invulnerable Ice Chrysalis Stasis (Section 6.16):
            if (fastTag.getLong(TAG_CRYO_COCOON_UNTIL).orElse(0L) > now) {
                if (living.getType().is(net.minecraft.tags.EntityTypeTags.UNDEAD)
                        && !(living instanceof Player)
                        && !(living instanceof ddraig.net.entropica.entity.SpellEidolonEntity)) {
                    fastTag.remove(TAG_CRYO_COCOON_UNTIL);
                    fastTag.remove("SpellCryoCocoonTier");
                } else {
                    if ((living.isOnFire() || living.getRemainingFireTicks() > 0)
                            && now > fastTag.getLong(TAG_UNQUENCHABLE_FIRE_UNTIL).orElse(0L)) {
                        living.clearFire();
                    }
                    if (living.getTicksFrozen() > 0) {
                        living.setTicksFrozen(0);
                    }
                    living.setSprinting(false);
                    Vec3 cv = living.getDeltaMovement();
                    if (cv.x * cv.x + cv.z * cv.z > 1.0E-4D || cv.y > 0.02D) {
                        SpellExecutionEngine.applySyncedMotion(living, new Vec3(0.0D, Math.min(0.0D, cv.y), 0.0D));
                    }
                }
            }

            // Overgrowth (#16) Briar-Stone Root Snare — Every-Tick Grounded Briar Pinning after Optional Knockback Skid (Section 6.17):
            long briarRootUntil = fastTag.getLong(TAG_OVERGROWTH_BRIAR_ROOT_UNTIL).orElse(0L);
            if (now <= briarRootUntil
                    && now > fastTag.getLong(TAG_OVERGROWTH_BRIAR_SKID_UNTIL).orElse(0L)
                    && !SpellCombatReactionEngine.isBossEntity(level, living)) {
                if (fastTag.contains(TAG_OVERGROWTH_BRIAR_SKID_UNTIL)) {
                    fastTag.remove(TAG_OVERGROWTH_BRIAR_SKID_UNTIL);
                    int remRoot = (int) Math.max(1L, briarRootUntil - now + 1L);
                    living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, remRoot, 6, false, true));
                    living.addEffect(new MobEffectInstance(
                            BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.INERTIAL_ANCHOR.get()), remRoot, 0, false, false));
                }
                if (fastTag.getLong(TAG_NO_JUMP_UNTIL).orElse(0L) < briarRootUntil) {
                    fastTag.putLong(TAG_NO_JUMP_UNTIL, briarRootUntil);
                }
                living.setSprinting(false);
                if (living instanceof Mob rootedMob) {
                    rootedMob.getNavigation().stop();
                    rootedMob.setJumping(false);
                }
                Vec3 rv = living.getDeltaMovement();
                if (rv.x != 0.0D || rv.z != 0.0D || rv.y > 0.0D) {
                    SpellExecutionEngine.applySyncedMotion(living, new Vec3(0.0D, Math.min(0.0D, rv.y), 0.0D));
                }
            }

            // Dust (#17) Obscuring Chalk Veil — Every-Tick Instant Fire Extinguishing (Section 6.18):
            if (fastTag.getLong(TAG_DUST_VEIL_UNTIL).orElse(0L) > now
                    && (living.isOnFire() || living.getRemainingFireTicks() > 0)) {
                living.clearFire();
            }

            // Spore (#18) Mycelial Spore-Cloud Mantle — Every-Tick Poison & Nausea Immunity (Section 6.19):
            if (fastTag.getLong(TAG_SPORE_MANTLE_UNTIL).orElse(0L) > now) {
                if (living.hasEffect(MobEffects.POISON)) {
                    living.removeEffect(MobEffects.POISON);
                }
                if (living.hasEffect(MobEffects.NAUSEA)) {
                    living.removeEffect(MobEffects.NAUSEA);
                }
            }

            // Spore (#18) Silencing Mycelium Web — Every-Tick 4.0s Sticky Hyphal Immobilization (Section 6.19):
            if (fastTag.getLong(TAG_SPORE_HYPHAL_WEB_UNTIL).orElse(0L) > now
                    && !SpellCombatReactionEngine.isBossEntity(level, living)) {
                living.setSprinting(false);
                if (living instanceof Mob webMob) {
                    webMob.getNavigation().stop();
                    webMob.setJumping(false);
                }
                Vec3 wv = living.getDeltaMovement();
                if (wv.x * wv.x + wv.z * wv.z > 1.0E-4D || wv.y > 0.01D) {
                    SpellExecutionEngine.applySyncedMotion(living, new Vec3(0.0D, Math.min(0.0D, wv.y), 0.0D));
                }
            }

            // Radiant (#7) Pacification Shroud — Every-Tick 64m Enderman Eye-Contact Pacification (Section 6.8):
            // Runs EVERY tick so Endermen never even flicker into a 1-tick angry scream/shake when stared in the eyes!
            if (fastTag.getLong(TAG_RADIANT_SHROUD_UNTIL).orElse(0L) > now) {
                for (EnderMan ender : level.getEntitiesOfClass(EnderMan.class, living.getBoundingBox().inflate(64.0D), LivingEntity::isAlive)) {
                    if (ender.distanceToSqr(living) > 4096.0D) continue;
                    if (ender.getLastHurtByMob() == living || living.getLastHurtMob() == ender) continue;
                    if (ender.getTarget() == living || ender.isAngryAt(living, level) || ender.isCreepy()) {
                        ender.stopBeingAngry();
                        ender.setPersistentAngerTarget(null);
                        ender.setTarget(null);
                        ender.setAggressive(false);
                        ender.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
                        ender.getBrain().eraseMemory(MemoryModuleType.ANGRY_AT);
                    }
                }
            }

            // Umbral (#8) Shadow Snare Missile — Every-Tick 2.0s Floor Shadow-Tether (Section 6.9):
            // Pins the victim's shadow directly to the floor so they cannot walk, sprint, climb, jump, or drift off the pinned spot!
            if (fastTag.getLong(TAG_UMBRAL_SNARE_UNTIL).orElse(0L) > now && !SpellCombatReactionEngine.isBossEntity(level, living)) {
                double sx = fastTag.getDouble(TAG_UMBRAL_SNARE_X).orElse(living.getX());
                double sy = fastTag.getDouble(TAG_UMBRAL_SNARE_Y).orElse(living.getY());
                double sz = fastTag.getDouble(TAG_UMBRAL_SNARE_Z).orElse(living.getZ());
                Vec3 curVel = living.getDeltaMovement();
                double clampedVy = Math.min(0.0D, curVel.y);
                if (living.position().distanceToSqr(sx, living.getY(), sz) > 0.0225D || living.getY() > sy + 0.12D) {
                    living.teleportTo(sx, Math.min(living.getY(), sy + 0.05D), sz);
                }
                SpellExecutionEngine.applySyncedMotion(living, new Vec3(0.0D, clampedVy, 0.0D));
            }

            // Umbral (#8) Shroud of Silence & Stealth — Every-Tick Warden Sniff/Anger Immunity (Section 6.9):
            // Ensures Wardens never even roar or charge Sonic Boom at a shrouded player!
            if (fastTag.getLong(TAG_UMBRAL_SHROUD_UNTIL).orElse(0L) > now) {
                for (Warden warden : level.getEntitiesOfClass(Warden.class, living.getBoundingBox().inflate(28.0D), LivingEntity::isAlive)) {
                    warden.clearAnger(living);
                    if (warden.getTarget() == living) {
                        warden.setTarget(null);
                        warden.setAggressive(false);
                        warden.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
                        warden.getBrain().eraseMemory(MemoryModuleType.ROAR_TARGET);
                        warden.getBrain().eraseMemory(MemoryModuleType.DISTURBANCE_LOCATION);
                    }
                }
            }

            // Umbral (#8) Obfuscation Aggro Amnesia (Void-Blind Mine, Smoke Veil Shockwave, Umbral Shroud Cloaking, Black Rain):
            // Keeps wiped mobs from immediately re-acquiring nearby players on the next AI tick so they truly lose target & wander aimlessly,
            // while NEVER clearing aggro off an active Phantom Decoy construct!
            if (fastTag.getLong(TAG_UMBRAL_OBFUSCATED_UNTIL).orElse(0L) > now && living instanceof Mob obfMob) {
                boolean targetingDecoy = obfMob.getTarget() instanceof SpellEidolonEntity eid
                        && eid.getArchetype() == SpellEidolonEntity.TriadArchetype.DECOY;
                if (!targetingDecoy) {
                    if (obfMob.getTarget() != null || obfMob.getLastHurtByMob() != null) {
                        LivingEntity prevTgt = obfMob.getTarget();
                        obfMob.setTarget(null);
                        obfMob.setLastHurtByMob(null);
                        obfMob.setAggressive(false);
                        obfMob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
                        obfMob.getBrain().eraseMemory(MemoryModuleType.ANGRY_AT);
                        obfMob.getBrain().eraseMemory(MemoryModuleType.ROAR_TARGET);
                        if (obfMob instanceof NeutralMob neutral) {
                            neutral.stopBeingAngry();
                            neutral.setPersistentAngerTarget(null);
                        }
                        if (obfMob instanceof Warden warden && prevTgt != null) {
                            warden.clearAnger(prevTgt);
                        }
                    }
                    if (now % 20L == 0L && obfMob instanceof PathfinderMob pf && pf.getNavigation().isDone()) {
                        double ang = level.random.nextDouble() * Math.PI * 2.0D;
                        double dist = 2.8D + level.random.nextDouble() * 4.0D;
                        pf.getNavigation().moveTo(
                                obfMob.getX() + Math.cos(ang) * dist,
                                obfMob.getY(),
                                obfMob.getZ() + Math.sin(ang) * dist,
                                0.80D
                        );
                    }
                }
            }

            // Undead (#9) Necrotic Shroud — Every-Tick Undead Friendship (Section 6.10):
            // Keeps unprovoked vanilla Undead mobs friendly every single tick so skeletons/phantoms never fire a stray shot!
            if (fastTag.getLong(TAG_UNDEAD_SHROUD_UNTIL).orElse(0L) > now) {
                for (Mob mob : level.getEntitiesOfClass(Mob.class, living.getBoundingBox().inflate(20.0D), LivingEntity::isAlive)) {
                    if (!mob.getType().is(EntityTypeTags.UNDEAD)) continue;
                    if (mob.getLastHurtByMob() == living || living.getLastHurtMob() == mob) continue;
                    if (mob.getTarget() == living || (mob instanceof NeutralMob neutral && neutral.isAngryAt(living, level))) {
                        if (mob instanceof NeutralMob neutral) {
                            neutral.stopBeingAngry();
                            neutral.setPersistentAngerTarget(null);
                        }
                        mob.setTarget(null);
                        mob.setAggressive(false);
                        mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
                        mob.getBrain().eraseMemory(MemoryModuleType.ANGRY_AT);
                    }
                }
            }

            // Undead (#9) Screaming Skull Swarm — Every-Tick Terror Flee Facing (Section 6.10):
            // Smoothly keeps panicked mobs & PvP players facing & fleeing away from the fear origin without 4-tick turn-back jitter!
            if (fastTag.getLong(TAG_FEARED_UNTIL).orElse(0L) > now) {
                double fx = fastTag.getDouble(TAG_FEAR_X).orElse(living.getX());
                double fz = fastTag.getDouble(TAG_FEAR_Z).orElse(living.getZ());
                Vec3 fleeDir = new Vec3(living.getX() - fx, 0.0D, living.getZ() - fz);
                Vec3 unitFlee = fleeDir.lengthSqr() > 1.0E-4D ? fleeDir.normalize() : new Vec3(1.0D, 0.0D, 0.0D);
                float fleeYaw = (float) (Math.atan2(unitFlee.z, unitFlee.x) * (180.0D / Math.PI)) - 90.0F;
                if (living instanceof Mob fastFearMob) {
                    fastFearMob.setTarget(null);
                    fastFearMob.setAggressive(false);
                    fastFearMob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
                    fastFearMob.setYRot(fleeYaw);
                    fastFearMob.yHeadRot = fleeYaw;
                    fastFearMob.yBodyRot = fleeYaw;
                } else if (living instanceof Player fastFearPlayer && !fastFearPlayer.isCreative() && !fastFearPlayer.isSpectator()) {
                    fastFearPlayer.setYRot(fleeYaw);
                    fastFearPlayer.yHeadRot = fleeYaw;
                    fastFearPlayer.yBodyRot = fleeYaw;
                }
            }

            // Taiga (#19) Winter Solstice Shroud — Every-Tick Instant Fire Snuff & Powder-Snow Immunity (Section 6.20):
            if (fastTag.getLong(TAG_TAIGA_SHROUD_UNTIL).orElse(0L) > now) {
                fastTag.remove(TAG_UNQUENCHABLE_FIRE_UNTIL);
                if (living.isOnFire()) {
                    living.clearFire();
                }
                living.setTicksFrozen(0);
                living.isInPowderSnow = false;
            }

            // Taiga (#19) Sticky Freezing Sap Ground-Pin (Hardened Frost-Resin Spike 2nd target & Frosted Conifer Briar Trap):
            if (fastTag.getLong(TAG_TAIGA_SAP_PIN_UNTIL).orElse(0L) > now) {
                Vec3 v = living.getDeltaMovement();
                living.setDeltaMovement(0.0D, Math.min(0.0D, v.y), 0.0D);
                living.setSprinting(false);
                if (living instanceof Mob pinnedMob) {
                    pinnedMob.getNavigation().stop();
                }
                if (living.canFreeze()) {
                    living.setTicksFrozen(Math.max(living.getTicksFrozen(), living.getTicksRequiredToFreeze() + 10));
                }
            }

            // Taiga (#19) Petrifying Frost-Sap Hex — Every-Tick Anti-Sprint Lock (Section 6.20):
            if (SpellCombatReactionEngine.hasActiveMutatedHexOnEntity(living, now, EssenceType.TAIGA)) {
                if (living.isSprinting()) {
                    living.setSprinting(false);
                }
            }

            // Oasis (#20) Dehydrating Sunstroke Hex — Sprint / Jump Exertion Oasis Damage (Section 6.21):
            if (SpellCombatReactionEngine.hasActiveMutatedHexOnEntity(living, now, EssenceType.OASIS)) {
                boolean sprintingOrJumping = living.isSprinting() || (!living.onGround() && living.getDeltaMovement().y > 0.14D);
                if (sprintingOrJumping && now >= fastTag.getLong(TAG_OASIS_SUNSTROKE_NEXT_JOLT).orElse(0L)) {
                    fastTag.putLong(TAG_OASIS_SUNSTROKE_NEXT_JOLT, now + 12L);
                    int hexTier = Math.clamp(fastTag.getInt("SpellHexTier").orElse(1), 1, 10);
                    float mult = SpellCombatReactionEngine.getHexStackMultiplier(living);
                    SpellCombatReactionEngine.hurtWithOasisMateriaAdvantage(
                            level, living, null, (2.2F + hexTier * 0.55F) * mult, false, true
                    );
                    if (living instanceof net.minecraft.world.entity.player.Player sunPlayer) {
                        sunPlayer.causeFoodExhaustion(1.2F * mult);
                    }
                    level.sendParticles(
                            new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
                            living.getX(), living.getY(0.75D), living.getZ(), 6, 0.28D, 0.30D, 0.28D, 0.02D
                    );
                }
            }

            // Vitae (#21) Cellular Overdrive Shroud — Every-Tick +20% Sprint Speed, -50% Food Exhaustion & 2x Natural Health Regen (Section 6.22):
            if (fastTag.getLong(TAG_VITAE_SHROUD_UNTIL).orElse(0L) > now) {
                if (living.isSprinting()) {
                    SpellCombatReactionEngine.applyTimedMovementSpeedBoost(living, level, 0.20D, 6L);
                }
                if (living instanceof net.minecraft.world.entity.player.Player vitaePlayer && !vitaePlayer.isCreative()) {
                    var food = vitaePlayer.getFoodData();
                    float curSat = food.getSaturationLevel();
                    int curFood = food.getFoodLevel();
                    if (fastTag.contains("SpellVitaePrevSat")) {
                        float prevSat = fastTag.getFloat("SpellVitaePrevSat").orElse(curSat);
                        int prevFood = fastTag.getInt("SpellVitaePrevFood").orElse(curFood);
                        // Refund exact 50% of any saturation or food shank drained by exhaustion!
                        if (curSat < prevSat && curFood == prevFood) {
                            float restoredSat = Math.min((float) curFood, curSat + (prevSat - curSat) * 0.50F);
                            food.setSaturation(restoredSat);
                            curSat = restoredSat;
                        } else if (curFood < prevFood && prevFood - curFood == 1) {
                            boolean refundFood = !fastTag.getBoolean("SpellVitaeFoodHalfToggle").orElse(false);
                            fastTag.putBoolean("SpellVitaeFoodHalfToggle", refundFood);
                            if (refundFood) {
                                curFood = Math.min(20, curFood + 1);
                                food.setFoodLevel(curFood);
                            }
                        }
                    }
                    fastTag.putFloat("SpellVitaePrevSat", curSat);
                    fastTag.putInt("SpellVitaePrevFood", curFood);

                    // Double (2.0x) natural food-based health regeneration rate!
                    if (vitaePlayer.getHealth() < vitaePlayer.getMaxHealth()) {
                        boolean fastSatRegen = curFood >= 20 && curSat > 0.0F && (now % 10L == 0L);
                        boolean stdFoodRegen = curFood >= 18 && curFood < 20 && (now % 80L == 0L);
                        if (fastSatRegen || stdFoodRegen) {
                            SpellCombatReactionEngine.notifyMagicalHeal(vitaePlayer, 1.0F);
                            vitaePlayer.heal(1.0F);
                        }
                    }
                } else if (now % 40L == 0L && living.getHealth() < living.getMaxHealth()) {
                    SpellCombatReactionEngine.notifyMagicalHeal(living, 1.0F);
                    living.heal(1.0F);
                }
            } else if (fastTag.contains("SpellVitaePrevSat")) {
                fastTag.remove("SpellVitaePrevSat");
                fastTag.remove("SpellVitaePrevFood");
                fastTag.remove("SpellVitaeFoodHalfToggle");
            }

            // Vitae (#21) Hyper-Metabolic Arrhythmia Hex — Every-Tick Regen Lock & Attack-Attempt Self-Recoil (Section 6.22):
            if (SpellCombatReactionEngine.hasActiveMutatedHexOnEntity(living, now, EssenceType.VITAE)) {
                if (living.hasEffect(MobEffects.REGENERATION)) {
                    living.removeEffect(MobEffects.REGENERATION);
                }
                if (living.swinging && living.swingTime == 1
                        && now >= fastTag.getLong(TAG_VITAE_ARRHYTHMIA_NEXT_JOLT).orElse(0L)) {
                    fastTag.putLong(TAG_VITAE_ARRHYTHMIA_NEXT_JOLT, now + 14L);
                    int hexTier = Math.clamp(fastTag.getInt("SpellHexTier").orElse(1), 1, 10);
                    float mult = SpellCombatReactionEngine.getHexStackMultiplier(living);
                    SpellCombatReactionEngine.hurtWithVitaeMateriaAdvantage(
                            level, living, null, (2.8F + hexTier * 0.65F) * mult, false, true
                    );
                    level.sendParticles(ParticleTypes.DAMAGE_INDICATOR,
                            living.getX(), living.getY(0.80D), living.getZ(), 4, 0.22D, 0.25D, 0.22D, 0.03D);
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_SPARKLE.get(), 0xFF6B9D, 18, 0.92F, 0.05F),
                            living.getX(), living.getY(0.85D), living.getZ(), 6, 0.28D, 0.30D, 0.28D, 0.03D
                    );
                    level.playSound(null, living.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 0.70F, 1.35F);
                }
            }

            // Blood (#22) Hemorrhage — Extra Bleeding Laceration Damage Whenever Moving or Attacking (Section 6.23):
            if (fastTag.getLong(TAG_BLOOD_HEMORRHAGE_UNTIL).orElse(0L) > now
                    && now >= fastTag.getLong(TAG_BLOOD_HEMORRHAGE_NEXT_TICK).orElse(0L)) {
                Vec3 dv = living.getDeltaMovement();
                boolean moving = dv.horizontalDistanceSqr() > 0.004D || (!living.onGround() && Math.abs(dv.y) > 0.14D);
                boolean swinging = living.swinging && living.swingTime == 1;
                if (moving || swinging) {
                    fastTag.putLong(TAG_BLOOD_HEMORRHAGE_NEXT_TICK, now + 12L);
                    int bTier = Math.clamp(fastTag.getInt("SpellBloodHemorrhageTier").orElse(1), 1, 10);
                    int bAmp = Math.clamp(fastTag.getInt("SpellBloodHemorrhageAmp").orElse(0), 0, 3);
                    float bleedDmg = (1.45F + bTier * 0.35F) * (1.0F + 0.35F * bAmp);
                    SpellCombatReactionEngine.hurtWithBloodMateriaAdvantage(level, living, null, bleedDmg, false, true);
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_BLOOD.get(), 0x8A0303, 18, 0.92F, 0.05F),
                            living.getX(), living.getY(0.65D), living.getZ(), 5, 0.25D, 0.28D, 0.25D, 0.03D
                    );
                }
            }

            // Every-tick Mob Special-Ability Silencing (#3 Silencing Spore Hex, #8 Sensory Void Hex, #10 Null-Zone Mine, #23 Aura, etc.)
            if (fastTag.getLong(TAG_SILENCED_UNTIL).orElse(0L) > now && living instanceof Mob fastSilencedMob) {
                suppressSilencedMobAbilities(level, fastSilencedMob, fastTag, false);
            }

            // Every-tick Void (#10) Spacetime Anchoring Curse velocity-aware anti-teleport lock
            tickSpacetimeAnchorAntiTeleport(level, living, fastTag, now);

            // Every-tick Arid (#11) Sandstorm Veil velocity-aware arrow deflection & water-walking sandstone crust
            if (fastTag.getLong(TAG_ARID_SHROUD_UNTIL).orElse(0L) > now) {
                tickAridSandstormVeil(level, living, now);
            }

            // Every-tick Lightning (#12) Static Shroud: +30% sprint-only speed & natural lightning rod absorption!
            long lightningShroudUntil = fastTag.getLong(TAG_LIGHTNING_SHROUD_UNTIL).orElse(0L);
            if (lightningShroudUntil > now) {
                tickLightningStaticShroud(level, living, now);
            } else if (lightningShroudUntil == now && now > 0L) {
                SpellCombatReactionEngine.clearMovementSpeedBoost(living);
            }
        }

        // 2. Tick active Elemental Shroud Auras, Fear Panic, Unquenchable Fire & Spatial Anchors every 4 ticks
        if (now % 4L != 0L) {
            return;
        }

        for (LivingEntity living : livingEntities) {
            if (!living.isAlive()) continue;
            CompoundTag tag = EntityHelper.getPersistentData(living);

            if (now % 16L == 0L) {
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
            }

            // Air (#1) Slipstream Shield (+20% passive walk speed + 0.8s sprint-charge bowling buildup)
            if (tag.getLong(TAG_AIR_SLIPSTREAM_UNTIL).orElse(0L) > now) {
                tickAirSlipstreamShield(level, living, tag, now);
            } else if (tag.getInt(TAG_AIR_SPRINT_CHARGE).orElse(0) != 0) {
                tag.putInt(TAG_AIR_SPRINT_CHARGE, 0);
            }

            // Water (#2) Oceanic Shroud: instant auto-extinguishing of fire (including unquenchable fire)
            if (tag.getLong(TAG_WATER_SHROUD_UNTIL).orElse(0L) > now) {
                tag.remove(TAG_UNQUENCHABLE_FIRE_UNTIL);
                tag.remove(TAG_SOULFIRE_BURN_UNTIL);
                if (living.isOnFire()) {
                    living.clearFire();
                }
            }

            // Earth (#4) Earth Defensive Attunement: maintain earthen bastion ward state & ambient fault motes
            if (tag.getLong(TAG_EARTH_DEFENSE_UNTIL).orElse(0L) > now && now % 16L == 0L) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.TERRACOTTA.defaultBlockState()),
                        living.getX(), living.getY(0.45D), living.getZ(), 3, 0.32D, 0.25D, 0.32D, 0.02D);
            }

            // Frozen (#5) Glacial Spikes Retaliation: caster is immune to Powder Snow / environmental freeze while clad in glacial spikes!
            if (tag.getLong(TAG_FROZEN_SPIKES_UNTIL).orElse(0L) > now) {
                living.setTicksFrozen(0);
                living.isInPowderSnow = false;
            }

            // Water (#2) Soaked & Waterlogged Drowning Hex: 3.0x environmental / Powder Snow freeze buildup rate!
            if (living.isInPowderSnow && living.canFreeze()
                    && (isEntityWetOrSoaked(living)
                        || SpellCombatReactionEngine.hasActiveMutatedHexOnEntity(living, now, EssenceType.WATER))) {
                living.setTicksFrozen(Math.min(living.getTicksRequiredToFreeze() + 20, living.getTicksFrozen() + 8));
            }

            // Nether (#6) Unquenchable Netherfire: burns continuously even in rain or underwater!
            if (tag.getLong(TAG_UNQUENCHABLE_FIRE_UNTIL).orElse(0L) > now) {
                living.igniteForSeconds(2);
                if (living.isInWaterOrRain()) {
                    level.sendParticles(ParticleTypes.FLAME, living.getX(), living.getY(0.6D), living.getZ(),
                            3, 0.2D, 0.25D, 0.2D, 0.02D);
                }
            }

            // Nature (#3) Sylvan Mantle: bloom flowers/grass underfoot, exact +30% speed near foliage/forests, sunlight regen, wildlife calm
            if (tag.getLong(TAG_NATURE_MANTLE_UNTIL).orElse(0L) > now) {
                if (now % 4L == 0L) {
                    tickNatureSylvanMantle(level, living, now);
                }
            } else {
                AttributeInstance moveAttr = living.getAttribute(Attributes.MOVEMENT_SPEED);
                if (moveAttr != null && moveAttr.hasModifier(MOD_SYLVAN_MANTLE_FOLIAGE_SPEED)) {
                    moveAttr.removeModifier(MOD_SYLVAN_MANTLE_FOLIAGE_SPEED);
                }
                if (tag.contains(TAG_NATURE_MANTLE_LAST_X)) {
                    tag.remove(TAG_NATURE_MANTLE_LAST_X);
                    tag.remove(TAG_NATURE_MANTLE_LAST_Z);
                }
            }

            // Nether (#6) Immolation Shroud: lava buoyancy & melt nearby ice/snow
            if (tag.getLong(TAG_NETHER_SHROUD_UNTIL).orElse(0L) > now) {
                tickNetherImmolationShroud(level, living, now);
            }

            // Radiant (#7) Pacification Shroud: pacify neutral mobs & Endermen (ticks every tick so 64m Enderman eye-contact never aggros!)
            if (tag.getLong(TAG_RADIANT_SHROUD_UNTIL).orElse(0L) > now) {
                tickRadiantPacificationShroud(level, living, now);
            }

            // Radiant (#7) Prismatic Starlight Chains Halo: prevents stealth/invisibility & maintains wall-revealing Glowing for 5s!
            long haloUntil = tag.getLong(TAG_RADIANT_HALO_REVEAL_UNTIL).orElse(0L);
            if (haloUntil > now) {
                living.removeEffect(MobEffects.INVISIBILITY);
                if (tag.getLong(TAG_UMBRAL_SHROUD_UNTIL).orElse(0L) > now) {
                    tag.remove(TAG_UMBRAL_SHROUD_UNTIL);
                }
                if (!living.hasEffect(MobEffects.GLOWING)) {
                    living.addEffect(new MobEffectInstance(MobEffects.GLOWING, (int) Math.min(100L, haloUntil - now), 0, true, false));
                }
                if (now % 10L == 0L) {
                    level.sendParticles(ParticleTypes.END_ROD, living.getX(), living.getY() + living.getBbHeight() + 0.35D, living.getZ(),
                            2, 0.22D, 0.06D, 0.22D, 0.005D);
                }
            }

            // Umbral (#8) Shroud of Silence & Stealth: obscure caster, blind adjacent foes, clear Warden anger & distant aggro
            if (tag.getLong(TAG_UMBRAL_SHROUD_UNTIL).orElse(0L) > now && now % 4L == 0L) {
                tickUmbralStealthShroud(level, living);
            }

            // Undead (#9) Necrotic Shroud: befriend vanilla undead every 4t & drain 1 HP/s from living hostiles within 3m
            if (tag.getLong(TAG_UNDEAD_SHROUD_UNTIL).orElse(0L) > now) {
                tickUndeadNecroticShroud(level, living, now);
            }

            // Undead (#9) Screaming Skull Swarm Fear Panic: force struck mobs & PvP players to turn and flee away from fear origin!
            if (tag.getLong(TAG_FEARED_UNTIL).orElse(0L) > now) {
                double fx = tag.getDouble(TAG_FEAR_X).orElse(living.getX());
                double fz = tag.getDouble(TAG_FEAR_Z).orElse(living.getZ());
                Vec3 fleeDir = new Vec3(living.getX() - fx, 0.0D, living.getZ() - fz);
                if (fleeDir.lengthSqr() < 1.0E-4D) {
                    fleeDir = new Vec3(1.0D, 0.0D, 0.0D);
                }
                Vec3 unitFlee = fleeDir.normalize();
                float fleeYaw = (float) (Math.atan2(unitFlee.z, unitFlee.x) * (180.0D / Math.PI)) - 90.0F;
                if (living instanceof Mob fearedMob) {
                    fearedMob.setTarget(null);
                    fearedMob.setAggressive(false);
                    fearedMob.setYRot(fleeYaw);
                    fearedMob.yHeadRot = fleeYaw;
                    if (fearedMob instanceof PathfinderMob pfMob) {
                        Vec3 dest = pfMob.position().add(unitFlee.scale(8.0D));
                        pfMob.getNavigation().moveTo(dest.x, pfMob.getY(), dest.z, 1.45D);
                    } else {
                        fearedMob.setDeltaMovement(unitFlee.x * 0.36D, fearedMob.getDeltaMovement().y, unitFlee.z * 0.36D);
                        fearedMob.hasImpulse = true;
                    }
                    level.sendParticles(ParticleTypes.SOUL, fearedMob.getX(), fearedMob.getY(0.9D), fearedMob.getZ(),
                            1, 0.15D, 0.15D, 0.15D, 0.01D);
                } else if (living instanceof Player fearedPlayer && !fearedPlayer.isCreative() && !fearedPlayer.isSpectator()) {
                    fearedPlayer.setSprinting(false);
                    fearedPlayer.setYRot(fleeYaw);
                    fearedPlayer.yHeadRot = fleeYaw;
                    fearedPlayer.yBodyRot = fleeYaw;
                    SpellExecutionEngine.applySyncedMotion(
                            fearedPlayer,
                            new Vec3(unitFlee.x * 0.34D, fearedPlayer.getDeltaMovement().y, unitFlee.z * 0.34D)
                    );
                    level.sendParticles(ParticleTypes.SOUL, fearedPlayer.getX(), fearedPlayer.getY(0.9D), fearedPlayer.getZ(),
                            1, 0.15D, 0.15D, 0.15D, 0.01D);
                }
            }

            // Void (#10) Zero-G Levitation Aura: personal weightlessness, high-float lunar jumps, smooth slow-falling glide & cosmic violet particles!
            long voidZeroGUntil = tag.getLong(TAG_VOID_SHROUD_UNTIL).orElse(0L);
            if (voidZeroGUntil > now) {
                living.resetFallDistance();
                var weightlessHolder = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.WEIGHTLESSNESS.get());
                if (!living.hasEffect(weightlessHolder)) {
                    living.addEffect(new MobEffectInstance(weightlessHolder, (int) Math.min(40L, voidZeroGUntil - now), 0, true, false));
                }
                if (!living.onGround() && !living.isShiftKeyDown()) {
                    Vec3 v = living.getDeltaMovement();
                    double cushionedY = v.y < -0.075D ? -0.075D : v.y;
                    if (cushionedY != v.y) {
                        living.setDeltaMovement(v.x, cushionedY, v.z);
                    }
                }
                if (now % 4L == 0L) {
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_VORTEX.get(), 0x41304E, 24, 0.90F, 0.08F),
                            living.getX(), living.getY(0.55D), living.getZ(), 2, 0.35D, 0.45D, 0.35D, 0.015D
                    );
                    level.sendParticles(ParticleTypes.PORTAL,
                            living.getX(), living.getY(0.65D), living.getZ(), 3, 0.32D, 0.45D, 0.32D, 0.08D);
                }
            }

            // Void (#10) Spatial Destabilization Strike: random spatial displacement every 40 ticks (2.0s) for 10s,
            // directly reusing the MateriaToxicityEffect Void displacement formula (±8m XZ, ±8m Y, + Nausea disorientation)!
            if (tag.getLong(TAG_VOID_DESTABILIZED_UNTIL).orElse(0L) > now
                    && !SpellCombatReactionEngine.isBlinkAnchored(living, now)
                    && !SpellCombatReactionEngine.isBossEntity(level, living)
                    && now % 40L == 0L) {
                Vec3 beforeWarp = living.position();
                double d0 = living.getX() + (level.random.nextDouble() - 0.5D) * 16.0D;
                double d1 = living.getY() + (double) (level.random.nextInt(16) - 8);
                double d2 = living.getZ() + (level.random.nextDouble() - 0.5D) * 16.0D;
                if (living.randomTeleport(d0, d1, d2, true)) {
                    living.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 60, 0));
                    ddraig.net.entropica.spell.vfx.SpellWorldVfxManager.broadcastBlinkRift(
                            level, beforeWarp, living.position(), EssenceType.VOID, 2
                    );
                    level.sendParticles(ParticleTypes.REVERSE_PORTAL, living.getX(), living.getY(0.7D), living.getZ(),
                            14, 0.3D, 0.4D, 0.3D, 0.08D);
                    level.playSound(null, living.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.75F, 0.85F);
                }
            }

            // Pinned / Sticky No-Jump Clamp (#14 Storm Downburst, #24 Amber Resin & Stasis Hex)
            if (tag.getLong(TAG_NO_JUMP_UNTIL).orElse(0L) > now) {
                Vec3 v = living.getDeltaMovement();
                if (v.y > 0.04D) {
                    living.setDeltaMovement(v.x * 0.5D, 0.0D, v.z * 0.5D);
                    living.hasImpulse = true;
                }
            }

            // Magma (#13) Igneous Armor Mantle: +4 Armor, +50% KB Res, -10% Speed & 4m heat aura melting snow/ice & vaporizing water!
            if (tag.getLong(TAG_MAGMA_MANTLE_UNTIL).orElse(0L) > now) {
                tickMagmaIgneousMantle(level, living, now);
            }

            // Storm (#14) Squall-Rider Shroud: barrier sync, rain/wind particles & ground slipstream speed!
            if (tag.getLong(TAG_STORM_SHROUD_UNTIL).orElse(0L) > now) {
                boolean stormy = level.isRaining() || level.isThundering();
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(
                        living, level, 0.0D, 0.0D, 0.0D, stormy ? 0.40D : 0.20D, 16L
                );
                if (now % 16L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                }
                if (now % 8L == 0L) {
                    level.sendParticles(ParticleTypes.SPLASH, living.getX(), living.getY(0.6D), living.getZ(),
                            3, 0.35D, 0.25D, 0.35D, 0.04D);
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_MIST.get(), 0x429BA3, 18, 0.85F, 0.08F),
                            living.getX(), living.getY(0.5D), living.getZ(), 2, 0.35D, 0.25D, 0.35D, 0.02D
                    );
                }
            }

            // Glacial (#15) Permafrost Cryo-Shroud & Taiga (#19) Frost Walker / Cold Immunity
            boolean glacialShroud = tag.getLong(TAG_GLACIAL_SHROUD_UNTIL).orElse(0L) > now;
            boolean taigaFrostWalk = tag.getLong(TAG_TAIGA_FROST_WALKER_UNTIL).orElse(0L) > now;
            if (glacialShroud || taigaFrostWalk) {
                living.setTicksFrozen(0);
                living.isInPowderSnow = false;
                BlockPos feetPos = living.blockPosition();
                BlockPos below = feetPos.below();
                boolean permafrostIce = glacialShroud && tag.getBoolean("SpellGlacialShroudPermafrost").orElse(false);
                var walkIce = permafrostIce ? Blocks.BLUE_ICE.defaultBlockState() : Blocks.FROSTED_ICE.defaultBlockState();
                for (BlockPos p : BlockPos.betweenClosed(below.offset(-2, 0, -2), below.offset(2, 0, 2))) {
                    if (p.distSqr(below) > 6.5D) continue;
                    if (level.getBlockState(p).is(Blocks.WATER) && level.getBlockState(p.above()).isAir()) {
                        level.setBlockAndUpdate(p, walkIce);
                    } else if (glacialShroud && level.getBlockState(p.above()).getBlock() instanceof net.minecraft.world.level.block.BaseFireBlock) {
                        level.removeBlock(p.above(), false);
                    }
                }
                if (glacialShroud) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                    if (now % 8L == 0L) {
                        level.sendParticles(
                                TimedTintableParticleOption.linear(ModParticles.TINTABLE_MIST.get(), 0x98DCF2, 18, 0.90F, 0.08F),
                                living.getX(), living.getY(0.55D), living.getZ(), 2, 0.35D, 0.30D, 0.35D, 0.015D
                        );
                        level.sendParticles(ParticleTypes.SNOWFLAKE, living.getX(), living.getY(0.75D), living.getZ(),
                                2, 0.35D, 0.35D, 0.35D, 0.015D);
                    }
                }
            }
            if (tag.getLong(TAG_TAIGA_COLD_IMMUNE_UNTIL).orElse(0L) > now) {
                living.setTicksFrozen(0);
                living.isInPowderSnow = false;
            }

            // Glacial (#15) Cryo-Cocoon Mending: 2s (40t) invincible ice shell with rapid regeneration!
            if (tag.getLong(TAG_CRYO_COCOON_UNTIL).orElse(0L) > now) {
                boolean hostileUndead = living.getType().is(net.minecraft.tags.EntityTypeTags.UNDEAD)
                        && !(living instanceof Player)
                        && !(living instanceof ddraig.net.entropica.entity.SpellEidolonEntity);
                if (hostileUndead) {
                    tag.remove(TAG_CRYO_COCOON_UNTIL);
                    tag.remove("SpellCryoCocoonTier");
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                } else {
                    if (now > tag.getLong(TAG_UNQUENCHABLE_FIRE_UNTIL).orElse(0L)) {
                        living.clearFire();
                    }
                    living.setTicksFrozen(0);
                    int cTier = Math.clamp(tag.getInt("SpellCryoCocoonTier").orElse(1), 1, 10);
                    float pulseHeal = 1.5F + cTier * 0.45F;
                    SpellCombatReactionEngine.notifyMagicalHeal(living, pulseHeal);
                    living.heal(pulseHeal);
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_CRYSTAL.get(), 0x98DCF2, 18, 0.95F, 0.06F),
                            living.getX(), living.getY(0.85D), living.getZ(), 4, 0.40D, 0.50D, 0.40D, 0.02D
                    );
                    level.sendParticles(ParticleTypes.SNOWFLAKE, living.getX(), living.getY(0.85D), living.getZ(),
                            5, 0.42D, 0.52D, 0.42D, 0.02D);
                }
            } else if (tag.contains(TAG_CRYO_COCOON_UNTIL)) {
                tag.remove(TAG_CRYO_COCOON_UNTIL);
                tag.remove("SpellCryoCocoonTier");
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
            }

            // True Sustained AI Pacification (#20 Oasis Blessing Touch / Greening Mist / Mirage Decoy, #18 Spore Decoy)
            if (tag.getLong(TAG_PACIFIED_UNTIL).orElse(0L) > now) {
                living.setLastHurtByMob(null);
                if (living instanceof Mob mob) {
                    mob.setTarget(null);
                    mob.setAggressive(false);
                }
                if (living instanceof NeutralMob neutral) {
                    neutral.stopBeingAngry();
                }
            }

            // Mob Special-Ability & Social Alert Silencing (#3 Silencing Spore Hex, #8 Umbral Sensory Void Hex, #10 Null-Zone Mine, #23 Aura, etc.)
            if (tag.getLong(TAG_SILENCED_UNTIL).orElse(0L) > now && living instanceof Mob silencedMob) {
                suppressSilencedMobAbilities(level, silencedMob, tag, true);
            }

            // Acoustic Zero-Vibration Stealth (#17 Dust Chalk-Step & #23 Aura Pranic Slipstream)
            if (tag.getLong(TAG_SILENT_VIBRATION_UNTIL).orElse(0L) > now) {
                for (Warden warden : level.getEntitiesOfClass(Warden.class, living.getBoundingBox().inflate(18.0D))) {
                    warden.clearAnger(living);
                    if (warden.getTarget() == living && warden.distanceToSqr(living) > 9.0D) {
                        warden.setTarget(null);
                    }
                }
            }

            // Overgrowth (#16) Earth-Root Bastion: standing still 2s grants +8 Armor, +85% KB resistance & 1 HP/s regen until moving
            if (tag.getLong(TAG_OVERGROWTH_BASTION_UNTIL).orElse(0L) > now) {
                tickOvergrowthEarthRootBastion(level, living, tag, now);
            } else if (tag.contains(TAG_OVERGROWTH_STILL_TICKS)) {
                if (tag.getInt(TAG_OVERGROWTH_STILL_TICKS).orElse(0) >= 40) {
                    SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 0.0D, 0.0D, 0.0D, 0.0D, 1L);
                }
                tag.remove(TAG_OVERGROWTH_STILL_TICKS);
                tag.remove(TAG_OVERGROWTH_LAST_X);
                tag.remove(TAG_OVERGROWTH_LAST_Z);
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
            }

            // Overgrowth (#16) Photosynthesis Mending: regenerative sap healing that DOUBLES (2.0x) under direct clear sunlight!
            if (tag.getLong(TAG_OVERGROWTH_PHOTOSYNTHESIS_UNTIL).orElse(0L) > now) {
                if (!ddraig.net.entropica.spell.mutation.element.OvergrowthSpellMutationHandler.canApplyPhotosynthesisToTarget(null, living)) {
                    tag.remove(TAG_OVERGROWTH_PHOTOSYNTHESIS_UNTIL);
                    tag.remove("SpellPhotosynthesisTier");
                } else if (now % 20L == 0L) {
                    int pTier = Math.clamp(tag.getInt("SpellPhotosynthesisTier").orElse(1), 1, 10);
                    boolean inDirectSun = ddraig.net.entropica.spell.mutation.element.OvergrowthSpellMutationHandler
                            .isInDirectClearSunlight(level, living.blockPosition().above());
                    float sapHeal = (1.0F + pTier * 0.25F) * (inDirectSun ? 2.0F : 1.0F);
                    SpellCombatReactionEngine.notifyMagicalHeal(living, sapHeal);
                    living.heal(sapHeal);
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_LEAF.get(), inDirectSun ? 0xFFD83D : 0x1A5923, 22, 0.95F, 0.06F),
                            living.getX(), living.getY(0.85D), living.getZ(), inDirectSun ? 6 : 3, 0.32D, 0.40D, 0.32D, 0.02D
                    );
                }
            } else if (tag.contains(TAG_OVERGROWTH_PHOTOSYNTHESIS_UNTIL)) {
                tag.remove(TAG_OVERGROWTH_PHOTOSYNTHESIS_UNTIL);
                tag.remove("SpellPhotosynthesisTier");
            }

            // Overgrowth (#16) Strangling Phyto-Bramble Hex: continuously sprouts grasping brambles beneath feet when moving!
            if (SpellCombatReactionEngine.hasActiveMutatedHexOnEntity(living, now, EssenceType.OVERGROWTH)) {
                double hx = tag.getDouble("SpellOvergrowthHexLastX").orElse(living.getX());
                double hz = tag.getDouble("SpellOvergrowthHexLastZ").orElse(living.getZ());
                double hMovedSq = (living.getX() - hx) * (living.getX() - hx) + (living.getZ() - hz) * (living.getZ() - hz);
                tag.putDouble("SpellOvergrowthHexLastX", living.getX());
                tag.putDouble("SpellOvergrowthHexLastZ", living.getZ());
                if (hMovedSq > 0.012D && now >= tag.getLong("SpellOvergrowthHexBrambleNextTick").orElse(0L)) {
                    tag.putLong("SpellOvergrowthHexBrambleNextTick", now + 12L);
                    int hTier = Math.clamp(tag.getInt("SpellHexTier").orElse(1), 1, 10);
                    float hMult = SpellCombatReactionEngine.getHexStackMultiplier(living);
                    SpellCombatReactionEngine.applyTimedMovementSpeedSap(living, level, 0.35D, 24L);
                    SpellCombatReactionEngine.hurtWithOvergrowthMateriaAdvantage(
                            level, living, null, (1.15F + hTier * 0.35F) * hMult, false, true
                    );
                    BlockPos foot = living.blockPosition().immutable();
                    if (level.getBlockState(foot).isAir()
                            && level.getBlockState(foot.below()).isSolidRender()
                            && !SpellExecutionEngine.isProtectedBlockOrContainer(level, foot.below(), level.getBlockState(foot.below()))) {
                        level.setBlockAndUpdate(foot, Blocks.MOSS_CARPET.defaultBlockState());
                        registerZone(level, new ActiveSpellZone(
                                null, Vec3.atCenterOf(foot), 1.0D, 60, now, null, null, EssenceType.OVERGROWTH, 1.0F,
                                (srv, z, el) -> {
                                    if (el < z.maxDurationTicks) return true;
                                    if (srv.getBlockState(foot).is(Blocks.MOSS_CARPET)) {
                                        srv.removeBlock(foot, false);
                                    }
                                    return false;
                                }
                        ));
                    }
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_LEAF.get(), 0x1A5923, 20, 0.95F, 0.06F),
                            living.getX(), living.getY() + 0.15D, living.getZ(), 5, 0.25D, 0.15D, 0.25D, 0.02D
                    );
                    level.playSound(null, foot, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.PLAYERS, 0.45F, 0.92F);
                }
            } else if (tag.contains("SpellOvergrowthHexLastX")) {
                tag.remove("SpellOvergrowthHexLastX");
                tag.remove("SpellOvergrowthHexLastZ");
            }

            // Dust (#17) Obscuring Chalk Veil: extinguish fire, deflect arrows, cut mob detection 60%, snuff torches in 3m
            if (tag.getLong(TAG_DUST_VEIL_UNTIL).orElse(0L) > now) {
                tickDustChalkVeil(level, living, now);
            }

            // Spore (#18) Mycelial Spore-Cloud Mantle: Poison/Nausea immunity, exact +30% speed on Mycelium, mushroom trail & 3D mantle sync
            if (tag.getLong(TAG_SPORE_MANTLE_UNTIL).orElse(0L) > now) {
                tickSporeCloudMantle(level, living, tag, now);
            } else if (tag.getLong(TAG_SPORE_CARAPACE_UNTIL).orElse(0L) > now && now % 4L == 0L) {
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
            }

            // Taiga (#19) Winter Solstice Shroud: snuff fire, 3D blizzard shroud sync & regenerate on snow/ice/taiga/cold biomes
            if (tag.getLong(TAG_TAIGA_SHROUD_UNTIL).orElse(0L) > now) {
                living.clearFire();
                living.setTicksFrozen(0);
                living.isInPowderSnow = false;
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                if (now % 8L == 0L) {
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_LEAF.get(), 0x1A5923, 22, 0.85F, 0.06F),
                            living.getX(), living.getY(0.60D), living.getZ(), 2, 0.38D, 0.35D, 0.38D, 0.02D
                    );
                    level.sendParticles(ParticleTypes.SNOWFLAKE,
                            living.getX(), living.getY(0.75D), living.getZ(), 2, 0.38D, 0.35D, 0.38D, 0.015D);
                }
                if (now % 20L == 0L) {
                    BlockPos feet = living.blockPosition();
                    BlockState under = level.getBlockState(feet.below());
                    BlockState atFeet = level.getBlockState(feet);
                    boolean coldSurface = under.is(Blocks.SNOW_BLOCK)
                            || under.is(Blocks.POWDER_SNOW)
                            || under.is(Blocks.PODZOL)
                            || under.is(net.minecraft.tags.BlockTags.ICE)
                            || atFeet.is(Blocks.SNOW)
                            || atFeet.is(Blocks.POWDER_SNOW)
                            || level.getBiome(feet).value().getBaseTemperature() < 0.35F;
                    if (coldSurface && living.getHealth() < living.getMaxHealth()) {
                        int shroudTier = Math.clamp(tag.getInt("SpellTaigaShroudTier").orElse(1), 1, 10);
                        float healAmt = 1.0F + shroudTier * 0.25F;
                        SpellCombatReactionEngine.notifyMagicalHeal(living, healAmt);
                        living.heal(healAmt);
                    }
                }
            }

            // Oasis (#20) Succulent Thorn Carapace: 3D cactus-flesh & thorn ward sync + desert pollen motes
            if (tag.getLong(TAG_OASIS_CARAPACE_UNTIL).orElse(0L) > now) {
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                if (now % 8L == 0L) {
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_LEAF.get(), 0x1A5923, 22, 0.85F, 0.05F),
                            living.getX(), living.getY(0.60D), living.getZ(), 2, 0.36D, 0.32D, 0.36D, 0.015D
                    );
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_SPORE.get(), 0xC2B28F, 22, 0.82F, 0.05F),
                            living.getX(), living.getY(0.75D), living.getZ(), 2, 0.36D, 0.32D, 0.36D, 0.015D
                    );
                }
            }

            // Vitae (#21) Cellular Overdrive Shroud: 3D crackling #FF6B9D biological ward sync & rose cellular particles
            if (tag.getLong(TAG_VITAE_SHROUD_UNTIL).orElse(0L) > now) {
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                if (now % 8L == 0L) {
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_SPARKLE.get(), 0xFF6B9D, 20, 0.88F, 0.05F),
                            living.getX(), living.getY(0.65D), living.getZ(), 3, 0.36D, 0.36D, 0.36D, 0.02D
                    );
                    level.sendParticles(ParticleTypes.HEART,
                            living.getX(), living.getY(0.95D), living.getZ(), 1, 0.32D, 0.28D, 0.32D, 0.01D);
                }
            }

            // Blood (#22) Coagulated Crimson Carapace: +6 Armor, +2 Toughness, 3D hardened blood shell & slow saturation drain!
            if (tag.getLong(TAG_BLOOD_CARAPACE_UNTIL).orElse(0L) > now) {
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 6.0D, 2.0D, 0.0D, 0.0D, 24L);
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                if (now % 8L == 0L) {
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_BLOOD.get(), 0x8A0303, 20, 0.88F, 0.05F),
                            living.getX(), living.getY(0.65D), living.getZ(), 2, 0.34D, 0.34D, 0.34D, 0.015D
                    );
                }
                if (now % 80L == 0L && living instanceof net.minecraft.world.entity.player.Player player && !player.isCreative()) {
                    player.causeFoodExhaustion(2.0F);
                }
            }

            // Aura (#23) Chakra Respiration Shroud: -20% Materia fuel cost, 100% drowning/suffocation immunity & passive saturation every 4s!
            if (tag.getLong(TAG_AURA_SHROUD_UNTIL).orElse(0L) > now) {
                if (living.getAirSupply() < living.getMaxAirSupply()) {
                    living.setAirSupply(living.getMaxAirSupply());
                }
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                if (now % 12L == 0L) {
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_MIST.get(), 0xFF6B9D, 22, 0.88F, 0.05F),
                            living.getX(), living.getY(0.75D), living.getZ(), 2, 0.36D, 0.35D, 0.36D, 0.01D
                    );
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_WISP.get(), 0xA88654, 22, 0.85F, 0.04F),
                            living.getX(), living.getY(0.95D), living.getZ(), 2, 0.36D, 0.35D, 0.36D, 0.01D
                    );
                }
                if (now % 80L == 0L && living instanceof net.minecraft.world.entity.player.Player player) {
                    var food = player.getFoodData();
                    if (food.needsFood()) {
                        food.eat(1, 0.65F);
                    } else {
                        food.setSaturation(Math.min(20.0F, food.getSaturationLevel() + 1.5F));
                    }
                }
            }

            // Amber (#24) & Aegis (#34) Bastion Mantles: prevent equipped armor durability from taking wear while active!
            boolean amberMantleActive = tag.getLong(TAG_AMBER_MANTLE_UNTIL).orElse(0L) > now;
            if (amberMantleActive) {
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                for (net.minecraft.world.entity.EquipmentSlot eq : new net.minecraft.world.entity.EquipmentSlot[]{
                        net.minecraft.world.entity.EquipmentSlot.HEAD,
                        net.minecraft.world.entity.EquipmentSlot.CHEST,
                        net.minecraft.world.entity.EquipmentSlot.LEGS,
                        net.minecraft.world.entity.EquipmentSlot.FEET}) {
                    net.minecraft.world.item.ItemStack piece = living.getItemBySlot(eq);
                    String snapKey = "SpellAmberArmorSnap_" + eq.getName();
                    if (!piece.isEmpty() && piece.isDamageableItem()) {
                        int curDmg = piece.getDamageValue();
                        int savedDmg = tag.contains(snapKey) ? tag.getInt(snapKey).orElse(curDmg) : curDmg;
                        if (curDmg > savedDmg) {
                            piece.setDamageValue(savedDmg);
                        } else {
                            tag.putInt(snapKey, curDmg);
                        }
                    } else {
                        tag.remove(snapKey);
                    }
                }
                if (now % 12L == 0L) {
                    level.sendParticles(ParticleTypes.DRIPPING_HONEY,
                            living.getX(), living.getY(0.75D), living.getZ(), 1, 0.34D, 0.35D, 0.34D, 0.0D);
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_CRYSTAL.get(), 0xFF6B9D, 20, 0.88F, 0.04F),
                            living.getX(), living.getY(0.90D), living.getZ(), 2, 0.36D, 0.35D, 0.36D, 0.01D
                    );
                }
            } else if (tag.getLong(TAG_AEGIS_MANTLE_UNTIL).orElse(0L) > now) {
                living.removeEffect(MobEffects.BLINDNESS);
                living.removeEffect(MobEffects.DARKNESS);
                if (now % 10L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                }
                if (now % 20L == 0L) {
                    for (net.minecraft.world.entity.EquipmentSlot eq : new net.minecraft.world.entity.EquipmentSlot[]{
                            net.minecraft.world.entity.EquipmentSlot.HEAD,
                            net.minecraft.world.entity.EquipmentSlot.CHEST,
                            net.minecraft.world.entity.EquipmentSlot.LEGS,
                            net.minecraft.world.entity.EquipmentSlot.FEET}) {
                        net.minecraft.world.item.ItemStack piece = living.getItemBySlot(eq);
                        if (!piece.isEmpty() && piece.isDamaged()) {
                            piece.setDamageValue(Math.max(0, piece.getDamageValue() - 1));
                        }
                    }
                }
            }

            // Eclipse (#25) Unquenchable Coronal Burn, 2m Myopia Aggro Clamp & Solar Corona Bastion
            if (tag.getLong(TAG_ECLIPSE_CORONA_BURN_UNTIL).orElse(0L) > now) {
                living.igniteForSeconds(2);
                if (now % 20L == 0L) {
                    SpellCombatReactionEngine.hurtWithEclipseMateriaAdvantage(level, living, null, 1.50F, false, true);
                }
                if (now % 12L == 0L) {
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_EMBER.get(), 0xFFEA78, 18, 0.90F, 0.04F),
                            living.getX(), living.getY(0.75D), living.getZ(), 2, 0.22D, 0.28D, 0.22D, 0.02D
                    );
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_MIST.get(), 0x211A21, 18, 0.88F, 0.05F),
                            living.getX(), living.getY(0.75D), living.getZ(), 2, 0.22D, 0.28D, 0.22D, 0.01D
                    );
                }
            }
            if (living instanceof Mob myopiaMob && tag.getLong(TAG_ECLIPSE_MYOPIA_UNTIL).orElse(0L) > now) {
                LivingEntity curTarget = myopiaMob.getTarget();
                if (curTarget != null && myopiaMob.distanceToSqr(curTarget) > 4.0D) {
                    myopiaMob.setTarget(null);
                    myopiaMob.getNavigation().stop();
                }
            }
            if (tag.getLong(TAG_ECLIPSE_BASTION_UNTIL).orElse(0L) > now) {
                living.removeEffect(MobEffects.BLINDNESS);
                living.removeEffect(MobEffects.DARKNESS);
                if (now % 16L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_EMBER.get(), 0xFFEA78, 18, 0.88F, 0.04F),
                            living.getX(), living.getY(0.85D), living.getZ(), 2, 0.35D, 0.40D, 0.35D, 0.02D
                    );
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_MIST.get(), 0x211A21, 18, 0.85F, 0.04F),
                            living.getX(), living.getY(0.85D), living.getZ(), 2, 0.35D, 0.40D, 0.35D, 0.01D
                    );
                }
            }

            // Blight (#26) Cadaverous Briar-Carapace: Poison & Hunger immunity, undead neutrality unless attacked first, & 3D carapace sync!
            if (tag.getLong(TAG_BLIGHT_CARAPACE_UNTIL).orElse(0L) > now) {
                living.removeEffect(MobEffects.POISON);
                living.removeEffect(MobEffects.HUNGER);
                if (now % 4L == 0L) {
                    for (Mob undead : level.getEntitiesOfClass(Mob.class, living.getBoundingBox().inflate(16.0D),
                            m -> m.isAlive() && m.getType().is(EntityTypeTags.UNDEAD))) {
                        if (undead.getTarget() == living
                                && undead.getLastHurtByMob() != living
                                && living.getLastHurtMob() != undead) {
                            undead.setTarget(null);
                            undead.setAggressive(false);
                            undead.getNavigation().stop();
                        }
                    }
                }
                if (now % 16L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_SPORE.get(), 0x34CC48, 20, 0.88F, 0.04F),
                            living.getX(), living.getY(0.85D), living.getZ(), 2, 0.35D, 0.40D, 0.35D, 0.01D
                    );
                }
            }

            // Astral (#27) Cosmic Starlight Shroud: high-float jump, zero-g glide slow-fall, +30% sprint speed, & cosmic violet/gold sparks
            if (tag.getLong(TAG_ASTRAL_SHROUD_UNTIL).orElse(0L) > now) {
                living.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 25, 1, true, false));
                if (living.isSprinting()) {
                    SpellCombatReactionEngine.applyTimedMovementSpeedBoost(living, level, 0.30D, 25L);
                } else {
                    living.addEffect(new MobEffectInstance(MobEffects.SPEED, 25, 0, true, false));
                }
                if (!living.onGround() && living.getDeltaMovement().y < -0.075D) {
                    Vec3 v = living.getDeltaMovement();
                    living.setDeltaMovement(v.x, -0.075D, v.z);
                    living.resetFallDistance();
                    living.hasImpulse = true;
                }
                if (now % 16L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_SPARKLE.get(), 0x41304E, 18, 0.90F, 0.05F),
                            living.getX(), living.getY(0.85D), living.getZ(), 2, 0.35D, 0.42D, 0.35D, 0.01D
                    );
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_ARC.get(), 0xFFE600, 14, 0.95F, 0.06F),
                            living.getX(), living.getY(0.95D), living.getZ(), 2, 0.32D, 0.40D, 0.32D, 0.02D
                    );
                }
            }

            // Soulfire (#28) Unquenchable Underwater Soul-Burn & Phantasmal Soulfire Shroud
            if (tag.getLong(TAG_SOULFIRE_BURN_UNTIL).orElse(0L) > now) {
                living.igniteForSeconds(2);
                if (living.isInWaterOrRain() && now % 20L == 0L) {
                    SpellCombatReactionEngine.hurtWithPureMateria(level, living, level.damageSources().onFire(), 1.25F);
                }
                if (now % 10L == 0L) {
                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, living.getX(), living.getY(0.7D), living.getZ(), 4, 0.22D, 0.28D, 0.22D, 0.02D);
                }
            }
            if (tag.getLong(TAG_SOULFIRE_SHROUD_UNTIL).orElse(0L) > now) {
                living.clearFire();
                living.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 25, 0, true, false));
                if (living.isInLava()) {
                    living.resetFallDistance();
                    Vec3 v = living.getDeltaMovement();
                    living.setDeltaMovement(v.x * 1.15D, Math.max(v.y, 0.08D), v.z * 1.15D);
                    living.hasImpulse = true;
                }
                BlockPos feetPos = living.blockPosition();
                BlockPos below = feetPos.below();
                if (level.getBlockState(feetPos).is(Blocks.SOUL_SAND) || level.getBlockState(feetPos).is(Blocks.SOUL_SOIL)
                        || level.getBlockState(below).is(Blocks.SOUL_SAND) || level.getBlockState(below).is(Blocks.SOUL_SOIL)) {
                    SpellCombatReactionEngine.applyTimedMovementSpeedBoost(living, level, 0.40D, 25L);
                    living.addEffect(new MobEffectInstance(MobEffects.SPEED, 25, 1, true, false));
                }
                if (now % 16L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_SPARKLE.get(), 0x1DF0E5, 18, 0.90F, 0.05F),
                            living.getX(), living.getY(0.85D), living.getZ(), 2, 0.35D, 0.42D, 0.35D, 0.01D
                    );
                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, living.getX(), living.getY(0.75D), living.getZ(), 2, 0.30D, 0.35D, 0.30D, 0.02D);
                    for (Mob netherMob : level.getEntitiesOfClass(Mob.class, living.getBoundingBox().inflate(16.0D),
                            m -> m.isAlive() && (m instanceof AbstractPiglin || m instanceof Blaze
                                    || m instanceof WitherSkeleton || m instanceof ZombifiedPiglin || m instanceof MagmaCube))) {
                        if (netherMob.getLastHurtByMob() != living) {
                            if (netherMob.getTarget() == living) {
                                netherMob.setTarget(null);
                                netherMob.setAggressive(false);
                            }
                            applyPacified(netherMob, 40);
                        }
                    }
                }
            }

            // Vapor (#29) Mist-Walker Shroud: rain/water invisibility, +30% swim/sprint speed, fire dousing, 40% arrow deflection, 50% aggro range cut
            if (tag.getLong(TAG_VAPOR_MIST_SHROUD_UNTIL).orElse(0L) > now) {
                living.clearFire();
                if (living.isSprinting() || living.isSwimming() || living.isInWater()) {
                    SpellCombatReactionEngine.applyTimedMovementSpeedBoost(living, level, 0.30D, 25L);
                } else {
                    living.addEffect(new MobEffectInstance(MobEffects.SPEED, 25, 0, true, false));
                }
                if (living.isInWaterOrRain()) {
                    living.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 30, 0, true, false));
                    living.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 30, 0, true, false));
                }
                if (now % 12L == 0L) {
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_MIST.get(), 0xE0F7FA, 22, 0.85F, 0.05F),
                            living.getX(), living.getY(0.75D), living.getZ(), 2, 0.40D, 0.40D, 0.40D, 0.01D
                    );
                }
                for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(2.6D))) {
                    if (proj.getOwner() != living && proj instanceof AbstractArrow && level.random.nextFloat() < 0.40F) {
                        Vec3 d = proj.getDeltaMovement().add((level.random.nextDouble() - 0.5D) * 0.65D, 0.22D, (level.random.nextDouble() - 0.5D) * 0.65D);
                        proj.setDeltaMovement(d);
                        proj.hasImpulse = true;
                    }
                }
                if (now % 16L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                    for (Mob mob : level.getEntitiesOfClass(Mob.class, living.getBoundingBox().inflate(16.0D))) {
                        if (mob.getTarget() == living && mob.distanceToSqr(living) > 49.0D) {
                            mob.setTarget(null);
                        }
                    }
                }
            }

            // Null_R (#30) Singularity Orbit & Event Horizon Bastion: disintegrate projectiles, 50% hostile arrow deflection, high-float zero-g, Blind/Darkness immunity, & Level-15 light!
            boolean nullROrbit = tag.getLong(TAG_NULL_R_ORBIT_UNTIL).orElse(0L) > now;
            boolean nullRBastion = tag.getLong(TAG_NULL_R_BASTION_UNTIL).orElse(0L) > now;
            if (nullROrbit || nullRBastion) {
                double pRad = nullRBastion ? 3.2D : 2.6D;
                for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(pRad))) {
                    if (proj.getOwner() == living) continue;
                    if (proj.getOwner() instanceof LivingEntity pOwner && SpellExecutionEngine.isFriendlyAllyForOasis(living, pOwner)) continue;
                    if (nullROrbit) {
                        SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.90F, proj.position());
                        level.sendParticles(ParticleTypes.END_ROD, proj.getX(), proj.getY(), proj.getZ(), 8, 0.15D, 0.15D, 0.15D, 0.05D);
                        proj.discard();
                    } else if (proj instanceof AbstractArrow) {
                        CompoundTag pTag = EntityHelper.getPersistentData(proj);
                        if (!pTag.getBoolean("NullRArrowChecked").orElse(false)) {
                            pTag.putBoolean("NullRArrowChecked", true);
                            if (level.random.nextFloat() < 0.50F) {
                                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.90F, proj.position());
                                level.sendParticles(ParticleTypes.END_ROD, proj.getX(), proj.getY(), proj.getZ(), 10, 0.15D, 0.15D, 0.15D, 0.05D);
                                proj.discard();
                            }
                        }
                    }
                }
                if (nullRBastion) {
                    living.removeEffect(MobEffects.BLINDNESS);
                    living.removeEffect(MobEffects.DARKNESS);
                    living.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 25, 1, true, false));
                    if (!living.onGround() && living.getDeltaMovement().y < -0.075D) {
                        Vec3 v = living.getDeltaMovement();
                        living.setDeltaMovement(v.x, -0.075D, v.z);
                        living.resetFallDistance();
                        living.hasImpulse = true;
                    }
                    if (now % 16L == 0L) {
                        SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                        pulseTemporaryLight(level, living.blockPosition().above(), 15, 22);
                        level.sendParticles(ParticleTypes.END_ROD, living.getX(), living.getY(0.95D), living.getZ(), 2, 0.35D, 0.45D, 0.35D, 0.02D);
                    }
                }
            }

            // Null_U (#31) Abyssal Singularity Orbit & Zero-Acoustic Veil
            boolean nullUOrbit = tag.getLong(TAG_NULL_U_ORBIT_UNTIL).orElse(0L) > now;
            boolean nullUVeil = tag.getLong(TAG_NULL_U_VEIL_UNTIL).orElse(0L) > now;
            if (nullUOrbit || nullUVeil) {
                if (nullUVeil) {
                    tag.putLong(TAG_SILENT_VIBRATION_UNTIL, Math.max(now + 25L, tag.getLong(TAG_SILENT_VIBRATION_UNTIL).orElse(0L)));
                    living.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 25, 1, true, false));
                    living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 25, 0, true, false));
                    if (!living.onGround() && living.getDeltaMovement().y < -0.075D) {
                        Vec3 v = living.getDeltaMovement();
                        living.setDeltaMovement(v.x, -0.075D, v.z);
                        living.resetFallDistance();
                        living.hasImpulse = true;
                    }
                    for (Warden warden : level.getEntitiesOfClass(Warden.class, living.getBoundingBox().inflate(20.0D))) {
                        warden.clearAnger(living);
                        if (warden.getTarget() == living && warden.distanceToSqr(living) > 9.0D) {
                            warden.setTarget(null);
                        }
                    }
                    if (now % 16L == 0L) {
                        for (Mob mob : level.getEntitiesOfClass(Mob.class, living.getBoundingBox().inflate(18.0D))) {
                            if (mob.getTarget() == living && mob.distanceToSqr(living) > 23.04D) {
                                mob.setTarget(null); // 70% detection range cut (4.8m lock ceiling)!
                            }
                        }
                    }
                    if (now % 20L == 0L) {
                        SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                    }
                }
                double interceptR = nullUVeil ? 2.8D : 2.5D;
                for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(interceptR))) {
                    if (proj.getOwner() == living) continue;
                    if (proj.getOwner() instanceof LivingEntity pOwner && SpellExecutionEngine.isFriendlyAllyForOasis(living, pOwner)) continue;
                    if (nullUOrbit) {
                        level.sendParticles(ParticleTypes.SQUID_INK, proj.getX(), proj.getY(), proj.getZ(), 5, 0.1D, 0.1D, 0.1D, 0.02D);
                        proj.discard();
                    } else if (proj instanceof AbstractArrow arrow) {
                        CompoundTag aTag = EntityHelper.getPersistentData(arrow);
                        if (!aTag.getBoolean("NullUArrowChecked").orElse(false)) {
                            aTag.putBoolean("NullUArrowChecked", true);
                            if (level.random.nextFloat() < 0.50F) {
                                level.sendParticles(ParticleTypes.SQUID_INK, arrow.getX(), arrow.getY(), arrow.getZ(), 6, 0.12D, 0.12D, 0.12D, 0.03D);
                                level.sendParticles(ParticleTypes.REVERSE_PORTAL, arrow.getX(), arrow.getY(), arrow.getZ(), 5, 0.10D, 0.10D, 0.10D, 0.03D);
                                arrow.discard();
                            }
                        }
                    }
                }
            }

            // Dawn (#32) Convective Horizon Orbit & Dawn-Bringer Solar Shroud
            boolean dawnOrbit = tag.getLong(TAG_DAWN_ORBIT_UNTIL).orElse(0L) > now;
            boolean dawnShroud = tag.getLong(TAG_DAWN_SHROUD_UNTIL).orElse(0L) > now;
            if (dawnOrbit || dawnShroud) {
                living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 25, 0, true, false));
                if (dawnOrbit) {
                    living.addEffect(new MobEffectInstance(MobEffects.SPEED, 25, 0, true, false));
                }
                if (dawnShroud) {
                    living.removeEffect(MobEffects.BLINDNESS);
                    living.removeEffect(MobEffects.DARKNESS);
                    living.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 25, 1, true, false));
                    if (!living.onGround() && living.getDeltaMovement().y < -0.075D) {
                        Vec3 v = living.getDeltaMovement();
                        living.setDeltaMovement(v.x, -0.075D, v.z);
                        living.resetFallDistance();
                        living.hasImpulse = true;
                    }
                    if (living.isSprinting()) {
                        living.addEffect(new MobEffectInstance(MobEffects.SPEED, 25, 1, true, false));
                    }
                    if (now % 40L == 0L && level.isBrightOutside() && level.canSeeSky(living.blockPosition())) {
                        SpellCombatReactionEngine.notifyMagicalHeal(living, 1.0F);
                        living.heal(1.0F);
                        level.sendParticles(ParticleTypes.END_ROD, living.getX(), living.getY(1.0D), living.getZ(), 4, 0.25D, 0.3D, 0.25D, 0.02D);
                    }
                    if (now % 20L == 0L) {
                        SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                    }
                }
                double interceptR = dawnShroud ? 2.8D : 2.5D;
                for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(interceptR))) {
                    if (proj.getOwner() == living) continue;
                    if (proj.getOwner() instanceof LivingEntity pOwner && SpellExecutionEngine.isFriendlyAllyForOasis(living, pOwner)) continue;
                    if (!(proj instanceof AbstractArrow arrow)) continue;
                    if (dawnOrbit) {
                        arrow.setDeltaMovement(arrow.getDeltaMovement().scale(-0.7D).add(0.0D, 0.35D, 0.0D));
                        arrow.hasImpulse = true;
                    } else {
                        CompoundTag aTag = EntityHelper.getPersistentData(arrow);
                        if (!aTag.getBoolean("DawnArrowChecked").orElse(false)) {
                            aTag.putBoolean("DawnArrowChecked", true);
                            if (level.random.nextFloat() < 0.40F) {
                                Vec3 v = arrow.getDeltaMovement();
                                arrow.setDeltaMovement(v.x * 0.25D, 0.92D, v.z * 0.25D);
                                arrow.hasImpulse = true;
                                level.sendParticles(ParticleTypes.END_ROD, arrow.getX(), arrow.getY(), arrow.getZ(), 5, 0.12D, 0.12D, 0.12D, 0.03D);
                            }
                        }
                    }
                }
            }

            // Abyss (#33) Maelstrom Orbit, Hadopelagic Trench Shroud, & Dry-Land Drowning
            if (tag.getLong(TAG_ABYSS_ORBIT_UNTIL).orElse(0L) > now) {
                living.clearFire();
            }
            if (tag.getLong(TAG_ABYSS_SHROUD_UNTIL).orElse(0L) > now) {
                living.clearFire();
                living.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 30, 0, true, false));
                living.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 30, 1, true, false));
                if (now % 10L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                }
                for (Warden warden : level.getEntitiesOfClass(Warden.class, living.getBoundingBox().inflate(18.0D))) {
                    warden.clearAnger(living);
                    if (warden.getTarget() == living && warden.distanceToSqr(living) > 9.0D) {
                        warden.setTarget(null);
                    }
                }
                if (living.isInWater()) {
                    living.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 220, 0, true, false));
                    Vec3 v = living.getDeltaMovement();
                    if (v.horizontalDistanceSqr() > 0.002D && v.horizontalDistanceSqr() < 0.90D) {
                        living.setDeltaMovement(v.x * 1.22D, v.y, v.z * 1.22D);
                        living.hasImpulse = true;
                    }
                }
                if (now % 16L == 0L && (living.isInWater() || level.getMaxLocalRawBrightness(living.blockPosition()) <= 7)) {
                    for (Mob mob : level.getEntitiesOfClass(Mob.class, living.getBoundingBox().inflate(16.0D))) {
                        if (mob.getTarget() == living && mob.distanceToSqr(living) > 49.0D) {
                            mob.setTarget(null);
                        }
                    }
                }
            }
            if (tag.getLong(TAG_ABYSS_LAND_DROWNING_UNTIL).orElse(0L) > now) {
                int nextAir = Math.max(-20, living.getAirSupply() - 24);
                living.setAirSupply(nextAir);
                if (nextAir <= -20 && now % 20L == 0L) {
                    living.setAirSupply(0);
                    living.hurtServer(level, level.damageSources().drown(), 2.0F);
                    level.sendParticles(ParticleTypes.BUBBLE_POP, living.getX(), living.getY(0.85D), living.getZ(), 8, 0.25D, 0.25D, 0.25D, 0.03D);
                    level.sendParticles(ParticleTypes.SQUID_INK, living.getX(), living.getY(0.75D), living.getZ(), 4, 0.20D, 0.20D, 0.20D, 0.01D);
                }
            }

            // Aegis (#34) Gilded Bastion Orbit: +4 Armor & automatic arrow/projectile deflection!
            if (tag.getLong(TAG_AEGIS_ORBIT_UNTIL).orElse(0L) > now) {
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 4.0D, 0.0D, 0.0D, 0.0D, 15L);
                for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(2.5D))) {
                    if (proj instanceof ddraig.net.entropica.entity.projectile.SpellProjectileEntity spellProj
                            && spellProj.getOwner() == living) {
                        continue;
                    }
                    Entity pOwner = proj.getOwner();
                    if (pOwner == living || (pOwner instanceof LivingEntity lOwner && SpellExecutionEngine.isFriendlyAllyForOasis(living, lOwner))) {
                        continue;
                    }
                    Vec3 away = proj.position().subtract(living.getEyePosition());
                    Vec3 defl = away.lengthSqr() > 1.0E-4D ? away.normalize() : new Vec3(0.0D, 0.5D, 0.0D);
                    double spd = Math.max(1.15D, proj.getDeltaMovement().length());
                    proj.setDeltaMovement(defl.x * spd, Math.max(0.25D, defl.y * spd), defl.z * spd);
                    proj.setOwner(living);
                    proj.hasImpulse = true;
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.92F, proj.position());
                    level.sendParticles(ParticleTypes.CRIT, proj.getX(), proj.getY(), proj.getZ(), 5, 0.1D, 0.1D, 0.1D, 0.04D);
                    level.playSound(null, living.blockPosition(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.PLAYERS, 0.65F, 1.35F);
                }
            }

            // Aurora (#35) Glacial Aurora Spiral Orbit & Borealis Prismatic Veil Mantle
            if (tag.getLong(TAG_AURORA_ORBIT_UNTIL).orElse(0L) > now) {
                living.clearFire();
                for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, living.getBoundingBox().inflate(5.5D))) {
                    Vec3 pull = living.position().add(0.0D, 0.5D, 0.0D).subtract(item.position());
                    if (pull.lengthSqr() > 0.25D) {
                        item.setDeltaMovement(item.getDeltaMovement().scale(0.6D).add(pull.normalize().scale(0.22D)));
                        item.hasImpulse = true;
                    }
                }
                for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(3.2D))) {
                    if (foe != living && foe.isAlive()
                            && !SpellExecutionEngine.isFriendlyAllyForOasis(living, foe)
                            && (foe instanceof Monster || (foe instanceof Mob m && m.getTarget() == living))) {
                        foe.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 1, true, false));
                        foe.setTicksFrozen(Math.min(foe.getTicksRequiredToFreeze() + 40, foe.getTicksFrozen() + 8));
                    }
                }
            }
            if (tag.getLong(TAG_AURORA_MANTLE_UNTIL).orElse(0L) > now) {
                living.setTicksFrozen(0);
                living.isInPowderSnow = false;
                living.removeEffect(MobEffects.BLINDNESS);
                living.removeEffect(MobEffects.DARKNESS);
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 4.0D, 1.0D, 0.0D, 0.0D, 25L);
                if (now % 10L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                }
                if (now % 16L == 0L) {
                    pulseTemporaryLight(level, living.blockPosition().above(), 12, 22);
                }
                BlockPos feetPos = living.blockPosition();
                if (level.getBlockState(feetPos).is(Blocks.POWDER_SNOW) || level.getBlockState(feetPos.below()).is(Blocks.POWDER_SNOW)) {
                    Vec3 v = living.getDeltaMovement();
                    if (v.y < 0.0D) {
                        living.setDeltaMovement(v.x, 0.04D, v.z);
                        living.resetFallDistance();
                        living.hasImpulse = true;
                    }
                }
                BlockPos below = feetPos.below();
                for (BlockPos p : BlockPos.betweenClosed(below.offset(-2, 0, -2), below.offset(2, 0, 2))) {
                    if (level.getBlockState(p).is(Blocks.WATER) && level.getBlockState(p.above()).isAir()) {
                        level.setBlockAndUpdate(p, Blocks.FROSTED_ICE.defaultBlockState());
                    }
                }
                for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(2.6D))) {
                    Entity pOwner = proj.getOwner();
                    if (pOwner == living || (pOwner instanceof LivingEntity lOwner && SpellExecutionEngine.isFriendlyAllyForOasis(living, lOwner))) {
                        continue;
                    }
                    if (proj instanceof AbstractArrow && level.random.nextFloat() < 0.40F) {
                        proj.setDeltaMovement(proj.getDeltaMovement().scale(-0.85D).add(0.0D, 0.2D, 0.0D));
                        proj.hasImpulse = true;
                    }
                }
            }

            // Mirage (#36) Mirror Mirage Spiral Orbit, Glamour Shroud, & Traitor Paranoia Frenzy
            if (tag.getLong(TAG_MIRAGE_ORBIT_UNTIL).orElse(0L) > now) {
                if (now % 16L == 0L) {
                    pulseTemporaryLight(level, living.blockPosition().above(), 12, 22);
                }
                for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(2.8D))) {
                    Entity pOwner = proj.getOwner();
                    if (pOwner == living || (pOwner instanceof LivingEntity lOwner && SpellExecutionEngine.isFriendlyAllyForOasis(living, lOwner))) {
                        continue;
                    }
                    if (level.random.nextFloat() < 0.25F) {
                        Vec3 back = pOwner != null && pOwner.isAlive()
                                ? pOwner.getEyePosition().subtract(proj.position()).normalize().scale(Math.max(1.1D, proj.getDeltaMovement().length()))
                                : proj.getDeltaMovement().scale(-1.0D);
                        proj.setDeltaMovement(back);
                        proj.setOwner(living);
                        proj.hasImpulse = true;
                        level.sendParticles(ParticleTypes.END_ROD, proj.getX(), proj.getY(), proj.getZ(), 5, 0.1D, 0.1D, 0.1D, 0.04D);
                    }
                }
            }
            if (tag.getLong(TAG_MIRAGE_SHROUD_UNTIL).orElse(0L) > now) {
                if (now % 10L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                }
                if (now % 80L == 0L) {
                    double angle = level.random.nextDouble() * Math.PI * 2.0D;
                    Vec3 spawnPos = living.position().add(Math.cos(angle) * 2.5D, 0.0D, Math.sin(angle) * 2.5D);
                    Vec3 wander = new Vec3(-Math.sin(angle) * 0.18D, 0.0D, Math.cos(angle) * 0.18D);
                    SpellEidolonEntity.spawnShortLivedDecoy(level, living, spawnPos, EssenceType.MIRAGE, 6.0F, 55, "Phantom Double", wander);
                }
                if (now % 16L == 0L) {
                    for (Mob mob : level.getEntitiesOfClass(Mob.class, living.getBoundingBox().inflate(16.0D))) {
                        if (mob.getTarget() == living && mob.distanceToSqr(living) > 49.0D) {
                            mob.setTarget(null);
                        }
                    }
                }
            }
            if (tag.getLong(TAG_MIRAGE_PARANOIA_UNTIL).orElse(0L) > now) {
                String pCasterUuid = tag.getString(TAG_MIRAGE_PARANOIA_CASTER_UUID).orElse("");
                LivingEntity pCaster = null;
                if (!pCasterUuid.isEmpty()) {
                    try {
                        Entity ce = level.getEntity(java.util.UUID.fromString(pCasterUuid));
                        if (ce instanceof LivingEntity l) pCaster = l;
                    } catch (IllegalArgumentException ignored) {
                    }
                }
                if (living instanceof Mob pMob && pMob.getTarget() != null
                        && pMob.getTarget().getUUID().toString().equals(pCasterUuid)) {
                    pMob.setTarget(null);
                    pMob.setAggressive(false);
                }
                long remParanoia = tag.getLong(TAG_MIRAGE_PARANOIA_UNTIL).orElse(0L) - now;
                if (remParanoia > 40L && now % 12L == 0L) {
                    living.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                }
                if (now % 20L == 0L) {
                    SpellCombatReactionEngine.hurtWithMirageMateriaAdvantage(level, living, pCaster, 1.85F, false, true);
                    level.sendParticles(ParticleTypes.ENCHANT, living.getX(), living.getY(0.95D), living.getZ(), 6, 0.25D, 0.3D, 0.25D, 0.05D);
                }
            }
            if (tag.getLong(TAG_MIRAGE_TRAITOR_UNTIL).orElse(0L) > now && living instanceof Mob traitorMob) {
                if (now % 12L == 0L) {
                    traitorMob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                }
                Monster bestVictim = null;
                double bestDist = Double.MAX_VALUE;
                for (Monster peer : level.getEntitiesOfClass(Monster.class, traitorMob.getBoundingBox().inflate(12.0D))) {
                    if (peer == traitorMob || !peer.isAlive()) continue;
                    double d = traitorMob.distanceToSqr(peer);
                    if (d < bestDist) {
                        bestDist = d;
                        bestVictim = peer;
                    }
                }
                if (bestVictim != null) {
                    traitorMob.setTarget(bestVictim);
                    traitorMob.setLastHurtByMob(bestVictim);
                    traitorMob.setAggressive(true);
                    traitorMob.getNavigation().moveTo(bestVictim, 1.25D);
                    if (bestDist <= 6.5D && now % 20L == 0L) {
                        traitorMob.doHurtTarget(level, bestVictim);
                        level.sendParticles(ParticleTypes.CRIT, bestVictim.getX(), bestVictim.getY(0.7D), bestVictim.getZ(), 5, 0.2D, 0.2D, 0.2D, 0.05D);
                    }
                } else if (traitorMob.getTarget() instanceof net.minecraft.world.entity.player.Player) {
                    traitorMob.setTarget(null);
                }
            }

            // Shared AI Pathfinding Disruption (25.0s / 500t Trinity Cones + Penumbra Contrast-Collapse Hex)
            if (tag.getLong(TAG_AI_PATH_DISRUPTED_UNTIL).orElse(0L) > now && living instanceof Mob disruptedMob) {
                if (now % 12L == 0L) {
                    disruptedMob.getNavigation().stop();
                    double ox = disruptedMob.getX() + (level.random.nextDouble() - 0.5D) * 5.5D;
                    double oz = disruptedMob.getZ() + (level.random.nextDouble() - 0.5D) * 5.5D;
                    disruptedMob.getNavigation().moveTo(ox, disruptedMob.getY(), oz, 0.85D);
                }
            }

            // #37 Wraith Specter Ectoplasm Armor & Incorporeal Soul-Shield Orbit
            if (tag.getLong(TAG_WRAITH_SHROUD_UNTIL).orElse(0L) > now) {
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 8.0D, 0.0D, 1.0D, 0.0D, 12L);
                living.removeEffect(MobEffects.WITHER);
                tag.putLong(TAG_SILENT_VIBRATION_UNTIL, Math.max(now + 12L, tag.getLong(TAG_SILENT_VIBRATION_UNTIL).orElse(0L)));
                if (now % 10L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                }
                if (now % 12L == 0L) {
                    for (Warden warden : level.getEntitiesOfClass(Warden.class, living.getBoundingBox().inflate(18.0D))) {
                        warden.clearAnger(living);
                        if (warden.getTarget() == living) warden.setTarget(null);
                    }
                }
            } else if (tag.getLong(TAG_WRAITH_ORBIT_UNTIL).orElse(0L) > now) {
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 4.0D, 0.0D, 0.0D, 0.0D, 12L);
            }

            // #38 Barrow Catacomb Miasma Shroud (-40% mob detection, 4m Wither+Slowness, Poison/Wither immune, Night Vision)
            if (tag.getLong(TAG_BARROW_SHROUD_UNTIL).orElse(0L) > now) {
                living.removeEffect(MobEffects.POISON);
                living.removeEffect(MobEffects.WITHER);
                living.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, true, false));
                if (now % 10L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                }
                if (now % 16L == 0L) {
                    for (Mob mob : level.getEntitiesOfClass(Mob.class, living.getBoundingBox().inflate(16.0D))) {
                        if (mob.getTarget() == living && mob.distanceToSqr(living) > 58.0D) {
                            mob.setTarget(null);
                        }
                    }
                }
                if (now % 20L == 0L) {
                    for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(4.0D))) {
                        if (foe == living || !foe.isAlive() || SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, living, true)) continue;
                        if (foe instanceof Monster || foe == living.getLastHurtMob()) {
                            foe.addEffect(new MobEffectInstance(MobEffects.WITHER, 45, 0));
                            foe.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 45, 0));
                        }
                    }
                }
            }

            // #39 Pyre Hearthstone Shroud (+8 Armor, +2 Toughness, -10% speed, fire/lava/freeze immune, melt ice/snow) & Orbit
            if (tag.getLong(TAG_PYRE_SHROUD_UNTIL).orElse(0L) > now) {
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 8.0D, 2.0D, 0.0D, -0.10D, 12L);
                living.clearFire();
                living.setTicksFrozen(0);
                if (now % 10L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                }
                if (now % 16L == 0L) {
                    BlockPos c = living.blockPosition();
                    for (BlockPos p : BlockPos.betweenClosed(c.offset(-2, -1, -2), c.offset(2, 1, 2))) {
                        BlockState bs = level.getBlockState(p);
                        if (bs.is(Blocks.ICE) || bs.is(Blocks.FROSTED_ICE) || bs.is(Blocks.PACKED_ICE)) {
                            level.setBlockAndUpdate(p, Blocks.WATER.defaultBlockState());
                            level.sendParticles(ParticleTypes.CLOUD, p.getX() + 0.5D, p.getY() + 0.8D, p.getZ() + 0.5D, 2, 0.18D, 0.12D, 0.18D, 0.02D);
                        } else if (bs.is(Blocks.SNOW) || bs.is(Blocks.SNOW_BLOCK) || bs.is(Blocks.POWDER_SNOW)) {
                            level.removeBlock(p, false);
                            level.sendParticles(ParticleTypes.CLOUD, p.getX() + 0.5D, p.getY() + 0.4D, p.getZ() + 0.5D, 2, 0.18D, 0.12D, 0.18D, 0.02D);
                        }
                    }
                }
            } else if (tag.getLong(TAG_PYRE_ORBIT_UNTIL).orElse(0L) > now) {
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 3.0D, 0.0D, 0.0D, 0.0D, 12L);
                for (AbstractArrow arrow : level.getEntitiesOfClass(AbstractArrow.class, living.getBoundingBox().inflate(2.8D))) {
                    if (arrow.getOwner() == living) continue;
                    level.sendParticles(ParticleTypes.ASH, arrow.getX(), arrow.getY(), arrow.getZ(), 6, 0.1D, 0.1D, 0.1D, 0.02D);
                    level.sendParticles(ParticleTypes.FLAME, arrow.getX(), arrow.getY(), arrow.getZ(), 4, 0.08D, 0.08D, 0.08D, 0.02D);
                    arrow.discard();
                }
            }

            // #40 Penumbra Corona Mantle & Binary Orbit Flow
            if (tag.getLong(TAG_PENUMBRA_MANTLE_UNTIL).orElse(0L) > now) {
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 6.0D, 2.0D, 0.0D, 0.0D, 12L);
                living.removeEffect(MobEffects.BLINDNESS);
                living.removeEffect(MobEffects.DARKNESS);
                if (now % 10L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                }
                for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(2.8D))) {
                    if (proj.getOwner() == living || proj instanceof ddraig.net.entropica.entity.projectile.SpellProjectileEntity) continue;
                    if (level.random.nextFloat() < 0.25F) {
                        level.sendParticles(ParticleTypes.REVERSE_PORTAL, proj.getX(), proj.getY(), proj.getZ(), 6, 0.1D, 0.1D, 0.1D, 0.04D);
                        level.sendParticles(ParticleTypes.END_ROD, proj.getX(), proj.getY(), proj.getZ(), 3, 0.08D, 0.08D, 0.08D, 0.02D);
                        proj.discard();
                    }
                }
            } else if (tag.getLong(TAG_PENUMBRA_ORBIT_UNTIL).orElse(0L) > now) {
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 5.0D, 2.0D, 0.0D, 0.0D, 12L);
                living.removeEffect(MobEffects.BLINDNESS);
                living.removeEffect(MobEffects.DARKNESS);
                for (AbstractArrow arrow : level.getEntitiesOfClass(AbstractArrow.class, living.getBoundingBox().inflate(2.8D))) {
                    if (arrow.getOwner() == living) continue;
                    level.sendParticles(ParticleTypes.REVERSE_PORTAL, arrow.getX(), arrow.getY(), arrow.getZ(), 6, 0.1D, 0.1D, 0.1D, 0.03D);
                    level.sendParticles(ParticleTypes.END_ROD, arrow.getX(), arrow.getY(), arrow.getZ(), 3, 0.08D, 0.08D, 0.08D, 0.02D);
                    arrow.discard();
                }
            }

            // #41 Rime Hoarfrost Glacial Aegis Mantle & Crystalline Hoarfrost Spiral Flow
            if (tag.getLong(TAG_RIME_MANTLE_UNTIL).orElse(0L) > now) {
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 7.0D, 3.0D, 0.0D, 0.0D, 12L);
                living.clearFire();
                living.setTicksFrozen(0);
                living.setIsInPowderSnow(false);
                living.removeEffect(MobEffects.SLOWNESS);
                if (now % 10L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                }
                BlockPos below = living.blockPosition().below();
                for (BlockPos p : BlockPos.betweenClosed(below.offset(-1, 0, -1), below.offset(1, 0, 1))) {
                    if (level.getBlockState(p).is(Blocks.WATER) && level.getFluidState(p).isSource() && level.getBlockState(p.above()).isAir()) {
                        level.setBlockAndUpdate(p, Blocks.PACKED_ICE.defaultBlockState());
                    }
                }
            } else if (tag.getLong(TAG_RIME_ORBIT_UNTIL).orElse(0L) > now) {
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 5.0D, 2.0D, 0.0D, 0.0D, 12L);
                living.setTicksFrozen(0);
                living.setIsInPowderSnow(false);
                living.removeEffect(MobEffects.SLOWNESS);
                for (AbstractArrow arrow : level.getEntitiesOfClass(AbstractArrow.class, living.getBoundingBox().inflate(2.8D))) {
                    if (arrow.getOwner() == living) continue;
                    level.sendParticles(ParticleTypes.SNOWFLAKE, arrow.getX(), arrow.getY(), arrow.getZ(), 8, 0.12D, 0.12D, 0.12D, 0.03D);
                    arrow.discard();
                }
            }

            // #42 Spring Vernal Fountainhead Mantle, Blossom-Aquifer Spiral Flow & Petal-Warp Undead Stealth
            if (tag.getLong(TAG_SPRING_MANTLE_UNTIL).orElse(0L) > now) {
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 6.0D, 2.0D, 0.0D, 0.0D, 12L);
                living.clearFire();
                living.setAirSupply(living.getMaxAirSupply());
                living.removeEffect(MobEffects.POISON);
                living.removeEffect(MobEffects.WITHER);
                living.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false));
                living.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 40, 0, true, false));
                if (now % 10L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                }
                if (now % 60L == 0L) {
                    SpellCombatReactionEngine.notifyMagicalHeal(living, 2.0F);
                    living.heal(2.0F);
                }
                if (now % 80L == 0L) {
                    for (LivingEntity ally : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(5.0D))) {
                        if (ally == living || !ally.isAlive() || ally instanceof Monster) continue;
                        if (ally.isAlliedTo(living)
                                || ally instanceof net.minecraft.world.entity.player.Player
                                || (ally instanceof SpellEidolonEntity eid && eid.isFriendlyTo(living))) {
                            SpellCombatReactionEngine.notifyMagicalHeal(ally, 2.0F);
                            ally.heal(2.0F);
                            SpellCombatReactionEngine.purifyHexesAndNegativeEffects(ally);
                        }
                    }
                }
            } else if (tag.getLong(TAG_SPRING_ORBIT_UNTIL).orElse(0L) > now) {
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 5.0D, 2.0D, 0.0D, 0.0D, 12L);
                living.clearFire();
                living.setAirSupply(living.getMaxAirSupply());
                living.removeEffect(MobEffects.POISON);
                living.removeEffect(MobEffects.WITHER);
                living.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false));
                for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(2.8D))) {
                    if (proj.getOwner() == living || proj instanceof ddraig.net.entropica.entity.projectile.SpellProjectileEntity) continue;
                    level.sendParticles(ParticleTypes.CHERRY_LEAVES, proj.getX(), proj.getY(), proj.getZ(), 5, 0.1D, 0.1D, 0.1D, 0.02D);
                    level.sendParticles(ParticleTypes.SPLASH, proj.getX(), proj.getY(), proj.getZ(), 4, 0.1D, 0.1D, 0.1D, 0.02D);
                    proj.discard();
                    SpellCombatReactionEngine.notifyMagicalHeal(living, 1.0F);
                    living.heal(1.0F);
                }
            }
            if (tag.getLong(TAG_SPRING_UNDEAD_STEALTH_UNTIL).orElse(0L) > now) {
                for (Mob mob : level.getEntitiesOfClass(Mob.class, living.getBoundingBox().inflate(18.0D))) {
                    if (mob.getType().is(EntityTypeTags.UNDEAD) && mob.getTarget() == living) {
                        mob.setTarget(null);
                        mob.setAggressive(false);
                    }
                }
            }

            // #43 Static Dielectric Faraday Shroud, Galvanic Tesla Orbit & Sprint-Shock Ionized Field
            if (tag.getLong(TAG_STATIC_SHROUD_UNTIL).orElse(0L) > now) {
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 7.0D, 3.0D, 0.0D, 0.25D, 12L);
                SpellCombatReactionEngine.applyTimedAttackSpeedBuff(living, level, 0.25D, 12L);
                living.removeEffect(MobEffects.SLOWNESS);
                living.resetFallDistance();
                if (now % 10L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                }
                for (AbstractArrow arrow : level.getEntitiesOfClass(AbstractArrow.class, living.getBoundingBox().inflate(3.0D))) {
                    if (arrow.getOwner() == living) continue;
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, arrow.getX(), arrow.getY(), arrow.getZ(), 8, 0.12D, 0.12D, 0.12D, 0.06D);
                    arrow.discard();
                }
            } else if (tag.getLong(TAG_STATIC_ORBIT_UNTIL).orElse(0L) > now) {
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 5.0D, 2.0D, 0.0D, 0.0D, 12L);
                living.removeEffect(MobEffects.SLOWNESS);
                living.resetFallDistance();
                for (AbstractArrow arrow : level.getEntitiesOfClass(AbstractArrow.class, living.getBoundingBox().inflate(2.8D))) {
                    if (arrow.getOwner() == living) continue;
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, arrow.getX(), arrow.getY(), arrow.getZ(), 6, 0.1D, 0.1D, 0.1D, 0.05D);
                    arrow.discard();
                }
            } else if (tag.getLong(TAG_STATIC_SENTRY_IMMUNE_UNTIL).orElse(0L) > now) {
                living.resetFallDistance();
            }
            if (tag.getLong(TAG_STATIC_SPRINT_SHOCK_UNTIL).orElse(0L) > now
                    && (living.isSprinting() || living.getDeltaMovement().horizontalDistanceSqr() > 0.035D)
                    && now % 12L == 0L) {
                SpellCombatReactionEngine.hurtWithStaticMateriaAdvantage(level, living, null, 2.35F, false, true);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, living.getX(), living.getY(0.5D), living.getZ(), 8, 0.2D, 0.2D, 0.2D, 0.06D);
            }

            // #44 Sylvan Primeval Photosynthetic Aegis, Sun-Canopy Orbit Flow & Canopy Solar-Glide Step
            if (tag.getLong(TAG_SYLVAN_AEGIS_UNTIL).orElse(0L) > now) {
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 7.0D, 3.0D, 0.0D, 0.0D, 12L);
                living.removeEffect(MobEffects.POISON);
                living.removeEffect(MobEffects.WITHER);
                living.removeEffect(MobEffects.BLINDNESS);
                if (now % 10L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                }
            } else if (tag.getLong(TAG_SYLVAN_ORBIT_UNTIL).orElse(0L) > now) {
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 5.0D, 2.0D, 0.0D, 0.0D, 12L);
                living.removeEffect(MobEffects.POISON);
                living.removeEffect(MobEffects.WITHER);
                if (now % 20L == 0L
                        && living instanceof net.minecraft.world.entity.player.Player sylvanPlayer
                        && level.isBrightOutside()
                        && level.canSeeSky(living.blockPosition())) {
                    ddraig.net.entropica.spell.fuel.SpellFuelService.restorePlayerMateriaFuel(sylvanPlayer, EssenceType.SYLVAN, 32L);
                }
            }
            if (tag.getLong(TAG_SYLVAN_SOLAR_GLIDE_UNTIL).orElse(0L) > now) {
                living.resetFallDistance();
            }

            // #45 Miasma Putrescent Mire-Carapace, Septic Immunity & Miasmic Asphyxiation
            if (tag.getLong(TAG_MIASMA_CARAPACE_UNTIL).orElse(0L) > now) {
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 7.0D, 3.0D, 0.0D, 0.0D, 12L);
                living.removeEffect(MobEffects.POISON);
                living.removeEffect(MobEffects.WITHER);
                living.removeEffect(MobEffects.HUNGER);
                living.setAirSupply(living.getMaxAirSupply());
                living.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false));
                if (now % 10L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                }
                BlockPos below = living.blockPosition().below();
                BlockState bState = level.getBlockState(below);
                if ((bState.is(Blocks.WATER) || bState.is(Blocks.MUD))
                        && level.getBlockState(below.above()).isAir()
                        && !SpellExecutionEngine.isProtectedBlockOrContainer(level, below, bState)) {
                    BlockPos savedPos = below.immutable();
                    BlockState orig = bState;
                    level.setBlockAndUpdate(savedPos, Blocks.MOSS_BLOCK.defaultBlockState());
                    registerZone(level, new ActiveSpellZone(
                            living, Vec3.atCenterOf(savedPos), 1.0D, 100, now, null, null, EssenceType.MIASMA, 1.0F,
                            (srv, z, el) -> {
                                if (el >= z.maxDurationTicks) {
                                    if (srv.getBlockState(savedPos).is(Blocks.MOSS_BLOCK)) srv.setBlockAndUpdate(savedPos, orig);
                                    return false;
                                }
                                return true;
                            }
                    ));
                }
            }
            if (tag.getLong(TAG_MIASMA_SEPTIC_IMMUNE_UNTIL).orElse(0L) > now) {
                living.removeEffect(MobEffects.POISON);
                living.removeEffect(MobEffects.WITHER);
                living.removeEffect(MobEffects.HUNGER);
            }
            if (tag.getLong(TAG_MIASMA_ASPHYXIA_UNTIL).orElse(0L) > now && now % 60L == 0L) {
                living.stopUsingItem();
                living.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.PARALYZED.get()), 8, 0));
                level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, living.getX(), living.getY(0.8D), living.getZ(), 6, 0.25D, 0.25D, 0.25D, 0.02D);
            }

            // #46 Genesis Amniotic Genesis Shroud & Dawn-Tide Lotus Orbit Flow
            if (tag.getLong(TAG_GENESIS_SHROUD_UNTIL).orElse(0L) > now) {
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 7.0D, 3.0D, 0.0D, 0.0D, 12L);
                living.removeEffect(MobEffects.BLINDNESS);
                living.removeEffect(MobEffects.DARKNESS);
                living.removeEffect(MobEffects.WITHER);
                living.removeEffect(MobEffects.POISON);
                living.setAirSupply(living.getMaxAirSupply());
                living.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false));
                living.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 40, 1, true, false));
                if (now % 10L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                }
            }
            if (tag.getLong(TAG_GENESIS_ORBIT_UNTIL).orElse(0L) > now) {
                for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(2.8D))) {
                    if (proj.getOwner() == living || proj instanceof ddraig.net.entropica.entity.projectile.SpellProjectileEntity) continue;
                    if (proj.getOwner() instanceof LivingEntity pOwner && SpellExecutionEngine.isFriendlyAllyForOasis(living, pOwner)) continue;
                    level.sendParticles(ParticleTypes.END_ROD, proj.getX(), proj.getY(), proj.getZ(), 5, 0.1D, 0.1D, 0.1D, 0.03D);
                    level.sendParticles(ParticleTypes.SPLASH, proj.getX(), proj.getY(), proj.getZ(), 4, 0.1D, 0.1D, 0.1D, 0.03D);
                    proj.discard();
                }
                if (now % 20L == 0L) {
                    for (LivingEntity ally : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(5.0D))) {
                        if (!ally.isAlive() || ally instanceof Monster) continue;
                        if (ally == living || ally.isAlliedTo(living)
                                || ally instanceof net.minecraft.world.entity.player.Player
                                || (ally instanceof SpellEidolonEntity eid && eid.isFriendlyTo(living))) {
                            SpellCombatReactionEngine.notifyMagicalHeal(ally, 2.0F);
                            ally.heal(2.0F);
                            SpellCombatReactionEngine.applyTimedMovementSpeedBoost(ally, level, 0.20D, 35L);
                            ally.addEffect(new MobEffectInstance(MobEffects.SPEED, 35, 0, true, false));
                        }
                    }
                }
            }

            // #47 Oblivion Void-Shroud, Obsidian Extinction Armor, Ash-Warp Immunity & Stygian Conflagration
            if (tag.getLong(TAG_OBLIVION_SHROUD_UNTIL).orElse(0L) > now) {
                for (AbstractArrow arrow : level.getEntitiesOfClass(AbstractArrow.class, living.getBoundingBox().inflate(3.0D))) {
                    if (arrow.getOwner() == living) continue;
                    if (arrow.getOwner() instanceof LivingEntity pOwner && SpellExecutionEngine.isFriendlyAllyForOasis(living, pOwner)) continue;
                    level.sendParticles(ParticleTypes.ASH, arrow.getX(), arrow.getY(), arrow.getZ(), 8, 0.12D, 0.12D, 0.12D, 0.03D);
                    arrow.discard();
                }
                if (now % 10L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                }
                if (now % 16L == 0L) {
                    BlockPos c = living.blockPosition();
                    for (BlockPos p : BlockPos.betweenClosed(c.offset(-3, -1, -3), c.offset(3, 2, 3))) {
                        BlockState bs = level.getBlockState(p);
                        if ((bs.is(Blocks.TORCH) || bs.is(Blocks.WALL_TORCH) || bs.is(Blocks.SOUL_TORCH) || bs.is(Blocks.SOUL_WALL_TORCH))
                                && !SpellExecutionEngine.isProtectedBlockOrContainer(level, p, bs)) {
                            level.destroyBlock(p, true);
                        }
                    }
                    for (Mob mob : level.getEntitiesOfClass(Mob.class, living.getBoundingBox().inflate(18.0D))) {
                        if (mob.getTarget() == living && mob.distanceToSqr(living) > 16.0D) {
                            mob.setTarget(null);
                            mob.setAggressive(false);
                        }
                    }
                }
                if (now % 20L == 0L) {
                    for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(3.5D))) {
                        if (foe == living || !foe.isAlive() || SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, living, true)) continue;
                        if (foe instanceof Monster || foe == living.getLastHurtMob()) {
                            foe.hurtServer(level, level.damageSources().wither(), 2.0F);
                        }
                    }
                }
            }
            if (tag.getLong(TAG_OBLIVION_EXTINCTION_ARMOR_UNTIL).orElse(0L) > now) {
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 6.0D, 3.0D, 0.0D, 0.0D, 12L);
                living.clearFire();
                living.removeEffect(MobEffects.WITHER);
                if (now % 10L == 0L) {
                    SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                }
            }
            if (tag.getLong(TAG_OBLIVION_FIRE_FALL_IMMUNE_UNTIL).orElse(0L) > now) {
                living.clearFire();
                living.resetFallDistance();
            }
            if (tag.getLong(TAG_OBLIVION_CONFLAGRATION_UNTIL).orElse(0L) > now) {
                float ceil = tag.getFloat(TAG_OBLIVION_CONFLAGRATION_MAX_HP).orElse(living.getHealth());
                if (living.getHealth() > ceil) {
                    living.setHealth(ceil);
                }
                if (now % 20L == 0L) {
                    living.igniteForSeconds(2);
                    living.hurtServer(level, level.damageSources().onFire(), 2.0F); // 1 heart/s black fire!
                    tag.putFloat(TAG_OBLIVION_CONFLAGRATION_MAX_HP, living.getHealth());
                    if (living instanceof net.minecraft.world.entity.player.Player p) {
                        p.getFoodData().setFoodLevel(Math.max(0, p.getFoodData().getFoodLevel() - 1));
                    }
                }
            } else if (tag.contains(TAG_OBLIVION_CONFLAGRATION_MAX_HP)) {
                tag.remove(TAG_OBLIVION_CONFLAGRATION_MAX_HP);
            }

            // Sec 6.49 Chimera Unstable Hybrid Flux Shroud & Quad-Elemental Orbit
            if (tag.getLong(TAG_CHIMERA_SHROUD_UNTIL).orElse(0L) > now) {
                for (AbstractArrow arrow : level.getEntitiesOfClass(AbstractArrow.class, living.getBoundingBox().inflate(3.0D))) {
                    if (arrow.getOwner() == living) continue;
                    level.sendParticles(ParticleTypes.ENCHANTED_HIT, arrow.getX(), arrow.getY(), arrow.getZ(), 8, 0.12D, 0.12D, 0.12D, 0.06D);
                    arrow.discard();
                }
                if (now % 16L == 0L) {
                    for (Mob mob : level.getEntitiesOfClass(Mob.class, living.getBoundingBox().inflate(16.0D))) {
                        if (mob.getTarget() == living && mob.distanceToSqr(living) > 25.0D) {
                            mob.setTarget(null);
                        }
                    }
                }
                if (now % 20L == 0L) {
                    for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(3.5D))) {
                        if (foe == living || !foe.isAlive() || SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, living, true)) continue;
                        if (foe instanceof Monster || foe == living.getLastHurtMob()) {
                            foe.hurtServer(level, level.damageSources().magic(), 2.0F);
                        }
                    }
                }
            }
            if (tag.getLong(TAG_CHIMERA_ORBIT_UNTIL).orElse(0L) > now) {
                for (AbstractArrow arrow : level.getEntitiesOfClass(AbstractArrow.class, living.getBoundingBox().inflate(2.8D))) {
                    if (arrow.getOwner() == living) continue;
                    Entity shooter = arrow.getOwner();
                    arrow.discard();
                    if (shooter instanceof LivingEntity foeShooter && foeShooter.isAlive()) {
                        String rolled = tag.getString(TAG_CHIMERA_ORBIT_ELEMENT).orElse("NETHER");
                        switch (rolled) {
                            case "AIR" -> {
                                Vec3 away = foeShooter.position().subtract(living.position()).normalize().scale(1.25D);
                                foeShooter.setDeltaMovement(away.x, 0.42D, away.z);
                                foeShooter.hasImpulse = true;
                            }
                            case "EARTH" -> {
                                foeShooter.hurtServer(level, level.damageSources().magic(), 3.0F);
                                SpellCombatReactionEngine.applyTimedAttributeShred(foeShooter, level, 2.0D, 0.0D, 80L);
                            }
                            case "WATER" -> {
                                applySoaked(foeShooter, 120);
                                foeShooter.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 1));
                            }
                            default -> foeShooter.igniteForSeconds(4);
                        }
                    }
                }
            }

            // Arcane 3D Flight, Materia Wings & Void Immunity Lifecycle
            long flightUntil = tag.getLong(TAG_ARCANE_3D_FLIGHT_UNTIL).orElse(0L);
            if (flightUntil > now) {
                living.resetFallDistance();
                if (living instanceof net.minecraft.server.level.ServerPlayer sp && !sp.getAbilities().mayfly) {
                    sp.getAbilities().mayfly = true;
                    tag.putBoolean(TAG_GRANTED_MAYFLY, true);
                    sp.onUpdateAbilities();
                }
                int pOrd = tag.getInt(TAG_ARCANE_WING_PRIMARY).orElse(EssenceType.AIR.ordinal());
                int sOrd = tag.getInt(TAG_ARCANE_WING_SECONDARY).orElse(-1);
                int wTier = tag.getInt(TAG_ARCANE_WING_TIER).orElse(3);
                EssenceType wPrimary = ddraig.net.entropica.spell.vfx.SpellParticleHelper.fromOrdinal(pOrd);
                EssenceType wSecondary = sOrd >= 0 ? ddraig.net.entropica.spell.vfx.SpellParticleHelper.fromOrdinal(sOrd) : null;

                if (now % 20L == 0L) {
                    ddraig.net.entropica.spell.vfx.ArcaneWingsClientManager.broadcastWings(
                            level, living, (int) Math.min(Integer.MAX_VALUE, flightUntil - now), wPrimary, wSecondary, wTier
                    );
                }
                if (now % 8L == 0L && !living.onGround()) {
                    Vec3 backPos = living.position()
                            .add(0.0D, living.getBbHeight() * 0.68D, 0.0D)
                            .subtract(living.getLookAngle().multiply(0.32D, 0.0D, 0.32D));
                    ddraig.net.entropica.spell.vfx.SpellParticleHelper.spawnImpactBurst(
                            level, backPos, wPrimary, wSecondary, 0.42D, Math.max(1, wTier / 2)
                    );
                }
            } else if (tag.getBoolean(TAG_GRANTED_MAYFLY).orElse(false) || tag.getBoolean(TAG_ARCANE_WINGS_ACTIVE).orElse(false)) {
                boolean revokedMayfly = tag.getBoolean(TAG_GRANTED_MAYFLY).orElse(false);
                tag.remove(TAG_GRANTED_MAYFLY);
                tag.remove(TAG_ARCANE_WINGS_ACTIVE);
                int pOrd = tag.getInt(TAG_ARCANE_WING_PRIMARY).orElse(EssenceType.AIR.ordinal());
                int sOrd = tag.getInt(TAG_ARCANE_WING_SECONDARY).orElse(-1);
                int wTier = tag.getInt(TAG_ARCANE_WING_TIER).orElse(3);
                tag.remove(TAG_ARCANE_WING_PRIMARY);
                tag.remove(TAG_ARCANE_WING_SECONDARY);
                tag.remove(TAG_ARCANE_WING_TIER);

                if (revokedMayfly && living instanceof net.minecraft.server.level.ServerPlayer sp && !sp.isCreative() && !sp.isSpectator()) {
                    sp.getAbilities().mayfly = false;
                    sp.getAbilities().flying = false;
                    sp.onUpdateAbilities();
                }
                if (!living.onGround()) {
                    living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0, true, true));
                }
                ddraig.net.entropica.spell.vfx.ArcaneWingsClientManager.broadcastWings(
                        level,
                        living,
                        0,
                        ddraig.net.entropica.spell.vfx.SpellParticleHelper.fromOrdinal(pOrd),
                        sOrd >= 0 ? ddraig.net.entropica.spell.vfx.SpellParticleHelper.fromOrdinal(sOrd) : null,
                        wTier
                );
            }
            if (tag.getLong(TAG_VOID_IMMUNE_UNTIL).orElse(0L) > now && living.getY() < level.getMinY() - 2) {
                Vec3 dv = living.getDeltaMovement();
                living.setDeltaMovement(dv.x, Math.max(dv.y, 0.65D), dv.z);
                living.resetFallDistance();
                living.hasImpulse = true;
            }

            // #48–#57 Apex, Prismatic, Eschaton & Singularity Shrouds, Mantles, Elixirs & Orbits
            tickApexEschatonSingularityStates(level, living, tag, now);
        }
    }

    private static void tickAirSlipstreamShield(ServerLevel level, LivingEntity caster, CompoundTag tag, long now) {
        long slipUntil = tag.getLong(TAG_AIR_SLIPSTREAM_UNTIL).orElse(0L);
        if (slipUntil <= now) {
            return;
        }
        // Maintain +20% passive walk speed unless Gust Shield's stronger +30% speed boost is active
        if (tag.getLong(TAG_AIR_GUST_SHIELD_UNTIL).orElse(0L) <= now) {
            SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(
                    caster, level, 0.0D, 0.0D, 0.0D, 0.20D, Math.max(10L, slipUntil - now)
            );
        }
        if (caster.isSprinting()) {
            int charge = Math.min(10, tag.getInt(TAG_AIR_SPRINT_CHARGE).orElse(0) + 1);
            tag.putInt(TAG_AIR_SPRINT_CHARGE, charge);
            tickAirSlipstreamSprintCollision(level, caster, tag, charge);
        } else {
            tag.putInt(TAG_AIR_SPRINT_CHARGE, 0);
        }
    }

    private static void tickAirSlipstreamSprintCollision(
            ServerLevel level,
            LivingEntity caster,
            CompoundTag casterTag,
            int sprintCharge
    ) {
        ddraig.net.entropica.client.particle.TimedTintableParticleOption wispGold =
                ddraig.net.entropica.client.particle.TimedTintableParticleOption.linear(
                        ddraig.net.entropica.registry.ModParticles.TINTABLE_WISP.get(), 0xCFA86E, 14, 0.72F, 0.015F);
        ddraig.net.entropica.client.particle.TimedTintableParticleOption wispIvory =
                ddraig.net.entropica.client.particle.TimedTintableParticleOption.linear(
                        ddraig.net.entropica.registry.ModParticles.TINTABLE_VORTEX.get(), 0xEEF9FF, 14, 0.68F, 0.015F);
        level.sendParticles(wispGold, caster.getX(), caster.getY() + 0.45D, caster.getZ(),
                sprintCharge >= 4 ? 4 : 2, 0.26D, 0.22D, 0.26D, 0.02D);
        level.sendParticles(wispIvory, caster.getX(), caster.getY() + 0.85D, caster.getZ(),
                sprintCharge >= 4 ? 4 : 2, 0.28D, 0.26D, 0.28D, 0.02D);

        // Full bowling-ball wind-cone ramming charge unlocks after ~0.8s (4x 4-tick intervals) of sprinting
        if (sprintCharge < 4) {
            return;
        }

        Vec3 forward = caster.getDeltaMovement();
        if (forward.horizontalDistanceSqr() < 1.0E-4D) {
            forward = caster.getLookAngle();
        }
        Vec3 normForward = new Vec3(forward.x, 0.0D, forward.z).normalize();

        int tier = Math.clamp(casterTag.getInt("SpellAirSlipstreamTier").orElse(1), 1, 10);
        boolean wardSafe = casterTag.getBoolean(TAG_AIR_SLIPSTREAM_WARD_SAFE).orElse(false);
        if (sprintCharge == 4 || level.getGameTime() % 10L == 0L) {
            // Project a supersonic Mach bow-wave cone flaring from ahead of the runner's chest backward over their shoulders!
            ddraig.net.entropica.spell.vfx.SpellWorldVfxManager.broadcastVortexCone(
                    level, caster.position().add(0.0D, 0.95D, 0.0D).add(normForward.scale(1.25D)),
                    normForward.scale(-1.0D), 2.75D, EssenceType.AIR, null, tier
            );
        }

        float ramDamage = Math.max(2.0F, ddraig.net.entropica.spell.fuel.MateriaStageTable.getBaseCombatDamageHp(tier) * 0.28F);

        AABB hitBox = caster.getBoundingBox().inflate(1.85D, 0.65D, 1.85D);
        boolean knockedAny = false;
        for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, hitBox)) {
            if (hit == caster || !hit.isAlive()) continue;
            if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(hit, caster, wardSafe)) continue;
            if (wardSafe && (ddraig.net.entropica.spell.mutation.element.ApexEschatonSingularityHelper.isFriendly(hit, caster)
                    || SpellExecutionEngine.isFriendlyAllyForOasis(caster, hit))) {
                continue;
            }
            Vec3 side = hit.position().subtract(caster.position());
            Vec3 horizSide = new Vec3(side.x, 0.0D, side.z);
            if (horizSide.lengthSqr() < 1.0E-4D) horizSide = new Vec3(-normForward.z, 0.0D, normForward.x);
            Vec3 fling = horizSide.normalize().scale(1.35D).add(normForward.scale(0.85D));
            if (!SpellCombatReactionEngine.isBossEntity(level, hit)) {
                SpellExecutionEngine.applySyncedMotion(hit, new Vec3(fling.x, 0.58D, fling.z));
            }
            SpellCombatReactionEngine.hurtWithPureMateria(
                    level, hit, level.damageSources().indirectMagic(caster, caster), ramDamage
            );
            ddraig.net.entropica.spell.vfx.SpellWorldVfxManager.broadcastProjectileImpact(
                    level, hit.position().add(0.0D, hit.getBbHeight() * 0.5D, 0.0D),
                    fling.normalize(), EssenceType.AIR, null, 0.95F, tier
            );
            knockedAny = true;
        }
        if (knockedAny) {
            SpellCombatReactionEngine.syncEntityBarrierState(level, caster, 1.05F, caster.position().add(normForward));
            level.playSound(null, caster.blockPosition(), SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.PLAYERS, 0.8F, 1.25F);
        }
    }

    private static void suppressSilencedMobAbilities(
            ServerLevel level,
            Mob silencedMob,
            CompoundTag tag,
            boolean spawnParticles
    ) {
        silencedMob.setLastHurtByMob(null);
        silencedMob.getBrain().eraseMemory(MemoryModuleType.ANGRY_AT);
        if (silencedMob.isUsingItem()) {
            silencedMob.stopUsingItem();
        }

        if (silencedMob instanceof Creeper creeper) {
            creeper.setSwellDir(-1);
            if (creeper.getTarget() != null && creeper.distanceToSqr(creeper.getTarget()) < 12.25D) {
                creeper.setTarget(null);
            }
        } else if (silencedMob instanceof EnderMan || silencedMob instanceof Shulker) {
            double sx = tag.getDouble(TAG_SILENCED_ANCHOR_X).orElse(silencedMob.getX());
            double sy = tag.getDouble(TAG_SILENCED_ANCHOR_Y).orElse(silencedMob.getY());
            double sz = tag.getDouble(TAG_SILENCED_ANCHOR_Z).orElse(silencedMob.getZ());
            if (silencedMob.position().distanceToSqr(sx, sy, sz) > 16.0D) {
                silencedMob.teleportTo(sx, sy, sz);
            } else {
                tag.putDouble(TAG_SILENCED_ANCHOR_X, silencedMob.getX());
                tag.putDouble(TAG_SILENCED_ANCHOR_Y, silencedMob.getY());
                tag.putDouble(TAG_SILENCED_ANCHOR_Z, silencedMob.getZ());
            }
            if (silencedMob instanceof Shulker shulker) {
                shulker.setTarget(null);
                shulker.setAggressive(false);
                for (ShulkerBullet bullet : level.getEntitiesOfClass(ShulkerBullet.class, shulker.getBoundingBox().inflate(4.0D))) {
                    if (bullet.getOwner() == shulker && bullet.tickCount <= 2) {
                        bullet.discard();
                    }
                }
            }
        } else if (silencedMob instanceof ElderGuardian elder) {
            // Suppress Elder Guardian's 1200-tick Mining Fatigue III curse & eye-beam lock!
            if ((elder.tickCount + elder.getId()) % 1200 == 0 || (elder.tickCount + elder.getId() + 1) % 1200 == 0) {
                elder.tickCount++;
            }
            elder.setTarget(null);
            elder.setAggressive(false);
        } else if (silencedMob instanceof Guardian guardian) {
            guardian.setTarget(null);
            guardian.setAggressive(false);
        } else if (silencedMob instanceof SpellcasterIllager spellcaster) {
            // Suppress Evoker & Illusioner spellcasting (Fangs, Vexes, Wololo, Blindness/Clone)!
            spellcaster.setTarget(null);
            spellcaster.setAggressive(false);
            for (EvokerFangs fangs : level.getEntitiesOfClass(EvokerFangs.class, spellcaster.getBoundingBox().inflate(18.0D))) {
                if (fangs.getOwner() == spellcaster && fangs.tickCount <= 2) {
                    fangs.discard();
                }
            }
            for (Vex vex : level.getEntitiesOfClass(Vex.class, spellcaster.getBoundingBox().inflate(8.0D))) {
                if (vex.getOwner() == spellcaster && vex.tickCount <= 2) {
                    vex.discard();
                }
            }
        } else if (silencedMob instanceof Witch witch) {
            // Suppress Witch potion drinking & splash/lingering potion throwing!
            witch.setUsingItem(false);
            witch.setTarget(null);
            witch.setAggressive(false);
            for (AbstractThrownPotion pot : level.getEntitiesOfClass(AbstractThrownPotion.class, witch.getBoundingBox().inflate(4.0D))) {
                if (pot.getOwner() == witch && pot.tickCount <= 2) {
                    pot.discard();
                }
            }
        } else if (silencedMob instanceof Ghast ghast) {
            // Suppress Ghast fireball charging & volleys!
            ghast.setCharging(false);
            ghast.setTarget(null);
            ghast.setAggressive(false);
            for (LargeFireball fb : level.getEntitiesOfClass(LargeFireball.class, ghast.getBoundingBox().inflate(6.0D))) {
                if (fb.getOwner() == ghast && fb.tickCount <= 2) {
                    fb.discard();
                }
            }
        } else if (silencedMob instanceof Blaze blaze) {
            // Suppress Blaze ranged fireball volleys while keeping contact melee possible!
            blaze.setAggressive(false);
            if (blaze.getTarget() != null && blaze.distanceToSqr(blaze.getTarget()) > 4.0D) {
                blaze.setTarget(null);
            }
            for (SmallFireball fb : level.getEntitiesOfClass(SmallFireball.class, blaze.getBoundingBox().inflate(4.5D))) {
                if (fb.getOwner() == blaze && fb.tickCount <= 2) {
                    fb.discard();
                }
            }
        } else if (silencedMob instanceof Ravager) {
            silencedMob.setAggressive(false);
        } else if (silencedMob instanceof Breeze breeze) {
            breeze.setAggressive(false);
            breeze.getBrain().setMemoryWithExpiry(MemoryModuleType.BREEZE_SHOOT_COOLDOWN, Unit.INSTANCE, 40L);
            breeze.getBrain().setMemoryWithExpiry(MemoryModuleType.BREEZE_JUMP_COOLDOWN, Unit.INSTANCE, 40L);
        } else if (silencedMob instanceof Warden warden) {
            // Suppress Warden Sonic Boom initiation & mid-charge firing!
            warden.getBrain().setMemoryWithExpiry(MemoryModuleType.SONIC_BOOM_COOLDOWN, Unit.INSTANCE, 60L);
            warden.getBrain().setMemoryWithExpiry(MemoryModuleType.SONIC_BOOM_SOUND_DELAY, Unit.INSTANCE, 60L);
        }

        if (spawnParticles) {
            level.sendParticles(ParticleTypes.SMOKE, silencedMob.getX(), silencedMob.getY(0.95D), silencedMob.getZ(),
                    2, 0.2D, 0.2D, 0.2D, 0.008D);
        }
    }

    private static void tickNatureSylvanMantle(ServerLevel level, LivingEntity caster, long now) {
        BlockPos feet = caster.blockPosition();
        BlockPos below = feet.below();
        BlockState belowState = level.getBlockState(below);
        CompoundTag tag = EntityHelper.getPersistentData(caster);

        double prevX = tag.contains(TAG_NATURE_MANTLE_LAST_X) ? tag.getDouble(TAG_NATURE_MANTLE_LAST_X).orElse(caster.getX()) : caster.getX();
        double prevZ = tag.contains(TAG_NATURE_MANTLE_LAST_Z) ? tag.getDouble(TAG_NATURE_MANTLE_LAST_Z).orElse(caster.getZ()) : caster.getZ();
        double dxTick = (caster.getX() - prevX) * 0.25D;
        double dzTick = (caster.getZ() - prevZ) * 0.25D;
        tag.putDouble(TAG_NATURE_MANTLE_LAST_X, caster.getX());
        tag.putDouble(TAG_NATURE_MANTLE_LAST_Z, caster.getZ());

        double horizSpeedSq = Math.max(
                caster.getDeltaMovement().horizontalDistanceSqr(),
                Math.max(caster.getKnownMovement().horizontalDistanceSqr(), dxTick * dxTick + dzTick * dzTick)
        );

        // 1. Flowers & tall/short grass bloom underfoot ONLY when moving horizontally (zero standing-still blooms!),
        //    including real 2-block Tall Grass & Large Fern when pos.above() is air, cleanly dissolving both halves after 16.0s!
        boolean moving = horizSpeedSq > 0.0015D;
        boolean naturalSoil = belowState.is(Blocks.GRASS_BLOCK) || belowState.is(Blocks.DIRT)
                || belowState.is(Blocks.PODZOL) || belowState.is(Blocks.COARSE_DIRT)
                || belowState.is(Blocks.ROOTED_DIRT) || belowState.is(Blocks.MOSS_BLOCK);
        if (moving && naturalSoil && level.getBlockState(feet).isAir()
                && !SpellExecutionEngine.isUnbreakableOrBlockEntity(level, feet, level.getBlockState(feet))
                && level.random.nextFloat() < 0.55F) {
            BlockPos aboveFeet = feet.above();
            boolean canPlaceTall = level.getBlockState(aboveFeet).isAir()
                    && !SpellExecutionEngine.isUnbreakableOrBlockEntity(level, aboveFeet, level.getBlockState(aboveFeet));

            BlockState chosen;
            if (canPlaceTall && level.random.nextFloat() < 0.36F) {
                chosen = level.random.nextBoolean()
                        ? Blocks.TALL_GRASS.defaultBlockState()
                        : Blocks.LARGE_FERN.defaultBlockState();
            } else {
                BlockState[] blooms = new BlockState[]{
                        Blocks.SHORT_GRASS.defaultBlockState(),
                        Blocks.FERN.defaultBlockState(),
                        Blocks.DANDELION.defaultBlockState(),
                        Blocks.POPPY.defaultBlockState(),
                        Blocks.AZURE_BLUET.defaultBlockState(),
                        Blocks.CORNFLOWER.defaultBlockState(),
                        Blocks.OXEYE_DAISY.defaultBlockState()
                };
                chosen = blooms[level.random.nextInt(blooms.length)];
            }

            if (chosen.canSurvive(level, feet)) {
                BlockPos plantedPos = feet.immutable();
                BlockPos upperPos = plantedPos.above();
                Block plantedBlock = chosen.getBlock();
                boolean isDoublePlant = plantedBlock instanceof DoublePlantBlock;
                SYLVAN_TRAIL_BLOOMS.add(plantedPos.asLong());
                if (isDoublePlant) {
                    SYLVAN_TRAIL_BLOOMS.add(upperPos.asLong());
                    DoublePlantBlock.placeAt(level, chosen, plantedPos, Block.UPDATE_ALL);
                } else {
                    level.setBlockAndUpdate(plantedPos, chosen);
                }
                level.sendParticles(TimedTintableParticleOption.linear(ModParticles.TINTABLE_LEAF.get(), 0x2CE668, 26, 1.0F, 0.08F),
                        plantedPos.getX() + 0.5D, plantedPos.getY() + (isDoublePlant ? 0.65D : 0.25D), plantedPos.getZ() + 0.5D,
                        4, 0.22D, 0.12D, 0.22D, 0.02D);
                registerZone(level, new ActiveSpellZone(
                        caster,
                        Vec3.atCenterOf(plantedPos),
                        0.75D,
                        320, // 16.0s window before cleanly removing both halves without drops!
                        now,
                        null,
                        null,
                        EssenceType.NATURE,
                        1.0F,
                        (lvl, z, el) -> {
                            if (el >= z.maxDurationTicks) {
                                SYLVAN_TRAIL_BLOOMS.remove(plantedPos.asLong());
                                if (isDoublePlant) {
                                    SYLVAN_TRAIL_BLOOMS.remove(upperPos.asLong());
                                    if (lvl.getBlockState(upperPos).is(plantedBlock)) {
                                        lvl.setBlock(upperPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                                    }
                                }
                                if (lvl.getBlockState(plantedPos).is(plantedBlock)) {
                                    lvl.setBlock(plantedPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                                    lvl.sendParticles(TimedTintableParticleOption.linear(ModParticles.TINTABLE_LEAF.get(), 0xFF94C2, 24, 1.0F, 0.08F),
                                            plantedPos.getX() + 0.5D, plantedPos.getY() + (isDoublePlant ? 0.65D : 0.25D), plantedPos.getZ() + 0.5D,
                                            3, 0.18D, 0.15D, 0.18D, 0.015D);
                                }
                                return false;
                            }
                            if (!lvl.getBlockState(plantedPos).is(plantedBlock)) {
                                SYLVAN_TRAIL_BLOOMS.remove(plantedPos.asLong());
                                if (isDoublePlant) {
                                    SYLVAN_TRAIL_BLOOMS.remove(upperPos.asLong());
                                    if (lvl.getBlockState(upperPos).is(plantedBlock)) {
                                        lvl.setBlock(upperPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                                    }
                                }
                                return false;
                            }
                            return true;
                        }
                ));
            }
        }

        // 2. Exact +30% movement speed strictly in actual forests & foliage within 4 blocks
        //    (excludes bare Grass Blocks, Podzol, and temporary Sylvan Mantle footstep blooms!)
        boolean nearFoliage = level.getBiome(feet).is(BiomeTags.IS_FOREST) || level.getBiome(feet).is(BiomeTags.IS_JUNGLE);
        if (!nearFoliage) {
            for (BlockPos p : BlockPos.betweenClosed(feet.offset(-4, -1, -4), feet.offset(4, 4, 4))) {
                if (SYLVAN_TRAIL_BLOOMS.contains(p.asLong())) continue;
                BlockState bs = level.getBlockState(p);
                if (bs.isAir()) continue;
                if (bs.is(BlockTags.LEAVES) || bs.is(BlockTags.LOGS) || bs.is(BlockTags.SAPLINGS)
                        || bs.is(BlockTags.FLOWERS)
                        || bs.is(Blocks.TALL_GRASS) || bs.is(Blocks.LARGE_FERN) || bs.is(Blocks.FERN)
                        || bs.is(Blocks.VINE) || bs.is(Blocks.CAVE_VINES) || bs.is(Blocks.CAVE_VINES_PLANT)
                        || bs.is(Blocks.WEEPING_VINES) || bs.is(Blocks.WEEPING_VINES_PLANT)
                        || bs.is(Blocks.TWISTING_VINES) || bs.is(Blocks.TWISTING_VINES_PLANT)
                        || bs.is(Blocks.AZALEA) || bs.is(Blocks.FLOWERING_AZALEA)
                        || bs.is(Blocks.SWEET_BERRY_BUSH) || bs.is(Blocks.MANGROVE_ROOTS)) {
                    nearFoliage = true;
                    break;
                }
            }
        }
        AttributeInstance moveAttr = caster.getAttribute(Attributes.MOVEMENT_SPEED);
        if (moveAttr != null) {
            if (nearFoliage) {
                if (!moveAttr.hasModifier(MOD_SYLVAN_MANTLE_FOLIAGE_SPEED)) {
                    moveAttr.addTransientModifier(new AttributeModifier(
                            MOD_SYLVAN_MANTLE_FOLIAGE_SPEED,
                            0.30D,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                    ));
                }
            } else if (moveAttr.hasModifier(MOD_SYLVAN_MANTLE_FOLIAGE_SPEED)) {
                moveAttr.removeModifier(MOD_SYLVAN_MANTLE_FOLIAGE_SPEED);
            }
        }

        // 3. Low-tier passive health regeneration strictly under clear-sky direct sunlight (!isRaining && !isThundering)!
        if (now % 24L == 0L
                && level.isBrightOutside()
                && !level.isRaining()
                && !level.isThundering()
                && level.canSeeSky(feet.above())) {
            if (caster.getHealth() < caster.getMaxHealth()) {
                SpellCombatReactionEngine.notifyMagicalHeal(caster, 1.0F);
                caster.heal(1.0F);
            }
            level.sendParticles(TimedTintableParticleOption.linear(ModParticles.TINTABLE_SPORE.get(), 0xFFE057, 28, 1.0F, 0.05F),
                    caster.getX(), caster.getY(1.1D), caster.getZ(), 4, 0.35D, 0.35D, 0.35D, 0.015D);
        }

        // 4. Keep ONLY unprovoked passive/neutral animals calm — never pacify angry NeutralMobs or active attackers!
        for (Animal animal : level.getEntitiesOfClass(Animal.class, caster.getBoundingBox().inflate(10.0D))) {
            if (!animal.isAlive()) continue;
            if (animal instanceof NeutralMob nm && (nm.isAngry() || nm.getPersistentAngerTarget() != null)) {
                continue;
            }
            LivingEntity target = animal.getTarget();
            if (target != null && (target == caster
                    || ddraig.net.entropica.spell.mutation.element.ApexEschatonSingularityHelper.isFriendly(target, caster)
                    || SpellCombatReactionEngine.isProtectedFromOffensiveSpell(target, caster, true))) {
                continue;
            }
            if (animal.getLastHurtByMob() != null) {
                continue;
            }
            animal.getBrain().eraseMemory(MemoryModuleType.IS_PANICKING);
            animal.getBrain().eraseMemory(MemoryModuleType.AVOID_TARGET);
            if (animal.isPanicking()) {
                animal.getNavigation().stop();
            }
        }
    }

    private static void tickNetherImmolationShroud(ServerLevel level, LivingEntity caster, long now) {
        caster.clearFire();
        caster.setTicksFrozen(0);
        if (now % 8L == 0L) {
            BlockPos center = caster.blockPosition();
            boolean ultraWarm = level.dimensionType().ultraWarm();
            boolean meltedAny = false;
            for (BlockPos p : BlockPos.betweenClosed(center.offset(-3, -1, -3), center.offset(3, 2, 3))) {
                if (p.distSqr(center) > 13.0D) continue;
                BlockState bs = level.getBlockState(p);
                if (SpellExecutionEngine.isProtectedBlockOrContainer(level, p, bs)) continue;
                if (bs.is(Blocks.ICE) || bs.is(Blocks.FROSTED_ICE) || bs.is(Blocks.PACKED_ICE) || bs.is(Blocks.BLUE_ICE)) {
                    if (ultraWarm) {
                        level.removeBlock(p, false);
                    } else {
                        level.setBlockAndUpdate(p, Blocks.WATER.defaultBlockState());
                    }
                    level.sendParticles(ParticleTypes.CLOUD, p.getX() + 0.5D, p.getY() + 0.85D, p.getZ() + 0.5D,
                            3, 0.20D, 0.18D, 0.20D, 0.02D);
                    meltedAny = true;
                } else if (bs.is(Blocks.SNOW) || bs.is(Blocks.SNOW_BLOCK) || bs.is(Blocks.POWDER_SNOW)) {
                    level.removeBlock(p, false);
                    level.sendParticles(ParticleTypes.CLOUD, p.getX() + 0.5D, p.getY() + 0.35D, p.getZ() + 0.5D,
                            2, 0.18D, 0.12D, 0.18D, 0.015D);
                    meltedAny = true;
                }
            }
            if (meltedAny) {
                level.playSound(null, center, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.45F, 1.35F);
            }
        }
    }

    private static void tickRadiantPacificationShroud(ServerLevel level, LivingEntity caster, long now) {
        if (now % 16L == 0L) {
            SpellCombatReactionEngine.syncEntityBarrierState(level, caster, 0.0F, null);
        }
        // Pacify neutral mobs within a 16-block sphere unless directly provoked by the caster (64m Enderman eye-contact runs every tick above!)
        for (Mob mob : level.getEntitiesOfClass(Mob.class, caster.getBoundingBox().inflate(16.0D), LivingEntity::isAlive)) {
            if (mob.distanceToSqr(caster) > 256.0D) continue;
            if (mob instanceof EnderMan || mob.getLastHurtByMob() == caster || caster.getLastHurtMob() == mob) continue;
            if (mob instanceof NeutralMob neutral && (mob.getTarget() == caster || neutral.isAngryAt(caster, level))) {
                neutral.stopBeingAngry();
                neutral.setPersistentAngerTarget(null);
                mob.setTarget(null);
                mob.setAggressive(false);
                mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
                mob.getBrain().eraseMemory(MemoryModuleType.ANGRY_AT);
            }
        }
    }

    /**
     * Pacifies unprovoked neutral mobs and prevents Enderman eye-contact aggression inside a circular Sneak-Anchored
     * {@code RADIANT} <i>Pacification Shroud</i> sanctuary field.
     */
    public static void pacifyRadiantSanctuaryField(
            ServerLevel level,
            @Nullable LivingEntity owner,
            Vec3 center,
            double radius
    ) {
        double radSq = radius * radius;
        AABB fieldBox = new AABB(
                center.x - radius, center.y - 1.5D, center.z - radius,
                center.x + radius, center.y + 3.5D, center.z + radius
        );
        Set<UUID> shelteredAllies = new HashSet<>();
        for (LivingEntity ent : level.getEntitiesOfClass(LivingEntity.class, fieldBox, LivingEntity::isAlive)) {
            double dx = ent.getX() - center.x;
            double dz = ent.getZ() - center.z;
            if (dx * dx + dz * dz > radSq) continue;
            boolean friendly = owner == null
                    ? !(ent instanceof Enemy)
                    : (ent == owner || ent.isAlliedTo(owner) || SpellExecutionEngine.isFriendlyAllyForOasis(owner, ent));
            if (friendly) {
                shelteredAllies.add(ent.getUUID());
            }
            if (ent instanceof EnderMan ender) {
                LivingEntity tgt = ender.getTarget();
                boolean provoked = (owner != null && (ender.getLastHurtByMob() == owner || owner.getLastHurtMob() == ender))
                        || (tgt != null && (ender.getLastHurtByMob() == tgt || tgt.getLastHurtMob() == ender));
                if (!provoked && (tgt != null || ender.isAngry() || ender.isCreepy())) {
                    ender.stopBeingAngry();
                    ender.setPersistentAngerTarget(null);
                    ender.setTarget(null);
                    ender.setAggressive(false);
                    ender.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
                    ender.getBrain().eraseMemory(MemoryModuleType.ANGRY_AT);
                }
            } else if (ent instanceof Mob mob && mob instanceof NeutralMob neutral) {
                LivingEntity tgt = mob.getTarget();
                boolean provoked = (owner != null && (mob.getLastHurtByMob() == owner || owner.getLastHurtMob() == mob))
                        || (tgt != null && (mob.getLastHurtByMob() == tgt || tgt.getLastHurtMob() == mob));
                if (!provoked && (tgt != null || neutral.isAngry())) {
                    neutral.stopBeingAngry();
                    neutral.setPersistentAngerTarget(null);
                    mob.setTarget(null);
                    mob.setAggressive(false);
                    mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
                    mob.getBrain().eraseMemory(MemoryModuleType.ANGRY_AT);
                }
            }
        }
        if (!shelteredAllies.isEmpty()) {
            double gazeRange = 64.0D + radius;
            double gazeRangeSq = gazeRange * gazeRange;
            AABB gazeBox = new AABB(
                    center.x - gazeRange, center.y - 32.0D, center.z - gazeRange,
                    center.x + gazeRange, center.y + 32.0D, center.z + gazeRange
            );
            for (EnderMan ender : level.getEntitiesOfClass(EnderMan.class, gazeBox, LivingEntity::isAlive)) {
                if (ender.position().distanceToSqr(center) > gazeRangeSq) continue;
                LivingEntity tgt = ender.getTarget();
                UUID angryAt = ender.getPersistentAngerTarget();
                boolean targetingSheltered = (tgt != null && shelteredAllies.contains(tgt.getUUID())
                        && ender.getLastHurtByMob() != tgt && tgt.getLastHurtMob() != ender)
                        || (angryAt != null && shelteredAllies.contains(angryAt)
                        && (ender.getLastHurtByMob() == null || !angryAt.equals(ender.getLastHurtByMob().getUUID())));
                if (targetingSheltered) {
                    ender.stopBeingAngry();
                    ender.setPersistentAngerTarget(null);
                    ender.setTarget(null);
                    ender.setAggressive(false);
                    ender.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
                    ender.getBrain().eraseMemory(MemoryModuleType.ANGRY_AT);
                }
            }
        }
    }

    private static void tickUmbralStealthShroud(ServerLevel level, LivingEntity caster) {
        // Section 6.9 Shroud of Silence & Stealth:
        // Cloaks caster in 3-block obscuring umbral particles, blinds enemies within 3m, clears Warden anger, & enforces -60% detection range!
        level.sendParticles(ParticleTypes.SMOKE, caster.getX(), caster.getY(0.65D), caster.getZ(),
                8, 1.45D, 0.65D, 1.45D, 0.012D);
        level.sendParticles(
                ddraig.net.entropica.client.particle.TimedTintableParticleOption.linear(
                        ddraig.net.entropica.registry.ModParticles.TINTABLE_MIST.get(), 0x211A21, 26, 1.55F, 0.20F),
                caster.getX(), caster.getY(0.75D), caster.getZ(),
                6, 1.55D, 0.55D, 1.55D, 0.01D
        );
        if (level.getGameTime() % 16L == 0L) {
            SpellCombatReactionEngine.syncEntityBarrierState(level, caster, 0.0F, null);
        }
        for (Mob mob : level.getEntitiesOfClass(Mob.class, caster.getBoundingBox().inflate(24.0D))) {
            if (!mob.isAlive() || mob.isAlliedTo(caster)) continue;
            if (mob instanceof Warden warden) {
                warden.clearAnger(caster);
                if (warden.getTarget() == caster && mob.distanceToSqr(caster) > 9.0D) {
                    warden.setTarget(null);
                    warden.setAggressive(false);
                }
            }
            double distSq = mob.distanceToSqr(caster);
            if (distSq <= 9.0D && (mob instanceof Enemy || mob instanceof Monster || mob.getTarget() == caster)) {
                mob.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0, true, false));
            } else if (mob.getTarget() == caster
                    && !(caster instanceof SpellEidolonEntity eid && eid.getArchetype() == SpellEidolonEntity.TriadArchetype.DECOY)) {
                double baseFollow = mob.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE);
                double reducedFollow = Math.max(3.2D, baseFollow * 0.40D); // -60% hostile mob detection range!
                if (distSq > reducedFollow * reducedFollow) {
                    mob.setTarget(null);
                    mob.setAggressive(false);
                }
            }
        }
    }

    private static void tickUndeadNecroticShroud(ServerLevel level, LivingEntity caster, long now) {
        if (now % 16L == 0L) {
            SpellCombatReactionEngine.syncEntityBarrierState(level, caster, 0.0F, null);
            level.sendParticles(
                    TimedTintableParticleOption.linear(ModParticles.TINTABLE_WISP.get(), 0x5EE088, 28, 0.85F, 0.10F),
                    caster.getX(), caster.getY(0.65D), caster.getZ(),
                    4, 0.65D, 0.45D, 0.65D, 0.015D
            );
        }
        // Section 6.10 Necrotic Shroud: passive and hostile vanilla Undead mobs (zombies, skeletons, phantoms, drowned, etc.)
        // treat the caster as friendly unless directly provoked by the caster!
        for (Mob mob : level.getEntitiesOfClass(Mob.class, caster.getBoundingBox().inflate(20.0D), LivingEntity::isAlive)) {
            if (!mob.getType().is(EntityTypeTags.UNDEAD) || mob.getLastHurtByMob() == caster) continue;
            if (mob.getTarget() == caster || (mob instanceof NeutralMob neutral && neutral.isAngryAt(caster, level))) {
                if (mob instanceof NeutralMob neutral) {
                    neutral.stopBeingAngry();
                    neutral.setPersistentAngerTarget(null);
                }
                mob.setTarget(null);
                mob.setAggressive(false);
            }
        }
        // Drain 1 HP per second from all living hostile creatures within 3 blocks (distanceSq <= 9.0D)!
        if (now % 20L == 0L) {
            for (LivingEntity nearby : level.getEntitiesOfClass(LivingEntity.class, caster.getBoundingBox().inflate(3.0D), LivingEntity::isAlive)) {
                if (nearby == caster || nearby.getType().is(EntityTypeTags.UNDEAD)) continue;
                if (nearby.distanceToSqr(caster) > 9.0D) continue;
                if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(nearby, caster, true)) continue;
                boolean hostile = nearby instanceof Enemy
                        || (nearby instanceof Mob m && m.getTarget() == caster)
                        || nearby == caster.getLastHurtByMob()
                        || nearby == caster.getLastHurtMob();
                if (!hostile) continue;
                CompoundTag nearbyTag = EntityHelper.getPersistentData(nearby);
                if (now - nearbyTag.getLong(TAG_UNDEAD_SHROUD_DRAIN_TICK).orElse(-100L) < 20L) {
                    continue;
                }
                nearbyTag.putLong(TAG_UNDEAD_SHROUD_DRAIN_TICK, now);
                SpellCombatReactionEngine.hurtWithPureMateria(
                        level, nearby, level.damageSources().indirectMagic(caster, caster), 1.0F
                );
                level.sendParticles(ParticleTypes.SOUL, nearby.getX(), nearby.getY(0.65D), nearby.getZ(),
                        2, 0.15D, 0.2D, 0.15D, 0.02D);
                level.sendParticles(
                        TimedTintableParticleOption.linear(ModParticles.TINTABLE_WISP.get(), 0x5EE088, 22, 0.78F, 0.08F),
                        nearby.getX(), nearby.getY(0.75D), nearby.getZ(),
                        3, 0.18D, 0.22D, 0.18D, 0.02D
                );
            }
        }
    }

    public static double resolveAridSandstormDeflectRadius(double projectileSpeed) {
        return Math.max(4.0D, 2.8D + Math.max(0.0D, projectileSpeed));
    }

    private static void tickAridSandstormVeil(ServerLevel level, LivingEntity caster, long now) {
        // 1. Swirling #C2B28F desert sandstorm veil particles & barrier state sync
        if (now % 16L == 0L) {
            SpellCombatReactionEngine.syncEntityBarrierState(level, caster, 0.0F, null);
        }
        if (now % 4L == 0L) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
                    caster.getX(), caster.getY(0.75D), caster.getZ(), 4, 0.48D, 0.55D, 0.48D, 0.03D);
            level.sendParticles(TimedTintableParticleOption.linear(ModParticles.TINTABLE_MIST.get(), 0xC2B28F, 22, 1.05F, 0.12F),
                    caster.getX(), caster.getY(0.80D), caster.getZ(), 2, 0.45D, 0.45D, 0.45D, 0.015D);
        }

        // 2. Every-tick velocity-aware deflection of incoming hostile arrows & physical projectiles!
        Vec3 casterCenter = caster.getBoundingBox().getCenter();
        for (Projectile proj : level.getEntitiesOfClass(Projectile.class, caster.getBoundingBox().inflate(7.5D))) {
            if (!proj.isAlive() || proj.getOwner() == caster || proj.onGround()) continue;
            if (proj instanceof ddraig.net.entropica.entity.projectile.SpellProjectileEntity) continue;
            if (proj.getOwner() instanceof LivingEntity ownerLiv
                    && (ownerLiv.isAlliedTo(caster) || SpellExecutionEngine.isFriendlyAllyForOasis(caster, ownerLiv))) {
                continue;
            }
            CompoundTag pTag = EntityHelper.getPersistentData(proj);
            if (pTag.getBoolean("SpellAridSandstormBlownOff").orElse(false)) continue;

            Vec3 vel = proj.getDeltaMovement();
            double arrowSpeed = vel.length();
            double deflectRadius = resolveAridSandstormDeflectRadius(arrowSpeed);
            double deflectRadSq = deflectRadius * deflectRadius;
            Vec3 projPos = proj.position();
            Vec3 toCaster = casterCenter.subtract(projPos);
            double segLenSq = vel.lengthSqr();
            boolean approaching = segLenSq > 0.0025D && vel.dot(toCaster) > 0.0D;
            double t = segLenSq > 1.0E-6D ? Math.clamp(toCaster.dot(vel) / segLenSq, 0.0D, 1.0D) : 0.0D;
            Vec3 closestPt = projPos.add(vel.scale(t));
            double minDistSq = Math.min(toCaster.lengthSqr(), casterCenter.distanceToSqr(closestPt));
            if ((approaching || toCaster.lengthSqr() <= 6.25D) && minDistSq <= deflectRadSq) {
                pTag.putBoolean("SpellAridSandstormBlownOff", true);
                Vec3 awayHoriz = new Vec3(-toCaster.x, 0.0D, -toCaster.z);
                Vec3 awayUnit = awayHoriz.lengthSqr() > 1.0E-4D ? awayHoriz.normalize() : new Vec3(1.0D, 0.0D, 0.0D);
                Vec3 side = new Vec3(-vel.z, 0.0D, vel.x);
                if (side.lengthSqr() < 1.0E-4D) {
                    side = new Vec3(-awayUnit.z, 0.0D, awayUnit.x);
                }
                side = side.normalize();
                double sideDot = side.dot(awayHoriz);
                double sign = Math.abs(sideDot) > 1.0E-4D
                        ? (sideDot >= 0.0D ? 1.0D : -1.0D)
                        : (level.random.nextBoolean() ? 1.0D : -1.0D);
                Vec3 lateralGust = side.scale(sign * Math.max(0.95D, arrowSpeed * 0.45D));
                Vec3 blown = toCaster.lengthSqr() <= 12.25D
                        ? awayUnit.scale(0.55D).add(lateralGust).add(0.0D, 0.36D, 0.0D)
                        : vel.scale(0.25D).add(awayUnit.scale(0.35D)).add(lateralGust).add(0.0D, 0.34D, 0.0D);
                proj.setDeltaMovement(blown);
                proj.hasImpulse = true;
                proj.hurtMarked = true;
                level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
                        proj.getX(), proj.getY(), proj.getZ(), 10, 0.20D, 0.20D, 0.20D, 0.06D);
                level.playSound(null, proj.blockPosition(), SoundEvents.SAND_STEP, SoundSource.PLAYERS, 0.75F, 1.35F);
            }
        }

        // 3. Every-tick temporary 3x3 dry sandstone crusts underfoot when walking over water surfaces,
        //    crumbling cleanly back into water after 4.5s (90 ticks) so rivers/oceans are never permanently griefed!
        BlockPos feetBelow = caster.blockPosition().below();
        Map<BlockPos, BlockState> crustSaved = new HashMap<>();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos p = feetBelow.offset(dx, 0, dz);
                BlockState bs = level.getBlockState(p);
                if (bs.is(Blocks.WATER) && level.getBlockState(p.above()).isAir()) {
                    crustSaved.put(p.immutable(), bs);
                    level.setBlockAndUpdate(p, Blocks.SANDSTONE.defaultBlockState());
                }
            }
        }
        if (!crustSaved.isEmpty()) {
            level.playSound(null, feetBelow, SoundEvents.SAND_PLACE, SoundSource.PLAYERS, 0.45F, 1.20F);
            registerZone(level, new ActiveSpellZone(
                    caster, Vec3.atCenterOf(feetBelow), 2.0D, 90, now, null, null, EssenceType.ARID, 1.0F,
                    (srv, zone, elapsed) -> {
                        if (elapsed < zone.maxDurationTicks) {
                            return true;
                        }
                        // Hold crust slightly longer if a Sandstorm Veil walker is still standing right on top of it!
                        AABB standBox = new AABB(feetBelow).inflate(1.6D, 2.2D, 1.6D);
                        long curNow = srv.getGameTime();
                        boolean stillOccupied = !srv.getEntitiesOfClass(LivingEntity.class, standBox, e ->
                                e.isAlive() && EntityHelper.getPersistentData(e).getLong(TAG_ARID_SHROUD_UNTIL).orElse(0L) > curNow
                        ).isEmpty();
                        if (stillOccupied && elapsed < 260) {
                            return true;
                        }
                        for (Map.Entry<BlockPos, BlockState> entry : crustSaved.entrySet()) {
                            BlockPos cp = entry.getKey();
                            if (srv.getBlockState(cp).is(Blocks.SANDSTONE)) {
                                srv.setBlockAndUpdate(cp, entry.getValue());
                                srv.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
                                        cp.getX() + 0.5D, cp.getY() + 0.9D, cp.getZ() + 0.5D, 5, 0.25D, 0.1D, 0.25D, 0.02D);
                            }
                        }
                        return false;
                    }
            ));
        }

        // 4. Enforce -50% mob detection range cut on unprovoked distant mobs
        if (now % 4L == 0L) {
            for (Mob mob : level.getEntitiesOfClass(Mob.class, caster.getBoundingBox().inflate(24.0D), LivingEntity::isAlive)) {
                if (mob.getTarget() == caster && mob.getLastHurtByMob() != caster && caster.getLastHurtMob() != mob) {
                    double baseFollow = Math.max(8.0D, mob.getAttributeValue(Attributes.FOLLOW_RANGE));
                    double reducedFollow = baseFollow * 0.50D;
                    if (mob.distanceToSqr(caster) > reducedFollow * reducedFollow) {
                        mob.setTarget(null);
                        mob.setAggressive(false);
                        mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
                        mob.getBrain().eraseMemory(MemoryModuleType.ANGRY_AT);
                    }
                }
            }
        }
    }

    private static void tickMagmaIgneousMantle(ServerLevel level, LivingEntity caster, long now) {
        caster.clearFire();
        caster.setTicksFrozen(0);
        // Maintain +4 Armor, +50% knockback resistance, and minor -10% movement speed penalty continuously while active!
        // (4.0m snow/ice melting and <= 1.5m adjacent water source vaporization run every 2 ticks via MagmaSpellMutationHandler.radiateIgneousMantleHeat.)
        SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(caster, level, 4.0D, 0.0D, 0.50D, -0.10D, 16L);
        if (now % 16L == 0L) {
            SpellCombatReactionEngine.syncEntityBarrierState(level, caster, 0.0F, null);
        }
        if (now % 8L == 0L) {
            level.sendParticles(ParticleTypes.DRIPPING_LAVA, caster.getX(), caster.getY(0.65D), caster.getZ(),
                    2, 0.35D, 0.35D, 0.35D, 0.01D);
        }
    }

    private static void tickOvergrowthEarthRootBastion(ServerLevel level, LivingEntity caster, CompoundTag tag, long now) {
        double lx = tag.getDouble(TAG_OVERGROWTH_LAST_X).orElse(caster.getX());
        double lz = tag.getDouble(TAG_OVERGROWTH_LAST_Z).orElse(caster.getZ());
        double movedSq = (caster.getX() - lx) * (caster.getX() - lx) + (caster.getZ() - lz) * (caster.getZ() - lz);
        tag.putDouble(TAG_OVERGROWTH_LAST_X, caster.getX());
        tag.putDouble(TAG_OVERGROWTH_LAST_Z, caster.getZ());
        SpellCombatReactionEngine.syncEntityBarrierState(level, caster, 0.0F, null);

        if (movedSq <= 0.0025D && caster.onGround()) {
            int still = Math.min(40, tag.getInt(TAG_OVERGROWTH_STILL_TICKS).orElse(0) + 4);
            tag.putInt(TAG_OVERGROWTH_STILL_TICKS, still);
            if (still >= 40) {
                // Rooted into the earth after standing still for 2.0s: +8 Armor, +85% KB resistance & 1.0 HP/s regeneration!
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(caster, level, 8.0D, 0.0D, 0.85D, 0.0D, 12L);
                if (now % 20L == 0L) {
                    SpellCombatReactionEngine.notifyMagicalHeal(caster, 1.0F);
                    caster.heal(1.0F);
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER, caster.getX(), caster.getY(0.5D), caster.getZ(),
                            4, 0.35D, 0.25D, 0.35D, 0.02D);
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_LEAF.get(), 0x1A5923, 22, 0.95F, 0.05F),
                            caster.getX(), caster.getY() + 0.12D, caster.getZ(), 3, 0.38D, 0.12D, 0.38D, 0.015D
                    );
                }
            }
        } else {
            if (tag.getInt(TAG_OVERGROWTH_STILL_TICKS).orElse(0) >= 40) {
                // Immediately release the +8 Armor root buff the moment movement resumes!
                SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(caster, level, 0.0D, 0.0D, 0.0D, 0.0D, 1L);
            }
            tag.putInt(TAG_OVERGROWTH_STILL_TICKS, 0);
        }
    }

    private static void tickDustChalkVeil(ServerLevel level, LivingEntity caster, long now) {
        if (caster.isOnFire() || caster.getRemainingFireTicks() > 0) {
            caster.clearFire();
        }
        if (now % 4L == 0L) {
            SpellCombatReactionEngine.syncEntityBarrierState(level, caster, 0.0F, null);
        }
        if (now % 2L == 0L) {
            level.sendParticles(
                    TimedTintableParticleOption.linear(ModParticles.TINTABLE_MIST.get(), 0xC2B28F, 22, 0.90F, 0.14F),
                    caster.getX(), caster.getY(0.65D), caster.getZ(), 2, 0.42D, 0.48D, 0.42D, 0.015D
            );
            level.sendParticles(
                    new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SANDSTONE.defaultBlockState()),
                    caster.getX(), caster.getY(0.85D), caster.getZ(), 2, 0.40D, 0.45D, 0.40D, 0.01D
            );
        }

        // Deflect incoming hostile arrows & physical darts outward in a swirling #C2B28F chalk gust!
        for (Projectile proj : level.getEntitiesOfClass(Projectile.class, caster.getBoundingBox().inflate(3.0D))) {
            Entity owner = proj.getOwner();
            if (owner == caster || (owner != null && caster.isAlliedTo(owner))) continue;
            if (proj instanceof AbstractArrow) {
                Vec3 away = proj.position().subtract(caster.getBoundingBox().getCenter());
                Vec3 dir = away.lengthSqr() > 1.0E-4D ? away.normalize() : new Vec3(0.0D, 0.45D, 0.0D);
                double spd = Math.max(0.85D, proj.getDeltaMovement().length());
                Vec3 deflect = new Vec3(
                        dir.x * spd + (level.random.nextDouble() - 0.5D) * 0.45D,
                        Math.max(0.28D, dir.y * 0.55D),
                        dir.z * spd + (level.random.nextDouble() - 0.5D) * 0.45D
                );
                proj.setDeltaMovement(deflect);
                proj.hasImpulse = true;
                level.sendParticles(ParticleTypes.POOF, proj.getX(), proj.getY(), proj.getZ(), 3, 0.12D, 0.12D, 0.12D, 0.03D);
            }
        }

        // Automatically snuff out torches & fires within 3 blocks & cut hostile mob detection range by an exact 60%!
        if (now % 10L == 0L) {
            ddraig.net.entropica.spell.mutation.element.DustSpellMutationHandler.snuffTorchesAndFiresPublic(
                    level, caster.blockPosition(), 3
            );
        }
        if (now % 4L == 0L) {
            for (Mob mob : level.getEntitiesOfClass(Mob.class, caster.getBoundingBox().inflate(32.0D), LivingEntity::isAlive)) {
                if (mob.getLastHurtByMob() == caster) continue;
                double baseRange = Math.max(8.0D, mob.getAttributeValue(Attributes.FOLLOW_RANGE));
                double reducedRange = baseRange * 0.40D; // Exact 60% detection range cut!
                if (mob.distanceToSqr(caster) > reducedRange * reducedRange) {
                    if (mob.getTarget() == caster) {
                        mob.setTarget(null);
                        mob.setAggressive(false);
                        mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
                        mob.getBrain().eraseMemory(MemoryModuleType.ANGRY_AT);
                    }
                    if (mob instanceof Warden warden) {
                        warden.clearAnger(caster);
                    }
                }
            }
        }
    }

    private static void tickSporeCloudMantle(ServerLevel level, LivingEntity caster, CompoundTag tag, long now) {
        caster.removeEffect(MobEffects.POISON);
        caster.removeEffect(MobEffects.NAUSEA);
        if (now % 4L == 0L) {
            SpellCombatReactionEngine.syncEntityBarrierState(level, caster, 0.0F, null);
        }
        if (now % 3L == 0L) {
            int dualRgb = ((now / 3L) % 2L == 0L) ? 0x1A5923 : 0xA88654;
            level.sendParticles(
                    TimedTintableParticleOption.linear(ModParticles.TINTABLE_SPORE.get(), dualRgb, 24, 0.85F, 0.08F),
                    caster.getX(), caster.getY(0.65D), caster.getZ(), 2, 0.42D, 0.48D, 0.42D, 0.015D
            );
            level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                    caster.getX(), caster.getY(0.85D), caster.getZ(), 1, 0.40D, 0.45D, 0.40D, 0.01D);
        }

        BlockPos feet = caster.blockPosition();
        BlockPos below = feet.below();
        BlockPos onPos = caster.getOnPos();
        if (level.getBlockState(below).is(Blocks.MYCELIUM) || level.getBlockState(onPos).is(Blocks.MYCELIUM)) {
            // Exact +30% movement speed boost when walking on Mycelium!
            SpellCombatReactionEngine.applyTimedMovementSpeedBoost(caster, level, 0.30D, 25L);
        } else {
            SpellCombatReactionEngine.clearMovementSpeedBoost(caster);
        }

        // Leaves a trail of small edible mushrooms underfoot as the caster walks across fertile blocks!
        if (caster.onGround() && tag.getLong(TAG_SPORE_LAST_TRAIL_POS).orElse(Long.MIN_VALUE) != feet.asLong()) {
            tag.putLong(TAG_SPORE_LAST_TRAIL_POS, feet.asLong());
            if (level.random.nextFloat() < 0.48F) {
                ddraig.net.entropica.spell.mutation.element.SporeSpellMutationHandler.trySproutSingleFootstepMushroomPublic(
                        level, feet
                );
            }
        }
    }

    public static void grantArcane3DFlight(LivingEntity target, int durationTicks) {
        CompoundTag tag = EntityHelper.getPersistentData(target);
        long now = target.level().getGameTime();
        EssenceType inferred = null;
        int inferredTier = tag.getInt(TAG_ARCANE_WING_TIER).orElse(7);
        if (tag.getLong(TAG_ENTROPICA_SHROUD_UNTIL).orElse(0L) > now) {
            inferred = EssenceType.ENTROPICA;
            inferredTier = 10;
        } else if (tag.getLong(TAG_APOTHEOSIS_SHROUD_UNTIL).orElse(0L) > now) {
            inferred = EssenceType.APOTHEOSIS;
            inferredTier = 10;
        } else if (tag.getLong(TAG_EMPYREAN_SHROUD_UNTIL).orElse(0L) > now) {
            inferred = EssenceType.EMPYREAN;
            inferredTier = 9;
        } else if (tag.getLong(TAG_CELESTIAL_SHROUD_UNTIL).orElse(0L) > now) {
            inferred = EssenceType.CELESTIAL;
            inferredTier = 8;
        } else if (tag.getLong(TAG_AETHER_SHROUD_UNTIL).orElse(0L) > now || tag.getLong(TAG_AETHER_AEGIS_UNTIL).orElse(0L) > now) {
            inferred = EssenceType.AETHER;
            inferredTier = 8;
        } else if (tag.contains(TAG_ARCANE_WING_PRIMARY)) {
            inferred = ddraig.net.entropica.spell.vfx.SpellParticleHelper.fromOrdinal(
                    tag.getInt(TAG_ARCANE_WING_PRIMARY).orElse(EssenceType.AIR.ordinal())
            );
        }
        EssenceType existingSec = tag.getInt(TAG_ARCANE_WING_SECONDARY).orElse(-1) >= 0
                ? ddraig.net.entropica.spell.vfx.SpellParticleHelper.fromOrdinal(tag.getInt(TAG_ARCANE_WING_SECONDARY).orElse(0))
                : null;
        grantArcane3DFlight(target, durationTicks, inferred != null ? inferred : EssenceType.AIR, existingSec, inferredTier, false);
    }

    public static void grantArcane3DFlight(
            LivingEntity target,
            int durationTicks,
            @Nullable EssenceType primaryMateria,
            @Nullable EssenceType secondaryMateria,
            int potencyTier,
            boolean activateFlyingImmediately
    ) {
        long now = target.level().getGameTime();
        CompoundTag tag = EntityHelper.getPersistentData(target);
        int appliedDuration = Math.max(20, durationTicks);
        long newUntil = Math.max(tag.getLong(TAG_ARCANE_3D_FLIGHT_UNTIL).orElse(0L), now + appliedDuration);
        int remaining = (int) Math.min(Integer.MAX_VALUE, newUntil - now);

        EssenceType pMat = primaryMateria != null ? primaryMateria : EssenceType.REGULAR;
        EssenceType sMat = (secondaryMateria != null && secondaryMateria != pMat && secondaryMateria != EssenceType.REGULAR)
                ? secondaryMateria
                : null;
        int clampedTier = Math.clamp(potencyTier, 1, 10);

        tag.putLong(TAG_ARCANE_3D_FLIGHT_UNTIL, newUntil);
        tag.putBoolean(TAG_ARCANE_WINGS_ACTIVE, true);
        tag.putInt(TAG_ARCANE_WING_PRIMARY, pMat.ordinal());
        tag.putInt(TAG_ARCANE_WING_SECONDARY, sMat != null ? sMat.ordinal() : -1);
        tag.putInt(TAG_ARCANE_WING_TIER, clampedTier);
        target.resetFallDistance();

        if (target instanceof net.minecraft.server.level.ServerPlayer sp) {
            boolean dirty = false;
            if (!sp.getAbilities().mayfly) {
                sp.getAbilities().mayfly = true;
                tag.putBoolean(TAG_GRANTED_MAYFLY, true);
                dirty = true;
            }
            if (activateFlyingImmediately && !sp.isSpectator() && !sp.getAbilities().flying) {
                sp.getAbilities().flying = true;
                dirty = true;
            }
            if (dirty) {
                sp.onUpdateAbilities();
            }
        }

        if (target.level() instanceof ServerLevel srv) {
            ddraig.net.entropica.spell.vfx.ArcaneWingsClientManager.broadcastWings(srv, target, remaining, pMat, sMat, clampedTier);
        }
    }

    public static void grantPartyAbsorption(ServerLevel level, @Nullable LivingEntity caster, float amount, float maxCap, double radius) {
        if (amount <= 0.0F || caster == null) return;
        for (LivingEntity ent : level.getEntitiesOfClass(LivingEntity.class, caster.getBoundingBox().inflate(radius), LivingEntity::isAlive)) {
            if (ent == caster
                    || ent.isAlliedTo(caster)
                    || (caster instanceof net.minecraft.world.entity.player.Player && ent instanceof net.minecraft.world.entity.player.Player)
                    || (ent instanceof SpellEidolonEntity eid && eid.isFriendlyTo(caster))) {
                if (ent instanceof Monster && ent != caster) continue;
                ent.setAbsorptionAmount(Math.min(maxCap, ent.getAbsorptionAmount() + amount));
            }
        }
    }

    public static void spawnTypedEssenceOrb(ServerLevel level, Vec3 pos, EssenceType type, int tier) {
        net.minecraft.world.item.Item base = tier >= 3 ? ddraig.net.entropica.registry.ModItems.STRONG_ESSENCE.get()
                : (tier == 2 ? ddraig.net.entropica.registry.ModItems.AVERAGE_ESSENCE.get()
                : ddraig.net.entropica.registry.ModItems.WEAK_ESSENCE.get());
        net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(base, 1);
        ddraig.net.entropica.item.EssenceItem.setEssenceType(stack, type);
        ItemEntity drop = new ItemEntity(level, pos.x, pos.y + 0.35D, pos.z, stack);
        drop.setDefaultPickUpDelay();
        level.addFreshEntity(drop);
    }

    private static void snuffTorchesInRadius(ServerLevel level, BlockPos center, int radius, boolean douseFires) {
        int r = Math.min(8, Math.max(1, radius));
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-r, -1, -r), center.offset(r, 2, r))) {
            BlockState bs = level.getBlockState(p);
            if (bs.is(Blocks.TORCH) || bs.is(Blocks.WALL_TORCH) || bs.is(Blocks.SOUL_TORCH) || bs.is(Blocks.SOUL_WALL_TORCH)) {
                level.destroyBlock(p, true);
            } else if (douseFires && bs.getBlock() instanceof net.minecraft.world.level.block.BaseFireBlock) {
                level.removeBlock(p, false);
            }
        }
    }

    private static void dampenMobDetection(ServerLevel level, LivingEntity shrouded, double maxDetectDistSq) {
        for (Mob mob : level.getEntitiesOfClass(Mob.class, shrouded.getBoundingBox().inflate(20.0D))) {
            if (mob.getTarget() == shrouded && mob.distanceToSqr(shrouded) > maxDetectDistSq) {
                mob.setTarget(null);
            }
            if (mob instanceof Warden warden && mob.distanceToSqr(shrouded) > maxDetectDistSq) {
                warden.clearAnger(shrouded);
            }
        }
    }

    private static void tickApexEschatonSingularityStates(ServerLevel level, LivingEntity living, CompoundTag tag, long now) {
        // #48 Aether Transcendent Firmament Quintessence Shroud, Aegis & Orbit
        if (tag.getLong(TAG_AETHER_SHROUD_UNTIL).orElse(0L) > now) {
            SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 10.0D, 5.0D, 0.0D, 0.0D, 16L);
            living.resetFallDistance();
            living.setAirSupply(living.getMaxAirSupply());
            living.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false));
            grantArcane3DFlight(living, 14);
            if (now % 10L == 0L) {
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
            }
            for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(4.0D))) {
                if (proj.getOwner() == living || proj instanceof ddraig.net.entropica.entity.projectile.SpellProjectileEntity) continue;
                if (proj.getOwner() instanceof LivingEntity pOwner && SpellExecutionEngine.isFriendlyAllyForOasis(living, pOwner)) continue;
                level.sendParticles(
                        TimedTintableParticleOption.linear(ModParticles.TINTABLE_MIST.get(), 0x773214, 18, 0.85F, 0.04F),
                        proj.getX(), proj.getY(), proj.getZ(), 4, 0.10D, 0.10D, 0.10D, 0.02D
                );
                level.sendParticles(ParticleTypes.ASH, proj.getX(), proj.getY(), proj.getZ(), 6, 0.10D, 0.10D, 0.10D, 0.02D);
                proj.discard();
            }
            if (now % 12L == 0L) {
                // -80% hostile mob detection range (~3.2m aggro drop)!
                for (Mob mob : level.getEntitiesOfClass(Mob.class, living.getBoundingBox().inflate(20.0D))) {
                    if (mob.isAlive() && mob.getTarget() == living && mob.distanceToSqr(living) > 10.24D) {
                        mob.setTarget(null);
                    }
                }
            }
            if (now % 16L == 0L) {
                for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(6.0D))) {
                    if (foe == living || !foe.isAlive() || SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, living, true)) continue;
                    if (foe instanceof Monster || foe == living.getLastHurtMob()) {
                        foe.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 26, 0, true, true));
                        foe.setDeltaMovement(foe.getDeltaMovement().x, Math.max(foe.getDeltaMovement().y, 0.18D), foe.getDeltaMovement().z);
                        foe.hasImpulse = true;
                        level.sendParticles(
                                TimedTintableParticleOption.linear(ModParticles.TINTABLE_WISP.get(), 0xA88654, 18, 0.82F, 0.05F),
                                foe.getX(), foe.getY(0.65D), foe.getZ(), 3, 0.22D, 0.20D, 0.22D, 0.02D
                        );
                    }
                }
            }
        } else if (tag.getLong(TAG_AETHER_AEGIS_UNTIL).orElse(0L) > now) {
            SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 10.0D, 5.0D, 0.0D, 0.0D, 16L);
            living.resetFallDistance();
            living.setAirSupply(living.getMaxAirSupply());
            living.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false));
            grantArcane3DFlight(living, 14);
            if (now % 10L == 0L) {
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
            }
        }
        if (tag.getLong(TAG_AETHER_ORBIT_UNTIL).orElse(0L) > now) {
            for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(3.2D))) {
                if (proj.getOwner() == living || proj instanceof ddraig.net.entropica.entity.projectile.SpellProjectileEntity) continue;
                if (proj.getOwner() instanceof LivingEntity pOwner && SpellExecutionEngine.isFriendlyAllyForOasis(living, pOwner)) continue;
                level.sendParticles(
                        TimedTintableParticleOption.linear(ModParticles.TINTABLE_SPARKLE.get(), 0xA88654, 18, 0.85F, 0.04F),
                        proj.getX(), proj.getY(), proj.getZ(), 5, 0.10D, 0.10D, 0.10D, 0.03D
                );
                proj.discard();
            }
            // Autonomous retaliatory quad-elemental homing darts against nearby hostiles (-2 armor shred + true Aether Materia damage)!
            if (now % 24L == 0L) {
                for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(10.0D))) {
                    if (foe == living || !foe.isAlive() || SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, living, true)) continue;
                    if (foe instanceof Monster || foe == living.getLastHurtMob()) {
                        ddraig.net.entropica.entity.projectile.SpellProjectileEntity.releaseOrbitingProjectilesToward(level, living, foe, 1);
                        EssenceType quadSec = switch ((int) ((now / 24L) & 3L)) {
                            case 0 -> EssenceType.AIR;
                            case 1 -> EssenceType.EARTH;
                            case 2 -> EssenceType.WATER;
                            default -> EssenceType.NETHER;
                        };
                        ddraig.net.entropica.spell.vfx.SpellWorldVfxManager.broadcastChainArc(
                                level, living.getEyePosition(), foe.getEyePosition(), EssenceType.AETHER, quadSec, 6
                        );
                        SpellCombatReactionEngine.applyTimedAttributeShred(foe, level, 2.0D, 0.0D, 120L);
                        SpellCombatReactionEngine.hurtWithAetherMateriaAdvantage(level, foe, living, 4.0F, true, false);
                        break;
                    }
                }
            }
        }

        // #49 Entropic Abyssal Event Horizon Mantle & Apex Entropic Shroud
        if (tag.getLong(TAG_ENTROPIC_SHROUD_UNTIL).orElse(0L) > now) {
            SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 10.0D, 5.0D, 0.0D, 0.0D, 16L);
            living.removeEffect(MobEffects.WITHER);
            living.removeEffect(MobEffects.POISON);
            living.removeEffect(MobEffects.BLINDNESS);
            living.removeEffect(MobEffects.DARKNESS);
            if (now % 10L == 0L) {
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
            }
            for (AbstractArrow arrow : level.getEntitiesOfClass(AbstractArrow.class, living.getBoundingBox().inflate(4.0D))) {
                if (arrow.getOwner() == living) continue;
                if (arrow.getOwner() instanceof LivingEntity pOwner && SpellExecutionEngine.isFriendlyAllyForOasis(living, pOwner)) continue;
                level.sendParticles(
                        TimedTintableParticleOption.linear(ModParticles.TINTABLE_MIST.get(), 0x211A21, 18, 0.85F, 0.04F),
                        arrow.getX(), arrow.getY(), arrow.getZ(), 5, 0.10D, 0.10D, 0.10D, 0.02D
                );
                level.sendParticles(ParticleTypes.ASH, arrow.getX(), arrow.getY(), arrow.getZ(), 6, 0.10D, 0.10D, 0.10D, 0.02D);
                arrow.discard();
            }
            if (now % 12L == 0L) {
                snuffTorchesInRadius(level, living.blockPosition(), 6, false);
                // -80% hostile mob detection range (~3.2m aggro drop)!
                for (Mob mob : level.getEntitiesOfClass(Mob.class, living.getBoundingBox().inflate(20.0D))) {
                    if (mob.isAlive() && mob.getTarget() == living && mob.distanceToSqr(living) > 10.24D) {
                        mob.setTarget(null);
                    }
                }
            }
            if (now % 20L == 0L) {
                float drained = 0.0F;
                for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(6.0D))) {
                    if (foe == living || !foe.isAlive() || SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, living, true)) continue;
                    if (foe instanceof Monster || foe == living.getLastHurtMob()) {
                        if (foe.hurtServer(level, level.damageSources().fellOutOfWorld(), 3.0F)) {
                            drained += 3.0F;
                            level.sendParticles(
                                    TimedTintableParticleOption.linear(ModParticles.TINTABLE_BLOOD.get(), 0x8A0303, 18, 0.85F, 0.04F),
                                    foe.getX(), foe.getY(0.7D), foe.getZ(), 5, 0.22D, 0.25D, 0.22D, 0.03D
                            );
                        }
                    }
                }
                if (drained > 0.0F) {
                    SpellCombatReactionEngine.notifyMagicalHeal(living, drained);
                    living.heal(drained);
                }
            }
        } else if (tag.getLong(TAG_ENTROPIC_LIFESTEAL_SHROUD_UNTIL).orElse(0L) > now) {
            SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 10.0D, 5.0D, 0.0D, 0.0D, 16L);
            living.removeEffect(MobEffects.WITHER);
            living.removeEffect(MobEffects.POISON);
            living.removeEffect(MobEffects.BLINDNESS);
            if (now % 10L == 0L) {
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
            }
        }

        // #50 Celestial Holy Supernova Shroud, Ascendance Shroud & White-Hole Star Orbit
        if (tag.getLong(TAG_CELESTIAL_SHROUD_UNTIL).orElse(0L) > now) {
            SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 10.0D, 5.0D, 0.0D, 0.0D, 16L);
            living.removeEffect(MobEffects.WITHER);
            living.removeEffect(MobEffects.POISON);
            living.removeEffect(MobEffects.BLINDNESS);
            living.removeEffect(MobEffects.DARKNESS);
            if (now % 10L == 0L) {
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
            }
            for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(4.0D))) {
                if (proj.getOwner() == living || proj instanceof ddraig.net.entropica.entity.projectile.SpellProjectileEntity) continue;
                if (proj.getOwner() instanceof LivingEntity pOwner && SpellExecutionEngine.isFriendlyAllyForOasis(living, pOwner)) continue;
                level.sendParticles(
                        TimedTintableParticleOption.linear(ModParticles.TINTABLE_SPARKLE.get(), 0xFFEA78, 20, 0.90F, 0.05F),
                        proj.getX(), proj.getY(), proj.getZ(), 5, 0.12D, 0.12D, 0.12D, 0.03D
                );
                level.sendParticles(
                        TimedTintableParticleOption.linear(ModParticles.TINTABLE_MIST.get(), 0xFF6B9D, 18, 0.85F, 0.04F),
                        proj.getX(), proj.getY(), proj.getZ(), 4, 0.12D, 0.12D, 0.12D, 0.02D
                );
                proj.discard();
                SpellCombatReactionEngine.notifyMagicalHeal(living, 2.0F);
                living.heal(2.0F);
            }
            if (now % 12L == 0L) {
                // -80% hostile mob detection range (~3.2m aggro drop — mobs are blinded and awe-struck)!
                for (Mob mob : level.getEntitiesOfClass(Mob.class, living.getBoundingBox().inflate(20.0D))) {
                    if (mob.isAlive() && mob.getTarget() == living && mob.distanceToSqr(living) > 10.24D) {
                        mob.setTarget(null);
                    }
                }
            }
        } else if (tag.getLong(TAG_CELESTIAL_ASCENDANCE_UNTIL).orElse(0L) > now) {
            SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 10.0D, 5.0D, 0.0D, 0.0D, 16L);
            living.removeEffect(MobEffects.WITHER);
            living.removeEffect(MobEffects.POISON);
            living.removeEffect(MobEffects.BLINDNESS);
            if (now % 10L == 0L) {
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
            }
        }
        if (tag.getLong(TAG_CELESTIAL_ORBIT_UNTIL).orElse(0L) > now) {
            for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(3.2D))) {
                if (proj.getOwner() == living || proj instanceof ddraig.net.entropica.entity.projectile.SpellProjectileEntity) continue;
                if (proj.getOwner() instanceof LivingEntity pOwner && SpellExecutionEngine.isFriendlyAllyForOasis(living, pOwner)) continue;
                level.sendParticles(
                        TimedTintableParticleOption.linear(ModParticles.TINTABLE_SPARKLE.get(), 0xFFEA78, 18, 0.88F, 0.04F),
                        proj.getX(), proj.getY(), proj.getZ(), 5, 0.10D, 0.10D, 0.10D, 0.03D
                );
                proj.discard();
                SpellCombatReactionEngine.notifyMagicalHeal(living, 1.5F);
                living.heal(1.5F);
            }
            // Autonomous retaliatory starlight darts bypassing armor & blinding attackers!
            if (now % 24L == 0L) {
                for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(10.0D))) {
                    if (foe == living || !foe.isAlive() || SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, living, true)) continue;
                    if (foe instanceof Monster || foe == living.getLastHurtMob() || foe == living.getLastHurtByMob()) {
                        ddraig.net.entropica.entity.projectile.SpellProjectileEntity.releaseOrbitingProjectilesToward(level, living, foe, 1);
                        EssenceType quadSec = switch ((int) ((now / 24L) & 3L)) {
                            case 0 -> EssenceType.RADIANT;
                            case 1 -> EssenceType.VITAE;
                            case 2 -> EssenceType.NATURE;
                            default -> EssenceType.AIR;
                        };
                        ddraig.net.entropica.spell.vfx.SpellWorldVfxManager.broadcastChainArc(
                                level, living.getEyePosition(), foe.getEyePosition(), EssenceType.CELESTIAL, quadSec, 6
                        );
                        foe.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0));
                        SpellCombatReactionEngine.hurtWithCelestialMateriaAdvantage(level, foe, living, 4.10F, true, false);
                        break;
                    }
                }
            }
            if (now % 60L == 0L) {
                // 4m pranic aura healing adjacent allies for 1 heart (2.0 HP) every 3.0 seconds!
                for (LivingEntity ally : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(4.0D), LivingEntity::isAlive)) {
                    if (ally instanceof Monster && ally != living) continue;
                    if (ally == living || ally.isAlliedTo(living)
                            || ally instanceof net.minecraft.world.entity.player.Player
                            || (ally instanceof SpellEidolonEntity eid && eid.isFriendlyTo(living))) {
                        SpellCombatReactionEngine.notifyMagicalHeal(ally, 2.0F);
                        ally.heal(2.0F);
                        level.sendParticles(
                                TimedTintableParticleOption.linear(ModParticles.TINTABLE_SPARKLE.get(), 0xFF6B9D, 18, 0.85F, 0.04F),
                                ally.getX(), ally.getY(0.9D), ally.getZ(), 4, 0.25D, 0.25D, 0.25D, 0.02D
                        );
                    }
                }
            }
        }

        // #51 Prismatic Chromatic Dispersion Aura & Kaleidoscope Orbit
        if (tag.getLong(TAG_PRISMATIC_SHROUD_UNTIL).orElse(0L) > now) {
            living.clearFire();
            living.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, true, false));
            living.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false));
            living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30, 0, true, false));
            living.resetFallDistance();
            if (now % 40L == 0L) {
                ddraig.net.entropica.spell.vfx.SpellWorldVfxManager.broadcastArcaneSeal(
                        level, living.position().add(0.0D, 0.05D, 0.0D), 5.0D, EssenceType.PRISMATIC, EssenceType.RADIANT, 36, 4
                );
                for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(5.0D), LivingEntity::isAlive)) {
                    if (foe == living || SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, living, true)) continue;
                    Set<EssenceType> affs = SpellCombatReactionEngine.resolveEntityAffinities(foe);
                    boolean undeadBlightOrCorrupt = foe.getType().is(EntityTypeTags.UNDEAD)
                            || affs.contains(EssenceType.UNDEAD)
                            || affs.contains(EssenceType.BLIGHT)
                            || affs.contains(EssenceType.SOULFIRE)
                            || affs.contains(EssenceType.BLOOD)
                            || EntityHelper.getPersistentData(foe).getLong(TAG_BLIGHT_CHAIN_MARK_UNTIL).orElse(0L) > now;
                    if (undeadBlightOrCorrupt) {
                        SpellCombatReactionEngine.hurtWithPrismaticMateriaAdvantage(level, foe, living, 4.5F, false, true);
                        foe.igniteForSeconds(3);
                        level.sendParticles(ParticleTypes.END_ROD, foe.getX(), foe.getY(0.6D), foe.getZ(), 8, 0.25D, 0.25D, 0.25D, 0.04D);
                    }
                }
            }
        }
        if (tag.getLong(TAG_PRISMATIC_ORBIT_UNTIL).orElse(0L) > now) {
            // Refract incoming physical & hostile magic projectiles into harmless rainbow motes!
            for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(3.5D))) {
                if (proj.getOwner() == living) continue;
                if (proj instanceof ddraig.net.entropica.entity.projectile.SpellProjectileEntity sp) {
                    if (sp.getOwner() instanceof LivingEntity spOwner && SpellExecutionEngine.isFriendlyAllyForOasis(living, spOwner)) {
                        continue;
                    }
                    int moteRgb = ddraig.net.entropica.spell.vfx.SpellParticleHelper.resolveVibrantPrimaryRgb(EssenceType.PRISMATIC, now);
                    level.sendParticles(
                            TimedTintableParticleOption.linear(ModParticles.TINTABLE_CRYSTAL.get(), moteRgb, 18, 0.85F, 0.05F),
                            proj.getX(), proj.getY(), proj.getZ(), 10, 0.20D, 0.20D, 0.20D, 0.04D
                    );
                    proj.discard();
                    continue;
                }
                int moteRgb = ddraig.net.entropica.spell.vfx.SpellParticleHelper.resolveVibrantPrimaryRgb(EssenceType.PRISMATIC, now + proj.getId() * 5L);
                level.sendParticles(
                        TimedTintableParticleOption.linear(ModParticles.TINTABLE_SPARKLE.get(), moteRgb, 16, 0.80F, 0.04F),
                        proj.getX(), proj.getY(), proj.getZ(), 8, 0.18D, 0.18D, 0.18D, 0.04D
                );
                proj.discard();
            }
            for (LivingEntity ally : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(4.0D), LivingEntity::isAlive)) {
                if (ally instanceof Monster && ally != living) continue;
                if (ally == living || ally.isAlliedTo(living)
                        || ally instanceof net.minecraft.world.entity.player.Player
                        || (ally instanceof SpellEidolonEntity eid && eid.isFriendlyTo(living))) {
                    SpellCombatReactionEngine.applyTimedAttackSpeedBuff(ally, level, 0.20D, 12L);
                }
            }
            if (now % 20L == 0L) {
                for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(7.5D),
                        e -> e.isAlive() && e != living && e instanceof Monster
                                && !SpellCombatReactionEngine.isProtectedFromOffensiveSpell(e, living, true))) {
                    ddraig.net.entropica.spell.vfx.SpellWorldVfxManager.broadcastChainArc(
                            level, living.getEyePosition().subtract(0.0D, 0.2D, 0.0D), foe.getEyePosition().subtract(0.0D, 0.2D, 0.0D),
                            EssenceType.PRISMATIC, EssenceType.RADIANT, 4
                    );
                    SpellCombatReactionEngine.applyTimedAttributeShred(foe, level, 2.0D, 0.0D, 80L);
                    foe.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0));
                    SpellCombatReactionEngine.hurtWithPrismaticMateriaAdvantage(level, foe, living, 3.2F, false, true);
                    break;
                }
            }
        }

        // #52 Empyrean Living Titan Bark & Canopy Mantle, Aegis of the Infinite Life & Root-Web Orbit
        if (tag.getLong(TAG_EMPYREAN_SHROUD_UNTIL).orElse(0L) > now) {
            SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 12.0D, 6.0D, 0.0D, 0.0D, 16L);
            living.removeEffect(MobEffects.POISON);
            living.removeEffect(MobEffects.WITHER);
            living.removeEffect(MobEffects.HUNGER);
            living.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false));
            // Vaporize 100% of incoming physical arrows & tridents within 5 blocks into flowering petals!
            for (AbstractArrow arrow : level.getEntitiesOfClass(AbstractArrow.class, living.getBoundingBox().inflate(5.0D))) {
                if (arrow.getOwner() == living
                        || (arrow.getOwner() instanceof LivingEntity ao && SpellExecutionEngine.isFriendlyAllyForOasis(living, ao))) {
                    continue;
                }
                level.sendParticles(ParticleTypes.CHERRY_LEAVES, arrow.getX(), arrow.getY(), arrow.getZ(), 8, 0.16D, 0.16D, 0.16D, 0.03D);
                level.sendParticles(
                        TimedTintableParticleOption.linear(ModParticles.TINTABLE_LEAF.get(), 0xFFEA78, 16, 0.65F, 0.04F),
                        arrow.getX(), arrow.getY(), arrow.getZ(), 5, 0.14D, 0.14D, 0.14D, 0.02D
                );
                arrow.discard();
            }
            // -85% hostile mob detection range (15% of standard 16m = 2.4m)!
            if (now % 10L == 0L) dampenMobDetection(level, living, 2.4D);
            // Continuous 6-block root-web aura draining 2.0 hearts/sec (4.0 HP/s) of TRUE damage into party absorption hearts!
            if (now % 20L == 0L) {
                SpellWorldVfxManager.broadcastArcaneSeal(
                        level, living.position().add(0.0D, 0.04D, 0.0D), 6.0D, EssenceType.EMPYREAN, EssenceType.NATURE, 22, 8
                );
                float siphoned = 0.0F;
                for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(6.0D), LivingEntity::isAlive)) {
                    if (foe == living || SpellExecutionEngine.isFriendlyAllyForOasis(living, foe)) continue;
                    if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, living, true)) continue;
                    if (foe instanceof Monster || foe == living.getLastHurtMob() || (foe instanceof Mob m && m.getTarget() == living)) {
                        float dealt = SpellCombatReactionEngine.hurtWithEmpyreanMateriaAdvantage(
                                level, foe, living, 4.0F, false, false, true, false
                        );
                        siphoned += Math.max(4.0F, dealt);
                        foe.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 1, true, false));
                    }
                }
                if (siphoned > 0.0F) {
                    grantPartyAbsorption(level, living, siphoned, 36.0F, 16.0D);
                }
            }
        } else if (tag.getLong(TAG_EMPYREAN_AEGIS_UNTIL).orElse(0L) > now) {
            SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 12.0D, 6.0D, 0.0D, 0.0D, 16L);
            living.removeEffect(MobEffects.POISON);
            living.removeEffect(MobEffects.WITHER);
            living.removeEffect(MobEffects.HUNGER);
            living.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false));
            if (now % 20L == 0L) {
                grantPartyAbsorption(level, living, 2.5F, 36.0F, 16.0D);
            }
        }
        if (tag.getLong(TAG_EMPYREAN_ORBIT_UNTIL).orElse(0L) > now) {
            // Section 6.54 World-Tree Siphoning Root-Web Orbit Flow:
            // Intercepts & vaporizes 100% of incoming enemy projectiles, and automatically discharges seeking golden
            // root-tendrils rooting for 2.0s (40t), shredding 3 armor points, and siphoning health into party absorption!
            for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(3.5D))) {
                if (proj.getOwner() == living) continue;
                if (proj instanceof ddraig.net.entropica.entity.projectile.SpellProjectileEntity sp) {
                    if (sp.getOwner() == living
                            || (sp.getOwner() instanceof LivingEntity spo && SpellExecutionEngine.isFriendlyAllyForOasis(living, spo))) {
                        continue;
                    }
                }
                level.sendParticles(ParticleTypes.CHERRY_LEAVES, proj.getX(), proj.getY(), proj.getZ(), 6, 0.14D, 0.14D, 0.14D, 0.02D);
                proj.discard();
                grantPartyAbsorption(level, living, 2.0F, 32.0F, 12.0D);
            }
            if (now % 20L == 0L) {
                for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(7.0D), LivingEntity::isAlive)) {
                    if (foe == living || SpellExecutionEngine.isFriendlyAllyForOasis(living, foe)) continue;
                    if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, living, true)) continue;
                    if (foe instanceof Monster || foe == living.getLastHurtMob() || (foe instanceof Mob m && m.getTarget() == living)) {
                        SpellWorldVfxManager.broadcastChainArc(
                                level, living.getEyePosition().subtract(0.0D, 0.25D, 0.0D),
                                foe.getEyePosition().subtract(0.0D, 0.25D, 0.0D),
                                EssenceType.EMPYREAN, EssenceType.NATURE, 7
                        );
                        foe.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 6));
                        foe.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.INERTIAL_ANCHOR.get()), 40, 0));
                        SpellCombatReactionEngine.applyTimedAttributeShred(foe, level, 3.0D, 0.0D, 120L);
                        float dealt = SpellCombatReactionEngine.hurtWithEmpyreanMateriaAdvantage(
                                level, foe, living, 3.8F, false, true, false, false
                        );
                        grantPartyAbsorption(level, living, Math.max(2.0F, dealt * 0.50F), 32.0F, 12.0D);
                        break;
                    }
                }
            }
        }

        // #53 Cataclysm Mantle of the World-Breaker & Singularity Orbit
        if (tag.getLong(TAG_CATACLYSM_SHROUD_UNTIL).orElse(0L) > now) {
            SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 12.0D, 6.0D, 0.0D, 0.0D, 16L);
            living.clearFire();
            living.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, true, false));
            living.removeEffect(MobEffects.WITHER);
            living.removeEffect(MobEffects.BLINDNESS);
            // Vaporize 100% of incoming physical arrows & tridents within 5 blocks into molten cinder slag!
            for (AbstractArrow arrow : level.getEntitiesOfClass(AbstractArrow.class, living.getBoundingBox().inflate(5.0D))) {
                if (arrow.getOwner() == living
                        || (arrow.getOwner() instanceof LivingEntity ao && SpellExecutionEngine.isFriendlyAllyForOasis(living, ao))) {
                    continue;
                }
                level.sendParticles(ParticleTypes.LAVA, arrow.getX(), arrow.getY(), arrow.getZ(), 6, 0.14D, 0.14D, 0.14D, 0.03D);
                level.sendParticles(ParticleTypes.ASH, arrow.getX(), arrow.getY(), arrow.getZ(), 8, 0.16D, 0.16D, 0.16D, 0.02D);
                arrow.discard();
            }
            // Snuff torches within 6 blocks & reduce hostile mob detection range by 85% (15% of 16m = 2.4m)!
            if (now % 10L == 0L) {
                snuffTorchesInRadius(level, living.blockPosition(), 6, false);
                dampenMobDetection(level, living, 2.4D);
            }
            // Continuous 6-block gravity-well aura pulling hostiles inward while dealing 2.0 hearts/sec (4.0 HP/s) of TRUE fire damage!
            if (now % 20L == 0L) {
                SpellWorldVfxManager.broadcastArcaneSeal(
                        level, living.position().add(0.0D, 0.04D, 0.0D), 6.0D, EssenceType.CATACLYSM, EssenceType.VOID, 22, 8
                );
                for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(6.0D), LivingEntity::isAlive)) {
                    if (foe == living || SpellExecutionEngine.isFriendlyAllyForOasis(living, foe)) continue;
                    if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, living, true)) continue;
                    if (foe instanceof Monster || foe == living.getLastHurtMob() || (foe instanceof Mob m && m.getTarget() == living)) {
                        if (!SpellCombatReactionEngine.isBossEntity(level, foe)) {
                            Vec3 diff = living.position().subtract(foe.position());
                            if (diff.horizontalDistanceSqr() > 0.25D) {
                                Vec3 pull = new Vec3(diff.x, 0.0D, diff.z).normalize().scale(0.38D);
                                foe.setDeltaMovement(foe.getDeltaMovement().add(pull.x, 0.06D, pull.z));
                                foe.hasImpulse = true;
                            }
                        }
                        EntityHelper.getPersistentData(foe).putLong(TAG_UNQUENCHABLE_FIRE_UNTIL, now + 60L);
                        foe.igniteForSeconds(3);
                        SpellCombatReactionEngine.hurtWithCataclysmMateriaAdvantage(level, foe, living, 4.0F, false, false, true);
                    }
                }
            }
        }
        if (tag.getLong(TAG_CATACLYSM_ORBIT_UNTIL).orElse(0L) > now) {
            // Section 6.55 Singularity Orbit Flow: intercepts & crushes 100% of incoming enemy projectiles,
            // and automatically discharges seeking railgun obsidian spikes (-40% armor toughness & true fire damage)!
            for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(3.5D))) {
                if (proj.getOwner() == living) continue;
                if (proj instanceof ddraig.net.entropica.entity.projectile.SpellProjectileEntity sp) {
                    if (sp.getOwner() == living
                            || (sp.getOwner() instanceof LivingEntity spo && SpellExecutionEngine.isFriendlyAllyForOasis(living, spo))) {
                        continue;
                    }
                }
                level.sendParticles(ParticleTypes.LAVA, proj.getX(), proj.getY(), proj.getZ(), 5, 0.12D, 0.12D, 0.12D, 0.02D);
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, proj.getX(), proj.getY(), proj.getZ(), 6, 0.12D, 0.12D, 0.12D, 0.03D);
                proj.discard();
            }
            if (now % 20L == 0L) {
                for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(7.5D), LivingEntity::isAlive)) {
                    if (foe == living || SpellExecutionEngine.isFriendlyAllyForOasis(living, foe)) continue;
                    if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, living, true)) continue;
                    if (foe instanceof Monster || foe == living.getLastHurtMob() || (foe instanceof Mob m && m.getTarget() == living)) {
                        SpellWorldVfxManager.broadcastChainArc(
                                level, living.getEyePosition().subtract(0.0D, 0.25D, 0.0D),
                                foe.getEyePosition().subtract(0.0D, 0.25D, 0.0D),
                                EssenceType.CATACLYSM, EssenceType.NETHER, 7
                        );
                        SpellCombatReactionEngine.applyPercentageArmorShred(foe, level, 0.0D, 0.40D, 120L);
                        EntityHelper.getPersistentData(foe).putLong(TAG_UNQUENCHABLE_FIRE_UNTIL, now + 80L);
                        foe.igniteForSeconds(4);
                        SpellCombatReactionEngine.hurtWithCataclysmMateriaAdvantage(level, foe, living, 4.0F, false, false, true);
                        break;
                    }
                }
            }
        }

        // #54 Terminus Zero-Point Kinetic Stasis Shield, Glacial Mantle, Flash-Slide Fall Immunity, Frost Elixir & Polar Vortex Orbit
        if (tag.getLong(TAG_TERMINUS_FLASH_SLIDE_FALL_IMMUNE_UNTIL).orElse(0L) > now) {
            living.resetFallDistance();
        }
        if (tag.getLong(TAG_TERMINUS_SHROUD_UNTIL).orElse(0L) > now) {
            SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 12.0D, 6.0D, 0.0D, 0.0D, 16L);
            living.clearFire();
            living.setTicksFrozen(0);
            living.isInPowderSnow = false;
            living.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, true, false));
            living.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false));
            living.removeEffect(MobEffects.WITHER);
            if (now % 16L == 0L) {
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                snuffTorchesInRadius(level, living.blockPosition(), 6, true);
                dampenMobDetection(level, living, 2.4D); // Exact -85% hostile mob detection range (15% of 16m = 2.4m)!
            }
            for (AbstractArrow arrow : level.getEntitiesOfClass(AbstractArrow.class, living.getBoundingBox().inflate(5.0D))) {
                if (arrow.getOwner() == living
                        || (arrow.getOwner() instanceof LivingEntity ao && SpellExecutionEngine.isFriendlyAllyForOasis(living, ao))) {
                    continue;
                }
                level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, Blocks.ICE.defaultBlockState()),
                        arrow.getX(), arrow.getY(), arrow.getZ(), 10, 0.14D, 0.14D, 0.14D, 0.05D);
                level.sendParticles(ParticleTypes.SNOWFLAKE, arrow.getX(), arrow.getY(), arrow.getZ(), 8, 0.12D, 0.12D, 0.12D, 0.03D);
                level.playSound(null, arrow.blockPosition(), net.minecraft.sounds.SoundEvents.GLASS_BREAK, net.minecraft.sounds.SoundSource.PLAYERS, 0.45F, 1.65F);
                arrow.discard();
            }
        } else if (tag.getLong(TAG_TERMINUS_MANTLE_UNTIL).orElse(0L) > now) {
            SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 12.0D, 6.0D, 0.0D, 0.0D, 16L);
            living.clearFire();
            living.setTicksFrozen(0);
            living.isInPowderSnow = false;
            living.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, true, false));
            living.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false));
            if (now % 16L == 0L) {
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
            }
            BlockState under = level.getBlockState(living.blockPosition().below());
            if (isIceSurface(under) || isIceSurface(level.getBlockState(living.getOnPos()))) {
                SpellCombatReactionEngine.applyTimedMovementSpeedBoost(living, level, 0.40D, 16L);
            }
        }
        if (tag.getLong(TAG_TERMINUS_ELIXIR_UNTIL).orElse(0L) > now) {
            SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 0.0D, 6.0D, 0.0D, 0.0D, 16L);
            living.clearFire();
            living.setTicksFrozen(0);
            living.isInPowderSnow = false;
            living.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, true, false));
            BlockState under = level.getBlockState(living.blockPosition().below());
            if (isIceSurface(under) || isIceSurface(level.getBlockState(living.getOnPos()))) {
                SpellCombatReactionEngine.applyTimedAttackSpeedBuff(living, level, 0.30D, 16L);
            }
        }
        if (tag.getLong(TAG_TERMINUS_ORBIT_UNTIL).orElse(0L) > now) {
            // Section 6.56 Cryogenic Polar Vortex Orbit Flow: intercepts & shatters 100% of incoming enemy projectiles,
            // and automatically discharges seeking ice shards (-40% armor toughness & -40% attack speed)!
            if (now % 16L == 0L) {
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
            }
            for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(3.5D))) {
                if (proj.getOwner() == living) continue;
                if (proj instanceof ddraig.net.entropica.entity.projectile.SpellProjectileEntity sp) {
                    if (sp.getOwner() == living
                            || (sp.getOwner() instanceof LivingEntity spo && SpellExecutionEngine.isFriendlyAllyForOasis(living, spo))) {
                        continue;
                    }
                }
                level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, Blocks.ICE.defaultBlockState()),
                        proj.getX(), proj.getY(), proj.getZ(), 7, 0.12D, 0.12D, 0.12D, 0.04D);
                level.sendParticles(ParticleTypes.SNOWFLAKE, proj.getX(), proj.getY(), proj.getZ(), 7, 0.12D, 0.12D, 0.12D, 0.03D);
                proj.discard();
            }
            if (now % 20L == 0L) {
                for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(7.5D), LivingEntity::isAlive)) {
                    if (foe == living || SpellExecutionEngine.isFriendlyAllyForOasis(living, foe)) continue;
                    if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, living, true)) continue;
                    if (foe instanceof Monster || foe == living.getLastHurtMob() || (foe instanceof Mob m && m.getTarget() == living)) {
                        SpellWorldVfxManager.broadcastChainArc(
                                level, living.getEyePosition().subtract(0.0D, 0.25D, 0.0D),
                                foe.getEyePosition().subtract(0.0D, 0.25D, 0.0D),
                                EssenceType.TERMINUS, EssenceType.FROZEN, 7
                        );
                        SpellCombatReactionEngine.applyPercentageArmorShred(foe, level, 0.0D, 0.40D, 120L);
                        SpellCombatReactionEngine.applyTimedAttackDebuff(foe, level, 0.0D, 0.40D, 80L);
                        foe.setTicksFrozen(Math.min(foe.getTicksRequiredToFreeze() + 80, foe.getTicksFrozen() + 60));
                        SpellCombatReactionEngine.hurtWithTerminusMateriaAdvantage(level, foe, living, 4.0F, false, true, false);
                        break;
                    }
                }
            }
        }

        // #55 Eschaton Mantle of the Omega Singularity, Stasis Elixir & Event Horizon Orbit
        if (tag.getLong(TAG_ESCHATON_SHROUD_UNTIL).orElse(0L) > now) {
            SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 14.0D, 8.0D, 0.0D, 0.0D, 16L);
            living.clearFire();
            living.setTicksFrozen(0);
            living.isInPowderSnow = false;
            living.resetFallDistance();
            living.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, true, false));
            living.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false));
            for (MobEffectInstance neg : new java.util.ArrayList<>(living.getActiveEffects())) {
                if (!neg.getEffect().value().isBeneficial()) {
                    living.removeEffect(neg.getEffect());
                }
            }
            tag.putLong(TAG_VOID_IMMUNE_UNTIL, Math.max(tag.getLong(TAG_VOID_IMMUNE_UNTIL).orElse(0L), now + 16L));
            for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(6.0D))) {
                if (proj.getOwner() == living) continue;
                if (proj instanceof ddraig.net.entropica.entity.projectile.SpellProjectileEntity sp
                        && (sp.getOwner() == living
                        || (sp.getOwner() instanceof LivingEntity spo && SpellExecutionEngine.isFriendlyAllyForOasis(living, spo)))) {
                    continue;
                }
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, proj.getX(), proj.getY(), proj.getZ(), 8, 0.12D, 0.12D, 0.12D, 0.04D);
                proj.discard();
                if (living instanceof net.minecraft.world.entity.player.Player p) {
                    ddraig.net.entropica.spell.fuel.SpellFuelService.restorePlayerMateriaFuel(p, EssenceType.ESCHATON, 64L);
                }
            }
            if (now % 16L == 0L) {
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                snuffTorchesInRadius(level, living.blockPosition(), 10, false); // Exact 10-block torch & light-source snuffing!
                dampenMobDetection(level, living, 1.6D);                         // Exact -90% hostile mob detection range (10% of 16m = 1.6m)!
            }
            if (now % 20L == 0L) {
                for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(8.0D), LivingEntity::isAlive)) {
                    if (foe == living || SpellExecutionEngine.isFriendlyAllyForOasis(living, foe)) continue;
                    if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, living, true)) continue;
                    if (foe instanceof Monster || foe == living.getLastHurtMob() || (foe instanceof Mob m && m.getTarget() == living)) {
                        if (!SpellCombatReactionEngine.isBossEntity(level, foe)) {
                            Vec3 diff = living.position().subtract(foe.position());
                            if (diff.lengthSqr() > 1.0E-4D) {
                                Vec3 pull = diff.normalize().scale(0.45D);
                                foe.setDeltaMovement(foe.getDeltaMovement().add(pull.x, 0.06D, pull.z));
                                foe.hasImpulse = true;
                            }
                        }
                        SpellCombatReactionEngine.hurtWithEschatonMateriaAdvantage(level, foe, living, 6.0F, false, false, true); // 3.0 hearts/sec true damage!
                    }
                }
            }
        }
        if (tag.getLong(TAG_ESCHATON_STASIS_ELIXIR_UNTIL).orElse(0L) > now) {
            SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 0.0D, 10.0D, 0.0D, 0.0D, 16L);
            tag.putLong(TAG_COMPLETE_INVULNERABILITY_UNTIL, Math.max(tag.getLong(TAG_COMPLETE_INVULNERABILITY_UNTIL).orElse(0L), now + 16L));
            grantArcane3DFlight(living, 16);
        }
        if (tag.getLong(TAG_ESCHATON_ORBIT_UNTIL).orElse(0L) > now) {
            // Section 6.57 Event Horizon Orbit Flow: intercepts & vaporizes 100% of incoming physical & magical projectiles
            // into pure Materia fuel, and automatically discharges seeking mini-black holes (-50% Toughness & true void damage)!
            if (now % 16L == 0L) {
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
            }
            for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(3.8D))) {
                if (proj.getOwner() == living) continue;
                if (proj instanceof ddraig.net.entropica.entity.projectile.SpellProjectileEntity sp
                        && (sp.getOwner() == living
                        || (sp.getOwner() instanceof LivingEntity spo && SpellExecutionEngine.isFriendlyAllyForOasis(living, spo)))) {
                    continue;
                }
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, proj.getX(), proj.getY(), proj.getZ(), 7, 0.12D, 0.12D, 0.12D, 0.04D);
                proj.discard();
                if (living instanceof net.minecraft.world.entity.player.Player p) {
                    ddraig.net.entropica.spell.fuel.SpellFuelService.restorePlayerMateriaFuel(p, EssenceType.ESCHATON, 48L);
                }
            }
            if (now % 20L == 0L) {
                for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(8.5D), LivingEntity::isAlive)) {
                    if (foe == living || SpellExecutionEngine.isFriendlyAllyForOasis(living, foe)) continue;
                    if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, living, true)) continue;
                    if (foe instanceof Monster || foe == living.getLastHurtMob() || (foe instanceof Mob m && m.getTarget() == living)) {
                        SpellWorldVfxManager.broadcastChainArc(
                                level, living.getEyePosition().subtract(0.0D, 0.25D, 0.0D),
                                foe.getEyePosition().subtract(0.0D, 0.25D, 0.0D),
                                EssenceType.ESCHATON, EssenceType.VOID, 8
                        );
                        SpellCombatReactionEngine.applyPercentageArmorShred(foe, level, 0.0D, 0.50D, 140L);
                        SpellCombatReactionEngine.hurtWithEschatonMateriaAdvantage(level, foe, living, 4.8F, false, false, true);
                        break;
                    }
                }
            }
        }

        // #56 Apotheosis Mantle of the Alpha Singularity & White-Hole Star-Orbit (emits Level-15 light!)
        if (tag.getLong(TAG_APOTHEOSIS_SHROUD_UNTIL).orElse(0L) > now) {
            SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 14.0D, 8.0D, 0.0D, 0.0D, 16L);
            living.clearFire();
            living.setTicksFrozen(0);
            living.isInPowderSnow = false;
            living.resetFallDistance();
            living.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, true, false));
            living.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false));
            living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30, 0, true, false));
            for (MobEffectInstance neg : new java.util.ArrayList<>(living.getActiveEffects())) {
                if (!neg.getEffect().value().isBeneficial()) {
                    living.removeEffect(neg.getEffect());
                }
            }
            tag.putLong(TAG_VOID_IMMUNE_UNTIL, Math.max(tag.getLong(TAG_VOID_IMMUNE_UNTIL).orElse(0L), now + 16L));
            grantArcane3DFlight(living, 16);
            if (now % 12L == 0L) {
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                pulseTemporaryLight(level, living.blockPosition().above(), 15, 16);
                dampenMobDetection(level, living, 1.6D); // Exact -90% hostile mob detection range via dazzling radiance!
            }
            // Vaporize 100% of incoming physical AND hostile magical projectiles within 6 blocks into glowing flower petals & radiant essence droplets!
            for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(6.0D))) {
                if (proj.getOwner() == living) continue;
                if (proj instanceof ddraig.net.entropica.entity.projectile.SpellProjectileEntity sp
                        && (sp.getOwner() == living
                        || (sp.getOwner() instanceof LivingEntity spo && SpellExecutionEngine.isFriendlyAllyForOasis(living, spo)))) {
                    continue;
                }
                Vec3 pPos = proj.position();
                proj.discard();
                level.sendParticles(ParticleTypes.CHERRY_LEAVES, pPos.x, pPos.y, pPos.z, 6, 0.16D, 0.16D, 0.16D, 0.03D);
                level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, pPos.x, pPos.y, pPos.z, 5, 0.14D, 0.14D, 0.14D, 0.02D);
                level.sendParticles(ParticleTypes.END_ROD, pPos.x, pPos.y, pPos.z, 6, 0.12D, 0.12D, 0.12D, 0.04D);
                if (level.random.nextFloat() < 0.45F) {
                    spawnTypedEssenceOrb(level, pPos, EssenceType.RADIANT, 1);
                }
            }
            if (now % 20L == 0L) {
                for (LivingEntity ent : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(8.0D), LivingEntity::isAlive)) {
                    if (ent == living || SpellExecutionEngine.isFriendlyAllyForOasis(living, ent)
                            || (ent instanceof SpellEidolonEntity eid && eid.isFriendlyTo(living))) {
                        SpellCombatReactionEngine.notifyMagicalHeal(ent, 6.0F);
                        ent.heal(6.0F); // +3 hearts/sec!
                        ent.addEffect(new MobEffectInstance(MobEffects.SATURATION, 25, 0, true, false));
                    } else if (!SpellCombatReactionEngine.isProtectedFromOffensiveSpell(ent, living, true)
                            && (ddraig.net.entropica.spell.mutation.element.ApexEschatonSingularityHelper.isDarkUndeadOrAbyssal(ent)
                            || ent instanceof Monster
                            || ent == living.getLastHurtMob()
                            || (ent instanceof Mob m && m.getTarget() == living))) {
                        ent.igniteForSeconds(4);
                        SpellCombatReactionEngine.hurtWithApotheosisMateriaAdvantage(level, ent, living, 6.0F, false, false, false, true); // 3.0 hearts/sec true holy burn!
                    }
                }
            }
        }
        if (tag.getLong(TAG_APOTHEOSIS_ORBIT_UNTIL).orElse(0L) > now) {
            // Section 6.58 White-Hole Star-Orbit Flow: intercepts & disintegrates 100% of incoming physical & magical projectiles
            // into radiant essence & healing dew, and automatically discharges seeking holy star-darts (-50% Toughness & true holy fire)!
            if (now % 16L == 0L) {
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
            }
            for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(3.8D))) {
                if (proj.getOwner() == living) continue;
                if (proj instanceof ddraig.net.entropica.entity.projectile.SpellProjectileEntity sp
                        && (sp.getOwner() == living
                        || (sp.getOwner() instanceof LivingEntity spo && SpellExecutionEngine.isFriendlyAllyForOasis(living, spo)))) {
                    continue;
                }
                Vec3 pPos = proj.position();
                proj.discard();
                level.sendParticles(ParticleTypes.END_ROD, pPos.x, pPos.y, pPos.z, 7, 0.12D, 0.12D, 0.12D, 0.04D);
                spawnCollectableHealingOrb(level, pPos, living, 2.0F, false);
                if (level.random.nextFloat() < 0.40F) {
                    spawnTypedEssenceOrb(level, pPos, EssenceType.RADIANT, 1);
                }
            }
            if (now % 20L == 0L) {
                for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(8.5D), LivingEntity::isAlive)) {
                    if (foe == living || SpellExecutionEngine.isFriendlyAllyForOasis(living, foe)) continue;
                    if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, living, true)) continue;
                    if (foe instanceof Monster || foe == living.getLastHurtMob() || (foe instanceof Mob m && m.getTarget() == living)) {
                        SpellWorldVfxManager.broadcastChainArc(
                                level, living.getEyePosition().subtract(0.0D, 0.25D, 0.0D),
                                foe.getEyePosition().subtract(0.0D, 0.25D, 0.0D),
                                EssenceType.APOTHEOSIS, EssenceType.RADIANT, 8
                        );
                        SpellCombatReactionEngine.applyPercentageArmorShred(foe, level, 0.0D, 0.50D, 140L);
                        foe.igniteForSeconds(4);
                        SpellCombatReactionEngine.hurtWithApotheosisMateriaAdvantage(level, foe, living, 4.8F, false, false, true, true);
                        break;
                    }
                }
            }
        }

        // #57 Entropica Mantle of Entropica & Cosmic Parallax Singularity Orbit (strictly NO dynamic light blocks!)
        if (tag.getLong(TAG_ENTROPICA_SHROUD_UNTIL).orElse(0L) > now) {
            SpellCombatReactionEngine.applyTimedArmorAndToughnessBuff(living, level, 14.0D, 8.0D, 0.0D, 0.0D, 16L);
            living.clearFire();
            living.setTicksFrozen(0);
            living.isInPowderSnow = false;
            living.resetFallDistance();
            living.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, true, false));
            living.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false));
            living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30, 0, true, false));
            for (MobEffectInstance neg : new java.util.ArrayList<>(living.getActiveEffects())) {
                if (!neg.getEffect().value().isBeneficial()) {
                    living.removeEffect(neg.getEffect());
                }
            }
            tag.putLong(TAG_VOID_IMMUNE_UNTIL, Math.max(tag.getLong(TAG_VOID_IMMUNE_UNTIL).orElse(0L), now + 16L));
            grantArcane3DFlight(living, 16);
            if (now % 12L == 0L) {
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
                dampenMobDetection(level, living, 1.6D); // Exact -90% hostile mob detection range!
            }
            // Disintegrates 100% of incoming physical AND hostile magical projectiles within 6 blocks directly into pure Materia fuel!
            for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(6.0D))) {
                if (proj.getOwner() == living) continue;
                if (proj instanceof ddraig.net.entropica.entity.projectile.SpellProjectileEntity sp
                        && (sp.getOwner() == living
                        || (sp.getOwner() instanceof LivingEntity spo && SpellExecutionEngine.isFriendlyAllyForOasis(living, spo)))) {
                    continue;
                }
                level.sendParticles(ParticleTypes.END_ROD, proj.getX(), proj.getY(), proj.getZ(), 5, 0.1D, 0.1D, 0.1D, 0.03D);
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, proj.getX(), proj.getY(), proj.getZ(), 5, 0.1D, 0.1D, 0.1D, 0.03D);
                proj.discard();
                if (living instanceof net.minecraft.world.entity.player.Player p) {
                    ddraig.net.entropica.spell.fuel.SpellFuelService.restorePlayerMateriaFuel(p, EssenceType.ENTROPICA, 80L);
                }
            }
            if (now % 20L == 0L) {
                for (LivingEntity ent : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(8.0D), LivingEntity::isAlive)) {
                    if (ent == living || SpellExecutionEngine.isFriendlyAllyForOasis(living, ent)
                            || (ent instanceof SpellEidolonEntity eid && eid.isFriendlyTo(living))) {
                        SpellCombatReactionEngine.notifyMagicalHeal(ent, 6.0F);
                        ent.heal(6.0F); // +3 hearts/sec!
                    } else if (!SpellCombatReactionEngine.isProtectedFromOffensiveSpell(ent, living, true)
                            && (ent instanceof Monster || ent == living.getLastHurtMob() || (ent instanceof Mob m && m.getTarget() == living))) {
                        SpellCombatReactionEngine.hurtWithEntropicaMateriaAdvantage(level, ent, living, 6.0F, false, false, true); // 3.0 hearts/sec true Entropica damage!
                    }
                }
            }
        }
        if (tag.getLong(TAG_ENTROPICA_ORBIT_UNTIL).orElse(0L) > now) {
            // Section 6.59 Cosmic Parallax Singularity Orbit Flow: vaporizes 100% of enemy physical & magical projectiles
            // into pure Materia fuel, and fires retaliatory seeking balance-darts (-50% armor toughness & true damage)!
            if (now % 16L == 0L) {
                SpellCombatReactionEngine.syncEntityBarrierState(level, living, 0.0F, null);
            }
            for (Projectile proj : level.getEntitiesOfClass(Projectile.class, living.getBoundingBox().inflate(3.8D))) {
                if (proj.getOwner() == living) continue;
                if (proj instanceof ddraig.net.entropica.entity.projectile.SpellProjectileEntity sp
                        && (sp.getOwner() == living
                        || (sp.getOwner() instanceof LivingEntity spo && SpellExecutionEngine.isFriendlyAllyForOasis(living, spo)))) {
                    continue;
                }
                level.sendParticles(ParticleTypes.END_ROD, proj.getX(), proj.getY(), proj.getZ(), 5, 0.10D, 0.10D, 0.10D, 0.03D);
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, proj.getX(), proj.getY(), proj.getZ(), 5, 0.10D, 0.10D, 0.10D, 0.03D);
                proj.discard();
                if (living instanceof net.minecraft.world.entity.player.Player p) {
                    ddraig.net.entropica.spell.fuel.SpellFuelService.restorePlayerMateriaFuel(p, EssenceType.ENTROPICA, 72L);
                }
            }
            if (now % 20L == 0L) {
                for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, living.getBoundingBox().inflate(8.5D), LivingEntity::isAlive)) {
                    if (foe == living || SpellExecutionEngine.isFriendlyAllyForOasis(living, foe)) continue;
                    if (SpellCombatReactionEngine.isProtectedFromOffensiveSpell(foe, living, true)) continue;
                    if (foe instanceof Monster || foe == living.getLastHurtMob() || (foe instanceof Mob m && m.getTarget() == living)) {
                        SpellWorldVfxManager.broadcastChainArc(
                                level, living.getEyePosition().subtract(0.0D, 0.25D, 0.0D),
                                foe.getEyePosition().subtract(0.0D, 0.25D, 0.0D),
                                EssenceType.ENTROPICA, EssenceType.ASTRAL, 9
                        );
                        SpellCombatReactionEngine.applyPercentageArmorShred(foe, level, 0.0D, 0.50D, 140L);
                        SpellCombatReactionEngine.hurtWithEntropicaMateriaAdvantage(level, foe, living, 4.8F, false, false, true);
                        break;
                    }
                }
            }
        }
    }

    public static double resolveLightningStaticShroudSpeedBonus(boolean sprinting) {
        return sprinting ? 0.30D : 0.0D;
    }

    private static void tickLightningStaticShroud(ServerLevel level, LivingEntity living, long now) {
        // 1. Exact +30% sprint-only movement speed boost (0.0D / cleared immediately when not sprinting)!
        double speedBonus = resolveLightningStaticShroudSpeedBonus(living.isSprinting());
        AttributeInstance moveAttr = living.getAttribute(Attributes.MOVEMENT_SPEED);
        if (moveAttr != null) {
            CompoundTag data = EntityHelper.getPersistentData(living);
            if (data.getLong(TAG_AIR_SLIPSTREAM_UNTIL).orElse(0L) <= now
                    && data.getLong(TAG_STORM_SHROUD_UNTIL).orElse(0L) <= now
                    && data.getLong(TAG_STATIC_SHROUD_UNTIL).orElse(0L) <= now) {
                moveAttr.removeModifier(ResourceLocation.fromNamespaceAndPath("entropica", "spell_defense_speed_mult"));
            }
        }
        if (speedBonus > 0.0D) {
            SpellCombatReactionEngine.applyTimedMovementSpeedBoost(living, level, speedBonus, 3L);
        } else {
            SpellCombatReactionEngine.clearMovementSpeedBoost(living);
        }

        if ((now & 3L) == 0L) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    living.getX(), living.getY(0.65D), living.getZ(),
                    3, 0.32D, 0.48D, 0.32D, 0.06D);
            level.sendParticles(
                    TimedTintableParticleOption.linear(ModParticles.TINTABLE_ARC.get(), 0xFFE600, 18, 0.80F, 0.12F),
                    living.getX(), living.getY(0.75D), living.getZ(),
                    1, 0.28D, 0.42D, 0.28D, 0.02D);
        }

        // 2. Living Lightning Rod: attract nearby natural lightning bolts within 12 blocks and absorb them safely into 100% Materia fuel!
        for (net.minecraft.world.entity.LightningBolt bolt : level.getEntitiesOfClass(
                net.minecraft.world.entity.LightningBolt.class, living.getBoundingBox().inflate(12.0D))) {
            if (bolt.tickCount <= 2) {
                CompoundTag bTag = EntityHelper.getPersistentData(bolt);
                if (!bTag.getBoolean("SpellStaticShroudAbsorbed").orElse(false)) {
                    bTag.putBoolean("SpellStaticShroudAbsorbed", true);
                    bolt.setVisualOnly(true);
                    bolt.setPos(living.getX(), living.getY(), living.getZ());
                    living.clearFire();
                    if (living instanceof net.minecraft.world.entity.player.Player player) {
                        int filled = ddraig.net.entropica.spell.fuel.SpellFuelService
                                .restoreAllPlayerOrbisCellsToFull(player, EssenceType.LIGHTNING);
                        player.displayClientMessage(
                                net.minecraft.network.chat.Component.literal("§e⚡ [Static Shroud] §7Lightning strike absorbed — §f"
                                        + (filled > 0 ? filled + " Orbis Cell(s) recharged to 100%" : "Full Materia surge absorbed") + "§7!"),
                                true
                        );
                    }
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                            living.getX(), living.getY(1.0D), living.getZ(),
                            36, 0.50D, 0.75D, 0.50D, 0.16D);
                }
            }
        }
    }

    /**
     * Places a temporary self-clearing {@link Blocks#LIGHT} block at {@code pos} if it is currently air,
     * restoring clean air when {@code durationTicks} elapses.
     */
    public static void pulseTemporaryLight(ServerLevel level, BlockPos pos, int lightLevel, int durationTicks) {
        int clamped = Math.max(1, Math.min(15, lightLevel));
        if (!level.getBlockState(pos).isAir()) {
            return;
        }
        BlockPos immutable = pos.immutable();
        level.setBlockAndUpdate(immutable, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, clamped));
        registerZone(level, new ActiveSpellZone(
                null, Vec3.atCenterOf(immutable), 1.0D, durationTicks, level.getGameTime(),
                null, null, null, 1.0F,
                (srv, zone, elapsed) -> {
                    if (elapsed < zone.maxDurationTicks) {
                        return true;
                    }
                    if (srv.getBlockState(immutable).is(Blocks.LIGHT)) {
                        srv.setBlockAndUpdate(immutable, Blocks.AIR.defaultBlockState());
                    }
                    return false;
                }
        ));
    }

    public static boolean isIceSurface(BlockState state) {
        return state.is(net.minecraft.tags.BlockTags.ICE)
                || state.is(Blocks.ICE)
                || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.BLUE_ICE)
                || state.is(Blocks.FROSTED_ICE)
                || state.is(ddraig.net.entropica.registry.ModBlocks.RUNIC_BLUE_ICE.get())
                || state.is(ddraig.net.entropica.registry.ModBlocks.ZEPHYR_ICE.get())
                || state.is(ddraig.net.entropica.registry.ModBlocks.GLIMMER_ICE.get())
                || state.is(ddraig.net.entropica.registry.ModBlocks.BLUE_FROZEN_MOSS.get())
                || state.is(ddraig.net.entropica.registry.ModBlocks.RADIANT_GLAZE_ICE.get())
                || state.is(ddraig.net.entropica.registry.ModBlocks.STEAMING_ICE.get())
                || state.is(ddraig.net.entropica.registry.ModBlocks.MIRAGE_ICE.get())
                || state.is(ddraig.net.entropica.registry.ModBlocks.SPORE_GLAZED_ICE.get());
    }

    /**
     * Velocity-aware single-tick teleport jump detector for {@code #10 Void} <i>Spacetime Anchoring Curse</i>:
     * returns {@code true} when {@code currentPos - prevPos} contains an instantaneous non-velocity displacement
     * of {@code >= 1.25m} (including short {@code <= 3.2m} teleport hops), while returning {@code false} for
     * smooth high-speed physical kinematics (Elytra flight, knockback, bouncepads).
     */
    public static boolean isUnauthorizedSpacetimeTeleportJump(Vec3 prevPos, Vec3 currentPos, Vec3 velocity) {
        if (prevPos == null || currentPos == null) {
            return false;
        }
        Vec3 actualDelta = currentPos.subtract(prevPos);
        double minSnapSq = (1.25D * 1.25D) - 1.0E-6D;
        if (actualDelta.lengthSqr() < minSnapSq) {
            return false;
        }
        Vec3 safeVel = velocity != null ? velocity : Vec3.ZERO;
        double directResidualSq = actualDelta.subtract(safeVel).lengthSqr();
        double dragAdjustedResidualSq = actualDelta.subtract(safeVel.scale(1.12D)).lengthSqr();
        return Math.min(directResidualSq, dragAdjustedResidualSq) >= minSnapSq;
    }

    private static void tickSpacetimeAnchorAntiTeleport(
            ServerLevel level,
            LivingEntity living,
            CompoundTag tag,
            long now
    ) {
        if (SpellCombatReactionEngine.isBlinkAnchored(living, now)) {
            if (living.isUsingItem() && living.getUseItem().is(net.minecraft.world.item.Items.CHORUS_FRUIT)) {
                var fruitStack = living.getUseItem();
                living.stopUsingItem();
                if (living instanceof Player anchoredPlayer) {
                    anchoredPlayer.getCooldowns().addCooldown(fruitStack, 80);
                    anchoredPlayer.displayClientMessage(
                            net.minecraft.network.chat.Component.literal("§5[Spacetime Anchor] §7Chorus Fruit phase-shift is locked by a Void Hex!"),
                            true
                    );
                }
            }
            for (Projectile proj : level.getEntitiesOfClass(
                    Projectile.class,
                    living.getBoundingBox().inflate(48.0D),
                    p -> p.isAlive() && p.getType() == net.minecraft.world.entity.EntityType.ENDER_PEARL && p.getOwner() == living
            )) {
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, proj.getX(), proj.getY(0.5D), proj.getZ(),
                        14, 0.25D, 0.25D, 0.25D, 0.06D);
                level.playSound(null, proj.blockPosition(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.75F, 0.55F);
                proj.discard();
                if (living instanceof Player anchoredPlayer) {
                    anchoredPlayer.getCooldowns().addCooldown(
                            new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ENDER_PEARL), 60
                    );
                    anchoredPlayer.displayClientMessage(
                            net.minecraft.network.chat.Component.literal("§5[Spacetime Anchor] §7Ender Pearl phase-shift locked by Void Curse!"),
                            true
                    );
                }
            }

            long bypassTick = tag.getLong(TAG_VOID_RUBBERBAND_BYPASS_TICK).orElse(-1L);
            Vec3 curPos = living.position();
            Vec3 curVel = living.getDeltaMovement();
            if (now != bypassTick && tag.contains(TAG_VOID_LAST_POS_X)) {
                double lx = tag.getDouble(TAG_VOID_LAST_POS_X).orElse(curPos.x);
                double ly = tag.getDouble(TAG_VOID_LAST_POS_Y).orElse(curPos.y);
                double lz = tag.getDouble(TAG_VOID_LAST_POS_Z).orElse(curPos.z);
                Vec3 prevPos = new Vec3(lx, ly, lz);
                Vec3 prevVel = tag.contains(TAG_VOID_LAST_VEL_X)
                        ? new Vec3(
                                tag.getDouble(TAG_VOID_LAST_VEL_X).orElse(0.0D),
                                tag.getDouble(TAG_VOID_LAST_VEL_Y).orElse(0.0D),
                                tag.getDouble(TAG_VOID_LAST_VEL_Z).orElse(0.0D))
                        : curVel;
                boolean unauthorized = isUnauthorizedSpacetimeTeleportJump(prevPos, curPos, curVel)
                        && isUnauthorizedSpacetimeTeleportJump(prevPos, curPos, prevVel);
                if (unauthorized) {
                    Vec3 attemptedDest = curPos;
                    living.teleportTo(lx, ly, lz);
                    living.setDeltaMovement(Vec3.ZERO);
                    curPos = new Vec3(lx, ly, lz);
                    curVel = Vec3.ZERO;
                    if (living instanceof Player anchoredPlayer) {
                        anchoredPlayer.getCooldowns().addCooldown(
                                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ENDER_PEARL), 60
                        );
                        anchoredPlayer.displayClientMessage(
                                net.minecraft.network.chat.Component.literal("§5[Spacetime Anchor] §7Teleportation escape denied by Void Curse!"),
                                true
                        );
                    }
                    SpellWorldVfxManager.broadcastBlinkRift(level, attemptedDest, curPos, EssenceType.VOID, 2);
                    level.sendParticles(ParticleTypes.REVERSE_PORTAL, lx, ly + 0.8D, lz,
                            18, 0.3D, 0.45D, 0.3D, 0.08D);
                    level.playSound(null, BlockPos.containing(lx, ly, lz), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.8F, 0.55F);
                }
            }
            tag.putDouble(TAG_VOID_LAST_POS_X, curPos.x);
            tag.putDouble(TAG_VOID_LAST_POS_Y, curPos.y);
            tag.putDouble(TAG_VOID_LAST_POS_Z, curPos.z);
            tag.putDouble(TAG_VOID_LAST_VEL_X, curVel.x);
            tag.putDouble(TAG_VOID_LAST_VEL_Y, curVel.y);
            tag.putDouble(TAG_VOID_LAST_VEL_Z, curVel.z);
        } else if (tag.contains(TAG_VOID_LAST_POS_X)) {
            tag.remove(TAG_VOID_LAST_POS_X);
            tag.remove(TAG_VOID_LAST_POS_Y);
            tag.remove(TAG_VOID_LAST_POS_Z);
            tag.remove(TAG_VOID_LAST_VEL_X);
            tag.remove(TAG_VOID_LAST_VEL_Y);
            tag.remove(TAG_VOID_LAST_VEL_Z);
        }
    }
}
