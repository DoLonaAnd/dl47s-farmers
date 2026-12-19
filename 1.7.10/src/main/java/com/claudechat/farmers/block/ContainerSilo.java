package com.claudechat.farmers.block;

import com.claudechat.farmers.ContainerBase;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;

public class ContainerSilo extends ContainerBase {
    public final TileSilo te;

    public ContainerSilo(InventoryPlayer pi, TileSilo te) {
        super(te, 3);
        this.te = te;
        playerSlots(pi, 84);
    }

    @Override
    protected void addMachineSlots() {
        func_75146_a(new SlotValid(inv, 0, 44, 35));
        func_75146_a(new SlotValid(inv, 1, 116, 35));
    }

    @Override
    protected int[] values() {
        return new int[] { te.count, te.stored == null ? 0 : Item.func_150891_b(te.stored.func_77973_b()), te.stored == null ? 0 : te.stored.func_77960_j() };
    }

    @Override protected int[][] shiftTargets(net.minecraft.item.ItemStack s) { return new int[][] { { 0, 1 } }; }
}
