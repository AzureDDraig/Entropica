package ddraig.net.entropica.client.gui;

import ddraig.net.entropica.component.SpaceRingState;
import ddraig.net.entropica.inventory.SpaceRingMenu;
import ddraig.net.entropica.network.SpaceRingActionPayload;
import ddraig.net.entropica.util.CurioRingHelper;
import ddraig.net.entropica.util.SpaceRingHelper;
import dev.architectury.networking.NetworkManager;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Forged Arcanite Dark-Stone Minecraft GUI for {@link ddraig.net.entropica.item.SpaceRingItem}
 * featuring modular, extensible left & right slide-out drawers ({@link SpaceRingSideDrawer}).
 */
public class SpaceRingScreen extends AbstractContainerScreen<SpaceRingMenu> {

    // Verified Arcanite & Eidolite palettes from item PNGs & Obsidian OKF Vault
    private static final SpaceRingSideDrawer.Palette MAIN_PALETTE = SpaceRingSideDrawer.Palette.ARCANITE_DARK_STONE;
    private static final int COL_ARCANITE_TEAL = 0xFF438083;
    private static final int COL_ARCANITE_CYAN = 0xFF159DAC;
    private static final int COL_ARCANITE_GLOW = 0xFF22F5F4;
    private static final int COL_EIDOLITE_PALE = 0xFFD1DADA;

    private static final int RING_TAB_W_ACTIVE = 26;
    private static final int RING_TAB_W_INACTIVE = 23;
    private static final int RING_TAB_H = 22;
    private static final int RING_TAB_STEP = 24;

    // Remember preferred open drawers across screen openings during a session
    @Nullable
    private static String openLeftDrawerId = null;
    @Nullable
    private static String openRightDrawerId = null;

    private final Map<String, Float> drawerAnimProgress = new HashMap<>();
    private long lastAnimNanos = 0L;

    private int scrollRow = 0;
    private boolean draggingScrollbar = false;
    private EditBox searchBox;
    private String searchFilter = "";
    private boolean searchBoxPositionedThisFrame = false;
    private int hoveredVirtualSlot = -1;
    private List<Component> pendingCustomTooltip = null;

    private record DrawerLayout(
            SpaceRingSideDrawer drawer,
            boolean targetOpen,
            float rawT,
            float ease,
            int boxX,
            int boxY,
            int boxW,
            int boxH,
            int slideDrawX,
            int drawW,
            int drawH,
            int handleX,
            int handleY,
            int handleH,
            int contentX,
            int contentY
    ) {
        boolean isExpandedOrAnimating() {
            return this.rawT > 0.01F;
        }

        boolean isFullyOpen() {
            return this.ease > 0.92F;
        }
    }

    public SpaceRingScreen(SpaceRingMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = SpaceRingMenu.IMAGE_WIDTH;
        this.imageHeight = SpaceRingMenu.IMAGE_HEIGHT;
        SpaceRingSideDrawer.ensureDefaultsRegistered();
    }

    @Override
    protected void init() {
        super.init();
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;
        this.lastAnimNanos = System.nanoTime();

        this.searchBox = new EditBox(
                this.font,
                this.leftPos - 90,
                this.topPos + 24,
                74,
                10,
                Component.literal("Search")
        );
        this.searchBox.setMaxLength(32);
        this.searchBox.setBordered(false);
        this.searchBox.setTextColor(0xFFE6FAFC);
        this.searchBox.setHint(Component.literal("§7Search..."));
        this.searchBox.setValue(this.searchFilter);
        this.searchBox.setResponder(val -> this.searchFilter = val == null ? "" : val.trim().toLowerCase(Locale.ROOT));
        this.addRenderableWidget(this.searchBox);

        // Snap already-open remembered drawers to 1.0F on initial open so reopening feels instant
        SpaceRingState state = this.menu.getCurrentState();
        for (SpaceRingSideDrawer d : SpaceRingSideDrawer.getRegisteredDrawers()) {
            boolean avail = d.isAvailable(this.menu, state);
            boolean shouldOpen = avail && d.id().equals(getOpenDrawerId(d.side()));
            this.drawerAnimProgress.put(d.id(), shouldOpen ? 1.0F : 0.0F);
        }
        updateSearchBoxState(false, 0, 0, 74, 10);
    }

    @Nullable
    private static String getOpenDrawerId(SpaceRingSideDrawer.Side side) {
        return side == SpaceRingSideDrawer.Side.LEFT ? openLeftDrawerId : openRightDrawerId;
    }

    private static void setOpenDrawerId(SpaceRingSideDrawer.Side side, @Nullable String id) {
        if (side == SpaceRingSideDrawer.Side.LEFT) {
            openLeftDrawerId = id;
        } else {
            openRightDrawerId = id;
        }
    }

    public Font getGuiFont() {
        return this.font;
    }

    @Nullable
    public Minecraft getMinecraftInstance() {
        return this.minecraft;
    }

    public void setPendingCustomTooltip(List<Component> lines) {
        this.pendingCustomTooltip = lines;
    }

    public void unfocusSearchBox() {
        if (this.searchBox != null && this.searchBox.isFocused()) {
            this.searchBox.setFocused(false);
        }
    }

    public void syncSearchBoxPosition(int x, int y, int w, int h) {
        this.searchBoxPositionedThisFrame = true;
        if (this.searchBox != null) {
            this.searchBox.setX(x);
            this.searchBox.setY(y);
            this.searchBox.setWidth(w);
            this.searchBox.setHeight(h);
        }
    }

