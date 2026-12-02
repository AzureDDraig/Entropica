package ddraig.net.entropica.worldgen.feature.biome20;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #20 Feature #9: {@code Angular Talus Rockfall Erratic} ({@code 4-7} blocks wide).
 *
 * <p>Embeds an angular fractured rockfall boulder of {@code Andesite}, {@code Tuff},
 * {@code Cobblestone}, {@code Quartz Block}, and {@code entropica:aegis_quartz_block} {@code 2} blocks
 * deep into scree soil (zero floating blocks!), collared by {@code Quartz Rubble} and {@code Loose Scree Slabs}.</p>
 */
public class AngularTalusErraticFeature extends Feature<NoneFeatureConfiguration> {

    public AngularTalusErraticFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);

        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int groundY = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 5);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }

        double rx = 2.1D + random.nextDouble() * 1.2D;
        double rz = 1.9D + random.nextDouble() * 1.2D;
        int maxH = 3 + random.nextInt(2);

        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        BlockState quartzBlock = Blocks.QUARTZ_BLOCK.defaultBlockState();
        BlockState aegisQuartz = Biome20FeatureHelper.aegisQuartzBlock();
        BlockState quartzRubble = Biome20FeatureHelper.quartzRubble();
        BlockState screeSlab = Biome20FeatureHelper.looseScreeSlab(SlabType.BOTTOM);
        BlockState saxifrage = Biome20FeatureHelper.quartzSaxifrage();

        int boundX = (int) Math.ceil(rx) + 1;
        int boundZ = (int) Math.ceil(rz) + 1;

        for (int dx = -boundX; dx <= boundX; dx++) {
            for (int dz = -boundZ; dz <= boundZ; dz++) {
                int wx = cx + dx;
                int wz = cz + dz;
                int localGy = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, groundY, wz, 4, 5);
                int colFloor = (localGy == Integer.MIN_VALUE) ? (groundY - 2) : Math.min(localGy - 1, groundY - 2);

                for (int dy = -2; dy <= maxH; dy++) {
                    double angularDist = Math.max(Math.abs(dx) / rx, Math.abs(dz) / rz)
                            + Math.max(0, dy - 1) * 0.32D;
                    if (angularDist > 1.05D) {
                        continue;
                    }

                    int wy = groundY + dy;
                    if (wy < colFloor) {
                        continue;
                    }
                    if (dy == -2) {
                        Biome20FeatureHelper.fillFoundationDown(level, centerChunk, cursor, wx, wy - 1, wz, tuff, andesite, 5);
                    }

                    BlockState chosen;
                    if (Math.floorMod(dx * 3 + dy * 5 + dz, 6) == 0) {
                        chosen = aegisQuartz;
                    } else if (Math.floorMod(dx + dy, 4) == 0) {
                        chosen = quartzBlock;
                    } else if (Math.floorMod(dx * 2 + dz, 4) == 0) {
                        chosen = tuff;
                    } else if (Math.floorMod(dx + dy + dz, 3) == 0) {
                        chosen = cobble;
                    } else if (((dx + dz) & 1) == 0) {
                        chosen = andesite;
                    } else {
                        chosen = tuff;
                    }

                    Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, wy, wz, chosen);
                }
            }
        }

        // Collar with Quartz Rubble, Loose Scree Slabs & Saxifrage
        int[][] collarOffsets = {{boundX, 0}, {-boundX, 1}, {1, boundZ}, {-1, -boundZ}};
        for (int i = 0; i < collarOffsets.length; i++) {
            int ox = cx + collarOffsets[i][0];
            int oz = cz + collarOffsets[i][1];
            int ogy = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, ox, groundY, oz, 3, 4);
            if (ogy == Integer.MIN_VALUE) {
                continue;
            }
            if ((i & 1) == 0) {
                Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, ox, ogy, oz, quartzRubble);
                cursor.set(ox, ogy + 1, oz);
                if (Biome20FeatureHelper.canWrite(level, centerChunk, ox, ogy + 1, oz) && level.getBlockState(cursor).isAir()) {
                    Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, ox, ogy + 1, oz, screeSlab);
                }
            } else {
                Biome20FeatureHelper.tryPlaceScreeFlora(level, centerChunk, cursor, ox, ogy + 1, oz, saxifrage);
            }
        }

        return true;
    }
}
