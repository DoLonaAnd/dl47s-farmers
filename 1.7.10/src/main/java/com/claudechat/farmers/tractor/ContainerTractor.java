package com.claudechat.farmers.tractor;

import com.claudechat.farmers.ContainerBase;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerTractor extends ContainerBase {
    public final EntityTractor tractor;

    public ContainerTractor(InventoryPlayer pi, EntityTractor t) {
        super(t, 2);
        this.tractor = t;
        playerSlots(pi, 140);
    }

    @Override
    protected void addMachineSlots() {
        func_75146_a(new SlotValid(inv, EntityTractor.FUEL, 8, 18));
        func_75146_a(new SlotValid(inv, EntityTractor.ATTACH, 62, 18));
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++) func_75146_a(new Slot(inv, EntityTractor.CARGO0 + r * 9 + c, 8 + c * 18, 72 + r * 18));
    }

    @Override protected int[] values() { return new int[] { tractor.energy, tractor.work ? 1 : 0 }; }

    @Override
    protected int[][] shiftTargets(ItemStack s) {
        if (s.func_77973_b() instanceof ItemAttachment) return new int[][] { { 1, 2 }, { 2, machineSlots } };
        if (EntityTractor.isFuel(s)) return new int[][] { { 0, 1 }, { 2, machineSlots } };
        return new int[][] { { 2, machineSlots } };
    }
}
