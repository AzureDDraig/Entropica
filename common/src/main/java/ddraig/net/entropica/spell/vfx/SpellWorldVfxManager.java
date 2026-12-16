package ddraig.net.entropica.spell.vfx;

import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.network.SpellVfxEventPayload;
import ddraig.net.entropica.spell.engine.SpellLingeringZoneManager;
import dev.architectury.networking.NetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Environment-safe manager for active 3D world-space spell VFX events.
 * Server methods broadcast compact {@link SpellVfxEventPayload} packets to nearby players;
 * client methods maintain active timed 3D spell meshes rendered by {@code SpellWorldVfxRenderer}.
 */
public final class SpellWorldVfxManager {

    private static final int MAX_CLIENT_VFX_EVENTS = 1536;
    private static final double BROADCAST_RANGE_SQ = 160.0D * 160.0D;

    public static final class ActiveVfxInstance {
        public final byte vfxType;
        public Vec3 start;
        public Vec3 endOrDir;
        public int primaryRgb;
        public int accentRgb;
        public final EssenceType essence;
        @Nullable
        public EssenceType secondaryEssence;
        public float radiusOrScale;
        public int maxTicks;
        public int tier;
        public final int casterEntityId;
        public byte vfxFlags;
        public final int seed;
        public int ageTicks;

        public boolean newlyQueued = true;
        public Vec3 prevStart;
        public Vec3 prevEndOrDir;
        public int streamLerpAgeStart = -1;
        public int streamLerpTicks = 0;
        public boolean mergedContinuousStream = false;
        public int initialSpawnAgeTicks = 0;
        long lastMergedClientTick = 0L;

        public ActiveVfxInstance(SpellVfxEventPayload payload, int seed) {
            this.vfxType = payload.vfxType();
            this.start = new Vec3(payload.sx(), payload.sy(), payload.sz());
            this.endOrDir = new Vec3(payload.ex(), payload.ey(), payload.ez());
            this.primaryRgb = payload.primaryRgb();
            this.accentRgb = payload.accentRgb();
            this.essence = SpellParticleHelper.fromOrdinal(payload.essenceOrdinal());
            this.secondaryEssence = inferSecondaryEssence(this.essence, this.accentRgb);
            this.radiusOrScale = Math.max(0.1F, payload.radiusOrScale());
            this.maxTicks = Math.max(2, payload.durationTicks());
            this.tier = Math.clamp(payload.tier(), 1, 10);
            this.casterEntityId = payload.casterEntityId();
            this.vfxFlags = payload.vfxFlags();
            this.seed = seed;
            this.ageTicks = 0;
            this.prevStart = this.start;
            this.prevEndOrDir = this.endOrDir;
            this.mergedContinuousStream =
                    (this.vfxType == SpellVfxEventPayload.VFX_BEAM && this.maxTicks <= 10)
                            || (this.vfxType == SpellVfxEventPayload.VFX_VORTEX_CONE && this.maxTicks <= 12);
            this.lastMergedClientTick = clientVfxTicks;
        }

        public boolean hasFirstPersonLowOpacityFlag() {
            return (this.vfxFlags & SpellVfxEventPayload.FLAG_FIRST_PERSON_LOW_OPACITY) != 0;
        }

        public Vec3 getSmoothStart(float partialTick) {
            if (this.streamLerpTicks <= 0 || this.prevStart == null || this.streamLerpAgeStart < 0) {
                return this.start;
            }
            float t = Mth.clamp(((this.ageTicks + partialTick) - this.streamLerpAgeStart) / (float) this.streamLerpTicks, 0.0F, 1.0F);
            return this.prevStart.lerp(this.start, t);
        }

        public Vec3 getSmoothEndOrDir(float partialTick) {
            if (this.streamLerpTicks <= 0 || this.prevEndOrDir == null || this.streamLerpAgeStart < 0) {
                return this.endOrDir;
            }
            float t = Mth.clamp(((this.ageTicks + partialTick) - this.streamLerpAgeStart) / (float) this.streamLerpTicks, 0.0F, 1.0F);
            Vec3 lerped = this.prevEndOrDir.lerp(this.endOrDir, t);
            if (this.vfxType == SpellVfxEventPayload.VFX_VORTEX_CONE
                    || this.vfxType == SpellVfxEventPayload.VFX_CAST_CIRCLE) {
                double len = lerped.length();
                return len > 1.0E-4D ? lerped.scale(1.0D / len) : this.endOrDir;
            }
            return lerped;
        }

        public float computeContinuousStreamEnvelope(float partialTick, float defaultFadeInEnd, float defaultFadeOutStart) {
            float alive = this.ageTicks + partialTick;
            if (this.mergedContinuousStream) {
                float rem = this.maxTicks - alive;
                float fadeIn = Mth.clamp(alive / 2.5F, 0.0F, 1.0F);
                float fadeOut = Mth.clamp(rem / 3.0F, 0.0F, 1.0F);
                return fadeIn * fadeOut;
            }
            float progress = Mth.clamp(alive / (float) Math.max(1, this.maxTicks), 0.0F, 1.0F);
            if (progress < defaultFadeInEnd && defaultFadeInEnd > 0.001F) {
                return Mth.clamp(progress / defaultFadeInEnd, 0.0F, 1.0F);
            }
            if (progress > defaultFadeOutStart && defaultFadeOutStart < 0.999F) {
                return Mth.clamp(1.0F - (progress - defaultFadeOutStart) / (1.0F - defaultFadeOutStart), 0.0F, 1.0F);
            }
            return 1.0F;
        }
    }

    private static final List<ActiveVfxInstance> CLIENT_EVENTS = new ArrayList<>();
    private static int nextSeed = 1;
    private static volatile long clientVfxTicks = 0L;

    private SpellWorldVfxManager() {
    }

    // =========================================================================
    // CLIENT STORAGE & TICKING
    // =========================================================================

