package ddraig.net.entropica.client.gui.tab;

import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.client.gui.ArcaneScribingGlyphRenderer;
import ddraig.net.entropica.codex.CodexFusionAndDamageHelper;
import ddraig.net.entropica.codex.CodexFusionAndDamageHelper.CombatLeaning;
import ddraig.net.entropica.codex.CodexFusionAndDamageHelper.DamageMatchupResult;
import ddraig.net.entropica.codex.CodexFusionAndDamageHelper.DominanceVariant;
import ddraig.net.entropica.codex.CodexFusionAndDamageHelper.FusionEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Interactive Codex Materia Fusion & Damage Scaling Calculator backed by real
 * {@link EssenceType} definitions, bundled {@code entropica:fusion} JSON recipes,
 * {@link ddraig.net.entropica.combat.VisInteractionManager}, and the official
 * Entropica Materia Interactions specification.
 */
public class FusionSimulatorTab {

    private record ButtonZone(int x, int y, int w, int h, Runnable onLeftClick, Runnable onRightClick) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private int activeSubTab = 0; // 0 = Materia Fusion, 1 = Damage Scaling

    // Sub-Tab 0: Materia Fusion State
    private boolean inputMixerMode = false; // false = Browse by Target Fusion, true = Combine Inputs
    private int fusionTierFilter = 0;       // 0 = All, 1..6 = Tier 1..6
    private int selectedFusionIndex = 0;

    private int mixerIdxA = 3; // EARTH
    private int mixerIdxB = 5; // NETHER
    private int mixerIdxC = -1; // -1 = None

    // Sub-Tab 1: Damage Scaling State
    private int atk1Index = 11; // MAGMA
    private int atk2Index = -1; // -1 = None
    private int dominanceIndex = 0;
    private CombatLeaning attackerLeaning = CombatLeaning.STANDARD;

    private int def1Index = 4;  // FROZEN
    private CombatLeaning defenderLeaning = CombatLeaning.STANDARD;
    private boolean mobToPlayerMode = false;

    private final List<ButtonZone> activeZones = new ArrayList<>();

    public void setSubTab(int subTab) {
        this.activeSubTab = subTab;
    }

    public int getPreferredInlineHeight() {
        return activeSubTab == 0 ? 158 : 178;
    }

    public void render(GuiGraphics g, int x, int y, int width, int height, int mouseX, int mouseY) {
        this.activeZones.clear();
        Font font = Minecraft.getInstance().font;

        g.fill(x, y, x + width, y + height, 0xF0090D1C);
        drawHollowRect(g, x, y, width, height, 0xFF243456);

        // Top Sub-Tab Switcher
        int pad = 5;
        int halfTabW = (width - pad * 3) / 2;
        drawZoneButton(g, font, x + pad, y + 4, halfTabW, 14,
                activeSubTab == 0 ? 0xFF143844 : 0xFF141B30,
                activeSubTab == 0 ? 0xFF00E5FF : 0xFF2B3B59,
                "⚗ Materia Fusion", 0.80F, mouseX, mouseY,
                () -> setSubTab(0), () -> setSubTab(0));

        drawZoneButton(g, font, x + pad * 2 + halfTabW, y + 4, halfTabW, 14,
                activeSubTab == 1 ? 0xFF143844 : 0xFF141B30,
                activeSubTab == 1 ? 0xFF00E5FF : 0xFF2B3B59,
                "⚔ Damage Scaling", 0.80F, mouseX, mouseY,
                () -> setSubTab(1), () -> setSubTab(1));

        int bodyX = x + pad;
        int bodyY = y + 21;
        int bodyW = width - pad * 2;
        int bodyH = height - 25;

        if (activeSubTab == 0) {
            renderMateriaFusionTab(g, font, bodyX, bodyY, bodyW, bodyH, mouseX, mouseY);
        } else {
            renderDamageScalingTab(g, font, bodyX, bodyY, bodyW, bodyH, mouseX, mouseY);
        }
    }

    // =========================================================================
    // SUB-TAB 0: REAL MATERIA FUSION CALCULATOR
    // =========================================================================