    private void updateSearchBoxState(boolean readyAndOpen, int x, int y, int w, int h) {
        if (this.searchBox == null) return;
        if (readyAndOpen) {
            this.searchBox.setX(x);
            this.searchBox.setY(y);
            this.searchBox.setWidth(w);
            this.searchBox.setHeight(h);
        }
        this.searchBox.visible = readyAndOpen;
        this.searchBox.active = readyAndOpen;
        if (!readyAndOpen && this.searchBox.isFocused()) {
            this.searchBox.setFocused(false);
        }
    }

    private static float easeOutCubic(float t) {
        float inv = 1.0F - Mth.clamp(t, 0.0F, 1.0F);
        return 1.0F - inv * inv * inv;
    }

    private void tickDrawerAnimations(SpaceRingState state) {
        long now = System.nanoTime();
        float dt = this.lastAnimNanos == 0L
                ? 0.016F
                : Mth.clamp((now - this.lastAnimNanos) / 1_000_000_000.0F, 0.0F, 0.05F);
        this.lastAnimNanos = now;

        float step = dt * 7.2F; // ~140ms full travel
        for (SpaceRingSideDrawer d : SpaceRingSideDrawer.getRegisteredDrawers()) {
            boolean avail = d.isAvailable(this.menu, state);
            if (!avail) {
                if (d.id().equals(getOpenDrawerId(d.side()))) {
                    setOpenDrawerId(d.side(), null);
                    d.onOpenStateChanged(false, this);
                }
                this.drawerAnimProgress.put(d.id(), 0.0F);
                continue;
            }
            boolean open = d.id().equals(getOpenDrawerId(d.side()));
            float cur = this.drawerAnimProgress.getOrDefault(d.id(), 0.0F);
            float next = open ? Math.min(1.0F, cur + step) : Math.max(0.0F, cur - step);
            this.drawerAnimProgress.put(d.id(), next);
        }
    }

    private List<DrawerLayout> computeSideLayouts(SpaceRingSideDrawer.Side side, SpaceRingState state) {
        List<SpaceRingSideDrawer> drawers = SpaceRingSideDrawer.getAvailableDrawers(side, this.menu, state);
        if (drawers.isEmpty()) return List.of();

        int x = this.leftPos;
        int y = this.topPos;
        int w = this.imageWidth;
        int h = this.imageHeight;

        int defaultStartY;
        if (side == SpaceRingSideDrawer.Side.LEFT) {
            int ringTabCount = this.menu.getRingTabs().size();
            defaultStartY = ringTabCount > 1
                    ? (y + 10 + ringTabCount * RING_TAB_STEP + 6)
                    : (y + 14);
        } else {
            defaultStartY = y + 14;
        }

        // Pre-compute total vertical stack height so large/numerous future tabs never overflow below y + h
        int totalStackH = 0;
        for (int i = 0; i < drawers.size(); i++) {
            SpaceRingSideDrawer d = drawers.get(i);
            float rawT = this.drawerAnimProgress.getOrDefault(d.id(), 0.0F);
            float ease = easeOutCubic(rawT);
            int slotH = rawT > 0.01F
                    ? Math.round(Mth.lerp(ease, SpaceRingSideDrawer.TAB_HEIGHT, d.openHeight()))
                    : SpaceRingSideDrawer.TAB_HEIGHT;
            totalStackH += slotH;
            if (i + 1 < drawers.size()) {
                totalStackH += SpaceRingSideDrawer.TAB_GAP;
            }
        }

        int minTopY = (side == SpaceRingSideDrawer.Side.LEFT && this.menu.getRingTabs().size() > 1)
                ? (y + 10 + this.menu.getRingTabs().size() * RING_TAB_STEP + 2)
                : (y + 4);
        int curY = Math.max(minTopY, Math.min(defaultStartY, y + h - 4 - totalStackH));

        List<DrawerLayout> result = new ArrayList<>(drawers.size());
        for (SpaceRingSideDrawer d : drawers) {
            boolean targetOpen = d.id().equals(getOpenDrawerId(side));
            float rawT = this.drawerAnimProgress.getOrDefault(d.id(), 0.0F);
            float ease = easeOutCubic(rawT);

            if (rawT <= 0.01F) {
                int tw = SpaceRingSideDrawer.TAB_WIDTH;
                int th = SpaceRingSideDrawer.TAB_HEIGHT;
                int bx = (side == SpaceRingSideDrawer.Side.LEFT) ? (x - tw) : (x + w);
                int hx = (side == SpaceRingSideDrawer.Side.LEFT) ? (bx + 2) : (bx + tw - 7);
                result.add(new DrawerLayout(
                        d, targetOpen, rawT, ease,
                        bx, curY, tw, th,
                        bx, tw, th,
                        hx, curY + 4, th - 8,
                        bx + 4, curY + 4
                ));
                curY += th + SpaceRingSideDrawer.TAB_GAP;
            } else {
                int fullW = d.openWidth();
                int fullH = d.openHeight();
                int visW = Math.round(Mth.lerp(ease, SpaceRingSideDrawer.TAB_WIDTH, fullW));
                int slotH = Math.round(Mth.lerp(ease, SpaceRingSideDrawer.TAB_HEIGHT, fullH));

                int bx;
                int slideX;
                int hx;
                int cx;
                if (side == SpaceRingSideDrawer.Side.LEFT) {
                    bx = x - visW;
                    slideX = x - visW;
                    hx = slideX + 3;
                    cx = slideX + 11;
                } else {
                    bx = x + w;
                    slideX = x + w - (fullW - visW);
                    hx = slideX + fullW - 8;
                    cx = slideX + 7;
                }

                result.add(new DrawerLayout(
                        d, targetOpen, rawT, ease,
                        bx, curY, visW, fullH,
                        slideX, fullW, fullH,
                        hx, curY + 4, fullH - 8,
                        cx, curY + 6
                ));
                curY += slotH + SpaceRingSideDrawer.TAB_GAP;
            }
        }
        return result;
    }

