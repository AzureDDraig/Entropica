package ddraig.net.entropica.worldgen.biome;

/**
 * Declarative celestial and zenith eclipse rendering modes for {@link BiomeAtmosphereProfile}.
 *
 * <p>Rendered with zero raw GL state mutations and {@code writeDepth == false} using a non-additive
 * dark umbral occlusion pass paired with an HDR-safe emissive corona pass, remaining 100% compatible
 * with Sodium, Embeddium, Rubidium, Iris, and Oculus shader pipelines.</p>
 */
public enum BiomeEclipseMode {
    /** No custom biome eclipse effect. */
    NONE,

    /**
     * Dark umbral moon disc occluding the celestial sun along its true East-Zenith-West path,
     * ringed by shimmering Baily's beads diamond glints, a crisp inner chromosphere rim, and
     * streaming radial corona plumes.
     */
    TOTAL_SOLAR_ECLIPSE,

    /**
     * Blazing "ring-of-fire" solar annulus and corona rim surrounding a slightly smaller dark
     * umbral moon core along the celestial sun trajectory.
     */
    ANNULAR_RING_ECLIPSE,

    /**
     * Offset partial/veiled umbral crescent silhouette paired with a soft dusk penumbral corona.
     */
    PENUMBRAL_TWILIGHT_ECLIPSE,

    /**
     * High-zenith ritual crown halo anchored directly overhead day and night.
     */
    ZENITH_RITUAL_CORONA
}
