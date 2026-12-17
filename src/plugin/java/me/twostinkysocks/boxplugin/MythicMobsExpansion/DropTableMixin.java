package me.twostinkysocks.boxplugin.MythicMobsExpansion;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.lumine.mythic.api.adapters.AbstractEntity;
import io.lumine.mythic.api.drops.DropMetadata;
import io.lumine.mythic.api.mobs.MythicMob;
import io.lumine.mythic.bukkit.utils.numbers.Numbers;
import io.lumine.mythic.core.drops.Drop;
import io.lumine.mythic.core.drops.DropTable;
import io.lumine.mythic.core.mobs.ActiveMob;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(DropTable.class)
public class DropTableMixin {
//    @ModifyVariable(method = "generate(Lio/lumine/mythic/api/drops/DropMetadata;)Lio/lumine/mythic/core/drops/LootBag;",
//            at = @At(value = "STORE", ordinal = 0), name = "amount")
//    private int modifyAmount(int amount, DropMetadata meta, @Local(name = "amountModifiers") int amountModifiers) {
//        AbstractEntity killer = meta.getTrigger();
//        AbstractEntity mob = meta.getCaster().getEntity();
//
//        if(killer != null && killer.isPlayer() && mob instanceof ActiveMob activeMob){
//            Player p = (Player) killer.getBukkitEntity();
//            MythicMob mm = activeMob.getType();
//
//            DropTable table = mm.getDropTable();
//            MinMaxAccessor minMaxAccessor = (MinMaxAccessor) table;
//            // Get original values
//            int oldMin = minMaxAccessor.getMinItems();
//            int oldMax = minMaxAccessor.getMaxItems();
//            if(p.getInventory().getItemInMainHand().containsEnchantment(Enchantment.LOOTING) && oldMax > 0 && oldMin >= 0){
//                //add 3.3% of looting to min amd 6.6% to max
//                int lootLvl = p.getInventory().getItemInMainHand().getEnchantmentLevel(Enchantment.LOOTING);
//                //Modify
//                int newMin = (int) (oldMin * (1 + lootLvl * 0.033)) + 1;
//                int newMax = (int) (oldMax * (1 + lootLvl * 0.066)) + 1;
//                int newDiff = newMax - newMin;
//                int newAmount;
//                if(newDiff > 0){
//                    newAmount =  Numbers.randomInt(newDiff) + newMin + amountModifiers;
//                } else {
//                    newAmount = newMax + amountModifiers;
//                }
//                return newAmount;
//            }
//        }
//        return amount;
//    }


    @WrapOperation(method = "generate(Lio/lumine/mythic/api/drops/DropMetadata;)Lio/lumine/mythic/core/drops/LootBag;",
            at = @At(value = "INVOKE", target = "Lio/lumine/mythic/core/drops/Drop;rollChance()Z"))
    private boolean newChance(Drop drop, Operation<Boolean> oldChoice, @Local(argsOnly = true, name = "meta") DropMetadata meta) {
        AbstractEntity killer = meta.getTrigger();

        if(killer != null && killer.isPlayer()){
            Player p = (Player) killer.getBukkitEntity();
            if(p.getInventory().getItemInMainHand().containsEnchantment(Enchantment.LOOTING)){
                //add 1% every 3lvls of looting or 0.33% per lvl
                int lootLvl = p.getInventory().getItemInMainHand().getEnchantmentLevel(Enchantment.LOOTING);
                double chanceToAdd = lootLvl/300.0;

                double oldChance = drop.getWeight();
                double newChance = oldChance + chanceToAdd;
                if(newChance >= 1.0){
                    return true;
                } else {
                    return !(Numbers.randomDouble() > newChance);
                }
            }
        }
        return oldChoice.call(drop);
    }
}
