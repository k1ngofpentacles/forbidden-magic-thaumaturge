package dev.visfox.forbiddenreforged.core.warp;

import net.minecraft.server.level.ServerPlayer;

@FunctionalInterface
public interface WarpAccess {
   void changeWarp(ServerPlayer var1, int var2, WarpKind var3);
}
