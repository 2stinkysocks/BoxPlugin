package me.twostinkysocks.boxplugin.worldEvents;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.managers.RegionManager;
import me.twostinkysocks.boxplugin.BoxPlugin;
import me.twostinkysocks.boxplugin.event.PlayerBoxXpUpdateEvent;
import me.twostinkysocks.boxplugin.util.Laser;
import me.twostinkysocks.boxplugin.util.RayTrace;
import me.twostinkysocks.boxplugin.util.RenderUtil;
import me.twostinkysocks.boxplugin.util.Util;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class OrbitalStrikes extends AbstractEvent{
    private HashMap<UUID, Integer> particleTimers;
    private HashMap<UUID, Integer> ring1Timer;
    private HashMap<UUID, Integer> ring2Timer;
    private HashMap<UUID, Integer> ring3Timer;
    private HashMap<UUID, Integer> finalRingTimer;

    public OrbitalStrikes() {
        this.eventName = "Orbital Strikes";
        this.active = false;
        this.isDangerEvent = true;

        particleTimers = new HashMap<>();
        ring1Timer = new HashMap<>();
        ring2Timer = new HashMap<>();
        ring3Timer = new HashMap<>();
        finalRingTimer = new HashMap<>();
    }

    @Override
    public void eventIntro(Player p) {
        p.resetTitle();
        p.sendTitle(ChatColor.BLUE + "" + ChatColor.BOLD + "" + ChatColor.UNDERLINE + "Orbital Strikes!!",
                ChatColor.YELLOW + "Look out from above!", 10, 40, 10);
        p.playSound(p, Sound.ITEM_GOAT_HORN_SOUND_7, 1f, 0.65f);
        Bukkit.getScheduler().runTaskLater(BoxPlugin.instance, task -> {
            p.playSound(p, Sound.BLOCK_BEACON_DEACTIVATE, 1f, 0.5f);
            p.playSound(p, Sound.BLOCK_BEACON_ACTIVATE, 1f, 1f);
        }, 8L);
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
            if(i[0] >= 60 || !this.active){//5 mins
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
                    for(int j = 0; j < 3; j++){
                        //20% chance per 5 seconds
                        if(20 >= Util.getRand(100)){
                            World world = p.getWorld();
                            Location loc = p.getLocation().clone().add(0, 35, 0);

                            RegionManager regionManager = WorldGuard.getInstance().getPlatform().getRegionContainer().get(BukkitAdapter.adapt(world));
                            if (regionManager == null) {
                                continue;
                            }
                            ApplicableRegionSet regions = regionManager.getApplicableRegions(BukkitAdapter.asBlockVector(loc));
                            StateFlag.State flag = regions.queryValue(WorldGuardPlugin.inst().wrapPlayer(p), BoxPlugin.EVENT_AREA);
                            if(flag == StateFlag.State.ALLOW) {
                                try {
                                    shoot(loc);
                                } catch (ReflectiveOperationException e) {
                                    throw new RuntimeException(e);
                                }
                            }
                            startExtraSrikes(p,0);
                        }
                    }
                }
            }

            i[0]++;
        }, 1, 100);
    }

    @Override
    public void eventEnd(Player p){
        if(BoxPlugin.instance.getCurseManager().hasCurse(p)){
            return;
        }

        p.playSound(p.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1f, 1f);
        p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.5f, 1f);
        p.sendMessage(ChatColor.BLUE + "You have gained 1200 XP for surviving the " + this.eventName + " event!");

        int before = BoxPlugin.instance.getXpManager().getXP(p);
        BoxPlugin.instance.getXpManager().addXP(p, 1200);
        int after = BoxPlugin.instance.getXpManager().getXP(p);
        Bukkit.getPluginManager().callEvent(new PlayerBoxXpUpdateEvent(p, before, after));
    }

    private void spawnEffects(Location startLoc, UUID instanceUUID, Vector direction) throws ReflectiveOperationException {
        World world = startLoc.getWorld();
        Location endLoc = startLoc.clone().add(direction.multiply(50));
        Location middle = new Location(
                startLoc.getWorld(),
                (startLoc.getX() + endLoc.getX()) / 2,
                (startLoc.getY() + endLoc.getY()) / 2,
                (startLoc.getZ() + endLoc.getZ()) / 2
        );

        world.playSound(startLoc, Sound.BLOCK_CONDUIT_ACTIVATE, 0.5f, 2f);
        world.playSound(startLoc, Sound.BLOCK_BEACON_ACTIVATE, 0.5f, 2f);
        world.playSound(endLoc, Sound.BLOCK_CONDUIT_ACTIVATE, 0.5f, 2f);
        world.playSound(endLoc, Sound.BLOCK_BEACON_ACTIVATE, 0.5f, 2f);
        world.playSound(middle, Sound.BLOCK_CONDUIT_ACTIVATE, 0.5f, 2f);
        world.playSound(middle, Sound.BLOCK_BEACON_ACTIVATE, 0.5f, 2f);

        Bukkit.getScheduler().runTaskTimer(BoxPlugin.instance, task -> {
            if(task.isCancelled()) return; // just in case
            world.spawnParticle(Particle.GLOW, startLoc.clone().add(0, -.1, 0), 10, 0.1, 0.1, 0.1, 0);
            world.spawnParticle(Particle.SCULK_SOUL, startLoc, 10, 0.15, 0.15, 0.15, 0);
            if(particleTimers.containsKey(instanceUUID)) {
                particleTimers.put(instanceUUID, particleTimers.get(instanceUUID)+1);
            } else {
                particleTimers.put(instanceUUID, 0);
            }
            if(particleTimers.get(instanceUUID) > 15) {
                particleTimers.remove(instanceUUID);
                task.cancel();
            }
        }, 0, 1);
        Bukkit.getScheduler().runTaskTimer(BoxPlugin.instance, task -> {
            if(task.isCancelled()) return; // just in case

            Vector translation = direction.clone().normalize(); // 1 block
            spawnCircle(world, startLoc.clone().add(translation), translation, 0.5, 50);

            if(ring1Timer.containsKey(instanceUUID)) {
                ring1Timer.put(instanceUUID, ring1Timer.get(instanceUUID)+1);
            } else {
                ring1Timer.put(instanceUUID, 0);
            }
            if(ring1Timer.get(instanceUUID) > 15) {
                ring1Timer.remove(instanceUUID);
                task.cancel();
            }
        }, 0, 1);
        Bukkit.getScheduler().runTaskTimer(BoxPlugin.instance, task -> {
            if(task.isCancelled()) return; // just in case

            Vector translation = direction.clone().normalize().multiply(2); // 2 blocks
            spawnCircle(world, startLoc.clone().add(translation), translation, 0.5, 50);


            if(ring2Timer.containsKey(instanceUUID)) {
                ring2Timer.put(instanceUUID, ring2Timer.get(instanceUUID)+1);
            } else {
                ring2Timer.put(instanceUUID, 0);
            }
            if(ring2Timer.get(instanceUUID) > 13) {
                ring2Timer.remove(instanceUUID);
                task.cancel();
            }
        }, 2, 1);
        Bukkit.getScheduler().runTaskTimer(BoxPlugin.instance, task -> {
            if(task.isCancelled()) return; // just in case

            Vector translation = direction.clone().normalize().multiply(3); // 3 blocks
            spawnCircle(world, startLoc.clone().add(translation), translation, 0.5, 50);

            if(ring3Timer.containsKey(instanceUUID)) {
                ring3Timer.put(instanceUUID, ring3Timer.get(instanceUUID)+1);
            } else {
                ring3Timer.put(instanceUUID, 0);
            }
            if(ring3Timer.get(instanceUUID) > 11) {
                ring3Timer.remove(instanceUUID);
                task.cancel();
            }
        }, 4, 1);


        Laser laser = new Laser.GuardianLaser(startLoc, endLoc, -1, -1);
        laser.start(BoxPlugin.instance);

        Location startLocClone = startLoc.clone();
        // fire
        Bukkit.getScheduler().runTaskTimer(BoxPlugin.instance, task -> {
            if(task.isCancelled()) return; // just in case

            Vector translation = direction.clone().normalize().multiply(1);
            Location locationidk = startLocClone.clone().add(translation);

            spawnCircle(world, locationidk, translation, 0.5, 50, 0);
            translation = direction.clone().normalize().multiply(2);

            spawnCircle(world, locationidk, translation, 0.5, 50, 0);
            translation = direction.clone().normalize().multiply(3);
            spawnCircle(world, locationidk, translation, 0.5, 50, 0);

            world.spawnParticle(Particle.LAVA, locationidk, 10, 0.3, 0.3, 0.3);

            startLocClone.add(direction.clone().normalize().multiply(3));
            if(finalRingTimer.containsKey(instanceUUID)) {
                finalRingTimer.put(instanceUUID, finalRingTimer.get(instanceUUID)+1);
            } else {
                finalRingTimer.put(instanceUUID, 0);
            }
            if(finalRingTimer.get(instanceUUID) < 8) {
                Vector direc2 = direction.clone().normalize().multiply(0.1);
                Vector direc = direc2.clone();
                if(laser.isStarted()) {
                    laser.stop();
                }
            }
            if(finalRingTimer.get(instanceUUID) > 16) {
                finalRingTimer.remove(instanceUUID);
                task.cancel();
            }
        }, 13, 1);
        Bukkit.getScheduler().runTaskLater(BoxPlugin.instance, () -> {
            world.playSound(startLoc, Sound.BLOCK_CONDUIT_DEACTIVATE, 0.5f, 2f);
            world.playSound(startLoc, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.4f, 1.7f);
            world.playSound(startLoc, Sound.ENTITY_WARDEN_ATTACK_IMPACT, 0.4f, 0.5f);
            world.playSound(startLoc, Sound.ENTITY_WITHER_DEATH, 0.2f, 2f);
            world.playSound(startLoc, Sound.ENTITY_WARDEN_SONIC_BOOM, 0.35f, 1.6f);
            world.playSound(startLoc, Sound.ITEM_TRIDENT_THUNDER, 0.5f, 0.85f);
            world.playSound(endLoc, Sound.BLOCK_CONDUIT_DEACTIVATE, 0.5f, 2f);
            world.playSound(endLoc, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.4f, 1.7f);
            world.playSound(endLoc, Sound.ENTITY_WARDEN_ATTACK_IMPACT, 0.4f, 0.5f);
            world.playSound(endLoc, Sound.ENTITY_WITHER_DEATH, 0.2f, 2f);
            world.playSound(endLoc, Sound.ENTITY_WARDEN_SONIC_BOOM, 0.35f, 1.6f);
            world.playSound(endLoc, Sound.ITEM_TRIDENT_THUNDER, 0.5f, 0.85f);
            Location middle2 = new Location(startLoc.getWorld(), (startLoc.getX()+endLoc.getX())/2, (startLoc.getY()+endLoc.getY())/2, (startLoc.getZ()+endLoc.getZ())/2);
            world.playSound(middle2, Sound.BLOCK_CONDUIT_DEACTIVATE, 0.5f, 2f);
            world.playSound(middle2, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.4f, 1.7f);
            world.playSound(middle2, Sound.ENTITY_WARDEN_ATTACK_IMPACT, 0.4f, 0.5f);
            world.playSound(middle2, Sound.ENTITY_WITHER_DEATH, 0.2f, 2f);
            world.playSound(middle2, Sound.ENTITY_WARDEN_SONIC_BOOM, 0.35f, 1.6f);
            world.playSound(middle2, Sound.ITEM_TRIDENT_THUNDER, 0.5f, 0.85f);
            if(laser.isStarted()) {
                laser.stop();
            }
        }, 15);

    }

    public void startExtraSrikes(Player p, int itteration){
        if(itteration > 3){//up to 4 strikes
            return;
        }
        World world = p.getWorld();
        Location loc = p.getLocation().clone().add(0, 40, 0);

        double xOffset =Util.getRandDouble(6.0) - 3.0; //can range from -2 to 2
        double zOffset = Util.getRandDouble(6.0) - 3.0; //can range from -2 to 2
        loc.add(xOffset, 0, zOffset);
        //only spawn coins in event areas
        RegionManager regionManager = WorldGuard.getInstance().getPlatform().getRegionContainer().get(BukkitAdapter.adapt(world));
        if (regionManager == null) {
            return;
        }
        ApplicableRegionSet regions = regionManager.getApplicableRegions(BukkitAdapter.asBlockVector(loc));
        StateFlag.State flag = regions.queryValue(WorldGuardPlugin.inst().wrapPlayer(p), BoxPlugin.EVENT_AREA);
        if(flag != StateFlag.State.ALLOW) {
            startExtraSrikes(p, itteration + 1);
            return;
        }

        Bukkit.getScheduler().runTaskLater(BoxPlugin.instance, task -> {// spawn 5 coins around the player per second
            try {
                shoot(loc);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
            startExtraSrikes(p,itteration+1);
        },  7);
    }

    private void shoot(Location startLoc) throws ReflectiveOperationException {
        UUID instanceUUID = UUID.randomUUID();

        Vector downDirection = new Vector(0,-1,0);

        spawnEffects(startLoc, instanceUUID, downDirection);

        Bukkit.getScheduler().runTaskLater(BoxPlugin.instance, () -> {
            List<Entity> nearbyEntities = new ArrayList<>(startLoc.getWorld().getNearbyEntities(startLoc, 50, 50, 50));

            List<Damageable> damageables = raycastEntitiesAccurate(startLoc, nearbyEntities);

            for(Damageable d : damageables) {
                if(d instanceof ArmorStand) continue;
                if(d instanceof ItemFrame) continue;
                if(d instanceof LivingEntity) {
                    ((LivingEntity) d).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 30, 2, true, false));
                }
                d.damage(100);
            }
        }, 15);
    }

    private List<Damageable> raycastEntitiesAccurate(Location location, List<Entity> nearbyEntities) {
        RayTrace trace = new RayTrace(location.toVector(), new Vector(0, -1, 0));
        return trace.intersectsWithEntities(nearbyEntities, 50, 0.5, 0.75).stream().filter(entity -> entity instanceof Damageable).map(entity -> (Damageable) entity).collect(Collectors.toList());
    }

    private void spawnCircle(World world, Location circleLocation, Vector direction, double radius, int points, double speed) {
        double interval = 2*Math.PI/points;
        for(int i = 0; i < points; i++) {
            double t = i*interval;
            double x = radius * Math.cos(t);
            double y = radius * Math.sin(t);
            double z = 0;
            Vector v = new Vector(x,y,z);
            v = RenderUtil.rotateFunction(v, new Location(world, 0,0,0).setDirection(direction));
            world.spawnParticle(Particle.ELECTRIC_SPARK, new Location(world, circleLocation.getX() + v.getX(), circleLocation.getY() + v.getY(), circleLocation.getZ() + v.getZ()), 1, 0, 0, 0, speed);
        }
    }

    private void spawnCircle(World world, Location circleLocation, Vector direction, double radius, int points) {
        double interval = 2*Math.PI/points;
        for(int i = 0; i < points; i++) {
            double t = i*interval;
            double x = radius * Math.cos(t);
            double y = radius * Math.sin(t);
            double z = 0;
            Vector v = new Vector(x,y,z);
            v = RenderUtil.rotateFunction(v, new Location(world, 0,0,0).setDirection(direction));
            world.spawnParticle(Particle.ELECTRIC_SPARK, new Location(world, circleLocation.getX() + v.getX(), circleLocation.getY() + v.getY(), circleLocation.getZ() + v.getZ()), 1, 0, 0, 0);
        }
    }
}
