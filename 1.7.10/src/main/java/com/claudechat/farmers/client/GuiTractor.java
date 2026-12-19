package com.claudechat.farmers.client;

import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.tractor.ContainerTractor;
import com.claudechat.farmers.tractor.ItemAttachment;
import com.claudechat.farmers.tractor.MsgTractor;
import net.minecraft.client.gui.GuiButton;

public class GuiTractor extends GuiBase {
    private final ContainerTractor ct;
    private GuiButton workBtn;

    public GuiTractor(ContainerTractor c) {
        super(c, "トラクター", 222, 140);
        this.ct = c;
    }

    @Override
    public void func_73866_w_() {
        super.func_73866_w_();
        int l = field_147003_i, t = field_147009_r;
        field_146292_n.clear();
        workBtn = new GuiButton(0, l + 118, t + 15, 52, 14, "");
        field_146292_n.add(workBtn);
        field_146292_n.add(new GuiButton(1, l + 118, t + 31, 52, 14, "回収"));
    }

    @Override
    protected void func_146284_a(GuiButton b) {
        Farmers.net.sendToServer(new MsgTractor(ct.tractor.func_145782_y(), b.field_146127_k == 0 ? MsgTractor.TOGGLE_WORK : MsgTractor.PICK_UP));
    }

    @Override protected int slotTint(int i) { return i == 0 ? 0xFF9A7A6A : i == 1 ? 0xFF7F8FA0 : 0xFF8B8B8B; }

    @Override
    protected void background(int l, int t, int mx, int my) {
        workBtn.field_146126_j = c.data[1] != 0 ? "§a作業 ON" : "§c作業 OFF";
        bar(l + 8, t + 40, 104, 8, (double) c.data[0] / Farmers.TRACTOR[0], 0xFFD07020, false);
    }

    @Override
    protected void foreground() {
        field_146289_q.func_78276_b("燃料", 27, 23, 0x404040);
        int a = ct.tractor.attachment();
        field_146289_q.func_78276_b(a >= 0 ? ItemAttachment.NAMES[a] : "作業機", 81, 23, 0x404040);
        field_146289_q.func_78276_b(f(c.data[0]) + " RF", 8, 51, 0x404040);
        field_146289_q.func_78276_b("荷台", 8, 62, 0x404040);
    }

    @Override
    protected void tooltip(int mx, int my) {
        if (in(mx, my, 7, 39, 106, 10)) {
            tip.add("燃料 " + f(c.data[0]) + " / " + f(Farmers.TRACTOR[0]) + " RF");
            tip.add("§7走行 " + Farmers.TRACTOR[1] + " RF/t、作業 1ブロック " + Farmers.TRACTOR[2] + " RF");
        } else if (in(mx, my, 7, 17, 18, 18) && ct.func_75139_a(0) != null && !ct.func_75139_a(0).func_75216_d()) {
            tip.add("燃料の枠");
            tip.add("§7石炭・木炭など（1 tick分 = " + Farmers.TRACTOR[4] + " RF）");
            tip.add("§7バイオ燃料缶（1 mB = " + Farmers.TRACTOR[3] + " RF）");
            tip.add("§7RFの電池（RFを吸い出す）");
        } else if (in(mx, my, 61, 17, 18, 18) && !ct.func_75139_a(1).func_75216_d()) {
            tip.add("作業機の枠");
            tip.add("§7耕うん機・種まき機・収穫機・肥料散布機");
        }
    }
}
