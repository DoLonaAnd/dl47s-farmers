package com.claudechat.farmers;

import com.claudechat.farmers.block.*;
import com.claudechat.farmers.crop.*;
import com.claudechat.farmers.tractor.*;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.ShapedOreRecipe;

@Mod(modid = Farmers.MODID, name = "DL47s Farmers", version = Farmers.VERSION)
public class Farmers {
    public static final String MODID = "dl47sfarmers";
    public static final String VERSION = "1.0.1";

    @Mod.Instance(MODID) public static Farmers instance;
    @SidedProxy(clientSide = "com.claudechat.farmers.client.ClientProxy", serverSide = "com.claudechat.farmers.CommonProxy")
    public static CommonProxy proxy;
    public static SimpleNetworkWrapper net;

    public static final CreativeTabs TAB = new CreativeTabs(MODID) {
        @Override public Item func_78016_d() { return tractorItem; }
    };

    // ---- config ----
    /** Tractor: [capacity RF, RF per tick while moving, RF per worked block, RF per mB biofuel, RF per furnace tick]. */
    public static int[] TRACTOR = { 400000, 10, 20, 20, 10 };
    /** Sprinkler: [radius, extra growth ticks per 2 s, mB water per growth tick when not next to water]. */
    public static int[] SPRINKLER = { 4, 6, 1 };
    public static int SCARECROW_RADIUS = 8;
    /** Feeder: [radius, max animals of one kind nearby]. */
    public static int[] FEEDER = { 5, 64, 300 };

    /** Feeder interval as text, e.g. "5分", "90秒". */
    public static String interval() {
        int t = FEEDER[2];
        return t % 60 == 0 ? t / 60 + "分" : t >= 60 ? t / 60 + "分" + t % 60 + "秒" : t + "秒";
    }
    public static int SILO_CAPACITY = 16384;
    /** Fuel station: [RF storage, biofuel mB, RF/t to tractor, mB/t to tractor]. */
    public static int[] STATION = { 1000000, 16000, 2000, 50 };

    // ---- content ----
    public static Item tractorItem, fertilizer, canEmpty, canFull;
    public static ItemAttachment[] attachments = new ItemAttachment[ItemAttachment.COUNT];
    public static Block sprinkler, scarecrow, feeder, silo, refinery, station;
    public static Fluid biofuel;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        Configuration c = new Configuration(e.getSuggestedConfigurationFile());
        c.load();
        TRACTOR[0] = Math.max(1000, c.get("tractor", "capacity_rf", TRACTOR[0], "Tractor fuel storage (RF).").getInt());
        TRACTOR[1] = Math.max(0, c.get("tractor", "rf_per_tick_moving", TRACTOR[1], "RF used per tick while driving.").getInt());
        TRACTOR[2] = Math.max(0, c.get("tractor", "rf_per_block_worked", TRACTOR[2], "RF used per block tilled/planted/harvested/fertilized.").getInt());
        TRACTOR[3] = Math.max(1, c.get("tractor", "rf_per_mb_biofuel", TRACTOR[3], "RF gained per mB of biofuel.").getInt());
        TRACTOR[4] = Math.max(1, c.get("tractor", "rf_per_furnace_tick", TRACTOR[4], "RF gained per furnace burn tick of solid fuel (coal = 1600 ticks).").getInt());
        SPRINKLER[0] = Math.max(1, Math.min(8, c.get("sprinkler", "radius", SPRINKLER[0], "Sprinkler radius (4 = 9x9).").getInt()));
        SPRINKLER[1] = Math.max(1, c.get("sprinkler", "growth_ticks_per_2s", SPRINKLER[1], "Extra crop growth ticks given every 2 seconds.").getInt());
        SPRINKLER[2] = Math.max(0, c.get("sprinkler", "water_mb_per_growth", SPRINKLER[2], "Water (mB) used per growth tick when no water source is adjacent.").getInt());
        SCARECROW_RADIUS = Math.max(1, Math.min(32, c.get("scarecrow", "radius", SCARECROW_RADIUS, "Scarecrow protection radius.").getInt()));
        FEEDER[0] = Math.max(1, Math.min(16, c.get("feeder", "radius", FEEDER[0], "Feeder radius.").getInt()));
        {
            Property pm = c.get("feeder", "max_animals", FEEDER[1], "The feeder stops breeding a kind of animal when this many are nearby.");
            if (pm.getInt() == 16 || pm.getInt() == 32) pm.set(FEEDER[1]);   // old defaults -> new default
            FEEDER[1] = Math.max(2, pm.getInt());
        }
        FEEDER[2] = Math.max(5, c.get("feeder", "interval_seconds", FEEDER[2], "Seconds between feedings (vanilla breeding cooldown is 300).").getInt());
        SILO_CAPACITY = Math.max(64, c.get("silo", "capacity", SILO_CAPACITY, "Items one silo holds (one kind of item).").getInt());
        STATION[2] = Math.max(1, c.get("station", "rf_per_tick", STATION[2], "Fuel station: RF per tick given to a tractor.").getInt());
        STATION[3] = Math.max(1, c.get("station", "mb_per_tick", STATION[3], "Fuel station: biofuel mB per tick given to a tractor.").getInt());
        if (c.hasChanged()) c.save();

        // biofuel (shared with other mods that already have "biofuel")
        Fluid f = new Fluid("biofuel").setDensity(800).setViscosity(1200);
        biofuel = FluidRegistry.registerFluid(f) ? f : FluidRegistry.getFluid("biofuel");

