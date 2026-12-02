package ddraig.net.entropica.client.renderer.vapor_mist_wolf;

import net.minecraft.util.Mth;

/**
 * Pure, mathematically exact, headless-testable 2-Bone Law-of-Cosines Canine Leg
 * Inverse Kinematics solver for the Vapor-Mist Wolf (entropica:vapor_mist_wolf).
 *
 * <p>Model-space limb segment lengths (16.0 model units = 1.0 block, Mojmap +Y Down, -Z Forward, +Z Back):
 * <ul>
 *   <li>Front forelimb: shoulder {@code y=11.0, z=-5.5} -> elbow {@code y=6.0, z=-5.5} ({@code L1 = 5.0}),
 *       elbow -> carpus/paw {@code y=2.0, z=-5.7} ({@code L2 = hypot(4.0, 0.2) ~= 4.005}), elbow bends backward (+Z).</li>
 *   <li>Hind digitigrade limb: hip {@code y=11.0, z=6.8} -> hock {@code y=6.0, z=7.3} ({@code L1 = hypot(5.0, 0.5) ~= 5.025}),
 *       hock -> paw {@code y=2.0, z=6.9} ({@code L2 = hypot(4.0, 0.4) ~= 4.020}), hock bends backward (+Z).</li>
 * </ul>
 */
public final class VaporMistWolfLegIK {

    public static final float FRONT_UPPER_LENGTH = 5.0F;
    public static final float FRONT_LOWER_LENGTH = (float) Math.hypot(4.0D, 0.2D);
    public static final float HIND_UPPER_LENGTH = (float) Math.hypot(5.0D, 0.5D);
    public static final float HIND_LOWER_LENGTH = (float) Math.hypot(4.0D, 0.4D);

    public static final float REST_ANKLE_DY = 9.0F;
    public static final float FRONT_REST_ANKLE_DZ = -0.2F;
    public static final float HIND_REST_ANKLE_DZ = 0.1F;

    public static final float BEND_ELBOW_BACKWARD = 1.0F;
    public static final float BEND_HOCK_BACKWARD = 1.0F;
    public static final float BEND_FORWARD = -1.0F;

    public static final float MAX_FOOT_DELTA_BLOCKS = 0.65F;
    public static final float MAX_SLOPE_PITCH_RAD = 0.32F;
    public static final float MAX_SLOPE_ROLL_RAD = 0.20F;

    private static final LegChainSolution FRONT_REST_SOLUTION = solveLegChain(
            FRONT_UPPER_LENGTH,
            FRONT_LOWER_LENGTH,
            FRONT_REST_ANKLE_DZ,
            REST_ANKLE_DY,
            BEND_ELBOW_BACKWARD,
            0.0F
    );

    private static final LegChainSolution HIND_REST_SOLUTION = solveLegChain(
            HIND_UPPER_LENGTH,
            HIND_LOWER_LENGTH,
            HIND_REST_ANKLE_DZ,
            REST_ANKLE_DY,
            BEND_HOCK_BACKWARD,
            0.0F
    );

    private VaporMistWolfLegIK() {
    }

    /**
     * Exact 2-bone IK pitch angles (in Mojmap ModelPart radians, where +xRot swings downward-hanging limbs toward +Z)
     * plus the clamped shoulder/hip-to-ankle distance in model units.
     */
    public record LegChainSolution(
            float legPitchRad,
            float shinPitchRad,
            float pawPitchRad,
            float clampedReach
    ) {
    }

    /**
     * Clamps raw world block height delta (groundTopY - entityY) to a safe stepping envelope and guards NaN/Inf.
     */
    public static float clampFootDeltaBlocks(float rawDeltaBlocks) {
        if (!Float.isFinite(rawDeltaBlocks)) {
            return 0.0F;
        }
        return Mth.clamp(rawDeltaBlocks, -MAX_FOOT_DELTA_BLOCKS, MAX_FOOT_DELTA_BLOCKS);
    }

    /**
     * Solves a 2-bone canine leg chain using the exact Law of Cosines with reach clamped strictly to
     * {@code [|L1 - L2| + 0.15F, (L1 + L2) * 0.992F]} so {@code acos} never produces {@code NaN}.
     *
     * @param upperLen            upper segment length L1 in model units (shoulder/hip to elbow/hock)
     * @param lowerLen            lower segment length L2 in model units (elbow/hock to ankle/paw)
     * @param dzTarget            target ankle Z offset from hip/shoulder in model units (-Z forward, +Z backward)
     * @param dyTarget            target ankle Y offset from hip/shoulder in model units (+Y downward toward ground)
     * @param bendSign            +1.0F for anatomical backward elbow/hock bend (+Z), -1.0F for forward bend (-Z)
     * @param groundSlopePitchRad optional ground slope pitch in Mojmap radians to align the plantar paw surface
     */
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
        float dy = Float.isFinite(dyTarget) ? dyTarget : REST_ANKLE_DY;
        float slope = Float.isFinite(groundSlopePitchRad) ? groundSlopePitchRad : 0.0F;
        float sign = (!Float.isFinite(bendSign) || bendSign >= 0.0F) ? 1.0F : -1.0F;

