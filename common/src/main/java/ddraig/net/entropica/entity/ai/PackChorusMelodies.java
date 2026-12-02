package ddraig.net.entropica.entity.ai;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/**
 * Shared musical notation, rhythm timing, secret easter-egg song rolls, and Name-Tag triggers
 * for synchronized pack howling choruses (Veil Fox & Vapor-Mist Wolf).
 *
 * Melodies 0..8: Classic mystical pack melodies.
 * Secret Melodies 9..14:
 *   9  - "megalovania"    (4-bar Undertale Megalovania riff, 16th-note syncopation)
 *   10 - "song_of_time"   (Zelda: Ocarina of Time — Song of Time)
 *   11 - "rick_roll"      ("Never Gonna Give You Up" chorus hook)
 *   12 - "song_of_storms" (Zelda: Ocarina of Time — Song of Storms 3/4 windmill waltz)
 *   13 - "lost_woods"     (Zelda: Ocarina of Time — Saria's Song / Lost Woods)
 *   14 - "imperial_march" (Star Wars — Imperial March)
 */
public final class PackChorusMelodies {

    public static final int REST = Integer.MIN_VALUE;

    public static final int MELODY_RANDOM_SECRET = -3;
    public static final int MELODY_FREEFORM_HOWL = -2;
    public static final int MELODY_RANDOM_ANY = -1;

    public static final int STANDARD_MELODY_COUNT = 9; // 0..8
    public static final int SECRET_START_ID = 9;
    public static final int SECRET_MELODY_COUNT = 6;   // 9..14
    public static final int MAX_MELODY_ID = SECRET_START_ID + SECRET_MELODY_COUNT - 1; // 14

    public static final int SECRET_MEGALOVANIA = 9;
    public static final int SECRET_SONG_OF_TIME = 10;
    public static final int SECRET_RICK_ROLL = 11;
    public static final int SECRET_SONG_OF_STORMS = 12;
    public static final int SECRET_LOST_WOODS = 13;
    public static final int SECRET_IMPERIAL_MARCH = 14;

    public record MelodyDef(int id, String name, boolean secret, int stepTicks, float centerShiftSemitones, int[] notes) {
        public int totalDurationTicks() {
            return notes.length * stepTicks + 20;
        }
    }

