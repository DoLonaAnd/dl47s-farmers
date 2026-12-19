package com.claudechat.farmers.tractor;

import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.GuiHandler;
import com.claudechat.farmers.ItemFertilizer;
import com.claudechat.farmers.Util;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.BlockGrass;
import net.minecraft.block.BlockNetherWart;
import net.minecraft.block.BlockStem;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.IGrowable;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.items.ItemStackHandler;

/**
 * Rideable tractor. W/S drive, the mouse steers, Shift gets off. Sneak + right-click opens its inventory.
 * 1.12: the driver's client moves the tractor (like a boat); the server does the work when it moves.
 */
public class EntityTractor extends Entity {
    public static final int FUEL = 0, ATTACH = 1, CARGO0 = 2, CARGO = 27, SIZE = CARGO0 + CARGO;
    private static final DataParameter<Integer> D_ATTACH = EntityDataManager.func_187226_a(EntityTractor.class, DataSerializers.field_187192_b);
    private static final DataParameter<Integer> D_ENERGY = EntityDataManager.func_187226_a(EntityTractor.class, DataSerializers.field_187192_b);
    public static final double SPEED = 0.22, REVERSE = 0.1;
    private static final float TURN = 6F;

    public final ItemStackHandler inv = new ItemStackHandler(SIZE) {
        @Override public boolean isItemValid(int slot, ItemStack s) { return valid(slot, s); }
        @Override public ItemStack insertItem(int slot, ItemStack s, boolean sim) { return s.func_190926_b() || valid(slot, s) ? super.insertItem(slot, s, sim) : s; }
    };
    public int energy;
    public boolean work = true;
    private int fertCharges;
    private int lastBX = Integer.MIN_VALUE, lastBZ = Integer.MIN_VALUE;
    private double lastX, lastZ;
    private boolean haveLast;
    private int lerpSteps;
    private double lerpX, lerpY, lerpZ;
    private float lerpYaw;
    public float wheel, prevWheel;

    public EntityTractor(World w) {
        super(w);
        func_70105_a(1.4F, 1.6F);
        field_70156_m = true;
        field_70138_W = 1.0F;
    }

    @Override
    protected void func_70088_a() {
        field_70180_af.func_187214_a(D_ATTACH, Integer.valueOf(-1));
        field_70180_af.func_187214_a(D_ENERGY, Integer.valueOf(0));
    }

    public int attachment() { return field_70180_af.func_187225_a(D_ATTACH); }
    public int syncedEnergy() { return field_70180_af.func_187225_a(D_ENERGY); }

    static boolean valid(int slot, ItemStack s) {
        if (slot == FUEL) return isFuel(s);
        if (slot == ATTACH) return s.func_77973_b() instanceof ItemAttachment;
        return true;
    }

    // ---------------------------------------------------------------- interaction / riding

    @Override
    public boolean func_184230_a(EntityPlayer p, EnumHand hand) {
        if (p.func_70093_af()) {
            if (!field_70170_p.field_72995_K) p.openGui(Farmers.instance, GuiHandler.TRACTOR, field_70170_p, func_145782_y(), 0, 0);
            return true;
        }
        if (!field_70170_p.field_72995_K && !func_184207_aI()) p.func_184220_m(this);
        return true;
    }

    @Override
    public Entity func_184179_bs() {
        List<Entity> l = func_184188_bt();
        return l.isEmpty() ? null : l.get(0);
    }

    @Override public boolean func_70097_a(DamageSource src, float amount) { return false; }
    @Override public boolean func_70067_L() { return !field_70128_L; }
    @Override public boolean func_70104_M() { return false; }
    @Override public double func_70042_X() { return 0.75D; }
    @Override public void func_180430_e(float distance, float mul) {}

    @Override
    public void func_184232_k(Entity passenger) {
        if (!func_184196_w(passenger)) return;
        double r = Math.toRadians(field_70177_z), back = -0.375;
        passenger.func_70107_b(field_70165_t - Math.sin(r) * back, field_70163_u + func_70042_X() + passenger.func_70033_W(), field_70161_v + Math.cos(r) * back);
    }

