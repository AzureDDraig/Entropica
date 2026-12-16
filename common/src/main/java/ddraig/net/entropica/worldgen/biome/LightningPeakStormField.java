package ddraig.net.entropica.worldgen.biome;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;

/**
 * Shared server-and-client deterministic math for {@code 3.24 Lightning Peak}:
 * <ul>
 *   <li><b>Anisotropic Wind-Sheared FBM Cloud-Bank Field</b>: Evaluates continuous, elongated,
 *       ragged storm-cloud banks ({@code 4:1} to {@code 6:1} wide ridges separated by sky channels,
 *       strictly zero circular/spherical puffs) across a connected world-space spatial mesh.</li>
 *   <li><b>Synchronized {@code 48x48} Sector Ground Strikes</b>: Both {@code ServerLevel} and
 *       {@code ClientLevel} evaluate the exact same {@code level.getGameTime()} strike schedule and
 *       conductor attraction scan so the visual bolt slams into the ground on the exact tick that
 *       the server discharges the ground-current zap radius.</li>
 *   <li><b>Ground-Strike Splash Radius ({@link #GROUND_STRIKE_ZAP_RADIUS} = {@code 5.5} blocks)</b>:
 *       Players standing within {@code 5.5} blocks horizontally ({@code |dy| <= 4.5}) of a ground
 *       strike impact count as being zapped by lightning ({@code DamageSources.lightningBolt()}).</li>
 * </ul>
 */
public final class LightningPeakStormField {

    /** Horizontal splash radius (in blocks) around a ground lightning impact that zaps nearby players. */
    public static final double GROUND_STRIKE_ZAP_RADIUS = 5.5D;

    /** Vertical half-height (in blocks) of the ground-current zap zone around the struck block. */
    public static final double GROUND_STRIKE_VERTICAL_RANGE = 4.5D;

    /** World-space storm sector size (in blocks) for synchronized ground-strike scheduling. */
    public static final int STORM_SECTOR_SIZE = 48;

    /** Tick within a sector's active strike window ({@code 0..21}) when the return stroke hits the ground. */
    public static final int RETURN_STROKE_IMPACT_TICK = 5;

    /** Total duration (in ticks) of a visual cloud-to-ground strike envelope. */
    public static final int STRIKE_WINDOW_TICKS = 22;

    /** Priority score for a {@code Lightning Rod} or {@code Simurgh Wind Turbine}. */
    public static final int CONDUCTOR_PRIORITY_LIGHTNING_ROD = 100;

    /** Priority score for an ungrounded player outdoors wearing Iron, Gold, or Chainmail armor. */
    public static final int CONDUCTOR_PRIORITY_UNGROUNDED_METAL_ARMOR = 85;

    /** Priority score for exposed raw copper bands, copper ore, metal blocks, or Aegis-Plated Stone. */
    public static final int CONDUCTOR_PRIORITY_COPPER_OR_METAL_SPIRE = 70;

    /** Baseline fallback priority for bare rocky mountain peak ground when no metal conductor sits below. */
    public static final int CONDUCTOR_PRIORITY_ROCKY_PEAK_FALLBACK = 15;

