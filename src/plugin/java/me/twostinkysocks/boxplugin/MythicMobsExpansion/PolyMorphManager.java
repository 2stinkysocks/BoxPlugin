package me.twostinkysocks.boxplugin.MythicMobsExpansion;

import me.twostinkysocks.boxplugin.BoxPlugin;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

public class PolyMorphManager {
    public NamespacedKey polyMorphTag;
    public NamespacedKey oldHpKey;
    public NamespacedKey inventoryKey;
    public NamespacedKey polyDeathKey;


    public PolyMorphManager(){
        this.polyMorphTag = new NamespacedKey(BoxPlugin.instance, "Polymoprhed");
        this.oldHpKey = new NamespacedKey(BoxPlugin.instance, "oldPolyHP");
        this.inventoryKey = new NamespacedKey(BoxPlugin.instance, "oldPolyItems");
        this.polyDeathKey = new NamespacedKey(BoxPlugin.instance, "diedInPoly");
    }

    public NamespacedKey getPolyMorphTag(){
        return this.polyMorphTag;
    }
    public NamespacedKey getPolyDeathKey(){
        return this.polyDeathKey;
    }

    public ItemStack[] restoreInventory(Player p) {
        String savedData = p.getPersistentDataContainer().get(inventoryKey, PersistentDataType.STRING);
        List<ItemStack> itemsToRestore = new ArrayList<>();
        if (savedData == null) return null;

        try {
            byte[] data = Base64.getDecoder().decode(savedData);

            ByteArrayInputStream bais = new ByteArrayInputStream(data);
            BukkitObjectInputStream ois = new BukkitObjectInputStream(bais);

            int count = ois.readInt();
            for (int i = 0; i < count; i++) {
                itemsToRestore.add((ItemStack) ois.readObject());
            }

            ItemStack[] items = itemsToRestore.toArray(new ItemStack[0]);

            p.getInventory().setContents(items);

            p.getPersistentDataContainer().remove(inventoryKey);
            return items;
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void saveInventory(Player p) {
        if (p.getPersistentDataContainer().has(inventoryKey)) {
            return; // Prevent overwriting an already saved inventory
        }
        String base64ItemData;
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            BukkitObjectOutputStream oos = new BukkitObjectOutputStream(baos);

            oos.writeInt(p.getInventory().getSize());
            for (ItemStack item : p.getInventory().getContents()) {
                oos.writeObject(item);
            }
            oos.close();
            base64ItemData = Base64.getEncoder().encodeToString(baos.toByteArray());

            p.getPersistentDataContainer().set(inventoryKey, PersistentDataType.STRING, base64ItemData);

            p.getInventory().clear();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

        public boolean isPolyed(Player p){
        return p.getPersistentDataContainer().getOrDefault(this.polyMorphTag, PersistentDataType.BOOLEAN, false);
    }

    public void removePolymorph(Player p){
        p.getPersistentDataContainer().remove(this.polyMorphTag);
        ItemStack[] polyedItems = p.getInventory().getContents();
        ItemStack[] oldItems = restoreInventory(p);
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "undisguiseplayer " + p.getName());
        if(!Arrays.equals(oldItems, polyedItems)){//prevent dupe just in case
            for (ItemStack item : polyedItems) {
                if (item != null) {
                    p.getInventory().addItem(item).values().forEach(leftover -> p.getWorld().dropItemNaturally(p.getLocation(), leftover));
                }
            }
        }
        //last
        if(!p.getPersistentDataContainer().getOrDefault(this.polyDeathKey, PersistentDataType.BOOLEAN, false)){
            BoxPlugin.instance.getCurseManager().removeMinimalCurse(p);
        }
        if(p.getPersistentDataContainer().getOrDefault(this.polyDeathKey, PersistentDataType.BOOLEAN, false)){
            p.getPersistentDataContainer().remove(this.polyDeathKey);
        }
        double hpBeforeReturn = p.getHealth();
        Bukkit.getScheduler().runTaskLater(BoxPlugin.instance, () -> {
            p.setHealth(p.getPersistentDataContainer().getOrDefault(this.oldHpKey, PersistentDataType.DOUBLE, 20.0) - (20.0 - hpBeforeReturn));
            p.getPersistentDataContainer().remove(this.oldHpKey);
        }, 2L);
    }
}
