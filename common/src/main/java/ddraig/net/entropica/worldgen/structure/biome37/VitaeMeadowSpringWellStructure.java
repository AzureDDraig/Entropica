package ddraig.net.entropica.worldgen.structure.biome37;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.worldgen.structure.StructureSiteFinder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * Biome #37 ({@code 4.37 Mossy Meadow}) Approved Landmark Structure C:
 * {@code Vitae Meadow Spring Well}
 * ({@code entropica:vitae_meadow_spring_well}, {@code 15 x 15} symmetrical orthogonal footprint).
 *
 * <p>Symmetrical {@code 15x15} orthogonal {@code Materia-Echo} timber, {@code Calcite}, and
 * {@code Overgrown Stone} meadow gazebo crowned by a full moss-blanketed hipped roof
 * ({@code Vitae Moss} &amp; {@code materia_echo_slab} eaves covering {@code dx = -5..+5, dz = -5..+5}),
 * {@code 100%} connected {@code materia_echo_fence} balustrades between the corner pillars, indoor
 * ceiling lanterns hung strictly underneath the solid roof canopy ({@code 0} outdoor lanterns!),
 * a central {@code 3x3} clear {@code Water} artesian spring well over {@code vitae_spring_stone}
 * flanked by {@code Vitae Orchid} &amp; {@code Auroral Buttercup} planter boxes, and an enclosed dry
 * under-gazebo spring vault ({@code dy = -5..-1}) housing {@code 2} {@code Materia-Echo Chest}s.</p>
 */
public class VitaeMeadowSpringWellStructure extends Structure {

    public static final String ID = "vitae_meadow_spring_well";

    public static final MapCodec<VitaeMeadowSpringWellStructure> CODEC =
            simpleCodec(VitaeMeadowSpringWellStructure::new);

    private static final StructureType<VitaeMeadowSpringWellStructure> FALLBACK_TYPE = () -> CODEC;

    public VitaeMeadowSpringWellStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int rawSeaLevel = context.chunkGenerator().getSeaLevel();
        int seaLevel = rawSeaLevel > 0 ? rawSeaLevel : 63;

        Optional<StructureSiteFinder.SiteSample> siteOpt =
                StructureSiteFinder.findBestDryLandSite(
                        context, 7, 7, seaLevel + 1, 230, seaLevel, 2, 4, 20);
        if (siteOpt.isEmpty()) {
            return Optional.empty();
        }

        StructureSiteFinder.SiteSample site = siteOpt.get();
        int baseY = Math.max(seaLevel + 1, Math.min(site.surfaceCenter(), (site.minSurface() + site.maxSurface()) / 2));
        if (baseY + 11 >= context.heightAccessor().getMaxY()
                || baseY - 8 <= context.heightAccessor().getMinY()) {
            return Optional.empty();
        }

        BlockPos anchorPos = new BlockPos(site.x(), baseY, site.z());
        return Optional.of(new GenerationStub(anchorPos, builder ->
                builder.addPiece(new VitaeMeadowSpringWellPiece(site.x(), baseY, site.z()))));
    }

    @Override
    public StructureType<?> type() {
        Optional<StructureType<?>> reg = BuiltInRegistries.STRUCTURE_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
