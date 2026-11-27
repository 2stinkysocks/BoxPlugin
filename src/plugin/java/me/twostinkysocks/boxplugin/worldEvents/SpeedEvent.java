package me.twostinkysocks.boxplugin.worldEvents;

import me.twostinkysocks.boxplugin.BoxPlugin;
import me.twostinkysocks.boxplugin.manager.PerksManager;
import me.twostinkysocks.boxplugin.perks.PerkSpeed;
import me.twostinkysocks.boxplugin.util.Util;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class SpeedEvent extends AbstractEvent{
    public SpeedEvent() {
        this.eventName = "No Speed Limit";
        this.active = false;
    }

    public void setEffects(Player p){
        if(!BoxPlugin.instance.getAetherEventsManager().isOptIn(p)){
            return;
        }
        p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 12000, 4, true, false));
    }

    public void removeEffects(Player p){
        if(!BoxPlugin.instance.getAetherEventsManager().isOptIn(p)){
            return;
        }
        p.removePotionEffect(PotionEffectType.SPEED);
        for(PerksManager.Perk perk : BoxPlugin.instance.getPerksManager().getSelectedPerks(p)) {
            if(perk == PerksManager.Perk.SPEED) {
                perk.instance.onEquip(p);
            }
        }
    }

    @Override
    public void onJoin(PlayerJoinEvent e){
        if(isActive()){
            setEffects(e.getPlayer());
        }
    }
    @Override
    public void onQuit(PlayerQuitEvent e){
        removeEffects(e.getPlayer());
    }
    @Override
    public void onRespawn(PlayerRespawnEvent e){
        setEffects(e.getPlayer());
    }

    @Override
    public void eventIntro(Player p) {
        p.resetTitle();
        p.sendTitle(ChatColor.AQUA + "" + ChatColor.BOLD + "" + ChatColor.UNDERLINE + "No Speed Limit!",
                ChatColor.YELLOW + "Speed 5 for 10 minutes.", 10, 40, 10);
        p.playSound(p, Sound.ENTITY_SHULKER_SHOOT, 0.7f, 0.75f);
        p.playSound(p, Sound.ENTITY_PHANTOM_FLAP, 1f, 1.3f);
        p.playSound(p, Sound.ENTITY_PHANTOM_AMBIENT, 1f, 0.84f);
        p.sendMessage(ChatColor.RED + "/events to not be included in future events");
        if(BoxPlugin.instance.getCurseManager().hasCurse(p)){
            p.sendMessage(ChatColor.RED + "You are cursed and cannot participate in this event :(");
        } else {
            setEffects(p);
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
                        removeEffects(p);
                    }
                }
                task.cancel();
            }

            i[0]++;
        }, 1, 300);
    }
}
