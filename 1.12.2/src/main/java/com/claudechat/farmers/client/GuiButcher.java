package com.claudechat.farmers.client;

import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.block.ContainerButcher;
import com.claudechat.farmers.block.MsgTile;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.math.BlockPos;

public class GuiButcher extends GuiBase {
    private final ContainerButcher cb;
    private GuiButton power, area;

    public GuiButcher(ContainerButcher c) { super(c, "屠殺機", 204, 122); this.cb = c; }

    private BlockPos feeder() { return cb.te.func_174877_v().func_177977_b(); }

    @Override
    public void func_73866_w_() {
        super.func_73866_w_();
        field_146292_n.clear();
        int l = field_147003_i, t = field_147009_r;
        field_146292_n.add(new GuiButton(MsgTile.BUTCHER_TRIGGER_DOWN10, l + 62, t + 17, 20, 14, "-10"));
        field_146292_n.add(new GuiButton(MsgTile.BUTCHER_TRIGGER_DOWN, l + 83, t + 17, 14, 14, "-"));
        field_146292_n.add(new GuiButton(MsgTile.BUTCHER_TRIGGER_UP, l + 122, t + 17, 14, 14, "+"));
        field_146292_n.add(new GuiButton(MsgTile.BUTCHER_TRIGGER_UP10, l + 137, t + 17, 20, 14, "+10"));
        field_146292_n.add(new GuiButton(MsgTile.BUTCHER_KILL_DOWN, l + 83, t + 33, 14, 14, "-"));
        field_146292_n.add(new GuiButton(MsgTile.BUTCHER_KILL_UP, l + 122, t + 33, 14, 14, "+"));
        field_146292_n.add(new GuiButton(MsgTile.BUTCHER_XP, l + 100, t + 50, 68, 16, "経験値を受け取る"));
        power = new GuiButton(MsgTile.BUTCHER_POWER, l + 140, t + 4, 30, 12, "");
        area = new GuiButton(100, l + 8, t + 50, 46, 16, "");
        field_146292_n.add(power);
        field_146292_n.add(area);
    }

    @Override
    protected void func_146284_a(GuiButton b) {
        if (b.field_146127_k == 100) { AreaPreview.toggle(feeder()); return; }
        Farmers.net.sendToServer(new MsgTile(cb.te, b.field_146127_k));
    }

    @Override
    protected void background(int l, int t, int mx, int my) {
        power.field_146126_j = c.data[0] != 0 ? "§aON" : "§cOFF";
        area.field_146126_j = AreaPreview.shown(feeder()) ? "§e範囲 ON" : "範囲";
        area.field_146124_l = c.data[6] != 0;
    }

    @Override
    protected void foreground() {
        field_146289_q.func_78276_b("開始数", 8, 20, 0x404040);
        field_146289_q.func_78276_b(String.valueOf(c.data[1]), 110 - field_146289_q.func_78256_a(String.valueOf(c.data[1])) / 2, 20, 0x202020);
        field_146289_q.func_78276_b("処理数", 8, 36, 0x404040);
        field_146289_q.func_78276_b(String.valueOf(c.data[2]), 110 - field_146289_q.func_78256_a(String.valueOf(c.data[2])) / 2, 36, 0x202020);
        if (c.data[6] == 0) field_146289_q.func_78276_b("§c給餌機の上に置いてください", 8, 61, 0x404040);
        else field_146289_q.func_78276_b("§8経験値 " + f(c.data[3]) + "  前回 " + c.data[4] + " 匹", 58, 61 - 0, 0x404040);
    }

    @Override
    protected void tooltip(int mx, int my) {
        if (in(mx, my, 8, 17, 150, 14)) {
            tip.add("同じ種類の動物が範囲内にこの数以上いると処理を始める");
            tip.add("§7（子どもも数に入る）");
        } else if (in(mx, my, 8, 33, 150, 14)) {
            tip.add("1回（10秒ごと）に処理する大人の数");
            tip.add("§7大人は必ず2匹残す。子ども・名札付き・リード付き・飼いならした動物は対象外");
        } else if (in(mx, my, 8, 50, 46, 16)) {
            tip.add("給餌機と共通の範囲を枠で表示する（壁越しにも見える）");
        }
    }
}
