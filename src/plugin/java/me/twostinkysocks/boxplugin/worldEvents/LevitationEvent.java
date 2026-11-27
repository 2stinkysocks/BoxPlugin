package me.twostinkysocks.boxplugin.worldEvents;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.managers.RegionManager;
import me.twostinkysocks.boxplugin.BoxPlugin;
import me.twostinkysocks.boxplugin.event.PlayerBoxXpUpdateEvent;
import me.twostinkysocks.boxplugin.util.Util;
import org.bukkit.*;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class LevitationEvent extends AbstractEvent{
    public LevitationEvent() {
        this.eventName = "Levitation";
        this.active = false;
    }

    @Override
    public void eventIntro(Player p) {
        p.resetTitle();
        p.sendTitle(ChatColor.WHITE + "" + ChatColor.BOLD + "" + ChatColor.UNDERLINE + "WAIT WHATTT!!!",
                ChatColor.YELLOW + "You may randomly start floating...", 10, 40, 10);
        p.playSound(p, Sound.ENTITY_SHULKER_SHOOT, 0.7f, 0.75f);
        p.playSound(p, Sound.ENTITY_PHANTOM_FLAP, 1f, 1.3f);
        p.playSound(p, Sound.ENTITY_PHANTOM_AMBIENT, 1f, 0.84f);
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

        Bukkit.getScheduler().runTaskTimer(BoxPlugin.instance, task -> {// spawn 5 coins around the player per second
            if(task.isCancelled()) return; // just in case
            if(i[0] >= 150 || !this.active){//5 mins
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
                    int chance = Util.getRand(100);
                    if(chance < 5){
                        p.addPotionEffect(new PotionEffect(PotionEffectType.LEVITATION, 20, 20, false, false));
                    }
                }
            }

            i[0]++;
        }, 1, 40);
    }
    @Override
    public void eventEnd(Player p){
        if(BoxPlugin.instance.getCurseManager().hasCurse(p)){
            return;
        }

        p.playSound(p.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1f, 1f);
        p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.5f, 1f);

        int before = BoxPlugin.instance.getXpManager().getXP(p);
        BoxPlugin.instance.getXpManager().addXP(p, 1000);
        int after = BoxPlugin.instance.getXpManager().getXP(p);
        Bukkit.getPluginManager().callEvent(new PlayerBoxXpUpdateEvent(p, before, after));
        p.sendMessage(ChatColor.BLUE + "You have gained 1000 XP for completing this event!");
    }
}