    private static final MelodyDef[] MELODIES = new MelodyDef[] {
            // 0..8: Standard Mystical Pack Melodies (stepTicks = 10, centerShift = -2 matching classic E4 tuning)
            new MelodyDef(0, "twilight_call", false, 10, -2.0F, new int[] {
                    2, REST, 5, REST, -2, REST, REST, 2, REST, 5, REST, -2
            }),
            new MelodyDef(1, "moonlit_arch", false, 10, -2.0F, new int[] {
                    0, REST, 3, REST, 5, REST, 3, REST, 0
            }),
            new MelodyDef(2, "veil_cadence", false, 10, -2.0F, new int[] {
                    0, 0, REST, 0, REST, -4, 0, REST, 3
            }),
            new MelodyDef(3, "falling_star", false, 10, -2.0F, new int[] {
                    3, REST, 0, REST, -4, REST, -2, REST, 0
            }),
            new MelodyDef(4, "rising_mist", false, 10, -2.0F, new int[] {
                    -4, REST, 0, REST, 3, REST, 5, REST, 3
            }),
            new MelodyDef(5, "ridge_echo", false, 10, -2.0F, new int[] {
                    0, 0, REST, -2, 0, REST, 3, 0
            }),
            new MelodyDef(6, "aurora_chime", false, 10, -2.0F, new int[] {
                    -2, REST, 2, REST, 5, REST, 9, REST, 5, REST, 2, REST, -2
            }),
            new MelodyDef(7, "astral_fifth", false, 10, -2.0F, new int[] {
                    -5, 7, 2, -1, REST, 7, 2, -1
            }),
            new MelodyDef(8, "victory_fanfare", false, 8, -2.0F, new int[] {
                    0, 0, 0, 0, REST, -4, REST, -2, REST, 0, REST, -2, 0
            }),

            // 9: SECRET — Megalovania (4 full bars: D4 -> C4 -> B3 -> Bb3, 16th-note grid @ 3 ticks)
            new MelodyDef(SECRET_MEGALOVANIA, "megalovania", true, 3, 0.0F, buildMegalovaniaNotes()),

            // 10: SECRET — Song of Time (Zelda: Ocarina of Time, 8th-note grid @ 6 ticks, G4 = 0)
            new MelodyDef(SECRET_SONG_OF_TIME, "song_of_time", true, 6, 0.0F, new int[] {
                    // Bar 1: A4 (q), D4 (h), F4 (q)
                    2, REST, -5, REST, REST, REST, -2, REST,
                    // Bar 2: A4 (q), D4 (h), F4 (q)
                    2, REST, -5, REST, REST, REST, -2, REST,
                    // Bar 3: A4 (e), C5 (e), B4 (q), G4 (q), F4 (e), G4 (e)
                    2, 5, 4, REST, 0, REST, -2, 0,
                    // Bar 4: A4 (q), D4 (q), C4 (e), E4 (e), D4 (h)
                    2, REST, -5, REST, -7, -3, -5, REST, REST, REST
            }),

            // 11: SECRET — Rick Roll ("Never Gonna Give You Up" chorus, 16th-note grid @ 3 ticks, B4 = 0)
            new MelodyDef(SECRET_RICK_ROLL, "rick_roll", true, 3, 0.0F, new int[] {
                    // "Ne-ver gon-na"
                    -4, -2, 1, -2,
                    // "give you up,"
                    5, REST, REST, 5, REST, REST, 3, REST, REST, REST, REST, REST,
                    // "ne-ver gon-na"
                    -4, -2, 1, -2,
                    // "let you down,"
                    3, REST, REST, 3, REST, REST, 1, REST, REST, 0, -2, REST,
                    // "ne-ver gon-na"
                    -4, -2, 1, -2,
                    // "run a-round and de-sert you!"
                    1, REST, REST, REST, 3, REST, 0, REST, REST, -2, -4, REST, REST, REST,
                    3, REST, REST, REST, 1, REST, REST, REST, REST, REST
            }),

            // 12: SECRET — Song of Storms (Zelda: Ocarina of Time, 3/4 8th-note grid @ 4 ticks, G4 = 0)
            new MelodyDef(SECRET_SONG_OF_STORMS, "song_of_storms", true, 4, 0.0F, new int[] {
                    // Bar 1 & 2: D4, F4, D5 (dotted half) x2
                    -5, -2, 7, REST, REST, REST,
                    -5, -2, 7, REST, REST, REST,
                    // Bar 3 & 4: E5 (dotted q), F5, E5, F5 | E5, C5, A4 (h)
                    9, REST, REST, 10, 9, 10,
                    9, 5, 2, REST, REST, REST,
                    // Bar 5 & 6: A4 (q), D4 (q), F4, G4 | A4 (dotted h)
                    2, REST, -5, REST, -2, 0,
                    2, REST, REST, REST, REST, REST,
                    // Bar 7 & 8: A4 (q), D4 (q), F4, G4 | E4 (dotted h)
                    2, REST, -5, REST, -2, 0,
                    -3, REST, REST, REST, REST, REST
            }),

            // 13: SECRET — Lost Woods / Saria's Song (Zelda: Ocarina of Time, 8th-note grid @ 4 ticks, A4 = 0)
            new MelodyDef(SECRET_LOST_WOODS, "lost_woods", true, 4, 0.0F, new int[] {
                    // Bar 1: F4, A4, B4 (q), F4, A4, B4 (q)
                    -4, 0, 2, REST, -4, 0, 2, REST,
                    // Bar 2: F4, A4, B4, E5, D5 (q), B4, C5
                    -4, 0, 2, 7, 5, REST, 2, 3,
                    // Bar 3: B4, G4, E4 (dotted h), D4
                    2, -2, -5, REST, REST, REST, REST, -7,
                    // Bar 4: E4, G4, E4 (held)
                    -5, -2, -5, REST, REST, REST, REST, REST
            }),

            // 14: SECRET — Imperial March (Star Wars, 16th-note grid @ 4 ticks, G4 = 0)
            new MelodyDef(SECRET_IMPERIAL_MARCH, "imperial_march", true, 4, 0.0F, new int[] {
                    // Bar 1: G4, G4, G4, Eb4 (dot-8th), Bb4 (16th)
                    0, REST, REST, REST, 0, REST, REST, REST, 0, REST, REST, REST, -4, REST, REST, 3,
                    // Bar 2: G4, Eb4 (dot-8th), Bb4 (16th), G4 (half)
                    0, REST, REST, REST, -4, REST, REST, 3, 0, REST, REST, REST, REST, REST, REST, REST,
                    // Bar 3: D5, D5, D5, Eb5 (dot-8th), Bb4 (16th)
                    7, REST, REST, REST, 7, REST, REST, REST, 7, REST, REST, REST, 8, REST, REST, 3,
                    // Bar 4: F#4, Eb4 (dot-8th), Bb4 (16th), G4 (half)
                    -1, REST, REST, REST, -4, REST, REST, 3, 0, REST, REST, REST, REST, REST, REST, REST
            })
    };