    public void pickUp(EntityPlayer p) {
        if (field_70128_L) return;
        func_184226_ay();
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
        if (server) {
            refuel();
            ItemStack a = inv.getStackInSlot(ATTACH);
            int type = a.func_77973_b() instanceof ItemAttachment ? ((ItemAttachment) a.func_77973_b()).type : -1;
            if (attachment() != type) field_70180_af.func_187227_b(D_ATTACH, Integer.valueOf(type));
            if (syncedEnergy() != energy) field_70180_af.func_187227_b(D_ENERGY, Integer.valueOf(energy));
        }
        if (func_184186_bw()) {          // we move it: the driver's client, or the server when nobody drives
            lerpSteps = 0;
            drive();
        } else {
            field_70159_w = field_70181_x = field_70179_y = 0;
            if (lerpSteps > 0) {
                double x = field_70165_t + (lerpX - field_70165_t) / lerpSteps;
                double y = field_70163_u + (lerpY - field_70163_u) / lerpSteps;
                double z = field_70161_v + (lerpZ - field_70161_v) / lerpSteps;
                field_70177_z += MathHelper.func_76142_g(lerpYaw - field_70177_z) / lerpSteps;
                lerpSteps--;
                func_70107_b(x, y, z);
                func_70101_b(field_70177_z, 0F);
            }
        }
        // wheel animation + server-side work for every movement (ours or from the driver's client)
        if (!haveLast) { lastX = field_70165_t; lastZ = field_70161_v; haveLast = true; }
        double dx = field_70165_t - lastX, dz = field_70161_v - lastZ;
        double moved = Math.sqrt(dx * dx + dz * dz);
        lastX = field_70165_t; lastZ = field_70161_v;
        double r = Math.toRadians(field_70177_z);
        boolean backwards = -Math.sin(r) * dx + Math.cos(r) * dz < 0;
        wheel += (float) (backwards ? -moved : moved);
        field_70143_R = 0;
        if (server && moved > 0.01 && moved < 4) {
            energy = Math.max(0, energy - Farmers.TRACTOR[1]);
            int bx = MathHelper.func_76128_c(field_70165_t), bz = MathHelper.func_76128_c(field_70161_v);
            if (bx != lastBX || bz != lastBZ) {
                lastBX = bx; lastBZ = bz;
                if (work) work();
            }
        }
    }

    private void drive() {
        Entity c = func_184179_bs();
        EntityLivingBase rider = c instanceof EntityLivingBase ? (EntityLivingBase) c : null;
        int fuel = field_70170_p.field_72995_K ? syncedEnergy() : energy;
        double speed = 0;
        if (rider != null) {
            float d = MathHelper.func_76142_g(rider.field_70177_z - field_70177_z);
            field_70177_z += Math.max(-TURN, Math.min(TURN, d));
            float f = rider.field_191988_bg;
            if (fuel >= Farmers.TRACTOR[1] || Farmers.TRACTOR[1] == 0) speed = f > 0 ? SPEED : f < 0 ? -REVERSE : 0;
        }
        if (func_70090_H()) speed *= 0.5;
        double r = Math.toRadians(field_70177_z);
        field_70159_w = -Math.sin(r) * speed;
        field_70179_y = Math.cos(r) * speed;
        if (field_70122_E) field_70181_x = -0.04;
        else { field_70181_x -= 0.08; field_70181_x *= 0.98; }
        func_70091_d(MoverType.SELF, field_70159_w, field_70181_x, field_70179_y);
        func_70101_b(field_70177_z, 0F);
    }

    @Override
    public void func_180426_a(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
        lerpX = x; lerpY = y; lerpZ = z; lerpYaw = yaw;
        lerpSteps = 10;
    }

    // ---------------------------------------------------------------- fuel

    static int biofuel(ItemStack s) {
        IFluidHandlerItem h = FluidUtil.getFluidHandler(s);
        if (h == null) return 0;
        FluidStack f = h.drain(Integer.MAX_VALUE, false);
        return f != null && f.getFluid() == Farmers.biofuel ? f.amount : 0;
    }

    static IEnergyStorage battery(ItemStack s) {
        if (s.func_190926_b() || !s.hasCapability(CapabilityEnergy.ENERGY, null)) return null;
        IEnergyStorage e = s.getCapability(CapabilityEnergy.ENERGY, null);
        return e != null && e.canExtract() ? e : null;
    }

    public static boolean isFuel(ItemStack s) {
        return !s.func_190926_b() && (battery(s) != null || biofuel(s) > 0 || TileEntityFurnace.func_145952_a(s) > 0);
    }

    private void refuel() {
        ItemStack s = inv.getStackInSlot(FUEL);
        int room = Farmers.TRACTOR[0] - energy;
        if (s.func_190926_b() || room <= 0) return;
        IEnergyStorage bat = battery(s);
        if (bat != null) { energy += bat.extractEnergy(Math.min(room, 20000), false); return; }
        int mb = biofuel(s);
        if (mb > 0) {
            int value = mb * Farmers.TRACTOR[3];
            if (room < value && energy > 0) return;
            ItemStack one = s.func_77946_l(); one.func_190920_e(1);
            IFluidHandlerItem h = FluidUtil.getFluidHandler(one);
            FluidStack got = h.drain(mb, true);
            if (got == null || got.amount <= 0) return;
            energy = Math.min(Farmers.TRACTOR[0], energy + got.amount * Farmers.TRACTOR[3]);
            useOne(h.getContainer());
            return;
        }
        int burn = TileEntityFurnace.func_145952_a(s);
        if (burn <= 0) return;
        int value = burn * Farmers.TRACTOR[4];
        if (room < value && energy > 0) return;
        energy = Math.min(Farmers.TRACTOR[0], energy + value);
        useOne(s.func_77973_b().getContainerItem(s));
    }

