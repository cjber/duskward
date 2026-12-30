package dev.cjber.duskward;

import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Duskward {
  public static final String MOD_ID = "duskward";
  public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

  private Duskward() {}

  public static ResourceLocation id(String path) {
    return id(MOD_ID, path);
  }

  public static ResourceLocation id(String namespace, String path) {
    //? if <=1.20.1 {
    /*return new ResourceLocation(namespace, path);
    *///?} else {
    return ResourceLocation.fromNamespaceAndPath(namespace, path);
    //?}
  }
}
