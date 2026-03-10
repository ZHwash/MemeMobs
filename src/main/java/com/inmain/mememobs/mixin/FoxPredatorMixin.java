package com.inmain.mememobs.mixin;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.inmain.mememobs.entity.custom.PigeonEntity;
@Mixin(Fox.class)
public abstract class FoxPredatorMixin extends Mob {
    public FoxPredatorMixin(EntityType<? extends Mob> entityType, Level level) {
        super(entityType, level);
    }
    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void registerPigeonHuntingGoal(CallbackInfo ci) {
        Fox fox = (Fox)(Object)this;
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(
            fox,
            PigeonEntity.class,
            true,
            false
        ));
    }
}