    /**
     * Live screen-space bounds of all protruding ring tabs and side drawers (used for cursor-drop protection & JEI).
     */
    public List<Rect2i> getExtraScreenBounds() {
        List<Rect2i> bounds = new ArrayList<>();
        int x = this.leftPos;
        int y = this.topPos;

        List<CurioRingHelper.RingLocation> ringTabs = this.menu.getRingTabs();
        if (ringTabs.size() > 1) {
            for (int i = 0; i < ringTabs.size(); i++) {
                boolean active = (i == this.menu.getActiveTabIndex());
                int tw = active ? RING_TAB_W_ACTIVE : RING_TAB_W_INACTIVE;
                bounds.add(new Rect2i(x - tw, y + 10 + i * RING_TAB_STEP, tw, RING_TAB_H));
            }
        }

        SpaceRingState state = this.menu.getCurrentState();
        for (DrawerLayout dl : computeSideLayouts(SpaceRingSideDrawer.Side.LEFT, state)) {
            bounds.add(new Rect2i(dl.boxX(), dl.boxY(), dl.boxW(), dl.boxH()));
        }
        for (DrawerLayout dl : computeSideLayouts(SpaceRingSideDrawer.Side.RIGHT, state)) {
            bounds.add(new Rect2i(dl.boxX(), dl.boxY(), dl.boxW(), dl.boxH()));
        }
        return bounds;
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop) {
        if (isInside(mouseX, mouseY, guiLeft, guiTop, this.imageWidth, this.imageHeight)) {
            return false;
        }
        for (Rect2i r : getExtraScreenBounds()) {
            if (isInside(mouseX, mouseY, r.getX(), r.getY(), r.getWidth(), r.getHeight())) {
                return false;
            }
        }
        return true;
    }

    private int getMaxScrollRow() {
        int totalSlots = this.menu.getCurrentState().slotCount();
        int totalRows = (totalSlots + SpaceRingMenu.COLS - 1) / SpaceRingMenu.COLS;
        return Math.max(0, totalRows - SpaceRingMenu.VISIBLE_ROWS);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        int maxScroll = getMaxScrollRow();
        if (this.scrollRow > maxScroll) {
            this.scrollRow = maxScroll;
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        // Rendered directly in screen space for crisp beveled alignment
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        this.pendingCustomTooltip = null;
        this.hoveredVirtualSlot = -1;
        this.searchBoxPositionedThisFrame = false;

        int x = this.leftPos;
        int y = this.topPos;
        int w = this.imageWidth;
        int h = this.imageHeight;

        SpaceRingState state = this.menu.getCurrentState();
        tickDrawerAnimations(state);

        List<DrawerLayout> leftLayouts = computeSideLayouts(SpaceRingSideDrawer.Side.LEFT, state);
        List<DrawerLayout> rightLayouts = computeSideLayouts(SpaceRingSideDrawer.Side.RIGHT, state);

        // 1. Render Tucked / Animating Side Drawers (clipped behind chest wall while mid-slide)
        renderSideDrawerGroup(g, leftLayouts, true, mouseX, mouseY, partialTick, state, false);
        renderSideDrawerGroup(g, rightLayouts, false, mouseX, mouseY, partialTick, state, false);

        // 2. Main Forged Arcanite Dark-Stone Chest Panel
        SpaceRingSideDrawer.drawMcStonePanel(g, x, y, w, h, MAIN_PALETTE);

        // 3. Render Top-Left Worn/Held Ring Switcher Tabs & Fully-Open Drawers (seamless stone join!)
        renderRingSwitcherTabs(g, x, y, mouseX, mouseY);
        renderSideDrawerGroup(g, leftLayouts, true, mouseX, mouseY, partialTick, state, true);
        renderSideDrawerGroup(g, rightLayouts, false, mouseX, mouseY, partialTick, state, true);

        // Update live EditBox visibility based on whether filter_sort drawer is fully open
        boolean filterFullyOpen = false;
        for (DrawerLayout dl : leftLayouts) {
            if ("filter_sort".equals(dl.drawer().id()) && dl.isFullyOpen()) {
                filterFullyOpen = true;
                break;
            }
        }
        if (this.searchBox != null) {
            if (filterFullyOpen && this.searchBoxPositionedThisFrame) {
                this.searchBox.visible = true;
                this.searchBox.active = true;
            } else {
                this.searchBox.visible = false;
                this.searchBox.active = false;
                if (this.searchBox.isFocused()) {
                    this.searchBox.setFocused(false);
                }
            }
        }

        // 4. Header: "Space Ring" & Capacity / Max Stack
        String titleStr = this.title.getString();
        ArcaneScribingGlyphRenderer.drawScaledString(
                g, this.font, titleStr, x + 8.0F, y + 6.5F, 0.86F, 0xFF67E8F9, true
        );
        if (!this.menu.isLockedView()) {
            String capBadge = state.getOccupiedSlotCount() + "/" + state.slotCount()
                    + " • Max " + state.stackLimitFor64();
            float sc = 0.76F;
            float bw = this.font.width(capBadge) * sc;
            ArcaneScribingGlyphRenderer.drawScaledString(
                    g, this.font, capBadge, x + w - bw - 8.0F, y + 7.0F, sc, 0xFFE2E8F0, true
            );
        }

        // 5. Upper Chest Area: Locked Seal Plaque OR Always-Visible 6x9 Storage Grid + 3D Scrollbar
        if (this.menu.isLockedView()) {
            renderLockedSealPanel(g, x, y, w, mouseX, mouseY, state);
        } else {
            renderStorageGridAndScrollbar(g, x, y, mouseX, mouseY, state);
        }

        // 6. Player Inventory Label & 36 Recessed Dark-Stone Slots
        ArcaneScribingGlyphRenderer.drawScaledString(
                g, this.font, "Inventory", x + 8.0F, y + 129.0F, 0.80F, 0xFFB8C7CE, true
        );
        for (int i = 0; i < 36 && i < this.menu.slots.size(); i++) {
            Slot slot = this.menu.slots.get(i);
            int sx = x + slot.x - 1;
            int sy = y + slot.y - 1;
            boolean guarded = this.minecraft != null && this.minecraft.player != null
                    && !slot.mayPickup(this.minecraft.player);
            if (guarded) {
                g.fill(sx, sy, sx + 18, sy + 18, 0xFFD4AF37);
                g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF282214);
            } else {
                boolean hov = isInside(mouseX, mouseY, sx, sy, 18, 18);
                SpaceRingSideDrawer.drawRecessedSlot(g, sx, sy, 18, MAIN_PALETTE, hov);
            }
        }
    }

