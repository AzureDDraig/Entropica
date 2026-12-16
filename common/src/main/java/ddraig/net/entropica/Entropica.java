package ddraig.net.entropica;

import ddraig.net.entropica.command.ModCommands;
import ddraig.net.entropica.event.EssenceMappingEvents;
import ddraig.net.entropica.event.MobDropHandler;
import ddraig.net.entropica.event.ModEntityEvents;
import ddraig.net.entropica.network.ModNetwork;
import ddraig.net.entropica.registry.*;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

public class Entropica {
    public static final String MODID = "entropica";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static void init() {
        LOGGER.info("Entropica: Where Life Fuels Progress - Common Initialization starting.");

        // --- Register the Registries ---
        ModDataComponents.COMPONENTS.register();
        ModEffects.EFFECTS.register();
        ModPotions.POTIONS.register();
        ModBlocks.BLOCKS.register();

        ModItems.ITEMS.register();
        ModBlockEntities.BLOCK_ENTITIES.register();
        ModEntityTypes.ENTITY_TYPES.register();
        ModParticles.PARTICLES.register();
        ModRecipes.register();
        ModSounds.SOUNDS.register();
        ModMenuTypes.MENU_TYPES.register();
        ModCarvers.register();
        ModFeatures.register();
        ModStructures.register();
        ModCreativeTabs.CREATIVE_MODE_TABS.register();

        // --- Initialize Multi-Noise Biome Placements & Optional TerraBlender Bridge during Common Setup ---
        dev.architectury.event.events.common.LifecycleEvent.SETUP.register(() -> {
            ddraig.net.entropica.worldgen.biome.EntropicaBiomePlacements.registerAll();
            ddraig.net.entropica.worldgen.biome.EntropicaBiomeAtmospheres.registerAll();
            ddraig.net.entropica.worldgen.biome.TerraBlenderCompatBridge.tryRegisterSurfaceRulesWithTerraBlender();

            // Biome 15 (2.15 Dust-Crusted Bergs): Furnace Fuels & Compostable Flora
            if (ModItems.DRY_FIBERS.isBound()) {
                dev.architectury.registry.fuel.FuelRegistry.register(1600, ModItems.DRY_FIBERS.get());
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.DRY_FIBERS.get(), 0.3F);
            }
            if (ModItems.TOUGH_FIBER_ROPE_ITEM.isBound()) {
                dev.architectury.registry.fuel.FuelRegistry.register(300, ModItems.TOUGH_FIBER_ROPE_ITEM.get());
            }
            if (ModItems.WIND_BLOWN_DUST_SCRUB_ITEM.isBound()) {
                dev.architectury.registry.fuel.FuelRegistry.register(100, ModItems.WIND_BLOWN_DUST_SCRUB_ITEM.get());
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.WIND_BLOWN_DUST_SCRUB_ITEM.get(), 0.5F);
            }

            // Biome 16 (2.16 Blood-Ice Shallows): Compostable Red Algae
            if (ModItems.RED_ALGAE_ITEM.isBound()) {
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.RED_ALGAE_ITEM.get(), 0.5F);
            }

