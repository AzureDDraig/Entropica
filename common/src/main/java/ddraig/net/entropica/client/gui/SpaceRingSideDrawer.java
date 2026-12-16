package ddraig.net.entropica.client.gui;

import ddraig.net.entropica.component.SpaceRingState;
import ddraig.net.entropica.inventory.SpaceRingMenu;
import ddraig.net.entropica.network.SpaceRingActionPayload;
import ddraig.net.entropica.util.SpaceRingHelper;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Modular, extensible slide-out side-drawer API for {@link SpaceRingScreen}.
 * <p>
 * New left- or right-edge tabs can be added down the line simply by calling
 * {@link #register(SpaceRingSideDrawer)} with a new implementation—tab stacking,
 * smooth scissor-clipped slide animations, pull-handles, cursor-drop protection,
 * and JEI exclusion bounds automatically adapt.
 */
public interface SpaceRingSideDrawer {

    int TAB_WIDTH = 25;
    int TAB_HEIGHT = 24;
    int TAB_GAP = 3;

    enum Side {
        LEFT,
        RIGHT
    }

    /**
     * Color palette for a drawer's beveled Minecraft stone/metal panel, recessed slots, and grooved pull-handle.
     */
    record Palette(
            int body,
            int highlight,
            int shadow,
            int outline,
            int slotWell,
            int slotShadow,
            int slotHighlight,
            int handleBase,
            int handleHighlight,
            int handleShadow
    ) {
        /** Forged Arcanite Dark-Stone palette with glowing cyan pull-handle (verified from arcanite_ingot.png). */
        public static final Palette ARCANITE_DARK_STONE = new Palette(
                0xFF3A474E, // body
                0xFF5C6D75, // top/left 2px bevel highlight
                0xFF1D262B, // bottom/right 2px bevel shadow
                0xFF0F1518, // 1px outer outline
                0xFF283339, // slot well
                0xFF172024, // slot top/left inner shadow
                0xFF5C6D75, // slot bottom/right inner highlight
                0xFF438083, // grooved handle metal base
                0xFF22F5F4, // grooved handle highlight
                0xFF162226  // grooved handle shadow
        );

        /** Ghostly Silver Eidolite palette with pale silver pull-handle (verified from eidolite_ingot.png). */
        public static final Palette EIDOLITE_SILVER = new Palette(
                0xFF9FB0B0, // body
                0xFFD8E6E6, // top/left 2px bevel highlight
                0xFF4D5E60, // bottom/right 2px bevel shadow
                0xFF0F1518, // 1px outer outline
                0xFF748587, // slot well
                0xFF364345, // slot top/left inner shadow
                0xFFDCEAEA, // slot bottom/right inner highlight
                0xFFBAC8C8, // grooved handle metal base
                0xFFF4FAFA, // grooved handle highlight
                0xFF475759  // grooved handle shadow
        );
    }

    String id();

    Side side();

    Palette palette();

    int openWidth();

    int openHeight();

    boolean isAvailable(SpaceRingMenu menu, SpaceRingState state);

    void renderTabIcon(GuiGraphics g, int iconX, int iconY, SpaceRingScreen screen, SpaceRingState state);

    List<Component> getTabTooltip(SpaceRingScreen screen, SpaceRingState state, boolean isOpen);

    void renderContents(
            GuiGraphics g,
            int contentX,
            int contentY,
            int mouseX,
            int mouseY,
            float partialTick,
            SpaceRingScreen screen,
            SpaceRingState state
    );

    boolean mouseClicked(
            double mouseX,
            double mouseY,
            int contentX,
            int contentY,
            int button,
            boolean shift,
            SpaceRingScreen screen,
            SpaceRingState state
    );

    default void onOpenStateChanged(boolean open, SpaceRingScreen screen) {
    }

    // =========================================================================
    // EXTENSIBLE DRAWER REGISTRY
    // =========================================================================

    List<SpaceRingSideDrawer> REGISTRY = new CopyOnWriteArrayList<>();

    static void register(SpaceRingSideDrawer drawer) {
        REGISTRY.removeIf(existing -> existing.id().equals(drawer.id()));
        REGISTRY.add(drawer);
    }

    static List<SpaceRingSideDrawer> getRegisteredDrawers() {
        ensureDefaultsRegistered();
        return Collections.unmodifiableList(REGISTRY);
    }

    static List<SpaceRingSideDrawer> getAvailableDrawers(Side side, SpaceRingMenu menu, SpaceRingState state) {
        ensureDefaultsRegistered();
        List<SpaceRingSideDrawer> out = new ArrayList<>();
        for (SpaceRingSideDrawer d : REGISTRY) {
            if (d.side() == side && d.isAvailable(menu, state)) {
                out.add(d);
            }
        }
        return out;
    }

    static void ensureDefaultsRegistered() {
        if (!REGISTRY.isEmpty()) return;
        register(new FilterSortDrawer());
        register(new EidolicCrafterDrawer());
        register(new EidolicFurnaceDrawer());
    }

    // =========================================================================
    // SHARED MINECRAFT PIXEL-ART GUI PRIMITIVES
    // =========================================================================

    static void drawMcStonePanel(GuiGraphics g, int x, int y, int w, int h, Palette p) {
        // Subtle drop shadow
        g.fill(x + 2, y + 3, x + w + 2, y + h + 2, 0x55000000);

        // Rounded 1px outer outline
        g.fill(x + 2, y, x + w - 2, y + 1, p.outline());
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, p.outline());
        g.fill(x, y + 2, x + 1, y + h - 2, p.outline());
        g.fill(x + w - 1, y + 2, x + w, y + h - 2, p.outline());
        g.fill(x + 1, y + 1, x + 2, y + 2, p.outline());
        g.fill(x + w - 2, y + 1, x + w - 1, y + 2, p.outline());
        g.fill(x + 1, y + h - 2, x + 2, y + h - 1, p.outline());
        g.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, p.outline());

        // Main stone interior
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, p.body());
        // Corner outline pixels kept crisp
        g.fill(x + 1, y + 1, x + 2, y + 2, p.outline());
        g.fill(x + w - 2, y + 1, x + w - 1, y + 2, p.outline());
        g.fill(x + 1, y + h - 2, x + 2, y + h - 1, p.outline());
        g.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, p.outline());

        // Top & left 2px bevel highlight
        g.fill(x + 2, y + 1, x + w - 2, y + 3, p.highlight());
        g.fill(x + 1, y + 2, x + 3, y + h - 2, p.highlight());

        // Bottom & right 2px bevel shadow
        g.fill(x + 3, y + h - 3, x + w - 2, y + h - 1, p.shadow());
        g.fill(x + w - 3, y + 3, x + w - 1, y + h - 2, p.shadow());

        // Neutral corner transitions
        g.fill(x + w - 3, y + 2, x + w - 2, y + 3, p.body());
        g.fill(x + 2, y + h - 3, x + 3, y + h - 2, p.body());
    }

    static void drawSideTabOrDrawerBox(
            GuiGraphics g,
            int x,
            int y,
            int w,
            int h,
            boolean onLeft,
            boolean seamlessJoin,
            Palette p
    ) {
        g.fill(x + 1, y + 2, x + w, y + h + 2, 0x55000000);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, p.body());

        if (onLeft) {
            g.fill(x + 2, y, x + w, y + 1, p.outline());
            g.fill(x + 2, y + h - 1, x + w, y + h, p.outline());
            g.fill(x, y + 2, x + 1, y + h - 2, p.outline());
            g.fill(x + 1, y + 1, x + 2, y + 2, p.outline());
            g.fill(x + 1, y + h - 2, x + 2, y + h - 1, p.outline());

            g.fill(x + 2, y + 1, x + w, y + 3, p.highlight());
            g.fill(x + 1, y + 2, x + 3, y + h - 2, p.highlight());
            g.fill(x + 2, y + h - 3, x + w, y + h - 1, p.shadow());

            if (seamlessJoin) {
                g.fill(x + w - 1, y + 1, x + w + 3, y + h - 1, p.body());
                g.fill(x + w - 1, y + 1, x + w + 3, y + 3, p.highlight());
                g.fill(x + w - 1, y + h - 3, x + w + 3, y + h - 1, p.shadow());
            } else {
                g.fill(x + w - 1, y + 1, x + w, y + h - 1, p.shadow());
            }
        } else {
            g.fill(x, y, x + w - 2, y + 1, p.outline());
            g.fill(x, y + h - 1, x + w - 2, y + h, p.outline());
            g.fill(x + w - 1, y + 2, x + w, y + h - 2, p.outline());
            g.fill(x + w - 2, y + 1, x + w - 1, y + 2, p.outline());
            g.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, p.outline());

            g.fill(x, y + 1, x + w - 2, y + 3, p.highlight());
            g.fill(x, y + h - 3, x + w - 2, y + h - 1, p.shadow());
            g.fill(x + w - 3, y + 2, x + w - 1, y + h - 2, p.shadow());

            if (seamlessJoin) {
                g.fill(x - 3, y + 1, x + 1, y + h - 1, p.body());
                g.fill(x - 3, y + 1, x, y + 3, p.highlight());
                g.fill(x - 3, y + h - 3, x, y + h - 1, p.shadow());
            } else {
                g.fill(x, y + 1, x + 1, y + h - 1, p.outline());
            }
        }
    }

    static void drawRecessedSlot(GuiGraphics g, int x, int y, int size, Palette p, boolean hovered) {
        int well = hovered ? lightenArgb(p.slotWell(), 18) : p.slotWell();
        g.fill(x, y, x + size, y + size, well);
        g.fill(x, y, x + size - 1, y + 1, p.slotShadow());
        g.fill(x, y, x + 1, y + size - 1, p.slotShadow());
        g.fill(x + 1, y + size - 1, x + size, y + size, p.slotHighlight());
        g.fill(x + size - 1, y + 1, x + size, y + size, p.slotHighlight());
        g.fill(x + size - 1, y, x + size, y + 1, well);
        g.fill(x, y + size - 1, x + 1, y + size, well);
        if (hovered) {
            g.fill(x + 1, y + 1, x + size - 1, y + size - 1, 0x3867E8F9);
        }
    }

    static void drawGroovedPullHandle(GuiGraphics g, int x, int y, int h, Palette p, boolean hovered) {
        int base = hovered ? lightenArgb(p.handleBase(), 24) : p.handleBase();
        g.fill(x, y, x + 5, y + h, 0xFF0E1418);
        g.fill(x + 1, y + 1, x + 4, y + h - 1, base);
        g.fill(x + 1, y + 1, x + 2, y + h - 1, p.handleHighlight());
        g.fill(x + 3, y + 1, x + 4, y + h - 1, p.handleShadow());
        for (int gy = y + 3; gy < y + h - 3; gy += 3) {
            g.fill(x + 2, gy, x + 3, gy + 1, p.handleShadow());
            g.fill(x + 2, gy + 1, x + 3, gy + 2, p.handleHighlight());
        }
    }

    static void drawMcButton(
            GuiGraphics g,
            Font font,
            int x,
            int y,
            int w,
            int h,
            String label,
            int body,
            int hi,
            int sh,
            int textCol,
            boolean textShadow,
            boolean hovered
    ) {
        int fill = hovered ? lightenArgb(body, 20) : body;
        int rimHi = hovered ? 0xFF67E8F9 : hi;
        g.fill(x, y, x + w, y + h, 0xFF0F1518);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
        g.fill(x + 1, y + 1, x + w - 2, y + 2, rimHi);
        g.fill(x + 1, y + 1, x + 2, y + h - 2, rimHi);
        g.fill(x + 2, y + h - 2, x + w - 1, y + h - 1, sh);
        g.fill(x + w - 2, y + 2, x + w - 1, y + h - 1, sh);

        ArcaneScribingGlyphRenderer.drawScaledCenteredString(
                g, font, label, x + w * 0.5F, y + (h - 6.0F) * 0.5F, 0.76F, textCol, textShadow
        );
    }

    static void drawPixelFilterIcon(GuiGraphics g, int x, int y) {
        g.fill(x + 2, y + 3, x + 14, y + 5, 0xFF22F5F4);
        g.fill(x + 4, y + 5, x + 12, y + 7, 0xFF438083);
        g.fill(x + 6, y + 7, x + 10, y + 9, 0xFF438083);
        g.fill(x + 7, y + 9, x + 9, y + 14, 0xFFD8E6E6);
    }

    static void drawPixelMagnifier(GuiGraphics g, int x, int y) {
        int c = 0xFF67E8F9;
        g.fill(x + 1, y, x + 4, y + 1, c);
        g.fill(x + 1, y + 4, x + 4, y + 5, c);
        g.fill(x, y + 1, x + 1, y + 4, c);
        g.fill(x + 4, y + 1, x + 5, y + 4, c);
        g.fill(x + 4, y + 4, x + 5, y + 5, c);
        g.fill(x + 5, y + 5, x + 7, y + 7, c);
    }

    static void drawProgressArrow(GuiGraphics g, int x, int y, float progress, int emptyCol, int fillCol) {
        // 16px wide pixel arrow shaft + 5px head = 21px total
        g.fill(x, y + 2, x + 14, y + 5, emptyCol);
        for (int i = 0; i < 5; i++) {
            g.fill(x + 14 + i, y + i, x + 15 + i, y + 7 - i, emptyCol);
        }
        int fw = Math.clamp(Math.round(progress * 19.0F), 0, 19);
        if (fw > 0) {
            g.fill(x, y + 2, x + Math.min(14, fw), y + 5, fillCol);
            for (int i = 0; i < 5; i++) {
                if (14 + i < fw) {
                    g.fill(x + 14 + i, y + i, x + 15 + i, y + 7 - i, fillCol);
                }
            }
        }
    }

    static void drawMateriaFlame(GuiGraphics g, int x, int y, boolean lit) {
        int outer = lit ? 0xFF159DAC : 0xFF566668;
        int mid = lit ? 0xFF22F5F4 : 0xFF6B7C7E;
        int core = lit ? 0xFFE6FFFF : 0xFF839496;
        g.fill(x + 1, y + 4, x + 7, y + 8, outer);
        g.fill(x + 2, y + 2, x + 6, y + 8, mid);
        g.fill(x + 3, y, x + 5, y + 3, mid);
        g.fill(x + 3, y + 5, x + 5, y + 8, core);
    }

    static int lightenArgb(int argb, int delta) {
        int a = (argb >>> 24) & 0xFF;
        int r = Math.clamp(((argb >>> 16) & 0xFF) + delta, 0, 255);
        int gr = Math.clamp(((argb >>> 8) & 0xFF) + delta, 0, 255);
        int b = Math.clamp((argb & 0xFF) + delta, 0, 255);
        return (a << 24) | (r << 16) | (gr << 8) | b;
    }

    // =========================================================================
    // BUILT-IN DRAWER 1 (LEFT): FILTER, SORT & QUICK-STASH (NO HEADER TEXT)
    // =========================================================================

    final class FilterSortDrawer implements SpaceRingSideDrawer {

        @Override
        public String id() {
            return "filter_sort";
        }

        @Override
        public Side side() {
            return Side.LEFT;
        }

        @Override
        public Palette palette() {
            return Palette.ARCANITE_DARK_STONE;
        }

        @Override
        public int openWidth() {
            return 108;
        }

        @Override
        public int openHeight() {
            return 44;
        }

        @Override
        public boolean isAvailable(SpaceRingMenu menu, SpaceRingState state) {
            return !menu.isLockedView();
        }

        @Override
        public void renderTabIcon(GuiGraphics g, int iconX, int iconY, SpaceRingScreen screen, SpaceRingState state) {
            drawPixelFilterIcon(g, iconX, iconY);
        }

        @Override
        public List<Component> getTabTooltip(SpaceRingScreen screen, SpaceRingState state, boolean isOpen) {
            return List.of(
                    Component.literal("§bFilter & Sort"),
                    Component.literal(isOpen ? "§7Click handle to close" : "§7Click to slide open search, sort & stash")
            );
        }

        @Override
        public void renderContents(
                GuiGraphics g,
                int contentX,
                int contentY,
                int mouseX,
                int mouseY,
                float partialTick,
                SpaceRingScreen screen,
                SpaceRingState state
        ) {
            // Recessed dark search box (90 x 14)
            int sbW = 90;
            int sbH = 14;
            g.fill(contentX, contentY, contentX + sbW, contentY + sbH, 0xFF141D21);
            g.fill(contentX, contentY, contentX + sbW - 1, contentY + 1, 0xFF0A0F12);
            g.fill(contentX, contentY, contentX + 1, contentY + sbH - 1, 0xFF0A0F12);
            g.fill(contentX + 1, contentY + sbH - 1, contentX + sbW, contentY + sbH, 0xFF5C6D75);
            g.fill(contentX + sbW - 1, contentY + 1, contentX + sbW, contentY + sbH, 0xFF5C6D75);
            drawPixelMagnifier(g, contentX + 3, contentY + 3);

            // Sync live EditBox coordinates (or render text directly while mid-slide)
            screen.syncSearchBoxPosition(contentX + 13, contentY + 3, 74, 10);

            // [Sort] & [Stash] beveled buttons side-by-side underneath
            int btnY = contentY + 18;
            boolean sortHov = SpaceRingScreen.isInside(mouseX, mouseY, contentX, btnY, 43, 14);
            drawMcButton(g, screen.getGuiFont(), contentX, btnY, 43, 14, "Sort",
                    0xFF2B4D54, 0xFF67E8F9, 0xFF142428, 0xFFE8FAFC, true, sortHov);
            if (sortHov) {
                screen.setPendingCustomTooltip(List.of(
                        Component.literal("§bSort & Merge"),
                        Component.literal("§7Combines stacks up to §f" + state.stackLimitFor64() + " §7and sorts A–Z.")
                ));
            }

            int stashX = contentX + 47;
            boolean stashHov = SpaceRingScreen.isInside(mouseX, mouseY, stashX, btnY, 43, 14);
            drawMcButton(g, screen.getGuiFont(), stashX, btnY, 43, 14, "Stash",
                    0xFF2B4D54, 0xFF67E8F9, 0xFF142428, 0xFFE8FAFC, true, stashHov);
            if (stashHov) {
                screen.setPendingCustomTooltip(List.of(
                        Component.literal("§bQuick-Stash"),
                        Component.literal("§7• §fClick§7: Stash matching items from inventory"),
                        Component.literal("§7• §eShift-Click§7: Stash all main-inventory items")
                ));
            }
        }

        @Override
        public boolean mouseClicked(
                double mouseX,
                double mouseY,
                int contentX,
                int contentY,
                int button,
                boolean shift,
                SpaceRingScreen screen,
                SpaceRingState state
        ) {
            int btnY = contentY + 18;
            if (SpaceRingScreen.isInside(mouseX, mouseY, contentX, btnY, 43, 14)) {
                screen.sendRingAction(SpaceRingActionPayload.ACTION_SORT_STORAGE, 0, button, shift, 0);
                screen.playUiClick(1.15F);
                return true;
            }
            if (SpaceRingScreen.isInside(mouseX, mouseY, contentX + 47, btnY, 43, 14)) {
                screen.sendRingAction(SpaceRingActionPayload.ACTION_QUICK_DEPOSIT, 0, button, shift, 0);
                screen.playUiClick(1.1F);
                return true;
            }
            return false;
        }

        @Override
        public void onOpenStateChanged(boolean open, SpaceRingScreen screen) {
            if (!open) {
                screen.unfocusSearchBox();
            }
        }
    }

    // =========================================================================
    // BUILT-IN DRAWER 2 (RIGHT): EIDOLIC 3x3 AUTO-CRAFTER (NO HEADER TEXT)
    // =========================================================================

    final class EidolicCrafterDrawer implements SpaceRingSideDrawer {

        private static final ItemStack ICON = new ItemStack(Items.CRAFTING_TABLE);

        @Override
        public String id() {
            return "eidolic_crafter";
        }

        @Override
        public Side side() {
            return Side.RIGHT;
        }

        @Override
        public Palette palette() {
            return Palette.EIDOLITE_SILVER;
        }

        @Override
        public int openWidth() {
            return 114;
        }

        @Override
        public int openHeight() {
            return 84;
        }

        @Override
        public boolean isAvailable(SpaceRingMenu menu, SpaceRingState state) {
            return !menu.isLockedView() && state.hasEidolicCrafter();
        }

        @Override
        public void renderTabIcon(GuiGraphics g, int iconX, int iconY, SpaceRingScreen screen, SpaceRingState state) {
            g.renderItem(ICON, iconX, iconY);
        }

        @Override
        public List<Component> getTabTooltip(SpaceRingScreen screen, SpaceRingState state, boolean isOpen) {
            return List.of(
                    Component.literal("§fAuto-Crafter"),
                    Component.literal("§7Refills ingredients directly from ring storage")
            );
        }

        @Override
        public void renderContents(
                GuiGraphics g,
                int contentX,
                int contentY,
                int mouseX,
                int mouseY,
                float partialTick,
                SpaceRingScreen screen,
                SpaceRingState state
        ) {
            Palette p = palette();
            SpaceRingMenu menu = screen.getMenu();
            Font font = screen.getGuiFont();

            // 3x3 Crafting Grid (54 x 54)
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    int idx = r * 3 + c;
                    int sx = contentX + c * 18;
                    int sy = contentY + r * 18;
                    boolean hov = SpaceRingScreen.isInside(mouseX, mouseY, sx, sy, 18, 18);
                    drawRecessedSlot(g, sx, sy, 18, p, hov);

                    ItemStack stack = menu.getCraftSlotItem(idx);
                    if (!stack.isEmpty()) {
                        g.renderItem(stack, sx + 1, sy + 1);
                        g.renderItemDecorations(font, stack, sx + 1, sy + 1);
                        if (hov && menu.getCarried().isEmpty() && screen.getMinecraftInstance() != null) {
                            screen.setPendingCustomTooltip(Screen.getTooltipFromItem(screen.getMinecraftInstance(), stack));
                        }
                    }
                }
            }

            // Arrow -> Output Result Slot (20 x 20)
            ItemStack preview = menu.getCraftResultPreview();
            drawProgressArrow(g, contentX + 55, contentY + 23, preview.isEmpty() ? 0.0F : 1.0F, 0xFF5D6F71, 0xFF159DAC);

            int outX = contentX + 75;
            int outY = contentY + 17;
            boolean outHov = SpaceRingScreen.isInside(mouseX, mouseY, outX, outY, 20, 20);
            drawRecessedSlot(g, outX, outY, 20, p, outHov);
            if (!preview.isEmpty()) {
                g.renderItem(preview, outX + 2, outY + 2);
                g.renderItemDecorations(font, preview, outX + 2, outY + 2);
                if (outHov && screen.getMinecraftInstance() != null) {
                    List<Component> tip = new ArrayList<>(Screen.getTooltipFromItem(screen.getMinecraftInstance(), preview));
                    tip.add(Component.literal("§aClick to craft 1 • Shift-Click to craft stack"));
                    screen.setPendingCustomTooltip(tip);
                }
            }

            // [Stack] & [Clear] Buttons below grid
            int btnY = contentY + 58;
            boolean stackHov = SpaceRingScreen.isInside(mouseX, mouseY, contentX, btnY, 46, 13);
            drawMcButton(g, font, contentX, btnY, 46, 13, "Stack",
                    0xFF346A6E, 0xFF67E8F9, 0xFF193336, 0xFFFFFFFF, true, stackHov);
            if (stackHov) {
                screen.setPendingCustomTooltip(List.of(
                        Component.literal("§bCraft Full Stack"),
                        Component.literal("§7Auto-pulls matching ingredients from your Space Ring.")
                ));
            }

            int clrX = contentX + 49;
            boolean clrHov = SpaceRingScreen.isInside(mouseX, mouseY, clrX, btnY, 46, 13);
            drawMcButton(g, font, clrX, btnY, 46, 13, "Clear",
                    0xFF7D8E90, 0xFFE2EFEF, 0xFF3E4B4D, 0xFF162024, false, clrHov);
            if (clrHov) {
                screen.setPendingCustomTooltip(List.of(
                        Component.literal("§fClear Grid"),
                        Component.literal("§7Returns items in the 3×3 grid back into the ring.")
                ));
            }
        }

        @Override
        public boolean mouseClicked(
                double mouseX,
                double mouseY,
                int contentX,
                int contentY,
                int button,
                boolean shift,
                SpaceRingScreen screen,
                SpaceRingState state
        ) {
            // 3x3 Crafting Slots
            if (SpaceRingScreen.isInside(mouseX, mouseY, contentX, contentY, 54, 54)) {
                int col = (int) ((mouseX - contentX) / 18.0D);
                int row = (int) ((mouseY - contentY) / 18.0D);
                int idx = row * 3 + col;
                if (idx >= 0 && idx < 9 && (button == 0 || button == 1)) {
                    screen.sendRingAction(SpaceRingActionPayload.ACTION_CLICK_CRAFT_SLOT, idx, button, shift, 0);
                    return true;
                }
            }
            // Output Preview Slot
            if (SpaceRingScreen.isInside(mouseX, mouseY, contentX + 75, contentY + 17, 20, 20)) {
                screen.sendRingAction(SpaceRingActionPayload.ACTION_EIDOLIC_CRAFT, 0, button, shift, 0);
                screen.playUiClick(1.22F);
                return true;
            }
            // [Stack] Button
            int btnY = contentY + 58;
            if (SpaceRingScreen.isInside(mouseX, mouseY, contentX, btnY, 46, 13)) {
                screen.sendRingAction(SpaceRingActionPayload.ACTION_EIDOLIC_CRAFT, 0, button, true, 0);
                screen.playUiClick(1.2F);
                return true;
            }
            // [Clear] Button
            if (SpaceRingScreen.isInside(mouseX, mouseY, contentX + 49, btnY, 46, 13)) {
                screen.sendRingAction(SpaceRingActionPayload.ACTION_CLEAR_CRAFT_GRID, 0, button, shift, 0);
                screen.playUiClick(1.0F);
                return true;
            }
            return false;
        }
    }

    // =========================================================================
    // BUILT-IN DRAWER 3 (RIGHT): EIDOLIC MATERIA FURNACE (NO HEADER TEXT)
    // =========================================================================

    final class EidolicFurnaceDrawer implements SpaceRingSideDrawer {

        private static final ItemStack ICON = new ItemStack(Items.FURNACE);

        @Override
        public String id() {
            return "eidolic_furnace";
        }

        @Override
        public Side side() {
            return Side.RIGHT;
        }

        @Override
        public Palette palette() {
            return Palette.EIDOLITE_SILVER;
        }

        @Override
        public int openWidth() {
            return 100;
        }

        @Override
        public int openHeight() {
            return 52;
        }

        @Override
        public boolean isAvailable(SpaceRingMenu menu, SpaceRingState state) {
            return !menu.isLockedView() && state.hasEidolicFurnace();
        }

        @Override
        public void renderTabIcon(GuiGraphics g, int iconX, int iconY, SpaceRingScreen screen, SpaceRingState state) {
            g.renderItem(ICON, iconX, iconY);
            SpaceRingState.FurnaceState fs = state.furnaceState();
            if (fs.active() && fs.inputCount() > 0) {
                // Tiny cyan spark indicator on the furnace mouth when actively smelting
                g.fill(iconX + 6, iconY + 10, iconX + 10, iconY + 13, 0xFF22F5F4);
                g.fill(iconX + 7, iconY + 11, iconX + 9, iconY + 13, 0xFFE6FFFF);
            }
        }

        @Override
        public List<Component> getTabTooltip(SpaceRingScreen screen, SpaceRingState state, boolean isOpen) {
            SpaceRingState.FurnaceState fs = state.furnaceState();
            String status = (fs.active() && fs.inputCount() > 0) ? "§bSmelting (" + fs.inputCount() + " queued)" : (fs.active() ? "§aReady" : "§7Paused");
            return List.of(
                    Component.literal("§fMateria Furnace"),
                    Component.literal("§7Status: " + status),
                    Component.literal("§7Uses §b16 Mfum §7of Materia per item")
            );
        }

        @Override
        public void renderContents(
                GuiGraphics g,
                int contentX,
                int contentY,
                int mouseX,
                int mouseY,
                float partialTick,
                SpaceRingScreen screen,
                SpaceRingState state
        ) {
            Palette p = palette();
            SpaceRingState.FurnaceState fs = state.furnaceState();
            Font font = screen.getGuiFont();

            // Input Slot (18 x 18)
            int inX = contentX + 2;
            int inY = contentY + 1;
            boolean inHov = SpaceRingScreen.isInside(mouseX, mouseY, inX, inY, 18, 18);
            drawRecessedSlot(g, inX, inY, 18, p, inHov);
            if (!fs.inputTemplate().isEmpty() && fs.inputCount() > 0) {
                g.renderItem(fs.inputTemplate(), inX + 1, inY + 1);
                if (fs.inputCount() > 1) {
                    String cnt = SpaceRingHelper.formatCompactCount(fs.inputCount());
                    float sc = 0.66F;
                    ArcaneScribingGlyphRenderer.drawScaledString(
                            g, font, cnt, inX + 16.8F - font.width(cnt) * sc, inY + 11.5F, sc, 0xFF67E8F9, true
                    );
                }
                if (inHov && screen.getMenu().getCarried().isEmpty() && screen.getMinecraftInstance() != null) {
                    List<Component> tip = new ArrayList<>(Screen.getTooltipFromItem(screen.getMinecraftInstance(), fs.inputTemplate()));
                    tip.add(Component.literal("§bQueued to Smelt: " + fs.inputCount()));
                    screen.setPendingCustomTooltip(tip);
                }
            } else if (inHov && screen.getMenu().getCarried().isEmpty()) {
                screen.setPendingCustomTooltip(List.of(
                        Component.literal("§fSmelting Input"),
                        Component.literal("§7Place ores or raw items here to smelt on the go.")
                ));
            }

            // Materia Flame + Filling Progress Arrow
            boolean burning = fs.active() && fs.inputCount() > 0;
            drawMateriaFlame(g, contentX + 34, contentY - 1, burning);
            float prog = (fs.maxSmeltTime() > 0 && fs.smeltProgress() > 0)
                    ? ((float) fs.smeltProgress() / (float) fs.maxSmeltTime())
                    : 0.0F;
            drawProgressArrow(g, contentX + 29, contentY + 9, prog, 0xFF5D6F71, 0xFF22F5F4);

            // Output Slot (18 x 18)
            int outX = contentX + 57;
            int outY = contentY + 1;
            boolean outHov = SpaceRingScreen.isInside(mouseX, mouseY, outX, outY, 18, 18);
            drawRecessedSlot(g, outX, outY, 18, p, outHov);
            if (!fs.outputTemplate().isEmpty() && fs.outputCount() > 0) {
                g.renderItem(fs.outputTemplate(), outX + 1, outY + 1);
                if (fs.outputCount() > 1) {
                    String cnt = SpaceRingHelper.formatCompactCount(fs.outputCount());
                    float sc = 0.66F;
                    ArcaneScribingGlyphRenderer.drawScaledString(
                            g, font, cnt, outX + 16.8F - font.width(cnt) * sc, outY + 11.5F, sc, 0xFF4ADE80, true
                    );
                }
                if (outHov && screen.getMenu().getCarried().isEmpty() && screen.getMinecraftInstance() != null) {
                    List<Component> tip = new ArrayList<>(Screen.getTooltipFromItem(screen.getMinecraftInstance(), fs.outputTemplate()));
                    tip.add(Component.literal("§aSmelted Output: " + fs.outputCount()));
                    screen.setPendingCustomTooltip(tip);
                }
            }

            // [Smelt: ON] / [Smelt: OFF] Toggle Button
            int togX = contentX + 2;
            int togY = contentY + 24;
            int togW = 73;
            boolean togHov = SpaceRingScreen.isInside(mouseX, mouseY, togX, togY, togW, 13);
            int body = fs.active() ? 0xFF1F5C4E : 0xFF6B7B7D;
            int hi = fs.active() ? 0xFF4ADE80 : 0xFFD2E0E0;
            int sh = fs.active() ? 0xFF0E2C25 : 0xFF394446;
            drawMcButton(g, font, togX, togY, togW, 13,
                    fs.active() ? "Smelt: ON" : "Smelt: OFF",
                    body, hi, sh, 0xFFFFFFFF, true, togHov);
            if (togHov) {
                screen.setPendingCustomTooltip(List.of(
                        Component.literal(fs.active() ? "§aSmelting Enabled" : "§7Smelting Paused"),
                        Component.literal("§7Smelts while worn or carried (§b16 Mfum §7per item).")
                ));
            }
        }

        @Override
        public boolean mouseClicked(
                double mouseX,
                double mouseY,
                int contentX,
                int contentY,
                int button,
                boolean shift,
                SpaceRingScreen screen,
                SpaceRingState state
        ) {
            if (SpaceRingScreen.isInside(mouseX, mouseY, contentX + 2, contentY + 1, 18, 18)) {
                screen.sendRingAction(SpaceRingActionPayload.ACTION_FURNACE_CLICK_SLOT, 0, button, shift, 0);
                return true;
            }
            if (SpaceRingScreen.isInside(mouseX, mouseY, contentX + 57, contentY + 1, 18, 18)) {
                screen.sendRingAction(SpaceRingActionPayload.ACTION_FURNACE_CLICK_SLOT, 1, button, shift, 0);
                return true;
            }
            if (SpaceRingScreen.isInside(mouseX, mouseY, contentX + 2, contentY + 24, 73, 13)) {
                screen.sendRingAction(SpaceRingActionPayload.ACTION_FURNACE_TOGGLE, 0, button, shift, 0);
                screen.playUiClick(1.1F);
                return true;
            }
            return false;
        }
    }
}