    private void useOne(ItemStack container) {
        ItemStack s = inv.getStackInSlot(FUEL).func_77946_l();
        s.func_190918_g(1);
        if (s.func_190926_b()) { inv.setStackInSlot(FUEL, container == null ? ItemStack.field_190927_a : container); return; }
        inv.setStackInSlot(FUEL, s);
        if (container != null && !container.func_190926_b()) {
            ItemStack left = Util.insert(inv, container, CARGO0, SIZE);
            Util.drop(field_70170_p, field_70165_t, field_70163_u + 1, field_70161_v, left);
        }
    }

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

    private void work() {
        int type = attachment();
        if (type < 0) return;
        World w = field_70170_p;
        double r = Math.toRadians(field_70177_z);
        double px = Math.cos(r), pz = Math.sin(r);
        int fy = MathHelper.func_76128_c(field_70163_u + 0.5);
        BlockPos last = null;
        for (int k = -1; k <= 1; k++) {
            BlockPos p = new BlockPos(MathHelper.func_76128_c(field_70165_t + px * k), fy, MathHelper.func_76128_c(field_70161_v + pz * k));
            if (p.equals(last)) continue;
            last = p;
            switch (type) {
                case ItemAttachment.PLOW: plow(w, p); break;
                case ItemAttachment.SEEDER: seed(w, p); break;
                case ItemAttachment.HARVESTER: harvest(w, p); break;
                case ItemAttachment.SPREADER: fertilize(w, p); break;
            }
        }
    }

    private static void sound(World w, BlockPos p, String id) {
        SoundEvent s = SoundEvent.field_187505_a.func_82594_a(new ResourceLocation(id));
        if (s != null) w.func_184133_a(null, p, s, SoundCategory.BLOCKS, 0.8F, 1F);
    }

    private void plow(World w, BlockPos p) {
        BlockPos g = p.func_177977_b();
        IBlockState gs = w.func_180495_p(g);
        Block gb = gs.func_177230_c();
        if (!(gb == Blocks.field_150349_c || (gb == Blocks.field_150346_d && gs.func_177229_b(BlockDirt.field_176386_a) == BlockDirt.DirtType.DIRT))) return;
        Block above = w.func_180495_p(p).func_177230_c();
        boolean air = w.func_175623_d(p);
        if (!air && !(above instanceof BlockTallGrass || above instanceof BlockDoublePlant)) return;
        if (!pay()) return;
        if (!air) w.func_175698_g(p);
        w.func_175656_a(g, Blocks.field_150458_ak.func_176223_P());
        sound(w, g, "minecraft:item.hoe.till");
    }

    private void seed(World w, BlockPos p) {
        BlockPos g = p.func_177977_b();
        IBlockState gs = w.func_180495_p(g);
        if (gs.func_177230_c() != Blocks.field_150458_ak || !w.func_175623_d(p)) return;
        for (int i = CARGO0; i < SIZE; i++) {
            ItemStack s = inv.getStackInSlot(i);
            if (s.func_190926_b() || !(s.func_77973_b() instanceof IPlantable)) continue;
            IPlantable pl = (IPlantable) s.func_77973_b();
            if (pl.getPlantType(w, p) != EnumPlantType.Crop) continue;
            IBlockState plant = pl.getPlant(w, p);
            if (plant == null || !gs.func_177230_c().canSustainPlant(gs, w, g, EnumFacing.UP, pl)) continue;
            if (!pay()) return;
            w.func_175656_a(p, plant);
            inv.extractItem(i, 1, false);
            return;
        }
    }

    static boolean mature(World w, IBlockState s, BlockPos p) {
        Block b = s.func_177230_c();
        if (b instanceof BlockStem) return false;
        if (b instanceof BlockCrops) return ((BlockCrops) b).func_185525_y(s);
        if (b == Blocks.field_150388_bm) return s.func_177229_b(BlockNetherWart.field_176486_a) >= 3;
        if (b instanceof IGrowable && b instanceof IPlantable && ((IPlantable) b).getPlantType(w, p) == EnumPlantType.Crop)
            return !((IGrowable) b).func_176473_a(w, p, s, false);
        return false;
    }

