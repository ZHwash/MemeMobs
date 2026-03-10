package com.inmain.mememobs.entity.equipment;
public enum PigeonEquipmentSlot {
    LEG_BAND("leg_band", 0),
    BACKPACK("backpack", 1),
    GOGGLES("goggles", 2),
    HELMET("helmet", 3);
    private final String name;
    private final int index;
    PigeonEquipmentSlot(String name, int index) {
        this.name = name;
        this.index = index;
    }
    public String getName() {
        return name;
    }
    public int getIndex() {
        return index;
    }
    public static PigeonEquipmentSlot byIndex(int index) {
        for (PigeonEquipmentSlot slot : values()) {
            if (slot.getIndex() == index) {
                return slot;
            }
        }
        return LEG_BAND;
    }
}

