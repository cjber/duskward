package dev.cjber.duskward.registry;

import dev.cjber.duskward.Duskward;
import dev.cjber.duskward.entity.DuskwraithEntity;
import dev.cjber.duskward.entity.GloamhoundEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

// FabricEntityTypeBuilder.build() avoids the vanilla builder's data fixer lookup by entity id.
public final class ModEntities {
  public static final EntityType<DuskwraithEntity> DUSKWRAITH =
      Registry.register(
          BuiltInRegistries.ENTITY_TYPE,
          new ResourceLocation(Duskward.MOD_ID, "duskwraith"),
          FabricEntityTypeBuilder.create(MobCategory.MONSTER, DuskwraithEntity::new)
              .dimensions(EntityDimensions.scalable(0.6F, 1.95F))
              .trackRangeChunks(8)
              .build());

  public static final EntityType<GloamhoundEntity> GLOAMHOUND =
      Registry.register(
          BuiltInRegistries.ENTITY_TYPE,
          new ResourceLocation(Duskward.MOD_ID, "gloamhound"),
          FabricEntityTypeBuilder.create(MobCategory.MONSTER, GloamhoundEntity::new)
              .dimensions(EntityDimensions.scalable(0.7F, 0.9F))
              .trackRangeChunks(8)
              .build());

  private ModEntities() {}

  public static void init() {
    FabricDefaultAttributeRegistry.register(DUSKWRAITH, DuskwraithEntity.createAttributes());
    FabricDefaultAttributeRegistry.register(GLOAMHOUND, GloamhoundEntity.createAttributes());
  }
}
