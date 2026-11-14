package me.twostinkysocks.boxplugin.manager;

import com.github.stefvanschie.inventoryframework.gui.GuiItem;
import com.github.stefvanschie.inventoryframework.gui.type.ChestGui;
import com.github.stefvanschie.inventoryframework.pane.StaticPane;
import me.twostinkysocks.boxplugin.BoxPlugin;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.types.InheritanceNode;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

public class ItemFilterManager {
    private final NamespacedKey filterKey = new NamespacedKey(BoxPlugin.instance, "filtered_Mats");
    public void openFilterGUI(Player p) {
        if(!p.hasPermission("boxplugin.bigfilter")){
            ChestGui gui = new ChestGui(1, "Items To Filter");
            StaticPane pane = new StaticPane(9,1);

            ArrayList<Material> curMats = getPlayerFilters(p);

            ArrayList<ItemStack> currentFilters = new ArrayList<>();
            for(Material mat : curMats){
                currentFilters.add(new ItemStack(mat));
            }

            ItemStack confirm = new ItemStack(Material.LIME_STAINED_GLASS);
            ItemMeta confirmMeta = confirm.getItemMeta();
            confirmMeta.setDisplayName(ChatColor.GREEN + "Confirm");
            confirm.setItemMeta(confirmMeta);

            ItemStack cancel = new ItemStack(Material.RED_STAINED_GLASS);
            ItemMeta cancelMeta = cancel.getItemMeta();
            cancelMeta.setDisplayName(ChatColor.RED + "Cancel");
            cancel.setItemMeta(cancelMeta);

            GuiItem confirmGui = new GuiItem(confirm.clone(), e -> {
                e.setCancelled(true);
                confirmFilter(e, p);

                p.sendMessage(ChatColor.GREEN + "Saved your filter preferences");
            });

            GuiItem cancelGui = new GuiItem(cancel.clone(), e -> {
                e.setCancelled(true);
                cancelRegister(e, p);
                p.sendMessage(ChatColor.GREEN + "Cancelled filter changes");
            });

            gui.setOnGlobalClick(e -> {
                e.setCancelled(true);
                if(e.getSlot() == e.getRawSlot()) { // clicked in the chest
                    for(int i = 1; i < 8; i++){
                        if(e.getSlot() == i) {
                            if(e.getCurrentItem() != null){
                                //remove item from list and players filter list
                                ArrayList<ItemStack> itemList = new ArrayList<>();

                                for(int j = 1; j < 8; j++){
                                    if(e.getView().getTopInventory().getItem(j) != null) itemList.add(e.getView().getTopInventory().getItem(j));
                                }

                                p.playSound(p.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1f, 1f);
                                //remove one from the list to re apply all of them so they collapse down
                                itemList.remove(e.getView().getTopInventory().getItem(i));
                                for(int j = 1; j < 8; j++){
                                    e.getView().getTopInventory().setItem(j, null);
                                }
                                for (int j = 0; j < itemList.size(); j++) {
                                    if (itemList.get(j) != null) {
                                        e.getView().getTopInventory().setItem(j+1, itemList.get(j));
                                    }
                                }
                                break;
                            }
                        }
                    }
                }
                if(e.getCurrentItem() != null && e.getRawSlot() >= e.getView().getTopInventory().getSize()) {
                    if(e.getView().getTopInventory().getItem(7) != null) {
                        p.playSound(p.getLocation(), Sound.BLOCK_FIRE_EXTINGUISH, 3.0F, 1.0F);
                        p.sendMessage(ChatColor.RED + "Your filter is full!");
                    } else {
                        ItemStack currentItem = e.getCurrentItem();
                        Material type = currentItem.getType();
                        for(int i = 1; i < 8; i++){
                            if(e.getView().getTopInventory().getItem(i) == null){
                                for (int j = 1; j < 8; j++) {
                                    ItemStack item = e.getView().getTopInventory().getItem(j);

                                    if (item != null && item.getType() == type) {
                                        if(e.getSlot() != e.getRawSlot()){
                                            p.sendMessage(ChatColor.RED + "Already filtering that item.");
                                        }
                                        return;
                                    }
                                }
                                //set item to be filtered
                                ItemStack display = new ItemStack(type);
                                e.getView().getTopInventory().setItem(i, display);
                                p.playSound(p.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1f, 1f);
                                break;
                            }
                        }
                    }
                }
            });

            for(int i = 0; i < currentFilters.size(); i++){
                if(currentFilters.get(i) != null){
                    GuiItem guiFilterItem = new GuiItem(currentFilters.get(i).clone(), e -> {
                        e.setCancelled(true);
                    });
                    pane.addItem(guiFilterItem.copy(), i+1, 0);
                }
            }

            pane.addItem(confirmGui.copy(), 0, 0);
            pane.addItem(cancelGui.copy(), 8, 0);

            gui.addPane(pane);
            gui.copy().show(p);
        } else {
            // BIG GUI HERE
            //      ||
            //      \/
            ChestGui gui = new ChestGui(3, "Items To Filter");
            StaticPane pane = new StaticPane(9,3);

            ArrayList<Material> curMats = getPlayerFilters(p);

            ArrayList<ItemStack> currentFilters = new ArrayList<>();
            for(Material mat : curMats){
                currentFilters.add(new ItemStack(mat));
            }

            ItemStack confirm = new ItemStack(Material.LIME_STAINED_GLASS);
            ItemMeta confirmMeta = confirm.getItemMeta();
            confirmMeta.setDisplayName(ChatColor.GREEN + "Confirm");
            confirm.setItemMeta(confirmMeta);

            ItemStack cancel = new ItemStack(Material.RED_STAINED_GLASS);
            ItemMeta cancelMeta = cancel.getItemMeta();
            cancelMeta.setDisplayName(ChatColor.RED + "Cancel");
            cancel.setItemMeta(cancelMeta);

            GuiItem confirmGui = new GuiItem(confirm.clone(), e -> {
                e.setCancelled(true);
                confirmBigFilter(e, p);

                p.sendMessage(ChatColor.GREEN + "Saved your filter preferences");
            });

            GuiItem cancelGui = new GuiItem(cancel.clone(), e -> {
                e.setCancelled(true);
                cancelRegister(e, p);
                p.sendMessage(ChatColor.GREEN + "Cancelled filter changes");
            });

            gui.setOnGlobalClick(e -> {
                e.setCancelled(true);
                if(e.getSlot() == e.getRawSlot()) { // clicked in the chest
                    for(int i = 0; i < 26; i++){
                        if(e.getSlot() == i) {

                            if(e.getCurrentItem() != null && i != 18){
                                //remove item from list and players filter list
                                ArrayList<ItemStack> itemList = new ArrayList<>();

                                for(int j = 0; j < 26; j++){
                                    if(e.getView().getTopInventory().getItem(i) != null && j != 18) itemList.add(e.getView().getTopInventory().getItem(j));
                                }
                                p.playSound(p.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1f, 1f);

                                //remove one from the list to re apply all of them so they collapse down
                                itemList.remove(e.getView().getTopInventory().getItem(i));
                                for(int j = 0; j < 26; j++){
                                    if(j != 18){
                                        e.getView().getTopInventory().setItem(j, null);
                                    }
                                }
                                int slot = 0;
                                for (ItemStack item : itemList) {
                                    if (slot == 18) {
                                        slot++;
                                    }
                                    e.getView().getTopInventory().setItem(slot, item);
                                    slot++;
                                }
                                break;
                            }
                        }
                    }
                }
                if(e.getCurrentItem() != null) {
                    if(e.getSlot() != e.getRawSlot()) { // not clicked in chest
                        if(e.getView().getTopInventory().getItem(25) != null) {
                            p.playSound(p.getLocation(), Sound.BLOCK_FIRE_EXTINGUISH, 3.0F, 1.0F);
                            p.sendMessage(ChatColor.RED + "Your filter is full!");
                        } else {
                            ItemStack currentItem = e.getCurrentItem();
                            Material type = currentItem.getType();
                            for(int i = 0; i < 26; i++){
                                if(e.getView().getTopInventory().getItem(i) == null){
                                    for (int j = 0; j < 26; j++) {
                                        if(j != 18){//skip the confirm GUI button
                                            ItemStack item = e.getView().getTopInventory().getItem(j);

                                            if (item != null && item.getType() == type) {
                                                if(e.getSlot() != e.getRawSlot()){
                                                    p.sendMessage(ChatColor.RED + "Already filtering that item.");
                                                }
                                                return;
                                            }
                                        }
                                    }
                                    //set item to be filtered
                                    ItemStack display = new ItemStack(type);
                                    e.getView().getTopInventory().setItem(i, display);
                                    p.playSound(p.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1f, 1f);
                                    break;
                                }
                            }
                        }
                    }
                }
            });

            int slot = 0;
            for(ItemStack item : currentFilters) {
                if(slot == 18) slot++;

                int row = slot / 9;
                int col = slot % 9;

                pane.addItem(new GuiItem(item.clone()), col, row);
                slot++;
            }

            pane.addItem(confirmGui.copy(), 0, 2);
            pane.addItem(cancelGui.copy(), 8, 2);

            gui.addPane(pane);
            gui.copy().show(p);
        }
    }

