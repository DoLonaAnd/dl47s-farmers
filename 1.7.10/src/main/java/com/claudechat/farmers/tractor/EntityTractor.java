package com.claudechat.farmers.tractor;

import cofh.api.energy.IEnergyContainerItem;
import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.GuiHandler;
import com.claudechat.farmers.Util;
import com.claudechat.farmers.ItemFertilizer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.BlockGrass;
import net.minecraft.block.BlockStem;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.IGrowable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;

/** Rideable tractor. W/S drive, the mouse steers, Shift gets off. Sneak + right-click opens its inventory. */
public class EntityTractor extends Entity implements IInventory {
    public static final int FUEL = 0, ATTACH = 1, CARGO0 = 2, CARGO = 27, SIZE = CARGO0 + CARGO;
    private static final int DW_ATTACH = 20, DW_ENERGY = 21;
    public static final double SPEED = 0.22, REVERSE = 0.1;
    private static final float TURN = 6F;

    private final ItemStack[] inv = new ItemStack[SIZE];
    public int energy;
    public boolean work = true;
    /** Uses left from the last fertilizer item put into the spreader. */
    private int fertCharges;
    private int lastBX = Integer.MIN_VALUE, lastBZ = Integer.MIN_VALUE;
    // client interpolation (when someone else drives)
    private int lerpSteps;
    private double lerpX, lerpY, lerpZ;
    private float lerpYaw;
    /** For the renderer: distance driven (wheel spin). */
    public float wheel, prevWheel;

    public EntityTractor(World w) {
        super(w);
        func_70105_a(1.4F, 1.6F);
        field_70156_m = true;
        field_70138_W = 1.0F;
    }

    @Override
    protected void func_70088_a() {
        field_70180_af.func_75682_a(DW_ATTACH, Integer.valueOf(-1));
        field_70180_af.func_75682_a(DW_ENERGY, Integer.valueOf(0));
    }

    public int attachment() { return field_70180_af.func_75679_c(DW_ATTACH); }
    public int syncedEnergy() { return field_70180_af.func_75679_c(DW_ENERGY); }

    // ---------------------------------------------------------------- interaction

    @Override
    public boolean func_130002_c(EntityPlayer p) {
        if (p.func_70093_af()) {
            if (!field_70170_p.field_72995_K) p.openGui(Farmers.instance, GuiHandler.TRACTOR, field_70170_p, func_145782_y(), 0, 0);
            return true;
        }
        if (field_70153_n != null && field_70153_n != p) return true;
        if (!field_70170_p.field_72995_K && field_70153_n == null) p.func_70078_a(this);
        return true;
    }

    @Override public boolean func_70097_a(DamageSource src, float amount) { return false; }
    @Override public boolean func_70067_L() { return !field_70128_L; }
    @Override public boolean func_70104_M() { return false; }
    @Override public double func_70042_X() { return 0.9D; }
    @Override protected boolean func_70041_e_() { return false; }
    @Override protected void func_70069_a(float distance) {}

    @Override
    public void func_70043_V() {
        if (field_70153_n == null) return;
        double r = Math.toRadians(field_70177_z), back = -0.375;
        field_70153_n.func_70107_b(field_70165_t - Math.sin(r) * back, field_70163_u + func_70042_X() + field_70153_n.func_70033_W(), field_70161_v + Math.cos(r) * back);
    }

    /** Pack this tractor (with its contents) into an item and give it to the player. */
    public void pickUp(EntityPlayer p) {
        if (field_70128_L) return;
        if (field_70153_n != null) field_70153_n.func_70078_a(null);
        ItemStack st = new ItemStack(Farmers.tractorItem);
        NBTTagCompound t = new NBTTagCompound();
        save(t);
        NBTTagCompound root = new NBTTagCompound();
        root.func_74782_a("Tractor", t);
        st.func_77982_d(root);
        if (!p.field_71071_by.func_70441_a(st)) Util.drop(field_70170_p, p.field_70165_t, p.field_70163_u, p.field_70161_v, st);
        func_70106_y();
    }

    // ---------------------------------------------------------------- update

