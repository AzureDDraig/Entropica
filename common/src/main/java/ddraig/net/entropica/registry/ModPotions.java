package ddraig.net.entropica.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;

public class ModPotions {
    public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create("entropica", Registries.POTION);

    // Vitae Nectar Potion: Regeneration I (15s) + Health Boost I (30s)
    public static final RegistrySupplier<Potion> VITAE_NECTAR = POTIONS.register("vitae_nectar",
            () -> new Potion("vitae_nectar",
                    new MobEffectInstance(MobEffects.REGENERATION, 300, 0),
                    new MobEffectInstance(MobEffects.HEALTH_BOOST, 600, 0)
            )
    );

    // Pyre Nectar Potion: Fire Resistance I (3m)
    public static final RegistrySupplier<Potion> PYRE_NECTAR = POTIONS.register("pyre_nectar",
            () -> new Potion("pyre_nectar",
                    new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 3600, 0)
            )
    );

    // Frost Resistance Potion: Resistance I (3m = 3600t) + Fire Resistance (1m30s = 1800t)
    public static final RegistrySupplier<Potion> FROST_RESISTANCE = POTIONS.register("frost_resistance",
            () -> new Potion("frost_resistance",
                    new MobEffectInstance(MobEffects.RESISTANCE, 3600, 0),
                    new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1800, 0)
            )
    );

    // Freezing Potion: Slowness III (20s = 400t) + Weakness I (20s = 400t)
    public static final RegistrySupplier<Potion> FREEZING = POTIONS.register("freezing",
            () -> new Potion("freezing",
                    new MobEffectInstance(MobEffects.SLOWNESS, 400, 2),
                    new MobEffectInstance(MobEffects.WEAKNESS, 400, 0)
            )
    );

    // Decay Potion: Poison I (45s = 900t) + Weakness I (45s = 900t)
    public static final RegistrySupplier<Potion> DECAY = POTIONS.register("decay",
            () -> new Potion("decay",
                    new MobEffectInstance(MobEffects.POISON, 900, 0),
                    new MobEffectInstance(MobEffects.WEAKNESS, 900, 0)
            )
    );

    // Iron Skin Potion: Resistance II (1m30s = 1800t) + Absorption I (1m30s = 1800t)
    public static final RegistrySupplier<Potion> IRON_SKIN = POTIONS.register("iron_skin",
            () -> new Potion("iron_skin",
                    new MobEffectInstance(MobEffects.RESISTANCE, 1800, 1),
                    new MobEffectInstance(MobEffects.ABSORPTION, 1800, 0)
            )
    );

    // Eclipse Shroud Potion: Speed I (3m = 3600t) + Night Vision (3m = 3600t)
    public static final RegistrySupplier<Potion> ECLIPSE_SHROUD = POTIONS.register("eclipse_shroud",
            () -> new Potion("eclipse_shroud",
                    new MobEffectInstance(MobEffects.SPEED, 3600, 0),
                    new MobEffectInstance(MobEffects.NIGHT_VISION, 3600, 0)
            )
    );

    // Dampening Potion (Biome 6): Dampening (3m = 3600t) — silences footsteps and vibrations
    public static final RegistrySupplier<Potion> DAMPENING = POTIONS.register("dampening",
            () -> new Potion("dampening",
                    new MobEffectInstance(dampeningEffectHolder(), 3600, 0)
            )
    );

    // Long Dampening Potion (Biome 6): Dampening (8m = 9600t)
    public static final RegistrySupplier<Potion> LONG_DAMPENING = POTIONS.register("long_dampening",
            () -> new Potion("dampening",
                    new MobEffectInstance(dampeningEffectHolder(), 9600, 0)
            )
    );

    // Galvanic Surge Potion (Biome 7): Galvanic Surge (3m = 3600t) + Speed I (3600t) + Haste I (3600t)
    public static final RegistrySupplier<Potion> GALVANIC_SURGE = POTIONS.register("galvanic_surge",
            () -> new Potion("galvanic_surge",
                    new MobEffectInstance(galvanicSurgeEffectHolder(), 3600, 0),
                    new MobEffectInstance(MobEffects.SPEED, 3600, 0),
                    new MobEffectInstance(MobEffects.HASTE, 3600, 0)
            )
    );

    // Long Galvanic Surge Potion (Biome 7): Galvanic Surge (8m = 9600t) + Speed I (9600t) + Haste I (9600t)
    public static final RegistrySupplier<Potion> LONG_GALVANIC_SURGE = POTIONS.register("long_galvanic_surge",
            () -> new Potion("galvanic_surge",
                    new MobEffectInstance(galvanicSurgeEffectHolder(), 9600, 0),
                    new MobEffectInstance(MobEffects.SPEED, 9600, 0),
                    new MobEffectInstance(MobEffects.HASTE, 9600, 0)
            )
    );

    // Barrow Ward Potion (Biome 8): Barrow Ward (3m = 3600t) + Resistance I (3m = 3600t)
    public static final RegistrySupplier<Potion> BARROW_WARD = POTIONS.register("barrow_ward",
            () -> new Potion("barrow_ward",
                    new MobEffectInstance(barrowWardEffectHolder(), 3600, 0),
                    new MobEffectInstance(MobEffects.RESISTANCE, 3600, 0)
            )
    );

    // Long Barrow Ward Potion (Biome 8): Barrow Ward (8m = 9600t) + Resistance I (8m = 9600t)
    public static final RegistrySupplier<Potion> LONG_BARROW_WARD = POTIONS.register("long_barrow_ward",
            () -> new Potion("barrow_ward",
                    new MobEffectInstance(barrowWardEffectHolder(), 9600, 0),
                    new MobEffectInstance(MobEffects.RESISTANCE, 9600, 0)
            )
    );

    // Null Buoyancy Potion (Biome 9): Jump Boost II (3m = 3600t) + Slow Falling I (3m = 3600t)
    public static final RegistrySupplier<Potion> NULL_BUOYANCY = POTIONS.register("null_buoyancy",
            () -> new Potion("null_buoyancy",
                    new MobEffectInstance(MobEffects.JUMP_BOOST, 3600, 1),
                    new MobEffectInstance(MobEffects.SLOW_FALLING, 3600, 0)
            )
    );

    // Long Null Buoyancy Potion (Biome 9): Jump Boost II (8m = 9600t) + Slow Falling I (8m = 9600t)
    public static final RegistrySupplier<Potion> LONG_NULL_BUOYANCY = POTIONS.register("long_null_buoyancy",
            () -> new Potion("null_buoyancy",
                    new MobEffectInstance(MobEffects.JUMP_BOOST, 9600, 1),
                    new MobEffectInstance(MobEffects.SLOW_FALLING, 9600, 0)
            )
    );

    // Radiant Vitality Potion (Biome 10): Regeneration I (1m30s = 1800t) + Health Boost I (1m30s = 1800t)
    public static final RegistrySupplier<Potion> RADIANT_VITALITY = POTIONS.register("radiant_vitality",
            () -> new Potion("radiant_vitality",
                    new MobEffectInstance(MobEffects.REGENERATION, 1800, 0),
                    new MobEffectInstance(MobEffects.HEALTH_BOOST, 1800, 0)
            )
    );

    // Long Radiant Vitality Potion (Biome 10): Regeneration I (3m = 3600t) + Health Boost I (3m = 3600t)
    public static final RegistrySupplier<Potion> LONG_RADIANT_VITALITY = POTIONS.register("long_radiant_vitality",
            () -> new Potion("radiant_vitality",
                    new MobEffectInstance(MobEffects.REGENERATION, 3600, 0),
                    new MobEffectInstance(MobEffects.HEALTH_BOOST, 3600, 0)
            )
    );

    // Strong Radiant Vitality Potion (Biome 10): Regeneration II (45s = 900t) + Health Boost II (45s = 900t)
    public static final RegistrySupplier<Potion> STRONG_RADIANT_VITALITY = POTIONS.register("strong_radiant_vitality",
            () -> new Potion("radiant_vitality",
                    new MobEffectInstance(MobEffects.REGENERATION, 900, 1),
                    new MobEffectInstance(MobEffects.HEALTH_BOOST, 900, 1)
            )
    );

    // Tempest Stride Potion (Biome 11): Speed II (1m30s = 1800t) + Jump Boost I (1800t) + Slow Falling (1800t)
    public static final RegistrySupplier<Potion> TEMPEST_STRIDE = POTIONS.register("tempest_stride",
            () -> new Potion("tempest_stride",
                    new MobEffectInstance(MobEffects.SPEED, 1800, 1),
                    new MobEffectInstance(MobEffects.JUMP_BOOST, 1800, 0),
                    new MobEffectInstance(MobEffects.SLOW_FALLING, 1800, 0)
            )
    );

    // Long Tempest Stride Potion (Biome 11): Speed II (3m = 3600t) + Jump Boost I (3600t) + Slow Falling (3600t)
    public static final RegistrySupplier<Potion> LONG_TEMPEST_STRIDE = POTIONS.register("long_tempest_stride",
            () -> new Potion("tempest_stride",
                    new MobEffectInstance(MobEffects.SPEED, 3600, 1),
                    new MobEffectInstance(MobEffects.JUMP_BOOST, 3600, 0),
                    new MobEffectInstance(MobEffects.SLOW_FALLING, 3600, 0)
            )
    );

    // Spore Clarity Potion (Biome 12): Spore Clarity (3m = 3600t) + Resistance I (1m30s = 1800t)
    public static final RegistrySupplier<Potion> SPORE_CLARITY = POTIONS.register("spore_clarity",
            () -> new Potion("spore_clarity",
                    new MobEffectInstance(sporeClarityEffectHolder(), 3600, 0),
                    new MobEffectInstance(MobEffects.RESISTANCE, 1800, 0)
            )
    );

    // Long Spore Clarity Potion (Biome 12): Spore Clarity (8m = 9600t) + Resistance I (3m = 3600t)
    public static final RegistrySupplier<Potion> LONG_SPORE_CLARITY = POTIONS.register("long_spore_clarity",
            () -> new Potion("spore_clarity",
                    new MobEffectInstance(sporeClarityEffectHolder(), 9600, 0),
                    new MobEffectInstance(MobEffects.RESISTANCE, 3600, 0)
            )
    );

    // Mirage Phasing Potion (Biome 13): Mirage Phasing (3m = 3600t) + Speed I (3m = 3600t) + Invisibility (1m30s = 1800t)
    public static final RegistrySupplier<Potion> MIRAGE_PHASING = POTIONS.register("mirage_phasing",
            () -> new Potion("mirage_phasing",
                    new MobEffectInstance(miragePhasingEffectHolder(), 3600, 0),
                    new MobEffectInstance(MobEffects.SPEED, 3600, 0),
                    new MobEffectInstance(MobEffects.INVISIBILITY, 1800, 0)
            )
    );

    // Long Mirage Phasing Potion (Biome 13): Mirage Phasing (8m = 9600t) + Speed I (8m = 9600t) + Invisibility (3m = 3600t)
    public static final RegistrySupplier<Potion> LONG_MIRAGE_PHASING = POTIONS.register("long_mirage_phasing",
            () -> new Potion("mirage_phasing",
                    new MobEffectInstance(miragePhasingEffectHolder(), 9600, 0),
                    new MobEffectInstance(MobEffects.SPEED, 9600, 0),
                    new MobEffectInstance(MobEffects.INVISIBILITY, 3600, 0)
            )
    );

    // Oasis Renewal Potion (Biome 14): Oasis Renewal (3m = 3600t) + Regeneration I (1m30s = 1800t) + Absorption I (1m30s = 1800t)
    public static final RegistrySupplier<Potion> OASIS_RENEWAL = POTIONS.register("oasis_renewal",
            () -> new Potion("oasis_renewal",
                    new MobEffectInstance(oasisRenewalEffectHolder(), 3600, 0),
                    new MobEffectInstance(MobEffects.REGENERATION, 1800, 0),
                    new MobEffectInstance(MobEffects.ABSORPTION, 1800, 0)
            )
    );

    // Long Oasis Renewal Potion (Biome 14): Oasis Renewal (8m = 9600t) + Regeneration I (3m = 3600t) + Absorption I (3m = 3600t)
    public static final RegistrySupplier<Potion> LONG_OASIS_RENEWAL = POTIONS.register("long_oasis_renewal",
            () -> new Potion("oasis_renewal",
                    new MobEffectInstance(oasisRenewalEffectHolder(), 9600, 0),
                    new MobEffectInstance(MobEffects.REGENERATION, 3600, 0),
                    new MobEffectInstance(MobEffects.ABSORPTION, 3600, 0)
            )
    );

    // Zephyr Weight Potion (Biome 15): Zephyr Weight (3m = 3600t)
    public static final RegistrySupplier<Potion> ZEPHYR_WEIGHT = POTIONS.register("zephyr_weight",
            () -> new Potion("zephyr_weight",
                    new MobEffectInstance(zephyrWeightEffectHolder(), 3600, 0)
            )
    );

    // Long Zephyr Weight Potion (Biome 15): Zephyr Weight (8m = 9600t)
    public static final RegistrySupplier<Potion> LONG_ZEPHYR_WEIGHT = POTIONS.register("long_zephyr_weight",
            () -> new Potion("zephyr_weight",
                    new MobEffectInstance(zephyrWeightEffectHolder(), 9600, 0)
            )
    );

    // Sanguine Vigor Potion (Biome 16): Sanguine Vigor (3m = 3600t)
    public static final RegistrySupplier<Potion> SANGUINE_VIGOR = POTIONS.register("sanguine_vigor",
            () -> new Potion("sanguine_vigor",
                    new MobEffectInstance(sanguineVigorEffectHolder(), 3600, 0)
            )
    );

    // Long Sanguine Vigor Potion (Biome 16): Sanguine Vigor (8m = 9600t)
    public static final RegistrySupplier<Potion> LONG_SANGUINE_VIGOR = POTIONS.register("long_sanguine_vigor",
            () -> new Potion("sanguine_vigor",
                    new MobEffectInstance(sanguineVigorEffectHolder(), 9600, 0)
            )
    );

    // Starlight Grace Potion (Biome 17): Starlight Grace (3m = 3600t)
    public static final RegistrySupplier<Potion> STARLIGHT_GRACE = POTIONS.register("starlight_grace",
            () -> new Potion("starlight_grace",
                    new MobEffectInstance(starlightGraceEffectHolder(), 3600, 0)
            )
    );

    // Long Starlight Grace Potion (Biome 17): Starlight Grace (8m = 9600t)
    public static final RegistrySupplier<Potion> LONG_STARLIGHT_GRACE = POTIONS.register("long_starlight_grace",
            () -> new Potion("starlight_grace",
                    new MobEffectInstance(starlightGraceEffectHolder(), 9600, 0)
            )
    );

    // Aura Crest Potion (Biome 18): Aura Crest (3m = 3600t)
    public static final RegistrySupplier<Potion> AURA_CREST = POTIONS.register("aura_crest",
            () -> new Potion("aura_crest",
                    new MobEffectInstance(auraCrestEffectHolder(), 3600, 0)
            )
    );

    // Long Aura Crest Potion (Biome 18): Aura Crest (8m = 9600t)
    public static final RegistrySupplier<Potion> LONG_AURA_CREST = POTIONS.register("long_aura_crest",
            () -> new Potion("aura_crest",
                    new MobEffectInstance(auraCrestEffectHolder(), 9600, 0)
            )
    );

    // Boreal Vigor Potion (Biome 19): Boreal Vigor (3m = 3600t)
    public static final RegistrySupplier<Potion> BOREAL_VIGOR = POTIONS.register("boreal_vigor",
            () -> new Potion("boreal_vigor",
                    new MobEffectInstance(borealVigorEffectHolder(), 3600, 0)
            )
    );
    public static final RegistrySupplier<Potion> BOREAL_VIGOR_POTION = BOREAL_VIGOR;

    // Long Boreal Vigor Potion (Biome 19): Boreal Vigor (8m = 9600t)
    public static final RegistrySupplier<Potion> LONG_BOREAL_VIGOR = POTIONS.register("long_boreal_vigor",
            () -> new Potion("boreal_vigor",
                    new MobEffectInstance(borealVigorEffectHolder(), 9600, 0)
            )
    );
    public static final RegistrySupplier<Potion> LONG_BOREAL_VIGOR_POTION = LONG_BOREAL_VIGOR;

    // Bastion Poise Potion (Biome 20): Bastion Poise (3m = 3600t)
    public static final RegistrySupplier<Potion> BASTION_POISE = POTIONS.register("bastion_poise",
            () -> new Potion("bastion_poise",
                    new MobEffectInstance(bastionPoiseEffectHolder(), 3600, 0)
            )
    );
    public static final RegistrySupplier<Potion> BASTION_POISE_POTION = BASTION_POISE;

    // Long Bastion Poise Potion (Biome 20): Bastion Poise (8m = 9600t)
    public static final RegistrySupplier<Potion> LONG_BASTION_POISE = POTIONS.register("long_bastion_poise",
            () -> new Potion("bastion_poise",
                    new MobEffectInstance(bastionPoiseEffectHolder(), 9600, 0)
            )
    );
    public static final RegistrySupplier<Potion> LONG_BASTION_POISE_POTION = LONG_BASTION_POISE;

    // Umbral Aegis Potion (Biome 21): Umbral Aegis (3m = 3600t)
    public static final RegistrySupplier<Potion> UMBRAL_AEGIS = POTIONS.register("umbral_aegis",
            () -> new Potion("umbral_aegis",
                    new MobEffectInstance(umbralAegisEffectHolder(), 3600, 0)
            )
    );
    public static final RegistrySupplier<Potion> UMBRAL_AEGIS_POTION = UMBRAL_AEGIS;

    // Long Umbral Aegis Potion (Biome 21): Umbral Aegis (8m = 9600t)
    public static final RegistrySupplier<Potion> LONG_UMBRAL_AEGIS = POTIONS.register("long_umbral_aegis",
            () -> new Potion("umbral_aegis",
                    new MobEffectInstance(umbralAegisEffectHolder(), 9600, 0)
            )
    );
    public static final RegistrySupplier<Potion> LONG_UMBRAL_AEGIS_POTION = LONG_UMBRAL_AEGIS;

    // Strong Umbral Aegis Potion (Biome 21): Umbral Aegis II (1m30s = 1800t)
    public static final RegistrySupplier<Potion> STRONG_UMBRAL_AEGIS = POTIONS.register("strong_umbral_aegis",
            () -> new Potion("umbral_aegis",
                    new MobEffectInstance(umbralAegisEffectHolder(), 1800, 1)
            )
    );
    public static final RegistrySupplier<Potion> STRONG_UMBRAL_AEGIS_POTION = STRONG_UMBRAL_AEGIS;

    // Vapor Veil Potion (Biome 22): Vapor Veil (3m = 3600t)
    public static final RegistrySupplier<Potion> VAPOR_VEIL = POTIONS.register("vapor_veil",
            () -> new Potion("vapor_veil",
                    new MobEffectInstance(vaporVeilEffectHolder(), 3600, 0)
            )
    );
    public static final RegistrySupplier<Potion> VAPOR_VEIL_POTION = VAPOR_VEIL;

    // Long Vapor Veil Potion (Biome 22): Vapor Veil (8m = 9600t)
    public static final RegistrySupplier<Potion> LONG_VAPOR_VEIL = POTIONS.register("long_vapor_veil",
            () -> new Potion("vapor_veil",
                    new MobEffectInstance(vaporVeilEffectHolder(), 9600, 0)
            )
    );
    public static final RegistrySupplier<Potion> LONG_VAPOR_VEIL_POTION = LONG_VAPOR_VEIL;

    // Strong Vapor Veil Potion (Biome 22): Vapor Veil II (1m30s = 1800t)
    public static final RegistrySupplier<Potion> STRONG_VAPOR_VEIL = POTIONS.register("strong_vapor_veil",
            () -> new Potion("vapor_veil",
                    new MobEffectInstance(vaporVeilEffectHolder(), 1800, 1)
            )
    );
    public static final RegistrySupplier<Potion> STRONG_VAPOR_VEIL_POTION = STRONG_VAPOR_VEIL;

    // Mire-Ward Potion (Biome 23): Mire-Ward (3m = 3600t)
    public static final RegistrySupplier<Potion> MIRE_WARD = POTIONS.register("mire_ward",
            () -> new Potion("mire_ward",
                    new MobEffectInstance(mireWardEffectHolder(), 3600, 0)
            )
    );
    public static final RegistrySupplier<Potion> MIRE_WARD_POTION = MIRE_WARD;

    // Long Mire-Ward Potion (Biome 23): Mire-Ward (8m = 9600t)
    public static final RegistrySupplier<Potion> LONG_MIRE_WARD = POTIONS.register("long_mire_ward",
            () -> new Potion("mire_ward",
                    new MobEffectInstance(mireWardEffectHolder(), 9600, 0)
            )
    );
    public static final RegistrySupplier<Potion> LONG_MIRE_WARD_POTION = LONG_MIRE_WARD;

    // Strong Mire-Ward Potion (Biome 23): Mire-Ward II (1m30s = 1800t)
    public static final RegistrySupplier<Potion> STRONG_MIRE_WARD = POTIONS.register("strong_mire_ward",
            () -> new Potion("mire_ward",
                    new MobEffectInstance(mireWardEffectHolder(), 1800, 1)
            )
    );
    public static final RegistrySupplier<Potion> STRONG_MIRE_WARD_POTION = STRONG_MIRE_WARD;

    // Rift-Stride Potion (Biome 26): Rift-Stride (3m = 3600t)
    public static final RegistrySupplier<Potion> RIFT_STRIDE = POTIONS.register("rift_stride",
            () -> new Potion("rift_stride",
                    new MobEffectInstance(riftStrideEffectHolder(), 3600, 0)
            )
    );
    public static final RegistrySupplier<Potion> RIFT_STRIDE_POTION = RIFT_STRIDE;

    // Long Rift-Stride Potion (Biome 26): Rift-Stride (8m = 9600t)
    public static final RegistrySupplier<Potion> LONG_RIFT_STRIDE = POTIONS.register("long_rift_stride",
            () -> new Potion("rift_stride",
                    new MobEffectInstance(riftStrideEffectHolder(), 9600, 0)
            )
    );
    public static final RegistrySupplier<Potion> LONG_RIFT_STRIDE_POTION = LONG_RIFT_STRIDE;

    // Strong Rift-Stride Potion (Biome 26): Rift-Stride II (1m30s = 1800t)
    public static final RegistrySupplier<Potion> STRONG_RIFT_STRIDE = POTIONS.register("strong_rift_stride",
            () -> new Potion("rift_stride",
                    new MobEffectInstance(riftStrideEffectHolder(), 1800, 1)
            )
    );
    public static final RegistrySupplier<Potion> STRONG_RIFT_STRIDE_POTION = STRONG_RIFT_STRIDE;

    // Luminous Bastion Potion (Biome 27): Luminous Bastion (3m = 3600t)
    public static final RegistrySupplier<Potion> LUMINOUS_BASTION = POTIONS.register("luminous_bastion",
            () -> new Potion("luminous_bastion",
                    new MobEffectInstance(luminousBastionEffectHolder(), 3600, 0)
            )
    );
    public static final RegistrySupplier<Potion> LUMINOUS_BASTION_POTION = LUMINOUS_BASTION;

    // Long Luminous Bastion Potion (Biome 27): Luminous Bastion (8m = 9600t)
    public static final RegistrySupplier<Potion> LONG_LUMINOUS_BASTION = POTIONS.register("long_luminous_bastion",
            () -> new Potion("luminous_bastion",
                    new MobEffectInstance(luminousBastionEffectHolder(), 9600, 0)
            )
    );
    public static final RegistrySupplier<Potion> LONG_LUMINOUS_BASTION_POTION = LONG_LUMINOUS_BASTION;

    // Strong Luminous Bastion Potion (Biome 27): Luminous Bastion II (1m30s = 1800t)
    public static final RegistrySupplier<Potion> STRONG_LUMINOUS_BASTION = POTIONS.register("strong_luminous_bastion",
            () -> new Potion("luminous_bastion",
                    new MobEffectInstance(luminousBastionEffectHolder(), 1800, 1)
            )
    );
    public static final RegistrySupplier<Potion> STRONG_LUMINOUS_BASTION_POTION = STRONG_LUMINOUS_BASTION;

    // Tempest Ward Potion (Biome 28): Tempest Ward (3m = 3600t)
    public static final RegistrySupplier<Potion> TEMPEST_WARD = POTIONS.register("tempest_ward",
            () -> new Potion("tempest_ward",
                    new MobEffectInstance(tempestWardEffectHolder(), 3600, 0)
            )
    );
    public static final RegistrySupplier<Potion> TEMPEST_WARD_POTION = TEMPEST_WARD;

    // Long Tempest Ward Potion (Biome 28): Tempest Ward (8m = 9600t)
    public static final RegistrySupplier<Potion> LONG_TEMPEST_WARD = POTIONS.register("long_tempest_ward",
            () -> new Potion("tempest_ward",
                    new MobEffectInstance(tempestWardEffectHolder(), 9600, 0)
            )
    );
    public static final RegistrySupplier<Potion> LONG_TEMPEST_WARD_POTION = LONG_TEMPEST_WARD;

    // Strong Tempest Ward Potion (Biome 28): Tempest Ward II (1m30s = 1800t)
    public static final RegistrySupplier<Potion> STRONG_TEMPEST_WARD = POTIONS.register("strong_tempest_ward",
            () -> new Potion("tempest_ward",
                    new MobEffectInstance(tempestWardEffectHolder(), 1800, 1)
            )
    );
    public static final RegistrySupplier<Potion> STRONG_TEMPEST_WARD_POTION = STRONG_TEMPEST_WARD;

    // Mycelial Ward Potion (Biome 29): Mycelial Ward (3m = 3600t)
    public static final RegistrySupplier<Potion> MYCELIAL_WARD = POTIONS.register("mycelial_ward",
            () -> new Potion("mycelial_ward",
                    new MobEffectInstance(mycelialWardEffectHolder(), 3600, 0)
            )
    );
    public static final RegistrySupplier<Potion> MYCELIAL_WARD_POTION = MYCELIAL_WARD;

    // Long Mycelial Ward Potion (Biome 29): Mycelial Ward (8m = 9600t)
    public static final RegistrySupplier<Potion> LONG_MYCELIAL_WARD = POTIONS.register("long_mycelial_ward",
            () -> new Potion("mycelial_ward",
                    new MobEffectInstance(mycelialWardEffectHolder(), 9600, 0)
            )
    );
    public static final RegistrySupplier<Potion> LONG_MYCELIAL_WARD_POTION = LONG_MYCELIAL_WARD;

    // Strong Mycelial Ward Potion (Biome 29): Mycelial Ward II (1m30s = 1800t)
    public static final RegistrySupplier<Potion> STRONG_MYCELIAL_WARD = POTIONS.register("strong_mycelial_ward",
            () -> new Potion("mycelial_ward",
                    new MobEffectInstance(mycelialWardEffectHolder(), 1800, 1)
            )
    );
    public static final RegistrySupplier<Potion> STRONG_MYCELIAL_WARD_POTION = STRONG_MYCELIAL_WARD;

    // Polarized Sight Potion (Biome 30): Polarized Sight (3m = 3600t)
    public static final RegistrySupplier<Potion> POLARIZED_SIGHT = POTIONS.register("polarized_sight",
            () -> new Potion("polarized_sight",
                    new MobEffectInstance(polarizedSightEffectHolder(), 3600, 0)
            )
    );
    public static final RegistrySupplier<Potion> POLARIZED_SIGHT_POTION = POLARIZED_SIGHT;

    // Long Polarized Sight Potion (Biome 30): Polarized Sight (8m = 9600t)
    public static final RegistrySupplier<Potion> LONG_POLARIZED_SIGHT = POTIONS.register("long_polarized_sight",
            () -> new Potion("polarized_sight",
                    new MobEffectInstance(polarizedSightEffectHolder(), 9600, 0)
            )
    );
    public static final RegistrySupplier<Potion> LONG_POLARIZED_SIGHT_POTION = LONG_POLARIZED_SIGHT;

    // Resin Stride Potion (Biome 31): Resin Stride (3m = 3600t)
    public static final RegistrySupplier<Potion> RESIN_STRIDE = POTIONS.register("resin_stride",
            () -> new Potion("resin_stride",
                    new MobEffectInstance(resinStrideEffectHolder(), 3600, 0)
            )
    );
    public static final RegistrySupplier<Potion> RESIN_STRIDE_POTION = RESIN_STRIDE;

    // Long Resin Stride Potion (Biome 31): Resin Stride (8m = 9600t)
    public static final RegistrySupplier<Potion> LONG_RESIN_STRIDE = POTIONS.register("long_resin_stride",
            () -> new Potion("resin_stride",
                    new MobEffectInstance(resinStrideEffectHolder(), 9600, 0)
            )
    );
    public static final RegistrySupplier<Potion> LONG_RESIN_STRIDE_POTION = LONG_RESIN_STRIDE;

    private static Holder<MobEffect> dampeningEffectHolder() {
        if (ModEffects.DAMPENING.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.DAMPENING.get());
        }
        return ModEffects.DAMPENING;
    }

    private static Holder<MobEffect> galvanicSurgeEffectHolder() {
        if (ModEffects.GALVANIC_SURGE.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.GALVANIC_SURGE.get());
        }
        return ModEffects.GALVANIC_SURGE;
    }

    private static Holder<MobEffect> barrowWardEffectHolder() {
        if (ModEffects.BARROW_WARD.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.BARROW_WARD.get());
        }
        return ModEffects.BARROW_WARD;
    }

    private static Holder<MobEffect> sporeClarityEffectHolder() {
        if (ModEffects.SPORE_CLARITY.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.SPORE_CLARITY.get());
        }
        return ModEffects.SPORE_CLARITY;
    }

    private static Holder<MobEffect> miragePhasingEffectHolder() {
        if (ModEffects.MIRAGE_PHASING.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.MIRAGE_PHASING.get());
        }
        return ModEffects.MIRAGE_PHASING;
    }

    private static Holder<MobEffect> oasisRenewalEffectHolder() {
        if (ModEffects.OASIS_RENEWAL.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.OASIS_RENEWAL.get());
        }
        return ModEffects.OASIS_RENEWAL;
    }

    private static Holder<MobEffect> zephyrWeightEffectHolder() {
        if (ModEffects.ZEPHYR_WEIGHT.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.ZEPHYR_WEIGHT.get());
        }
        return ModEffects.ZEPHYR_WEIGHT;
    }

    private static Holder<MobEffect> sanguineVigorEffectHolder() {
        if (ModEffects.SANGUINE_VIGOR.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.SANGUINE_VIGOR.get());
        }
        return ModEffects.SANGUINE_VIGOR;
    }

    private static Holder<MobEffect> starlightGraceEffectHolder() {
        if (ModEffects.STARLIGHT_GRACE.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.STARLIGHT_GRACE.get());
        }
        return ModEffects.STARLIGHT_GRACE;
    }

    private static Holder<MobEffect> auraCrestEffectHolder() {
        if (ModEffects.AURA_CREST.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.AURA_CREST.get());
        }
        return ModEffects.AURA_CREST;
    }

    private static Holder<MobEffect> borealVigorEffectHolder() {
        if (ModEffects.BOREAL_VIGOR.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.BOREAL_VIGOR.get());
        }
        return ModEffects.BOREAL_VIGOR;
    }

    private static Holder<MobEffect> bastionPoiseEffectHolder() {
        if (ModEffects.BASTION_POISE.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.BASTION_POISE.get());
        }
        return ModEffects.BASTION_POISE;
    }

    private static Holder<MobEffect> umbralAegisEffectHolder() {
        if (ModEffects.UMBRAL_AEGIS.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.UMBRAL_AEGIS.get());
        }
        return ModEffects.UMBRAL_AEGIS;
    }

    private static Holder<MobEffect> vaporVeilEffectHolder() {
        if (ModEffects.VAPOR_VEIL.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.VAPOR_VEIL.get());
        }
        return ModEffects.VAPOR_VEIL;
    }

    private static Holder<MobEffect> mireWardEffectHolder() {
        if (ModEffects.MIRE_WARD.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.MIRE_WARD.get());
        }
        return ModEffects.MIRE_WARD;
    }

    private static Holder<MobEffect> riftStrideEffectHolder() {
        if (ModEffects.RIFT_STRIDE.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.RIFT_STRIDE.get());
        }
        return ModEffects.RIFT_STRIDE;
    }

    private static Holder<MobEffect> luminousBastionEffectHolder() {
        if (ModEffects.LUMINOUS_BASTION.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.LUMINOUS_BASTION.get());
        }
        return ModEffects.LUMINOUS_BASTION;
    }

    private static Holder<MobEffect> tempestWardEffectHolder() {
        if (ModEffects.TEMPEST_WARD.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.TEMPEST_WARD.get());
        }
        return ModEffects.TEMPEST_WARD;
    }

    private static Holder<MobEffect> mycelialWardEffectHolder() {
        if (ModEffects.MYCELIAL_WARD.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.MYCELIAL_WARD.get());
        }
        return ModEffects.MYCELIAL_WARD;
    }

    private static Holder<MobEffect> polarizedSightEffectHolder() {
        if (ModEffects.POLARIZED_SIGHT.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.POLARIZED_SIGHT.get());
        }
        return ModEffects.POLARIZED_SIGHT;
    }

    private static Holder<MobEffect> resinStrideEffectHolder() {
        if (ModEffects.RESIN_STRIDE.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.RESIN_STRIDE.get());
        }
        return ModEffects.RESIN_STRIDE;
    }

    /**
     * Registers Entropica brewing mixes onto a vanilla {@link PotionBrewing.Builder}
     * across Polar biomes (Frost Resistance, Freezing, Decay, Iron Skin, Eclipse Shroud,
     * Dampening, Galvanic Surge, and Barrow Ward).
     */
    public static void registerBrewingMixes(PotionBrewing.Builder builder) {
        if (builder == null) {
            return;
        }
        if (FROST_RESISTANCE.isBound() && ModItems.RIMEBLOOM_PETAL.isBound()) {
            builder.addMix(Potions.AWKWARD, ModItems.RIMEBLOOM_PETAL.get(),
                    BuiltInRegistries.POTION.wrapAsHolder(FROST_RESISTANCE.get()));
        }
        if (FREEZING.isBound() && ModItems.FROST_CORE_SHARD.isBound()) {
            builder.addMix(Potions.AWKWARD, ModItems.FROST_CORE_SHARD.get(),
                    BuiltInRegistries.POTION.wrapAsHolder(FREEZING.get()));
        }
        if (DECAY.isBound() && ModItems.ROT_POWDER.isBound()) {
            builder.addMix(Potions.AWKWARD, ModItems.ROT_POWDER.get(),
                    BuiltInRegistries.POTION.wrapAsHolder(DECAY.get()));
        }
        if (DAMPENING.isBound() && ModItems.VAPOR_CONDENSER_SPORE.isBound()) {
            Holder<Potion> dampeningHolder = BuiltInRegistries.POTION.wrapAsHolder(DAMPENING.get());
            builder.addMix(Potions.AWKWARD, ModItems.VAPOR_CONDENSER_SPORE.get(), dampeningHolder);
            if (LONG_DAMPENING.isBound()) {
                Holder<Potion> longDampeningHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_DAMPENING.get());
                builder.addMix(dampeningHolder, Items.REDSTONE, longDampeningHolder);
            }
        }
        if (GALVANIC_SURGE.isBound() && ModItems.STATIC_FROST_POWDER.isBound()) {
            Holder<Potion> galvanicSurgeHolder = BuiltInRegistries.POTION.wrapAsHolder(GALVANIC_SURGE.get());
            builder.addMix(Potions.AWKWARD, ModItems.STATIC_FROST_POWDER.get(), galvanicSurgeHolder);
            if (LONG_GALVANIC_SURGE.isBound()) {
                Holder<Potion> longGalvanicSurgeHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_GALVANIC_SURGE.get());
                builder.addMix(galvanicSurgeHolder, Items.REDSTONE, longGalvanicSurgeHolder);
            }
        }
        if (BARROW_WARD.isBound() && ModItems.RIME_CAP_SPORES.isBound()) {
            Holder<Potion> barrowWardHolder = BuiltInRegistries.POTION.wrapAsHolder(BARROW_WARD.get());
            builder.addMix(Potions.AWKWARD, ModItems.RIME_CAP_SPORES.get(), barrowWardHolder);
            if (LONG_BARROW_WARD.isBound()) {
                Holder<Potion> longBarrowWardHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_BARROW_WARD.get());
                builder.addMix(barrowWardHolder, Items.REDSTONE, longBarrowWardHolder);
            }
        }
        if (NULL_BUOYANCY.isBound() && ModItems.VOID_CRYSTAL_SHARD.isBound()) {
            Holder<Potion> nullBuoyancyHolder = BuiltInRegistries.POTION.wrapAsHolder(NULL_BUOYANCY.get());
            builder.addMix(Potions.AWKWARD, ModItems.VOID_CRYSTAL_SHARD.get(), nullBuoyancyHolder);
            if (LONG_NULL_BUOYANCY.isBound()) {
                Holder<Potion> longNullBuoyancyHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_NULL_BUOYANCY.get());
                builder.addMix(nullBuoyancyHolder, Items.REDSTONE, longNullBuoyancyHolder);
            }
        }
        if (RADIANT_VITALITY.isBound() && ModItems.LIQUID_VITAE_RESIN.isBound()) {
            Holder<Potion> radiantVitalityHolder = BuiltInRegistries.POTION.wrapAsHolder(RADIANT_VITALITY.get());
            builder.addMix(Potions.AWKWARD, ModItems.LIQUID_VITAE_RESIN.get(), radiantVitalityHolder);
            if (LONG_RADIANT_VITALITY.isBound()) {
                Holder<Potion> longRadiantVitalityHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_RADIANT_VITALITY.get());
                builder.addMix(radiantVitalityHolder, Items.REDSTONE, longRadiantVitalityHolder);
            }
            if (STRONG_RADIANT_VITALITY.isBound()) {
                Holder<Potion> strongRadiantVitalityHolder = BuiltInRegistries.POTION.wrapAsHolder(STRONG_RADIANT_VITALITY.get());
                builder.addMix(radiantVitalityHolder, Items.GLOWSTONE_DUST, strongRadiantVitalityHolder);
            }
        }
        if (TEMPEST_STRIDE.isBound() && ModItems.TEMPEST_BOTTLE.isBound()) {
            Holder<Potion> tempestStrideHolder = BuiltInRegistries.POTION.wrapAsHolder(TEMPEST_STRIDE.get());
            builder.addMix(Potions.AWKWARD, ModItems.TEMPEST_BOTTLE.get(), tempestStrideHolder);
            if (LONG_TEMPEST_STRIDE.isBound()) {
                Holder<Potion> longTempestStrideHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_TEMPEST_STRIDE.get());
                builder.addMix(tempestStrideHolder, Items.REDSTONE, longTempestStrideHolder);
            }
        }
        if (SPORE_CLARITY.isBound() && ModItems.MYCELIAL_SPORE_CAP.isBound()) {
            Holder<Potion> sporeClarityHolder = BuiltInRegistries.POTION.wrapAsHolder(SPORE_CLARITY.get());
            builder.addMix(Potions.AWKWARD, ModItems.MYCELIAL_SPORE_CAP.get(), sporeClarityHolder);
            if (LONG_SPORE_CLARITY.isBound()) {
                Holder<Potion> longSporeClarityHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_SPORE_CLARITY.get());
                builder.addMix(sporeClarityHolder, Items.REDSTONE, longSporeClarityHolder);
            }
        }
        if (MIRAGE_PHASING.isBound() && ModItems.SHIMMERING_MIRAGE_AURA.isBound()) {
            Holder<Potion> miragePhasingHolder = BuiltInRegistries.POTION.wrapAsHolder(MIRAGE_PHASING.get());
            builder.addMix(Potions.AWKWARD, ModItems.SHIMMERING_MIRAGE_AURA.get(), miragePhasingHolder);
            if (LONG_MIRAGE_PHASING.isBound()) {
                Holder<Potion> longMiragePhasingHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_MIRAGE_PHASING.get());
                builder.addMix(miragePhasingHolder, Items.REDSTONE, longMiragePhasingHolder);
            }
        }
        if (OASIS_RENEWAL.isBound() && ModItems.AMBER_NECTAR_BOTTLE.isBound()) {
            Holder<Potion> oasisRenewalHolder = BuiltInRegistries.POTION.wrapAsHolder(OASIS_RENEWAL.get());
            builder.addMix(Potions.AWKWARD, ModItems.AMBER_NECTAR_BOTTLE.get(), oasisRenewalHolder);
            if (LONG_OASIS_RENEWAL.isBound()) {
                Holder<Potion> longOasisRenewalHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_OASIS_RENEWAL.get());
                builder.addMix(oasisRenewalHolder, Items.REDSTONE, longOasisRenewalHolder);
            }
        }
        if (ZEPHYR_WEIGHT.isBound() && ModItems.DUST_CORE_SHARD.isBound()) {
            Holder<Potion> zephyrWeightHolder = BuiltInRegistries.POTION.wrapAsHolder(ZEPHYR_WEIGHT.get());
            builder.addMix(Potions.AWKWARD, ModItems.DUST_CORE_SHARD.get(), zephyrWeightHolder);
            if (LONG_ZEPHYR_WEIGHT.isBound()) {
                Holder<Potion> longZephyrWeightHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_ZEPHYR_WEIGHT.get());
                builder.addMix(zephyrWeightHolder, Items.REDSTONE, longZephyrWeightHolder);
            }
        }
        if (SANGUINE_VIGOR.isBound() && ModItems.SANGUINE_HEART_GEL.isBound()) {
            Holder<Potion> sanguineVigorHolder = BuiltInRegistries.POTION.wrapAsHolder(SANGUINE_VIGOR.get());
            builder.addMix(Potions.AWKWARD, ModItems.SANGUINE_HEART_GEL.get(), sanguineVigorHolder);
            if (LONG_SANGUINE_VIGOR.isBound()) {
                Holder<Potion> longSanguineVigorHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_SANGUINE_VIGOR.get());
                builder.addMix(sanguineVigorHolder, Items.REDSTONE, longSanguineVigorHolder);
            }
        }
        if (STARLIGHT_GRACE.isBound() && ModItems.STARDUST_FRAGMENT.isBound()) {
            Holder<Potion> starlightGraceHolder = BuiltInRegistries.POTION.wrapAsHolder(STARLIGHT_GRACE.get());
            builder.addMix(Potions.AWKWARD, ModItems.STARDUST_FRAGMENT.get(), starlightGraceHolder);
            if (LONG_STARLIGHT_GRACE.isBound()) {
                Holder<Potion> longStarlightGraceHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_STARLIGHT_GRACE.get());
                builder.addMix(starlightGraceHolder, Items.REDSTONE, longStarlightGraceHolder);
            }
        }
        if (AURA_CREST.isBound() && ModItems.AURA_GLAZED_PINION.isBound()) {
            Holder<Potion> auraCrestHolder = BuiltInRegistries.POTION.wrapAsHolder(AURA_CREST.get());
            builder.addMix(Potions.AWKWARD, ModItems.AURA_GLAZED_PINION.get(), auraCrestHolder);
            if (LONG_AURA_CREST.isBound()) {
                Holder<Potion> longAuraCrestHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_AURA_CREST.get());
                builder.addMix(auraCrestHolder, Items.REDSTONE, longAuraCrestHolder);
            }
        }
        if (BOREAL_VIGOR.isBound()) {
            Holder<Potion> borealVigorHolder = BuiltInRegistries.POTION.wrapAsHolder(BOREAL_VIGOR.get());
            if (ModItems.THICK_TUNDRA_FUR.isBound()) {
                builder.addMix(Potions.AWKWARD, ModItems.THICK_TUNDRA_FUR.get(), borealVigorHolder);
            }
            if (ModItems.SILVER_NEEDLES.isBound()) {
                builder.addMix(Potions.AWKWARD, ModItems.SILVER_NEEDLES.get(), borealVigorHolder);
            }
            if (LONG_BOREAL_VIGOR.isBound()) {
                Holder<Potion> longBorealVigorHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_BOREAL_VIGOR.get());
                builder.addMix(borealVigorHolder, Items.REDSTONE, longBorealVigorHolder);
            }
        }
        if (BASTION_POISE.isBound() && ModItems.RUNIC_AEGIS_SHELL_SHARD.isBound()) {
            Holder<Potion> bastionPoiseHolder = BuiltInRegistries.POTION.wrapAsHolder(BASTION_POISE.get());
            builder.addMix(Potions.AWKWARD, ModItems.RUNIC_AEGIS_SHELL_SHARD.get(), bastionPoiseHolder);
            if (LONG_BASTION_POISE.isBound()) {
                Holder<Potion> longBastionPoiseHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_BASTION_POISE.get());
                builder.addMix(bastionPoiseHolder, Items.REDSTONE, longBastionPoiseHolder);
            }
        }
        if (UMBRAL_AEGIS.isBound() && ModItems.ECLIPSE_IBEX_HORN.isBound()) {
            Holder<Potion> umbralAegisHolder = BuiltInRegistries.POTION.wrapAsHolder(UMBRAL_AEGIS.get());
            builder.addMix(Potions.AWKWARD, ModItems.ECLIPSE_IBEX_HORN.get(), umbralAegisHolder);
            if (LONG_UMBRAL_AEGIS.isBound()) {
                Holder<Potion> longUmbralAegisHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_UMBRAL_AEGIS.get());
                builder.addMix(umbralAegisHolder, Items.REDSTONE, longUmbralAegisHolder);
            }
            if (STRONG_UMBRAL_AEGIS.isBound()) {
                Holder<Potion> strongUmbralAegisHolder = BuiltInRegistries.POTION.wrapAsHolder(STRONG_UMBRAL_AEGIS.get());
                builder.addMix(umbralAegisHolder, Items.GLOWSTONE_DUST, strongUmbralAegisHolder);
            }
        }
        if (VAPOR_VEIL.isBound() && ModItems.VAPOR_MIST_PELT.isBound()) {
            Holder<Potion> vaporVeilHolder = BuiltInRegistries.POTION.wrapAsHolder(VAPOR_VEIL.get());
            builder.addMix(Potions.AWKWARD, ModItems.VAPOR_MIST_PELT.get(), vaporVeilHolder);
            if (LONG_VAPOR_VEIL.isBound()) {
                Holder<Potion> longVaporVeilHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_VAPOR_VEIL.get());
                builder.addMix(vaporVeilHolder, Items.REDSTONE, longVaporVeilHolder);
            }
            if (STRONG_VAPOR_VEIL.isBound()) {
                Holder<Potion> strongVaporVeilHolder = BuiltInRegistries.POTION.wrapAsHolder(STRONG_VAPOR_VEIL.get());
                builder.addMix(vaporVeilHolder, Items.GLOWSTONE_DUST, strongVaporVeilHolder);
            }
        }
        if (MIRE_WARD.isBound() && ModItems.BOREAL_HEATHER_ITEM.isBound()) {
            Holder<Potion> mireWardHolder = BuiltInRegistries.POTION.wrapAsHolder(MIRE_WARD.get());
            builder.addMix(Potions.AWKWARD, ModItems.BOREAL_HEATHER_ITEM.get(), mireWardHolder);
            if (LONG_MIRE_WARD.isBound()) {
                Holder<Potion> longMireWardHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_MIRE_WARD.get());
                builder.addMix(mireWardHolder, Items.REDSTONE, longMireWardHolder);
            }
            if (STRONG_MIRE_WARD.isBound()) {
                Holder<Potion> strongMireWardHolder = BuiltInRegistries.POTION.wrapAsHolder(STRONG_MIRE_WARD.get());
                builder.addMix(mireWardHolder, Items.GLOWSTONE_DUST, strongMireWardHolder);
            }
        }
        if (RIFT_STRIDE.isBound()) {
            Holder<Potion> riftStrideHolder = BuiltInRegistries.POTION.wrapAsHolder(RIFT_STRIDE.get());
            if (ModItems.VOID_WEAVER_VINE_ITEM.isBound()) {
                builder.addMix(Potions.AWKWARD, ModItems.VOID_WEAVER_VINE_ITEM.get(), riftStrideHolder);
            }
            if (ModItems.VOID_ROOT_CORD.isBound()) {
                builder.addMix(Potions.AWKWARD, ModItems.VOID_ROOT_CORD.get(), riftStrideHolder);
            }
            if (LONG_RIFT_STRIDE.isBound()) {
                Holder<Potion> longRiftStrideHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_RIFT_STRIDE.get());
                builder.addMix(riftStrideHolder, Items.REDSTONE, longRiftStrideHolder);
            }
            if (STRONG_RIFT_STRIDE.isBound()) {
                Holder<Potion> strongRiftStrideHolder = BuiltInRegistries.POTION.wrapAsHolder(STRONG_RIFT_STRIDE.get());
                builder.addMix(riftStrideHolder, Items.GLOWSTONE_DUST, strongRiftStrideHolder);
            }
        }
        if (LUMINOUS_BASTION.isBound()) {
            Holder<Potion> luminousBastionHolder = BuiltInRegistries.POTION.wrapAsHolder(LUMINOUS_BASTION.get());
            if (ModItems.VITAE_ORCHID_ITEM.isBound()) {
                builder.addMix(Potions.AWKWARD, ModItems.VITAE_ORCHID_ITEM.get(), luminousBastionHolder);
            }
            if (ModItems.KINTSUGI_SAPPHIRE.isBound()) {
                builder.addMix(Potions.AWKWARD, ModItems.KINTSUGI_SAPPHIRE.get(), luminousBastionHolder);
            }
            if (LONG_LUMINOUS_BASTION.isBound()) {
                Holder<Potion> longLuminousBastionHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_LUMINOUS_BASTION.get());
                builder.addMix(luminousBastionHolder, Items.REDSTONE, longLuminousBastionHolder);
            }
            if (STRONG_LUMINOUS_BASTION.isBound()) {
                Holder<Potion> strongLuminousBastionHolder = BuiltInRegistries.POTION.wrapAsHolder(STRONG_LUMINOUS_BASTION.get());
                builder.addMix(luminousBastionHolder, Items.GLOWSTONE_DUST, strongLuminousBastionHolder);
            }
        }
        if (TEMPEST_WARD.isBound()) {
            Holder<Potion> tempestWardHolder = BuiltInRegistries.POTION.wrapAsHolder(TEMPEST_WARD.get());
            if (ModItems.FULGURITE_SHARD.isBound()) {
                builder.addMix(Potions.AWKWARD, ModItems.FULGURITE_SHARD.get(), tempestWardHolder);
            }
            if (ModItems.FULGURITE_BRAMBLE_ITEM.isBound()) {
                builder.addMix(Potions.AWKWARD, ModItems.FULGURITE_BRAMBLE_ITEM.get(), tempestWardHolder);
            }
            if (LONG_TEMPEST_WARD.isBound()) {
                Holder<Potion> longTempestWardHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_TEMPEST_WARD.get());
                builder.addMix(tempestWardHolder, Items.REDSTONE, longTempestWardHolder);
            }
            if (STRONG_TEMPEST_WARD.isBound()) {
                Holder<Potion> strongTempestWardHolder = BuiltInRegistries.POTION.wrapAsHolder(STRONG_TEMPEST_WARD.get());
                builder.addMix(tempestWardHolder, Items.GLOWSTONE_DUST, strongTempestWardHolder);
            }
        }
        if (MYCELIAL_WARD.isBound()) {
            Holder<Potion> mycelialWardHolder = BuiltInRegistries.POTION.wrapAsHolder(MYCELIAL_WARD.get());
            if (ModItems.GOLDEN_SPORE_SAC.isBound()) {
                builder.addMix(Potions.AWKWARD, ModItems.GOLDEN_SPORE_SAC.get(), mycelialWardHolder);
            }
            if (ModItems.YELLOW_SPORE_POD_ITEM.isBound()) {
                builder.addMix(Potions.AWKWARD, ModItems.YELLOW_SPORE_POD_ITEM.get(), mycelialWardHolder);
            }
            if (LONG_MYCELIAL_WARD.isBound()) {
                Holder<Potion> longMycelialWardHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_MYCELIAL_WARD.get());
                builder.addMix(mycelialWardHolder, Items.REDSTONE, longMycelialWardHolder);
            }
            if (STRONG_MYCELIAL_WARD.isBound()) {
                Holder<Potion> strongMycelialWardHolder = BuiltInRegistries.POTION.wrapAsHolder(STRONG_MYCELIAL_WARD.get());
                builder.addMix(mycelialWardHolder, Items.GLOWSTONE_DUST, strongMycelialWardHolder);
            }
        }
        if (POLARIZED_SIGHT.isBound() && ModItems.MIRAGE_POLLEN.isBound()) {
            Holder<Potion> polarizedSightHolder = BuiltInRegistries.POTION.wrapAsHolder(POLARIZED_SIGHT.get());
            builder.addMix(Potions.AWKWARD, ModItems.MIRAGE_POLLEN.get(), polarizedSightHolder);
            if (LONG_POLARIZED_SIGHT.isBound()) {
                Holder<Potion> longPolarizedSightHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_POLARIZED_SIGHT.get());
                builder.addMix(polarizedSightHolder, Items.REDSTONE, longPolarizedSightHolder);
            }
        }
        if (RESIN_STRIDE.isBound() && ModItems.PINE_ROSIN_BEAD.isBound()) {
            Holder<Potion> resinStrideHolder = BuiltInRegistries.POTION.wrapAsHolder(RESIN_STRIDE.get());
            builder.addMix(Potions.AWKWARD, ModItems.PINE_ROSIN_BEAD.get(), resinStrideHolder);
            if (LONG_RESIN_STRIDE.isBound()) {
                Holder<Potion> longResinStrideHolder = BuiltInRegistries.POTION.wrapAsHolder(LONG_RESIN_STRIDE.get());
                builder.addMix(resinStrideHolder, Items.REDSTONE, longResinStrideHolder);
            }
        }
        if (IRON_SKIN.isBound() && ModItems.AEGIS_SPIRE_PETAL.isBound()) {
            builder.addMix(Potions.AWKWARD, ModItems.AEGIS_SPIRE_PETAL.get(),
                    BuiltInRegistries.POTION.wrapAsHolder(IRON_SKIN.get()));
        }
        if (ECLIPSE_SHROUD.isBound() && ModBlocks.SHADOWED_ECLIPSE_MOSS.isBound()) {
            builder.addMix(Potions.AWKWARD, ModBlocks.SHADOWED_ECLIPSE_MOSS.get().asItem(),
                    BuiltInRegistries.POTION.wrapAsHolder(ECLIPSE_SHROUD.get()));
        }
    }
}