    private PackChorusMelodies() {
    }

    private static int[] buildMegalovaniaNotes() {
        int[] roots = {0, -2, -3, -4}; // D4, C4, B3, Bb3
        int[] out = new int[roots.length * 16];
        for (int b = 0; b < roots.length; b++) {
            int r = roots[b];
            int base = b * 16;
            int[] bar = {
                    r, r, 12, REST,
                    7, REST, REST, 6,
                    REST, 5, REST, 3,
                    REST, 0, 3, 5
            };
            System.arraycopy(bar, 0, out, base, 16);
        }
        return out;
    }

    public static @Nullable MelodyDef getMelody(int id) {
        if (id < 0 || id >= MELODIES.length) {
            return null;
        }
        return MELODIES[id];
    }

    public static boolean isSecretMelody(int id) {
        return id >= SECRET_START_ID && id <= MAX_MELODY_ID;
    }

    public static List<String> commandMelodySuggestions() {
        return List.of(
                "megalovania",
                "song_of_time",
                "rick_roll",
                "song_of_storms",
                "lost_woods",
                "imperial_march",
                "random_secret",
                "freeform",
                "-3", "-2", "-1",
                "0", "1", "2", "3", "4", "5", "6", "7", "8",
                "9", "10", "11", "12", "13", "14"
        );
    }

    public static int parseMelodyArgument(String raw) {
        if (raw == null || raw.isBlank()) {
            return MELODY_RANDOM_ANY;
        }
        String key = raw.trim().toLowerCase(Locale.ROOT);
        return switch (key) {
            case "random_secret", "secret" -> MELODY_RANDOM_SECRET;
            case "freeform", "howl", "wild" -> MELODY_FREEFORM_HOWL;
            case "random", "any" -> MELODY_RANDOM_ANY;
            case "megalovania", "sans", "undertale" -> SECRET_MEGALOVANIA;
            case "song_of_time", "zelda", "ocarina" -> SECRET_SONG_OF_TIME;
            case "rick_roll", "rickroll", "never_gonna_give_you_up", "rick" -> SECRET_RICK_ROLL;
            case "song_of_storms", "storms", "windmill" -> SECRET_SONG_OF_STORMS;
            case "lost_woods", "sarias_song", "saria" -> SECRET_LOST_WOODS;
            case "imperial_march", "vader", "star_wars" -> SECRET_IMPERIAL_MARCH;
            default -> {
                try {
                    int parsed = Integer.parseInt(key);
                    yield Mth.clamp(parsed, MELODY_RANDOM_SECRET, MAX_MELODY_ID);
                } catch (NumberFormatException ignored) {
                    yield MELODY_RANDOM_ANY;
                }
            }
        };
    }

    public static int resolveNameTagSecretMelody(@Nullable Component customName) {
        if (customName == null) {
            return -1;
        }
        String s = customName.getString().trim().toLowerCase(Locale.ROOT);
        if (s.isEmpty()) {
            return -1;
        }
        if (s.equals("sans") || s.equals("papyrus") || s.equals("megalovania") || s.equals("undertale")) {
            return SECRET_MEGALOVANIA;
        }
        if (s.equals("link") || s.equals("zelda") || s.equals("ocarina") || s.equals("song of time")) {
            return SECRET_SONG_OF_TIME;
        }
        if (s.equals("rick") || s.equals("rick astley") || s.equals("astley") || s.equals("rickroll") || s.equals("rick roll")) {
            return SECRET_RICK_ROLL;
        }
        if (s.equals("guru-guru") || s.equals("guru guru") || s.equals("windmill") || s.equals("song of storms")) {
            return SECRET_SONG_OF_STORMS;
        }
        if (s.equals("saria") || s.equals("skull kid") || s.equals("lost woods")) {
            return SECRET_LOST_WOODS;
        }
        if (s.equals("vader") || s.equals("darth vader") || s.equals("anakin") || s.equals("imperial")) {
            return SECRET_IMPERIAL_MARCH;
        }
        return -1;
    }

