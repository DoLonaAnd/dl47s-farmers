package com.claudechat.farmers;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public class ItemBlockInfo extends ItemBlock {
    public ItemBlockInfo(Block b) { super(b); }

    @Override @SuppressWarnings({ "rawtypes", "unchecked" })
    public void func_77624_a(ItemStack s, EntityPlayer p, List l, boolean adv) {
        if (field_150939_a instanceof InfoBlock) ((InfoBlock) field_150939_a).info(l);
        if (field_150939_a instanceof com.claudechat.farmers.block.BlockSilo) com.claudechat.farmers.block.BlockSilo.contents(s, l);
    }
}
