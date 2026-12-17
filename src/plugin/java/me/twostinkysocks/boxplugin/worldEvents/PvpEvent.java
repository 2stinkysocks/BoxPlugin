package me.twostinkysocks.boxplugin.worldEvents;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.managers.RegionManager;
import me.twostinkysocks.boxplugin.BoxPlugin;
import me.twostinkysocks.boxplugin.event.PlayerBoxXpUpdateEvent;
import me.twostinkysocks.boxplugin.util.MythicMobsIntegration;
import me.twostinkysocks.boxplugin.util.RenderUtil;
import me.twostinkysocks.boxplugin.util.Util;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.UUID;

public class PvpEvent extends AbstractEvent{

    public PvpEvent() {
        this.eventName = "Gladiator Hour";
        this.active = false;
        this.isDangerEvent = true;
        this.playerReq = 2;
        this.eventPDC = new NamespacedKey(BoxPlugin.instance, "PvpEventKills");
    }

    @Override
    public void eventIntro(Player p) {
        p.resetTitle();
        p.sendTitle(ChatColor.RED + "" + ChatColor.BOLD + "" + ChatColor.UNDERLINE + "Gladiator Hour",
                ChatColor.GREEN + "Kill as many players as you can for best rewards!", 10, 40, 10);
        p.playSound(p, Sound.BLOCK_BEACON_DEACTIVATE, 1f, 0.5f);
        p.playSound(p, Sound.BLOCK_CONDUIT_DEACTIVATE, 1f, 0.5f);
        p.playSound(p, Sound.ITEM_TRIDENT_THUNDER, SoundCategory.MASTER, 1f, 0.5f);
        p.sendMessage(ChatColor.translateAlternateColorCodes('&', "&4&lKEEP INVENTORY IS ON FOR THIS EVENT"));
        p.sendMessage(ChatColor.RED + "/events to not be included in future events");
        if(BoxPlugin.instance.getCurseManager().hasCurse(p)){
            p.sendMessage(ChatColor.RED + "You are cursed and cannot participate in this event :(");
        }
    }

    @Override
    public void eventLogic(){
        for(Player p : Bukkit.getOnlinePlayers()){
            p.sendMessage(ChatColor.BLUE + "The " + this.eventName + " event has started!");
            if(BoxPlugin.instance.getAetherEventsManager().isOptIn(p)){
                eventIntro(p);
            }
        }

        int i[] = {0};
        setActivity(true);

        Bukkit.getScheduler().runTaskTimer(BoxPlugin.instance, task -> {
            if(i[0] >= 120 || !this.active){//10 mins
                setActivity(false);
                for(Player p : Bukkit.getOnlinePlayers()){//set player rankings
                    if(BoxPlugin.instance.getAetherEventsManager().isOptIn(p) && !BoxPlugin.instance.getCurseManager().hasCurse(p)){
                        playerRanks.put(p.getUniqueId(), 1);
                        updateRankings(p);
                    }
                    p.sendMessage(ChatColor.translateAlternateColorCodes('&', "&4=== &2&lGladiator Hour Results! &r&4==="));
                }
                for(UUID uuid : playerRanks.keySet()){//set player rankings
                    Player p = Bukkit.getPlayer(uuid);
                    int pos = playerRanks.get(uuid);
                    eventEnd(p, pos);
                    p.sendMessage(ChatColor.translateAlternateColorCodes('&', "&4/events to toggle participation"));
                }
                this.playerRanks.clear();
                task.cancel();
            }
            if(i[0] == 54){//30 seconds before end
                for(Player p : Bukkit.getOnlinePlayers()){//set player rankings
                    if(BoxPlugin.instance.getAetherEventsManager().isOptIn(p) && !BoxPlugin.instance.getCurseManager().hasCurse(p)){
                        p.playSound(p, Sound.BLOCK_NOTE_BLOCK_DIDGERIDOO, 1f, 0.8f);
                        p.sendMessage(ChatColor.translateAlternateColorCodes('&', "&4&lWARING: &r&cEvent ends in 30 seconds."));
                    }
                }
            }

            i[0]++;
        }, 1, 100);
    }

