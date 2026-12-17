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
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.UUID;

public class CreeperParade extends AbstractEvent{
    private final long oldTime = 23750;

    public CreeperParade() {
        this.eventName = "Creeper Parade";
        this.active = false;
        this.isDangerEvent = true;
        this.isMobEvent = true;
        this.eventPDC = new NamespacedKey(BoxPlugin.instance, "creeperEventKills");
    }

    //by defualt itteration should be pased as 0
    public void spawnMobs(Location origin, int itteration, Player p, String sectionName){
        if(itteration >= 50){//too many failed attempts, player must be in a hole
            return;
        }

        double x = origin.x();
        double z = origin.z();
        int playerY = (int) origin.y();
        World world = origin.getWorld();

        double xOffset = Util.getRand(60) - 30.0; //can range from -30 to 30
        double zOffset = Util.getRand(60) - 30.0; //can range from -30 to 30

        x += xOffset;
        z += zOffset;
        double y = getHighestSurfaceBlock(world, (int) x, (int) z, playerY - 30, playerY + 15);

        if(y == -100){
            spawnMobs(origin, itteration + 1, p, sectionName);
            return;
        }

        Location loc = new Location(world, x+0.5, y+2, z+0.5);

        //only spawn in event areas
        RegionManager regionManager = WorldGuard.getInstance().getPlatform().getRegionContainer().get(BukkitAdapter.adapt(world));
        if (regionManager == null) {
            return;
        }
        ApplicableRegionSet regions = regionManager.getApplicableRegions(BukkitAdapter.asBlockVector(loc));
        StateFlag.State flag = regions.queryValue(WorldGuardPlugin.inst().wrapPlayer(p), BoxPlugin.EVENT_AREA);
        if(flag != StateFlag.State.ALLOW) {
            spawnMobs(origin, itteration + 1, p, sectionName);
            return;
        }

        String mobType = BoxPlugin.instance.getAetherEventsManager().getConfig().getString("CreeperParade." + sectionName + ".mob-type");
        int xp = BoxPlugin.instance.getAetherEventsManager().getConfig().getInt("CreeperParade." + sectionName + ".xpPerMob");

        if(BoxPlugin.instance.getAetherEventsManager().getConfig().getBoolean("CreeperParade." + sectionName + ".isMythic")){
            UUID uuid = MythicMobsIntegration.spawnWithData(sectionName, xp, loc, true);
            Entity e = Bukkit.getEntity(uuid);
            if(e != null){
                e.getPersistentDataContainer().set(this.eventMobKey, PersistentDataType.BOOLEAN, true);
            }
        } else {
            EntityType entity = EntityType.fromName(mobType);
            Entity e = world.spawnEntity(loc, entity);
            if(xp != 0) {
                e.getPersistentDataContainer().set(new NamespacedKey(BoxPlugin.instance, "xp"), PersistentDataType.INTEGER, xp);
            }
            e.getPersistentDataContainer().set(this.eventMobKey, PersistentDataType.BOOLEAN, true);
        }

        world.playSound(loc, Sound.ENTITY_CREEPER_HURT, 1f, 1.3f);
        Vector travelDirection = new Vector(0, 3, 0);
        RenderUtil.renderParticleCYL(loc, travelDirection, 5, 0.5, 1, Particle.SOUL_FIRE_FLAME, 0.08);
    }

    @Override
    public void eventIntro(Player p) {
        //make it night
        World world = Bukkit.getWorld("Xanatos");
        Bukkit.getScheduler().runTaskTimer(BoxPlugin.instance, task -> {
            if(task.isCancelled()) return; // just in case
            world.setTime(world.getTime() + 100);
            if(world.getTime() >= 14000 && world.getTime() < oldTime){
                task.cancel();
            }
        }, 0L, 1L);

        p.resetTitle();
        p.sendTitle(ChatColor.DARK_GREEN + "" + ChatColor.BOLD + "" + ChatColor.UNDERLINE + "Creeper Parade!",
                ChatColor.GREEN + "Kill as many as you can for best rewards!", 10, 40, 10);
        p.playSound(p, Sound.ITEM_GOAT_HORN_SOUND_7, 1f, 1f);
        Bukkit.getScheduler().runTaskLater(BoxPlugin.instance, task -> {
            p.playSound(p, Sound.ENTITY_DRAGON_FIREBALL_EXPLODE, 0.5f, 0.75f);
        }, 18L);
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
            if(i[0] >= 30 || !this.active){//5 mins
                setActivity(false);
                for(Player p : Bukkit.getOnlinePlayers()){//set player rankings
                    if(BoxPlugin.instance.getAetherEventsManager().isOptIn(p) && !BoxPlugin.instance.getCurseManager().hasCurse(p)){
                        playerRanks.put(p.getUniqueId(), 1);
                        updateRankings(p);
                    }
                    p.sendMessage(ChatColor.translateAlternateColorCodes('&', "&4=== &2&lCreeper Parade Results! &r&4==="));
                }
                for(UUID uuid : playerRanks.keySet()){//set player rankings
                    Player p = Bukkit.getPlayer(uuid);
                    int pos = playerRanks.get(uuid);
                    eventEnd(p, pos);
                    p.sendMessage(ChatColor.translateAlternateColorCodes('&', "&4/events to toggle participation"));
                }
                this.playerRanks.clear();
                World world = Bukkit.getWorld("Xanatos");
                world.setTime(oldTime);
                task.cancel();
            }
            if(task.isCancelled()) return; // just in case
            for(Player p :Bukkit.getOnlinePlayers()){
                if(BoxPlugin.instance.getAetherEventsManager().isOptIn(p) && !BoxPlugin.instance.getCurseManager().hasCurse(p)){
                    for(String name : BoxPlugin.instance.getAetherEventsManager().getConfig().getConfigurationSection("CreeperParade").getKeys(false)){
                        for(int j = 0; j < BoxPlugin.instance.getAetherEventsManager().getConfig().getInt("CreeperParade." + name + ".amountPerPlayer"); j++){
                            spawnMobs(p.getLocation(), 0, p, name);
                        }
                    }
                }
            }

            i[0]++;
        }, 1, 200);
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
