package ddraig.net.entropica.worldgen.structure.biome24;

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
 * Biome #24 ({@code 3.24 Lightning Peak}) 100% Core-Free &amp; Anchor-Free Summit Landmark:
 * {@code Galvanic Faraday Crag-Relay} ({@code 20 x 21 x 20}).
 *
 * <p>Contains strictly ZERO Core blocks, ZERO Anchor blocks, ZERO cut-masonry/brick blocks,
 * ZERO {@code cut_copper}, ZERO ice/snow blocks, and ZERO new blocks. Anchors onto high rocky
 * {@code Lightning Peak} benches ({@code surfaceCenter >= seaLevel + 12}), featuring a natural
 * {@code Stone}/{@code Andesite}/{@code Tuff}/{@code Aegis-Plated Stone} plinth laced with glowing
 * {@code Fulgurite Block} grounding channels, {@code 4} corner Faraday {@code Lightning Rod} pylons,
 * a {@code Spruce} relay cabin arched with natural {@code Block of Raw Copper} Faraday ribs,
 * {@code Static Conductive Mats}, a {@code Biomass Capacitor}, {@code Simurgh Wind Turbine} mast,
 * {@code 5} {@code Aegis Scree Lanterns}, {@code 2} loot chests, and a resident {@code Patina Ovis}.</p>
 */
public class GalvanicFaradayRelayStructure extends Structure {

    public static final MapCodec<GalvanicFaradayRelayStructure> CODEC =
            simpleCodec(GalvanicFaradayRelayStructure::new);

    private static final ResourceLocation GALVANIC_SURGE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "galvanic_surge");

    private static final double RELAY_FARADAY_RADIUS_SQR = 12.0D * 12.0D;
    private static final Map<UUID, Long> LAST_PROCESSED_GAME_TIME = new ConcurrentHashMap<>();

    public GalvanicFaradayRelayStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<ddraig.net.entropica.worldgen.structure.StructureSiteFinder.SiteSample> siteOpt =
                ddraig.net.entropica.worldgen.structure.StructureSiteFinder.findBestDryLandSite(
                        context, 8, 8, seaLevel + 8, 268, seaLevel + 2, 2, 3, 28);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        var site = siteOpt.get();
        int baseY = Math.max(seaLevel + 8, (site.minSurface() + site.surfaceCenter()) / 2);
        if (baseY + 20 >= context.heightAccessor().getMaxY()
                || baseY - 16 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos originPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(originPos, builder ->
                builder.addPiece(new GalvanicFaradayRelayPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.GALVANIC_FARADAY_RELAY.isPresent()) {
            return ModStructures.GALVANIC_FARADAY_RELAY.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "galvanic_faraday_relay"));
    }

    /**
     * Faraday cage sanctuary tick: standing inside or on the grounded terrace of a
     * {@code Galvanic Faraday Crag-Relay} clears freeze buildup, cleanses {@code Slowness},
     * and grants {@code entropica:galvanic_surge} so metal-armor travelers are 100% grounded.
     */
    public static void tickFaradayRelayEffects(ServerPlayer player) {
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
        var relayHolderOpt = structureRegistryOpt.get().get(ModStructures.GALVANIC_FARADAY_RELAY_KEY);
        if (relayHolderOpt.isEmpty()) {
            return;
        }

        BlockPos playerPos = player.blockPosition();
        StructureStart start = serverLevel.structureManager()
                .getStructureWithPieceAt(playerPos, relayHolderOpt.get().value());
        if (!start.isValid()) {
            return;
        }

        GalvanicFaradayRelayPiece activePiece = null;
        for (StructurePiece piece : start.getPieces()) {
            if (piece instanceof GalvanicFaradayRelayPiece gfrp) {
                activePiece = gfrp;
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

        if (dx * dx + dz * dz > RELAY_FARADAY_RADIUS_SQR || relY < -2.0D || relY > 18.0D) {
            return;
        }

        if (player.getTicksFrozen() > 0) {
            player.setTicksFrozen(0);
        }
        player.removeEffect(MobEffects.SLOWNESS);

        Optional<MobEffect> surgeOpt = BuiltInRegistries.MOB_EFFECT.getOptional(GALVANIC_SURGE_ID);
        if (surgeOpt.isPresent()) {
            player.addEffect(new MobEffectInstance(
                    BuiltInRegistries.MOB_EFFECT.wrapAsHolder(surgeOpt.get()),
                    160,
                    0,
                    true,
                    false,
                    true
            ));
        } else {
            player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 120, 0, true, false, true));
        }
    }
}
