package ddraig.net.entropica.codex;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.combat.VisInteractionManager;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.JarURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;

/**
 * Provides real Materia Fusion recipe lookups (parsed from bundled entropica:fusion JSONs
 * plus canonical higher-tier fusions) and implements the complete Materia Advantage &
 * Damage Scaling specification ("Entropica Materia Interactions" Sections 1-7) backed by
 * {@link EssenceType} and {@link VisInteractionManager}.
 */
public final class CodexFusionAndDamageHelper {

    public record FusionEntry(
            EssenceType output,
            int tier,
            Map<EssenceType, Integer> inputs,
            @Nullable EssenceType failure,
            float chance,
            int yield,
            boolean requiresCatalyst,
            boolean fromRecipeJson
    ) {
        public String formatInputsSummary() {
            List<String> parts = new ArrayList<>();
            for (Map.Entry<EssenceType, Integer> e : inputs.entrySet()) {
                int amt = e.getValue();
                if (amt > 0) {
                    parts.add(amt + " " + e.getKey().getFormattedName() + "§r");
                } else {
                    parts.add(e.getKey().getFormattedName() + "§r");
                }
            }
            return String.join(" §7+ ", parts);
        }
    }

    public record DominanceVariant(String profileId, String label, String note) {
    }

    public enum CombatLeaning {
        STANDARD("Standard", "Default inheritance & dilution rules."),
        ALPHA("Alpha (The Spear)", "+1 Resonance Point on primary strikes; bypasses Weakness Dilution & Resistance Floor."),
        OMEGA("Omega (The Bulwark)", "+25% Weakness Dilution (up to 100% at T5); +0 Synergy Escalation bonuses."),
        DELTA("Delta (The Shifter)", "Elemental flux: all incoming damage is 1.0x Neutral; outgoing capped at 1.0x.");

        public final String displayName;
        public final String summary;

        CombatLeaning(String displayName, String summary) {
            this.displayName = displayName;
            this.summary = summary;
        }

        public CombatLeaning next() {
            return values()[(this.ordinal() + 1) % values().length];
        }
    }

    public record DamageMatchupResult(
            int rawScore,
            float finalMultiplier,
            String tierRatingLabel,
            String overrideNote,
            String strongAgainstSummary,
            String weakAgainstSummary,
            String dilutionAndSynergyInfo
    ) {
    }

    /** Ordered list of all real combat/fusion Materia types (Base -> T1 -> T2 -> T3 -> T4 -> T5 -> T6). */
    public static final List<EssenceType> COMBAT_MATERIA_TYPES = List.of(
            // Primordial Base (Section 1)
            EssenceType.AIR, EssenceType.WATER, EssenceType.NATURE, EssenceType.EARTH,
            EssenceType.FROZEN, EssenceType.NETHER, EssenceType.RADIANT, EssenceType.UMBRAL,
            EssenceType.UNDEAD, EssenceType.VOID,
            // Tier 1 Fusions (Section 3: 0% Dilution, +0 Synergy)
            EssenceType.ARID, EssenceType.MAGMA, EssenceType.GLACIAL, EssenceType.OVERGROWTH,
            EssenceType.VITAE, EssenceType.ECLIPSE, EssenceType.BLIGHT, EssenceType.SOULFIRE,
            EssenceType.VAPOR, EssenceType.NULL_R, EssenceType.NULL_U, EssenceType.SPORE,
            EssenceType.TAIGA, EssenceType.DAWN, EssenceType.AUREOLE, EssenceType.VESPER,
            EssenceType.ABYSS, EssenceType.AEGIS, EssenceType.AURORA,
            // Tier 2 Fusions (25% Dilution, +1 Synergy)
            EssenceType.LIGHTNING, EssenceType.STORM, EssenceType.DUST, EssenceType.BLOOD,
            EssenceType.ASTRAL, EssenceType.OASIS, EssenceType.MIRAGE, EssenceType.AURA,
            EssenceType.AMBER, EssenceType.WRAITH, EssenceType.BARROW,
            // Tier 3 Fusions, Catalysts & Caprine Secrets (37.5% Dilution, +2 Synergy)
            EssenceType.PYRE, EssenceType.PENUMBRA, EssenceType.RIME, EssenceType.SPRING,
            EssenceType.STATIC, EssenceType.SYLVAN, EssenceType.MIASMA, EssenceType.GENESIS,
            EssenceType.OBLIVION, EssenceType.CHIMERA,
            EssenceType.RADIANT_FIRE, EssenceType.UMBRAL_WATER, EssenceType.EQUINOX,
            // Tier 4 Apex Fusions (50% Dilution [Aether 25%], +3 Synergy)
            EssenceType.AETHER, EssenceType.ENTROPIC, EssenceType.CELESTIAL, EssenceType.PRISMATIC,
            // Tier 5 Eschaton Fusions (75% Dilution, +4 Synergy, Forced Single Weakness)
            EssenceType.EMPYREAN, EssenceType.CATACLYSM, EssenceType.TERMINUS,
            // Tier 6 Final / Singularity Fusions (100% Dilution, +5 Synergy, Absolute Override)
            EssenceType.ESCHATON, EssenceType.APOTHEOSIS, EssenceType.ENTROPICA
    );

