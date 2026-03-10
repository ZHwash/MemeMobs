package com.inmain.mememobs.entity.client;
import com.inmain.mememobs.entity.custom.PigeonEggEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
public class PigeonEggRenderer extends ThrownItemRenderer<PigeonEggEntity> {
public PigeonEggRenderer(EntityRendererProvider.Context context) {
super(context, 0.15F, true);
    }
}

