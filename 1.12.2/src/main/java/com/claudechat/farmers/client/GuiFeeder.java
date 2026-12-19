package com.claudechat.farmers.client;

import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.block.ContainerFeeder;
import com.claudechat.farmers.block.MsgTile;
import net.minecraft.client.gui.GuiButton;

public class GuiFeeder extends GuiBase {
    private final ContainerFeeder cf;
    private GuiButton power, area;

    public GuiFeeder(ContainerFeeder c) { super(c, "自動給餌機", 166, 84); this.cf = c; }

    @Override
    public void func_73866_w_() {
        super.func_73866_w_();
        field_146292_n.clear();
        power = new GuiButton(0, field_147003_i + 124, field_147009_r + 34, 44, 18, "");
        field_146292_n.add(power);
        area = new GuiButton(1, field_147003_i + 124, field_147009_r + 14, 44, 18, "");
        field_146292_n.add(area);
    }

    @Override protected void func_146284_a(GuiButton b) {
        if (b.field_146127_k == 1) { AreaPreview.toggle(cf.te.func_174877_v()); return; }
        Farmers.net.sendToServer(new MsgTile(cf.te, MsgTile.FEEDER_POWER));
    }

    @Override
    protected void background(int l, int t, int mx, int my) { power.field_146126_j = c.data[0] != 0 ? "§aON" : "§cOFF";
        area.field_146126_j = AreaPreview.shown(cf.te.func_174877_v()) ? "§e範囲 ON" : "範囲"; }

    @Override
    protected void foreground() {
        field_146289_q.func_78276_b("エサ", 8, 36, 0x404040);
        field_146289_q.func_78276_b("§8前回 " + c.data[1] + " 匹", 116, 60, 0x404040);
        int sec = c.data[2];
        field_146289_q.func_78276_b("§8次 " + (sec >= 60 ? sec / 60 + "分" + (sec % 60 > 0 ? sec % 60 + "秒" : "") : sec + "秒"), 116, 70, 0x404040);
    }

    @Override
    protected void tooltip(int mx, int my) {
        if (in(mx, my, 124, 14, 44, 18)) tip.add("働く範囲を枠で表示する（壁越しにも見える）");
        if (in(mx, my, 124, 34, 44, 18)) {
            int d = Farmers.FEEDER[0] * 2 + 1;
            tip.add(Farmers.interval() + "ごとに周り " + d + "×" + d + " の大人の動物に2匹1組でエサをやる");
            tip.add("§7同じ種類が " + Farmers.FEEDER[1] + " 匹以上いると止まる");
        }
    }
}
