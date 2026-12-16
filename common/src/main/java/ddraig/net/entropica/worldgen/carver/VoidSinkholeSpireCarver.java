package ddraig.net.entropica.worldgen.carver;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.carver.CarverConfiguration;
import net.minecraft.world.level.levelgen.carver.CarverDebugSettings;
import net.minecraft.world.level.levelgen.carver.CarvingContext;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.heightproviders.ConstantHeight;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Biome #42 ({@code 4.42 Void-Touched Grasslands}) Round Void Pit Chasm &amp; Towering Floating
 * Fragmented-Forest Megaspire Carver ({@code entropica:void_sinkhole_spire}).
 *
 * <p>Combines a {@code 12–21}-block-wide round {@code Void Stone}-sheathed pit chasm with a soaring,
 * multi-ribbed {@code 70–98}-block-tall floating cliff megaspire suspended directly overhead:</p>
 * <ol>
 *   <li><b>Round Void-Sheathed Pit Chasm</b>: Punches a {@code 12–21}-block circular chasm ({@code 34–56}
 *       blocks deep) straight into the prairie and seals {@code 360°} of its walls and bowl floor in
 *       {@code Void Stone}, {@code Fissured Void-Rock}, {@code Obsidian}, {@code Crying Obsidian}, and
 *       {@code Void Crystal} so aquifers never flood the pit.</li>
 *   <li><b>Towering Floating Fragmented-Forest Megaspire ({@code 70–98m} Tall)</b>: Hovering {@code 11–16}
 *       blocks of open sky above the round chasm, a clustered bundle of {@code 8} sheer fluted {@code Stone},
 *       {@code Andesite}, and {@code Tuff} vertical cliff ribs rises into split notched crag pinnacles, with
 *       regular {@code Grass Block} &amp; {@code Dirt} capping every stepped cliff shoulder and summit,
 *       cliff-perched {@code Eclipse-Ebony} and {@code Astral-Veil Willow} trees on wide ledges, and jagged
 *       asymmetric {@code Void Stone} &amp; {@code Void Crystal} root-fangs hanging over the pit below.</li>
 * </ol>
 */
public class VoidSinkholeSpireCarver extends WorldCarver<CarverConfiguration> {

    public static final ResourceKey<Biome> VOID_TOUCHED_GRASSLANDS_KEY = ResourceKey.create(
            Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_touched_grasslands")
    );

