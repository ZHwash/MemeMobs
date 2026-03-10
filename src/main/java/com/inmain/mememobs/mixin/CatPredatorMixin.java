package com.inmain.mememobs.mixin;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Cat.class)
public abstract class CatPredatorMixin extends Mob {
    public CatPredatorMixin(EntityType<? extends Mob> entityType, Level level) {
        super(entityType, level);
    }
    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void registerPigeonHuntingGoal(CallbackInfo ci) {
        Cat cat = (Cat)(Object)this;
        if (!cat.isTame()) {
            this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(
                cat,
                PigeonEntity.class,
                true,
                false
            ));
        }
    }
}