    private static final Gson GSON = new Gson();
    private static List<FusionEntry> ALL_FUSIONS = null;
    private static Map<EssenceType, List<DominanceVariant>> DOMINANCE_VARIANTS = null;
    private static Map<EssenceType, Set<EssenceType>> SYNERGY_BONUS_TARGETS = null;

    private CodexFusionAndDamageHelper() {
    }

    public static String getMateriaDisplayName(@Nullable EssenceType type) {
        if (type == null) return "None";
        return switch (type) {
            case NULL_R -> "Null-R";
            case NULL_U -> "Null-U";
            case RADIANT_FIRE -> "Radiant Fire";
            case UMBRAL_WATER -> "Umbral Water";
            default -> type.getDisplayName();
        };
    }

    public static String getColoredMateriaName(@Nullable EssenceType type) {
        if (type == null) return "§8None";
        return type.getColorCode() + getMateriaDisplayName(type);
    }

    public static int getMateriaTier(@Nullable EssenceType type) {
        if (type == null || type == EssenceType.REGULAR) return 0;
        return switch (type) {
            case AIR, WATER, NATURE, EARTH, FROZEN, NETHER, RADIANT, UMBRAL, UNDEAD, VOID -> 0; // Primordial Base
            case ARID, MAGMA, GLACIAL, OVERGROWTH, VITAE, ECLIPSE, BLIGHT, SOULFIRE,
                 VAPOR, NULL_R, NULL_U, SPORE, TAIGA, DAWN, AUREOLE, VESPER, ABYSS, AEGIS, AURORA -> 1;
            case LIGHTNING, STORM, DUST, BLOOD, ASTRAL, OASIS, MIRAGE, AURA, AMBER, WRAITH, BARROW -> 2;
            case PYRE, PENUMBRA, RIME, SPRING, STATIC, SYLVAN, MIASMA, GENESIS, OBLIVION,
                 CHIMERA, RADIANT_FIRE, UMBRAL_WATER, EQUINOX -> 3;
            case AETHER, ENTROPIC, CELESTIAL, PRISMATIC -> 4;
            case EMPYREAN, CATACLYSM, TERMINUS -> 5;
            case ESCHATON, APOTHEOSIS, ENTROPICA -> 6;
            default -> 1;
        };
    }

    public static String getTierBadge(EssenceType type) {
        int tier = getMateriaTier(type);
        return switch (tier) {
            case 0 -> "Base Primordial Materia";
            case 1 -> "Tier 1 Fusion (Full Weaknesses)";
            case 2 -> "Tier 2 Fusion (25% Less Weaknesses, +1 Bonus)";
            case 3 -> type == EssenceType.PENUMBRA ? "Tier 3 Fusion (Glass Cannon)"
                    : (type == EssenceType.MIASMA ? "Tier 3 Fusion (Toxic Purge)" : "Tier 3 Fusion (37.5% Less Weaknesses, +2 Bonus)");
            case 4 -> type == EssenceType.AETHER ? "Tier 4 Apex (25% Less Weaknesses, +3 Bonus)" : "Tier 4 Apex (50% Less Weaknesses, +3 Bonus)";
            case 5 -> "Tier 5 Eschaton (Single Weakness, +4 Bonus)";
            case 6 -> "Tier 6 Singularity (Immune to T1–T5, +5 Bonus)";
            default -> "Materia";
        };
    }

    // =========================================================================
    // 1. REAL MATERIA FUSION RECIPE REGISTRY
    // =========================================================================

    public static synchronized List<FusionEntry> getAllFusions() {
        if (ALL_FUSIONS != null) return ALL_FUSIONS;

        List<FusionEntry> loaded = new ArrayList<>();
        Map<String, EssenceType> byName = new LinkedHashMap<>();
        for (EssenceType et : EssenceType.values()) {
            byName.put(et.getSerializedName(), et);
        }

        // 1. Load all real entropica:fusion JSON recipes from bundled resources
        for (String path : discoverFusionJsonPaths()) {
            try (InputStream in = CodexFusionAndDamageHelper.class.getResourceAsStream(path)) {
                if (in == null) continue;
                try (InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                    JsonObject root = GSON.fromJson(reader, JsonObject.class);
                    if (root == null || !root.has("type")) continue;
                    if (!"entropica:fusion".equals(root.get("type").getAsString())) continue;

                    EssenceType success = byName.get(getStr(root, "success"));
                    if (success == null) continue;
                    EssenceType failure = byName.get(getStr(root, "failure"));
                    float chance = root.has("chance") ? root.get("chance").getAsFloat() : 1.0f;
                    int yield = root.has("yield") ? root.get("yield").getAsInt() : 1;
                    boolean cat = root.has("requires_catalyst") && root.get("requires_catalyst").getAsBoolean();

                    Map<EssenceType, Integer> inputs = new LinkedHashMap<>();
                    if (root.has("inputs") && root.get("inputs").isJsonObject()) {
                        for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("inputs").entrySet()) {
                            EssenceType inType = byName.get(e.getKey().toLowerCase(Locale.ROOT));
                            if (inType != null) {
                                inputs.put(inType, e.getValue().getAsInt());
                            }
                        }
                    }
                    if (!inputs.isEmpty()) {
                        loaded.add(new FusionEntry(success, getMateriaTier(success), Collections.unmodifiableMap(inputs),
                                failure, chance, yield, cat, true));
                    }
                }
            } catch (Exception ignored) {
            }
        }

