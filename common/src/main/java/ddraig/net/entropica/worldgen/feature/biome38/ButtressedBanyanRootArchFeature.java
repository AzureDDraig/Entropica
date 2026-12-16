package ddraig.net.entropica.worldgen.feature.biome38;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #38 Feature #7: Buttressed Banyan Root Arch ({@code whispering_grove_buttressed_banyan_root_arch}).
 * Builds a walk-through natural root arch (height 5-6, span 5-7) strictly out of full
 * {@code lagoon_banyan_log} and {@code lagoon_banyan_wood} cubes, capped with {@code whispering_moss}
 * cubes and draped underneath with hanging 2-block {@code canopy_whisper_tendril} strands.
 */
public class ButtressedBanyanRootArchFeature extends Feature<NoneFeatureConfiguration> {

    public ButtressedBanyanRootArchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int ox = origin.getX();
        int oz = origin.getZ();
        if (!Biome38FeatureHelper.isWithinWriteWindow(center, ox - 6, oz - 6)
                || !Biome38FeatureHelper.isWithinWriteWindow(center, ox + 6, oz + 6)) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        Direction.Axis spanAxis = alongX ? Direction.Axis.X : Direction.Axis.Z;
        int span = 5 + random.nextInt(3); // 5..7 block total span
        int archHeight = 5 + random.nextInt(2); // 5..6 blocks tall above baseY
        int startS = -(span / 2);
        int endS = startS + span - 1;

        int xA = ox + (alongX ? startS : 0);
        int zA = oz + (alongX ? 0 : startS);
        int xB = ox + (alongX ? endS : 0);
        int zB = oz + (alongX ? 0 : endS);

        int yA = Biome38FeatureHelper.findGroundYNear(level, center, cursor, xA, origin.getY(), zA, 4, 6);
        int yB = Biome38FeatureHelper.findGroundYNear(level, center, cursor, xB, origin.getY(), zB, 4, 6);
        if (yA == Integer.MIN_VALUE || yB == Integer.MIN_VALUE || Math.abs(yA - yB) > 3) {
            return false;
        }

        int baseY = Math.min(yA, yB);
        if (baseY + archHeight + 3 >= level.getMaxY() - 2) {
            return false;
        }

        // Verify clear air across the arch crown and walk-through portal
        for (int s = startS; s <= endS; s++) {
            int px = ox + (alongX ? s : 0);
            int pz = oz + (alongX ? 0 : s);
            cursor.set(px, baseY + archHeight, pz);
            if (!Biome38FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState logY = Biome38FeatureHelper.lagoonBanyanLog(Direction.Axis.Y);
        BlockState logSpan = Biome38FeatureHelper.lagoonBanyanLog(spanAxis);
        BlockState woodY = Biome38FeatureHelper.lagoonBanyanWood(Direction.Axis.Y);
        BlockState woodSpan = Biome38FeatureHelper.lagoonBanyanWood(spanAxis);
        BlockState rootStone = Biome38FeatureHelper.abyssalRootStone();
        BlockState whisperMoss = Biome38FeatureHelper.whisperingMoss();

        // 1. Anchor buttressed root-collar feet at startS and endS
        int[] footPositions = {startS, endS};
        for (int idx = 0; idx < footPositions.length; idx++) {
            int fs = footPositions[idx];
            int outwardStep = (idx == 0) ? -1 : 1;
            int fx = ox + (alongX ? fs : 0);
            int fz = oz + (alongX ? 0 : fs);

            // Root-stone & whispering-moss collar around each foot
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    int cx = fx + dx;
                    int cz = fz + dz;
                    int cy = Biome38FeatureHelper.findGroundYNear(level, center, cursor, cx, baseY, cz, 2, 3);
                    if (cy != Integer.MIN_VALUE && Math.abs(cy - baseY) <= 2) {
                        BlockState collarCap = (dx == 0 && dz == 0) ? rootStone : whisperMoss;
                        Biome38FeatureHelper.fillFoundationDown(level, center, cursor, cx, cy, cz, rootStone, collarCap, 4);
                    }
                }
            }

            // Main vertical banyan root pillar
            Biome38FeatureHelper.fillFoundationDown(level, center, cursor, fx, baseY, fz, rootStone, logY, 4);
            for (int dy = 1; dy <= archHeight - 1; dy++) {
                BlockState seg = (dy == archHeight - 1) ? woodY : logY;
                Biome38FeatureHelper.safeSetBlock(level, center, cursor, fx, baseY + dy, fz, seg);
            }

            // Outward & lateral pure-cube wood buttress toes (leaving inner walkway wide open)
            int outX = fx + (alongX ? outwardStep : 0);
            int outZ = fz + (alongX ? 0 : outwardStep);
            Biome38FeatureHelper.safeSetSoft(level, center, cursor, outX, baseY + 1, outZ, woodY);
            Biome38FeatureHelper.safeSetSoft(level, center, cursor, outX, baseY + 2, outZ, woodY);

            for (int w = -1; w <= 1; w += 2) {
                int sideX = fx + (alongX ? 0 : w);
                int sideZ = fz + (alongX ? w : 0);
                Biome38FeatureHelper.safeSetSoft(level, center, cursor, sideX, baseY + 1, sideZ, woodY);
                if (random.nextBoolean()) {
                    Biome38FeatureHelper.safeSetSoft(level, center, cursor, sideX, baseY + 2, sideZ, whisperMoss);
                }
            }
        }

