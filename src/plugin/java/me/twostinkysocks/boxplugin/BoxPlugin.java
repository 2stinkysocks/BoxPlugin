package me.twostinkysocks.boxplugin;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.flags.Flag;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.flags.registry.FlagConflictException;
import com.sk89q.worldguard.protection.flags.registry.FlagRegistry;
import io.lumine.mythic.bukkit.events.MythicMechanicLoadEvent;
import io.lumine.mythic.bukkit.utils.events.extra.ArmorEquipEventListener;
import me.twostinkysocks.boxplugin.ItemModification.ItemPopper;
import me.twostinkysocks.boxplugin.ItemModification.RegisteredItem;
import me.twostinkysocks.boxplugin.MythicMobsExpansion.EvokerCastMechanic;
import me.twostinkysocks.boxplugin.MythicMobsExpansion.PolyMoprhMechanic;
import me.twostinkysocks.boxplugin.MythicMobsExpansion.PolyMorphManager;
import me.twostinkysocks.boxplugin.compressor.Compressor;
import me.twostinkysocks.boxplugin.customEnchants.CustomEnchantsMain;
import me.twostinkysocks.boxplugin.customEnchants.Enchants.*;
import me.twostinkysocks.boxplugin.customitems.CustomItemsMain;
import me.twostinkysocks.boxplugin.customitems.items.impl.HealSpear;
import me.twostinkysocks.boxplugin.customitems.items.impl.TalismanOfEnergy;
import me.twostinkysocks.boxplugin.event.Listeners;
import me.twostinkysocks.boxplugin.event.PacketListeners;
import me.twostinkysocks.boxplugin.event.PlayerBoxXpUpdateEvent;
import me.twostinkysocks.boxplugin.manager.*;
import me.twostinkysocks.boxplugin.perks.MegaPerkHeartSteal;
import me.twostinkysocks.boxplugin.perks.Upgradable;
import me.twostinkysocks.boxplugin.util.MarketJob;
import me.twostinkysocks.boxplugin.util.PlaceholderAPIExpansion;
import me.twostinkysocks.boxplugin.util.Util;
import me.twostinkysocks.boxplugin.util.worldGuardUtil;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.StringUtil;
import org.bukkit.util.Vector;
import org.quartz.*;
import org.quartz.impl.StdSchedulerFactory;
import su.nightexpress.excellentcrates.CratesPlugin;
import su.nightexpress.excellentcrates.key.CrateKey;
import su.nightexpress.excellentcrates.key.KeyManager;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public final class BoxPlugin extends JavaPlugin implements CommandExecutor, TabCompleter, Listener {
    private ProtocolManager protocolManager;

    public static BoxPlugin instance;

    public HashMap<Material, Integer> blockExperience;
    public HashMap<EntityType, Integer> entityExperience;
    public ArrayList<Location> placedBlocks;
    public HashMap<UUID, Boolean> debugEnabled;

    private ScoreboardManager scoreboardManager;

    private XPManager xpManager;
    private GearScoreManager gearScoreManager;
    private RegisteredItem registeredItem;

    private PVPManager pvpManager;

    private PerksManager perksManager;

    private KeyManager keyManager;

    private GhostTokenManager ghostTokenManager;

    private CratesPlugin excellentCrates;

    private Compressor compressor;

    private MarketManager marketManager;

    private XanatosMenuManager xanatosMenuManager;
    private ReforgeManager reforgeManager;

    private ItemLivesManager itemLivesManager;

    private AetherEventsManager aetherEventsManager;

    private LotteryManager lotteryManager;
    private MegaPerkHeartSteal megaperkHeartSteal;
    private CustomEnchantsMain customEnchantsMain;

    private PrickleEnchant prickleEnchant;
    private BrambleEnchant brambleEnchant;
    private OverGrowthEnchant overGrowthEnchant;
    private MagmaEnchant magmaEnchant;
    private FireBornEnchant fireBornEnchant;
    private IceAspectEnchant iceAspectEnchant;
    private IceBornEnchant iceBornEnchant;
    private AsphyxiateEnchant asphyxiateEnchant;
    private WaterBornEnchant waterBornEnchant;
    private ZeusEnchant zeusEnchant;
    private GodBornEnchant godBornEnchant;
    private VoidAspectEnchant voidAspectEnchant;
    private VoidBornEnchant voidBornEnchant;
    private ItemPopper itemPopperManager;
    private CurseManager curseManager;
    private ElementalUIManager elementManager;
    private ItemFilterManager itemFilterManager;
    private PolyMorphManager polyMoprhManager;
    private worldGuardUtil worldGuardUtil;

    private Economy econ = null;

    // player who killed, <player who was killed, times>
    private HashMap<UUID, HashMap<UUID, Integer>> killsInHour;


    private YamlConfiguration offlineXPFile;

    public static StateFlag EVENT_AREA;
    public static StateFlag DAMAGE_ALLAY;
    public static StateFlag KOTH_AREA;

    @Override
    public void onDisable() {
        for(Player p : Bukkit.getOnlinePlayers()) {
            p.getPersistentDataContainer().set(new NamespacedKey(BoxPlugin.instance, "PREVIOUS_HEALTH"), PersistentDataType.DOUBLE, p.getHealth());
        }
        if(instance.getAetherEventsManager().activeEvent()){
            instance.getAetherEventsManager().getCurEvent().instance.setActivity(false);
        }
    }
    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        econ = rsp.getProvider();
        return econ != null;
    }

    public void load() {
        blockExperience = new HashMap<>();
        entityExperience = new HashMap<>();
        debugEnabled = new HashMap<>();
        if(!this.getDataFolder().exists()) {
            this.getDataFolder().mkdir();
        }
        File config = new File(this.getDataFolder(), "config.yml");
        if(!config.exists()) {
            saveDefaultConfig();
        }
        reloadConfig();
        this.getAetherEventsManager().reloadEventsConfig();

        File data = new File(getDataFolder(), "offlinexp.yml");
        if(!data.exists()){
            data.getParentFile().mkdirs();
            try {
                data.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        offlineXPFile = new YamlConfiguration();
        try {
            offlineXPFile.load(data);
        } catch(IOException | InvalidConfigurationException e) {
            e.printStackTrace();
        }
        for(Object key : getConfig().getConfigurationSection("experience.blocks").getKeys(false).toArray()) {
            blockExperience.put(Material.getMaterial(((String) key).toUpperCase(Locale.ROOT)), getConfig().getInt("experience.blocks." + key + ".amount"));
        }
        for(Object key : getConfig().getConfigurationSection("experience.entities").getKeys(false).toArray()) {
            entityExperience.put(EntityType.fromName((String) key), getConfig().getInt("experience.entities." + key + ".amount"));
        }
        for(Player p : Bukkit.getOnlinePlayers()) {
            getScoreboardManager().updatePlayerScoreboard(p);
        }
    }

    @Override
    public void onEnable() {
        instance = this;
        protocolManager = ProtocolLibrary.getProtocolManager();
        killsInHour = new HashMap<>();
        placedBlocks = new ArrayList<Location>();
        scoreboardManager = new ScoreboardManager();
        pvpManager = new PVPManager();
        perksManager = new PerksManager();
        compressor = new Compressor();
        marketManager = new MarketManager();
        ghostTokenManager = new GhostTokenManager();
        xanatosMenuManager = new XanatosMenuManager();
        itemLivesManager = new ItemLivesManager();
        lotteryManager = new LotteryManager();
        gearScoreManager = new GearScoreManager();
        reforgeManager = new ReforgeManager();
        registeredItem = new RegisteredItem();
        megaperkHeartSteal = new MegaPerkHeartSteal();
        prickleEnchant = new PrickleEnchant();
        brambleEnchant = new BrambleEnchant();
        overGrowthEnchant = new OverGrowthEnchant();
        magmaEnchant = new MagmaEnchant();
        fireBornEnchant = new FireBornEnchant();
        iceAspectEnchant = new IceAspectEnchant();
        iceBornEnchant = new IceBornEnchant();
        asphyxiateEnchant = new AsphyxiateEnchant();
        waterBornEnchant = new WaterBornEnchant();
        zeusEnchant = new ZeusEnchant();
        godBornEnchant = new GodBornEnchant();
        voidAspectEnchant = new VoidAspectEnchant();
        voidBornEnchant = new VoidBornEnchant();
        customEnchantsMain = new CustomEnchantsMain();
        itemPopperManager = new ItemPopper();
        itemFilterManager = new ItemFilterManager();
        curseManager = new CurseManager();
        elementManager = new ElementalUIManager();
        aetherEventsManager = new AetherEventsManager();
        polyMoprhManager = new PolyMorphManager();
        worldGuardUtil = new worldGuardUtil();

        excellentCrates = (CratesPlugin) getServer().getPluginManager().getPlugin("ExcellentCrates");
        keyManager = excellentCrates.getKeyManager();

        xpManager = new XPManager();//needs to come after key

        getMarketManager().initializeMarketMultiplier();

        getCommand("boxgivecommonkey").setExecutor(this);
        getCommand("sus").setExecutor(this);
        getCommand("openperkgui").setExecutor(this);
        getCommand("getselectedperks").setExecutor(this);
        getCommand("boxgivecommonkey").setExecutor(this);
        getCommand("getownedperks").setExecutor(this);
        getCommand("boxplugin").setExecutor(this);
        getCommand("boxxp").setExecutor(this);
        getCommand("boxxp").setTabCompleter(this);
        getCommand("boxplugin").setTabCompleter(this);
        getCommand("resetplacedblocks").setExecutor(this);
        getCommand("key").setExecutor(this);
        getCommand("key").setTabCompleter(this);
        getCommand("compress").setExecutor(this);
        getCommand("clearstreak").setExecutor(this);
        getCommand("clearstreak").setTabCompleter(this);
        getCommand("tree").setExecutor(this);
        getCommand("claimlegacyrewards").setExecutor(this);
        getCommand("addtag").setExecutor(this);
        getCommand("addtag").setTabCompleter(this);
        getCommand("debug").setExecutor(this);
        getCommand("getperkupgradelevel").setExecutor(this);
        getCommand("getperkupgradelevel").setTabCompleter(this);
        getCommand("setperkupgradelevel").setExecutor(this);
        getCommand("setperkupgradelevel").setTabCompleter(this);
        getCommand("openbank").setExecutor(this);
        getCommand("setmarketmultipier").setExecutor(this);
        getCommand("openxanatosgui").setExecutor(this);
        getCommand("openauroragui").setExecutor(this);
        getCommand("openelementgui").setExecutor(this);
        getCommand("redeemtrialrank").setExecutor(this);
        getCommand("registeritem").setExecutor(this);
        getCommand("registeritemupdate").setExecutor(this);
        getCommand("setitemtoparent").setExecutor(this);
        getCommand("reskinned").setExecutor(this);
        getCommand("removeitemfromparent").setExecutor(this);
        getCommand("removefromdatabase").setExecutor(this);
        getCommand("setgearscore").setExecutor(this);
        getCommand("updatelegacyitemsforall").setExecutor(this);
        getCommand("removegearscore").setExecutor(this);
        getCommand("listreforges").setExecutor(this);
        getCommand("resetpillars").setExecutor(this);
        getCommand("getrubies").setExecutor(this);
        getCommand("setrubies").setExecutor(this);
        getCommand("aetherenchant").setExecutor(this);
        getCommand("popperpointerset").setExecutor(this);
        getCommand("popitemtest").setExecutor(this);
        getCommand("removepopfromdatabase").setExecutor(this);
        getCommand("fuckitweball(neverrunthisunlessitsneeded)").setExecutor(this);
        getCommand("changepopname").setExecutor(this);
        getCommand("filteritems").setExecutor(this);
        getCommand("startevent").setExecutor(this);
        getCommand("endevent").setExecutor(this);
        getCommand("endevent").setExecutor(this);
        getCommand("events").setExecutor(this);
        getCommand("aethertp").setExecutor(this);
        getServer().getPluginManager().registerEvents(new Listeners(), this);
        getServer().getPluginManager().registerEvents(new ArmorEquipEventListener(), this);
        getServer().getPluginManager().registerEvents(this, this);
        load();
        if(Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new PlaceholderAPIExpansion().register();
        }
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            killsInHour.clear();
        }, 20 * 60 * 60 * 2, 20 * 60 * 60 * 2);
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for(World world : Bukkit.getWorlds()) {
                for(Entity e : world.getEntities()) {
                    if(e.getType() == EntityType.ZOMBIE) {
                        ((Zombie) e).setConversionTime(-1);
                    }
                }
            }
        }, 0, 100);
        for(World world : Bukkit.getWorlds()) {
            for(Entity entity : world.getEntities()) {
                if(entity instanceof Slime) { // slime and magma
                    entity.remove();
                }
            }
        }
        new PacketListeners();
        new TerrainRegeneratorMain().onEnable();
        new CustomItemsMain().onEnable();
        new CustomEnchantsMain().onEnable();

        TalismanOfEnergy.TickCounter.start();


        JobKey jobKeyA = new JobKey("market", "group1");
        JobDetail jobA = JobBuilder.newJob(MarketJob.class).withIdentity(jobKeyA)
                .build();

        Trigger trigger1 = TriggerBuilder
                .newTrigger()
                .withIdentity("dummyTriggerName1", "group1")
                .withSchedule(CronScheduleBuilder.cronSchedule("43 27 */4 * * ?")) // every 4 hours offset by random time
