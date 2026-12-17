package me.twostinkysocks.boxplugin.perks;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class PerkSmelt extends AbstractPerk {
    public PerkSmelt() {
        ItemStack guiItem = new ItemStack(Material.LAVA_BUCKET);
        ItemMeta meta = guiItem.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Auto Smelt");
        meta.setLore(List.of(
                "",
                ChatColor.GRAY + "Metallic ores drop ingots"
        ));
        guiItem.setItemMeta(meta);

        setGuiItem(guiItem);

        setCost(24);

        setKey("perk_smelt");
    }
}
