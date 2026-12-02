package ddraig.net.entropica.client.gui.tab;

import ddraig.net.entropica.api.pressure.IPressureHandler;
import ddraig.net.entropica.block.entity.VaporPneumaticPipeBlockEntity;
import ddraig.net.entropica.client.gui.ArcaneScribingGlyphRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Queue;
import java.util.Set;

public class NetworkDiagnosticsTab {

    private final BlockPos pairedPos;

    public NetworkDiagnosticsTab(BlockPos pairedPos) {
        this.pairedPos = pairedPos;
    }

    public void render(GuiGraphics g, int x, int y, int width, int height) {
        Font font = Minecraft.getInstance().font;
        g.fill(x, y, x + width, y + height, 0xEE0B0D18);
        g.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0xFF14172B);

        drawAutoFit(g, font, "§b📡 Terminal Telemetry", x + 8, y + 7, width - 16, 0.85F, 0xFF00FFCC);

        Level level = Minecraft.getInstance().level;

        if (pairedPos == null) {
            g.fill(x + 6, y + 21, x + width - 6, y + height - 6, 0xFF222740);
            drawAutoFit(g, font, "§c[UNPAIRED TERMINAL]", x + 10, y + 26, width - 20, 0.80F, 0xFFFF5555);
            float wrapSc = 0.76F;
            int unscaledW = Math.max(40, Mth.floor((width - 20) / wrapSc));
            List<FormattedCharSequence> lines = font.split(Component.literal(
                    "Right-click a Materia Terminal block in-world with your Codex to pair remote pipe telemetry."
            ), unscaledW);
            int ly = y + 38;
            for (FormattedCharSequence line : lines) {
                if (ly + 8 > y + height - 6) break;
                g.pose().pushMatrix();
                g.pose().translate(x + 10, ly);
                g.pose().scale(wrapSc, wrapSc);
                g.drawString(font, line, 0, 0, 0xFFCBD5E1, false);
                g.pose().popMatrix();
                ly += 9;
            }
        } else if (level == null || !level.hasChunkAt(pairedPos)) {
            g.fill(x + 6, y + 21, x + width - 6, y + height - 6, 0xFF222740);
            drawAutoFit(g, font, "§e[OFFLINE / UNLOADED]", x + 10, y + 28, width - 20, 0.80F, 0xFFFFAA00);
            drawAutoFit(g, font, "Pos: " + pairedPos.toShortString(), x + 10, y + 42, width - 20, 0.78F, 0xFFE0E0FF);
        } else {
            g.fill(x + 6, y + 21, x + width - 6, y + height - 6, 0xFF1B2038);
            drawAutoFit(g, font, "§aPaired: " + pairedPos.toShortString(), x + 10, y + 26, width - 20, 0.78F, 0xFF00FFCC);

            BlockEntity targetBE = level.getBlockEntity(pairedPos);
            float pressure = 0.0f;
            if (targetBE instanceof IPressureHandler handler) {
                pressure = handler.getPressure();
            }

            float currentBar = pressure * 10.0f;
            String statusText = pressure > 1.5f ? "DANGER" : (pressure > 1.0f ? "HIGH" : "NORMAL");
            int statusColor = pressure > 1.5f ? 0xFFFF3333 : (pressure > 1.0f ? 0xFFFFAA00 : 0xFF55FF55);

            int maxBarW = Math.max(50, width - 20);
            int filledW = Math.min(maxBarW, (int) (Math.min(1.0f, pressure) * maxBarW));

            drawAutoFit(g, font, String.format(Locale.ROOT, "Conduit: %.1f / 10 Bar (%s)", currentBar, statusText),
                    x + 10, y + 40, width - 20, 0.78F, statusColor);
            g.fill(x + 10, y + 51, x + 10 + maxBarW, y + 58, 0xFF2A2E47);
            g.fill(x + 10, y + 51, x + 10 + filledW, y + 58, statusColor);

            BlockPos leakPos = findActiveNetworkLeak(level, pairedPos, 32);
            if (leakPos != null) {
                g.fill(x + 10, y + 64, x + 10 + maxBarW, y + 71, 0xFFFF3333);
                drawAutoFit(g, font, "§cLeak @ " + leakPos.toShortString(), x + 10, y + 76, width - 20, 0.76F, 0xFFFF5555);
            } else {
                g.fill(x + 10, y + 64, x + 10 + maxBarW, y + 71, 0xFF00FFCC);
                drawAutoFit(g, font, "§aNetwork Stable — No Leaks", x + 10, y + 76, width - 20, 0.76F, 0xFF55FF55);
            }
        }
    }

    private static void drawAutoFit(GuiGraphics g, Font font, String text, int x, int y, int availW, float maxSc, int col) {
        if (availW <= 8) return;
        float sc = Mth.clamp(Math.min(maxSc, availW / (float) Math.max(1, font.width(text))), 0.55F, maxSc);
        String fit = ArcaneScribingGlyphRenderer.fitTextToWidth(font, text, availW, sc);
        ArcaneScribingGlyphRenderer.drawScaledString(g, font, fit, x, y, sc, col, false);
    }

    private BlockPos findActiveNetworkLeak(Level level, BlockPos startPos, int radius) {
        Queue<BlockPos> queue = new LinkedList<>();
        Set<BlockPos> visited = new HashSet<>();
        queue.add(startPos);
        visited.add(startPos);

        while (!queue.isEmpty() && visited.size() < 100) {
            BlockPos current = queue.poll();
            if (current.distManhattan(startPos) > radius) continue;

            BlockEntity be = level.getBlockEntity(current);
            if (be instanceof IPressureHandler handler) {
                if (handler.getPressure() > 1.0f) {
                    return current;
                }
                if (be instanceof VaporPneumaticPipeBlockEntity pipe) {
                    if (pipe.isBeingOverpowered()) {
                        return current;
                    }
                }
            }

            for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
                BlockPos neighbor = current.relative(dir);
                if (!visited.contains(neighbor) && level.getBlockEntity(neighbor) instanceof IPressureHandler) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }
        return null;
    }
}