    private static final ResourceLocation VOID_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_stone");
    private static final ResourceLocation FISSURED_VOID_ROCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fissured_void_rock");
    private static final ResourceLocation VOID_CRYSTAL_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_crystal_block");
    private static final ResourceLocation NULL_CLOVER_TURF_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "null_clover_turf");
    private static final ResourceLocation ECLIPSE_EBONY_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "eclipse_ebony_log");
    private static final ResourceLocation ECLIPSE_EBONY_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "eclipse_ebony_leaves");
    private static final ResourceLocation ASTRAL_VEIL_WILLOW_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "astral_veil_willow_log");
    private static final ResourceLocation ASTRAL_VEIL_WILLOW_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "astral_veil_willow_leaves");

    private static final int CELL_CHUNKS = 3; // One candidate megaspire + round chasm per 48x48-block prairie cell

    private static final double[] BUTTRESS_HEIGHT_FRACS = {0.34D, 0.47D, 0.58D, 0.64D, 0.40D};

    public record SpireRibSpec(
            double offsetX,
            double offsetZ,
            double baseRadius,
            double topHeightFrac,
            int keelDrop,
            double phaseOffset
    ) {}

    public record SinkholeSpireSpec(
            double centerX,
            double centerZ,
            double holeRadius,     // 6.0..10.2 -> 12.0..20.4 blocks round chasm diameter!
            int sinkholeDepth,     // 34..56 blocks deep round chasm
            int hoverGap,          // +11..+16 blocks clear air gap between prairie & lowest hanging fang
            int spireBodyHeight,   // 56..82 blocks above waist (+ 15..18m hanging keel = 71..100m total spire height!)
            List<SpireRibSpec> ribs,
            long seed
    ) {
        public int maxKeelDrop() {
            int maxDrop = 14;
            for (SpireRibSpec r : this.ribs) {
                if (r.keelDrop() > maxDrop) {
                    maxDrop = r.keelDrop();
                }
            }
            return maxDrop;
        }
    }

    private static final class PerThreadCarveStamp {
        long lastChunkLong = Long.MIN_VALUE;
        int lastContextHash = 0;
        int lastChunkHash = 0;
    }

    private static final ThreadLocal<PerThreadCarveStamp> LAST_CARVE_STAMP =
            ThreadLocal.withInitial(PerThreadCarveStamp::new);

    public VoidSinkholeSpireCarver() {
        super(VoidBedrockFissureCarver.CODEC);
    }

    public VoidSinkholeSpireCarver(Codec<CarverConfiguration> codec) {
        super(VoidBedrockFissureCarver.CODEC);
    }

    public static CarverConfiguration createConfig(float probability) {
        return new CarverConfiguration(
                Mth.clamp(probability, 0.0F, 1.0F),
                ConstantHeight.of(VerticalAnchor.absolute(0)),
                ConstantFloat.of(1.0F),
                VerticalAnchor.aboveBottom(0),
                CarverDebugSettings.DEFAULT,
                HolderSet.empty()
        );
    }

    public static SinkholeSpireSpec buildSpec(
            double cx,
            double cz,
            double holeRadius,
            int sinkholeDepth,
            int hoverGap,
            int spireBodyHeight,
            long seed
    ) {
        double phase = (seed & 0xFFL) * 0.039D;
        double baseAng = VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0x7101L)) * (Math.PI * 2.0D);

        List<SpireRibSpec> ribs = new ArrayList<>(8);
        // Rib 0: Main soaring Fragmented-Forest crag pinnacle (100% height, deep central Void-tipped root fang)
        ribs.add(new SpireRibSpec(
                Math.cos(baseAng + Math.PI) * (holeRadius * 0.18D),
                Math.sin(baseAng + Math.PI) * (holeRadius * 0.18D),
                holeRadius * 0.40D,
                1.00D,
                17,
                phase
        ));
        // Rib 1: Tall notched sister crag needle (85% height, offset 0.60*R -> open sky-cleft notch between twin peaks!)
        ribs.add(new SpireRibSpec(
                Math.cos(baseAng) * (holeRadius * 0.60D),
                Math.sin(baseAng) * (holeRadius * 0.60D),
                holeRadius * 0.26D,
                0.85D,
                12,
                phase + 1.7D
        ));
        // Rib 2: Secondary crag spirelet (73% height -> multi-pinnacle Fragmented-Forest crown!)
        ribs.add(new SpireRibSpec(
                Math.cos(baseAng + 1.85D) * (holeRadius * 0.56D),
                Math.sin(baseAng + 1.85D) * (holeRadius * 0.56D),
                holeRadius * 0.25D,
                0.73D,
                11,
                phase + 3.1D
        ));
        // Ribs 3..7: Five sheer-walled outer cliff buttresses stepping down around the chasm footprint
        for (int i = 0; i < 5; i++) {
            long h1 = VoidFissureLocator.mix64(seed ^ (0x7200L + i * 37L));
            double ang = baseAng + 0.55D + i * (Math.PI * 2.0D / 5.0D) + (VoidFissureLocator.unitDouble(h1) - 0.5D) * 0.28D;
            double distOff = holeRadius * (0.54D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(h1 ^ 0x11L)) * 0.18D);
            double ox = Math.cos(ang) * distOff;
            double oz = Math.sin(ang) * distOff;
            double brad = holeRadius * (0.28D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(h1 ^ 0x22L)) * 0.09D);
            int kdrop = 7 + (int) Math.floor(VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(h1 ^ 0x33L)) * 7.0D);
            double rph = VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(h1 ^ 0x44L)) * (Math.PI * 2.0D);
            ribs.add(new SpireRibSpec(ox, oz, brad, BUTTRESS_HEIGHT_FRACS[i], kdrop, rph));
        }

        return new SinkholeSpireSpec(cx, cz, holeRadius, sinkholeDepth, hoverGap, spireBodyHeight, List.copyOf(ribs), seed);
    }

    @Override
    public int getRange() {
        return 3;
    }

    @Override
    public boolean isStartChunk(CarverConfiguration config, RandomSource random) {
        return config != null && config.probability > 0.0F;
    }

    @Override
    public boolean carve(
            @Nullable CarvingContext context,
            CarverConfiguration config,
            ChunkAccess chunk,
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            RandomSource random,
            @Nullable Aquifer aquifer,
            ChunkPos originChunkPos,
            @Nullable CarvingMask carvingMask
    ) {
        if (config == null || config.probability <= 0.0F) {
            return false;
        }

        if (context != null && context.randomState() != null) {
            ChunkPos cpos = chunk.getPos();
            if (Math.abs(originChunkPos.x - cpos.x) > 3 || Math.abs(originChunkPos.z - cpos.z) > 3) {
                return false;
            }
            PerThreadCarveStamp stamp = LAST_CARVE_STAMP.get();
            long targetLong = cpos.toLong();
            int ctxHash = System.identityHashCode(context);
            int chkHash = System.identityHashCode(chunk);
            if (stamp.lastChunkLong == targetLong
                    && stamp.lastContextHash == ctxHash
                    && stamp.lastChunkHash == chkHash) {
                return false;
            }
            stamp.lastChunkLong = targetLong;
            stamp.lastContextHash = ctxHash;
            stamp.lastChunkHash = chkHash;

            long worldSeed = VoidFissureLocator.resolveCanonicalSeed(context.randomState(), 0L);
            List<SinkholeSpireSpec> specs = findSpecsReachingChunk(worldSeed, cpos.x, cpos.z, config.probability);
            boolean carvedAny = false;
            for (SinkholeSpireSpec spec : specs) {
                if (hasConflictingSurfaceLandmark(chunk, spec)) {
                    continue;
                }
                if (carveSinkholeAndSpire(spec, chunk, biomeGetter, true, carvingMask)) {
                    carvedAny = true;
                }
            }
            return carvedAny;
        }

        // Headless test mode when CarvingContext is null: synthesize deterministic round chasm + towering Fragmented-Forest megaspire!
        long seed = random != null ? random.nextLong() : (originChunkPos.toLong() ^ 0x420051B407E5L);
        double radius = 6.2D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0xA11CE5L)) * 2.4D;
        int depth = 34 + (int) Math.floor(VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0xB22DF6L)) * 16.0D);
        int hoverGap = 12 + (int) Math.floor(VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0xC33E07L)) * 4.0D);
        int spireHeight = 60 + (int) Math.floor(VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0xD44F18L)) * 18.0D);
        SinkholeSpireSpec spec = buildSpec(
                originChunkPos.getMiddleBlockX() + 0.5D,
                originChunkPos.getMiddleBlockZ() + 0.5D,
                radius,
                depth,
                hoverGap,
                spireHeight,
                seed
        );
        return carveSinkholeAndSpire(spec, chunk, biomeGetter, false, carvingMask);
    }

    public static List<SinkholeSpireSpec> findSpecsReachingChunk(
            long worldSeed,
            int chunkX,
            int chunkZ,
            float probability
    ) {
        int baseCellX = Math.floorDiv(chunkX, CELL_CHUNKS);
        int baseCellZ = Math.floorDiv(chunkZ, CELL_CHUNKS);
        double chunkMidX = chunkX * 16.0D + 8.0D;
        double chunkMidZ = chunkZ * 16.0D + 8.0D;
        List<SinkholeSpireSpec> list = new ArrayList<>(4);

        for (int dcx = -1; dcx <= 1; dcx++) {
            for (int dcz = -1; dcz <= 1; dcz++) {
                int cellX = baseCellX + dcx;
                int cellZ = baseCellZ + dcz;
                long cellHash = VoidFissureLocator.mix64(
                        worldSeed ^ (cellX * 0x9E3779B97F4A7C15L) ^ (cellZ * 0xBF58476D1CE4E5B9L) ^ 0x42425350495245L);
                if (VoidFissureLocator.unitDouble(cellHash) >= probability) {
                    continue;
                }
                int cellMinX = cellX * CELL_CHUNKS * 16;
                int cellMinZ = cellZ * CELL_CHUNKS * 16;
                int span = CELL_CHUNKS * 16;
                double cx = cellMinX + 12.0D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(cellHash ^ 0x1111L)) * (span - 24.0D);
                double cz = cellMinZ + 12.0D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(cellHash ^ 0x2222L)) * (span - 24.0D);
                double holeRadius = 6.2D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(cellHash ^ 0x3333L)) * 4.0D; // 12.4..20.4m round chasm diameter!
                if (Math.hypot(chunkMidX - cx, chunkMidZ - cz) > holeRadius + 18.5D) {
                    continue;
                }
                int depth = 34 + (int) Math.floor(VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(cellHash ^ 0x4444L)) * 22.0D);
                int hoverGap = 11 + (int) Math.floor(VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(cellHash ^ 0x5555L)) * 6.0D);
                int spireHeight = 58 + (int) Math.floor(VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(cellHash ^ 0x6666L)) * 24.0D);
                list.add(buildSpec(cx, cz, holeRadius, depth, hoverGap, spireHeight, cellHash));
            }
        }
        return list;
    }

    private static boolean hasConflictingSurfaceLandmark(ChunkAccess chunk, SinkholeSpireSpec spec) {
        try {
            Map<Structure, LongSet> refs = chunk.getAllReferences();
            if (refs == null || refs.isEmpty()) {
                return false;
            }
            int specChunkX = Mth.floor(spec.centerX()) >> 4;
            int specChunkZ = Mth.floor(spec.centerZ()) >> 4;
            for (Map.Entry<Structure, LongSet> entry : refs.entrySet()) {
                Structure st = entry.getKey();
                if (st == null || entry.getValue() == null || entry.getValue().isEmpty()) {
                    continue;
                }
                String stClass = st.getClass().getSimpleName();
                if (!stClass.contains("VoidGrasslandsNullObservatory")
                        && !stClass.contains("VoidSodIslandHomestead")
                        && !stClass.contains("VoidTwinPhaseWaystation")) {
                    continue;
                }
                for (long packed : entry.getValue()) {
                    int rcx = ChunkPos.getX(packed);
                    int rcz = ChunkPos.getZ(packed);
                    if (Math.abs(rcx - specChunkX) <= 2 && Math.abs(rcz - specChunkZ) <= 2) {
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public boolean carveSinkholeAndSpire(
            SinkholeSpireSpec spec,
            ChunkAccess chunk,
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            boolean checkLiveChunkBiome,
            @Nullable CarvingMask carvingMask
    ) {
        ChunkPos targetPos = chunk.getPos();
        if (Math.hypot(targetPos.getMiddleBlockX() - spec.centerX(), targetPos.getMiddleBlockZ() - spec.centerZ()) > spec.holeRadius() + 18.5D) {
            return false;
        }

        int minY = chunk.getMinY();
        int maxY = minY + chunk.getHeight() - 1;

        BlockState airState = Blocks.AIR.defaultBlockState();
        BlockState voidStone = resolveBlock(VOID_STONE_ID, Blocks.DEEPSLATE).defaultBlockState();
        BlockState fissuredVoidRock = resolveBlock(FISSURED_VOID_ROCK_ID, Blocks.CRYING_OBSIDIAN).defaultBlockState();
        BlockState obsidian = Blocks.OBSIDIAN.defaultBlockState();
        BlockState cryingObsidian = Blocks.CRYING_OBSIDIAN.defaultBlockState();
        BlockState voidCrystal = resolveBlock(VOID_CRYSTAL_BLOCK_ID, Blocks.AMETHYST_BLOCK).defaultBlockState();
        BlockState grassBlock = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState ebonyLog = withVerticalAxis(resolveBlock(ECLIPSE_EBONY_LOG_ID, Blocks.DARK_OAK_LOG).defaultBlockState());
        BlockState ebonyLeaves = withPersistentLeaves(resolveBlock(ECLIPSE_EBONY_LEAVES_ID, Blocks.DARK_OAK_LEAVES).defaultBlockState());
        BlockState willowLog = withVerticalAxis(resolveBlock(ASTRAL_VEIL_WILLOW_LOG_ID, Blocks.SPRUCE_LOG).defaultBlockState());
        BlockState willowLeaves = withPersistentLeaves(resolveBlock(ASTRAL_VEIL_WILLOW_LEAVES_ID, Blocks.AZALEA_LEAVES).defaultBlockState());

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        boolean carvedAny = false;
        double phase = (spec.seed() & 0xFFL) * 0.039D;

        int baseX = targetPos.getMinBlockX();
        int baseZ = targetPos.getMinBlockZ();
        int maxKeelDrop = spec.maxKeelDrop();
        List<SpireRibSpec> ribs = spec.ribs();

        int[][] spireLedgeTopY = new int[16][16];
        for (int i = 0; i < 16; i++) {
            Arrays.fill(spireLedgeTopY[i], Integer.MIN_VALUE);
        }

        IntSet placedSpireYs = new IntArraySet(128);

        for (int lx = 0; lx < 16; lx++) {
            int wx = baseX + lx;
            for (int lz = 0; lz < 16; lz++) {
                int wz = baseZ + lz;
                double dx = (wx + 0.5D) - spec.centerX();
                double dz = (wz + 0.5D) - spec.centerZ();
                double dist = Math.hypot(dx, dz);

                double angle = Math.atan2(dz, dx);
                double flute = Math.sin(angle * 3.0D + phase) * 0.45D
                        + Math.cos(angle * 5.0D - phase * 1.3D) * 0.24D;
                double rimRadius = Math.max(4.6D, spec.holeRadius() + flute);
                double collarWidth = 3.2D;

                if (dist > Math.max(rimRadius + collarWidth + 0.6D, spec.holeRadius() + 4.2D)) {
                    continue;
                }

                int topY = findNaturalGroundTopY(chunk, cursor, wx, wz, minY, maxY);
                if (topY <= minY + 12) {
                    continue;
                }

                // Do not carve through rivers/lakes
                cursor.set(wx, topY + 1, wz);
                if (!chunk.getBlockState(cursor).getFluidState().isEmpty()) {
                    continue;
                }

                if (!isVoidGrasslandsColumn(chunk, biomeGetter, checkLiveChunkBiome, wx, topY, wz)) {
                    continue;
                }

                // -------------------------------------------------------------------------
                // 1. TOWERING FLOATING FRAGMENTED-FOREST MEGASPIRE DIRECTLY OVERHEAD!
                //    (70-98m tall multi-ribbed sheer Stone cliff, Clover-Turf shelves & hanging root fangs)
                // -------------------------------------------------------------------------
                if (dist <= spec.holeRadius() + 4.0D) {
                    int waistY = topY + spec.hoverGap() + maxKeelDrop;
                    int colMinY = Math.max(topY + 6, waistY - maxKeelDrop - 1);
                    int colMaxY = Math.min(maxY - 8, waistY + spec.spireBodyHeight() + 1);
                    placedSpireYs.clear();
                    int colLowest = Integer.MAX_VALUE;
                    int colHighest = Integer.MIN_VALUE;

                    for (int y = colMinY; y <= colMaxY; y++) {
                        for (int rIdx = 0; rIdx < ribs.size(); rIdx++) {
                            SpireRibSpec rib = ribs.get(rIdx);
                            int ribTopY = Math.min(maxY - 8, waistY + (int) Math.round(spec.spireBodyHeight() * rib.topHeightFrac()));
                            int ribBotY = waistY - rib.keelDrop();
                            if (y < ribBotY || y > ribTopY) {
                                continue;
                            }

                            double rdx = (wx + 0.5D) - (spec.centerX() + rib.offsetX());
                            double rdz = (wz + 0.5D) - (spec.centerZ() + rib.offsetZ());
                            double rdist = Math.hypot(rdx, rdz);
                            if (rdist > rib.baseRadius() + 1.8D) {
                                continue;
                            }

                            double rang = Math.atan2(rdz, rdx);
                            double rFlute = Math.sin(rang * 3.0D + rib.phaseOffset()) * 0.44D
                                    + Math.cos(rang * 4.0D - rib.phaseOffset() * 1.3D) * 0.28D;

                            double effR;
                            if (y >= waistY) {
                                double uH = (double) (y - waistY) / Math.max(1.0D, (double) (ribTopY - waistY));
                                double taper = 1.0D - 0.34D * Math.pow(uH, 1.65D);
                                double dNeck = (uH - 0.68D) / 0.10D;
                                double dHead = (uH - 0.82D) / 0.08D;
                                double neckSwell = -0.13D * Math.exp(-dNeck * dNeck) + 0.11D * Math.exp(-dHead * dHead);
                                int tierIdx = (y - waistY) / 13;
                                double tierStep = (VoidFissureLocator.unitDouble(
                                        VoidFissureLocator.mix64(spec.seed() ^ (rIdx * 997L + tierIdx * 131L))) - 0.48D) * 0.65D;
                                effR = rib.baseRadius() * Math.max(0.18D, taper + neckSwell)
                                        + rFlute * (1.0D - 0.35D * uH)
                                        + tierStep * (1.0D - 0.40D * uH);
                                if (uH > 0.86D) {
                                    effR *= Math.max(0.20D, 1.0D - (uH - 0.86D) * 4.6D);
                                }
                            } else {
                                double kFrac = (double) (waistY - y) / Math.max(1.0D, (double) rib.keelDrop());
                                effR = rib.baseRadius() * (1.0D - 0.84D * Math.pow(kFrac, 0.82D))
                                        + rFlute * (1.0D - 0.65D * kFrac);
                            }

                            if (rdist <= effR) {
                                placedSpireYs.add(y);
                                if (y < colLowest) {
                                    colLowest = y;
                                }
                                if (y > colHighest) {
                                    colHighest = y;
                                }
                                break;
                            }
                        }
                    }

                    if (!placedSpireYs.isEmpty()) {
                        spireLedgeTopY[lx][lz] = colHighest;
                        for (int y = colLowest; y <= colHighest; y++) {
                            if (!placedSpireYs.contains(y)) {
                                continue;
                            }
                            cursor.set(wx, y, wz);
                            BlockState curSky = chunk.getBlockState(cursor);
                            if (!curSky.isAir() && VoidBedrockFissureCarver.isProtectedStructureBlock(curSky)) {
                                continue;
                            }

                            boolean exposedSkyAbove = !placedSpireYs.contains(y + 1) && (y >= waistY - 1);
                            boolean underLedgeDirt = !exposedSkyAbove
                                    && ((!placedSpireYs.contains(y + 2) && placedSpireYs.contains(y + 1))
                                        || (!placedSpireYs.contains(y + 3) && placedSpireYs.contains(y + 2) && placedSpireYs.contains(y + 1) && placedSpireYs.contains(y - 1)))
                                    && (y >= waistY - 1);

                            BlockState spireBlock;
                            if (y == colLowest && dist < 1.85D && y <= waistY - (maxKeelDrop - 3)) {
                                spireBlock = voidCrystal; // Glowing Singularity anchor tip at the lowest torn keel fang!
                            } else if (y <= colLowest + 3 && y < waistY - 4) {
                                spireBlock = VoidBedrockFissureCarver.pickSurfaceRimVoidStone(
                                        spec.seed(), wx, y, wz, voidStone, fissuredVoidRock);
                            } else if (exposedSkyAbove) {
                                spireBlock = grassBlock;
                            } else if (underLedgeDirt) {
                                spireBlock = dirt;
                            } else {
                                int band = Math.floorMod(y + (int) Math.round(Math.sin(wx * 0.22D + wz * 0.18D) * 2.0D), 12);
                                spireBlock = (band == 0 || band == 5) ? andesite : ((band == 9) ? tuff : stone);
                            }
                            chunk.setBlockState(cursor, spireBlock);
                            carvedAny = true;
                        }
                    }
                }

                // -------------------------------------------------------------------------
                // 2. ROUND 12-21m PIT CHASM UNDERNEATH + WATERTIGHT `VOID STONE` SHEATH!
                // -------------------------------------------------------------------------
                if (dist <= rimRadius + collarWidth + 0.6D) {
                    int bottomY = Math.max(minY + 6, topY - spec.sinkholeDepth());
                    int floorSealBottomY = Math.max(minY + 2, bottomY - 3);
                    double verticalSpan = Math.max(12.0D, (double) (topY - bottomY));

                    for (int y = topY; y >= floorSealBottomY; y--) {
                        cursor.set(wx, y, wz);
                        BlockState existing = chunk.getBlockState(cursor);
                        if (existing.is(Blocks.BEDROCK) || VoidBedrockFissureCarver.isProtectedStructureBlock(existing)) {
                            continue;
                        }

                        double depthFrac = Mth.clamp((double) (topY - y) / verticalSpan, 0.0D, 1.0D);
                        double innerRadiusAtY = rimRadius * Mth.lerp(depthFrac, 1.0D, 0.80D)
                                + Math.sin(y * 0.22D + phase) * 0.25D;

                        if (y >= bottomY && dist <= innerRadiusAtY) {
                            if (!existing.isAir()) {
                                chunk.setBlockState(cursor, airState);
                                if (carvingMask != null) {
                                    carvingMask.set(lx, y, lz);
                                }
                                carvedAny = true;
                            }
                            continue;
                        }

                        boolean inWallCollar = (y >= bottomY && dist <= innerRadiusAtY + collarWidth);
                        boolean inFloorBowl = (y < bottomY && dist <= innerRadiusAtY + collarWidth);
                        if (inWallCollar || inFloorBowl) {
                            // Keep outer prairie clover sod clean right up to the 1.7m rocky Void-Stone lip!
                            if (y == topY && dist > innerRadiusAtY + 1.7D && existing.getFluidState().isEmpty()) {
                                continue;
                            }
                            boolean isFluid = !existing.getFluidState().isEmpty();
                            if (isFluid || VoidBedrockFissureCarver.isReplaceableStrataHost(existing)) {
                                BlockState lining = (y >= topY - 3)
                                        ? VoidBedrockFissureCarver.pickSurfaceRimVoidStone(
                                                spec.seed(), wx, y, wz, voidStone, fissuredVoidRock)
                                        : VoidBedrockFissureCarver.pickVoidRiftStrata(
                                                spec.seed(), wx, y, wz,
                                                voidStone, fissuredVoidRock, obsidian, cryingObsidian, voidCrystal);
                                chunk.setBlockState(cursor, lining);
                                carvedAny = true;
                            }
                        }
                    }
                }
            }
        }

        // -------------------------------------------------------------------------
        // 3. CLIFF-PERCHED TREES ON STEPPED BUTTRESS SHELVES (Fragmented-Forest Signature!)
        //    Clamped strictly within [2..13]x[2..13] of the owning chunk so 0 leaves ever clip!
        // -------------------------------------------------------------------------
        int[] treeRibIndices = {3, 5, 6};
        for (int rIdx : treeRibIndices) {
            if (rIdx >= ribs.size()) {
                continue;
            }
            SpireRibSpec rib = ribs.get(rIdx);
            int rawTx = (int) Math.round(spec.centerX() + rib.offsetX() * 0.85D);
            int rawTz = (int) Math.round(spec.centerZ() + rib.offsetZ() * 0.85D);
            if (rawTx < baseX || rawTx > baseX + 15 || rawTz < baseZ || rawTz > baseZ + 15) {
                continue;
            }
            int tlx = Mth.clamp(rawTx - baseX, 2, 13);
            int tlz = Mth.clamp(rawTz - baseZ, 2, 13);
            int ledgeY = spireLedgeTopY[tlx][tlz];
            if (ledgeY <= minY + 20 || ledgeY >= maxY - 12) {
                continue;
            }
            int twx = baseX + tlx;
            int twz = baseZ + tlz;
            cursor.set(twx, ledgeY, twz);
            if (!chunk.getBlockState(cursor).is(Blocks.GRASS_BLOCK)) {
                continue;
            }
            cursor.set(twx, ledgeY + 2, twz);
            if (!chunk.getBlockState(cursor).isAir()) {
                continue;
            }

            boolean isWillow = (rIdx == 5);
            BlockState logState = isWillow ? willowLog : ebonyLog;
            BlockState leafState = isWillow ? willowLeaves : ebonyLeaves;
            int trunkH = 5 + (rIdx & 1);

            for (int dy = 1; dy <= trunkH; dy++) {
                cursor.set(twx, ledgeY + dy, twz);
                if (chunk.getBlockState(cursor).isAir()) {
                    chunk.setBlockState(cursor, logState);
                    carvedAny = true;
                }
            }
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    for (int dy = trunkH - 1; dy <= trunkH + 1; dy++) {
                        if (Math.abs(dx) + Math.abs(dz) + Math.abs(dy - trunkH) <= 3) {
                            cursor.set(twx + dx, ledgeY + dy, twz + dz);
                            if (chunk.getBlockState(cursor).isAir()) {
                                chunk.setBlockState(cursor, leafState);
                            }
                        }
                    }
                }
            }
        }

        return carvedAny;
    }

    /**
     * Finds the true natural prairie surface Y by scanning upward from solid subterranean strata until
     * encountering {@code >= 8} consecutive air blocks — completely immune to overhanging floating megaspires!
     */
    private static int findNaturalGroundTopY(
            ChunkAccess chunk,
            BlockPos.MutableBlockPos cursor,
            int wx,
            int wz,
            int minY,
            int maxY
    ) {
        int startY = Math.max(minY + 12, 36);
        int limitY = Math.min(maxY - 8, 190);
        int lastSolidGroundY = Integer.MIN_VALUE;
        int airRun = 0;

        for (int y = startY; y <= limitY; y++) {
            cursor.set(wx, y, wz);
            BlockState st = chunk.getBlockState(cursor);
            if (st.isAir() || st.is(Blocks.SNOW) || st.getBlock() instanceof LeavesBlock || isTreeLogBlock(st)) {
                if (lastSolidGroundY != Integer.MIN_VALUE) {
                    airRun++;
                    if (airRun >= 8) {
                        return lastSolidGroundY;
                    }
                }
            } else if (st.getFluidState().isEmpty()) {
                lastSolidGroundY = y;
                airRun = 0;
            } else {
                // Surface water/fluid column
                lastSolidGroundY = y - 1;
                airRun = 0;
            }
        }
        if (lastSolidGroundY != Integer.MIN_VALUE) {
            return lastSolidGroundY;
        }

        for (int y = Math.min(maxY, 120); y >= minY; y--) {
            cursor.set(wx, y, wz);
            BlockState st = chunk.getBlockState(cursor);
            if (!st.isAir() && st.getFluidState().isEmpty() && !st.is(Blocks.SNOW)) {
                return y;
            }
        }
        return minY;
    }

    private static boolean isTreeLogBlock(BlockState st) {
        String path = BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath();
        return path.endsWith("_log") || path.endsWith("_wood");
    }

    private static BlockState withVerticalAxis(BlockState state) {
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            return state.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        }
        return state;
    }

    private static BlockState withPersistentLeaves(BlockState state) {
        if (state.hasProperty(LeavesBlock.PERSISTENT)) {
            state = state.setValue(LeavesBlock.PERSISTENT, Boolean.TRUE);
        }
        if (state.hasProperty(LeavesBlock.DISTANCE)) {
            state = state.setValue(LeavesBlock.DISTANCE, 1);
        }
        return state;
    }

    private static boolean isVoidGrasslandsColumn(
            ChunkAccess chunk,
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            boolean checkLiveChunkBiome,
            int wx,
            int topY,
            int wz
    ) {
        if (checkLiveChunkBiome) {
            Holder<Biome> h = chunk.getNoiseBiome(wx >> 2, topY >> 2, wz >> 2);
            return matchesVoidGrasslands(h);
        }
        if (biomeGetter == null) {
            return true;
        }
        return matchesVoidGrasslands(biomeGetter.apply(new BlockPos(wx, topY, wz)));
    }

    private static boolean matchesVoidGrasslands(@Nullable Holder<Biome> holder) {
        if (holder == null) {
            return true;
        }
        if (holder.is(VOID_TOUCHED_GRASSLANDS_KEY)) {
            return true;
        }
        Optional<ResourceKey<Biome>> keyOpt = holder.unwrapKey();
        return keyOpt.isPresent() && "void_touched_grasslands".equals(keyOpt.get().location().getPath());
    }

    private static Block resolveBlock(ResourceLocation id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }
}
