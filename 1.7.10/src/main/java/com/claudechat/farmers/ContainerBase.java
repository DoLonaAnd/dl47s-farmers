package com.claudechat.farmers;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * Container with the player inventory at the bottom, machine slots first, and int values synced
 * to the client (each value split into two 15-bit halves).
 */
public abstract class ContainerBase extends Container {
    public final IInventory inv;
    public final int machineSlots;
    public final int[] data;
    private final int[] sent;

    protected ContainerBase(IInventory inv, int dataCount) {
        this.inv = inv;
        this.data = new int[dataCount];
        this.sent = new int[dataCount];
        java.util.Arrays.fill(sent, Integer.MIN_VALUE);
        addMachineSlots();
        this.machineSlots = field_75151_b.size();
    }

    protected abstract void addMachineSlots();
    /** Server: current values. */
    protected abstract int[] values();

    protected void playerSlots(InventoryPlayer pi, int y) {
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++) func_75146_a(new Slot(pi, 9 + r * 9 + c, 8 + c * 18, y + r * 18));
        for (int c = 0; c < 9; c++) func_75146_a(new Slot(pi, c, 8 + c * 18, y + 58));
    }

    @Override
    public void func_75142_b() {
        super.func_75142_b();
        int[] v = values();
        for (int i = 0; i < v.length; i++) {
            if (v[i] == sent[i]) continue;
            sent[i] = v[i];
            for (Object o : field_75149_d) {
                ((ICrafting) o).func_71112_a(this, i * 2, v[i] & 0x7FFF);
                ((ICrafting) o).func_71112_a(this, i * 2 + 1, (v[i] >>> 15) & 0x7FFF);
            }
        }
    }

    @Override
    public void func_75137_b(int id, int value) {
        int i = id / 2;
        if (i < 0 || i >= data.length) return;
        data[i] = (id % 2 == 0) ? (data[i] & ~0x7FFF) | (value & 0x7FFF) : (data[i] & 0x7FFF) | ((value & 0x7FFF) << 15);
    }

    @Override public boolean func_75145_c(EntityPlayer p) { return inv.func_70300_a(p); }

    /** Where a stack shift-clicked from the player inventory may go: [from, to) machine slot ranges tried in order. */
    protected int[][] shiftTargets(ItemStack s) { return new int[][] { { 0, machineSlots } }; }

    @Override
    public ItemStack func_82846_b(EntityPlayer p, int index) {
        Slot slot = (Slot) field_75151_b.get(index);
        if (slot == null || !slot.func_75216_d()) return null;
        ItemStack s = slot.func_75211_c();
        ItemStack orig = s.func_77946_l();
        if (index < machineSlots) {
            if (!func_75135_a(s, machineSlots, field_75151_b.size(), true)) return null;
        } else {
            boolean moved = false;
            for (int[] r : shiftTargets(s)) {
                if (r[1] - r[0] == 1 && !inv.func_94041_b(((Slot) field_75151_b.get(r[0])).getSlotIndex(), s)) continue;
                if (func_75135_a(s, r[0], r[1], false)) { moved = true; break; }
            }
            if (!moved) return null;
        }
        if (s.field_77994_a == 0) slot.func_75215_d(null);
        else slot.func_75218_e();
        if (s.field_77994_a == orig.field_77994_a) return null;
        slot.func_82870_a(p, s);
        return orig;
    }

    /** Slot that only takes valid items for its inventory slot. */
    public static class SlotValid extends Slot {
        public SlotValid(IInventory inv, int i, int x, int y) { super(inv, i, x, y); }
        @Override public boolean func_75214_a(ItemStack s) { return field_75224_c.func_94041_b(getSlotIndex(), s); }
    }

    /** Output-only slot. */
    public static class SlotOut extends Slot {
        public SlotOut(IInventory inv, int i, int x, int y) { super(inv, i, x, y); }
        @Override public boolean func_75214_a(ItemStack s) { return false; }
    }
}