    private void renderRingSwitcherTabs(GuiGraphics g, int x, int y, int mouseX, int mouseY) {
        List<CurioRingHelper.RingLocation> tabs = this.menu.getRingTabs();
        if (tabs.size() <= 1) return;

        for (int i = 0; i < tabs.size(); i++) {
            CurioRingHelper.RingLocation loc = tabs.get(i);
            boolean active = (i == this.menu.getActiveTabIndex());
            int tw = active ? RING_TAB_W_ACTIVE : RING_TAB_W_INACTIVE;
            int tx = x - tw + (active ? 1 : 0);
            int ty = y + 10 + i * RING_TAB_STEP;
            boolean hovered = isInside(mouseX, mouseY, x - tw, ty, tw, RING_TAB_H);

            SpaceRingSideDrawer.Palette tabPal = active
                    ? MAIN_PALETTE
                    : new SpaceRingSideDrawer.Palette(
                            hovered ? 0xFF344249 : 0xFF273238,
                            0xFF4C5D65, 0xFF151C20, 0xFF0F1518,
                            0xFF283339, 0xFF172024, 0xFF5C6D75,
                            COL_ARCANITE_TEAL, COL_ARCANITE_GLOW, 0xFF162226
                    );

            SpaceRingSideDrawer.drawSideTabOrDrawerBox(g, tx, ty, tw, RING_TAB_H, true, active, tabPal);
            if (active) {
                // Glowing cyan indicator strip on the active ring tab's outer left rim (Option 2 highlight!)
                g.fill(tx + 1, ty + 2, tx + 3, ty + RING_TAB_H - 2, COL_ARCANITE_GLOW);
            }

            ItemStack tabStack = (this.minecraft != null && this.minecraft.player != null)
                    ? CurioRingHelper.getStackAt(this.minecraft.player, loc)
                    : ItemStack.EMPTY;
            int iconX = tx + (tw - 16) / 2 + (active ? 1 : 0);
            int iconY = ty + 3;
            if (!tabStack.isEmpty()) {
                g.renderItem(tabStack, iconX, iconY);
            } else {
                ArcaneScribingGlyphRenderer.drawScaledCenteredString(
                        g, this.font, "R" + (i + 1), tx + tw * 0.5F, ty + 7.5F, 0.78F, 0xFFFFFFFF, true
                );
            }

            if (hovered) {
                String slotDesc = loc.isWornAccessory()
                        ? ("Worn Ring Slot " + (loc.slotIndex() + 1))
                        : (loc.type() == CurioRingHelper.LocationType.OFF_HAND ? "Offhand Ring" : "Held / Inventory Ring");
                String name = tabStack.isEmpty() ? "Space Ring" : tabStack.getHoverName().getString();
                this.pendingCustomTooltip = List.of(
                        Component.literal("§b" + name),
                        Component.literal("§7Location: §f" + slotDesc),
                        Component.literal(active ? "§aCurrently Open" : "§eClick to switch (Costs 16 Mfum)")
                );
            }
        }
    }