    @Override
    public void func_70071_h_() {
        super.func_70071_h_();
        prevWheel = wheel;
        boolean server = !field_70170_p.field_72995_K;
        boolean local = !server && Farmers.proxy.isLocalPlayer(field_70153_n);
        if (!server && !local) {
            if (lerpSteps > 0) {
                double x = field_70165_t + (lerpX - field_70165_t) / lerpSteps;
                double y = field_70163_u + (lerpY - field_70163_u) / lerpSteps;
                double z = field_70161_v + (lerpZ - field_70161_v) / lerpSteps;
                double dx = x - field_70165_t, dz = z - field_70161_v;
                wheel += (float) Math.sqrt(dx * dx + dz * dz);
                field_70177_z += MathHelper.func_76142_g(lerpYaw - field_70177_z) / lerpSteps;
                lerpSteps--;
                func_70107_b(x, y, z);
                func_70101_b(field_70177_z, 0F);
            }
            return;
        }
        if (server) {
            refuel();
            ItemStack a = inv[ATTACH];
            int type = a != null && a.func_77973_b() instanceof ItemAttachment ? ((ItemAttachment) a.func_77973_b()).type : -1;
            if (attachment() != type) field_70180_af.func_75692_b(DW_ATTACH, Integer.valueOf(type));
            if (syncedEnergy() != energy) field_70180_af.func_75692_b(DW_ENERGY, Integer.valueOf(energy));
        }
        drive(server);
    }

    private void drive(boolean server) {
        EntityLivingBase rider = field_70153_n instanceof EntityLivingBase ? (EntityLivingBase) field_70153_n : null;
        int fuel = server ? energy : syncedEnergy();
        double speed = 0;
        if (rider != null) {
            float d = MathHelper.func_76142_g(rider.field_70177_z - field_70177_z);
            field_70177_z += Math.max(-TURN, Math.min(TURN, d));
            float f = rider.field_70701_bs;
            if (fuel >= Farmers.TRACTOR[1] || Farmers.TRACTOR[1] == 0) speed = f > 0 ? SPEED : f < 0 ? -REVERSE : 0;
        }
        if (func_70090_H()) speed *= 0.5;
        double r = Math.toRadians(field_70177_z);
        field_70159_w = -Math.sin(r) * speed;
        field_70179_y = Math.cos(r) * speed;
        if (field_70122_E) field_70181_x = -0.04;
        else { field_70181_x -= 0.08; field_70181_x *= 0.98; }
        double ox = field_70165_t, oz = field_70161_v;
        func_70091_d(field_70159_w, field_70181_x, field_70179_y);
        func_70101_b(field_70177_z, 0F);
        field_70143_R = 0;
        double dx = field_70165_t - ox, dz = field_70161_v - oz;
        double moved = Math.sqrt(dx * dx + dz * dz);
        wheel += (float) (speed < 0 ? -moved : moved);
        if (server && moved > 0.01) {
            energy = Math.max(0, energy - Farmers.TRACTOR[1]);
            int bx = MathHelper.func_76128_c(field_70165_t), bz = MathHelper.func_76128_c(field_70161_v);
            if (bx != lastBX || bz != lastBZ) {
                lastBX = bx; lastBZ = bz;
                if (work) work();
            }
        }
    }

    @Override
    public void func_70056_a(double x, double y, double z, float yaw, float pitch, int steps) {
        if (Farmers.proxy.isLocalPlayer(field_70153_n)) return; // we predict our own driving
        lerpX = x; lerpY = y; lerpZ = z; lerpYaw = yaw;
        lerpSteps = steps + 2;
    }

    // ---------------------------------------------------------------- fuel

    /** Biofuel (mB) in a filled container that we can burn, or 0. */
    static int biofuel(ItemStack s) {
        FluidStack f = FluidContainerRegistry.getFluidForFilledItem(s);
        return f != null && f.getFluid() == Farmers.biofuel ? f.amount : 0;
    }

    public static boolean isFuel(ItemStack s) {
        return s != null && (s.func_77973_b() instanceof IEnergyContainerItem || biofuel(s) > 0 || TileEntityFurnace.func_145952_a(s) > 0);
    }

    private void refuel() {
        ItemStack s = inv[FUEL];
        int room = Farmers.TRACTOR[0] - energy;
        if (s == null || room <= 0) return;
        if (s.func_77973_b() instanceof IEnergyContainerItem) {
            energy += ((IEnergyContainerItem) s.func_77973_b()).extractEnergy(s, Math.min(room, 20000), false);
            return;
        }
        int mb = biofuel(s);
        if (mb > 0) {
            int value = mb * Farmers.TRACTOR[3];
            if (room < value && energy > 0) return;
            energy = Math.min(Farmers.TRACTOR[0], energy + value);
            ItemStack empty = FluidContainerRegistry.drainFluidContainer(s);
            useOne(empty);
            return;
        }
        int burn = TileEntityFurnace.func_145952_a(s);
        if (burn <= 0) return;
        int value = burn * Farmers.TRACTOR[4];
        if (room < value && energy > 0) return;
        energy = Math.min(Farmers.TRACTOR[0], energy + value);
        useOne(s.func_77973_b().getContainerItem(s));
    }

    /** Use one item of the fuel slot; its leftover container goes back there (or into the cargo). */
    private void useOne(ItemStack container) {
        ItemStack s = inv[FUEL];
        s.field_77994_a--;
        if (s.field_77994_a <= 0) inv[FUEL] = container;
        else if (container != null) {
            ItemStack left = Util.insert(this, container, CARGO0, SIZE);
            if (left != null) Util.drop(field_70170_p, field_70165_t, field_70163_u + 1, field_70161_v, left);
        }
        func_70296_d();
    }

