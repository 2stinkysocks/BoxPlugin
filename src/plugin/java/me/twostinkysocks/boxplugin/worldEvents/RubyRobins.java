package me.twostinkysocks.boxplugin.worldEvents;

import me.twostinkysocks.boxplugin.BoxPlugin;
import me.twostinkysocks.boxplugin.util.MythicMobsIntegration;
import me.twostinkysocks.boxplugin.util.Util;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Parrot;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class RubyRobins extends AbstractEvent{
    Set<Location> locationSet = new HashSet<>();

    public RubyRobins() {
        this.eventName = "Ruby Robins";
        this.active = false;
        this.isMobEvent = true;
        this.eventMobKey = new NamespacedKey(BoxPlugin.instance, "rubyParrot");
    }

    //by defualt itteration should be pased as 0
    public void spawnMobs(String sectionName){

        String mobType = BoxPlugin.instance.getAetherEventsManager().getConfig().getString("RubyRobin." + sectionName + ".mob-type");
        int xp = BoxPlugin.instance.getAetherEventsManager().getConfig().getInt("RubyRobin." + sectionName + ".xpPerMob");
        int numLocations = locationSet.size();
        Location[] locList = locationSet.toArray(new Location[0]);
        for(int i = 0; i < BoxPlugin.instance.getAetherEventsManager().getConfig().getInt("RubyRobin." + sectionName + ".amountToSpawn"); i++){
            Location loc = locList[Util.getRand(numLocations)];

            if(BoxPlugin.instance.getAetherEventsManager().getConfig().getBoolean("RubyRobin." + sectionName + ".isMythic")){
                UUID uuid = MythicMobsIntegration.spawnWithData(sectionName, xp, loc, true);
                Entity e = Bukkit.getEntity(uuid);
                if(e != null){
                    e.getPersistentDataContainer().set(this.eventMobKey, PersistentDataType.BOOLEAN, true);
                    if(xp != 0) {
                        e.getPersistentDataContainer().set(new NamespacedKey(BoxPlugin.instance, "xp"), PersistentDataType.INTEGER, xp);
                    }
                }
            } else {
                EntityType entity = EntityType.fromName(mobType);
                Entity e = loc.getWorld().spawnEntity(loc, entity);
                if (e instanceof Parrot parrot) {
                    parrot.setVariant(Parrot.Variant.RED);
                }
                if(xp != 0) {
                    e.getPersistentDataContainer().set(new NamespacedKey(BoxPlugin.instance, "xp"), PersistentDataType.INTEGER, xp);
                }
                e.getPersistentDataContainer().set(this.eventMobKey, PersistentDataType.BOOLEAN, true);
            }
        }
    }
    @Override
    public void rewardPlayer(Player p){
        BoxPlugin.instance.getMarketManager().addRubies(p, 1);
        p.playSound(p, Sound.ITEM_GOAT_HORN_SOUND_1, 1f, 2f);
        p.resetTitle();
        p.sendTitle(ChatColor.RED + "" + ChatColor.BOLD + "Ruby Robin Slain",
                ChatColor.GREEN + "You have gained 1 ruby", 10, 40, 10);
    }

    @Override
    public void eventIntro(Player p) {
        p.resetTitle();
        p.sendTitle(ChatColor.RED + "" + ChatColor.BOLD + "" + ChatColor.UNDERLINE + "Ruby Robins",
                ChatColor.DARK_RED + "Find the ruby robins for rubies!", 10, 40, 10);
        p.playSound(p, Sound.ENTITY_PLAYER_LEVELUP, 0.9f, 0.95f);
        p.playSound(p, Sound.ITEM_GOAT_HORN_SOUND_1, 1f, 1.61f);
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

        for(String name : BoxPlugin.instance.getAetherEventsManager().getConfig().getConfigurationSection("RubyRobin").getKeys(false)){
            for(String location : BoxPlugin.instance.getAetherEventsManager().getConfig().getConfigurationSection("RubyRobin." + name + ".Locations").getKeys(false)){
                int x = BoxPlugin.instance.getAetherEventsManager().getConfig().getInt("RubyRobin." + name + ".Locations." + location + ".x");
                int y = BoxPlugin.instance.getAetherEventsManager().getConfig().getInt("RubyRobin." + name + ".Locations." + location + ".y");
                int z = BoxPlugin.instance.getAetherEventsManager().getConfig().getInt("RubyRobin." + name + ".Locations." + location + ".z");
                Location loc = new Location(world, x, y, z);
                locationSet.add(loc);
            }
            spawnMobs(name);
            locationSet.clear();
        }

        Bukkit.getScheduler().runTaskTimer(BoxPlugin.instance, task -> {
            if(task.isCancelled()) return; // just in case
            if(i[0] >= 21 || !this.active){//5 mins
                setActivity(false);
                for(Player p : Bukkit.getOnlinePlayers()){//set player rankings
                    eventEnd(p);
                }
                task.cancel();
            }
            if(i[0] % 4 == 0){//every min
                for(Entity e : world.getEntities()){
                    if(e instanceof Parrot parrot && e.getPersistentDataContainer().getOrDefault(this.eventMobKey, PersistentDataType.BOOLEAN, false)){
                        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
                        Team team = scoreboard.getTeam("redGlow");
                        if (team == null) {
                            team = scoreboard.registerNewTeam("redGlow");
                            team.setColor(ChatColor.RED);
                        }
                        team.addEntry(parrot.getUniqueId().toString());
                        parrot.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 60, 0, true, false));
                    }
                }
            }
            i[0]++;
        }, 1, 300);
    }
}