            // Biome 23 (3.23 Boreal Heath): Rotten Peat 2400-tick (12-item) Furnace Fuel & Compostables
            if (ModItems.ROTTEN_PEAT_ITEM.isBound()) {
                dev.architectury.registry.fuel.FuelRegistry.register(2400, ModItems.ROTTEN_PEAT_ITEM.get());
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.ROTTEN_PEAT_ITEM.get(), 0.65F);
            }
            if (ModItems.BOREAL_HEATHER_ITEM.isBound()) {
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.BOREAL_HEATHER_ITEM.get(), 0.65F);
            }

            // Biome 26 (3.26 Void-Cracked Alpine): Compostable Chasm Flora
            if (ModItems.VOID_WEAVER_VINE_ITEM.isBound()) {
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.VOID_WEAVER_VINE_ITEM.get(), 0.5F);
            }
            if (ModItems.NULL_FIELD_BRAMBLE_ITEM.isBound()) {
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.NULL_FIELD_BRAMBLE_ITEM.get(), 0.65F);
            }

            // Biome 33 (3.33 Blood-Stone Ridges & Shared Sanguine Flora): Compostables
            if (ModItems.CRIMSON_RIDGE_MOSS_ITEM.isBound()) {
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.CRIMSON_RIDGE_MOSS_ITEM.get(), 0.65F);
            }
            if (ModItems.TALL_SANGUINE_LILY_ITEM.isBound()) {
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.TALL_SANGUINE_LILY_ITEM.get(), 0.65F);
            }
            if (ModItems.SANGUINE_CHALICE_BLOOM_ITEM.isBound()) {
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.SANGUINE_CHALICE_BLOOM_ITEM.get(), 0.65F);
            }
            if (ModItems.CRIMSON_VEIN_FERN_ITEM.isBound()) {
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.CRIMSON_VEIN_FERN_ITEM.get(), 0.65F);
            }
            if (ModItems.SANGUINE_CLIFF_TENDRIL_ITEM.isBound()) {
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.SANGUINE_CLIFF_TENDRIL_ITEM.get(), 0.50F);
            }
            if (ModItems.HEMATITE_SPURGE_ITEM.isBound()) {
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.HEMATITE_SPURGE_ITEM.get(), 0.50F);
            }

            // Biome 34 (3.34 Astral Valleys & Shared Astral/Taiga Flora): Compostables
            if (ModItems.ASTRAL_LUPINE_ITEM.isBound()) {
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.ASTRAL_LUPINE_ITEM.get(), 0.65F);
            }
            if (ModItems.SILVER_STAR_FERN_ITEM.isBound()) {
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.SILVER_STAR_FERN_ITEM.get(), 0.65F);
            }
            if (ModItems.STAR_DEW_BEARD_MOSS_ITEM.isBound()) {
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.STAR_DEW_BEARD_MOSS_ITEM.get(), 0.50F);
            }

            // Biome 35 (3.35 Aura Alpine Flora): Compostables
            if (ModItems.ALPINE_EDELWEISS_ITEM.isBound()) {
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.ALPINE_EDELWEISS_ITEM.get(), 0.65F);
            }
            if (ModItems.AURA_WIND_BELL_ITEM.isBound()) {
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.AURA_WIND_BELL_ITEM.get(), 0.65F);
            }
            if (ModItems.ZEPHYR_RIBBON_VINE_ITEM.isBound()) {
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.ZEPHYR_RIBBON_VINE_ITEM.get(), 0.50F);
            }

            // Biome 36 (3.36 Cold Abyssal Chasm Flora & Moss): Compostables
            if (ModItems.ABYSSAL_CHASM_MOSS_ITEM.isBound()) {
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.ABYSSAL_CHASM_MOSS_ITEM.get(), 0.65F);
            }
            if (ModItems.ABYSSAL_LICHEN_ITEM.isBound()) {
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.ABYSSAL_LICHEN_ITEM.get(), 0.50F);
            }
            if (ModItems.HADAL_BELL_ANEMONE_ITEM.isBound()) {
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.HADAL_BELL_ANEMONE_ITEM.get(), 0.65F);
            }
            if (ModItems.ABYSS_RIME_TENDRIL_ITEM.isBound()) {
                net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.ABYSS_RIME_TENDRIL_ITEM.get(), 0.50F);
            }
        });

        // --- Register Network Receiver and Commands ---
        ModNetwork.register();
        ModCommands.register();

        // --- Register Common Events ---
        ModEntityEvents.register();
        EssenceMappingEvents.register();
        MobDropHandler.register();
        ddraig.net.entropica.event.ParalyzedEventHandler.register();
        ddraig.net.entropica.event.CodexJoinHandler.register();
        ddraig.net.entropica.event.MobObservationHandler.register();
        ddraig.net.entropica.event.CodexCraftingLockHandler.register();
        ddraig.net.entropica.event.CelestialJournalLootHandler.register();
        ddraig.net.entropica.event.StaticCombatHandler.register();
        ddraig.net.entropica.event.BarrowCombatHandler.register();
        ddraig.net.entropica.event.NullFringeCombatHandler.register();
        ddraig.net.entropica.event.SanguineCombatHandler.register();

        // --- Gravity Field Tick Loop ---
        dev.architectury.event.events.common.TickEvent.SERVER_LEVEL_POST.register(level -> {
            ddraig.net.entropica.gravity.GravityFieldManager.tickLevel(level);
            ddraig.net.entropica.gravity.GravityFieldManager.cleanupExitedEntities(level);
            if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                ddraig.net.entropica.spell.engine.SpellCombatReactionEngine.tickServerLevelHexes(serverLevel);
                ddraig.net.entropica.spell.engine.SpellLingeringZoneManager.tickServerLevel(serverLevel);
                ddraig.net.entropica.item.SpellgemSeedItem.tickServerLevel(serverLevel);
            }
        });

        // --- Lingering Spell Zone Lifecycle (Materialize Pending Skyfalls on Stop & Prevent Cross-World Leaks) ---
        dev.architectury.event.events.common.LifecycleEvent.SERVER_STARTING.register(
                server -> ddraig.net.entropica.spell.engine.SpellLingeringZoneManager.clearAllZones()
        );
        dev.architectury.event.events.common.LifecycleEvent.SERVER_STOPPING.register(
                ddraig.net.entropica.spell.engine.SpellLingeringZoneManager::flushAndClearAllZones
        );

        // --- Graviton Soles Player Tick, Fall Damage Immunity & Barrier CCD ---
        dev.architectury.event.events.common.TickEvent.PLAYER_POST.register(player -> {
            ddraig.net.entropica.item.biome11.StormKiteGliderItem.tickPlayerGliding(player);
            ddraig.net.entropica.item.biome26.RiftStepBootsItem.tickRiftBoots(player);
            ddraig.net.entropica.effect.RiftStrideEffect.tickClientAndServerGlide(player);
            ddraig.net.entropica.gravity.GravityApi.tickGravitonSoles(player);
            if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                net.minecraft.world.phys.Vec3 prev = new net.minecraft.world.phys.Vec3(serverPlayer.xOld, serverPlayer.yOld, serverPlayer.zOld);
                net.minecraft.world.phys.Vec3 curr = serverPlayer.position();
                if (prev.distanceToSqr(curr) > 1e-6) {
                    ddraig.net.entropica.forcefield.BarrierFieldManager.checkMovementCollisions(serverPlayer, prev, curr);
                }
                // Section 6.32 Null_U Sensory Blackout Hex: eating Mushroom Stew / Soup cleanses the abyssal blackout!
                if (serverPlayer.isUsingItem() && serverPlayer.getUseItemRemainingTicks() <= 1) {
                    net.minecraft.world.item.ItemStack using = serverPlayer.getUseItem();
                    if (using.is(net.minecraft.world.item.Items.MUSHROOM_STEW)
                            || using.is(net.minecraft.world.item.Items.SUSPICIOUS_STEW)
                            || using.is(net.minecraft.world.item.Items.RABBIT_STEW)
                            || using.is(net.minecraft.world.item.Items.BEETROOT_SOUP)) {
                        net.minecraft.nbt.CompoundTag pData = ddraig.net.entropica.util.EntityHelper.getPersistentData(serverPlayer);
                        if ("NULL_U".equals(pData.getString("SpellHexType").orElse(""))) {
                            ddraig.net.entropica.spell.engine.SpellCombatReactionEngine.purifyHexesAndNegativeEffects(serverPlayer);
                        }
                    }
                }
                ddraig.net.entropica.worldgen.structure.FrostVeiledRunicSpireStructure.tickSpireHypothermiaHazard(serverPlayer);
                ddraig.net.entropica.worldgen.structure.AuroralWellspringStructure.tickWellspringThermalEffects(serverPlayer);
                ddraig.net.entropica.worldgen.structure.AegisShieldingMonolithStructure.tickMonolithFieldEffects(serverPlayer);
                ddraig.net.entropica.item.SpaceRingItem.tickPlayerSpaceRings(serverPlayer);
            }
        });

        dev.architectury.event.events.common.EntityEvent.LIVING_HURT.register((entity, source, amount) -> {
            if (entity instanceof net.minecraft.world.entity.LivingEntity livingTarget) {
                var wardRes = ddraig.net.entropica.spell.engine.SpellCombatReactionEngine.interceptWardDamage(livingTarget, source, amount);
                if (wardRes.interruptsFurtherEvaluation()) {
                    return wardRes;
                }
            }
            if (source.is(net.minecraft.tags.DamageTypeTags.IS_FALL)) {
                if (ddraig.net.entropica.gravity.GravityApi.hasGravitonSoles(entity)
                        || entity.removeTag("entropica:bouncepad_immune")) {
                    entity.resetFallDistance();
                    return dev.architectury.event.EventResult.interruptFalse();
                }
            }
            return dev.architectury.event.EventResult.pass();
        });

        // --- Boss Arena Barrier Dissolution on Boss Defeat ---
        dev.architectury.event.events.common.EntityEvent.LIVING_DEATH.register((entity, source) -> {
            if (!entity.level().isClientSide() && entity instanceof net.minecraft.world.entity.LivingEntity living) {
                ddraig.net.entropica.forcefield.BarrierFieldManager.onLivingDeath(living);
                ddraig.net.entropica.spell.engine.SpellCombatReactionEngine.onLivingDeathHexContagion(living);
            }
            return dev.architectury.event.EventResult.pass();
        });

        // --- Umbral Anchored Sentry Natural Dark-Spawn Suppression & Spellgem Seed Tracking ---
        dev.architectury.event.events.common.EntityEvent.ADD.register((entity, level) -> {
            if (!level.isClientSide() && entity instanceof net.minecraft.world.entity.item.ItemEntity itemEntity) {
                ddraig.net.entropica.item.SpellgemSeedItem.trackDroppedEntity(itemEntity);
            }
            if (!level.isClientSide()
                    && level instanceof net.minecraft.server.level.ServerLevel srv
                    && entity instanceof net.minecraft.world.entity.Mob mob
                    && entity instanceof net.minecraft.world.entity.monster.Enemy
                    && !(entity instanceof ddraig.net.entropica.entity.SpellEidolonEntity)
                    && mob.tickCount == 0
                    && !mob.isPersistenceRequired()
                    && ddraig.net.entropica.entity.SpellEidolonEntity.shouldSuppressUmbralNaturalSpawn(mob)
                    && ddraig.net.entropica.entity.SpellEidolonEntity.isUmbralSentrySuppressingSpawns(srv, mob.blockPosition())) {
                return dev.architectury.event.EventResult.interruptFalse();
            }
            return dev.architectury.event.EventResult.pass();
        });

        // --- Firmament Weaver Proximity Dispel on Shift + Left Click Block ---
        dev.architectury.event.events.common.InteractionEvent.LEFT_CLICK_BLOCK.register((player, hand, pos, direction) -> {
            if (player.isShiftKeyDown() && player.getItemInHand(hand).getItem() instanceof ddraig.net.entropica.item.FirmamentWeaverItem) {
                if (ddraig.net.entropica.item.FirmamentWeaverItem.dispelNearestBarrier(player)) {
                    return net.minecraft.world.InteractionResult.SUCCESS;
                }
            }
            if (!player.level().isClientSide() && player.level() instanceof net.minecraft.server.level.ServerLevel srv) {
                if (ddraig.net.entropica.spell.engine.SpellExecutionEngine.tryDischargePrimedTouchStrikeOnBlock(srv, player, pos, direction)) {
                    return net.minecraft.world.InteractionResult.SUCCESS;
                }
            }
            return net.minecraft.world.InteractionResult.PASS;
        });

        // --- Bottled Eschaton & Singularity Transmuted Elixir Consumption ---
        dev.architectury.event.events.common.InteractionEvent.RIGHT_CLICK_ITEM.register((player, hand) -> {
            net.minecraft.world.item.ItemStack held = player.getItemInHand(hand);
            net.minecraft.world.item.component.CustomData custom = held.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
            if (custom != null) {
                String elixirType = custom.copyTag().getString("SpellApexElixirType").orElse("");
                if (!elixirType.isEmpty()) {
                    if (!player.level().isClientSide() && player.level() instanceof net.minecraft.server.level.ServerLevel srv) {
                        ddraig.net.entropica.spell.mutation.element.ApexEschatonSingularityHelper.consumeTransmutedElixir(srv, player, held, hand, elixirType);
                    }
                    return net.minecraft.world.InteractionResult.SUCCESS;
                }
            }
            // Section 2.1.6 & 8.5: Engraved Weapons & Tools cast their socketed Spellgem on Right-Click
            if (!held.isEmpty()
                    && !(held.getItem() instanceof ddraig.net.entropica.item.CastingApparatusItem)
                    && !(held.getItem() instanceof ddraig.net.entropica.item.DynamicVisWeaponItem)
                    && held.has(ModDataComponents.CASTING_APPARATUS_STATE.get())) {
                if (!player.level().isClientSide() && player.level() instanceof net.minecraft.server.level.ServerLevel srv) {
                    ddraig.net.entropica.spell.engine.SpellExecutionEngine.castFromApparatus(srv, player, hand, held);
                }
                return net.minecraft.world.InteractionResult.SUCCESS;
            }
            return net.minecraft.world.InteractionResult.PASS;
        });

        LOGGER.info("Entropica: Common Initialization completed.");
    }
}