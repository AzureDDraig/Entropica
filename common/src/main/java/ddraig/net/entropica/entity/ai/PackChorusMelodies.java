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
 * Secret Melodies 9..15:
 *   9  - "megalovania"       (4-bar Undertale Megalovania riff, 16th-note syncopation)
 *   10 - "song_of_time"      (Zelda: Ocarina of Time — Song of Time)
 *   11 - "rick_roll"         ("Never Gonna Give You Up" chorus hook)
 *   12 - "song_of_storms"    (Zelda: Ocarina of Time — Song of Storms 3/4 windmill waltz)
 *   13 - "lost_woods"        (Zelda: Ocarina of Time — Saria's Song / Lost Woods)
 *   14 - "imperial_march"    (Star Wars — Imperial March)
 *   15 - "hammer_of_justice" (Full 89-bar Deltarune Chapter 4 — Hammer of Justice / Gerson Boom theme)
 */
public final class PackChorusMelodies {

    public static final int REST = Integer.MIN_VALUE;

    public static final int MELODY_RANDOM_SECRET = -3;
    public static final int MELODY_FREEFORM_HOWL = -2;
    public static final int MELODY_RANDOM_ANY = -1;

    public static final int STANDARD_MELODY_COUNT = 9; // 0..8
    public static final int SECRET_START_ID = 9;
    public static final int SECRET_MELODY_COUNT = 7;   // 9..15
    public static final int MAX_MELODY_ID = SECRET_START_ID + SECRET_MELODY_COUNT - 1; // 15

    public static final int SECRET_MEGALOVANIA = 9;
    public static final int SECRET_SONG_OF_TIME = 10;
    public static final int SECRET_RICK_ROLL = 11;
    public static final int SECRET_SONG_OF_STORMS = 12;
    public static final int SECRET_LOST_WOODS = 13;
    public static final int SECRET_IMPERIAL_MARCH = 14;
    public static final int SECRET_HAMMER_OF_JUSTICE = 15;

    public record MelodyDef(int id, String name, boolean secret, float stepTicks, float centerShiftSemitones, int[] notes) {
        public int totalDurationTicks() {
            return Mth.ceil(notes.length * stepTicks) + 12;
        }
    }

    private static final MelodyDef[] MELODIES = new MelodyDef[] {
            // 0..8: Standard Mystical Pack Melodies (stepTicks = 4.5 ticks / 225ms per step so 0.5s chorus notes connect smoothly)
            new MelodyDef(0, "twilight_call", false, 4.5F, -2.0F, new int[] {
                    2, REST, 5, REST, -2, REST, REST, 2, REST, 5, REST, -2
            }),
            new MelodyDef(1, "moonlit_arch", false, 4.5F, -2.0F, new int[] {
                    0, REST, 3, REST, 5, REST, 3, REST, 0
            }),
            new MelodyDef(2, "veil_cadence", false, 4.5F, -2.0F, new int[] {
                    0, 0, REST, 0, REST, -4, 0, REST, 3
            }),
            new MelodyDef(3, "falling_star", false, 4.5F, -2.0F, new int[] {
                    3, REST, 0, REST, -4, REST, -2, REST, 0
            }),
            new MelodyDef(4, "rising_mist", false, 4.5F, -2.0F, new int[] {
                    -4, REST, 0, REST, 3, REST, 5, REST, 3
            }),
            new MelodyDef(5, "ridge_echo", false, 4.5F, -2.0F, new int[] {
                    0, 0, REST, -2, 0, REST, 3, 0
            }),
            new MelodyDef(6, "aurora_chime", false, 4.5F, -2.0F, new int[] {
                    -2, REST, 2, REST, 5, REST, 9, REST, 5, REST, 2, REST, -2
            }),
            new MelodyDef(7, "astral_fifth", false, 4.5F, -2.0F, new int[] {
                    -5, 7, 2, -1, REST, 7, 2, -1
            }),
            new MelodyDef(8, "victory_fanfare", false, 3.5F, -2.0F, new int[] {
                    0, 0, 0, 0, REST, -4, REST, -2, REST, 0, REST, -2, 0
            }),

            // 9: SECRET — Megalovania (4 full bars: D4 -> C4 -> B3 -> Bb3, 16th-note grid @ 2.4 ticks ≈ 125 BPM)
            new MelodyDef(SECRET_MEGALOVANIA, "megalovania", true, 2.4F, 0.0F, buildMegalovaniaNotes()),

            // 10: SECRET — Song of Time (Zelda: Ocarina of Time, 8th-note grid @ 4.0 ticks = 150 BPM, G4 = 0)
            new MelodyDef(SECRET_SONG_OF_TIME, "song_of_time", true, 4.0F, 0.0F, new int[] {
                    // Bar 1: A4 (q), D4 (h), F4 (q)
                    2, REST, -5, REST, REST, REST, -2, REST,
                    // Bar 2: A4 (q), D4 (h), F4 (q)
                    2, REST, -5, REST, REST, REST, -2, REST,
                    // Bar 3: A4 (e), C5 (e), B4 (q), G4 (q), F4 (e), G4 (e)
                    2, 5, 4, REST, 0, REST, -2, 0,
                    // Bar 4: A4 (q), D4 (q), C4 (e), E4 (e), D4 (h)
                    2, REST, -5, REST, -7, -3, -5, REST
            }),

            // 11: SECRET — Rick Roll ("Never Gonna Give You Up" chorus, 16th-note grid @ 2.4 ticks ≈ 125 BPM, B4 = 0)
            new MelodyDef(SECRET_RICK_ROLL, "rick_roll", true, 2.4F, 0.0F, new int[] {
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
                    3, REST, REST, REST, 1, REST
            }),

            // 12: SECRET — Song of Storms (Zelda: Ocarina of Time, 3/4 8th-note grid @ 3.1 ticks ≈ 193 BPM waltz, G4 = 0)
            new MelodyDef(SECRET_SONG_OF_STORMS, "song_of_storms", true, 3.1F, 0.0F, new int[] {
                    // Bar 1 & 2: D4, F4, D5 (half) x2
                    -5, -2, 7, REST, REST, REST,
                    -5, -2, 7, REST, REST, REST,
                    // Bar 3 & 4: E5 (dotted q), F5, E5, F5 | E5, C5, A4 (h)
                    9, REST, REST, 10, 9, 10,
                    9, 5, 2, REST, REST, REST,
                    // Bar 5 & 6: A4 (q), D4 (q), F4, G4 | A4 (dotted h)
                    2, REST, -5, REST, -2, 0,
                    2, REST, REST, REST, REST, REST,
                    // Bar 7 & 8: A4 (q), D4 (q), F4, G4 | E4 (end)
                    2, REST, -5, REST, -2, 0,
                    -3, REST
            }),

            // 13: SECRET — Lost Woods / Saria's Song (Zelda: Ocarina of Time, 8th-note grid @ 3.5 ticks ≈ 171 BPM, A4 = 0)
            new MelodyDef(SECRET_LOST_WOODS, "lost_woods", true, 3.5F, 0.0F, new int[] {
                    // Bar 1: F4, A4, B4 (q), F4, A4, B4 (q)
                    -4, 0, 2, REST, -4, 0, 2, REST,
                    // Bar 2: F4, A4, B4, E5, D5 (q), B4, C5
                    -4, 0, 2, 7, 5, REST, 2, 3,
                    // Bar 3: B4, G4, E4 (held), D4
                    2, -2, -5, REST, REST, REST, REST, -7,
                    // Bar 4: E4, G4, E4 (end)
                    -5, -2, -5, REST
            }),

            // 14: SECRET — Imperial March (Star Wars, 16th-note grid @ 2.6 ticks ≈ 115 BPM, G4 = 0)
            new MelodyDef(SECRET_IMPERIAL_MARCH, "imperial_march", true, 2.6F, 0.0F, new int[] {
                    // Bar 1: G4, G4, G4, Eb4 (dot-8th), Bb4 (16th)
                    0, REST, REST, REST, 0, REST, REST, REST, 0, REST, REST, REST, -4, REST, REST, 3,
                    // Bar 2: G4, Eb4 (dot-8th), Bb4 (16th), G4 (half)
                    0, REST, REST, REST, -4, REST, REST, 3, 0, REST, REST, REST, REST, REST, REST, REST,
                    // Bar 3: D5, D5, D5, Eb5 (dot-8th), Bb4 (16th)
                    7, REST, REST, REST, 7, REST, REST, REST, 7, REST, REST, REST, 8, REST, REST, 3,
                    // Bar 4: F#4, Eb4 (dot-8th), Bb4 (16th), G4 (end)
                    -1, REST, REST, REST, -4, REST, REST, 3, 0, REST, REST
            }),

            // 15: SECRET — Hammer of Justice (Deltarune Ch. 4 — Full 89-bar Gerson Boom theme @ 160 BPM = 1.875 ticks/16th, G4 = 0)
            new MelodyDef(SECRET_HAMMER_OF_JUSTICE, "hammer_of_justice", true, 1.875F, 0.0F, buildHammerOfJusticeNotes())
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

    private static void putBar16(int[] out, int barIdx, int... stepNotePairs) {
        int base = barIdx * 16;
        for (int i = 0; i < 16; i++) {
            out[base + i] = REST;
        }
        for (int i = 0; i + 1 < stepNotePairs.length; i += 2) {
            int step = stepNotePairs[i];
            int note = stepNotePairs[i + 1];
            if (step >= 0 && step < 16) {
                out[base + step] = note;
            }
        }
    }

    /**
     * Full 89-bar arrangement (~2m 13s @ 160 BPM) of "Hammer of Justice" (Deltarune Chapter 4),
     * spanning all 5 sections across the full 2-octave [-12..+12] semitone range (G3..G5, G4 = 0):
     *   Bars 0..15  (0:00–0:24): Opening Hammer of Justice C-Dorian Riff (x2)
     *   Bars 16..39 (0:24–0:59): Heroic Spear of Justice & Ruins Melody + Climax
     *   Bars 40..55 (0:59–1:24): Old Man Gerson ("Wise Words") Solo Theme (x2)
     *   Bars 56..71 (1:24–1:48): Heroic Hammer + Gerson Counterpoint Reprise (x2)
     *   Bars 72..88 (1:48–2:13): THE WORLD REVOLVING / Freedom Motif Finale + Hammer Resolution
     */
    private static int[] buildHammerOfJusticeNotes() {
        final int G3 = -12, Bb3 = -9;
        final int C4 = -7, D4 = -5, Eb4 = -4, E4 = -3, F4 = -2, Fs4 = -1, G4 = 0, Ab4 = 1, A4 = 2, Bb4 = 3, B4 = 4;
        final int C5 = 5, D5 = 7, Eb5 = 8, F5 = 10, G5 = 12;

        int[] full = new int[89 * 16];
        int b = 0;

        // Section 1 (Bars 0..15): Opening Hammer of Justice Riff (2 passes)
        for (int pass = 0; pass < 2; pass++) {
            int lowC = (pass == 0) ? C5 : C4;
            putBar16(full, b++, 0, lowC, 2, C5, 4, G4, 6, Bb4, 8, A4, 11, F4, 14, G4);
            putBar16(full, b++, 0, Eb5, 2, C5, 4, G4, 6, Bb4, 8, A4, 11, F4, 14, G4);
            putBar16(full, b++, 0, F5, 2, C5, 4, G4, 6, Bb4, 8, A4, 11, F4, 14, G4);
            putBar16(full, b++, 0, C5, 3, Bb4, 6, C5, 8, D5, 11, Bb4, 14, G4);

            putBar16(full, b++, 0, lowC, 2, C5, 4, G4, 6, Bb4, 8, A4, 11, F4, 14, G4);
            putBar16(full, b++, 0, Eb5, 2, C5, 4, G4, 6, Bb4, 8, A4, 11, F4, 14, G4);
            putBar16(full, b++, 0, F5, 2, C5, 4, G4, 6, Bb4, 8, A4, 11, F4, 14, G4);
            putBar16(full, b++, 0, Ab4, 3, Bb4, 6, C5, 8, D5, 12, Bb4);
        }

        // Section 2 (Bars 16..39): Heroic Spear of Justice & Ruins Theme
        // Pass 1 (Bars 16..23)
        putBar16(full, b++, 0, G3, 3, C4, 6, Eb4, 8, C4);
        putBar16(full, b++, 12, D4, 14, Eb4);
        putBar16(full, b++, 0, F4, 8, Bb4);
        putBar16(full, b++, 0, Ab4, 4, G4, 8, D4, 12, F4);
        putBar16(full, b++, 0, Eb4, 8, C4, 12, G4);
        putBar16(full, b++, 0, D5, 8, Bb4, 12, G4);
        putBar16(full, b++, 0, Bb4, 6, C5);
        putBar16(full, b++, 0, G5, 5, F5, 8, Eb5, 12, D5);

        // Pass 2 (Bars 24..31)
        putBar16(full, b++, 0, G3, 3, C4, 6, Eb4, 8, C4);
        putBar16(full, b++, 12, D4, 14, Eb4);
        putBar16(full, b++, 0, F4, 8, Bb4);
        putBar16(full, b++, 0, Ab4, 4, G4, 8, D4, 12, F4);
        putBar16(full, b++, 0, Eb4, 12, G4, 14, Eb5);
        putBar16(full, b++, 0, D5, 8, Bb4, 12, G4);
        putBar16(full, b++, 0, Bb4, 6, C5);
        putBar16(full, b++, 0, G5, 4, F5, 8, Eb5, 12, D5);

        // Climax & Bridge into Gerson's Theme (Bars 32..39)
        putBar16(full, b++, 0, G3, 3, C4, 6, Eb4, 8, C4, 11, Fs4, 12, G4, 14, F4);
        putBar16(full, b++, 0, G4, 3, F4, 6, Eb4, 8, D4, 9, C4, 12, D4, 14, Eb4);
        putBar16(full, b++, 0, F4, 8, Bb4);
        putBar16(full, b++, 0, Eb5, 4, D5, 8, C5, 12, D5);
        putBar16(full, b++, 0, Eb5, 6, C5, 12, G4, 14, Eb5);
        putBar16(full, b++, 0, D5, 8, Bb4, 12, G4);
        putBar16(full, b++, 0, Bb4, 6, C5, 8, C5);
        putBar16(full, b++, 7, Fs4, 8, G4, 12, Bb4);

        // Section 3 (Bars 40..55): Old Man Gerson's Theme ("Wise Words", 2 passes)
        for (int gPass = 0; gPass < 2; gPass++) {
            putBar16(full, b++, 0, Eb4, 7, Fs4, 8, G4, 12, Bb4);
            putBar16(full, b++, 0, D4, 7, Fs4, 8, G4, 12, Bb4);
            putBar16(full, b++, 0, C5, 3, G4, 6, Bb4, 8, A4, 11, F4, 14, A4);
            putBar16(full, b++, 0, G4, 7, Fs4, 8, G4, 12, Bb4);
            putBar16(full, b++, 0, Eb4, 7, Fs4, 8, G4, 12, Bb4);
            putBar16(full, b++, 0, D4, 7, B4, 8, Bb4, 12, G4);
            putBar16(full, b++, 0, D5, 3, Eb5, 6, D5, 10, C5, 12, Bb4, 14, G4);
            if (gPass == 0) {
                putBar16(full, b++, 0, C5, 7, E4, 8, G4, 12, Bb4);
            } else {
                putBar16(full, b++, 0, C5, 8, G4, 12, Bb4);
            }
        }

        // Section 4 (Bars 56..71): Heroic Counterpoint Reprise (2 passes)
        for (int rPass = 0; rPass < 2; rPass++) {
            putBar16(full, b++, 0, Eb4, 2, C4, 4, G4, 6, Bb4, 8, C5, 11, Bb4, 14, G4);
            putBar16(full, b++, 0, D4, 2, C4, 4, G4, 6, Bb4, 8, C5, 11, Bb4, 14, G4);
            putBar16(full, b++, 0, C5, 2, Eb4, 4, G4, 6, Bb4, 8, C5, 11, Bb4, 14, A4);
            putBar16(full, b++, 0, G4, 4, F5, 8, Eb5, 12, D5);
            putBar16(full, b++, 0, Eb4, 2, C4, 4, G4, 6, Bb4, 8, C5, 11, Bb4, 14, G4);
            putBar16(full, b++, 0, D4, 2, C4, 4, G4, 6, Bb4, 8, C5, 11, Bb4, 14, G4);
            putBar16(full, b++, 0, D4, 3, Eb4, 4, G4, 6, D5, 8, C5, 11, Bb4, 14, G4);
            if (rPass == 0) {
                putBar16(full, b++, 0, C5, 4, F5, 8, Eb5, 12, D5);
            } else {
                putBar16(full, b++, 0, C5, 4, F5, 8, G4, 12, F4);
            }
        }

        // Section 5 (Bars 72..88): THE WORLD REVOLVING / Freedom Motif Finale + Hammer Strike End
        for (int fPass = 0; fPass < 2; fPass++) {
            putBar16(full, b++, 0, Eb4, 4, C4, 8, Bb3, 10, C4, 13, D4, 14, Eb4);
            putBar16(full, b++, 2, Eb4, 4, C4, 8, Bb3, 10, C4, 14, Eb4);
            putBar16(full, b++, 2, Eb4, 4, D4, 6, Eb4, 8, Bb4, 12, D4, 14, Eb4);
            putBar16(full, b++, 2, Eb4, 4, D4, 6, C4, 8, Bb3, 12, D4);
            putBar16(full, b++, 0, Eb4, 4, C4, 8, Bb3, 10, C4, 13, D4, 14, Eb4);
            putBar16(full, b++, 2, Eb4, 4, C4, 8, Bb3, 10, C4, 15, D4);
            putBar16(full, b++, 0, Eb4, 2, D4, 4, Eb4, 6, Bb4, 12, Bb4, 14, C5);
            putBar16(full, b++, 0, Bb4, 4, Ab4, 8, G4, 12, F4);
        }

        // Bar 88: Final C-minor Hammer Strike Resolution
        putBar16(full, b, 0, Eb4, 2, D4, 4, C4, 8, G4, 12, C5);

        int trimmedLen = 88 * 16 + 14;
        int[] trimmed = new int[trimmedLen];
        System.arraycopy(full, 0, trimmed, 0, trimmedLen);
        return trimmed;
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
                "hammer_of_justice",
                "random_secret",
                "freeform",
                "-3", "-2", "-1",
                "0", "1", "2", "3", "4", "5", "6", "7", "8",
                "9", "10", "11", "12", "13", "14", "15"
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
            case "hammer_of_justice", "gerson", "gerson_boom", "old_man", "hammer" -> SECRET_HAMMER_OF_JUSTICE;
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
        if (s.equals("gerson") || s.equals("gerson boom") || s.equals("old man")
                || s.equals("hammer of justice") || s.equals("undyne")) {
            return SECRET_HAMMER_OF_JUSTICE;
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
            case SECRET_HAMMER_OF_JUSTICE -> ParticleTypes.ENCHANTED_HIT;
            default -> null;
        };
        if (accent != null) {
            level.sendParticles(accent, x, y, z, 1, 0.22D, 0.18D, 0.22D, 0.01D);
        }
    }
}
