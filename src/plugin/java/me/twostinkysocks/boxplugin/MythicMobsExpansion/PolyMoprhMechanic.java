package me.twostinkysocks.boxplugin.MythicMobsExpansion;

import io.lumine.mythic.api.adapters.AbstractEntity;
import io.lumine.mythic.api.config.MythicLineConfig;
import io.lumine.mythic.api.skills.ITargetedEntitySkill;
import io.lumine.mythic.api.skills.SkillMetadata;
import io.lumine.mythic.api.skills.SkillResult;
import io.lumine.mythic.core.skills.SkillExecutor;
import io.lumine.mythic.core.skills.SkillMechanic;
import me.twostinkysocks.boxplugin.BoxPlugin;
import me.twostinkysocks.boxplugin.customEnchants.CustomEnchantsMain;
import me.twostinkysocks.boxplugin.util.Util;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PolyMoprhMechanic extends SkillMechanic implements ITargetedEntitySkill {

    public NamespacedKey polyMorphTag = new NamespacedKey(BoxPlugin.instance, "Polymoprhed");
    public NamespacedKey oldHpKey = new NamespacedKey(BoxPlugin.instance, "oldPolyHP");
    private int duration;

    private final JavaPlugin plugin;
    private final Map<UUID, BukkitTask> resetTasks = new HashMap<>();
    private PolyMorphManager polyMan;

    public PolyMoprhMechanic(
            SkillExecutor manager,
            File file,
            String line,
            MythicLineConfig mlc
    ) {
        super(manager, file, line, mlc);
        this.plugin = JavaPlugin.getProvidingPlugin(PolyMoprhMechanic.class);
        this.duration = mlc.getInteger("duration", 100);
        this.polyMan = BoxPlugin.instance.getPolyMoprhManager();
    }

    @Override
    public SkillResult castAtEntity(SkillMetadata data, AbstractEntity target) {
        if (target == null || target.getBukkitEntity() == null) {
            return SkillResult.ERROR;
        }

        if (!(target.getBukkitEntity() instanceof Player p)) {
            return SkillResult.ERROR;
        }


        Bukkit.getScheduler().runTask(plugin, () -> {
            if (polyMan.isPolyed(p)) {
                return;
            }

            UUID uuid = p.getUniqueId();

            BukkitTask previousTask = resetTasks.remove(uuid);
            if (previousTask != null) {
                previousTask.cancel();
            }

            double curHP = p.getHealth();

            BoxPlugin.instance.getCurseManager().setMinimalCurse(p);

            polyMan.saveInventory(p);

            p.getPersistentDataContainer().set(this.oldHpKey, PersistentDataType.DOUBLE, curHP);

            p.getPersistentDataContainer().set(this.polyMorphTag, PersistentDataType.BOOLEAN, true);
            p.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(0.1);

            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "disguiseplayer " + p.getName() + " Sheep");
            p.sendTitle(ChatColor.LIGHT_PURPLE + "" + ChatColor.BOLD + "You've been POLYMORPHED", ChatColor.GRAY + "", 10, 40, 10);
            p.playSound(p.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.3f, 1f);

            BukkitTask task = Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (p.isOnline() && polyMan.isPolyed(p)) {
                    polyMan.removePolymorph(p);
                }
                resetTasks.remove(uuid);
            }, duration);
            resetTasks.put(uuid, task);
        });

        return SkillResult.SUCCESS;
    }
}
