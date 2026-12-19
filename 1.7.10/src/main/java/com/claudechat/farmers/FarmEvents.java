package com.claudechat.farmers;

import com.claudechat.farmers.block.TileScarecrow;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;

public class FarmEvents {
    private static final ConcurrentLinkedQueue<Runnable> LATER = new ConcurrentLinkedQueue<Runnable>();

    /** Run on the server thread (network handlers run on the netty thread in 1.7.10). */
    public static void later(Runnable r) { LATER.add(r); }

    public FarmEvents() { FMLCommonHandler.instance().bus().register(new Ticker()); }

    public static class Ticker {
        @SubscribeEvent
        public void onServerTick(TickEvent.ServerTickEvent e) {
            if (e.phase != TickEvent.Phase.START) return;
            Runnable r;
            while ((r = LATER.poll()) != null) {
                try { r.run(); } catch (Throwable t) { t.printStackTrace(); }
            }
        }
    }

    /** Scarecrow: nothing tramples farmland near it. */
    @SubscribeEvent
    public void onFall(LivingFallEvent e) {
        EntityLivingBase en = e.entityLiving;
        if (en.field_70170_p.field_72995_K) return;
        int x = MathHelper.func_76128_c(en.field_70165_t), y = MathHelper.func_76128_c(en.field_70163_u - 0.2), z = MathHelper.func_76128_c(en.field_70161_v);
        if (en.field_70170_p.func_147439_a(x, y, z) != Blocks.field_150458_ak && en.field_70170_p.func_147439_a(x, y - 1, z) != Blocks.field_150458_ak) return;
        if (TileScarecrow.protects(en.field_70170_p, en.field_70165_t, en.field_70163_u, en.field_70161_v)) e.distance = 0F;
    }

    /** Scarecrow: no monsters spawn near it. */
    @SubscribeEvent
    public void onSpawn(LivingSpawnEvent.CheckSpawn e) {
        if (!(e.entityLiving instanceof IMob) || e.world.field_72995_K) return;
        if (TileScarecrow.protects(e.world, e.x, e.y, e.z)) e.setResult(Event.Result.DENY);
    }
}