    public static long getClientVfxTicks() {
        return clientVfxTicks;
    }

    static boolean isClientPaused() {
        try {
            return ClientPauseProbe.isPaused();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static final class ClientPauseProbe {
        static boolean isPaused() {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            return mc != null && mc.isPaused();
        }
    }

    public static boolean isFootCircle(Vec3 dir) {
        return dir != null && Math.abs(dir.y) > 0.96D && dir.horizontalDistanceSqr() < 0.01D;
    }

    @Nullable
    private static EssenceType inferSecondaryEssence(EssenceType primary, int accentRgb) {
        if (primary == null || primary.isDynamic()) {
            return null;
        }
        if (accentRgb == SpellParticleHelper.resolveVibrantAccentRgb(primary)) {
            return null;
        }
        for (EssenceType candidate : EssenceType.values()) {
            if (candidate != primary && candidate != EssenceType.REGULAR && !candidate.isDynamic()) {
                if (SpellParticleHelper.resolveVibrantPrimaryRgb(candidate, 12.0D) == accentRgb) {
                    return candidate;
                }
            }
        }
        return null;
    }

    private static double computeRayDirectionDot(Vec3 s0, Vec3 e0, Vec3 s1, Vec3 e1) {
        Vec3 d0 = e0.subtract(s0);
        Vec3 d1 = e1.subtract(s1);
        double l0 = d0.length();
        double l1 = d1.length();
        if (l0 <= 1.0E-4D || l1 <= 1.0E-4D) {
            return 1.0D;
        }
        return d0.dot(d1) / (l0 * l1);
    }

    public static synchronized void enqueueClientEvent(SpellVfxEventPayload payload) {
        ActiveVfxInstance incoming = new ActiveVfxInstance(payload, nextSeed);
        if (tryMergeIncomingClientEvent(incoming)) {
            return;
        }
        nextSeed++;
        if (CLIENT_EVENTS.size() >= MAX_CLIENT_VFX_EVENTS) {
            CLIENT_EVENTS.removeFirst();
        }
        CLIENT_EVENTS.add(incoming);
    }

    private static boolean tryMergeIncomingClientEvent(ActiveVfxInstance incoming) {
        switch (incoming.vfxType) {
            case SpellVfxEventPayload.VFX_SKYFALL_PILLAR -> {
                for (ActiveVfxInstance existing : CLIENT_EVENTS) {
                    if (existing.vfxType != SpellVfxEventPayload.VFX_SKYFALL_PILLAR
                            || existing.essence != incoming.essence) {
                        continue;
                    }
                    double dx = existing.start.x - incoming.start.x;
                    double dz = existing.start.z - incoming.start.z;
                    if (dx * dx + dz * dz <= 2.25D) {
                        existing.maxTicks = Math.max(existing.maxTicks, existing.ageTicks + incoming.maxTicks);
                        existing.radiusOrScale = Math.max(existing.radiusOrScale, incoming.radiusOrScale);
                        existing.tier = Math.max(existing.tier, incoming.tier);
                        int defaultAccent = !existing.essence.isDynamic()
                                ? SpellParticleHelper.resolveVibrantAccentRgb(existing.essence)
                                : existing.accentRgb;
                        if ((existing.secondaryEssence == null
                                || existing.secondaryEssence == existing.essence
                                || existing.accentRgb == defaultAccent)
                                && ((incoming.secondaryEssence != null && incoming.secondaryEssence != incoming.essence)
                                || (!existing.essence.isDynamic() && incoming.accentRgb != defaultAccent))) {
                            existing.secondaryEssence = incoming.secondaryEssence;
                            existing.accentRgb = incoming.accentRgb;
                        }
                        existing.lastMergedClientTick = clientVfxTicks;
                        return true;
                    }
                }
            }
            case SpellVfxEventPayload.VFX_ARCANE_SEAL -> {
                for (ActiveVfxInstance existing : CLIENT_EVENTS) {
                    if (existing.vfxType != SpellVfxEventPayload.VFX_ARCANE_SEAL
                            || existing.essence != incoming.essence) {
                        continue;
                    }
                    if (existing.start.distanceToSqr(incoming.start) <= 0.7225D
                            && Math.abs(existing.radiusOrScale - incoming.radiusOrScale) <= 0.75F) {
                        existing.mergedContinuousStream = true;
                        existing.maxTicks = Math.max(existing.maxTicks, existing.ageTicks + incoming.maxTicks);
                        existing.lastMergedClientTick = clientVfxTicks;
                        return true;
                    }
                }
            }
            case SpellVfxEventPayload.VFX_BEAM -> {
                if (incoming.maxTicks <= 10) {
                    ActiveVfxInstance bestMatch = null;
                    double bestScore = Double.MAX_VALUE;
                    for (ActiveVfxInstance existing : CLIENT_EVENTS) {
                        if (existing.vfxType != SpellVfxEventPayload.VFX_BEAM
                                || existing.essence != incoming.essence) {
                            continue;
                        }
                        if (existing.maxTicks > 16 && !existing.mergedContinuousStream) {
                            continue;
                        }
                        boolean casterMatches = (incoming.casterEntityId > 0 && existing.casterEntityId == incoming.casterEntityId)
                                || (incoming.casterEntityId <= 0 && existing.start.distanceToSqr(incoming.start) <= 2.25D);
                        if (!casterMatches) {
                            continue;
                        }
                        double startDistSq = existing.start.distanceToSqr(incoming.start);
                        double rayDot = computeRayDirectionDot(existing.start, existing.endOrDir, incoming.start, incoming.endOrDir);
                        if (existing.lastMergedClientTick == clientVfxTicks && (startDistSq > 0.25D || rayDot < 0.992D)) {
                            continue;
                        }
                        double score = startDistSq + (1.0D - rayDot) * 16.0D;
                        if (score < bestScore) {
                            bestScore = score;
                            bestMatch = existing;
                        }
                    }
                    if (bestMatch != null) {
                        bestMatch.prevStart = bestMatch.getSmoothStart(0.0F);
                        bestMatch.prevEndOrDir = bestMatch.getSmoothEndOrDir(0.0F);
                        bestMatch.start = incoming.start;
                        bestMatch.endOrDir = incoming.endOrDir;
                        bestMatch.radiusOrScale = incoming.radiusOrScale;
                        bestMatch.primaryRgb = incoming.primaryRgb;
                        bestMatch.accentRgb = incoming.accentRgb;
                        bestMatch.streamLerpAgeStart = bestMatch.ageTicks;
                        bestMatch.streamLerpTicks = 2;
                        bestMatch.mergedContinuousStream = true;
                        bestMatch.maxTicks = bestMatch.ageTicks + Math.max(5, incoming.maxTicks);
                        bestMatch.lastMergedClientTick = clientVfxTicks;
                        return true;
                    }
                }
            }
            case SpellVfxEventPayload.VFX_VORTEX_CONE -> {
                for (ActiveVfxInstance existing : CLIENT_EVENTS) {
                    if (existing.vfxType != SpellVfxEventPayload.VFX_VORTEX_CONE
                            || existing.essence != incoming.essence) {
                        continue;
                    }
                    boolean casterOrOriginMatches = (incoming.casterEntityId > 0 && existing.casterEntityId == incoming.casterEntityId)
                            || (incoming.casterEntityId <= 0 && existing.start.distanceToSqr(incoming.start) <= 2.25D)
                            || (existing.casterEntityId <= 0 && existing.start.distanceToSqr(incoming.start) <= 2.25D);
                    if (!casterOrOriginMatches) {
                        continue;
                    }
                    boolean rapidOrChanneled = incoming.maxTicks <= 12
                            || existing.mergedContinuousStream
                            || existing.ageTicks <= 4
                            || (clientVfxTicks - existing.lastMergedClientTick) <= 4L;
                    if (!rapidOrChanneled) {
                        continue;
                    }
                    existing.prevStart = existing.getSmoothStart(0.0F);
                    existing.prevEndOrDir = existing.getSmoothEndOrDir(0.0F);
                    existing.start = incoming.start;
                    existing.endOrDir = incoming.endOrDir;
                    existing.radiusOrScale = incoming.radiusOrScale;
                    existing.primaryRgb = incoming.primaryRgb;
                    existing.accentRgb = incoming.accentRgb;
                    existing.streamLerpAgeStart = existing.ageTicks;
                    existing.streamLerpTicks = 2;
                    existing.mergedContinuousStream = true;
                    existing.maxTicks = existing.ageTicks + Math.min(12, Math.max(5, incoming.maxTicks));
                    existing.lastMergedClientTick = clientVfxTicks;
                    return true;
                }
            }
            case SpellVfxEventPayload.VFX_CAST_CIRCLE -> {
                if (incoming.casterEntityId > 0) {
                    boolean incomingFoot = isFootCircle(incoming.endOrDir);
                    for (ActiveVfxInstance existing : CLIENT_EVENTS) {
                        if (existing.vfxType != SpellVfxEventPayload.VFX_CAST_CIRCLE
                                || existing.essence != incoming.essence
                                || existing.casterEntityId != incoming.casterEntityId) {
                            continue;
                        }
                        if (isFootCircle(existing.endOrDir) == incomingFoot) {
                            existing.prevStart = existing.getSmoothStart(0.0F);
                            existing.prevEndOrDir = existing.getSmoothEndOrDir(0.0F);
                            existing.start = incoming.start;
                            existing.endOrDir = incoming.endOrDir;
                            existing.radiusOrScale = incoming.radiusOrScale;
                            existing.primaryRgb = incoming.primaryRgb;
                            existing.accentRgb = incoming.accentRgb;
                            existing.vfxFlags = incoming.vfxFlags;
                            existing.streamLerpAgeStart = existing.ageTicks;
                            existing.streamLerpTicks = 2;
                            existing.mergedContinuousStream = true;
                            existing.maxTicks = Math.max(existing.maxTicks, existing.ageTicks + incoming.maxTicks);
                            existing.lastMergedClientTick = clientVfxTicks;
                            return true;
                        }
                    }
                }
            }
            default -> {
            }
        }
        return false;
    }

    public static synchronized void tickClient(boolean hasActiveLevel) {
        SpellWardClientManager.tickClient(hasActiveLevel);
        if (!hasActiveLevel) {
            CLIENT_EVENTS.clear();
            clientVfxTicks = 0L;
            return;
        }
        if (isClientPaused()) {
            return;
        }
        clientVfxTicks++;
        Iterator<ActiveVfxInstance> it = CLIENT_EVENTS.iterator();
        while (it.hasNext()) {
            ActiveVfxInstance inst = it.next();
            if (inst.newlyQueued) {
                inst.newlyQueued = false;
                continue;
            }
            inst.ageTicks++;
            inst.initialSpawnAgeTicks++;
            if (inst.ageTicks >= inst.maxTicks) {
                it.remove();
            }
        }
    }

    public static synchronized List<ActiveVfxInstance> snapshotClientEvents() {
        if (CLIENT_EVENTS.isEmpty()) {
            return List.of();
        }
        for (ActiveVfxInstance inst : CLIENT_EVENTS) {
            if (inst.newlyQueued) {
                inst.newlyQueued = false;
            }
        }
        return new ArrayList<>(CLIENT_EVENTS);
    }

    // =========================================================================
    // SERVER DISPATCH HELPERS
    // =========================================================================

    public static void broadcast(
            ServerLevel level,
            byte vfxType,
            Vec3 start,
            Vec3 endOrDir,
            @Nullable EssenceType primaryMateria,
            @Nullable EssenceType secondaryMateria,
            float radiusOrScale,
            int durationTicks,
            int tier
    ) {
        broadcast(
                level,
                vfxType,
                start,
                endOrDir,
                primaryMateria,
                secondaryMateria,
                radiusOrScale,
                durationTicks,
                tier,
                -1,
                (byte) 0
        );
    }

    public static void broadcast(
            ServerLevel level,
            byte vfxType,
            Vec3 start,
            Vec3 endOrDir,
            @Nullable EssenceType primaryMateria,
            @Nullable EssenceType secondaryMateria,
            float radiusOrScale,
            int durationTicks,
            int tier,
            int casterEntityId,
            byte vfxFlags
    ) {
        EssenceType pMat = primaryMateria != null ? primaryMateria : EssenceType.REGULAR;
        long gameTime = level.getGameTime();
        int pRgb = SpellParticleHelper.resolveVibrantPrimaryRgb(pMat, gameTime);
        int aRgb = SpellParticleHelper.resolveVibrantAccentRgb(pMat, secondaryMateria, gameTime);

        SpellVfxEventPayload payload = new SpellVfxEventPayload(
                vfxType,
                (float) start.x, (float) start.y, (float) start.z,
                (float) endOrDir.x, (float) endOrDir.y, (float) endOrDir.z,
                pRgb,
                aRgb,
                pMat.ordinal(),
                radiusOrScale,
                durationTicks,
                tier,
                casterEntityId,
                vfxFlags
        );

        boolean endIsWorldPos = vfxType == SpellVfxEventPayload.VFX_BEAM
                || vfxType == SpellVfxEventPayload.VFX_CHAIN_ARC
                || vfxType == SpellVfxEventPayload.VFX_BLINK_RIFT
                || vfxType == SpellVfxEventPayload.VFX_SKYFALL_PSEUDOBLOCK;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(start) <= BROADCAST_RANGE_SQ
                    || (endIsWorldPos && player.distanceToSqr(endOrDir) <= BROADCAST_RANGE_SQ)) {
                NetworkManager.sendToPlayer(player, payload);
            }
        }
    }