    private void renderMateriaFusionTab(GuiGraphics g, Font font, int x, int y, int w, int h, int mouseX, int mouseY) {
        // Row 1: Mode Toggle + Tier Filter (in Target Mode)
        int modeW = inputMixerMode ? w : Math.max(76, (int) (w * 0.58f));
        drawZoneButton(g, font, x, y, modeW, 13, 0xFF16223B, 0xFF38BDF8,
                inputMixerMode ? "Mode: Mix Inputs (Click to Browse)" : "Mode: Target Lookup",
                0.76F, mouseX, mouseY,
                () -> this.inputMixerMode = !this.inputMixerMode,
                () -> this.inputMixerMode = !this.inputMixerMode);

        if (!inputMixerMode) {
            int tierX = x + modeW + 4;
            int tierW = w - modeW - 4;
            String tierLbl = fusionTierFilter == 0 ? "Tier: All" : ("Tier: T" + fusionTierFilter);
            drawZoneButton(g, font, tierX, y, tierW, 13, 0xFF16223B, 0xFFF59E0B,
                    tierLbl, 0.76F, mouseX, mouseY,
                    () -> {
                        this.fusionTierFilter = (this.fusionTierFilter + 1) % 7;
                        this.selectedFusionIndex = 0;
                    },
                    () -> {
                        this.fusionTierFilter = (this.fusionTierFilter + 6) % 7;
                        this.selectedFusionIndex = 0;
                    });
            renderTargetFusionBrowser(g, font, x, y + 16, w, h - 16, mouseX, mouseY);
        } else {
            renderInputMixerFinder(g, font, x, y + 16, w, h - 16, mouseX, mouseY);
        }
    }

    private void renderTargetFusionBrowser(GuiGraphics g, Font font, int x, int y, int w, int h, int mouseX, int mouseY) {
        List<FusionEntry> filtered = getFilteredFusions();
        if (filtered.isEmpty()) {
            drawAutoFitString(g, font, "§7No fusions in this tier.", x + 4, y + 8, w - 8, 0.80F, 0xFF94A3B8);
            return;
        }
        this.selectedFusionIndex = Mth.clamp(this.selectedFusionIndex, 0, filtered.size() - 1);
        FusionEntry entry = filtered.get(this.selectedFusionIndex);

        // Target Selector Row: [<] [ Color Swatch + Target Name (idx/total) ] [>]
        drawZoneButton(g, font, x, y, 15, 15, 0xFF121C34, 0xFF475569, "◀", 0.78F, mouseX, mouseY,
                () -> this.selectedFusionIndex = (this.selectedFusionIndex - 1 + filtered.size()) % filtered.size(),
                () -> this.selectedFusionIndex = (this.selectedFusionIndex - 1 + filtered.size()) % filtered.size());

        drawZoneButton(g, font, x + w - 15, y, 15, 15, 0xFF121C34, 0xFF475569, "▶", 0.78F, mouseX, mouseY,
                () -> this.selectedFusionIndex = (this.selectedFusionIndex + 1) % filtered.size(),
                () -> this.selectedFusionIndex = (this.selectedFusionIndex + 1) % filtered.size());

        int midX = x + 17;
        int midW = w - 34;
        int outRgb = getLiveEssenceRgb(entry.output());
        drawZoneButton(g, font, midX, y, midW, 15, 0xFF16223E, (0xFF << 24) | outRgb,
                CodexFusionAndDamageHelper.getColoredMateriaName(entry.output()) + " §7(" + (this.selectedFusionIndex + 1) + "/" + filtered.size() + ")",
                0.82F, mouseX, mouseY,
                () -> this.selectedFusionIndex = (this.selectedFusionIndex + 1) % filtered.size(),
                () -> this.selectedFusionIndex = (this.selectedFusionIndex - 1 + filtered.size()) % filtered.size());
        g.fill(midX + 3, y + 3, midX + 9, y + 12, (0xFF << 24) | outRgb);

        // Result Details Box
        int boxY = y + 18;
        int boxH = Math.max(58, h - 18);
        g.fill(x, boxY, x + w, boxY + boxH, 0xFF0E162B);
        drawHollowRect(g, x, boxY, w, boxH, 0xFF1E2D4D);

        int cy = boxY + 4;
        drawAutoFitString(g, font, "§b" + CodexFusionAndDamageHelper.getTierBadge(entry.output()),
                x + 5, cy, w - 10, 0.76F, 0xFF7DD3FC);
        cy += 10;

        drawAutoFitString(g, font, "§7Inputs Required:", x + 5, cy, w - 10, 0.75F, 0xFF94A3B8);
        cy += 9;

        cy = drawWrappedScaledText(g, font, entry.formatInputsSummary(), x + 6, cy, w - 12, 0.78F, 0xFFFFFFFF, boxY + boxH - 28);
        cy += 3;

        int chancePct = Math.round(entry.chance() * 100f);
        String statsLine = "§aChance: §f" + chancePct + "%  §8|  §eYield: §f" + entry.yield() + " " + CodexFusionAndDamageHelper.getMateriaDisplayName(entry.output());
        drawAutoFitString(g, font, statsLine, x + 5, cy, w - 10, 0.75F, 0xFFE2E8F0);
        cy += 10;

        String failName = entry.failure() != null ? CodexFusionAndDamageHelper.getMateriaDisplayName(entry.failure()) : "None";
        String catText = entry.requiresCatalyst() ? "§cNeeds Prismatic Catalyst" : "§7No Catalyst  •  Fail: " + failName;
        if (cy + 8 <= boxY + boxH) {
            drawAutoFitString(g, font, catText, x + 5, cy, w - 10, 0.73F, 0xFFCBD5E1);
        }
    }

