package com.inmain.mememobs.entity;
import com.inmain.mememobs.MemeMobs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
public enum PigeonColor {
BLUE("blue", ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "textures/entity/pigeon_blue.png")),
RED("red", ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "textures/entity/pigeon_red.png")),
CHICK("chick", ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "textures/entity/pigeon_chick.png")),
CHICKEN("chicken", ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "textures/entity/pigeon_chicken.png"));
private final String name;
private final ResourceLocation texture;
private final ResourceLocation tamedTexture;
PigeonColor(String name, ResourceLocation texture) {
this.name = name;
this.texture = texture;
String tamedPath = texture.getPath().replace(".png", "_tamed.png");
this.tamedTexture = ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, tamedPath);
}
public ResourceLocation getTexture() { return this.texture; }
public String getName() { return this.name; }
public ResourceLocation getTamedTexture() { return this.tamedTexture; }
public static PigeonColor getRandom() {
PigeonColor[] colors = values();
return colors[RandomSource.create().nextInt(colors.length)];
}
public static PigeonColor getAdultRandom() {
PigeonColor[] adultColors = {BLUE, RED, CHICKEN};
return adultColors[RandomSource.create().nextInt(adultColors.length)];
}
}

