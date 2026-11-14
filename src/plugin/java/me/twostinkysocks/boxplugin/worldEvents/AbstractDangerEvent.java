package me.twostinkysocks.boxplugin.worldEvents;

import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class AbstractDangerEvent extends AbstractEvent{
    private String eventName;

    private boolean active;

    private int levelReq;

    public AbstractDangerEvent() {
        this.eventName = null;
        this.active = false;
        this.levelReq = 0;
    }

    public boolean isActive() {
        return active;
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
