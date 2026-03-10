package com.inmain.mememobs.entity.helper;
import com.inmain.mememobs.entity.custom.PigeonEntity;
public class PigeonAIBehaviorHelper {
    public static boolean canPerformAIBehavior(PigeonEntity pigeon) {
        if (pigeon.isDancing()) {
            return false;
        }
        if (pigeon.isFollowingCorn()) {
            return false;
        }
        return true;
    }
}

