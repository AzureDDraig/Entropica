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
 * Carver 2 ({@code entropica:storm_wind_pass}) — Wind-Scoured Ridge Pass &amp; Couloir Carver.
 *
 * <p>Slices deep wind-scoured mountain saddles, steep couloir chutes, and flat cliff-shoulder overlook
 * terraces across high alpine ridges, dressing carved floors and sheer pass walls with biome-authentic
 * stone, ice couloirs, Aegis-Plated Stone, and Fulgurite lightning streaks ({@code 0} bricks).</p>
 */
public class StormWindPassCarver extends WorldCarver<CarverConfiguration> {

    private static final ResourceLocation COARSE_GRAVEL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "coarse_gravel");
    private static final ResourceLocation QUARTZ_RUBBLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "quartz_rubble");
    private static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    private static final ResourceLocation FULGURITE_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_block");
    private static final ResourceLocation WIND_SHEARED_FULGURITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "wind_sheared_fulgurite");
    private static final ResourceLocation CHARGED_FULGURITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "charged_fulgurite");
    private static final ResourceLocation ZEPHYR_ICE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_ice");
    private static final ResourceLocation AUREATE_CALCITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aureate_calcite");
    private static final ResourceLocation BASALT_COLUMN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "basalt_column");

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

    public StormWindPassCarver() {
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
            long worldSeed = AlpineLandformLocator.resolveCanonicalSeed(rs, 0L);
            List<AlpineLandformLocator.WindPassSpec> passes = AlpineLandformLocator.findPassesReachingChunk(
                    worldSeed, cpos.x, cpos.z, config.probability);
            if (passes.isEmpty()) {
                return false;
            }
            return carvePassesInChunk(passes, chunk, biomeGetter, true, carvingMask);
        }

        // Headless test synthesis when CarvingContext is null
        long seed = random != null ? random.nextLong() : (originChunkPos.toLong() ^ 0x57084FA5L);
        AlpineLandformLocator.WindPassSpec synthetic = new AlpineLandformLocator.WindPassSpec(
                originChunkPos.x, originChunkPos.z,
                originChunkPos.getMiddleBlockX(), originChunkPos.getMiddleBlockZ(),
                0.0F, 48.0D, 5.8D, 14.5D, 116.0D, 1, seed);
        return carvePassesInChunk(List.of(synthetic), chunk, biomeGetter, false, carvingMask);
    }

    public boolean carvePassesInChunk(
            List<AlpineLandformLocator.WindPassSpec> passes,
            ChunkAccess chunk,
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            @Nullable CarvingMask carvingMask
    ) {
        return carvePassesInChunk(passes, chunk, biomeGetter, false, carvingMask);
    }

    private boolean carvePassesInChunk(
            List<AlpineLandformLocator.WindPassSpec> passes,
            ChunkAccess chunk,
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            boolean hasLiveChunkBiomes,
            @Nullable CarvingMask carvingMask
    ) {
        if (hasLiveChunkBiomes
                && !AlpinePeakLandformLocator.hasAnyChunkNoiseBiomeMatch(
                        chunk, AlpineLandformLocator.STORM_PASS_BIOMES, 32, 40)) {
            return false;
        }

        ChunkPos cpos = chunk.getPos();
        int minY = chunk.getMinY();
        int maxY = minY + chunk.getHeight() - 1;
        int baseX = cpos.getMinBlockX();
        int baseZ = cpos.getMinBlockZ();

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState basalt = Blocks.BASALT.defaultBlockState();
        BlockState smoothBasalt = Blocks.SMOOTH_BASALT.defaultBlockState();
        BlockState gravel = Blocks.GRAVEL.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState copperOre = Blocks.COPPER_ORE.defaultBlockState();
        BlockState rawCopper = Blocks.RAW_COPPER_BLOCK.defaultBlockState();

        BlockState coarseGravel = AlpineGlacialValleyCarver.resolveBlock(COARSE_GRAVEL_ID, Blocks.GRAVEL).defaultBlockState();
        BlockState quartzRubble = AlpineGlacialValleyCarver.resolveBlock(QUARTZ_RUBBLE_ID, Blocks.GRAVEL).defaultBlockState();
        BlockState aegisStone = AlpineGlacialValleyCarver.resolveBlock(AEGIS_PLATED_STONE_ID, Blocks.ANDESITE).defaultBlockState();
        BlockState fulguriteBlock = AlpineGlacialValleyCarver.resolveBlock(FULGURITE_BLOCK_ID, Blocks.TUFF).defaultBlockState();
        BlockState windFulgurite = AlpineGlacialValleyCarver.resolveBlock(WIND_SHEARED_FULGURITE_ID, fulguriteBlock.getBlock()).defaultBlockState();
        BlockState chargedFulgurite = AlpineGlacialValleyCarver.resolveBlock(CHARGED_FULGURITE_ID, windFulgurite.getBlock()).defaultBlockState();
        BlockState zephyrIce = AlpineGlacialValleyCarver.resolveBlock(ZEPHYR_ICE_ID, Blocks.PACKED_ICE).defaultBlockState();
        BlockState aureateCalcite = AlpineGlacialValleyCarver.resolveBlock(AUREATE_CALCITE_ID, Blocks.CALCITE).defaultBlockState();
        BlockState basaltColumn = AlpineGlacialValleyCarver.resolveBlock(BASALT_COLUMN_ID, Blocks.BASALT).defaultBlockState();

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        boolean carvedAny = false;

        for (int lx = 0; lx < 16; lx++) {
            int wx = baseX + lx;
            for (int lz = 0; lz < 16; lz++) {
                int wz = baseZ + lz;

                int hmY = minY;
                try {
                    hmY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, lx, lz);
                } catch (Throwable ignored) {
                }
                int scanStartY = (hmY > minY + 32) ? Math.min(maxY, hmY + 3) : Math.min(maxY, 260);
                int rawTopY = AlpineGlacialValleyCarver.findColumnTopSolidY(chunk, cursor, wx, wz, minY, scanStartY);
                if (rawTopY < 104) {
                    continue;
                }

                String biomePath = resolvePassBiomePath(biomeGetter, chunk, hasLiveChunkBiomes, wx, rawTopY, wz);
                if (biomePath == null) {
                    continue;
                }

                double bx = wx + 0.5D;
                double bz = wz + 0.5D;

                AlpineLandformLocator.CarveProfileSample bestSample = null;
                int lowestTargetY = rawTopY;
                for (AlpineLandformLocator.WindPassSpec spec : passes) {
                    AlpineLandformLocator.CarveProfileSample s = spec.evaluateColumn(bx, bz, lowestTargetY);
                    if (s.carved() && s.targetTopY() < lowestTargetY) {
                        lowestTargetY = s.targetTopY();
                        bestSample = s;
                    }
                }
                if (bestSample == null || lowestTargetY >= rawTopY) {
                    continue;
                }

                int safeFloorY = Math.max(minY + 18, lowestTargetY);
                if (safeFloorY >= rawTopY) {
                    continue;
                }

                // 1. Carve wind-scoured mountain pass & couloir gorge bottom-up above safeFloorY
                for (int y = safeFloorY + 1; y <= rawTopY; y++) {
                    cursor.set(wx, y, wz);
                    BlockState prev = chunk.getBlockState(cursor);
                    if (prev.is(Blocks.BEDROCK) || AlpineGlacialValleyCarver.isProtectedBlock(prev)) {
                        continue;
                    }
                    if (!prev.isAir()) {
                        chunk.setBlockState(cursor, air, 0);
                        if (carvingMask != null) {
                            carvingMask.set(lx, y, lz);
                        }
                        carvedAny = true;
                    }
                }

                // 2. Re-dress pass floor, cliff overlook shelf, and sheer couloir crag walls
                double patchN = Math.sin(wx * 0.15D - wz * 0.11D) * 0.5D
                        + Math.cos(wx * 0.08D + wz * 0.14D) * 0.5D;
                double fineN = Math.cos(wx * 0.31D + wz * 0.27D);

                if (bestSample.floorZone()) {
                    BlockState topFloor = pickPassFloorBlock(
                            biomePath, bestSample.overlookShelf(), Math.abs(bestSample.signedLateralD()), patchN, fineN,
                            stone, andesite, tuff, deepslate, smoothBasalt, gravel, coarseGravel, quartzRubble,
                            packedIce, blueIce, zephyrIce, aegisStone, fulguriteBlock, windFulgurite,
                            calcite, aureateCalcite);
                    BlockState subFloor = "shaded_ridge".equals(biomePath) ? deepslate
                            : ("luminous_crags".equals(biomePath) ? calcite : andesite);

                    for (int dy = 0; dy <= 3; dy++) {
                        int y = safeFloorY - dy;
                        if (y <= minY + 4) {
                            break;
                        }
                        cursor.set(wx, y, wz);
                        BlockState cur = chunk.getBlockState(cursor);
                        if (cur.is(Blocks.BEDROCK) || AlpineGlacialValleyCarver.isProtectedBlock(cur)) {
                            continue;
                        }
                        chunk.setBlockState(cursor, dy == 0 ? topFloor : subFloor, 0);
                    }
                } else {
                    int wallDepth = Math.min(8, Math.max(3, (rawTopY - safeFloorY) / 3));
                    for (int dy = 0; dy <= wallDepth; dy++) {
                        int y = safeFloorY - dy;
                        if (y <= minY + 4) {
                            break;
                        }
                        cursor.set(wx, y, wz);
                        BlockState cur = chunk.getBlockState(cursor);
                        if (cur.is(Blocks.BEDROCK) || AlpineGlacialValleyCarver.isProtectedBlock(cur)) {
                            continue;
                        }
                        double streakWave = Math.sin(bestSample.axialS() * 0.24D + y * 0.072D + (bestSample.landformSeed() & 0x3FL) * 0.12D);
                        double arcWave = Math.cos(bestSample.axialS() * 0.18D - y * 0.085D);
                        BlockState wallBlock = pickPassWallBlock(
                                biomePath, streakWave, arcWave, patchN, fineN, y,
                                stone, andesite, tuff, deepslate, basalt, basaltColumn,
                                packedIce, blueIce, zephyrIce, aegisStone,
                                fulguriteBlock, windFulgurite, chargedFulgurite,
                                copperOre, rawCopper, calcite, aureateCalcite);
                        chunk.setBlockState(cursor, wallBlock, 0);
                    }
                }
            }
        }

        return carvedAny;
    }

    private static BlockState pickPassFloorBlock(
            String biomePath,
            boolean isOverlookShelf,
            double absD,
            double patchN,
            double fineN,
            BlockState stone,
            BlockState andesite,
            BlockState tuff,
            BlockState deepslate,
            BlockState smoothBasalt,
            BlockState gravel,
            BlockState coarseGravel,
            BlockState quartzRubble,
            BlockState packedIce,
            BlockState blueIce,
            BlockState zephyrIce,
            BlockState aegisStone,
            BlockState fulguriteBlock,
            BlockState windFulgurite,
            BlockState calcite,
            BlockState aureateCalcite
    ) {
        if (isOverlookShelf) {
            if ("shaded_ridge".equals(biomePath)) return smoothBasalt;
            if ("luminous_crags".equals(biomePath)) return patchN > 0.1D ? aureateCalcite : calcite;
            if ("mirage_crags".equals(biomePath)) {
                return patchN > 0.15D
                        ? AlpineGlacialValleyCarver.resolveModState("vitreous_stone", Blocks.CALCITE)
                        : calcite;
            }
            return patchN > 0.22D ? aegisStone : andesite;
        }
        if ("mirage_crags".equals(biomePath)) {
            // Pure Mirage + Taiga mountain col saddle (0 Aegis!)
            if (patchN > 0.34D) return AlpineGlacialValleyCarver.resolveModState("vitreous_stone", Blocks.CALCITE);
            if (patchN > 0.08D) return AlpineGlacialValleyCarver.resolveModState("mirage_strata_stone", Blocks.DIORITE);
            if (patchN > -0.20D) return calcite;
            return fineN > 0.0D ? coarseGravel : Blocks.DIORITE.defaultBlockState();
        }
        if ("lightning_peak".equals(biomePath)) {
            // Strictly dry storm-peak pass floor (zero ice/snow!)
            if (patchN > 0.42D) return fulguriteBlock;
            if (patchN > 0.14D) return quartzRubble;
            if (patchN > -0.18D) return coarseGravel;
            return fineN > 0.0D ? andesite : stone;
        }
        if ("shaded_ridge".equals(biomePath)) {
            if (patchN > 0.25D) return smoothBasalt;
            return fineN > 0.15D ? coarseGravel : deepslate;
        }
        if ("cragged_scree".equals(biomePath)) {
            if (patchN > 0.28D) return quartzRubble;
            if (patchN > -0.15D) return coarseGravel;
            return fineN > 0.0D ? gravel : andesite;
        }
        if ("luminous_crags".equals(biomePath)) {
            if (patchN > 0.24D) return aureateCalcite;
            if (patchN > -0.18D) return calcite;
            return fineN > 0.2D ? aegisStone : stone;
        }
        if ("aura_alpine".equals(biomePath)) {
            if (absD < 2.0D && patchN > 0.15D) return zephyrIce;
            if (patchN > 0.28D) return calcite;
            if (patchN > 0.05D) return aegisStone;
            if (patchN > -0.25D) return Blocks.GRASS_BLOCK.defaultBlockState();
            return fineN > 0.0D ? coarseGravel : Blocks.COARSE_DIRT.defaultBlockState();
        }
        // storm_swept_ridges: central Zephyr/Packed Ice couloir rib + Wind-Sheared Fulgurite & Aegis stone shoulders
        if (absD < 2.2D && patchN > -0.15D) {
            return fineN > 0.45D ? zephyrIce : (fineN < -0.55D ? blueIce : packedIce);
        }
        if (patchN > 0.36D) return windFulgurite;
        if (patchN > 0.12D) return aegisStone;
        if (patchN > -0.22D) return coarseGravel;
        return fineN > 0.0D ? andesite : tuff;
    }

    private static BlockState pickPassWallBlock(
            String biomePath,
            double streakWave,
            double arcWave,
            double patchN,
            double fineN,
            int y,
            BlockState stone,
            BlockState andesite,
            BlockState tuff,
            BlockState deepslate,
            BlockState basalt,
            BlockState basaltColumn,
            BlockState packedIce,
            BlockState blueIce,
            BlockState zephyrIce,
            BlockState aegisStone,
            BlockState fulguriteBlock,
            BlockState windFulgurite,
            BlockState chargedFulgurite,
            BlockState copperOre,
            BlockState rawCopper,
            BlockState calcite,
            BlockState aureateCalcite
    ) {
        if ("lightning_peak".equals(biomePath)) {
            // Dry lightning-struck rock + raw copper & fulgurite streaks (zero ice/snow!)
            if (streakWave > 0.80D) return fineN > 0.45D ? rawCopper : copperOre;
            if (arcWave > 0.72D) return fulguriteBlock;
            if (patchN > 0.28D) return aegisStone;
            return fineN > 0.0D ? andesite : stone;
        }
        if ("shaded_ridge".equals(biomePath)) {
            if (streakWave > 0.55D) return basaltColumn;
            return patchN > 0.15D ? basalt : deepslate;
        }
        if ("cragged_scree".equals(biomePath)) {
            if (streakWave > 0.65D) return calcite;
            return patchN > 0.10D ? andesite : tuff;
        }
        if ("luminous_crags".equals(biomePath)) {
            if (streakWave > 0.52D) return aureateCalcite;
            if (arcWave > 0.45D) return calcite;
            return patchN > 0.20D ? aegisStone : stone;
        }
        if ("mirage_crags".equals(biomePath)) {
            // Pure Mirage + Taiga pass walls (0 Aegis!)
            if (streakWave > 0.54D) return AlpineGlacialValleyCarver.resolveModState("vitreous_stone", Blocks.CALCITE);
            if (arcWave > 0.44D) return calcite;
            if (patchN > 0.18D) return AlpineGlacialValleyCarver.resolveModState("mirage_strata_stone", Blocks.DIORITE);
            return fineN > 0.0D ? Blocks.DIORITE.defaultBlockState() : stone;
        }
        if ("aura_alpine".equals(biomePath)) {
            // Pure Aura + Aegis pass walls (0 fulgurite, 0 copper, 0 Glacial ice!)
            if (streakWave > 0.64D) return y >= 138 ? zephyrIce : calcite;
            if (arcWave > 0.48D) return calcite;
            if (patchN > 0.24D) return aegisStone;
            if (patchN < -0.20D) return Blocks.DIORITE.defaultBlockState();
            return fineN > 0.0D ? andesite : stone;
        }
        // storm_swept_ridges: Packed/Zephyr Ice couloir streaks + Wind-Sheared/Charged Fulgurite & Raw Copper lightning scars!
        if (streakWave > 0.62D) {
            return fineN > 0.40D ? zephyrIce : (streakWave > 0.84D ? blueIce : packedIce);
        }
        if (arcWave > 0.72D) {
            if (arcWave > 0.91D && fineN > 0.55D) return chargedFulgurite;
            if (fineN < -0.45D && y >= 120) return copperOre;
            return fineN > 0.0D ? windFulgurite : fulguriteBlock;
        }
        if (arcWave > 0.62D && fineN > 0.68D && y >= 126) {
            return rawCopper;
        }
        if (patchN > 0.26D) return aegisStone;
        if (patchN > -0.15D) return andesite;
        return y < 112 ? deepslate : (fineN > 0.0D ? stone : tuff);
    }

    @Nullable
    private static String resolvePassBiomePath(
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            ChunkAccess chunk,
            boolean hasLiveChunkBiomes,
            int wx, int wy, int wz
    ) {
        Holder<Biome> h = null;
        if (hasLiveChunkBiomes) {
            try {
                h = chunk.getNoiseBiome(wx >> 2, wy >> 2, wz >> 2);
            } catch (Throwable ignored) {
            }
        }
        if (h == null && biomeGetter != null) {
            try {
                h = biomeGetter.apply(new BlockPos(wx, wy, wz));
            } catch (Throwable ignored) {
            }
        }
        if (h == null && !hasLiveChunkBiomes) {
            try {
                h = chunk.getNoiseBiome(wx >> 2, wy >> 2, wz >> 2);
            } catch (Throwable ignored) {
            }
        }
        String path = AlpineLandformLocator.extractEntropicaBiomePath(h);
        if (path != null && AlpineLandformLocator.STORM_PASS_BIOMES.contains(path)) {
            return path;
        }
        return !hasLiveChunkBiomes && biomeGetter == null && path == null ? "storm_swept_ridges" : null;
    }
}
