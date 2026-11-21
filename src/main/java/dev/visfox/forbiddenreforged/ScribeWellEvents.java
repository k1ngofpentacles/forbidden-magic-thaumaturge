package dev.visfox.forbiddenreforged;

import dev.visfox.forbiddenreforged.core.model.ContentId;
import dev.visfox.forbiddenreforged.integration.api.HostAdapterRegistry;
import dev.visfox.forbiddenreforged.integration.runtime.HostScribingServices;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.ItemCraftedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;

public final class ScribeWellEvents {
   private ScribeWellEvents() {
   }

   public static void register() {
      NeoForge.EVENT_BUS.addListener(ScribeWellEvents::onPlayerTick);
      NeoForge.EVENT_BUS.addListener(ScribeWellEvents::onItemCrafted);
   }

   private static void onPlayerTick(Post event) {
      HostScribingServices scribing = HostAdapterRegistry.requireScribing();
      if (event.getEntity() instanceof ServerPlayer player && scribing.isNoResearchDifficulty() && player.tickCount % 200 == 0) {
         Inventory inventory = player.getInventory();
         List<ContentId> primals = scribing.primalAspectIds();
         if (primals.isEmpty()) {
            return;
         }

         for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is((Item)FmItems.CRYSTALWELL.get())) {
               ContentId aspect = primals.get(player.getRandom().nextInt(primals.size()));
               scribing.addAspectPool(player, aspect, player.getRandom().nextInt(4) + 1);
               int nextDamage = stack.getDamageValue() + 1;
               if (nextDamage >= stack.getMaxDamage()) {
                  inventory.setItem(slot, ItemStack.EMPTY);
               } else {
                  stack.setDamageValue(nextDamage);
               }
            }
         }

         return;
      }
   }

   private static void onItemCrafted(ItemCraftedEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && !player.level().isClientSide() && event.getCrafting().is((Item)FmItems.PRIMEWELL.get())) {
         Item pearl = HostAdapterRegistry.requireItemFactories().primordialPearlItem();
         if (pearl == Items.AIR) {
            ForbiddenMagic.LOGGER.warn("Could not refund Primewell's primordial pearl: Thaumcraft has no registered pearl item");
            return;
         }

         Container matrix = event.getInventory();

         for (int slot = 0; slot < matrix.getContainerSize(); slot++) {
            ItemStack ingredient = matrix.getItem(slot);
            if (ingredient.is(pearl)) {
               ingredient.grow(1);
               matrix.setItem(slot, ingredient);
               return;
            }
         }

         ItemStack returnedPearl = new ItemStack(pearl);
         player.getInventory().add(returnedPearl);
         if (!returnedPearl.isEmpty()) {
            player.drop(returnedPearl, false);
         }

         return;
      }
   }
}
