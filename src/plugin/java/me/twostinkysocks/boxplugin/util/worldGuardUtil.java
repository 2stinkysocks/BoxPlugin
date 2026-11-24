package me.twostinkysocks.boxplugin.util;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.world.World;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import me.twostinkysocks.boxplugin.BoxPlugin;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class worldGuardUtil {

    //would not use on large areas
    public Set<Location> getLocationsOfAirBlocks(){
        Set<Location> airBlocksInRegions = new HashSet<>();
        org.bukkit.World world = Bukkit.getWorld("Xanatos");

        RegionManager allRegions = getRegions();
        for(String key : allRegions.getRegions().keySet()){
            ProtectedRegion curRegion = allRegions.getRegion(key);
            if(!(curRegion.getId().equals("__global__"))){
                StateFlag.State state = curRegion.getFlag(BoxPlugin.EVENT_AREA);

                if (state == StateFlag.State.ALLOW) {
                    BlockVector3 min = curRegion.getMinimumPoint();
                    BlockVector3 max = curRegion.getMaximumPoint();

                    for (int x = min.x(); x <= max.x(); x++) {
                        for (int z = min.z(); z <= max.z(); z++) {
                            for (int y = min.y(); y <= max.y(); y++) {
                                if (!curRegion.contains(x, y, z)) continue;
                                org.bukkit.block.Block block = world.getBlockAt(x, y, z);
                                if(block.isPassable()){
                                    Location loc = new Location(world, x, y, z);
                                    airBlocksInRegions.add(loc);
                                }
                            }
                        }
                    }
                }
            }

        }
        return airBlocksInRegions;
    }

    //would not use on large areas
    public Set<Location> getLocationsOfAirBlocksAboveYLimit(int yLimitLow, int yLimitHigh){
        Set<Location> airBlocksInRegions = new HashSet<>();
        org.bukkit.World world = Bukkit.getWorld("Xanatos");

        RegionManager allRegions = getRegions();
        for(String key : allRegions.getRegions().keySet()){
            ProtectedRegion curRegion = allRegions.getRegion(key);
            if(!(curRegion.getId().equals("__global__"))){
                StateFlag.State state = curRegion.getFlag(BoxPlugin.EVENT_AREA);

                if (state == StateFlag.State.ALLOW) {
                    BlockVector3 min = curRegion.getMinimumPoint();
                    BlockVector3 max = curRegion.getMaximumPoint();

                    for (int x = min.x(); x <= max.x(); x++) {
                        for (int z = min.z(); z <= max.z(); z++) {
                            for (int y = yLimitLow; y <= yLimitHigh; y++) {
                                if (!curRegion.contains(x, y, z)) continue;
                                org.bukkit.block.Block block = world.getBlockAt(x, y, z);
                                if(block.isPassable()){
                                    Location loc = new Location(world, x, y, z);
                                    airBlocksInRegions.add(loc);
                                }
                            }
                        }
                    }
                }
            }

        }
        return airBlocksInRegions;
    }

    public RegionManager getRegions(){
        World currWorld = BukkitAdapter.adapt(Bukkit.getWorld("Xanatos"));
        RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        RegionManager regions = container.get(currWorld);
        return regions;
    }



//    RegionManager allRegions = getRegions(player);
//                if(args.length < 2){
//        sender.sendMessage(ChatColor.RED + "Invalid use, use /wgv, [all] or [region name], [true/false] for display, [true/false] for espMode");
//        return true;
//    }
//
//                if(args[0].equals("all")){
//
//        ArrayList<VisualBox> boxArray = new ArrayList<VisualBox>();
//
//        for(String key : allRegions.getRegions().keySet()){
//            ProtectedRegion neededRegion = allRegions.getRegion(key);
//            if(!(neededRegion.getId().equals("__global__"))){
//                if(args[1].equals("true") && !(args.length <= 3)){
//                    boxArray.add(createBox(neededRegion, player, args[1], args[2]));
//                }
//                else {
//                    boxArray.add(createDisabledBox(neededRegion, player, args[1]));
//                }
//            }
//        }

}