    public static void broadcastBeam(
            ServerLevel level,
            Vec3 start,
            Vec3 end,
            @Nullable EssenceType primary,
            @Nullable EssenceType secondary,
            int tier
    ) {
        float beamRadius = 0.09F + Math.clamp(tier, 1, 10) * 0.015F;
        broadcast(level, SpellVfxEventPayload.VFX_BEAM, start, end, primary, secondary, beamRadius, 36, tier);
    }

    public static void broadcastChanneledBeamSlice(
            ServerLevel level,
            Vec3 start,
            Vec3 end,
            @Nullable EssenceType primary,
            @Nullable EssenceType secondary,
            int tier,
            int durationTicks
    ) {
        float beamRadius = 0.09F + Math.clamp(tier, 1, 10) * 0.015F;
        broadcast(level, SpellVfxEventPayload.VFX_BEAM, start, end, primary, secondary, beamRadius, Math.max(2, durationTicks), tier);
    }

    public static void broadcastChanneledBeamSlice(
            ServerLevel level,
            @Nullable EssenceType essence,
            @Nullable EssenceType secondaryEssence,
            int tier,
            Vec3 start,
            Vec3 end,
            float widthScale,
            int durationTicks,
            int casterEntityId
    ) {
        float baseRadius = 0.09F + Math.clamp(tier, 1, 10) * 0.015F;
        float beamRadius = (widthScale > 0.02F && widthScale <= 0.35F)
                ? widthScale
                : baseRadius * Math.clamp(widthScale <= 0.0F ? 1.0F : widthScale, 0.4F, 2.5F);
        broadcast(
                level,
                SpellVfxEventPayload.VFX_BEAM,
                start,
                end,
                essence,
                secondaryEssence,
                beamRadius,
                Math.max(2, durationTicks),
                tier,
                casterEntityId,
                (byte) 0
        );
    }

