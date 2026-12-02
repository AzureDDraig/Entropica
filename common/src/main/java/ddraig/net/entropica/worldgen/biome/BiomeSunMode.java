package ddraig.net.entropica.worldgen.biome;

/**
 * Declarative clear-sky sun visibility and horizon-glare control modes for {@link BiomeAtmosphereProfile}.
 *
 * <p>Smoothly attenuates vanilla's raw square {@code sun.png} quad and optional orange sunrise/sunset
 * fan without spoofing rain or spawning storm clouds, keeping the custom biome sky dome crisp, deep,
 * and open.</p>
 */
public enum BiomeSunMode {
    /** Standard untouched vanilla sun visibility and dawn/dusk glare. */
    NORMAL,

    /** Partially softens harsh sun glare while keeping a visible warm/cool solar disc in clear sky. */
    SOFT_HAZE_DIM,

    /**
     * Smoothly fades the vanilla sun quad (and optional orange sunrise/sunset horizon glare) down
     * toward {@code 0} opacity while preserving a crisp, cloud-free sky dome.
     */
    FADE_OUT_CLEAR_SKY,

    /**
     * Smoothly fades raw bright square {@code sun.png} glare cleanly behind a rendered celestial
     * {@link BiomeEclipseMode} umbral disc and corona while keeping clear sky.
     */
    ECLIPSE_OCCLUDED
}
