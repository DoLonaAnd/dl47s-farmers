package com.claudechat.farmers.client;

import com.claudechat.farmers.block.TileFeeder;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Client-side outline of a feeder's working area (shown through walls), toggled from the GUIs. */
public class AreaPreview {
    private static final Set<BlockPos> SHOWN = new HashSet<BlockPos>();

    public static boolean shown(BlockPos feeder) { return SHOWN.contains(feeder); }
    public static void toggle(BlockPos feeder) { if (!SHOWN.remove(feeder)) SHOWN.add(feeder.func_185334_h()); }

    @SubscribeEvent
    public void render(RenderWorldLastEvent e) {
        if (SHOWN.isEmpty()) return;
        Minecraft mc = Minecraft.func_71410_x();
        Entity v = mc.func_175606_aa();
        if (v == null || mc.field_71441_e == null) return;
        float pt = e.getPartialTicks();
        double x = v.field_70142_S + (v.field_70165_t - v.field_70142_S) * pt;
        double y = v.field_70137_T + (v.field_70163_u - v.field_70137_T) * pt;
        double z = v.field_70136_U + (v.field_70161_v - v.field_70136_U) * pt;
        GlStateManager.func_179090_x();
        GlStateManager.func_179147_l();
        GlStateManager.func_179112_b(770, 771);
        GlStateManager.func_179097_i();
        GlStateManager.func_179132_a(false);
        GlStateManager.func_187441_d(2.5F);
        for (Iterator<BlockPos> it = SHOWN.iterator(); it.hasNext();) {
            BlockPos p = it.next();
            if (!(mc.field_71441_e.func_175625_s(p) instanceof TileFeeder)) { it.remove(); continue; }
            AxisAlignedBB box = TileFeeder.area(p).func_72317_d(-x, -y, -z);
            RenderGlobal.func_189697_a(box.func_186662_g(0.005), 1F, 0.85F, 0.2F, 0.9F);
            RenderGlobal.func_189697_a(new AxisAlignedBB(p).func_72317_d(-x, -y, -z).func_186662_g(0.01), 0.3F, 1F, 0.3F, 0.9F);
        }
        GlStateManager.func_187441_d(1F);
        GlStateManager.func_179132_a(true);
        GlStateManager.func_179126_j();
        GlStateManager.func_179084_k();
        GlStateManager.func_179098_w();
    }
}