    public static void broadcastChainArc(
            ServerLevel level,
            Vec3 anchorCenter,
            Vec3 targetCenter,
            @Nullable EssenceType primary,
            @Nullable EssenceType secondary,
            int tier
    ) {
        broadcast(level, SpellVfxEventPayload.VFX_CHAIN_ARC, anchorCenter, targetCenter, primary, secondary, 0.14F, 38, tier);
    }

    public static void broadcastRadialNova(
            ServerLevel level,
            Vec3 center,
            double radius,
            @Nullable EssenceType primary,
            @Nullable EssenceType secondary,
            int tier
    ) {
        broadcast(level, SpellVfxEventPayload.VFX_RADIAL_NOVA, center, new Vec3(0.0D, 1.0D, 0.0D),
                primary, secondary, (float) Math.max(1.2D, radius), 52, tier);
    }

    public static void broadcastProjectileImpact(
            ServerLevel level,
            Vec3 impactPos,
            Vec3 normalOrDir,
            @Nullable EssenceType primary,
            @Nullable EssenceType secondary,
            float scale,
            int tier
    ) {
        Vec3 n = normalOrDir.lengthSqr() > 1.0E-4D ? normalOrDir.normalize() : new Vec3(0.0D, 1.0D, 0.0D);
        broadcast(level, SpellVfxEventPayload.VFX_PROJECTILE_IMPACT, impactPos, n,
                primary, secondary, Math.max(0.65F, scale), 38, tier);
    }

    public static void broadcastArcaneSeal(
            ServerLevel level,
            Vec3 center,
            double radius,
            @Nullable EssenceType primary,
            @Nullable EssenceType secondary,
            int durationTicks,
            int tier
    ) {
        broadcast(level, SpellVfxEventPayload.VFX_ARCANE_SEAL, center, new Vec3(0.0D, 1.0D, 0.0D),
                primary, secondary, (float) Math.max(1.0D, radius), Math.clamp(durationTicks, 44, 1200), tier);
    }