    private static final ResourceLocation SIMURGH_TURBINE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "simurgh_wind_turbine");
    private static final ResourceLocation STORM_CAPACITOR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "storm_capacitor");
    private static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    private static final ResourceLocation FULGURITE_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_block");
    private static final ResourceLocation CHARGED_FULGURITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "charged_fulgurite");
    private static final ResourceLocation SHATTERED_FULGURITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "shattered_fulgurite");
    private static final ResourceLocation FULGURITE_GRAVEL_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_gravel_glass");
    private static final ResourceLocation MAGNETIC_IRON_SAND_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "magnetic_iron_sand");
    private static final ResourceLocation WIND_SHEARED_FULGURITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "wind_sheared_fulgurite");
    private static final ResourceLocation FULGURITE_ICE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_ice");
    private static final ResourceLocation ZEPHYR_ICE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_ice");
    private static final ResourceLocation GALE_ANCHOR_CRAMPONS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "gale_anchor_crampons");
    private static final ResourceLocation GROUNDING_COIL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "grounding_coil");

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private LightningPeakStormField() {}

    /**
     * Evaluates continuous anisotropic wind-stretched FBM storm-cloud bank density in {@code [0.0 .. 1.0]}
     * at world coordinates {@code (wx, wz)}. Stretches cloud ridges {@code ~3.4x} along the storm wind
     * axis so clouds form wide, ragged, flat-bottomed storm banks &amp; cloud streets (never round spheres)
     * with natural sky channels between banks for cloud-to-cloud lightning arcs.
     */
    public static float sampleCloudBankDensity(double wx, double wz, double worldTicks) {
        return sampleCloudBankDensity(wx, wz, worldTicks, false);
    }

    /**
     * Evaluates continuous anisotropic wind-stretched FBM storm-cloud bank density in {@code [0.0 .. 1.0]}.
     * When {@code supercellPlains} is {@code true} ({@code 4.44 Storm-Swept Plains}), cloud banks thicken and
     * expand across {@code ~88%} of the sky canopy with faster squall-line drift while preserving narrow
     * razor-sharp sky channels for nonstop inter-cloud lightning arcs.
     */
    public static float sampleCloudBankDensity(double wx, double wz, double worldTicks, boolean supercellPlains) {
        double speedMult = supercellPlains ? 1.35D : 1.0D;
        double driftX = worldTicks * 0.048D * speedMult;
        double driftZ = worldTicks * 0.022D * speedMult;
        double sx = wx - driftX;
        double sz = wz - driftZ;

        // Rotate into storm-wind coordinates and stretch 3.4x along u so banks form sprawling ridges/anvils!
        double u = (sx * 0.8944D + sz * 0.4472D) * 0.0095D;
        double v = (-sx * 0.4472D + sz * 0.8944D) * 0.0315D;

        double n1 = 0.56D * Math.sin(u * 1.7D + Math.cos(v * 0.9D + 0.6D)) * Math.cos(v * 1.15D - 0.4D);
        double n2 = 0.34D * Math.cos(u * 3.3D - v * 1.4D + 1.9D) * Math.sin(v * 2.4D + u * 0.8D - 1.1D);
        double n3 = 0.22D * Math.sin(u * 6.1D + v * 3.7D + 2.7D) * Math.cos(u * 2.9D - v * 4.8D);
        double raw = n1 + n2 + n3; // ~[-1.12 .. +1.12]

        float bias = supercellPlains ? 0.54F : 0.14F;
        float denom = supercellPlains ? 0.54F : 0.68F;
        float t = Mth.clamp((float) ((raw + bias) / denom), 0.0F, 1.0F);
        // C1 Hermite curve creating distinct sky channels between thick flat-bottomed cloud banks
        return t * t * (3.0F - 2.0F * t);
    }

    /**
     * Pure deterministic check for whether an entity at {@code (ex, ey, ez)} is within the ground-current
     * lightning zap splash zone around impact block center {@code (tx, ty, tz)}.
     */
    public static boolean isWithinGroundStrikeZapRadius(
            double tx, double ty, double tz,
            double ex, double ey, double ez) {
        double dx = ex - tx;
        double dz = ez - tz;
        double dy = Math.abs(ey - ty);
        return (dx * dx + dz * dz) <= (GROUND_STRIKE_ZAP_RADIUS * GROUND_STRIKE_ZAP_RADIUS)
                && dy <= GROUND_STRIKE_VERTICAL_RANGE;
    }

    /**
     * Scores a candidate surface block for cloud-to-ground lightning attraction.
     */
    public static int scoreConductorBlock(BlockState state) {
        if (state == null || state.isAir() || !state.getFluidState().isEmpty()) {
            return 0;
        }
        if (state.is(Blocks.LIGHTNING_ROD)) {
            return CONDUCTOR_PRIORITY_LIGHTNING_ROD;
        }
        Block block = state.getBlock();
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(block);
        if (SIMURGH_TURBINE_ID.equals(key) || STORM_CAPACITOR_ID.equals(key)) {
            return CONDUCTOR_PRIORITY_LIGHTNING_ROD;
        }
        if (state.is(Blocks.RAW_COPPER_BLOCK)
                || state.is(Blocks.COPPER_ORE)
                || state.is(Blocks.DEEPSLATE_COPPER_ORE)
                || state.is(Blocks.COPPER_BLOCK)
                || state.is(Blocks.EXPOSED_COPPER)
                || state.is(Blocks.WEATHERED_COPPER)
                || state.is(Blocks.OXIDIZED_COPPER)
                || state.is(Blocks.WAXED_COPPER_BLOCK)
                || state.is(Blocks.WAXED_EXPOSED_COPPER)
                || state.is(Blocks.WAXED_WEATHERED_COPPER)
                || state.is(Blocks.WAXED_OXIDIZED_COPPER)
                || state.is(Blocks.CUT_COPPER)
                || state.is(Blocks.EXPOSED_CUT_COPPER)
                || state.is(Blocks.WEATHERED_CUT_COPPER)
                || state.is(Blocks.OXIDIZED_CUT_COPPER)
                || state.is(Blocks.LODESTONE)
                || state.is(Blocks.IRON_BLOCK)
                || state.is(Blocks.GOLD_BLOCK)
                || state.is(Blocks.ANVIL)
                || AEGIS_PLATED_STONE_ID.equals(key)
                || FULGURITE_BLOCK_ID.equals(key)
                || CHARGED_FULGURITE_ID.equals(key)
                || SHATTERED_FULGURITE_ID.equals(key)
                || FULGURITE_GRAVEL_GLASS_ID.equals(key)
                || MAGNETIC_IRON_SAND_ID.equals(key)
                || WIND_SHEARED_FULGURITE_ID.equals(key)
                || FULGURITE_ICE_ID.equals(key)
                || ZEPHYR_ICE_ID.equals(key)) {
            return CONDUCTOR_PRIORITY_COPPER_OR_METAL_SPIRE;
        }
        return state.blocksMotion() ? CONDUCTOR_PRIORITY_ROCKY_PEAK_FALLBACK : 0;
    }

    public static long getSectorPeriodTicks(int secX, int secZ, boolean thundering) {
        return getSectorPeriodTicks(secX, secZ, thundering, false, false);
    }

    public static long getSectorPeriodTicks(int secX, int secZ, boolean thundering, boolean hyperActiveSteppe) {
        return getSectorPeriodTicks(secX, secZ, thundering, hyperActiveSteppe, false);
    }

    /**
     * Returns the strike period (in ticks) for storm sector {@code (secX, secZ)}.
     * <ul>
     *   <li>{@code supercellPlains == true} ({@code 4.44 Storm-Swept Plains}): relentless supercell barrage
     *       every {@code 14..25t} ({@code 0.70..1.25s}) in thunder, {@code 20..31t} ({@code 1.00..1.55s}) otherwise!</li>
     *   <li>{@code hyperActiveSteppe == true} ({@code 4.39 Static Steppe}): {@code 32..47t} / {@code 42..57t}.</li>
     *   <li>Baseline ({@code 3.24 Lightning Peak} / {@code 3.28 Storm-Swept Ridges}): {@code 110..173t} / {@code 170..233t}.</li>
     * </ul>
     */
    public static long getSectorPeriodTicks(
            int secX, int secZ, boolean thundering, boolean hyperActiveSteppe, boolean supercellPlains) {
        int h = hashInt(secX * 73856093 ^ secZ * 19349663 ^ 0x5A17);
        if (supercellPlains) {
            long base = thundering ? 14L : 20L;
            return base + (h & 11); // 14..25 ticks in thunder, 20..31 ticks otherwise (~8x faster than Lightning Peak!)
        }
        if (hyperActiveSteppe) {
            long base = thundering ? 32L : 42L;
            return base + (h & 15); // 32..47 ticks (1.6..2.35s) in thunder, 42..57 ticks (2.1..2.85s) otherwise!
        }
        long base = thundering ? 110L : 170L;
        return base + (h & 63); // 110..173 ticks (5.5..8.6s) in thunder, 170..233 ticks (8.5..11.6s) otherwise
    }

    public static boolean isHyperActiveSteppeAt(Level level, int wx, int wy, int wz) {
        if (level == null || !level.hasChunk(wx >> 4, wz >> 4)) {
            return false;
        }
        return level.getBiome(new BlockPos(wx, Mth.clamp(wy, level.getMinY() + 1, level.getMaxY() - 2), wz))
                .is(ddraig.net.entropica.config.EntropicaBiome.STATIC_STEPPE.resourceKey());
    }

    public static boolean isSupercellStormPlainsAt(Level level, int wx, int wy, int wz) {
        if (level == null || !level.hasChunk(wx >> 4, wz >> 4)) {
            return false;
        }
        return level.getBiome(new BlockPos(wx, Mth.clamp(wy, level.getMinY() + 1, level.getMaxY() - 2), wz))
                .is(ddraig.net.entropica.config.EntropicaBiome.STORM_SWEPT_PLAINS.resourceKey());
    }

    public static long getSectorPhaseTicks(int secX, int secZ, long period) {
        int h = hashInt(secX * 83492791 ^ secZ * 297121507 ^ 0x1F93);
        return Math.floorMod((long) h, period);
    }

    public static int computeStrikeSeed(int secX, int secZ, long strikeIdx) {
        return hashInt((secX * 374761393) ^ (secZ * 668265263) ^ (int) (strikeIdx * 1274126177L));
    }

    /**
     * Deterministically locates the highest-priority ground conductor inside storm sector
     * {@code (secX, secZ)} for {@code strikeIdx}, ensuring client visuals and server ground-zap
     * splash target the exact same block.
     */
    public static BlockPos findSectorGroundTarget(
            Level level,
            int secX,
            int secZ,
            long strikeIdx,
            List<? extends Player> candidatePlayers) {
        int seed = computeStrikeSeed(secX, secZ, strikeIdx);
        int centerWx = secX * STORM_SECTOR_SIZE + (STORM_SECTOR_SIZE / 2);
        int centerWz = secZ * STORM_SECTOR_SIZE + (STORM_SECTOR_SIZE / 2);
        boolean supercell = isSupercellStormPlainsAt(level, centerWx, level != null ? level.getSeaLevel() + 12 : 76, centerWz);

        // Require actual storm-cloud presence overhead or within sector
        double approxTick = strikeIdx * 150.0D;
        if (sampleCloudBankDensity(centerWx, centerWz, approxTick, supercell) < 0.16F
                && sampleCloudBankDensity(centerWx + 14, centerWz - 10, approxTick, supercell) < 0.16F) {
            return null;
        }

        // Check if an ungrounded metal-armored (or Storm-Capacitor-carrying) player is outdoors inside this sector
        Player vulnerablePlayer = null;
        if (candidatePlayers != null) {
            for (Player p : candidatePlayers) {
                if (p == null || !p.isAlive() || p.isSpectator() || p.isCreative()) {
                    continue;
                }
                if (Math.floorDiv(p.getBlockX(), STORM_SECTOR_SIZE) == secX
                        && Math.floorDiv(p.getBlockZ(), STORM_SECTOR_SIZE) == secZ
                        && (isWearingConductiveArmorWithoutCoil(p) || (supercell && isCarryingStormCapacitor(p)))
                        && level.canSeeSky(p.blockPosition().above())) {
                    vulnerablePlayer = p;
                    break;
                }
            }
        }

        int minScore = (vulnerablePlayer != null) ? CONDUCTOR_PRIORITY_UNGROUNDED_METAL_ARMOR : 0;
        BlockPos scanned = scanSectorSurfaceConductors(level, centerWx, centerWz, seed, minScore);
        if (scanned != null) {
            return scanned;
        }
        if (vulnerablePlayer != null) {
            return vulnerablePlayer.blockPosition().below();
        }
        return null;
    }

    private static BlockPos scanSectorSurfaceConductors(
            Level level, int centerWx, int centerWz, int seed, int minScoreExclusive) {
        int bestScore = minScoreExclusive;
        int bestX = centerWx, bestY = Integer.MIN_VALUE, bestZ = centerWz;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int p = 0; p < 21; p++) {
            int ox = (int) Math.round(hashSigned(seed + p * 31) * 21.0D);
            int oz = (int) Math.round(hashSigned(seed + p * 47 + 11) * 21.0D);
            int sx = centerWx + ox;
            int sz = centerWz + oz;
            if (!level.hasChunk(sx >> 4, sz >> 4)) {
                continue;
            }
            int topY = level.getHeight(Heightmap.Types.WORLD_SURFACE, sx, sz) - 1;
            if (topY <= level.getMinY()) {
                continue;
            }
            cursor.set(sx, topY + 1, sz);
            BiomeAtmosphereProfile prof = EntropicaBiomeAtmospheres.getForHolder(level.getBiome(cursor));
            if (prof == null || !prof.hasVolumetricThunderclouds()) {
                continue;
            }
            cursor.set(sx, topY, sz);
            int score = scoreConductorBlock(level.getBlockState(cursor));
            if (score > bestScore || (score > 0 && score == bestScore && topY > bestY)) {
                bestScore = score;
                bestX = sx;
                bestY = topY;
                bestZ = sz;
                if (score >= CONDUCTOR_PRIORITY_LIGHTNING_ROD) {
                    break;
                }
            }
        }
        return bestY == Integer.MIN_VALUE ? null : new BlockPos(bestX, bestY, bestZ);
    }

    public static boolean isWearingConductiveArmorWithoutCoil(Player player) {
        boolean metal = false;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack st = player.getItemBySlot(slot);
            if (st.isEmpty()) {
                continue;
            }
            String path = BuiltInRegistries.ITEM.getKey(st.getItem()).getPath();
            if (path.startsWith("iron_") || path.startsWith("golden_") || path.startsWith("chainmail_")) {
                metal = true;
                break;
            }
        }
        if (!metal || player.isShiftKeyDown()) {
            return false;
        }
        ItemStack feet = player.getItemBySlot(EquipmentSlot.FEET);
        if (!feet.isEmpty() && GALE_ANCHOR_CRAMPONS_ID.equals(BuiltInRegistries.ITEM.getKey(feet.getItem()))) {
            return false;
        }
        if (GROUNDING_COIL_ID.equals(BuiltInRegistries.ITEM.getKey(player.getOffhandItem().getItem()))) {
            return false;
        }
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty() && GROUNDING_COIL_ID.equals(BuiltInRegistries.ITEM.getKey(s.getItem()))) {
                return false;
            }
        }
        return true;
    }

    public static boolean isCarryingStormCapacitor(Player player) {
        if (player == null) {
            return false;
        }
        if (STORM_CAPACITOR_ID.equals(BuiltInRegistries.ITEM.getKey(player.getOffhandItem().getItem()))) {
            return true;
        }
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty() && STORM_CAPACITOR_ID.equals(BuiltInRegistries.ITEM.getKey(s.getItem()))) {
                return true;
            }
        }
        return false;
    }

    public static int hashInt(int n) {
        int h = n * 0x27d4eb2d;
        h ^= (h >>> 15);
        h *= 0x85ebca6b;
        h ^= (h >>> 13);
        return h & 0x7FFFFFFF;
    }

    public static double hash01(int n) {
        return hashInt(n) / (double) 0x7FFFFFFF;
    }

    public static double hashSigned(int n) {
        return hash01(n) * 2.0D - 1.0D;
    }
}
