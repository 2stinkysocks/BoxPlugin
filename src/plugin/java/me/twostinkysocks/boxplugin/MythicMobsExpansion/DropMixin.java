package me.twostinkysocks.boxplugin.MythicMobsExpansion;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.lumine.mythic.api.adapters.AbstractEntity;
import io.lumine.mythic.api.drops.DropMetadata;
import io.lumine.mythic.api.mobs.MythicMob;
import io.lumine.mythic.api.skills.placeholders.PlaceholderDouble;
import io.lumine.mythic.bukkit.utils.numbers.Numbers;
import io.lumine.mythic.core.drops.Drop;
import io.lumine.mythic.core.drops.DropTable;
import io.lumine.mythic.core.skills.placeholders.PlaceholderMeta;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Drop.class)
public abstract class DropMixin {

    @WrapOperation(method = "rollAmount(Lio/lumine/mythic/api/drops/DropMetadata;)V",
            at = @At(value = "INVOKE", target = "Lio/lumine/mythic/api/skills/placeholders/PlaceholderDouble;get(Lio/lumine/mythic/core/skills/placeholders/PlaceholderMeta;)D")
    )
    private double modifyDropRange(PlaceholderDouble placeholder, PlaceholderMeta meta, Operation<Double> original) {
        if (!(placeholder instanceof io.lumine.mythic.core.skills.placeholders.parsers.RandomDouble range)) {
            return original.call(placeholder, meta);
        }

        DropMetadata metadata = (DropMetadata) meta;
        AbstractEntity killer = metadata.getTrigger();

        if (killer == null || !killer.isPlayer()) {
            return original.call(placeholder, meta);
        }

        Player p = (Player) killer.getBukkitEntity();

        // Get original values
        double oldMin = range.getMin();
        double oldMax = range.getMax();
        if(p.getInventory().getItemInMainHand().containsEnchantment(Enchantment.LOOTING) && oldMax > 0 && oldMin >= 0){
            //add 3.3% of looting to min amd 6.6% to max
            int lootLvl = p.getInventory().getItemInMainHand().getEnchantmentLevel(Enchantment.LOOTING);
            //Modify
            int newMin = (int) (oldMin * (1 + lootLvl * 0.033)) + 1;
            int newMax = (int) (oldMax * (1 + lootLvl * 0.066)) + 1;

            return newMin + Numbers.randomDouble() * (newMax - newMin);
        }
        return original.call(placeholder, meta);
    }
}