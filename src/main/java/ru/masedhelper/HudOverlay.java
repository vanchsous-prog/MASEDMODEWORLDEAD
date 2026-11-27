package ru.masedhelper;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Компактный HUD в стиле предоставленного референса.
 * Отрисовка не меняет существующее меню и не перехватывает ввод.
 */
public final class HudOverlay {
    private static final int PANEL = 0xC9141724;
    private static final int PANEL_ALT = 0xD91B2030;
    private static final int BORDER = 0x553F4A68;
    private static final int WHITE = 0xFFF0F2FA;
    private static final int MUTED = 0xFF9BA6C2;
    private static final int BLUE = 0xFF9AAEFF;
    private static final int GREEN = 0xFF79D69A;
    private static final int RED = 0xFFE18B9B;
    private static final int GOLD = 0xFFFFD18A;
    private static final long SESSION_STARTED = System.currentTimeMillis();

    private HudOverlay() {}

    public static void register() {
        HudRenderCallback.EVENT.register((context, tickCounter) -> render(context));
    }

    private static void render(class_332 g) {
        class_310 mc = class_310.method_1551();
        if (MasedHelper.cfg == null || !MasedHelper.cfg.hudEnabled
                || mc.field_1724 == null || mc.field_1687 == null) return;

        int sw = mc.method_22683().method_4486();
        int x = 10;
        int y = 10;
        int gap = 8;
        int col = Math.min(174, Math.max(142, (sw - 36) / 3));
        int headerW = Math.min(sw - 20, col * 2 + gap);

        panel(g, x, y, headerW, 28, PANEL_ALT);
        text(g, mc, "MasedHelper", x + 10, y + 6, WHITE);
        text(g, mc, "●", x + headerW - 25, y + 6, GREEN);
        text(g, mc, "  " + mc.field_1724.method_5477().getString(),
                x + 82, y + 6, BLUE);
        long elapsed = Math.max(0L, (System.currentTimeMillis() - SESSION_STARTED) / 1000L);
        String session = String.format(Locale.ROOT, "%02d:%02d:%02d",
                elapsed / 3600, (elapsed / 60) % 60, elapsed % 60);
        text(g, mc, "Сессия " + session, x + headerW - 92, y + 6, MUTED);

        int top = y + 36;
        int leftW = col;
        int rightX = x + col + gap;

        // Список персонала / недавних игроков
        panel(g, x, top, leftW, 91, PANEL);
        text(g, mc, "♟ StaffList", x + 10, top + 8, WHITE);
        List<String> staff = new ArrayList<>();
        if (MasedHelper.cfg.staffNicks != null) staff.addAll(MasedHelper.cfg.staffNicks);
        if (staff.isEmpty()) staff.add("Не добавлен");
        int lineY = top + 27;
        for (int i = 0; i < Math.min(3, staff.size()); i++) {
            text(g, mc, "• " + staff.get(i), x + 10, lineY, i == 0 ? GREEN : MUTED);
            lineY += 17;
        }

        // Игрок и текущая цель
        panel(g, rightX, top, leftW, 91, PANEL);
        text(g, mc, "Игрок", rightX + 10, top + 8, MUTED);
        text(g, mc, mc.field_1724.method_5477().getString(), rightX + 10, top + 26, WHITE);
        text(g, mc, "Цель: " + (MasedHelper.target == null || MasedHelper.target.isBlank()
                ? "не выбрана" : MasedHelper.target), rightX + 10, top + 48, BLUE);
        text(g, mc, "Режим: " + MasedHelper.modeName(MasedHelper.cfg.mode),
                rightX + 10, top + 68, GOLD);

        int lower = top + 99;
        // Эффекты / статус
        panel(g, x, lower, leftW, 76, PANEL);
        text(g, mc, "✦ Potions", x + 10, lower + 8, WHITE);
        int effectCount = mc.field_1724.method_6026().size();
        text(g, mc, "Эффектов: " + effectCount, x + 10, lower + 29, effectCount > 0 ? GREEN : MUTED);
        text(g, mc, "Подробности: инвентарь", x + 10, lower + 47, MUTED);

        // Таймеры / ожидание наказания
        panel(g, rightX, lower, leftW, 76, PANEL);
        text(g, mc, "◷ Cooldown", rightX + 10, lower + 8, WHITE);
        Detector.Violation pending = MasedHelper.punisher.pending;
        text(g, mc, pending == null ? "Нет ожидающих действий" : "Нарушение " + pending.ruleId(),
                rightX + 10, lower + 30, pending == null ? MUTED : GOLD);
        text(g, mc, pending == null ? "Ожидание" : pending.nick(),
                rightX + 10, lower + 49, WHITE);

        int bottom = lower + 84;
        // Горячие клавиши
        panel(g, x, bottom, leftW, 57, PANEL);
        text(g, mc, "⌘ HotKeys", x + 10, bottom + 8, WHITE);
        text(g, mc, "Меню", x + 10, bottom + 29, MUTED);
        text(g, mc, "[R]", x + leftW - 34, bottom + 29, BLUE);

        // GPS / координаты
        panel(g, rightX, bottom, leftW, 57, PANEL);
        text(g, mc, "◎ GPS", rightX + 10, bottom + 8, WHITE);
        String coords = String.format(Locale.ROOT, "%d, %d, %d",
                (int) Math.floor(mc.field_1724.method_23317()),
                (int) Math.floor(mc.field_1724.method_23318()),
                (int) Math.floor(mc.field_1724.method_23321()));
        text(g, mc, coords, rightX + 10, bottom + 29, BLUE);
        text(g, mc, "Y " + (int)Math.floor(mc.field_1724.method_23318()),
                rightX + leftW - 44, bottom + 29, MUTED);
    }

    private static void panel(class_332 g, int x, int y, int w, int h, int color) {
        g.method_25294(x, y, x + w, y + h, color);
        g.method_25294(x, y, x + w, y + 1, BORDER);
        g.method_25294(x, y + h - 1, x + w, y + h, BORDER);
        g.method_25294(x, y, x + 1, y + h, BORDER);
        g.method_25294(x + w - 1, y, x + w, y + h, BORDER);
    }

    private static void text(class_332 g, class_310 mc, String value, int x, int y, int color) {
        g.method_51433(mc.field_1772, class_2561.method_43470(value), x, y, color, false);
    }
}
