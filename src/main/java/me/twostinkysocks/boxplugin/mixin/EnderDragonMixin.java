package me.twostinkysocks.boxplugin.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(EnderDragon.class)
public class EnderDragonMixin extends Mob {
    protected EnderDragonMixin(EntityType<? extends Mob> entityType, Level level) {
        super(entityType, level);
    }

    @ModifyExpressionValue(
            method = "tickDeath()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;getPlayersForGlobalSoundGamerule()Ljava/util/List;"
            )
    )
    private List<ServerPlayer> filterPlayers(List<ServerPlayer> players) {
        // evil one-liner
        return players.stream().filter(player -> ((ServerLevel)player.level()).uuid.equals(((ServerLevel)this.level()).uuid)).toList();
    }
}
