package me.twostinkysocks.boxplugin.util;

import me.twostinkysocks.boxplugin.BoxPlugin;
import net.md_5.bungee.api.ChatColor;
import net.minecraft.world.entity.LivingEntity;
import org.bukkit.*;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.profile.PlayerProfile;
import org.bukkit.profile.PlayerTextures;
import org.bukkit.util.Vector;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Util {

    public static boolean isRuby(ItemStack item) {
        if(item != null && item.getType() == Material.PLAYER_HEAD && item.hasItemMeta() && item.getItemMeta().hasDisplayName() && item.getItemMeta().hasLore()) {
            return ChatColor.stripColor(item.getItemMeta().getDisplayName()).contains("Ruby");
        } else {
            return false;
        }
    }

    public static boolean isCoin(ItemStack item) {
        if(item != null && item.getType() == Material.SUNFLOWER && item.hasItemMeta() && item.getItemMeta().hasDisplayName() && item.getItemMeta().hasEnchants() && item.getItemMeta().hasLore()) {
            return item.getItemMeta().getDisplayName().contains("Xanatos Coin");
        } else {
            return false;
        }
    }

    public static boolean isGigaCoin(ItemStack item) {
        if(item != null && item.getType() == Material.GOLD_BLOCK && item.hasItemMeta() && item.getItemMeta().hasDisplayName() && item.getItemMeta().hasEnchants() && item.getItemMeta().hasLore()) {
           return item.getItemMeta().getDisplayName().contains("Giga Coin");
        } else {
            return false;
        }
    }

    public static boolean isTeraCube(ItemStack item) {
        if(item != null && item.getType() == Material.DIAMOND_BLOCK && item.hasItemMeta() && item.getItemMeta().hasDisplayName() && item.getItemMeta().hasEnchants() && item.getItemMeta().hasLore()) {
            return ChatColor.stripColor(item.getItemMeta().getDisplayName()).contains("TeraCube");
        } else {
            return false;
        }
    }

    public static boolean isHexidium(ItemStack item) {
        if(item != null && item.getType() == Material.EMERALD_BLOCK && item.hasItemMeta() && item.getItemMeta().hasDisplayName() && item.getItemMeta().hasEnchants() && item.getItemMeta().hasLore()) {
            return ChatColor.stripColor(item.getItemMeta().getDisplayName()).contains("HEXIDIUM");
        } else {
            return false;
        }
    }

    public static boolean isCurrency(ItemStack item) {
        return isCoin(item) || isGigaCoin(item) || isTeraCube(item) || isHexidium(item);
    }

    public static boolean isGhastlyHerb(ItemStack item) {
        if(item != null && item.getType() == Material.WITHER_ROSE && item.hasItemMeta() && item.getItemMeta().hasDisplayName() && item.getItemMeta().hasEnchants() && item.getItemMeta().hasLore()) {
            return ChatColor.stripColor(item.getItemMeta().getDisplayName()).contains("Ghastly Herb");
        } else {
            return false;
        }
    }

    public static boolean isSoulbound(ItemStack item) {
        return isPerkItem(item) || (item != null && item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer().has(new NamespacedKey(BoxPlugin.instance, "SOULBOUND"), PersistentDataType.INTEGER));
    }

    public static boolean isPerkItem(ItemStack item) {
        return item != null && item.getItemMeta() != null && item.getItemMeta().getPersistentDataContainer().has(new NamespacedKey(BoxPlugin.instance, "perk_item"), PersistentDataType.INTEGER) && item.getItemMeta().getPersistentDataContainer().get(new NamespacedKey(BoxPlugin.instance, "perk_item"), PersistentDataType.INTEGER) == 1;
    }

    public static ItemStack coin(int amount) {
        ItemStack item = new ItemStack(Material.SUNFLOWER);
        ItemMeta meta = item.getItemMeta();
        meta.addEnchant(Enchantment.MENDING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.setLore(List.of("spend with the traders in spawn"));
        meta.setDisplayName("§6Xanatos Coin");
        item.setItemMeta(meta);
        item.setAmount(amount);
        return item;
    }

    public static ItemStack ruby(int ammount){
        ItemStack rubyItem = Util.getSkull("http://textures.minecraft.net/texture/2530191500c2453624dd937ec125d44f0942cc2b664073e2a366b3fa67a0c897");
        ItemMeta rubyItemMeta = rubyItem.getItemMeta();
        rubyItemMeta.setDisplayName("§x§F§B§0§0§0§0§lR§x§F§C§1§B§1§B§lu§x§F§C§3§7§3§7§lb§x§F§D§5§2§5§2§ly");
        rubyItemMeta.setLore(List.of(
                "§cRare Gemstone that can enhance items."
        ));
        rubyItem.setItemMeta(rubyItemMeta);
        rubyItem.setAmount(ammount);
        return rubyItem;
    }

    public static ItemStack soulOfPlayer(String name){
        ItemStack soulItem = Util.getSkull("http://textures.minecraft.net/texture/9d3d250e25bbca3a62be5b3ef02cfcab6dcdc424884c9a7d5cc95c9d0");
        ItemMeta soulItemMeta = soulItem.getItemMeta();
        soulItemMeta.setDisplayName("§x§8§3§4§3§F§F§l" + name + "'s Soul");
        soulItemMeta.setLore(List.of(
                "§bOne without a soul is cursed for enternity!",
                "§bReturn this soul to §dAurora §bto lift a curse,",
                "§bor claim its value."
        ));
        soulItemMeta.getPersistentDataContainer().set(new NamespacedKey(BoxPlugin.instance, "noplace"), PersistentDataType.INTEGER, 1);
        soulItem.setItemMeta(soulItemMeta);
        return soulItem;
    }

    public static ItemStack goldenBerry(){
        ItemStack berryItem = Util.getSkull("http://textures.minecraft.net/texture/6335c39bd6b5492942ceed6cb9c890f2b386f6e42cc430e387e571ee3d675cbe");
        ItemMeta berryItemItemMeta = berryItem.getItemMeta();
        berryItemItemMeta.setDisplayName("§x§F§D§D§8§7§5Golden Berry");
        berryItemItemMeta.setLore(List.of(
                "§bRight click to instant consume and heal for 16hp,",
                "§bregeneration II for 5 seconds and absorption 3",
                "§bfor 4 seconds."
        ));
        berryItemItemMeta.getPersistentDataContainer().set(new NamespacedKey(BoxPlugin.instance, "noplace"), PersistentDataType.INTEGER, 1);
        berryItem.setItemMeta(berryItemItemMeta);
        return berryItem;
    }

    public static ItemStack diamondBerry(){
        ItemStack berryItem = Util.getSkull("http://textures.minecraft.net/texture/ae12f6df893cc7ed1151267f1ac3f805b9a9e2dccb060cff7051d9ceba4d2c9f");
        ItemMeta berryItemItemMeta = berryItem.getItemMeta();
        berryItemItemMeta.setDisplayName("§x§7§5§E§C§F§DDiamond Berry");
        berryItemItemMeta.setLore(List.of(
                "§bRight click to instant consume and heal for 32hp,",
                "§bregeneration III for 6 seconds, absorption 5",
                "§bfor 5 seconds and resistance 1 for 10 seconds."
        ));
        berryItemItemMeta.getPersistentDataContainer().set(new NamespacedKey(BoxPlugin.instance, "noplace"), PersistentDataType.INTEGER, 1);
        berryItem.setItemMeta(berryItemItemMeta);
        return berryItem;
    }

    public static ItemStack soulItem(){
        ItemStack soulItem = Util.getSkull("http://textures.minecraft.net/texture/9d3d250e25bbca3a62be5b3ef02cfcab6dcdc424884c9a7d5cc95c9d0");
        return soulItem;
    }

    public static ItemStack gigaCoin(int amount) {
        ItemStack item = new ItemStack(Material.GOLD_BLOCK);
        ItemMeta meta = item.getItemMeta();
        meta.addEnchant(Enchantment.MENDING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.setLore(List.of("64x Xanatos Coins"));
        meta.setDisplayName("§6§lGiga Coin");
        item.setItemMeta(meta);
        item.setAmount(amount);
        return item;
    }

    public static ItemStack teraCube(int amount) {
        ItemStack item = new ItemStack(Material.DIAMOND_BLOCK);
        ItemMeta meta = item.getItemMeta();
        meta.addEnchant(Enchantment.MENDING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.setLore(List.of("§6§l64x Giga Coin", "§64096x Xanatos Coin"));
        meta.setDisplayName("§x§1§F§7§0§F§B§lT§x§1§D§8§3§F§B§le§x§1§C§9§6§F§C§lr§x§1§A§A§9§F§C§la§x§1§8§B§D§F§C§lC§x§1§6§D§0§F§C§lu§x§1§5§E§3§F§D§lb§x§1§3§F§6§F§D§le");
        item.setItemMeta(meta);
        item.setAmount(amount);
        return item;
    }

    public static ItemStack hexidium(int amount) {
        ItemStack item = new ItemStack(Material.EMERALD_BLOCK);
        ItemMeta meta = item.getItemMeta();
        meta.addEnchant(Enchantment.MENDING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.setLore(List.of("§1§l64x §x§0§0§5§E§F§D§lT§x§0§0§7§1§F§D§le§x§0§0§8§5§F§D§lr§x§0§0§9§8§F§D§la§x§0§0§A§C§F§D§lC§x§0§0§B§F§F§D§lu§x§0§0§D§3§F§D§lb§x§0§0§E§6§F§D§le", "§6262,144 Xanatos Coin"));
        meta.setDisplayName("§x§2§7§F§D§2§9§lH§x§2§1§F§D§3§5§lE§x§1§C§F§D§4§1§lX§x§1§6§F§D§4§D§lI§x§1§1§F§D§5§8§lD§x§0§B§F§D§6§4§lI§x§0§6§F§D§7§0§lU§x§0§0§F§D§7§C§lM");
        item.setItemMeta(meta);
        item.setAmount(amount);
        return item;
    }

    public static ItemStack[] itemArray(int amount, Function<Integer, ItemStack> itemstack) {
        int stacks = amount/64;
        int remaining = amount%64;
        ItemStack[] coinStacks = new ItemStack[stacks+1];
        for(int i = 0; i < stacks; i++) {
            coinStacks[i] = itemstack.apply(64);
        }
        coinStacks[coinStacks.length-1] = itemstack.apply(remaining);
        return coinStacks;
    }

    /**
     * Returns an array of combined currency stacks to produce as few items as possible worth the amount
     * @param amount amount of coins
     */
    public static ItemStack[] reducedCurrencyArray(int amount) {
        int hexidium = amount / 262144;
        amount = amount % 262144;
        int tera = amount / 4096;
        amount = amount % 4096;
        int giga = amount / 64;
        amount = amount % 64;
        int coin = amount;
        ItemStack[] h = itemArray(hexidium, Util::hexidium);
        ItemStack[] t = itemArray(tera, Util::teraCube);
        ItemStack[] g = itemArray(giga, Util::gigaCoin);
        ItemStack[] c = itemArray(coin, Util::coin);
        return arrayConcat(h, t, g, c);
    }

    public static <T> T[] arrayConcat(T[] first, T[]... rest) {
        int totalLength = first.length;
        for (T[] array : rest) {
            totalLength += array.length;
        }
        T[] result = Arrays.copyOf(first, totalLength);
        int offset = first.length;
        for (T[] array : rest) {
            System.arraycopy(array, 0, result, offset, array.length);
            offset += array.length;
        }
        return result;
    }

    public static void spawnTallCircle(World w, Location circleLocation, Vector direction, double radius, int points, Particle.DustOptions dustOptions) {
        double interval = 2*Math.PI/points;
        for(int i = 0; i < points; i++) {
            double t = i*interval;
            double x = radius * Math.cos(t);
            double y = radius * Math.sin(t);
            double z = 0;
            Vector v = new Vector(x,y,z);
            v = RenderUtil.rotateFunction(v, new Location(w, 0,0,0).setDirection(direction));
            w.spawnParticle(Particle.SCULK_SOUL, new Location(w, circleLocation.getX() + v.getX(), circleLocation.getY() + v.getY(), circleLocation.getZ() + v.getZ()), 4, 0.5, 0.8, 0.5, 0);
        }


        //
//        // this works
//        int points = 50;
//        double radius = 0.5;
//        double interval = 2*Math.PI/points;
//        Location circleLocation = startLoc.clone();
//        for(int i = 0; i < points; i++) {
//            double t = i*interval;
//            double x = radius * Math.cos(t);
//            double y = radius * Math.sin(t);
//            double z = 0;
//            Vector v = new Vector(x,y,z);
//            v = RenderUtil.rotateFunction(v, new Location(p.getWorld(), 0,0,0).setDirection(direction));
//            p.getWorld().spawnParticle(Particle.DRIP_LAVA, new Location(p.getWorld(), circleLocation.getX() + v.getX(), circleLocation.getY() + v.getY(), circleLocation.getZ() + v.getZ()), 0, 0, 0, 0);
//        }
        //
    }

    public static void spawnCircle(World w, Location circleLocation, Vector direction, double radius, int points) {
        double interval = 2*Math.PI/points;
        for(int i = 0; i < points; i++) {
            double t = i*interval;
            double x = radius * Math.cos(t);
            double y = radius * Math.sin(t);
            double z = 0;
            Vector v = new Vector(x,y,z);
            v = RenderUtil.rotateFunction(v, new Location(w, 0,0,0).setDirection(direction));
            w.spawnParticle(Particle.END_ROD, new Location(w, circleLocation.getX() + v.getX(), circleLocation.getY() + v.getY(), circleLocation.getZ() + v.getZ()), 1, 0, 0.1, 0, 0);
        }
    }

    public static String colorize(String string) {
        Pattern pattern = Pattern.compile("#[a-fA-F0-9]{6}");
        for (Matcher matcher = pattern.matcher(string); matcher.find(); matcher = pattern.matcher(string)) {
            String color = string.substring(matcher.start(), matcher.end());
            try {
                string = string.replace(color, ChatColor.of(color) + ""); // You're missing this replacing
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        string = ChatColor.translateAlternateColorCodes('&', string); // Translates any & codes too
        return string;
    }

    public static void debug(Player p, String message) {
        if(BoxPlugin.instance.getDebugEnabled().containsKey(p.getUniqueId()) && BoxPlugin.instance.getDebugEnabled().get(p.getUniqueId())) {
            p.sendMessage(ChatColor.GRAY + "[DEBUG] " + message);
        }
    }

    public static <T> T randomFromList(List<T> list) {
        if(list.size() == 0) return null;
        return list.get(ThreadLocalRandom.current().nextInt(list.size()) % list.size());
    }

    public static boolean isInteger(String s) {
        int i;
        try {
            i = Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isDouble(String s) {
        double i;
        try {
            i = Double.parseDouble(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static int getCurrencyAmount(ItemStack item) {
        int total = 0;
        if(isHexidium(item)) total += item.getAmount() * 262144;
        else if(isTeraCube(item)) total += item.getAmount() * 4096;
        else if(isGigaCoin(item)) total += item.getAmount() * 64;
        else if(isCoin(item)) total += item.getAmount();
        return total;
    }

    /**
     * check if a player has a certian amount of currency in inventory
     * @param amount amount of coins
     * @return if player has enough
     */
    public static boolean hasCurrency(Player p, int amount) {
        int total = 0;
        for(ItemStack item : p.getInventory().getContents()) {
            total += getCurrencyAmount(item);
        }
        return total >= amount;
    }

    /**
     * deduct a certain amount of currency from inventory
     * Will attempt to automatically convert currency if it's uneven
     * @param amount amount of coins
     * @return if it was successful
     */
    public static boolean deductCurrency(Player p, int amount) {
        if(!hasCurrency(p, amount)) return false;
        for(int i = 0; i < p.getInventory().getContents().length; i++) {
            if(isCurrency(p.getInventory().getContents()[i])) {
                int value = getCurrencyAmount(p.getInventory().getItem(i));
                if(value <= amount) {
                    p.getInventory().setItem(i, null);
                    amount -= value;
                } else {
                    ItemStack[] newItems = reducedCurrencyArray(value-amount);
                    p.getInventory().setItem(i, null);
                    p.getInventory().addItem(newItems);
                    break;
                }
            }
        }
        return true;
    }

    public static void hitThroughShield(Entity source, HumanEntity target, double damage, int cooldownticks) {
        if(target.isBlocking()) {
            target.setCooldown(Material.SHIELD, cooldownticks);
            LivingEntity nms = ((CraftHumanEntity) target).getHandle();
            // EntityLiving#clearActiveItem()  -  actually disables it
            nms.stopUsingItem();
        }
        target.damage(damage, source);
    }

    /**
     *
     * @param e The event
     * @param dropChancePerSlot drop chance per slot (0.5 is 50% chance to drop that item)
     */
    public static void dropPercent(PlayerDeathEvent e, double dropChancePerSlot) throws SQLException, IOException, ClassNotFoundException {
        Player target = e.getEntity();
        Player cause = e.getEntity().getKiller();
        //int outof = (int)(Math.round(1/dropChancePerSlot));
        Util.debug(target, "Losing " + (int)(dropChancePerSlot*100) + "% of items");
        e.setKeepInventory(true);
        e.getDrops().clear();
        for(int i = 0; i < e.getEntity().getInventory().getSize(); i++) {
            //int rand = (int)(Math.random() * (outof) + 1);
            if(Math.random() < dropChancePerSlot) {
                if(e.getEntity().getInventory().getItem(i) != null) {
                    ItemStack item = e.getEntity().getInventory().getItem(i);
                    if(BoxPlugin.instance.getItemLivesManager().hasLives(item)) {
                        BoxPlugin.instance.getItemLivesManager().decrementLives(item);
                        Util.debug(target, "Lost a life on " + item.getType());
                        continue;
                    }
                    if(cause != null && BoxPlugin.instance.getItemPopperManager().isPopable(item)){
                        Util.debug(target, "Downgraded " + e.getEntity().getInventory().getItem(i).getType());
                        try {
                            List<ItemStack> itemsToDrop = BoxPlugin.instance.getItemPopperManager().getItemsToDrop(item);
                            for(ItemStack stack : itemsToDrop) {
                                e.getDrops().add(stack);//adds the drops for the popped item
                            }
                        } catch (SQLException | ClassNotFoundException | IOException exception) {
                            throw new RuntimeException(exception);
                        }

                        ItemStack downGradedItem = BoxPlugin.instance.getItemPopperManager().getDowngradedItem(item);
                        e.getEntity().getInventory().setItem(i, downGradedItem);//downgrades the item
                    } else {
                        Util.debug(target, "Lost " + e.getEntity().getInventory().getItem(i).getType());
                        e.getDrops().add(item);//needs to become a list of popped drops if applicable and cause is not null
                        e.getEntity().getInventory().setItem(i, null);//needs to become the predecessor item if applicable and cause is not null
                    }
                }
            }
        }
//        try {
//            ArrayList<ItemStack> armor = new ArrayList<>(List.of(e.getEntity().getInventory().getArmorContents()));
//            for(int i = 0; i < e.getEntity().getInventory().getArmorContents().length; i++) {
//                //int rand = (int)(Math.random() * (outof) + 1);
//                if(Math.random() < dropChancePerSlot) {
//                    if(e.getEntity().getInventory().getArmorContents()[i] != null) {
//                        ItemStack item = e.getEntity().getInventory().getArmorContents()[i];
//                        if(cause != null && BoxPlugin.instance.getItemPopperManager().isPopable(item)){
//                            Util.debug(target, "Downgraded " + e.getEntity().getInventory().getItem(i).getType());
//                            try {
//                                List<ItemStack> itemsToDrop = BoxPlugin.instance.getItemPopperManager().getItemsToDrop(item);
//                                for(ItemStack stack : itemsToDrop) {
//                                    e.getDrops().add(stack);//adds the drops for the popped item
//                                }
//                            } catch (SQLException | ClassNotFoundException | IOException exception) {
//                                throw new RuntimeException(exception);
//                            }
//
//                            ItemStack downGradedItem = BoxPlugin.instance.getItemPopperManager().getDowngradedItem(item);
//                            armor.set(i, downGradedItem);//downgrades the item
//                        } else {
//                            Util.debug(target, "Lost " + e.getEntity().getInventory().getArmorContents()[i].getType());
//                            e.getDrops().add(e.getEntity().getInventory().getArmorContents()[i]);//needs to become a list of popped drops if applicable and cause is not null
//                            armor.set(i, null);//needs to become the predecessor item if applicable and cause is not null
//                        }
//                    }
//                }
//            }
//            e.getEntity().getInventory().setArmorContents(armor.toArray(new ItemStack[4]));
//        } catch (NullPointerException ex) {
//            // don't care if armor is null
//        }
    }
    public static ItemStack getSkull(String url) {//new method for 1.21+
        ItemStack skull = new ItemStack(Material.PLAYER_HEAD, 1);
        if (url == null || url.isEmpty())
            return skull;

        SkullMeta skullMeta = (SkullMeta) skull.getItemMeta();

        PlayerProfile profile = Bukkit.createPlayerProfile(UUID.randomUUID());
        PlayerTextures profileTextures = profile.getTextures();
        try {
            profileTextures.setSkin(new URL(url));
            skullMeta.setOwnerProfile(profile);
            skull.setItemMeta(skullMeta);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return skull;
    }

//    public static ItemStack getSkull(String url) {//old method
//        ItemStack skull = new ItemStack(Material.PLAYER_HEAD, 1);
//        if (url == null || url.isEmpty())
//            return skull;
//
//        SkullMeta skullMeta = (SkullMeta) skull.getItemMeta();
//
//        GameProfile profile = Bukkit.createPlayerProfile(UUID.randomUUID());//this needs to be fixed if re added
//        byte[] encodedData = Base64.encodeBase64(String.format("{textures:{SKIN:{url:\"%s\"}}}", url).getBytes());
//        profile.getProperties().put("textures", new Property("textures", new String(encodedData)));
//        Field profileField = null;
//        try {
//            profileField = skullMeta.getClass().getDeclaredField("profile");
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        profileField.setAccessible(true);
//        try {
//            profileField.set(skullMeta, profile);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        skull.setItemMeta(skullMeta);
//        return skull;
//    }

    public static Set<Location> sphere(Location location, int radius, boolean hollow){
        Set<Location> blocks = new HashSet<Location>();
        World world = location.getWorld();
        int X = location.getBlockX();
        int Y = location.getBlockY();
        int Z = location.getBlockZ();
        int radiusSquared = radius * radius;

        if(hollow){
            for (int x = X - radius; x <= X + radius; x++) {
                for (int y = Y - radius; y <= Y + radius; y++) {
                    for (int z = Z - radius; z <= Z + radius; z++) {
                        if ((X - x) * (X - x) + (Y - y) * (Y - y) + (Z - z) * (Z - z) <= radiusSquared) {
                            Location block = new Location(world, x, y, z);
                            blocks.add(block);
                        }
                    }
                }
            }
            return makeHollow(blocks, true);
        } else {
            for (int x = X - radius; x <= X + radius; x++) {
                for (int y = Y - radius; y <= Y + radius; y++) {
                    for (int z = Z - radius; z <= Z + radius; z++) {
                        if ((X - x) * (X - x) + (Y - y) * (Y - y) + (Z - z) * (Z - z) <= radiusSquared) {
                            Location block = new Location(world, x, y, z);
                            blocks.add(block);
                        }
                    }
                }
            }
            return blocks;
        }
    }
    private static Set<Location> makeHollow(Set<Location> blocks, boolean sphere){
        Set<Location> edge = new HashSet<Location>();
        if(!sphere){
            for(Location l : blocks){
                World w = l.getWorld();
                int X = l.getBlockX();
                int Y = l.getBlockY();
                int Z = l.getBlockZ();
                Location front = new Location(w, X + 1, Y, Z);
                Location back = new Location(w, X - 1, Y, Z);
                Location left = new Location(w, X, Y, Z + 1);
                Location right = new Location(w, X, Y, Z - 1);
                if(!(blocks.contains(front) && blocks.contains(back) && blocks.contains(left) && blocks.contains(right))){
                    edge.add(l);
                }
            }
            return edge;
        } else {
            for(Location l : blocks){
                World w = l.getWorld();
                int X = l.getBlockX();
                int Y = l.getBlockY();
                int Z = l.getBlockZ();
                Location front = new Location(w, X + 1, Y, Z);
                Location back = new Location(w, X - 1, Y, Z);
                Location left = new Location(w, X, Y, Z + 1);
                Location right = new Location(w, X, Y, Z - 1);
                Location top = new Location(w, X, Y + 1, Z);
                Location bottom = new Location(w, X, Y - 1, Z);
                if(!(blocks.contains(front) && blocks.contains(back) && blocks.contains(left) && blocks.contains(right) && blocks.contains(top) && blocks.contains(bottom))){
                    edge.add(l);
                }
            }
            return edge;
        }
    }

    public static double lengthSq(double x, double y, double z){
        return ((x * x) + (y * y) + (z * z));
    }
    public static Set<Location> makeSphere(Location pos, double radiusX, double radiusY, double radiusZ, boolean filled){
        HashSet<Location> locations = new HashSet<>();
        radiusX += 0.5;
        radiusY += 0.5;
        radiusZ += 0.5;

        final double invRadiusX = 1 / radiusX;
        final double invRadiusY = 1 / radiusY;
        final double invRadiusZ = 1 / radiusZ;

        final int ceilRadiusX = (int) Math.ceil(radiusX);
        final int ceilRadiusY = (int) Math.ceil(radiusY);
        final int ceilRadiusZ = (int) Math.ceil(radiusZ);

        double nextXn = 0;
        forX: for (int x = 0; x <= ceilRadiusX; ++x) {
            final double xn = nextXn;
            nextXn = (x + 1) * invRadiusX;
            double nextYn = 0;
            forY: for (int y = 0; y <= ceilRadiusY; ++y) {
                final double yn = nextYn;
                nextYn = (y + 1) * invRadiusY;
                double nextZn = 0;
                forZ: for (int z = 0; z <= ceilRadiusZ; ++z) {
                    final double zn = nextZn;
                    nextZn = (z + 1) * invRadiusZ;

                    double distanceSq = lengthSq(xn, yn, zn);
                    if (distanceSq > 1) {
                        if (z == 0) {
                            if (y == 0) {
                                break forX;
                            }
                            break forY;
                        }
                        break forZ;
                    }

                    if (!filled) {
                        if (lengthSq(nextXn, yn, zn) <= 1 && lengthSq(xn, nextYn, zn) <= 1 && lengthSq(xn, yn, nextZn) <= 1) {
                            continue;
                        }
                    }
                    locations.add(new Location(pos.getWorld(), pos.getBlockX() + x, pos.getBlockY() + y, pos.getBlockZ() + z));
                    locations.add(new Location(pos.getWorld(), pos.getBlockX() - x, pos.getBlockY() + y, pos.getBlockZ() + z));
                    locations.add(new Location(pos.getWorld(), pos.getBlockX() + x, pos.getBlockY() - y, pos.getBlockZ() + z));
                    locations.add(new Location(pos.getWorld(), pos.getBlockX() - x, pos.getBlockY() - y, pos.getBlockZ() + z));
                    locations.add(new Location(pos.getWorld(), pos.getBlockX() + x, pos.getBlockY() + y, pos.getBlockZ() - z));
                    locations.add(new Location(pos.getWorld(), pos.getBlockX() - x, pos.getBlockY() + y, pos.getBlockZ() - z));
                    locations.add(new Location(pos.getWorld(), pos.getBlockX() + x, pos.getBlockY() - y, pos.getBlockZ() - z));
                    locations.add(new Location(pos.getWorld(), pos.getBlockX() - x, pos.getBlockY() - y, pos.getBlockZ() - z));
                }
            }
        }

        return locations;
    }

    public static int getRand(int upperBound){
        Random luck = new Random();
        int randLuck = luck.nextInt(upperBound);
        return randLuck;
    }
    public static double getRandDouble(double upperBound){
        Random luck = new Random();
        double randLuck = luck.nextDouble(upperBound);
        return randLuck;
    }
}
