package com.mixaold.burmalda.util;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Multi-loader event and environment bridge for Burmalda (Fabric, Forge, NeoForge across 1.16.5 - 26.4.1).
 */
public final class BurmaldaPlatform {
    private BurmaldaPlatform() {}

    @FunctionalInterface
    public interface BlockBreakHandler {
        void onBlockBreak(Level world, Player player, BlockPos pos, BlockState state);
    }

    @FunctionalInterface
    public interface UseBlockHandler {
        /** Return true to cancel the interaction. */
        boolean onUseBlock(Player player, Level world, InteractionHand hand, BlockHitResult hit);
    }

    private static final List<Consumer<MinecraftServer>> SERVER_STARTING = new CopyOnWriteArrayList<>();
    private static final List<Consumer<MinecraftServer>> SERVER_TICK = new CopyOnWriteArrayList<>();
    private static final List<BiConsumer<ServerPlayer, MinecraftServer>> PLAYER_JOIN = new CopyOnWriteArrayList<>();
    private static final List<Consumer<ServerPlayer>> PLAYER_DISCONNECT = new CopyOnWriteArrayList<>();
    private static final List<BlockBreakHandler> BLOCK_BREAK = new CopyOnWriteArrayList<>();
    private static final List<UseBlockHandler> USE_BLOCK = new CopyOnWriteArrayList<>();
    private static final List<BiConsumer<ServerPlayer, String>> CHAT = new CopyOnWriteArrayList<>();
    private static final List<Consumer<CommandDispatcher<CommandSourceStack>>> COMMANDS = new CopyOnWriteArrayList<>();

    private static boolean wired = false;

    //? if forge && <26.4 {
    /*private static void ensureForgeCommands(MinecraftServer srv) {
        if (srv == null) return;
        CommandDispatcher<CommandSourceStack> disp = srv.getCommands().getDispatcher();
        if (disp.getRoot().getChild("burmalda") == null) {
            for (Consumer<CommandDispatcher<CommandSourceStack>> h : COMMANDS) h.accept(disp);
            for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
                srv.getCommands().sendCommands(sp);
            }
        }
    }
    *///? }

    public static void onServerStarting(Consumer<MinecraftServer> h) { SERVER_STARTING.add(h); }
    public static void onServerTick(Consumer<MinecraftServer> h) { SERVER_TICK.add(h); }
    public static void onPlayerJoin(BiConsumer<ServerPlayer, MinecraftServer> h) { PLAYER_JOIN.add(h); }
    public static void onPlayerDisconnect(Consumer<ServerPlayer> h) { PLAYER_DISCONNECT.add(h); }
    public static void onBlockBreak(BlockBreakHandler h) { BLOCK_BREAK.add(h); }
    public static void onUseBlock(UseBlockHandler h) { USE_BLOCK.add(h); }
    public static void onChat(BiConsumer<ServerPlayer, String> h) { CHAT.add(h); }
    public static void onRegisterCommands(Consumer<CommandDispatcher<CommandSourceStack>> h) { COMMANDS.add(h); }

    public static void fireChat(ServerPlayer sender, String msg) {
        for (BiConsumer<ServerPlayer, String> h : CHAT) h.accept(sender, msg);
    }

    public static Path gameDir() {
        //? if fabric {
        return net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir();
        //? } elif forge {
        /*return net.minecraftforge.fml.loading.FMLPaths.GAMEDIR.get();
        *///? } elif neoforge {
        /*return net.neoforged.fml.loading.FMLPaths.GAMEDIR.get();
        *///? }
    }

    public static Path configDir() {
        //? if fabric {
        return net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir();
        //? } elif forge {
        /*return net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get();
        *///? } elif neoforge {
        /*return net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get();
        *///? }
    }

