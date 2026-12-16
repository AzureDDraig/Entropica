package ddraig.net.entropica.block.entity;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.api.materia.ILiquidMateriaHandler;
import ddraig.net.entropica.api.materia.IVaporHandler;
import ddraig.net.entropica.api.materia.MateriaFumusStack;
import ddraig.net.entropica.api.materia.MateriaLiquidaStack;
import ddraig.net.entropica.api.materia.MateriaStack;
import ddraig.net.entropica.block.biome46.MirageSunCatcherBlock;
import ddraig.net.entropica.item.EssenceAmpouleItem;
import ddraig.net.entropica.item.EssenceItem;
import ddraig.net.entropica.item.biome46.MossGrownRelicItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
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

import java.util.ArrayList;
import java.util.List;

/**
 * BlockEntity backing {@code entropica:mirage_sun_catcher} — Optical Mirage Materia Condenser &amp; Clarity Beacon.
 * <ul>
 *   <li>Implements {@link IVaporHandler} and {@link ILiquidMateriaHandler} ({@code 0–200 Mirage Materia})
 *       for full bidirectional Vapor/Fumus and Liquid Materia pipe compatibility.</li>
 *   <li>Under open daytime sky ({@code isDay() && canSeeSky}), condenses {@code +1 Mirage Materia} every
 *       {@code 40} ticks ({@code +2} inside {@code entropica:shimmering_glade} or {@code is_mirage} biomes,
 *       plus {@code +1} bonus per nearby {@code shimmering_mirage_blossom} or {@code sun_dew_prism_lily}
 *       within {@code 4} blocks).</li>
 *   <li>Accepts hand-fueling with Mirage/Overgrowth Essences, Ampoules, and {@code entropica:mirage_pollen},
 *       and recharges a held {@link MossGrownRelicItem} or Mirage gear on right-click.</li>
 *   <li>Outputs {@code 0–15} Redstone/comparator signal and passively clears {@code entropica:double_vision}
 *       on players within {@code 12} blocks every {@code 20} ticks while {@code storedMateria >= 20}.</li>
 * </ul>
 */
public class MirageSunCatcherBlockEntity extends BlockEntity implements IVaporHandler, ILiquidMateriaHandler {