    /** Accept fuel from a fuel station. */
    public int addEnergy(int rf) {
        int n = Math.max(0, Math.min(rf, Farmers.TRACTOR[0] - energy));
        energy += n;
        return n;
    }

    // ---------------------------------------------------------------- work

    private boolean pay() {
        if (energy < Farmers.TRACTOR[2]) return false;
        energy -= Farmers.TRACTOR[2];
        return true;
    }

    /** Works the 3 blocks across the tractor at its current position. */
    private void work() {
        int type = attachment();
        if (type < 0) return;
        World w = field_70170_p;
        double r = Math.toRadians(field_70177_z);
        double px = Math.cos(r), pz = Math.sin(r); // sideways
        int fy = MathHelper.func_76128_c(field_70163_u + 0.5);
        int lx = Integer.MIN_VALUE, lz = Integer.MIN_VALUE;
        for (int k = -1; k <= 1; k++) {
            int x = MathHelper.func_76128_c(field_70165_t + px * k), z = MathHelper.func_76128_c(field_70161_v + pz * k);
            if (x == lx && z == lz) continue;
            lx = x; lz = z;
            switch (type) {
                case ItemAttachment.PLOW: plow(w, x, fy, z); break;
                case ItemAttachment.SEEDER: seed(w, x, fy, z); break;
                case ItemAttachment.HARVESTER: harvest(w, x, fy, z); break;
                case ItemAttachment.SPREADER: fertilize(w, x, fy, z); break;
            }
        }
    }

    private void plow(World w, int x, int y, int z) {
        Block g = w.func_147439_a(x, y - 1, z);
        if (!(g == Blocks.field_150349_c || (g == Blocks.field_150346_d && w.func_72805_g(x, y - 1, z) == 0))) return;
        Block above = w.func_147439_a(x, y, z);
        boolean air = above.isAir(w, x, y, z);
        if (!air && !(above instanceof BlockTallGrass || above instanceof BlockDoublePlant)) return;
        if (!pay()) return;
        if (!air) w.func_147468_f(x, y, z);
        w.func_147449_b(x, y - 1, z, Blocks.field_150458_ak);
        w.func_72908_a(x + 0.5, y, z + 0.5, "step.gravel", 0.6F, 0.9F);
    }

    private void seed(World w, int x, int y, int z) {
        Block g = w.func_147439_a(x, y - 1, z);
        if (g != Blocks.field_150458_ak || !w.func_147437_c(x, y, z)) return;
        for (int i = CARGO0; i < SIZE; i++) {
            ItemStack s = inv[i];
            if (s == null || !(s.func_77973_b() instanceof IPlantable)) continue;
            IPlantable pl = (IPlantable) s.func_77973_b();
            if (pl.getPlantType(w, x, y, z) != EnumPlantType.Crop) continue;
            Block plant = pl.getPlant(w, x, y, z);
            if (plant == null || !g.canSustainPlant(w, x, y - 1, z, ForgeDirection.UP, pl)) continue;
            if (!pay()) return;
            w.func_147465_d(x, y, z, plant, pl.getPlantMetadata(w, x, y, z), 3);
            func_70298_a(i, 1);
            return;
        }
    }

    static boolean mature(World w, Block b, int x, int y, int z, int meta) {
        if (b instanceof BlockStem) return false;
        if (b instanceof BlockCrops) return meta >= 7;
        if (b == Blocks.field_150388_bm) return meta >= 3;
        if (b instanceof IGrowable && b instanceof IPlantable && ((IPlantable) b).getPlantType(w, x, y, z) == EnumPlantType.Crop)
            return !((IGrowable) b).func_149851_a(w, x, y, z, false);
        return false;
    }

    private void harvest(World w, int x, int y, int z) {
        Block b = w.func_147439_a(x, y, z);
        int meta = w.func_72805_g(x, y, z);
        if (b == Blocks.field_150440_ba || b == Blocks.field_150423_aK) { // melon / pumpkin
            if (!pay()) return;
            store(b.getDrops(w, x, y, z, meta, 0));
            w.func_147468_f(x, y, z);
            return;
        }
        if (b == Blocks.field_150436_aH) { // sugar cane: keep the bottom one
            int top = y + 1;
            while (w.func_147439_a(x, top, z) == Blocks.field_150436_aH) top++;
            if (top == y + 1 || !pay()) return;
            for (int yy = top - 1; yy > y; yy--) {
                store(Blocks.field_150436_aH.getDrops(w, x, yy, z, 0, 0));
                w.func_147468_f(x, yy, z);
            }
            return;
        }
        if (!mature(w, b, x, y, z, meta) || !pay()) return;
        ArrayList<ItemStack> drops = b.getDrops(w, x, y, z, meta, 0);
        IPlantable replant = null;
        for (ItemStack d : drops) {
            if (d != null && d.field_77994_a > 0 && d.func_77973_b() instanceof IPlantable && ((IPlantable) d.func_77973_b()).getPlant(w, x, y, z) == b) {
                replant = (IPlantable) d.func_77973_b();
                d.field_77994_a--;
                break;
            }
        }
        if (replant != null) w.func_72921_c(x, y, z, replant.getPlantMetadata(w, x, y, z), 3);
        else w.func_147468_f(x, y, z);
        w.func_72926_e(2001, x, y, z, Block.func_149682_b(b) + (meta << 12));
        store(drops);
    }

