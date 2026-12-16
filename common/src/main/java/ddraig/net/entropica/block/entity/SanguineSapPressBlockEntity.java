package ddraig.net.entropica.block.entity;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.api.materia.ILiquidMateriaHandler;
import ddraig.net.entropica.api.materia.IVaporHandler;
import ddraig.net.entropica.api.materia.MateriaFumusStack;
import ddraig.net.entropica.api.materia.MateriaLiquidaStack;
import ddraig.net.entropica.api.materia.MateriaStack;
import ddraig.net.entropica.block.biome49.SanguineSapPressBlock;
import ddraig.net.entropica.entity.grot.GrotSpawnRegistry;
import ddraig.net.entropica.item.EssenceAmpouleItem;
import ddraig.net.entropica.item.EssenceItem;
import ddraig.net.entropica.item.biome49.SanguineHeartRootTalismanItem;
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
 * BlockEntity backing {@code entropica:sanguine_sap_press} (I2).
 * <ul>
 *   <li><b>Strict Blood-Biome Lock</b>: Passively presses sap and radiates its {@code 12}-block
 *       <i>Crimson Vitality Aura</i> <b>ONLY</b> when placed in a biome that has
 *       {@link EssenceType#BLOOD} in its biome Materia list ({@code #entropica:is_blood} or
 *       {@link GrotSpawnRegistry#biomeHasMateria(Holder, EssenceType)}).</li>
 *   <li>Implements {@link IVaporHandler} and {@link ILiquidMateriaHandler} ({@code 0–200 Blood Materia})
 *       for full bidirectional Vapor/Fumus and Liquid Materia pipe compatibility.</li>
 *   <li>Recharges a held {@link SanguineHeartRootTalismanItem}, bottles {@code Sanguine Nectar}
 *       ({@code 40 Materia}) into an empty {@link Items#GLASS_BOTTLE}, or fills empty Small/Medium/Large
 *       Ampoules with Blood Materia.</li>
 * </ul>
 */
public class SanguineSapPressBlockEntity extends BlockEntity implements IVaporHandler, ILiquidMateriaHandler {

    public static final ResourceLocation TYPE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_sap_press");

    public static final TagKey<Biome> IS_BLOOD_BIOME_TAG =
            TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "is_blood"));

    public static final int MAX_CAPACITY = 200;
    public static final int PRESS_INTERVAL_TICKS = 40;
    public static final int VITALITY_AURA_INTERVAL_TICKS = 20;
    public static final int VITALITY_AURA_MIN_MATERIA = 20;
    public static final double VITALITY_AURA_RADIUS = 12.0D;
    public static final int RESONANCE_SCAN_RADIUS = 4;
    public static final int NECTAR_BOTTLE_MATERIA_COST = 40;

    private static final DustParticleOptions SANGUINE_SAP_DUST = new DustParticleOptions(0xF43F5E, 0.65F);
    private static final DustParticleOptions MOSS_STRAINER_DUST = new DustParticleOptions(0x659E52, 0.60F);

    private int storedMateria = 0;
    private int pressTickCounter = 0;
    private int auraTickCounter = 0;

    public static BlockEntityType<?> resolveType() {
        return BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(TYPE_ID);
    }

    public SanguineSapPressBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public SanguineSapPressBlockEntity(BlockPos pos, BlockState state) {
        this(resolveType(), pos, state);
    }

    public static boolean isAcceptedMateria(EssenceType type) {
        return type == EssenceType.BLOOD || type == EssenceType.OVERGROWTH;
    }

    /**
     * Strictly returns {@code true} ONLY if the biome at {@code pos} has {@code Blood} Materia
     * in its biome Materia list ({@code #entropica:is_blood} or {@link GrotSpawnRegistry}).
     */
    public static boolean isBloodMateriaBiome(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return false;
        }
        return isBloodMateriaBiome(level.getBiome(pos));
    }

    public static boolean isBloodMateriaBiome(Holder<Biome> biomeHolder) {
        if (biomeHolder == null) {
            return false;
        }
        try {
            if (biomeHolder.is(IS_BLOOD_BIOME_TAG)) {
                return true;
            }
        } catch (IllegalStateException ignored) {
        }
        return GrotSpawnRegistry.biomeHasMateria(biomeHolder, EssenceType.BLOOD);
    }

    public static boolean isCrimsonOrchardBiome(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return false;
        }
        return level.getBiome(pos).unwrapKey()
                .map(k -> "crimson_orchard".equals(k.location().getPath()))
                .orElse(false);
    }

    public static int countNearbyCrimsonSources(Level level, BlockPos center, int radius) {
        int r = Math.max(1, radius);
        int logsOrStone = 0;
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
                logsOrStone++;
                continue;
            }
            ResourceLocation key = BuiltInRegistries.BLOCK.getKey(scanState.getBlock());
            if (key != null && Entropica.MODID.equals(key.getNamespace())) {
                String path = key.getPath();
                if ("blood_root_iron_oak_log".equals(path)
                        || "blood_root_iron_oak_wood".equals(path)
                        || "sanguine_stone".equals(path)
                        || "sinew_blade_turf".equals(path)) {
                    logsOrStone++;
                } else if ("sanguine_lily".equals(path)
                        || "tall_sanguine_lily".equals(path)
                        || "blood_root_succulent".equals(path)
                        || "sanguine_chalice_bloom".equals(path)
                        || "red_algae".equals(path)) {
                    blooms++;
                }
            }
        }
        int bonus = 0;
        if (logsOrStone > 0) {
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

    public static void serverTick(Level level, BlockPos pos, BlockState state, SanguineSapPressBlockEntity be) {
        if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
            return;
        }

        boolean inBloodBiome = isBloodMateriaBiome(serverLevel, pos);

        // 1. Passive Crimson Sap Pressing — STRICTLY active ONLY in biomes with Blood Materia in their list!
        int gained = 0;
        if (inBloodBiome && be.storedMateria < MAX_CAPACITY) {
            be.pressTickCounter++;
            if (be.pressTickCounter >= PRESS_INTERVAL_TICKS) {
                be.pressTickCounter = 0;
                int baseGain = isCrimsonOrchardBiome(serverLevel, pos) ? 2 : 1;
                int sourceBonus = countNearbyCrimsonSources(serverLevel, pos, RESONANCE_SCAN_RADIUS);
                gained = baseGain + sourceBonus;
                serverLevel.sendParticles(SANGUINE_SAP_DUST,
                        pos.getX() + 0.5D, pos.getY() + 0.65D, pos.getZ() + 0.5D,
                        2, 0.16D, 0.16D, 0.16D, 0.01D);
            }
        } else {
            be.pressTickCounter = 0;
        }

        if (gained > 0) {
            be.setStoredMateria(be.storedMateria + gained);
        } else {
            int expectedLevel = SanguineSapPressBlock.computeChargeLevel(be.storedMateria);
            if (state.hasProperty(SanguineSapPressBlock.CHARGE_LEVEL)
                    && state.getValue(SanguineSapPressBlock.CHARGE_LEVEL) != expectedLevel) {
                be.syncChargeStateAndNeighbors(serverLevel, pos, true);
            }
        }

        // 2. Crimson Vitality Aura (every 20t within 12 blocks ONLY while in a Blood biome & >= 20 Materia)
        if (inBloodBiome && be.storedMateria >= VITALITY_AURA_MIN_MATERIA) {
            be.auraTickCounter++;
            if (be.auraTickCounter >= VITALITY_AURA_INTERVAL_TICKS) {
                be.auraTickCounter = 0;
                double maxDistSq = VITALITY_AURA_RADIUS * VITALITY_AURA_RADIUS;
                double cx = pos.getX() + 0.5D;
                double cy = pos.getY() + 0.5D;
                double cz = pos.getZ() + 0.5D;
                AABB auraBox = new AABB(pos).inflate(VITALITY_AURA_RADIUS);
                List<Player> nearbyPlayers = serverLevel.getEntitiesOfClass(
                        Player.class,
                        auraBox,
                        p -> p.isAlive() && !p.isSpectator() && p.distanceToSqr(cx, cy, cz) <= maxDistSq
                );
                for (Player target : nearbyPlayers) {
                    target.removeEffect(MobEffects.WITHER);
                    SanguineHeartRootTalismanItem.cleanseBleedingIfPresent(target);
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
        int targetLevel = SanguineSapPressBlock.computeChargeLevel(this.storedMateria);
        boolean stateChanged = false;
        BlockState updatedState = cur;
        if (cur.hasProperty(SanguineSapPressBlock.CHARGE_LEVEL)
                && cur.getValue(SanguineSapPressBlock.CHARGE_LEVEL) != targetLevel) {
            updatedState = cur.setValue(SanguineSapPressBlock.CHARGE_LEVEL, targetLevel);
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

    public static Item resolveSanguineNectarItem() {
        return BuiltInRegistries.ITEM
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_nectar"))
                .filter(item -> item != Items.AIR)
                .orElse(Items.HONEY_BOTTLE);
    }

    public boolean tryInteractWithItem(Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        // 1. Recharge a held Sanguine Heart-Root Talisman (I1)
        if (stack.getItem() instanceof SanguineHeartRootTalismanItem) {
            int talismanStored = SanguineHeartRootTalismanItem.getStoredMateria(stack);
            if (this.storedMateria > 0 && talismanStored < SanguineHeartRootTalismanItem.MAX_MATERIA) {
                if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                    int transfer = Math.min(this.storedMateria, SanguineHeartRootTalismanItem.MAX_MATERIA - talismanStored);
                    setStoredMateria(this.storedMateria - transfer);
                    SanguineHeartRootTalismanItem.setStoredMateria(stack, talismanStored + transfer);
                    serverLevel.sendParticles(SANGUINE_SAP_DUST,
                            pos.getX() + 0.5D, pos.getY() + 0.78D, pos.getZ() + 0.5D,
                            10, 0.22D, 0.22D, 0.22D, 0.03D);
                    serverLevel.sendParticles(MOSS_STRAINER_DUST,
                            pos.getX() + 0.5D, pos.getY() + 0.78D, pos.getZ() + 0.5D,
                            6, 0.20D, 0.20D, 0.20D, 0.02D);
                    serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.95F, 1.25F);
                    player.displayClientMessage(Component.literal("Transferred +" + transfer
                                    + " Blood Materia into Sanguine Heart-Root Talisman ("
                                    + SanguineHeartRootTalismanItem.getStoredMateria(stack) + "/"
                                    + SanguineHeartRootTalismanItem.MAX_MATERIA + ").")
                            .withStyle(ChatFormatting.RED), true);
                }
                return true;
            }
            return false;
        }

        // 2. Tap Sanguine Nectar into an empty Glass Bottle (40 Materia)
        if (stack.is(Items.GLASS_BOTTLE) && this.storedMateria >= NECTAR_BOTTLE_MATERIA_COST) {
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                setStoredMateria(this.storedMateria - NECTAR_BOTTLE_MATERIA_COST);
                ItemStack filled = new ItemStack(resolveSanguineNectarItem());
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

        // 3. Bottle stored Blood Materia into an empty Small / Medium / Large Ampoule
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
                        EssenceAmpouleItem.setEssenceType(filledStack, EssenceType.BLOOD);
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                        if (stack.isEmpty() && !player.getAbilities().instabuild) {
                            player.setItemInHand(hand, filledStack);
                        } else if (!player.getInventory().add(filledStack)) {
                            player.drop(filledStack, false);
                        }
                        serverLevel.playSound(null, pos, SoundEvents.BOTTLE_FILL_DRAGONBREATH, SoundSource.BLOCKS, 0.75F, 1.24F);
                        displayStatusToPlayer(level, pos, player);
                    }
                    return true;
                }
            }
        }

        // 4. Hand-fueling with Sanguine Hematite Shards, Blood-Root Pulp, Ironwood Heart-Core, Sanguine Nectar, or Blood/Overgrowth Essences & Ampoules
        int addAmount = 0;
        Item remainderItem = null;

        if (Entropica.MODID.equals(itemKey.getNamespace())) {
            String path = itemKey.getPath();
            switch (path) {
                case "sanguine_hematite_shard" -> addAmount = 20;
                case "blood_root_pulp", "sanguine_petal" -> addAmount = 15;
                case "ironwood_heart_core" -> addAmount = 50;
                case "sanguine_nectar" -> {
                    addAmount = 35;
                    remainderItem = Items.GLASS_BOTTLE;
                }
                case "sanguine_draught_ampoule" -> {
                    addAmount = 40;
                    remainderItem = resolveEmptyAmpouleForTier(1);
                }
                default -> {
                }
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
            serverLevel.sendParticles(SANGUINE_SAP_DUST,
                    pos.getX() + 0.5D, pos.getY() + 0.72D, pos.getZ() + 0.5D,
                    10, 0.24D, 0.22D, 0.24D, 0.03D);
            serverLevel.playSound(null, pos, SoundEvents.HONEY_BLOCK_PLACE, SoundSource.BLOCKS, 0.9F, 1.08F);
            displayStatusToPlayer(level, pos, player);
        }
        return true;
    }

    public void displayStatusToPlayer(Level level, BlockPos pos, Player player) {
        boolean activeBiome = isBloodMateriaBiome(level, pos);
        if (!activeBiome) {
            player.displayClientMessage(Component.literal("Sanguine Sap-Press: Dormant (" + this.storedMateria + "/" + MAX_CAPACITY
                            + " Blood Materia — requires a biome with Blood Materia to press sap!)")
                    .withStyle(ChatFormatting.DARK_RED), true);
            return;
        }
        ChatFormatting color = this.storedMateria >= VITALITY_AURA_MIN_MATERIA
                ? ChatFormatting.RED
                : (this.storedMateria > 0 ? ChatFormatting.GOLD : ChatFormatting.GRAY);
        String auraNote = this.storedMateria >= VITALITY_AURA_MIN_MATERIA ? " | Crimson Vitality Aura: Active" : "";
        player.displayClientMessage(Component.literal("Sanguine Sap-Press: " + this.storedMateria + " / " + MAX_CAPACITY
                        + " Blood Materia (Redstone: " + getRedstoneOutput() + "/15" + auraNote + ")")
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
                : new MateriaFumusStack(EssenceType.BLOOD, this.storedMateria);
    }

    @Override
    public @NotNull MateriaLiquidaStack getLiquidInTank() {
        return this.storedMateria <= 0
                ? MateriaLiquidaStack.EMPTY
                : new MateriaLiquidaStack(EssenceType.BLOOD, this.storedMateria);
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
        return new MateriaFumusStack(EssenceType.BLOOD, drained);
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
        return new MateriaLiquidaStack(EssenceType.BLOOD, drained);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("StoredMateria", Codec.INT, this.storedMateria);
        output.store("PressTickCounter", Codec.INT, this.pressTickCounter);
        output.store("AuraTickCounter", Codec.INT, this.auraTickCounter);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.storedMateria = Mth.clamp(input.read("StoredMateria", Codec.INT).orElse(0), 0, MAX_CAPACITY);
        this.pressTickCounter = Math.max(0, input.read("PressTickCounter", Codec.INT).orElse(0));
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