    private void renderSideDrawerGroup(
            GuiGraphics g,
            List<DrawerLayout> layouts,
            boolean onLeft,
            int mouseX,
            int mouseY,
            float partialTick,
            SpaceRingState state,
            boolean fullyOpenPass
    ) {
        if (layouts.isEmpty()) return;
        int x = this.leftPos;
        int w = this.imageWidth;

        for (DrawerLayout dl : layouts) {
            if (dl.isFullyOpen() != fullyOpenPass) continue;

            SpaceRingSideDrawer d = dl.drawer();
            SpaceRingSideDrawer.Palette pal = d.palette();

            if (!dl.isExpandedOrAnimating()) {
                // Tucked compact side tab
                boolean hov = isInside(mouseX, mouseY, dl.boxX(), dl.boxY(), dl.boxW(), dl.boxH());
                SpaceRingSideDrawer.Palette tabPal = hov
                        ? new SpaceRingSideDrawer.Palette(
                                SpaceRingSideDrawer.lightenArgb(pal.body(), 14),
                                pal.highlight(), pal.shadow(), pal.outline(),
                                pal.slotWell(), pal.slotShadow(), pal.slotHighlight(),
                                pal.handleBase(), pal.handleHighlight(), pal.handleShadow()
                        )
                        : pal;
                SpaceRingSideDrawer.drawSideTabOrDrawerBox(
                        g, dl.boxX(), dl.boxY(), dl.boxW(), dl.boxH(), onLeft, false, tabPal
                );

                // Slim mini pull-lip on outer edge + 16x16 icon
                int lipX = onLeft ? (dl.boxX() + 2) : (dl.boxX() + dl.boxW() - 5);
                g.fill(lipX, dl.boxY() + 5, lipX + 2, dl.boxY() + dl.boxH() - 5, pal.handleBase());
                g.fill(lipX, dl.boxY() + 5, lipX + 1, dl.boxY() + dl.boxH() - 5, pal.handleHighlight());

                int iconX = onLeft ? (dl.boxX() + 6) : (dl.boxX() + 3);
                int iconY = dl.boxY() + 4;
                d.renderTabIcon(g, iconX, iconY, this, state);

                if (hov) {
                    this.pendingCustomTooltip = d.getTabTooltip(this, state, false);
                }
            } else {
                // Sliding or fully-open drawer
                boolean useScissor = !dl.isFullyOpen();
                if (useScissor) {
                    if (onLeft) {
                        g.enableScissor(0, 0, x, this.height);
                    } else {
                        g.enableScissor(x + w, 0, this.width, this.height);
                    }
                }

                SpaceRingSideDrawer.drawSideTabOrDrawerBox(
                        g, dl.slideDrawX(), dl.boxY(), dl.drawW(), dl.drawH(),
                        onLeft, dl.isFullyOpen(), pal
                );

                boolean handleHov = isInside(mouseX, mouseY, dl.handleX() - 2, dl.boxY(), 9, dl.drawH());
                SpaceRingSideDrawer.drawGroovedPullHandle(
                        g, dl.handleX(), dl.handleY(), dl.handleH(), pal, handleHov
                );
                if (handleHov) {
                    this.pendingCustomTooltip = d.getTabTooltip(this, state, true);
                }

                // Mask mouse hover inside drawer contents while still mid-slide
                int effMx = dl.isFullyOpen() ? mouseX : -9999;
                int effMy = dl.isFullyOpen() ? mouseY : -9999;
                d.renderContents(g, dl.contentX(), dl.contentY(), effMx, effMy, partialTick, this, state);

                // While filter_sort is mid-slide, render the search text preview inside the scissored well
                if (!dl.isFullyOpen() && "filter_sort".equals(d.id())) {
                    String previewTxt = this.searchFilter.isEmpty() ? "Search..." : this.searchBox.getValue();
                    int col = this.searchFilter.isEmpty() ? 0xFF7A8B92 : 0xFFE6FAFC;
                    ArcaneScribingGlyphRenderer.drawScaledString(
                            g, this.font, previewTxt, dl.contentX() + 13.0F, dl.contentY() + 3.5F, 0.85F, col, false
                    );
                }

                if (useScissor) {
                    g.disableScissor();
                }
            }
        }
    }

    private void renderStorageGridAndScrollbar(
            GuiGraphics g,
            int x,
            int y,
            int mouseX,
            int mouseY,
            SpaceRingState state
    ) {
        int gridX = x + SpaceRingMenu.GRID_LEFT;
        int gridY = y + SpaceRingMenu.GRID_TOP;
        int totalSlots = state.slotCount();

        for (int r = 0; r < SpaceRingMenu.VISIBLE_ROWS; r++) {
            for (int c = 0; c < SpaceRingMenu.COLS; c++) {
                int vSlot = (this.scrollRow + r) * SpaceRingMenu.COLS + c;
                int sx = gridX + c * 18;
                int sy = gridY + r * 18;

                if (vSlot < totalSlots) {
                    boolean hov = isInside(mouseX, mouseY, sx, sy, 18, 18);
                    SpaceRingState.StoredEntry entry = state.getEntryAt(vSlot);
                    boolean matchesSearch = this.searchFilter.isEmpty()
                            || (!entry.isEmpty() && entry.template().getHoverName().getString()
                                    .toLowerCase(Locale.ROOT).contains(this.searchFilter));

                    SpaceRingSideDrawer.drawRecessedSlot(g, sx, sy, 18, MAIN_PALETTE, hov);
                    if (!this.searchFilter.isEmpty() && !entry.isEmpty() && matchesSearch) {
                        g.fill(sx, sy, sx + 18, sy + 1, 0xFFFDE047);
                        g.fill(sx, sy + 17, sx + 18, sy + 18, 0xFFFDE047);
                        g.fill(sx, sy, sx + 1, sy + 18, 0xFFFDE047);
                        g.fill(sx + 17, sy, sx + 18, sy + 18, 0xFFFDE047);
                    }

                    if (!entry.isEmpty()) {
                        g.renderItem(entry.template(), sx + 1, sy + 1);
                        g.renderItemDecorations(this.font, entry.template(), sx + 1, sy + 1, "");

                        if (entry.count() > 1) {
                            String cntText = SpaceRingHelper.formatCompactCount(entry.count());
                            float scale = entry.count() >= 100 ? 0.65F : 0.78F;
                            float tw = this.font.width(cntText) * scale;
                            ArcaneScribingGlyphRenderer.drawScaledString(
                                    g, this.font, cntText,
                                    sx + 16.8F - tw, sy + 17.0F - (8.0F * scale),
                                    scale, entry.count() > 64 ? 0xFF67E8F9 : 0xFFFFFFFF, true
                            );
                        }

                        if (!matchesSearch) {
                            g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xAA0C1216);
                        }
                    }

                    if (hov) {
                        this.hoveredVirtualSlot = vSlot;
                        if (!entry.isEmpty() && this.menu.getCarried().isEmpty() && this.minecraft != null) {
                            List<Component> lines = new ArrayList<>(Screen.getTooltipFromItem(this.minecraft, entry.template()));
                            String formattedCount = NumberFormat.getIntegerInstance(Locale.US).format(entry.count());
                            String formattedMax = NumberFormat.getIntegerInstance(Locale.US).format(state.getMaxCountForItem(entry.template()));
                            lines.add(Component.literal("Stored: " + formattedCount + " / " + formattedMax)
                                    .withStyle(ChatFormatting.AQUA));
                            this.pendingCustomTooltip = lines;
                        }
                    }
                } else {
                    // Uninfused slot cell beyond state.slotCount()
                    g.fill(sx, sy, sx + 18, sy + 18, 0xFF202A2F);
                    g.fill(sx, sy, sx + 17, sy + 1, 0xFF151C1F);
                    g.fill(sx, sy, sx + 1, sy + 17, 0xFF151C1F);
                    g.fill(sx + 1, sy + 17, sx + 18, sy + 18, 0xFF344249);
                    g.fill(sx + 17, sy + 1, sx + 18, sy + 18, 0xFF344249);
                }
            }
        }

