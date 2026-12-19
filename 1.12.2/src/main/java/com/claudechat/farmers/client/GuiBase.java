package com.claudechat.farmers.client;

import com.claudechat.farmers.ContainerBase;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.client.renderer.GlStateManager;

/** Plain grey machine GUI drawn with rectangles (no texture file). */
public abstract class GuiBase extends GuiContainer {
    protected final ContainerBase c;
    private final String title;
    protected final int invY;
    protected final List<String> tip = new ArrayList<String>();

    protected GuiBase(ContainerBase c, String title, int height, int invY) {
        super(c);
        this.c = c;
        this.title = title;
        this.invY = invY;
        field_146999_f = 176;
        field_147000_g = height;
    }

    protected void panel(int x, int y, int w, int h) {
        func_73734_a(x, y, x + w, y + h, 0xFF000000);
        func_73734_a(x + 1, y + 1, x + w - 1, y + h - 1, 0xFFFFFFFF);
        func_73734_a(x + 2, y + 2, x + w - 1, y + h - 1, 0xFF555555);
        func_73734_a(x + 2, y + 2, x + w - 2, y + h - 2, 0xFFC6C6C6);
    }

    protected void slotBox(int x, int y, int tint) {
        func_73734_a(x - 1, y - 1, x + 17, y + 17, 0xFF373737);
        func_73734_a(x, y, x + 17, y + 17, 0xFFFFFFFF);
        func_73734_a(x, y, x + 16, y + 16, tint);
    }

    /** Bar in screen coordinates. */
    protected void bar(int x, int y, int w, int h, double frac, int color, boolean vertical) {
        func_73734_a(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF373737);
        func_73734_a(x, y, x + w, y + h, 0xFF1A1A1A);
        frac = Math.max(0, Math.min(1, frac));
        if (vertical) { int f = (int) Math.round(h * frac); if (f > 0) func_73734_a(x, y + h - f, x + w, y + h, color); }
        else { int f = (int) Math.round(w * frac); if (f > 0) func_73734_a(x, y, x + f, y + h, color); }
    }

    protected int slotTint(int index) { return 0xFF8B8B8B; }

    @Override
    protected void func_146976_a(float pt, int mx, int my) {
        GlStateManager.func_179131_c(1F, 1F, 1F, 1F);
        int l = field_147003_i, t = field_147009_r;
        panel(l, t, field_146999_f, field_147000_g);
        for (int i = 0; i < c.field_75151_b.size(); i++) {
            Slot s = c.field_75151_b.get(i);
            slotBox(l + s.field_75223_e, t + s.field_75221_f, i < c.machineSlots ? slotTint(i) : 0xFF8B8B8B);
        }
        background(l, t, mx - l, my - t);
        GlStateManager.func_179131_c(1F, 1F, 1F, 1F);
    }

    /** Extra background drawing; coordinates are screen (l, t = GUI corner), mouse relative to the GUI. */
    protected void background(int l, int t, int mx, int my) {}

    @Override
    protected void func_146979_b(int mx, int my) {
        field_146289_q.func_78276_b(title, 8, 6, 0x404040);
        field_146289_q.func_78276_b("インベントリ", 8, invY - 11, 0x404040);
        foreground();
    }

    protected void foreground() {}

    /** Fill `tip` for the mouse position (relative to the GUI). */
    protected void tooltip(int mx, int my) {}

    @Override
    public void func_73863_a(int mx, int my, float pt) {
        func_146276_q_();
        super.func_73863_a(mx, my, pt);
        func_191948_b(mx, my);
        tip.clear();
        tooltip(mx - field_147003_i, my - field_147009_r);
        if (!tip.isEmpty()) func_146283_a(tip, mx, my);
    }

    protected static boolean in(int mx, int my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    protected static String f(long v) { return String.format("%,d", v); }
}
