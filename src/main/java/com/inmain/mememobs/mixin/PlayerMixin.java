package com.inmain.mememobs.mixin;

import com.inmain.mememobs.entity.custom.PigeonEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin {
    
    /**
     * 修改玩家的乘客骑乘位置，使鸽子能正确骑在玩家头上
     */
    @Inject(method = "getPassengerRidingPosition(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/phys/Vec3;", at = @At("HEAD"), cancellable = true, remap = true)
    private void onGetPassengerRidingPosition(Entity passenger, CallbackInfoReturnable<Vec3> cir) {
        if (passenger instanceof PigeonEntity) {
            Player player = (Player) (Object) this;
            double rideHeight = player.getY() + player.getBbHeight() + 0.2;
            Vec3 headPosition = new Vec3(player.getX(), rideHeight, player.getZ());
            cir.setReturnValue(headPosition);
        }
    }
}

