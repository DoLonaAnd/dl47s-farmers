package com.claudechat.farmers.crop;

import com.claudechat.farmers.Farmers;
import java.util.List;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemSeedFood;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemSoup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.OreDictionary;

/** Rice, tomato, corn and soybean, plus their food. */
public final class Crops {
    private Crops() {}

    public static BlockFarmCrop riceBlock, tomatoBlock, cornBlock, soyBlock;
    public static Item riceSeedling, rice, gohan, tomatoSeeds, tomato, cornSeeds, corn, grilledCorn, soybean, roastedSoy;
    public static BlockStrawberry strawberryBush;
    public static Item strawberry;
    public static Item butter, cheese, butterBread, pizza, natto, soySauce, miso, misoSoup, sashimi, sushi, nattoGohan;

    /** Ingredient (not edible) with a tooltip. */
    static class Part extends Item {
        final String info;
        Part(String info) { this.info = info; }
        @Override public void func_77624_a(ItemStack s, World w, List<String> l, ITooltipFlag f) { l.add("§7" + info); }
    }

    static class Seeds extends ItemSeeds {
        final String info;
        Seeds(BlockFarmCrop b, String info) { super(b, Blocks.field_150458_ak); this.info = info; }
        @Override public void func_77624_a(ItemStack s, World w, List<String> l, ITooltipFlag f) { l.add("§7" + info); }
    }

    public static void create() {
        riceBlock = crop("rice", true);
        tomatoBlock = crop("tomato", false);
        cornBlock = crop("corn", false);
        soyBlock = crop("soybean", false);

        riceSeedling = Farmers.item(new Seeds(riceBlock, "耕地に植える。4マス以内に水がないと育たない"), "rice_seedling");
        rice = Farmers.item(new Item(), "rice");
        gohan = Farmers.item(new ItemSoup(8), "gohan");
        tomatoSeeds = Farmers.item(new Seeds(tomatoBlock, "耕地に植える"), "tomato_seeds");
        tomato = Farmers.item(new ItemFood(3, 0.4F, false), "tomato");
        cornSeeds = Farmers.item(new Seeds(cornBlock, "耕地に植える"), "corn_seeds");
        corn = Farmers.item(new ItemFood(2, 0.3F, false), "corn");
        grilledCorn = Farmers.item(new ItemFood(6, 0.7F, false), "grilled_corn");
        soybean = Farmers.item(new ItemSeedFood(1, 0.1F, soyBlock, Blocks.field_150458_ak), "soybean");
        roastedSoy = Farmers.item(new ItemFood(4, 0.5F, false), "roasted_soybean");

        // dishes
        gohan.func_77642_a(Items.field_151054_z);   // the bowl comes back when gohan is used in a recipe
        butter = Farmers.item(new Part("料理の材料（バターパン）"), "butter");
        cheese = Farmers.item(new ItemFood(3, 0.4F, false), "cheese");
        butterBread = Farmers.item(new ItemFood(7, 0.7F, false), "butter_bread");
        pizza = Farmers.item(new ItemFood(10, 0.9F, false), "pizza");
        natto = Farmers.item(new ItemFood(3, 0.5F, false), "natto");
        soySauce = Farmers.item(new Part("料理の材料（寿司）。使うと瓶が戻る"), "soy_sauce");
        soySauce.func_77642_a(Items.field_151069_bo);
        miso = Farmers.item(new Part("料理の材料（味噌汁）"), "miso");
        misoSoup = Farmers.item(new ItemSoup(6), "miso_soup");
        sashimi = Farmers.item(new ItemFood(3, 0.5F, false), "sashimi");
        sushi = Farmers.item(new ItemFood(4, 0.7F, false), "sushi");
        nattoGohan = Farmers.item(new ItemSoup(11), "natto_gohan");

        strawberryBush = new BlockStrawberry();
        strawberryBush.setRegistryName(Farmers.MODID, "strawberry_bush");
        strawberryBush.func_149663_c(Farmers.MODID + ".strawberry_bush");
        Farmers.BLOCKS.add(strawberryBush);
        strawberry = Farmers.item(new ItemStrawberry(), "strawberry");
        MinecraftForge.addGrassSeed(new ItemStack(strawberry), 2);

        link(riceBlock, riceSeedling, rice);
        link(tomatoBlock, tomatoSeeds, tomato);
        link(cornBlock, cornSeeds, corn);
        link(soyBlock, soybean, soybean);

        for (Item seed : new Item[] { riceSeedling, tomatoSeeds, cornSeeds, soybean }) MinecraftForge.addGrassSeed(new ItemStack(seed), 3);
    }

