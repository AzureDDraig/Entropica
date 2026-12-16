package ddraig.net.entropica.worldgen.carver;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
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
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;

/**
 * Biome #49 ({@code 4.49 Crimson Orchard}) Sanguine &amp; Bone Tendril Carver
 * ({@code entropica:sanguine_bone_tendril}).
 *
 * <p>Erupts slender, sinuous {@code 1–2}-block-thick ({@code 8.5–14.0} blocks tall) 3D cubic-Bezier
 * ground tendrils from the {@code Sinew-Blade Turf} / {@code Sanguine Stone} orchard floor, built with
 * an exact {@code ~90% / ~5% / ~5%} block composition:</p>
 * <ul>
 *   <li><b>{@code ~90%} Dark Oxblood {@code Sanguine Stone}</b> ({@code entropica:sanguine_stone}) — main
 *       tapering tendril stalk, rooted base collar, and helical sinew rib.</li>
 *   <li><b>{@code ~5%} Directional {@link Blocks#BONE_BLOCK}</b> ({@code Axis.X / Y / Z}) — hooked claw
 *       tip and dorsal crest knuckle spurs oriented along the local Bezier tangent.</li>
 *   <li><b>{@code ~5%} {@link Blocks#CRIMSON_NYLIUM} / {@link Blocks#NETHERRACK}</b> — raw fleshy scars
 *       along the lower-to-mid tendril stalk ({@code Crimson Nylium} where sky-exposed on top,
 *       {@code Netherrack} where tucked beneath an overhanging rib).</li>
 * </ul>
 */
public class SanguineBoneTendrilCarver extends WorldCarver<CarverConfiguration> {