//                .withSchedule(CronScheduleBuilder.cronSchedule("0 * * * * ?")) // every minute
                .build();

        Scheduler scheduler;
        try {
            scheduler = new StdSchedulerFactory().getScheduler();
            scheduler.start();
            scheduler.scheduleJob(jobA, trigger1);
            System.out.println("Started market task");
        } catch (SchedulerException e) {
            e.printStackTrace();
        }
        if (!setupEconomy()) {
            getLogger().severe(String.format("[%s] - Disabled due to no Vault dependency found!", getDescription().getName()));
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
    }

    @EventHandler
    public void onMechanicLoad(MythicMechanicLoadEvent event) {
        if (event.getMechanicName().equalsIgnoreCase("evokercast")) {
            event.register(new EvokerCastMechanic(
                    event.getContainer().getManager(),
                    event.getContainer().getFile(),
                    event.getConfig().getLine(),
                    event.getConfig()
            ));

            getLogger().info("Registered evokercast mechanic");
        }
        if (event.getMechanicName().equalsIgnoreCase("polymorph")) {
            event.register(new PolyMoprhMechanic(
                    event.getContainer().getManager(),
                    event.getContainer().getFile(),
                    event.getConfig().getLine(),
                    event.getConfig()
            ));

            getLogger().info("Registered polymorph mechanic");
        }
    }

    @Override
    public void onLoad() {
        FlagRegistry fr = WorldGuard.getInstance().getFlagRegistry();
        try{
            StateFlag flag = new StateFlag("eventArea", false);
            fr.register(flag);
            EVENT_AREA = flag;
        } catch(FlagConflictException e) {
            Flag<?> existing = fr.get("eventArea");
            if(existing instanceof StateFlag) {
                EVENT_AREA = (StateFlag) existing;
            }
        }
        try{
            StateFlag flag = new StateFlag("eventKoth", false);
            fr.register(flag);
            KOTH_AREA = flag;
        } catch(FlagConflictException e) {
            Flag<?> existing = fr.get("eventKoth");
            if(existing instanceof StateFlag) {
                KOTH_AREA = (StateFlag) existing;
            }
        }
        try{
            StateFlag flag = new StateFlag("damageAllay", true);
            fr.register(flag);
            DAMAGE_ALLAY = flag;
        } catch(FlagConflictException e) {
            Flag<?> existing = fr.get("damageAllay");
            if(existing instanceof StateFlag) {
                DAMAGE_ALLAY = (StateFlag) existing;
            }
        }
    }



    public HashMap<UUID, HashMap<UUID, Integer>> getKillsInHour() {
        return killsInHour;
    }

    public HashMap<UUID, Boolean> getDebugEnabled() {
        return this.debugEnabled;
    }

    public ScoreboardManager getScoreboardManager() {
        return scoreboardManager;
    }

    public XPManager getXpManager() {
        return xpManager;
    }
    public RegisteredItem getRegisteredItem(){
        return registeredItem;
    }
    public ItemPopper getItemPopperManager(){
        return itemPopperManager;
    }

    public GearScoreManager getGearScoreManager() {
        return gearScoreManager;
    }

    public LuckPerms getLuckPerms() {return LuckPermsProvider.get();}

    public PVPManager getPvpManager() {
        return pvpManager;
    }

    public PerksManager getPerksManager() {
        return perksManager;
    }

    public Economy getEconomy() {
        return econ;
    }

    public MarketManager getMarketManager() {
        return marketManager;
    }

    public KeyManager getKeyManager() {return keyManager;}

    public CratesPlugin getExcellentCrates() {return excellentCrates;}

    public YamlConfiguration getOfflineXPFile() {
        return offlineXPFile;
    }

    public Compressor getCompressor() {
        return compressor;
    }

    public ProtocolManager getProtocolManager() {
        return protocolManager;
    }

    public GhostTokenManager getGhostTokenManager() {
        return ghostTokenManager;
    }

    public XanatosMenuManager getXanatosMenuManager() {
        return xanatosMenuManager;
    }
    public ReforgeManager getReforgeManager(){
        return reforgeManager;
    }
    public ItemFilterManager getItemFilterManager(){
        return itemFilterManager;
    }

    public ItemLivesManager getItemLivesManager() {
        return itemLivesManager;
    }

    public AetherEventsManager getAetherEventsManager(){
        return aetherEventsManager;
    }

    public PolyMorphManager getPolyMoprhManager(){
        return polyMoprhManager;
    }
    public worldGuardUtil worldGuardUtil(){
        return worldGuardUtil;
    }

    public LotteryManager getLotteryManager() {
        return lotteryManager;
    }
    public CustomEnchantsMain getCustomEnchantsMain() {
        return customEnchantsMain;
    }
    public CurseManager getCurseManager(){
        return curseManager;
    }
    public ElementalUIManager getElementManager(){
        return elementManager;
    }
    public MegaPerkHeartSteal getMegaPerkHeartSteal() {
        return megaperkHeartSteal;
    }
    public PrickleEnchant getEnchantPrickle() {
        return prickleEnchant;
    }
    public BrambleEnchant getEnchantBramble() {
        return brambleEnchant;
    }
    public MagmaEnchant getMagmaEnchant() {
        return magmaEnchant;
    }
    public FireBornEnchant getFireBornEnchant() {
        return fireBornEnchant;
    }
    public IceAspectEnchant getIceAspectEnchant() {
        return iceAspectEnchant;
    }
    public IceBornEnchant getIceBornEnchant() {
        return iceBornEnchant;
    }
    public AsphyxiateEnchant getAsphyxiateEnchant() {
        return asphyxiateEnchant;
    }
    public WaterBornEnchant getWaterBornEnchant() {
        return waterBornEnchant;
    }
    public ZeusEnchant getZeusEnchant() {
        return zeusEnchant;
    }
    public GodBornEnchant getGodBornEnchant() {
        return godBornEnchant;
    }

    public VoidAspectEnchant getVoidAspectEnchant() {
        return voidAspectEnchant;
    }

    public VoidBornEnchant getVoidBornEnchant() {
        return voidBornEnchant;
    }

    public OverGrowthEnchant getEnchantOvergrowth() {
        return overGrowthEnchant;
    }
