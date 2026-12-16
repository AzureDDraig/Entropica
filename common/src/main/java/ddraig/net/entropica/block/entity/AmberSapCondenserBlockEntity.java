package ddraig.net.entropica.block.entity;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.api.materia.ILiquidMateriaHandler;
import ddraig.net.entropica.api.materia.IVaporHandler;
import ddraig.net.entropica.api.materia.MateriaFumusStack;
import ddraig.net.entropica.api.materia.MateriaLiquidaStack;
import ddraig.net.entropica.api.materia.MateriaStack;
import ddraig.net.entropica.block.biome47.AmberSapCondenserBlock;
import ddraig.net.entropica.block.biome47.AmberTearOrchidBlock;
import ddraig.net.entropica.entity.grot.GrotSpawnRegistry;
import ddraig.net.entropica.item.EssenceAmpouleItem;
import ddraig.net.entropica.item.EssenceItem;
import ddraig.net.entropica.item.biome47.AmberTearCharmItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * BlockEntity backing {@code entropica:amber_sap_condenser} (Model I2-A).
 * <ul>
 *   <li><b>Strict Overgrowth-Biome Lock</b>: Passively condenses sap and radiates its warm sanctuary aura
 *       <b>ONLY</b> when placed in a biome that has {@link EssenceType#OVERGROWTH} in its biome Materia list
 *       ({@code #entropica:is_overgrowth} or {@link GrotSpawnRegistry#biomeHasMateria(Holder, EssenceType)}).</li>
 *   <li>Implements {@link IVaporHandler} and {@link ILiquidMateriaHandler} ({@code 0–200 Oasis Materia})
 *       for full bidirectional Vapor/Fumus and Liquid Materia pipe compatibility.</li>
 *   <li>Recharges a held {@link AmberTearCharmItem}, bottles {@code Bottled Amber Nectar} ({@code 40 Materia})
 *       into an empty {@link Items#GLASS_BOTTLE}, or fills empty Small/Medium/Large Ampoules with Oasis Materia.</li>
 * </ul>
 */
public class AmberSapCondenserBlockEntity extends BlockEntity implements IVaporHandler, ILiquidMateriaHandler {

    public static final ResourceLocation TYPE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_sap_condenser");

    public static final TagKey<Biome> IS_OVERGROWTH_BIOME_TAG =
            TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "is_overgrowth"));

    public static final int MAX_CAPACITY = 200;
    public static final int CONDENSE_INTERVAL_TICKS = 40;
    public static final int SANCTUARY_AURA_INTERVAL_TICKS = 20;
    public static final int SANCTUARY_AURA_MIN_MATERIA = 20;
    public static final double SANCTUARY_AURA_RADIUS = 12.0D;
    public static final int RESONANCE_SCAN_RADIUS = 4;
    public static final int NECTAR_BOTTLE_MATERIA_COST = 40;

    private static final DustParticleOptions AMBER_SAP_DUST = new DustParticleOptions(0xF59E0B, 0.65F);
    private static final DustParticleOptions MOSS_FILTER_DUST = new DustParticleOptions(0x8AC44B, 0.60F);

    private int storedMateria = 0;
    private int condenseTickCounter = 0;
    private int auraTickCounter = 0;

    public static BlockEntityType<?> resolveType() {
        return BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(TYPE_ID);
    }

    public AmberSapCondenserBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public AmberSapCondenserBlockEntity(BlockPos pos, BlockState state) {
        this(resolveType(), pos, state);
    }

    public static boolean isAcceptedMateria(EssenceType type) {
        return type == EssenceType.OASIS
                || type == EssenceType.OVERGROWTH
                || type == EssenceType.VITAE
                || type == EssenceType.NATURE;
    }

    /**
     * Strictly returns {@code true} ONLY if the biome at {@code pos} has {@code Overgrowth} Materia
     * in its biome Materia list ({@code #entropica:is_overgrowth} or {@link GrotSpawnRegistry}).
     */
    public static boolean isOvergrowthMateriaBiome(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return false;
        }
        return isOvergrowthMateriaBiome(level.getBiome(pos));
    }

    public static boolean isOvergrowthMateriaBiome(Holder<Biome> biomeHolder) {
        if (biomeHolder == null) {
            return false;
        }
        try {
            if (biomeHolder.is(IS_OVERGROWTH_BIOME_TAG)) {
                return true;
            }
        } catch (IllegalStateException ignored) {
        }
        return GrotSpawnRegistry.biomeHasMateria(biomeHolder, EssenceType.OVERGROWTH);
    }

    public static boolean isAmberGladeBiome(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return false;
        }
        return level.getBiome(pos).unwrapKey()
                .map(k -> "amber_glade".equals(k.location().getPath()))
                .orElse(false);
    }

    public static int countNearbySapSources(Level level, BlockPos center, int radius) {
        int r = Math.max(1, radius);
        int logsOrSpring = 0;
        int blooms = 0;
        for (BlockPos scanPos : BlockPos.betweenClosed(center.offset(-r, -r, -r), center.offset(r, r, r))) {
            if (scanPos.equals(center)) {
                continue;
            }
            BlockState scanState = level.getBlockState(scanPos);
            if (scanState.isAir()) {
                continue;
            }
            if (scanState.getFluidState().is(FluidTags.WATER)) {
                logsOrSpring++;
                continue;
            }
            ResourceLocation key = BuiltInRegistries.BLOCK.getKey(scanState.getBlock());
            if (key != null && Entropica.MODID.equals(key.getNamespace())) {
                String path = key.getPath();
                if ("amber_log".equals(path)
                        || "amber_wood".equals(path)
                        || "vitae_spring_stone".equals(path)
                        || "amber_resin_block".equals(path)) {
                    logsOrSpring++;
                } else if ("amber_nectar_blossom".equals(path)
                        || "amber_tear_orchid".equals(path)
                        || "potted_amber_nectar_blossom".equals(path)
                        || "potted_amber_tear_orchid".equals(path)
                        || "mist_veil_marshmallow".equals(path)) {
                    blooms++;
                }
            }
        }
        int bonus = 0;
        if (logsOrSpring > 0) {
            bonus += 1;
        }
        bonus += Math.min(2, blooms);
        return bonus;
    }

    public int getStoredMateria() {
        return this.storedMateria;
    }

    public int getRedstoneOutput() {
        if (this.storedMateria <= 0) {
            return 0;
        }
        return Math.max(1, Math.min(15, Math.round((this.storedMateria / (float) MAX_CAPACITY) * 15.0F)));
    }

    public void setStoredMateria(int amount) {
        int clamped = Mth.clamp(amount, 0, MAX_CAPACITY);
        int oldOutput = getRedstoneOutput();
        if (this.storedMateria != clamped) {
            this.storedMateria = clamped;
            this.setChanged();
        }
        if (this.level != null && !this.level.isClientSide()) {
            syncChargeStateAndNeighbors(this.level, this.worldPosition, oldOutput != getRedstoneOutput());
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AmberSapCondenserBlockEntity be) {
        if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
            return;
        }

        boolean inOvergrowthBiome = isOvergrowthMateriaBiome(serverLevel, pos);

        // 1. Passive Sap Condensation — STRICTLY active ONLY in biomes with Overgrowth Materia in their list!
        int gained = 0;
        if (inOvergrowthBiome && be.storedMateria < MAX_CAPACITY) {
            be.condenseTickCounter++;
            if (be.condenseTickCounter >= CONDENSE_INTERVAL_TICKS) {
                be.condenseTickCounter = 0;
                int baseGain = isAmberGladeBiome(serverLevel, pos) ? 2 : 1;
                int sourceBonus = countNearbySapSources(serverLevel, pos, RESONANCE_SCAN_RADIUS);
                gained = baseGain + sourceBonus;
                serverLevel.sendParticles(AMBER_SAP_DUST,
                        pos.getX() + 0.5D, pos.getY() + 0.65D, pos.getZ() + 0.5D,
                        2, 0.16D, 0.16D, 0.16D, 0.01D);
            }
        } else {
            be.condenseTickCounter = 0;
        }

        if (gained > 0) {
            be.setStoredMateria(be.storedMateria + gained);
        } else {
            int expectedLevel = AmberSapCondenserBlock.computeChargeLevel(be.storedMateria);
            if (state.hasProperty(AmberSapCondenserBlock.CHARGE_LEVEL)
                    && state.getValue(AmberSapCondenserBlock.CHARGE_LEVEL) != expectedLevel) {
                be.syncChargeStateAndNeighbors(serverLevel, pos, true);
            }
        }

        // 2. Warm Spring Sanctuary Aura (every 20t within 12 blocks ONLY while in an Overgrowth biome & >= 20 Materia)
        if (inOvergrowthBiome && be.storedMateria >= SANCTUARY_AURA_MIN_MATERIA) {
            be.auraTickCounter++;
            if (be.auraTickCounter >= SANCTUARY_AURA_INTERVAL_TICKS) {
                be.auraTickCounter = 0;
                double maxDistSq = SANCTUARY_AURA_RADIUS * SANCTUARY_AURA_RADIUS;
                double cx = pos.getX() + 0.5D;
                double cy = pos.getY() + 0.5D;
                double cz = pos.getZ() + 0.5D;
                AABB auraBox = new AABB(pos).inflate(SANCTUARY_AURA_RADIUS);
                List<Player> nearbyPlayers = serverLevel.getEntitiesOfClass(
                        Player.class,
                        auraBox,
                        p -> p.isAlive() && !p.isSpectator() && p.distanceToSqr(cx, cy, cz) <= maxDistSq
                );
                for (Player target : nearbyPlayers) {
                    if (target.getTicksFrozen() > 0) {
                        target.setTicksFrozen(0);
                    }
                    if (!target.hasEffect(MobEffects.REGENERATION) && target.getHealth() < target.getMaxHealth()) {
                        target.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0, true, false, true));
                    }
                }
            }
        } else {
            be.auraTickCounter = 0;
        }
    }

    private void syncChargeStateAndNeighbors(Level level, BlockPos pos, boolean forceNeighborUpdate) {
        BlockState cur = level.getBlockState(pos);
        int targetLevel = AmberSapCondenserBlock.computeChargeLevel(this.storedMateria);
        boolean stateChanged = false;
        BlockState updatedState = cur;
        if (cur.hasProperty(AmberSapCondenserBlock.CHARGE_LEVEL)
                && cur.getValue(AmberSapCondenserBlock.CHARGE_LEVEL) != targetLevel) {
            updatedState = cur.setValue(AmberSapCondenserBlock.CHARGE_LEVEL, targetLevel);
            level.setBlock(pos, updatedState, 3);
            stateChanged = true;
        } else {
            level.sendBlockUpdated(pos, cur, cur, 3);
        }
        if (stateChanged || forceNeighborUpdate) {
            level.updateNeighborsAt(pos, updatedState.getBlock());
        }
    }

    public static Item resolveEmptyAmpouleForTier(int tier) {
        String id = tier <= 1 ? "small_ampoule" : (tier == 2 ? "medium_ampoule" : "large_ampoule");
        return BuiltInRegistries.ITEM
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, id))
                .filter(item -> item != Items.AIR)
                .orElse(null);
    }

    public boolean tryInteractWithItem(Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        // 1. Recharge a held Moss-Wrapped Amber-Tear Charm (I1-B)
        if (stack.getItem() instanceof AmberTearCharmItem) {
            int charmStored = AmberTearCharmItem.getStoredMateria(stack);
            if (this.storedMateria > 0 && charmStored < AmberTearCharmItem.MAX_MATERIA) {
                if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                    int transfer = Math.min(this.storedMateria, AmberTearCharmItem.MAX_MATERIA - charmStored);
                    setStoredMateria(this.storedMateria - transfer);
                    AmberTearCharmItem.setStoredMateria(stack, charmStored + transfer);
                    serverLevel.sendParticles(AMBER_SAP_DUST,
                            pos.getX() + 0.5D, pos.getY() + 0.78D, pos.getZ() + 0.5D,
                            10, 0.22D, 0.22D, 0.22D, 0.03D);
                    serverLevel.sendParticles(MOSS_FILTER_DUST,
                            pos.getX() + 0.5D, pos.getY() + 0.78D, pos.getZ() + 0.5D,
                            6, 0.20D, 0.20D, 0.20D, 0.02D);
                    serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.95F, 1.30F);
                    player.displayClientMessage(Component.literal("Transferred +" + transfer
                                    + " Oasis Materia into Moss-Wrapped Amber-Tear Charm ("
                                    + AmberTearCharmItem.getStoredMateria(stack) + "/"
                                    + AmberTearCharmItem.MAX_MATERIA + ").")
                            .withStyle(ChatFormatting.GOLD), true);
                }
                return true;
            }
            return false;
        }

        // 2. Tap Bottled Amber Nectar into an empty Glass Bottle (40 Materia)
        if (stack.is(Items.GLASS_BOTTLE) && this.storedMateria >= NECTAR_BOTTLE_MATERIA_COST) {
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                setStoredMateria(this.storedMateria - NECTAR_BOTTLE_MATERIA_COST);
                ItemStack filled = new ItemStack(AmberTearOrchidBlock.resolveNectarBottleItem());
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                if (stack.isEmpty() && !player.getAbilities().instabuild) {
                    player.setItemInHand(hand, filled);
                } else if (!player.getInventory().add(filled)) {
                    player.drop(filled, false);
                }
                serverLevel.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.95F, 1.05F);
                displayStatusToPlayer(level, pos, player);
            }
            return true;
        }

        // 3. Bottle stored Oasis Materia into an empty Small / Medium / Large Ampoule
        ResourceLocation itemKey = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (Entropica.MODID.equals(itemKey.getNamespace())) {
            String path = itemKey.getPath();
            int drainCost = 0;
            String filledId = null;
            switch (path) {
                case "small_ampoule" -> {
                    drainCost = 25;
                    filledId = "small_essence_ampoule";
                }
                case "medium_ampoule" -> {
                    drainCost = 50;
                    filledId = "medium_essence_ampoule";
                }
                case "large_ampoule" -> {
                    drainCost = 100;
                    filledId = "large_essence_ampoule";
                }
                default -> {
                }
            }
            if (filledId != null && this.storedMateria >= drainCost) {
                Item filledItem = BuiltInRegistries.ITEM
                        .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, filledId))
                        .filter(i -> i != Items.AIR)
                        .orElse(null);
                if (filledItem != null) {
                    if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                        setStoredMateria(this.storedMateria - drainCost);
                        ItemStack filledStack = new ItemStack(filledItem);
                        EssenceAmpouleItem.setEssenceType(filledStack, EssenceType.OASIS);
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                        if (stack.isEmpty() && !player.getAbilities().instabuild) {
                            player.setItemInHand(hand, filledStack);
                        } else if (!player.getInventory().add(filledStack)) {
                            player.drop(filledStack, false);
                        }
                        serverLevel.playSound(null, pos, SoundEvents.BOTTLE_FILL_DRAGONBREATH, SoundSource.BLOCKS, 0.75F, 1.28F);
                        displayStatusToPlayer(level, pos, player);
                    }
                    return true;
                }
            }
        }

        // 4. Hand-fueling with Amber Chunks, Weeping Amber Tears, Liquid Vitae-Resin, or Oasis/Overgrowth Essences & Ampoules
        int addAmount = 0;
        Item remainderItem = null;

        if (Entropica.MODID.equals(itemKey.getNamespace())) {
            String path = itemKey.getPath();
            if ("amber_chunk".equals(path) || "weeping_amber_tear".equals(path)) {
                addAmount = 20;
            } else if ("liquid_vitae_resin".equals(path) || "amber_nectar_bottle".equals(path)) {
                addAmount = 35;
                remainderItem = Items.GLASS_BOTTLE;
            }
        }
        if (addAmount <= 0) {
            if (stack.getItem() instanceof EssenceAmpouleItem essAmp) {
                EssenceType t = EssenceAmpouleItem.getEssenceType(stack);
                if (isAcceptedMateria(t)) {
                    addAmount = essAmp.getTier() == 1 ? 25 : (essAmp.getTier() == 2 ? 50 : 100);
                    remainderItem = resolveEmptyAmpouleForTier(essAmp.getTier());
                }
            } else if (stack.getItem() instanceof EssenceItem essItem) {
                EssenceType t = EssenceItem.getEssenceType(stack);
                if (isAcceptedMateria(t)) {
                    addAmount = essItem.getTier() <= 0 ? 15 : (essItem.getTier() == 1 ? 25 : (essItem.getTier() == 2 ? 50 : 90));
                }
            } else if (Entropica.MODID.equals(itemKey.getNamespace()) && itemKey.getPath().endsWith("_ampoule")) {
                EssenceType t = EssenceAmpouleItem.getEssenceType(stack);
                if (isAcceptedMateria(t)) {
                    int tier = itemKey.getPath().startsWith("large_") ? 3 : (itemKey.getPath().startsWith("medium_") ? 2 : 1);
                    addAmount = tier == 1 ? 25 : (tier == 2 ? 50 : 100);
                    remainderItem = resolveEmptyAmpouleForTier(tier);
                }
            }
        }

        if (addAmount <= 0) {
            return false;
        }
        if (this.storedMateria >= MAX_CAPACITY) {
            if (!level.isClientSide()) {
                displayStatusToPlayer(level, pos, player);
            }
            return true;
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            setStoredMateria(this.storedMateria + addAmount);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
                if (remainderItem != null) {
                    ItemStack empty = new ItemStack(remainderItem);
                    if (stack.isEmpty()) {
                        player.setItemInHand(hand, empty);
                    } else if (!player.getInventory().add(empty)) {
                        player.drop(empty, false);
                    }
                }
            }
            serverLevel.sendParticles(AMBER_SAP_DUST,
                    pos.getX() + 0.5D, pos.getY() + 0.72D, pos.getZ() + 0.5D,
                    10, 0.24D, 0.22D, 0.24D, 0.03D);
            serverLevel.playSound(null, pos, SoundEvents.HONEY_BLOCK_PLACE, SoundSource.BLOCKS, 0.9F, 1.15F);
            displayStatusToPlayer(level, pos, player);
        }
        return true;
    }

    public void displayStatusToPlayer(Level level, BlockPos pos, Player player) {
        boolean activeBiome = isOvergrowthMateriaBiome(level, pos);
        if (!activeBiome) {
            player.displayClientMessage(Component.literal("Amber Sap-Condenser: Dormant (" + this.storedMateria + "/" + MAX_CAPACITY
                            + " Oasis Materia — requires a biome with Overgrowth Materia to condense sap!)")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        ChatFormatting color = this.storedMateria >= SANCTUARY_AURA_MIN_MATERIA
                ? ChatFormatting.GOLD
                : (this.storedMateria > 0 ? ChatFormatting.GREEN : ChatFormatting.GRAY);
        String auraNote = this.storedMateria >= SANCTUARY_AURA_MIN_MATERIA ? " | Warm Sanctuary: Active" : "";
        player.displayClientMessage(Component.literal("Amber Sap-Condenser: " + this.storedMateria + " / " + MAX_CAPACITY
                        + " Oasis Materia (Redstone: " + getRedstoneOutput() + "/15" + auraNote + ")")
                .withStyle(color), true);
    }

    // --- IVaporHandler & ILiquidMateriaHandler Implementation ---
    @Override
    public int getCapacity() {
        return MAX_CAPACITY;
    }

    @Override
    public int getSafeCapacity() {
        return MAX_CAPACITY;
    }

    @Override
    public int getAbsoluteCapacity() {
        return MAX_CAPACITY;
    }

    @Override
    public float getPressure() {
        return (float) this.storedMateria / MAX_CAPACITY;
    }

    @Override
    public @NotNull MateriaStack getMateriaInTank() {
        return this.storedMateria <= 0
                ? MateriaFumusStack.EMPTY
                : new MateriaFumusStack(EssenceType.OASIS, this.storedMateria);
    }

    @Override
    public @NotNull MateriaLiquidaStack getLiquidInTank() {
        return this.storedMateria <= 0
                ? MateriaLiquidaStack.EMPTY
                : new MateriaLiquidaStack(EssenceType.OASIS, this.storedMateria);
    }

    @Override
    public int fill(MateriaStack resource, boolean simulate) {
        if (resource == null || resource.isEmpty() || !isAcceptedMateria(resource.getType())) {
            return 0;
        }
        int space = MAX_CAPACITY - this.storedMateria;
        int accepted = Math.min(space, resource.getAmount());
        if (accepted > 0 && !simulate) {
            setStoredMateria(this.storedMateria + accepted);
        }
        return accepted;
    }

    @Override
    public int fill(MateriaLiquidaStack resource, boolean simulate) {
        return fill((MateriaStack) resource, simulate);
    }

    @Override
    public @NotNull MateriaStack drain(int maxDrain, boolean simulate) {
        if (maxDrain <= 0 || this.storedMateria <= 0) {
            return MateriaFumusStack.EMPTY;
        }
        int drained = Math.min(this.storedMateria, maxDrain);
        if (!simulate) {
            setStoredMateria(this.storedMateria - drained);
        }
        return new MateriaFumusStack(EssenceType.OASIS, drained);
    }

    @Override
    public @NotNull MateriaLiquidaStack drainLiquid(int maxDrain, boolean simulate) {
        if (maxDrain <= 0 || this.storedMateria <= 0) {
            return MateriaLiquidaStack.EMPTY;
        }
        int drained = Math.min(this.storedMateria, maxDrain);
        if (!simulate) {
            setStoredMateria(this.storedMateria - drained);
        }
        return new MateriaLiquidaStack(EssenceType.OASIS, drained);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("StoredMateria", Codec.INT, this.storedMateria);
        output.store("CondenseTickCounter", Codec.INT, this.condenseTickCounter);
        output.store("AuraTickCounter", Codec.INT, this.auraTickCounter);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.storedMateria = Mth.clamp(input.read("StoredMateria", Codec.INT).orElse(0), 0, MAX_CAPACITY);
        this.condenseTickCounter = Math.max(0, input.read("CondenseTickCounter", Codec.INT).orElse(0));
        this.auraTickCounter = Math.max(0, input.read("AuraTickCounter", Codec.INT).orElse(0));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        return this.saveWithoutMetadata(provider);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