        // 2. Supplement higher-tier & catalyst fusions from the official specification if not already in JSON
        Set<EssenceType> existingOutputs = EnumSet.noneOf(EssenceType.class);
        for (FusionEntry fe : loaded) existingOutputs.add(fe.output());

        addCanonicalIfMissing(loaded, existingOutputs, EssenceType.AUREOLE, 0.85f, 8, false,
                EssenceType.RADIANT, EssenceType.AIR);
        addCanonicalIfMissing(loaded, existingOutputs, EssenceType.VESPER, 0.85f, 8, false,
                EssenceType.UMBRAL, EssenceType.AIR);
        addCanonicalIfMissing(loaded, existingOutputs, EssenceType.RADIANT_FIRE, 0.30f, 8, true,
                EssenceType.RADIANT, EssenceType.NETHER);
        addCanonicalIfMissing(loaded, existingOutputs, EssenceType.UMBRAL_WATER, 0.30f, 8, true,
                EssenceType.UMBRAL, EssenceType.WATER);
        addCanonicalIfMissing(loaded, existingOutputs, EssenceType.EQUINOX, 0.20f, 10, true,
                EssenceType.RADIANT_FIRE, EssenceType.UMBRAL_WATER);
        addCanonicalIfMissing(loaded, existingOutputs, EssenceType.CHIMERA, 0.35f, 8, false,
                EssenceType.AIR, EssenceType.EARTH, EssenceType.WATER, EssenceType.NETHER);
        addCanonicalIfMissing(loaded, existingOutputs, EssenceType.EMPYREAN, 0.10f, 16, true,
                EssenceType.CELESTIAL, EssenceType.GENESIS, EssenceType.SYLVAN);
        addCanonicalIfMissing(loaded, existingOutputs, EssenceType.CATACLYSM, 0.10f, 16, true,
                EssenceType.ENTROPIC, EssenceType.OBLIVION, EssenceType.PYRE);
        addCanonicalIfMissing(loaded, existingOutputs, EssenceType.TERMINUS, 0.10f, 16, true,
                EssenceType.AETHER, EssenceType.RIME, EssenceType.MIASMA);
        addCanonicalIfMissing(loaded, existingOutputs, EssenceType.ESCHATON, 0.05f, 24, true,
                EssenceType.EMPYREAN, EssenceType.CATACLYSM, EssenceType.TERMINUS, EssenceType.ENTROPIC);
        addCanonicalIfMissing(loaded, existingOutputs, EssenceType.APOTHEOSIS, 0.05f, 24, true,
                EssenceType.EMPYREAN, EssenceType.CATACLYSM, EssenceType.TERMINUS, EssenceType.CELESTIAL);
        addCanonicalIfMissing(loaded, existingOutputs, EssenceType.ENTROPICA, 0.02f, 32, true,
                EssenceType.APOTHEOSIS, EssenceType.ESCHATON, EssenceType.ENTROPIC);

        loaded.sort(Comparator
                .comparingInt(FusionEntry::tier)
                .thenComparing(fe -> fe.output().ordinal()));

