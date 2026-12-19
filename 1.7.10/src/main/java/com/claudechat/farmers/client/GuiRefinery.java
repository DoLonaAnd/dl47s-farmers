package com.claudechat.farmers.client;

import com.claudechat.farmers.block.ContainerRefinery;
import com.claudechat.farmers.block.TileRefinery;

public class GuiRefinery extends GuiBase {
    private final ContainerRefinery cr;

    public GuiRefinery(ContainerRefinery c) { super(c, "バイオ燃料精製機", 166, 84); this.cr = c; }

    @Override
    protected void background(int l, int t, int mx, int my) {
        func_73734_a(l + 48, t + 41, l + 74, t + 45, 0xFF555555);
        int p = c.data[1] * 26 / TileRefinery.TIME;
        if (p > 0) func_73734_a(l + 48, t + 41, l + 48 + p, t + 45, 0xFF4CAF2A);
        bar(l + 84, t + 17, 14, 52, (double) c.data[0] / cr.te.tank.getCapacity(), 0xFFB8A020, true);
        func_73734_a(l + 134, t + 33, l + 138, t + 53, 0xFF555555);
    }

    @Override
    protected void foreground() {
        field_146289_q.func_78276_b("材料", 20, 24, 0x404040);
        field_146289_q.func_78276_b("空の缶", 136, 21, 0x404040);
        field_146289_q.func_78276_b("§8" + f(c.data[0]) + " mB", 100, 72, 0x404040);
    }

    @Override
    protected void tooltip(int mx, int my) {
        if (in(mx, my, 83, 16, 16, 54)) tip.add("バイオ燃料 " + f(c.data[0]) + " / " + f(cr.te.tank.getCapacity()) + " mB");
        else if (in(mx, my, 25, 34, 18, 18) && !cr.func_75139_a(0).func_75216_d()) {
            tip.add("材料（1秒に1個）");
            tip.add("§7作物・ジャガイモ等 60 mB、種 20 mB、苗木 40 mB");
            tip.add("§7葉・草 10 mB、カボチャ 120 mB、干草の俵 540 mB");
        }
    }
}