    private void renderInputMixerFinder(GuiGraphics g, Font font, int x, int y, int w, int h, int mouseX, int mouseY) {
        List<EssenceType> pool = CodexFusionAndDamageHelper.COMBAT_MATERIA_TYPES;
        int thirdW = (w - 6) / 3;

        EssenceType inA = pool.get(Mth.clamp(mixerIdxA, 0, pool.size() - 1));
        EssenceType inB = pool.get(Mth.clamp(mixerIdxB, 0, pool.size() - 1));
        EssenceType inC = mixerIdxC < 0 ? null : pool.get(Mth.clamp(mixerIdxC, 0, pool.size() - 1));

        drawZoneButton(g, font, x, y, thirdW, 15, 0xFF141F38, (0xFF << 24) | getLiveEssenceRgb(inA),
                "1: " + CodexFusionAndDamageHelper.getColoredMateriaName(inA), 0.74F, mouseX, mouseY,
                () -> mixerIdxA = (mixerIdxA + 1) % pool.size(),
                () -> mixerIdxA = (mixerIdxA - 1 + pool.size()) % pool.size());

        drawZoneButton(g, font, x + thirdW + 3, y, thirdW, 15, 0xFF141F38, (0xFF << 24) | getLiveEssenceRgb(inB),
                "2: " + CodexFusionAndDamageHelper.getColoredMateriaName(inB), 0.74F, mouseX, mouseY,
                () -> mixerIdxB = (mixerIdxB + 1) % pool.size(),
                () -> mixerIdxB = (mixerIdxB - 1 + pool.size()) % pool.size());

        drawZoneButton(g, font, x + (thirdW + 3) * 2, y, w - (thirdW + 3) * 2, 15, 0xFF141F38,
                inC != null ? ((0xFF << 24) | getLiveEssenceRgb(inC)) : 0xFF334155,
                "3: " + CodexFusionAndDamageHelper.getColoredMateriaName(inC), 0.74F, mouseX, mouseY,
                () -> mixerIdxC = (mixerIdxC + 2) % (pool.size() + 1) - 1,
                () -> mixerIdxC = (mixerIdxC < 0 ? pool.size() - 1 : mixerIdxC - 1));

        Set<EssenceType> chosen = new LinkedHashSet<>();
        chosen.add(inA);
        chosen.add(inB);
        if (inC != null) chosen.add(inC);

        List<FusionEntry> exact = CodexFusionAndDamageHelper.findExactFusionsForInputs(chosen);
        List<FusionEntry> partial = CodexFusionAndDamageHelper.findPartialFusionsContainingInputs(chosen);

        int boxY = y + 18;
        int boxH = Math.max(58, h - 18);
        g.fill(x, boxY, x + w, boxY + boxH, 0xFF0E162B);
        drawHollowRect(g, x, boxY, w, boxH, 0xFF1E2D4D);

        int cy = boxY + 4;
        if (!exact.isEmpty()) {
            FusionEntry best = exact.get(0);
            drawAutoFitString(g, font, "§a✦ Exact Fusion: " + CodexFusionAndDamageHelper.getColoredMateriaName(best.output())
                    + " §7(T" + best.tier() + ")", x + 5, cy, w - 10, 0.80F, 0xFFFFFFFF);
            cy += 11;
            cy = drawWrappedScaledText(g, font, "§7Recipe: " + best.formatInputsSummary(), x + 5, cy, w - 10, 0.75F, 0xFFE2E8F0, boxY + boxH - 22);
            cy += 2;
            drawAutoFitString(g, font, "§eChance: §f" + Math.round(best.chance() * 100f) + "%  §8|  §eYield: §f" + best.yield()
                    + (best.requiresCatalyst() ? "  §c(Catalyst)" : ""), x + 5, cy, w - 10, 0.74F, 0xFFCBD5E1);
            cy += 11;
        } else {
            drawAutoFitString(g, font, "§eNo direct " + chosen.size() + "-input fusion for exact set.", x + 5, cy, w - 10, 0.76F, 0xFFFDE047);
            cy += 11;
        }

        if (!partial.isEmpty() && cy + 16 <= boxY + boxH) {
            List<String> names = new ArrayList<>();
            for (int i = 0; i < Math.min(5, partial.size()); i++) {
                names.add(CodexFusionAndDamageHelper.getColoredMateriaName(partial.get(i).output()) + "§7");
            }
            String partStr = "§7Used in larger fusions: " + String.join(", ", names);
            drawWrappedScaledText(g, font, partStr, x + 5, cy, w - 10, 0.74F, 0xFF94A3B8, boxY + boxH - 3);
        } else if (exact.isEmpty()) {
            drawAutoFitString(g, font, "§8Left/Right-click inputs above to test combinations.", x + 5, cy + 2, w - 10, 0.72F, 0xFF64748B);
        }
    }

