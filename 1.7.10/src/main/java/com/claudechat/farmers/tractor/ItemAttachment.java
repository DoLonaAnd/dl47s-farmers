package com.claudechat.farmers.tractor;

import com.claudechat.farmers.Farmers;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Implement for the tractor (put into its attachment slot). */
public class ItemAttachment extends Item {
    public static final int PLOW = 0, SEEDER = 1, HARVESTER = 2, SPREADER = 3, COUNT = 4;
    public static final String[] IDS = { "plow", "seeder", "harvester", "spreader" };
    public static final String[] NAMES = { "耕うん機", "種まき機", "収穫機", "肥料散布機" };
    private static final String[][] INFO = {
        { "§7通った所の土・草ブロックを耕地にする", "§7（上の草も刈る）" },
        { "§7荷台の種・苗を、通った所の耕地に植える", "§7（小麦・ニンジン・ジャガイモ・このMODの作物など）" },
        { "§7育ちきった作物を刈り取って荷台に入れる", "§7種が出る作物は自動で植え直す", "§7カボチャ・スイカ・サトウキビ（根元は残す）も収穫" },
        { "§7荷台の高級肥料か骨粉で、通った所の作物を育てる", "§7高級肥料1個で " + com.claudechat.farmers.ItemFertilizer.TRACTOR_USES + " か所、骨粉1個で1か所" },
    };
    public final int type;

    public ItemAttachment(int type) {
        this.type = type;
        func_77625_d(1);
        func_111206_d(Farmers.MODID + ":" + IDS[type]);
    }

    @Override @SuppressWarnings({ "rawtypes", "unchecked" })
    public void func_77624_a(ItemStack s, EntityPlayer p, List l, boolean adv) {
        l.add("§eトラクターの作業機");
        for (String line : INFO[type]) l.add(line);
        l.add("§71ブロックにつき " + Farmers.TRACTOR[2] + " RF、トラクターの左右3マス分");
    }
}
