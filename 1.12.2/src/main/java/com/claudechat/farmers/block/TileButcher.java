package com.claudechat.farmers.block;

import com.claudechat.farmers.Util;
import com.mojang.authlib.GameProfile;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.items.IItemHandler;

/**
 * Butcher: sits on a feeder. When a kind of animal in the feeder's area reaches `trigger`,
 * it culls `kill` grown-ups of that kind (always leaving 2 adults) and keeps the drops and XP.
 */
public class TileButcher extends TileInv implements ITickable {
    public static final int SLOTS = 18, CHECK = 200;     // check every 10 seconds
    public static final int MAX_TRIGGER = 256, MAX_KILL = 64;
    private static final GameProfile PROFILE = new GameProfile(UUID.fromString("7c2b4c1e-4d1a-4a8f-9b0e-d47f0a8b5e11"), "[DL47s Butcher]");
    /** The butcher currently killing (drops event goes here). Server thread only. */
    private static TileButcher current;
    private static Method xpMethod;

    public int trigger = 20, kill = 5, xp, lastKilled;
    public boolean enabled = true;
    private int timer;

    public TileButcher() { super(SLOTS); }

    @Override public boolean valid(int slot, ItemStack s) { return true; }

    /** Pipes and hoppers can only take things out. */
    @Override protected IItemHandler pipes(EnumFacing f) {
        return new net.minecraftforge.items.wrapper.RangedWrapper(inv, 0, SLOTS) {
            @Override public ItemStack insertItem(int slot, ItemStack s, boolean sim) { return s; }
        };
    }

    public boolean onFeeder() { return func_145831_w().func_175625_s(field_174879_c.func_177977_b()) instanceof TileFeeder; }

    @Override
    public void func_73660_a() {
        World w = func_145831_w();
        if (w.field_72995_K || ++timer < CHECK) return;
        timer = 0;
        if (!enabled || !onFeeder() || !(w instanceof WorldServer)) return;
        List<EntityAnimal> list = w.func_72872_a(EntityAnimal.class, TileFeeder.area(field_174879_c.func_177977_b()));
        Map<Class<?>, List<EntityAnimal>> byKind = new HashMap<Class<?>, List<EntityAnimal>>();
        for (EntityAnimal a : list) {
            if (!a.func_70089_S()) continue;
            List<EntityAnimal> l = byKind.get(a.getClass());
            if (l == null) byKind.put(a.getClass(), l = new ArrayList<EntityAnimal>());
            l.add(a);
        }
        int killed = 0;
        for (List<EntityAnimal> l : byKind.values()) {
            if (l.size() < trigger) continue;
            List<EntityAnimal> adults = new ArrayList<EntityAnimal>();
            for (EntityAnimal a : l)
                if (!a.func_70631_g_() && !a.func_145818_k_() && !a.func_110167_bD() && !a.func_184218_aH()
                        && !(a instanceof EntityTameable && ((EntityTameable) a).func_70909_n())) adults.add(a);
            int n = Math.min(kill, adults.size() - 2);
            for (int i = 0; i < n; i++) if (cull((WorldServer) w, adults.get(i))) killed++;
        }
        lastKilled = killed;
        if (killed > 0) func_70296_d();
    }

    private boolean cull(WorldServer w, EntityAnimal a) {
        FakePlayer fp = FakePlayerFactory.get(w, PROFILE);
        fp.func_70107_b(field_174879_c.func_177958_n() + 0.5, field_174879_c.func_177956_o() + 0.5, field_174879_c.func_177952_p() + 0.5);
        int exp = experience(a, fp);
        current = this;
        try {
            a.field_70172_ad = 0;
            a.func_70097_a(DamageSource.func_76365_a(fp), a.func_110143_aJ() + 1000F);
        } finally { current = null; }
        if (a.func_70089_S()) return false;
        xp = (int) Math.min(Integer.MAX_VALUE / 2, (long) xp + exp);
        a.func_70106_y();          // gone at once: no death animation, no XP orbs (the XP is stored)
        return true;
    }

    private static int experience(EntityAnimal a, EntityPlayer p) {
        try {
            if (xpMethod == null) {
                xpMethod = net.minecraft.entity.EntityLivingBase.class.getDeclaredMethod("func_70693_a", EntityPlayer.class);
                xpMethod.setAccessible(true);
            }
            return (Integer) xpMethod.invoke(a, p);
        } catch (Throwable t) {
            return 1 + a.func_70681_au().nextInt(3);
        }
    }

    /** Called from FarmEvents: store the drops of an animal we just killed. */
    public static void onDrops(LivingDropsEvent e) {
        TileButcher t = current;
        if (t == null || !(e.getSource().func_76346_g() instanceof FakePlayer)) return;
        for (Iterator<EntityItem> it = e.getDrops().iterator(); it.hasNext();) {
            EntityItem ei = it.next();
            ItemStack left = Util.insert(t.inv, ei.func_92059_d().func_77946_l(), 0, SLOTS);
            if (left.func_190926_b()) it.remove();
            else ei.func_92058_a(left);
        }
    }

    public void giveXp(EntityPlayer p) {
        if (xp <= 0) return;
        p.func_71023_q(xp);
        xp = 0;
        func_70296_d();
    }

    public void change(int op) {
        switch (op) {
            case MsgTile.BUTCHER_POWER: enabled = !enabled; break;
            case MsgTile.BUTCHER_TRIGGER_UP: trigger = Math.min(MAX_TRIGGER, trigger + 1); break;
            case MsgTile.BUTCHER_TRIGGER_UP10: trigger = Math.min(MAX_TRIGGER, trigger + 10); break;
            case MsgTile.BUTCHER_TRIGGER_DOWN: trigger = Math.max(3, trigger - 1); break;
            case MsgTile.BUTCHER_TRIGGER_DOWN10: trigger = Math.max(3, trigger - 10); break;
            case MsgTile.BUTCHER_KILL_UP: kill = Math.min(MAX_KILL, kill + 1); break;
            case MsgTile.BUTCHER_KILL_DOWN: kill = Math.max(1, kill - 1); break;
        }
        func_70296_d();
    }

    public int secondsLeft() { return Math.max(0, (CHECK - timer + 19) / 20); }

    @Override public void func_145839_a(NBTTagCompound t) {
        super.func_145839_a(t);
        enabled = !t.func_74767_n("Off");
        if (t.func_74764_b("Trigger")) trigger = Math.max(3, Math.min(MAX_TRIGGER, t.func_74762_e("Trigger")));
        if (t.func_74764_b("Kill")) kill = Math.max(1, Math.min(MAX_KILL, t.func_74762_e("Kill")));
        xp = Math.max(0, t.func_74762_e("Xp"));
        lastKilled = t.func_74762_e("Last");
    }

    @Override public NBTTagCompound func_189515_b(NBTTagCompound t) {
        super.func_189515_b(t);
        t.func_74757_a("Off", !enabled);
        t.func_74768_a("Trigger", trigger);
        t.func_74768_a("Kill", kill);
        t.func_74768_a("Xp", xp);
        t.func_74768_a("Last", lastKilled);
        return t;
    }
}