    private List<FusionEntry> getFilteredFusions() {
        List<FusionEntry> all = CodexFusionAndDamageHelper.getAllFusions();
        if (fusionTierFilter == 0) return all;
        List<FusionEntry> out = new ArrayList<>();
        for (FusionEntry fe : all) {
            if (fe.tier() == fusionTierFilter) out.add(fe);
        }
        return out;
    }

    // =========================================================================
    // SUB-TAB 1: MATERIA ADVANTAGE & DAMAGE SCALING (PDF SECTIONS 1-7)
    // =========================================================================

    private void renderDamageScalingTab(GuiGraphics g, Font font, int x, int y, int w, int h, int mouseX, int mouseY) {
        List<EssenceType> pool = CodexFusionAndDamageHelper.COMBAT_MATERIA_TYPES;
        EssenceType atk1 = pool.get(Mth.clamp(atk1Index, 0, pool.size() - 1));
        EssenceType atk2 = atk2Index < 0 ? null : pool.get(Mth.clamp(atk2Index, 0, pool.size() - 1));
        EssenceType def1 = pool.get(Mth.clamp(def1Index, 0, pool.size() - 1));

        List<DominanceVariant> domList = CodexFusionAndDamageHelper.getDominanceVariants(atk1);
        this.dominanceIndex = Mth.clamp(this.dominanceIndex, 0, domList.size() - 1);
        DominanceVariant activeDom = domList.get(this.dominanceIndex);

        int halfW = (w - 4) / 2;
        int col2X = x + halfW + 4;

        // Row 1: Attacker 1 + Optional Attacker 2 (Additive Resonance Stack)
        drawZoneButton(g, font, x, y, halfW, 14, 0xFF16203A, (0xFF << 24) | getLiveEssenceRgb(atk1),
                "Atk 1: " + CodexFusionAndDamageHelper.getColoredMateriaName(atk1), 0.74F, mouseX, mouseY,
                () -> { atk1Index = (atk1Index + 1) % pool.size(); dominanceIndex = 0; },
                () -> { atk1Index = (atk1Index - 1 + pool.size()) % pool.size(); dominanceIndex = 0; });

        drawZoneButton(g, font, col2X, y, w - halfW - 4, 14, 0xFF16203A,
                atk2 != null ? ((0xFF << 24) | getLiveEssenceRgb(atk2)) : 0xFF334155,
                "Atk 2: " + CodexFusionAndDamageHelper.getColoredMateriaName(atk2), 0.74F, mouseX, mouseY,
                () -> atk2Index = (atk2Index + 2) % (pool.size() + 1) - 1,
                () -> atk2Index = (atk2Index < 0 ? pool.size() - 1 : atk2Index - 1));

        // Row 2: Dominance / Augmentation Profile + Attacker Leaning
        int r2Y = y + 16;
        drawZoneButton(g, font, x, r2Y, halfW, 14, 0xFF141D34,
                domList.size() > 1 ? 0xFFC084FC : 0xFF334155,
                "Trait: " + activeDom.label(), 0.70F, mouseX, mouseY,
                () -> dominanceIndex = (dominanceIndex + 1) % domList.size(),
                () -> dominanceIndex = (dominanceIndex - 1 + domList.size()) % domList.size());

        drawZoneButton(g, font, col2X, r2Y, w - halfW - 4, 14, 0xFF141D34, 0xFF38BDF8,
                "Leaning: " + attackerLeaning.displayName, 0.70F, mouseX, mouseY,
                () -> attackerLeaning = attackerLeaning.next(),
                () -> attackerLeaning = CombatLeaning.values()[(attackerLeaning.ordinal() + 3) % 4]);

        // Row 3: Defender Materia + Combat Context (vs Mob/PvP vs Mob->Player)
        int r3Y = y + 32;
        drawZoneButton(g, font, x, r3Y, halfW, 14, 0xFF1B1B34, (0xFF << 24) | getLiveEssenceRgb(def1),
                "Def: " + CodexFusionAndDamageHelper.getColoredMateriaName(def1), 0.74F, mouseX, mouseY,
                () -> def1Index = (def1Index + 1) % pool.size(),
                () -> def1Index = (def1Index - 1 + pool.size()) % pool.size());

        drawZoneButton(g, font, col2X, r3Y, w - halfW - 4, 14, 0xFF1B1B34,
                mobToPlayerMode ? 0xFFF59E0B : 0xFF2DD4BF,
                mobToPlayerMode ? "Target: Player (0.1..3.2x)" : "Target: Mob/PvP (Uncapped)", 0.69F, mouseX, mouseY,
                () -> mobToPlayerMode = !mobToPlayerMode,
                () -> defenderLeaning = defenderLeaning.next());

        // Row 4: Live Calculated Result Box
        DamageMatchupResult res = CodexFusionAndDamageHelper.evaluateDamageMatchup(
                atk1, activeDom.profileId(), atk2, attackerLeaning,
                def1, null, defenderLeaning, mobToPlayerMode
        );

        int boxY = y + 49;
        int boxH = Math.max(62, h - 49);
        g.fill(x, boxY, x + w, boxY + boxH, 0xFF0D1529);
        drawHollowRect(g, x, boxY, w, boxH, 0xFF243456);

        int cy = boxY + 4;
        String multCol = res.finalMultiplier() > 1.01f ? "§a" : (res.finalMultiplier() < 0.99f ? "§c" : "§e");
        String scoreSign = res.rawScore() > 0 ? ("+" + res.rawScore()) : String.valueOf(res.rawScore());
        String headline = "Score: §b" + scoreSign + "  §8•  §fMult: " + multCol
                + String.format(Locale.ROOT, "%.2fx", res.finalMultiplier()) + " §7(" + res.tierRatingLabel() + ")";
        drawAutoFitString(g, font, headline, x + 5, cy, w - 10, 0.80F, 0xFFFFFFFF);
        cy += 10;

        drawAutoFitString(g, font, "§8" + res.dilutionAndSynergyInfo()
                + (defenderLeaning != CombatLeaning.STANDARD ? " • Def Lean: " + defenderLeaning.name() : ""),
                x + 5, cy, w - 10, 0.71F, 0xFF94A3B8);
        cy += 9;

        if (!res.overrideNote().isEmpty() && cy + 9 <= boxY + boxH) {
            cy = drawWrappedScaledText(g, font, "§6✦ " + res.overrideNote(), x + 5, cy, w - 10, 0.72F, 0xFFFDE047, boxY + boxH - 18);
            cy += 1;
        }

        if (cy + 9 <= boxY + boxH) {
            cy = drawWrappedScaledText(g, font, "§aStrong vs: §f" + res.strongAgainstSummary(),
                    x + 5, cy, w - 10, 0.72F, 0xFFE2E8F0, boxY + boxH - 10);
            cy += 1;
        }
        if (cy + 8 <= boxY + boxH) {
            drawWrappedScaledText(g, font, "§cWeak vs: §7" + res.weakAgainstSummary(),
                    x + 5, cy, w - 10, 0.72F, 0xFFCBD5E1, boxY + boxH - 2);
        }
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button, int x, int y) {
        for (ButtonZone z : this.activeZones) {
            if (z.contains(mouseX, mouseY)) {
                if (button == 1 && z.onRightClick() != null) {
                    z.onRightClick().run();
                } else if (z.onLeftClick() != null) {
                    z.onLeftClick().run();
                }
                return true;
            }
        }
        return false;
    }

