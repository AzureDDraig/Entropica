package ddraig.net.entropica.client.worldgen;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import ddraig.net.entropica.config.EntropicaConfig;
import ddraig.net.entropica.worldgen.biome.BiomeTransitionMath;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.Optional;

/**
 * Configurable 3D Volumetric Geyser Steam &amp; Pressurized Water-Spray Renderer
 * ({@code geyserVolumetricRenderLevel} slider {@code 0..100}, default {@code 85}).
 *
 * <p>Provides a continuous visual progression across the user's slider:</p>
 * <ul>
 *     <li><b>{@code 0} (Basic Particles Only)</b>: {@code O(1)} early exit with zero volumetric draw
 *     calls while {@link #computeBasicParticleWeight(int)} returns {@code 1.0F} for classic particles.</li>
 *     <li><b>{@code 1..34} (Light Hybrid Volumetric)</b>: Pressurized water-spray ribbons + {@code 3}
 *     rising 3D steam cloud puffs blended alongside classic particles.</li>
 *     <li><b>{@code 35..69} (Balanced Volumetric)</b>: Pressurized turquoise-pearl spray jet + {@code 6}
 *     billowing 3D steam puffs + ground-hugging radial steam-splash collar over sinter pools.</li>
 *     <li><b>{@code 70..100} (Full Volumetric Billowing Clouds)</b>: Full multi-stage pressurized spray
 *     column + {@code 9} C2-feathered 3D mushrooming steam clouds + expanding splash collar, accented
 *     by {@code 0.22F..0.41F} fine droplet mist particles.</li>
 * </ul>
 *
 * <p>100% Sodium/Rubidium/Embeddium and Iris/Oculus shader-compatible via
 * {@link BiomeRenderTypes#translucentAtmosphere(ResourceLocation)} ({@code writeDepth == false}),
 * zero raw OpenGL state mutations, zero compile-time circular block dependencies, and zero per-frame
 * heap allocations.</p>
 */
public final class GeyserVolumetricPlumeRenderer {
    /** Minimum slider value ({@code 0 = Basic Particles Only}). */
    public static final int MIN_RENDER_LEVEL = 0;

    /** Maximum slider value ({@code 100 = Full Volumetric Steam & Water Clouds}). */
    public static final int MAX_RENDER_LEVEL = 100;

    /** Default slider value ({@code 85 = Full Volumetric}). */
    public static final int DEFAULT_RENDER_LEVEL = 85;

    /** Maximum horizontal distance (in blocks) at which volumetric geyser plumes render. */
    public static final float MAX_PLUME_RENDER_RADIUS = 96.0F;

    /** Distance threshold (in blocks) beyond which tracked vents are pruned from the spatial table. */
    public static final float PRUNE_VENT_DISTANCE_BLOCKS = 104.0F;

    /** Camera-inside-plume horizontal distance (in blocks) below which quads softly fade to avoid near-plane clipping. */
    public static final float CAMERA_INSIDE_PLUME_SAFE_RADIUS = 1.2F;

    /** Inner near-plane exclusion radius (in blocks) inside which horizontal distance fade reaches {@code 0.0F}. */
    private static final float NEAR_PLANE_HARD_SAFE_RADIUS = 0.22F;

    /** Fixed capacity of the zero-GC primitive active geothermal vent table. */
    public static final int MAX_TRACKED_VENTS = 128;

    /** Deterministic geothermal eruption period (in ticks, {@code 120 ticks = 6.0s}). */
    public static final double ERUPTION_CYCLE_TICKS = 120.0D;

    /** Gentle simmering intensity baseline between geyser eruptions. */
    public static final float SIMMERING_BASELINE_INTENSITY = 0.18F;

