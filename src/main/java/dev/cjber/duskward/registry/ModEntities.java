package dev.cjber.duskward.registry;

import dev.cjber.duskward.Duskward;
import dev.cjber.duskward.entity.DuskwraithEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
  public static final EntityType<DuskwraithEntity> DUSKWRAITH =
      Registry.register(
          BuiltInRegistries.ENTITY_TYPE,
          new ResourceLocation(Duskward.MOD_ID, "duskwraith"),
          EntityType.Builder.of(DuskwraithEntity::new, MobCategory.MONSTER)
              .sized(0.6F, 1.95F)
              .clientTrackingRange(8)
              .build("duskwraith"));

  private ModEntities() {}

  public static void init() {
    FabricDefaultAttributeRegistry.register(DUSKWRAITH, DuskwraithEntity.createAttributes());
  }
}
