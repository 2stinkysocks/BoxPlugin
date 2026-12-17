package me.twostinkysocks.boxplugin.worldEvents;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.managers.RegionManager;
import io.papermc.paper.event.player.PlayerPickItemEvent;
import me.twostinkysocks.boxplugin.BoxPlugin;
import me.twostinkysocks.boxplugin.util.RenderUtil;
import me.twostinkysocks.boxplugin.util.Util;
import org.bukkit.*;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.bukkit.util.Vector;

public class HealthPickups extends AbstractEvent{
    public HealthPickups() {
        this.eventName = "Care Package";
        this.active = false;
        this.isMobEvent = true;
        this.eventPDC = new NamespacedKey(BoxPlugin.instance, "HealthPickup");
    }

    public void hpPickupParticles(Location origin){
        Vector travelDirection = origin.clone().add(0, 1, 0).toVector().subtract(origin.toVector());
        RenderUtil.renderParticleLine(origin, travelDirection, Particle.HAPPY_VILLAGER, 0.08);
    }

    //by defualt itteration should be pased as 0
    public void spawnHPPickup(Location origin, int itteration, Player p){
        if(itteration >= 8){//too many failed attempts, player must be in a hole
            return;
        }

        double x = origin.x();
        double z = origin.z();
        double y = origin.y() + 10 - itteration;
        World world = origin.getWorld();

        double xOffset = Util.getRand(30 - (2*itteration)) - 15.0 + itteration; //can range from -15 to 15
        double zOffset = Util.getRand(30 - (2*itteration)) - 15.0 + itteration; //can range from -15 to 15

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
                spawnHPPickup(origin, itteration + 1, p);
                return;
            }

            Item itemEntity = (Item) world.spawnEntity(loc, EntityType.ITEM);
            ItemStack pickup = ItemStack.of(Material.SPLASH_POTION);
            PotionMeta meta = (PotionMeta) pickup.getItemMeta();
            meta.setBasePotionType(PotionType.HEALING);
            meta.getPersistentDataContainer().set(this.eventPDC, PersistentDataType.BOOLEAN, true);

            pickup.setItemMeta(meta);

            itemEntity.setItemStack(pickup);
            itemEntity.getPersistentDataContainer().set(this.eventMobKey, PersistentDataType.BOOLEAN, true);

            Bukkit.getScheduler().runTaskTimer(BoxPlugin.instance, task -> {
                if (!itemEntity.isValid() || itemEntity.isDead()) {
                    task.cancel();
                    return;
                }

                hpPickupParticles(itemEntity.getLocation());
            }, 5L, 20L);
        } else {
            spawnHPPickup(origin, itteration + 1, p);
        }
    }

    @Override
    public void onPickup(EntityPickupItemEvent e){
        if(e.getEntity() instanceof Player p && e.getItem().getItemStack().getPersistentDataContainer().getOrDefault(this.eventPDC, PersistentDataType.BOOLEAN, false)){
            e.getItem().remove();
            e.setCancelled(true);

            p.playSound(p, Sound.BLOCK_ENCHANTMENT_TABLE_USE, 0.5f, 2f);
            Bukkit.getScheduler().runTaskLater(BoxPlugin.instance, task -> {
                p.playSound(p, Sound.ENTITY_ITEM_PICKUP, 1f, 1f);
            }, 2L);
            p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 100, 3, true, false));
        }
    }

    @Override
    public void eventIntro(Player p) {
        p.resetTitle();
        p.sendTitle(ChatColor.GREEN + "" + ChatColor.BOLD + "" + ChatColor.UNDERLINE + "Care Packages!",
                ChatColor.LIGHT_PURPLE + "Regen pools fall around you!", 10, 40, 10);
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
            if(i[0] >= 20 || !this.active){//5 mins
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
                    for(int j = 0; j <= 2; j++){
                        spawnHPPickup(p.getLocation(), 0, p);
                    }
                }
            }

            i[0]++;
        }, 1,300);
    }
}
