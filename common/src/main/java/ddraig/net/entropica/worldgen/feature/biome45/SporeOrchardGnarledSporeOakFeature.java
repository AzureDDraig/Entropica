package ddraig.net.entropica.worldgen.feature.biome45;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.List;

/**
 * Biome #45 Feature #2: Gnarled Spore-Wood Orchard Oak ({@code spore_orchard_gnarled_spore_oak}).
 *
 * <p>Ground-only {@code 6-9} block tall gnarled {@code spore_wood_log} &amp; {@code spore_wood}
 * orchard tree with a wide spreading crown of {@code 80%} {@code minecraft:oak_leaves[persistent=false]}
 * and {@code 20%} {@code entropica:aureate_pear_leaves[persistent=false]}, {@code 2-4} trunk-mounted
 * {@code spore_fungal_shelf_cap} / {@code golden_spore_polypore} brackets, and {@code 1-3} hanging
 * {@code moss_curtain_vine} strands {@code 1-2} blocks long beneath outer boughs.
 */
public class SporeOrchardGnarledSporeOakFeature extends Feature<NoneFeatureConfiguration> {

    public SporeOrchardGnarledSporeOakFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public SporeOrchardGnarledSporeOakFeature() {
        super(NoneFeatureConfiguration.CODEC);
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
        if (!Biome45FeatureHelper.isWithinWriteWindow(center, ox - 7, oz - 7)
                || !Biome45FeatureHelper.isWithinWriteWindow(center, ox + 7, oz + 7)) {
            return false;
        }

        int height = 6 + random.nextInt(4); // 6..9 blocks tall
        int groundY = Biome45FeatureHelper.findStrictTreeGroundY(level, center, cursor, ox, origin.getY(), oz, height);
        if (groundY == Integer.MIN_VALUE || groundY + height + 4 >= level.getMaxY() - 2) {
            return false;
        }

        cursor.set(ox, groundY, oz);
        if (!Biome45FeatureHelper.isStrictTreeNaturalGround(level.getBlockState(cursor))
                || Biome45FeatureHelper.hasOverheadCanopyOrTrunkConflict(level, center, cursor, ox, groundY, oz, height)) {
            return false;
        }

        for (int dy = 1; dy <= height + 1; dy++) {
            cursor.set(ox, groundY + dy, oz);
            if (!Biome45FeatureHelper.isDryReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState logY = Biome45FeatureHelper.sporeWoodLog(Direction.Axis.Y);
        BlockState barkY = Biome45FeatureHelper.sporeWood(Direction.Axis.Y);
        BlockState loam = Biome45FeatureHelper.mycelialTaigaLoam();
        BlockState overgrown = Biome45FeatureHelper.overgrownStone();

        // Anchor fertile mycelial soil beneath trunk base
        Biome45FeatureHelper.fillFoundationDown(level, center, cursor, ox, groundY, oz, overgrown, loam, 3);

        // 2-3 gnarly surface root toes hugging natural ground
        Direction[] horiz = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
        int rootsPlaced = 0;
        for (int i = 0; i < horiz.length && rootsPlaced < 3; i++) {
            Direction dir = horiz[(i + random.nextInt(horiz.length)) % horiz.length];
            int rx = ox + dir.getStepX();
            int rz = oz + dir.getStepZ();
            int ry = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, rx, groundY, rz, 1, 2);
            if (ry != Integer.MIN_VALUE && Math.abs(ry - groundY) <= 1) {
                Biome45FeatureHelper.fillFoundationDown(level, center, cursor, rx, ry, rz, overgrown, loam, 2);
                Biome45FeatureHelper.safeSetSoft(level, center, cursor, rx, ry + 1, rz,
                        Biome45FeatureHelper.sporeWood(dir.getAxis()));
                rootsPlaced++;
            }
        }

        // Gnarled trunk with a 1-block orchard crook in upper trunk
        Direction crookDir = horiz[random.nextInt(horiz.length)];
        int crookDy = Math.max(3, height - 3);
        int curX = ox;
        int curZ = oz;
        List<BlockPos> trunkPositions = new ArrayList<>(height);

        for (int dy = 1; dy <= height; dy++) {
            if (dy == crookDy) {
                Biome45FeatureHelper.safeSetBlock(level, center, cursor, curX, groundY + dy, curZ, barkY);
                curX += crookDir.getStepX();
                curZ += crookDir.getStepZ();
                Biome45FeatureHelper.safeSetBlock(level, center, cursor, curX, groundY + dy, curZ,
                        Biome45FeatureHelper.sporeWood(crookDir.getAxis()));
            } else {
                Biome45FeatureHelper.safeSetBlock(level, center, cursor, curX, groundY + dy, curZ,
                        dy == height ? barkY : logY);
            }
            trunkPositions.add(new BlockPos(curX, groundY + dy, curZ));
        }

        int crownX = curX;
        int crownY = groundY + height;
        int crownZ = curZ;

        // 4 spreading orchard boughs extending 2 blocks outward so every non-persistent leaf is within 1-3 blocks of wood
        List<BlockPos> outerBoughTips = new ArrayList<>(4);
        for (Direction dir : horiz) {
            int boughY = (dir == crookDir || dir == crookDir.getOpposite()) ? (crownY - 1) : Math.max(groundY + 4, crownY - 2);
            BlockState limbLog = Biome45FeatureHelper.sporeWoodLog(dir.getAxis());
            BlockState limbWood = Biome45FeatureHelper.sporeWood(dir.getAxis());
            int bx1 = crownX + dir.getStepX();
            int bz1 = crownZ + dir.getStepZ();
            int bx2 = crownX + dir.getStepX() * 2;
            int bz2 = crownZ + dir.getStepZ() * 2;
            Biome45FeatureHelper.safeSetSoft(level, center, cursor, bx1, boughY, bz1, limbLog);
            Biome45FeatureHelper.safeSetSoft(level, center, cursor, bx2, boughY, bz2, limbWood);
            outerBoughTips.add(new BlockPos(bx2, boughY, bz2));
        }

        // Wide spreading orchard canopy: 80% oak_leaves[persistent=false] + 20% aureate_pear_leaves[persistent=false]
        int minLeafY = groundY + 3;
        for (int dy = -2; dy <= 1; dy++) {
            int ly = crownY + dy;
            if (ly < minLeafY) {
                continue;
            }
            double horizRad = switch (dy) {
                case 1 -> 2.35D;
                case 0 -> 3.45D;
                case -1 -> 3.65D;
                default -> 2.85D;
            };
            double radSq = horizRad * horizRad;
            int span = (int) Math.ceil(horizRad);
            for (int dx = -span; dx <= span; dx++) {
                for (int dz = -span; dz <= span; dz++) {
                    double dSq = dx * dx + dz * dz;
                    if (dSq > radSq) {
                        continue;
                    }
                    if (dy == -2 && dSq < 2.1D) {
                        continue; // airy inner umbrella hollow around trunk
                    }
                    if (dSq > radSq * 0.78D && random.nextInt(4) == 0) {
                        continue; // natural dappled orchard edge
                    }
                    Biome45FeatureHelper.safeSetLeaf(
                            level, center, cursor,
                            crownX + dx, ly, crownZ + dz,
                            Biome45FeatureHelper.orchardCanopyLeaf(random));
                }
            }
        }

        // 2-4 trunk-mounted spore_fungal_shelf_cap / golden_spore_polypore brackets
        int targetBrackets = 2 + random.nextInt(3); // 2..4
        int placedBrackets = 0;
        boolean placedGoldenPolypore = false;

        for (int attempt = 0; attempt < 16 && placedBrackets < targetBrackets; attempt++) {
            int maxTrunkIdx = Math.max(1, trunkPositions.size() - 2);
            int idx = 1 + random.nextInt(maxTrunkIdx);
            BlockPos hostPos = trunkPositions.get(Math.min(idx, trunkPositions.size() - 1));
            if (hostPos.getY() < groundY + 2 || hostPos.getY() > crownY - 2) {
                continue;
            }
            Direction dir = horiz[(attempt + random.nextInt(4)) & 3];
            if (!placedGoldenPolypore && random.nextInt(3) == 0) {
                int gx = hostPos.getX() + dir.getStepX();
                int gz = hostPos.getZ() + dir.getStepZ();
                cursor.set(gx, hostPos.getY(), gz);
                if (Biome45FeatureHelper.isWithinWriteWindow(center, gx, gz)
                        && level.getBlockState(cursor).isAir()) {
                    Biome45FeatureHelper.safeSetBlock(level, center, cursor, gx, hostPos.getY(), gz,
                            Biome45FeatureHelper.goldenSporePolypore());
                    placedGoldenPolypore = true;
                    placedBrackets++;
                    continue;
                }
            }
            if (Biome45FeatureHelper.tryMountFungalShelf(
                    level, center, cursor, hostPos.getX(), hostPos.getY(), hostPos.getZ(), dir)) {
                placedBrackets++;
            }
        }

        // Fallback scan if random attempts hit boughs so at least 2 trunk brackets always mount cleanly
        for (int idx = 1; idx < trunkPositions.size() - 1 && placedBrackets < 2; idx++) {
            BlockPos hostPos = trunkPositions.get(idx);
            for (Direction dir : horiz) {
                if (Biome45FeatureHelper.tryMountFungalShelf(
                        level, center, cursor, hostPos.getX(), hostPos.getY(), hostPos.getZ(), dir)) {
                    placedBrackets++;
                    if (placedBrackets >= 2) {
                        break;
                    }
                }
            }
        }

        // 1-3 hanging moss_curtain_vine strands (1-2 blocks long) under outer boughs and canopy rim
        int targetVines = 1 + random.nextInt(3); // 1..3
        int placedVines = 0;
        for (BlockPos tip : outerBoughTips) {
            if (placedVines >= targetVines) {
                break;
            }
            if (random.nextBoolean() && Biome45FeatureHelper.tryHangMossCurtainStrand(
                    level, center, cursor, random, tip.getX(), tip.getY(), tip.getZ(), 1 + random.nextInt(2))) {
                placedVines++;
            }
        }
        for (int attempt = 0; attempt < 18 && placedVines < targetVines; attempt++) {
            int vx = crownX + random.nextInt(7) - 3;
            int vz = crownZ + random.nextInt(7) - 3;
            if (Math.abs(vx - crownX) <= 1 && Math.abs(vz - crownZ) <= 1) {
                continue;
            }
            for (int vy = crownY - 2; vy <= crownY; vy++) {
                if (vy < minLeafY) {
                    continue;
                }
                cursor.set(vx, vy, vz);
                if (level.getBlockState(cursor).getBlock() instanceof LeavesBlock) {
                    if (Biome45FeatureHelper.tryHangMossCurtainStrand(
                            level, center, cursor, random, vx, vy, vz, 1 + random.nextInt(2))) {
                        placedVines++;
                    }
                    break;
                }
            }
        }

        return true;
    }
}
