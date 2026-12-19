package com.claudechat.farmers.client;

import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.block.ContainerSilo;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class GuiSilo extends GuiBase {
    public GuiSilo(ContainerSilo c) { super(c, "サイロ", 166, 84); }

    @Override protected int slotTint(int i) { return i == 0 ? 0xFF7F9A7F : 0xFF9A8A7A; }

    @Override
    protected void background(int l, int t, int mx, int my) {
        bar(l + 8, t + 62, 160, 6, (double) c.data[0] / Farmers.SILO_CAPACITY, 0xFFC8A030, false);
        func_73734_a(l + 66, t + 41, l + 108, t + 45, 0xFF555555);
    }

    @Override
    protected void foreground() {
        field_146289_q.func_78276_b("入れる", 38, 24, 0x404040);
        field_146289_q.func_78276_b("取り出す", 106, 24, 0x404040);
        String name = "（空）";
        Item it = c.data[0] > 0 ? Item.func_150899_d(c.data[1]) : null;
        if (it != null && it != net.minecraft.init.Items.field_190931_a) name = new ItemStack(it, 1, c.data[2]).func_82833_r();
        field_146289_q.func_78276_b(name, 8, 52, 0x404040);
        String n = f(c.data[0]) + " / " + f(Farmers.SILO_CAPACITY);
        field_146289_q.func_78276_b(n, 168 - field_146289_q.func_78256_a(n), 52, 0x404040);
    }

    @Override
    protected void tooltip(int mx, int my) {
        if (in(mx, my, 7, 61, 162, 8)) tip.add(f(c.data[0]) + " / " + f(Farmers.SILO_CAPACITY) + " 個");
    }
}
