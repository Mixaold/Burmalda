package com.mixaold.burmalda;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

public abstract class Debuff116 {
    public final String id, name, description;
    public final boolean group;
    protected Debuff116(String id, String name, String description, boolean group) {
        this.id = id; this.name = name; this.description = description; this.group = group;
    }
    public void onStart(ServerPlayerEntity player) {}
    public void onPlayerTick(ServerPlayerEntity player, int ticksActive) {}
    public void onEnd(ServerPlayerEntity player) {}
    public void onGroupStart(MinecraftServer server) {}
    public void onGroupTick(MinecraftServer server, int ticksActive) {}
    public void onGroupEnd(MinecraftServer server) {}
    public void onChat(ServerPlayerEntity sender, String msg, MinecraftServer server) {}
    public void onBlockBreak(ServerPlayerEntity player, BlockPos pos, BlockState state) {}
    public void onDamageTaken(ServerPlayerEntity player, float amount) {}
}
