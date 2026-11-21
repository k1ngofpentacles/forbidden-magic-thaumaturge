package dev.visfox.forbiddenreforged;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.visfox.forbiddenreforged.integration.api.HostAdapterRegistry;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(
   modid = "forbiddenmagic"
)
public final class FmCommands {
   private FmCommands() {
   }

   @SubscribeEvent
   static void register(RegisterCommandsEvent event) {
      event.getDispatcher()
         .register(
            (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("forbiddenmagic").requires(source -> source.hasPermission(2)))
               .then(Commands.literal("aspects").executes(FmCommands::showAspects))
         );
   }

   private static int showAspects(CommandContext<CommandSourceStack> context) {
      CommandSourceStack source = (CommandSourceStack)context.getSource();
      List<String> diagnostics = HostAdapterRegistry.require().aspectDiagnostics();
      source.sendSuccess(() -> Component.literal("Aspect registry: entries=" + diagnostics.size()), false);

      for (String line : diagnostics) {
         source.sendSuccess(() -> Component.literal(line), false);
      }

      return 1;
   }
}
