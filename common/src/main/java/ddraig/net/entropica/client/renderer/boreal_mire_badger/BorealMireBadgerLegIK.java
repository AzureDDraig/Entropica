package ddraig.net.entropica.client.renderer.boreal_mire_badger;

import net.minecraft.util.Mth;

/**
 * Pure, mathematically exact, headless-testable 2-Bone Law-of-Cosines Mustelid Leg
 * Inverse Kinematics solver for the Boreal Mire-Badger (entropica:boreal_mire_badger).
 *
 * <p>Model-space limb segment lengths (16.0 model units = 1.0 block, Mojmap +Y Down, -Z Forward, +Z Back):
 * <ul>
 *   <li>Front digging forelimb: shoulder {@code y=7.5, z=-5.2} -> elbow {@code y=4.0, z=-5.0}
 *       ({@code L1 = hypot(3.5, 0.2)}), elbow -> carpus/paw {@code y=1.8, z=-5.3}
 *       ({@code L2 = hypot(2.2, 0.3)}), rest ankle offset {@code dy=5.7, dz=-0.1}.</li>
 *   <li>Hind plantigrade/digging limb: hip {@code y=8.0, z=5.5} -> hock {@code y=4.2, z=5.9}
 *       ({@code L1 = hypot(3.8, 0.4)}), hock -> paw {@code y=1.8, z=5.6}
 *       ({@code L2 = hypot(2.4, 0.3)}), rest ankle offset {@code dy=6.2, dz=+0.1}.</li>
 * </ul>
 */
public final class BorealMireBadgerLegIK {

    public static final float FRONT_UPPER_LENGTH = (float) Math.hypot(3.5D, 0.2D);
    public static final float FRONT_LOWER_LENGTH = (float) Math.hypot(2.2D, 0.3D);
    public static final float HIND_UPPER_LENGTH = (float) Math.hypot(3.8D, 0.4D);
    public static final float HIND_LOWER_LENGTH = (float) Math.hypot(2.4D, 0.3D);

    public static final float FRONT_REST_ANKLE_DY = 5.7F;
    public static final float FRONT_REST_ANKLE_DZ = -0.1F;
    public static final float HIND_REST_ANKLE_DY = 6.2F;
    public static final float HIND_REST_ANKLE_DZ = 0.1F;

    public static final float BEND_ELBOW_BACKWARD = 1.0F;
    public static final float BEND_HOCK_BACKWARD = 1.0F;
    public static final float BEND_FORWARD = -1.0F;

    public static final float MAX_FOOT_DELTA_BLOCKS = 0.55F;
    public static final float MAX_SLOPE_PITCH_RAD = 0.30F;
    public static final float MAX_SLOPE_ROLL_RAD = 0.20F;

    private static final LegChainSolution FRONT_REST_SOLUTION = solveLegChain(
            FRONT_UPPER_LENGTH,
            FRONT_LOWER_LENGTH,
            FRONT_REST_ANKLE_DZ,
            FRONT_REST_ANKLE_DY,
            BEND_ELBOW_BACKWARD,
            0.0F
    );

    private static final LegChainSolution HIND_REST_SOLUTION = solveLegChain(
            HIND_UPPER_LENGTH,
            HIND_LOWER_LENGTH,
            HIND_REST_ANKLE_DZ,
            HIND_REST_ANKLE_DY,
            BEND_HOCK_BACKWARD,
            0.0F
    );

    private BorealMireBadgerLegIK() {
    }

    public record LegChainSolution(
            float legPitchRad,
            float shinPitchRad,
            float pawPitchRad,
            float clampedReach
    ) {
    }

    public static float clampFootDeltaBlocks(float rawDeltaBlocks) {
        if (!Float.isFinite(rawDeltaBlocks)) {
            return 0.0F;
        }
        return Mth.clamp(rawDeltaBlocks, -MAX_FOOT_DELTA_BLOCKS, MAX_FOOT_DELTA_BLOCKS);
    }

    public static LegChainSolution solveLegChain(
            float upperLen,
            float lowerLen,
            float dzTarget,
            float dyTarget,
            float bendSign,
            float groundSlopePitchRad
    ) {
        float l1 = Float.isFinite(upperLen) ? Math.max(0.5F, upperLen) : FRONT_UPPER_LENGTH;
        float l2 = Float.isFinite(lowerLen) ? Math.max(0.5F, lowerLen) : FRONT_LOWER_LENGTH;
        float dz = Float.isFinite(dzTarget) ? dzTarget : 0.0F;
        float dy = Float.isFinite(dyTarget) ? dyTarget : FRONT_REST_ANKLE_DY;
        float slope = Float.isFinite(groundSlopePitchRad) ? groundSlopePitchRad : 0.0F;
        float sign = (!Float.isFinite(bendSign) || bendSign >= 0.0F) ? 1.0F : -1.0F;

        float minReach = Math.abs(l1 - l2) + 0.12F;
        float maxReach = Math.max(minReach + 0.01F, (l1 + l2) * 0.992F);
        float rawReach = (float) Math.hypot(dz, dy);
        float d = Mth.clamp(rawReach, minReach, maxReach);

        float safeDy = Math.max(0.25F, dy);
        float rayAngle = (float) Math.atan2(dz, safeDy);

        float cosAlpha = Mth.clamp((l1 * l1 + d * d - l2 * l2) / (2.0F * l1 * d), -1.0F, 1.0F);
        float alpha = (float) Math.acos(cosAlpha);
        float legPitchRad = rayAngle + sign * alpha;

        float cosGamma = Mth.clamp((l1 * l1 + l2 * l2 - d * d) / (2.0F * l1 * l2), -1.0F, 1.0F);
        float gamma = (float) Math.acos(cosGamma);
        float shinPitchRad = -sign * ((float) Math.PI - gamma);

        float pawPitchRad = -(legPitchRad + shinPitchRad) + slope;
        return new LegChainSolution(legPitchRad, shinPitchRad, pawPitchRad, d);
    }

