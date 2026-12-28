package com.mixaold.burmalda;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

public abstract class Debuff112 {
    public final String id;
    public final String name;
    public final String description;
    public final boolean group;

    protected Debuff112(String id, String name, String description, boolean group) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.group = group;
    }

    public void onStart(EntityPlayerMP player) {}
    public void onPlayerTick(EntityPlayerMP player, int ticksActive) {}
    public void onEnd(EntityPlayerMP player) {}

    public void onGroupStart(MinecraftServer server) {}
    public void onGroupTick(MinecraftServer server, int ticksActive) {}
    public void onGroupEnd(MinecraftServer server) {}

    public void onChat(EntityPlayerMP sender, String msg, MinecraftServer server) {}
    public void onBlockBreak(EntityPlayerMP player, BlockPos pos, IBlockState state) {}
    public void onDamageTaken(EntityPlayerMP player, float amount) {}
}
