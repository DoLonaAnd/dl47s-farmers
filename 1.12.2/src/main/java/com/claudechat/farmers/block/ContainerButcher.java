package com.claudechat.farmers.block;

import com.claudechat.farmers.ContainerBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;

public class ContainerButcher extends ContainerBase {
    public final TileButcher te;

    public ContainerButcher(InventoryPlayer pi, TileButcher te) {
        super(te.inv, 7);
        this.te = te;
        for (int i = 0; i < TileButcher.SLOTS; i++) func_75146_a(new SlotOut(te.inv, i, 8 + (i % 9) * 18, 72 + (i / 9) * 18));
        playerSlots(pi, 122);
    }

    @Override protected int[] values() {
        return new int[] { te.enabled ? 1 : 0, te.trigger, te.kill, te.xp, te.lastKilled, te.secondsLeft(), te.onFeeder() ? 1 : 0 };
    }
    @Override public boolean usable(EntityPlayer p) { return te.usableBy(p); }
    @Override protected int[][] shiftTargets(ItemStack s) { return new int[0][]; }
}