    public static final ResourceLocation TYPE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mirage_sun_catcher");
    public static final ResourceLocation DOUBLE_VISION_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "double_vision");

    public static final TagKey<Biome> IS_MIRAGE_BIOME_TAG =
            TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "is_mirage"));

    public static final int MAX_CAPACITY = 200;
    public static final int SKY_CONDENSE_INTERVAL_TICKS = 40;
    public static final int CLARITY_AURA_INTERVAL_TICKS = 20;
    public static final int CLARITY_AURA_MIN_MATERIA = 20;
    public static final double CLARITY_AURA_RADIUS = 12.0D;
    public static final int FLORA_SCAN_RADIUS = 4;

    private static final DustParticleOptions MIRAGE_CYAN_DUST = new DustParticleOptions(0x67E8F9, 0.65F);
    private static final DustParticleOptions SUN_GOLD_DUST = new DustParticleOptions(0xFDE68A, 0.65F);

    private int storedMateria = 0;
    private int skyTickCounter = 0;
    private int auraTickCounter = 0;

    public static BlockEntityType<?> resolveType() {
        return BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(TYPE_ID);
    }

    public MirageSunCatcherBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public MirageSunCatcherBlockEntity(BlockPos pos, BlockState state) {
        this(resolveType(), pos, state);
    }

    public static boolean isAcceptedMateria(EssenceType type) {
        return type == EssenceType.MIRAGE
                || type == EssenceType.OVERGROWTH
                || type == EssenceType.RADIANT
                || type == EssenceType.AUREOLE
                || type == EssenceType.DAWN;
    }

    public static boolean isMirageResonantBiome(Level level, BlockPos pos) {
        Holder<Biome> biomeHolder = level.getBiome(pos);
        try {
            if (biomeHolder.is(IS_MIRAGE_BIOME_TAG)) {
                return true;
            }
        } catch (IllegalStateException ignored) {
        }
        return biomeHolder.unwrapKey()
                .map(key -> {
                    String path = key.location().getPath();
                    return "shimmering_glade".equals(path)
                            || "mirage_glacier".equals(path)
                            || "mirage_crags".equals(path)
                            || path.contains("mirage");
                })
                .orElse(false);
    }

    public static boolean hasOpenDaytimeSky(Level level, BlockPos pos) {
        return level.isBrightOutside() && (level.canSeeSky(pos.above()) || level.canSeeSky(pos));
    }

    public static int countNearbyMirageFlora(Level level, BlockPos center, int radius) {
        int r = Math.max(1, radius);
        int bonus = 0;
        for (BlockPos scanPos : BlockPos.betweenClosed(center.offset(-r, -r, -r), center.offset(r, r, r))) {
            if (scanPos.equals(center)) {
                continue;
            }
            BlockState scanState = level.getBlockState(scanPos);
            if (scanState.isAir()) {
                continue;
            }
            ResourceLocation key = BuiltInRegistries.BLOCK.getKey(scanState.getBlock());
            if (key != null && Entropica.MODID.equals(key.getNamespace())) {
                String path = key.getPath();
                if ("shimmering_mirage_blossom".equals(path)
                        || "sun_dew_prism_lily".equals(path)
                        || "potted_shimmering_mirage_blossom".equals(path)
                        || "potted_sun_dew_prism_lily".equals(path)) {
                    bonus++;
                }
            }
        }
        return bonus;
    }

    public static boolean clearDoubleVisionEffect(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        boolean removed = false;
        Holder<MobEffect> registeredHolder = BuiltInRegistries.MOB_EFFECT.get(DOUBLE_VISION_ID).orElse(null);
        if (registeredHolder != null && entity.hasEffect(registeredHolder)) {
            removed |= entity.removeEffect(registeredHolder);
        }
        List<Holder<MobEffect>> matching = new ArrayList<>();
        for (MobEffectInstance inst : entity.getActiveEffects()) {
            ResourceLocation key = BuiltInRegistries.MOB_EFFECT.getKey(inst.getEffect().value());
            if (DOUBLE_VISION_ID.equals(key)) {
                matching.add(inst.getEffect());
            }
        }
        for (Holder<MobEffect> holder : matching) {
            removed |= entity.removeEffect(holder);
        }
        return removed;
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

    public static void tick(Level level, BlockPos pos, BlockState state, MirageSunCatcherBlockEntity be) {
        serverTick(level, pos, state, be);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MirageSunCatcherBlockEntity be) {
        if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
            return;
        }

        // 1. Passive & Active Solar-Mirage Condensation under open daytime sky
        int gained = 0;
        if (be.storedMateria < MAX_CAPACITY && hasOpenDaytimeSky(serverLevel, pos)) {
            be.skyTickCounter++;
            if (be.skyTickCounter >= SKY_CONDENSE_INTERVAL_TICKS) {
                be.skyTickCounter = 0;
                int baseGain = isMirageResonantBiome(serverLevel, pos) ? 2 : 1;
                int floraBonus = countNearbyMirageFlora(serverLevel, pos, FLORA_SCAN_RADIUS);
                gained = baseGain + floraBonus;
                serverLevel.sendParticles(SUN_GOLD_DUST,
                        pos.getX() + 0.5D, pos.getY() + 0.55D, pos.getZ() + 0.5D,
                        2, 0.18D, 0.18D, 0.18D, 0.01D);
            }
        } else {
            be.skyTickCounter = 0;
        }

        if (gained > 0) {
            be.setStoredMateria(be.storedMateria + gained);
        } else {
            int expectedLevel = MirageSunCatcherBlock.computeChargeLevel(be.storedMateria);
            if (state.hasProperty(MirageSunCatcherBlock.CHARGE_LEVEL)
                    && state.getValue(MirageSunCatcherBlock.CHARGE_LEVEL) != expectedLevel) {
                be.syncChargeStateAndNeighbors(serverLevel, pos, true);
            }
        }

        // 2. Passive Double-Vision Clarity Aura (every 20 ticks within 12 blocks while storedMateria >= 20)
        if (be.storedMateria >= CLARITY_AURA_MIN_MATERIA) {
            be.auraTickCounter++;
            if (be.auraTickCounter >= CLARITY_AURA_INTERVAL_TICKS) {
                be.auraTickCounter = 0;
                double maxDistSq = CLARITY_AURA_RADIUS * CLARITY_AURA_RADIUS;
                double cx = pos.getX() + 0.5D;
                double cy = pos.getY() + 0.5D;
                double cz = pos.getZ() + 0.5D;
                AABB auraBox = new AABB(pos).inflate(CLARITY_AURA_RADIUS);
                List<Player> nearbyPlayers = serverLevel.getEntitiesOfClass(
                        Player.class,
                        auraBox,
                        p -> p.isAlive() && !p.isSpectator() && p.distanceToSqr(cx, cy, cz) <= maxDistSq
                );
                for (Player target : nearbyPlayers) {
                    if (clearDoubleVisionEffect(target)) {
                        serverLevel.sendParticles(MIRAGE_CYAN_DUST,
                                target.getX(), target.getY() + 1.1D, target.getZ(),
                                6, 0.25D, 0.25D, 0.25D, 0.02D);
                    }
                }
            }
        } else {
            be.auraTickCounter = 0;
        }
    }

    private void syncChargeStateAndNeighbors(Level level, BlockPos pos, boolean forceNeighborUpdate) {
        BlockState cur = level.getBlockState(pos);
        int targetLevel = MirageSunCatcherBlock.computeChargeLevel(this.storedMateria);
        boolean stateChanged = false;
        BlockState updatedState = cur;
        if (cur.hasProperty(MirageSunCatcherBlock.CHARGE_LEVEL)
                && cur.getValue(MirageSunCatcherBlock.CHARGE_LEVEL) != targetLevel) {
            updatedState = cur.setValue(MirageSunCatcherBlock.CHARGE_LEVEL, targetLevel);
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

        // 1. Recharge a held Moss-Grown Prism Relic up to MAX_MATERIA
        if (stack.getItem() instanceof MossGrownRelicItem) {
            int relicStored = MossGrownRelicItem.getStoredMateria(stack);
            if (this.storedMateria > 0 && relicStored < MossGrownRelicItem.MAX_MATERIA) {
                if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                    int transfer = Math.min(this.storedMateria, MossGrownRelicItem.MAX_MATERIA - relicStored);
                    setStoredMateria(this.storedMateria - transfer);
                    MossGrownRelicItem.setStoredMateria(stack, relicStored + transfer);
                    serverLevel.sendParticles(MIRAGE_CYAN_DUST,
                            pos.getX() + 0.5D, pos.getY() + 0.75D, pos.getZ() + 0.5D,
                            10, 0.22D, 0.22D, 0.22D, 0.03D);
                    serverLevel.sendParticles(SUN_GOLD_DUST,
                            pos.getX() + 0.5D, pos.getY() + 0.75D, pos.getZ() + 0.5D,
                            8, 0.22D, 0.22D, 0.22D, 0.03D);
                    serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.95F, 1.38F);
                    player.displayClientMessage(Component.literal("Transferred +" + transfer
                                    + " Mirage Materia into Moss-Grown Prism Relic ("
                                    + MossGrownRelicItem.getStoredMateria(stack) + "/"
                                    + MossGrownRelicItem.MAX_MATERIA + ").")
                            .withStyle(ChatFormatting.GOLD), true);
                }
                return true;
            }
            return false;
        }

        ResourceLocation itemKey = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (Entropica.MODID.equals(itemKey.getNamespace())) {
            String path = itemKey.getPath();

            // 1b. Mend damaged Mirage gear (Mirage-Veil Goggles, Mirage-Step Boots, Shimmering Focus)
            if (("mirage_veil_goggles".equals(path)
                    || "mirage_step_boots".equals(path)
                    || "shimmering_focus".equals(path))
                    && stack.isDamaged()
                    && this.storedMateria >= 10) {
                if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                    setStoredMateria(this.storedMateria - 10);
                    stack.setDamageValue(Math.max(0, stack.getDamageValue() - 32));
                    serverLevel.sendParticles(ParticleTypes.END_ROD,
                            pos.getX() + 0.5D, pos.getY() + 0.75D, pos.getZ() + 0.5D,
                            8, 0.2D, 0.2D, 0.2D, 0.02D);
                    serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 0.85F, 1.35F);
                    displayStatusToPlayer(player);
                }
                return true;
            }

            // 2. Bottle stored Mirage Materia into an empty Small / Medium / Large Ampoule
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
                        EssenceAmpouleItem.setEssenceType(filledStack, EssenceType.MIRAGE);
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                        if (stack.isEmpty() && !player.getAbilities().instabuild) {
                            player.setItemInHand(hand, filledStack);
                        } else if (!player.getInventory().add(filledStack)) {
                            player.drop(filledStack, false);
                        }
                        serverLevel.playSound(null, pos, SoundEvents.BOTTLE_FILL_DRAGONBREATH, SoundSource.BLOCKS, 0.75F, 1.32F);
                        displayStatusToPlayer(player);
                    }
                    return true;
                }
            }
        }

        // 3. Hand-fueling with Mirage Pollen, Mirage/Overgrowth Essences, or Ampoules
        int addAmount = 0;
        Item remainderItem = null;

        if (Entropica.MODID.equals(itemKey.getNamespace()) && "mirage_pollen".equals(itemKey.getPath())) {
            addAmount = 15;
        } else if (stack.getItem() instanceof EssenceAmpouleItem essAmp) {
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

        if (addAmount <= 0) {
            return false;
        }

        if (this.storedMateria >= MAX_CAPACITY) {
            if (!level.isClientSide()) {
                displayStatusToPlayer(player);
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
            serverLevel.sendParticles(SUN_GOLD_DUST,
                    pos.getX() + 0.5D, pos.getY() + 0.72D, pos.getZ() + 0.5D,
                    10, 0.25D, 0.22D, 0.25D, 0.03D);
            serverLevel.sendParticles(MIRAGE_CYAN_DUST,
                    pos.getX() + 0.5D, pos.getY() + 0.72D, pos.getZ() + 0.5D,
                    8, 0.25D, 0.22D, 0.25D, 0.03D);
            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_CLUSTER_PLACE, SoundSource.BLOCKS, 0.85F, 1.32F);
            displayStatusToPlayer(player);
        }
        return true;
    }

    public void displayStatusToPlayer(Player player) {
        ChatFormatting color = this.storedMateria >= CLARITY_AURA_MIN_MATERIA
                ? ChatFormatting.GOLD
                : (this.storedMateria > 0 ? ChatFormatting.AQUA : ChatFormatting.GRAY);
        String auraNote = this.storedMateria >= CLARITY_AURA_MIN_MATERIA ? " | Clarity Aura: Active" : "";
        player.displayClientMessage(Component.literal("Mirage Sun-Catcher: " + this.storedMateria + " / " + MAX_CAPACITY
                        + " Mirage Materia (Redstone: " + getRedstoneOutput() + "/15" + auraNote + ")")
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
                : new MateriaFumusStack(EssenceType.MIRAGE, this.storedMateria);
    }

    @Override
    public @NotNull MateriaLiquidaStack getLiquidInTank() {
        return this.storedMateria <= 0
                ? MateriaLiquidaStack.EMPTY
                : new MateriaLiquidaStack(EssenceType.MIRAGE, this.storedMateria);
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
        return new MateriaFumusStack(EssenceType.MIRAGE, drained);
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
        return new MateriaLiquidaStack(EssenceType.MIRAGE, drained);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("StoredMateria", Codec.INT, this.storedMateria);
        output.store("SkyTickCounter", Codec.INT, this.skyTickCounter);
        output.store("AuraTickCounter", Codec.INT, this.auraTickCounter);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.storedMateria = Mth.clamp(input.read("StoredMateria", Codec.INT).orElse(0), 0, MAX_CAPACITY);
        this.skyTickCounter = Math.max(0, input.read("SkyTickCounter", Codec.INT).orElse(0));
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