        float minReach = Math.abs(l1 - l2) + 0.15F;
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

    /**
     * Solves additive Mojmap pitch deltas relative to the front forelimb's rest PartPose so (dz=FRONT_REST_ANKLE_DZ,
     * dy=REST_ANKLE_DY) yields exact zero rotation delta on top of baked animations.
     */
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

    /**
     * Solves additive Mojmap pitch deltas relative to the hind digitigrade limb's rest PartPose.
     */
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

    /**
     * Computes subtle Mojmap body pitch (in radians; negative pitches nose upward on uphill slopes,
     * positive pitches nose downward on downhill slopes) from the 4 sampled paw heights in blocks.
     */
    public static float computeBodySlopePitch(float flBlocks, float frBlocks, float blBlocks, float brBlocks) {
        float frontAvg = 0.5F * (clampFootDeltaBlocks(flBlocks) + clampFootDeltaBlocks(frBlocks));
        float hindAvg = 0.5F * (clampFootDeltaBlocks(blBlocks) + clampFootDeltaBlocks(brBlocks));
        float rawPitch = -(float) Math.atan2(frontAvg - hindAvg, 0.85F) * 0.55F;
        return Mth.clamp(rawPitch, -MAX_SLOPE_PITCH_RAD, MAX_SLOPE_PITCH_RAD);
    }

    /**
     * Computes subtle Mojmap body roll (in radians; negative lifts left +X flank when left paws are higher)
     * from the 4 sampled paw heights in blocks.
     */
    public static float computeBodySlopeRoll(float flBlocks, float frBlocks, float blBlocks, float brBlocks) {
        float leftAvg = 0.5F * (clampFootDeltaBlocks(flBlocks) + clampFootDeltaBlocks(blBlocks));
        float rightAvg = 0.5F * (clampFootDeltaBlocks(frBlocks) + clampFootDeltaBlocks(brBlocks));
        float rawRoll = -(float) Math.atan2(leftAvg - rightAvg, 0.72F) * 0.35F;
        return Mth.clamp(rawRoll, -MAX_SLOPE_ROLL_RAD, MAX_SLOPE_ROLL_RAD);
    }

    /**
     * Computes the vertical pelvi-thoracic body offset in blocks (+upward, -downward), biasing toward lower
     * stance paws so downhill/step-down limbs remain comfortably inside natural 2-bone reach while uphill
     * limbs compress smoothly via elbow/hock flexion.
     */
    public static float computePelviThoracicOffsetBlocks(float flBlocks, float frBlocks, float blBlocks, float brBlocks) {
        float fl = clampFootDeltaBlocks(flBlocks);
        float fr = clampFootDeltaBlocks(frBlocks);
        float bl = clampFootDeltaBlocks(blBlocks);
        float br = clampFootDeltaBlocks(brBlocks);
        float avg = 0.25F * (fl + fr + bl + br);
        float lowest = Math.min(Math.min(fl, fr), Math.min(bl, br));
        float biased = Math.min(avg, lowest + 0.22F);
        return Mth.clamp(biased, -0.48F, 0.42F);
    }

    /**
     * Computes stance foot-lock weight in [0.35F, 1.0F] across the 4-beat diagonal canine trot cycle
     * so grounded paws lock firmly to uneven terrain while mid-swing paws blend smoothly over obstacles.
     */
    public static float computeWalkStanceWeight(float walkPos, float walkSpeed, boolean isDiagonalPairB) {
        float speedFactor = Mth.clamp(walkSpeed / 0.35F, 0.0F, 1.0F);
        if (speedFactor <= 1.0E-3F) {
            return 1.0F;
        }
        float cycle = ((walkPos * 2.2F) / (1.2F * Mth.TWO_PI)) % 1.0F;
        if (cycle < 0.0F) {
            cycle += 1.0F;
        }
        if (isDiagonalPairB) {
            cycle = (cycle + 0.5F) % 1.0F;
        }
        float groundedWeight;
        if (cycle <= 0.42F) {
            groundedWeight = 1.0F;
        } else if (cycle <= 0.65F) {
            groundedWeight = Mth.lerp((cycle - 0.42F) / 0.23F, 1.0F, 0.35F);
        } else if (cycle <= 0.88F) {
            groundedWeight = 0.35F;
        } else {
            groundedWeight = Mth.lerp((cycle - 0.88F) / 0.12F, 0.35F, 1.0F);
        }
        return Mth.lerp(speedFactor, 1.0F, groundedWeight);
    }
}
