package ddraig.net.entropica.worldgen.feature.biome50;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #50 Feature #5: Long &amp; Deep Directional Meteorite Crash Canyon ({@code astral_grove_meteorite_crash_canyon}).
 * <p>
 * Gouges a {@code 32–38}-block-long directional crash skid-trench descending {@code 11–14} blocks underground
 * through {@code Starlit Taiga-Loam} and white {@code Astral Marble} strata down into {@code Stone}, flanked
 * along both rims by {@code 2–3}-block scorched loam &amp; {@code Astral Impactite} ejecta berms, terminating
 * in a deep subterranean crater chamber cradling a {@code 5x5x5} to {@code 7x7x7} {@code Astral Impactite} &amp;
 * {@code Budding Astral Impactite} meteorite sphere whose hollow geode core is lined with {@code Astral Crystal Block}
 * + inward {@code Astral Crystal Clusters} around a central {@link Blocks#CHEST} guaranteed to contain
 * {@code 3–7x Stardust Fragments}!
 */
public class AstralGroveMeteoriteCrashCanyonFeature extends Feature<NoneFeatureConfiguration> {

    private static final ResourceLocation STARDUST_FRAGMENT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "stardust_fragment");
    private static final ResourceLocation ASTRAL_CRYSTAL_SHARD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "astral_crystal_shard");
    private static final ResourceLocation MIRAGE_DUST_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mirage_dust");

    public AstralGroveMeteoriteCrashCanyonFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AstralGroveMeteoriteCrashCanyonFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        RandomSource random = context.random();

        // Center the 32..38m trench around chunk midpoint so the entire 38m canyon + 7x7 meteorite stays 100% inside the 46x46 3x3 chunk write window!
        int hubX = center.getMiddleBlockX();
        int hubZ = center.getMiddleBlockZ();
        int surfY = Biome50FeatureHelper.findGroveGroundY(level, hubX, hubZ);
        if (surfY == Integer.MIN_VALUE || surfY < level.getMinY() + 20) {
            return false;
        }

        double angle = random.nextDouble() * Math.PI * 2.0D;
        double dirX = Math.cos(angle);
        double dirZ = Math.sin(angle);
        double perpX = -dirZ;
        double perpZ = dirX;

        int canyonLen = 33 + random.nextInt(6);      // 33..38 blocks long (>= 32 blocks!)
        int maxDepth = 11 + random.nextInt(4);       // 11..14 blocks deep underground!
        double halfLen = canyonLen * 0.5D;

        // Verify both entry and terminal pit regions sit on solid ground (not open ocean/river!)
        for (double frac : new double[]{-0.45D, 0.0D, 0.45D}) {
            int tx = (int) Math.round(hubX + dirX * canyonLen * frac);
            int tz = (int) Math.round(hubZ + dirZ * canyonLen * frac);
            if (Biome50FeatureHelper.findGroveGroundY(level, tx, tz) == Integer.MIN_VALUE) {
                return false;
            }
        }

        BlockState impactite = Biome50FeatureHelper.astralImpactite();
        BlockState buddingImpactite = Biome50FeatureHelper.buddingAstralImpactite();
        BlockState marble = Biome50FeatureHelper.astralMarble();
        BlockState loam = Biome50FeatureHelper.starlitLoam();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();

        // 1. Gouge the descending 33..38m directional crash canyon & throw up 2..3m scorched ejecta berms along both rims
        for (int step = 0; step <= canyonLen; step++) {
            double progress = step / (double) canyonLen; // 0.0 = shallow entry scrape -> 1.0 = deep terminal meteorite pit
            double along = step - halfLen;
            double cx = hubX + dirX * along;
            double cz = hubZ + dirZ * along;

            // Smooth entry-to-pit depth curve reaching `maxDepth` (11..14 blocks below surface!) at progress >= 0.86
            double depthFactor = Math.pow(Mth.clamp(progress / 0.92D, 0.0D, 1.0D), 1.18D);
            int localDepth = Math.max(1, (int) Math.round(depthFactor * maxDepth));
            double halfWidth = 2.0D + 2.6D * progress; // Widens from 4m entry furrow to ~9m terminal crater pit!
            int bermHeight = progress < 0.12D ? 1 : (progress > 0.72D ? 3 : 2);

            int scanSpan = (int) Math.ceil(halfWidth + 3.5D);
            for (int lat = -scanSpan; lat <= scanSpan; lat++) {
                int wx = (int) Math.round(cx + perpX * lat);
                int wz = (int) Math.round(cz + perpZ * lat);
                double absLat = Math.abs(lat);

                int colSurfY = Biome50FeatureHelper.findGroveGroundY(level, wx, wz);
                int refSurfY = (colSurfY == Integer.MIN_VALUE) ? surfY : Mth.clamp(colSurfY, surfY - 4, surfY + 4);

                if (absLat <= halfWidth) {
                    // Parabolic U-shaped trench cross-section
                    double normW = absLat / Math.max(1.0D, halfWidth);
                    int cutDepth = Math.max(1, (int) Math.round(localDepth * (1.0D - 0.62D * normW * normW)));
                    int floorY = refSurfY - cutDepth;

                    // Clear air column above and inside the gouged crash trench
                    for (int y = refSurfY + 4; y > floorY; y--) {
                        Biome50FeatureHelper.safeSetBlock(level, center, new BlockPos(wx, y, wz), Blocks.AIR.defaultBlockState());
                    }

                    // Line the exposed trench floor & walls with scorched Impactite, Astral Marble strata, and Stone
                    BlockState floorBlock;
                    if (normW < 0.48D && random.nextInt(100) < (int) (35 + 45 * progress)) {
                        floorBlock = impactite;
                    } else if (cutDepth <= 3) {
                        floorBlock = random.nextBoolean() ? coarseDirt : loam;
                    } else if (cutDepth <= 8) {
                        floorBlock = marble;
                    } else {
                        floorBlock = random.nextInt(3) == 0 ? impactite : stone;
                    }
                    Biome50FeatureHelper.safeSetBlock(level, center, new BlockPos(wx, floorY, wz), floorBlock);
                    Biome50FeatureHelper.safeSetBlock(level, center, new BlockPos(wx, floorY - 1, wz),
                            cutDepth <= 7 ? marble : stone);

                    // Scatter occasional glowing Astral Crystal buds along deep scorched skid marks
                    if (progress > 0.45D && progress < 0.82D && normW < 0.35D && random.nextInt(14) == 0) {
                        Biome50FeatureHelper.safeSetBlock(level, center, new BlockPos(wx, floorY + 1, wz),
                                Biome50FeatureHelper.directionalCluster("astral_crystal_cluster", Direction.UP));
                    }
                } else if (absLat <= halfWidth + 2.6D) {
                    // Thrown-up scorched ejecta berm along both canyon rims!
                    double bermT = 1.0D - ((absLat - halfWidth) / 2.6D);
                    int bh = Math.max(1, (int) Math.round(bermHeight * bermT));
                    for (int dy = 0; dy <= bh; dy++) {
                        BlockState bermState;
                        if (dy == bh) {
                            int r = random.nextInt(100);
                            bermState = r < 38 ? impactite : (r < 68 ? coarseDirt : (r < 85 ? marble : Biome50FeatureHelper.auroralFeatherMoss()));
                        } else {
                            bermState = random.nextInt(3) == 0 ? marble : loam;
                        }
                        Biome50FeatureHelper.safeSetBlock(level, center, new BlockPos(wx, refSurfY + dy, wz), bermState);
                    }
                }
            }
        }

        // 2. Terminal Meteorite Sphere (5x5x5 to 7x7x7 -> radius 2.5 to 3.4) embedded at the deep end of the crash canyon!
        double endAlong = halfLen - 2.5D;
        int metX = (int) Math.round(hubX + dirX * endAlong);
        int metZ = (int) Math.round(hubZ + dirZ * endAlong);
        double metRadius = 2.6D + random.nextDouble() * 0.8D; // 2.6..3.4 -> 5x5x5 to 7x7x7 sphere!
        int intRad = (int) Math.ceil(metRadius);
        int pitFloorY = surfY - maxDepth;
        int metY = pitFloorY + Math.max(2, intRad - 1);
        BlockPos metCenter = new BlockPos(metX, metY, metZ);

        // Excavate small Impactite blast pocket around the terminal meteorite + breach opening facing back up the trench
        for (int dx = -intRad - 1; dx <= intRad + 1; dx++) {
            for (int dy = -intRad; dy <= intRad + 3; dy++) {
                for (int dz = -intRad - 1; dz <= intRad + 1; dz++) {
                    if (Math.hypot(Math.hypot(dx, dy * 0.85D), dz) <= metRadius + 1.15D) {
                        BlockPos p = metCenter.offset(dx, dy, dz);
                        if (dy < -intRad + 1) {
                            Biome50FeatureHelper.safeSetBlock(level, center, p, impactite);
                        } else {
                            Biome50FeatureHelper.safeSetBlock(level, center, p, Blocks.AIR.defaultBlockState());
                        }
                    }
                }
            }
        }

        BlockState astralCrystal = Biome50FeatureHelper.astralCrystalBlock();
        BlockState stardustCrystal = Biome50FeatureHelper.stardustCrystalBlock();

        // Build the 5x5..7x7 Impactite & Budding Impactite shell + Astral Crystal inner geode lining + hollow treasure core!
        for (int dx = -intRad; dx <= intRad; dx++) {
            for (int dy = -intRad; dy <= intRad; dy++) {
                for (int dz = -intRad; dz <= intRad; dz++) {
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (dist > metRadius) {
                        continue;
                    }
                    BlockPos p = metCenter.offset(dx, dy, dz);
                    // Small crack window on the entry-trench side so explorers see the glowing Astral Crystals inside!
                    double dotTowardEntry = -(dx * dirX + dz * dirZ);
                    boolean crackOpening = (dy >= 0 && dy <= 1 && dotTowardEntry > metRadius * 0.58D && Math.abs(dx * perpX + dz * perpZ) <= 0.9D);
                    if (crackOpening) {
                        Biome50FeatureHelper.safeSetBlock(level, center, p, Blocks.AIR.defaultBlockState());
                        continue;
                    }

                    if (dist >= metRadius - 0.95D) {
                        BlockState shell = (random.nextInt(4) == 0) ? buddingImpactite : impactite;
                        Biome50FeatureHelper.safeSetBlock(level, center, p, shell);
                    } else if (dist >= metRadius - 1.70D) {
                        BlockState lining = (random.nextInt(4) == 0) ? stardustCrystal : astralCrystal;
                        Biome50FeatureHelper.safeSetBlock(level, center, p, lining);
                    } else {
                        Biome50FeatureHelper.safeSetBlock(level, center, p, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }

        // Solid Astral Crystal pedestal directly under the central meteorite chest + inward-pointing Astral Crystal Clusters!
        Biome50FeatureHelper.safeSetBlock(level, center, metCenter.below(), astralCrystal);
        for (Direction dir : Direction.values()) {
            if (dir == Direction.DOWN) {
                continue;
            }
            BlockPos adj = metCenter.relative(dir);
            BlockPos wallBehind = metCenter.relative(dir, 2);
            if (!level.getBlockState(wallBehind).blocksMotion()) {
                Biome50FeatureHelper.safeSetBlock(level, center, wallBehind, astralCrystal);
            }
            String clusterId = (dir == Direction.UP || random.nextInt(3) == 0)
                    ? "stardust_crystal_cluster"
                    : "astral_crystal_cluster";
            Biome50FeatureHelper.safeSetBlock(level, center, adj,
                    Biome50FeatureHelper.directionalCluster(clusterId, dir.getOpposite()));
        }

        // Re-open the entry-facing crack in front of the chest so players can reach and open the chest directly!
        Direction facingEntry = Direction.getApproximateNearest(-dirX, 0.0D, -dirZ);
        if (facingEntry.getAxis() == Direction.Axis.Y) {
            facingEntry = Direction.NORTH;
        }
        Biome50FeatureHelper.safeSetBlock(level, center, metCenter.relative(facingEntry, 1), Blocks.AIR.defaultBlockState());
        Biome50FeatureHelper.safeSetBlock(level, center, metCenter.relative(facingEntry, 2), Blocks.AIR.defaultBlockState());

        // 3. Place the Central Meteorite Core Chest & stock it with guaranteed 3..7x Stardust Fragments!
        BlockState chestState = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facingEntry);
        if (Biome50FeatureHelper.safeSetBlock(level, center, metCenter, chestState)) {
            if (level.getBlockEntity(metCenter) instanceof ChestBlockEntity chestBe) {
                Item stardustFrag = BuiltInRegistries.ITEM.getOptional(STARDUST_FRAGMENT_ID).orElse(Items.AMETHYST_SHARD);
                int totalFragments = 3 + random.nextInt(5); // Guaranteed 3..7 Stardust Fragments!
                int halfA = (totalFragments + 1) / 2;
                int halfB = totalFragments - halfA;
                chestBe.setItem(13, new ItemStack(stardustFrag, halfA));
                if (halfB > 0) {
                    chestBe.setItem(12, new ItemStack(stardustFrag, halfB));
                }

                Item crystalShard = BuiltInRegistries.ITEM.getOptional(ASTRAL_CRYSTAL_SHARD_ID).orElse(Items.AMETHYST_SHARD);
                chestBe.setItem(14, new ItemStack(crystalShard, 2 + random.nextInt(4)));

                Item mirageDust = BuiltInRegistries.ITEM.getOptional(MIRAGE_DUST_ID).orElse(Items.GLOWSTONE_DUST);
                if (random.nextBoolean()) {
                    chestBe.setItem(4, new ItemStack(mirageDust, 1 + random.nextInt(2)));
                }
                chestBe.setItem(22, new ItemStack(Biome50FeatureHelper.astralImpactite().getBlock().asItem(), 2 + random.nextInt(3)));
            }
        }

        return true;
    }
}
