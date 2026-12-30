package dev.cjber.duskward.registry;

import dev.cjber.duskward.Duskward;
import dev.cjber.duskward.entity.DuskwraithEntity;
import dev.cjber.duskward.entity.GloamhoundEntity;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
  public static EntityType<DuskwraithEntity> DUSKWRAITH;
  public static EntityType<GloamhoundEntity> GLOAMHOUND;

  private ModEntities() {}

  public record Monster<T extends Entity>(
      ResourceLocation id, EntityType.EntityFactory<T> factory, float width, float height) {
    public EntityType.Builder<T> builder() {
      return EntityType.Builder.of(factory, MobCategory.MONSTER)
          .sized(width, height)
          .clientTrackingRange(8);
    }

    public EntityType<T> build() {
      //? if >=1.21.11 {
      /*return builder().build(net.minecraft.resources.ResourceKey.create(
          net.minecraft.core.registries.Registries.ENTITY_TYPE, id));
      *///?} else {
      return builder().build(id.toString());
      //?}
    }
  }

  @FunctionalInterface
  public interface Factory {
    <T extends Entity> EntityType<T> create(Monster<T> monster);
  }

  public static void register(BiConsumer<ResourceLocation, EntityType<?>> registry) {
    register(registry, Monster::build);
  }

  public static void register(BiConsumer<ResourceLocation, EntityType<?>> registry, Factory factory) {
    var wraith = new Monster<>(Duskward.id("duskwraith"), DuskwraithEntity::new, 0.6F, 1.95F);
    DUSKWRAITH = factory.create(wraith);
    registry.accept(wraith.id(), DUSKWRAITH);
    var hound = new Monster<>(Duskward.id("gloamhound"), GloamhoundEntity::new, 0.7F, 0.9F);
    GLOAMHOUND = factory.create(hound);
    registry.accept(hound.id(), GLOAMHOUND);
  }
}
