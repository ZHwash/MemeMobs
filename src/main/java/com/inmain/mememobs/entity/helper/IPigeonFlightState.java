package com.inmain.mememobs.entity.helper;

/**
 * 🕊️ 鸽子飞行状态接口
 * 用于 FlightHelper 访问 PigeonEntity 的内部状态
 */
public interface IPigeonFlightState {
    
    int getFollowDelayTimer();
    void setFollowDelayTimer(int timer);
    int getFlightPhase();
    void setFlightPhase(int phase);
    boolean isFlyingToOwner();
    void setFlyingToOwner(boolean flying);
    
    float getYRot();
    void setYRot(float rot);
    float yHeadRot();
    void setYHeadRot(float rot);
    float yBodyRot();
    void setYBodyRot(float rot);
}
