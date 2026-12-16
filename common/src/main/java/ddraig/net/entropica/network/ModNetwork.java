package ddraig.net.entropica.network;

import ddraig.net.entropica.block.entity.AethericSynthesizerBlockEntity;
import ddraig.net.entropica.block.entity.CreativeMateriaGeneratorBlockEntity;
import ddraig.net.entropica.block.entity.CreativeParticleGeneratorBlockEntity;
import ddraig.net.entropica.component.VisWeaponState;
import ddraig.net.entropica.item.DynamicVisWeaponItem;
import ddraig.net.entropica.registry.ModDataComponents;
import dev.architectury.networking.NetworkManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public class ModNetwork {

    public static void register() {
        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                GeneratorScrollPayload.TYPE,
                GeneratorScrollPayload.STREAM_CODEC,
                ModNetwork::handleGeneratorScroll
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                ParticleGeneratorScrollPayload.TYPE,
                ParticleGeneratorScrollPayload.STREAM_CODEC,
                ModNetwork::handleParticleGeneratorScroll
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                TerminalCraftPayload.TYPE,
                TerminalCraftPayload.STREAM_CODEC,
                ModNetwork::handleTerminalCraft
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                WeaponNamingPayload.TYPE,
                WeaponNamingPayload.STREAM_CODEC,
                ModNetwork::handleNaming
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                MonocleLensSwapPayload.TYPE,
                MonocleLensSwapPayload.STREAM_CODEC,
                ModNetwork::handleMonocleLensSwap
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                TelescopeAimPayload.TYPE,
                TelescopeAimPayload.STREAM_CODEC,
                ModNetwork::handleTelescopeAim
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                AstralLensAimPayload.TYPE,
                AstralLensAimPayload.STREAM_CODEC,
                ModNetwork::handleAstralLensAim
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                SyncChartedConnectionsPayload.TYPE,
                SyncChartedConnectionsPayload.STREAM_CODEC,
                ModNetwork::handleSyncChartedConnections
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                ConstellationDiscoveryPayload.TYPE,
                ConstellationDiscoveryPayload.STREAM_CODEC,
                ModNetwork::handleConstellationDiscovery
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                ReinscribeStarChartPayload.TYPE,
                ReinscribeStarChartPayload.STREAM_CODEC,
                ModNetwork::handleReinscribeStarChart
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.S2C,
                SyncAstralProgressPayload.TYPE,
                SyncAstralProgressPayload.STREAM_CODEC,
                ModNetwork::handleSyncAstralProgress
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.S2C,
                SyncSupernovaPayload.TYPE,
                SyncSupernovaPayload.STREAM_CODEC,
                ModNetwork::handleSyncSupernova
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                AstrolabeScrollPayload.TYPE,
                AstrolabeScrollPayload.STREAM_CODEC,
                ModNetwork::handleAstrolabeScroll
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                GravityFlipPayload.TYPE,
                GravityFlipPayload.STREAM_CODEC,
                ModNetwork::handleGravityFlip
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.S2C,
                BarrierImpactPayload.TYPE,
                BarrierImpactPayload.STREAM_CODEC,
                ModNetwork::handleBarrierImpact
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                UpdateBarrierConfigPayload.TYPE,
                UpdateBarrierConfigPayload.STREAM_CODEC,
                ModNetwork::handleUpdateBarrierConfig
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                WeaverScrollPayload.TYPE,
                WeaverScrollPayload.STREAM_CODEC,
                ModNetwork::handleWeaverScroll
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                SpellApparatusScrollPayload.TYPE,
                SpellApparatusScrollPayload.STREAM_CODEC,
                ModNetwork::handleSpellApparatusScroll
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                ArcaneScribingActionPayload.TYPE,
                ArcaneScribingActionPayload.STREAM_CODEC,
                ModNetwork::handleArcaneScribingAction
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                JournalBookmarkPayload.TYPE,
                JournalBookmarkPayload.STREAM_CODEC,
                ModNetwork::handleJournalBookmark
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.S2C,
                SpellVfxEventPayload.TYPE,
                SpellVfxEventPayload.STREAM_CODEC,
                ModNetwork::handleSpellVfxEvent
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.S2C,
                SyncArcaneWingsPayload.TYPE,
                SyncArcaneWingsPayload.STREAM_CODEC,
                ModNetwork::handleSyncArcaneWings
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.S2C,
                SyncSpellWardPayload.TYPE,
                SyncSpellWardPayload.STREAM_CODEC,
                ModNetwork::handleSyncSpellWard
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.S2C,
                SyncCodexDataPayload.TYPE,
                SyncCodexDataPayload.STREAM_CODEC,
                ModNetwork::handleSyncCodexData
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                UpdateCodexStatePayload.TYPE,
                UpdateCodexStatePayload.STREAM_CODEC,
                ModNetwork::handleUpdateCodexState
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                OpenSpaceRingPayload.TYPE,
                OpenSpaceRingPayload.STREAM_CODEC,
                ModNetwork::handleOpenSpaceRing
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                SpaceRingActionPayload.TYPE,
                SpaceRingActionPayload.STREAM_CODEC,
                ModNetwork::handleSpaceRingAction
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.S2C,
                SpaceRingSyncPayload.TYPE,
                SpaceRingSyncPayload.STREAM_CODEC,
                ModNetwork::handleSpaceRingSync
        );

        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                UpdateAutocastPedestalPayload.TYPE,
                UpdateAutocastPedestalPayload.STREAM_CODEC,
                ModNetwork::handleUpdateAutocastPedestal
        );
    }

    public static void handleBarrierImpact(final BarrierImpactPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player != null && player.level() != null) {
                net.minecraft.world.entity.Entity entity = player.level().getEntity(data.entityId());
                if (entity instanceof ddraig.net.entropica.entity.forcefield.ForcefieldBarrierEntity barrier) {
                    barrier.addRipple(new net.minecraft.world.phys.Vec3(data.x(), data.y(), data.z()), data.intensity());
                }
            }
        });
    }

    public static void handleUpdateBarrierConfig(final UpdateBarrierConfigPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player != null && player.level() != null) {
                net.minecraft.world.entity.Entity entity = player.level().getEntity(data.entityId());
                if (entity instanceof ddraig.net.entropica.entity.forcefield.ForcefieldBarrierEntity barrier) {
                    if (!barrier.isAlive() || barrier.isRemoved() || barrier.distanceToSqr(player) > 64.0 * 64.0) {
                        return;
                    }
                    boolean isOwner = barrier.getOwnerUUID().map(u -> u.equals(player.getUUID())).orElse(false);
                    if (!isOwner && !player.isCreative()) {
                        player.displayClientMessage(Component.literal("§cOnly the creator can modify this barrier!"), true);
                        return;
                    }
                    if (barrier.isBossEncounter() && !player.isCreative()) {
                        player.displayClientMessage(Component.literal("§cThis barrier is bound to an active Apex Predator and cannot be modified!"), true);
                        return;
                    }

                    barrier.setShape(ddraig.net.entropica.forcefield.BarrierShape.fromOrdinal(data.shapeOrdinal()));
                    float safeWidth = Float.isFinite(data.width()) ? Math.max(1.0F, Math.min(32.0F, data.width())) : 4.0F;
                    float safeHeight = Float.isFinite(data.height()) ? Math.max(1.0F, Math.min(32.0F, data.height())) : 4.0F;
                    float safeRadius = Float.isFinite(data.radius()) ? Math.max(1.0F, Math.min(32.0F, data.radius())) : 4.0F;
                    float safeElasticity = Float.isFinite(data.elasticity()) ? Math.max(0.20F, Math.min(2.00F, data.elasticity())) : 1.0F;
                    barrier.setWidth(safeWidth);
                    barrier.setHeight(safeHeight);
                    barrier.setRadius(safeRadius);
                    barrier.setFilterMode(ddraig.net.entropica.forcefield.BarrierFilterMode.fromOrdinal(data.filterModeOrdinal()));
                    barrier.setPredatorTheme(ddraig.net.entropica.forcefield.ApexPredatorTheme.fromOrdinal(data.themeOrdinal()));
                    barrier.setBounceElasticity(safeElasticity);
                    barrier.setOneWay(data.oneWay());
                    barrier.setRedstoneMode(Math.max(0, Math.min(2, data.redstoneMode())));
                    if (data.colorTint() != 0) {
                        barrier.setColorTint(data.colorTint());
                    }
                    if (data.whitelistUsernames() != null) {
                        barrier.setWhitelistUsernames(data.whitelistUsernames(), player.level().getServer());
                    }

                    player.displayClientMessage(Component.literal("§aBarrier configuration updated successfully!"), true);
                }
            }
        });
    }

    public static void handleGravityFlip(final GravityFlipPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player != null) {
                if (data.inverted()) {
                    ddraig.net.entropica.gravity.GravityApi.SOLES_INVERTED_ENTITIES.add(player.getUUID());
                    ddraig.net.entropica.gravity.GravityApi.setGravity(player, data.targetGravity());
                } else {
                    ddraig.net.entropica.gravity.GravityApi.SOLES_INVERTED_ENTITIES.remove(player.getUUID());
                    ddraig.net.entropica.gravity.GravityApi.resetGravity(player);
                }
            }
        });
    }

    public static void handleAstrolabeScroll(final AstrolabeScrollPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player != null) {
                ItemStack stack = player.getMainHandItem();
                if (!stack.is(ddraig.net.entropica.registry.ModItems.ASTROLABE.get())) {
                    stack = player.getOffhandItem();
                }
                if (stack.is(ddraig.net.entropica.registry.ModItems.ASTROLABE.get())) {
                    net.minecraft.world.item.component.CustomData customData = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY);
                    net.minecraft.nbt.CompoundTag tag = customData.copyTag();
                    int activeSlot = ddraig.net.entropica.item.AstrolabeItem.getActiveSlot(tag);
                    ddraig.net.entropica.item.AstrolabeItem.saveCurrentSlotToNbt(tag, activeSlot);

                    int nextSlot = (activeSlot + (data.delta() > 0 ? 1 : 2)) % 3;
                    ddraig.net.entropica.item.AstrolabeItem.loadSlotFromNbt(tag, nextSlot);
                    stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag));

                    int nextBp = tag.getInt(ddraig.net.entropica.item.AstrolabeItem.TAG_BLUEPRINT_INDEX).orElse(0);
                    boolean nextHasAnchor = tag.getBoolean(ddraig.net.entropica.item.AstrolabeItem.TAG_HAS_ANCHOR).orElse(false);
                    net.minecraft.core.BlockPos anchorPos = nextHasAnchor ? new net.minecraft.core.BlockPos(tag.getInt(ddraig.net.entropica.item.AstrolabeItem.TAG_ANCHOR_X).orElse(0), tag.getInt(ddraig.net.entropica.item.AstrolabeItem.TAG_ANCHOR_Y).orElse(0), tag.getInt(ddraig.net.entropica.item.AstrolabeItem.TAG_ANCHOR_Z).orElse(0)) : null;
                    int dist = (nextHasAnchor) ? (int) Math.sqrt(player.blockPosition().distSqr(anchorPos)) : 0;

                    player.playNotifySound(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.value(), net.minecraft.sounds.SoundSource.PLAYERS, 0.8f, 1.4f);
                    String status = nextHasAnchor ? (" §a(" + anchorPos.toShortString() + " - " + dist + "m)") : " §8(Unanchored)";
                    player.displayClientMessage(Component.literal("§6[Astrolabe Memory] §7Active Slot: §b[" + (nextSlot + 1) + "/3] §7- Blueprint: §f" + ddraig.net.entropica.item.AstrolabeItem.BLUEPRINT_NAMES[nextBp] + status), true);
                }
            }
        });
    }

    public static void handleGeneratorScroll(final GeneratorScrollPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player != null && player.level().isLoaded(data.pos())) {
                BlockEntity be = player.level().getBlockEntity(data.pos());
                if (be instanceof CreativeMateriaGeneratorBlockEntity gen) {
                    gen.cycleType(data.delta());
                }
            }
        });
    }

    public static void handleParticleGeneratorScroll(final ParticleGeneratorScrollPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player != null && player.level().isLoaded(data.pos())) {
                BlockEntity be = player.level().getBlockEntity(data.pos());
                if (be instanceof CreativeParticleGeneratorBlockEntity gen) {
                    gen.cycleParticle(data.delta());
                }
            }
        });
    }

    public static void handleTerminalCraft(final TerminalCraftPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player != null && player.level().isLoaded(data.pos())) {
                BlockEntity be = player.level().getBlockEntity(data.pos());
                if (be instanceof AethericSynthesizerBlockEntity synth) {
                    synth.instantCraft(data.isBulk());
                }
            }
        });
    }

    public static void handleNaming(final WeaponNamingPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player == null) return;

            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack stack = player.getInventory().getItem(i);

                if (stack.getItem() instanceof DynamicVisWeaponItem && stack.has(ModDataComponents.VIS_WEAPON_STATE.get())) {
                    VisWeaponState state = stack.get(ModDataComponents.VIS_WEAPON_STATE.get());

                    if (state != null && !state.hasInitializedName()) {

                        String finalName = data.name().trim();

                        if (finalName.isEmpty()) {
                            String coreTier = "Base";
                            if (state.innateSlots() >= 9) coreTier = "Ancient";
                            else if (state.innateSlots() >= 6) coreTier = "Charged";

                            String material = state.materialTier();

                            String toolType = "Weapon";
                            ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
                            if (itemId != null) {
                                String path = itemId.getPath();
                                if (path.contains("sword")) toolType = "Sword";
                                else if (path.contains("axe") && !path.contains("pickaxe")) toolType = "Axe";
                                else if (path.contains("pickaxe")) toolType = "Pickaxe";
                            }

                            String rawEssence = state.baseType().name();
                            String essence = rawEssence.substring(0, 1).toUpperCase() + rawEssence.substring(1).toLowerCase();

                            finalName = coreTier + " " + material + " " + toolType + " of " + essence;
                        }

                        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal(finalName));
                        stack.set(ModDataComponents.VIS_WEAPON_STATE.get(), state.withInitializedName(true));

                        break;
                    }
                }
            }
        });
    }

    public static void handleMonocleLensSwap(final MonocleLensSwapPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player == null) return;
            ItemStack head = player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD);
            if (head.is(ddraig.net.entropica.registry.ModItems.ARKANIST_MONOCLE.get())) {
                ddraig.net.entropica.item.ArkanistMonocleItem.cycleLens(head, player);
            }
        });
    }

    public static void handleTelescopeAim(final TelescopeAimPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player != null && player.level().isLoaded(data.pos())) {
                BlockEntity be = player.level().getBlockEntity(data.pos());
                if (be instanceof ddraig.net.entropica.block.entity.StationaryBrassTelescopeBlockEntity telescope) {
                    telescope.setAngles(data.yaw(), data.pitch());
                }
            }
        });
    }

    public static void handleAstralLensAim(final AstralLensAimPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player != null && player.level().isLoaded(data.pos())) {
                BlockEntity be = player.level().getBlockEntity(data.pos());
                if (be instanceof ddraig.net.entropica.block.entity.RefractiveAstralLensBlockEntity lens) {
                    lens.setFocus(data.yaw(), data.pitch(), data.targetName(), data.isFocused());
                } else if (be instanceof ddraig.net.entropica.block.entity.SecondaryAstralLensBlockEntity secondaryLens) {
                    secondaryLens.setFocus(data.yaw(), data.pitch(), data.targetName(), data.isFocused());
                }
            }
        });
    }

    public static void handleSyncChartedConnections(final SyncChartedConnectionsPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player != null) {
                if (data.action() == SyncChartedConnectionsPayload.ACTION_CLEAR) {
                    ddraig.net.entropica.astral.PlayerAstralProgress.clearChartedConnections(player);
                } else if (data.action() == SyncChartedConnectionsPayload.ACTION_REMOVE) {
                    if (data.edges() != null) {
                        for (String edge : data.edges()) {
                            ddraig.net.entropica.astral.PlayerAstralProgress.removeChartedConnection(player, edge);
                        }
                    }
                } else if (data.edges() != null) {
                    for (String edge : data.edges()) {
                        ddraig.net.entropica.astral.PlayerAstralProgress.addChartedConnection(player, edge);
                    }
                }
            }
        });
    }

    public static void handleConstellationDiscovery(final ConstellationDiscoveryPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player != null && data.constellationId() != null) {
                ddraig.net.entropica.astral.Constellation constellation = ddraig.net.entropica.astral.ModConstellations.getById(data.constellationId()).orElse(null);
                if (constellation != null) {
                    ddraig.net.entropica.astral.PlayerAstralProgress.discover(player, constellation);

                    // Safely check inventory on server thread
                    for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                        net.minecraft.world.item.ItemStack stack = player.getInventory().getItem(i);
                        if (stack.is(ddraig.net.entropica.registry.ModItems.STAR_CHART_BLANK.get())) {
                            stack.shrink(1);
                            net.minecraft.world.item.ItemStack completedChart = ddraig.net.entropica.item.CompletedStarChartItem.createFor(ddraig.net.entropica.registry.ModItems.STAR_CHART_COMPLETED.get(), constellation);
                            if (!player.getInventory().add(completedChart)) {
                                player.drop(completedChart, false);
                            }
                            break;
                        }
                    }
                }
            }
        });
    }

    public static void handleReinscribeStarChart(final ReinscribeStarChartPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player != null && data.constellationId() != null) {
                ddraig.net.entropica.astral.Constellation constellation = ddraig.net.entropica.astral.ModConstellations.getById(data.constellationId()).orElse(null);
                if (constellation != null) {
                    boolean hasBlank = player.isCreative();
                    int blankSlot = -1;

                    if (!hasBlank) {
                        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                            net.minecraft.world.item.ItemStack stack = player.getInventory().getItem(i);
                            if (stack.is(ddraig.net.entropica.registry.ModItems.STAR_CHART_BLANK.get())) {
                                hasBlank = true;
                                blankSlot = i;
                                break;
                            }
                        }
                    }

                    if (hasBlank) {
                        if (!player.isCreative() && blankSlot >= 0) {
                            player.getInventory().getItem(blankSlot).shrink(1);
                        }

                        net.minecraft.world.item.ItemStack completedChart = ddraig.net.entropica.item.CompletedStarChartItem.createFor(ddraig.net.entropica.registry.ModItems.STAR_CHART_COMPLETED.get(), constellation);
                        if (!player.getInventory().add(completedChart)) {
                            player.drop(completedChart, false);
                        }

                        player.level().playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, net.minecraft.sounds.SoundSource.PLAYERS, 1.0f, 1.2f);
                        String name = net.minecraft.network.chat.Component.translatable(constellation.getUnlocalizedName()).getString();
                        player.displayClientMessage(net.minecraft.network.chat.Component.literal("§6[Celestial Atlas] §7Reinscribed Star Chart for §b" + name), true);
                    } else {
                        player.displayClientMessage(net.minecraft.network.chat.Component.literal("§c[Celestial Atlas] You need a Blank Star Chart in your inventory to reinscribe."), true);
                    }
                }
            }
        });
    }

    public static void handleSyncAstralProgress(final SyncAstralProgressPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            ddraig.net.entropica.astral.PlayerAstralProgress.setClientProgress(data.discoveredConstellations(), data.chartedConnections());
        });
    }

    public static void handleSyncSupernova(final SyncSupernovaPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            ddraig.net.entropica.astral.SupernovaManager.setClientEvents(data.events());
        });
    }

    public static void handleWeaverScroll(final WeaverScrollPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player != null) {
                ItemStack stack = player.getMainHandItem();
                if (!stack.is(ddraig.net.entropica.registry.ModItems.FIRMAMENT_WEAVER.get())) {
                    stack = player.getOffhandItem();
                }
                if (stack.is(ddraig.net.entropica.registry.ModItems.FIRMAMENT_WEAVER.get())) {
                    if (!ddraig.net.entropica.item.FirmamentWeaverItem.hasAnchor(stack)) {
                        ddraig.net.entropica.item.FirmamentWeaverItem.cycleShape(stack, data.delta());
                    }
                }
            }
        });
    }

    public static void handleSpellApparatusScroll(final SpellApparatusScrollPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player == null) return;

            ItemStack target = ItemStack.EMPTY;
            ItemStack main = player.getMainHandItem();
            if (main.getItem() instanceof ddraig.net.entropica.item.CastingApparatusItem mainApp
                    && mainApp.getApparatusType().getGemCapacity() > 1) {
                target = main;
            } else {
                ItemStack off = player.getOffhandItem();
                if (off.getItem() instanceof ddraig.net.entropica.item.CastingApparatusItem offApp
                        && offApp.getApparatusType().isAllowsOffhand()
                        && offApp.getApparatusType().getGemCapacity() > 1) {
                    target = off;
                }
            }

            if (!target.isEmpty() && target.getItem() instanceof ddraig.net.entropica.item.CastingApparatusItem appItem) {
                ddraig.net.entropica.spell.apparatus.CastingApparatusState cycled =
                        ddraig.net.entropica.item.CastingApparatusItem.cycleSlot(target, data.delta());
                int slotNum = cycled.activeSlotIndex() + 1;
                int cap = appItem.getApparatusType().getGemCapacity();
                ddraig.net.entropica.spell.apparatus.SocketedSpellgem active = cycled.getActiveSocket();
                String label = (!active.isEmpty() && active.spell().isPresent())
                        ? "§b" + active.spell().get().customName() + " §7(T" + active.spell().get().getEffectiveTier() + ")"
                        : "§8(Empty Socket)";
                player.level().playSound(null, player.blockPosition(),
                        net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME,
                        net.minecraft.sounds.SoundSource.PLAYERS, 0.55F, 1.35F);
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        "§6[" + appItem.getApparatusType().getDisplayName() + "] §eSlot [" + slotNum + "/" + cap + "]: " + label
                ), true);
            }
        });
    }

    public static void handleArcaneScribingAction(final ArcaneScribingActionPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player == null || player.level() == null) return;
            if (player.distanceToSqr(data.pos().getX() + 0.5D, data.pos().getY() + 0.5D, data.pos().getZ() + 0.5D) > 64.0D) {
                return;
            }
            if (player.level().getBlockEntity(data.pos()) instanceof ddraig.net.entropica.block.entity.ArcaneScribingTableBlockEntity table) {
                switch (data.action()) {
                    case ArcaneScribingActionPayload.ACTION_INSCRIBE ->
                            data.draftAssembly().ifPresent(draft -> table.inscribeBlueprint(player, draft));
                    case ArcaneScribingActionPayload.ACTION_DUPLICATE ->
                            table.duplicateParchment(player);
                    case ArcaneScribingActionPayload.ACTION_RECYCLE_GEM ->
                            table.recycleSpellgem(player);
                    case ArcaneScribingActionPayload.ACTION_SAFE_ALIGN ->
                            table.safeAlignApparatusInSlot(player, data.socketIndex());
                }
            }
        });
    }

    public static void handleUpdateAutocastPedestal(final UpdateAutocastPedestalPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player == null || player.level() == null) return;
            if (player.distanceToSqr(data.pos().getX() + 0.5D, data.pos().getY() + 0.5D, data.pos().getZ() + 0.5D) > 64.0D) {
                return;
            }
            if (player.level().getBlockEntity(data.pos()) instanceof ddraig.net.entropica.block.entity.AutocastPedestalBlockEntity pedestal) {
                pedestal.applyClientUpdate(data.intervalTicks(), data.aimPitch(), data.redstoneMode(), data.clearLinks());
                player.displayClientMessage(Component.literal("§a[Autocast Pedestal] §fConfiguration saved!"), true);
            }
        });
    }

    public static void handleSpellVfxEvent(final SpellVfxEventPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> ddraig.net.entropica.spell.vfx.SpellWorldVfxManager.enqueueClientEvent(data));
    }

    public static void handleSyncArcaneWings(final SyncArcaneWingsPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> ddraig.net.entropica.spell.vfx.ArcaneWingsClientManager.handleSync(data));
    }

    public static void handleSyncSpellWard(final SyncSpellWardPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> ddraig.net.entropica.spell.vfx.SpellWardClientManager.handleSync(data));
    }

    public static void handleJournalBookmark(final JournalBookmarkPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player == null) return;
            int idx = Math.max(0, Math.min(256, data.entryIndex()));
            ItemStack main = player.getMainHandItem();
            if (main.getItem() instanceof ddraig.net.entropica.item.CelestialJournalItem mainJournal) {
                ddraig.net.entropica.item.CelestialJournalItem.updateClientBookmark(main, idx);
                archiveJournalToCodexServer(player, mainJournal.getVolumeNumber(), idx);
                return;
            }
            ItemStack off = player.getOffhandItem();
            if (off.getItem() instanceof ddraig.net.entropica.item.CelestialJournalItem offJournal) {
                ddraig.net.entropica.item.CelestialJournalItem.updateClientBookmark(off, idx);
                archiveJournalToCodexServer(player, offJournal.getVolumeNumber(), idx);
            }
        });
    }

    private static void archiveJournalToCodexServer(Player player, int volumeNumber, int entryIndex) {
        if (player == null || player.level().isClientSide()) return;
        ddraig.net.entropica.data.CodexPlayerData codexData = ddraig.net.entropica.data.CodexPlayerData.getServerData(player);
        if (codexData.archiveLoreEntry(volumeNumber, entryIndex)) {
            codexData.saveToPlayerEntity(player);
            if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                ddraig.net.entropica.data.CodexPlayerData.syncToClient(serverPlayer);
                var vol = ddraig.net.entropica.data.CelestialJournalData.getVolume(volumeNumber);
                String entryTitle = (entryIndex >= 0 && entryIndex < vol.entries().size())
                        ? vol.entries().get(entryIndex).title()
                        : ("Entry " + (entryIndex + 1));
                serverPlayer.displayClientMessage(
                        Component.literal("§6✦ Codex Lore Archived: §eVol. " + vol.roman() + " §7— §f" + entryTitle),
                        true
                );
            }
        }
    }

    public static void handleSyncCodexData(final SyncCodexDataPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> ddraig.net.entropica.data.CodexPlayerData.CLIENT_DATA.applySyncPayload(data));
    }

    public static void handleUpdateCodexState(final UpdateCodexStatePayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player == null || player.level().isClientSide()) return;
            String target = data.targetId();
            if (target == null || target.length() > 128) return;

            ddraig.net.entropica.data.CodexPlayerData codexData = ddraig.net.entropica.data.CodexPlayerData.getServerData(player);
            boolean changed = false;

            switch (data.action()) {
                case UpdateCodexStatePayload.ACTION_READ_STAR -> changed = codexData.tryIgniteStarOnRead(target);
                case UpdateCodexStatePayload.ACTION_TOGGLE_BOOKMARK -> {
                    codexData.toggleBookmark(target);
                    changed = true;
                }
                case UpdateCodexStatePayload.ACTION_ARCHIVE_LORE -> changed = codexData.archiveLoreKey(target);
                default -> {
                }
            }

            if (changed) {
                codexData.saveToPlayerEntity(player);
            }
        });
    }

    public static void handleOpenSpaceRing(final OpenSpaceRingPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
                ddraig.net.entropica.item.SpaceRingItem.openPreferredOrTargetRing(sp, data.targetLocation());
            }
        });
    }

    public static void handleSpaceRingAction(final SpaceRingActionPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player instanceof net.minecraft.server.level.ServerPlayer sp
                    && sp.containerMenu instanceof ddraig.net.entropica.inventory.SpaceRingMenu ringMenu
                    && ringMenu.containerId == data.containerId()) {
                ringMenu.handleAction(sp, data);
            }
        });
    }

    public static void handleSpaceRingSync(final SpaceRingSyncPayload data, final NetworkManager.PacketContext context) {
        context.queue(() -> {
            Player player = context.getPlayer();
            if (player != null
                    && player.containerMenu instanceof ddraig.net.entropica.inventory.SpaceRingMenu ringMenu
                    && ringMenu.containerId == data.containerId()) {
                ringMenu.applyClientSync(data);
            }
        });
    }
}