    public ArrayList<Material> getPlayerFilters(Player p){
        List<String> materialNames = p.getPersistentDataContainer().getOrDefault(filterKey, PersistentDataType.LIST.strings(), new ArrayList<>());

        ArrayList<Material> filterMats = new ArrayList<>();

        for (String name : materialNames) {
            Material mat = Material.matchMaterial(name);
            if (mat != null) {
                filterMats.add(mat);
            }
        }
        return filterMats;
    }

    public void confirmFilter(InventoryClickEvent e, Player p) {
        ArrayList<Material> toAdd = new ArrayList<>();

        for(int i = 1; i < 8; i++){
            if(e.getView().getTopInventory().getItem(i) != null) toAdd.add(Objects.requireNonNull(e.getView().getTopInventory().getItem(i)).getType());
        }

        List<String> materialNames = toAdd.stream().map(Material::name).toList();

        p.getPersistentDataContainer().set(filterKey, PersistentDataType.LIST.strings(), materialNames);

        p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.5f, 2f);

        e.getView().close();
    }

    public void confirmBigFilter(InventoryClickEvent e, Player p) {
        ArrayList<Material> toAdd = new ArrayList<>();

        for(int i = 0; i < 26; i++){
            if(e.getView().getTopInventory().getItem(i) != null && i != 18) toAdd.add(Objects.requireNonNull(e.getView().getTopInventory().getItem(i)).getType());
        }

        List<String> materialNames = toAdd.stream().map(Material::name).toList();

        p.getPersistentDataContainer().set(filterKey, PersistentDataType.LIST.strings(), materialNames);

        p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.5f, 2f);

        e.getView().close();
    }

    public void cancelRegister(InventoryClickEvent e, Player p) {
        e.getView().close();
        p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.5f, 2f);
    }
}