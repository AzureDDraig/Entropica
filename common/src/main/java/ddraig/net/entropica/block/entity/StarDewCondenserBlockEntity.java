package ddraig.net.entropica.block.entity;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.api.materia.ILiquidMateriaHandler;
import ddraig.net.entropica.api.materia.IVaporHandler;
import ddraig.net.entropica.api.materia.MateriaFumusStack;
import ddraig.net.entropica.api.materia.MateriaLiquidaStack;
import ddraig.net.entropica.api.materia.MateriaStack;
import ddraig.net.entropica.block.biome50.StarDewCondenserBlock;
import ddraig.net.entropica.entity.grot.GrotSpawnRegistry;
import ddraig.net.entropica.item.EssenceAmpouleItem;
import ddraig.net.entropica.item.EssenceItem;
import ddraig.net.entropica.item.biome50.StarMossAstrolabeCharmItem;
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
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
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
 * BlockEntity backing {@code entropica:star_dew_condenser} (I2 — Biome #50 {@code 4.50 Astral Grove}).
 * <ul>
 *   <li><b>Strict Astral-Biome Lock</b>: Passively condenses celestial dew and radiates its Night-Sight
 *       Sanctuary Aura <b>ONLY</b> when placed in a biome that has {@link EssenceType#ASTRAL} in its biome
 *       Materia list ({@code #entropica:is_astral} or {@link GrotSpawnRegistry#biomeHasMateria(Holder, EssenceType)}).</li>
 *   <li>Implements {@link IVaporHandler} and {@link ILiquidMateriaHandler} ({@code 0–200 Astral Materia})
 *       for full bidirectional Vapor/Fumus and Liquid Materia pipe compatibility.</li>
 *   <li>Recharges a held {@link StarMossAstrolabeCharmItem}, bottles {@code Stardust Nectar} ({@code 40 Materia})
 *       into an empty {@link Items#GLASS_BOTTLE}, or fills empty Small/Medium/Large Ampoules with Astral Materia.</li>
 * </ul>
 */
public class StarDewCondenserBlockEntity extends BlockEntity implements IVaporHandler, ILiquidMateriaHandler {

    public static final ResourceLocation TYPE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "star_dew_condenser");
    private static final ResourceLocation STARDUST_NECTAR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "stardust_nectar");
    private static final ResourceLocation STARLIGHT_GRACE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "starlight_grace");

    public static final TagKey<Biome> IS_ASTRAL_BIOME_TAG =
            TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "is_astral"));

    public static final int MAX_CAPACITY = 200;
    public static final int CONDENSE_INTERVAL_TICKS = 40;
    public static final int SANCTUARY_AURA_INTERVAL_TICKS = 20;
    public static final int SANCTUARY_AURA_MIN_MATERIA = 20;
    public static final double SANCTUARY_AURA_RADIUS = 12.0D;
    public static final int RESONANCE_SCAN_RADIUS = 4;
    public static final int NECTAR_BOTTLE_MATERIA_COST = 40;

    private static final DustParticleOptions STAR_DEW_CYAN = new DustParticleOptions(0x67E8F9, 0.65F);
    private static final DustParticleOptions AURORAL_MOSS_DUST = new DustParticleOptions(0x5EEAD4, 0.58F);

    private int storedMateria = 0;
    private int condenseTickCounter = 0;
    private int auraTickCounter = 0;

    public static BlockEntityType<?> resolveType() {
        return BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(TYPE_ID);
    }

    public StarDewCondenserBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public StarDewCondenserBlockEntity(BlockPos pos, BlockState state) {
        this(resolveType(), pos, state);
    }

    public static boolean isAcceptedMateria(EssenceType type) {
        return type == EssenceType.ASTRAL
                || type == EssenceType.OVERGROWTH
                || type == EssenceType.MIRAGE
                || type == EssenceType.RADIANT;
    }

    /**
     * Strictly returns {@code true} ONLY if the biome at {@code pos} has {@code Astral} Materia
     * in its biome Materia list ({@code #entropica:is_astral} or {@link GrotSpawnRegistry}).
     */
    public static boolean isAstralMateriaBiome(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return false;
        }
        return isAstralMateriaBiome(level.getBiome(pos));
    }

    public static boolean isAstralMateriaBiome(Holder<Biome> biomeHolder) {
        if (biomeHolder == null) {
            return false;
        }
        try {
            if (biomeHolder.is(IS_ASTRAL_BIOME_TAG)) {
                return true;
            }
        } catch (IllegalStateException ignored) {
        }
        return GrotSpawnRegistry.biomeHasMateria(biomeHolder, EssenceType.ASTRAL);
    }

    public static boolean isAstralGroveBiome(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return false;
        }
        return level.getBiome(pos).unwrapKey()
                .map(k -> "astral_grove".equals(k.location().getPath()))
                .orElse(false);
    }

    public static int countNearbyStarDewSources(Level level, BlockPos center, int radius) {
        int r = Math.max(1, radius);
        int starSpringsOrLogs = 0;
        int astralFloraOrCrystals = 0;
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
                if ("liquid_starlight_block".equals(path)
                        || "astral_wood_log".equals(path)
                        || "constellation_wood_log".equals(path)
                        || "stripped_constellation_wood_log".equals(path)) {
                    starSpringsOrLogs++;
                } else if ("stardust_bell".equals(path)
                        || "auroral_feather_moss".equals(path)
                        || "astral_lupine".equals(path)
                        || "stardust_crystal_block".equals(path)
                        || "stardust_crystal_cluster".equals(path)
                        || "astral_crystal_block".equals(path)
                        || "astral_crystal_cluster".equals(path)) {
                    astralFloraOrCrystals++;
                }
            }
        }
        int bonus = 0;
        if (starSpringsOrLogs > 0) {
            bonus += 1;
        }
        bonus += Math.min(2, astralFloraOrCrystals);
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

    public static void serverTick(Level level, BlockPos pos, BlockState state, StarDewCondenserBlockEntity be) {
        if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
            return;
        }

        boolean inAstralBiome = isAstralMateriaBiome(serverLevel, pos);

        // 1. Passive Star-Dew Condensation — STRICTLY active ONLY in biomes with Astral Materia in their list!
        int gained = 0;
        if (inAstralBiome && be.storedMateria < MAX_CAPACITY) {
            be.condenseTickCounter++;
            if (be.condenseTickCounter >= CONDENSE_INTERVAL_TICKS) {
                be.condenseTickCounter = 0;
                int baseGain = isAstralGroveBiome(serverLevel, pos) ? 2 : 1;
                int skyNightBonus = (serverLevel.canSeeSky(pos.above()) && !serverLevel.isBrightOutside()) ? 1 : 0;
                int sourceBonus = countNearbyStarDewSources(serverLevel, pos, RESONANCE_SCAN_RADIUS);
                gained = baseGain + skyNightBonus + sourceBonus;
                serverLevel.sendParticles(STAR_DEW_CYAN,
                        pos.getX() + 0.5D, pos.getY() + 0.72D, pos.getZ() + 0.5D,
                        2, 0.16D, 0.16D, 0.16D, 0.01D);
            }
        } else {
            be.condenseTickCounter = 0;
        }

        if (gained > 0) {
            be.setStoredMateria(be.storedMateria + gained);
        } else {
            int expectedLevel = StarDewCondenserBlock.computeChargeLevel(be.storedMateria);
            if (state.hasProperty(StarDewCondenserBlock.CHARGE_LEVEL)
                    && state.getValue(StarDewCondenserBlock.CHARGE_LEVEL) != expectedLevel) {
                be.syncChargeStateAndNeighbors(serverLevel, pos, true);
            }
        }

        // 2. Starlight Night-Sight Sanctuary Aura (every 20t within 12 blocks ONLY while in an Astral biome & >= 20 Materia)
        if (inAstralBiome && be.storedMateria >= SANCTUARY_AURA_MIN_MATERIA) {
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
                Holder<MobEffect> starlightGrace = BuiltInRegistries.MOB_EFFECT.get(STARLIGHT_GRACE_ID).orElse(null);
                for (Player target : nearbyPlayers) {
                    target.removeEffect(MobEffects.DARKNESS);
                    target.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, true));
                    if (starlightGrace != null) {
                        target.addEffect(new MobEffectInstance(starlightGrace, 100, 0, true, false, true));
                    }
                }
            }
        } else {
            be.auraTickCounter = 0;
        }
    }

    private void syncChargeStateAndNeighbors(Level level, BlockPos pos, boolean forceNeighborUpdate) {
        BlockState cur = level.getBlockState(pos);
        int targetLevel = StarDewCondenserBlock.computeChargeLevel(this.storedMateria);
        boolean stateChanged = false;
        BlockState updatedState = cur;
        if (cur.hasProperty(StarDewCondenserBlock.CHARGE_LEVEL)
                && cur.getValue(StarDewCondenserBlock.CHARGE_LEVEL) != targetLevel) {
            updatedState = cur.setValue(StarDewCondenserBlock.CHARGE_LEVEL, targetLevel);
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

    public static Item resolveStardustNectarItem() {
        return BuiltInRegistries.ITEM
                .getOptional(STARDUST_NECTAR_ID)
                .filter(item -> item != Items.AIR)
                .orElse(Items.POTION);
    }

    public boolean tryInteractWithItem(Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        // 1. Recharge a held I1 Star-Moss Astrolabe Charm
        if (stack.getItem() instanceof StarMossAstrolabeCharmItem) {
            int charmStored = StarMossAstrolabeCharmItem.getStoredMateria(stack);
            if (this.storedMateria > 0 && charmStored < StarMossAstrolabeCharmItem.MAX_MATERIA) {
                if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                    int transfer = Math.min(this.storedMateria, StarMossAstrolabeCharmItem.MAX_MATERIA - charmStored);
                    setStoredMateria(this.storedMateria - transfer);
                    StarMossAstrolabeCharmItem.setStoredMateria(stack, charmStored + transfer);
                    serverLevel.sendParticles(STAR_DEW_CYAN,
                            pos.getX() + 0.5D, pos.getY() + 0.82D, pos.getZ() + 0.5D,
                            10, 0.22D, 0.22D, 0.22D, 0.03D);
                    serverLevel.sendParticles(AURORAL_MOSS_DUST,
                            pos.getX() + 0.5D, pos.getY() + 0.82D, pos.getZ() + 0.5D,
                            6, 0.20D, 0.20D, 0.20D, 0.02D);
                    serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.95F, 1.32F);
                    player.displayClientMessage(Component.literal("Transferred +" + transfer
                                    + " Astral Materia into Star-Moss Astrolabe Charm ("
                                    + StarMossAstrolabeCharmItem.getStoredMateria(stack) + "/"
                                    + StarMossAstrolabeCharmItem.MAX_MATERIA + ").")
                            .withStyle(ChatFormatting.AQUA), true);
                }
                return true;
            }
            return false;
        }

        // 2. Tap Stardust Nectar into an empty Glass Bottle (40 Materia)
        if (stack.is(Items.GLASS_BOTTLE) && this.storedMateria >= NECTAR_BOTTLE_MATERIA_COST) {
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                setStoredMateria(this.storedMateria - NECTAR_BOTTLE_MATERIA_COST);
                ItemStack filled = new ItemStack(resolveStardustNectarItem());
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                if (stack.isEmpty() && !player.getAbilities().instabuild) {
                    player.setItemInHand(hand, filled);
                } else if (!player.getInventory().add(filled)) {
                    player.drop(filled, false);
                }
                serverLevel.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.95F, 1.15F);
                displayStatusToPlayer(level, pos, player);
            }
            return true;
        }

        // 3. Bottle stored Astral Materia into an empty Small / Medium / Large Ampoule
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
                        EssenceAmpouleItem.setEssenceType(filledStack, EssenceType.ASTRAL);
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                        if (stack.isEmpty() && !player.getAbilities().instabuild) {
                            player.setItemInHand(hand, filledStack);
                        } else if (!player.getInventory().add(filledStack)) {
                            player.drop(filledStack, false);
                        }
                        serverLevel.playSound(null, pos, SoundEvents.BOTTLE_FILL_DRAGONBREATH, SoundSource.BLOCKS, 0.75F, 1.30F);
                        displayStatusToPlayer(level, pos, player);
                    }
                    return true;
                }
            }
        }

        // 4. Hand-fueling with Stardust Fragments, Mirage Dust, Stardust Nectar, Starlight Draught, or Astral/Overgrowth Essences & Ampoules
        int addAmount = 0;
        Item remainderItem = null;

        if (Entropica.MODID.equals(itemKey.getNamespace())) {
            String path = itemKey.getPath();
            if ("stardust_fragment".equals(path) || "mirage_dust".equals(path)) {
                addAmount = 20;
            } else if ("stardust_nectar".equals(path)) {
                addAmount = 35;
                remainderItem = Items.GLASS_BOTTLE;
            } else if ("starlight_draught_ampoule".equals(path)) {
                addAmount = 35;
                remainderItem = resolveEmptyAmpouleForTier(1);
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
            serverLevel.sendParticles(STAR_DEW_CYAN,
                    pos.getX() + 0.5D, pos.getY() + 0.80D, pos.getZ() + 0.5D,
                    10, 0.24D, 0.22D, 0.24D, 0.03D);
            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.9F, 1.25F);
            displayStatusToPlayer(level, pos, player);
        }
        return true;
    }

    public void displayStatusToPlayer(Level level, BlockPos pos, Player player) {
        boolean activeBiome = isAstralMateriaBiome(level, pos);
        if (!activeBiome) {
            player.displayClientMessage(Component.literal("Star-Dew Condenser: Dormant (" + this.storedMateria + "/" + MAX_CAPACITY
                            + " Astral Materia — requires a biome with Astral Materia to condense star-dew!)")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        ChatFormatting color = this.storedMateria >= SANCTUARY_AURA_MIN_MATERIA
                ? ChatFormatting.AQUA
                : (this.storedMateria > 0 ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GRAY);
        String auraNote = this.storedMateria >= SANCTUARY_AURA_MIN_MATERIA ? " | Night-Sight Sanctuary: Active" : "";
        player.displayClientMessage(Component.literal("Star-Dew Condenser: " + this.storedMateria + " / " + MAX_CAPACITY
                        + " Astral Materia (Redstone: " + getRedstoneOutput() + "/15" + auraNote + ")")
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
                : new MateriaFumusStack(EssenceType.ASTRAL, this.storedMateria);
    }

    @Override
    public @NotNull MateriaLiquidaStack getLiquidInTank() {
        return this.storedMateria <= 0
                ? MateriaLiquidaStack.EMPTY
                : new MateriaLiquidaStack(EssenceType.ASTRAL, this.storedMateria);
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
        return new MateriaFumusStack(EssenceType.ASTRAL, drained);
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
        return new MateriaLiquidaStack(EssenceType.ASTRAL, drained);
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
