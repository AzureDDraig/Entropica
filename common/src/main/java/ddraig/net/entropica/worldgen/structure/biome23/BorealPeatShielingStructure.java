package ddraig.net.entropica.worldgen.structure.biome23;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Biome #23 ({@code 3.23 Boreal Heath}) 100% Core-Free &amp; Anchor-Free Moorland Landmark:
 * {@code Boreal Peat-Cutter's Shieling} ({@code 20 x 18 x 20}).
 *
 * <p>Contains strictly ZERO Core blocks, ZERO Anchor blocks, and ZERO cut-masonry variants.
 * Anchors onto rolling boreal moorland ({@code surfaceCenter >= seaLevel + 1}), featuring a
 * natural {@code Tuff}, {@code Cobblestone}, {@code Mossy Cobblestone}, &amp; {@code Rotten Peat}
 * plinth, raised {@code Spruce} bog-boardwalks spanning a
 * murky {@code Mud} + {@code Necrotic Slime} blight pool, a covered peat-drying shed, a sod-banked
 * timber cabin with a stone peat-fire hearth, chimney, &amp; herbalist loft, {@code 5}
 * {@code entropica:peat_ward_lantern}s, {@code 2} loot chests, and a resident {@code Boreal Mire-Badger}.</p>
 */
public class BorealPeatShielingStructure extends Structure {

    public static final MapCodec<BorealPeatShielingStructure> CODEC =
            simpleCodec(BorealPeatShielingStructure::new);

    private static final ResourceLocation MIRE_WARD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mire_ward");

    private static final double SHIELING_WARD_RADIUS_SQR = 11.5D * 11.5D;
    private static final Map<UUID, Long> LAST_PROCESSED_GAME_TIME = new ConcurrentHashMap<>();

    public BorealPeatShielingStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<ddraig.net.entropica.worldgen.structure.StructureSiteFinder.SiteSample> siteOpt =
                ddraig.net.entropica.worldgen.structure.StructureSiteFinder.findBestDryLandSite(
                        context, 8, 8, seaLevel, 224, seaLevel - 4, 3, 5, 16);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        var site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, (site.minSurface() + site.surfaceCenter()) / 2);
        if (baseY + 17 >= context.heightAccessor().getMaxY()
                || baseY - 14 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos originPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(originPos, builder ->
                builder.addPiece(new BorealPeatShielingPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.BOREAL_PEAT_SHIELING.isPresent()) {
            return ModStructures.BOREAL_PEAT_SHIELING.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "boreal_peat_shieling"));
    }

    /**
     * Shieling hearth &amp; Peat-Ward sanctuary tick: standing inside or on the boardwalks of a
     * {@code Boreal Peat-Cutter's Shieling} cleanses {@code Poison}, {@code Wither}, and {@code Slowness},
     * clears freeze buildup, and grants {@code entropica:mire_ward}.
     */
    public static void tickShielingWardEffects(ServerPlayer player) {
        if (player == null || !player.isAlive() || player.isSpectator()) {
            return;
        }

        ServerLevel serverLevel = player.level();
        long gameTime = serverLevel.getGameTime();
        Long lastTick = LAST_PROCESSED_GAME_TIME.get(player.getUUID());
        if (lastTick != null && lastTick == gameTime) {
            return;
        }
        LAST_PROCESSED_GAME_TIME.put(player.getUUID(), gameTime);

        if ((gameTime + player.getId()) % 20L != 0L) {
            return;
        }

        var structureRegistryOpt = serverLevel.registryAccess().lookup(Registries.STRUCTURE);
        if (structureRegistryOpt.isEmpty()) {
            return;
        }
        var shielingHolderOpt = structureRegistryOpt.get().get(ModStructures.BOREAL_PEAT_SHIELING_KEY);
        if (shielingHolderOpt.isEmpty()) {
            return;
        }

        BlockPos playerPos = player.blockPosition();
        StructureStart start = serverLevel.structureManager()
                .getStructureWithPieceAt(playerPos, shielingHolderOpt.get().value());
        if (!start.isValid()) {
            return;
        }

        BorealPeatShielingPiece activePiece = null;
        for (StructurePiece piece : start.getPieces()) {
            if (piece instanceof BorealPeatShielingPiece bpsp) {
                activePiece = bpsp;
                break;
            }
        }
        if (activePiece == null) {
            return;
        }

        double centerX = activePiece.getOriginX() - 0.5D;
        double baseY = activePiece.getBaseY();
        double centerZ = activePiece.getOriginZ() - 0.5D;
        double dx = player.getX() - centerX;
        double dz = player.getZ() - centerZ;
        double relY = player.getY() - baseY;

        if (dx * dx + dz * dz > SHIELING_WARD_RADIUS_SQR || relY < -2.0D || relY > 14.0D) {
            return;
        }

        if (player.getTicksFrozen() > 0) {
            player.setTicksFrozen(0);
        }
        player.removeEffect(MobEffects.POISON);
        player.removeEffect(MobEffects.WITHER);
        player.removeEffect(MobEffects.SLOWNESS);

        Optional<MobEffect> mireWardOpt = BuiltInRegistries.MOB_EFFECT.getOptional(MIRE_WARD_ID);
        if (mireWardOpt.isPresent()) {
            player.addEffect(new MobEffectInstance(
                    BuiltInRegistries.MOB_EFFECT.wrapAsHolder(mireWardOpt.get()),
                    160,
                    0,
                    true,
                    false,
                    true
            ));
        }

        if ((gameTime + player.getId()) % 60L == 0L) {
            keepShielingBlightPoolUnfrozen(serverLevel, activePiece);
        }
    }

    private static void keepShielingBlightPoolUnfrozen(ServerLevel level, BorealPeatShielingPiece piece) {
        int ox = piece.getOriginX();
        int baseY = piece.getBaseY();
        int oz = piece.getOriginZ();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = 0; dx <= 8; dx++) {
            for (int dz = 1; dz <= 8; dz++) {
                cursor.set(ox + dx, baseY, oz + dz);
                if (!level.isLoaded(cursor)) {
                    continue;
                }
                BlockState state = level.getBlockState(cursor);
                if (state.is(Blocks.ICE) || state.is(Blocks.FROSTED_ICE)) {
                    level.setBlock(cursor, Blocks.WATER.defaultBlockState(), 3);
                }
            }
        }
    }
}