        // Recessed 3D Scrollbar (x + 174, y + 18, 12 x 108)
        int sbX = x + 174;
        int sbY = gridY;
        int sbH = SpaceRingMenu.VISIBLE_ROWS * 18;
        int maxScroll = getMaxScrollRow();

        g.fill(sbX, sbY, sbX + 12, sbY + sbH, 0xFF1F292E);
        g.fill(sbX, sbY, sbX + 11, sbY + 1, 0xFF12181B);
        g.fill(sbX, sbY, sbX + 1, sbY + sbH - 1, 0xFF12181B);
        g.fill(sbX + 1, sbY + sbH - 1, sbX + 12, sbY + sbH, 0xFF5C6D75);
        g.fill(sbX + 11, sbY + 1, sbX + 12, sbY + sbH, 0xFF5C6D75);

        int knobH = maxScroll == 0
                ? (sbH - 2)
                : Math.max(18, (sbH - 2) * SpaceRingMenu.VISIBLE_ROWS / (SpaceRingMenu.VISIBLE_ROWS + maxScroll));
        int knobY = sbY + 1 + (maxScroll == 0
                ? 0
                : Math.round(((float) this.scrollRow / (float) maxScroll) * (sbH - 2 - knobH)));

        boolean sbHov = isInside(mouseX, mouseY, sbX, knobY, 12, knobH);
        int thumbBody = maxScroll == 0
                ? 0xFF2D3B42
                : (this.draggingScrollbar || sbHov ? COL_ARCANITE_CYAN : COL_ARCANITE_TEAL);
        int thumbHi = maxScroll == 0 ? 0xFF43535B : COL_ARCANITE_GLOW;
        int thumbSh = 0xFF152024;

        g.fill(sbX + 1, knobY, sbX + 11, knobY + knobH, thumbBody);
        g.fill(sbX + 1, knobY, sbX + 10, knobY + 1, thumbHi);
        g.fill(sbX + 1, knobY, sbX + 2, knobY + knobH - 1, thumbHi);
        g.fill(sbX + 2, knobY + knobH - 1, sbX + 11, knobY + knobH, thumbSh);
        g.fill(sbX + 10, knobY + 1, sbX + 11, knobY + knobH, thumbSh);