        tractorItem = item(new ItemTractor(), "tractor");
        for (int i = 0; i < ItemAttachment.COUNT; i++) attachments[i] = (ItemAttachment) item(new ItemAttachment(i), ItemAttachment.IDS[i]);
        fertilizer = item(new ItemFertilizer(), "fertilizer");
        canEmpty = item(new Item().func_111206_d(MODID + ":can_empty"), "can_empty");
        canFull = item(new Item().func_111206_d(MODID + ":can_biofuel").func_77625_d(1).func_77642_a(canEmpty), "can_biofuel");
        Crops.register();

        sprinkler = block(new BlockSprinkler(), "sprinkler");
        scarecrow = block(new BlockScarecrow(), "scarecrow");
        feeder = block(new BlockFeeder(), "feeder");
        silo = block(new BlockSilo(), "silo");
        refinery = block(new BlockRefinery(), "refinery");
        station = block(new BlockStation(), "fuel_station");
        GameRegistry.registerTileEntity(TileSprinkler.class, MODID + ":sprinkler");
        GameRegistry.registerTileEntity(TileScarecrow.class, MODID + ":scarecrow");
        GameRegistry.registerTileEntity(TileFeeder.class, MODID + ":feeder");
        GameRegistry.registerTileEntity(TileSilo.class, MODID + ":silo");
        GameRegistry.registerTileEntity(TileRefinery.class, MODID + ":refinery");
        GameRegistry.registerTileEntity(TileStation.class, MODID + ":fuel_station");

        FluidContainerRegistry.registerFluidContainer(new FluidStack(biofuel, 1000), new ItemStack(canFull), new ItemStack(canEmpty));

        EntityRegistry.registerModEntity(EntityTractor.class, "tractor", 0, this, 80, 1, true);

        net = NetworkRegistry.INSTANCE.newSimpleChannel(MODID);
        net.registerMessage(MsgTractor.Handler.class, MsgTractor.class, 0, Side.SERVER);
        net.registerMessage(MsgTile.Handler.class, MsgTile.class, 1, Side.SERVER);
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new GuiHandler());
        MinecraftForge.EVENT_BUS.register(new FarmEvents());
        proxy.preInit();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        recipes();
        proxy.init();
    }

    static Item item(Item it, String id) {
        it.func_77655_b(MODID + "." + id);
        it.func_77637_a(TAB);
        GameRegistry.registerItem(it, id);
        return it;
    }

    static Block block(Block b, String id) {
        b.func_149663_c(MODID + "." + id);
        b.func_149647_a(TAB);
        GameRegistry.registerBlock(b, ItemBlockInfo.class, id);
        return b;
    }

    private void recipes() {
        Item ingot = Items.field_151042_j, redstone = Items.field_151137_ax, bucket = Items.field_151133_ar;
        ItemStack bonemeal = new ItemStack(Items.field_151100_aR, 1, 15);
        GameRegistry.addRecipe(new ItemStack(tractorItem), " G ", "IFI", "MBM",
                'G', Blocks.field_150359_w, 'I', ingot, 'F', Blocks.field_150460_al, 'B', Blocks.field_150339_S, 'M', Items.field_151143_au);
        GameRegistry.addRecipe(new ItemStack(attachments[ItemAttachment.PLOW]), "III", "HHH", 'I', ingot, 'H', Items.field_151019_K);
        GameRegistry.addRecipe(new ItemStack(attachments[ItemAttachment.SEEDER]), "ICI", "IDI", 'I', ingot, 'C', Blocks.field_150486_ae, 'D', Blocks.field_150367_z);
        GameRegistry.addRecipe(new ItemStack(attachments[ItemAttachment.HARVESTER]), "SSS", "ICI", 'S', Items.field_151040_l, 'I', ingot, 'C', Blocks.field_150486_ae);
        GameRegistry.addRecipe(new ItemStack(attachments[ItemAttachment.SPREADER]), "IBI", "IDI", 'I', ingot, 'B', bucket, 'D', Blocks.field_150367_z);
        GameRegistry.addShapelessRecipe(new ItemStack(fertilizer, 2), bonemeal, bonemeal, bonemeal, Items.field_151078_bh, Blocks.field_150346_d);
        GameRegistry.addRecipe(new ItemStack(canEmpty, 2), "II ", "I I", "III", 'I', ingot);
        GameRegistry.addRecipe(new ItemStack(sprinkler), " I ", "IBI", " I ", 'I', ingot, 'B', bucket);
        GameRegistry.addRecipe(new ItemStack(scarecrow), " P ", "SHS", " S ", 'P', Blocks.field_150423_aK, 'S', Items.field_151055_y, 'H', Blocks.field_150407_cf);
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(feeder), "P P", "PHP", "PPP", 'P', "plankWood", 'H', Blocks.field_150407_cf));
        GameRegistry.addRecipe(new ItemStack(silo), "IGI", "ICI", "IGI", 'I', ingot, 'G', Blocks.field_150359_w, 'C', Blocks.field_150486_ae);
        GameRegistry.addRecipe(new ItemStack(refinery), "IBI", "FKF", "IRI", 'I', ingot, 'B', bucket, 'F', Blocks.field_150460_al, 'K', Items.field_151066_bu, 'R', redstone);
        GameRegistry.addRecipe(new ItemStack(station), "IRI", "BXB", "IRI", 'I', ingot, 'R', Blocks.field_150451_bX, 'B', bucket, 'X', Blocks.field_150339_S);
        Crops.recipes();
    }
}
