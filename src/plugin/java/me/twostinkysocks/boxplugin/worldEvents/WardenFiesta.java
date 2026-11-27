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
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;

import java.util.Set;
import java.util.UUID;

public class WardenFiesta extends AbstractEvent{
    private final long oldTime = 23750;
    public WardenFiesta() {
        this.eventName = "Warden Fiesta";
        this.active = false;
        this.isDangerEvent = true;
        this.isMobEvent = true;
        this.levelReq = 40;
        this.eventPDC = new NamespacedKey(BoxPlugin.instance, "wardenEventKills");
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
        double y = getHighestSurfaceBlock(world, (int) x, (int) z, playerY - 10, playerY + 15);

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

        String mobType = BoxPlugin.instance.getAetherEventsManager().getConfig().getString("wardenFiesta." + sectionName + ".mob-type");
        int xp = BoxPlugin.instance.getAetherEventsManager().getConfig().getInt("wardenFiesta." + sectionName + ".xpPerMob");

        if(BoxPlugin.instance.getAetherEventsManager().getConfig().getBoolean("wardenFiesta." + sectionName + ".isMythic")){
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

        world.playSound(loc, Sound.PARTICLE_SOUL_ESCAPE, 1f, 1f);
        Vector travelDirection = new Vector(0, 4, 0);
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
        p.sendTitle(ChatColor.DARK_RED+""+ChatColor.BOLD+""+ChatColor.MAGIC+"ooo"+ ChatColor.DARK_AQUA + "" + ChatColor.BOLD
                        + "" + ChatColor.UNDERLINE + "WARDEN FIESTA!!!"+ChatColor.DARK_RED+""+ChatColor.BOLD+""+ChatColor.MAGIC+"ooo",
                ChatColor.DARK_RED + "Don't let them get you.", 10, 40, 10);
        p.playSound(p, Sound.ITEM_GOAT_HORN_SOUND_6, 1f, 1.71f);
        Bukkit.getScheduler().runTaskLater(BoxPlugin.instance, task -> {
            p.playSound(p, Sound.ENTITY_WARDEN_SONIC_BOOM, 1f, 0.8f);
        }, 8L);
        if(BoxPlugin.instance.getXpManager().getLevel(p) < this.levelReq){
            p.sendMessage(ChatColor.RED + "You need to be at least level " + this.levelReq + " to participate in this event :(");
        }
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
            if(task.isCancelled()) return; // just in case
            if(i[0] >= 10 || !this.active){//5 mins
                setActivity(false);
                for(Player p :Bukkit.getOnlinePlayers()){
                    if(BoxPlugin.instance.getAetherEventsManager().isOptIn(p) && BoxPlugin.instance.getXpManager().getLevel(p) >= this.levelReq){
                        eventEnd(p);
                    }
                }
                World world = Bukkit.getWorld("Xanatos");
                world.setTime(oldTime);
                task.cancel();
            }
            if(task.isCancelled()) return; // just in case
            for(Player p :Bukkit.getOnlinePlayers()){
                if(BoxPlugin.instance.getAetherEventsManager().isOptIn(p) && BoxPlugin.instance.getXpManager().getLevel(p) >= this.levelReq && !BoxPlugin.instance.getCurseManager().hasCurse(p)){
                    for(String name : BoxPlugin.instance.getAetherEventsManager().getConfig().getConfigurationSection("wardenFiesta").getKeys(false)){
                        for(int j = 0; j < BoxPlugin.instance.getAetherEventsManager().getConfig().getInt("wardenFiesta." + name + ".amountPerPlayer"); j++){
                            spawnMobs(p.getLocation(), 0, p, name);
                        }
                    }
                }
            }

            i[0]++;
        }, 1, 600);
    }

    @Override
    public void eventEnd(Player p){
        if(BoxPlugin.instance.getCurseManager().hasCurse(p)){
            return;
        }

        p.playSound(p.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1f, 1f);
        p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.5f, 1f);
        if(p.getPersistentDataContainer().getOrDefault(this.eventPDC, PersistentDataType.BOOLEAN, false)){
            p.sendMessage(ChatColor.BLUE + "You have gained 3300 XP for killing at least 1 warden this event!");

            int before = BoxPlugin.instance.getXpManager().getXP(p);
            BoxPlugin.instance.getXpManager().addXP(p, 3300);
            int after = BoxPlugin.instance.getXpManager().getXP(p);
            Bukkit.getPluginManager().callEvent(new PlayerBoxXpUpdateEvent(p, before, after));
            p.getPersistentDataContainer().remove(this.eventPDC);
        } else {
            p.sendMessage(ChatColor.BLUE + "You have gained 1000 XP for surviving the " + this.eventName + " event!");

            int before = BoxPlugin.instance.getXpManager().getXP(p);
            BoxPlugin.instance.getXpManager().addXP(p, 1000);
            int after = BoxPlugin.instance.getXpManager().getXP(p);
            Bukkit.getPluginManager().callEvent(new PlayerBoxXpUpdateEvent(p, before, after));
        }
    }
}