    private static final ResourceLocation GEYSER_SPOUT_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "geyser_spout");
    private static final ResourceLocation STEAM_VENT_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "steam_vent");

    private static final byte VENT_KIND_STEAM_VENT = 1;
    private static final byte VENT_KIND_GEYSER_SPOUT = 2;

    // Zero-GC fixed-capacity primitive spatial tracker (client thread)
    private static final long[] TRACKED_POS_LONGS = new long[MAX_TRACKED_VENTS];
    private static final byte[] TRACKED_KINDS = new byte[MAX_TRACKED_VENTS];
    private static final long[] TRACKED_LAST_SEEN_TICK = new long[MAX_TRACKED_VENTS];
    private static int trackedCount = 0;
    private static WeakReference<Level> trackedLevelRef = null;

    // Spiral-ordered chunk offsets in [-6..+6] around camera (13 x 13 = 169 chunks)
    private static final int SCAN_CHUNK_RADIUS = 6;
    private static final int SCAN_CHUNK_AXIS = SCAN_CHUNK_RADIUS * 2 + 1;
    private static final int SCAN_CHUNK_TOTAL = SCAN_CHUNK_AXIS * SCAN_CHUNK_AXIS;
    private static final int[] SPIRAL_CHUNK_DX = new int[SCAN_CHUNK_TOTAL];
    private static final int[] SPIRAL_CHUNK_DZ = new int[SCAN_CHUNK_TOTAL];
    private static int scanCursor = 0;

    // Lazy block & property resolution (zero compile-time circular dependency on GeyserSpoutBlock)
    private static volatile Block cachedGeyserSpoutBlock = null;
    private static volatile Block cachedSteamVentBlock = null;
    private static volatile BooleanProperty cachedEruptingProperty = null;
    private static volatile boolean eruptingPropertyProbed = false;

    static {
        int idx = 0;
        int[] distSq = new int[SCAN_CHUNK_TOTAL];
        for (int dz = -SCAN_CHUNK_RADIUS; dz <= SCAN_CHUNK_RADIUS; dz++) {
            for (int dx = -SCAN_CHUNK_RADIUS; dx <= SCAN_CHUNK_RADIUS; dx++) {
                SPIRAL_CHUNK_DX[idx] = dx;
                SPIRAL_CHUNK_DZ[idx] = dz;
                distSq[idx] = dx * dx + dz * dz;
                idx++;
            }
        }
        // Insertion sort ascending by chunk distance squared so nearby chunks around the camera scan first
        for (int i = 1; i < SCAN_CHUNK_TOTAL; i++) {
            int kx = SPIRAL_CHUNK_DX[i];
            int kz = SPIRAL_CHUNK_DZ[i];
            int kd = distSq[i];
            int j = i - 1;
            while (j >= 0 && distSq[j] > kd) {
                SPIRAL_CHUNK_DX[j + 1] = SPIRAL_CHUNK_DX[j];
                SPIRAL_CHUNK_DZ[j + 1] = SPIRAL_CHUNK_DZ[j];
                distSq[j + 1] = distSq[j];
                j--;
            }
            SPIRAL_CHUNK_DX[j + 1] = kx;
            SPIRAL_CHUNK_DZ[j + 1] = kz;
            distSq[j + 1] = kd;
        }
    }

    private GeyserVolumetricPlumeRenderer() {}

    // =========================================================================
    // Public Pure Math & API Helpers (100% Headless-Safe for Verification Suites)
    // =========================================================================

    /**
     * Clamps {@code sliderLevel} cleanly into {@code [0, 100]}.
     */
    public static int clampRenderLevel(int sliderLevel) {
        return Math.max(MIN_RENDER_LEVEL, Math.min(MAX_RENDER_LEVEL, sliderLevel));
    }

    /**
     * Evaluates the volumetric plume opacity/scale weight for {@code sliderLevel}:
     * strictly {@code 0.0F} when {@code sliderLevel <= 0}, and a smooth strictly monotonically
     * increasing curve across {@code 1..100} reaching exact {@code 1.0F} at {@code 100}.
     */
    public static float computeVolumetricWeight(int sliderLevel) {
        int clamped = clampRenderLevel(sliderLevel);
        if (clamped <= 0) {
            return 0.0F;
        }
        if (clamped >= MAX_RENDER_LEVEL) {
            return 1.0F;
        }
        float t = clamped / 100.0F;
        float smooth = t * t * (3.0F - 2.0F * t);
        return BiomeTransitionMath.clamp01(0.35F * t + 0.65F * smooth);
    }

    /**
     * Evaluates the classic particle emission multiplier for {@code sliderLevel}:
     * exact {@code 1.0F} at {@code 0} (100% classic particles), smoothly blending down via
     * {@code 1.0F - 0.78F * volumetricWeight} to {@code 0.22F} fine accent spray droplets at {@code 100}.
     */
    public static float computeBasicParticleWeight(int sliderLevel) {
        float volumetricWeight = computeVolumetricWeight(sliderLevel);
        return BiomeTransitionMath.clamp01(1.0F - 0.78F * volumetricWeight);
    }

    /**
     * Returns the number of rising 3D volumetric steam cloud puffs per active vent for {@code sliderLevel}:
     * {@code 0} at {@code 0}, {@code 3} at {@code 1..34}, {@code 6} at {@code 35..69}, and {@code 9} at {@code 70..100}.
     */
    public static int getCloudPuffCountForLevel(int sliderLevel) {
        int clamped = clampRenderLevel(sliderLevel);
        if (clamped <= 0) {
            return 0;
        }
        if (clamped <= 34) {
            return 3;
        }
        if (clamped <= 69) {
            return 6;
        }
        return 9;
    }

    /**
     * Evaluates the smooth {@code [0.0F .. 1.0F]} geothermal eruption intensity envelope at
     * {@code worldTimeTicks} for {@code blockPosLong}.
     *
     * <p>When {@code blockStateErupting} is {@code true} (or during the deterministic {@code 120}-tick
     * geothermal cycle peak for distant spouts beyond server random/scheduled tick range), C2-ramps
     * smoothly up to {@code 1.0F} with organic pressure-pulsing, resting at {@code 0.18F} gentle
     * simmering baseline between eruptions.</p>
     */
    public static float computeEruptionIntensity(double worldTimeTicks, long blockPosLong, boolean blockStateErupting) {
        double safeTicks = Double.isFinite(worldTimeTicks) ? worldTimeTicks : 0.0D;
        long h = mixPosHash(blockPosLong);
        double phaseOffsetTicks = ((h & 0xFFFFL) / 65536.0D) * ERUPTION_CYCLE_TICKS;

        double cycleTick = (safeTicks + phaseOffsetTicks) % ERUPTION_CYCLE_TICKS;
        if (cycleTick < 0.0D) {
            cycleTick += ERUPTION_CYCLE_TICKS;
        }

        float surge;
        if (blockStateErupting) {
            surge = 1.0F;
        } else if (cycleTick < 14.0D) {
            surge = BiomeTransitionMath.smootherstep(0.0F, 14.0F, (float) cycleTick);
        } else if (cycleTick <= 34.0D) {
            surge = 1.0F;
        } else if (cycleTick < 52.0D) {
            surge = 1.0F - BiomeTransitionMath.smootherstep(34.0F, 52.0F, (float) cycleTick);
        } else {
            surge = 0.0F;
        }

        float p1 = Mth.sin(wrapAngleRadians(safeTicks * 0.34D + ((h >>> 16) & 0xFFL) * 0.049D));
        float p2 = Mth.cos(wrapAngleRadians(safeTicks * 0.57D + ((h >>> 24) & 0xFFL) * 0.071D));
        float pulse01 = BiomeTransitionMath.clamp01(0.5F + 0.5F * (0.65F * p1 + 0.35F * p2));
        float activePeak = 0.92F + 0.08F * pulse01;

        return BiomeTransitionMath.clamp01(Mth.lerp(surge, SIMMERING_BASELINE_INTENSITY, activePeak));
    }

    /**
     * Evaluates total vertical plume height (in blocks):
     * <ul>
     *     <li>{@code 0.0F} when {@code sliderLevel <= 0}.</li>
     *     <li>For {@code GeyserSpout} ({@code isGeyserSpout == true}): {@code ~2.4F} blocks when simmering
     *     ({@code intensity ~ 0.18F}), surging smoothly up to {@code 11.5F .. 13.5F} blocks at peak
     *     eruption ({@code intensity == 1.0F}).</li>
     *     <li>For {@code SteamVent} ({@code isGeyserSpout == false}): {@code 2.2F .. 3.6F} blocks gentle
     *     fumarole steam plume.</li>
     * </ul>
     */
    public static float computePlumeHeightBlocks(float eruptionIntensity, boolean isGeyserSpout, int sliderLevel) {
        int clampedLevel = clampRenderLevel(sliderLevel);
        if (clampedLevel <= 0) {
            return 0.0F;
        }
        float safeIntensity = BiomeTransitionMath.clamp01(eruptionIntensity);
        float volWeight = computeVolumetricWeight(clampedLevel);

        if (isGeyserSpout) {
            float simmerHeight = 2.25F + 0.20F * volWeight; // ~2.4F across normal slider levels
            if (safeIntensity <= SIMMERING_BASELINE_INTENSITY) {
                float lowT = safeIntensity / SIMMERING_BASELINE_INTENSITY;
                return Mth.lerp(lowT, 1.85F, simmerHeight);
            }
            float peakHeight = 11.5F + 2.0F * volWeight; // 11.5F .. 13.5F blocks
            float surgeT = BiomeTransitionMath.smoothstep(SIMMERING_BASELINE_INTENSITY, 1.0F, safeIntensity);
            return Mth.lerp(surgeT, simmerHeight, peakHeight);
        }

        // SteamVent gentle fumarole plume (~2.2F .. 3.6F blocks)
        return 2.2F + 0.85F * volWeight + 0.55F * safeIntensity * volWeight;
    }

    /**
     * Evaluates the horizontal billowing cloud radius (in meters/blocks) at normalized height
     * {@code heightFrac} ({@code [0..1]}): narrow pressurized nozzle throat ({@code ~0.38F}m at {@code h = 0})
     * expanding parabolically into a wide mushrooming steam cap ({@code ~2.35F}m at {@code h = 0.85..1.0}
     * during full eruption).
     */
    public static float computePlumeRadiusAtFraction(float heightFrac, float eruptionIntensity) {
        float h = BiomeTransitionMath.clamp01(heightFrac);
        float e = BiomeTransitionMath.clamp01(eruptionIntensity);

        float throatRadius = 0.36F + 0.02F * e; // 0.38F at full eruption
        float parabolicJet = 1.0F - (1.0F - h) * (1.0F - h);
        float mushroomCrown = BiomeTransitionMath.smoothstep(0.45F, 0.88F, h);
        float expansionProfile = 0.70F * parabolicJet + 0.30F * mushroomCrown;
        float maxCrownGrowth = Mth.lerp(e, 0.74F, 1.97F);

        return throatRadius + maxCrownGrowth * expansionProfile;
    }

    /**
     * Evaluates the radial camera-distance envelope for a geyser plume:
     * {@code 1.0F} near the geyser, with a soft camera-inside-plume safety ramp below {@code 1.2m}
     * (reaching {@code 0.0F} inside {@code <= 0.22m} so walking through an erupting geyser never clips
     * harsh quads into the near plane) and a smooth C1 Hermite fade to {@code 0.0F} at {@code maxRadius}
     * ({@code 96.0F} blocks).
     */
    public static float computeDistanceFade(float horizontalDist, float maxRadius) {
        if (!Float.isFinite(horizontalDist) || !Float.isFinite(maxRadius)) {
            return 0.0F;
        }
        if (maxRadius <= CAMERA_INSIDE_PLUME_SAFE_RADIUS
                || horizontalDist <= NEAR_PLANE_HARD_SAFE_RADIUS
                || horizontalDist >= maxRadius) {
            return 0.0F;
        }

        float nearFull = Math.min(
                CAMERA_INSIDE_PLUME_SAFE_RADIUS,
                NEAR_PLANE_HARD_SAFE_RADIUS + (maxRadius - NEAR_PLANE_HARD_SAFE_RADIUS) * 0.25F
        );
        if (horizontalDist < nearFull) {
            return BiomeTransitionMath.smoothstep(NEAR_PLANE_HARD_SAFE_RADIUS, nearFull, horizontalDist);
        }

        float farFadeStart = Math.max(nearFull, maxRadius * 0.58F);
        if (horizontalDist <= farFadeStart) {
            return 1.0F;
        }
        return 1.0F - BiomeTransitionMath.smoothstep(farFadeStart, maxRadius, horizontalDist);
    }

    // =========================================================================
    // Zero-GC Spatial Vent Notification & Tracker (100% Server-Safe)
    // =========================================================================

    /**
     * Notifies the client volumetric plume tracker of an active {@code GeyserSpout} or {@code SteamVent}.
     * Immediately returns in {@code O(1)} if {@code level == null || !level.isClientSide()}, making it
     * completely safe to call from shared block classes.
     */
    public static void notifyActiveVent(Level level, BlockPos pos, boolean isGeyserSpout) {
        if (level == null || pos == null || !level.isClientSide()) {
            return;
        }
        upsertTrackedVent(level, pos.asLong(), isGeyserSpout, level.getGameTime());
    }

    /**
     * Clears all tracked geothermal vents (e.g. on world unload or when volumetric plumes are disabled).
     */
    public static void clearTrackedVents() {
        trackedCount = 0;
        trackedLevelRef = null;
    }

    /**
     * Returns the current number of active tracked vents in {@code [0, MAX_TRACKED_VENTS]}.
     */
    public static int getTrackedVentCount() {
        return trackedCount;
    }

    static void upsertTrackedVent(Level level, long posLong, boolean isGeyserSpout, long gameTime) {
        Level prevLevel = trackedLevelRef != null ? trackedLevelRef.get() : null;
        if (prevLevel != level) {
            trackedLevelRef = new WeakReference<>(level);
            trackedCount = 0;
            scanCursor = 0;
        }

        byte kind = isGeyserSpout ? VENT_KIND_GEYSER_SPOUT : VENT_KIND_STEAM_VENT;
        for (int i = 0; i < trackedCount; i++) {
            if (TRACKED_POS_LONGS[i] == posLong) {
                TRACKED_KINDS[i] = kind;
                TRACKED_LAST_SEEN_TICK[i] = gameTime;
                return;
            }
        }

        if (trackedCount < MAX_TRACKED_VENTS) {
            int slot = trackedCount++;
            TRACKED_POS_LONGS[slot] = posLong;
            TRACKED_KINDS[slot] = kind;
            TRACKED_LAST_SEEN_TICK[slot] = gameTime;
            return;
        }

        // Fixed table full: overwrite the stalest entry (oldest lastSeenTick) with zero allocations
        int oldestSlot = 0;
        long oldestTick = TRACKED_LAST_SEEN_TICK[0];
        for (int i = 1; i < MAX_TRACKED_VENTS; i++) {
            if (TRACKED_LAST_SEEN_TICK[i] < oldestTick) {
                oldestTick = TRACKED_LAST_SEEN_TICK[i];
                oldestSlot = i;
            }
        }
        TRACKED_POS_LONGS[oldestSlot] = posLong;
        TRACKED_KINDS[oldestSlot] = kind;
        TRACKED_LAST_SEEN_TICK[oldestSlot] = gameTime;
    }

    static void removeTrackedSlotSwap(int index) {
        int last = --trackedCount;
        if (index < last) {
            TRACKED_POS_LONGS[index] = TRACKED_POS_LONGS[last];
            TRACKED_KINDS[index] = TRACKED_KINDS[last];
            TRACKED_LAST_SEEN_TICK[index] = TRACKED_LAST_SEEN_TICK[last];
        }
    }

    // =========================================================================
    // Public World Render Entrypoint (AFTER_TRANSLUCENT)
    // =========================================================================

    /**
     * Renders multi-stage 3D volumetric geyser water-spray columns, rising billowing steam clouds,
     * and ground-hugging radial splash collars in camera-centered world space.
     */
    public static void renderGeyserPlumes(PoseStack poseStack, Matrix4f projectionMatrix, Camera camera, float partialTick) {
        int sliderLevel = EntropicaConfig.safeGetGeyserVolumetricRenderLevel();
        if (sliderLevel <= 0 || !isEnvironmentalEffectsEnabled()) {
            if (trackedCount > 0) {
                trackedCount = 0;
            }
            return;
        }
        if (poseStack == null || camera == null) {
            return;
        }
        ClientPlumeRenderImpl.render(poseStack, camera, partialTick, sliderLevel);
    }

    private static boolean isEnvironmentalEffectsEnabled() {
        try {
            return EntropicaConfig.getEnableBiomeEnvironmentalEffects();
        } catch (Throwable ignored) {
            return true;
        }
    }

    // =========================================================================
    // Lazy Registry & BlockState Inspection (Zero Circular Block Dependency)
    // =========================================================================

    static Block resolveGeyserSpoutBlock() {
        Block b = cachedGeyserSpoutBlock;
        if (b != null) {
            return b;
        }
        try {
            Optional<Block> opt = BuiltInRegistries.BLOCK.getOptional(GEYSER_SPOUT_ID);
            if (opt.isPresent()) {
                b = opt.get();
                cachedGeyserSpoutBlock = b;
            }
        } catch (Throwable ignored) {
        }
        return b;
    }

    static Block resolveSteamVentBlock() {
        Block b = cachedSteamVentBlock;
        if (b != null) {
            return b;
        }
        try {
            Optional<Block> opt = BuiltInRegistries.BLOCK.getOptional(STEAM_VENT_ID);
            if (opt.isPresent()) {
                b = opt.get();
                cachedSteamVentBlock = b;
            }
        } catch (Throwable ignored) {
        }
        return b;
    }

    static boolean isBlockStateMarkedErupting(BlockState state) {
        if (state == null) {
            return false;
        }
        BooleanProperty cachedProp = cachedEruptingProperty;
        if (cachedProp == null && !eruptingPropertyProbed) {
            Property<?> found = state.getBlock().getStateDefinition().getProperty("erupting");
            if (found instanceof BooleanProperty boolProp) {
                cachedEruptingProperty = boolProp;
                cachedProp = boolProp;
            }
            eruptingPropertyProbed = true;
        }
        if (cachedProp != null && state.hasProperty(cachedProp)) {
            return Boolean.TRUE.equals(state.getValue(cachedProp));
        }
        for (Map.Entry<Property<?>, Comparable<?>> entry : state.getValues().entrySet()) {
            if ("erupting".equals(entry.getKey().getName()) && entry.getValue() instanceof Boolean b) {
                return b;
            }
        }
        return false;
    }

    static long mixPosHash(long posLong) {
        long h = posLong ^ (posLong >>> 30);
        h *= 0xBF58476D1CE4E5B9L;
        h ^= (h >>> 27);
        h *= 0x94D049BB133111EBL;
        h ^= (h >>> 31);
        return h;
    }

    static float wrapAngleRadians(double radians) {
        double twoPi = Math.PI * 2.0D;
        double wrapped = radians % twoPi;
        if (wrapped < 0.0D) {
            wrapped += twoPi;
        }
        return (float) wrapped;
    }

    static float positiveFract(double value) {
        return (float) (value - Math.floor(value));
    }

    // =========================================================================
    // Isolated Client OpenGL / Level Mesh Emitter (Never Loaded on Dedicated Server)
    // =========================================================================

    private static final class ClientPlumeRenderImpl {
        private static final int FULL_LIGHT = 15728880;
        private static final int MAX_PUFFS = 9;
        private static final int OCTAGON_SIDES = 8;

        // Precomputed unit octagon cosines & sines (zero per-frame trig for cloud puff rims & collars)
        private static final float[] OCT_COS = new float[OCTAGON_SIDES];
        private static final float[] OCT_SIN = new float[OCTAGON_SIDES];

        // Precomputed 3 star-crossed spray-column ribbon tangents (0°, 60°, 120°)
        private static final float[] STAR3_ANGLES = {
                0.0F,
                (float) (Math.PI / 3.0D),
                (float) (2.0D * Math.PI / 3.0D)
        };

        // Pre-allocated zero-GC per-frame active vent sort & state buffers
        private static final int[] ACTIVE_SLOTS = new int[MAX_TRACKED_VENTS];
        private static final float[] ACTIVE_HORIZ_DIST = new float[MAX_TRACKED_VENTS];
        private static final float[] ACTIVE_DIST_SQ = new float[MAX_TRACKED_VENTS];
        private static final boolean[] ACTIVE_IS_SPOUT = new boolean[MAX_TRACKED_VENTS];
        private static final boolean[] ACTIVE_BLOCK_ERUPTING = new boolean[MAX_TRACKED_VENTS];
        private static final int[] ACTIVE_SKY_LIGHT = new int[MAX_TRACKED_VENTS];
        private static final int[] ACTIVE_BLOCK_LIGHT = new int[MAX_TRACKED_VENTS];

        // Pre-allocated zero-GC per-vent puff back-to-front sort scratch
        private static final int[] PUFF_ORDER = new int[MAX_PUFFS];
        private static final float[] PUFF_DIST_SQ = new float[MAX_PUFFS];
        private static final float[] PUFF_LIFE = new float[MAX_PUFFS];
        private static final float[] PUFF_RX = new float[MAX_PUFFS];
        private static final float[] PUFF_RY = new float[MAX_PUFFS];
        private static final float[] PUFF_RZ = new float[MAX_PUFFS];
        private static final float[] PUFF_RADIUS = new float[MAX_PUFFS];
        private static final float[] PUFF_ALPHA = new float[MAX_PUFFS];
        private static final float[] PUFF_HEIGHT_FRAC = new float[MAX_PUFFS];

        // Pre-allocated octagon rim vertex scratch for one puff
        private static final float[] RIM_INNER_X = new float[OCTAGON_SIDES];
        private static final float[] RIM_INNER_Y = new float[OCTAGON_SIDES];
        private static final float[] RIM_INNER_Z = new float[OCTAGON_SIDES];
        private static final float[] RIM_OUTER_X = new float[OCTAGON_SIDES];
        private static final float[] RIM_OUTER_Y = new float[OCTAGON_SIDES];
        private static final float[] RIM_OUTER_Z = new float[OCTAGON_SIDES];
        private static final float[] RIM_INNER_U = new float[OCTAGON_SIDES];
        private static final float[] RIM_INNER_V = new float[OCTAGON_SIDES];
        private static final float[] RIM_OUTER_U = new float[OCTAGON_SIDES];
        private static final float[] RIM_OUTER_V = new float[OCTAGON_SIDES];
        private static final float[] RIM_UP_FACTOR = new float[OCTAGON_SIDES];

        private static final BlockPos.MutableBlockPos MUTABLE_POS = new BlockPos.MutableBlockPos();
        private static final BlockPos.MutableBlockPos MUTABLE_ABOVE = new BlockPos.MutableBlockPos();

        // Palette constants:
        // Spray base throat: Glowing opaline spring-turquoise (#2CB8B2 -> #48D1CC)
        private static final float THROAT_R = 0.220F, THROAT_G = 0.780F, THROAT_B = 0.765F;
        private static final float TURQ_R = 0.282F, TURQ_G = 0.820F, TURQ_B = 0.800F;
        // Spray upper shaft: Bright pearlescent white spray (#F4FBFC)
        private static final float SPRAY_WHITE_R = 0.957F, SPRAY_WHITE_G = 0.984F, SPRAY_WHITE_B = 0.988F;
        // Cloud upper crest: Sunlit warm rosy-pearl white (#FAF2EE)
        private static final float CREST_DAY_R = 0.980F, CREST_DAY_G = 0.949F, CREST_DAY_B = 0.933F;
        // Cloud lower shadow: Misty aqua-slate (#C8DCE0)
        private static final float SHADOW_DAY_R = 0.784F, SHADOW_DAY_G = 0.863F, SHADOW_DAY_B = 0.878F;
        // Night moonlit mist cool tint (#5E6E7D crest / #3E4D59 shadow)
        private static final float CREST_NIGHT_R = 0.420F, CREST_NIGHT_G = 0.480F, CREST_NIGHT_B = 0.545F;
        private static final float SHADOW_NIGHT_R = 0.285F, SHADOW_NIGHT_G = 0.355F, SHADOW_NIGHT_B = 0.415F;

        static {
            for (int i = 0; i < OCTAGON_SIDES; i++) {
                double angle = (i * Math.PI * 2.0D) / OCTAGON_SIDES;
                OCT_COS[i] = (float) Math.cos(angle);
                OCT_SIN[i] = (float) Math.sin(angle);
            }
        }

        private static void render(PoseStack poseStack, Camera camera, float deltaTicks, int sliderLevel) {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.level == null || mc.player == null) {
                return;
            }

            float shaderScale = ShaderModCompatBridge.getVolumetricMistShaderScale();
            if (shaderScale <= 1.0E-4F) {
                return;
            }

            Block geyserSpoutBlock = resolveGeyserSpoutBlock();
            Block steamVentBlock = resolveSteamVentBlock();
            if (geyserSpoutBlock == null && steamVentBlock == null) {
                return;
            }

            ClientLevel level = mc.level;
            Level prevTracked = trackedLevelRef != null ? trackedLevelRef.get() : null;
            if (prevTracked != level) {
                trackedLevelRef = new WeakReference<>(level);
                trackedCount = 0;
                scanCursor = 0;
            }

            Vec3 camPos = camera.getPosition();
            double camX = camPos.x;
            double camY = camPos.y;
            double camZ = camPos.z;
            long gameTime = level.getGameTime();

            // 1. Incrementally scan 2 nearby chunk columns ([-6..+6] chunks around camera) per frame
            //    to auto-discover geyser_spout & steam_vent blocks out to 96m before animateTick (16m)!
            scanTwoChunkNeighborhood(level, camX, camZ, gameTime, geyserSpoutBlock, steamVentBlock);

            if (trackedCount <= 0) {
                return;
            }

            // 2. Prune invalid/distant/capped vents & gather active vents for back-to-front sorting
            int activeCount = pruneAndCollectActiveVents(
                    level, camX, camY, camZ, geyserSpoutBlock, steamVentBlock
            );
            if (activeCount <= 0) {
                return;
            }

            sortActiveVentsBackToFront(activeCount);

            float subTickPartial = mc.getDeltaTracker() != null
                    ? Mth.clamp(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false), 0.0F, 1.0F)
                    : Mth.clamp(deltaTicks, 0.0F, 1.0F);

            double worldTimeTicks = gameTime + (double) subTickPartial;
            float timeOfDay = level.getTimeOfDay(subTickPartial);
            float dayBrightness = Mth.clamp(Mth.cos(timeOfDay * ((float) Math.PI * 2.0F)) * 2.0F + 0.5F, 0.0F, 1.0F);
            float nightFactor = 1.0F - dayBrightness;

            float volumetricWeight = computeVolumetricWeight(sliderLevel);
            int puffCount = getCloudPuffCountForLevel(sliderLevel);
            boolean enableSplashCollar = sliderLevel >= 35;

            MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
            int overlay = OverlayTexture.NO_OVERLAY;
            RenderType curtainType = BiomeRenderTypes.translucentAtmosphere(BiomeVolumetricFogRenderer.MIST_CURTAIN_TEXTURE);
            RenderType noiseType = BiomeRenderTypes.translucentAtmosphere(BiomeVolumetricFogRenderer.MIST_NOISE_TEXTURE);

            poseStack.pushPose();
            Matrix4f mat = poseStack.last().pose();

            // -----------------------------------------------------------------
            // BATCH 1: MIST_CURTAIN_TEXTURE
            //   - Stage 1: Pressurized 3-Star-Crossed Water-Spray & Foam Column
            //   - Stage 2a: 3D Crossed Vertical Billowing Cloud Curtains
            // -----------------------------------------------------------------
            VertexConsumer curtainVc = bufferSource.getBuffer(curtainType);
            boolean emittedCurtain = false;
            for (int orderIdx = 0; orderIdx < activeCount; orderIdx++) {
                emittedCurtain |= emitVentCurtainStages(
                        orderIdx, mat, curtainVc, overlay,
                        camX, camY, camZ, worldTimeTicks,
                        sliderLevel, volumetricWeight, puffCount, nightFactor, shaderScale
                );
            }
            if (emittedCurtain) {
                bufferSource.endBatch(curtainType);
            }

            // -----------------------------------------------------------------
            // BATCH 2: MIST_NOISE_TEXTURE
            //   - Stage 3: Ground-Hugging Radial Steam-Splash Collar (0.6m -> 2.4m)
            //   - Stage 2b: Spherical Camera-Facing C2-Feathered 3D Steam Cloud Puffs
            // -----------------------------------------------------------------
            VertexConsumer noiseVc = bufferSource.getBuffer(noiseType);
            boolean emittedNoise = false;
            for (int orderIdx = 0; orderIdx < activeCount; orderIdx++) {
                emittedNoise |= emitVentNoiseStages(
                        orderIdx, mat, noiseVc, overlay,
                        camX, camY, camZ, worldTimeTicks,
                        sliderLevel, volumetricWeight, puffCount, enableSplashCollar, nightFactor, shaderScale
                );
            }
            if (emittedNoise) {
                bufferSource.endBatch(noiseType);
            }

            poseStack.popPose();
        }

        private static void scanTwoChunkNeighborhood(
                ClientLevel level,
                double camX,
                double camZ,
                long gameTime,
                Block geyserSpoutBlock,
                Block steamVentBlock) {
            ChunkSource chunkSource = level.getChunkSource();
            int centerChunkX = Mth.floor(camX) >> 4;
            int centerChunkZ = Mth.floor(camZ) >> 4;
            int minY = level.getMinY();
            int maxY = level.getMaxY() - 2;
            double maxScanDistSq = MAX_PLUME_RENDER_RADIUS * MAX_PLUME_RENDER_RADIUS;

            for (int step = 0; step < 2; step++) {
                int cursor = scanCursor;
                scanCursor = (cursor + 1) % SCAN_CHUNK_TOTAL;

                int chunkX = centerChunkX + SPIRAL_CHUNK_DX[cursor];
                int chunkZ = centerChunkZ + SPIRAL_CHUNK_DZ[cursor];
                LevelChunk chunk = chunkSource.getChunkNow(chunkX, chunkZ);
                if (chunk == null) {
                    continue;
                }

                int baseBlockX = chunkX << 4;
                int baseBlockZ = chunkZ << 4;

                for (int lz = 0; lz < 16; lz++) {
                    int bz = baseBlockZ + lz;
                    double dz = (bz + 0.5D) - camZ;
                    double dzSq = dz * dz;
                    if (dzSq > maxScanDistSq) {
                        continue;
                    }

                    for (int lx = 0; lx < 16; lx++) {
                        int bx = baseBlockX + lx;
                        double dx = (bx + 0.5D) - camX;
                        if (dx * dx + dzSq > maxScanDistSq) {
                            continue;
                        }

                        int motionY = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, lx, lz);
                        int scanLow1 = Math.max(minY, motionY - 4);
                        int scanHigh1 = Math.min(maxY, motionY + 2);
                        for (int y = scanLow1; y <= scanHigh1; y++) {
                            probeChunkBlock(level, chunk, bx, y, bz, gameTime, geyserSpoutBlock, steamVentBlock);
                        }

                        int oceanWgY = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, lx, lz);
                        if (oceanWgY > minY) {
                            int scanLow2 = Math.max(minY, oceanWgY - 2);
                            int scanHigh2 = Math.min(maxY, oceanWgY + 2);
                            for (int y = scanLow2; y <= scanHigh2; y++) {
                                if (y < scanLow1 || y > scanHigh1) {
                                    probeChunkBlock(level, chunk, bx, y, bz, gameTime, geyserSpoutBlock, steamVentBlock);
                                }
                            }
                        }
                    }
                }
            }
        }

        private static void probeChunkBlock(
                ClientLevel level,
                LevelChunk chunk,
                int bx,
                int by,
                int bz,
                long gameTime,
                Block geyserSpoutBlock,
                Block steamVentBlock) {
            Block block = chunk.getBlockState(MUTABLE_POS.set(bx, by, bz)).getBlock();
            boolean isSpout = geyserSpoutBlock != null && block == geyserSpoutBlock;
            boolean isVent = !isSpout && steamVentBlock != null && block == steamVentBlock;
            if (!isSpout && !isVent) {
                return;
            }
            MUTABLE_ABOVE.set(bx, by + 1, bz);
            if (chunk.getBlockState(MUTABLE_ABOVE).isCollisionShapeFullBlock(level, MUTABLE_ABOVE)) {
                return;
            }
            upsertTrackedVent(level, BlockPos.asLong(bx, by, bz), isSpout, gameTime);
        }

        private static int pruneAndCollectActiveVents(
                ClientLevel level,
                double camX,
                double camY,
                double camZ,
                Block geyserSpoutBlock,
                Block steamVentBlock) {
            ChunkSource chunkSource = level.getChunkSource();
            double pruneDistSq = PRUNE_VENT_DISTANCE_BLOCKS * PRUNE_VENT_DISTANCE_BLOCKS;
            float maxRenderRadius = MAX_PLUME_RENDER_RADIUS;
            int activeCount = 0;

            int i = 0;
            while (i < trackedCount) {
                long posLong = TRACKED_POS_LONGS[i];
                int bx = BlockPos.getX(posLong);
                int by = BlockPos.getY(posLong);
                int bz = BlockPos.getZ(posLong);

                double dx = (bx + 0.5D) - camX;
                double dz = (bz + 0.5D) - camZ;
                double horizSq = dx * dx + dz * dz;
                if (horizSq > pruneDistSq) {
                    removeTrackedSlotSwap(i);
                    continue;
                }

                LevelChunk chunk = chunkSource.getChunkNow(bx >> 4, bz >> 4);
                if (chunk == null) {
                    removeTrackedSlotSwap(i);
                    continue;
                }

                BlockState state = chunk.getBlockState(MUTABLE_POS.set(bx, by, bz));
                Block block = state.getBlock();
                boolean isSpout = geyserSpoutBlock != null && block == geyserSpoutBlock;
                boolean isVent = !isSpout && steamVentBlock != null && block == steamVentBlock;
                if (!isSpout && !isVent) {
                    removeTrackedSlotSwap(i);
                    continue;
                }

                MUTABLE_ABOVE.set(bx, by + 1, bz);
                if (chunk.getBlockState(MUTABLE_ABOVE).isCollisionShapeFullBlock(level, MUTABLE_ABOVE)) {
                    removeTrackedSlotSwap(i);
                    continue;
                }

                TRACKED_KINDS[i] = isSpout ? VENT_KIND_GEYSER_SPOUT : VENT_KIND_STEAM_VENT;

                float horizDist = (float) Math.sqrt(horizSq);
                if (horizDist < maxRenderRadius) {
                    double dy = (by + 1.5D) - camY;
                    int out = activeCount++;
                    ACTIVE_SLOTS[out] = i;
                    ACTIVE_HORIZ_DIST[out] = horizDist;
                    ACTIVE_DIST_SQ[out] = (float) (horizSq + dy * dy);
                    ACTIVE_IS_SPOUT[out] = isSpout;
                    ACTIVE_BLOCK_ERUPTING[out] = isSpout && isBlockStateMarkedErupting(state);
                    ACTIVE_SKY_LIGHT[out] = level.getBrightness(LightLayer.SKY, MUTABLE_ABOVE);
                    ACTIVE_BLOCK_LIGHT[out] = level.getBrightness(LightLayer.BLOCK, MUTABLE_ABOVE);
                }

                i++;
            }

            return activeCount;
        }

        private static void sortActiveVentsBackToFront(int activeCount) {
            for (int i = 1; i < activeCount; i++) {
                int slot = ACTIVE_SLOTS[i];
                float hDist = ACTIVE_HORIZ_DIST[i];
                float dSq = ACTIVE_DIST_SQ[i];
                boolean spout = ACTIVE_IS_SPOUT[i];
                boolean erupt = ACTIVE_BLOCK_ERUPTING[i];
                int sky = ACTIVE_SKY_LIGHT[i];
                int blk = ACTIVE_BLOCK_LIGHT[i];

                int j = i - 1;
                while (j >= 0 && ACTIVE_DIST_SQ[j] < dSq) {
                    ACTIVE_SLOTS[j + 1] = ACTIVE_SLOTS[j];
                    ACTIVE_HORIZ_DIST[j + 1] = ACTIVE_HORIZ_DIST[j];
                    ACTIVE_DIST_SQ[j + 1] = ACTIVE_DIST_SQ[j];
                    ACTIVE_IS_SPOUT[j + 1] = ACTIVE_IS_SPOUT[j];
                    ACTIVE_BLOCK_ERUPTING[j + 1] = ACTIVE_BLOCK_ERUPTING[j];
                    ACTIVE_SKY_LIGHT[j + 1] = ACTIVE_SKY_LIGHT[j];
                    ACTIVE_BLOCK_LIGHT[j + 1] = ACTIVE_BLOCK_LIGHT[j];
                    j--;
                }
                ACTIVE_SLOTS[j + 1] = slot;
                ACTIVE_HORIZ_DIST[j + 1] = hDist;
                ACTIVE_DIST_SQ[j + 1] = dSq;
                ACTIVE_IS_SPOUT[j + 1] = spout;
                ACTIVE_BLOCK_ERUPTING[j + 1] = erupt;
                ACTIVE_SKY_LIGHT[j + 1] = sky;
                ACTIVE_BLOCK_LIGHT[j + 1] = blk;
            }
        }

        private static boolean emitVentCurtainStages(
                int orderIdx,
                Matrix4f mat,
                VertexConsumer vc,
                int overlay,
                double camX,
                double camY,
                double camZ,
                double worldTimeTicks,
                int sliderLevel,
                float volumetricWeight,
                int puffCount,
                float nightFactor,
                float shaderScale) {
            int slot = ACTIVE_SLOTS[orderIdx];
            long posLong = TRACKED_POS_LONGS[slot];
            float horizDist = ACTIVE_HORIZ_DIST[orderIdx];
            float distFade = computeDistanceFade(horizDist, MAX_PLUME_RENDER_RADIUS);
            if (distFade <= 1.0E-4F) {
                return false;
            }

            boolean isSpout = ACTIVE_IS_SPOUT[orderIdx];
            float intensity = isSpout
                    ? computeEruptionIntensity(worldTimeTicks, posLong, ACTIVE_BLOCK_ERUPTING[orderIdx])
                    : (0.28F + 0.14F * Mth.sin(wrapAngleRadians(worldTimeTicks * 0.08D + (posLong & 0xFFL))));
            float plumeHeight = computePlumeHeightBlocks(intensity, isSpout, sliderLevel);
            if (plumeHeight <= 0.15F) {
                return false;
            }

            int bx = BlockPos.getX(posLong);
            int by = BlockPos.getY(posLong);
            int bz = BlockPos.getZ(posLong);
            float baseRx = (float) ((bx + 0.5D) - camX);
            float baseRy = (float) ((by + 1.02D) - camY);
            float baseRz = (float) ((bz + 0.5D) - camZ);

            float lightScale = BiomeVolumetricFogRenderer.computeNonEmissiveLightScale(
                    ACTIVE_SKY_LIGHT[orderIdx], ACTIVE_BLOCK_LIGHT[orderIdx], nightFactor
            );
            long hash = mixPosHash(posLong);
            float baseYaw = ((hash & 0xFFFFL) / 65536.0F) * (float) Math.PI;
            boolean emitted = false;

            // -----------------------------------------------------------------
            // STAGE 1: Pressurized Inner Water-Spray & Foam Column (GeyserSpout)
            // 3 star-crossed (0°, 60°, 120°) tapered vertical spray ribbons
            // with rapid upward V-scrolling (-time * 0.16) and opaline-turquoise
            // (#2CB8B2 / #48D1CC) throat -> pearlescent white (#F4FBFC) spray!
            // -----------------------------------------------------------------
            if (isSpout) {
                float columnHeight = plumeHeight * (0.48F + 0.36F * intensity);
                float columnBaseAlpha = volumetricWeight * distFade * shaderScale * (0.24F + 0.52F * intensity);
                if (columnBaseAlpha > 0.004F && columnHeight > 0.45F) {
                    float throatLight = Math.max(lightScale, 0.48F + 0.24F * intensity);
                    double baseFlowCycle = worldTimeTicks * 0.16D * 0.5D + ((hash >>> 16) & 0xFFL) * 0.01D;

                    for (int rIdx = 0; rIdx < 3; rIdx++) {
                        float theta = baseYaw + STAR3_ANGLES[rIdx];
                        float tx = Mth.cos(theta);
                        float tz = Mth.sin(theta);
                        float nx = -tz;
                        float nz = tx;

                        float absDot = Math.min(1.0F, Math.abs(baseRx * nx + baseRz * nz) / Math.max(0.25F, horizDist));
                        float angleFade = BiomeVolumetricFogRenderer.computeVerticalCurtainAngleFade(absDot);
                        if (angleFade <= 1.0E-4F) {
                            continue;
                        }

                        float ribbonAlpha = Math.min(0.82F, columnBaseAlpha * angleFade);

                        // Dual-phase partition-of-unity upward flow advection (-time * 0.16):
                        // sin^2(pi * phase0) + sin^2(pi * phase1) == 1.0F everywhere, giving seamless
                        // continuous upward V-scrolling across all 4 tapered bands with zero wrap seams!
                        for (int flowLayer = 0; flowLayer < 2; flowLayer++) {
                            float flowPhase = positiveFract(baseFlowCycle + rIdx * 0.19D + flowLayer * 0.5D);
                            float sinW = Mth.sin(flowPhase * (float) Math.PI);
                            float layerWeight = sinW * sinW;
                            if (layerWeight <= 0.01F) {
                                continue;
                            }

                            float uCenter = 0.22F + rIdx * 0.27F + flowLayer * 0.37F;
                            float vBase = 0.52F * (1.0F - flowPhase) + 0.14F;

                            final int bands = 4;
                            for (int b = 0; b < bands; b++) {
                                float f0 = (float) b / bands;
                                float f1 = (float) (b + 1) / bands;

                                float y0 = baseRy + columnHeight * f0;
                                float y1 = baseRy + columnHeight * f1;

                                float w0 = 0.56F * computePlumeRadiusAtFraction(f0 * 0.72F, intensity);
                                float w1 = 0.56F * computePlumeRadiusAtFraction(f1 * 0.72F, intensity);

                                float env0 = (b == 0) ? 0.0F : verticalSprayEnvelope(f0);
                                float env1 = (b == bands - 1) ? 0.0F : verticalSprayEnvelope(f1);
                                float a0 = ribbonAlpha * layerWeight * env0;
                                float a1 = ribbonAlpha * layerWeight * env1;

                                float cMix0 = BiomeTransitionMath.smoothstep(0.06F, 0.58F, f0);
                                float cMix1 = BiomeTransitionMath.smoothstep(0.06F, 0.58F, f1);

                                float l0 = Mth.lerp(cMix0, throatLight, lightScale);
                                float l1 = Mth.lerp(cMix1, throatLight, lightScale);

                                float r0 = Mth.lerp(cMix0, (b == 0 ? THROAT_R : TURQ_R), SPRAY_WHITE_R) * l0;
                                float g0 = Mth.lerp(cMix0, (b == 0 ? THROAT_G : TURQ_G), SPRAY_WHITE_G) * l0;
                                float bl0 = Mth.lerp(cMix0, (b == 0 ? THROAT_B : TURQ_B), SPRAY_WHITE_B) * l0;

                                float r1 = Mth.lerp(cMix1, TURQ_R, SPRAY_WHITE_R) * l1;
                                float g1 = Mth.lerp(cMix1, TURQ_G, SPRAY_WHITE_G) * l1;
                                float bl1 = Mth.lerp(cMix1, TURQ_B, SPRAY_WHITE_B) * l1;

                                // Continuous V across adjacent bands: v1(b) == v0(b + 1)
                                float v0 = vBase + (1.0F - f0) * 0.34F;
                                float v1 = vBase + (1.0F - f1) * 0.34F;

                                emitTaperedTwoWingRibbonBand(
                                        mat, vc, overlay,
                                        baseRx, baseRz, tx, tz,
                                        y0, w0, a0, r0, g0, bl0, v0,
                                        y1, w1, a1, r1, g1, bl1, v1,
                                        uCenter, 0.22F
                                );
                                emitted = true;
                            }
                        }
                    }
                }
            }

            // -----------------------------------------------------------------
            // STAGE 2a: 3D Crossed Soft-Bordered Curtain Volumes inside Puffs
            // Gives full side-view 3D depth to rising steam clouds!
            // -----------------------------------------------------------------
            if (puffCount > 0) {
                int validPuffs = prepareSortedPuffs(
                        posLong, hash, isSpout, intensity, plumeHeight, puffCount,
                        baseRx, baseRy, baseRz, worldTimeTicks, volumetricWeight, distFade, shaderScale
                );

                float crestR = Mth.lerp(nightFactor, CREST_DAY_R, CREST_NIGHT_R) * lightScale;
                float crestG = Mth.lerp(nightFactor, CREST_DAY_G, CREST_NIGHT_G) * lightScale;
                float crestB = Mth.lerp(nightFactor, CREST_DAY_B, CREST_NIGHT_B) * lightScale;

                float shadR = Mth.lerp(nightFactor, SHADOW_DAY_R, SHADOW_NIGHT_R) * lightScale;
                float shadG = Mth.lerp(nightFactor, SHADOW_DAY_G, SHADOW_NIGHT_G) * lightScale;
                float shadB = Mth.lerp(nightFactor, SHADOW_DAY_B, SHADOW_NIGHT_B) * lightScale;

                for (int pOrd = 0; pOrd < validPuffs; pOrd++) {
                    int pIdx = PUFF_ORDER[pOrd];
                    float pAlpha = PUFF_ALPHA[pIdx] * 0.46F;
                    if (pAlpha <= 0.004F) {
                        continue;
                    }

                    float prx = PUFF_RX[pIdx];
                    float pry = PUFF_RY[pIdx];
                    float prz = PUFF_RZ[pIdx];
                    float pRad = PUFF_RADIUS[pIdx];
                    float pHoriz = (float) Math.sqrt(prx * prx + prz * prz);
                    if (pHoriz <= 0.30F) {
                        continue;
                    }

                    float dist3D = (float) Math.sqrt(prx * prx + pry * pry + prz * prz);
                    float absSinElev = Math.abs(pry) / Math.max(0.5F, dist3D);
                    float nadirFade = 1.0F - BiomeTransitionMath.smoothstep(0.58F, 0.88F, absSinElev);
                    if (nadirFade <= 1.0E-4F) {
                        continue;
                    }

                    float puffTheta = baseYaw + pIdx * 1.0472F;
                    float bTx = Mth.cos(puffTheta);
                    float bTz = Mth.sin(puffTheta);
                    float yBot = pry - pRad * 0.78F;
                    float yTop = pry + pRad * 0.82F;

                    for (int cOrient = 0; cOrient < 2; cOrient++) {
                        float tx = (cOrient == 0) ? bTx : -bTz;
                        float tz = (cOrient == 0) ? bTz : bTx;
                        float nx = -tz;
                        float nz = tx;

                        float absDot = Math.min(1.0F, Math.abs(prx * nx + prz * nz) / pHoriz);
                        float angleFade = BiomeVolumetricFogRenderer.computeVerticalCurtainAngleFade(absDot);
                        if (angleFade <= 1.0E-4F) {
                            continue;
                        }

                        float cAlpha = Math.min(0.72F, pAlpha * nadirFade * angleFade);
                        if (cAlpha <= 0.004F) {
                            continue;
                        }

                        float uMid = positiveFract(0.17D * pIdx + worldTimeTicks * 0.006D * (cOrient == 0 ? 1.0D : -1.0D));
                        float du = 0.24F;
                        float xL = prx - tx * pRad;
                        float zL = prz - tz * pRad;
                        float xR = prx + tx * pRad;
                        float zR = prz + tz * pRad;

                        // volumetric_mist_curtain.png is already C2-feathered to alpha=0 at v=0 (top) & v=1 (bottom),
                        // and outer wings (xL, zL) / (xR, zR) have strict vertex alpha = 0.0F!
                        if ((xL * xL + zL * zL) >= (xR * xR + zR * zR)) {
                            emitCurtainQuad(mat, vc, overlay, xL, zL, 0.0F, uMid - du, prx, prz, cAlpha, uMid,
                                    yBot, yTop, crestR, crestG, crestB, shadR, shadG, shadB);
                            emitCurtainQuad(mat, vc, overlay, prx, prz, cAlpha, uMid, xR, zR, 0.0F, uMid + du,
                                    yBot, yTop, crestR, crestG, crestB, shadR, shadG, shadB);
                        } else {
                            emitCurtainQuad(mat, vc, overlay, prx, prz, cAlpha, uMid, xR, zR, 0.0F, uMid + du,
                                    yBot, yTop, crestR, crestG, crestB, shadR, shadG, shadB);
                            emitCurtainQuad(mat, vc, overlay, xL, zL, 0.0F, uMid - du, prx, prz, cAlpha, uMid,
                                    yBot, yTop, crestR, crestG, crestB, shadR, shadG, shadB);
                        }
                        emitted = true;
                    }
                }
            }

            return emitted;
        }

        private static boolean emitVentNoiseStages(
                int orderIdx,
                Matrix4f mat,
                VertexConsumer vc,
                int overlay,
                double camX,
                double camY,
                double camZ,
                double worldTimeTicks,
                int sliderLevel,
                float volumetricWeight,
                int puffCount,
                boolean enableSplashCollar,
                float nightFactor,
                float shaderScale) {
            int slot = ACTIVE_SLOTS[orderIdx];
            long posLong = TRACKED_POS_LONGS[slot];
            float horizDist = ACTIVE_HORIZ_DIST[orderIdx];
            float distFade = computeDistanceFade(horizDist, MAX_PLUME_RENDER_RADIUS);
            if (distFade <= 1.0E-4F) {
                return false;
            }

            boolean isSpout = ACTIVE_IS_SPOUT[orderIdx];
            float intensity = isSpout
                    ? computeEruptionIntensity(worldTimeTicks, posLong, ACTIVE_BLOCK_ERUPTING[orderIdx])
                    : (0.28F + 0.14F * Mth.sin(wrapAngleRadians(worldTimeTicks * 0.08D + (posLong & 0xFFL))));
            float plumeHeight = computePlumeHeightBlocks(intensity, isSpout, sliderLevel);
            if (plumeHeight <= 0.15F) {
                return false;
            }

            int bx = BlockPos.getX(posLong);
            int by = BlockPos.getY(posLong);
            int bz = BlockPos.getZ(posLong);
            float baseRx = (float) ((bx + 0.5D) - camX);
            float baseRy = (float) ((by + 1.02D) - camY);
            float baseRz = (float) ((bz + 0.5D) - camZ);

            float lightScale = BiomeVolumetricFogRenderer.computeNonEmissiveLightScale(
                    ACTIVE_SKY_LIGHT[orderIdx], ACTIVE_BLOCK_LIGHT[orderIdx], nightFactor
            );
            long hash = mixPosHash(posLong);
            boolean emitted = false;

            float crestR = Mth.lerp(nightFactor, CREST_DAY_R, CREST_NIGHT_R) * lightScale;
            float crestG = Mth.lerp(nightFactor, CREST_DAY_G, CREST_NIGHT_G) * lightScale;
            float crestB = Mth.lerp(nightFactor, CREST_DAY_B, CREST_NIGHT_B) * lightScale;

            float shadR = Mth.lerp(nightFactor, SHADOW_DAY_R, SHADOW_NIGHT_R) * lightScale;
            float shadG = Mth.lerp(nightFactor, SHADOW_DAY_G, SHADOW_NIGHT_G) * lightScale;
            float shadB = Mth.lerp(nightFactor, SHADOW_DAY_B, SHADOW_NIGHT_B) * lightScale;

            // -----------------------------------------------------------------
            // STAGE 3: Ground-Hugging Radial Steam-Splash Collar (slider >= 35)
            // Expanding low octagonal mist ring (0.6m -> 2.4m) hugging pos.getY() + 1.08
            // over the hot-spring pool / sinter cone during GeyserSpout eruption!
            // -----------------------------------------------------------------
            if (isSpout && enableSplashCollar && intensity > 0.24F) {
                float collarSurge = BiomeTransitionMath.smoothstep(0.22F, 0.85F, intensity);
                float collarY = (float) ((by + 1.08D) - camY);
                float collarDist3D = (float) Math.sqrt(baseRx * baseRx + collarY * collarY + baseRz * baseRz);
                float grazingFade = BiomeVolumetricFogRenderer.computeHorizontalGrazingFade(
                        Math.abs(collarY) / Math.max(0.5F, collarDist3D)
                );

                if (grazingFade > 1.0E-4F) {
                    for (int waveIdx = 0; waveIdx < 2; waveIdx++) {
                        float ringLife = positiveFract(
                                waveIdx * 0.5D + worldTimeTicks * 0.032D + ((hash >>> 8) & 0xFFL) * 0.0039D
                        );
                        float rOuter = Mth.lerp(ringLife, 0.60F, 2.40F);
                        float rMid = rOuter * 0.62F;
                        float rInner = Math.max(0.24F, rOuter * 0.26F);

                        float fadeIn = BiomeTransitionMath.smootherstep(0.0F, 0.16F, ringLife);
                        float fadeOut = 1.0F - BiomeTransitionMath.smootherstep(0.52F, 1.0F, ringLife);
                        float ringAlpha = Math.min(
                                0.68F,
                                0.44F * collarSurge * volumetricWeight * distFade * shaderScale * grazingFade * fadeIn * fadeOut
                        );
                        if (ringAlpha <= 0.004F) {
                            continue;
                        }

                        // Subtle opaline-turquoise water bounce tint mixed into the splash collar
                        float colR = Mth.lerp(0.25F, crestR, TURQ_R * lightScale);
                        float colG = Mth.lerp(0.25F, crestG, TURQ_G * lightScale);
                        float colB = Mth.lerp(0.25F, crestB, TURQ_B * lightScale);

                        float uOff = positiveFract(worldTimeTicks * 0.014D + waveIdx * 0.37D);
                        float vOff = positiveFract(-worldTimeTicks * 0.011D + waveIdx * 0.53D);
                        boolean cameraAboveCollar = collarY <= 0.0F;

                        for (int s = 0; s < OCTAGON_SIDES; s++) {
                            int sn = (s + 1) & (OCTAGON_SIDES - 1);
                            float c0 = OCT_COS[s], s0 = OCT_SIN[s];
                            float c1 = OCT_COS[sn], s1 = OCT_SIN[sn];

                            float ix0 = baseRx + c0 * rInner, iz0 = baseRz + s0 * rInner;
                            float ix1 = baseRx + c1 * rInner, iz1 = baseRz + s1 * rInner;
                            float mx0 = baseRx + c0 * rMid, mz0 = baseRz + s0 * rMid;
                            float mx1 = baseRx + c1 * rMid, mz1 = baseRz + s1 * rMid;
                            float ox0 = baseRx + c0 * rOuter, oz0 = baseRz + s0 * rOuter;
                            float ox1 = baseRx + c1 * rOuter, oz1 = baseRz + s1 * rOuter;

                            float uvScale = 0.22F;
                            // Inner -> Mid annulus (alpha 0.0F -> ringAlpha)
                            emitHorizontalQuad(
                                    mat, vc, overlay, cameraAboveCollar, collarY,
                                    ix0, iz0, colR, colG, colB, 0.0F, uOff + c0 * rInner * uvScale, vOff + s0 * rInner * uvScale,
                                    ix1, iz1, colR, colG, colB, 0.0F, uOff + c1 * rInner * uvScale, vOff + s1 * rInner * uvScale,
                                    mx1, mz1, colR, colG, colB, ringAlpha, uOff + c1 * rMid * uvScale, vOff + s1 * rMid * uvScale,
                                    mx0, mz0, colR, colG, colB, ringAlpha, uOff + c0 * rMid * uvScale, vOff + s0 * rMid * uvScale
                            );
                            // Mid -> Outer annulus (alpha ringAlpha -> strict 0.0F circular outer feather!)
                            emitHorizontalQuad(
                                    mat, vc, overlay, cameraAboveCollar, collarY,
                                    mx0, mz0, crestR, crestG, crestB, ringAlpha, uOff + c0 * rMid * uvScale, vOff + s0 * rMid * uvScale,
                                    mx1, mz1, crestR, crestG, crestB, ringAlpha, uOff + c1 * rMid * uvScale, vOff + s1 * rMid * uvScale,
                                    ox1, oz1, crestR, crestG, crestB, 0.0F, uOff + c1 * rOuter * uvScale, vOff + s1 * rOuter * uvScale,
                                    ox0, oz0, crestR, crestG, crestB, 0.0F, uOff + c0 * rOuter * uvScale, vOff + s0 * rOuter * uvScale
                            );
                        }
                        emitted = true;
                    }
                }
            }

            // -----------------------------------------------------------------
            // STAGE 2b: Rising & Expanding Spherical Camera-Facing 3D Cloud Puffs
            // 2-ring C2-feathered octagonal cloud volumes (strict alpha = 0 on all
            // outer perimeter vertices -> ZERO hard quad edges from any angle!)
            // -----------------------------------------------------------------
            if (puffCount > 0) {
                int validPuffs = prepareSortedPuffs(
                        posLong, hash, isSpout, intensity, plumeHeight, puffCount,
                        baseRx, baseRy, baseRz, worldTimeTicks, volumetricWeight, distFade, shaderScale
                );

                for (int pOrd = 0; pOrd < validPuffs; pOrd++) {
                    int pIdx = PUFF_ORDER[pOrd];
                    float puffAlpha = PUFF_ALPHA[pIdx];
                    if (puffAlpha <= 0.004F) {
                        continue;
                    }

                    emitSoftBillowingCloudPuff(
                            mat, vc, overlay,
                            PUFF_RX[pIdx], PUFF_RY[pIdx], PUFF_RZ[pIdx],
                            PUFF_RADIUS[pIdx], puffAlpha, PUFF_HEIGHT_FRAC[pIdx],
                            isSpout, intensity, pIdx, hash, worldTimeTicks,
                            crestR, crestG, crestB, shadR, shadG, shadB, lightScale
                    );
                    emitted = true;
                }
            }

            return emitted;
        }

        private static int prepareSortedPuffs(
                long posLong,
                long hash,
                boolean isSpout,
                float intensity,
                float plumeHeight,
                int puffCount,
                float baseRx,
                float baseRy,
                float baseRz,
                double worldTimeTicks,
                float volumetricWeight,
                float distFade,
                float shaderScale) {
            double riseSpeed = isSpout
                    ? (0.015D + 0.021D * intensity)
                    : 0.013D;
            double ventPhase = ((hash & 0xFFFL) / 4096.0D);
            float baseWindAngle = (((hash >>> 12) & 0xFFFL) / 4096.0F) * ((float) Math.PI * 2.0F);
            float baseCloudOpacity = isSpout
                    ? (0.34F + 0.34F * intensity)
                    : 0.32F;
            // Normalize per-puff density slightly across 3 / 6 / 9 tiers so 9-puff crowns stay lush without white-out
            float countNorm = puffCount <= 3 ? 1.0F : (puffCount <= 6 ? 0.84F : 0.72F);

            int count = Math.min(MAX_PUFFS, puffCount);
            for (int i = 0; i < count; i++) {
                float life = positiveFract((double) i / count + worldTimeTicks * riseSpeed + ventPhase);
                // C2 smooth fade-in across 0.00..0.12 and graceful dissipation across 0.72..1.00
                float lifeIn = BiomeTransitionMath.smootherstep(0.0F, 0.12F, life);
                float lifeOut = 1.0F - BiomeTransitionMath.smootherstep(0.72F, 1.0F, life);
                float lifeEnv = lifeIn * lifeOut;

                // Slight upward deceleration as steam expands into the mushrooming crown
                float hFrac = BiomeTransitionMath.clamp01(life * (1.16F - 0.16F * life));
                float driftAmp = (isSpout ? 0.82F : 0.52F) * hFrac * hFrac;
                float turbX = driftAmp * Mth.sin(wrapAngleRadians(worldTimeTicks * 0.042D + baseWindAngle + i * 1.71D));
                float turbZ = driftAmp * Mth.cos(wrapAngleRadians(worldTimeTicks * 0.037D + baseWindAngle * 1.3D + i * 2.17D));

                float prx = baseRx + turbX;
                float pry = baseRy + plumeHeight * hFrac;
                float prz = baseRz + turbZ;
                float distSq = prx * prx + pry * pry + prz * prz;
                float dist3D = (float) Math.sqrt(distSq);

                // Individual 3D eye-proximity fade so riding straight up a geyser shaft never clips near-plane quads
                float eyeSafeFade = BiomeTransitionMath.smoothstep(0.40F, 1.45F, dist3D);

                float radius = computePlumeRadiusAtFraction(hFrac, intensity) * (isSpout ? 1.0F : 0.76F);
                float alpha = Math.min(
                        0.78F,
                        volumetricWeight * distFade * shaderScale * baseCloudOpacity * countNorm * lifeEnv * eyeSafeFade
                );

                PUFF_ORDER[i] = i;
                PUFF_DIST_SQ[i] = distSq;
                PUFF_LIFE[i] = life;
                PUFF_RX[i] = prx;
                PUFF_RY[i] = pry;
                PUFF_RZ[i] = prz;
                PUFF_RADIUS[i] = radius;
                PUFF_ALPHA[i] = alpha;
                PUFF_HEIGHT_FRAC[i] = hFrac;
            }

            // Back-to-front insertion sort of the <= 9 puffs
            for (int i = 1; i < count; i++) {
                int keyOrd = PUFF_ORDER[i];
                float keyDist = PUFF_DIST_SQ[keyOrd];
                int j = i - 1;
                while (j >= 0 && PUFF_DIST_SQ[PUFF_ORDER[j]] < keyDist) {
                    PUFF_ORDER[j + 1] = PUFF_ORDER[j];
                    j--;
                }
                PUFF_ORDER[j + 1] = keyOrd;
            }
            return count;
        }

        private static void emitSoftBillowingCloudPuff(
                Matrix4f mat,
                VertexConsumer vc,
                int overlay,
                float rx,
                float ry,
                float rz,
                float radius,
                float peakAlpha,
                float heightFrac,
                boolean isSpout,
                float intensity,
                int puffIdx,
                long ventHash,
                double worldTimeTicks,
                float crestR,
                float crestG,
                float crestB,
                float shadR,
                float shadG,
                float shadB,
                float lightScale) {
            float dist3D = (float) Math.sqrt(rx * rx + ry * ry + rz * rz);
            if (dist3D <= 0.35F) {
                return;
            }

            // Spherical view-ray billboard basis (zero rotation swim when turning camera!)
            float fx = rx / dist3D;
            float fy = ry / dist3D;
            float fz = rz / dist3D;

            float horizLen = (float) Math.sqrt(fx * fx + fz * fz);
            float rightX, rightY, rightZ;
            if (horizLen > 1.0E-3F) {
                rightX = -fz / horizLen;
                rightY = 0.0F;
                rightZ = fx / horizLen;
            } else {
                rightX = 1.0F;
                rightY = 0.0F;
                rightZ = 0.0F;
            }
            // up = right x forward -> points skyward (upY >= 0)
            float upX = rightY * fz - rightZ * fy;
            float upY = rightZ * fx - rightX * fz;
            float upZ = rightX * fy - rightY * fx;

            // Subtle opaline-turquoise bounce in the lower throat mist of an erupting GeyserSpout
            float throatBounce = isSpout ? (1.0F - BiomeTransitionMath.smoothstep(0.0F, 0.36F, heightFrac)) * intensity * 0.32F : 0.0F;
            float lowR = Mth.lerp(throatBounce, shadR, TURQ_R * lightScale);
            float lowG = Mth.lerp(throatBounce, shadG, TURQ_G * lightScale);
            float lowB = Mth.lerp(throatBounce, shadB, TURQ_B * lightScale);

            // Crown puffs catch fuller warm rosy-pearl sunlight (#FAF2EE)
            float crownSun = 0.35F + 0.65F * BiomeTransitionMath.smoothstep(0.15F, 0.85F, heightFrac);
            float midR = Mth.lerp(0.50F * crownSun, lowR, crestR);
            float midG = Mth.lerp(0.50F * crownSun, lowG, crestG);
            float midB = Mth.lerp(0.50F * crownSun, lowB, crestB);

            float spinDir = ((puffIdx & 1) == 0) ? 1.0F : -1.0F;
            float uvRot = wrapAngleRadians(puffIdx * 1.93D + ((ventHash >>> 20) & 0xFFL) * 0.04D + worldTimeTicks * 0.012D * spinDir);
            float cosUv = Mth.cos(uvRot);
            float sinUv = Mth.sin(uvRot);
            float uCenter = positiveFract(0.31D * puffIdx + worldTimeTicks * 0.009D * spinDir);
            float vCenter = positiveFract(0.47D * puffIdx - worldTimeTicks * 0.013D);
            float uvRadius = 0.28F;

            float lobePhase = puffIdx * 2.09F + ((ventHash >>> 28) & 0xFFL) * 0.05F;
            for (int k = 0; k < OCTAGON_SIDES; k++) {
                float c = OCT_COS[k];
                float s = OCT_SIN[k];
                // Gentle 3-lobe cumulus contour variation so clouds look billowy and organic
                float lobe = 0.90F + 0.12F * Mth.sin(k * 2.3561945F + lobePhase);
                float outerR = radius * lobe;
                float innerR = outerR * 0.52F;
                // Flatten vertical aspect slightly on wide upper mushrooming crowns
                float vertSquash = Mth.lerp(BiomeTransitionMath.smoothstep(0.55F, 1.0F, heightFrac), 1.0F, 0.80F);

                float oxOffR = c * outerR;
                float oyOffU = s * outerR * vertSquash;
                float ixOffR = c * innerR;
                float iyOffU = s * innerR * vertSquash;

                RIM_INNER_X[k] = rx + rightX * ixOffR + upX * iyOffU;
                RIM_INNER_Y[k] = ry + rightY * ixOffR + upY * iyOffU;
                RIM_INNER_Z[k] = rz + rightZ * ixOffR + upZ * iyOffU;

                RIM_OUTER_X[k] = rx + rightX * oxOffR + upX * oyOffU;
                RIM_OUTER_Y[k] = ry + rightY * oxOffR + upY * oyOffU;
                RIM_OUTER_Z[k] = rz + rightZ * oxOffR + upZ * oyOffU;

                float ru = (c * cosUv - s * sinUv) * uvRadius;
                float rv = (c * sinUv + s * cosUv) * uvRadius;
                RIM_INNER_U[k] = uCenter + ru * 0.52F;
                RIM_INNER_V[k] = vCenter + rv * 0.52F;
                RIM_OUTER_U[k] = uCenter + ru;
                RIM_OUTER_V[k] = vCenter + rv;
                RIM_UP_FACTOR[k] = BiomeTransitionMath.clamp01(0.5F + 0.5F * s) * crownSun;
            }

            float innerAlpha = peakAlpha * 0.76F;

            // 1) 4 inner-core quads (each pairs 2 adjacent octagon slices around center -> plump cloud core)
            for (int q = 0; q < 4; q++) {
                int k0 = q * 2;
                int k1 = k0 + 1;
                int k2 = (k0 + 2) & (OCTAGON_SIDES - 1);

                float u0 = RIM_UP_FACTOR[k0], u1 = RIM_UP_FACTOR[k1], u2 = RIM_UP_FACTOR[k2];
                vertex(mat, vc, overlay, rx, ry, rz, midR, midG, midB, peakAlpha, uCenter, vCenter);
                vertex(mat, vc, overlay,
                        RIM_INNER_X[k0], RIM_INNER_Y[k0], RIM_INNER_Z[k0],
                        Mth.lerp(u0, lowR, crestR), Mth.lerp(u0, lowG, crestG), Mth.lerp(u0, lowB, crestB),
                        innerAlpha, RIM_INNER_U[k0], RIM_INNER_V[k0]);
                vertex(mat, vc, overlay,
                        RIM_INNER_X[k1], RIM_INNER_Y[k1], RIM_INNER_Z[k1],
                        Mth.lerp(u1, lowR, crestR), Mth.lerp(u1, lowG, crestG), Mth.lerp(u1, lowB, crestB),
                        innerAlpha, RIM_INNER_U[k1], RIM_INNER_V[k1]);
                vertex(mat, vc, overlay,
                        RIM_INNER_X[k2], RIM_INNER_Y[k2], RIM_INNER_Z[k2],
                        Mth.lerp(u2, lowR, crestR), Mth.lerp(u2, lowG, crestG), Mth.lerp(u2, lowB, crestB),
                        innerAlpha, RIM_INNER_U[k2], RIM_INNER_V[k2]);
            }

            // 2) 8 outer C2-feathered skirt quads (innerAlpha -> strict 0.0F around the entire 360° silhouette!)
            for (int k = 0; k < OCTAGON_SIDES; k++) {
                int kn = (k + 1) & (OCTAGON_SIDES - 1);
                float uk = RIM_UP_FACTOR[k];
                float ukn = RIM_UP_FACTOR[kn];

                float rk = Mth.lerp(uk, lowR, crestR), gk = Mth.lerp(uk, lowG, crestG), bk = Mth.lerp(uk, lowB, crestB);
                float rkn = Mth.lerp(ukn, lowR, crestR), gkn = Mth.lerp(ukn, lowG, crestG), bkn = Mth.lerp(ukn, lowB, crestB);

                vertex(mat, vc, overlay, RIM_INNER_X[k], RIM_INNER_Y[k], RIM_INNER_Z[k], rk, gk, bk, innerAlpha, RIM_INNER_U[k], RIM_INNER_V[k]);
                vertex(mat, vc, overlay, RIM_OUTER_X[k], RIM_OUTER_Y[k], RIM_OUTER_Z[k], rk, gk, bk, 0.0F, RIM_OUTER_U[k], RIM_OUTER_V[k]);
                vertex(mat, vc, overlay, RIM_OUTER_X[kn], RIM_OUTER_Y[kn], RIM_OUTER_Z[kn], rkn, gkn, bkn, 0.0F, RIM_OUTER_U[kn], RIM_OUTER_V[kn]);
                vertex(mat, vc, overlay, RIM_INNER_X[kn], RIM_INNER_Y[kn], RIM_INNER_Z[kn], rkn, gkn, bkn, innerAlpha, RIM_INNER_U[kn], RIM_INNER_V[kn]);
            }
        }

        private static float verticalSprayEnvelope(float f) {
            float rampIn = BiomeTransitionMath.smootherstep(0.0F, 0.18F, f);
            float fadeOut = 1.0F - BiomeTransitionMath.smootherstep(0.45F, 1.0F, f);
            return rampIn * fadeOut;
        }

        private static void emitTaperedTwoWingRibbonBand(
                Matrix4f mat,
                VertexConsumer vc,
                int overlay,
                float cx,
                float cz,
                float tx,
                float tz,
                float y0, float w0, float a0, float r0, float g0, float b0, float v0,
                float y1, float w1, float a1, float r1, float g1, float b1, float v1,
                float uMid,
                float du) {
            float xL0 = cx - tx * w0, zL0 = cz - tz * w0;
            float xR0 = cx + tx * w0, zR0 = cz + tz * w0;
            float xL1 = cx - tx * w1, zL1 = cz - tz * w1;
            float xR1 = cx + tx * w1, zR1 = cz + tz * w1;

            // Emit farther half-wing first, nearer half-wing second; outer wings have strict alpha = 0.0F!
            if ((xL0 * xL0 + zL0 * zL0) >= (xR0 * xR0 + zR0 * zR0)) {
                emitRibbonQuad(mat, vc, overlay,
                        xL0, y0, zL0, r0, g0, b0, 0.0F, uMid - du, v0,
                        cx, y0, cz, r0, g0, b0, a0, uMid, v0,
                        cx, y1, cz, r1, g1, b1, a1, uMid, v1,
                        xL1, y1, zL1, r1, g1, b1, 0.0F, uMid - du, v1);
                emitRibbonQuad(mat, vc, overlay,
                        cx, y0, cz, r0, g0, b0, a0, uMid, v0,
                        xR0, y0, zR0, r0, g0, b0, 0.0F, uMid + du, v0,
                        xR1, y1, zR1, r1, g1, b1, 0.0F, uMid + du, v1,
                        cx, y1, cz, r1, g1, b1, a1, uMid, v1);
            } else {
                emitRibbonQuad(mat, vc, overlay,
                        cx, y0, cz, r0, g0, b0, a0, uMid, v0,
                        xR0, y0, zR0, r0, g0, b0, 0.0F, uMid + du, v0,
                        xR1, y1, zR1, r1, g1, b1, 0.0F, uMid + du, v1,
                        cx, y1, cz, r1, g1, b1, a1, uMid, v1);
                emitRibbonQuad(mat, vc, overlay,
                        xL0, y0, zL0, r0, g0, b0, 0.0F, uMid - du, v0,
                        cx, y0, cz, r0, g0, b0, a0, uMid, v0,
                        cx, y1, cz, r1, g1, b1, a1, uMid, v1,
                        xL1, y1, zL1, r1, g1, b1, 0.0F, uMid - du, v1);
            }
        }

        private static void emitRibbonQuad(
                Matrix4f mat,
                VertexConsumer vc,
                int overlay,
                float x0, float y0, float z0, float r0, float g0, float b0, float a0, float u0, float v0,
                float x1, float y1, float z1, float r1, float g1, float b1, float a1, float u1, float v1,
                float x2, float y2, float z2, float r2, float g2, float b2, float a2, float u2, float v2,
                float x3, float y3, float z3, float r3, float g3, float b3, float a3, float u3, float v3) {
            float midX = 0.5F * (x0 + x1);
            float midZ = 0.5F * (z0 + z1);
            float dx = x1 - x0;
            float dz = z1 - z0;
            if ((dz * midX - dx * midZ) >= 0.0F) {
                vertex(mat, vc, overlay, x3, y3, z3, r3, g3, b3, a3, u3, v3);
                vertex(mat, vc, overlay, x0, y0, z0, r0, g0, b0, a0, u0, v0);
                vertex(mat, vc, overlay, x1, y1, z1, r1, g1, b1, a1, u1, v1);
                vertex(mat, vc, overlay, x2, y2, z2, r2, g2, b2, a2, u2, v2);
            } else {
                vertex(mat, vc, overlay, x2, y2, z2, r2, g2, b2, a2, u2, v2);
                vertex(mat, vc, overlay, x1, y1, z1, r1, g1, b1, a1, u1, v1);
                vertex(mat, vc, overlay, x0, y0, z0, r0, g0, b0, a0, u0, v0);
                vertex(mat, vc, overlay, x3, y3, z3, r3, g3, b3, a3, u3, v3);
            }
        }

        private static void emitCurtainQuad(
                Matrix4f mat,
                VertexConsumer vc,
                int overlay,
                float xa, float za, float aa, float ua,
                float xb, float zb, float ab, float ub,
                float yBot, float yTop,
                float rTop, float gTop, float bTop,
                float rBot, float gBot, float bBot) {
            float midX = 0.5F * (xa + xb);
            float midZ = 0.5F * (za + zb);
            float dx = xb - xa;
            float dz = zb - za;
            if ((dz * midX - dx * midZ) >= 0.0F) {
                vertex(mat, vc, overlay, xa, yTop, za, rTop, gTop, bTop, aa, ua, 0.0F);
                vertex(mat, vc, overlay, xa, yBot, za, rBot, gBot, bBot, aa, ua, 1.0F);
                vertex(mat, vc, overlay, xb, yBot, zb, rBot, gBot, bBot, ab, ub, 1.0F);
                vertex(mat, vc, overlay, xb, yTop, zb, rTop, gTop, bTop, ab, ub, 0.0F);
            } else {
                vertex(mat, vc, overlay, xb, yTop, zb, rTop, gTop, bTop, ab, ub, 0.0F);
                vertex(mat, vc, overlay, xb, yBot, zb, rBot, gBot, bBot, ab, ub, 1.0F);
                vertex(mat, vc, overlay, xa, yBot, za, rBot, gBot, bBot, aa, ua, 1.0F);
                vertex(mat, vc, overlay, xa, yTop, za, rTop, gTop, bTop, aa, ua, 0.0F);
            }
        }

        private static void emitHorizontalQuad(
                Matrix4f mat,
                VertexConsumer vc,
                int overlay,
                boolean cameraAbove,
                float y,
                float x0, float z0, float r0, float g0, float b0, float a0, float u0, float v0,
                float x1, float z1, float r1, float g1, float b1, float a1, float u1, float v1,
                float x2, float z2, float r2, float g2, float b2, float a2, float u2, float v2,
                float x3, float z3, float r3, float g3, float b3, float a3, float u3, float v3) {
            if (cameraAbove) {
                vertex(mat, vc, overlay, x0, y, z0, r0, g0, b0, a0, u0, v0);
                vertex(mat, vc, overlay, x1, y, z1, r1, g1, b1, a1, u1, v1);
                vertex(mat, vc, overlay, x2, y, z2, r2, g2, b2, a2, u2, v2);
                vertex(mat, vc, overlay, x3, y, z3, r3, g3, b3, a3, u3, v3);
            } else {
                vertex(mat, vc, overlay, x0, y, z0, r0, g0, b0, a0, u0, v0);
                vertex(mat, vc, overlay, x3, y, z3, r3, g3, b3, a3, u3, v3);
                vertex(mat, vc, overlay, x2, y, z2, r2, g2, b2, a2, u2, v2);
                vertex(mat, vc, overlay, x1, y, z1, r1, g1, b1, a1, u1, v1);
            }
        }

        private static void vertex(
                Matrix4f mat,
                VertexConsumer vc,
                int overlay,
                float x, float y, float z,
                float r, float g, float b, float a,
                float u, float v) {
            vc.addVertex(mat, x, y, z)
                    .setColor(
                            Mth.clamp(r, 0.0F, 1.0F),
                            Mth.clamp(g, 0.0F, 1.0F),
                            Mth.clamp(b, 0.0F, 1.0F),
                            Mth.clamp(a, 0.0F, 1.0F))
                    .setUv(u, v)
                    .setOverlay(overlay)
                    .setLight(FULL_LIGHT)
                    .setNormal(0.0F, 1.0F, 0.0F);
        }
    }
}
