package me.twostinkysocks.boxplugin.worldEvents;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.managers.RegionManager;
import me.twostinkysocks.boxplugin.BoxPlugin;
import me.twostinkysocks.boxplugin.util.Util;
import org.bukkit.*;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;

public class MoneyRain extends AbstractEvent{

    public MoneyRain() {
        this.eventName = "Money Rain";
        this.active = false;
    }

    //by defualt itteration should be pased as 0
    public void spawnCoin(Location origin, int itteration, Player p){
        if(itteration >= 34){//too many failed attempts, player must be in a hole
            return;
        }

        double x = origin.x();
        double z = origin.z();
        double y = origin.y() + 50 - itteration;
        World world = origin.getWorld();

        double xOffset =Util.getRand(70 - (2*itteration)) - 35.0 + itteration; //can range from -35 to 35
        double zOffset = Util.getRand(70 - (2*itteration)) - 35.0 + itteration; //can range from -35 to 35

        x += xOffset;
        z += zOffset;

        org.bukkit.block.Block block = world.getBlockAt((int) x, (int)y, (int)z);
        if(block.isPassable()){
            Location loc = new Location(world, x, y, z);

            //only spawn coins in event areas
            RegionManager regionManager = WorldGuard.getInstance().getPlatform().getRegionContainer().get(BukkitAdapter.adapt(world));
            if (regionManager == null) {
                return;
            }
            ApplicableRegionSet regions = regionManager.getApplicableRegions(BukkitAdapter.asBlockVector(loc));
            StateFlag.State flag = regions.queryValue(WorldGuardPlugin.inst().wrapPlayer(p), BoxPlugin.EVENT_AREA);
            if(flag != StateFlag.State.ALLOW) {
                spawnCoin(origin, itteration + 1, p);
                return;
            }

            Item itemEntity = (Item) world.spawnEntity(loc, EntityType.ITEM);
            itemEntity.setItemStack(Util.coin(1));
        } else {
            spawnCoin(origin, itteration + 1, p);
        }
    }

    @Override
    public void eventIntro(Player p) {
        p.resetTitle();
        p.sendTitle(ChatColor.GOLD + "" + ChatColor.BOLD + "" + ChatColor.UNDERLINE + "Money Rain!!!",
                ChatColor.YELLOW + "Coins are falling from the sky!", 10, 40, 10);
        p.playSound(p, Sound.ENTITY_PLAYER_LEVELUP, 0.9f, 0.95f);
        p.playSound(p, Sound.ITEM_GOAT_HORN_SOUND_1, 1f, 1.61f);
        p.sendMessage(ChatColor.RED + "/events to not be included in future events");
        if(BoxPlugin.instance.getCurseManager().hasCurse(p)){
            p.sendMessage(ChatColor.RED + "You are cursed and cannot participate in this event :(");
        }
    }

    @Override
    public void eventLogic(){
        for(Player p :Bukkit.getOnlinePlayers()){
            p.sendMessage(ChatColor.BLUE + "The " + this.eventName + " event has started!");
            if(BoxPlugin.instance.getAetherEventsManager().isOptIn(p)){
                eventIntro(p);
            }
        }

        int i[] = {0};
        setActivity(true);

        Bukkit.getScheduler().runTaskTimer(BoxPlugin.instance, task -> {// spawn 5 coins around the player per second
            if(task.isCancelled()) return; // just in case
            if(i[0] >= 225 || !this.active){//5 mins
                setActivity(false);
                for(Player p :Bukkit.getOnlinePlayers()){
                    if(BoxPlugin.instance.getAetherEventsManager().isOptIn(p)){
                        eventEnd(p);
                    }
                }
                task.cancel();
            }
            for(Player p :Bukkit.getOnlinePlayers()){
                if(BoxPlugin.instance.getAetherEventsManager().isOptIn(p) && !BoxPlugin.instance.getCurseManager().hasCurse(p)){
                    for(int j = 0; j <= 5; j++){
                        spawnCoin(p.getLocation(), 0, p);
                    }
                }
            }

            i[0]++;
        }, 1, 30);
    }
}
