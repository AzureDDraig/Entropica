package ddraig.net.entropica.registry;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.worldgen.carver.AlpineCirqueColCarver;
import ddraig.net.entropica.worldgen.carver.AlpineGlacialValleyCarver;
import ddraig.net.entropica.worldgen.carver.AlpineHornAreteCarver;
import ddraig.net.entropica.worldgen.carver.StormWindPassCarver;
import ddraig.net.entropica.worldgen.carver.VoidBedrockFissureCarver;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.carver.CarverConfiguration;
import net.minecraft.world.level.levelgen.carver.WorldCarver;

public final class ModCarvers {

    public static final DeferredRegister<WorldCarver<?>> CARVERS =
            DeferredRegister.create(Entropica.MODID, Registries.CARVER);

    public static final RegistrySupplier<WorldCarver<CarverConfiguration>> VOID_BEDROCK_FISSURE =
            CARVERS.register("void_bedrock_fissure", VoidBedrockFissureCarver::new);

    public static final RegistrySupplier<WorldCarver<CarverConfiguration>> ALPINE_GLACIAL_VALLEY =
            CARVERS.register("alpine_glacial_valley", AlpineGlacialValleyCarver::new);

    public static final RegistrySupplier<WorldCarver<CarverConfiguration>> STORM_WIND_PASS =
            CARVERS.register("storm_wind_pass", StormWindPassCarver::new);

    public static final RegistrySupplier<WorldCarver<CarverConfiguration>> ALPINE_HORN_ARETE =
            CARVERS.register("alpine_horn_arete", AlpineHornAreteCarver::new);

    public static final RegistrySupplier<WorldCarver<CarverConfiguration>> ALPINE_CIRQUE_COL =
            CARVERS.register("alpine_cirque_col", AlpineCirqueColCarver::new);

    public static final RegistrySupplier<WorldCarver<CarverConfiguration>> COLD_ABYSSAL_TRENCH =
            CARVERS.register("cold_abyssal_trench", ddraig.net.entropica.worldgen.carver.ColdAbyssalTrenchCarver::new);

    public static final RegistrySupplier<WorldCarver<CarverConfiguration>> VOID_SINKHOLE_SPIRE =
            CARVERS.register("void_sinkhole_spire", ddraig.net.entropica.worldgen.carver.VoidSinkholeSpireCarver::new);

    public static final RegistrySupplier<WorldCarver<CarverConfiguration>> SANGUINE_BONE_TENDRIL =
            CARVERS.register("sanguine_bone_tendril", ddraig.net.entropica.worldgen.carver.SanguineBoneTendrilCarver::new);

    private ModCarvers() {}

    public static void register() {
        CARVERS.register();
    }
}
