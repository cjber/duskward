package dev.cjber.duskward.item;

import dev.cjber.duskward.world.DuskwardAdvancements;
import dev.cjber.duskward.world.DuskwardPortalHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Lights a Duskslate frame into a Duskward portal when used on a frame block. */
public class NightEmberItem extends Item {
  public NightEmberItem(Properties properties) {
    super(properties);
  }

  @Override
  public InteractionResult useOn(UseOnContext context) {
    Level level = context.getLevel();
    Player player = context.getPlayer();
    if (player == null) {
      return InteractionResult.PASS;
    }
    if (level.isClientSide) {
      return InteractionResult.SUCCESS;
    }
    BlockPos clicked = context.getClickedPos();
    if (!DuskwardPortalHelper.tryLight(level, clicked)) {
      if (DuskwardPortalHelper.isUnlitFrame(level, clicked)) {
        player.displayClientMessage(DuskwardPortalHelper.frameMessage(), true);
      }
      return InteractionResult.PASS;
    }
    if (player instanceof ServerPlayer serverPlayer) {
      DuskwardAdvancements.award(serverPlayer, DuskwardAdvancements.LIGHT_THE_WAY);
    }
    if (!player.isCreative()) {
      ItemStack stack = context.getItemInHand();
      stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(context.getHand()));
    }
    return InteractionResult.CONSUME;
  }
}
