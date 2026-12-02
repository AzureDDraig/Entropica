package ddraig.net.entropica.client.gui;

import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.client.gui.tab.FusionSimulatorTab;
import ddraig.net.entropica.client.gui.tab.NetworkDiagnosticsTab;
import ddraig.net.entropica.client.gui.widget.CodexRecipeWidget;
import ddraig.net.entropica.client.gui.widget.MultiblockBlueprintWidget;
import ddraig.net.entropica.codex.CodexArticlesBridge;
import ddraig.net.entropica.codex.CodexWikiMetadata;
import ddraig.net.entropica.codex.CodexWikiMetadata.ConstellationChartPage;
import ddraig.net.entropica.codex.CodexWikiMetadata.ConstellationSubGroup;
import ddraig.net.entropica.codex.CodexWikiMetadata.StarPlacement;
import ddraig.net.entropica.codex.CodexWikiMetadata.StarState;
import ddraig.net.entropica.codex.CodexWikiMetadata.WikiArticle;
import ddraig.net.entropica.data.CelestialJournalData;
import ddraig.net.entropica.data.CodexPlayerData;
import ddraig.net.entropica.item.EntropicCodexItem;
import ddraig.net.entropica.network.UpdateCodexStatePayload;
import ddraig.net.entropica.spell.research.SpellResearchManager;
import dev.architectury.networking.NetworkManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Overhauled Entropic Codex UI combining:
 *  1. Main Index (Option 1): Center Getting Started + 6-Category Orbital Ring + Top Lore Ribbon
 *  2. Chapter Constellations (Option 5): Planar Concentric Progression Rings with zero path crossings
 *  3. Modern Wiki Reader (Option 4): Collapsible Sub-Folder Sidebar + Two-Page Arcane Tome Spread
 *
 * Uses adaptive font scaling and multi-line wrapping throughout so text never cuts off at any GUI scale.
 */
public class EntropicCodexScreen extends Screen {

    public enum CodexMode {
        MAIN_INDEX,
        CHAPTER_CONSTELLATION,
        WIKI_READER
    }

    private enum OverlayMode {
        NONE,
        BOOKMARKS,
        TOOLS
    }

    private record NavState(
            CodexMode mode,
            String category,
            int subGroupIndex,
            int chartPageIndex,
            @Nullable String articleId
    ) {
    }

    private record ClickHitbox(int x, int y, int w, int h, Runnable onClick) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private record HoverCardInfo(
            ItemStack icon,
            String title,
            String summary,
            String statusLine,
            int accentColor,
            boolean hideIcon
    ) {
    }

    private static final ResourceLocation BLACK_HOLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/gui/black_hole_bg.png");
    private static final Pattern WIKI_LINK_PATTERN = Pattern.compile("\\[\\[([^\\]]+)\\]\\]");
    private static final int TOP_BAR_H = 26;

    private final EssenceType highestEssence;
    @Nullable
    private final BlockPos pairedTerminalPos;

    private CodexMode currentMode = CodexMode.MAIN_INDEX;
    private OverlayMode activeOverlay = OverlayMode.NONE;

    private String selectedCategory = CodexWikiMetadata.CAT_GETTING_STARTED;
    private int selectedSubGroupIndex = 0;
    private int selectedChartPageIndex = 0;
    private int constellationTabScrollOffset = 0;

    @Nullable
    private WikiArticle selectedArticle = null;

    // Navigation History (< Back / Forward >)
    private final List<NavState> history = new ArrayList<>();
    private int historyCursor = -1;

    // Sidebar & Scroll States
    private boolean wikiSidebarCollapsed = false;
    private float sidebarScrollOffset = 0f;
    private float maxSidebarScroll = 0f;
    private float leftPageScrollOffset = 0f;
    private float maxLeftPageScroll = 0f;
    private float rightPageScrollOffset = 0f;
    private float maxRightPageScroll = 0f;
    private float searchScrollOffset = 0f;
    private float bookmarkScrollOffset = 0f;

    private final Set<String> collapsedFolders = new HashSet<>();

    private EditBox searchBox;
    private String lastSearchQuery = "";

    private final CodexRecipeWidget recipeWidget = new CodexRecipeWidget();
    @Nullable
    private MultiblockBlueprintWidget blueprintWidget = null;
    private int lastBlueprintRenderX = -1, lastBlueprintRenderY = -1;
    private final FusionSimulatorTab fusionTab = new FusionSimulatorTab();
    private int lastInlineFusionX = -1, lastInlineFusionY = -1;
    private final NetworkDiagnosticsTab diagnosticsTab;
    private int activeToolsModalTab = 0;

    private final List<ClickHitbox> frameHitboxes = new ArrayList<>();
    private final List<ClickHitbox> leftPageLinkHitboxes = new ArrayList<>();
    private final List<ClickHitbox> rightPageLinkHitboxes = new ArrayList<>();
    @Nullable
    private HoverCardInfo activeHoverCard = null;

    public EntropicCodexScreen() {
        this(null, null);
    }

    public EntropicCodexScreen(EssenceType essenceType) {
        this(essenceType, null);
    }

    public EntropicCodexScreen(@Nullable EssenceType essenceType, @Nullable BlockPos pairedTerminalPos) {
        super(Component.translatable("msg.entropica.entropic_codex"));
        this.highestEssence = essenceType;
        BlockPos resolvedPos = pairedTerminalPos;
        if (resolvedPos == null && Minecraft.getInstance().player != null) {
            resolvedPos = EntropicCodexItem.findPairedTerminalPos(Minecraft.getInstance().player);
        }
        this.pairedTerminalPos = resolvedPos;
        this.diagnosticsTab = new NetworkDiagnosticsTab(this.pairedTerminalPos);
    }

    @Override
    protected void init() {
        super.init();
        CodexWikiMetadata.ensureInitialized();

        if (this.minecraft != null && this.minecraft.player != null) {
            CodexPlayerData.CLIENT_DATA.importReadJournalsFromInventory(this.minecraft.player);
        }

        float topPillScale = this.width < 520 ? 0.75F : 0.85F;
        int rightClusterW = computeRightTopClusterWidth(topPillScale);
        int searchW = Math.min(165, Math.max(78, (int) (this.width * 0.25f)));
        int searchX = Math.max(96, this.width - rightClusterW - searchW - 6);

        String prevText = (this.searchBox != null) ? this.searchBox.getValue() : "";
        this.searchBox = new EditBox(this.font, searchX, 4, searchW, 18, Component.translatable("msg.entropica.search"));
        this.searchBox.setMaxLength(40);
        this.searchBox.setHint(Component.literal(searchW < 105 ? "§8Search..." : "§8Search wiki & lore..."));
        this.searchBox.setValue(prevText);
        this.addRenderableWidget(this.searchBox);

        if (this.selectedArticle == null) {
            this.selectedArticle = CodexWikiMetadata.getArticle("hub_getting_started");
            syncArticleWidgets();
        }
        if (this.history.isEmpty()) {
            pushHistoryState();
        }
    }

    private int computeRightTopClusterWidth(float pillScale) {
        int loreW = measurePillW("📖 Lore", pillScale, 8);
        int savedW = measurePillW("★ Saved", pillScale, 8);
        int toolsW = measurePillW("⚙ Tools", pillScale, 8);
        int closeW = 18;
        return loreW + savedW + toolsW + closeW + 16;
    }

    private int measurePillW(String label, float scale, int pad) {
        return Math.max(16, Mth.ceil(this.font.width(label) * scale) + pad);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // =========================================================================
    // NAVIGATION & PROGRESSION STATE HELPERS
    // =========================================================================

    private void navigateToMainIndex() {
        this.activeOverlay = OverlayMode.NONE;
        this.searchBox.setValue("");
        this.searchBox.setFocused(false);
        this.currentMode = CodexMode.MAIN_INDEX;
        pushHistoryState();
        playPageTurnSound();
    }

    private void navigateToConstellation(String category, int subGroupIdx, int pageIdx) {
        this.activeOverlay = OverlayMode.NONE;
        this.searchBox.setValue("");
        this.searchBox.setFocused(false);
        this.selectedCategory = category;
        List<ConstellationSubGroup> groups = CodexWikiMetadata.buildConstellationGroups(category);
        this.selectedSubGroupIndex = groups.isEmpty() ? 0 : Mth.clamp(subGroupIdx, 0, groups.size() - 1);
        int maxPages = groups.isEmpty() ? 1 : groups.get(this.selectedSubGroupIndex).pages().size();
        this.selectedChartPageIndex = Mth.clamp(pageIdx, 0, Math.max(0, maxPages - 1));
        this.constellationTabScrollOffset = Math.max(0, this.selectedSubGroupIndex - 2);
        this.currentMode = CodexMode.CHAPTER_CONSTELLATION;
        pushHistoryState();
        playPageTurnSound();
    }

    private void navigateToWikiArticle(WikiArticle article) {
        if (article == null) return;
        CodexPlayerData data = CodexPlayerData.CLIENT_DATA;
        if (!CodexWikiMetadata.canReadArticle(article, data)) {
            if (this.minecraft != null && this.minecraft.player != null) {
                this.minecraft.player.playSound(SoundEvents.NOTE_BLOCK_BASS.value(), 0.5F, 0.7F);
            }
            return;
        }

        this.activeOverlay = OverlayMode.NONE;
        this.searchBox.setValue("");
        this.searchBox.setFocused(false);

        this.selectedArticle = article;
        this.selectedCategory = article.category();
        this.currentMode = CodexMode.WIKI_READER;
        this.leftPageScrollOffset = 0f;
        this.rightPageScrollOffset = 0f;

        this.collapsedFolders.remove(folderKey(article.category(), article.subFolder()));
        syncConstellationGroupToArticle(article);

        if (!article.isLoreEntry() && !article.isMobBestiaryEntry()) {
            boolean newlyLit = data.tryIgniteStarOnRead(article.id());
            sendCodexActionToServer(UpdateCodexStatePayload.ACTION_READ_STAR, article.id());
            if (newlyLit && this.minecraft != null && this.minecraft.player != null) {
                this.minecraft.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.45F, 1.35F);
            }
        }

        syncArticleWidgets();
        pushHistoryState();
        playPageTurnSound();
    }

    private void syncConstellationGroupToArticle(WikiArticle article) {
        List<ConstellationSubGroup> groups = CodexWikiMetadata.buildConstellationGroups(article.category());
        for (int g = 0; g < groups.size(); g++) {
            List<ConstellationChartPage> pages = groups.get(g).pages();
            for (int p = 0; p < pages.size(); p++) {
                for (StarPlacement sp : pages.get(p).stars()) {
                    if (sp.article().id().equals(article.id())) {
                        this.selectedSubGroupIndex = g;
                        this.selectedChartPageIndex = p;
                        return;
                    }
                }
            }
        }
    }

    private void syncArticleWidgets() {
        this.recipeWidget.setArticle(this.selectedArticle);
        this.blueprintWidget = null;
        this.lastBlueprintRenderX = -1;
        this.lastInlineFusionX = -1;

        if (this.selectedArticle != null && !this.selectedArticle.isLoreEntry()) {
            String id = this.selectedArticle.id();
            if (CodexWikiMetadata.CAT_MULTIBLOCKS.equals(this.selectedArticle.category())
                    || "magic_rituals".equals(id)) {
                String bpKey = "magic_rituals".equals(id) ? "Magic Circle" : this.selectedArticle.title();
                this.blueprintWidget = new MultiblockBlueprintWidget(bpKey);
            }
        }
    }

    private void pushHistoryState() {
        NavState state = new NavState(
                this.currentMode,
                this.selectedCategory,
                this.selectedSubGroupIndex,
                this.selectedChartPageIndex,
                this.selectedArticle != null ? this.selectedArticle.id() : null
        );
        if (this.historyCursor >= 0 && this.historyCursor < this.history.size()) {
            if (this.history.get(this.historyCursor).equals(state)) {
                return;
            }
        }
        while (this.history.size() > this.historyCursor + 1) {
            this.history.remove(this.history.size() - 1);
        }
        this.history.add(state);
        if (this.history.size() > 40) {
            this.history.remove(0);
        }
        this.historyCursor = this.history.size() - 1;
    }

    private void stepHistory(int delta) {
        int target = this.historyCursor + delta;
        if (target < 0 || target >= this.history.size()) return;
        this.historyCursor = target;
        NavState s = this.history.get(target);
        this.activeOverlay = OverlayMode.NONE;
        this.currentMode = s.mode();
        this.selectedCategory = s.category();
        this.selectedSubGroupIndex = s.subGroupIndex();
        this.selectedChartPageIndex = s.chartPageIndex();
        if (s.articleId() != null) {
            WikiArticle art = CodexWikiMetadata.getArticle(s.articleId());
            if (art != null) {
                this.selectedArticle = art;
                syncArticleWidgets();
            }
        }
        this.leftPageScrollOffset = 0f;
        this.rightPageScrollOffset = 0f;
        playPageTurnSound();
    }