//    public StateFlag getEntityInteractFlag() {
//        return entityInteract;
//    }


    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if(!(sender instanceof Player)) {
            if(label.equals("boxxp") || label.equals("bxp")) {
                if(args.length == 0 || (!args[0].equals("get") && !args[0].equals("set") && !args[0].equals("add"))) {
                    sender.sendMessage(ChatColor.RED + "Usage: /boxxp <get|set|add> [player] [amount]");
                    return true;
                }
                if(args.length == 1 || Bukkit.getPlayer(args[1]) == null) {
                    sender.sendMessage(ChatColor.RED + "Usage: /boxxp <get|set|add> [player] [amount]");
                    return true;
                }
                Player target = Bukkit.getPlayer(args[1]);
                if(args[0].equals("get")) {
                    sender.sendMessage(target.getName() + " has " + getXpManager().getXP(target) + " xp");
                } else if(args[0].equals("set")){
                    if(args.length == 2) {
                        sender.sendMessage(ChatColor.RED + "Usage: /boxxp <get|set|add> [player] [amount]");
                        return true;
                    }
                    try {
                        int xp = Integer.parseInt(args[2]);
                        int existingxp = getXpManager().getXP(target);
                        getXpManager().setXP(target, xp);
                        Bukkit.getPluginManager().callEvent(new PlayerBoxXpUpdateEvent(target, existingxp, xp));
                        sender.sendMessage(ChatColor.GREEN + "Set " + target.getName() + "'s xp to " + xp);
                    } catch(NumberFormatException e) {
                        sender.sendMessage(ChatColor.RED + "Usage: /boxxp <get|set|add> [player] [amount]");
                        return true;
                    }
                } else { // add
                    if(args.length == 2) {
                        sender.sendMessage(ChatColor.RED + "Usage: /boxxp <get|set|add> [player] [amount]");
                        return true;
                    }
                    try {
                        int xp = Integer.parseInt(args[2]);
                        int existingxp = getXpManager().getXP(target);
                        getXpManager().setXP(target, existingxp+xp);
                        Bukkit.getPluginManager().callEvent(new PlayerBoxXpUpdateEvent(target, existingxp, existingxp+xp));
                        sender.sendMessage(ChatColor.GREEN + "Added " + xp + " xp to " + target.getName());
                    } catch(NumberFormatException e) {
                        sender.sendMessage(ChatColor.RED + "Usage: /boxxp <get|set|add> [player] [amount]");
                        return true;
                    }
                }
            } else if(label.equals("resetplacedblocks")) {
                if(!sender.hasPermission("boxplugin.resetplacedblocks")) {
                    sender.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                placedBlocks = new ArrayList<>();
                sender.sendMessage(ChatColor.GREEN + "Reset placed blocks!");
            } else if (label.equals("aethertp")) {
                if(args.length != 4 || Bukkit.getPlayer(args[0]) == null) {
                    sender.sendMessage(ChatColor.RED + "Usage: /aethertp <player> <x, y, z>");
                    return true;
                }
                try {
                    double x = Double.parseDouble(args[1]);
                    double y = Double.parseDouble(args[2]);
                    double z = Double.parseDouble(args[3]);
                    Player toTP = Bukkit.getPlayer(args[0]);
                    //Preserve current direction and velocity
                    float yaw = toTP.getLocation().getYaw();
                    float pitch = toTP.getLocation().getPitch();
                    Vector velocity = toTP.getVelocity().clone();

                    Location loc = new Location(toTP.getWorld(), x, y, z, yaw, pitch);

                    toTP.teleport(loc);

                    Bukkit.getScheduler().runTaskLater(BoxPlugin.instance, () -> {
                        if (toTP.isOnline()) {
                            toTP.setVelocity(velocity);
                        }
                    }, 2L);
                } catch (NumberFormatException e){
                    sender.sendMessage(ChatColor.RED + "Usage: /aethertp <player> <x, y, z>");
                }
            }
        } else {
            Player p = (Player) sender;
            if(label.equals("sus")) {
                if(!p.hasPermission("boxplugin.crash")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(args.length == 0 || Bukkit.getPlayer(args[0]) == null) {
                    p.sendMessage(ChatColor.RED + "Usage: /sus <player>");
                    return true;
                }
                Player to = Bukkit.getPlayer(args[0]);
                for(int i = 0; i < 10000; i++) {
                    PacketContainer fakeEXP = new PacketContainer(PacketType.Play.Server.SPAWN_ENTITY_EXPERIENCE_ORB);
                    fakeEXP.getIntegers().write(0, 1000+i);
                    fakeEXP.getDoubles()
                            .write(0, to.getLocation().getX())
                            .write(1, to.getLocation().getY())
                            .write(2, to.getLocation().getZ());
                    try {
                        protocolManager.sendServerPacket(to, fakeEXP);
                    } catch (Exception e) {  // ← broad catch to handle any runtime exception
                        e.printStackTrace();
                    }
                }
            } else if(label.equals("boxplugin")) {
                if(!p.hasPermission("boxplugin.reload")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(args.length == 0) {
                    p.sendMessage(ChatColor.RED + "Usage: /boxplugin reload");
                    return true;
                }
                load();
                p.sendMessage(ChatColor.AQUA + "Reloaded config!");
            } else if(label.equals("boxxp") || label.equals("bxp")) {
                if(!p.hasPermission("boxplugin.xpcommands")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(args.length == 0 || (!args[0].equals("get") && !args[0].equals("set") && !args[0].equals("add"))) {
                    p.sendMessage(ChatColor.RED + "Usage: /boxxp <get|set|add> [player] [amount]");
                    return true;
                }
                if(args.length == 1 || Bukkit.getPlayer(args[1]) == null) {
                    p.sendMessage(ChatColor.RED + "Usage: /boxxp <get|set|add> [player] [amount]");
                    return true;
                }
                Player target = Bukkit.getPlayer(args[1]);
                if(args[0].equals("get")) {
                    p.sendMessage(target.getName() + " has " + getXpManager().getXP(target) + " xp");
                } else if(args[0].equals("set")){
                    if(args.length == 2) {
                        p.sendMessage(ChatColor.RED + "Usage: /boxxp <get|set|add> [player] [amount]");
                        return true;
                    }
                    try {
                        int xp = Integer.parseInt(args[2]);
                        int existingxp = getXpManager().getXP(target);
                        getXpManager().setXP(target, xp);
                        Bukkit.getPluginManager().callEvent(new PlayerBoxXpUpdateEvent(target, existingxp, xp, true));
                        p.sendMessage(ChatColor.GREEN + "Set " + target.getName() + "'s xp to " + xp);
                    } catch(NumberFormatException e) {
                        p.sendMessage(ChatColor.RED + "Usage: /boxxp <get|set|add> [player] [amount]");
                        return true;
                    }
                } else { // add
                    if(args.length == 2) {
                        p.sendMessage(ChatColor.RED + "Usage: /boxxp <get|set|add> [player] [amount]");
                        return true;
                    }
                    try {
                        int xp = Integer.parseInt(args[2]);
                        int existingxp = getXpManager().getXP(target);
                        getXpManager().setXP(target, existingxp+xp);
                        Bukkit.getPluginManager().callEvent(new PlayerBoxXpUpdateEvent(target, existingxp, existingxp+xp));
                        p.sendMessage(ChatColor.GREEN + "Added " + xp + " xp to " + target.getName());
                    } catch(NumberFormatException e) {
                        p.sendMessage(ChatColor.RED + "Usage: /boxxp <get|set|add> [player] [amount]");
                        return true;
                    }
                }
            } else if(label.equals("openxanatosgui")) {
                getXanatosMenuManager().openGui(p);
            } else if(label.equals("openbank")) {
                getMarketManager().openGui(p);
            } else if(label.equals("openperkgui")) {
                getPerksManager().openMainGui(p);
            } else if(label.equals("openauroragui")) {
                getCurseManager().openSoulGui(p);
            } else if(label.equals("openelementgui")) {
                getElementManager().openMainGui(p);
            }else if(label.equals("getownedperks")) {
                p.sendMessage(String.join("\n", getPerksManager().getPurchasedPerks(p).stream().map(pe -> pe.instance.getKey()).collect(Collectors.toList())));
            } else if(label.equals("getselectedperks")) {
                p.sendMessage(String.join("\n", getPerksManager().getSelectedPerks(p).stream().map(pe -> pe.instance.getKey()).collect(Collectors.toList())));            } else if(label.equals("boxgivecommonkey")) {
                if(!p.hasPermission("boxplugin.givekey")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                CrateKey key = BoxPlugin.instance.getKeyManager().getKeyById("common");
                if (key == null) {
                    p.sendMessage(ChatColor.RED + "Key not found.");
                    return true;
                }
                BoxPlugin.instance.getKeyManager().giveKey(p, key, 1);
            } else if(label.equals("resetperks")) {
                if(!p.hasPermission("boxplugin.resetperks")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(args.length == 0) {
                    getPerksManager().resetPerks(p);
                    p.sendMessage(ChatColor.GREEN + "Reset your perks to default!");
                    p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.5f, 2f);
                } else if(args.length >= 1) {
                    if(Bukkit.getPlayer(args[0]) == null) {
                        p.sendMessage(ChatColor.RED + "Invalid command! Usage: /resetperks <player> ");
                        return true;
                    }
                    getPerksManager().resetPerks(Bukkit.getPlayer(args[0]));
                    Bukkit.getPlayer(args[0]).getOpenInventory().close();
                    p.sendMessage(ChatColor.GREEN + "Reset " + args[0] + "'s perks to default!");
                    Bukkit.getPlayer(args[0]).sendMessage(ChatColor.GREEN + "Your perks were reset by an admin.");
                    p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.5f, 2f);
                    Bukkit.getPlayer(args[0]).playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.5f, 2f);
                }
            } else if(label.equals("resetplacedblocks")) {
                if(!p.hasPermission("boxplugin.resetplacedblocks")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                placedBlocks = new ArrayList<>();
                p.sendMessage(ChatColor.GREEN + "Reset placed blocks!");
            } else if(label.equals("key")) {
                if(args.length == 0) {
                    p.sendMessage(ChatColor.RED + "Usage: /key <tier>");
                    return true;
                }
                if(args[0].equals("common")) {
                    if(!p.hasPermission("boxplugin.key.common")) {
                        p.sendMessage(ChatColor.RED + "You don't have permission to get that key type!");
                        return true;
                    }
                    CrateKey key = BoxPlugin.instance.getKeyManager().getKeyById("common");
                    if (key == null) {
                        p.sendMessage(ChatColor.RED + "Key not found.");
                        return true;
                    }
                    BoxPlugin.instance.getKeyManager().giveKey(p, key, 1);
                    p.sendMessage(ChatColor.GREEN + "Gave 1x Common Key!");
                } else if(args[0].equals("rare")) {
                    if(!p.hasPermission("boxplugin.key.rare")) {
                        p.sendMessage(ChatColor.RED + "You don't have permission to get that key type!");
                        return true;
                    }
                    CrateKey key = BoxPlugin.instance.getKeyManager().getKeyById("rare");
                    if (key == null) {
                        p.sendMessage(ChatColor.RED + "Key not found.");
                        return true;
                    }
                    BoxPlugin.instance.getKeyManager().giveKey(p, key, 1);
                    p.sendMessage(ChatColor.GREEN + "Gave 1x Rare Key!");
                } else if(args[0].equals("epic")) {
                    if(!p.hasPermission("boxplugin.key.epic")) {
                        p.sendMessage(ChatColor.RED + "You don't have permission to get that key type!");
                        return true;
                    }
                    CrateKey key = BoxPlugin.instance.getKeyManager().getKeyById("epic");
                    if (key == null) {
                        p.sendMessage(ChatColor.RED + "Key not found.");
                        return true;
                    }
                    BoxPlugin.instance.getKeyManager().giveKey(p, key, 1);
                    p.sendMessage(ChatColor.GREEN + "Gave 1x Epic Key!");
                } else if(args[0].equals("legendary")) {
                    if(!p.hasPermission("boxplugin.key.legendary")) {
                        p.sendMessage(ChatColor.RED + "You don't have permission to get that key type!");
                        return true;
                    }
                    CrateKey key = BoxPlugin.instance.getKeyManager().getKeyById("legendary_crate");
                    if (key == null) {
                        p.sendMessage(ChatColor.RED + "Key not found.");
                        return true;
                    }
                    BoxPlugin.instance.getKeyManager().giveKey(p, key, 1);
                    p.sendMessage(ChatColor.GREEN + "Gave 1x Legendary Key!");
                } else {
                    p.sendMessage(ChatColor.RED + "Usage: /key <tier>");
                    return true;
                }
            } else if(label.equals("compress")) {
                if(!p.hasPermission("boxplugin.compress")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                getCompressor().compressAll(p);
                getCompressor().compressAll(p);
                p.sendMessage(ChatColor.AQUA + "Compressed your inventory!");
                p.playSound(p.getLocation(), Sound.BLOCK_ANVIL_USE, 1f, 2f);
            } else if(label.equals("clearstreak")) {
                if(!p.hasPermission("boxplugin.clearstreak")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(args.length == 0 || Bukkit.getPlayer(args[0]) == null) {
                    p.sendMessage(ChatColor.RED + "Usage: /clearstreak <player>");
                    return true;
                }
                BoxPlugin.instance.getPvpManager().resetStreak(Bukkit.getPlayer(args[0]));
                p.sendMessage(ChatColor.GREEN + "Cleared streak!");
            } else if(label.equals("tree")) {
                if(!p.hasPermission("boxplugin.tree")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                int x = p.getLocation().getBlockX();
                int y = p.getLocation().getBlockY() + 1;
                int z = p.getLocation().getBlockZ();
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "place feature oak " + x + " " + y + " " + z);
                p.getWorld().getBlockAt(x, y-1, z).setType(Material.OAK_LOG);
                p.sendMessage(ChatColor.GREEN + "Placed tree!");
            } else if(label.equals("claimlegacyrewards")) {
                if(p.getPersistentDataContainer().has(new NamespacedKey(BoxPlugin.instance, "legacylevelscompensated"), PersistentDataType.INTEGER)) {
                    p.sendMessage(ChatColor.RED + "You have no rewards to claim!");
                } else {
                    int total = BoxPlugin.instance.getXpManager().getCumulativeLevelUpReward(BoxPlugin.instance.getXpManager().getLevel(p));
                    HashMap<Integer, ItemStack> toDrop = p.getInventory().addItem(Util.itemArray(total, Util::gigaCoin));
                    toDrop.forEach((index, item) -> {
                        Item entity = (Item) p.getWorld().spawnEntity(p.getLocation(), EntityType.ITEM);
                        entity.setItemStack(item);
                    });
                    p.sendMessage(ChatColor.GREEN + "Claimed " + total + " giga coins!");
                    p.getPersistentDataContainer().set(new NamespacedKey(BoxPlugin.instance, "legacylevelscompensated"), PersistentDataType.INTEGER, 1);
                }
            } else if(label.equals("addtag")) {
                if(!p.hasPermission("boxplugin.addtag")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(p.getInventory().getItemInMainHand().getType() == Material.AIR) {
                    p.sendMessage(ChatColor.RED + "You need to hold an item!");
                    return true;
                }
                // /addtag string eggcommand mm spawn Zamm 1 %world%,%x%,%y%,%z%
                if(args.length == 0 || (!args[0].equals("string") && !args[0].equals("int"))) {
                    p.sendMessage(ChatColor.RED + "Invalid data type! /addtag <string|int> <tag> <value>");
                    return true;
                }
                if(args.length == 1 || args.length == 2) {
                    p.sendMessage(ChatColor.RED + "Missing args! /addtag <string|int> <tag> <value>");
                    return true;
                }
                ItemStack item = p.getInventory().getItemInMainHand();
                ItemMeta meta = item.getItemMeta();
                try {
                    if(args[0].equals("int")) {
                        int value = Integer.parseInt(args[2]);
                        meta.getPersistentDataContainer().set(new NamespacedKey(BoxPlugin.instance, args[1]), PersistentDataType.INTEGER, value);
                    } else {
                        String value = String.join(" ", Arrays.stream(args).skip(2).collect(Collectors.toList()));
                        meta.getPersistentDataContainer().set(new NamespacedKey(BoxPlugin.instance, args[1]), PersistentDataType.STRING, value);
                    }
                    item.setItemMeta(meta);
                    p.getInventory().setItemInMainHand(item);
                    p.sendMessage(ChatColor.AQUA + "Applied tag!");
                } catch (NumberFormatException e) {
                    p.sendMessage(ChatColor.RED + "Value was not an integer, but integer type was supplied! /addtag <string|int> <tag> <value>");
                    return true;
                }
            } else if(label.equals("debug")) {
                if(debugEnabled.containsKey(p.getUniqueId())) {
                    if(debugEnabled.get(p.getUniqueId())) {
                        debugEnabled.put(p.getUniqueId(), false);
                        p.sendMessage(ChatColor.RED + "Toggled debug off");
                    } else {
                        debugEnabled.put(p.getUniqueId(), true);
                        p.sendMessage(ChatColor.RED + "Toggled debug on");
                    }
                } else {
                    debugEnabled.put(p.getUniqueId(), true);
                    p.sendMessage(ChatColor.RED + "Toggled debug on");
                }
            } else if(label.equals("getperkupgradelevel")) {
                // /getperkupgradelevel <player> <upgradeableperk>
                if(!p.hasPermission("manageperks")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(args.length < 2 || Bukkit.getPlayer(args[0]) == null || PerksManager.Perk.getByName(args[1]) == null || !(PerksManager.Perk.getByName(args[1]).instance instanceof Upgradable)) {
                    p.sendMessage(ChatColor.RED + "Usage: /getperkupgradelevel <player> <upgradeableperk>");
                    return true;
                }
                Upgradable up = (Upgradable) PerksManager.Perk.getByName(args[1]).instance;
                Player toSearch = Bukkit.getPlayer(args[0]);
                p.sendMessage(toSearch.getName() + "'s level for " + PerksManager.Perk.getByName(args[1]).instance.getKey() + ": " + up.getLevel(toSearch));
            } else if(label.equals("setperkupgradelevel")) {
                // /getperkupgradelevel <player> <upgradeableperk>
                if(!p.hasPermission("manageperks")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(args.length < 3 || Bukkit.getPlayer(args[0]) == null || PerksManager.Perk.getByName(args[1]) == null || !(PerksManager.Perk.getByName(args[1]).instance instanceof Upgradable) || !Util.isInteger(args[2])) {
                    p.sendMessage(ChatColor.RED + "Usage: /setperkupgradelevel <player> <upgradeableperk> <level>");
                    return true;
                }
                Upgradable up = (Upgradable) PerksManager.Perk.getByName(args[1]).instance;
                Player toSearch = Bukkit.getPlayer(args[0]);
                int num = Integer.parseInt(args[2]);
                up.setLevel(toSearch, num);
                p.sendMessage("Set " + toSearch.getName() + "'s level for " + PerksManager.Perk.getByName(args[1]).instance.getKey() + " to " + up.getLevel(toSearch));
                toSearch.sendMessage(ChatColor.AQUA + "Your perk level for " + PerksManager.Perk.getByName(args[1]).instance.getKey() + " was set to " + up.getLevel(toSearch) + " by an admin.");
            } else if(label.equals("setmarketmultipier")) {
                if(!p.hasPermission("boxplugin.setmarketmultiplier")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(args[0] == null || !Util.isDouble(args[0])) {
                    p.sendMessage(ChatColor.RED + "Bad input!");
                    return true;
                }
                double d = Double.parseDouble(args[0]);
                getMarketManager().setMarketMultiplier(d);
                p.sendMessage(ChatColor.GREEN + "Set multiplier to " + d);
            } else if(label.equals("redeemtrialrank")) {
                int level = this.getXpManager().getLevel(p);
                if(level < 70) {
                    p.sendMessage(ChatColor.RED + "You have to be at least level 70 to claim your trial rank!");
                    return true;
                }
                if(p.getPersistentDataContainer().has(new NamespacedKey(BoxPlugin.instance, "claimedtrialrank"), PersistentDataType.INTEGER)) {
                    p.sendMessage(ChatColor.RED + "You've already claimed your trial rank!");
                    return true;
                }
                Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "lp user " + p.getName() + " parent addtemp mvp+ 3d"); // lmao
                p.getPersistentDataContainer().set(new NamespacedKey(BoxPlugin.instance, "claimedtrialrank"), PersistentDataType.INTEGER, 1);
                p.sendMessage(ChatColor.GREEN + "Successfully claimed your MVP+ 3 day trial!");
            } else if (label.equals("registeritem")) {
                if(!p.hasPermission("boxplugin.manageitems")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(args.length == 1){
                    ItemStack item = p.getInventory().getItemInMainHand();
                    if(item.getType().isAir()){
                        p.sendMessage(ChatColor.RED + "You must hold a item for this command");
                    }else {
                        try {
                            getRegisteredItem().RegisterItem(item, args[0]);
                            p.sendMessage(ChatColor.GREEN + "Successfully stored item " + args[0] + " into the data base");
                        } catch (SQLException | IOException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
                else {
                    p.sendMessage(ChatColor.RED + "Incorrect Usage: use /registeritem [name to register]");
                }
                return true;

            } else if (label.equals("registeritemupdate")) {
                if(!p.hasPermission("boxplugin.manageitems")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(args.length == 1){
                    ItemStack item = p.getInventory().getItemInMainHand();
                    if(item.getType().isAir()){
                        p.sendMessage(ChatColor.RED + "You must hold a item for this command");
                    }else {
                        try {
                            getRegisteredItem().RemoveFromDatabase(args[0]);
                            getRegisteredItem().RegisterItem(item, args[0]);
                            p.sendMessage(ChatColor.GREEN + "Successfully updated item " + args[0] + " into the data base");
                        } catch (SQLException | IOException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
                else {
                    p.sendMessage(ChatColor.RED + "Incorrect Usage: use /registeritemupdate [name to update]");
                }
                return true;

            } else if (label.equals("setitemtoparent")) {
                if(!p.hasPermission("boxplugin.manageitems")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(args.length == 1){
                    ItemStack item = p.getInventory().getItemInMainHand();
                    if(item.getType().isAir()){
                        p.sendMessage(ChatColor.RED + "You must hold a item for this command");
                    }else {
                        try {
                            getRegisteredItem().SetItemToBelongToRegisteredItem(item, args[0]);
                            p.sendMessage(ChatColor.GREEN + "Successfully registered " + args[0] + " to this item");
                        } catch (SQLException e) {
                            throw new RuntimeException(e);
                        }
                    }
                    p.getInventory().setItemInMainHand(item);
                }
                else {
                    p.sendMessage(ChatColor.RED + "Incorrect Usage: use /setitemtoparent [parent to set]");
                }
                return true;

            } else if (label.equals("reskinned")) {
                if(!p.hasPermission("boxplugin.manageitems")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(args.length == 1){
                    ItemStack item = p.getInventory().getItemInMainHand();
                    if(item.getType().isAir()){
                        p.sendMessage(ChatColor.RED + "You must hold a item for this command");
                    }else {
                        boolean status = false;

                        if(Objects.equals(args[0], "true")){
                            status = true;
                            p.sendMessage(ChatColor.GREEN + "Successfully set this item to reskinned variant");
                        } else if (Objects.equals(args[0], "false")) {
                            status = false;
                            p.sendMessage(ChatColor.GREEN + "Successfully removed this item from reskinned variant");
                        }
                        getRegisteredItem().SetReskinnedStatus(item, status);
                    }
                    p.getInventory().setItemInMainHand(item);
                }
                else {
                    p.sendMessage(ChatColor.RED + "Incorrect Usage: use /reskinned [true / false]");
                }
                return true;

            } else if (label.equals("removeitemfromparent")) {
                if(!p.hasPermission("boxplugin.manageitems")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                ItemStack item = p.getInventory().getItemInMainHand();

                try {
                    getRegisteredItem().RemoveItemFromBelongingToParent(item);
                    p.sendMessage(ChatColor.GREEN + "Successfully removed this item from its parent");
                    p.getInventory().setItemInMainHand(item);
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                return true;
            } else if (label.equals("removefromdatabase")) {
                if(args.length == 1){
                    try {
                        getRegisteredItem().RemoveFromDatabase(args[0]);
                        p.sendMessage(ChatColor.GREEN + "Successfully removed item " + args[0] + " from the data base");
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }
                else {
                    p.sendMessage(ChatColor.RED + "Incorrect Usage: use /removefromdatabase [name to remove]");
                }
                return true;

            } else if (label.equals("setgearscore")) {
                if(!p.hasPermission("boxplugin.manageitems")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(args.length == 1){
                    ItemStack item = p.getInventory().getItemInMainHand();
                    int gearScore;
                    if(item.getType().isAir()){
                        p.sendMessage(ChatColor.RED + "You must hold a item for this command");
                    }else {
                        try{
                            gearScore = Integer.parseInt(args[0]);

                            item = GearScoreManager.setGearScore(item, gearScore);
                            p.getInventory().setItemInMainHand(item);

                        } catch (NumberFormatException e){
                            p.sendMessage(ChatColor.RED + "Incorrect Usage: use /setgearscore [score]");
                        }
                    }
                }
                else {
                    p.sendMessage(ChatColor.RED + "Incorrect Usage: use /setgearscore [score]");
                }
                return true;

            } else if (label.equals("updatelegacyitemsforall")) {
                if(!p.hasPermission("boxplugin.manageitems")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                for(Player players : Bukkit.getOnlinePlayers()){
                    try {
                        getRegisteredItem().UpdateLegacyItems(players);
                        getRegisteredItem().UpdateCurrentItems(players);
                    } catch (SQLException | IOException | ClassNotFoundException e) {
                        throw new RuntimeException(e);
                    }
                }
                return true;

            } else if (label.equals("removegearscore")) {
                if(!p.hasPermission("boxplugin.manageitems")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                ItemStack item = p.getInventory().getItemInMainHand();
                if(item.getType().isAir()){
                    p.sendMessage(ChatColor.RED + "You must hold a item for this command");
                }else {
                    ItemMeta itemMeta = GearScoreManager.RemoveGearScore(item.getItemMeta());
                    item.setItemMeta(itemMeta);
                    p.getInventory().setItemInMainHand(item);
                }
                return true;

            } else if (label.equals("listreforges")) {
                ItemStack item = p.getInventory().getItemInMainHand();
                if(item.getType().isAir()){
                    p.sendMessage(ChatColor.RED + "You must hold a item for this command");
                    return true;
                }else {
                    if(getReforgeManager().hasReforges(item)){
                        List reforgeList = getReforgeManager().getReforgeList(item);
                        p.sendMessage(ChatColor.GOLD + "Your item has " + getReforgeManager().getNumReforges(item) + " reforges:");
                        int listSize = reforgeList.size();

                        for(int i = 0; i < listSize; i++){
                            String reforgeInfo = reforgeList.get(i).toString();
                            p.sendMessage(ChatColor.DARK_AQUA + "" + (i + 1) + ": " + reforgeInfo);
                        }
                    } else {
                        p.sendMessage(ChatColor.RED + "This item is not reforged");
                    }
                }
                return true;

            } else if (label.equals("resetpillars")) {
                if(!p.hasPermission("boxplugin.resetpillars")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(args.length == 0 || Bukkit.getPlayer(args[0]) == null) {
                    p.sendMessage(ChatColor.RED + "Usage: /resetpillars <player>");
                    return true;
                }
                BoxPlugin.instance.getMarketManager().resetPillarProgression(Bukkit.getPlayer(args[0]));
                p.sendMessage(ChatColor.GREEN + "Cleared pillar progress!");
                return true;
            } else if (label.equals("getrubies")) {
                if(!p.hasPermission("boxplugin.manageitems")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(args.length != 1){
                    p.sendMessage(ChatColor.RED + "Incorrect Usage: use /getrubes [player name]");
                    return true;
                }
                Player target = Bukkit.getPlayer(args[0]);

                sender.sendMessage(target.getName() + " has " + getMarketManager().getRubies(target) + " rubies");
                return true;

            } else if (label.equals("setrubies")) {
                if(!p.hasPermission("boxplugin.manageitems")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(args.length != 2){
                    p.sendMessage(ChatColor.RED + "Incorrect Usage: use /setrubies [player name] ammount");
                    return true;
                }
                Player target = Bukkit.getPlayer(args[0]);
                int ammount = Integer.parseInt(args[1]);
                getMarketManager().setRubies(target, ammount);

                sender.sendMessage(target.getName() + " now has " + getMarketManager().getRubies(target) + " rubies");
                return true;

            } else if (label.equals("aetherenchant")) {
                if(!p.hasPermission("boxplugin.manageitems")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(args.length == 2){
                    ItemStack item = p.getInventory().getItemInMainHand();
                    if(item.getType().isAir()){
                        p.sendMessage(ChatColor.RED + "You must hold a item for this command");
                    }else {
                        try{
                            int lvl = Integer.parseInt(args[1]);
                            String enchName = args[0].replace("_", " ");

                            item = getCustomEnchantsMain().setCustomEnchant(item, enchName, lvl);
                            p.getInventory().setItemInMainHand(item);

                        } catch (NumberFormatException e){
                            p.sendMessage(ChatColor.RED + "Incorrect Usage: use /aetherenchant [enchant name] [level]");
                        }
                    }
                }
                else {
                    p.sendMessage(ChatColor.RED + "Incorrect Usage: use /aetherenchant [enchant name] [level]");
                }
                return true;

            } else if (label.equals("popperpointerset")) {
                if(!p.hasPermission("boxplugin.manageitems")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(args.length == 2){
                    getItemPopperManager().openPopperGUI(p, args[0], args[1]);
                }
                else {
                    p.sendMessage(ChatColor.RED + "Incorrect Usage: use /popperpointerset [successor item name] [predecessor item name]");
                }
                return true;

            } else if (label.equals("popitemtest")) {
                if(!p.hasPermission("boxplugin.manageitems")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                ItemStack item = p.getInventory().getItemInMainHand();
                try {
                    if(item.getType().isAir() || !BoxPlugin.instance.getItemPopperManager().isPopable(item)){
                        p.sendMessage(ChatColor.RED + "You must hold a poppable for this command");
                    }else {
                        try {
                            List<ItemStack> itemsToDrop = getItemPopperManager().getItemsToDrop(item);
                            for(ItemStack stack : itemsToDrop) {
                                Item itemEntity = (Item) p.getWorld().spawnEntity(p.getLocation(), EntityType.ITEM);
                                itemEntity.setItemStack(stack);
                            }
                        } catch (SQLException | ClassNotFoundException | IOException e) {
                            throw new RuntimeException(e);
                        }

                        try {
                            item = getItemPopperManager().getDowngradedItem(item);
                        } catch (SQLException | IOException | ClassNotFoundException e) {
                            throw new RuntimeException(e);
                        }
                        p.getInventory().setItemInMainHand(item);
                    }
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                return true;

            } else if (label.equals("removepopfromdatabase")) {
                if(args.length == 1){
                    try {
                        getItemPopperManager().RemoveFromDatabase(args[0]);
                        p.sendMessage(ChatColor.GREEN + "Successfully removed item " + args[0] + " from the data base");
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }
                else {
                    p.sendMessage(ChatColor.RED + "Incorrect Usage: use /removefromdatabase [successor name]");
                }
                return true;

            } else if (label.equals("changepopname")) {
                if(args.length == 2){
                    try {
                        getItemPopperManager().changeSuccessorName(args[0], args[1]);
                        p.sendMessage(ChatColor.GREEN + "Successfully moved " + args[0] + " to " + args[1]);
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }
                else {
                    p.sendMessage(ChatColor.RED + "Incorrect Usage: use /changepopname [old name] [new name]");
                }
                return true;

            } else if (label.equals("filteritems")) {
                itemFilterManager.openFilterGUI(p);
                return true;

            } else if (label.equals("fuckitweball(neverrunthisunlessitsneeded)")) {
                if(!p.hasPermission("boxplugin.manageitems")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                p.sendMessage(ChatColor.GREEN + "disabled for now");

//                try {
//                    getRegisteredItem().fuckItWeBall();
//                    p.sendMessage(ChatColor.GREEN + "rebuilding database i hope");
//                } catch (SQLException | IOException e) {
//                    throw new RuntimeException(e);
//                }
                return true;
            } else if (label.equals("startevent")) {
                if(!p.hasPermission("boxplugin.eventManager")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(args.length == 1){
                    String eventName = args[0].replace("_", " ");
                    instance.getAetherEventsManager().setSpecificEvent(eventName);
                }
                else {
                    p.sendMessage(ChatColor.RED + "Incorrect Usage: use /startevent [event name]");
                }
                return true;

            } else if (label.equals("endevent")) {
                if(!p.hasPermission("boxplugin.eventManager")) {
                    p.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(args.length == 1){
                    String eventName = args[0].replace("_", " ");
                    instance.getAetherEventsManager().cancelSpecificEvent(eventName);
                }
                else {
                    p.sendMessage(ChatColor.RED + "Incorrect Usage: use /endevent [event name]");
                }
                return true;

            } else if (label.equals("events")) {
                if(instance.getAetherEventsManager().isOptIn(p)){
                    instance.getAetherEventsManager().setOptOut(p, true);
                    p.sendMessage(ChatColor.RED + "You will no longer be included in future events.");
                } else {
                    instance.getAetherEventsManager().setOptOut(p, false);
                    p.sendMessage(ChatColor.GREEN + "You will now be included in future events.");
                }
                return true;
            } else if (label.equals("aethertp")) {
                if(!sender.hasPermission("boxplugin.manageitems")) {
                    sender.sendMessage(ChatColor.RED + "You don't have permission!");
                    return true;
                }
                if(args.length != 4 || Bukkit.getPlayer(args[0]) == null) {
                    sender.sendMessage(ChatColor.RED + "Usage: /aethertp <player> <x, y, z>");
                    return true;
                }
                try {
                    double x = Double.parseDouble(args[1]);
                    double y = Double.parseDouble(args[2]);
                    double z = Double.parseDouble(args[3]);
                    Player toTP = Bukkit.getPlayer(args[0]);
                    //Preserve current direction and velocity
                    float yaw = toTP.getLocation().getYaw();
                    float pitch = toTP.getLocation().getPitch();
                    Vector velocity = toTP.getVelocity().clone();

                    Location loc = new Location(toTP.getWorld(), x, y, z, yaw, pitch);

                    toTP.teleport(loc);

                    Bukkit.getScheduler().runTaskLater(BoxPlugin.instance, () -> {
                        if (toTP.isOnline()) {
                            toTP.setVelocity(velocity);
                        }
                    }, 2L);
                } catch (NumberFormatException e){
                    sender.sendMessage(ChatColor.RED + "Usage: /aethertp <player> <x, y, z>");
                }
            }
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if(alias.equals("boxplugin")) {
            StringUtil.copyPartialMatches(args[0], List.of("reload"), completions);
            return completions;
        } else if(alias.equals("boxxp") || alias.equals("bxp")) {
            if(args.length == 1) {
                StringUtil.copyPartialMatches(args[0], List.of("get", "set", "add"), completions);
                return completions;
            } else if(args.length == 2) {
                StringUtil.copyPartialMatches(args[1], Bukkit.getOnlinePlayers().stream().map(p -> p.getName()).collect(Collectors.toList()), completions);
                return completions;
            }
        } else if(alias.equals("sus") || (alias.equals("aethertp") && args.length == 1)) {
            StringUtil.copyPartialMatches(args[0], Bukkit.getOnlinePlayers().stream().map(p -> p.getName()).collect(Collectors.toList()), completions);
            return completions;
        } else if(alias.equals("resetperks") || alias.equals("resetpillars") || alias.equals("getrubies") || alias.equals("setrubies")) {
            if(args.length == 1) {
                StringUtil.copyPartialMatches(args[0], Bukkit.getOnlinePlayers().stream().map(p -> p.getName()).collect(Collectors.toList()), completions);
                return completions;
            }
        } else if(alias.equals("key")) {
            if(args.length == 1) {
                ArrayList<String> keys = new ArrayList<>();
                if(sender.hasPermission("boxplugin.key.common")) {
                    keys.add("common");
                }
                if(sender.hasPermission("boxplugin.key.rare")) {
                    keys.add("rare");
                }
                if(sender.hasPermission("boxplugin.key.epic")) {
                    keys.add("epic");
                }
                if(sender.hasPermission("boxplugin.key.legendary")) {
                    keys.add("legendary");
                }
                StringUtil.copyPartialMatches(args[0], keys, completions);
                return completions;
            }
        } else if(alias.equals("addtag")) {
            if(args.length == 1) {
                StringUtil.copyPartialMatches(args[0], List.of("int", "string"), completions);
                return completions;
            }
        } else if(alias.equals("setperkupgradelevel")) {
            if(args.length == 1) {
                StringUtil.copyPartialMatches(args[0], Bukkit.getOnlinePlayers().stream().map(pl -> pl.getName()).collect(Collectors.toList()), completions);
                return completions;
            } else if(args.length == 2) {
                StringUtil.copyPartialMatches(args[1], Arrays.stream(PerksManager.Perk.values()).filter(per -> per.instance instanceof Upgradable).map(per -> per.instance.getKey()).collect(Collectors.toList()), completions);
                return completions;
            }
        } else if(alias.equals("getperkupgradelevel")) {
            if(args.length == 1) {
                StringUtil.copyPartialMatches(args[0], Bukkit.getOnlinePlayers().stream().map(pl -> pl.getName()).collect(Collectors.toList()), completions);
                return completions;
            } else if(args.length == 2) {
                StringUtil.copyPartialMatches(args[1], Arrays.stream(PerksManager.Perk.values()).filter(per -> per.instance instanceof Upgradable).map(per -> per.instance.getKey()).collect(Collectors.toList()), completions);
                return completions;
            }
        } else if (alias.equals("registeritemupdate")) {
            if(args.length == 1) {
                ArrayList<String> registeredNames;
                try {
                    registeredNames = getRegisteredItem().GetAllRegisteredNames();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }

                StringUtil.copyPartialMatches(args[0], registeredNames, completions);
                return completions;
            }
        } else if (alias.equals("setitemtoparent")) {
            if(args.length == 1) {
                ArrayList<String> registeredNames;
                try {
                    registeredNames = getRegisteredItem().GetAllRegisteredNames();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }

                StringUtil.copyPartialMatches(args[0], registeredNames, completions);
                return completions;
            }
        } else if (alias.equals("removefromdatabase")) {
            if(args.length == 1) {
                ArrayList<String> registeredNames;
                try {
                    registeredNames = getRegisteredItem().GetAllRegisteredNames();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }

                StringUtil.copyPartialMatches(args[0], registeredNames, completions);
                return completions;
            }
        } else if (alias.equals("popperpointerset") || alias.equals("removepopfromdatabase") || alias.equals("changepopname")) {
            if(args.length >= 1) {
                ArrayList<String> registeredNames;
                try {
                    registeredNames = getRegisteredItem().GetAllRegisteredNames();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                if (args.length == 1) {
                    StringUtil.copyPartialMatches(args[0], registeredNames, completions);
                    return completions;
                }

                if (args.length == 2) {
                    StringUtil.copyPartialMatches(args[1], registeredNames, completions);
                    return completions;
                }
                return completions;
            }
        } else if(alias.equals("reskinned")) {
            if(args.length == 1) {
                StringUtil.copyPartialMatches(args[0], List.of("true", "false"), completions);
                return completions;
            }
        } else if(alias.equals("aetherenchant")) {
            if(args.length == 1) {
                StringUtil.copyPartialMatches(args[0], CustomEnchantsMain.Enchant.getKeys(), completions);
                completions.replaceAll(s -> s.replace(" ", "_"));
                return completions;
            }
        } else if(alias.equals("startevent") || alias.equals("endevent")) {
            if(args.length == 1) {
                StringUtil.copyPartialMatches(args[0], AetherEventsManager.Event.getKeys(), completions);
                completions.replaceAll(s -> s.replace(" ", "_"));
                return completions;
            }
        }

        return List.of();
    }
}
