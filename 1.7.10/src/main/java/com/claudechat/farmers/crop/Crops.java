package com.claudechat.farmers.crop;

import com.claudechat.farmers.Farmers;
import cpw.mods.fml.common.registry.GameRegistry;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemSeedFood;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemSoup;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.oredict.OreDictionary;

/** Rice, tomato, corn and soybean, plus their food. */
public final class Crops {
    private Crops() {}

    public static BlockFarmCrop riceBlock, tomatoBlock, cornBlock, soyBlock;
    public static Item riceSeedling, rice, gohan, tomatoSeeds, tomato, cornSeeds, corn, grilledCorn, soybean, roastedSoy;

    static class Seeds extends ItemSeeds {
        final String info;
        Seeds(BlockFarmCrop b, String info) { super(b, Blocks.field_150458_ak); this.info = info; }
        @Override @SuppressWarnings({ "rawtypes", "unchecked" })
        public void func_77624_a(ItemStack s, EntityPlayer p, List l, boolean adv) { l.add("§7" + info); }
    }

    public static void register() {
        riceBlock = crop("rice", true);
        tomatoBlock = crop("tomato", false);
        cornBlock = crop("corn", false);
        soyBlock = crop("soybean", false);

        riceSeedling = item(new Seeds(riceBlock, "耕地に植える。4マス以内に水がないと育たない"), "rice_seedling");
        rice = item(new Item(), "rice");
        gohan = item(new ItemSoup(8), "gohan");
        tomatoSeeds = item(new Seeds(tomatoBlock, "耕地に植える"), "tomato_seeds");
        tomato = item(new ItemFood(3, 0.4F, false), "tomato");
        cornSeeds = item(new Seeds(cornBlock, "耕地に植える"), "corn_seeds");
        corn = item(new ItemFood(2, 0.3F, false), "corn");
        grilledCorn = item(new ItemFood(6, 0.7F, false), "grilled_corn");
        soybean = item(new ItemSeedFood(1, 0.1F, soyBlock, Blocks.field_150458_ak), "soybean");
        roastedSoy = item(new ItemFood(4, 0.5F, false), "roasted_soybean");

        link(riceBlock, riceSeedling, rice);
        link(tomatoBlock, tomatoSeeds, tomato);
        link(cornBlock, cornSeeds, corn);
        link(soyBlock, soybean, soybean);

        for (Item seed : new Item[] { riceSeedling, tomatoSeeds, cornSeeds, soybean }) MinecraftForge.addGrassSeed(new ItemStack(seed), 3);

        OreDictionary.registerOre("seedRice", riceSeedling);
        OreDictionary.registerOre("cropRice", rice);
        OreDictionary.registerOre("seedTomato", tomatoSeeds);
        OreDictionary.registerOre("cropTomato", tomato);
        OreDictionary.registerOre("seedCorn", cornSeeds);
        OreDictionary.registerOre("cropCorn", corn);
        OreDictionary.registerOre("cropSoybean", soybean);
        OreDictionary.registerOre("seedSoybean", soybean);
    }

    private static BlockFarmCrop crop(String name, boolean water) {
        BlockFarmCrop b = new BlockFarmCrop(name, water);
        b.func_149663_c(Farmers.MODID + "." + name + "_crop");
        GameRegistry.registerBlock(b, null, name + "_crop");
        return b;
    }

    private static Item item(Item it, String id) {
        it.func_77655_b(Farmers.MODID + "." + id);
        it.func_111206_d(Farmers.MODID + ":" + id);
        it.func_77637_a(Farmers.TAB);
        GameRegistry.registerItem(it, id);
        return it;
    }

    private static void link(BlockFarmCrop b, Item seed, Item crop) { b.seed = seed; b.crop = crop; }

    public static void recipes() {
        GameRegistry.addShapelessRecipe(new ItemStack(gohan), rice, rice, rice, Items.field_151054_z);
        GameRegistry.addSmelting(corn, new ItemStack(grilledCorn), 0.35F);
        GameRegistry.addSmelting(soybean, new ItemStack(roastedSoy), 0.35F);
        GameRegistry.addShapelessRecipe(new ItemStack(riceSeedling, 2), rice);
        GameRegistry.addShapelessRecipe(new ItemStack(tomatoSeeds, 2), tomato);
        GameRegistry.addShapelessRecipe(new ItemStack(cornSeeds, 2), corn);
    }

    /** Biofuel value of this mod's crops (mB). */
    public static int fuelValue(Item i) {
        if (i == rice || i == tomato || i == corn) return 60;
        if (i == soybean) return 40;
        if (i == riceSeedling || i == tomatoSeeds || i == cornSeeds) return 20;
        return 0;
    }
}
