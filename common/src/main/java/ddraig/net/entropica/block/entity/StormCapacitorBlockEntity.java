package ddraig.net.entropica.block.entity;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.api.materia.ILiquidMateriaHandler;
import ddraig.net.entropica.api.materia.IVaporHandler;
import ddraig.net.entropica.api.materia.MateriaFumusStack;
import ddraig.net.entropica.api.materia.MateriaLiquidaStack;
import ddraig.net.entropica.api.materia.MateriaStack;
import ddraig.net.entropica.block.biome11.SimurghWindTurbineBlock;
import ddraig.net.entropica.block.biome44.StormCapacitorBlock;
import ddraig.net.entropica.item.EssenceAmpouleItem;
import ddraig.net.entropica.item.EssenceItem;
import ddraig.net.entropica.item.VisFumeAmpouleItem;
import ddraig.net.entropica.item.biome44.WindRunnerFeatherItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;

/**
 * BlockEntity backing {@code entropica:storm_capacitor} — 3-Way Environmental Storm Materia Battery!
 * <ul>
 *   <li>Implements both {@link IVaporHandler} and {@link ILiquidMateriaHandler} ({@code 0–200 Storm Materia})
 *       with bidirectional {@code fill} AND {@code drain}/{@code drainLiquid} support so Materia pipes can
 *       both charge and extract stored {@link EssenceType#STORM} Materia!</li>
 *   <li><b>(a) Biome Resonance</b>: Trickles {@code +1 Storm Materia} every {@code 80} ticks ({@code 4.0s})
 *       inside {@code entropica:storm_swept_plains} (and sister Storm-Swept / Static biomes).</li>
 *   <li><b>(b) Thunderstorms &amp; Rain</b>: Generates {@code +2 Storm Materia} every {@code 30} ticks ({@code 1.5s})
 *       during thunderstorms ({@code +1} every {@code 60} ticks in rain) when exposed to sky or beneath a
 *       {@code Lightning Rod} / {@code Simurgh Wind Turbine} 1–3 blocks above.</li>
 *   <li><b>(c) Lightning Strikes</b>: Surges {@code +100 Storm Materia} on direct or rod lightning impact!</li>
 * </ul>
 */
public class StormCapacitorBlockEntity extends BlockEntity implements IVaporHandler, ILiquidMateriaHandler {

