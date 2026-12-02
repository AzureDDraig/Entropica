package ddraig.net.entropica.worldgen.structure.biome26;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.worldgen.carver.VoidBedrockFissureCarver;
import ddraig.net.entropica.worldgen.carver.VoidFissureLocator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * Biome #26 ({@code 3.26 Void-Cracked Alpine}) Fissure-Locked Subterranean Dungeon at {@code Y ≈ 0}:
 * {@code Abyssal Rift-Vaults} ({@code 156} blocks North-South x {@code 96} blocks West-East x {@code 36} tall,
 * {@code 16} pairwise-disjoint modular rooms, {@code 8} hostile mob spawners, {@code 6} loot chests,
 * {@code 18} {@code Void Gravity Trap} stones, a levitating double-pointed Void & Aegis pylon anchored by
 * {@code 4} diagonal Obsidian/Crying-Obsidian suspension chains across an open Bedrock-breaching chasm,
 * a cracked {@code fissured_void_rock} secret wall, and a persistent {@code Obsidian Golem} guarding an
 * open corbelled stone archway into the 3-Chest Aegis Treasury).
 *
 * <p>Contains strictly ZERO Core blocks, ZERO Anchor blocks, ZERO portcullises, ZERO keys/locks, and ZERO censers.</p>
 */
public class VoidRiftVaultsStructure extends Structure {

    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_rift_vaults");

    public static final MapCodec<VoidRiftVaultsStructure> CODEC =
            simpleCodec(VoidRiftVaultsStructure::new);

    public VoidRiftVaultsStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunkPos = context.chunkPos();
        int midX = chunkPos.getMiddleBlockX();
        int midZ = chunkPos.getMiddleBlockZ();

        // Lock origin onto the chunk neighborhood's deterministic Void Fissure spine when active
        long canonicalSeed = VoidFissureLocator.resolveCanonicalSeed(context.randomState(), context.seed());
        net.minecraft.world.level.biome.Climate.Sampler sampler =
                context.randomState() != null ? context.randomState().sampler() : null;
        Optional<VoidFissureLocator.FissureSpec> fissureOpt = VoidFissureLocator.findNearestFissureForChunk(
                canonicalSeed, sampler, chunkPos.x, chunkPos.z, VoidBedrockFissureCarver.DEFAULT_PROBABILITY);

        int originX = midX;
        int originZ = midZ;
        if (fissureOpt.isPresent()) {
            VoidFissureLocator.FissureSpec spec = fissureOpt.get();
            double[] projected = spec.projectClampedPoint(midX, midZ, 0.35D);
            // Clamp within +/-24 blocks of chunk center so all 16 rooms [-48..+47] x [-82..+73]
            // remain strictly within +/-107 < +/-128 blocks of StructureStart's chunk
            originX = Mth.clamp(Mth.floor(projected[0]), midX - 24, midX + 24);
            originZ = Mth.clamp(Mth.floor(projected[1]), midZ - 24, midZ + 24);
        }

        int surfaceY = context.chunkGenerator().getFirstOccupiedHeight(
                originX, originZ, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        if (surfaceY < 64) {
            return Optional.empty();
        }

        int minY = context.heightAccessor().getMinY();
        int maxY = context.heightAccessor().getMaxY();
        int jitter = context.random().nextIntBetweenInclusive(-3, 3); // [-3, +3] -> mean baseY == 0
        int baseY = Mth.clamp(jitter, minY + 26, Math.min(surfaceY - 28, 6));

        if (baseY + 18 >= maxY || baseY - 19 <= minY + 2) {
            return Optional.empty();
        }

        final int finalOriginX = originX;
        final int finalBaseY = baseY;
        final int finalOriginZ = originZ;
        BlockPos stubPos = new BlockPos(finalOriginX, surfaceY, finalOriginZ);

        return Optional.of(new GenerationStub(stubPos, builder -> {
            for (VoidRiftVaultsPiece.RoomType room : VoidRiftVaultsPiece.RoomType.values()) {
                builder.addPiece(new VoidRiftVaultsPiece(finalOriginX, finalBaseY, finalOriginZ, room));
            }
        }));
    }

    @Override
    public StructureType<?> type() {
        return BuiltInRegistries.STRUCTURE_TYPE.getOptional(ID).orElse(StructureType.JIGSAW);
    }
}
