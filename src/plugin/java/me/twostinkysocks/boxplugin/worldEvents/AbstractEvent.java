package me.twostinkysocks.boxplugin.worldEvents;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;

public class AbstractEvent {
    private String eventName;
    private boolean active;
    private int levelReq;
    private boolean isDangerEvent;
    private boolean isMobEvent;

    public AbstractEvent() {
        this.eventName = null;
        this.active = false;
        this.levelReq = 0;
        this.isDangerEvent = false;
        this.isMobEvent = false;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isDangerEvent() {
        return isDangerEvent;
    }

    public boolean isMobEvent() {
        return isMobEvent;
    }

    public String getEventName() {
        return eventName;
    }

    public void setActivity(boolean status) {
        this.active = status;
    }

    public void onRespawn(PlayerRespawnEvent e) {}

    public void onDeath(PlayerDeathEvent e) {}

    public void onJoin(PlayerJoinEvent e){}
    public void onQuit(PlayerQuitEvent e){}

    public void eventLogic(){

    }

}
