package com.claudechat.farmers.client;

import com.claudechat.farmers.tractor.EntityTractor;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderTractor extends Render {
    private static final ResourceLocation TEX = new ResourceLocation("dl47sfarmers", "textures/entity/tractor.png");
    private final ModelTractor m = new ModelTractor();
    private final ModelRenderer[] attach = { m.a0, m.a1, m.a2, m.a3 };

    public RenderTractor() { field_76989_e = 0.9F; }

    @Override
    public void func_76986_a(Entity e, double x, double y, double z, float yaw, float pt) {
        EntityTractor t = (EntityTractor) e;
        GL11.glPushMatrix();
        GL11.glTranslatef((float) x, (float) y + 1.5F, (float) z);
        GL11.glRotatef(180F - yaw, 0F, 1F, 0F);
        GL11.glScalef(-1F, -1F, 1F);
        func_110777_b(e);
        float dist = t.prevWheel + (t.wheel - t.prevWheel) * pt;
        m.rearL.field_78795_f = m.rearR.field_78795_f = -dist / 0.4375F;
        m.frontL.field_78795_f = m.frontR.field_78795_f = -dist / 0.25F;
        float s = 0.0625F;
        m.body.func_78785_a(s);
        m.rearL.func_78785_a(s);
        m.rearR.func_78785_a(s);
        m.frontL.func_78785_a(s);
        m.frontR.func_78785_a(s);
        int a = t.attachment();
        if (a >= 0 && a < attach.length) attach[a].func_78785_a(s);
        GL11.glPopMatrix();
    }

    @Override protected ResourceLocation func_110775_a(Entity e) { return TEX; }
}
