package me.twostinkysocks.boxplugin.worldEvents;

import me.twostinkysocks.boxplugin.BoxPlugin;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class MiningFiesta extends AbstractEvent{
    public MiningFiesta() {
        this.eventName = "Mining Fiesta";
        this.active = false;
    }

    @Override
    public void eventIntro(Player p) {
        p.resetTitle();
        p.sendTitle(ChatColor.AQUA + "" + ChatColor.BOLD + "" + ChatColor.UNDERLINE + "Mining Fiesta!",
                ChatColor.GREEN + "Block drops are doubled!", 10, 40, 10);
        p.playSound(p, Sound.ENTITY_PLAYER_LEVELUP, 0.9f, 0.95f);
        p.playSound(p, Sound.ITEM_GOAT_HORN_SOUND_1, 1f, 1.61f);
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
            if(i[0] >= 40 || !this.active){//10 mins
                setActivity(false);
                for(Player p :Bukkit.getOnlinePlayers()){
                    if(BoxPlugin.instance.getAetherEventsManager().isOptIn(p)){
                        eventEnd(p);
                    }
                }
                task.cancel();
            }
            i[0]++;
        }, 1, 300);
    }
}
