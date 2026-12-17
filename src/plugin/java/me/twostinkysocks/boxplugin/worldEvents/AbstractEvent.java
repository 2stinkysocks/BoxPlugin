package me.twostinkysocks.boxplugin.worldEvents;

import io.papermc.paper.event.player.PlayerPickItemEvent;
import me.twostinkysocks.boxplugin.BoxPlugin;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public abstract class AbstractEvent {
    public String eventName;
    public boolean active;
    public int levelReq;
    public int playerReq;
    public boolean isDangerEvent;
    public boolean isMobEvent;
    public NamespacedKey eventPDC;
    public NamespacedKey eventMobKey;
    public LinkedHashMap<UUID, Integer> playerRanks = new LinkedHashMap<>();

    public AbstractEvent() {
        this.eventName = null;
        this.active = false;
        this.levelReq = 0;
        this.playerReq = 0;
        this.isDangerEvent = false;
        this.isMobEvent = false;
        this.eventPDC =  new NamespacedKey(BoxPlugin.instance, "eventPDC");
        this.eventMobKey = new NamespacedKey(BoxPlugin.instance, "eventMob");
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

    public int getLevelReq(){
        return levelReq;
    }

    public int getPlayerReq(){
        return playerReq;
    }

    public NamespacedKey getEventPDCKey(){
        return this.eventPDC;
    }

    public NamespacedKey getEventMobKey(){
        return this.eventMobKey;
    }

    public String getEventName() {
        return eventName;
    }

    public void setActivity(boolean status) {
        BoxPlugin.instance.getAetherEventsManager().setEventActivity(status);
        this.active = status;
    }

    public int getHighestSurfaceBlock(World world, int x, int z, int minY, int maxY) {
        for (int y = maxY; y >= minY; y--) {
            Block block = world.getBlockAt(x, y, z);

            if (isSurfaceBlock(block)) {
                return y;
            }
        }

        return -100;
    }

    public boolean isSurfaceBlock(Block block) {
        return block.getType().isSolid()
                && block.getRelative(BlockFace.UP).getType().isAir()
                && block.getRelative(BlockFace.UP, 2).getType().isAir()
                && block.getRelative(BlockFace.UP, 3).getType().isAir();
    }

    public void onRespawn(PlayerRespawnEvent e) {}

    public void onDeath(PlayerDeathEvent e) {}

    public void onJoin(PlayerJoinEvent e){}
    public void onQuit(PlayerQuitEvent e){}

    public void onPickup(EntityPickupItemEvent e){}

    public void rewardPlayer(Player p){

    }

//    public void updateRankings(Player p){
//        int points = p.getPersistentDataContainer().getOrDefault(this.eventPDC, PersistentDataType.INTEGER, 0);
//
//        for(UUID uuid : playerRanks.keySet()){
//            if(uuid.equals(p.getUniqueId())){
//                continue;
//            }
//            Player storedplayer = Bukkit.getPlayer(uuid);
//            int otherPlayerPoints = storedplayer.getPersistentDataContainer().getOrDefault(this.eventPDC, PersistentDataType.INTEGER, 0);
//            int curPlayerPos = playerRanks.get(p.getUniqueId());
//            int otherPlayerPos = playerRanks.get(uuid);
//            if(points > otherPlayerPoints && otherPlayerPos <= curPlayerPos){
//                playerRanks.put(uuid, curPlayerPos + 1);
//                playerRanks.put(p.getUniqueId(), otherPlayerPos);
//                updateRankings(Bukkit.getPlayer(uuid));
//            } else if(otherPlayerPos >= curPlayerPos){
//                playerRanks.put(p.getUniqueId(), curPlayerPos + 1);
//                updateRankings(p);
//            }
//        }
//    }

    public void updateRankings(Player p) {
        if (p == null) return;

        List<Map.Entry<UUID, Integer>> rankings = new ArrayList<>(playerRanks.entrySet());

        Map<UUID, Integer> points = new HashMap<>();

        for (Map.Entry<UUID, Integer> entry : rankings) {
            Player player = Bukkit.getPlayer(entry.getKey());

            int score = player == null ? 0 : player.getPersistentDataContainer().getOrDefault(eventPDC, PersistentDataType.INTEGER, 0);

            points.put(entry.getKey(), score);
        }

        rankings.sort((a, b) -> Integer.compare(points.get(b.getKey()), points.get(a.getKey())));

        playerRanks.clear();

        for (int i = 0; i < rankings.size(); i++) {
            playerRanks.put(rankings.get(i).getKey(), i + 1);
        }
    }

    public void eventIntro(){

    }

    public abstract void eventIntro(Player p);

    public void cancelEvent(){
        this.active = false;
        Bukkit.broadcastMessage(ChatColor.RED + "An admin has canceled the current event");
    }

    public void eventLogic(){

    }

    public void eventEnd(Player p){
        p.playSound(p.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1f, 1f);
        p.sendMessage(ChatColor.RED + "The " + this.eventName + " event has concluded.");
    }
}
