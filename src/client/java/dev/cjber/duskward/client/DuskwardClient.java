package dev.cjber.duskward.client;

import dev.cjber.duskward.registry.ModBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

public final class DuskwardClient implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.DUSKWARD_PORTAL, RenderType.translucent());
    DuskwardScreenshotMode.init();
  }
}
