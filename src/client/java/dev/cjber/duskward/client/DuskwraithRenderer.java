package dev.cjber.duskward.client;

import dev.cjber.duskward.Duskward;
import dev.cjber.duskward.entity.DuskwraithEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public final class DuskwraithRenderer extends MobRenderer<DuskwraithEntity, DuskwraithModel> {
  private static final ResourceLocation TEXTURE =
      new ResourceLocation(Duskward.MOD_ID, "textures/entity/duskwraith.png");
  private static final RenderType EYES =
      RenderType.eyes(new ResourceLocation(Duskward.MOD_ID, "textures/entity/duskwraith_eyes.png"));

  public DuskwraithRenderer(EntityRendererProvider.Context context) {
    super(context, new DuskwraithModel(context.bakeLayer(DuskwraithModel.LAYER)), 0.4F);
    addLayer(
        new EyesLayer<>(this) {
          @Override
          public RenderType renderType() {
            return EYES;
          }
        });
  }

  @Override
  public ResourceLocation getTextureLocation(DuskwraithEntity entity) {
    return TEXTURE;
  }
}