    public void eventEnd(Player p, int pos) {
        p.playSound(p.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1f, 1f);
        p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.5f, 1f);
        if (p.getPersistentDataContainer().getOrDefault(this.eventPDC, PersistentDataType.INTEGER, 0) > 0 && pos == 1) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&7> &61st: &b" + p.getName()));
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&aWinning &6&l48 Giga Coins&r&a!"));
            }

            p.sendMessage(ChatColor.BLUE + "You have gained 8000 XP and " + ChatColor.GOLD + "" + ChatColor.BOLD + "48 Giga Coins"
                    + ChatColor.RESET + "" + ChatColor.BLUE + " for finishing 1st in the " + this.eventName + " event");

            int before = BoxPlugin.instance.getXpManager().getXP(p);
            BoxPlugin.instance.getXpManager().addXP(p, 8000);
            int after = BoxPlugin.instance.getXpManager().getXP(p);
            Bukkit.getPluginManager().callEvent(new PlayerBoxXpUpdateEvent(p, before, after));
            HashMap<Integer, ItemStack> g = p.getInventory().addItem(Util.itemArray(48, Util::gigaCoin));
            for(ItemStack item : g.values()) {
                Item i = (Item) p.getWorld().spawnEntity(p.getLocation(), EntityType.ITEM);
                i.setItemStack(item);
            }
        }
        if (p.getPersistentDataContainer().getOrDefault(this.eventPDC, PersistentDataType.INTEGER, 0) > 0 && pos == 2) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&7> &62nd: &b" + p.getName()));
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&aWinning &6&l32 Giga Coins&r&a!"));
            }

            p.sendMessage(ChatColor.BLUE + "You have gained 6000 XP and " + ChatColor.GOLD + "" + ChatColor.BOLD + "32 Giga Coins"
                    + ChatColor.RESET + "" + ChatColor.BLUE + " for finishing 2nd in the " + this.eventName + " event");

            int before = BoxPlugin.instance.getXpManager().getXP(p);
            BoxPlugin.instance.getXpManager().addXP(p, 6000);
            int after = BoxPlugin.instance.getXpManager().getXP(p);
            Bukkit.getPluginManager().callEvent(new PlayerBoxXpUpdateEvent(p, before, after));
            HashMap<Integer, ItemStack> g = p.getInventory().addItem(Util.itemArray(32, Util::gigaCoin));
            for(ItemStack item : g.values()) {
                Item i = (Item) p.getWorld().spawnEntity(p.getLocation(), EntityType.ITEM);
                i.setItemStack(item);
            }
        }
        if (p.getPersistentDataContainer().getOrDefault(this.eventPDC, PersistentDataType.INTEGER, 0) > 0 && pos == 3) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&7> &63rd: &b" + p.getName()));
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&aWinning &6&l24 Giga Coins&r&a!"));
            }

            p.sendMessage(ChatColor.BLUE + "You have gained 4500 XP and " + ChatColor.GOLD + "" + ChatColor.BOLD + "24 Giga Coins"
                    + ChatColor.RESET + "" + ChatColor.BLUE + " for finishing 3rd in the " + this.eventName + " event");

            int before = BoxPlugin.instance.getXpManager().getXP(p);
            BoxPlugin.instance.getXpManager().addXP(p, 4500);
            int after = BoxPlugin.instance.getXpManager().getXP(p);
            Bukkit.getPluginManager().callEvent(new PlayerBoxXpUpdateEvent(p, before, after));
            HashMap<Integer, ItemStack> g = p.getInventory().addItem(Util.itemArray(24, Util::gigaCoin));
            for(ItemStack item : g.values()) {
                Item i = (Item) p.getWorld().spawnEntity(p.getLocation(), EntityType.ITEM);
                i.setItemStack(item);
            }
        }

        if(BoxPlugin.instance.getCurseManager().hasCurse(p)){
            return;
        }

        if (p.getPersistentDataContainer().getOrDefault(this.eventPDC, PersistentDataType.INTEGER, 0) > 0 && pos > 3) {
            p.sendMessage(ChatColor.BLUE + "You have gained 3500 XP and " + ChatColor.GOLD + "" + ChatColor.BOLD + "16 Giga Coins"
                    + ChatColor.RESET + "" + ChatColor.BLUE + " for competing in the " + this.eventName + " event");

            int before = BoxPlugin.instance.getXpManager().getXP(p);
            BoxPlugin.instance.getXpManager().addXP(p, 3500);
            int after = BoxPlugin.instance.getXpManager().getXP(p);
            Bukkit.getPluginManager().callEvent(new PlayerBoxXpUpdateEvent(p, before, after));
            HashMap<Integer, ItemStack> g = p.getInventory().addItem(Util.itemArray(16, Util::gigaCoin));
            for(ItemStack item : g.values()) {
                Item i = (Item) p.getWorld().spawnEntity(p.getLocation(), EntityType.ITEM);
                i.setItemStack(item);
            }
        } else if (pos > 3 || p.getPersistentDataContainer().getOrDefault(this.eventPDC, PersistentDataType.INTEGER, 0) == 0) {
            p.sendMessage(ChatColor.BLUE + "You have gained 2000 XP for surviving the " + this.eventName + " event!");

            int before = BoxPlugin.instance.getXpManager().getXP(p);
            BoxPlugin.instance.getXpManager().addXP(p, 2000);
            int after = BoxPlugin.instance.getXpManager().getXP(p);
            Bukkit.getPluginManager().callEvent(new PlayerBoxXpUpdateEvent(p, before, after));
        }
        p.getPersistentDataContainer().remove(this.eventPDC);
    }
}
