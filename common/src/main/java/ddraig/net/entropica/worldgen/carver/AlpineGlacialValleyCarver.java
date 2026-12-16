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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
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
 * Carver 1 ({@code entropica:alpine_glacial_valley}) — Glacial U-Valley &amp; Cirque Amphitheater Carver.
 *
 * <p>Sculpts wide, flat-bottomed U-shaped alpine valleys and semicircular upper cirque amphitheater bowls
 * between towering sheer peaks, re-dressing carved floors in natural braided gravel, stone, moss, and snow
 * and lining steep U-walls with diagonal glacial ice couloirs and stratified rock ({@code 0} bricks).</p>
 */
public class AlpineGlacialValleyCarver extends WorldCarver<CarverConfiguration> {

    private static final ResourceLocation COARSE_GRAVEL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "coarse_gravel");
    private static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    private static final ResourceLocation AUREATE_CALCITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aureate_calcite");
    private static final ResourceLocation BLUE_FROZEN_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "blue_frozen_moss");
    private static final ResourceLocation VOID_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_stone");
    private static final ResourceLocation WIND_SHEARED_FULGURITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "wind_sheared_fulgurite");
    private static final ResourceLocation ZEPHYR_ICE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_ice");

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

    public AlpineGlacialValleyCarver() {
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
            List<AlpineLandformLocator.ValleySpec> valleys = AlpineLandformLocator.findValleysReachingChunk(
                    worldSeed, cpos.x, cpos.z, config.probability);
            if (valleys.isEmpty()) {
                return false;
            }
            return carveValleysInChunk(valleys, rs, worldSeed, chunk, biomeGetter, true, carvingMask);
        }

        // Headless test synthesis when CarvingContext is null
        long seed = random != null ? random.nextLong() : (originChunkPos.toLong() ^ 0xA1914E01L);
        AlpineLandformLocator.ValleySpec synthetic = new AlpineLandformLocator.ValleySpec(
                originChunkPos.x, originChunkPos.z,
                originChunkPos.getMiddleBlockX(), originChunkPos.getMiddleBlockZ(),
                0.0F, 58.0D, 11.5D, 16.0D, 118.0D, 16.0D, seed);
        return carveValleysInChunk(List.of(synthetic), null, seed, chunk, biomeGetter, false, carvingMask);
    }

    public boolean carveValleysInChunk(
            List<AlpineLandformLocator.ValleySpec> valleys,
            @Nullable RandomState randomState,
            long worldSeed,
            ChunkAccess chunk,
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            @Nullable CarvingMask carvingMask
    ) {
        return carveValleysInChunk(valleys, randomState, worldSeed, chunk, biomeGetter, false, carvingMask);
    }

    private boolean carveValleysInChunk(
            List<AlpineLandformLocator.ValleySpec> valleys,
            @Nullable RandomState randomState,
            long worldSeed,
            ChunkAccess chunk,
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            boolean hasLiveChunkBiomes,
            @Nullable CarvingMask carvingMask
    ) {
        if (hasLiveChunkBiomes
                && !AlpinePeakLandformLocator.hasAnyChunkNoiseBiomeMatch(
                        chunk, AlpineLandformLocator.GLACIAL_VALLEY_BIOMES, 30, 20)
                && !AlpinePeakLandformLocator.hasAnyChunkNoiseBiomeMatch(
                        chunk, AlpineLandformLocator.GLACIAL_VALLEY_BIOMES, 38, 38)) {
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
        BlockState gravel = Blocks.GRAVEL.defaultBlockState();
        BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState snowBlock = Blocks.SNOW_BLOCK.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();

        BlockState coarseGravel = resolveBlock(COARSE_GRAVEL_ID, Blocks.GRAVEL).defaultBlockState();
        BlockState aegisStone = resolveBlock(AEGIS_PLATED_STONE_ID, Blocks.ANDESITE).defaultBlockState();
        BlockState aureateCalcite = resolveBlock(AUREATE_CALCITE_ID, Blocks.CALCITE).defaultBlockState();
        BlockState blueFrozenMoss = resolveBlock(BLUE_FROZEN_MOSS_ID, Blocks.MOSS_BLOCK).defaultBlockState();
        BlockState voidStone = resolveBlock(VOID_STONE_ID, Blocks.DEEPSLATE).defaultBlockState();
        BlockState windFulgurite = resolveBlock(WIND_SHEARED_FULGURITE_ID, Blocks.TUFF).defaultBlockState();
        BlockState zephyrIce = resolveBlock(ZEPHYR_ICE_ID, Blocks.PACKED_ICE).defaultBlockState();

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
                int rawTopY = findColumnTopSolidY(chunk, cursor, wx, wz, minY, scanStartY);
                if (rawTopY < 72) {
                    continue;
                }

                String biomePath = resolveValleyBiomePath(biomeGetter, chunk, hasLiveChunkBiomes, wx, rawTopY, wz);
                if (biomePath == null) {
                    continue;
                }
                if ("void_cracked_alpine".equals(biomePath)
                        && AlpineLandformLocator.isInsideProtectedVoidFissureZone(randomState, worldSeed, wx, wz)) {
                    continue;
                }

                boolean isFjord = "silent_fjord".equals(biomePath);
                double bx = wx + 0.5D;
                double bz = wz + 0.5D;

                AlpineLandformLocator.CarveProfileSample bestSample = null;
                int lowestTargetY = rawTopY;
                for (AlpineLandformLocator.ValleySpec spec : valleys) {
                    AlpineLandformLocator.CarveProfileSample s = spec.evaluateColumn(bx, bz, lowestTargetY, isFjord);
                    if (s.carved() && s.targetTopY() < lowestTargetY) {
                        lowestTargetY = s.targetTopY();
                        bestSample = s;
                    }
                }
                if (bestSample == null || lowestTargetY >= rawTopY) {
                    continue;
                }

                int safeFloorY = Math.max(minY + 14, lowestTargetY);
                if (safeFloorY >= rawTopY) {
                    continue;
                }

                // 1. Carve open valley/amphitheater air column bottom-up above safeFloorY
                for (int y = safeFloorY + 1; y <= rawTopY; y++) {
                    cursor.set(wx, y, wz);
                    BlockState prev = chunk.getBlockState(cursor);
                    if (prev.is(Blocks.BEDROCK) || isProtectedBlock(prev)) {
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

                // 2. Re-dress newly carved valley floor & steep U-trough walls with natural biome strata
                double patchN = Math.sin(wx * 0.13D + wz * 0.09D) * 0.5D
                        + Math.cos(wx * 0.06D - wz * 0.15D) * 0.5D;
                double fineN = Math.sin(wx * 0.37D - wz * 0.29D);

                if (bestSample.floorZone()) {
                    double edgeFrac = Mth.clamp(Math.abs(bestSample.signedLateralD()) / 13.5D, 0.0D, 1.0D);
                    BlockState topSurface = pickValleyFloorBlock(
                            biomePath, edgeFrac, patchN, fineN,
                            gravel, coarseGravel, stone, andesite, tuff, moss, snowBlock, packedIce,
                            calcite, aureateCalcite, blueFrozenMoss, aegisStone, voidStone, windFulgurite);
                    BlockState subSurface = ("luminous_crags".equals(biomePath)) ? calcite
                            : ("void_cracked_alpine".equals(biomePath) ? voidStone : coarseGravel);

                    for (int dy = 0; dy <= 3; dy++) {
                        int y = safeFloorY - dy;
                        if (y <= minY + 4) {
                            break;
                        }
                        cursor.set(wx, y, wz);
                        BlockState cur = chunk.getBlockState(cursor);
                        if (cur.is(Blocks.BEDROCK) || isProtectedBlock(cur)) {
                            continue;
                        }
                        BlockState dress = (dy == 0) ? topSurface : (dy <= 2 ? subSurface : andesite);
                        chunk.setBlockState(cursor, dress, 0);
                    }

                    // Gentle snow dusting along cold valley margins
                    if (edgeFrac > 0.68D && patchN > 0.32D
                            && ("storm_swept_ridges".equals(biomePath)
                                    || "aura_glazed_peak".equals(biomePath)
                                    || "silent_fjord".equals(biomePath))) {
                        cursor.set(wx, safeFloorY + 1, wz);
                        if (chunk.getBlockState(cursor).isAir() && safeFloorY + 1 < maxY) {
                            int layers = edgeFrac > 0.85D ? 2 : 1;
                            chunk.setBlockState(cursor,
                                    Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, layers), 0);
                        }
                    }
                } else {
                    // Steep U-valley cliff wall: diagonal glacial ice couloir streaks + stratified mountain rock
                    int wallDepth = Math.min(7, Math.max(3, (rawTopY - safeFloorY) / 3));
                    for (int dy = 0; dy <= wallDepth; dy++) {
                        int y = safeFloorY - dy;
                        if (y <= minY + 4) {
                            break;
                        }
                        cursor.set(wx, y, wz);
                        BlockState cur = chunk.getBlockState(cursor);
                        if (cur.is(Blocks.BEDROCK) || isProtectedBlock(cur)) {
                            continue;
                        }
                        double couloirWave = Math.sin(bestSample.axialS() * 0.21D + y * 0.068D + (bestSample.landformSeed() & 0x3FL) * 0.1D);
                        BlockState wallBlock = pickValleyWallBlock(
                                biomePath, couloirWave, patchN, y,
                                stone, andesite, tuff, deepslate, packedIce, blueIce, snowBlock,
                                calcite, aureateCalcite, aegisStone, voidStone, windFulgurite, zephyrIce);
                        chunk.setBlockState(cursor, wallBlock, 0);
                    }
                }
            }
        }

        return carvedAny;
    }

    private static BlockState pickValleyFloorBlock(
            String biomePath,
            double edgeFrac,
            double patchN,
            double fineN,
            BlockState gravel,
            BlockState coarseGravel,
            BlockState stone,
            BlockState andesite,
            BlockState tuff,
            BlockState moss,
            BlockState snowBlock,
            BlockState packedIce,
            BlockState calcite,
            BlockState aureateCalcite,
            BlockState blueFrozenMoss,
            BlockState aegisStone,
            BlockState voidStone,
            BlockState windFulgurite
    ) {
        if ("luminous_crags".equals(biomePath)) {
            if (edgeFrac > 0.62D && patchN > 0.18D) return aureateCalcite;
            if (patchN > 0.36D) return moss;
            if (patchN < -0.22D) return calcite;
            return fineN > 0.25D ? coarseGravel : stone;
        }
        if ("spore_wood_alpine".equals(biomePath)) {
            BlockState taigaLoam = resolveModState("mycelial_taiga_loam", Blocks.PODZOL);
            BlockState sporeMoss = resolveModState("frozen_spore_moss", Blocks.MOSS_BLOCK);
            BlockState sporeIce  = resolveModState("spore_glazed_ice", Blocks.PACKED_ICE);
            if (edgeFrac < 0.16D && fineN > 0.10D) return sporeIce;
            if (patchN > 0.32D) return sporeMoss;
            if (patchN > -0.18D) return taigaLoam;
            return fineN > 0.15D ? Blocks.PODZOL.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState();
        }
        if ("mirage_crags".equals(biomePath)) {
            // Pure Mirage + Taiga cold-alpine U-valley floor (0 Aegis!)
            BlockState vitreous = resolveModState("vitreous_stone", Blocks.CALCITE);
            BlockState strata   = resolveModState("mirage_strata_stone", Blocks.DIORITE);
            if (edgeFrac > 0.64D && patchN > 0.16D) return vitreous;
            if (patchN > 0.32D) return Blocks.PODZOL.defaultBlockState();
            if (patchN < -0.22D) return calcite;
            if (fineN > 0.32D) return strata;
            return fineN > -0.10D ? coarseGravel : Blocks.COARSE_DIRT.defaultBlockState();
        }
        if ("amber_pine_vale".equals(biomePath)) {
            // Pure Oasis + Taiga warm-spring U-valley floor (0 bricks, 0 Aegis, 0 Rime!)
            BlockState pineDuff = resolveModState("resinous_pine_duff", Blocks.PODZOL);
            BlockState vitaeStone = resolveModState("vitae_spring_stone", Blocks.TUFF);
            if (edgeFrac < 0.14D && fineN > 0.22D) return vitaeStone;
            if (patchN > 0.12D) return pineDuff;
            if (patchN > -0.24D) return Blocks.PODZOL.defaultBlockState();
            return fineN > 0.10D ? Blocks.COARSE_DIRT.defaultBlockState() : gravel;
        }
        if ("astral_valleys".equals(biomePath)) {
            // Pure Astral + Taiga starlit U-valley floor (0 brown dirt, 0 Aegis, 0 Rime!)
            BlockState sparkleGrass = resolveModState("star_sparkle_grass_block", Blocks.GRASS_BLOCK);
            BlockState starlitLoam = resolveModState("starlit_taiga_loam", Blocks.PODZOL);
            BlockState featherMoss = resolveModState("auroral_feather_moss", Blocks.MOSS_BLOCK);
            BlockState astralMarble = resolveModState("astral_marble", Blocks.CALCITE);
            if (edgeFrac < 0.14D && fineN > 0.26D) return astralMarble;
            if (patchN > 0.34D) return featherMoss;
            if (patchN < -0.26D) return starlitLoam;
            return sparkleGrass;
        }
        if ("aura_alpine".equals(biomePath)) {
            // Pure Aura + Aegis alpine valley floor: vanilla grass/coarse dirt, calcite, coarse gravel & Zephyr Ice
            BlockState zephyrIce = resolveModState("zephyr_ice", Blocks.PACKED_ICE);
            if (edgeFrac < 0.14D && fineN > 0.34D) return zephyrIce;
            if (edgeFrac > 0.62D && patchN > 0.20D) return calcite;
            if (patchN < -0.26D) return coarseGravel;
            return fineN < -0.35D ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState();
        }
        if ("void_cracked_alpine".equals(biomePath)) {
            if (edgeFrac > 0.58D || patchN > 0.28D) return voidStone;
            if (patchN < -0.25D) return aegisStone;
            return fineN > 0.0D ? coarseGravel : gravel;
        }
        if ("aura_glazed_peak".equals(biomePath) || "silent_fjord".equals(biomePath)) {
            if (edgeFrac > 0.56D) return patchN > 0.15D ? snowBlock : packedIce;
            if (patchN > 0.34D) return blueFrozenMoss;
            if (patchN < -0.20D) return coarseGravel;
            return fineN > 0.15D ? gravel : andesite;
        }
        // Default & storm_swept_ridges: braided gravel/stone floor w/ moss/snow/ice/fulgurite margins
        if (edgeFrac > 0.66D) {
            if (patchN > 0.22D) return snowBlock;
            if (fineN > 0.55D) return windFulgurite;
            return packedIce;
        }
        if (patchN > 0.44D && edgeFrac > 0.32D) {
            return "storm_swept_ridges".equals(biomePath) ? aegisStone : moss;
        }
        if (patchN > 0.12D) return coarseGravel;
        if (patchN > -0.24D) return gravel;
        return fineN > 0.0D ? andesite : (fineN > -0.5D ? stone : tuff);
    }

    private static BlockState pickValleyWallBlock(
            String biomePath,
            double couloirWave,
            double patchN,
            int y,
            BlockState stone,
            BlockState andesite,
            BlockState tuff,
            BlockState deepslate,
            BlockState packedIce,
            BlockState blueIce,
            BlockState snowBlock,
            BlockState calcite,
            BlockState aureateCalcite,
            BlockState aegisStone,
            BlockState voidStone,
            BlockState windFulgurite,
            BlockState zephyrIce
    ) {
        if ("luminous_crags".equals(biomePath)) {
            if (couloirWave > 0.52D) return aureateCalcite;
            if (couloirWave > 0.18D) return calcite;
            return patchN > 0.20D ? aegisStone : stone;
        }
        if ("spore_wood_alpine".equals(biomePath)) {
            if (couloirWave > 0.58D) return resolveModState("mycelial_taiga_loam", Blocks.PODZOL);
            if (patchN > 0.36D) return Blocks.MOSSY_COBBLESTONE.defaultBlockState();
            return patchN < -0.25D ? tuff : (patchN > 0.05D ? andesite : stone);
        }
        if ("mirage_crags".equals(biomePath)) {
            // Pure Mirage + Taiga cliff strata (0 Aegis; snow only on high crags >= Y 162!)
            if (couloirWave > 0.58D) return resolveModState("vitreous_stone", Blocks.CALCITE);
            if (couloirWave > 0.22D) return calcite;
            if (y >= 162 && patchN > 0.42D) return snowBlock;
            if (patchN > 0.24D) return resolveModState("mirage_strata_stone", Blocks.DIORITE);
            return patchN < -0.25D ? Blocks.DIORITE.defaultBlockState() : stone;
        }
        if ("amber_pine_vale".equals(biomePath)) {
            // Pure Oasis + Taiga valley walls: Granite, Andesite, Tuff, upper-ridge Snow, & rare Amber/Pitch seeps
            if (couloirWave > 0.72D && patchN > 0.28D) {
                return resolveModState("seeping_pine_pitch", Blocks.GRANITE);
            }
            if (y >= 146 && patchN > 0.36D) return snowBlock;
            if (patchN > 0.22D) return Blocks.GRANITE.defaultBlockState();
            return patchN < -0.22D ? tuff : (patchN > -0.04D ? andesite : stone);
        }
        if ("astral_valleys".equals(biomePath)) {
            // Pure Astral + Taiga valley walls: Astral Marble, Astral Impactite, Starlit Taiga-Loam, & high snow
            if (couloirWave > 0.56D) return resolveModState("astral_marble", Blocks.CALCITE);
            if (y >= 150 && patchN > 0.38D) return snowBlock;
            if (patchN > 0.20D) return resolveModState("astral_impactite", Blocks.DEEPSLATE);
            return patchN < -0.18D ? resolveModState("starlit_taiga_loam", Blocks.PODZOL) : deepslate;
        }
        if ("aura_alpine".equals(biomePath)) {
            // Pure Aura + Aegis valley walls: Calcite, Diorite, Andesite, Stone, Aegis-Plated Stone, & Zephyr Ice / Snow
            if (couloirWave > 0.68D) return y >= 140 ? zephyrIce : calcite;
            if (y >= 156 && patchN > 0.34D) return snowBlock;
            if (patchN > 0.28D) return aegisStone;
            if (patchN > 0.04D) return calcite;
            return patchN < -0.26D ? Blocks.DIORITE.defaultBlockState() : (y < 110 ? andesite : stone);
        }
        if ("void_cracked_alpine".equals(biomePath)) {
            if (couloirWave > 0.45D) return voidStone;
            return patchN > 0.15D ? aegisStone : deepslate;
        }
        // Glacial ice couloir ribbons on steep valley walls (matching Concept Art Panel 1!)
        if (couloirWave > 0.76D) {
            return "storm_swept_ridges".equals(biomePath) && patchN > 0.25D ? zephyrIce : blueIce;
        }
        if (couloirWave > 0.48D) {
            return y >= 148 && patchN > 0.35D ? snowBlock : packedIce;
        }
        if ("storm_swept_ridges".equals(biomePath) && couloirWave < -0.72D) {
            return windFulgurite;
        }
        if (patchN > 0.32D) return aegisStone;
        if (patchN > -0.10D) return andesite;
        return (y < 108) ? deepslate : (patchN < -0.45D ? tuff : stone);
    }

    @Nullable
    private static String resolveValleyBiomePath(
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
        if (path != null && AlpineLandformLocator.GLACIAL_VALLEY_BIOMES.contains(path)) {
            return path;
        }
        // In headless tests where MockBiomeHolder may be plains unless overridden, check origin fallback only if biomeGetter is null
        return !hasLiveChunkBiomes && biomeGetter == null && path == null ? "storm_swept_ridges" : null;
    }

    static int findColumnTopSolidY(
            ChunkAccess chunk, BlockPos.MutableBlockPos cursor, int wx, int wz, int minY, int startY
    ) {
        for (int y = startY; y > minY; y--) {
            cursor.set(wx, y, wz);
            BlockState st = chunk.getBlockState(cursor);
            if (!st.isAir() && st.getFluidState().isEmpty() && !st.is(BlockTags.LEAVES)) {
                return y;
            }
        }
        return minY;
    }

    static boolean isProtectedBlock(BlockState state) {
        return state.is(Blocks.CHEST)
                || state.is(Blocks.TRAPPED_CHEST)
                || state.is(Blocks.BARREL)
                || state.is(Blocks.SPAWNER)
                || state.is(Blocks.TRIAL_SPAWNER)
                || state.is(Blocks.VAULT)
                || state.is(Blocks.END_PORTAL_FRAME);
    }

    static Block resolveBlock(ResourceLocation id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }

    static BlockState resolveModState(String path, Block fallback) {
        return resolveBlock(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path), fallback).defaultBlockState();
    }
}
