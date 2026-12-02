package ddraig.net.entropica.worldgen.structure;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModStructures;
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
 * Biome #7 ({@code 2.7 Static Ice-Plains}) Signature Structure: Fulgurite Cryo-Relay
 * ({@code 17 x 17 x 24} octagonal copper-and-deepslate Faraday rotunda, 4 corner oxidized-gradient
 * coil pylons, 20-block corona-finned storm-needle spire, central Biomass Capacitor relay,
 * exterior fulgurite/blue-ice grounding moat with a lightning-struck Fulgurite Pine, and an
 * underground Capacitor Vault guarded by a Slowness splash-potion dispenser trap).
 */
public class FulguriteCryoRelayStructure extends Structure {

    public static final MapCodec<FulguriteCryoRelayStructure> CODEC =
            simpleCodec(FulguriteCryoRelayStructure::new);

    public FulguriteCryoRelayStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        Optional<StructureSiteFinder.SiteSample> siteOpt = StructureSiteFinder.findBestDryLandSite(
                context, 7, 7, 62, 224, 60, 3, 3, 15);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }
        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Mth.clamp(Math.min(site.surfaceCenter(), (site.minFloor() + site.maxFloor()) / 2), 63, 210);
        if (baseY + 20 >= context.heightAccessor().getMaxY() || baseY - 7 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new FulguriteCryoRelayPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        if (ModStructures.FULGURITE_CRYO_RELAY.isPresent()) {
            return ModStructures.FULGURITE_CRYO_RELAY.get();
        }
        return BuiltInRegistries.STRUCTURE_TYPE.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_cryo_relay"));
    }
}