    private void store(List<ItemStack> drops) {
        for (ItemStack d : drops) {
            if (d == null || d.field_77994_a <= 0) continue;
            ItemStack left = Util.insert(this, d, CARGO0, SIZE);
            if (left != null) Util.drop(field_70170_p, field_70165_t, field_70163_u + 1, field_70161_v, left);
        }
    }

    private boolean takeFertilizer() {
        if (fertCharges > 0) { fertCharges--; return true; }
        for (int i = CARGO0; i < SIZE; i++) {
            ItemStack s = inv[i];
            if (s != null && s.func_77973_b() instanceof ItemFertilizer) {
                func_70298_a(i, 1);
                fertCharges = ItemFertilizer.TRACTOR_USES - 1;
                return true;
            }
        }
        for (int i = CARGO0; i < SIZE; i++) {
            ItemStack s = inv[i];
            if (s != null && s.func_77973_b() == Items.field_151100_aR && s.func_77960_j() == 15) { func_70298_a(i, 1); return true; }
        }
        return false;
    }

    private void fertilize(World w, int x, int y, int z) {
        Block b = w.func_147439_a(x, y, z);
        if (!(b instanceof IGrowable) || !(b instanceof IPlantable) || b instanceof BlockGrass || b instanceof BlockTallGrass || b instanceof BlockDoublePlant) return;
        IGrowable g = (IGrowable) b;
        if (!g.func_149851_a(w, x, y, z, false)) return;
        if (energy < Farmers.TRACTOR[2] || !takeFertilizer()) return;
        pay();
        if (g.func_149852_a(w, field_70146_Z, x, y, z)) g.func_149853_b(w, field_70146_Z, x, y, z);
        w.func_72926_e(2005, x, y, z, 0);
    }

    // ---------------------------------------------------------------- save

    public void save(NBTTagCompound t) {
        t.func_74782_a("Items", Util.save(inv));
        t.func_74768_a("Energy", energy);
        t.func_74757_a("Work", work);
        t.func_74768_a("Fert", fertCharges);
    }

    public void load(NBTTagCompound t) {
        Util.load(inv, t.func_150295_c("Items", 10));
        energy = Math.max(0, Math.min(Farmers.TRACTOR[0], t.func_74762_e("Energy")));
        work = !t.func_74764_b("Work") || t.func_74767_n("Work");
        fertCharges = Math.max(0, t.func_74762_e("Fert"));
    }

    @Override protected void func_70037_a(NBTTagCompound t) { load(t); }
    @Override protected void func_70014_b(NBTTagCompound t) { save(t); }

    // ---------------------------------------------------------------- IInventory

    @Override public int func_70302_i_() { return SIZE; }
    @Override public ItemStack func_70301_a(int i) { return inv[i]; }
    @Override public ItemStack func_70298_a(int i, int n) {
        if (inv[i] == null) return null;
        ItemStack r;
        if (inv[i].field_77994_a <= n) { r = inv[i]; inv[i] = null; }
        else { r = inv[i].func_77979_a(n); }
        func_70296_d();
        return r;
    }
    @Override public ItemStack func_70304_b(int i) { ItemStack r = inv[i]; inv[i] = null; return r; }
    @Override public void func_70299_a(int i, ItemStack s) { inv[i] = s; func_70296_d(); }
    @Override public String func_145825_b() { return "container." + Farmers.MODID + ".tractor"; }
    @Override public boolean func_145818_k_() { return false; }
    @Override public int func_70297_j_() { return 64; }
    @Override public void func_70296_d() {}
    @Override public boolean func_70300_a(EntityPlayer p) { return !field_70128_L && p.func_70068_e(this) <= 64D; }
    @Override public void func_70295_k_() {}
    @Override public void func_70305_f() {}
    @Override public boolean func_94041_b(int i, ItemStack s) {
        if (i == FUEL) return isFuel(s);
        if (i == ATTACH) return s != null && s.func_77973_b() instanceof ItemAttachment;
        return true;
    }
}
