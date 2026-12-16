package ddraig.net.entropica.registry;

import ddraig.net.entropica.effect.MateriaToxicityEffect;
import ddraig.net.entropica.effect.VoidTearEffect;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create("entropica", net.minecraft.resources.ResourceKey.createRegistryKey(net.minecraft.resources.ResourceLocation.withDefaultNamespace("mob_effect")));

    // Registers the effect as Harmful with a toxic cyan particle color
    public static final RegistrySupplier<MobEffect> MATERIA_TOXICITY = EFFECTS.register("materia_toxicity",
            () -> new MateriaToxicityEffect(MobEffectCategory.HARMFUL, 0x1AE5D4));

    // Registers the new Void Tear effect with a dark abyssal purple color
    public static final RegistrySupplier<MobEffect> VOID_TEAR = EFFECTS.register("void_tear",
            VoidTearEffect::new);

    // Registers the new Haze effect with a custom color
    public static final RegistrySupplier<MobEffect> HAZE = EFFECTS.register("haze",
            ddraig.net.entropica.effect.HazeEffect::new);

    // Registers the new Paralyzed effect with a purple electric color
    public static final RegistrySupplier<MobEffect> PARALYZED = EFFECTS.register("paralyzed",
            () -> new ddraig.net.entropica.effect.ParalyzedEffect(MobEffectCategory.HARMFUL, 0x9D4EDD));

    // Registers the new Bleeding effect with a deep blood crimson color
    public static final RegistrySupplier<MobEffect> BLEEDING = EFFECTS.register("bleeding",
            () -> new ddraig.net.entropica.effect.BleedingEffect(MobEffectCategory.HARMFUL, 0x991B1B));

    // --- Gravity Manipulation Status Effects ---
    public static final RegistrySupplier<MobEffect> WEIGHTLESSNESS = EFFECTS.register("weightlessness",
            ddraig.net.entropica.effect.WeightlessnessEffect::new);

    public static final RegistrySupplier<MobEffect> GRAVITATIONAL_CRUSH = EFFECTS.register("gravitational_crush",
            ddraig.net.entropica.effect.GravitationalCrushEffect::new);

    public static final RegistrySupplier<MobEffect> INERTIAL_ANCHOR = EFFECTS.register("inertial_anchor",
            ddraig.net.entropica.effect.InertialAnchorEffect::new);

    // Dust Materia (#17) Abrasive Armor Erosion (-5% Armor & Toughness per level, up to Level 20 = -100%)
    public static final RegistrySupplier<MobEffect> ARMOR_EROSION = EFFECTS.register("armor_erosion",
            ddraig.net.entropica.effect.ArmorErosionEffect::new);

    // Biome 6 (2.6 Steaming Skerries): Dampening — silences footsteps and acoustic vibrations
    public static final RegistrySupplier<MobEffect> DAMPENING = EFFECTS.register("dampening",
            ddraig.net.entropica.effect.DampeningEffect::new);

    // Biome 7 (2.7 Static Ice-Plains): Galvanic Surge — zaps melee attackers back with static + chill
    public static final RegistrySupplier<MobEffect> GALVANIC_SURGE = EFFECTS.register("galvanic_surge",
            ddraig.net.entropica.effect.GalvanicSurgeEffect::new);

    // Biome 8 (2.8 Barrow-Mound Tundra): Barrow Ward — purges Wither and shields against Undead & Barrow Hounds
    public static final RegistrySupplier<MobEffect> BARROW_WARD = EFFECTS.register("barrow_ward",
            ddraig.net.entropica.effect.BarrowWardEffect::new);

    // Biome 12 (2.12 Spore-Glazed Pack): Spore Clarity — purges Nausea and Poison and protects against spore haze
    public static final RegistrySupplier<MobEffect> SPORE_CLARITY = EFFECTS.register("spore_clarity",
            ddraig.net.entropica.effect.SporeClarityEffect::new);

    // Biome 13 (2.13 Mirage Glacier): Double Vision — refractive Mirage & Glacial disorientation
    public static final RegistrySupplier<MobEffect> DOUBLE_VISION = EFFECTS.register("double_vision",
            ddraig.net.entropica.effect.DoubleVisionEffect::new);

    // Biome 13 (2.13 Mirage Glacier): Mirage Phasing — beneficial Mirage & Glacial refraction aura
    public static final RegistrySupplier<MobEffect> MIRAGE_PHASING = EFFECTS.register("mirage_phasing",
            ddraig.net.entropica.effect.MiragePhasingEffect::new);

    // Biome 14 (2.14 Oasis Floes): Oasis Renewal — clears freeze buildup and extinguishes Wither chill
    public static final RegistrySupplier<MobEffect> OASIS_RENEWAL = EFFECTS.register("oasis_renewal",
            ddraig.net.entropica.effect.OasisRenewalEffect::new);

    // Biome 15 (2.15 Dust-Crusted Bergs): Zephyr Weight — buoyant wind-cushioning & dust blindness immunity
    public static final RegistrySupplier<MobEffect> ZEPHYR_WEIGHT = EFFECTS.register("zephyr_weight",
            ddraig.net.entropica.effect.ZephyrWeightEffect::new);

    // Biome 16 (2.16 Blood-Ice Shallows): Sanguine Vigor — +2 Hearts Max Health, frost-thawing & melee life-siphon
    public static final RegistrySupplier<MobEffect> SANGUINE_VIGOR = EFFECTS.register("sanguine_vigor",
            ddraig.net.entropica.effect.SanguineVigorEffect::new);

    // Biome 17 (2.17 Astral Skerries): Starlight Grace — +0.5 step height, cushioned falls, +12% speed, frost/darkness purge & steady Night Vision
    public static final RegistrySupplier<MobEffect> STARLIGHT_GRACE = EFFECTS.register("starlight_grace",
            ddraig.net.entropica.effect.StarlightGraceEffect::new);

    // Biome 18 (2.18 Aura-Glazed Peak): Aura Crest — +15% speed, +0.16 jump strength, +5 safe fall, frost/fatigue purge & wind-cushioned descent
    public static final RegistrySupplier<MobEffect> AURA_CREST = EFFECTS.register("aura_crest",
            ddraig.net.entropica.effect.AuraCrestEffect::new);

    // Biome 19 (3.19 Silver-Pine Taiga): Boreal Vigor — +15% speed, +20% chop/mine haste, Powder-Snow footing, freeze purge & woodland regen
    public static final RegistrySupplier<MobEffect> BOREAL_VIGOR = EFFECTS.register("boreal_vigor",
            ddraig.net.entropica.effect.BorealVigorEffect::new);

    // Biome 20 (3.20 Cragged Scree): Bastion Poise — +4 Armor, +50% KB Res, +0.5 Step Height, -25% projectile/explosion damage & safe scree footing
    public static final RegistrySupplier<MobEffect> BASTION_POISE = EFFECTS.register("bastion_poise",
            ddraig.net.entropica.effect.BastionPoiseEffect::new);

    // Biome 21 (3.21 Shaded Ridge): Umbral Aegis — +4 Armor (+6 Strong), -50% fall damage, Blindness/Darkness purge, Night Vision & reduced monster aggro
    public static final RegistrySupplier<MobEffect> UMBRAL_AEGIS = EFFECTS.register("umbral_aegis",
            ddraig.net.entropica.effect.UmbralAegisEffect::new);

    // Biome 22 (3.22 Vaporous Alpine): Vapor Veil — +15% (+25% Strong) speed, updraft jump/fall cushioning, freeze/fire thaw & -55% mist stealth
    public static final RegistrySupplier<MobEffect> VAPOR_VEIL = EFFECTS.register("vapor_veil",
            ddraig.net.entropica.effect.VaporVeilMobEffect::new);

    // Biome 23 (3.23 Boreal Heath): Mire-Ward — +20% (+30% Strong) speed, +4 (+6 Strong) Armor Toughness & Poison / bog slowness immunity
    public static final RegistrySupplier<MobEffect> MIRE_WARD = EFFECTS.register("mire_ward",
            ddraig.net.entropica.effect.MireWardMobEffect::new);

    // Biome 26 (3.26 Void-Cracked Alpine): Rift-Stride — +0.14 jump strength/lvl, +8 safe fall, Levitation immunity & cushioned chasm glide
    public static final RegistrySupplier<MobEffect> RIFT_STRIDE = EFFECTS.register("rift_stride",
            ddraig.net.entropica.effect.RiftStrideEffect::new);

    // Biome 27 (3.27 Luminous Crags): Luminous Bastion — +4 (+6 Strong) Armor, +35% KB Res, Wither/freeze purge & warm Vitae regen
    public static final RegistrySupplier<MobEffect> LUMINOUS_BASTION = EFFECTS.register("luminous_bastion",
            ddraig.net.entropica.effect.LuminousBastionEffect::new);

    // Biome 28 (3.28 Storm-Swept Ridges): Tempest Ward — +4 (+8 Strong) Armor, +50% KB Res, +12% speed, gale-push & shock ward + freeze thaw
    public static final RegistrySupplier<MobEffect> TEMPEST_WARD = EFFECTS.register("tempest_ward",
            ddraig.net.entropica.effect.TempestWardEffect::new);

    // Biome 29 (3.29 Spore-Wood Alpine): Mycelial Ward — +20% (+30% Strong) speed, +25% KB Res, +2 safe fall, Nausea/Poison purge & mist threat outline
    public static final RegistrySupplier<MobEffect> MYCELIAL_WARD = EFFECTS.register("mycelial_ward",
            ddraig.net.entropica.effect.MycelialWardEffect::new);

    // Biome 30 (3.30 Mirage Peaks): Polarized Sight — Double Vision & Blindness immunity + 20-block invisible/mirage-entity outline + splash decoy dispel
    public static final RegistrySupplier<MobEffect> POLARIZED_SIGHT = EFFECTS.register("polarized_sight",
            ddraig.net.entropica.effect.PolarizedSightEffect::new);

    // Biome 31 (3.31 Amber Pine-Vale): Resin Stride — Seeping Pine-Pitch, Honey, Berry Bush & Powder Snow stride immunity + Slowness purge
    public static final RegistrySupplier<MobEffect> RESIN_STRIDE = EFFECTS.register("resin_stride",
            ddraig.net.entropica.effect.ResinStrideEffect::new);

    // Biome 36 (3.36 Cold Abyssal Chasm): Hadal Buoyancy — Water Breathing, Heavy-Water pressure immunity & cold-water freeze/fatigue purge
    public static final RegistrySupplier<MobEffect> HADAL_BUOYANCY = EFFECTS.register("hadal_buoyancy",
            ddraig.net.entropica.effect.HadalBuoyancyEffect::new);

    // Biome 37 (4.37 Mossy Meadow): Meadow Vitality — Poison & Wither purge/immunity + sunlit regenerative nourishment
    public static final RegistrySupplier<MobEffect> MEADOW_VITALITY = EFFECTS.register("meadow_vitality",
            ddraig.net.entropica.effect.MeadowVitalityEffect::new);

    // Biome 38 (4.38 Whispering Grove): Whispering Hush — Grove pool Undertow chill immunity, air restore & muffled stride
    public static final RegistrySupplier<MobEffect> WHISPERING_HUSH = EFFECTS.register("whispering_hush",
            ddraig.net.entropica.effect.WhisperingHushEffect::new);

    // Biome 41 (4.41 Barrow Heath): Sepulcher-Ward — +4 Toughness, +50% KB Res, Hunger/Darkness purge & Shroud-Proof Tomb-Sight
    public static final RegistrySupplier<MobEffect> SEPULCHER_WARD = EFFECTS.register("sepulcher_ward",
            ddraig.net.entropica.effect.SepulcherWardMobEffect::new);

    // Biome 42 (4.42 Void-Touched Grasslands): Void-Verge Grace — +0.5 step height, cushioned falls, Levitation purge & chasm blink-save
    public static final RegistrySupplier<MobEffect> VOID_VERGE_GRACE = EFFECTS.register("void_verge_grace",
            ddraig.net.entropica.effect.VoidVergeGraceMobEffect::new);

    // Biome 43 (4.43 Radiant Fields): Sun-Grace — Poison/Wither/Nausea/Weakness purge, sunlit Vitae regeneration & daylight gear mending
    public static final RegistrySupplier<MobEffect> SUN_GRACE = EFFECTS.register("sun_grace",
            ddraig.net.entropica.effect.SunGraceMobEffect::new);
}