        // 3 horizontal grip lines on thumb
        int mid = knobY + knobH / 2;
        g.fill(sbX + 3, mid - 2, sbX + 9, mid - 1, thumbSh);
        g.fill(sbX + 3, mid, sbX + 9, mid + 1, thumbSh);
        g.fill(sbX + 3, mid + 2, sbX + 9, mid + 3, thumbSh);
    }

    private void renderLockedSealPanel(
            GuiGraphics g,
            int x,
            int y,
            int w,
            int mouseX,
            int mouseY,
            SpaceRingState state
    ) {
        int boxX = x + 8;
        int boxY = y + 18;
        int boxW = w - 16;
        int boxH = 108;

        int sealLevel = this.menu.getSealedLevel();
        boolean tier10 = sealLevel >= 10;
        int sealBorder = tier10 ? 0xFFDC2626 : 0xFFD4AF37;

        ArcaneScribingGlyphRenderer.drawBeveledBox(g, boxX, boxY, boxW, boxH, 0xF2151B20, sealBorder, 0x33FFFBEB);

        String roman = SpaceRingHelper.toRoman(Math.max(1, sealLevel));
        String owner = state.ownerName().isEmpty() ? "Another Arkanist" : state.ownerName();

        ArcaneScribingGlyphRenderer.drawScaledCenteredString(
                g, this.font, "✦ SEALED SPACE RING (" + roman + ") ✦",
                x + w * 0.5F, boxY + 9.0F, 0.90F, tier10 ? 0xFFF87171 : 0xFFFDE047, true
        );
        ArcaneScribingGlyphRenderer.drawScaledCenteredString(
                g, this.font, "Bound To: " + owner,
                x + w * 0.5F, boxY + 23.0F, 0.82F, 0xFFE2E8F0, true
        );
        ArcaneScribingGlyphRenderer.drawScaledCenteredString(
                g, this.font, "Ring Capacity: " + state.slotCount() + " Slots (Max Stack " + state.stackLimitFor64() + ")",
                x + w * 0.5F, boxY + 36.0F, 0.72F, 0xFF67E8F9, false
        );

        if (tier10) {
            ArcaneScribingGlyphRenderer.drawScaledCenteredString(
                    g, this.font, "Tier 10 Liminal Seal — Cannot Be Unsealed",
                    x + w * 0.5F, boxY + 54.0F, 0.78F, 0xFFF87171, true
            );
            ArcaneScribingGlyphRenderer.drawScaledCenteredString(
                    g, this.font, "No higher stage of Materia exists beyond Tier 10.",
                    x + w * 0.5F, boxY + 66.0F, 0.68F, 0xFF94A3B8, false
            );

            int btnW = 122;
            int btnX = x + (w - btnW) / 2;
            int btnY = boxY + 82;
            ArcaneScribingGlyphRenderer.drawBeveledBox(g, btnX, btnY, btnW, 18, 0xFF2A1215, 0xFF7F1D1D, 0x22000000);
            ArcaneScribingGlyphRenderer.drawScaledCenteredString(
                    g, this.font, "Permanently Sealed", btnX + btnW * 0.5F, btnY + 5.5F, 0.78F, 0xFF9CA3AF, false
            );
        } else {
            int reqTier = sealLevel + 1;
            String reqStage = SpaceRingHelper.getMateriaStageName(reqTier);
            boolean canAfford = this.minecraft != null && this.minecraft.player != null
                    && SpaceRingHelper.tryConsumeHigherTierMateriaToUnseal(this.minecraft.player, sealLevel, true);

            ArcaneScribingGlyphRenderer.drawScaledCenteredString(
                    g, this.font, "Requires Tier " + reqTier + "+ (" + reqStage + ")",
                    x + w * 0.5F, boxY + 53.0F, 0.76F, canAfford ? 0xFF4ADE80 : 0xFFFBBF24, true
            );
            ArcaneScribingGlyphRenderer.drawScaledCenteredString(
                    g, this.font, "Breaking the seal removes the Sealed enchantment.",
                    x + w * 0.5F, boxY + 65.0F, 0.68F, 0xFFCBD5E1, false
            );

            int btnW = 122;
            int btnX = x + (w - btnW) / 2;
            int btnY = boxY + 82;
            boolean hov = isInside(mouseX, mouseY, btnX, btnY, btnW, 18);
            int btnBg = canAfford ? (hov ? 0xFF15803D : 0xFF14532D) : (hov ? 0xFF3F2E18 : 0xFF291F12);
            int btnBorder = canAfford ? (hov ? 0xFF86EFAC : 0xFF4ADE80) : 0xFF92400E;

            ArcaneScribingGlyphRenderer.drawBeveledBox(g, btnX, btnY, btnW, 18, btnBg, btnBorder, 0x33FFFFFF);
            ArcaneScribingGlyphRenderer.drawScaledCenteredString(
                    g, this.font, "✦ Break Seal ✦",
                    btnX + btnW * 0.5F, btnY + 5.5F, 0.82F,
                    canAfford ? 0xFFFFFFFF : 0xFFFDE68A, true
            );

            if (hov) {
                this.pendingCustomTooltip = List.of(
                        Component.literal("§6Break Sealed " + roman + " Lock"),
                        Component.literal("§7Requires: §bTier " + reqTier + "+ (" + reqStage + ")"),
                        Component.literal(canAfford
                                ? "§aClick to drain higher-tier Materia and remove Sealed!"
                                : "§cCarry a filled Tier " + reqTier + "+ Materia Cell in your inventory to unseal.")
                );
            }
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g, mouseX, mouseY, partialTick);
        super.render(g, mouseX, mouseY, partialTick);

        if (this.hoveredSlot != null && this.hoveredSlot.hasItem()) {
            this.renderTooltip(g, mouseX, mouseY);
        } else if (this.pendingCustomTooltip != null) {
            ArcaneScribingGlyphRenderer.drawGildedTooltipBox(
                    g, this.font, this.pendingCustomTooltip, mouseX, mouseY, this.width, this.height
            );
        }
    }

    private void toggleSideDrawer(SpaceRingSideDrawer target, SpaceRingState state) {
        SpaceRingSideDrawer.Side side = target.side();
        String curId = getOpenDrawerId(side);
        if (target.id().equals(curId)) {
            setOpenDrawerId(side, null);
            target.onOpenStateChanged(false, this);
            playUiClick(0.95F);
        } else {
            if (curId != null) {
                for (SpaceRingSideDrawer d : SpaceRingSideDrawer.getAvailableDrawers(side, this.menu, state)) {
                    if (d.id().equals(curId)) {
                        d.onOpenStateChanged(false, this);
                    }
                }
            }
            setOpenDrawerId(side, target.id());
            target.onOpenStateChanged(true, this);
            playUiClick(1.18F);
        }
    }

    private boolean handleDrawerListClick(
            List<DrawerLayout> layouts,
            double mx,
            double my,
            int btn,
            boolean shift,
            SpaceRingState state
    ) {
        for (DrawerLayout dl : layouts) {
            if (!isInside(mx, my, dl.boxX(), dl.boxY(), dl.boxW(), dl.boxH())) {
                continue;
            }
            if (!dl.isExpandedOrAnimating()) {
                // Clicked tucked tab -> slide open!
                toggleSideDrawer(dl.drawer(), state);
                return true;
            }
            // Clicked grooved pull-handle on outer rim -> slide closed!
            if (isInside(mx, my, dl.handleX() - 3, dl.boxY(), 11, dl.drawH())) {
                toggleSideDrawer(dl.drawer(), state);
                return true;
            }
            // Delegate interior clicks when open
            if (dl.isFullyOpen() && dl.drawer().mouseClicked(mx, my, dl.contentX(), dl.contentY(), btn, shift, this, state)) {
                return true;
            }
            // Let EditBox handle clicks inside searchBox
            if (this.searchBox != null && this.searchBox.visible && this.searchBox.isMouseOver(mx, my)) {
                return super.mouseClicked(new MouseButtonEvent(mx, my, new net.minecraft.client.input.MouseButtonInfo(btn, shift ? GLFW.GLFW_MOD_SHIFT : 0)), false);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        int btn = event.button();
        boolean shift = event.hasShiftDown();

        int x = this.leftPos;
        int y = this.topPos;
        int w = this.imageWidth;
        SpaceRingState state = this.menu.getCurrentState();

        // 1. Top-Left Worn/Held Ring Switcher Tabs
        List<CurioRingHelper.RingLocation> tabs = this.menu.getRingTabs();
        if (tabs.size() > 1) {
            for (int i = 0; i < tabs.size(); i++) {
                boolean active = (i == this.menu.getActiveTabIndex());
                int tw = active ? RING_TAB_W_ACTIVE : RING_TAB_W_INACTIVE;
                int ty = y + 10 + i * RING_TAB_STEP;
                if (isInside(mx, my, x - tw, ty, tw, RING_TAB_H)) {
                    if (!active) {
                        sendRingAction(SpaceRingActionPayload.ACTION_SWITCH_RING_TAB, i, btn, shift, 0);
                        playUiClick(1.15F);
                    }
                    return true;
                }
            }
        }

        // 2. Left & Right Sliding Drawers (allow EditBox click first if active)
        if (this.searchBox != null && this.searchBox.visible && this.searchBox.isMouseOver(mx, my)) {
            this.setFocused(this.searchBox);
            this.searchBox.setFocused(true);
            return this.searchBox.mouseClicked(event, doubleClick);
        } else if (this.searchBox != null && this.searchBox.isFocused()) {
            this.searchBox.setFocused(false);
        }

        if (handleDrawerListClick(computeSideLayouts(SpaceRingSideDrawer.Side.LEFT, state), mx, my, btn, shift, state)) {
            return true;
        }
        if (handleDrawerListClick(computeSideLayouts(SpaceRingSideDrawer.Side.RIGHT, state), mx, my, btn, shift, state)) {
            return true;
        }

        // 3. Locked View: "Break Seal" button
        if (this.menu.isLockedView()) {
            if (this.menu.getSealedLevel() > 0 && this.menu.getSealedLevel() < 10) {
                int btnW = 122;
                int btnX = x + (w - btnW) / 2;
                int btnY = y + 18 + 82;
                if (isInside(mx, my, btnX, btnY, btnW, 18)) {
                    sendRingAction(SpaceRingActionPayload.ACTION_BREAK_SEAL, 0, btn, shift, 0);
                    playUiClick(1.0F);
                    return true;
                }
            }
            return super.mouseClicked(event, doubleClick);
        }

        // 4. Scrollbar
        int sbX = x + 174;
        int sbY = y + SpaceRingMenu.GRID_TOP;
        int sbH = SpaceRingMenu.VISIBLE_ROWS * 18;
        if (isInside(mx, my, sbX, sbY, 12, sbH) && getMaxScrollRow() > 0) {
            this.draggingScrollbar = true;
            updateScrollFromMouse(my);
            return true;
        }

        // 5. Always-Visible 6x9 Storage Grid Virtual Slot Clicks
        int gridX = x + SpaceRingMenu.GRID_LEFT;
        int gridY = y + SpaceRingMenu.GRID_TOP;
        if (isInside(mx, my, gridX, gridY, SpaceRingMenu.COLS * 18, SpaceRingMenu.VISIBLE_ROWS * 18)) {
            int col = (int) ((mx - gridX) / 18.0D);
            int row = (int) ((my - gridY) / 18.0D);
            int vSlot = (this.scrollRow + row) * SpaceRingMenu.COLS + col;
            if (vSlot >= 0 && vSlot < state.slotCount() && (btn == 0 || btn == 1)) {
                sendRingAction(SpaceRingActionPayload.ACTION_CLICK_VIRTUAL_SLOT, vSlot, btn, shift, 0);
                return true;
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (this.draggingScrollbar) {
            updateScrollFromMouse(event.y());
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.draggingScrollbar) {
            this.draggingScrollbar = false;
            return true;
        }
        return super.mouseReleased(event);
    }

    private void updateScrollFromMouse(double mouseY) {
        int maxScroll = getMaxScrollRow();
        if (maxScroll <= 0) {
            this.scrollRow = 0;
            return;
        }
        int sbY = this.topPos + SpaceRingMenu.GRID_TOP;
        int sbH = SpaceRingMenu.VISIBLE_ROWS * 18;
        float t = Mth.clamp((float) ((mouseY - sbY) / (double) sbH), 0.0F, 1.0F);
        this.scrollRow = Mth.clamp(Math.round(t * maxScroll), 0, maxScroll);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (!this.menu.isLockedView() && scrollY != 0.0D) {
            int maxScroll = getMaxScrollRow();
            if (maxScroll > 0) {
                int delta = scrollY > 0 ? -1 : 1;
                this.scrollRow = Mth.clamp(this.scrollRow + delta, 0, maxScroll);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.searchBox != null && this.searchBox.visible && this.searchBox.isFocused()) {
            if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
                this.searchBox.setFocused(false);
                return true;
            }
            if (this.searchBox.keyPressed(event)) {
                return true;
            }
            if (this.minecraft != null && this.minecraft.options.keyInventory.matches(event)) {
                return true;
            }
        }

        if (!this.menu.isLockedView()
                && this.hoveredVirtualSlot >= 0
                && this.minecraft != null) {
            if (this.minecraft.options.keyDrop.matches(event)) {
                sendRingAction(SpaceRingActionPayload.ACTION_DROP_VIRTUAL_SLOT,
                        this.hoveredVirtualSlot, 0, false, event.hasControlDown() ? 1 : 0);
                return true;
            }
            for (int hb = 0; hb < 9; hb++) {
                if (this.minecraft.options.keyHotbarSlots[hb].matches(event)) {
                    sendRingAction(SpaceRingActionPayload.ACTION_HOTBAR_SWAP_VIRTUAL_SLOT,
                            this.hoveredVirtualSlot, 0, false, hb);
                    return true;
                }
            }
        }

        return super.keyPressed(event);
    }

    public void sendRingAction(int actionType, int slotOrTab, int mouseBtn, boolean shift, int extra) {
        NetworkManager.sendToServer(new SpaceRingActionPayload(
                this.menu.containerId,
                actionType,
                slotOrTab,
                mouseBtn,
                shift,
                extra
        ));
    }

    public void playUiClick(float pitch) {
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.45F, pitch);
        }
    }

    public static boolean isInside(double mx, double my, int rx, int ry, int rw, int rh) {
        return mx >= rx && mx < rx + rw && my >= ry && my < ry + rh;
    }
}