    /**
     * Selects which melody ID (-1 for freeform howling, 0..8 for standard, 9..14 for secret) to perform.
     */
    public static int selectMelody(
            RandomSource random,
            boolean forced,
            int forcedMelody,
            boolean hasHeardMusic,
            int intelligence,
            int mischiefOrPlayfulness,
            Entity leader,
            @Nullable List<? extends Entity> participants
    ) {
        if (forced) {
            if (forcedMelody == MELODY_FREEFORM_HOWL) {
                return -1;
            }
            if (forcedMelody == MELODY_RANDOM_SECRET) {
                return SECRET_START_ID + random.nextInt(SECRET_MELODY_COUNT);
            }
            if (forcedMelody >= 0 && forcedMelody <= MAX_MELODY_ID) {
                return forcedMelody;
            }
            // forcedMelody == -1: pick any learned melody, with a 25% secret chance
            if (random.nextFloat() < 0.25F) {
                return SECRET_START_ID + random.nextInt(SECRET_MELODY_COUNT);
            }
            return random.nextInt(STANDARD_MELODY_COUNT);
        }

        // Check Name-Tag Easter Eggs on the chorus leader or any singing packmate
        int namedSecret = resolveNameTagSecretMelody(leader.getCustomName());
        if (namedSecret == -1 && participants != null) {
            for (Entity p : participants) {
                namedSecret = resolveNameTagSecretMelody(p.getCustomName());
                if (namedSecret != -1) {
                    break;
                }
            }
        }
        if (namedSecret != -1 && random.nextFloat() < 0.85F) {
            return namedSecret;
        }

        if (hasHeardMusic) {
            if (intelligence >= 10 || random.nextFloat() < 0.55F) {
                float secretChance = (intelligence >= 15 || mischiefOrPlayfulness >= 18) ? 0.28F : 0.15F;
                if (random.nextFloat() < secretChance) {
                    return SECRET_START_ID + random.nextInt(SECRET_MELODY_COUNT);
                }
                return random.nextInt(STANDARD_MELODY_COUNT);
            }
            return -1;
        }

        // Super-rare 3% wild midnight easter-egg chance even before hearing a Jukebox!
        if (random.nextFloat() < 0.03F) {
            return SECRET_START_ID + random.nextInt(SECRET_MELODY_COUNT);
        }
        return -1;
    }

    public static float computeNotePitch(MelodyDef melody, int semitone, float speciesSemitoneOffset) {
        float totalSemitones = semitone + melody.centerShiftSemitones() + speciesSemitoneOffset;
        return Mth.clamp((float) Math.pow(2.0D, totalSemitones / 12.0D), 0.5F, 2.0F);
    }

    public static void spawnSecretAccentParticle(ServerLevel level, int melodyId, double x, double y, double z, int noteIndex) {
        if (!isSecretMelody(melodyId) || noteIndex % 2 != 0) {
            return;
        }
        ParticleOptions accent = switch (melodyId) {
            case SECRET_MEGALOVANIA -> ParticleTypes.SOUL_FIRE_FLAME;
            case SECRET_SONG_OF_TIME -> ParticleTypes.ENCHANT;
            case SECRET_RICK_ROLL -> ParticleTypes.HEART;
            case SECRET_SONG_OF_STORMS -> ParticleTypes.SPLASH;
            case SECRET_LOST_WOODS -> ParticleTypes.HAPPY_VILLAGER;
            case SECRET_IMPERIAL_MARCH -> ParticleTypes.FLAME;
            default -> null;
        };
        if (accent != null) {
            level.sendParticles(accent, x, y, z, 1, 0.22D, 0.18D, 0.22D, 0.01D);
        }
    }
}