        // 2. Build arched banyan crown span (height 5-6 above baseY, >= 4 clear headroom in center)
        int tendrilsHung = 0;
        for (int s = startS + 1; s <= endS - 1; s++) {
            int px = ox + (alongX ? s : 0);
            int pz = oz + (alongX ? 0 : s);
            boolean isShoulder = (s == startS + 1 || s == endS - 1);
            boolean isCenter = (Math.abs(s) <= 1);

            if (isShoulder) {
                // Arched haunch stepping cleanly from pillar to upper crown
                Biome38FeatureHelper.safeSetBlock(level, center, cursor, px, baseY + archHeight - 1, pz, woodY);
                Biome38FeatureHelper.safeSetBlock(level, center, cursor, px, baseY + archHeight, pz, woodSpan);
                Biome38FeatureHelper.safeSetSoft(level, center, cursor, px, baseY + archHeight + 1, pz, whisperMoss);
            } else {
                // Walk-through central root beam (>= 4-5 blocks clear headroom underneath)
                Biome38FeatureHelper.safeSetBlock(level, center, cursor, px, baseY + archHeight, pz, logSpan);
                Biome38FeatureHelper.safeSetSoft(level, center, cursor, px, baseY + archHeight + 1, pz, whisperMoss);

                // Braided lateral banyan wood ribs flanking the apex
                if (isCenter) {
                    for (int w = -1; w <= 1; w += 2) {
                        int wx = px + (alongX ? 0 : w);
                        int wz = pz + (alongX ? w : 0);
                        Biome38FeatureHelper.safeSetSoft(level, center, cursor, wx, baseY + archHeight, wz, woodSpan);
                        if (s == 0 || random.nextBoolean()) {
                            Biome38FeatureHelper.safeSetSoft(level, center, cursor, wx, baseY + archHeight + 1, wz, whisperMoss);
                        }
                        if (tendrilsHung < 4 && (s == 0 || random.nextBoolean())) {
                            int hung = Biome38FeatureHelper.hangCanopyWhisperTendrilDirect(
                                    level, center, cursor, random, wx, baseY + archHeight - 1, wz, 2);
                            if (hung > 0) {
                                tendrilsHung++;
                            }
                        }
                    }
                }
            }
        }

        // Guarantee at least one hanging 2-block canopy_whisper_tendril beneath the arch haunch if lateral spots were blocked
        if (tendrilsHung == 0) {
            int hx = ox + (alongX ? (startS + 1) : 0);
            int hz = oz + (alongX ? 0 : (startS + 1));
            Biome38FeatureHelper.hangCanopyWhisperTendrilDirect(
                    level, center, cursor, random, hx, baseY + archHeight - 2, hz, 2);
        }

        return true;
    }
}