        ALL_FUSIONS = Collections.unmodifiableList(loaded);
        return ALL_FUSIONS;
    }

    public static List<FusionEntry> findExactFusionsForInputs(Set<EssenceType> chosenInputs) {
        if (chosenInputs == null || chosenInputs.isEmpty()) return List.of();
        List<FusionEntry> out = new ArrayList<>();
        for (FusionEntry fe : getAllFusions()) {
            if (fe.inputs().keySet().equals(chosenInputs)) {
                out.add(fe);
            }
        }
        return out;
    }

    public static List<FusionEntry> findPartialFusionsContainingInputs(Set<EssenceType> chosenInputs) {
        if (chosenInputs == null || chosenInputs.isEmpty()) return List.of();
        List<FusionEntry> out = new ArrayList<>();
        for (FusionEntry fe : getAllFusions()) {
            if (!fe.inputs().keySet().equals(chosenInputs) && fe.inputs().keySet().containsAll(chosenInputs)) {
                out.add(fe);
            }
        }
        return out;
    }

    private static void addCanonicalIfMissing(List<FusionEntry> list, Set<EssenceType> existing,
                                              EssenceType output, float chance, int yield, boolean cat,
                                              EssenceType... parents) {
        if (existing.contains(output)) return;
        Map<EssenceType, Integer> map = new LinkedHashMap<>();
        for (EssenceType p : parents) {
            map.put(p, 0); // Canonical parent lineage when exact core count varies by ritual
        }
        list.add(new FusionEntry(output, getMateriaTier(output), Collections.unmodifiableMap(map),
                EssenceType.REGULAR, chance, yield, cat, false));
    }

    // =========================================================================
    // 2. DAMAGE SCALING & DOMINANCE / LEANING ENGINE (Sections 1-7 of PDF)
    // =========================================================================

    public static List<DominanceVariant> getDominanceVariants(EssenceType type) {
        ensureDominanceInitialized();
        if (type == null) return List.of(new DominanceVariant("regular", "Standard", ""));
        List<DominanceVariant> list = DOMINANCE_VARIANTS.get(type);
        if (list != null && !list.isEmpty()) return list;
        return List.of(new DominanceVariant(type.getSerializedName(), "Standard Dominance", getDefaultLeaningLabel(type)));
    }

    public static DamageMatchupResult evaluateDamageMatchup(
            EssenceType attacker1,
            String attacker1ProfileId,
            @Nullable EssenceType attacker2,
            CombatLeaning attackerLeaning,
            EssenceType defender1,
            @Nullable EssenceType defender2,
            CombatLeaning defenderLeaning,
            boolean mobToPlayer
    ) {
        ensureDominanceInitialized();
        VisInteractionManager mgr = VisInteractionManager.getInstance();

        List<EssenceType> defenders = new ArrayList<>(2);
        if (defender1 != null && defender1 != EssenceType.REGULAR) defenders.add(defender1);
        if (defender2 != null && defender2 != EssenceType.REGULAR && defender2 != defender1) defenders.add(defender2);

        String effProfile1 = (attacker1ProfileId != null && !attacker1ProfileId.isEmpty())
                ? attacker1ProfileId
                : attacker1.getSerializedName();

        String strongSummary = formatProfileTargets(effProfile1, attacker1, true, attackerLeaning == CombatLeaning.OMEGA);
        String weakSummary = formatProfileTargets(effProfile1, attacker1, false, false);
        String tierInfo = getTierBadge(attacker1);

        // 1. Section 7.C: Delta Leaning (The Shifter)
        if (defenderLeaning == CombatLeaning.DELTA) {
            return new DamageMatchupResult(
                    0, 1.00f, "Neutral (Delta Shifter)",
                    "Defender Delta Leaning forces all incoming hits to 1.00x Neutral.",
                    strongSummary, weakSummary, tierInfo
            );
        }

        // 2. Section 4 & 6: Tier 6 Singularity Absolute Overrides
        boolean defEntropica = defenders.contains(EssenceType.ENTROPICA);
        boolean defEschaton = defenders.contains(EssenceType.ESCHATON);
        boolean defApotheosis = defenders.contains(EssenceType.APOTHEOSIS);

        if (defEntropica) {
            return new DamageMatchupResult(
                    0, 0.00f, "0.00x True Absolute Immunity",
                    "Entropica (True Equilibrium) takes 0.0x damage from ALL Materia, including Eschaton & Apotheosis.",
                    strongSummary, weakSummary, tierInfo
            );
        }

        boolean atkEntropica = (attacker1 == EssenceType.ENTROPICA || attacker2 == EssenceType.ENTROPICA);
        boolean atkEschaton = (attacker1 == EssenceType.ESCHATON || attacker2 == EssenceType.ESCHATON);
        boolean atkApotheosis = (attacker1 == EssenceType.APOTHEOSIS || attacker2 == EssenceType.APOTHEOSIS);

        if (defEschaton || defApotheosis) {
            if (atkEntropica) {
                float m = (attackerLeaning == CombatLeaning.DELTA) ? 1.00f : VisInteractionManager.TIER_6_TERMINAL_CLASH_MULTIPLIER;
                return new DamageMatchupResult(
                        8, m, "5.00x True Equilibrium Override",
                        "Entropica enforces an Absolute Override to utterly crush lesser Tier 6 Singularities!",
                        strongSummary, weakSummary, tierInfo
                );
            }
            if ((atkEschaton && defApotheosis) || (atkApotheosis && defEschaton)) {
                float m = (attackerLeaning == CombatLeaning.DELTA) ? 1.00f : VisInteractionManager.TIER_6_TERMINAL_CLASH_MULTIPLIER;
                return new DamageMatchupResult(
                        8, m, "5.00x Mirror Clash",
                        "Eschaton <-> Apotheosis Mirror Clash triggers mutual annihilation!",
                        strongSummary, weakSummary, tierInfo
                );
            }
            if (atkEschaton || atkApotheosis) {
                return new DamageMatchupResult(
                        0, 1.00f, "1.00x Same-Singularity Clash",
                        "Identical Tier 6 Singularities neutralize each other at 1.0x.",
                        strongSummary, weakSummary, tierInfo
                );
            }
            return new DamageMatchupResult(
                    -1, 0.00f, "0.00x Absolute Immunity (Tier 6)",
                    "Tier 6 Singularities possess 0.0x immunity against all standard Tier 1–5 strikes.",
                    strongSummary, weakSummary, tierInfo
            );
        }

        // 3. Section 4: Tier 5 Eschaton Forced Single Weakness (Divine Override)
        if (defenderLeaning != CombatLeaning.OMEGA) {
            for (EssenceType def : defenders) {
                if (isPdfTier5DivineWeakness(attacker1, def) || (attacker2 != null && isPdfTier5DivineWeakness(attacker2, def))) {
                    float m = (attackerLeaning == CombatLeaning.DELTA) ? 1.00f : VisInteractionManager.TIER_5_DIVINE_OVERRIDE_MULTIPLIER;
                    return new DamageMatchupResult(
                            6, m, "4.00x Divine Override (Tier 5)",
                            def.getDisplayName() + " struck by its Forced Single Weakness — bypasses Resistance Floor!",
                            strongSummary, weakSummary, tierInfo
                    );
                }
            }
        } else {
            // Omega Leaning on a Tier 5 defender pushes 75% + 25% = 100% Weakness Dilution!
            boolean anyT5 = defenders.stream().anyMatch(VisInteractionManager::isTier5Eschaton);
            if (anyT5) {
                // Weaknesses fully diluted to 100%
            }
        }

        // 4. Additive Resonance Point Tally (Section 4)
        int score = tallyProfileVsDefenders(effProfile1, attacker1, defenders, attackerLeaning, defenderLeaning);
        if (attacker2 != null && attacker2 != EssenceType.REGULAR) {
            score += tallyProfileVsDefenders(attacker2.getSerializedName(), attacker2, defenders, attackerLeaning, defenderLeaning);
        }

        // Alpha Leaning (The Spear): +1 Resonance Point when striking with positive advantage
        String overrideNote = "";
        if (attackerLeaning == CombatLeaning.ALPHA && score > 0) {
            score += 1;
            overrideNote = "Alpha Leaning (+1 Spear Resonance Point applied).";
        }

        // Universal Linear Additive Scale (+0.5x per positive point; halving per negative point)
        float mult = score >= 0
                ? (1.0f + 0.5f * score)
                : (float) Math.pow(0.5d, -score);

        // Delta Leaning on Attacker caps outgoing strikes at 1.0x
        if (attackerLeaning == CombatLeaning.DELTA && mult > 1.0f) {
            mult = 1.0f;
            overrideNote = "Attacker Delta Leaning caps outgoing damage at 1.00x.";
        }

        // Player Vulnerability Bounds (Mob -> Player: 0.10x Floor .. 3.20x Survival Cap)
        if (mobToPlayer) {
            float cap = (defenderLeaning == CombatLeaning.OMEGA)
                    ? VisInteractionManager.MOB_TO_PLAYER_OMEGA_SURVIVAL_CAP
                    : VisInteractionManager.MOB_TO_PLAYER_SURVIVAL_CAP;
            float floor = (defenderLeaning == CombatLeaning.ALPHA)
                    ? 0.0f
                    : VisInteractionManager.MOB_TO_PLAYER_RESISTANCE_FLOOR;

            if (mult > cap) {
                mult = cap;
                overrideNote = "Clamped at Mob->Player Survival Cap (" + String.format(Locale.ROOT, "%.2fx", cap) + ").";
            } else if (mult < floor) {
                mult = floor;
                overrideNote = "Clamped at Mob->Player Resistance Floor (" + String.format(Locale.ROOT, "%.2fx", floor) + ").";
            }
        }

        String rating = describeScoreRating(score);
        return new DamageMatchupResult(score, mult, rating, overrideNote, strongSummary, weakSummary, tierInfo);
    }

    private static int tallyProfileVsDefenders(
            String atkProfileId,
            EssenceType atkType,
            List<EssenceType> defenders,
            CombatLeaning atkLeaning,
            CombatLeaning defLeaning
    ) {
        VisInteractionManager mgr = VisInteractionManager.getInstance();
        Set<EssenceType> synBonuses = SYNERGY_BONUS_TARGETS.getOrDefault(atkType, Set.of());

        int total = 0;
        for (EssenceType def : defenders) {
            if (VisInteractionManager.isTier5Eschaton(def)) {
                // Under Omega Leaning on Tier 5 (75% + 25% = 100% dilution), forced weakness is neutralized
                if (defLeaning != CombatLeaning.OMEGA && isPdfTier5DivineWeakness(atkType, def)) {
                    total += 6;
                } else {
                    int adv = mgr.getAdvantagePoints(atkProfileId, def);
                    if (adv < 0 || (adv > 0 && VisInteractionManager.isTier6Singularity(atkType))) {
                        total += adv;
                    }
                }
                continue;
            }

            // Walk defender's full parent lineage (Section 2 & VisInteractionManager)
            Set<EssenceType> lineage = (defLeaning == CombatLeaning.ALPHA)
                    ? mgr.getExpandedLineage(def)
                    : mgr.getExpandedLineage(def);

            for (EssenceType node : lineage) {
                // Omega Leaning penalty: weapon loses Synergy Escalation bonus strengths (+0 extra strengths)
                if (atkLeaning == CombatLeaning.OMEGA && synBonuses.contains(node)) {
                    continue;
                }
                total += mgr.getSingleNodeAdvantage(atkProfileId, atkType, node);
            }
        }
        return total;
    }

    /**
     * PDF Page 6 Forced Single Weaknesses for Tier 5 Eschaton Materia:
     * Empyrean <- Umbral, Cataclysm <- Vitae, Terminus <- Radiant (plus engine Undead compatibility).
     */
    public static boolean isPdfTier5DivineWeakness(@Nullable EssenceType attacker, @Nullable EssenceType defender) {
        if (attacker == null || defender == null) return false;
        if (defender == EssenceType.EMPYREAN && attacker == EssenceType.UMBRAL) return true;
        if (defender == EssenceType.CATACLYSM && attacker == EssenceType.VITAE) return true;
        if (defender == EssenceType.TERMINUS && (attacker == EssenceType.RADIANT || attacker == EssenceType.UNDEAD)) return true;
        return VisInteractionManager.isTier5DivineVulnerability(attacker, defender);
    }

    private static String describeScoreRating(int score) {
        if (score <= -3) return "Severely Resisted (" + score + ")";
        return switch (score) {
            case -2 -> "Highly Resisted (-2)";
            case -1 -> "Resisted (-1)";
            case 0 -> "Neutral / Cancelled (0)";
            case 1 -> "Advantage (+1)";
            case 2 -> "Resonance (+2)";
            case 3 -> "Deep Resonance (+3)";
            case 4 -> "Critical Resonance (+4)";
            default -> "Hyper Resonance (+" + score + ")";
        };
    }

    private static String formatProfileTargets(String profileId, EssenceType baseType, boolean strong, boolean stripSynergy) {
        VisInteractionManager mgr = VisInteractionManager.getInstance();
        if (strong && VisInteractionManager.isTier6Singularity(baseType)) {
            return baseType == EssenceType.ENTROPICA ? "All Materia (incl. Eschaton & Apotheosis)" : "All Tier 1–5 Materia";
        }
        Set<EssenceType> syn = stripSynergy ? SYNERGY_BONUS_TARGETS.getOrDefault(baseType, Set.of()) : Set.of();

        List<String> matched = new ArrayList<>();
        for (EssenceType candidate : COMBAT_MATERIA_TYPES) {
            if (stripSynergy && syn.contains(candidate)) continue;
            int pts = mgr.getAdvantagePoints(profileId, candidate);
            if (strong && pts > 0) {
                matched.add(getMateriaDisplayName(candidate));
            } else if (!strong && pts < 0) {
                // Only list direct weaknesses cleanly
                if (mgr.getWeakAgainst(baseType).contains(candidate) || baseType.getSerializedName().equals(profileId)) {
                    matched.add(getMateriaDisplayName(candidate));
                }
            }
        }

        if (!strong && matched.isEmpty()) {
            Set<EssenceType> w = mgr.getWeakAgainst(baseType);
            for (EssenceType t : w) matched.add(getMateriaDisplayName(t));
        }

        if (matched.isEmpty()) return "None";
        if (matched.size() > 6) {
            return String.join(", ", matched.subList(0, 6)) + " (+" + (matched.size() - 6) + " more)";
        }
        return String.join(", ", matched);
    }

    private static synchronized void ensureDominanceInitialized() {
        if (DOMINANCE_VARIANTS != null) return;

        Map<EssenceType, List<DominanceVariant>> map = new EnumMap<>(EssenceType.class);

        // Tier 1 Dominance Inversions (PDF Section 6, pp. 9-10)
        regDom(map, EssenceType.ARID, "Leans: Earth", "arid_air_dom", "Inverted (Air Dom)");
        regDom(map, EssenceType.MAGMA, "Leans: Nether", "magma_earth_dom", "Inverted (Earth Dom)");
        regDom(map, EssenceType.GLACIAL, "Leans: Frozen", "glacial_water_dom", "Inverted (Water Dom)");
        regDom(map, EssenceType.OVERGROWTH, "Leans: Nature", "overgrowth_earth_dom", "Inverted (Earth Dom)");
        regDom(map, EssenceType.VITAE, "Leans: Radiant", "vitae_nature_dom", "Inverted (Nature Dom)");
        regDom(map, EssenceType.ECLIPSE, "Leans: Umbral", "eclipse_radiant_dom", "Inverted (Radiant Dom)");
        regDom(map, EssenceType.BLIGHT, "Leans: Undead", "blight_nature_dom", "Inverted (Nature Dom)");
        regDom(map, EssenceType.SOULFIRE, "Leans: Nether", "soulfire_undead_dom", "Inverted (Undead Dom)");
        regDom(map, EssenceType.VAPOR, "Leans: Water", "vapor_nether_dom", "Inverted (Nether Dom)");
        regDom(map, EssenceType.NULL_R, "Leans: Void", "null_r_radiant_dom", "Inverted (Radiant Dom)");
        regDom(map, EssenceType.NULL_U, "Leans: Umbral", "null_u_void_dom", "Inverted (Void Dom)");
        regDom(map, EssenceType.SPORE, "Leans: Nature", "spore_air_dom", "Inverted (Air Dom)");
        regDom(map, EssenceType.TAIGA, "Leans: Frozen", "taiga_nature_dom", "Inverted (Nature Dom)");
        regDom(map, EssenceType.DAWN, "Leans: Radiant", "dawn_air_dom", "Inverted (Air Dom)");
        regDom(map, EssenceType.AUREOLE, "Leans: Radiant", "aureole_air_dom", "Inverted (Air Dom)");
        regDom(map, EssenceType.VESPER, "Leans: Umbral", "vesper_air_dom", "Inverted (Air Dom)");
        regDom(map, EssenceType.ABYSS, "Leans: Umbral", "abyss_water_dom", "Inverted (Water Dom)");
        regDom(map, EssenceType.AEGIS, "Leans: Earth", "aegis_radiant_dom", "Inverted (Radiant Dom)");
        regDom(map, EssenceType.AURORA, "Leans: Radiant", "aurora_frozen_dom", "Inverted (Frozen Dom)");

        // Tier 2 Dominance Inversions (PDF Section 6, p. 10)
        regDom(map, EssenceType.LIGHTNING, "Leans: Air", "lightning_arid_dom", "Inverted (Arid Dom)");
        regDom(map, EssenceType.STORM, "Leans: Lightning", "storm_air_dom", "Inverted (Air Dom)");
        regDom(map, EssenceType.DUST, "Leans: Arid", "dust_air_dom", "Inverted (Air Dom)");
        regDom(map, EssenceType.BLOOD, "Leans: Undead/Nether", "blood_vitae_dom", "Inverted (Vitae Dom)");
        regDom(map, EssenceType.ASTRAL, "Leans: Void", "astral_lightning_dom", "Inverted (Lightning Dom)");
        regDom(map, EssenceType.OASIS, "Leans: Nature", "oasis_arid_dom", "Inverted (Arid Dom)");
        regDom(map, EssenceType.MIRAGE, "Leans: Arid", "mirage_radiant_dom", "Inverted (Radiant Dom)");
        regDom(map, EssenceType.AURA, "Leans: Vitae", "aura_air_dom", "Inverted (Air Dom)");
        regDom(map, EssenceType.AMBER, "Leans: Earth", "amber_vitae_dom", "Inverted (Vitae Dom)");
        regDom(map, EssenceType.WRAITH, "Leans: Void", "wraith_undead_dom", "Inverted (Undead Dom)");
        regDom(map, EssenceType.BARROW, "Leans: Undead", "barrow_earth_dom", "Inverted (Earth Dom)");

        // Tier 3 Submissive Ascension (PDF Section 6, p. 11)
        regDom(map, EssenceType.PYRE, "Nether & Earth Dom", "pyre_nature_dom", "Ascended (Nether/Nature)");
        regDom(map, EssenceType.PENUMBRA, "Void & Umbral Dom", "penumbra_radiant_dom", "Ascended (Void/Radiant)");
        regDom(map, EssenceType.RIME, "Frozen & Air Dom", "rime_water_dom", "Ascended (Air/Water)");
        regDom(map, EssenceType.SPRING, "Vitae & Nature Dom", "spring_water_dom", "Ascended (Vitae/Water)");
        regDom(map, EssenceType.STATIC, "Lightning & Arid Dom", "static_air_dom", "Ascended (Lightning/Air)");
        regDom(map, EssenceType.SYLVAN, "Nature & Radiant Dom", "sylvan_earth_dom", "Ascended (Radiant/Earth)");
        regDom(map, EssenceType.MIASMA, "Undead & Nature Dom", "miasma_water_dom", "Ascended (Undead/Water)");
        regDom(map, EssenceType.GENESIS, "Vitae & Radiant Dom", "genesis_water_dom", "Ascended (Radiant/Water)");
        regDom(map, EssenceType.OBLIVION, "Umbral & Undead Dom", "oblivion_nether_dom", "Ascended (Umbral/Nether)");

        // Tier 4 Apex Recessive Promotion & Ascended Submissive-to-Recessive (PDF pp. 11-12)
        map.put(EssenceType.AETHER, List.of(
                new DominanceVariant("aether", "Standard (Air/Water Dom)", "Earth Recessive"),
                new DominanceVariant("aether_earth_dom", "Recessive Promoted (Earth Dom)", "Neutralizes Void weakness"),
                new DominanceVariant("aether_nether_rec", "Ascended (Nether Recessive)", "+Frozen/Nature, Weak Water")
        ));
        map.put(EssenceType.ENTROPIC, List.of(
                new DominanceVariant("entropic", "Standard (Void/Umbral Dom)", "Undead Recessive"),
                new DominanceVariant("entropic_undead_dom", "Recessive Promoted (Undead Dom)", "Full Undead offense"),
                new DominanceVariant("entropic_blood_rec", "Ascended (Blood Recessive)", "+Frozen/Nature, Weak Rad/Neth/Umb")
        ));
        map.put(EssenceType.CELESTIAL, List.of(
                new DominanceVariant("celestial", "Standard (Radiant/Nature Dom)", "Vitae Recessive"),
                new DominanceVariant("celestial_vitae_dom", "Recessive Promoted (Vitae Dom)", "Triple-stacked Resonance"),
                new DominanceVariant("celestial_air_rec", "Ascended (Air Recessive)", "+Earth Resonance, Weak Void")
        ));
        map.put(EssenceType.PRISMATIC, List.of(
                new DominanceVariant("prismatic", "Standard (Radiant Dom)", "+3 Apex Synergy"),
                new DominanceVariant("prismatic_chimera_rec", "Ascended (Chimera Recessive)", "Raw unaligned point boost")
        ));

        DOMINANCE_VARIANTS = map;

        // Synergy Escalation Bonus Targets per Tier (PDF Section 2.7 & Section 3)
        Map<EssenceType, Set<EssenceType>> syn = new EnumMap<>(EssenceType.class);
        syn.put(EssenceType.LIGHTNING, Set.of(EssenceType.WATER));
        syn.put(EssenceType.STORM, Set.of(EssenceType.GLACIAL));
        syn.put(EssenceType.DUST, Set.of(EssenceType.VAPOR));
        syn.put(EssenceType.BLOOD, Set.of(EssenceType.SPRING));
        syn.put(EssenceType.ASTRAL, Set.of(EssenceType.NULL_U, EssenceType.NULL_R));
        syn.put(EssenceType.OASIS, Set.of(EssenceType.DUST));
        syn.put(EssenceType.MIRAGE, Set.of(EssenceType.BLIGHT));
        syn.put(EssenceType.AURA, Set.of(EssenceType.WRAITH));
        syn.put(EssenceType.AMBER, Set.of(EssenceType.BARROW));
        syn.put(EssenceType.WRAITH, Set.of(EssenceType.AURA));
        syn.put(EssenceType.BARROW, Set.of(EssenceType.AMBER));

        syn.put(EssenceType.PYRE, Set.of(EssenceType.GLACIAL, EssenceType.RIME));
        syn.put(EssenceType.PENUMBRA, Set.of(EssenceType.CELESTIAL, EssenceType.AEGIS));
        syn.put(EssenceType.RIME, Set.of(EssenceType.MAGMA, EssenceType.OVERGROWTH));
        syn.put(EssenceType.SPRING, Set.of(EssenceType.SOULFIRE, EssenceType.BLIGHT));
        syn.put(EssenceType.STATIC, Set.of(EssenceType.GLACIAL, EssenceType.VAPOR));
        syn.put(EssenceType.SYLVAN, Set.of(EssenceType.BARROW, EssenceType.WRAITH));
        syn.put(EssenceType.MIASMA, Set.of(EssenceType.OASIS, EssenceType.TAIGA));
        syn.put(EssenceType.GENESIS, Set.of(EssenceType.OBLIVION, EssenceType.WRAITH));
        syn.put(EssenceType.OBLIVION, Set.of(EssenceType.GENESIS, EssenceType.AURA));

        syn.put(EssenceType.AETHER, Set.of(EssenceType.MAGMA, EssenceType.DUST, EssenceType.OVERGROWTH));
        syn.put(EssenceType.ENTROPIC, Set.of(EssenceType.CELESTIAL, EssenceType.AEGIS, EssenceType.AURORA));
        syn.put(EssenceType.CELESTIAL, Set.of(EssenceType.OBLIVION, EssenceType.WRAITH, EssenceType.BARROW));
        syn.put(EssenceType.PRISMATIC, Set.of(EssenceType.BLIGHT, EssenceType.SOULFIRE, EssenceType.BLOOD));

        syn.put(EssenceType.EMPYREAN, Set.of(EssenceType.OBLIVION, EssenceType.WRAITH, EssenceType.BARROW, EssenceType.BLIGHT));
        syn.put(EssenceType.CATACLYSM, Set.of(EssenceType.CELESTIAL, EssenceType.AEGIS, EssenceType.AURORA, EssenceType.GENESIS));
        syn.put(EssenceType.TERMINUS, Set.of(EssenceType.MAGMA, EssenceType.DUST, EssenceType.OVERGROWTH, EssenceType.PYRE));

        SYNERGY_BONUS_TARGETS = syn;
    }

    private static void regDom(Map<EssenceType, List<DominanceVariant>> map, EssenceType type,
                               String stdNote, String invId, String invLabel) {
        map.put(type, List.of(
                new DominanceVariant(type.getSerializedName(), "Standard (" + stdNote + ")", stdNote),
                new DominanceVariant(invId, invLabel, "Dominance Inverted")
        ));
    }

    private static String getDefaultLeaningLabel(EssenceType type) {
        if (VisInteractionManager.isTier6Singularity(type)) return "Absolute Dominance";
        if (VisInteractionManager.isTier5Eschaton(type)) return "3 Dominants, 2 Recessives";
        return "Primordial Base";
    }

    private static String getStr(JsonObject obj, String key) {
        if (!obj.has(key) || obj.get(key).isJsonNull()) return "";
        return obj.get(key).getAsString().toLowerCase(Locale.ROOT);
    }

    private static List<String> discoverFusionJsonPaths() {
        List<String> out = new ArrayList<>();
        String baseDir = "data/entropica/recipe";
        try {
            Enumeration<URL> urls = CodexFusionAndDamageHelper.class.getClassLoader().getResources(baseDir);
            while (urls.hasMoreElements()) {
                URL url = urls.nextElement();
                String protocol = url.getProtocol();
                if ("file".equals(protocol)) {
                    Path root = Paths.get(url.toURI());
                    if (Files.exists(root)) {
                        try (Stream<Path> walk = Files.walk(root, 2)) {
                            walk.filter(p -> p.getFileName().toString().contains("fusion") && p.toString().endsWith(".json"))
                                    .forEach(p -> {
                                        String rel = root.relativize(p).toString().replace('\\', '/');
                                        out.add("/" + baseDir + "/" + rel);
                                    });
                        }
                    }
                } else if ("jar".equals(protocol)) {
                    JarURLConnection conn = (JarURLConnection) url.openConnection();
                    JarFile jar = conn.getJarFile();
                    Enumeration<JarEntry> entries = jar.entries();
                    while (entries.hasMoreElements()) {
                        String name = entries.nextElement().getName();
                        if (name.startsWith(baseDir + "/") && name.contains("fusion") && name.endsWith(".json")) {
                            out.add("/" + name);
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
        Collections.sort(out);
        return out;
    }
}