    @SuppressWarnings("deprecation")
    private void harvest(World w, BlockPos p) {
        IBlockState s = w.func_180495_p(p);
        Block b = s.func_177230_c();
        if (b == Blocks.field_150440_ba || b == Blocks.field_150423_aK) {
            if (!pay()) return;
            store(b.getDrops(w, p, s, 0));
            w.func_175698_g(p);
            return;
        }
        if (b == Blocks.field_150436_aH) { // sugar cane: keep the bottom one
            BlockPos top = p.func_177984_a();
            while (w.func_180495_p(top).func_177230_c() == Blocks.field_150436_aH) top = top.func_177984_a();
            if (top.equals(p.func_177984_a()) || !pay()) return;
            for (BlockPos q = top.func_177977_b(); q.func_177956_o() > p.func_177956_o(); q = q.func_177977_b()) {
                store(b.getDrops(w, q, w.func_180495_p(q), 0));
                w.func_175698_g(q);
            }
            return;
        }
        if (b instanceof com.claudechat.farmers.crop.BlockStrawberry) {   // pick, keep the bush
            int age = s.func_177229_b(com.claudechat.farmers.crop.BlockStrawberry.AGE);
            if (age < 2 || !pay()) return;
            List<ItemStack> l = new java.util.ArrayList<ItemStack>();
            l.add(new ItemStack(com.claudechat.farmers.crop.Crops.strawberry, com.claudechat.farmers.crop.BlockStrawberry.fruit(age, field_70146_Z)));
            store(l);
            w.func_180501_a(p, s.func_177226_a(com.claudechat.farmers.crop.BlockStrawberry.AGE, 1), 2);
            return;
        }
        if (!mature(w, s, p) || !pay()) return;
        List<ItemStack> drops = b.getDrops(w, p, s, 0);
        IPlantable replant = null;
        for (ItemStack d : drops) {
            if (!d.func_190926_b() && d.func_77973_b() instanceof IPlantable && ((IPlantable) d.func_77973_b()).getPlant(w, p).func_177230_c() == b) {
                replant = (IPlantable) d.func_77973_b();
                d.func_190918_g(1);
                break;
            }
        }
        w.func_175718_b(2001, p, Block.func_176210_f(s));
        if (replant != null) w.func_175656_a(p, replant.getPlant(w, p));
        else w.func_175698_g(p);
        store(drops);
    }

    private void store(List<ItemStack> drops) {
        for (ItemStack d : drops) {
            if (d.func_190926_b()) continue;
            Util.drop(field_70170_p, field_70165_t, field_70163_u + 1, field_70161_v, Util.insert(inv, d, CARGO0, SIZE));
        }
    }

    private boolean takeFertilizer() {
        if (fertCharges > 0) { fertCharges--; return true; }
        for (int i = CARGO0; i < SIZE; i++) {
            if (inv.getStackInSlot(i).func_77973_b() instanceof ItemFertilizer) {
                inv.extractItem(i, 1, false);
                fertCharges = ItemFertilizer.TRACTOR_USES - 1;
                return true;
            }
        }
        for (int i = CARGO0; i < SIZE; i++) {
            ItemStack s = inv.getStackInSlot(i);
            if (s.func_77973_b() == Items.field_151100_aR && s.func_77960_j() == 15) { inv.extractItem(i, 1, false); return true; }
        }
        return false;
    }

    private void fertilize(World w, BlockPos p) {
        IBlockState s = w.func_180495_p(p);
        Block b = s.func_177230_c();
        if (!(b instanceof IGrowable) || !(b instanceof IPlantable) || b instanceof BlockGrass || b instanceof BlockTallGrass || b instanceof BlockDoublePlant) return;
        IGrowable g = (IGrowable) b;
        if (!g.func_176473_a(w, p, s, false)) return;
        if (energy < Farmers.TRACTOR[2] || !takeFertilizer()) return;
        pay();
        if (g.func_180670_a(w, field_70146_Z, p, s)) g.func_176474_b(w, field_70146_Z, p, s);
        w.func_175718_b(2005, p, 0);
    }

    // ---------------------------------------------------------------- save

    public void save(NBTTagCompound t) {
        t.func_74782_a("Inv", inv.serializeNBT());
        t.func_74768_a("Energy", energy);
        t.func_74757_a("Work", work);
        t.func_74768_a("Fert", fertCharges);
    }

    public void load(NBTTagCompound t) {
        if (t.func_74764_b("Inv")) {
            NBTTagCompound c = t.func_74775_l("Inv").func_74737_b();
            c.func_74768_a("Size", SIZE);
            inv.deserializeNBT(c);
        }
        energy = Math.max(0, Math.min(Farmers.TRACTOR[0], t.func_74762_e("Energy")));
        work = !t.func_74764_b("Work") || t.func_74767_n("Work");
        fertCharges = Math.max(0, t.func_74762_e("Fert"));
    }

    @Override protected void func_70037_a(NBTTagCompound t) { load(t); }
    @Override protected void func_70014_b(NBTTagCompound t) { save(t); }

    public boolean usableBy(EntityPlayer p) { return !field_70128_L && p.func_70068_e(this) <= 64D; }
}