    public static final ResourceLocation TYPE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "storm_capacitor");

    public static final int MAX_CAPACITY = 200;
    public static final int BIOME_CHARGE_INTERVAL_TICKS = 80;
    public static final int THUNDER_CHARGE_INTERVAL_TICKS = 30;
    public static final int RAIN_CHARGE_INTERVAL_TICKS = 60;
    public static final int LIGHTNING_STRIKE_SURGE = 100;

    private int storedMateria = 0;
    private int biomeTickCounter = 0;
    private int weatherTickCounter = 0;
    private boolean rodAboveWasPowered = false;
    private long lastLightningStrikeTick = -100L;

    public static BlockEntityType<?> resolveType() {
        return BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(TYPE_ID);
    }

    public StormCapacitorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public StormCapacitorBlockEntity(BlockPos pos, BlockState state) {
        this(resolveType(), pos, state);
    }

    public static boolean isAcceptedMateria(EssenceType type) {
        return type == EssenceType.STORM
                || type == EssenceType.LIGHTNING
                || type == EssenceType.AIR
                || type == EssenceType.AURA
                || type == EssenceType.STATIC;
    }

    public static boolean isStormResonantBiome(Level level, BlockPos pos) {
        return level.getBiome(pos).unwrapKey()
                .map(key -> {
                    String path = key.location().getPath();
                    return "storm_swept_plains".equals(path)
                            || "storm_swept_ridges".equals(path)
                            || "storm_swept_icebergs".equals(path)
                            || "static_steppe".equals(path);
                })
                .orElse(false);
    }

    public static boolean hasSkyOrConductorExposure(Level level, BlockPos pos) {
        if (level.canSeeSky(pos.above())) {
            return true;
        }
        for (int dy = 1; dy <= 3; dy++) {
            BlockState above = level.getBlockState(pos.above(dy));
            if (above.getBlock() instanceof LightningRodBlock
                    || above.getBlock() instanceof SimurghWindTurbineBlock) {
                return true;
            }
        }
        return false;
    }

    private static boolean isRodAbovePowered(Level level, BlockPos pos) {
        for (int dy = 1; dy <= 3; dy++) {
            BlockState above = level.getBlockState(pos.above(dy));
            if (above.getBlock() instanceof LightningRodBlock
                    && above.hasProperty(BlockStateProperties.POWERED)
                    && above.getValue(BlockStateProperties.POWERED)) {
                return true;
            }
        }
        return false;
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

    public static void tick(Level level, BlockPos pos, BlockState state, StormCapacitorBlockEntity be) {
        if (level.isClientSide()) {
            return;
        }

        ServerLevel serverLevel = (ServerLevel) level;

        // Detect rising edge on any Lightning Rod mounted 1–3 blocks above
        boolean rodPoweredNow = isRodAbovePowered(serverLevel, pos);
        if (rodPoweredNow && !be.rodAboveWasPowered) {
            be.onLightningStrike(serverLevel, 0);
        }
        be.rodAboveWasPowered = rodPoweredNow;

        int gained = 0;

        if (be.storedMateria < MAX_CAPACITY) {
            // (a) Biome Resonance: +1 Storm Materia every 80 ticks (4.0s) in Storm-Swept biomes
            if (isStormResonantBiome(serverLevel, pos)) {
                be.biomeTickCounter++;
                if (be.biomeTickCounter >= BIOME_CHARGE_INTERVAL_TICKS) {
                    be.biomeTickCounter = 0;
                    gained += 1;
                }
            } else {
                be.biomeTickCounter = 0;
            }

            // (b) Thunderstorms (+2 / 30t) & Rain (+1 / 60t) under sky or conductor
            if ((serverLevel.isThundering() || serverLevel.isRaining()) && hasSkyOrConductorExposure(serverLevel, pos)) {
                be.weatherTickCounter++;
                if (serverLevel.isThundering()) {
                    if (be.weatherTickCounter >= THUNDER_CHARGE_INTERVAL_TICKS) {
                        be.weatherTickCounter = 0;
                        gained += 2;
                        serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                                pos.getX() + 0.5D, pos.getY() + 1.05D, pos.getZ() + 0.5D,
                                3, 0.2D, 0.1D, 0.2D, 0.02D);
                    }
                } else if (be.weatherTickCounter >= RAIN_CHARGE_INTERVAL_TICKS) {
                    be.weatherTickCounter = 0;
                    gained += 1;
                }
            } else {
                be.weatherTickCounter = 0;
            }
        } else {
            be.biomeTickCounter = 0;
            be.weatherTickCounter = 0;
        }

        if (gained > 0) {
            be.setStoredMateria(be.storedMateria + gained);
        } else {
            // Keep blockstate CHARGE_LEVEL synced if placed or loaded out-of-sync
            int expectedLevel = StormCapacitorBlock.computeChargeLevel(be.storedMateria);
            if (state.hasProperty(StormCapacitorBlock.CHARGE_LEVEL)
                    && state.getValue(StormCapacitorBlock.CHARGE_LEVEL) != expectedLevel) {
                be.syncChargeStateAndNeighbors(serverLevel, pos, true);
            }
        }
    }

    /**
     * Surges {@code +100} (plus any optional positive {@code bonusAmount}) Storm Materia up to {@link #MAX_CAPACITY},
     * bursts electric sparks, plays resonant thunder/chime audio, updates {@code CHARGE_LEVEL}, and updates neighbors.
     */
    public void onLightningStrike(ServerLevel level, int bonusAmount) {
        long now = level.getGameTime();
        if (now - this.lastLightningStrikeTick < 4L && bonusAmount <= 0) {
            return;
        }
        this.lastLightningStrikeTick = now;

        int surge = LIGHTNING_STRIKE_SURGE + Math.max(0, bonusAmount);
        this.storedMateria = Mth.clamp(this.storedMateria + surge, 0, MAX_CAPACITY);
        this.setChanged();

        BlockPos pos = this.worldPosition;
        syncChargeStateAndNeighbors(level, pos, true);
        BlockState currentState = level.getBlockState(pos);
        level.updateNeighborsAt(pos, currentState.getBlock());

        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                pos.getX() + 0.5D, pos.getY() + 0.85D, pos.getZ() + 0.5D,
                26, 0.38D, 0.42D, 0.38D, 0.14D);
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0F, 1.25F);
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.95F, 1.45F);
    }

    /**
     * Charges every {@link StormCapacitorBlockEntity} within {@code radius} blocks of a lightning strike.
     *
     * @return the number of Storm Capacitors surged
     */
    public static int chargeNearbyCapacitorsFromLightning(ServerLevel level, BlockPos strikePos, int radius) {
        int r = Math.max(1, radius);
        int chargedCount = 0;
        for (BlockPos checkPos : BlockPos.betweenClosed(strikePos.offset(-r, -r, -r), strikePos.offset(r, r, r))) {
            if (level.getBlockEntity(checkPos) instanceof StormCapacitorBlockEntity capacitor) {
                capacitor.onLightningStrike(level, 0);
                chargedCount++;
            }
        }
        return chargedCount;
    }

    private void syncChargeStateAndNeighbors(Level level, BlockPos pos, boolean forceNeighborUpdate) {
        BlockState cur = level.getBlockState(pos);
        int targetLevel = StormCapacitorBlock.computeChargeLevel(this.storedMateria);
        boolean stateChanged = false;
        BlockState updatedState = cur;
        if (cur.hasProperty(StormCapacitorBlock.CHARGE_LEVEL)
                && cur.getValue(StormCapacitorBlock.CHARGE_LEVEL) != targetLevel) {
            updatedState = cur.setValue(StormCapacitorBlock.CHARGE_LEVEL, targetLevel);
            level.setBlock(pos, updatedState, 3);
            stateChanged = true;
        } else {
            level.sendBlockUpdated(pos, cur, cur, 3);
        }
        if (stateChanged || forceNeighborUpdate) {
            level.updateNeighborsAt(pos, updatedState.getBlock());
        }
    }

    public boolean tryInteractWithItem(Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        // 1. Charge a held Wind-Runner's Feather by transferring up to 50 Storm Materia
        if (stack.getItem() instanceof WindRunnerFeatherItem) {
            int featherStored = WindRunnerFeatherItem.getStoredMateria(stack);
            if (this.storedMateria > 0 && featherStored < WindRunnerFeatherItem.MAX_MATERIA) {
                if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                    int transfer = Math.min(50, Math.min(this.storedMateria, WindRunnerFeatherItem.MAX_MATERIA - featherStored));
                    setStoredMateria(this.storedMateria - transfer);
                    WindRunnerFeatherItem.setStoredMateria(stack, featherStored + transfer);
                    serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                            pos.getX() + 0.5D, pos.getY() + 0.95D, pos.getZ() + 0.5D,
                            12, 0.25D, 0.25D, 0.25D, 0.08D);
                    serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.9F, 1.4F);
                    player.displayClientMessage(Component.literal("Transferred +" + transfer
                                    + " Storm Materia into Wind-Runner's Feather ("
                                    + WindRunnerFeatherItem.getStoredMateria(stack) + "/"
                                    + WindRunnerFeatherItem.MAX_MATERIA + ").")
                            .withStyle(ChatFormatting.AQUA), true);
                }
                return true;
            }
            return false;
        }

        // 2. Bottle stored Storm Materia into an empty Small / Medium / Large Ampoule
        ResourceLocation itemKey = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (Entropica.MODID.equals(itemKey.getNamespace())) {
            int drainCost = 0;
            String filledId = null;
            switch (itemKey.getPath()) {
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
                default -> {}
            }
            if (filledId != null && this.storedMateria >= drainCost) {
                Item filledItem = BuiltInRegistries.ITEM
                        .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, filledId))
                        .orElse(null);
                if (filledItem != null) {
                    if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                        setStoredMateria(this.storedMateria - drainCost);
                        ItemStack filledStack = new ItemStack(filledItem);
                        EssenceAmpouleItem.setEssenceType(filledStack, EssenceType.STORM);
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                        if (stack.isEmpty() && !player.getAbilities().instabuild) {
                            player.setItemInHand(hand, filledStack);
                        } else if (!player.getInventory().add(filledStack)) {
                            player.drop(filledStack, false);
                        }
                        serverLevel.playSound(null, pos, SoundEvents.BOTTLE_FILL_DRAGONBREATH, SoundSource.BLOCKS, 0.75F, 1.3F);
                        displayStatusToPlayer(player);
                    }
                    return true;
                }
            }
        }

        // 3. Hand-fueling with Storm / Lightning / Air / Aura / Static Ampoules & Essences
        int addAmount = 0;
        Item remainderItem = null;

        if (stack.getItem() instanceof VisFumeAmpouleItem fumeAmp) {
            EssenceType t = VisFumeAmpouleItem.getEssenceType(stack);
            if (isAcceptedMateria(t)) {
                addAmount = Math.max(25, fumeAmp.getCapacity());
                remainderItem = fumeAmp.getBaseItem();
            }
        } else if (stack.getItem() instanceof EssenceAmpouleItem essAmp) {
            EssenceType t = EssenceAmpouleItem.getEssenceType(stack);
            if (isAcceptedMateria(t)) {
                addAmount = essAmp.getTier() == 1 ? 25 : (essAmp.getTier() == 2 ? 50 : 100);
                remainderItem = VitaeCoreBlockEntity.resolveAmpouleForTier(essAmp.getTier());
            }
        } else if (stack.getItem() instanceof EssenceItem essItem) {
            EssenceType t = EssenceItem.getEssenceType(stack);
            if (isAcceptedMateria(t)) {
                addAmount = essItem.getTier() <= 0 ? 15 : (essItem.getTier() == 1 ? 25 : (essItem.getTier() == 2 ? 50 : 90));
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
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    pos.getX() + 0.5D, pos.getY() + 0.8D, pos.getZ() + 0.5D,
                    14, 0.3D, 0.25D, 0.3D, 0.06D);
            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_CLUSTER_PLACE, SoundSource.BLOCKS, 0.85F, 1.3F);
            displayStatusToPlayer(player);
        }
        return true;
    }

    public void displayStatusToPlayer(Player player) {
        ChatFormatting color = this.storedMateria > 0 ? ChatFormatting.AQUA : ChatFormatting.GRAY;
        player.displayClientMessage(Component.literal("Storm Capacitor: " + this.storedMateria + " / " + MAX_CAPACITY
                        + " Storm Materia (Redstone Output: " + getRedstoneOutput() + "/15)")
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
                : new MateriaFumusStack(EssenceType.STORM, this.storedMateria);
    }

    @Override
    public @NotNull MateriaLiquidaStack getLiquidInTank() {
        return this.storedMateria <= 0
                ? MateriaLiquidaStack.EMPTY
                : new MateriaLiquidaStack(EssenceType.STORM, this.storedMateria);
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
        return new MateriaFumusStack(EssenceType.STORM, drained);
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
        return new MateriaLiquidaStack(EssenceType.STORM, drained);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("StoredMateria", Codec.INT, this.storedMateria);
        output.store("BiomeTickCounter", Codec.INT, this.biomeTickCounter);
        output.store("WeatherTickCounter", Codec.INT, this.weatherTickCounter);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.storedMateria = Mth.clamp(input.read("StoredMateria", Codec.INT).orElse(0), 0, MAX_CAPACITY);
        this.biomeTickCounter = Math.max(0, input.read("BiomeTickCounter", Codec.INT).orElse(0));
        this.weatherTickCounter = Math.max(0, input.read("WeatherTickCounter", Codec.INT).orElse(0));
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
