package ddraig.net.entropica.block.entity;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.api.materia.ILiquidMateriaHandler;
import ddraig.net.entropica.api.materia.IVaporHandler;
import ddraig.net.entropica.api.materia.MateriaFumusStack;
import ddraig.net.entropica.api.materia.MateriaLiquidaStack;
import ddraig.net.entropica.api.materia.MateriaStack;
import ddraig.net.entropica.block.biome43.VitaeCoreBlock;
import ddraig.net.entropica.effect.SunGraceMobEffect;
import ddraig.net.entropica.item.EssenceAmpouleItem;
import ddraig.net.entropica.item.EssenceItem;
import ddraig.net.entropica.item.VisFumeAmpouleItem;
import ddraig.net.entropica.item.biome43.GoldenPollenAmpouleItem;
import ddraig.net.entropica.item.biome43.SolarPollenAmpouleItem;
import ddraig.net.entropica.item.biome43.SunFontThuribleItem;
import ddraig.net.entropica.registry.ModBlockEntities;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * BlockEntity backing {@code entropica:vitae_core} — Strictly Materia-Powered Sanctuary Core!
 * <ul>
 *   <li>Implements both {@link IVaporHandler} and {@link ILiquidMateriaHandler} ({@code 0–200 Materia}
 *       reservoir accepting {@link EssenceType#VITAE} or {@link EssenceType#OVERGROWTH}).</li>
 *   <li>Can also be fueled by hand using {@code Vitae} or {@code Overgrowth} Ampoules / Essences, or
 *       {@code Golden Pollen} / {@code Solar Pollen-Draught} Ampoules (returning empty ampoules!).</li>
 *   <li>Consumes {@code 5 Materia} every {@code 200} ticks ({@code 10.0s}) while projecting a {@code 6.0m}
 *       {@code Regeneration I} + toxin-cleansing + sunlit armor-mending sanctuary aura.</li>
 *   <li>Automatically drops to {@code lit = false} ({@code Light 2}) when {@code StoredMateria == 0}.</li>
 * </ul>
 */
public class VitaeCoreBlockEntity extends BlockEntity implements IVaporHandler, ILiquidMateriaHandler {

    public static final int MAX_CAPACITY = 200;
    public static final int DRAIN_PER_CYCLE = 5;
    public static final int DRAIN_INTERVAL_TICKS = 200;
    public static final double SANCTUARY_RADIUS = 6.0D;

    private static final DustParticleOptions VITAE_GOLD_DUST = new DustParticleOptions(0xFFD85E, 0.70F);
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private int storedMateria = 0;
    private EssenceType materiaType = EssenceType.VITAE;
    private int burnTickCounter = 0;

    public VitaeCoreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.VITAE_CORE_BE.get(), pos, state);
        if (state.hasProperty(VitaeCoreBlock.LIT) && state.getValue(VitaeCoreBlock.LIT)) {
            this.storedMateria = MAX_CAPACITY;
        }
    }

    public static boolean isAcceptedMateria(EssenceType type) {
        return type == EssenceType.VITAE || type == EssenceType.OVERGROWTH || type == EssenceType.RADIANT;
    }

    public int getStoredMateria() {
        return this.storedMateria;
    }

    public EssenceType getMateriaType() {
        return this.materiaType;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, VitaeCoreBlockEntity be) {
        if (level.isClientSide()) {
            if (state.hasProperty(VitaeCoreBlock.LIT) && state.getValue(VitaeCoreBlock.LIT) && level.getGameTime() % 8L == 0L) {
                double angle = (level.getGameTime() * 0.12D) + (pos.asLong() & 15L);
                double rx = Math.cos(angle) * 0.34D;
                double rz = Math.sin(angle) * 0.34D;
                level.addParticle(VITAE_GOLD_DUST,
                        pos.getX() + 0.5D + rx, pos.getY() + 0.56D, pos.getZ() + 0.5D + rz,
                        0.0D, 0.015D, 0.0D);
            }
            return;
        }

        ServerLevel serverLevel = (ServerLevel) level;
        boolean shouldBeLit = be.storedMateria > 0;
        if (state.hasProperty(VitaeCoreBlock.LIT) && state.getValue(VitaeCoreBlock.LIT) != shouldBeLit) {
            serverLevel.setBlock(pos, state.setValue(VitaeCoreBlock.LIT, shouldBeLit), 3);
        }

        if (!shouldBeLit) {
            return;
        }

        be.burnTickCounter++;
        if (be.burnTickCounter % 80 == 0) {
            be.projectSanctuaryAura(serverLevel, pos, be.burnTickCounter >= DRAIN_INTERVAL_TICKS);
        }

        if (be.burnTickCounter >= DRAIN_INTERVAL_TICKS) {
            be.burnTickCounter = 0;
            be.storedMateria = Math.max(0, be.storedMateria - DRAIN_PER_CYCLE);
            be.setChanged();
            if (be.storedMateria == 0 && state.hasProperty(VitaeCoreBlock.LIT)) {
                serverLevel.setBlock(pos, serverLevel.getBlockState(pos).setValue(VitaeCoreBlock.LIT, false), 3);
                serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 0.65F, 0.75F);
            }
        }
    }

    private void projectSanctuaryAura(ServerLevel level, BlockPos pos, boolean mendCycle) {
        AABB box = new AABB(pos).inflate(SANCTUARY_RADIUS);
        double maxDistSq = SANCTUARY_RADIUS * SANCTUARY_RADIUS;
        List<LivingEntity> allies = level.getEntitiesOfClass(
                LivingEntity.class,
                box,
                e -> e.isAlive()
                        && !e.isSpectator()
                        && (e instanceof Player || e instanceof Animal)
                        && e.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= maxDistSq
        );
        boolean sunlitCore = level.isBrightOutside() && level.canSeeSky(pos.above());
        for (LivingEntity ally : allies) {
            SunGraceMobEffect.purgeToxins(ally);
            ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0, true, false, true));
            if (mendCycle && (sunlitCore || (level.isBrightOutside() && level.canSeeSky(ally.blockPosition().above())))) {
                for (EquipmentSlot slot : ARMOR_SLOTS) {
                    ItemStack armor = ally.getItemBySlot(slot);
                    if (!armor.isEmpty() && armor.isDamaged()) {
                        armor.setDamageValue(Math.max(0, armor.getDamageValue() - 1));
                    }
                }
            }
        }
        level.sendParticles(ParticleTypes.END_ROD,
                pos.getX() + 0.5D, pos.getY() + 0.58D, pos.getZ() + 0.5D,
                4, 0.25D, 0.2D, 0.25D, 0.01D);
    }

    public boolean tryInteractWithItem(Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        // Allow recharging a held Sun-Font Thurible directly from an active Vitae Core!
        if (stack.getItem() instanceof SunFontThuribleItem) {
            int thuribleStored = SunFontThuribleItem.getStoredMateria(stack);
            if (this.storedMateria >= 10 && thuribleStored < SunFontThuribleItem.MAX_MATERIA) {
                if (!level.isClientSide()) {
                    int transfer = Math.min(25, Math.min(this.storedMateria, SunFontThuribleItem.MAX_MATERIA - thuribleStored));
                    this.storedMateria -= transfer;
                    SunFontThuribleItem.setStoredMateria(stack, thuribleStored + transfer);
                    this.setChanged();
                    syncLitState(level, pos);
                    level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.85F, 1.35F);
                    player.displayClientMessage(Component.literal("Siphoned +" + transfer + " Vitae Materia into Sun-Font Thurible ("
                            + SunFontThuribleItem.getStoredMateria(stack) + "/" + SunFontThuribleItem.MAX_MATERIA + ").")
                            .withStyle(ChatFormatting.GOLD), true);
                }
                return true;
            }
            return false;
        }

        if (this.storedMateria >= MAX_CAPACITY) {
            if (!level.isClientSide()) {
                displayStatusToPlayer(player);
            }
            return false;
        }

        int addAmount = 0;
        EssenceType incomingType = EssenceType.VITAE;
        Item remainderItem = null;

        if (stack.getItem() instanceof VisFumeAmpouleItem fumeAmp) {
            EssenceType t = VisFumeAmpouleItem.getEssenceType(stack);
            if (isAcceptedMateria(t)) {
                incomingType = t;
                addAmount = Math.max(25, fumeAmp.getCapacity());
                remainderItem = fumeAmp.getBaseItem();
            }
        } else if (stack.getItem() instanceof EssenceAmpouleItem essAmp) {
            EssenceType t = EssenceAmpouleItem.getEssenceType(stack);
            if (isAcceptedMateria(t)) {
                incomingType = t;
                addAmount = essAmp.getTier() == 1 ? 25 : (essAmp.getTier() == 2 ? 50 : 100);
                remainderItem = resolveAmpouleForTier(essAmp.getTier());
            }
        } else if (stack.getItem() instanceof EssenceItem essItem) {
            EssenceType t = EssenceItem.getEssenceType(stack);
            if (isAcceptedMateria(t)) {
                incomingType = t;
                addAmount = essItem.getTier() <= 0 ? 15 : (essItem.getTier() == 1 ? 25 : (essItem.getTier() == 2 ? 50 : 90));
            }
        } else if (stack.getItem() instanceof SolarPollenAmpouleItem) {
            incomingType = EssenceType.VITAE;
            addAmount = 60;
            remainderItem = resolveAmpouleForTier(2);
        } else if (stack.getItem() instanceof GoldenPollenAmpouleItem) {
            incomingType = EssenceType.VITAE;
            addAmount = 30;
            remainderItem = resolveAmpouleForTier(1);
        }

        if (addAmount <= 0) {
            return false;
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            this.materiaType = incomingType;
            this.storedMateria = Math.min(MAX_CAPACITY, this.storedMateria + addAmount);
            this.setChanged();
            syncLitState(serverLevel, pos);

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

            serverLevel.sendParticles(VITAE_GOLD_DUST,
                    pos.getX() + 0.5D, pos.getY() + 0.65D, pos.getZ() + 0.5D,
                    14, 0.3D, 0.25D, 0.3D, 0.03D);
            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_CLUSTER_PLACE, SoundSource.BLOCKS, 0.85F, 1.25F);
            displayStatusToPlayer(player);
        }
        return true;
    }

    public static Item resolveAmpouleForTier(int tier) {
        if (tier <= 1) {
            return ModItems.SMALL_AMPOULE.isBound()
                    ? ModItems.SMALL_AMPOULE.get()
                    : BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "small_ampoule")).orElse(null);
        } else if (tier == 2) {
            return ModItems.MEDIUM_AMPOULE.isBound()
                    ? ModItems.MEDIUM_AMPOULE.get()
                    : BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "medium_ampoule")).orElse(null);
        }
        return BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "large_ampoule")).orElse(null);
    }

    private void syncLitState(Level level, BlockPos pos) {
        BlockState cur = level.getBlockState(pos);
        boolean lit = this.storedMateria > 0;
        if (cur.hasProperty(VitaeCoreBlock.LIT) && cur.getValue(VitaeCoreBlock.LIT) != lit) {
            level.setBlock(pos, cur.setValue(VitaeCoreBlock.LIT, lit), 3);
        }
    }

    public void displayStatusToPlayer(Player player) {
        if (this.storedMateria > 0) {
            player.displayClientMessage(Component.literal("Vitae Core: " + this.storedMateria + " / " + MAX_CAPACITY
                    + " " + this.materiaType.getDisplayName() + " Materia [Active Sanctuary]")
                    .withStyle(ChatFormatting.GOLD), true);
        } else {
            player.displayClientMessage(Component.literal("Vitae Core: 0 / " + MAX_CAPACITY
                    + " Materia [Dormant — Supply Vitae or Overgrowth Materia via Pipes or Ampoules]")
                    .withStyle(ChatFormatting.GRAY), true);
        }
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
                : new MateriaFumusStack(this.materiaType, this.storedMateria);
    }

    @Override
    public @NotNull MateriaLiquidaStack getLiquidInTank() {
        return this.storedMateria <= 0
                ? MateriaLiquidaStack.EMPTY
                : new MateriaLiquidaStack(this.materiaType, this.storedMateria);
    }

    @Override
    public int fill(MateriaStack resource, boolean simulate) {
        if (resource == null || resource.isEmpty() || !isAcceptedMateria(resource.getType())) {
            return 0;
        }
        int space = MAX_CAPACITY - this.storedMateria;
        int accepted = Math.min(space, resource.getAmount());
        if (accepted > 0 && !simulate) {
            this.materiaType = resource.getType();
            this.storedMateria += accepted;
            this.setChanged();
            if (this.level != null && !this.level.isClientSide()) {
                syncLitState(this.level, this.worldPosition);
            }
        }
        return accepted;
    }

    @Override
    public int fill(MateriaLiquidaStack resource, boolean simulate) {
        return fill((MateriaStack) resource, simulate);
    }

    @Override
    public @NotNull MateriaStack drain(int maxDrain, boolean simulate) {
        return MateriaFumusStack.EMPTY; // Sanctuary sink consumes Materia internally; does not back-drain into pipes
    }

    @Override
    public @NotNull MateriaLiquidaStack drainLiquid(int maxDrain, boolean simulate) {
        return MateriaLiquidaStack.EMPTY;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("StoredMateria", Codec.INT, this.storedMateria);
        output.store("MateriaType", Codec.STRING, this.materiaType.name());
        output.store("BurnTickCounter", Codec.INT, this.burnTickCounter);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        int defaultCharge = (this.getBlockState().hasProperty(VitaeCoreBlock.LIT) && this.getBlockState().getValue(VitaeCoreBlock.LIT))
                ? MAX_CAPACITY : 0;
        this.storedMateria = Math.max(0, Math.min(MAX_CAPACITY, input.read("StoredMateria", Codec.INT).orElse(defaultCharge)));
        String typeStr = input.read("MateriaType", Codec.STRING).orElse("VITAE");
        try {
            EssenceType parsed = EssenceType.valueOf(typeStr.toUpperCase());
            this.materiaType = isAcceptedMateria(parsed) ? parsed : EssenceType.VITAE;
        } catch (IllegalArgumentException ignored) {
            this.materiaType = EssenceType.VITAE;
        }
        this.burnTickCounter = input.read("BurnTickCounter", Codec.INT).orElse(0);
    }
}
