package me.twostinkysocks.boxplugin.manager;

import com.google.common.collect.Maps;
import me.twostinkysocks.boxplugin.BoxPlugin;
import me.twostinkysocks.boxplugin.util.RenderUtil;
import me.twostinkysocks.boxplugin.util.Util;
import me.twostinkysocks.boxplugin.worldEvents.*;
import org.bukkit.*;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class AetherEventsManager {
    private final NamespacedKey optOutKey = new NamespacedKey(BoxPlugin.instance, "noEvents");
    private int timeToNextEvent = 1800;
    private boolean activeEvent = false;
    private Event curEvent;
    private YamlConfiguration config = new YamlConfiguration();

    public AetherEventsManager(){
        File configFile = new File(BoxPlugin.instance.getDataFolder(), "events.yml");
        if(!configFile.exists()) {
            try {
                configFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        try {
            this.config.load(configFile);
        } catch (IOException | InvalidConfigurationException e) {
            e.printStackTrace();
        }
        startEventTimers();
    }

    public void reloadEventsConfig() {
        File configFile = new File(BoxPlugin.instance.getDataFolder(), "events.yml");

        try {
            this.config.load(configFile);
        } catch (IOException | InvalidConfigurationException e) {
            e.printStackTrace();
        }
    }

    public boolean isOptIn(Player p){
        return !p.getPersistentDataContainer().getOrDefault(optOutKey, PersistentDataType.BOOLEAN, false);
    }

    public void setOptOut(Player p, boolean var){
        p.getPersistentDataContainer().set(optOutKey, PersistentDataType.BOOLEAN, var);
    }

    public boolean activeEvent(){
        return activeEvent;
    }

    public void setEventActivity(boolean status){
        if(!status){
            if(this.curEvent == null){
                return;
            }
            if(curEvent.instance.isMobEvent){
                clearEventMobs(curEvent);
            }
            this.curEvent = null;
        }
        this.activeEvent = status;
        startMobClearChecks();
    }

    public void setCurEvent(Event event){
        this.curEvent = event;
    }

    public Event getCurEvent(){
        return this.curEvent;
    }

    public YamlConfiguration getConfig(){
        return this.config;
    }

    public int getNumOptedInPlayers(){
        int num = 0;
        for(Player p : Bukkit.getOnlinePlayers()){
            if(isOptIn(p)){
                num++;
            }
        }
        return num;
    }

    public void clearEventMobs(Event event){
        World world = Bukkit.getWorld("Xanatos");
        for(Entity e : world.getEntities()){
            if(e.getPersistentDataContainer().getOrDefault(event.instance.getEventMobKey(), PersistentDataType.BOOLEAN, false)){
                Location loc = e.getLocation();
                double mobHeight = e.getHeight();
                world.playSound(loc, Sound.PARTICLE_SOUL_ESCAPE, 1f, 1f);
                Vector travelDirection = new Vector(0, mobHeight+1, 0);
                RenderUtil.renderParticleCYL(loc, travelDirection, 5, 0.5, 1, Particle.SOUL, 0.13);
                e.remove();
            }
        }
    }

    public enum Event {
        MoneyRain(new MoneyRain()),
        DoubleXP(new DoubleXp()),
        WardenFiesta(new WardenFiesta()),
        CreeperParade(new CreeperParade()),
        BombaDillos(new BombaDillos()),
        LevitationEvent(new LevitationEvent()),
        SpeedEvent(new SpeedEvent()),
        CannonEvent(new CannonEvent()),
        HasteEvent(new HasteEvent()),
        MiningFiesta(new MiningFiesta()),
        FiveHundyGhasts(new FiveHundyGhasts()),
        RubyRobin(new RubyRobins()),
        OrbitalStrikes(new OrbitalStrikes()),
        PvpEvent(new PvpEvent()),
        CarePackage(new HealthPickups());


        private static final Map<String, AetherEventsManager.Event> BY_NAME = Maps.newHashMap();
        public final AbstractEvent instance;
        Event(AbstractEvent instance) {
            this.instance = instance;
        }

        public static AetherEventsManager.Event getByName(String name) {
            return BY_NAME.get(name);
        }

        public static List<String> getKeys() {
            return new ArrayList<String>(BY_NAME.keySet());
        }

        public static List<Event> getEvents() {
            return new ArrayList<Event>(BY_NAME.values());
        }

        static {
            for (AetherEventsManager.Event event : values()) {
                BY_NAME.put(event.instance.getEventName(), event);
            }
        }
    }

    public void startMobClearChecks(){
        World world = Bukkit.getWorld("Xanatos");
        Bukkit.getScheduler().runTaskTimer(BoxPlugin.instance, task -> {
            if(this.activeEvent && this.getCurEvent().instance.isMobEvent){
                for(Entity e : world.getEntities()){
                    if(e.getPersistentDataContainer().getOrDefault(getCurEvent().instance.getEventMobKey(), PersistentDataType.BOOLEAN, false)){
                        BoxPlugin.instance.worldGuardUtil().removeStrayMobs(e);
                    }
                }
            } else {
                task.cancel();
            }
        }, 1L, 10L);
    }

    public void startEventTimers(){
        Bukkit.getScheduler().runTaskLater(BoxPlugin.instance, task -> {
            List<Event> eligibleEvents = Arrays.stream(Event.values()).filter(e -> getNumOptedInPlayers() >= e.instance.playerReq).toList();
            Event event = eligibleEvents.get(Util.getRand(eligibleEvents.size()));

            event.instance.eventLogic();
            setCurEvent(event);

            startEventTimers();//start a new event
        }, 20L *timeToNextEvent);

        Bukkit.getScheduler().runTaskLater(BoxPlugin.instance, task -> {
            for(Player p : Bukkit.getOnlinePlayers()){
                p.sendMessage(ChatColor.BLUE + "" + ChatColor.BOLD + "The next event starts in 5 minutes!");
                p.sendMessage(ChatColor.GREEN + "/events to toggle participation.");
            }
        }, 20L *(timeToNextEvent - 300));

        timeToNextEvent = Util.getRand(1200) + 1800;//between 30 and 50 mins each
    }

    public void setSpecificEvent(String eventName){
        Event event = Event.getByName(eventName);
        event.instance.eventLogic();
        setCurEvent(event);
    }

    public void cancelSpecificEvent(String eventName){
        Event event = Event.getByName(eventName);
        event.instance.cancelEvent();
    }
}
