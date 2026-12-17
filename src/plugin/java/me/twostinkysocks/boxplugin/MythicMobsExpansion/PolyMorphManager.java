package me.twostinkysocks.boxplugin.MythicMobsExpansion;

import me.twostinkysocks.boxplugin.BoxPlugin;
import me.twostinkysocks.boxplugin.customEnchants.CustomEnchantsMain;
import me.twostinkysocks.boxplugin.util.Util;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.enchantments.Enchantment;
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
        byte[] savedData = p.getPersistentDataContainer().get(inventoryKey, PersistentDataType.BYTE_ARRAY);
        List<ItemStack> itemsToRestore = new ArrayList<>();
        if (savedData == null) return null;

        try (BukkitObjectInputStream ois = new BukkitObjectInputStream(new ByteArrayInputStream(savedData))) {
            int count = ois.readInt();
            if (count != p.getInventory().getSize()) {
                throw new IOException("Invalid inventory size: " + count);
            }
            ItemStack[] items = new ItemStack[count];

            for (int i = 0; i < count; i++) {
                items[i] = (ItemStack) ois.readObject();
            }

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
        byte[] base64ItemData;
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            BukkitObjectOutputStream oos = new BukkitObjectOutputStream(baos);

            oos.writeInt(p.getInventory().getSize());
            for (ItemStack item : p.getInventory().getContents()) {
                oos.writeObject(item);
            }
            oos.close();
            base64ItemData = baos.toByteArray();

            p.getPersistentDataContainer().set(inventoryKey, PersistentDataType.BYTE_ARRAY, base64ItemData);

            p.getInventory().clear();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

        public boolean isPolyed(Player p){
        return p.getPersistentDataContainer().getOrDefault(this.polyMorphTag, PersistentDataType.BOOLEAN, false);
    }

    public void updateSpeed(Player p){
        if(BoxPlugin.instance.getCurseManager().hasCurse(p)){
            return;
        }

        p.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(0.1);
        if(BoxPlugin.instance.getCustomEnchantsMain().hasFullSetBonus(p, CustomEnchantsMain.Enchant.WaterBorn)){
            ItemStack boots = p.getInventory().getBoots();
            if(boots != null && boots.hasItemMeta()){
                double depthStiderLvl = 0;
                if(boots.containsEnchantment(Enchantment.DEPTH_STRIDER)){
                    depthStiderLvl = boots.getEnchantmentLevel(Enchantment.DEPTH_STRIDER);
                }
                if(depthStiderLvl > 0){
                    int totalWaterBornLvl = BoxPlugin.instance.getCustomEnchantsMain().getCombinedEnchLevel(p, CustomEnchantsMain.Enchant.WaterBorn);
                    double speedToAdd = ((depthStiderLvl/100.0) * ((BoxPlugin.instance.getWaterBornEnchant().getStackingSpeedFromTotalLevel(totalWaterBornLvl) / 3.0) + 1) / 5.0);
                    p.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(0.1 + speedToAdd);
                    Util.debug(p, "setting bonus speed +" + String.format("%.2f",speedToAdd * 1000) + "%");
                }
            }
        }
    }

    public void removePolymorph(Player p){
        p.getPersistentDataContainer().remove(this.polyMorphTag);
        ItemStack[] polyedItems = p.getInventory().getContents();
        ItemStack[] oldItems =  restoreInventory(p);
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
            updateSpeed(p);
        }, 2L);
    }
}
