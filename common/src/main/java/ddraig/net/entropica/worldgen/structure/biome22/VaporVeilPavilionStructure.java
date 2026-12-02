package ddraig.net.entropica.worldgen.structure.biome22;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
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
 * Biome #22 ({@code 3.22 Vaporous Alpine}) 100% Core-Free &amp; Anchor-Free Alpine Landmark:
 * {@code Vapor-Veil Thermal Pavilion} ({@code 20 x 20 x 19}).
 *
 * <p>Contains strictly ZERO Core blocks, ZERO Anchor blocks, and ZERO cut-masonry blocks.
 * Anchors onto elevated geothermal mountain meadows ({@code groundY > seaLevel + 6}),
 * featuring a natural {@code Tuff}, {@code Basalt}, {@code Calcite}, &amp; {@code Geyser Sinter}
 * terraced plinth, an open-air {@code Silver Pine} &amp; {@code Amber-Wood} timber bathhouse with
 * {@code Vapor}, {@code Aura}, &amp; {@code Peach Glass} skylights, twin steaming soaking pools fed
 * by {@code Steam Vents} &amp; {@code Vapor Condensers}, a central courtyard {@code Geyser Spout} +
 * {@code Vapor Lift Mat} elevator &amp; continuous {@code Tough Fiber Rope} up to a mist-lookout loft,
 * {@code 5} {@code entropica:alpine_vapor_lantern}s, and {@code 2} herbalist/mountaineer loot chests.</p>
 */
public class VaporVeilPavilionStructure extends Structure {

    public static final MapCodec<VaporVeilPavilionStructure> CODEC =
            simpleCodec(VaporVeilPavilionStructure::new);

    private static final ResourceLocation VAPOR_VEIL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vapor_veil");

    private static final double PAVILION_POOL_RADIUS_SQR = 9.0D * 9.0D;
    private static final double PAVILION_POOL_VERT_RANGE = 4.0D;
    private static final Map<UUID, Long> LAST_PROCESSED_GAME_TIME = new ConcurrentHashMap<>();

    public VaporVeilPavilionStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<ddraig.net.entropica.worldgen.structure.StructureSiteFinder.SiteSample> siteOpt =
                ddraig.net.entropica.worldgen.structure.StructureSiteFinder.findBestDryLandSite(
                        context, 8, 8, seaLevel + 4, 248, seaLevel - 1, 3, 4, 20);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        var site = siteOpt.get();
        int baseY = Math.max(seaLevel + 4, (site.minSurface() + site.surfaceCenter()) / 2);
        if (baseY + 18 >= context.heightAccessor().getMaxY()
                || baseY - 16 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos originPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(originPos, builder ->
                builder.addPiece(new VaporVeilPavilionPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.VAPOR_VEIL_PAVILION.isPresent()) {
            return ModStructures.VAPOR_VEIL_PAVILION.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vapor_veil_pavilion"));
    }

    /**
     * Benign thermal bathhouse sanctuary tick when a player wades in the twin mineral soaking pools
     * or SE terraced hot-spring pool of a {@code Vapor-Veil Thermal Pavilion}: clears freeze buildup
     * and {@code SLOWNESS}, keeps pools unfrozen, and grants soothing {@code Regeneration I} ({@code 80} ticks)
     * plus {@code entropica:vapor_veil} (if registered).
     */
    public static void tickPavilionThermalEffects(ServerPlayer player) {
        if (player == null || !player.isAlive() || player.isSpectator() || !player.isInWater()) {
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
        var pavilionHolderOpt = structureRegistryOpt.get().get(ModStructures.VAPOR_VEIL_PAVILION_KEY);
        if (pavilionHolderOpt.isEmpty()) {
            return;
        }

        BlockPos playerPos = player.blockPosition();
        StructureStart start = serverLevel.structureManager()
                .getStructureWithPieceAt(playerPos, pavilionHolderOpt.get().value());
        if (!start.isValid()) {
            return;
        }

        VaporVeilPavilionPiece activePiece = null;
        for (StructurePiece piece : start.getPieces()) {
            if (piece instanceof VaporVeilPavilionPiece vvpp) {
                activePiece = vvpp;
                break;
            }
        }
        if (activePiece == null) {
            return;
        }

        double centerX = activePiece.getOriginX() + 0.5D;
        double centerY = activePiece.getBaseY() + 1.0D;
        double centerZ = activePiece.getOriginZ() + 0.5D;
        double dx = player.getX() - centerX;
        double dz = player.getZ() - centerZ;
        double dy = Math.abs(player.getY() - centerY);

        if (dx * dx + dz * dz > PAVILION_POOL_RADIUS_SQR || dy > PAVILION_POOL_VERT_RANGE) {
            return;
        }

        if (player.getTicksFrozen() > 0) {
            player.setTicksFrozen(0);
        }
        player.removeEffect(MobEffects.SLOWNESS);
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0, true, false, true));

        Optional<MobEffect> vaporVeilOpt = BuiltInRegistries.MOB_EFFECT.getOptional(VAPOR_VEIL_ID);
        if (vaporVeilOpt.isPresent()) {
            player.addEffect(new MobEffectInstance(
                    BuiltInRegistries.MOB_EFFECT.wrapAsHolder(vaporVeilOpt.get()),
                    160,
                    0,
                    true,
                    false,
                    true
            ));
        }

        if ((gameTime + player.getId()) % 60L == 0L) {
            keepPavilionPoolsUnfrozen(serverLevel, activePiece);
            serverLevel.sendParticles(
                    ParticleTypes.CLOUD,
                    player.getX(),
                    player.getY() + 0.55D,
                    player.getZ(),
                    3,
                    0.30D,
                    0.15D,
                    0.30D,
                    0.01D
            );
        }
    }

    private static void keepPavilionPoolsUnfrozen(ServerLevel level, VaporVeilPavilionPiece piece) {
        int ox = piece.getOriginX();
        int baseY = piece.getBaseY();
        int oz = piece.getOriginZ();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -7; dx <= 8; dx++) {
            for (int dz = -4; dz <= 8; dz++) {
                for (int dy = 0; dy <= 1; dy++) {
                    cursor.set(ox + dx, baseY + dy, oz + dz);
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
}
