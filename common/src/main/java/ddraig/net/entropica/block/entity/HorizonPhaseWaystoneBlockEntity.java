package ddraig.net.entropica.block.entity;

import ddraig.net.entropica.registry.ModBlockEntities;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * BlockEntity backing {@code entropica:horizon_phase_waystone} (Model B — {@code Open-Crown Sanctuary Pedestal}).
 * <ul>
 *   <li>Automatically forms an up-to-{@code 4}-Waystone Phase Network ({@code this} + up to {@code 3}
 *       activated partner Waystones within {@code 144} blocks in 3D), sorting nodes from highest {@code Y}
 *       to lowest {@code Y} across sky observatories, sub-pool vaults, and deep sealed abysses!</li>
 *   <li><b>Gated Deeper Dungeon Progression</b>: Dungeon Waystones saved with {@code Activated = 0} start
 *       dormant and cannot be targeted until physically reached and right-clicked to activate. Activating
 *       a Waystone marked {@code UnlocksDeepAbyss = 1} (at the end of Layout #1) also unseals any nearby
 *       {@code DeepAbyssEntry = 1} Waystone deep underground so players can blink into the sealed Layout #2!</li>
 *   <li><b>Sneak + Right-Click</b>: Cycles through active partner destinations ({@code [1/N]}) and previews
 *       relative distance &amp; vertical offset on the action bar.</li>
 *   <li><b>Right-Click</b>: Activates a dormant Waystone, or blinks the player (+ leashed friendly mobs
 *       within {@code 10} blocks) to the selected active partner Waystone!</li>
 * </ul>
 */
public class HorizonPhaseWaystoneBlockEntity extends BlockEntity {

    public static final int MAX_PARTNERS = 3; // this + 3 partners = up to 4 Waystones linked together!
    public static final double MAX_NETWORK_RANGE = 144.0D;
    public static final double MAX_NETWORK_RANGE_SQ = MAX_NETWORK_RANGE * MAX_NETWORK_RANGE;
    private static final int CHUNK_SWEEP_RADIUS = 5;

    private static final Map<ResourceKey<Level>, Set<BlockPos>> ACTIVE_WAYSTONES = new ConcurrentHashMap<>();

    private static final Comparator<BlockPos> NETWORK_ORDER = Comparator
            .<BlockPos>comparingInt(BlockPos::getY).reversed()
            .thenComparingInt(BlockPos::getX)
            .thenComparingInt(BlockPos::getZ);

    private final List<BlockPos> linkedPartners = new ArrayList<>();
    private int dormantPartnerCount = 0;
    private int selectedTargetIndex = 0;
    private int spinBoostTicks = 0;

    private boolean activated = true;
    private boolean unlocksDeepAbyss = false;
    private boolean deepAbyssEntry = false;

    public HorizonPhaseWaystoneBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HORIZON_PHASE_WAYSTONE_BE.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, HorizonPhaseWaystoneBlockEntity be) {
        if (be.spinBoostTicks > 0) {
            be.spinBoostTicks--;
        }
        if (level.isClientSide()) {
            if (be.activated && level.getGameTime() % 6L == 0L && be.getLinkedPartnerCount() > 0) {
                double angle = (level.getGameTime() * 0.14D) + (pos.asLong() & 7L);
                double rx = Math.cos(angle) * 0.36D;
                double rz = Math.sin(angle) * 0.36D;
                level.addParticle(ParticleTypes.PORTAL,
                        pos.getX() + 0.5D + rx, pos.getY() + 1.08D, pos.getZ() + 0.5D + rz,
                        0.0D, 0.02D, 0.0D);
            }
            return;
        }

        registerKnown(level, pos);
        if ((level.getGameTime() + (pos.asLong() & 31L)) % 40L == 0L) {
            be.refreshNetwork((ServerLevel) level);
        }
    }

    @Override
    public void setRemoved() {
        if (this.level != null && !this.level.isClientSide()) {
            Set<BlockPos> set = ACTIVE_WAYSTONES.get(this.level.dimension());
            if (set != null) {
                set.remove(this.worldPosition);
            }
        }
        super.setRemoved();
    }

    private static void registerKnown(Level level, BlockPos pos) {
        ACTIVE_WAYSTONES
                .computeIfAbsent(level.dimension(), k -> ConcurrentHashMap.newKeySet())
                .add(pos.immutable());
    }

    public void onPlayerPlaced(ServerLevel level) {
        this.activated = true;
        this.unlocksDeepAbyss = false;
        this.deepAbyssEntry = false;
        registerKnown(level, this.worldPosition);
        refreshNetwork(level);
        refreshNearbyPartners(level);
        markUpdated();
    }

    private void discoverWaystonesInLoadedChunks(ServerLevel level, Set<BlockPos> known) {
        int centerChunkX = SectionPos.blockToSectionCoord(this.worldPosition.getX());
        int centerChunkZ = SectionPos.blockToSectionCoord(this.worldPosition.getZ());
        boolean hasBlockRef = ModBlocks.HORIZON_PHASE_WAYSTONE.isBound();
        Block waystoneBlock = hasBlockRef ? ModBlocks.HORIZON_PHASE_WAYSTONE.get() : null;

        for (int cx = centerChunkX - CHUNK_SWEEP_RADIUS; cx <= centerChunkX + CHUNK_SWEEP_RADIUS; cx++) {
            for (int cz = centerChunkZ - CHUNK_SWEEP_RADIUS; cz <= centerChunkZ + CHUNK_SWEEP_RADIUS; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                LevelChunk chunk = level.getChunk(cx, cz);
                for (Map.Entry<BlockPos, BlockEntity> entry : chunk.getBlockEntities().entrySet()) {
                    if (entry.getValue() instanceof HorizonPhaseWaystoneBlockEntity) {
                        known.add(entry.getKey().immutable());
                    }
                }
                if (waystoneBlock == null) {
                    continue;
                }
                LevelChunkSection[] sections = chunk.getSections();
                for (int secIdx = 0; secIdx < sections.length; secIdx++) {
                    LevelChunkSection section = sections[secIdx];
                    if (section == null || section.hasOnlyAir() || !section.maybeHas(s -> s.is(waystoneBlock))) {
                        continue;
                    }
                    int baseX = cx << 4;
                    int baseY = level.getSectionYFromSectionIndex(secIdx) << 4;
                    int baseZ = cz << 4;
                    for (int ly = 0; ly < 16; ly++) {
                        for (int lz = 0; lz < 16; lz++) {
                            for (int lx = 0; lx < 16; lx++) {
                                if (section.getBlockState(lx, ly, lz).is(waystoneBlock)) {
                                    BlockPos found = new BlockPos(baseX + lx, baseY + ly, baseZ + lz);
                                    known.add(found);
                                    // Promote pending worldgen BlockEntity so its NBT flags (Activated/DeepAbyssEntry) are loaded!
                                    level.getBlockEntity(found);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public void refreshNetwork(ServerLevel level) {
        registerKnown(level, this.worldPosition);
        Set<BlockPos> known = ACTIVE_WAYSTONES.computeIfAbsent(level.dimension(), k -> ConcurrentHashMap.newKeySet());
        discoverWaystonesInLoadedChunks(level, known);

        if (!this.activated) {
            if (!this.linkedPartners.isEmpty() || this.dormantPartnerCount != 0) {
                this.linkedPartners.clear();
                this.dormantPartnerCount = 0;
                this.selectedTargetIndex = 0;
                markUpdated();
            }
            return;
        }

        List<BlockPos> allInRange = new ArrayList<>();
        for (BlockPos candidate : new ArrayList<>(known)) {
            if (candidate.equals(this.worldPosition)) {
                continue;
            }
            double distSq = candidate.distSqr(this.worldPosition);
            if (distSq > MAX_NETWORK_RANGE_SQ) {
                continue;
            }
            int chX = SectionPos.blockToSectionCoord(candidate.getX());
            int chZ = SectionPos.blockToSectionCoord(candidate.getZ());
            if (!level.hasChunk(chX, chZ)) {
                continue;
            }
            BlockState st = level.getBlockState(candidate);
            if (ModBlocks.HORIZON_PHASE_WAYSTONE.isBound() && !st.is(ModBlocks.HORIZON_PHASE_WAYSTONE.get())) {
                known.remove(candidate);
                continue;
            }
            allInRange.add(candidate);
        }

        // Consider the closest 3 Waystones in this local cluster (up to 4 Waystones total),
        // gating any partner whose `activated` flag is still false!
        allInRange.sort(Comparator.comparingDouble((BlockPos p) -> p.distSqr(this.worldPosition)).thenComparing(NETWORK_ORDER));
        List<BlockPos> cluster = allInRange.subList(0, Math.min(MAX_PARTNERS, allInRange.size()));

        List<BlockPos> activeBest = new ArrayList<>();
        int dormantCount = 0;
        for (BlockPos p : cluster) {
            BlockEntity be = level.getBlockEntity(p);
            if (be instanceof HorizonPhaseWaystoneBlockEntity otherWaystone) {
                if (otherWaystone.isActivated()) {
                    activeBest.add(p.immutable());
                } else {
                    dormantCount++;
                }
            }
        }
        activeBest.sort(NETWORK_ORDER);

        if (!activeBest.equals(this.linkedPartners) || dormantCount != this.dormantPartnerCount) {
            this.linkedPartners.clear();
            this.linkedPartners.addAll(activeBest);
            this.dormantPartnerCount = dormantCount;
            if (this.selectedTargetIndex >= this.linkedPartners.size()) {
                this.selectedTargetIndex = 0;
            }
            markUpdated();
        }
    }

    public int awakenDeepAbyssPartners(ServerLevel level) {
        Set<BlockPos> known = ACTIVE_WAYSTONES.computeIfAbsent(level.dimension(), k -> ConcurrentHashMap.newKeySet());
        discoverWaystonesInLoadedChunks(level, known);

        int awakened = 0;
        for (BlockPos candidate : new ArrayList<>(known)) {
            if (candidate.equals(this.worldPosition) || candidate.distSqr(this.worldPosition) > MAX_NETWORK_RANGE_SQ) {
                continue;
            }
            int chX = SectionPos.blockToSectionCoord(candidate.getX());
            int chZ = SectionPos.blockToSectionCoord(candidate.getZ());
            if (!level.hasChunk(chX, chZ)) {
                continue;
            }
            if (level.getBlockEntity(candidate) instanceof HorizonPhaseWaystoneBlockEntity other
                    && other.isDeepAbyssEntry()
                    && !other.isActivated()) {
                other.setActivated(true);
                other.triggerSpinBurst(65);
                other.refreshNetwork(level);
                awakened++;
            }
        }
        refreshNearbyPartners(level);
        return awakened;
    }

    private void refreshNearbyPartners(ServerLevel level) {
        Set<BlockPos> known = ACTIVE_WAYSTONES.get(level.dimension());
        if (known == null) {
            return;
        }
        for (BlockPos candidate : new ArrayList<>(known)) {
            if (candidate.equals(this.worldPosition) || candidate.distSqr(this.worldPosition) > MAX_NETWORK_RANGE_SQ) {
                continue;
            }
            int chX = SectionPos.blockToSectionCoord(candidate.getX());
            int chZ = SectionPos.blockToSectionCoord(candidate.getZ());
            if (level.hasChunk(chX, chZ) && level.getBlockEntity(candidate) instanceof HorizonPhaseWaystoneBlockEntity other) {
                other.refreshNetwork(level);
            }
        }
    }

    public void handlePlayerUse(Level level, BlockPos pos, Player player) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        // 1. Reaching & Activating a Dormant Deeper Dungeon Waystone!
        if (!this.activated) {
            this.activated = true;
            this.triggerSpinBurst(75);
            int unsealedAbyss = this.unlocksDeepAbyss ? awakenDeepAbyssPartners(serverLevel) : 0;
            refreshNetwork(serverLevel);
            refreshNearbyPartners(serverLevel);

            serverLevel.sendParticles(ParticleTypes.END_ROD,
                    pos.getX() + 0.5D, pos.getY() + 1.15D, pos.getZ() + 0.5D,
                    28, 0.35D, 0.45D, 0.35D, 0.08D);
            serverLevel.sendParticles(ParticleTypes.PORTAL,
                    pos.getX() + 0.5D, pos.getY() + 1.15D, pos.getZ() + 0.5D,
                    36, 0.42D, 0.55D, 0.42D, 0.22D);
            serverLevel.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.9F, 1.25F);
            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.2F);

            if (unsealedAbyss > 0) {
                player.displayClientMessage(
                        Component.literal("Waystone Activated! Deep Crimson Abyss Unsealed Below — Sneak+Use to Target, Right-Click to Blink!")
                                .withStyle(ChatFormatting.LIGHT_PURPLE),
                        true
                );
            } else {
                player.displayClientMessage(
                        Component.literal(String.format("Waystone Activated! Linked into %d-Node Phase Network (Right-Click to Blink)!",
                                this.linkedPartners.size() + 1))
                                .withStyle(ChatFormatting.AQUA),
                        true
                );
            }
            markUpdated();
            return;
        }

        refreshNetwork(serverLevel);

        if (this.linkedPartners.isEmpty()) {
            this.triggerSpinBurst(30);
            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 0.75F, 0.85F);
            if (this.dormantPartnerCount > 0) {
                player.displayClientMessage(
                        Component.literal(String.format("Horizon Waystone Active — %d Deeper Waystone%s Sealed Below! Reach & Activate Them First.",
                                this.dormantPartnerCount, this.dormantPartnerCount == 1 ? "" : "s"))
                                .withStyle(ChatFormatting.GOLD),
                        true
                );
            } else {
                player.displayClientMessage(
                        Component.literal("Horizon Waystone [1/4]: Place up to 3 more Waystones within 144m to link a Phase Network!")
                                .withStyle(ChatFormatting.LIGHT_PURPLE),
                        true
                );
            }
            return;
        }

        if (this.selectedTargetIndex < 0 || this.selectedTargetIndex >= this.linkedPartners.size()) {
            this.selectedTargetIndex = 0;
        }

        if (player.isShiftKeyDown()) {
            this.selectedTargetIndex = (this.selectedTargetIndex + 1) % this.linkedPartners.size();
            this.triggerSpinBurst(24);
            BlockPos target = this.linkedPartners.get(this.selectedTargetIndex);
            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.9F, 1.15F + this.selectedTargetIndex * 0.15F);
            player.displayClientMessage(
                    formatTargetStatus(pos, target, this.selectedTargetIndex, this.linkedPartners.size(), this.dormantPartnerCount),
                    true
            );
            markUpdated();
            return;
        }

        BlockPos destWaystone = this.linkedPartners.get(this.selectedTargetIndex);
        BlockPos landing = findSafeLandingNear(serverLevel, destWaystone);

        // Gather leashed friendly mobs within 10 blocks so livestock blink right along with the shepherd!
        List<Mob> leashedMobs = serverLevel.getEntitiesOfClass(
                Mob.class,
                new AABB(pos).inflate(10.0D),
                mob -> mob.isAlive() && mob instanceof Leashable leashable && leashable.getLeashHolder() == player
        );

        // Departure VFX & sound
        serverLevel.sendParticles(ParticleTypes.PORTAL,
                player.getX(), player.getY() + 0.9D, player.getZ(),
                28, 0.35D, 0.55D, 0.35D, 0.18D);
        serverLevel.sendParticles(ParticleTypes.END_ROD,
                pos.getX() + 0.5D, pos.getY() + 1.12D, pos.getZ() + 0.5D,
                14, 0.25D, 0.25D, 0.25D, 0.05D);
        serverLevel.playSound(null, pos, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.9F, 1.1F);

        double destX = landing.getX() + 0.5D;
        double destY = landing.getY();
        double destZ = landing.getZ() + 0.5D;
        player.teleportTo(destX, destY, destZ);
        player.resetFallDistance();
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 50, 0, true, false, false));

        for (Mob mob : leashedMobs) {
            mob.teleportTo(destX, destY, destZ);
            mob.resetFallDistance();
        }

        // Arrival VFX, sound & partner spin boost
        serverLevel.sendParticles(ParticleTypes.PORTAL,
                destX, destY + 0.9D, destZ,
                32, 0.38D, 0.58D, 0.38D, 0.18D);
        serverLevel.sendParticles(ParticleTypes.END_ROD,
                destWaystone.getX() + 0.5D, destWaystone.getY() + 1.12D, destWaystone.getZ() + 0.5D,
                18, 0.28D, 0.28D, 0.28D, 0.06D);
        serverLevel.playSound(null, destWaystone, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.95F, 1.22F);
        serverLevel.playSound(null, destWaystone, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 0.85F, 1.3F);

        this.triggerSpinBurst(55);
        if (serverLevel.getBlockEntity(destWaystone) instanceof HorizonPhaseWaystoneBlockEntity partnerBe) {
            partnerBe.triggerSpinBurst(55);
        }

        player.displayClientMessage(
                Component.literal(String.format("Phase-Blinked -> Network Waystone [%d/%d] (Sneak+Use to cycle targets)",
                        this.selectedTargetIndex + 1, this.linkedPartners.size()))
                        .withStyle(ChatFormatting.AQUA),
                true
        );
        markUpdated();
    }

    private static Component formatTargetStatus(BlockPos origin, BlockPos target, int idx, int partnerCount, int dormantCount) {
        int dy = target.getY() - origin.getY();
        int dist = (int) Math.round(Math.sqrt(origin.distSqr(target)));
        String vert = dy > 2 ? ("+" + dy + "m Above") : (dy < -2 ? (dy + "m Below") : "Level");
        String sealedNote = dormantCount > 0 ? String.format(" [+%d Sealed Deeper]", dormantCount) : "";
        return Component.literal(String.format("Waystone Target [%d/%d] (%d Active): %dm (%s)%s",
                idx + 1, partnerCount, partnerCount + 1, dist, vert, sealedNote))
                .withStyle(ChatFormatting.GREEN);
    }

    private static BlockPos findSafeLandingNear(ServerLevel level, BlockPos waystonePos) {
        BlockPos[] offsets = new BlockPos[]{
                waystonePos.north(), waystonePos.south(), waystonePos.east(), waystonePos.west(),
                waystonePos.offset(1, 0, 1), waystonePos.offset(-1, 0, 1),
                waystonePos.offset(1, 0, -1), waystonePos.offset(-1, 0, -1),
                waystonePos.above()
        };
        for (BlockPos cand : offsets) {
            if (isSafeStandPos(level, cand)) {
                return cand;
            }
            if (isSafeStandPos(level, cand.above())) {
                return cand.above();
            }
            if (isSafeStandPos(level, cand.below())) {
                return cand.below();
            }
        }
        return waystonePos.above();
    }

    private static boolean isSafeStandPos(ServerLevel level, BlockPos feetPos) {
        BlockState feet = level.getBlockState(feetPos);
        BlockState head = level.getBlockState(feetPos.above());
        BlockState floor = level.getBlockState(feetPos.below());
        return !feet.blocksMotion() && !head.blocksMotion() && (!floor.isAir() && floor.getFluidState().isEmpty());
    }

    public void triggerSpinBurst(int ticks) {
        this.spinBoostTicks = Math.max(this.spinBoostTicks, ticks);
        markUpdated();
    }

    public boolean isActivated() {
        return this.activated;
    }

    public void setActivated(boolean activated) {
        this.activated = activated;
        markUpdated();
    }

    public boolean isUnlocksDeepAbyss() {
        return this.unlocksDeepAbyss;
    }

    public void setUnlocksDeepAbyss(boolean unlocksDeepAbyss) {
        this.unlocksDeepAbyss = unlocksDeepAbyss;
        markUpdated();
    }

    public boolean isDeepAbyssEntry() {
        return this.deepAbyssEntry;
    }

    public void setDeepAbyssEntry(boolean deepAbyssEntry) {
        this.deepAbyssEntry = deepAbyssEntry;
        markUpdated();
    }

    public int getLinkedPartnerCount() {
        return this.linkedPartners.size();
    }

    public int getDormantPartnerCount() {
        return this.dormantPartnerCount;
    }

    public int getSelectedTargetIndex() {
        return this.selectedTargetIndex;
    }

    public int getSpinBoostTicks() {
        return this.spinBoostTicks;
    }

    public void markUpdated() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("Activated", this.activated ? 1 : 0);
        output.putInt("UnlocksDeepAbyss", this.unlocksDeepAbyss ? 1 : 0);
        output.putInt("DeepAbyssEntry", this.deepAbyssEntry ? 1 : 0);
        output.putInt("DormantPartnerCount", this.dormantPartnerCount);
        output.putInt("SelectedTargetIndex", this.selectedTargetIndex);
        output.putInt("SpinBoostTicks", this.spinBoostTicks);
        if (!this.linkedPartners.isEmpty()) {
            output.store("LinkedPartners", BlockPos.CODEC.listOf(), this.linkedPartners);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.activated = input.getIntOr("Activated", 1) != 0;
        this.unlocksDeepAbyss = input.getIntOr("UnlocksDeepAbyss", 0) != 0;
        this.deepAbyssEntry = input.getIntOr("DeepAbyssEntry", 0) != 0;
        this.dormantPartnerCount = Math.max(0, input.getIntOr("DormantPartnerCount", 0));
        this.selectedTargetIndex = Math.max(0, input.getIntOr("SelectedTargetIndex", 0));
        this.spinBoostTicks = Math.max(0, input.getIntOr("SpinBoostTicks", 0));
        this.linkedPartners.clear();
        input.read("LinkedPartners", BlockPos.CODEC.listOf()).ifPresent(list -> {
            for (BlockPos p : list) {
                if (this.linkedPartners.size() < MAX_PARTNERS) {
                    this.linkedPartners.add(p.immutable());
                }
            }
        });
        if (this.selectedTargetIndex >= this.linkedPartners.size()) {
            this.selectedTargetIndex = 0;
        }
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
