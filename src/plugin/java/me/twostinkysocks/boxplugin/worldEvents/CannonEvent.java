package me.twostinkysocks.boxplugin.worldEvents;


import me.twostinkysocks.boxplugin.BoxPlugin;
import me.twostinkysocks.boxplugin.manager.PerksManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class CannonEvent extends AbstractEvent {
    public CannonEvent() {
        this.eventName = "Cannon";
        this.active = false;
    }

    public void setEffects(Player p){
        if(!BoxPlugin.instance.getAetherEventsManager().isOptIn(p)){
            return;
        }
        p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 12000, 4, true, false));
    }

    public void removeEffects(Player p){
        if(!BoxPlugin.instance.getAetherEventsManager().isOptIn(p)){
            return;
        }
        p.removePotionEffect(PotionEffectType.STRENGTH);
        for(PerksManager.Perk perk : BoxPlugin.instance.getPerksManager().getSelectedPerks(p)) {
            if(perk == PerksManager.Perk.STRENGTH) {
                perk.instance.onEquip(p);
            }
        }
        for(PerksManager.MegaPerk perk : BoxPlugin.instance.getPerksManager().getSelectedMegaPerks(p)) {
            if(perk == PerksManager.MegaPerk.MEGA_STRENGTH) {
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
        p.sendTitle(ChatColor.RED + "" + ChatColor.BOLD + "" + ChatColor.UNDERLINE + "Cannon Event!!",
                ChatColor.GOLD + "No glass, only cannon.", 10, 40, 10);
        p.playSound(p, Sound.ENTITY_DRAGON_FIREBALL_EXPLODE, 1f, 0.5f);
        p.playSound(p, Sound.ENTITY_ENDER_DRAGON_GROWL, 1f, 2f);
        p.playSound(p, Sound.ITEM_BOTTLE_FILL_DRAGONBREATH, 1f, 1f);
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