    public static void oreDict() {
        OreDictionary.registerOre("seedRice", riceSeedling);
        OreDictionary.registerOre("cropRice", rice);
        OreDictionary.registerOre("seedTomato", tomatoSeeds);
        OreDictionary.registerOre("cropTomato", tomato);
        OreDictionary.registerOre("seedCorn", cornSeeds);
        OreDictionary.registerOre("cropCorn", corn);
        OreDictionary.registerOre("cropSoybean", soybean);
        OreDictionary.registerOre("cropStrawberry", strawberry);
        OreDictionary.registerOre("seedSoybean", soybean);
    }

    private static BlockFarmCrop crop(String name, boolean water) {
        BlockFarmCrop b = new BlockFarmCrop(water);
        b.setRegistryName(Farmers.MODID, name + "_crop");
        b.func_149663_c(Farmers.MODID + "." + name + "_crop");
        Farmers.BLOCKS.add(b);
        return b;
    }

    private static void link(BlockFarmCrop b, Item seed, Item crop) { b.seed = seed; b.crop = crop; }

    public static void recipes() {
        Farmers.shapeless(new ItemStack(gohan), rice, rice, rice, Items.field_151054_z);
        GameRegistry.addSmelting(corn, new ItemStack(grilledCorn), 0.35F);
        GameRegistry.addSmelting(soybean, new ItemStack(roastedSoy), 0.35F);
        Farmers.shapeless(new ItemStack(riceSeedling, 2), rice);

        // dairy
        Farmers.shapeless(new ItemStack(butter, 2), Items.field_151117_aB);
        Farmers.shapeless(new ItemStack(cheese, 3), Items.field_151117_aB, Items.field_151117_aB);
        Farmers.shapeless(new ItemStack(butterBread), Items.field_151025_P, butter);
        Farmers.shapeless(new ItemStack(pizza), Items.field_151015_O, Items.field_151015_O, Items.field_151015_O, tomato, cheese, cheese);
        // soybean
        Farmers.shapeless(new ItemStack(natto, 2), soybean, soybean, soybean, Items.field_151015_O);
        Farmers.shapeless(new ItemStack(soySauce), soybean, soybean, Items.field_151015_O, Items.field_151131_as, Items.field_151069_bo);
        Farmers.shapeless(new ItemStack(miso, 2), soybean, soybean, soybean, rice);
        Farmers.shapeless(new ItemStack(misoSoup), miso, Items.field_151054_z, Items.field_151131_as);
        Farmers.shapeless(new ItemStack(nattoGohan), natto, rice, rice, rice, Items.field_151054_z);
        // fish
        Ingredient fish = Ingredient.func_193369_a(new ItemStack(Items.field_151115_aP, 1, 0), new ItemStack(Items.field_151115_aP, 1, 1));
        Farmers.shapeless(new ItemStack(sashimi, 2), fish);
        Farmers.shapeless(new ItemStack(sushi, 4), sashimi, sashimi, gohan, soySauce);
        Farmers.shapeless(new ItemStack(tomatoSeeds, 2), tomato);
        Farmers.shapeless(new ItemStack(cornSeeds, 2), corn);
    }

    /** Biofuel value of this mod's crops (mB). */
    public static int fuelValue(Item i) {
        if (i == rice || i == tomato || i == corn) return 60;
        if (i == soybean) return 40;
        if (i == strawberry) return 30;
        if (i == riceSeedling || i == tomatoSeeds || i == cornSeeds) return 20;
        return 0;
    }
}
