
package me.twostinkysocks.boxplugin.MythicMobsExpansion;

import io.lumine.mythic.api.adapters.AbstractEntity;
import io.lumine.mythic.api.config.MythicLineConfig;
import io.lumine.mythic.api.skills.ITargetedEntitySkill;
import io.lumine.mythic.api.skills.SkillMetadata;
import io.lumine.mythic.api.skills.SkillResult;
import io.lumine.mythic.core.skills.SkillExecutor;
import io.lumine.mythic.core.skills.SkillMechanic;

import org.bukkit.Bukkit;
import org.bukkit.entity.Evoker;
import org.bukkit.entity.Spellcaster;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EvokerCastMechanic extends SkillMechanic
        implements ITargetedEntitySkill {

    private static final long CAST_DURATION = 40L;

    private final JavaPlugin plugin;
    private final Map<UUID, BukkitTask> resetTasks = new HashMap<>();

    public EvokerCastMechanic(
            SkillExecutor manager,
            File file,
            String line,
            MythicLineConfig mlc
    ) {
        super(manager, file, line, mlc);
        this.plugin = JavaPlugin.getProvidingPlugin(EvokerCastMechanic.class);
    }

    @Override
    public SkillResult castAtEntity(SkillMetadata data, AbstractEntity target) {
        if (target == null || target.getBukkitEntity() == null) {
            return SkillResult.ERROR;
        }

        if (!(target.getBukkitEntity() instanceof Evoker evoker)) {
            return SkillResult.ERROR;
        }

        UUID uuid = evoker.getUniqueId();

        // Cancel any previous reset task for this Evoker.
        BukkitTask previousTask = resetTasks.remove(uuid);
        if (previousTask != null) {
            previousTask.cancel();
        }

        // Set the Evoker's spell-casting state.
        evoker.setSpell(Spellcaster.Spell.FANGS);

        // End the casting state after 40 ticks.
        BukkitTask task = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (evoker.isValid() && evoker.getSpell() == Spellcaster.Spell.FANGS) {
                evoker.setSpell(Spellcaster.Spell.NONE);
            }

            resetTasks.remove(uuid);
        }, CAST_DURATION);

        resetTasks.put(uuid, task);

        return SkillResult.SUCCESS;
    }
}