    private void toggleBookmarkForCurrent() {
        if (this.selectedArticle == null) return;
        CodexPlayerData.CLIENT_DATA.toggleBookmark(this.selectedArticle.id());
        sendCodexActionToServer(UpdateCodexStatePayload.ACTION_TOGGLE_BOOKMARK, this.selectedArticle.id());
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.5F, 1.2F);
        }
    }

    private static void sendCodexActionToServer(int action, String targetId) {
        try {
            NetworkManager.sendToServer(new UpdateCodexStatePayload(action, targetId));
        } catch (Throwable ignored) {
        }
    }

    private void playPageTurnSound() {
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.playSound(SoundEvents.BOOK_PAGE_TURN, 0.8F, 1.05F);
        }
    }

    private static String folderKey(String category, String folder) {
        return category + "::" + folder;
    }

    // =========================================================================
    // MASTER RENDER PIPELINE
    // =========================================================================

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.frameHitboxes.clear();
        this.leftPageLinkHitboxes.clear();
        this.rightPageLinkHitboxes.clear();
        this.activeHoverCard = null;

        float timeSec = (System.currentTimeMillis() % 10_000_000L) * 0.001f;

        String query = this.searchBox != null ? this.searchBox.getValue().trim() : "";
        if (!query.equals(this.lastSearchQuery)) {
            this.lastSearchQuery = query;
            this.searchScrollOffset = 0f;
        }

        renderCosmicBackdrop(g, timeSec);

        switch (this.currentMode) {
            case MAIN_INDEX -> renderMainIndexOption1(g, mouseX, mouseY, timeSec);
            case CHAPTER_CONSTELLATION -> renderConstellationOption5(g, mouseX, mouseY, timeSec);
            case WIKI_READER -> renderWikiReaderOption4(g, mouseX, mouseY, timeSec);
        }

        renderTopNavigationBar(g, mouseX, mouseY);
        super.render(g, mouseX, mouseY, partialTick);

        if (!query.isEmpty()) {
            renderSearchResultsOverlay(g, query, mouseX, mouseY);
        } else if (this.activeOverlay == OverlayMode.BOOKMARKS) {
            renderBookmarksOverlay(g, mouseX, mouseY);
        } else if (this.activeOverlay == OverlayMode.TOOLS) {
            renderToolsOverlay(g, mouseX, mouseY);
        }

        if (query.isEmpty() && this.activeOverlay == OverlayMode.NONE) {
            if (this.activeHoverCard != null) {
                renderHoverCard(g, mouseX, mouseY, this.activeHoverCard);
            }
            if (this.currentMode == CodexMode.WIKI_READER) {
                this.recipeWidget.renderDeferredTooltip(g, this.font, CodexPlayerData.CLIENT_DATA);
            }
        }
    }

    private void renderCosmicBackdrop(GuiGraphics g, float timeSec) {
        g.fill(0, 0, this.width, this.height, 0xFF050711);
        g.blit(BLACK_HOLE_TEXTURE, 0, 0, this.width, this.height, 0.0f, 1.0f, 0.0f, 1.0f);

        int veilAlpha = (this.currentMode == CodexMode.MAIN_INDEX) ? 0x38050814 : 0x8C050814;
        g.fill(0, 0, this.width, this.height, veilAlpha);

        if (this.currentMode == CodexMode.MAIN_INDEX && this.highestEssence != null) {
            int gemRgb = EntropicCodexItem.getGemColor(this.highestEssence) & 0x00FFFFFF;
            int cx = this.width / 2;
            int cy = (this.height + TOP_BAR_H + 20) / 2;
            g.fill(cx - 42, cy - 42, cx + 42, cy + 42, (0x18 << 24) | gemRgb);
        }

        for (int i = 0; i < 42; i++) {
            int sx = ((i * 197 + 31) % Math.max(40, this.width - 16)) + 8;
            int sy = ((i * 113 + 47) % Math.max(40, this.height - TOP_BAR_H - 12)) + TOP_BAR_H + 6;
            float wave = 0.35f + 0.35f * Mth.sin(timeSec * 2.1f + i * 1.7f);
            int alpha = Mth.clamp((int) (wave * 180), 25, 190);
            int size = (i % 5 == 0) ? 2 : 1;
            g.fill(sx, sy, sx + size, sy + size, (alpha << 24) | 0xB8D8FF);
        }
    }

    // =========================================================================
    // TOP NAVIGATION BAR (Dynamically Sized Pills — Zero Text Cutoff)
    // =========================================================================

    private void renderTopNavigationBar(GuiGraphics g, int mouseX, int mouseY) {
        g.fill(0, 0, this.width, TOP_BAR_H, 0xF2080C1A);
        g.fill(0, TOP_BAR_H - 1, this.width, TOP_BAR_H, 0xFF00D9FF);

        float pillSc = this.width < 520 ? 0.75F : 0.85F;

        int curX = 5;
        int idxW = measurePillW("✦ Index", pillSc, 8);
        boolean isHome = (this.currentMode == CodexMode.MAIN_INDEX && this.activeOverlay == OverlayMode.NONE);
        drawInteractivePill(g, curX, 4, idxW, 18, isHome ? 0xFF182C4A : 0xFF10192E, isHome ? 0xFF00E5FF : 0xFF283A5E,
                "✦ Index", pillSc, mouseX, mouseY, this::navigateToMainIndex);
        curX += idxW + 3;

        boolean canBack = this.historyCursor > 0;
        drawInteractivePill(g, curX, 4, 15, 18, 0xFF0F172A, canBack ? 0xFF38BDF8 : 0xFF1E293B,
                canBack ? "§f<" : "§8<", pillSc, mouseX, mouseY, () -> {
                    if (canBack) stepHistory(-1);
                });
        curX += 17;

        boolean canFwd = this.historyCursor >= 0 && this.historyCursor < this.history.size() - 1;
        drawInteractivePill(g, curX, 4, 15, 18, 0xFF0F172A, canFwd ? 0xFF38BDF8 : 0xFF1E293B,
                canFwd ? "§f>" : "§8>", pillSc, mouseX, mouseY, () -> {
                    if (canFwd) stepHistory(1);
                });
        curX += 19;

        // Breadcrumb Auto-Fit
        int bcMaxW = (this.searchBox != null ? this.searchBox.getX() : this.width - 210) - curX - 6;
        if (bcMaxW > 32) {
            drawAutoFitString(g, buildBreadcrumbText(), curX, 9, bcMaxW, 0.82F, 0xFF94A3B8, false);
        }

        // Right Quick Buttons measured dynamically right-to-left so zero letters clip!
        int rightCursor = this.width - 5;
        int closeW = 18;
        rightCursor -= closeW;
        drawInteractivePill(g, rightCursor, 4, closeW, 18, 0xFF7F1D1D, 0xFFF87171, "§f✕", pillSc, mouseX, mouseY, this::onClose);

        int toolsW = measurePillW("⚙ Tools", pillSc, 8);
        rightCursor -= (toolsW + 3);
        boolean toolsActive = (this.activeOverlay == OverlayMode.TOOLS);
        drawInteractivePill(g, rightCursor, 4, toolsW, 18, toolsActive ? 0xFF12353D : 0xFF0D2026, 0xFF2DD4BF,
                "§b⚙ Tools", pillSc, mouseX, mouseY, () -> {
                    this.searchBox.setValue("");
                    this.activeOverlay = (this.activeOverlay == OverlayMode.TOOLS) ? OverlayMode.NONE : OverlayMode.TOOLS;
                });

        int savedW = measurePillW("★ Saved", pillSc, 8);
        rightCursor -= (savedW + 3);
        boolean bmActive = (this.activeOverlay == OverlayMode.BOOKMARKS);
        drawInteractivePill(g, rightCursor, 4, savedW, 18, bmActive ? 0xFF2E1A47 : 0xFF17122B, 0xFFC084FC,
                "§d★ Saved", pillSc, mouseX, mouseY, () -> {
                    this.searchBox.setValue("");
                    this.activeOverlay = (this.activeOverlay == OverlayMode.BOOKMARKS) ? OverlayMode.NONE : OverlayMode.BOOKMARKS;
                });

        int loreW = measurePillW("📖 Lore", pillSc, 8);
        rightCursor -= (loreW + 3);
        boolean loreActive = (this.currentMode != CodexMode.MAIN_INDEX && CodexWikiMetadata.CAT_LORE.equals(this.selectedCategory));
        drawInteractivePill(g, rightCursor, 4, loreW, 18, loreActive ? 0xFF3B2810 : 0xFF1F160B, 0xFFF59E0B,
                "§6📖 Lore", pillSc, mouseX, mouseY, () -> navigateToConstellation(CodexWikiMetadata.CAT_LORE, 0, 0));
    }

    private String buildBreadcrumbText() {
        return switch (this.currentMode) {
            case MAIN_INDEX -> "§bEntropic Codex §8› §7Main Index";
            case CHAPTER_CONSTELLATION -> "§7Index §8› §b" + this.selectedCategory;
            case WIKI_READER -> {
                String artTitle = this.selectedArticle != null
                        ? CodexWikiMetadata.getDisplayTitle(this.selectedArticle, CodexPlayerData.CLIENT_DATA)
                        : "";
                yield "§7" + CAT_DISPLAY_LABEL(this.selectedCategory) + " §8› §f" + artTitle;
            }
        };
    }

    // =========================================================================
    // STAGE 1: MAIN INDEX — OPTION 1 (Orbital Ring + Top Lore Ribbon)
    // =========================================================================

    private void renderMainIndexOption1(GuiGraphics g, int mouseX, int mouseY, float timeSec) {
        CodexPlayerData data = CodexPlayerData.CLIENT_DATA;

        int totalLore = CodexWikiMetadata.getTotalLoreEntryCount();
        int readLore = data.getTotalArchivedLoreCount();
        int discVols = data.getDiscoveredVolumeCount();

        String ribbonText = "📖 LORE ARCHIVES  •  " + readLore + " / " + totalLore + " Chapters Read";
        float ribScale = this.width < 480 ? 0.80F : 0.90F;
        int ribbonW = Math.min(this.width - 28, Math.max(190, Mth.ceil(this.font.width(ribbonText) * ribScale) + 28));
        int ribbonH = this.height < 260 ? 20 : 23;
        int ribbonX = (this.width - ribbonW) / 2;
        int ribbonY = TOP_BAR_H + 5;

        boolean loreHov = isInside(mouseX, mouseY, ribbonX, ribbonY, ribbonW, ribbonH) && isOverlayClear();
        g.fill(ribbonX, ribbonY, ribbonX + ribbonW, ribbonY + ribbonH, loreHov ? 0xF233230E : 0xEB1D150A);
        drawHollowRect(g, ribbonX, ribbonY, ribbonW, ribbonH, loreHov ? 0xFFFDE047 : 0xFFF59E0B);

        drawAutoFitCenteredString(g, ribbonText, ribbonX + ribbonW * 0.5f, ribbonY + (ribbonH - 8 * ribScale) * 0.5f,
                ribbonW - 14, ribScale, 0xFFFCD34D, true);

        frameHitboxes.add(new ClickHitbox(ribbonX, ribbonY, ribbonW, ribbonH,
                () -> navigateToConstellation(CodexWikiMetadata.CAT_LORE, 0, 0)));

        if (loreHov) {
            this.activeHoverCard = new HoverCardInfo(
                    CodexWikiMetadata.getJournalVolumeIcon(1),
                    "Lore Archives (Volumes I – XIII)",
                    "Read physical Scholar's Journals found in the world to archive their chapters here.",
                    "§6" + discVols + " / 13 Volumes Found  •  " + readLore + " / " + totalLore + " Stars Lit",
                    0xFFF59E0B,
                    false
            );
        }

        int availTop = ribbonY + ribbonH + 8;
        int availH = this.height - availTop - 16;
        int cx = this.width / 2;
        int cy = availTop + availH / 2 - 2;

        float rx = Mth.clamp(this.width * 0.27f, 88f, 182f);
        float ry = Mth.clamp(availH * 0.35f, 48f, 114f);
        int centerMedR = this.height < 265 ? 16 : 19;
        int ringMedR = this.height < 265 ? 13 : 16;

        drawSegmentedEllipse(g, cx, cy, rx, ry, 64, 0x4400D9FF);

        List<String> ringCats = CodexWikiMetadata.RING_CATEGORIES;
        int[][] ringCoords = new int[ringCats.size()][2];
        for (int i = 0; i < ringCats.size(); i++) {
            double angle = -Math.PI / 2.0 + (i * (Math.PI * 2.0 / ringCats.size()));
            int nx = cx + (int) Math.round(Math.cos(angle) * rx);
            int ny = cy + (int) Math.round(Math.sin(angle) * ry);
            ringCoords[i][0] = nx;
            ringCoords[i][1] = ny;

            int catCol = CodexWikiMetadata.getCategoryColor(ringCats.get(i));
            drawSmoothLine(g, cx, cy, nx, ny, (0x38 << 24) | (catCol & 0x00FFFFFF), false);
        }

        String startCat = CodexWikiMetadata.CAT_GETTING_STARTED;
        int startCol = CodexWikiMetadata.getCategoryColor(startCat);
        int startLit = CodexWikiMetadata.countShiningStars(startCat, data);
        int startTotal = CodexWikiMetadata.getArticlesForCategory(startCat).size();
        boolean centerHov = Math.hypot(mouseX - cx, mouseY - cy) <= centerMedR + 4 && isOverlayClear();

        drawHubMedallion(g, cx, cy, centerMedR, startCol, new ItemStack(Items.COMPASS),
                "Getting Started", startLit + "/" + startTotal, centerHov, timeSec);

        frameHitboxes.add(new ClickHitbox(cx - centerMedR - 4, cy - centerMedR - 4, (centerMedR + 4) * 2, (centerMedR + 4) * 2,
                () -> navigateToConstellation(startCat, 0, 0)));

        if (centerHov) {
            this.activeHoverCard = new HoverCardInfo(
                    new ItemStack(Items.COMPASS),
                    "Getting Started",
                    CodexWikiMetadata.getCategoryShortDescription(startCat),
                    "§a✦ " + startLit + " / " + startTotal + " Stars Shining  •  Click to open Constellation",
                    startCol,
                    false
            );
        }

        for (int i = 0; i < ringCats.size(); i++) {
            String cat = ringCats.get(i);
            int nx = ringCoords[i][0];
            int ny = ringCoords[i][1];
            int col = CodexWikiMetadata.getCategoryColor(cat);
            WikiArticle hubArt = CodexWikiMetadata.getArticle(CodexWikiMetadata.getCategoryHubId(cat));
            ItemStack icon = hubArt != null ? hubArt.icon() : new ItemStack(Items.NETHER_STAR);

            int lit = CodexWikiMetadata.countShiningStars(cat, data);
            int total = CodexWikiMetadata.getArticlesForCategory(cat).size();
            boolean hov = Math.hypot(mouseX - nx, mouseY - ny) <= ringMedR + 4 && isOverlayClear();

            drawHubMedallion(g, nx, ny, ringMedR, col, icon, CAT_DISPLAY_LABEL(cat), lit + "/" + total, hov, timeSec + i * 0.7f);

            frameHitboxes.add(new ClickHitbox(nx - ringMedR - 4, ny - ringMedR - 4, (ringMedR + 4) * 2, (ringMedR + 4) * 2,
                    () -> navigateToConstellation(cat, 0, 0)));

            if (hov) {
                this.activeHoverCard = new HoverCardInfo(
                        icon,
                        cat,
                        CodexWikiMetadata.getCategoryShortDescription(cat),
                        "✦ " + lit + " / " + total + " Stars Shining  •  Click to open Constellation",
                        col,
                        false
                );
            }
        }
    }

    private static String CAT_DISPLAY_LABEL(String cat) {
        if (CodexWikiMetadata.CAT_ENVIRONMENT.equals(cat)) return "Environment";
        return cat.charAt(0) + cat.substring(1).toLowerCase(Locale.ROOT);
    }

    private void drawHubMedallion(GuiGraphics g, int x, int y, int radius, int color, ItemStack icon,
                                  String label, String countStr, boolean hovered, float timeSec) {
        int rgb = color & 0x00FFFFFF;
        float pulse = 1.0f + 0.07f * Mth.sin(timeSec * 3.2f);
        int r = Math.round((hovered ? radius + 2 : radius) * pulse);

        g.fill(x - r - 3, y - r - 3, x + r + 3, y + r + 3, ((hovered ? 0x44 : 0x22) << 24) | rgb);
        g.fill(x - r - 1, y - r - 1, x + r + 1, y + r + 1, (0xAA << 24) | rgb);
        g.fill(x - r + 1, y - r + 1, x + r - 1, y + r - 1, 0xF2080C1C);
        drawHollowRect(g, x - r, y - r, r * 2, r * 2, (0xFF << 24) | rgb);

        g.fill(x - r - 2, y, x + r + 2, y + 1, (0x88 << 24) | rgb);
        g.fill(x, y - r - 2, x + 1, y + r + 2, (0x88 << 24) | rgb);

        g.renderItem(icon, x - 8, y - 8);

        float lblSc = this.height < 265 ? 0.76F : 0.88F;
        int lw = Mth.ceil(this.font.width(label) * lblSc);
        int labelY = Math.min(this.height - 16, y + r + 3);
        g.fill(x - lw / 2 - 3, labelY - 1, x + lw / 2 + 3, labelY + Mth.ceil(9 * lblSc), 0xDC050814);
        ArcaneScribingGlyphRenderer.drawScaledCenteredString(g, this.font, label, x, labelY, lblSc,
                hovered ? (0xFF000000 | rgb) : 0xFFF1F5F9, true);

        if (countStr != null && !countStr.isEmpty() && labelY + 14 <= this.height) {
            ArcaneScribingGlyphRenderer.drawScaledCenteredString(g, this.font, countStr, x,
                    labelY + Mth.ceil(9 * lblSc) + 1, 0.72F, 0xFF94A3B8, false);
        }
    }

    // =========================================================================
    // STAGE 2: CHAPTER CONSTELLATIONS — OPTION 5 (Planar Concentric Rings)
    // =========================================================================

    private void renderConstellationOption5(GuiGraphics g, int mouseX, int mouseY, float timeSec) {
        CodexPlayerData data = CodexPlayerData.CLIENT_DATA;
        List<ConstellationSubGroup> groups = CodexWikiMetadata.buildConstellationGroups(this.selectedCategory);
        if (groups.isEmpty()) return;

        this.selectedSubGroupIndex = Mth.clamp(this.selectedSubGroupIndex, 0, groups.size() - 1);
        ConstellationSubGroup activeGroup = groups.get(this.selectedSubGroupIndex);
        List<ConstellationChartPage> pages = activeGroup.pages();
        this.selectedChartPageIndex = Mth.clamp(this.selectedChartPageIndex, 0, pages.size() - 1);
        ConstellationChartPage chartPage = pages.get(this.selectedChartPageIndex);

        float subSc = this.width < 520 ? 0.75F : 0.85F;
        int barY = TOP_BAR_H + 4;
        int wikiBtnW = measurePillW("☰ Wiki Reader", subSc, 10);
        int wikiBtnX = this.width - wikiBtnW - 8;

        drawInteractivePill(g, wikiBtnX, barY, wikiBtnW, 17, 0xFF132238, 0xFF38BDF8,
                "§b☰ Wiki Reader", subSc, mouseX, mouseY, () -> {
                    WikiArticle target = chartPage.stars().isEmpty()
                            ? CodexWikiMetadata.getArticle(CodexWikiMetadata.getCategoryHubId(this.selectedCategory))
                            : chartPage.stars().get(0).article();
                    if (target != null && CodexWikiMetadata.canReadArticle(target, data)) {
                        navigateToWikiArticle(target);
                    } else {
                        this.selectedArticle = target;
                        this.currentMode = CodexMode.WIKI_READER;
                        syncArticleWidgets();
                        pushHistoryState();
                        playPageTurnSound();
                    }
                });

        int pagerReserved = (pages.size() > 1) ? 88 : 0;
        int tabsAvailW = wikiBtnX - pagerReserved - 12;
        renderConstellationSubTabs(g, groups, 8, barY, tabsAvailW, subSc, mouseX, mouseY, data);

        if (pages.size() > 1) {
            int pagerX = wikiBtnX - 84;
            String pLbl = "Chart " + (this.selectedChartPageIndex + 1) + "/" + pages.size();
            drawInteractivePill(g, pagerX, barY, 14, 17, 0xFF10182C, 0xFF475569, "<", subSc, mouseX, mouseY, () -> {
                this.selectedChartPageIndex = (this.selectedChartPageIndex - 1 + pages.size()) % pages.size();
                playPageTurnSound();
            });
            drawAutoFitCenteredString(g, pLbl, pagerX + 40, barY + 5, 48, 0.76F, 0xFFE2E8F0, false);
            drawInteractivePill(g, pagerX + 66, barY, 14, 17, 0xFF10182C, 0xFF475569, ">", subSc, mouseX, mouseY, () -> {
                this.selectedChartPageIndex = (this.selectedChartPageIndex + 1) % pages.size();
                playPageTurnSound();
            });
        }

        int skyX = 8;
        int skyY = barY + 21;
        int skyW = this.width - 16;
        int skyH = this.height - skyY - 6;

        int accent = activeGroup.accentColor();
        g.fill(skyX, skyY, skyX + skyW, skyY + skyH, 0x66060A18);
        drawHollowRect(g, skyX, skyY, skyW, skyH, (0x66 << 24) | (accent & 0x00FFFFFF));

        int cx = skyX + skyW / 2;
        int cy = skyY + (skyH - 10) / 2;
        float maxRx = Math.max(58f, skyW * 0.42f);
        float maxRy = Math.max(38f, (skyH - 18) * 0.42f);

        float[] ringRadii = {0.36f, 0.66f, 0.94f};
        String[] ringLabels = {"I • Core", "II • Mid", "III • Mastery"};
        for (int rIdx = 0; rIdx < ringRadii.length; rIdx++) {
            float rScale = ringRadii[rIdx];
            drawSegmentedEllipse(g, cx, cy, maxRx * rScale, maxRy * rScale, 52, 0x2494A3B8);
            if (skyH >= 150) {
                ArcaneScribingGlyphRenderer.drawScaledString(g, this.font, "§8" + ringLabels[rIdx],
                        cx + 4, cy - maxRy * rScale + 2, 0.70F, 0x5594A3B8, false);
            }
        }

        List<StarPlacement> placements = chartPage.stars();
        int[][] screenCoords = new int[placements.size()][2];
        for (int i = 0; i < placements.size(); i++) {
            StarPlacement sp = placements.get(i);
            screenCoords[i][0] = cx + Math.round(sp.normX() * maxRx);
            screenCoords[i][1] = cy + Math.round(sp.normY() * maxRy);
        }

        // Draw planar non-overlapping constellation segments
        for (int i = 0; i < placements.size(); i++) {
            StarPlacement sp = placements.get(i);
            if (sp.connectToId() == null) continue;

            int parentIdx = -1;
            for (int j = 0; j < placements.size(); j++) {
                if (placements.get(j).article().id().equals(sp.connectToId())) {
                    parentIdx = j;
                    break;
                }
            }
            if (parentIdx < 0) continue;

            int x1 = screenCoords[parentIdx][0];
            int y1 = screenCoords[parentIdx][1];
            int x2 = screenCoords[i][0];
            int y2 = screenCoords[i][1];

            StarState sChild = CodexWikiMetadata.getStarState(sp.article(), data);
            StarState sParent = CodexWikiMetadata.getStarState(placements.get(parentIdx).article(), data);
            boolean litBranch = (sChild == StarState.SHINING && sParent == StarState.SHINING);

            int branchRgb = sp.article().branchColor() & 0x00FFFFFF;
            int lineCol = litBranch ? ((0xCC << 24) | branchRgb) : 0x44475569;
            drawSmoothLine(g, x1, y1, x2, y2, lineCol, !litBranch);

            if (litBranch) {
                float prog = (timeSec * 0.55f + i * 0.21f) % 1.0f;
                int bx = Math.round(Mth.lerp(prog, x1, x2));
                int by = Math.round(Mth.lerp(prog, y1, y2));
                g.fill(bx - 2, by - 2, bx + 3, by + 3, (0x88 << 24) | branchRgb);
                g.fill(bx - 1, by - 1, bx + 2, by + 2, 0xFFFFFFFF);
            }
        }

        // Render Twinkling Stars
        for (int i = 0; i < placements.size(); i++) {
            StarPlacement sp = placements.get(i);
            WikiArticle art = sp.article();
            int sx = screenCoords[i][0];
            int sy = screenCoords[i][1];

            StarState state = CodexWikiMetadata.getStarState(art, data);
            boolean isCenter = (sp.ringIndex() == 0);
            int hitR = isCenter ? 12 : 9;
            boolean hov = Math.hypot(mouseX - sx, mouseY - sy) <= hitR && isOverlayClear();

            drawConstellationStar(g, sx, sy, isCenter, art.branchColor(), state, hov, timeSec + i * 0.63f);

            if (isCenter || hov) {
                String lbl = CodexWikiMetadata.getDisplayTitle(art, data);
                float tagSc = 0.78F;
                int lw = Mth.ceil(this.font.width(lbl) * tagSc);
                int lx = Mth.clamp(sx + 8, skyX + 4, Math.max(skyX + 4, skyX + skyW - lw - 6));
                int ly = Mth.clamp(sy - 4, skyY + 3, skyY + skyH - 18);
                g.fill(lx - 2, ly - 1, lx + lw + 2, ly + 8, 0xDC050814);
                ArcaneScribingGlyphRenderer.drawScaledString(g, this.font, lbl, lx, ly, tagSc,
                        state == StarState.MYSTERY ? 0xFF94A3B8 : 0xFFF8FAFC, false);
            }

            if (CodexWikiMetadata.canReadArticle(art, data)) {
                frameHitboxes.add(new ClickHitbox(sx - hitR, sy - hitR, hitR * 2, hitR * 2,
                        () -> navigateToWikiArticle(art)));
            }

            if (hov) {
                this.activeHoverCard = buildStarHoverCard(art, state);
            }
        }

        String hint = CodexWikiMetadata.CAT_LORE.equals(this.selectedCategory)
                ? "§8✦ Shining = Archived Chapter   •   ? = Read physical Scholar's Journal in-world to unlock"
                : "§8✦ Shining = Read in order   •   ✧ Dim = Click anytime to read   •   ? = Spot creature in-world";
        drawAutoFitString(g, hint, skyX + 6, skyY + skyH - 10, skyW - 12, 0.76F, 0xFF64748B, false);
    }

    private void renderConstellationSubTabs(GuiGraphics g, List<ConstellationSubGroup> groups,
                                            int startX, int y, int availW, float tabSc, int mouseX, int mouseY,
                                            CodexPlayerData data) {
        if (groups.size() <= 1) {
            ConstellationSubGroup only = groups.get(0);
            String title = "✦ " + this.selectedCategory + " Constellation";
            int w = Math.min(availW, measurePillW(title, tabSc, 12));
            drawInteractivePill(g, startX, y, w, 17, 0xFF18243E, only.accentColor(), title, tabSc, mouseX, mouseY, () -> {});
            return;
        }

        int curX = startX;
        boolean needScrollBtns = false;
        int totalNeededW = 0;
        for (int i = 0; i < groups.size(); i++) {
            totalNeededW += measurePillW(formatSubGroupTabLabel(groups.get(i), i, data), tabSc, 10) + 3;
        }
        if (totalNeededW > availW) {
            needScrollBtns = true;
        }

        if (needScrollBtns) {
            drawInteractivePill(g, curX, y, 13, 17, 0xFF0F172A, 0xFF475569, "◀", tabSc, mouseX, mouseY, () -> {
                this.constellationTabScrollOffset = Math.max(0, this.constellationTabScrollOffset - 1);
            });
            curX += 16;
        }

        int endLimit = startX + availW - (needScrollBtns ? 16 : 0);
        this.constellationTabScrollOffset = Mth.clamp(this.constellationTabScrollOffset, 0, Math.max(0, groups.size() - 1));

        for (int i = this.constellationTabScrollOffset; i < groups.size(); i++) {
            ConstellationSubGroup grp = groups.get(i);
            String lbl = formatSubGroupTabLabel(grp, i, data);
            int tw = measurePillW(lbl, tabSc, 10);
            if (curX + tw > endLimit && i > this.constellationTabScrollOffset) {
                break;
            }
            if (curX + tw > endLimit) {
                tw = Math.max(36, endLimit - curX);
            }
            final int idx = i;
            boolean sel = (i == this.selectedSubGroupIndex);
            drawInteractivePill(g, curX, y, tw, 17,
                    sel ? 0xFF1E2944 : 0xFF0D1326,
                    sel ? grp.accentColor() : 0xFF26334D,
                    lbl, tabSc, mouseX, mouseY, () -> {
                        this.selectedSubGroupIndex = idx;
                        this.selectedChartPageIndex = 0;
                        playPageTurnSound();
                    });
            curX += tw + 3;
        }

        if (needScrollBtns) {
            drawInteractivePill(g, endLimit + 2, y, 13, 17, 0xFF0F172A, 0xFF475569, "▶", tabSc, mouseX, mouseY, () -> {
                this.constellationTabScrollOffset = Math.min(groups.size() - 1, this.constellationTabScrollOffset + 1);
            });
        }
    }

    private String formatSubGroupTabLabel(ConstellationSubGroup grp, int idx, CodexPlayerData data) {
        if (CodexWikiMetadata.CAT_LORE.equals(this.selectedCategory)) {
            int volNum = idx + 1;
            int read = data.getArchivedLoreCountForVolume(volNum);
            int tot = CelestialJournalData.getVolume(volNum).entries().size();
            return grp.tabTitle() + " §7(" + read + "/" + tot + ")";
        }
        return grp.tabTitle();
    }

    private void drawConstellationStar(GuiGraphics g, int x, int y, boolean isCenter, int branchColor,
                                       StarState state, boolean hovered, float timeSec) {
        int rgb = branchColor & 0x00FFFFFF;
        int baseR = isCenter ? 5 : 3;
        if (hovered) baseR += 2;

        if (state == StarState.SHINING) {
            float twinkle = 1.0f + 0.30f * Mth.sin(timeSec * 4.2f);
            int glowR = Math.round((baseR + 4) * twinkle);
            int flareLen = Math.round((baseR + 5) * twinkle);

            g.fill(x - glowR, y - glowR, x + glowR + 1, y + glowR + 1, (0x36 << 24) | rgb);
            g.fill(x - baseR - 1, y - baseR - 1, x + baseR + 2, y + baseR + 2, (0xAA << 24) | rgb);
            g.fill(x - flareLen, y, x + flareLen + 1, y + 1, 0xDDFFFFFF);
            g.fill(x, y - flareLen, x + 1, y + flareLen + 1, 0xDDFFFFFF);
            g.fill(x - baseR + 1, y - baseR + 1, x + baseR, y + baseR, 0xFFFFFFFF);
        } else if (state == StarState.PARTIAL) {
            g.fill(x - baseR - 2, y - baseR - 2, x + baseR + 3, y + baseR + 3, 0x44F59E0B);
            g.fill(x - baseR, y - baseR, x + baseR + 1, y + baseR + 1, 0xFFFBBF24);
        } else if (state == StarState.DIM) {
            int dimCol = hovered ? ((0xEE << 24) | rgb) : 0xFF64748B;
            g.fill(x - baseR - 1, y - baseR - 1, x + baseR + 2, y + baseR + 2, (0x33 << 24) | rgb);
            g.fill(x - baseR, y - baseR, x + baseR + 1, y + baseR + 1, dimCol);
        } else {
            g.fill(x - baseR - 1, y - baseR - 1, x + baseR + 2, y + baseR + 2, 0xAA1E293B);
            drawHollowRect(g, x - baseR - 1, y - baseR - 1, baseR * 2 + 3, baseR * 2 + 3, 0xFF475569);
            ArcaneScribingGlyphRenderer.drawScaledCenteredString(g, this.font, "?", x + 0.5f, y - 3.0f, 0.80F, 0xFF94A3B8, false);
        }
    }

    private HoverCardInfo buildStarHoverCard(WikiArticle art, StarState state) {
        if (state == StarState.MYSTERY) {
            String hint = art.isLoreEntry()
                    ? "§6🔒 Unread Chapter — Open Scholar's Journal Vol. " + CelestialJournalData.getVolume(art.loreVolume()).roman() + " in-game to archive!"
                    : "§c🔒 Uncharted Creature — Spot this creature in the world to unlock!";
            return new HoverCardInfo(
                    new ItemStack(Items.BOOK),
                    "???",
                    art.isLoreEntry() ? "Faded astral pages awaiting discovery." : "Unknown living creature.",
                    hint,
                    0xFF64748B,
                    true
            );
        }

        if (state == StarState.PARTIAL) {
            return new HoverCardInfo(
                    art.icon(),
                    art.title(),
                    art.summary(),
                    "§e👁 Spotted (Partial) — Click to read overview; defeat/tame for full entry",
                    0xFFF59E0B,
                    false
            );
        }

        if (state == StarState.DIM) {
            String parentTitle = "previous star";
            if (art.prerequisiteId() != null) {
                WikiArticle p = CodexWikiMetadata.getArticle(art.prerequisiteId());
                if (p != null) parentTitle = p.title();
            }
            return new HoverCardInfo(
                    art.icon(),
                    art.title(),
                    art.summary(),
                    "§b✧ Open Wiki (Click to read) §8• §7Read '" + parentTitle + "' first to ignite star",
                    art.branchColor(),
                    false
            );
        }

        return new HoverCardInfo(
                art.icon(),
                art.title(),
                art.summary(),
                "§a✦ Shining Star  •  Click to open in Two-Page Wiki Tome",
                art.branchColor(),
                false
        );
    }

    // =========================================================================
    // STAGE 3: MODERN WIKI READER — OPTION 4 (Collapsible Sidebar + Two-Page Tome)
    // =========================================================================

    private void renderWikiReaderOption4(GuiGraphics g, int mouseX, int mouseY, float timeSec) {
        CodexPlayerData data = CodexPlayerData.CLIENT_DATA;

        int outerPad = 5;
        int bodyY = TOP_BAR_H + 4;
        int bodyH = this.height - bodyY - 5;

        if (this.wikiSidebarCollapsed) {
            // Slim 16px expand strip on far left so Two-Page Tome gets ~95% of screen width!
            drawInteractivePill(g, outerPad, bodyY, 16, 44, 0xFF10192E, 0xFF38BDF8,
                    "▶", 0.85F, mouseX, mouseY, () -> this.wikiSidebarCollapsed = false);
            drawInteractivePill(g, outerPad, bodyY + 48, 16, 44, 0xFF1A1433, 0xFFC084FC,
                    "✦", 0.85F, mouseX, mouseY,
                    () -> navigateToConstellation(this.selectedCategory, this.selectedSubGroupIndex, this.selectedChartPageIndex));

            int tomeX = outerPad + 20;
            int tomeW = this.width - tomeX - outerPad;
            renderTwoPageArcaneTome(g, tomeX, bodyY, tomeW, bodyH, mouseX, mouseY, data);
        } else {
            int sideW = Mth.clamp((int) (this.width * 0.23f), 116, 176);
            int sideX = outerPad;
            renderWikiLeftSidebar(g, sideX, bodyY, sideW, bodyH, mouseX, mouseY, data);

            int tomeX = sideX + sideW + 5;
            int tomeW = this.width - tomeX - outerPad;
            renderTwoPageArcaneTome(g, tomeX, bodyY, tomeW, bodyH, mouseX, mouseY, data);
        }
    }

    private void renderWikiLeftSidebar(GuiGraphics g, int x, int y, int w, int h,
                                       int mouseX, int mouseY, CodexPlayerData data) {
        g.fill(x, y, x + w, y + h, 0xF2080B18);
        drawHollowRect(g, x, y, w, h, 0xFF1E293B);

        int catCol = CodexWikiMetadata.getCategoryColor(this.selectedCategory);
        drawInteractivePill(g, x + 3, y + 3, w - 21, 16, 0xFF162038, catCol,
                "✦ Constellation", 0.76F, mouseX, mouseY,
                () -> navigateToConstellation(this.selectedCategory, this.selectedSubGroupIndex, this.selectedChartPageIndex));

        // Collapse Sidebar Button [◀]
        drawInteractivePill(g, x + w - 16, y + 3, 13, 16, 0xFF10192E, 0xFF475569,
                "◀", 0.76F, mouseX, mouseY, () -> this.wikiSidebarCollapsed = true);

        // Chapter Cycle Header (< MAGIC >)
        List<String> allCats = CodexWikiMetadata.ALL_WIKI_CATEGORIES;
        int catIdx = Math.max(0, allCats.indexOf(this.selectedCategory));
        int hdrY = y + 21;

        drawInteractivePill(g, x + 3, hdrY, 13, 14, 0xFF0F172A, 0xFF334155, "◀", 0.75F, mouseX, mouseY, () -> {
            String prevCat = allCats.get((catIdx - 1 + allCats.size()) % allCats.size());
            switchSidebarCategory(prevCat, data);
        });
        drawInteractivePill(g, x + w - 16, hdrY, 13, 14, 0xFF0F172A, 0xFF334155, "▶", 0.75F, mouseX, mouseY, () -> {
            String nextCat = allCats.get((catIdx + 1) % allCats.size());
            switchSidebarCategory(nextCat, data);
        });

        String catShort = CAT_DISPLAY_LABEL(this.selectedCategory).toUpperCase(Locale.ROOT);
        drawAutoFitCenteredString(g, catShort, x + w * 0.5f, hdrY + 3.5f, w - 36, 0.78F, catCol, false);

        g.fill(x + 3, y + 37, x + w - 3, y + 38, 0xFF1E293B);

        int listY = y + 40;
        int listH = h - 43;
        Map<String, List<WikiArticle>> folderMap = CodexWikiMetadata.getSubFolderTree(this.selectedCategory);

        int totalTreeH = 4;
        for (Map.Entry<String, List<WikiArticle>> entry : folderMap.entrySet()) {
            totalTreeH += 15;
            if (!this.collapsedFolders.contains(folderKey(this.selectedCategory, entry.getKey()))) {
                totalTreeH += entry.getValue().size() * 14;
            }
        }
        this.maxSidebarScroll = Math.max(0, totalTreeH - listH);
        this.sidebarScrollOffset = Mth.clamp(this.sidebarScrollOffset, 0, this.maxSidebarScroll);

        g.enableScissor(x + 1, listY, x + w - 1, listY + listH);
        int drawY = listY + 2 - (int) this.sidebarScrollOffset;

        for (Map.Entry<String, List<WikiArticle>> entry : folderMap.entrySet()) {
            String folder = entry.getKey();
            List<WikiArticle> items = entry.getValue();
            String fKey = folderKey(this.selectedCategory, folder);
            boolean collapsed = this.collapsedFolders.contains(fKey);

            if (drawY + 14 >= listY && drawY <= listY + listH) {
                boolean fHov = isInside(mouseX, mouseY, x + 3, Math.max(listY, drawY), w - 7, 14)
                        && mouseY >= listY && mouseY < listY + listH && isOverlayClear();
                g.fill(x + 3, drawY, x + w - 4, drawY + 14, fHov ? 0xFF17223B : 0xFF0E1528);
                String arrow = collapsed ? "▶ " : "▼ ";
                String fLabel = arrow + folder + " (" + items.size() + ")";
                drawAutoFitString(g, fLabel, x + 5, drawY + 3.5f, w - 12, 0.78F, 0xFF93C5FD, false);

                final int capturedY = drawY;
                frameHitboxes.add(new ClickHitbox(x + 3, Math.max(listY, capturedY), w - 7, 14, () -> {
                    if (this.collapsedFolders.contains(fKey)) this.collapsedFolders.remove(fKey);
                    else this.collapsedFolders.add(fKey);
                }));
            }
            drawY += 15;

            if (!collapsed) {
                for (WikiArticle art : items) {
                    if (drawY + 13 >= listY && drawY <= listY + listH) {
                        boolean isSel = (this.selectedArticle != null && this.selectedArticle.id().equals(art.id()));
                        boolean iHov = isInside(mouseX, mouseY, x + 4, Math.max(listY, drawY), w - 9, 13)
                                && mouseY >= listY && mouseY < listY + listH && isOverlayClear();

                        if (isSel || iHov) {
                            g.fill(x + 4, drawY, x + w - 4, drawY + 13, isSel ? 0xFF1E3050 : 0xFF141E36);
                        }
                        if (isSel) {
                            g.fill(x + 4, drawY, x + 6, drawY + 13, 0xFF00E5FF);
                        }

                        StarState st = CodexWikiMetadata.getStarState(art, data);
                        boolean saved = data.isBookmarked(art.id());
                        String badge = saved ? "§6★ " : switch (st) {
                            case SHINING -> "§b✦ ";
                            case PARTIAL -> "§e👁 ";
                            case DIM -> "§7✧ ";
                            case MYSTERY -> "§8? ";
                        };
                        String title = CodexWikiMetadata.getDisplayTitle(art, data);
                        int txtCol = isSel ? 0xFF00E5FF : (st == StarState.MYSTERY ? 0xFF64748B : 0xFFE2E8F0);
                        drawAutoFitString(g, badge + title, x + 8, drawY + 3.0f, w - 14, 0.76F, txtCol, false);

                        if (iHov && this.font.width(badge + title) * 0.76f > w - 14) {
                            this.activeHoverCard = buildStarHoverCard(art, st);
                        }

                        if (CodexWikiMetadata.canReadArticle(art, data)) {
                            final int rowTop = Math.max(listY, drawY);
                            frameHitboxes.add(new ClickHitbox(x + 4, rowTop, w - 9, 13, () -> navigateToWikiArticle(art)));
                        }
                    }
                    drawY += 14;
                }
            }
        }
        g.disableScissor();

        if (this.maxSidebarScroll > 0) {
            drawVerticalScrollbar(g, x + w - 3, listY, listH, this.sidebarScrollOffset, this.maxSidebarScroll, 0xFF00D9FF);
        }
    }

    private void switchSidebarCategory(String newCat, CodexPlayerData data) {
        this.selectedCategory = newCat;
        this.sidebarScrollOffset = 0f;
        for (WikiArticle candidate : CodexWikiMetadata.getArticlesForCategory(newCat)) {
            if (CodexWikiMetadata.canReadArticle(candidate, data)) {
                navigateToWikiArticle(candidate);
                return;
            }
        }
        this.selectedArticle = CodexWikiMetadata.getArticlesForCategory(newCat).stream().findFirst().orElse(null);
        syncArticleWidgets();
        playPageTurnSound();
    }

    // ────────────────── Two-Page Arcane Tome Spread (Option 4) ──────────────────

    private void renderTwoPageArcaneTome(GuiGraphics g, int x, int y, int w, int h,
                                         int mouseX, int mouseY, CodexPlayerData data) {
        boolean isLore = (this.selectedArticle != null && this.selectedArticle.isLoreEntry());
        CelestialJournalData.JournalVolume loreVol = isLore
                ? CelestialJournalData.getVolume(this.selectedArticle.loreVolume())
                : null;

        int coverCol = loreVol != null ? (0xFF000000 | loreVol.guiCoverColor()) : 0xF60B132B;
        int trimCol = loreVol != null ? (0xFF000000 | loreVol.guiTrimColor()) : 0xFFD4AF37;
        int spineCol = loreVol != null ? (0xFF000000 | loreVol.guiAccentColor()) : 0xFF38BDF8;

        g.fill(x + 2, y + 2, x + w + 2, y + h + 2, 0x66000000);
        g.fill(x, y, x + w, y + h, coverCol);
        drawHollowRect(g, x, y, w, h, trimCol);
        drawHollowRect(g, x + 1, y + 1, w - 2, h - 2, (0x88 << 24) | (trimCol & 0x00FFFFFF));

        int pageMargin = 5;
        int spineX = x + w / 2;
        int lpX = x + pageMargin;
        int lpW = (w / 2) - pageMargin - 3;
        int rpX = spineX + 3;
        int rpW = (x + w - pageMargin) - rpX;
        int pY = y + pageMargin;
        int pH = h - pageMargin * 2;

        g.fill(lpX, pY, lpX + lpW, pY + pH, 0xFA0E152A);
        g.fill(rpX, pY, rpX + rpW, pY + pH, 0xFA0E152A);
        drawHollowRect(g, lpX, pY, lpW, pH, 0xFF1E2D4D);
        drawHollowRect(g, rpX, pY, rpW, pH, 0xFF1E2D4D);

        g.fill(spineX - 1, y + 3, spineX + 1, y + h - 3, spineCol);
        for (int sy = pY + 12; sy < pY + pH - 10; sy += 24) {
            g.fill(spineX - 3, sy, spineX + 3, sy + 2, trimCol);
        }
        g.fill(spineX - 2, y + h - 2, spineX + 2, y + h + 5, spineCol);

        if (this.selectedArticle == null || !CodexWikiMetadata.canReadArticle(this.selectedArticle, data)) {
            renderLockedTomePlaceholder(g, lpX, pY, lpW, pH);
            return;
        }

        renderTomeLeftPage(g, lpX + 5, pY + 5, lpW - 10, pH - 10, mouseX, mouseY, data, trimCol, spineCol);
        renderTomeRightPage(g, rpX + 5, pY + 5, rpW - 10, pH - 10, mouseX, mouseY, data, trimCol, spineCol);
    }

    private void renderLockedTomePlaceholder(GuiGraphics g, int lpX, int pY, int lpW, int pH) {
        String msg = (this.selectedArticle != null && this.selectedArticle.isLoreEntry())
                ? "Read physical Scholar's Journals in-game to archive chapters here!"
                : "Discover this entry in the world to unlock its pages.";
        drawWrappedScaledParagraph(g, "§7" + msg, lpX + 10, pY + pH / 2 - 14, lpW - 20, 0.85F, 0xFF94A3B8, pY, pY + pH);
    }

    private void renderTomeLeftPage(GuiGraphics g, int x, int y, int w, int h,
                                    int mouseX, int mouseY, CodexPlayerData data,
                                    int trimCol, int accentCol) {
        WikiArticle art = this.selectedArticle;
        if (art == null) return;

        float bodyScale = w < 165 ? 0.78F : (w < 215 ? 0.86F : 0.94F);
        float titleScale = w < 165 ? 0.84F : (w < 215 ? 0.92F : 1.0F);

        // 1. Multi-line Wrapped Article Header (NEVER truncates article title!)
        g.renderItem(art.icon(), x, y);

        boolean isSaved = data.isBookmarked(art.id());
        int saveBtnW = measurePillW(isSaved ? "★ Saved" : "☆ Save", 0.76F, 8);
        int saveBtnX = x + w - saveBtnW;
        drawInteractivePill(g, saveBtnX, y, saveBtnW, 14,
                isSaved ? 0xFF33240D : 0xFF121B33,
                isSaved ? 0xFFF59E0B : 0xFF334155,
                isSaved ? "§6★ Saved" : "§7☆ Save", 0.76F,
                mouseX, mouseY, this::toggleBookmarkForCurrent);

        int titleAvailW = Math.max(48, saveBtnX - (x + 19) - 3);
        int titleEndY = drawWrappedScaledParagraph(g, art.title(), x + 19, y + 1, titleAvailW, titleScale, 0xFF00E5FF, y, y + 36);

        int metaY = Math.max(y + 16, titleEndY + 1);
        StarState st = CodexWikiMetadata.getStarState(art, data);
        String subMeta = art.subFolder() + (st == StarState.SHINING ? "  §a✦ Lit" : (st == StarState.PARTIAL ? "  §e👁 Partial" : "  §7✧ Open"));
        drawAutoFitString(g, subMeta, x + 2, metaY, w - 4, 0.75F, 0xFF94A3B8, false);

        int divY = metaY + 9;
        g.fill(x, divY, x + w, divY + 1, 0xFF243456);

        // 2. Scrollable Article Content Viewport
        int viewY = divY + 3;
        int footerH = 14;
        int viewH = Math.max(30, (y + h) - viewY - footerH);

        g.enableScissor(x, viewY, x + w, viewY + viewH);
        int curY = viewY - (int) this.leftPageScrollOffset;

        if (art.isLoreEntry()) {
            curY = renderLoreJournalEntryBody(g, art, x, curY, w - 5, bodyScale, viewY, viewY + viewH, trimCol, accentCol);
        } else {
            curY = renderStandardArticleBody(g, art, st, x, curY, w - 5, bodyScale, viewY, viewY + viewH, mouseX, mouseY, data);
        }

        g.disableScissor();

        int contentTotalH = (curY + (int) this.leftPageScrollOffset) - viewY;
        this.maxLeftPageScroll = Math.max(0, contentTotalH - viewH + 6);
        this.leftPageScrollOffset = Mth.clamp(this.leftPageScrollOffset, 0, this.maxLeftPageScroll);

        if (this.maxLeftPageScroll > 0) {
            drawVerticalScrollbar(g, x + w - 2, viewY, viewH, this.leftPageScrollOffset, this.maxLeftPageScroll, accentCol);
        }

        renderLeftPageFooterNav(g, art, x, y + h - 13, w, mouseX, mouseY, data);
    }

    private int renderStandardArticleBody(GuiGraphics g, WikiArticle art, StarState starState,
                                          int x, int textY, int wrapW, float bodyScale, int clipTop, int clipBot,
                                          int mouseX, int mouseY, CodexPlayerData data) {
        if (art.id().startsWith("spell") && this.minecraft != null && this.minecraft.player != null) {
            var mode = SpellResearchManager.getActiveUnlockMode();
            String badge = "§d✦ Spell Research Mode: §f" + mode.getDisplayName();
            if (textY + 13 >= clipTop && textY <= clipBot) {
                g.fill(x, textY, x + wrapW, textY + 12, 0xFF1D1436);
                drawAutoFitString(g, badge, x + 4, textY + 2.5f, wrapW - 8, 0.76F, 0xFFE9D5FF, false);
            }
            textY += 15;
        }

        boolean redactLateSections = (art.isMobBestiaryEntry() && starState == StarState.PARTIAL);
        if (redactLateSections) {
            if (textY + 13 >= clipTop && textY <= clipBot) {
                g.fill(x, textY, x + wrapW, textY + 12, 0xFF2B1F0E);
                drawAutoFitString(g, "§e👁 Partial Entry — Defeat/tame for full notes", x + 4, textY + 2.5f, wrapW - 8, 0.76F, 0xFFFDE047, false);
            }
            textY += 15;
        }

        String fullText = CodexArticlesBridge.getExpandedContent(art);
        String[] paragraphs = fullText.split("\n");
        int sectionIdx = 0;

        for (String rawPara : paragraphs) {
            String trimmed = rawPara.trim();
            if (trimmed.isEmpty()) {
                textY += 4;
                continue;
            }

            if (trimmed.startsWith("## ") || trimmed.startsWith("### ") || trimmed.endsWith(":")) {
                sectionIdx++;
                textY += 3;
                String cleanHdr = trimmed.replaceFirst("^#+\\s*", "");
                if (cleanHdr.endsWith(":")) cleanHdr = cleanHdr.substring(0, cleanHdr.length() - 1);

                String iconPrefix = "§b§l✦ ";
                if (cleanHdr.startsWith("Origin") || cleanHdr.contains("Obtaining")) iconPrefix = "§6§l🗺 ";
                else if (cleanHdr.startsWith("Crafting") || cleanHdr.startsWith("Weaving")) iconPrefix = "§e§l🛠 ";
                else if (cleanHdr.startsWith("Special") || cleanHdr.contains("Properties")) iconPrefix = "§d§l✨ ";

                // Wrap section headers cleanly instead of truncating!
                textY = drawWrappedScaledParagraph(g, iconPrefix + cleanHdr, x, textY, wrapW, Math.min(1.0F, bodyScale + 0.05F), 0xFFFFFFFF, clipTop, clipBot);
                textY += 2;

                if (redactLateSections && sectionIdx >= 2) {
                    textY = drawWrappedScaledParagraph(g, "§8🔒 [Complete encounter in-world to reveal]", x + 3, textY, wrapW - 6, bodyScale * 0.92F, 0xFF64748B, clipTop, clipBot);
                    textY += 3;
                }
                continue;
            }

            if (redactLateSections && sectionIdx >= 2) {
                continue;
            }

            List<WikiArticle> inlineTargets = extractInlineWikiLinks(trimmed, data);
            String renderedPara = replaceWikiLinkBrackets(trimmed);

            textY = drawWrappedScaledParagraph(g, renderedPara, x, textY, wrapW, bodyScale, 0xFFE2E8F0, clipTop, clipBot);

            if (!inlineTargets.isEmpty()) {
                textY += 1;
                int chipX = x + 2;
                float chipSc = Math.min(0.80F, bodyScale);
                for (WikiArticle target : inlineTargets) {
                    String chipText = "§b↗ " + target.title();
                    int cw = Math.min(wrapW - 4, measurePillW(chipText, chipSc, 8));
                    if (chipX + cw > x + wrapW) {
                        chipX = x + 2;
                        textY += 13;
                    }
                    if (textY + 12 >= clipTop && textY <= clipBot) {
                        boolean hov = isInside(mouseX, mouseY, chipX, textY, cw, 12)
                                && mouseY >= clipTop && mouseY <= clipBot && isOverlayClear();
                        g.fill(chipX, textY, chipX + cw, textY + 12, hov ? 0xFF1E3A5F : 0xFF122238);
                        drawHollowRect(g, chipX, textY, cw, 12, 0xFF38BDF8);
                        drawAutoFitString(g, chipText, chipX + 4, textY + 2.5f, cw - 8, chipSc, 0xFF7DD3FC, false);

                        int hitTop = Math.max(clipTop, textY);
                        int hitBot = Math.min(clipBot, textY + 12);
                        if (hitBot > hitTop) {
                            leftPageLinkHitboxes.add(new ClickHitbox(chipX, hitTop, cw, hitBot - hitTop,
                                    () -> navigateToWikiArticle(target)));
                        }
                    }
                    chipX += cw + 4;
                }
                textY += 14;
            } else {
                textY += 3;
            }
        }

        return textY;
    }

    private int renderLoreJournalEntryBody(GuiGraphics g, WikiArticle art,
                                           int x, int textY, int wrapW, float bodyScale, int clipTop, int clipBot,
                                           int trimCol, int accentCol) {
        CelestialJournalData.JournalVolume vol = CelestialJournalData.getVolume(art.loreVolume());
        if (art.loreEntryIndex() < 0 || art.loreEntryIndex() >= vol.entries().size()) return textY;
        CelestialJournalData.JournalEntry entry = vol.entries().get(art.loreEntryIndex());

        int unscaledW = Math.max(45, Mth.floor(wrapW / bodyScale));
        int lineStep = Math.max(8, Math.round(10.5f * bodyScale));

        if (art.loreEntryIndex() == 0 && !vol.epigraph().isEmpty()) {
            for (String ep : vol.epigraph()) {
                boolean attr = ep.startsWith("—") || ep.startsWith("--");
                MutableComponent comp = CelestialJournalData.parseStyledMarkdown(ep, attr ? 0xFFFCD34D : 0xFFBAE6FD, !attr);
                for (FormattedCharSequence seq : this.font.split(comp, Math.max(40, unscaledW - 8))) {
                    if (textY + lineStep >= clipTop && textY <= clipBot) {
                        drawScaledSeq(g, seq, x + 3, textY, bodyScale, 0xFFBAE6FD);
                    }
                    textY += lineStep;
                }
            }
            if (textY + 5 >= clipTop && textY <= clipBot) {
                g.fill(x + 6, textY + 2, x + wrapW - 6, textY + 3, trimCol);
            }
            textY += 7;
        }

        if (entry.part() != null && !entry.part().isEmpty()) {
            textY = drawWrappedScaledParagraph(g, "§6§l" + entry.part().toUpperCase(Locale.ROOT), x, textY, wrapW, bodyScale, trimCol, clipTop, clipBot);
            textY += 2;
        }

        for (CelestialJournalData.EntryBlock block : entry.blocks()) {
            if (block.text() == null || block.text().isEmpty()) continue;
            String type = block.type();

            switch (type) {
                case "subheading" -> {
                    textY += 2;
                    MutableComponent sub = CelestialJournalData.parseStyledMarkdown("**" + block.text() + "**", 0xFFFCD34D, false);
                    for (FormattedCharSequence seq : this.font.split(sub, unscaledW)) {
                        if (textY + lineStep >= clipTop && textY <= clipBot) {
                            drawScaledSeq(g, seq, x, textY, bodyScale, 0xFFFCD34D);
                        }
                        textY += lineStep;
                    }
                    textY += 2;
                }
                case "equation" -> {
                    textY += 2;
                    var eqLines = this.font.split(Component.literal(block.text()), Math.max(40, unscaledW - 10));
                    int eqH = eqLines.size() * lineStep + 6;
                    if (textY + eqH >= clipTop && textY <= clipBot) {
                        g.fill(x + 2, textY, x + wrapW - 2, textY + eqH, 0xFF13203B);
                        drawHollowRect(g, x + 2, textY, wrapW - 4, eqH, accentCol);
                    }
                    textY += 3;
                    for (FormattedCharSequence seq : eqLines) {
                        if (textY + lineStep >= clipTop && textY <= clipBot) {
                            drawScaledSeq(g, seq, x + 5, textY, bodyScale, 0xFF7DD3FC);
                        }
                        textY += lineStep;
                    }
                    textY += 4;
                }
                case "quote" -> {
                    MutableComponent q = CelestialJournalData.parseStyledMarkdown(block.text(), 0xFFD8B4FE, true);
                    for (FormattedCharSequence seq : this.font.split(q, Math.max(40, unscaledW - 10))) {
                        if (textY + lineStep >= clipTop && textY <= clipBot) {
                            g.fill(x + 1, textY, x + 3, textY + lineStep - 1, accentCol);
                            drawScaledSeq(g, seq, x + 6, textY, bodyScale, 0xFFD8B4FE);
                        }
                        textY += lineStep;
                    }
                    textY += 3;
                }
                case "bullet" -> {
                    MutableComponent b = Component.literal("• ").withStyle(s -> s.withBold(true).withColor(0xFFFCD34D))
                            .append(CelestialJournalData.parseStyledMarkdown(block.text(), 0xFFE2E8F0, false));
                    for (FormattedCharSequence seq : this.font.split(b, Math.max(40, unscaledW - 6))) {
                        if (textY + lineStep >= clipTop && textY <= clipBot) {
                            drawScaledSeq(g, seq, x + 2, textY, bodyScale, 0xFFE2E8F0);
                        }
                        textY += lineStep;
                    }
                    textY += 2;
                }
                default -> {
                    MutableComponent p = CelestialJournalData.parseStyledMarkdown(block.text(), 0xFFE2E8F0, false);
                    for (FormattedCharSequence seq : this.font.split(p, unscaledW)) {
                        if (textY + lineStep >= clipTop && textY <= clipBot) {
                            drawScaledSeq(g, seq, x, textY, bodyScale, 0xFFE2E8F0);
                        }
                        textY += lineStep;
                    }
                    textY += 3;
                }
            }
        }
        return textY;
    }

    private void renderLeftPageFooterNav(GuiGraphics g, WikiArticle current, int x, int y, int w,
                                         int mouseX, int mouseY, CodexPlayerData data) {
        List<WikiArticle> readableInCat = new ArrayList<>();
        for (WikiArticle a : CodexWikiMetadata.getArticlesForCategory(this.selectedCategory)) {
            if (CodexWikiMetadata.canReadArticle(a, data)) {
                readableInCat.add(a);
            }
        }
        int idx = readableInCat.indexOf(current);
        if (idx < 0 || readableInCat.size() <= 1) return;

        if (idx > 0) {
            WikiArticle prev = readableInCat.get(idx - 1);
            drawInteractivePill(g, x, y, 44, 12, 0xFF10192E, 0xFF334155, "§b← Prev", 0.75F, mouseX, mouseY,
                    () -> navigateToWikiArticle(prev));
        }
        String posStr = (idx + 1) + " / " + readableInCat.size();
        drawAutoFitCenteredString(g, posStr, x + w * 0.5f, y + 2.5f, w - 96, 0.75F, 0xFF64748B, false);

        if (idx < readableInCat.size() - 1) {
            WikiArticle next = readableInCat.get(idx + 1);
            drawInteractivePill(g, x + w - 44, y, 44, 12, 0xFF10192E, 0xFF334155, "§bNext →", 0.75F, mouseX, mouseY,
                    () -> navigateToWikiArticle(next));
        }
    }

    // ────────────────── Right Tome Page (Recipes, Tools & Related Links) ──────────────────

    private void renderTomeRightPage(GuiGraphics g, int x, int y, int w, int h,
                                     int mouseX, int mouseY, CodexPlayerData data,
                                     int trimCol, int accentCol) {
        WikiArticle art = this.selectedArticle;
        if (art == null) return;

        this.lastBlueprintRenderX = -1;
        this.lastInlineFusionX = -1;

        float rightScale = w < 165 ? 0.78F : 0.86F;

        g.enableScissor(x, y, x + w, y + h);
        int curY = y - (int) this.rightPageScrollOffset;
        int innerW = Math.max(110, w - 4);

        // 1. Lore Volume Archive Card (dynamically sized with wrapped text so zero lines clip!)
        if (art.isLoreEntry()) {
            CelestialJournalData.JournalVolume vol = CelestialJournalData.getVolume(art.loreVolume());
            int archived = data.getArchivedLoreCountForVolume(art.loreVolume());
            int total = vol.entries().size();

            int titleLines = measureWrappedLineCount(vol.title(), innerW - 28, rightScale);
            int subLines = measureWrappedLineCount(vol.subtitle(), innerW - 10, rightScale * 0.90F);
            int cardH = 54 + titleLines * 9 + subLines * 8;

            g.fill(x, curY, x + innerW, curY + cardH, 0xEB10182E);
            drawHollowRect(g, x, curY, innerW, cardH, trimCol);
            g.renderItem(art.icon(), x + 5, curY + 5);
            drawAutoFitString(g, "§6✦ Volume " + vol.roman(), x + 24, curY + 5, innerW - 28, rightScale, trimCol, false);

            int ty = drawWrappedScaledParagraph(g, "§f" + vol.title(), x + 24, curY + 14, innerW - 28, rightScale, 0xFFFFFFFF, y, y + h);
            ty = Math.max(curY + 24, ty + 2);

            drawAutoFitString(g, "§7Author: §e" + vol.author(), x + 5, ty, innerW - 10, rightScale * 0.92F, 0xFFCBD5E1, false);
            ty += 10;
            drawAutoFitString(g, "§7Archived: §b" + archived + " / " + total + " Chapters", x + 5, ty, innerW - 10, rightScale * 0.92F, 0xFF94A3B8, false);
            ty += 10;

            int barW = innerW - 10;
            int fillW = total > 0 ? Math.round(((float) archived / total) * barW) : 0;
            g.fill(x + 5, ty, x + 5 + barW, ty + 5, 0xFF1E293B);
            g.fill(x + 5, ty, x + 5 + fillW, ty + 5, accentCol);
            ty += 8;

            drawWrappedScaledParagraph(g, "§8" + vol.subtitle(), x + 5, ty, innerW - 10, rightScale * 0.88F, 0xFF64748B, y, y + h);
            curY += cardH + 6;
        }

        // 2. Visual Crafting / Synthesizer / Lathe / Ritual Recipe Card
        if (this.recipeWidget.hasRecipes()) {
            this.recipeWidget.render(g, this.font, x, curY, innerW, mouseX, mouseY, data);
            curY += this.recipeWidget.getPreferredHeight() + 6;
        }

        // 3. Context-Aware Interactive Tool Widget
        if (this.blueprintWidget != null) {
            this.lastBlueprintRenderX = x;
            this.lastBlueprintRenderY = curY;
            this.blueprintWidget.renderAdaptive(g, x, curY, innerW, mouseX, mouseY);
            curY += 136;
        } else if ("materia_essences".equals(art.id()) || "hub_materia".equals(art.id())) {
            this.lastInlineFusionX = x;
            this.lastInlineFusionY = curY;
            int fh = this.fusionTab.getPreferredInlineHeight();
            this.fusionTab.render(g, x, curY, innerW, fh, mouseX, mouseY);
            curY += fh + 6;
        } else if ("materia_logistics".equals(art.id())) {
            this.diagnosticsTab.render(g, x, curY, innerW, 96);
            curY += 102;
        } else if (!art.isLoreEntry() && !this.recipeWidget.hasRecipes()) {
            int sumLines = measureWrappedLineCount(art.summary(), innerW - 10, rightScale);
            int infoH = 20 + sumLines * 9;
            g.fill(x, curY, x + innerW, curY + infoH, 0xE60B1124);
            drawHollowRect(g, x, curY, innerW, infoH, 0xFF243456);
            drawAutoFitString(g, "§b✦ Quick Reference", x + 5, curY + 5, innerW - 10, rightScale, 0xFF38BDF8, false);
            drawWrappedScaledParagraph(g, "§7" + art.summary(), x + 5, curY + 15, innerW - 10, rightScale, 0xFFCBD5E1, y, y + h);
            curY += infoH + 6;
        }

        // 4. Linked & Related Chapters Section (Wrapped Multi-Line Cards — Zero Truncation!)
        List<WikiArticle> related = CodexWikiMetadata.getRelatedArticles(art, data, 6);
        if (!related.isEmpty()) {
            drawAutoFitString(g, "§b🔗 Linked & Related Pages", x + 2, curY + 1, innerW - 4, rightScale, 0xFF38BDF8, false);
            curY += 12;

            for (WikiArticle rel : related) {
                String tag = " §8[" + CAT_DISPLAY_LABEL(rel.category()) + "]";
                String fullLabel = "→ " + rel.title() + tag;
                float relScale = Math.min(0.80F, rightScale);
                int lineCount = measureWrappedLineCount(fullLabel, innerW - 12, relScale);
                int pillH = 6 + lineCount * 9;

                if (curY + pillH >= y && curY <= y + h) {
                    boolean hov = isInside(mouseX, mouseY, x, curY, innerW, pillH)
                            && mouseY >= y && mouseY <= y + h && isOverlayClear();
                    int relCol = CodexWikiMetadata.getCategoryColor(rel.category());
                    g.fill(x, curY, x + innerW, curY + pillH, hov ? 0xFF192847 : 0xFF0F182D);
                    drawHollowRect(g, x, curY, innerW, pillH, hov ? relCol : 0xFF243456);
                    g.fill(x, curY, x + 3, curY + pillH, relCol);

                    drawWrappedScaledParagraph(g, fullLabel, x + 6, curY + 3, innerW - 10, relScale,
                            hov ? 0xFF00E5FF : 0xFFE2E8F0, y, y + h);

                    int hitTop = Math.max(y, curY);
                    int hitBot = Math.min(y + h, curY + pillH);
                    if (hitBot > hitTop) {
                        rightPageLinkHitboxes.add(new ClickHitbox(x, hitTop, innerW, hitBot - hitTop,
                                () -> navigateToWikiArticle(rel)));
                    }
                }
                curY += pillH + 3;
            }
        }

        g.disableScissor();

        int rightContentH = (curY + (int) this.rightPageScrollOffset) - y;
        this.maxRightPageScroll = Math.max(0, rightContentH - h + 6);
        this.rightPageScrollOffset = Mth.clamp(this.rightPageScrollOffset, 0, this.maxRightPageScroll);

        if (this.maxRightPageScroll > 0) {
            drawVerticalScrollbar(g, x + w - 2, y, h, this.rightPageScrollOffset, this.maxRightPageScroll, accentCol);
        }
    }

    // =========================================================================
    // OVERLAYS: LIVE SEARCH, BOOKMARKS & TECHNOMANTIC TOOLS
    // =========================================================================

    private void renderSearchResultsOverlay(GuiGraphics g, String rawQuery, int mouseX, int mouseY) {
        CodexPlayerData data = CodexPlayerData.CLIENT_DATA;
        String q = rawQuery.toLowerCase(Locale.ROOT);

        List<WikiArticle> matches = new ArrayList<>();
        for (WikiArticle a : CodexWikiMetadata.getAllArticles()) {
            if (!CodexWikiMetadata.canReadArticle(a, data)) continue;
            if (a.title().toLowerCase(Locale.ROOT).contains(q)
                    || a.summary().toLowerCase(Locale.ROOT).contains(q)
                    || a.subFolder().toLowerCase(Locale.ROOT).contains(q)
                    || a.category().toLowerCase(Locale.ROOT).contains(q)
                    || a.content().toLowerCase(Locale.ROOT).contains(q)) {
                matches.add(a);
            }
        }

        int panelW = Math.min(this.width - 20, 420);
        int panelH = Math.min(this.height - TOP_BAR_H - 12, 230);
        int panelX = (this.width - panelW) / 2;
        int panelY = TOP_BAR_H + 4;

        g.fill(0, TOP_BAR_H, this.width, this.height, 0x9903050C);
        g.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xFA0A1022);
        drawHollowRect(g, panelX, panelY, panelW, panelH, 0xFF00D9FF);

        drawAutoFitString(g, "§b🔍 Search Results: §f" + matches.size() + " found", panelX + 8, panelY + 6, panelW - 58, 0.85F, 0xFFFFFFFF, false);
        drawInteractivePill(g, panelX + panelW - 44, panelY + 4, 38, 13, 0xFF1E293B, 0xFF64748B, "Clear", 0.76F, mouseX, mouseY, () -> {
            this.searchBox.setValue("");
            this.searchBox.setFocused(false);
        });
        g.fill(panelX + 6, panelY + 20, panelX + panelW - 6, panelY + 21, 0xFF1E293B);

        int listY = panelY + 23;
        int listH = panelH - 27;
        int rowH = 24;
        float maxScroll = Math.max(0, matches.size() * (rowH + 2) - listH);
        this.searchScrollOffset = Mth.clamp(this.searchScrollOffset, 0, maxScroll);

        g.enableScissor(panelX + 4, listY, panelX + panelW - 4, listY + listH);
        int ry = listY - (int) this.searchScrollOffset;
        for (WikiArticle art : matches) {
            if (ry + rowH >= listY && ry <= listY + listH) {
                boolean hov = isInside(mouseX, mouseY, panelX + 6, ry, panelW - 14, rowH)
                        && mouseY >= listY && mouseY <= listY + listH;
                int catCol = CodexWikiMetadata.getCategoryColor(art.category());
                g.fill(panelX + 6, ry, panelX + panelW - 8, ry + rowH, hov ? 0xFF182848 : 0xFF0F172C);
                g.fill(panelX + 6, ry, panelX + 9, ry + rowH, catCol);
                g.renderItem(art.icon(), panelX + 11, ry + 4);

                String line1 = art.title() + "  §8[" + CAT_DISPLAY_LABEL(art.category()) + " › " + art.subFolder() + "]";
                drawAutoFitString(g, line1, panelX + 30, ry + 3, panelW - 42, 0.82F, hov ? 0xFF00E5FF : 0xFFFFFFFF, false);
                drawAutoFitString(g, art.summary(), panelX + 30, ry + 13, panelW - 42, 0.75F, 0xFF94A3B8, false);

                int hitTop = Math.max(listY, ry);
                int hitBot = Math.min(listY + listH, ry + rowH);
                if (hitBot > hitTop) {
                    frameHitboxes.add(new ClickHitbox(panelX + 6, hitTop, panelW - 14, hitBot - hitTop,
                            () -> navigateToWikiArticle(art)));
                }
            }
            ry += rowH + 2;
        }
        g.disableScissor();

        if (maxScroll > 0) {
            drawVerticalScrollbar(g, panelX + panelW - 5, listY, listH, this.searchScrollOffset, maxScroll, 0xFF00D9FF);
        }
    }

    private void renderBookmarksOverlay(GuiGraphics g, int mouseX, int mouseY) {
        CodexPlayerData data = CodexPlayerData.CLIENT_DATA;
        List<WikiArticle> saved = new ArrayList<>();
        for (String id : data.getBookmarkedTopics()) {
            WikiArticle art = CodexWikiMetadata.getArticle(id);
            if (art != null && CodexWikiMetadata.canReadArticle(art, data)) {
                saved.add(art);
            }
        }

        int panelW = Math.min(this.width - 20, 360);
        int panelH = Math.min(this.height - TOP_BAR_H - 14, 210);
        int panelX = (this.width - panelW) / 2;
        int panelY = TOP_BAR_H + 6;

        g.fill(0, TOP_BAR_H, this.width, this.height, 0x9903050C);
        g.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xFA0C1124);
        drawHollowRect(g, panelX, panelY, panelW, panelH, 0xFFC084FC);

        drawAutoFitString(g, "§d★ Bookmarked Pages (" + saved.size() + ")", panelX + 8, panelY + 6, panelW - 34, 0.85F, 0xFFFFFFFF, false);
        drawInteractivePill(g, panelX + panelW - 21, panelY + 4, 15, 13, 0xFF2E1A47, 0xFFC084FC, "✕", 0.78F, mouseX, mouseY,
                () -> this.activeOverlay = OverlayMode.NONE);
        g.fill(panelX + 6, panelY + 20, panelX + panelW - 6, panelY + 21, 0xFF1E293B);

        if (saved.isEmpty()) {
            drawAutoFitString(g, "§7No pages saved yet. Click '☆ Save' on any wiki page!", panelX + 10, panelY + 38, panelW - 20, 0.80F, 0xFF94A3B8, false);
            return;
        }

        int listY = panelY + 24;
        int listH = panelH - 28;
        int rowH = 21;
        float maxScroll = Math.max(0, saved.size() * (rowH + 2) - listH);
        this.bookmarkScrollOffset = Mth.clamp(this.bookmarkScrollOffset, 0, maxScroll);

        g.enableScissor(panelX + 4, listY, panelX + panelW - 4, listY + listH);
        int ry = listY - (int) this.bookmarkScrollOffset;
        for (WikiArticle art : saved) {
            if (ry + rowH >= listY && ry <= listY + listH) {
                boolean hov = isInside(mouseX, mouseY, panelX + 6, ry, panelW - 14, rowH)
                        && mouseY >= listY && mouseY <= listY + listH;
                g.fill(panelX + 6, ry, panelX + panelW - 8, ry + rowH, hov ? 0xFF1D2847 : 0xFF10182E);
                g.renderItem(art.icon(), panelX + 9, ry + 2);
                drawAutoFitString(g, "§6★ §f" + art.title() + " §8[" + CAT_DISPLAY_LABEL(art.category()) + "]",
                        panelX + 28, ry + 6.5f, panelW - 40, 0.82F, 0xFFFFFFFF, false);

                int hitTop = Math.max(listY, ry);
                int hitBot = Math.min(listY + listH, ry + rowH);
                if (hitBot > hitTop) {
                    frameHitboxes.add(new ClickHitbox(panelX + 6, hitTop, panelW - 14, hitBot - hitTop,
                            () -> navigateToWikiArticle(art)));
                }
            }
            ry += rowH + 2;
        }
        g.disableScissor();
    }

    private void renderToolsOverlay(GuiGraphics g, int mouseX, int mouseY) {
        int panelW = Math.min(this.width - 16, 384);
        int panelH = Math.min(this.height - TOP_BAR_H - 10, 224);
        int panelX = (this.width - panelW) / 2;
        int panelY = TOP_BAR_H + 5;

        g.fill(0, TOP_BAR_H, this.width, this.height, 0xAA03050C);
        g.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xFA0A1122);
        drawHollowRect(g, panelX, panelY, panelW, panelH, 0xFF2DD4BF);

        int btnW = Math.min(138, (panelW - 42) / 2);
        drawInteractivePill(g, panelX + 6, panelY + 4, btnW, 15,
                this.activeToolsModalTab == 0 ? 0xFF133A42 : 0xFF0F172A, 0xFF2DD4BF,
                "⚗ Fusion & Scaling", 0.78F, mouseX, mouseY, () -> this.activeToolsModalTab = 0);
        drawInteractivePill(g, panelX + 10 + btnW, panelY + 4, btnW, 15,
                this.activeToolsModalTab == 1 ? 0xFF133A42 : 0xFF0F172A, 0xFF2DD4BF,
                "📡 Terminal Status", 0.78F, mouseX, mouseY, () -> this.activeToolsModalTab = 1);
        drawInteractivePill(g, panelX + panelW - 22, panelY + 4, 16, 15, 0xFF7F1D1D, 0xFFF87171, "✕", 0.78F, mouseX, mouseY,
                () -> this.activeOverlay = OverlayMode.NONE);

        int contentX = panelX + 6;
        int contentY = panelY + 22;
        int contentW = panelW - 12;
        int contentH = panelH - 28;

        if (this.activeToolsModalTab == 0) {
            this.fusionTab.render(g, contentX, contentY, contentW, contentH, mouseX, mouseY);
        } else {
            this.diagnosticsTab.render(g, contentX, contentY, contentW, contentH);
        }
    }

    // =========================================================================
    // INPUT EVENTS
    // =========================================================================

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        int button = event.button();

        if (button == 3) {
            stepHistory(-1);
            return true;
        }
        if (button == 4) {
            stepHistory(1);
            return true;
        }

        if (this.searchBox != null && isInside(mx, my, this.searchBox.getX(), this.searchBox.getY(), this.searchBox.getWidth(), this.searchBox.getHeight())) {
            this.activeOverlay = OverlayMode.NONE;
            return super.mouseClicked(event, doubleClick);
        } else if (this.searchBox != null) {
            this.searchBox.setFocused(false);
        }

        if (this.activeOverlay == OverlayMode.TOOLS && this.activeToolsModalTab == 0) {
            int panelW = Math.min(this.width - 16, 384);
            int panelX = (this.width - panelW) / 2;
            int panelY = TOP_BAR_H + 5;
            if (this.fusionTab.mouseClicked(mx, my, button, panelX + 6, panelY + 22)) {
                return true;
            }
        }

        for (int i = this.frameHitboxes.size() - 1; i >= 0; i--) {
            ClickHitbox box = this.frameHitboxes.get(i);
            if (box.contains(mx, my)) {
                box.onClick().run();
                return true;
            }
        }

        if (this.currentMode == CodexMode.WIKI_READER && isOverlayClear()) {
            for (ClickHitbox linkBox : this.leftPageLinkHitboxes) {
                if (linkBox.contains(mx, my)) {
                    linkBox.onClick().run();
                    return true;
                }
            }

            if (this.recipeWidget.hasRecipes()) {
                final boolean[] cycled = {false};
                WikiArticle jumpTarget = this.recipeWidget.handleMouseClicked(mx, my, CodexPlayerData.CLIENT_DATA, () -> cycled[0] = true);
                if (cycled[0]) {
                    playPageTurnSound();
                    return true;
                }
                if (jumpTarget != null) {
                    navigateToWikiArticle(jumpTarget);
                    return true;
                }
            }

            if (this.blueprintWidget != null && this.lastBlueprintRenderX >= 0) {
                if (this.blueprintWidget.mouseClicked(mx, my, this.lastBlueprintRenderX, this.lastBlueprintRenderY)) {
                    return true;
                }
            }

            if (this.lastInlineFusionX >= 0) {
                if (this.fusionTab.mouseClicked(mx, my, button, this.lastInlineFusionX, this.lastInlineFusionY)) {
                    return true;
                }
            }

            for (ClickHitbox relBox : this.rightPageLinkHitboxes) {
                if (relBox.contains(mx, my)) {
                    relBox.onClick().run();
                    return true;
                }
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        String query = this.searchBox != null ? this.searchBox.getValue().trim() : "";
        if (!query.isEmpty()) {
            this.searchScrollOffset = Math.max(0f, this.searchScrollOffset - (float) scrollY * 18f);
            return true;
        }
        if (this.activeOverlay == OverlayMode.BOOKMARKS) {
            this.bookmarkScrollOffset = Math.max(0f, this.bookmarkScrollOffset - (float) scrollY * 18f);
            return true;
        }
        if (this.activeOverlay != OverlayMode.NONE) {
            return true;
        }

        if (this.currentMode == CodexMode.CHAPTER_CONSTELLATION) {
            List<ConstellationSubGroup> groups = CodexWikiMetadata.buildConstellationGroups(this.selectedCategory);
            if (!groups.isEmpty()) {
                List<ConstellationChartPage> pages = groups.get(this.selectedSubGroupIndex).pages();
                if (pages.size() > 1) {
                    int delta = scrollY < 0 ? 1 : -1;
                    this.selectedChartPageIndex = (this.selectedChartPageIndex + delta + pages.size()) % pages.size();
                    playPageTurnSound();
                    return true;
                }
            }
        }

        if (this.currentMode == CodexMode.WIKI_READER) {
            int tomeX = this.wikiSidebarCollapsed
                    ? 25
                    : (5 + Mth.clamp((int) (this.width * 0.23f), 116, 176) + 5);
            int spineX = tomeX + (this.width - tomeX - 5) / 2;

            if (!this.wikiSidebarCollapsed && mouseX < tomeX) {
                this.sidebarScrollOffset = Mth.clamp(this.sidebarScrollOffset - (float) scrollY * 18f, 0f, this.maxSidebarScroll);
            } else if (mouseX < spineX) {
                this.leftPageScrollOffset = Mth.clamp(this.leftPageScrollOffset - (float) scrollY * 18f, 0f, this.maxLeftPageScroll);
            } else {
                this.rightPageScrollOffset = Mth.clamp(this.rightPageScrollOffset - (float) scrollY * 18f, 0f, this.maxRightPageScroll);
            }
            return true;
        }

        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();

        if (key == GLFW.GLFW_KEY_ESCAPE) {
            if (this.searchBox != null && !this.searchBox.getValue().isEmpty()) {
                this.searchBox.setValue("");
                this.searchBox.setFocused(false);
                return true;
            }
            if (this.activeOverlay != OverlayMode.NONE) {
                this.activeOverlay = OverlayMode.NONE;
                return true;
            }
        }

        if (this.searchBox != null && this.searchBox.isFocused()) {
            return super.keyPressed(event);
        }

        if (key == GLFW.GLFW_KEY_BACKSPACE && this.historyCursor > 0) {
            stepHistory(-1);
            return true;
        }

        return super.keyPressed(event);
    }

    // =========================================================================
    // SCALED ZERO-CUTOFF DRAWING & TEXT UTILITIES
    // =========================================================================

    private boolean isOverlayClear() {
        String q = this.searchBox != null ? this.searchBox.getValue().trim() : "";
        return q.isEmpty() && this.activeOverlay == OverlayMode.NONE;
    }

    private void drawInteractivePill(GuiGraphics g, int x, int y, int w, int h,
                                     int bg, int border, String text, float maxScale,
                                     int mouseX, int mouseY, Runnable onClick) {
        boolean hov = isInside(mouseX, mouseY, x, y, w, h);
        int fill = hov ? brightenColor(bg, 26) : bg;
        g.fill(x, y, x + w, y + h, fill);
        drawHollowRect(g, x, y, w, h, hov ? 0xFFFFFFFF : border);

        drawAutoFitCenteredString(g, text, x + w * 0.5f, y + (h - 8.0f * maxScale) * 0.5f,
                Math.max(8, w - 6), maxScale, 0xFFF8FAFC, false);

        frameHitboxes.add(new ClickHitbox(x, y, w, h, onClick));
    }

    private void drawAutoFitString(GuiGraphics g, String text, float x, float y,
                                   int maxWidth, float preferredScale, int color, boolean shadow) {
        if (text == null || text.isEmpty() || maxWidth <= 6) return;
        int rawW = Math.max(1, this.font.width(text));
        float sc = Mth.clamp(Math.min(preferredScale, maxWidth / (float) rawW), 0.52F, preferredScale);
        String fit = ArcaneScribingGlyphRenderer.fitTextToWidth(this.font, text, maxWidth, sc);
        ArcaneScribingGlyphRenderer.drawScaledString(g, this.font, fit, x, y, sc, color, shadow);
    }

    private void drawAutoFitCenteredString(GuiGraphics g, String text, float cx, float y,
                                           int maxWidth, float preferredScale, int color, boolean shadow) {
        if (text == null || text.isEmpty() || maxWidth <= 6) return;
        int rawW = Math.max(1, this.font.width(text));
        float sc = Mth.clamp(Math.min(preferredScale, maxWidth / (float) rawW), 0.52F, preferredScale);
        String fit = ArcaneScribingGlyphRenderer.fitTextToWidth(this.font, text, maxWidth, sc);
        ArcaneScribingGlyphRenderer.drawScaledCenteredString(g, this.font, fit, cx, y, sc, color, shadow);
    }

    private int measureWrappedLineCount(String text, int maxGuiWidth, float scale) {
        if (text == null || text.isEmpty()) return 1;
        int unscaledW = Math.max(30, Mth.floor(maxGuiWidth / scale));
        return Math.max(1, this.font.split(Component.literal(text), unscaledW).size());
    }

    private int drawWrappedScaledParagraph(GuiGraphics g, String text, int x, int startY,
                                           int maxGuiWidth, float scale, int color, int clipTop, int clipBot) {
        if (text == null || text.isEmpty()) return startY;
        int unscaledW = Math.max(30, Mth.floor(maxGuiWidth / scale));
        List<FormattedCharSequence> lines = this.font.split(Component.literal(text), unscaledW);
        int curY = startY;
        int stepY = Math.max(7, Math.round(10.0f * scale));
        for (FormattedCharSequence seq : lines) {
            if (curY + stepY >= clipTop && curY <= clipBot) {
                drawScaledSeq(g, seq, x, curY, scale, color);
            }
            curY += stepY;
        }
        return curY;
    }

    private void drawScaledSeq(GuiGraphics g, FormattedCharSequence seq, float x, float y, float scale, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.drawString(this.font, seq, 0, 0, color, false);
        g.pose().popMatrix();
    }

    private void renderHoverCard(GuiGraphics g, int mouseX, int mouseY, HoverCardInfo info) {
        float titleSc = 0.88F;
        float textSc = 0.80F;
        int maxW = Math.min(230, this.width - 16);
        int iconOffset = (!info.hideIcon() && !info.icon().isEmpty()) ? 20 : 6;

        var titleLines = this.font.split(Component.literal(info.title()), Math.max(40, Mth.floor((maxW - iconOffset - 6) / titleSc)));
        var sumLines = this.font.split(Component.literal(info.summary()), Math.max(40, Mth.floor((maxW - 12) / textSc)));
        var statLines = this.font.split(Component.literal(info.statusLine()), Math.max(40, Mth.floor((maxW - 12) / textSc)));

        int titleBlockH = Math.max(18, titleLines.size() * 9 + 4);
        int cardH = titleBlockH + sumLines.size() * 9 + 4 + statLines.size() * 9 + 6;
        int bx = Mth.clamp(mouseX + 12, 4, Math.max(4, this.width - maxW - 4));
        int by = Mth.clamp(mouseY - 14, TOP_BAR_H + 3, Math.max(TOP_BAR_H + 3, this.height - cardH - 4));

        g.fill(bx, by, bx + maxW, by + cardH, 0xF6080C1C);
        drawHollowRect(g, bx, by, maxW, cardH, (0xFF << 24) | (info.accentColor() & 0x00FFFFFF));

        if (!info.hideIcon() && !info.icon().isEmpty()) {
            g.renderItem(info.icon(), bx + 4, by + 3);
        }
        int ty = by + 5;
        for (FormattedCharSequence tl : titleLines) {
            drawScaledSeq(g, tl, bx + iconOffset, ty, titleSc, (0xFF << 24) | (info.accentColor() & 0x00FFFFFF));
            ty += 9;
        }
        ty = Math.max(by + titleBlockH, ty + 2);

        for (FormattedCharSequence sl : sumLines) {
            drawScaledSeq(g, sl, bx + 6, ty, textSc, 0xFFE2E8F0);
            ty += 9;
        }
        ty += 3;
        for (FormattedCharSequence stl : statLines) {
            drawScaledSeq(g, stl, bx + 6, ty, textSc, 0xFF94A3B8);
            ty += 9;
        }
    }

    private static List<WikiArticle> extractInlineWikiLinks(String text, CodexPlayerData data) {
        List<WikiArticle> out = new ArrayList<>();
        Matcher m = WIKI_LINK_PATTERN.matcher(text);
        while (m.find()) {
            WikiArticle resolved = CodexWikiMetadata.resolveWikiLink(m.group(1), data);
            if (resolved != null && !out.contains(resolved)) {
                out.add(resolved);
            }
        }
        return out;
    }

    private static String replaceWikiLinkBrackets(String text) {
        Matcher m = WIKI_LINK_PATTERN.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String raw = m.group(1);
            int pipe = raw.indexOf('|');
            String disp = pipe > 0 ? raw.substring(pipe + 1).trim() : raw.trim();
            m.appendReplacement(sb, Matcher.quoteReplacement("§b§n" + disp + "§r"));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static void drawVerticalScrollbar(GuiGraphics g, int x, int y, int h, float scroll, float maxScroll, int color) {
        g.fill(x, y, x + 2, y + h, 0xFF10172A);
        float ratio = (float) h / (h + maxScroll);
        int thumbH = Math.max(14, Math.round(h * ratio));
        int thumbY = y + Math.round((h - thumbH) * (scroll / maxScroll));
        g.fill(x, thumbY, x + 2, thumbY + thumbH, (0xFF << 24) | (color & 0x00FFFFFF));
    }

    private static void drawSegmentedEllipse(GuiGraphics g, int cx, int cy, float rx, float ry, int segments, int color) {
        int prevX = cx + Math.round(rx);
        int prevY = cy;
        for (int i = 1; i <= segments; i++) {
            double a = (i * Math.PI * 2.0) / segments;
            int nx = cx + (int) Math.round(Math.cos(a) * rx);
            int ny = cy + (int) Math.round(Math.sin(a) * ry);
            if (i % 2 == 0) {
                drawSmoothLine(g, prevX, prevY, nx, ny, color, false);
            }
            prevX = nx;
            prevY = ny;
        }
    }

    private static void drawSmoothLine(GuiGraphics g, int x1, int y1, int x2, int y2, int color, boolean dashed) {
        int dx = x2 - x1;
        int dy = y2 - y1;
        int steps = Math.max(Math.abs(dx), Math.abs(dy));
        if (steps == 0) return;

        int stride = 3;
        for (int i = 0; i <= steps; i += stride) {
            if (dashed && ((i / 6) % 2 == 1)) continue;
            float t = (float) i / steps;
            int px = Math.round(x1 + dx * t);
            int py = Math.round(y1 + dy * t);
            g.fill(px, py, px + 2, py + 2, color);
        }
    }

    private static void drawHollowRect(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }

    private static boolean isInside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static int brightenColor(int argb, int delta) {
        int a = (argb >>> 24) & 0xFF;
        int r = Math.min(255, ((argb >>> 16) & 0xFF) + delta);
        int gr = Math.min(255, ((argb >>> 8) & 0xFF) + delta);
        int b = Math.min(255, (argb & 0xFF) + delta);
        return (a << 24) | (r << 16) | (gr << 8) | b;
    }
}
