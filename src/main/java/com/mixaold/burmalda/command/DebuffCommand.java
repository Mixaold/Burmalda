package com.mixaold.burmalda.command;

import com.mixaold.burmalda.chat.ActivationHandler;
import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffManager;
import com.mixaold.burmalda.debuff.DebuffRegistry;
import com.mixaold.burmalda.menu.MenuWhitelist;
import com.mixaold.burmalda.network.BurmaldaNetwork;
import com.mixaold.burmalda.util.BurmaldaCompat;
import com.mixaold.burmalda.util.BurmaldaPlatform;
//? if >=26.4 {
/*import net.minecraft.commands.arguments.StringArgument;
*///? } else {
import com.mojang.brigadier.arguments.StringArgumentType;
//? }
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public class DebuffCommand {

    public static void register() {
        BurmaldaPlatform.onRegisterCommands(dispatcher ->
                dispatcher.register(
                        Commands.literal("burmalda")
                                .then(Commands.literal("list").executes(DebuffCommand::listDebuffs))
                                .then(Commands.literal("trigger")
                                        //? if >=26.4 {
                                        /*.then(Commands.argument("id", StringArgument.word())
                                        *///? } else {
                                        .then(Commands.argument("id", StringArgumentType.word())
                                        //? }
                                                .executes(DebuffCommand::triggerDebuff)))
                                .then(Commands.literal("next").executes(DebuffCommand::nextDebuff))
                                .then(Commands.literal("repeat").executes(DebuffCommand::repeatDebuff))
                                .then(Commands.literal("reset").executes(DebuffCommand::resetMod))
                                .then(Commands.literal("menu").executes(DebuffCommand::openMenu))
                ));
    }

    private static void sendFeedback(CommandSourceStack src, Component msg) {
        //? if >=1.19.4 {
        src.sendSuccess(() -> msg, false);
        //? } else {
        /*src.sendSuccess(msg, false);
        *///? }
    }

    private static ServerPlayer playerOf(CommandSourceStack src) {
        if (src.getEntity() instanceof ServerPlayer) return (ServerPlayer) src.getEntity();
        List<ServerPlayer> ps = src.getServer().getPlayerList().getPlayers();
        return ps.isEmpty() ? null : ps.get(0);
    }

    private static int listDebuffs(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack src = ctx.getSource();
        List<Debuff> solo = DebuffRegistry.getSoloDebuffs();
        List<Debuff> group = DebuffRegistry.getGroupDebuffs();

        sendFeedback(src, BurmaldaCompat.lit("\u00a76=== SOLO (" + solo.size() + ") ==="));
        for (Debuff d : solo) {
            sendFeedback(src, BurmaldaCompat.lit("\u00a7e" + d.getId() + " \u00a77- " + d.getName()));
        }
        sendFeedback(src, BurmaldaCompat.lit("\u00a7d=== GROUP (" + group.size() + ") ==="));
        for (Debuff d : group) {
            sendFeedback(src, BurmaldaCompat.lit("\u00a7d" + d.getId() + " \u00a77- " + d.getName()));
        }
        return 1;
    }

    private static int triggerDebuff(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack src = ctx.getSource();
        //? if >=26.4 {
        /*String id = StringArgument.getString(ctx, "id");
        *///? } else {
        String id = StringArgumentType.getString(ctx, "id");
        //? }

        Debuff solo = DebuffRegistry.getSoloById(id);
        if (solo != null) {
            ServerPlayer player = playerOf(src);
            if (player == null) { src.sendFailure(BurmaldaCompat.lit("Requires a player")); return 0; }
            DebuffManager.forceAssignSolo(src.getServer(), player, solo);
            sendFeedback(src, BurmaldaCompat.lit("\u00a7aApplied: \u00a7e" + solo.getName()));
            return 1;
        }

        Debuff group = DebuffRegistry.getGroupById(id);
        if (group != null) {
            DebuffManager.forceAssignGroup(src.getServer(), group);
            sendFeedback(src, BurmaldaCompat.lit("\u00a7aGroup started: \u00a7d" + group.getName()));
            return 1;
        }

        src.sendFailure(BurmaldaCompat.lit("Debuff not found: " + id + " - use /burmalda list"));
        return 0;
    }

    private static int nextDebuff(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack src = ctx.getSource();
        ServerPlayer player = playerOf(src);
        if (player == null) { src.sendFailure(BurmaldaCompat.lit("Requires a player")); return 0; }

        Debuff current = DebuffManager.getActiveDebuff(player.getUUID());
        List<Debuff> all = DebuffRegistry.getSoloDebuffs();
        if (all.isEmpty()) return 0;

        int idx = -1;
        if (current != null) {
            for (int i = 0; i < all.size(); i++) {
                if (all.get(i).getId().equals(current.getId())) { idx = i; break; }
            }
        }
        int nextIdx = (idx + 1) % all.size();
        Debuff next = all.get(nextIdx);
        DebuffManager.forceAssignSolo(src.getServer(), player, next);
        sendFeedback(src, BurmaldaCompat.lit("\u00a7aNext: \u00a7e" + next.getName() + " \u00a77(" + (nextIdx + 1) + "/" + all.size() + ")"));
        return 1;
    }

    private static int repeatDebuff(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack src = ctx.getSource();
        ServerPlayer player = playerOf(src);
        if (player == null) { src.sendFailure(BurmaldaCompat.lit("Requires a player")); return 0; }

        Debuff current = DebuffManager.getActiveDebuff(player.getUUID());
        if (current == null) { src.sendFailure(BurmaldaCompat.lit("No active debuff")); return 0; }

        DebuffManager.forceAssignSolo(src.getServer(), player, current);
        sendFeedback(src, BurmaldaCompat.lit("\u00a7aRepeat: \u00a7e" + current.getName()));
        return 1;
    }

    private static int openMenu(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack src = ctx.getSource();
        ServerPlayer player = playerOf(src);
        if (player == null) { src.sendFailure(BurmaldaCompat.lit("Requires a player")); return 0; }
        if (!ActivationHandler.canUseMenu(player)) {
            src.sendFailure(BurmaldaCompat.tr("burmalda.menu.noperm", "No permission to open Burmalda menu."));
            return 0;
        }
        boolean canManage = ActivationHandler.canManageWhitelist(player);
        BurmaldaNetwork.sendOpenMenu(player, canManage, MenuWhitelist.csv());
        return 1;
    }

    private static int resetMod(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack src = ctx.getSource();
        DebuffManager.forceReset(src.getServer());
        sendFeedback(src, BurmaldaCompat.tr("burmalda.chat.reset", "\u00a7aMod reset. All debuffs cleared."));
        return 1;
    }
}