    public static LegChainSolution solveLegChain(
            float upperLen,
            float lowerLen,
            float dzTarget,
            float dyTarget,
            float bendSign
    ) {
        return solveLegChain(upperLen, lowerLen, dzTarget, dyTarget, bendSign, 0.0F);
    }

    public static LegChainSolution solveFrontLegDelta(float dzTarget, float dyTarget, float netPawSlopePitchRad) {
        LegChainSolution solved = solveLegChain(
                FRONT_UPPER_LENGTH,
                FRONT_LOWER_LENGTH,
                dzTarget,
                dyTarget,
                BEND_ELBOW_BACKWARD,
                netPawSlopePitchRad
        );
        return new LegChainSolution(
                solved.legPitchRad() - FRONT_REST_SOLUTION.legPitchRad(),
                solved.shinPitchRad() - FRONT_REST_SOLUTION.shinPitchRad(),
                solved.pawPitchRad() - FRONT_REST_SOLUTION.pawPitchRad(),
                solved.clampedReach()
        );
    }

    public static LegChainSolution solveHindLegDelta(float dzTarget, float dyTarget, float netPawSlopePitchRad) {
        LegChainSolution solved = solveLegChain(
                HIND_UPPER_LENGTH,
                HIND_LOWER_LENGTH,
                dzTarget,
                dyTarget,
                BEND_HOCK_BACKWARD,
                netPawSlopePitchRad
        );
        return new LegChainSolution(
                solved.legPitchRad() - HIND_REST_SOLUTION.legPitchRad(),
                solved.shinPitchRad() - HIND_REST_SOLUTION.shinPitchRad(),
                solved.pawPitchRad() - HIND_REST_SOLUTION.pawPitchRad(),
                solved.clampedReach()
        );
    }

    public static float computeBodySlopePitch(float flBlocks, float frBlocks, float blBlocks, float brBlocks) {
        float frontAvg = 0.5F * (clampFootDeltaBlocks(flBlocks) + clampFootDeltaBlocks(frBlocks));
        float hindAvg = 0.5F * (clampFootDeltaBlocks(blBlocks) + clampFootDeltaBlocks(brBlocks));
        float rawPitch = -(float) Math.atan2(frontAvg - hindAvg, 0.72F) * 0.55F;
        return Mth.clamp(rawPitch, -MAX_SLOPE_PITCH_RAD, MAX_SLOPE_PITCH_RAD);
    }

    public static float computeBodySlopeRoll(float flBlocks, float frBlocks, float blBlocks, float brBlocks) {
        float leftAvg = 0.5F * (clampFootDeltaBlocks(flBlocks) + clampFootDeltaBlocks(blBlocks));
        float rightAvg = 0.5F * (clampFootDeltaBlocks(frBlocks) + clampFootDeltaBlocks(brBlocks));
        float rawRoll = -(float) Math.atan2(leftAvg - rightAvg, 0.68F) * 0.35F;
        return Mth.clamp(rawRoll, -MAX_SLOPE_ROLL_RAD, MAX_SLOPE_ROLL_RAD);
    }

    public static float computePelviThoracicOffsetBlocks(float flBlocks, float frBlocks, float blBlocks, float brBlocks) {
        float fl = clampFootDeltaBlocks(flBlocks);
        float fr = clampFootDeltaBlocks(frBlocks);
        float bl = clampFootDeltaBlocks(blBlocks);
        float br = clampFootDeltaBlocks(brBlocks);
        float avg = 0.25F * (fl + fr + bl + br);
        float lowest = Math.min(Math.min(fl, fr), Math.min(bl, br));
        float biased = Math.min(avg, lowest + 0.16F);
        return Mth.clamp(biased, -0.36F, 0.36F);
    }

    public static float computeWalkStanceWeight(float walkPos, float walkSpeed, boolean isDiagonalPairB) {
        float speedFactor = Mth.clamp(walkSpeed / 0.32F, 0.0F, 1.0F);
        if (speedFactor <= 1.0E-3F) {
            return 1.0F;
        }
        float cycle = ((walkPos * 2.4F) / (1.20F * Mth.TWO_PI)) % 1.0F;
        if (cycle < 0.0F) {
            cycle += 1.0F;
        }
        if (isDiagonalPairB) {
            cycle = (cycle + 0.5F) % 1.0F;
        }
        float groundedWeight;
        if (cycle <= 0.45F) {
            groundedWeight = 1.0F;
        } else if (cycle <= 0.65F) {
            groundedWeight = Mth.lerp((cycle - 0.45F) / 0.20F, 1.0F, 0.35F);
        } else if (cycle <= 0.88F) {
            groundedWeight = 0.35F;
        } else {
            groundedWeight = Mth.lerp((cycle - 0.88F) / 0.12F, 0.35F, 1.0F);
        }
        return Mth.lerp(speedFactor, 1.0F, groundedWeight);
    }
}
