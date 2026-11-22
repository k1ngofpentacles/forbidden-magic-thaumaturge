package dev.visfox.forbiddenreforged;

import dev.visfox.forbiddenreforged.integration.api.HostAdapterRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class FmCreativeTab {
   private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "forbiddenmagic");
   public static final Supplier<CreativeModeTab> FORBIDDEN = TABS.register(
      "forbidden",
      () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.forbiddenmagic"))
            .icon(() -> new ItemStack((ItemLike)FmItems.DIABOLIST_FORK.get()))
            .displayItems((parameters, output) -> stacks().forEach(output::accept))
            .build()
   );

   /**
    * Registered for id stability but unobtainable: their source mods (Ars Magica 2, Equivalent Exchange, Blood Magic)
    * have no recipe path here. The original hid each when its mod was absent; so do we (the same ids are tagged
    * c:hidden_from_recipe_viewers by tools/gen_thaumaturge_data.py).
    */
   private static final java.util.Set<String> HIDDEN = java.util.Set.of(
      "vinteum_cap", "witchwood_rod", "witchwood_staff_rod", "equivalent_rod");

   private FmCreativeTab() {
   }

   public static void register(IEventBus modEventBus) {
      if (FmConfig.wrathCage()) {
         TABS.register(
            "mobcrystal",
            () -> CreativeModeTab.builder()
                  .title(Component.translatable("itemGroup.mobcrystal"))
                  .icon(() -> new ItemStack((ItemLike)FmItems.MOB_CRYSTAL.get()))
                  .displayItems((parameters, output) -> mobCrystalStacks().forEach(output::accept))
                  .build()
         );
      }

      TABS.register(modEventBus);
   }

   public static List<ItemStack> stacks() {
      List<ItemStack> stacks = new ArrayList<>();

      for (DeferredHolder<Item, ? extends Item> holder : FmItems.ITEMS.getEntries()) {
         String path = holder.getId().getPath();
         // The alchemical cap is made from Neo Vitae items; without Neo Vitae it can't be obtained, so it stays hidden.
         boolean noBlood = "alchemical_cap".equals(path) && !net.neoforged.fml.ModList.get().isLoaded("neovitae");
         if (holder.get() != FmItems.MOB_CRYSTAL.get() && !HIDDEN.contains(path) && !noBlood) {
            stacks.add(new ItemStack((ItemLike)holder.get()));
         }
      }

      HostAdapterRegistry.requireCreativeContent().addCreativeContent(stacks);
      if (net.neoforged.fml.ModList.get().isLoaded("botania")) {
         dev.visfox.forbiddenreforged.integration.botania.BotaniaFlowers.addCreativeContent(stacks);
      }
      if (net.neoforged.fml.ModList.get().isLoaded("botania") && net.neoforged.fml.ModList.get().isLoaded("neovitae")) {
         dev.visfox.forbiddenreforged.integration.botania.BloodthornFlower.addCreativeContent(stacks);
      }
      if (net.neoforged.fml.ModList.get().isLoaded("neovitae")) {
         dev.visfox.forbiddenreforged.integration.neovitae.NeoVitaeContent.addCreativeContent(stacks);
      }
      return stacks;
   }

   public static List<ItemStack> mobCrystalStacks() {
      if (!FmConfig.wrathCage()) {
         return List.of();
      } else {
         List<ItemStack> stacks = new ArrayList<>();
         stacks.add(new ItemStack((ItemLike)FmItems.MOB_CRYSTAL.get()));

         for (String mobId : FmSpawnerMobs.ids()) {
            ItemStack crystal = new ItemStack((ItemLike)FmItems.MOB_CRYSTAL.get());
            MobCrystalItem.setMob(crystal, mobId);
            stacks.add(crystal);
         }

         return stacks;
      }
   }
}