    public static void broadcastCrescentSlash(
            ServerLevel level,
            Vec3 origin,
            Vec3 direction,
            double reach,
            @Nullable EssenceType primary,
            @Nullable EssenceType secondary,
            int tier
    ) {
        Vec3 dir = direction.lengthSqr() > 1.0E-4D ? direction.normalize() : new Vec3(0.0D, 0.0D, 1.0D);
        broadcast(level, SpellVfxEventPayload.VFX_CRESCENT_SLASH, origin, dir,
                primary, secondary, (float) Math.max(1.6D, reach * 0.72D), 32, tier);
    }

    public static void broadcastVortexCone(
            ServerLevel level,
            Vec3 origin,
            Vec3 direction,
            double range,
            @Nullable EssenceType primary,
            @Nullable EssenceType secondary,
            int tier
    ) {
        Vec3 dir = direction.lengthSqr() > 1.0E-4D ? direction.normalize() : new Vec3(0.0D, 0.0D, 1.0D);
        broadcast(level, SpellVfxEventPayload.VFX_VORTEX_CONE, origin, dir,
                primary, secondary, (float) Math.max(2.0D, range), 50, tier);
    }

    public static void broadcastChanneledVortexCone(
            ServerLevel level,
            @Nullable EssenceType essence,
            @Nullable EssenceType secondaryEssence,
            int tier,
            Vec3 apex,
            Vec3 dir,
            float scale,
            int durationTicks,
            int casterEntityId
    ) {
        Vec3 normDir = (dir != null && dir.lengthSqr() > 1.0E-4D) ? dir.normalize() : new Vec3(0.0D, 0.0D, 1.0D);
        broadcast(
                level,
                SpellVfxEventPayload.VFX_VORTEX_CONE,
                apex,
                normDir,
                essence,
                secondaryEssence,
                Math.max(2.0F, scale),
                Math.max(2, durationTicks),
                tier,
                casterEntityId,
                (byte) 0
        );
    }

    public static void broadcastSkyfallPillar(
            ServerLevel level,
            Vec3 impactGround,
            double radius,
            @Nullable EssenceType primary,
            @Nullable EssenceType secondary,
            int tier
    ) {
        broadcastSkyfallPillar(level, impactGround, radius, primary, secondary, 80, tier);
    }

    public static void broadcastSkyfallPillar(
            ServerLevel level,
            Vec3 impactGround,
            double radius,
            @Nullable EssenceType primary,
            @Nullable EssenceType secondary,
            int durationTicks,
            int tier
    ) {
        double skyH = ddraig.net.entropica.spell.SpellDeliveryForm.probeCaveSafeSkyfallHeight(
                level, net.minecraft.core.BlockPos.containing(impactGround.x, impactGround.y + 0.2D, impactGround.z), tier
        );
        Vec3 skyTop = impactGround.add(0.0D, skyH, 0.0D);
        broadcast(level, SpellVfxEventPayload.VFX_SKYFALL_PILLAR, impactGround, skyTop,
                primary, secondary, (float) Math.max(1.2D, radius), Math.clamp(durationTicks, 40, 800), tier);
    }

