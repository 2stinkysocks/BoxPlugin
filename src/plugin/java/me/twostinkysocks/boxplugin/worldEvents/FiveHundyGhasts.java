package me.twostinkysocks.boxplugin.worldEvents;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.managers.RegionManager;
import me.twostinkysocks.boxplugin.BoxPlugin;
import me.twostinkysocks.boxplugin.event.PlayerBoxXpUpdateEvent;
import me.twostinkysocks.boxplugin.manager.AetherEventsManager;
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
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class FiveHundyGhasts extends AbstractEvent{
    Set<Location> locationSet = new HashSet<>();

    public FiveHundyGhasts() {
        this.eventName = "500 Ghasts";
        this.active = false;
        this.isMobEvent = true;
        this.eventPDC = new NamespacedKey(BoxPlugin.instance, "ghastEventKills");
    }

    //by defualt itteration should be pased as 0
    public void spawnMobs(String sectionName){

        String mobType = BoxPlugin.instance.getAetherEventsManager().getConfig().getString("500Ghasts." + sectionName + ".mob-type");
        int xp = BoxPlugin.instance.getAetherEventsManager().getConfig().getInt("500Ghasts." + sectionName + ".xpPerMob");
        int numLocations = locationSet.size();
        Location[] locList = locationSet.toArray(new Location[0]);
        for(int i = 0; i < BoxPlugin.instance.getAetherEventsManager().getConfig().getInt("500Ghasts." + sectionName + ".amountToSpawn"); i++){
            Location loc = locList[Util.getRand(numLocations)];

            if(BoxPlugin.instance.getAetherEventsManager().getConfig().getBoolean("500Ghasts." + sectionName + ".isMythic")){
                UUID uuid = MythicMobsIntegration.spawnWithData(sectionName, xp, loc, true);
                Entity e = Bukkit.getEntity(uuid);
                if(e != null){
                    e.getPersistentDataContainer().set(this.eventMobKey, PersistentDataType.BOOLEAN, true);
                }
            } else {
                EntityType entity = EntityType.fromName(mobType);
                Entity e = loc.getWorld().spawnEntity(loc, entity);
                if(xp != 0) {
                    e.getPersistentDataContainer().set(new NamespacedKey(BoxPlugin.instance, "xp"), PersistentDataType.INTEGER, xp);
                }
                e.getPersistentDataContainer().set(this.eventMobKey, PersistentDataType.BOOLEAN, true);
            }
        }
    }

    @Override
    public void eventIntro(Player p) {
        p.resetTitle();
        p.sendTitle(ChatColor.WHITE + "" + ChatColor.BOLD + "" + ChatColor.UNDERLINE + "Five. Hundred. Ghasts.",
                ChatColor.GOLD + "Kill as many as you can for best rewards!", 10, 40, 10);
        p.playSound(p, Sound.ENTITY_GHAST_WARN, 1f, 0.8f);
        p.playSound(p, Sound.BLOCK_FIRE_AMBIENT, 1f, 0.5f);
        p.playSound(p, Sound.ITEM_BUCKET_EMPTY_LAVA, 1f, 0.5f);
        p.sendMessage(ChatColor.RED + "/events to not be included in future events");
        if(BoxPlugin.instance.getCurseManager().hasCurse(p)){
            p.sendMessage(ChatColor.RED + "You are cursed and cannot participate in this event :(");
        }
    }

    @Override
    public void eventLogic(){
        World world = Bukkit.getWorld("Xanatos");
        for(Player p : Bukkit.getOnlinePlayers()){
            p.sendMessage(ChatColor.BLUE + "The " + this.eventName + " event has started!");
            if(BoxPlugin.instance.getAetherEventsManager().isOptIn(p)){
                eventIntro(p);
            }
        }

        int i[] = {0};
        setActivity(true);

        for(String name : BoxPlugin.instance.getAetherEventsManager().getConfig().getConfigurationSection("500Ghasts").getKeys(false)){
            for(String location : BoxPlugin.instance.getAetherEventsManager().getConfig().getConfigurationSection("500Ghasts." + name + ".Locations").getKeys(false)){
                int x = BoxPlugin.instance.getAetherEventsManager().getConfig().getInt("500Ghasts." + name + ".Locations." + location + ".x");
                int y = BoxPlugin.instance.getAetherEventsManager().getConfig().getInt("500Ghasts." + name + ".Locations." + location + ".y");
                int z = BoxPlugin.instance.getAetherEventsManager().getConfig().getInt("500Ghasts." + name + ".Locations." + location + ".z");
                Location loc = new Location(world, x, y, z);
                locationSet.add(loc);
            }
            spawnMobs(name);
            locationSet.clear();
        }

        Bukkit.getScheduler().runTaskTimer(BoxPlugin.instance, task -> {
            if(task.isCancelled()) return; // just in case
            if(i[0] >= 20 || !this.active){//5 mins
                setActivity(false);
                for(Player p : Bukkit.getOnlinePlayers()){//set player rankings
                    if(BoxPlugin.instance.getAetherEventsManager().isOptIn(p) && !BoxPlugin.instance.getCurseManager().hasCurse(p)){
                        playerRanks.put(p.getUniqueId(), 1);
                        updateRankings(p);
                    }
                    p.sendMessage(ChatColor.translateAlternateColorCodes('&', "&4=== &2&lGhast Massacre Results! &r&4==="));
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
            i[0]++;
        }, 1, 300);
    }

    public void eventEnd(Player p, int pos){
        p.playSound(p.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1f, 1f);
        p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.5f, 1f);
        if(p.getPersistentDataContainer().getOrDefault(this.eventPDC, PersistentDataType.INTEGER, 0) > 0 && pos == 1){
            for(Player player : Bukkit.getOnlinePlayers()){
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&7> &61st: &b" + p.getName()));
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&aWinning &6&l30 Giga Coins&r&a!"));
            }

            p.sendMessage(ChatColor.BLUE + "You have gained 5000 XP and " + ChatColor.GOLD + "" + ChatColor.BOLD + "30 Giga Coins"
                    + ChatColor.RESET + "" + ChatColor.BLUE + " for finishing 1st in the " + this.eventName + " event");

            int before = BoxPlugin.instance.getXpManager().getXP(p);
            BoxPlugin.instance.getXpManager().addXP(p, 5000);
            int after = BoxPlugin.instance.getXpManager().getXP(p);
            Bukkit.getPluginManager().callEvent(new PlayerBoxXpUpdateEvent(p, before, after));
            HashMap<Integer, ItemStack> g = p.getInventory().addItem(Util.itemArray(30, Util::gigaCoin));
            for(ItemStack item : g.values()) {
                Item i = (Item) p.getWorld().spawnEntity(p.getLocation(), EntityType.ITEM);
                i.setItemStack(item);
            }
        }
        if(p.getPersistentDataContainer().getOrDefault(this.eventPDC, PersistentDataType.INTEGER, 0) > 0 && pos == 2){
            for(Player player : Bukkit.getOnlinePlayers()){
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&7> &62nd: &b" + p.getName()));
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&aWinning &6&l20 Giga Coins&r&a!"));
            }

            p.sendMessage(ChatColor.BLUE + "You have gained 4000 XP and " + ChatColor.GOLD + "" + ChatColor.BOLD + "20 Giga Coins"
                    + ChatColor.RESET + "" + ChatColor.BLUE + " for finishing 2nd in the " + this.eventName + " event");

            int before = BoxPlugin.instance.getXpManager().getXP(p);
            BoxPlugin.instance.getXpManager().addXP(p, 4000);
            int after = BoxPlugin.instance.getXpManager().getXP(p);
            Bukkit.getPluginManager().callEvent(new PlayerBoxXpUpdateEvent(p, before, after));
            HashMap<Integer, ItemStack> g = p.getInventory().addItem(Util.itemArray(20, Util::gigaCoin));
            for(ItemStack item : g.values()) {
                Item i = (Item) p.getWorld().spawnEntity(p.getLocation(), EntityType.ITEM);
                i.setItemStack(item);
            }
        }
        if(p.getPersistentDataContainer().getOrDefault(this.eventPDC, PersistentDataType.INTEGER, 0) > 0 && pos == 3){
            for(Player player : Bukkit.getOnlinePlayers()){
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&7> &63rd: &b" + p.getName()));
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&aWinning &6&l10 Giga Coins&r&a!"));
            }

            p.sendMessage(ChatColor.BLUE + "You have gained 3000 XP and " + ChatColor.GOLD + "" + ChatColor.BOLD + "10 Giga Coins"
                    + ChatColor.RESET + "" + ChatColor.BLUE + " for finishing 3rd in the " + this.eventName + " event");

            int before = BoxPlugin.instance.getXpManager().getXP(p);
            BoxPlugin.instance.getXpManager().addXP(p, 3000);
            int after = BoxPlugin.instance.getXpManager().getXP(p);
            Bukkit.getPluginManager().callEvent(new PlayerBoxXpUpdateEvent(p, before, after));
            HashMap<Integer, ItemStack> g = p.getInventory().addItem(Util.itemArray(10, Util::gigaCoin));
            for(ItemStack item : g.values()) {
                Item i = (Item) p.getWorld().spawnEntity(p.getLocation(), EntityType.ITEM);
                i.setItemStack(item);
            }
        }

        if(BoxPlugin.instance.getCurseManager().hasCurse(p)){
            return;
        }

        if(p.getPersistentDataContainer().getOrDefault(this.eventPDC, PersistentDataType.INTEGER, 0) > 0 && pos > 3){
            p.sendMessage(ChatColor.BLUE + "You have gained 1500 XP and " + ChatColor.GOLD + "" + ChatColor.BOLD + "5 Giga Coins"
                    + ChatColor.RESET + "" + ChatColor.BLUE + " for competing in the " + this.eventName + " event");

            int before = BoxPlugin.instance.getXpManager().getXP(p);
            BoxPlugin.instance.getXpManager().addXP(p, 1500);
            int after = BoxPlugin.instance.getXpManager().getXP(p);
            Bukkit.getPluginManager().callEvent(new PlayerBoxXpUpdateEvent(p, before, after));
            HashMap<Integer, ItemStack> g = p.getInventory().addItem(Util.itemArray(5, Util::gigaCoin));
            for(ItemStack item : g.values()) {
                Item i = (Item) p.getWorld().spawnEntity(p.getLocation(), EntityType.ITEM);
                i.setItemStack(item);
            }
        } else if(pos > 3 || p.getPersistentDataContainer().getOrDefault(this.eventPDC, PersistentDataType.INTEGER, 0) == 0) {
            p.sendMessage(ChatColor.BLUE + "You have gained 800 XP for surviving the " + this.eventName + " event!");

            int before = BoxPlugin.instance.getXpManager().getXP(p);
            BoxPlugin.instance.getXpManager().addXP(p, 800);
            int after = BoxPlugin.instance.getXpManager().getXP(p);
            Bukkit.getPluginManager().callEvent(new PlayerBoxXpUpdateEvent(p, before, after));
        }
        p.getPersistentDataContainer().remove(this.eventPDC);
    }
}