    public static void wirePlatformEvents() {
        if (wired) return;
        wired = true;
        //? if fabric {
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTING.register(s -> {
            for (Consumer<MinecraftServer> h : SERVER_STARTING) h.accept(s);
        });
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(s -> {
            for (Consumer<MinecraftServer> h : SERVER_TICK) h.accept(s);
        });
        net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            //? if >=1.18.2 {
            ServerPlayer sp = handler.getPlayer();
            //? } else {
            /*ServerPlayer sp = handler.player;
            *///? }
            for (BiConsumer<ServerPlayer, MinecraftServer> h : PLAYER_JOIN) h.accept(sp, server);
        });
        net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            //? if >=1.18.2 {
            ServerPlayer sp = handler.getPlayer();
            //? } else {
            /*ServerPlayer sp = handler.player;
            *///? }
            for (Consumer<ServerPlayer> h : PLAYER_DISCONNECT) h.accept(sp);
        });
        net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, be) -> {
            for (BlockBreakHandler h : BLOCK_BREAK) h.onBlockBreak(world, player, pos, state);
        });
        net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            for (UseBlockHandler h : USE_BLOCK) {
                if (h.onUseBlock(player, world, hand, hit)) {
                    return net.minecraft.world.InteractionResult.FAIL;
                }
            }
            return net.minecraft.world.InteractionResult.PASS;
        });
        //? if >=1.19.2 {
        net.fabricmc.fabric.api.message.v1.ServerMessageEvents.CHAT_MESSAGE.register((message, sender, params) -> {
            //? if >=1.19.3 {
            fireChat(sender, message.signedContent());
            //? } else {
            /*fireChat(sender, message.signedContent().plain());
            *///? }
        });
        net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback.EVENT.register((disp, ra, env) -> {
            for (Consumer<CommandDispatcher<CommandSourceStack>> h : COMMANDS) h.accept(disp);
        });
        //? } else {
        /*net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback.EVENT.register((disp, dedicated) -> {
            for (Consumer<CommandDispatcher<CommandSourceStack>> h : COMMANDS) h.accept(disp);
        });
        *///? }
        //? } elif forge && >=1.21.6 {
        /*net.minecraftforge.event.server.ServerStartingEvent.BUS.addListener(e -> {
            //? if <26.4 {
            ensureForgeCommands(e.getServer());
            //? }
            for (Consumer<MinecraftServer> h : SERVER_STARTING) h.accept(e.getServer());
        });
        //? if >=1.21.10 {
        net.minecraftforge.event.TickEvent.ServerTickEvent.Post.BUS.addListener(e -> {
            //? if <26.4 {
            ensureForgeCommands(e.server());
            //? }
            for (Consumer<MinecraftServer> h : SERVER_TICK) h.accept(e.server());
        });
        //? } else {
        net.minecraftforge.event.TickEvent.ServerTickEvent.Post.BUS.addListener(e -> {
            ensureForgeCommands(e.getServer());
            for (Consumer<MinecraftServer> h : SERVER_TICK) h.accept(e.getServer());
        });
        //? }
        net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent.BUS.addListener(e -> {
            if (e.getEntity() instanceof ServerPlayer) {
                ServerPlayer sp = (ServerPlayer) e.getEntity();
                MinecraftServer srv = BurmaldaCompat.server(sp);
                if (srv != null) for (BiConsumer<ServerPlayer, MinecraftServer> h : PLAYER_JOIN) h.accept(sp, srv);
            }
        });
        net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(e -> {
            if (e.getEntity() instanceof ServerPlayer) {
                for (Consumer<ServerPlayer> h : PLAYER_DISCONNECT) h.accept((ServerPlayer) e.getEntity());
            }
        });
        net.minecraftforge.event.level.BlockEvent.BreakEvent.BUS.addListener(e -> {
            if (e.getLevel() instanceof Level) {
                for (BlockBreakHandler h : BLOCK_BREAK) h.onBlockBreak((Level) e.getLevel(), e.getPlayer(), e.getPos(), e.getState());
            }
        });
        net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock.BUS.addListener(e -> {
            for (UseBlockHandler h : USE_BLOCK) {
                if (h.onUseBlock(e.getEntity(), e.getLevel(), e.getHand(), e.getHitVec())) {
                    return true;
                }
            }
            return false;
        });
        net.minecraftforge.event.ServerChatEvent.BUS.addListener(e -> {
            fireChat(e.getPlayer(), e.getRawText());
        });
        net.minecraftforge.event.RegisterCommandsEvent.BUS.addListener(e -> {
            for (Consumer<CommandDispatcher<CommandSourceStack>> h : COMMANDS) h.accept(e.getDispatcher());
        });
        *///? } elif forge {
        /*net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
                net.minecraftforge.eventbus.api.EventPriority.NORMAL, false,
                net.minecraftforge.event.server.ServerStartingEvent.class, e -> {
            ensureForgeCommands(e.getServer());
            for (Consumer<MinecraftServer> h : SERVER_STARTING) h.accept(e.getServer());
        });
        //? if >=1.21 {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
                net.minecraftforge.eventbus.api.EventPriority.NORMAL, false,
                net.minecraftforge.event.TickEvent.ServerTickEvent.Post.class, e -> {
            ensureForgeCommands(e.getServer());
            for (Consumer<MinecraftServer> h : SERVER_TICK) h.accept(e.getServer());
        });
        //? } else {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
                net.minecraftforge.eventbus.api.EventPriority.NORMAL, false,
                net.minecraftforge.event.TickEvent.ServerTickEvent.class, e -> {
            if (e.phase == net.minecraftforge.event.TickEvent.Phase.END) {
                MinecraftServer srv = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
                if (srv != null) {
                    ensureForgeCommands(srv);
                    for (Consumer<MinecraftServer> h : SERVER_TICK) h.accept(srv);
                }
            }
        });
        //? }
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
                net.minecraftforge.eventbus.api.EventPriority.NORMAL, false,
                net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent.class, e -> {
            //? if >=1.19.2 {
            Player pl = e.getEntity();
            //? } else {
            Player pl = e.getPlayer();
            //? }
            if (pl instanceof ServerPlayer) {
                ServerPlayer sp = (ServerPlayer) pl;
                MinecraftServer srv = BurmaldaCompat.server(sp);
                if (srv != null) for (BiConsumer<ServerPlayer, MinecraftServer> h : PLAYER_JOIN) h.accept(sp, srv);
            }
        });
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
                net.minecraftforge.eventbus.api.EventPriority.NORMAL, false,
                net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent.class, e -> {
            //? if >=1.19.2 {
            Player pl = e.getEntity();
            //? } else {
            Player pl = e.getPlayer();
            //? }
            if (pl instanceof ServerPlayer) {
                for (Consumer<ServerPlayer> h : PLAYER_DISCONNECT) h.accept((ServerPlayer) pl);
            }
        });
        //? if >=1.19.2 {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
                net.minecraftforge.eventbus.api.EventPriority.NORMAL, false,
                net.minecraftforge.event.level.BlockEvent.BreakEvent.class, e -> {
            if (e.getLevel() instanceof Level) {
                for (BlockBreakHandler h : BLOCK_BREAK) h.onBlockBreak((Level) e.getLevel(), e.getPlayer(), e.getPos(), e.getState());
            }
        });
        //? } else {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
                net.minecraftforge.eventbus.api.EventPriority.NORMAL, false,
                net.minecraftforge.event.world.BlockEvent.BreakEvent.class, e -> {
            if (e.getWorld() instanceof Level) {
                for (BlockBreakHandler h : BLOCK_BREAK) h.onBlockBreak((Level) e.getWorld(), e.getPlayer(), e.getPos(), e.getState());
            }
        });
        //? }
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
                net.minecraftforge.eventbus.api.EventPriority.NORMAL, false,
                net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock.class, e -> {
            //? if >=1.19.2 {
            Player pl = e.getEntity(); Level lvl = e.getLevel();
            //? } else {
            Player pl = e.getPlayer(); Level lvl = e.getWorld();
            //? }
            for (UseBlockHandler h : USE_BLOCK) {
                if (h.onUseBlock(pl, lvl, e.getHand(), e.getHitVec())) {
                    e.setCanceled(true);
                    return;
                }
            }
        });
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
                net.minecraftforge.eventbus.api.EventPriority.NORMAL, false,
                net.minecraftforge.event.ServerChatEvent.class, e -> {
            //? if >=1.19.2 {
            fireChat(e.getPlayer(), e.getRawText());
            //? } else {
            fireChat(e.getPlayer(), e.getMessage());
            //? }
        });
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
                net.minecraftforge.eventbus.api.EventPriority.NORMAL, false,
                net.minecraftforge.event.RegisterCommandsEvent.class, e -> {
            for (Consumer<CommandDispatcher<CommandSourceStack>> h : COMMANDS) h.accept(e.getDispatcher());
        });
        *///? } elif neoforge {
        /*net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStartingEvent e) -> {
            for (Consumer<MinecraftServer> h : SERVER_STARTING) h.accept(e.getServer());
        });
        //? if >=1.21 {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) -> {
            for (Consumer<MinecraftServer> h : SERVER_TICK) h.accept(e.getServer());
        });
        //? } else {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.TickEvent.ServerTickEvent e) -> {
            if (e.phase == net.neoforged.neoforge.event.TickEvent.Phase.END) {
                for (Consumer<MinecraftServer> h : SERVER_TICK) h.accept(e.getServer());
            }
        });
        //? }
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer) {
                ServerPlayer sp = (ServerPlayer) e.getEntity();
                MinecraftServer srv = BurmaldaCompat.server(sp);
                if (srv != null) for (BiConsumer<ServerPlayer, MinecraftServer> h : PLAYER_JOIN) h.accept(sp, srv);
            }
        });
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer) {
                for (Consumer<ServerPlayer> h : PLAYER_DISCONNECT) h.accept((ServerPlayer) e.getEntity());
            }
        });
        //? if >=26.1 {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.block.BreakBlockEvent e) -> {
            if (e.getLevel() instanceof Level) {
                for (BlockBreakHandler h : BLOCK_BREAK) h.onBlockBreak((Level) e.getLevel(), e.getPlayer(), e.getPos(), e.getState());
            }
        });
        //? } else {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockEvent.BreakEvent e) -> {
            if (e.getLevel() instanceof Level) {
                for (BlockBreakHandler h : BLOCK_BREAK) h.onBlockBreak((Level) e.getLevel(), e.getPlayer(), e.getPos(), e.getState());
            }
        });
        //? }
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) -> {
            for (UseBlockHandler h : USE_BLOCK) {
                if (h.onUseBlock(e.getEntity(), e.getLevel(), e.getHand(), e.getHitVec())) {
                    e.setCanceled(true);
                    return;
                }
            }
        });
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.ServerChatEvent e) -> {
            fireChat(e.getPlayer(), e.getRawText());
        });
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.RegisterCommandsEvent e) -> {
            for (Consumer<CommandDispatcher<CommandSourceStack>> h : COMMANDS) h.accept(e.getDispatcher());
        });
        *///? }
    }
}
