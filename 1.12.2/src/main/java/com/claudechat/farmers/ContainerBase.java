package com.claudechat.farmers;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

/** Machine slots first, then the player inventory; int values synced to the client in 15-bit halves. */
public abstract class ContainerBase extends Container {
    public final IItemHandler inv;
    public int machineSlots;
    public final int[] data;
    private final int[] sent;

    protected ContainerBase(IItemHandler inv, int dataCount) {
        this.inv = inv;
        data = new int[dataCount];
        sent = new int[dataCount];
        java.util.Arrays.fill(sent, Integer.MIN_VALUE);
    }

    /** Call after the machine slots were added. */
    protected void playerSlots(InventoryPlayer pi, int y) {
        machineSlots = field_75151_b.size();
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) func_75146_a(new Slot(pi, 9 + r * 9 + c, 8 + c * 18, y + r * 18));
        for (int c = 0; c < 9; c++) func_75146_a(new Slot(pi, c, 8 + c * 18, y + 58));
    }

    protected abstract int[] values();
    public abstract boolean usable(EntityPlayer p);

    @Override public boolean func_75145_c(EntityPlayer p) { return usable(p); }

    @Override
    public void func_75142_b() {
        super.func_75142_b();
        int[] v = values();
        for (int i = 0; i < v.length; i++) {
            if (v[i] == sent[i]) continue;
            sent[i] = v[i];
            for (IContainerListener l : field_75149_d) {
                l.func_71112_a(this, i * 2, v[i] & 0x7FFF);
                l.func_71112_a(this, i * 2 + 1, (v[i] >>> 15) & 0x7FFF);
            }
        }
    }

    @Override
    public void func_75137_b(int id, int value) {
        int i = id / 2;
        if (i < 0 || i >= data.length) return;
        data[i] = (id % 2 == 0) ? (data[i] & ~0x7FFF) | (value & 0x7FFF) : (data[i] & 0x7FFF) | ((value & 0x7FFF) << 15);
    }

    /** Machine slot ranges a stack from the player inventory may go to, in order. */
    protected int[][] shiftTargets(ItemStack s) { return new int[][] { { 0, machineSlots } }; }

    @Override
    public ItemStack func_82846_b(EntityPlayer p, int index) {
        Slot slot = field_75151_b.get(index);
        if (slot == null || !slot.func_75216_d()) return ItemStack.field_190927_a;
        ItemStack s = slot.func_75211_c();
        ItemStack orig = s.func_77946_l();
        if (index < machineSlots) {
            if (!func_75135_a(s, machineSlots, field_75151_b.size(), true)) return ItemStack.field_190927_a;
        } else {
            boolean moved = false;
            for (int[] r : shiftTargets(s)) {
                for (int i = r[0]; i < r[1] && !s.func_190926_b(); i++) {
                    if (!field_75151_b.get(i).func_75214_a(s)) continue;
                    if (func_75135_a(s, i, i + 1, false)) moved = true;
                }
                if (s.func_190926_b()) break;
            }
            if (!moved) return ItemStack.field_190927_a;
        }
        if (s.func_190926_b()) slot.func_75215_d(ItemStack.field_190927_a); else slot.func_75218_e();
        return orig;
    }

    /** Output-only slot. */
    public static class SlotOut extends SlotItemHandler {
        public SlotOut(IItemHandler h, int i, int x, int y) { super(h, i, x, y); }
        @Override public boolean func_75214_a(ItemStack s) { return false; }
    }
}
