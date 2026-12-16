package ddraig.net.entropica.worldgen.feature.biome40;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #40 Feature #12: Blight-Blossom Wildflower &amp; Meadow Grass Mosaic ({@code blighted_orchard_flora_mosaic}).
 * Sweeping orchard understory scatter of {@code blight_blossom_bell}, {@code soot_veil_blight_cap},
 * {@code boreal_heather}, {@code Blocks.SHORT_GRASS}, and {@code Blocks.FERN} across biome-tinted
 * {@code Blocks.GRASS_BLOCK} and {@code blighted_bark_mulch}.
 */
public class BlightedOrchardFloraMosaicFeature extends Feature<NoneFeatureConfiguration> {

    public BlightedOrchardFloraMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int anchorY = Biome40FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 6, 10);
        if (anchorY == Integer.MIN_VALUE) {
            return false;
        }

        BlockState bell = Biome40FeatureHelper.blightBlossomBell();
        BlockState sootCap = Biome40FeatureHelper.sootVeilBlightCap();
        BlockState heather = Biome40FeatureHelper.borealHeather();
        BlockState shortGrass = Blocks.SHORT_GRASS.defaultBlockState();
        BlockState fern = Blocks.FERN.defaultBlockState();

        int placed = 0;
        for (int i = 0; i < 26; i++) {
            int wx = ox + random.nextInt(11) - 5;
            int wz = oz + random.nextInt(11) - 5;
            int gy = Biome40FeatureHelper.findGroundYNear(level, center, cursor, wx, anchorY, wz, 3, 4);
            if (gy == Integer.MIN_VALUE) {
                continue;
            }
            cursor.set(wx, gy, wz);
            if (!Biome40FeatureHelper.isOrchardFloraSoil(level.getBlockState(cursor))) {
                continue;
            }
            BlockState chosen = switch (random.nextInt(10)) {
                case 0, 1, 2 -> bell;
                case 3 -> sootCap;
                case 4 -> heather;
                case 5, 6 -> fern;
                default -> shortGrass;
            };
            Biome40FeatureHelper.safeSetSoft(level, center, cursor, wx, gy + 1, wz, chosen);
            placed++;
        }
        return placed > 0;
    }
}
