package ddraig.net.entropica.worldgen.carver;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.config.EntropicaConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.carver.CarverConfiguration;
import net.minecraft.world.level.levelgen.carver.CarverDebugSettings;
import net.minecraft.world.level.levelgen.carver.CarvingContext;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.feature.configurations.ProbabilityFeatureConfiguration;
import net.minecraft.world.level.levelgen.heightproviders.ConstantHeight;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * Biome #26 ({@code 3.26 Void-Cracked Alpine}) Bedrock-Breaching World Carver ({@code entropica:void_bedrock_fissure}).
 *
 * <p>Slices centered, ridge-aligned tectonic rifts from the alpine mountain surface straight down through Deepslate,
 * wraps the entire 360&deg; perimeter — surface rim &amp; upheaved tectonic lip, both rounded axial ends, and thick
 * {@code 4.4}-block chasm walls all the way down to {@code Bedrock} — in {@code Void Stone} &amp; glowing
 * {@code Fissured Void-Rock}, seals subterranean aquifers, and breaches {@code Blocks.BEDROCK} at
 * {@code chunk.getMinY()..chunk.getMinY() + 4} into open Void {@code AIR} when enabled.</p>
 */
public class VoidBedrockFissureCarver extends WorldCarver<CarverConfiguration> {

    public static final float DEFAULT_PROBABILITY = VoidFissureLocator.DEFAULT_BASE_PROBABILITY;

    private static final double END_COLLAR_MAX_OVERSHOOT = 7.5D;

    public static final ResourceKey<Biome> VOID_CRACKED_ALPINE_KEY = ResourceKey.create(
            Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_cracked_alpine")
    );

    private static final ResourceLocation VOID_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_stone");
    private static final ResourceLocation FISSURED_VOID_ROCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fissured_void_rock");
    private static final ResourceLocation VOID_CRYSTAL_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_crystal_block");