    /**
     * Broadcasts a falling &amp; standing 3D Skyfall Pseudoblock column ({@link SpellVfxEventPayload#VFX_SKYFALL_PSEUDOBLOCK}):
     * <ul>
     *     <li>{@code start} = overhead sky-rift drop origin ({@code x + 0.5, skyY, z + 0.5})</li>
     *     <li>{@code endOrDir} = exact world lower-corner {@code (targetBase.x, targetBase.y, targetBase.z)} where real blocks will materialize when the spell completes</li>
     *     <li>{@code primaryRgb} = {@code Block.getId(blockState)}</li>
     *     <li>{@code accentRgb} = {@code fallTicks} (number of ticks spent accelerating downward before locking into standing pseudoblock form)</li>
     *     <li>{@code radiusOrScale} = {@code columnHeight} (1..16 stacked blocks in this column)</li>
     *     <li>{@code durationTicks} = {@code fallTicks + holdTicks} (total lifetime until real world blocks replace the pseudoblocks!)</li>
     * </ul>
     */
    public static void broadcastSkyfallPseudoblockColumn(
            ServerLevel level,
            Vec3 skyOrigin,
            net.minecraft.core.BlockPos targetBase,
            net.minecraft.world.level.block.state.BlockState blockState,
            int columnHeight,
            int fallTicks,
            int holdTicks,
            @Nullable EssenceType materia,
            int tier
    ) {
        EssenceType pMat = materia != null ? materia : EssenceType.REGULAR;
        int stateId = net.minecraft.world.level.block.Block.getId(blockState);
        int clampedFall = Math.max(1, fallTicks);
        int totalTicks = Math.max(clampedFall + 1, clampedFall + Math.max(0, holdTicks) + 4);
        Vec3 targetCorner = new Vec3(targetBase.getX(), targetBase.getY(), targetBase.getZ());

        SpellVfxEventPayload payload = new SpellVfxEventPayload(
                SpellVfxEventPayload.VFX_SKYFALL_PSEUDOBLOCK,
                (float) skyOrigin.x, (float) skyOrigin.y, (float) skyOrigin.z,
                (float) targetCorner.x, (float) targetCorner.y, (float) targetCorner.z,
                stateId,
                clampedFall,
                pMat.ordinal(),
                (float) Math.clamp(columnHeight, 1, 20),
                totalTicks,
                tier
        );

        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(targetCorner) <= BROADCAST_RANGE_SQ
                    || player.distanceToSqr(skyOrigin) <= BROADCAST_RANGE_SQ) {
                NetworkManager.sendToPlayer(player, payload);
            }
        }
    }

    public static void broadcastBlinkRift(
            ServerLevel level,
            Vec3 departurePos,
            Vec3 arrivalPos,
            @Nullable EssenceType primary,
            int tier
    ) {
        broadcast(level, SpellVfxEventPayload.VFX_BLINK_RIFT, departurePos, arrivalPos,
                primary, null, 1.05F, 46, tier);
    }

    public static void broadcastWardShell(
            ServerLevel level,
            Vec3 center,
            double radius,
            @Nullable EssenceType primary,
            @Nullable EssenceType secondary,
            int tier
    ) {
        broadcastWardShell(level, center, radius, primary, secondary, 58, tier);
    }

    public static void broadcastWardShell(
            ServerLevel level,
            Vec3 center,
            double radius,
            @Nullable EssenceType primary,
            @Nullable EssenceType secondary,
            int durationTicks,
            int tier
    ) {
        broadcast(level, SpellVfxEventPayload.VFX_WARD_SHELL, center, new Vec3(0.0D, 1.0D, 0.0D),
                primary, secondary, (float) Math.max(1.1D, radius), Math.clamp(durationTicks, 40, 800), tier);
    }

    public static void broadcastSummonPillar(
            ServerLevel level,
            Vec3 spawnPos,
            double radius,
            @Nullable EssenceType primary,
            @Nullable EssenceType secondary,
            int tier
    ) {
        broadcast(level, SpellVfxEventPayload.VFX_SUMMON_PILLAR, spawnPos, spawnPos.add(0.0D, 4.5D, 0.0D),
                primary, secondary, (float) Math.max(1.35D, radius), 64, tier);
    }

    /**
     * Broadcasts a multi-second 3D swirling funnel tornado (e.g. Air #1 Tornado Vortex, Storm Tempest).
     */
    public static void broadcastTornadoVortex(
            ServerLevel level,
            Vec3 baseCenter,
            double radius,
            double height,
            @Nullable EssenceType primary,
            @Nullable EssenceType secondary,
            int durationTicks,
            int tier
    ) {
        Vec3 crown = baseCenter.add(0.0D, Math.max(4.5D, height), 0.0D);
        broadcast(level, SpellVfxEventPayload.VFX_TORNADO_VORTEX, baseCenter, crown,
                primary, secondary, (float) Math.max(1.8D, radius), Math.clamp(durationTicks, 60, 800), tier);
    }

    /**
     * Broadcasts an explosive vertical 3D geyser column (e.g. Air #1 14-block Geyser Mine & Concussive Uppercut).
     */
    public static void broadcastGeyserPlume(
            ServerLevel level,
            Vec3 baseCenter,
            double radius,
            double height,
            @Nullable EssenceType primary,
            @Nullable EssenceType secondary,
            int durationTicks,
            int tier
    ) {
        Vec3 top = baseCenter.add(0.0D, Math.max(2.5D, height), 0.0D);
        broadcast(level, SpellVfxEventPayload.VFX_GEYSER_PLUME, baseCenter, top,
                primary, secondary, (float) Math.max(0.8D, radius), Math.clamp(durationTicks, 40, 240), tier);
    }

    /**
     * Broadcasts a 3D spherical wind-wall or vacuum implosion shell ({@code inwardImplosion == true} collapses inward;
     * {@code false} expands outward as a protective spherical Gust Shield).
     */
    public static void broadcastVacuumSphere(
            ServerLevel level,
            Vec3 center,
            double radius,
            boolean inwardImplosion,
            @Nullable EssenceType primary,
            @Nullable EssenceType secondary,
            int durationTicks,
            int tier
    ) {
        Vec3 modeVec = new Vec3(inwardImplosion ? -1.0D : 1.0D, 0.0D, 0.0D);
        broadcast(level, SpellVfxEventPayload.VFX_VACUUM_SPHERE, center, modeVec,
                primary, secondary, (float) Math.max(1.2D, radius), Math.clamp(durationTicks, 36, 240), tier);
    }

    /**
     * Broadcasts an ornate multi-layered 3D spellcasting circle &amp; filigree rosette ({@link SpellVfxEventPayload#VFX_CAST_CIRCLE})
     * centered at {@code center} and oriented along {@code normalOrAimDir}.
     */
    public static void broadcastCastCircle(
            ServerLevel level,
            Vec3 center,
            Vec3 normalOrAimDir,
            @Nullable EssenceType primary,
            @Nullable EssenceType secondary,
            float radius,
            int durationTicks,
            int tier
    ) {
        broadcastCastCircle(level, center, normalOrAimDir, primary, secondary, radius, durationTicks, tier, -1, false);
    }

    public static void broadcastCastCircle(
            ServerLevel level,
            Vec3 center,
            Vec3 normalOrAimDir,
            @Nullable EssenceType primary,
            @Nullable EssenceType secondary,
            float radius,
            int durationTicks,
            int tier,
            int casterEntityId,
            boolean firstPersonLowOpacity
    ) {
        Vec3 normDir = (normalOrAimDir != null && normalOrAimDir.lengthSqr() > 1.0E-4D)
                ? normalOrAimDir.normalize()
                : new Vec3(0.0D, 1.0D, 0.0D);
        byte flags = firstPersonLowOpacity ? SpellVfxEventPayload.FLAG_FIRST_PERSON_LOW_OPACITY : (byte) 0;
        broadcast(
                level,
                SpellVfxEventPayload.VFX_CAST_CIRCLE,
                center,
                normDir,
                primary,
                secondary,
                Math.max(0.35F, radius),
                Math.clamp(durationTicks, 8, 200),
                tier,
                casterEntityId,
                flags
        );
    }

    /**
     * Broadcasts a counter-rotating 3D arcane filigree ritual circle directly beneath a caster's feet.
     */
    public static void broadcastCasterFootCircle(
            ServerLevel level,
            Vec3 footPos,
            @Nullable EssenceType primary,
            @Nullable EssenceType secondary,
            int tier
    ) {
        broadcastCasterFootCircle(level, footPos, primary, secondary, tier, -1, false);
    }

    public static void broadcastCasterFootCircle(
            ServerLevel level,
            Vec3 footPos,
            @Nullable EssenceType primary,
            @Nullable EssenceType secondary,
            int tier,
            int casterEntityId,
            boolean firstPersonLowOpacity
    ) {
        int clampedTier = Math.clamp(tier, 1, 10);
        float radius = 0.85F + clampedTier * 0.085F;
        int duration = 26 + clampedTier * 2;
        broadcastCastCircle(
                level,
                footPos.add(0.0D, 0.04D, 0.0D),
                new Vec3(0.0D, 1.0D, 0.0D),
                primary,
                secondary,
                radius,
                duration,
                clampedTier,
                casterEntityId,
                firstPersonLowOpacity
        );
    }

    /**
     * Server-side obstacle helper for landed Skyfall Pseudoblock columns: gently pushes overlapping entities
     * outside the {@code 1x1xheight} column footprint so pseudoblocks function as physical barricades while
     * the Skyfall spell is running and prevent suffocation when the real world blocks materialize at completion!
     */
    public static void repelEntitiesFromPseudoblockColumn(
            ServerLevel level,
            net.minecraft.core.BlockPos basePos,
            int columnHeight,
            boolean teleportClearForSolidPlacement
    ) {
        int h = Math.max(1, columnHeight);
        net.minecraft.world.phys.AABB colBox = new net.minecraft.world.phys.AABB(
                basePos.getX() - 0.15D, basePos.getY(), basePos.getZ() - 0.15D,
                basePos.getX() + 1.15D, basePos.getY() + h + 0.15D, basePos.getZ() + 1.15D
        );
        double cx = basePos.getX() + 0.5D;
        double cz = basePos.getZ() + 0.5D;
        for (net.minecraft.world.entity.LivingEntity ent : level.getEntitiesOfClass(
                net.minecraft.world.entity.LivingEntity.class, colBox, net.minecraft.world.entity.LivingEntity::isAlive)) {
            double dx = ent.getX() - cx;
            double dz = ent.getZ() - cz;
            double dSq = dx * dx + dz * dz;
            Vec3 outDir = dSq > 1.0E-4D ? new Vec3(dx, 0.0D, dz).normalize() : new Vec3(1.0D, 0.0D, 0.0D);
            if (teleportClearForSolidPlacement) {
                ent.teleportTo(cx + outDir.x * 1.18D, ent.getY() + 0.06D, cz + outDir.z * 1.18D);
            } else {
                Vec3 curV = ent.getDeltaMovement();
                ent.setDeltaMovement(outDir.x * 0.36D, Math.max(curV.y, 0.04D), outDir.z * 0.36D);
                ent.hasImpulse = true;
            }
        }
    }

    /**
     * Computes the exact zone duration ticks after accounting for Amber's +50% Viscous Linger Flow extension,
     * keeping 3D Skyfall Pseudoblock {@code holdTicks} synchronized with {@code zone.maxDurationTicks}.
     */
    public static int resolveEffectiveZoneDurationTicks(
            @Nullable ddraig.net.entropica.spell.assembly.SpellAssembly spell,
            @Nullable EssenceType fallbackMateria,
            int baseDurationTicks
    ) {
        if (spell != null
                && spell.flowPart().mutationEnabled()
                && spell.flowPart().resolveEffectiveMateria(spell.materiaSpecific(), fallbackMateria) == EssenceType.AMBER
                && baseDurationTicks < 1_000_000_000) {
            return Math.max(baseDurationTicks + 10, (int) Math.ceil(baseDurationTicks * 1.5D));
        }
        return baseDurationTicks;
    }

    public static boolean isUnbreakableOrBlockEntity(
            ServerLevel level,
            BlockPos pos,
            BlockState state
    ) {
        if (state == null || state.isAir()) {
            return false;
        }
        return state.getDestroySpeed(level, pos) < 0.0F
                || state.hasBlockEntity()
                || (level != null && level.getBlockEntity(pos) != null);
    }

    public static boolean canReplaceForSkyfallMaterialization(
            ServerLevel level,
            BlockPos pos,
            BlockState cur,
            boolean phaseGlass
    ) {
        if (cur == null || isUnbreakableOrBlockEntity(level, pos, cur)) {
            return false;
        }
        if (cur.isAir()
                || cur.canBeReplaced()
                || !cur.getFluidState().isEmpty()
                || cur.is(Blocks.WATER)
                || cur.is(Blocks.LAVA)
                || cur.is(Blocks.SNOW)
                || cur.is(Blocks.POWDER_SNOW)
                || cur.is(BlockTags.ICE)
                || cur.is(Blocks.ICE)
                || cur.is(Blocks.PACKED_ICE)
                || cur.is(Blocks.BLUE_ICE)
                || cur.is(Blocks.FROSTED_ICE)
                || isModdedOrSafeIceSurface(cur)
                || cur.is(BlockTags.FLOWERS)
                || cur.is(BlockTags.SMALL_FLOWERS)
                || cur.is(BlockTags.SAPLINGS)
                || cur.is(BlockTags.LEAVES)
                || cur.is(BlockTags.REPLACEABLE)
                || cur.is(BlockTags.FIRE)
                || cur.is(Blocks.MOSS_CARPET)
                || cur.is(Blocks.FERN)
                || cur.is(Blocks.LARGE_FERN)
                || cur.is(Blocks.SHORT_GRASS)
                || cur.is(Blocks.TALL_GRASS)
                || cur.is(Blocks.DEAD_BUSH)
                || cur.is(Blocks.SWEET_BERRY_BUSH)
                || cur.is(Blocks.AZALEA)
                || cur.is(Blocks.FLOWERING_AZALEA)
                || cur.is(Blocks.BROWN_MUSHROOM)
                || cur.is(Blocks.RED_MUSHROOM)
                || cur.is(Blocks.CRIMSON_FUNGUS)
                || cur.is(Blocks.WARPED_FUNGUS)
                || cur.is(Blocks.CRIMSON_ROOTS)
                || cur.is(Blocks.WARPED_ROOTS)
                || cur.is(Blocks.NETHER_SPROUTS)
                || cur.is(Blocks.LILY_PAD)
                || cur.is(Blocks.SUGAR_CANE)
                || cur.is(Blocks.VINE)
                || cur.is(Blocks.CAVE_VINES)
                || cur.is(Blocks.CAVE_VINES_PLANT)
                || cur.is(Blocks.GLOW_LICHEN)
                || cur.is(Blocks.SCULK_VEIN)
                || cur.is(Blocks.COBWEB)) {
            return true;
        }
        if (phaseGlass) {
            return cur.is(Blocks.GLASS)
                    || cur.is(Blocks.TINTED_GLASS)
                    || cur.is(Blocks.GLASS_PANE)
                    || BuiltInRegistries.BLOCK.getKey(cur.getBlock()).getPath().contains("glass");
        }
        return false;
    }

    private static boolean isModdedOrSafeIceSurface(BlockState state) {
        net.minecraft.resources.ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (id == null || "minecraft".equals(id.getNamespace())) {
            return false;
        }
        String path = id.getPath();
        if ("runic_blue_ice".equals(path)
                || "zephyr_ice".equals(path)
                || "glimmer_ice".equals(path)
                || "blue_frozen_moss".equals(path)
                || "radiant_glaze_ice".equals(path)
                || "steaming_ice".equals(path)
                || "mirage_ice".equals(path)
                || "spore_glazed_ice".equals(path)) {
            return true;
        }
        try {
            return SpellLingeringZoneManager.isIceSurface(state);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isSkyfallFoliageOrFluidPassThrough(BlockState state) {
        if (state == null || state.isAir()) {
            return true;
        }
        return !state.getFluidState().isEmpty()
                || state.is(BlockTags.LEAVES)
                || state.is(BlockTags.FLOWERS)
                || state.is(BlockTags.SMALL_FLOWERS)
                || state.is(BlockTags.SAPLINGS)
                || state.is(BlockTags.REPLACEABLE)
                || state.is(BlockTags.FIRE)
                || state.is(Blocks.SNOW)
                || state.is(Blocks.POWDER_SNOW)
                || state.is(Blocks.MOSS_CARPET)
                || state.is(Blocks.AZALEA)
                || state.is(Blocks.FLOWERING_AZALEA)
                || state.is(Blocks.SWEET_BERRY_BUSH)
                || state.is(Blocks.LILY_PAD)
                || state.is(Blocks.VINE)
                || state.is(Blocks.CAVE_VINES)
                || state.is(Blocks.CAVE_VINES_PLANT)
                || state.is(Blocks.GLOW_LICHEN)
                || state.is(Blocks.SCULK_VEIN)
                || state.is(Blocks.COBWEB);
    }

    private static boolean isSkyfallSolidSupport(ServerLevel level, BlockPos pos, BlockState state) {
        return !state.isAir()
                && !state.getCollisionShape(level, pos).isEmpty()
                && !isSkyfallFoliageOrFluidPassThrough(state);
    }

    /**
     * Resolves the first air/replaceable block directly atop solid ground near {@code nearPos},
     * ensuring Skyfall Pseudoblocks land cleanly on top of terrain (including farmland, paths, slabs,
     * stairs, soul sand, mud, glass, and solid ice) rather than sinking 1 block inside them.
     */
    public static BlockPos findSkyfallSurfaceBase(
            ServerLevel level,
            BlockPos nearPos
    ) {
        if (isSkyfallSolidSupport(level, nearPos, level.getBlockState(nearPos))) {
            for (int up = 1; up <= 8; up++) {
                BlockPos above = nearPos.above(up);
                if (!isSkyfallSolidSupport(level, above, level.getBlockState(above))) {
                    return above;
                }
            }
            return nearPos.above();
        }
        for (int down = 0; down <= 8; down++) {
            BlockPos candidate = nearPos.below(down);
            BlockPos below = candidate.below();
            if (!isSkyfallSolidSupport(level, candidate, level.getBlockState(candidate))
                    && isSkyfallSolidSupport(level, below, level.getBlockState(below))) {
                return candidate;
            }
        }
        return nearPos;
    }

    /**
     * Permanently places the exact {@code blockState} column ({@code basePos .. basePos.above(columnHeight - 1)})
     * represented by a 3D Skyfall Pseudoblock once the Skyfall spell finishes, safely pushing overlapping
     * entities clear and skipping unbreakable blocks or block entities.
     */
    public static int materializeSkyfallPseudoblockColumn(
            ServerLevel level,
            BlockPos basePos,
            BlockState blockState,
            int columnHeight
    ) {
        return materializeSkyfallPseudoblockColumn(level, basePos, blockState, columnHeight, false);
    }

    public static int materializeSkyfallPseudoblockColumn(
            ServerLevel level,
            BlockPos basePos,
            BlockState blockState,
            int columnHeight,
            boolean phaseGlass
    ) {
        int h = Math.max(1, columnHeight);
        repelEntitiesFromPseudoblockColumn(level, basePos, h, true);
        int placedCount = 0;
        for (int y = 0; y < h; y++) {
            BlockPos p = basePos.above(y);
            BlockState cur = level.getBlockState(p);
            if (isUnbreakableOrBlockEntity(level, p, cur)) {
                if (y > 0) {
                    break;
                }
                continue;
            }
            if (canReplaceForSkyfallMaterialization(level, p, cur, phaseGlass)) {
                level.setBlockAndUpdate(p, blockState);
                placedCount++;
            } else if (y > 0) {
                break;
            }
        }
        if (placedCount > 0) {
            net.minecraft.world.level.block.SoundType soundType = blockState.getSoundType();
            level.playSound(
                    null,
                    basePos,
                    soundType.getPlaceSound(),
                    net.minecraft.sounds.SoundSource.BLOCKS,
                    (soundType.getVolume() + 1.0F) * 0.45F,
                    soundType.getPitch() * 0.90F
            );
        }
        return placedCount;
    }
}
