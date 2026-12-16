package ddraig.net.entropica.worldgen.carver;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.config.EntropicaConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.carver.CarverConfiguration;
import net.minecraft.world.level.levelgen.carver.CarverDebugSettings;
import net.minecraft.world.level.levelgen.carver.CarvingContext;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.heightproviders.ConstantHeight;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Function;

/**
 * Glaciated Horn &amp; Knife-Edge Arete World Carver ({@code entropica:alpine_horn_arete}).
 *
 * <p>Sculpts towering, asymmetric glaciated mountain horns and sinuous serrated knife-edge arete
 * ridges across Biome #35 ({@code 3.35 Aura Alpine}), building natural tilted alpine rock strata
 * upward along converging ridges while undercutting concave cirque headwalls between ribs and
 * feathering smoothly across biome margins without abrupt boundary steps.</p>
 */
public class AlpineHornAreteCarver extends WorldCarver<CarverConfiguration> {

    private static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    private static final ResourceLocation ZEPHYR_ICE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_ice");

    private static final int BIOME_PROBE_Y = 144;

    public static final Codec<CarverConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter(c -> c.probability),
            HeightProvider.CODEC.optionalFieldOf("y", ConstantHeight.of(VerticalAnchor.absolute(0))).forGetter(c -> c.y),
            FloatProvider.CODEC.optionalFieldOf("yScale", ConstantFloat.of(1.0F)).forGetter(c -> c.yScale),
            VerticalAnchor.CODEC.optionalFieldOf("lava_level", VerticalAnchor.aboveBottom(0)).forGetter(c -> c.lavaLevel),
            CarverDebugSettings.CODEC.optionalFieldOf("debug_settings", CarverDebugSettings.DEFAULT).forGetter(c -> c.debugSettings),
            RegistryCodecs.homogeneousList(Registries.BLOCK).optionalFieldOf("replaceable", HolderSet.empty()).forGetter(c -> c.replaceable)
    ).apply(instance, CarverConfiguration::new));

    private static final class PerThreadCarveStamp {
        long lastChunkLong = Long.MIN_VALUE;
        int lastContextHash = 0;
        int lastChunkHash = 0;
    }

    private static final ThreadLocal<PerThreadCarveStamp> LAST_CARVE_STAMP =
            ThreadLocal.withInitial(PerThreadCarveStamp::new);

    public AlpineHornAreteCarver() {
        super(CODEC);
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

    @Override
    public int getRange() {
        return 2;
    }

    @Override
    public boolean isStartChunk(CarverConfiguration config, RandomSource random) {
        return config != null && config.probability > 0.0F && EntropicaConfig.ENABLE_ALPINE_VALLEY_CARVERS.get();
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
        if (config == null || config.probability <= 0.0F || !EntropicaConfig.ENABLE_ALPINE_VALLEY_CARVERS.get()) {
            return false;
        }

        if (context != null && context.randomState() != null) {
            ChunkPos cpos = chunk.getPos();
            if (Math.abs(originChunkPos.x - cpos.x) > 2 || Math.abs(originChunkPos.z - cpos.z) > 2) {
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

            RandomState rs = context.randomState();
            long worldSeed = AlpinePeakLandformLocator.resolveCanonicalSeed(rs, 0L);
            List<AlpinePeakLandformLocator.PeakMassifSpec> massifs =
                    AlpinePeakLandformLocator.findMassifsReachingChunk(
                            worldSeed, cpos.x, cpos.z, config.probability);
            if (massifs.isEmpty()) {
                return false;
            }
            return carveMassifsInChunk(
                    massifs, worldSeed, System.identityHashCode(rs), chunk, biomeGetter, true, carvingMask);
        }

        // Headless unit-test synthesis when CarvingContext is null
        long seed = random != null ? random.nextLong() : (originChunkPos.toLong() ^ 0x35A1914E01L);
        AlpinePeakLandformLocator.PeakMassifSpec synthetic =
                AlpinePeakLandformLocator.createSyntheticMassif(originChunkPos.x, originChunkPos.z, seed);
        return carveMassifsInChunk(List.of(synthetic), seed, 0, chunk, biomeGetter, false, carvingMask);
    }

    public boolean carveMassifsInChunk(
            List<AlpinePeakLandformLocator.PeakMassifSpec> massifs,
            ChunkAccess chunk,
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            @Nullable CarvingMask carvingMask
    ) {
        return carveMassifsInChunk(massifs, 0L, 0, chunk, biomeGetter, false, carvingMask);
    }

    private boolean carveMassifsInChunk(
            List<AlpinePeakLandformLocator.PeakMassifSpec> massifs,
            long worldSeed,
            int contextId,
            ChunkAccess chunk,
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            boolean hasLiveChunkBiomes,
            @Nullable CarvingMask carvingMask
    ) {
        if (massifs == null || massifs.isEmpty()) {
            return false;
        }

        double[][] cornerWeights = AlpinePeakLandformLocator.getOrBuildChunkBiomeFeatherGrid(
                worldSeed, contextId, chunk, biomeGetter, hasLiveChunkBiomes,
                AlpinePeakLandformLocator.HORN_ARETE_BIOMES, BIOME_PROBE_Y);
        if (cornerWeights == null) {
            return false;
        }
        boolean fullChunkBiome = (cornerWeights == AlpinePeakLandformLocator.FULL_BIOME_WEIGHT_SENTINEL);

        ChunkPos cpos = chunk.getPos();
        int minY = chunk.getMinY();
        int maxY = minY + chunk.getHeight() - 1;
        int safeCeilingY = Math.max(96, maxY - 13);
        int baseX = cpos.getMinBlockX();
        int baseZ = cpos.getMinBlockZ();

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState diorite = Blocks.DIORITE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState grassBlock = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();

        BlockState aegisStone = AlpineGlacialValleyCarver.resolveBlock(AEGIS_PLATED_STONE_ID, Blocks.TUFF).defaultBlockState();
        BlockState zephyrIce = AlpineGlacialValleyCarver.resolveBlock(ZEPHYR_ICE_ID, Blocks.PACKED_ICE).defaultBlockState();

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos neighborCursor = new BlockPos.MutableBlockPos();
        boolean modifiedAny = false;

        for (int lx = 0; lx < 16; lx++) {
            int wx = baseX + lx;
            double bx = wx + 0.5D;
            for (int lz = 0; lz < 16; lz++) {
                int wz = baseZ + lz;
                double bz = wz + 0.5D;

                double biomeWeight = fullChunkBiome
                        ? 1.0D
                        : AlpinePeakLandformLocator.sampleBiomeFeatherWeight(cornerWeights, lx, lz);
                if (biomeWeight <= 0.002D) {
                    continue;
                }

                int hmY = minY;
                try {
                    hmY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, lx, lz);
                } catch (Throwable ignored) {
                }
                int scanStartY = (hmY > minY + 32) ? Math.min(maxY, hmY + 4) : Math.min(maxY, 272);
                int rawTopY = findColumnTopSolidY(chunk, cursor, wx, wz, minY, scanStartY);
                if (rawTopY <= 92) {
                    continue;
                }

                AlpinePeakLandformLocator.PeakColumnSample sample =
                        AlpinePeakLandformLocator.evaluatePeakColumn(massifs, bx, bz, rawTopY, maxY);
                if (!sample.modified() || sample.targetTopY() == rawTopY) {
                    continue;
                }

                int featheredTargetY = biomeWeight >= 0.999D
                        ? sample.targetTopY()
                        : (int) Math.round(Mth.lerp(biomeWeight, (double) rawTopY, (double) sample.targetTopY()));
                int targetTopY = Mth.clamp(featheredTargetY, minY + 14, safeCeilingY);
                if (targetTopY == rawTopY) {
                    continue;
                }

                AlpinePeakLandformLocator.PeakMassifSpec winningSpec = findMatchingSpec(massifs, sample.massifSeed());
                double effectiveHeightU = sample.normalizedHeightU() * biomeWeight;
                boolean crestZone = sample.crestZone() && biomeWeight >= 0.60D && targetTopY > rawTopY;
                boolean steepCirqueFace = !crestZone
                        && (targetTopY < rawTopY || (sample.steepCirqueFace() && effectiveHeightU >= 0.22D));
                boolean gentleShoulder = !crestZone && !steepCirqueFace;
                boolean leewardCornice = crestZone && winningSpec.isLeewardCorniceSide(bx, bz);

                long mSeed = sample.massifSeed();
                double patchN = AlpinePeakLandformLocator.fbmQuintic2D(wx * 0.085D, wz * 0.085D, mSeed ^ 0x24A91BC3L);
                double fineN = AlpinePeakLandformLocator.quinticNoise2D(wx * 0.23D, wz * 0.23D, mSeed ^ 0x67E15D29L);
                double strataWarp = AlpinePeakLandformLocator.quinticNoise2D(wx * 0.048D, wz * 0.048D, mSeed ^ 0x4B82F197L) * 4.2D;
                double corniceN = leewardCornice
                        ? AlpinePeakLandformLocator.quinticNoise2D(wx * 0.14D, wz * 0.14D, mSeed ^ 0x8F13C5A7L)
                        : -1.0D;

                double dipAngle = (mSeed & 0xFFL) * (Math.PI * 2.0D / 256.0D);
                double dipSlope = 0.16D + (((mSeed >>> 8) & 0x3FL) / 63.0D) * 0.14D;
                double dipOffset = ((wx - winningSpec.centerX()) * Math.cos(dipAngle)
                        + (wz - winningSpec.centerZ()) * Math.sin(dipAngle)) * dipSlope + strataWarp;
                int soilDepth = (patchN > 0.05D) ? 3 : 2;

                if (targetTopY > rawTopY) {
                    // 1. Upward horn & knife-edge arete sculpting: place targetTopY first so ProtoChunk heightmaps
                    // jump straight to targetTopY + 1 in a single update, and skip getBlockState in known sky air
                    int buildStartY = Math.max(minY + 4, Math.min(rawTopY - 3, targetTopY - 6));
                    for (int y = targetTopY; y >= buildStartY; y--) {
                        cursor.set(wx, y, wz);
                        if (y <= rawTopY + 1) {
                            BlockState existing = chunk.getBlockState(cursor);
                            if (existing.is(Blocks.BEDROCK) || AlpineGlacialValleyCarver.isProtectedBlock(existing)) {
                                continue;
                            }
                        }
                        int depthFromTop = targetTopY - y;
                        BlockState placed = pickHornStrataBlock(
                                wx, y, wz, targetTopY, depthFromTop, soilDepth,
                                crestZone, steepCirqueFace, gentleShoulder, leewardCornice,
                                dipOffset, patchN, fineN, corniceN,
                                grassBlock, dirt, coarseDirt,
                                stone, andesite, diorite, calcite, aegisStone, zephyrIce
                        );
                        chunk.setBlockState(cursor, placed, 0);
                        modifiedAny = true;
                    }

                    if (targetTopY + 1 <= maxY && targetTopY + 1 <= rawTopY + 2) {
                        cursor.set(wx, targetTopY + 1, wz);
                        BlockState above = chunk.getBlockState(cursor);
                        if (above.is(Blocks.SNOW) || above.is(Blocks.POWDER_SNOW)) {
                            chunk.setBlockState(cursor, air, 0);
                        }
                    }
                } else {
                    // 2. Concave cirque headwall undercutting between diverging arete ribs (bottom-up AIR carve
                    // so Heightmap.update scans downward only once at y == rawTopY)
                    int carveBottomY = targetTopY + 1;
                    for (int y = carveBottomY; y <= rawTopY; y++) {
                        cursor.set(wx, y, wz);
                        BlockState prev = chunk.getBlockState(cursor);
                        if (prev.is(Blocks.BEDROCK) || AlpineGlacialValleyCarver.isProtectedBlock(prev)) {
                            continue;
                        }
                        if (!prev.getFluidState().isEmpty() && (lx == 0 || lx == 15 || lz == 0 || lz == 15)) {
                            chunk.setBlockState(cursor, y >= 156 ? calcite : stone, 0);
                            modifiedAny = true;
                            continue;
                        }
                        sealAdjacentInChunkFluids(chunk, neighborCursor, lx, lz, wx, y, wz, maxY, stone, calcite);

                        if (!prev.isAir()) {
                            chunk.setBlockState(cursor, air, 0);
                            if (carvingMask != null) {
                                carvingMask.set(lx, y, lz);
                            }
                            modifiedAny = true;
                        }
                    }

                    if (rawTopY + 1 <= maxY) {
                        cursor.set(wx, rawTopY + 1, wz);
                        BlockState aboveRaw = chunk.getBlockState(cursor);
                        if (aboveRaw.is(Blocks.SNOW) || aboveRaw.is(Blocks.POWDER_SNOW)) {
                            chunk.setBlockState(cursor, air, 0);
                        } else if (!aboveRaw.getFluidState().isEmpty()) {
                            chunk.setBlockState(cursor, rawTopY >= 156 ? calcite : stone, 0);
                        }
                    }

                    int dressBottomY = Math.max(minY + 4, targetTopY - 3);
                    for (int y = targetTopY; y >= dressBottomY; y--) {
                        cursor.set(wx, y, wz);
                        BlockState cur = chunk.getBlockState(cursor);
                        if (cur.is(Blocks.BEDROCK) || AlpineGlacialValleyCarver.isProtectedBlock(cur)) {
                            continue;
                        }
                        int depthFromTop = targetTopY - y;
                        BlockState dress = pickHornStrataBlock(
                                wx, y, wz, targetTopY, depthFromTop, soilDepth,
                                false, !gentleShoulder, gentleShoulder, false,
                                dipOffset, patchN, fineN, -1.0D,
                                grassBlock, dirt, coarseDirt,
                                stone, andesite, diorite, calcite, aegisStone, zephyrIce
                        );
                        chunk.setBlockState(cursor, dress, 0);
                        modifiedAny = true;
                    }
                }
            }
        }

        return modifiedAny;
    }

    private static BlockState pickHornStrataBlock(
            int wx,
            int y,
            int wz,
            int targetTopY,
            int depthFromTop,
            int soilDepth,
            boolean crestZone,
            boolean steepCirqueFace,
            boolean gentleShoulder,
            boolean leewardCornice,
            double dipOffset,
            double patchN,
            double fineN,
            double corniceN,
            BlockState grassBlock,
            BlockState dirt,
            BlockState coarseDirt,
            BlockState stone,
            BlockState andesite,
            BlockState diorite,
            BlockState calcite,
            BlockState aegisStone,
            BlockState zephyrIce
    ) {
        // Gentle lower alpine shoulders (targetTopY <= 152): normal tinted grass over 2-3 blocks of dirt / coarse dirt
        if (gentleShoulder && targetTopY <= 152) {
            if (depthFromTop == 0) {
                return (patchN < -0.58D && fineN > 0.35D) ? coarseDirt : grassBlock;
            }
            if (depthFromTop <= soilDepth) {
                return (patchN < -0.18D || (depthFromTop == soilDepth && fineN > 0.15D)) ? coarseDirt : dirt;
            }
            return fineN > 0.0D ? andesite : stone;
        }

        double strataCoord = y + dipOffset;
        double bandWave = Math.sin(strataCoord * 0.27D);
        double secondaryWave = Math.cos(strataCoord * 0.13D + patchN * 1.4D);

        // High knife-edge crests & upper horns (Y >= 164 or crestZone)
        if (crestZone || y >= 164) {
            if (leewardCornice && depthFromTop <= 2 && targetTopY >= 158 && corniceN > 0.06D) {
                return zephyrIce;
            }

            double diagPhase = (wx * 0.11D - wz * 0.085D) + y * 0.145D + patchN * 1.65D;
            double diagVein = Math.sin(diagPhase);
            if (diagVein > 0.87D && fineN > -0.22D) {
                return aegisStone;
            }

            if (bandWave > 0.10D || (y >= 188 && secondaryWave > 0.15D)) {
                return calcite;
            }
            if (bandWave > -0.38D || patchN > 0.28D) {
                return diorite;
            }
            return stone;
        }

        // Steep concave cirque faces & upper-mid rock walls: banded Stone, Andesite, Diorite, and Calcite strata
        if (steepCirqueFace || bandWave > 0.48D || (secondaryWave > 0.68D && patchN > 0.15D)) {
            if (bandWave > 0.46D || (secondaryWave > 0.68D && patchN > 0.15D)) {
                return calcite;
            }
            if (bandWave > 0.06D) {
                return diorite;
            }
            if (bandWave > -0.38D) {
                return andesite;
            }
            return stone;
        }

        return bandWave > 0.0D ? diorite : andesite;
    }

    private static AlpinePeakLandformLocator.PeakMassifSpec findMatchingSpec(
            List<AlpinePeakLandformLocator.PeakMassifSpec> massifs, long massifSeed
    ) {
        for (int i = 0; i < massifs.size(); i++) {
            AlpinePeakLandformLocator.PeakMassifSpec spec = massifs.get(i);
            if (spec.massifSeed() == massifSeed) {
                return spec;
            }
        }
        return massifs.get(0);
    }

    private static void sealAdjacentInChunkFluids(
            ChunkAccess chunk,
            BlockPos.MutableBlockPos neighborCursor,
            int lx,
            int lz,
            int wx,
            int y,
            int wz,
            int maxY,
            BlockState stone,
            BlockState calcite
    ) {
        BlockState seal = y >= 156 ? calcite : stone;
        if (lx > 0) {
            sealIfFluid(chunk, neighborCursor.set(wx - 1, y, wz), seal);
        }
        if (lx < 15) {
            sealIfFluid(chunk, neighborCursor.set(wx + 1, y, wz), seal);
        }
        if (lz > 0) {
            sealIfFluid(chunk, neighborCursor.set(wx, y, wz - 1), seal);
        }
        if (lz < 15) {
            sealIfFluid(chunk, neighborCursor.set(wx, y, wz + 1), seal);
        }
        if (y + 1 <= maxY) {
            sealIfFluid(chunk, neighborCursor.set(wx, y + 1, wz), seal);
        }
    }

    private static void sealIfFluid(ChunkAccess chunk, BlockPos.MutableBlockPos pos, BlockState seal) {
        BlockState st = chunk.getBlockState(pos);
        if (!st.getFluidState().isEmpty()
                && !st.is(Blocks.BEDROCK)
                && !AlpineGlacialValleyCarver.isProtectedBlock(st)) {
            chunk.setBlockState(pos, seal, 0);
        }
    }

    private static int findColumnTopSolidY(
            ChunkAccess chunk, BlockPos.MutableBlockPos cursor, int wx, int wz, int minY, int startY
    ) {
        for (int y = startY; y > minY; y--) {
            cursor.set(wx, y, wz);
            BlockState st = chunk.getBlockState(cursor);
            if (!st.isAir() && st.getFluidState().isEmpty() && !st.is(Blocks.SNOW)) {
                return y;
            }
        }
        return minY;
    }
}
