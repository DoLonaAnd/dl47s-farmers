package com.claudechat.farmers;

import com.claudechat.farmers.block.TileScarecrow;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class FarmEvents {
    /** Butcher: keep the drops of animals it culls. */
    @SubscribeEvent
    public void onDrops(net.minecraftforge.event.entity.living.LivingDropsEvent e) { com.claudechat.farmers.block.TileButcher.onDrops(e); }

    /** Scarecrow: nothing tramples farmland near it. */
    @SubscribeEvent
    public void onFall(LivingFallEvent e) {
        EntityLivingBase en = e.getEntityLiving();
        if (en.field_70170_p.field_72995_K) return;
        BlockPos p = new BlockPos(en.field_70165_t, en.field_70163_u - 0.2, en.field_70161_v);
        if (en.field_70170_p.func_180495_p(p).func_177230_c() != Blocks.field_150458_ak && en.field_70170_p.func_180495_p(p.func_177977_b()).func_177230_c() != Blocks.field_150458_ak) return;
        if (TileScarecrow.protects(en.field_70170_p, en.field_70165_t, en.field_70163_u, en.field_70161_v)) e.setDistance(0F);
    }

    /** Scarecrow: no monsters spawn near it. */
    @SubscribeEvent
    public void onSpawn(LivingSpawnEvent.CheckSpawn e) {
        if (!(e.getEntityLiving() instanceof IMob) || e.getWorld().field_72995_K) return;
        if (TileScarecrow.protects(e.getWorld(), e.getX(), e.getY(), e.getZ())) e.setResult(Event.Result.DENY);
    }
}