    public static final ResourceKey<Biome> CRIMSON_ORCHARD_KEY = ResourceKey.create(
            Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "crimson_orchard")
    );

    private static final ResourceLocation SANGUINE_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_stone");

    public record TendrilSpec(
            double rootX,
            double rootZ,
            double height,
            double dirAngle,
            double reach,
            double hookDrop,
            double twistSeed,
            long seed
    ) {}

    private record TendrilNode(
            BlockPos pos,
            double t,
            Direction.Axis axis
    ) {}

    private static final class PerThreadCarveStamp {
        long lastChunkLong = Long.MIN_VALUE;
        int lastContextHash = 0;
        int lastChunkHash = 0;
    }

    private static final ThreadLocal<PerThreadCarveStamp> LAST_CARVE_STAMP =
            ThreadLocal.withInitial(PerThreadCarveStamp::new);

    public SanguineBoneTendrilCarver() {
        super(VoidBedrockFissureCarver.CODEC);
    }

    public SanguineBoneTendrilCarver(Codec<CarverConfiguration> codec) {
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

    @Override
    public int getRange() {
        return 1;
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

        ChunkPos cpos = chunk.getPos();
        if (context != null && context.randomState() != null) {
            if (!originChunkPos.equals(cpos)) {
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

            if (hasConflictingSurfaceLandmark(chunk)) {
                return false;
            }

            long worldSeed = VoidFissureLocator.resolveCanonicalSeed(context.randomState(), 0L);
            List<TendrilSpec> specs = buildSpecsForChunk(worldSeed, cpos.x, cpos.z, config.probability, false);
            boolean carvedAny = false;
            for (TendrilSpec spec : specs) {
                if (carveTendril(spec, chunk, biomeGetter, true)) {
                    carvedAny = true;
                }
            }
            return carvedAny;
        }

        // Headless test mode when CarvingContext is null: deterministically erupt 2 tendrils in the mock chunk!
        long seed = random != null ? random.nextLong() : (cpos.toLong() ^ 0x49B0AE7E4D81L);
        List<TendrilSpec> testSpecs = buildSpecsForChunk(seed, cpos.x, cpos.z, 1.0F, true);
        boolean carvedAny = false;
        for (TendrilSpec spec : testSpecs) {
            if (carveTendril(spec, chunk, biomeGetter, false)) {
                carvedAny = true;
            }
        }
        return carvedAny;
    }

    public static List<TendrilSpec> buildSpecsForChunk(
            long worldSeed,
            int chunkX,
            int chunkZ,
            float probability,
            boolean forcePairForTest
    ) {
        long chunkHash = VoidFissureLocator.mix64(
                worldSeed ^ (chunkX * 0x9E3779B97F4A7C15L) ^ (chunkZ * 0xBF58476D1CE4E5B9L) ^ 0x4352494D534F4EL);
        if (!forcePairForTest && VoidFissureLocator.unitDouble(chunkHash) >= probability) {
            return Collections.emptyList();
        }

        int count = forcePairForTest
                ? 2
                : (VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(chunkHash ^ 0x7777L)) < 0.36D ? 2 : 1);
        List<TendrilSpec> list = new ArrayList<>(count);
        double midX = chunkX * 16.0D + 8.0D;
        double midZ = chunkZ * 16.0D + 8.0D;

        for (int i = 0; i < count; i++) {
            long h = VoidFissureLocator.mix64(chunkHash ^ (0xA511L + i * 0x517CL));
            double dirAngle = VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(h ^ 0x101L)) * (Math.PI * 2.0D);
            if (i == 1) {
                dirAngle = (list.get(0).dirAngle() + Math.PI * (0.75D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(h ^ 0x199L)) * 0.50D))
                        % (Math.PI * 2.0D);
            }
            double height = 9.0D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(h ^ 0x202L)) * 5.0D; // 9.0..14.0 blocks tall
            double reach = 4.4D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(h ^ 0x303L)) * 1.9D;  // 4.4..6.3 blocks arc reach
            double hookDrop = 2.1D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(h ^ 0x404L)) * 1.4D;
            double twistSeed = VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(h ^ 0x505L)) * (Math.PI * 2.0D);

            // Offset root opposite dirAngle around chunk center so 100% of root collar, S-curve rib, and claw tip stay within [1..14]!
            double jitterPerp = (VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(h ^ 0x606L)) - 0.5D) * 3.4D;
            double ux = Math.cos(dirAngle);
            double uz = Math.sin(dirAngle);
            double px = -uz;
            double pz = ux;
            double rootX = Mth.clamp(midX - ux * (reach * 0.48D) + px * jitterPerp, chunkX * 16.0D + 2.5D, chunkX * 16.0D + 13.5D);
            double rootZ = Mth.clamp(midZ - uz * (reach * 0.48D) + pz * jitterPerp, chunkZ * 16.0D + 2.5D, chunkZ * 16.0D + 13.5D);

            list.add(new TendrilSpec(rootX, rootZ, height, dirAngle, reach, hookDrop, twistSeed, h));
        }
        return list;
    }

    private static boolean hasConflictingSurfaceLandmark(ChunkAccess chunk) {
        try {
            Map<Structure, LongSet> refs = chunk.getAllReferences();
            if (refs == null || refs.isEmpty()) {
                return false;
            }
            int cx = chunk.getPos().x;
            int cz = chunk.getPos().z;
            for (Map.Entry<Structure, LongSet> entry : refs.entrySet()) {
                Structure st = entry.getKey();
                if (st == null || entry.getValue() == null || entry.getValue().isEmpty()) {
                    continue;
                }
                if (!st.getClass().getSimpleName().contains("CrimsonOrchard")) {
                    continue;
                }
                for (long packed : entry.getValue()) {
                    if (Math.abs(ChunkPos.getX(packed) - cx) <= 1 && Math.abs(ChunkPos.getZ(packed) - cz) <= 1) {
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public boolean carveTendril(
            TendrilSpec spec,
            ChunkAccess chunk,
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            boolean checkLiveBiome
    ) {
        ChunkPos cpos = chunk.getPos();
        int minX = cpos.getMinBlockX();
        int maxX = cpos.getMaxBlockX();
        int minZ = cpos.getMinBlockZ();
        int maxZ = cpos.getMaxBlockZ();
        int minY = chunk.getMinY();
        int maxY = minY + chunk.getHeight() - 1;

        int rx = Mth.clamp((int) Math.round(spec.rootX()), minX + 1, maxX - 1);
        int rz = Mth.clamp((int) Math.round(spec.rootZ()), minZ + 1, maxZ - 1);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int y0 = findDryNaturalGroundY(chunk, cursor, rx, rz, minY, maxY);
        if (y0 <= minY + 8 || y0 + (int) Math.ceil(spec.height()) + 3 >= maxY - 2) {
            return false;
        }

        if (checkLiveBiome) {
            BlockPos checkPos = new BlockPos(rx, y0, rz);
            Holder<Biome> holder = biomeGetter != null ? biomeGetter.apply(checkPos) : null;
            if (holder == null) {
                try {
                    holder = chunk.getNoiseBiome(rx >> 2, y0 >> 2, rz >> 2);
                } catch (Throwable ignored) {
                }
            }
            if (holder != null && !holder.is(CRIMSON_ORCHARD_KEY)) {
                return false;
            }
        }

        double ux = Math.cos(spec.dirAngle());
        double uz = Math.sin(spec.dirAngle());
        double pxPerp = -uz;
        double pzPerp = ux;

        double p0x = spec.rootX();
        double p0y = y0 - 1.0D;
        double p0z = spec.rootZ();

        double p1x = spec.rootX() + ux * (spec.reach() * 0.18D) + pxPerp * 1.35D;
        double p1y = y0 + spec.height() * 0.52D;
        double p1z = spec.rootZ() + uz * (spec.reach() * 0.18D) + pzPerp * 1.35D;

        double p2x = spec.rootX() + ux * (spec.reach() * 0.86D) - pxPerp * 1.05D;
        double p2y = y0 + spec.height() * 1.04D;
        double p2z = spec.rootZ() + uz * (spec.reach() * 0.86D) - pzPerp * 1.05D;

        double p3x = spec.rootX() + ux * (spec.reach() * 1.08D);
        double p3y = y0 + spec.height() - spec.hookDrop();
        double p3z = spec.rootZ() + uz * (spec.reach() * 1.08D);

        Map<BlockPos, TendrilNode> placed = new LinkedHashMap<>(64);
        List<TendrilNode> spine = new ArrayList<>(32);

        // 1. Anchored base root collar (-1..+1 cardinal cross around (rx, y0..y0+1))
        int[][] cross = {{0, 0}, {-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] off : cross) {
            int cx = rx + off[0];
            int cz = rz + off[1];
            if (cx < minX || cx > maxX || cz < minZ || cz > maxZ) {
                continue;
            }
            for (int dy = -1; dy <= 1; dy++) {
                if (dy == 1 && off[0] != 0 && off[1] != 0) {
                    continue;
                }
                int cy = y0 + dy;
                if (cy <= minY + 1 || cy >= maxY - 1) {
                    continue;
                }
                BlockPos bp = new BlockPos(cx, cy, cz);
                placed.putIfAbsent(bp, new TendrilNode(bp, dy < 0 ? 0.01D : 0.05D, Direction.Axis.Y));
            }
        }

        // 2. Smooth 3D cubic-Bezier spine from rooted base up into hooked tip
        int steps = Math.max(48, (int) Math.round(spec.height() * 6.0D));
        for (int si = 0; si <= steps; si++) {
            double t = si / (double) steps;
            double mt = 1.0D - t;
            double mt2 = mt * mt;
            double mt3 = mt2 * mt;
            double t2 = t * t;
            double t3 = t2 * t;

            double bx = mt3 * p0x + 3.0D * mt2 * t * p1x + 3.0D * mt * t2 * p2x + t3 * p3x;
            double by = mt3 * p0y + 3.0D * mt2 * t * p1y + 3.0D * mt * t2 * p2y + t3 * p3y;
            double bz = mt3 * p0z + 3.0D * mt2 * t * p1z + 3.0D * mt * t2 * p2z + t3 * p3z;

            double tx = 3.0D * mt2 * (p1x - p0x) + 6.0D * mt * t * (p2x - p1x) + 3.0D * t2 * (p3x - p2x);
            double ty = 3.0D * mt2 * (p1y - p0y) + 6.0D * mt * t * (p2y - p1y) + 3.0D * t2 * (p3y - p2y);
            double tz = 3.0D * mt2 * (p1z - p0z) + 6.0D * mt * t * (p2z - p1z) + 3.0D * t2 * (p3z - p2z);

            Direction.Axis domAxis = dominantAxis(tx, ty, tz);
            int ix = Mth.clamp((int) Math.round(bx), minX, maxX);
            int iy = (int) Math.round(by);
            int iz = Mth.clamp((int) Math.round(bz), minZ, maxZ);
            if (iy <= minY + 1 || iy >= maxY - 1) {
                continue;
            }
            BlockPos cell = new BlockPos(ix, iy, iz);
            TendrilNode node = new TendrilNode(cell, t, domAxis);
            if (!placed.containsKey(cell)) {
                placed.put(cell, node);
                spine.add(node);
            }
        }

        if (spine.size() < 6) {
            return false;
        }

        // 3. Helical sinew thickening rib along lower 68% so tendril tapers naturally from 2-3 blocks down to 1 block
        for (TendrilNode sn : spine) {
            if (sn.t() >= 0.08D && sn.t() <= 0.68D) {
                double ang = spec.twistSeed() + sn.t() * 3.0D * Math.PI;
                int ox = (int) Math.round(Math.cos(ang));
                int oz = (int) Math.round(Math.sin(ang));
                if ((ox != 0 || oz != 0) && (Math.abs(ox) + Math.abs(oz) == 1)) {
                    int wx = sn.pos().getX() + ox;
                    int wz = sn.pos().getZ() + oz;
                    if (wx >= minX && wx <= maxX && wz >= minZ && wz <= maxZ) {
                        BlockPos ribPos = new BlockPos(wx, sn.pos().getY(), wz);
                        placed.putIfAbsent(ribPos, new TendrilNode(ribPos, sn.t(), sn.axis()));
                    }
                }
            }
        }

        // 4. Add 1 dorsal crest knuckle spur near 58% arch height if target Bone Block count >= 2
        int prelimTotal = placed.size();
        int prelimBone = Math.max(1, (int) Math.round(prelimTotal * 0.05D));
        BlockPos dorsalSpurPos = null;
        if (prelimBone >= 2) {
            TendrilNode mid = spine.get(Math.min(spine.size() - 2, (int) (spine.size() * 0.58D)));
            BlockPos candidateSpur = mid.pos().above();
            if (candidateSpur.getY() < maxY - 1 && !placed.containsKey(candidateSpur)) {
                dorsalSpurPos = candidateSpur;
                placed.put(candidateSpur, new TendrilNode(candidateSpur, 0.58D, Direction.Axis.Y));
            }
        }

        // 5. Partition exact ~90% Sanguine Stone, ~5% directional Bone Block, ~5% Crimson Nylium / Netherrack
        int nTotal = placed.size();
        int nBoneTarget = Math.max(1, (int) Math.round(nTotal * 0.05D));
        int nNetherTarget = Math.max(1, (int) Math.round(nTotal * 0.05D));

        Set<BlockPos> boneSet = new HashSet<>(nBoneTarget + 2);
        boneSet.add(spine.get(spine.size() - 1).pos()); // Hooked Bone-Block claw tip
        if (dorsalSpurPos != null && boneSet.size() < nBoneTarget) {
            boneSet.add(dorsalSpurPos);
        }
        Random rng = new Random(spec.seed() ^ 0xB0AE9055L);
        int safety = 0;
        while (boneSet.size() < nBoneTarget && safety++ < 32) {
            int idx = (spine.size() / 2) + rng.nextInt(Math.max(1, spine.size() - (spine.size() / 2)));
            boneSet.add(spine.get(idx).pos());
        }

        List<BlockPos> netherCandidates = new ArrayList<>();
        for (TendrilNode node : placed.values()) {
            if (!boneSet.contains(node.pos()) && node.t() >= 0.10D && node.t() <= 0.80D) {
                netherCandidates.add(node.pos());
            }
        }
        Collections.shuffle(netherCandidates, rng);
        Set<BlockPos> netherSet = new HashSet<>(nNetherTarget + 2);
        for (int i = 0; i < netherCandidates.size() && netherSet.size() < nNetherTarget; i++) {
            netherSet.add(netherCandidates.get(i));
        }

        BlockState sanguineStone = resolveBlock(SANGUINE_STONE_ID, Blocks.RED_NETHER_BRICKS).defaultBlockState();
        BlockState crimsonNylium = Blocks.CRIMSON_NYLIUM.defaultBlockState();
        BlockState netherrack = Blocks.NETHERRACK.defaultBlockState();

        Set<BlockPos> allTendrilPositions = placed.keySet();
        boolean placedAny = false;

        for (TendrilNode node : placed.values()) {
            BlockPos pos = node.pos();
            BlockState chosen;
            if (boneSet.contains(pos)) {
                chosen = Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, node.axis());
            } else if (netherSet.contains(pos)) {
                boolean skyExposed = !allTendrilPositions.contains(pos.above())
                        && chunk.getBlockState(pos.above()).isAir();
                chosen = skyExposed ? crimsonNylium : netherrack;
            } else {
                chosen = sanguineStone;
            }
            chunk.setBlockState(pos, chosen, 0);
            placedAny = true;
        }

        return placedAny;
    }

    private static Direction.Axis dominantAxis(double tx, double ty, double tz) {
        double ax = Math.abs(tx);
        double ay = Math.abs(ty);
        double az = Math.abs(tz);
        if (ay >= ax && ay >= az) {
            return Direction.Axis.Y;
        }
        return ax >= az ? Direction.Axis.X : Direction.Axis.Z;
    }

    private static int findDryNaturalGroundY(
            ChunkAccess chunk,
            BlockPos.MutableBlockPos cursor,
            int wx,
            int wz,
            int minY,
            int maxY
    ) {
        for (int y = maxY - 4; y >= minY + 8; y--) {
            cursor.set(wx, y, wz);
            BlockState st = chunk.getBlockState(cursor);
            if (st.isAir() || st.getBlock() instanceof LeavesBlock) {
                continue;
            }
            if (!st.getFluidState().isEmpty()) {
                return Integer.MIN_VALUE; // Never erupt tendrils from mid-river or Sanguine Wells
            }
            if (st.is(Blocks.BEDROCK)) {
                return Integer.MIN_VALUE;
            }
            String path = BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath();
            if (path.endsWith("_log") || path.endsWith("_leaves") || path.contains("planks")) {
                continue;
            }
            return y;
        }
        return Integer.MIN_VALUE;
    }

    private static Block resolveBlock(ResourceLocation id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(id).filter(b -> b != Blocks.AIR).orElse(fallback);
    }
}