    // =========================================================================
    // SCALED ZERO-CUTOFF UI HELPERS
    // =========================================================================

    private void drawZoneButton(GuiGraphics g, Font font, int x, int y, int w, int h,
                                int bg, int border, String label, float maxScale,
                                int mouseX, int mouseY, Runnable onLeft, Runnable onRight) {
        boolean hov = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        g.fill(x, y, x + w, y + h, hov ? 0xFF233558 : bg);
        drawHollowRect(g, x, y, w, h, hov ? 0xFFFFFFFF : border);

        int rawW = Math.max(1, font.width(label));
        float availW = Math.max(12.0f, w - 6.0f);
        float scale = Mth.clamp(Math.min(maxScale, availW / rawW), 0.52F, maxScale);
        String fit = ArcaneScribingGlyphRenderer.fitTextToWidth(font, label, availW, scale);
        float textY = y + (h - 8.0f * scale) * 0.5f;
        ArcaneScribingGlyphRenderer.drawScaledCenteredString(g, font, fit, x + w * 0.5f, textY, scale, 0xFFF8FAFC, false);

        this.activeZones.add(new ButtonZone(x, y, w, h, onLeft, onRight));
    }

    private static void drawAutoFitString(GuiGraphics g, Font font, String text,
                                          int x, int y, int maxWidth, float preferredScale, int color) {
        if (text == null || text.isEmpty() || maxWidth <= 8) return;
        int rawW = Math.max(1, font.width(text));
        float scale = Mth.clamp(Math.min(preferredScale, maxWidth / (float) rawW), 0.54F, preferredScale);
        String fit = ArcaneScribingGlyphRenderer.fitTextToWidth(font, text, maxWidth, scale);
        ArcaneScribingGlyphRenderer.drawScaledString(g, font, fit, x, y, scale, color, false);
    }

    private static int drawWrappedScaledText(GuiGraphics g, Font font, String text,
                                             int x, int startY, int maxWidth, float scale, int color, int bottomLimit) {
        if (text == null || text.isEmpty() || maxWidth <= 12) return startY;
        int unscaledWrap = Math.max(30, Mth.floor(maxWidth / scale));
        List<FormattedCharSequence> lines = font.split(Component.literal(text), unscaledWrap);
        int curY = startY;
        int stepY = Math.max(7, Math.round(9.5f * scale));
        for (FormattedCharSequence seq : lines) {
            if (curY + stepY > bottomLimit + 4) break;
            g.pose().pushMatrix();
            g.pose().translate(x, curY);
            g.pose().scale(scale, scale);
            g.drawString(font, seq, 0, 0, color, false);
            g.pose().popMatrix();
            curY += stepY;
        }
        return curY;
    }

    private static int getLiveEssenceRgb(EssenceType type) {
        long tick = System.currentTimeMillis() / 50L;
        int[] rgb = type.getCurrentRGB(tick);
        return ((rgb[0] & 0xFF) << 16) | ((rgb[1] & 0xFF) << 8) | (rgb[2] & 0xFF);
    }

    private static void drawHollowRect(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }
}