    /**
     * Minimalist JSON codec accepting {@code {"probability": 0.35}} directly while remaining a full
     * {@link CarverConfiguration} codec for {@link WorldCarver}.
     */
    public static final Codec<CarverConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter(c -> c.probability),
            HeightProvider.CODEC.optionalFieldOf("y", ConstantHeight.of(VerticalAnchor.absolute(0))).forGetter(c -> c.y),
            FloatProvider.CODEC.optionalFieldOf("yScale", ConstantFloat.of(1.0F)).forGetter(c -> c.yScale),
            VerticalAnchor.CODEC.optionalFieldOf("lava_level", VerticalAnchor.aboveBottom(0)).forGetter(c -> c.lavaLevel),
            CarverDebugSettings.CODEC.optionalFieldOf("debug_settings", CarverDebugSettings.DEFAULT).forGetter(c -> c.debugSettings),
            RegistryCodecs.homogeneousList(Registries.BLOCK).optionalFieldOf("replaceable", HolderSet.empty()).forGetter(c -> c.replaceable)
    ).apply(instance, CarverConfiguration::new));

    public VoidBedrockFissureCarver() {
        super(CODEC);
    }

    public VoidBedrockFissureCarver(Codec<? extends ProbabilityFeatureConfiguration> ignoredOrCustomCodec) {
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
        return isEnabledForConfig(config);
    }

    public boolean isStartChunk(ProbabilityFeatureConfiguration config, RandomSource random) {
        return isEnabledForConfig(config);
    }

    private static boolean isEnabledForConfig(@Nullable ProbabilityFeatureConfiguration config) {
        if (config == null || config.probability <= 0.0F) {
            return false;
        }
        if (!EntropicaConfig.ENABLE_VOID_FISSURE_CARVER.get()) {
            return false;
        }
        return EntropicaConfig.VOID_FISSURE_FREQUENCY_PERCENT.get() > 0;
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
        return carveInternal(context, config.probability, chunk, biomeGetter, random, originChunkPos, carvingMask);
    }

    public boolean carve(
            @Nullable CarvingContext context,
            ProbabilityFeatureConfiguration config,
            ChunkAccess chunk,
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            RandomSource random,
            @Nullable Aquifer aquifer,
            ChunkPos originChunkPos,
            @Nullable CarvingMask carvingMask
    ) {
        return carveInternal(context, config.probability, chunk, biomeGetter, random, originChunkPos, carvingMask);
    }

    private static final class PerThreadCarveStamp {
        long lastChunkLong = Long.MIN_VALUE;
        int lastContextHash = 0;
        int lastChunkHash = 0;
    }

    private static final ThreadLocal<PerThreadCarveStamp> LAST_CARVE_STAMP =
            ThreadLocal.withInitial(PerThreadCarveStamp::new);

    private boolean carveInternal(
            @Nullable CarvingContext context,
            float baseProbability,
            ChunkAccess chunk,
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            RandomSource random,
            ChunkPos originChunkPos,
            @Nullable CarvingMask carvingMask
    ) {
        if (!EntropicaConfig.ENABLE_VOID_FISSURE_CARVER.get()
                || EntropicaConfig.VOID_FISSURE_FREQUENCY_PERCENT.get() <= 0
                || baseProbability <= 0.0F) {
            return false;
        }

        if (context != null && context.randomState() != null) {
            ChunkPos cpos = chunk.getPos();
            if (Math.abs(originChunkPos.x - cpos.x) > 2 || Math.abs(originChunkPos.z - cpos.z) > 2) {
                return false;
            }

            // Deduplicate across NoiseBasedChunkGenerator.applyCarvers's neighbor loop while allowing ANY
            // neighboring Void-Cracked Alpine chunk to trigger carving & Void Stone wrapping for ALL fissures
            // reaching the target chunk.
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
            int contextId = System.identityHashCode(context.randomState());
            Climate.Sampler sampler = context.randomState().sampler();
            List<VoidFissureLocator.FissureSpec> reaching = VoidFissureLocator.findFissuresReachingChunk(
                    worldSeed, sampler, cpos.x, cpos.z, baseProbability);
            if (reaching.isEmpty()) {
                return false;
            }
            boolean carvedAny = false;
            for (VoidFissureLocator.FissureSpec spec : reaching) {
                if (carveFissureSpec(spec, worldSeed, contextId, chunk, biomeGetter, true, carvingMask)) {
                    carvedAny = true;
                }
            }
            return carvedAny;
        }

        // Headless test mode when CarvingContext is null: synthesize deterministic FissureSpec for originChunkPos
        long seed = random != null ? random.nextLong() : (originChunkPos.toLong() ^ 0x260326F155D0L);
        double cx = originChunkPos.getMiddleBlockX();
        double cz = originChunkPos.getMiddleBlockZ();
        float yaw = (float) (VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed)) * Math.PI);
        double halfLen = 48.0D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0x1111L)) * 12.0D;
        double rimHalf = 6.2D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0x2222L)) * 1.8D;
        double botHalf = 2.4D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0x3333L)) * 1.0D;
        VoidFissureLocator.FissureSpec spec = new VoidFissureLocator.FissureSpec(
                originChunkPos.x, originChunkPos.z, cx, cz, yaw, halfLen, rimHalf, botHalf, seed);
        return carveFissureSpec(spec, seed, 0, chunk, biomeGetter, false, carvingMask);
    }

    /**
     * Carves the open chasm throat and wraps a complete 360&deg; {@code Void Stone} collar (surface rim, upheaved lip,
     * both rounded ends, and thick chasm walls down to {@code Bedrock}) across the slice of {@code spec} in {@code chunk}.
     */
    public boolean carveFissureSpec(
            VoidFissureLocator.FissureSpec spec,
            ChunkAccess chunk,
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            @Nullable CarvingMask carvingMask
    ) {
        return carveFissureSpec(spec, 0L, 0, chunk, biomeGetter, false, carvingMask);
    }

    private boolean carveFissureSpec(
            VoidFissureLocator.FissureSpec spec,
            long worldSeed,
            int contextId,
            ChunkAccess chunk,
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            boolean hasLiveChunkBiomes,
            @Nullable CarvingMask carvingMask
    ) {
        ChunkPos targetPos = chunk.getPos();
        double chunkMidX = targetPos.getMiddleBlockX();
        double chunkMidZ = targetPos.getMiddleBlockZ();
        if (spec.distanceToSegment(chunkMidX, chunkMidZ) > spec.rimHalfWidth() + 24.5D) {
            return false;
        }

        int minY = chunk.getMinY();
        int maxY = minY + chunk.getHeight() - 1;
        boolean breachBedrock = EntropicaConfig.VOID_FISSURE_BREACH_BEDROCK.get();
        int lowestCarveY = breachBedrock ? minY : (minY + 1);

        BlockState airState = Blocks.AIR.defaultBlockState();
        BlockState voidStone = resolveBlock(VOID_STONE_ID, Blocks.DEEPSLATE).defaultBlockState();
        BlockState fissuredVoidRock = resolveBlock(FISSURED_VOID_ROCK_ID, Blocks.CRYING_OBSIDIAN).defaultBlockState();
        BlockState obsidian = Blocks.OBSIDIAN.defaultBlockState();
        BlockState cryingObsidian = Blocks.CRYING_OBSIDIAN.defaultBlockState();
        BlockState voidCrystalBlock = resolveBlock(VOID_CRYSTAL_BLOCK_ID, Blocks.AMETHYST_BLOCK).defaultBlockState();

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        boolean carvedAny = false;

        int baseX = targetPos.getMinBlockX();
        int baseZ = targetPos.getMinBlockZ();
        double seedPhase = (spec.fissureSeed() & 0xFFL) * 0.0245D;

        for (int lx = 0; lx < 16; lx++) {
            int wx = baseX + lx;
            for (int lz = 0; lz < 16; lz++) {
                int wz = baseZ + lz;

                double bx = wx + 0.5D;
                double bz = wz + 0.5D;
                double s = spec.axialCoordinate(bx, bz);
                double absS = Math.abs(s);
                if (absS > spec.halfLength() + END_COLLAR_MAX_OVERSHOOT) {
                    continue;
                }

                double clampedS = Mth.clamp(s, -spec.halfLength(), spec.halfLength());
                double axialOvershoot = Math.max(0.0D, absS - spec.halfLength());
                double endTaper;
                if (absS < spec.halfLength()) {
                    double u = absS / spec.halfLength();
                    endTaper = Math.pow(Math.max(0.0D, 1.0D - u * u), 0.68D);
                } else {
                    endTaper = 0.0D;
                }

                double dist = Math.abs(spec.signedLateralDistance(bx, bz, clampedS));
                double rimJitter = Math.sin(clampedS * 0.19D + seedPhase) * 1.15D
                        + Math.cos(clampedS * 0.43D + bx * 0.11D - bz * 0.09D) * 0.65D;
                double surfaceCollarWidth = 6.6D + rimJitter; // 4.8..8.4 blocks wide 360-degree surface Void Stone wrap!
                double wallSheathThickness = 4.4D + 0.35D * rimJitter; // ~3.8..5.0 blocks thick down to Bedrock!

                double surfaceInnerHalfWidth = Math.max(0.0D, spec.rimHalfWidth() * endTaper);
                double surfaceCollarRadial = Math.hypot(axialOvershoot, Math.max(0.0D, dist - surfaceInnerHalfWidth));
                if (dist > surfaceInnerHalfWidth + surfaceCollarWidth + 0.8D
                        && surfaceCollarRadial > surfaceCollarWidth + 0.8D) {
                    continue;
                }

                int hmY = minY;
                try {
                    hmY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, lx, lz);
                } catch (Throwable ignored) {
                }
                int scanStartY = (hmY > minY + 32) ? Math.min(maxY, hmY + 3) : Math.min(maxY, 268);
                int topY = findColumnTopSolidY(chunk, cursor, wx, wz, minY, scanStartY);
                if (topY <= lowestCarveY + 2) {
                    continue;
                }

                boolean isAlpineCol = isVoidCrackedAlpineColumn(
                        biomeGetter, chunk, hasLiveChunkBiomes, worldSeed, contextId, wx, topY, wz);
                if (!isAlpineCol && !isNeighborVoidCrackedAlpine(
                        biomeGetter, chunk, targetPos, hasLiveChunkBiomes, worldSeed, contextId, wx, topY, wz)) {
                    continue;
                }

                double verticalSpan = Math.max(16.0D, (double) (topY - minY));
                boolean isOpenMouthColumn = false;

                for (int y = topY; y >= lowestCarveY; y--) {
                    double depthFrac = Mth.clamp((double) (topY - y) / verticalSpan, 0.0D, 1.0D);
                    double shelfJitter = Math.sin(y * 0.23D + clampedS * 0.14D) * 0.38D;
                    double innerHalfWidth = (endTaper > 0.015D)
                            ? Math.max(0.0D, (Mth.lerp(depthFrac, spec.rimHalfWidth(), spec.bottomHalfWidth()) + shelfJitter) * endTaper)
                            : 0.0D;

                    boolean inBedrockZone = (y <= minY + 4);
                    double effectiveThroatHalfWidth = inBedrockZone
                            ? Math.min(innerHalfWidth, Mth.clamp(spec.bottomHalfWidth() * 0.85D, 1.5D, 2.9D) * endTaper)
                            : innerHalfWidth;

                    cursor.set(wx, y, wz);
                    BlockState existing = chunk.getBlockState(cursor);

                    // 1. Carve open chasm throat strictly inside Void-Cracked Alpine within [-halfLength, +halfLength]
                    if (isAlpineCol && axialOvershoot <= 0.0D
                            && dist <= effectiveThroatHalfWidth && effectiveThroatHalfWidth >= 0.45D) {
                        if (y == topY) {
                            isOpenMouthColumn = true;
                        }
                        if (!breachBedrock && existing.is(Blocks.BEDROCK)) {
                            continue;
                        }
                        if (isProtectedStructureBlock(existing)) {
                            continue;
                        }
                        if (!existing.isAir()) {
                            chunk.setBlockState(cursor, airState);
                            if (carvingMask != null) {
                                carvingMask.set(lx, y, lz);
                            }
                            carvedAny = true;
                        }
                        continue;
                    }

                    // 2. Wrap 360-degree Void Stone collar across surface rim, rounded axial ends, and vertical walls!
                    double collarRadial = Math.hypot(axialOvershoot, Math.max(0.0D, dist - innerHalfWidth));
                    boolean isUpperRimZone = (y >= topY - 5);
                    double maxCollarAtY;
                    if (isUpperRimZone) {
                        double rimBlend = Mth.clamp((double) (topY - y) / 6.0D, 0.0D, 1.0D);
                        maxCollarAtY = Mth.lerp(rimBlend, surfaceCollarWidth, wallSheathThickness);
                    } else {
                        // Below topY - 5, end-caps taper smoothly to wallSheathThickness so subterranean sheath stays tight
                        maxCollarAtY = wallSheathThickness;
                    }

                    if (collarRadial <= maxCollarAtY) {
                        if (existing.is(Blocks.BEDROCK) || isProtectedStructureBlock(existing)) {
                            continue;
                        }
                        boolean isFluid = !existing.getFluidState().isEmpty();
                        if (isFluid || isReplaceableStrataHost(existing)) {
                            BlockState lining = isUpperRimZone
                                    ? pickSurfaceRimVoidStone(spec.fissureSeed(), wx, y, wz, voidStone, fissuredVoidRock)
                                    : pickVoidRiftStrata(
                                            spec.fissureSeed(), wx, y, wz,
                                            voidStone, fissuredVoidRock, obsidian, cryingObsidian, voidCrystalBlock);
                            chunk.setBlockState(cursor, lining);
                            carvedAny = true;
                        }
                    }
                }

                // 3. Upheaved tectonic Void Stone rim lip (+1 to +2 blocks right along the immediate 360-degree chasm mouth)
                //    and snow/cover clearance across the entire surface Void Stone collar!
                if (!isOpenMouthColumn && surfaceCollarRadial <= surfaceCollarWidth) {
                    // Clear any snow layer or replaceable cover sitting on top of the Void Stone collar
                    if (topY + 1 <= maxY) {
                        cursor.set(wx, topY + 1, wz);
                        BlockState aboveTop = chunk.getBlockState(cursor);
                        if (aboveTop.is(Blocks.SNOW) || aboveTop.is(Blocks.POWDER_SNOW)) {
                            chunk.setBlockState(cursor, airState);
                        }
                    }

                    double lipWidth = 2.35D + 0.45D * Math.max(0.0D, rimJitter);
                    if (isAlpineCol && surfaceCollarRadial >= 0.15D && surfaceCollarRadial <= lipWidth && topY + 1 <= maxY - 2) {
                        cursor.set(wx, topY, wz);
                        BlockState topBlock = chunk.getBlockState(cursor);
                        if (!topBlock.isAir() && !isProtectedStructureBlock(topBlock)) {
                            int heaveHeight = (surfaceCollarRadial <= 1.25D && rimJitter > 0.75D) ? 2 : 1;
                            for (int dy = 1; dy <= heaveHeight; dy++) {
                                cursor.set(wx, topY + dy, wz);
                                BlockState existingAbove = chunk.getBlockState(cursor);
                                if (existingAbove.isAir() || existingAbove.is(Blocks.SNOW) || existingAbove.is(Blocks.POWDER_SNOW)) {
                                    BlockState lipBlock = pickSurfaceRimVoidStone(
                                            spec.fissureSeed(), wx, topY + dy, wz, voidStone, fissuredVoidRock);
                                    chunk.setBlockState(cursor, lipBlock);
                                    carvedAny = true;
                                }
                            }
                        }
                    }
                }

                // 4. When bedrock breaching is disabled, seal any fluid pocket directly at minY under the throat
                if (!breachBedrock && axialOvershoot <= 1.5D && dist <= spec.bottomHalfWidth() * endTaper + 1.5D) {
                    cursor.set(wx, minY, wz);
                    BlockState floorState = chunk.getBlockState(cursor);
                    if (!floorState.is(Blocks.BEDROCK) && !floorState.getFluidState().isEmpty()) {
                        chunk.setBlockState(cursor, obsidian);
                        carvedAny = true;
                    }
                }
            }
        }

        return carvedAny;
    }

    private static int findColumnTopSolidY(
            ChunkAccess chunk, BlockPos.MutableBlockPos cursor, int wx, int wz, int minY, int scanStartY
    ) {
        for (int y = scanStartY; y >= minY; y--) {
            cursor.set(wx, y, wz);
            BlockState st = chunk.getBlockState(cursor);
            if (!st.isAir() && st.getFluidState().isEmpty() && !st.is(Blocks.SNOW)) {
                return y;
            }
        }
        return minY;
    }

    private static boolean isVoidCrackedAlpineColumn(
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            ChunkAccess chunk,
            boolean hasLiveChunkBiomes,
            long worldSeed,
            int contextId,
            int wx,
            int topY,
            int wz
    ) {
        if (hasLiveChunkBiomes) {
            int qx = wx >> 2;
            int qz = wz >> 2;
            return matchesVoidCrackedAlpine(chunk.getNoiseBiome(qx, topY >> 2, qz))
                    || matchesVoidCrackedAlpine(chunk.getNoiseBiome(qx, Math.max(0, topY - 12) >> 2, qz))
                    || matchesVoidCrackedAlpine(chunk.getNoiseBiome(qx, Math.max(0, topY - 28) >> 2, qz))
                    || matchesVoidCrackedAlpine(chunk.getNoiseBiome(qx, 0, qz));
        }
        if (biomeGetter == null) {
            return true;
        }
        return matchesVoidCrackedAlpine(biomeGetter.apply(new BlockPos(wx, topY, wz)))
                || matchesVoidCrackedAlpine(biomeGetter.apply(new BlockPos(wx, Math.max(0, topY - 12), wz)))
                || matchesVoidCrackedAlpine(biomeGetter.apply(new BlockPos(wx, Math.max(0, topY - 28), wz)))
                || matchesVoidCrackedAlpine(biomeGetter.apply(new BlockPos(wx, 0, wz)));
    }

    /**
     * Allows the protective {@code Void Stone} collar &amp; aquifer sheath to seal cleanly even if a fissure edge
     * brushes within 6 blocks of a zoomed biome border.
     */
    private static boolean isNeighborVoidCrackedAlpine(
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            ChunkAccess chunk,
            ChunkPos targetPos,
            boolean hasLiveChunkBiomes,
            long worldSeed,
            int contextId,
            int wx,
            int topY,
            int wz
    ) {
        int probeY = Math.max(0, topY - 8);
        if (hasLiveChunkBiomes) {
            return isPointVoidCrackedAlpineLive(biomeGetter, chunk, targetPos, worldSeed, contextId, wx + 6, probeY, wz)
                    || isPointVoidCrackedAlpineLive(biomeGetter, chunk, targetPos, worldSeed, contextId, wx - 6, probeY, wz)
                    || isPointVoidCrackedAlpineLive(biomeGetter, chunk, targetPos, worldSeed, contextId, wx, probeY, wz + 6)
                    || isPointVoidCrackedAlpineLive(biomeGetter, chunk, targetPos, worldSeed, contextId, wx, probeY, wz - 6);
        }
        if (biomeGetter == null) {
            return true;
        }
        return matchesVoidCrackedAlpine(biomeGetter.apply(new BlockPos(wx + 6, probeY, wz)))
                || matchesVoidCrackedAlpine(biomeGetter.apply(new BlockPos(wx - 6, probeY, wz)))
                || matchesVoidCrackedAlpine(biomeGetter.apply(new BlockPos(wx, probeY, wz + 6)))
                || matchesVoidCrackedAlpine(biomeGetter.apply(new BlockPos(wx, probeY, wz - 6)));
    }

    private static boolean isPointVoidCrackedAlpineLive(
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            ChunkAccess chunk,
            ChunkPos targetPos,
            long worldSeed,
            int contextId,
            int px,
            int py,
            int pz
    ) {
        if ((px >> 4) == targetPos.x && (pz >> 4) == targetPos.z) {
            return matchesVoidCrackedAlpine(chunk.getNoiseBiome(px >> 2, py >> 2, pz >> 2));
        }
        String path = AlpinePeakLandformLocator.sampleCachedEntropicaBiomePath(
                worldSeed, contextId, biomeGetter, px >> 2, py >> 2, pz >> 2);
        return "void_cracked_alpine".equals(path);
    }

    private static boolean matchesVoidCrackedAlpine(@Nullable Holder<Biome> holder) {
        if (holder == null) {
            return true;
        }
        if (holder.is(VOID_CRACKED_ALPINE_KEY)) {
            return true;
        }
        Optional<ResourceKey<Biome>> keyOpt = holder.unwrapKey();
        return keyOpt.isPresent() && "void_cracked_alpine".equals(keyOpt.get().location().getPath());
    }

    public static boolean isProtectedStructureBlock(BlockState state) {
        if (state.is(Blocks.SPAWNER) || state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "obsidian_bricks".equals(path)
                || "void_stone_pillar".equals(path)
                || "chiseled_void_stone".equals(path)
                || "void_gravity_trap".equals(path)
                || "horizon_phase_waystone".equals(path)
                || "eclipse_ebony_chest".equals(path)
                || "spatial_phase_anchor".equals(path)
                || "void_glass".equals(path)
                || "overgrowth_glass".equals(path);
    }

    public static boolean isReplaceableStrataHost(BlockState state) {
        if (state.isAir()) {
            return false;
        }
        if (state.is(Blocks.STONE)
                || state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.COBBLED_DEEPSLATE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.BASALT)
                || state.is(Blocks.SMOOTH_BASALT)
                || state.is(Blocks.BLACKSTONE)
                || state.is(Blocks.OBSIDIAN)
                || state.is(Blocks.CRYING_OBSIDIAN)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.DIORITE)
                || state.is(Blocks.GRANITE)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.MUD)
                || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.SNOW)
                || state.is(Blocks.POWDER_SNOW)
                || state.is(Blocks.ICE)
                || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.BLUE_ICE)
                || safeHasTag(state, BlockTags.BASE_STONE_OVERWORLD)
                || safeHasTag(state, BlockTags.DIRT)
                || safeHasTag(state, BlockTags.OVERWORLD_CARVER_REPLACEABLES)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "aegis_plated_stone".equals(path)
                || "basalt_column".equals(path)
                || "void_quartz_block".equals(path)
                || "fissured_void_rock".equals(path)
                || "coarse_gravel".equals(path)
                || "void_sand".equals(path)
                || "void_sand_turf".equals(path)
                || "null_clover_turf".equals(path)
                || "cloud_bank_block".equals(path);
    }

    /**
     * Surface &amp; upper-collar palette ({@code topY - 5 .. topY + 2}):
     * {@code 86%} {@code void_stone} + {@code 14%} {@code fissured_void_rock} so the entire 360&deg; fissure rim
     * reads unmistakably as solid dark {@code Void Stone} veined with glowing abyssal cracks.
     */
    public static BlockState pickSurfaceRimVoidStone(
            long fissureSeed,
            int wx,
            int y,
            int wz,
            BlockState voidStone,
            BlockState fissuredVoidRock
    ) {
        long h = VoidFissureLocator.mix64(
                fissureSeed ^ (wx * 0x9E3779B97F4A7C15L) ^ (y * 0xBF58476D1CE4E5B9L) ^ (wz * 0x94D049BB133111EBL));
        int roll = Math.floorMod(h, 100);
        return (roll < 86) ? voidStone : fissuredVoidRock;
    }

    /**
     * Subterranean chasm wall sheath palette ({@code lowestCarveY .. topY - 6}):
     * {@code 76%} {@code void_stone}, {@code 14%} {@code fissured_void_rock}, {@code 6%} {@code obsidian},
     * {@code 3%} {@code crying_obsidian}, {@code 1%} {@code void_crystal_block}.
     */
    public static BlockState pickVoidRiftStrata(
            long fissureSeed,
            int wx,
            int y,
            int wz,
            BlockState voidStone,
            BlockState fissuredVoidRock,
            BlockState obsidian,
            BlockState cryingObsidian,
            BlockState voidCrystalBlock
    ) {
        long h = VoidFissureLocator.mix64(
                fissureSeed ^ (wx * 0x9E3779B97F4A7C15L) ^ (y * 0xBF58476D1CE4E5B9L) ^ (wz * 0x94D049BB133111EBL));
        int roll = Math.floorMod(h, 100);
        if (roll < 76) {
            return voidStone;
        }
        if (roll < 90) {
            return fissuredVoidRock;
        }
        if (roll < 96) {
            return obsidian;
        }
        if (roll < 99) {
            return cryingObsidian;
        }
        return voidCrystalBlock;
    }

    private static Block resolveBlock(ResourceLocation id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }

    private static boolean safeHasTag(BlockState state, net.minecraft.tags.TagKey<Block> tag) {
        try {
            return state.is(tag);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }
}
