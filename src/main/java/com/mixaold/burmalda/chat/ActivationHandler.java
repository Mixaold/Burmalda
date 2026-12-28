package com.mixaold.burmalda.chat;

import com.mixaold.burmalda.advancement.BurmaldaAdvancements;
import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffManager;
import com.mixaold.burmalda.debuff.solo.SobesedovanieDebuff;
import com.mixaold.burmalda.menu.MenuWhitelist;
import com.mixaold.burmalda.network.BurmaldaNetwork;
import com.mixaold.burmalda.state.BurmaldaState;
import com.mixaold.burmalda.timer.DebuffTimer;
import com.mixaold.burmalda.util.BurmaldaCompat;
import com.mixaold.burmalda.util.BurmaldaLogger;
import com.mixaold.burmalda.util.BurmaldaPlatform;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.*;
import java.util.stream.Collectors;

public class ActivationHandler {

    private static boolean awaitingConfirmation = false;
    private static final Random RANDOM = new Random();

    private static final Set<UUID> pendingPlayers  = new HashSet<>();
    private static final Set<UUID> readyPlayers    = new HashSet<>();
    private static boolean   countdownStarted = false;
    private static int       countdownTicks   = -1;
    private static MinecraftServer pendingServer    = null;
    private static String    pendingActivator = "???";
    private static UUID      activatorUuid    = null;

    public static boolean canManageWhitelist(ServerPlayer p) {
        if (p == null) return false;
        if (BurmaldaCompat.isGamemasterOp(p)) return true;
        if (p.getUUID().equals(activatorUuid)) return true;
        return pendingActivator != null && pendingActivator.equals(p.getName().getString());
    }

    public static boolean canUseMenu(ServerPlayer p) {
        if (p == null) return false;
        if (canManageWhitelist(p)) return true;
        return MenuWhitelist.contains(p.getName().getString());
    }

    private static final Map<UUID, Long> pendingGreetings = new HashMap<>();

    private static final String[] MEME_PHRASE_KEYS = {
            "burmalda.chat.phrase.0", "burmalda.chat.phrase.1", "burmalda.chat.phrase.2",
            "burmalda.chat.phrase.3", "burmalda.chat.phrase.4", "burmalda.chat.phrase.5",
            "burmalda.chat.phrase.6", "burmalda.chat.phrase.7", "burmalda.chat.phrase.8",
            "burmalda.chat.phrase.9"
    };

    public static void register() {
        BurmaldaPlatform.onServerStarting(server -> pendingGreetings.clear());

        BurmaldaPlatform.onChat((sender, content) -> {
            MinecraftServer server = BurmaldaCompat.server(sender);
            if (server == null) return;

            server.execute(() -> SobesedovanieDebuff.handleChat(sender));

            server.execute(() -> {
                Debuff solo = DebuffManager.getActiveDebuff(sender.getUUID());
                if (solo != null) solo.onChat(sender, content, server);
                Debuff grp = DebuffManager.getActiveGroupDebuff();
                if (grp != null) grp.onChat(sender, content, server);
            });

            if (content.equalsIgnoreCase("start") || content.equalsIgnoreCase("\u043f\u043e\u0448\u043b\u0430 \u0432\u043e\u0437\u043d\u044f")) {
                awaitingConfirmation = true;
                server.execute(() -> BurmaldaCompat.broadcast(server, BurmaldaCompat.tr("burmalda.chat.confirm_prompt"), false));
                return;
            }

            if (awaitingConfirmation && (content.equalsIgnoreCase("burmalda") || content.equalsIgnoreCase("\u0431\u0443\u0440\u043c\u0430\u043b\u0434\u0430"))) {
                BurmaldaState state = BurmaldaState.getServerState(server);
                if (!state.modActive) {
                    awaitingConfirmation = false;
                    pendingActivator = sender.getName().getString();
                    activatorUuid = sender.getUUID();
                    openGuideForAll(server);
                    BurmaldaLogger.info("Guide opened by " + pendingActivator);
                } else {
                    awaitingConfirmation = false;
                    BurmaldaCompat.sendMsg(sender, BurmaldaCompat.lit("\u00a7c[Burmalda] ").append(BurmaldaCompat.tr("burmalda.chat.already_active")), false);
                }
            }
        });

        BurmaldaPlatform.onServerTick(server -> {
            if (countdownTicks > 0) {
                countdownTicks--;
                if (countdownTicks == 0) {
                    doStartMod(server);
                }
            }
            if (!pendingGreetings.isEmpty()) {
                long now = System.currentTimeMillis();
                Iterator<Map.Entry<UUID, Long>> it = pendingGreetings.entrySet().iterator();
                while (it.hasNext()) {
                    Map.Entry<UUID, Long> entry = it.next();
                    if (now >= entry.getValue()) {
                        ServerPlayer gp = server.getPlayerList().getPlayer(entry.getKey());
                        if (gp != null) sendMixaoldGreeting(gp);
                        it.remove();
                    }
                }
            }
        });

        BurmaldaPlatform.onPlayerJoin((player, server) ->
                pendingGreetings.put(player.getUUID(), System.currentTimeMillis() + 2000L));

        BurmaldaPlatform.onRegisterCommands(dispatcher ->
                dispatcher.register(Commands.literal("burmalda_start")
                        .executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getEntity() instanceof ServerPlayer ? (ServerPlayer) ctx.getSource().getEntity() : null;
                            requestActivation(ctx.getSource().getServer(), p != null ? p.getName().getString() : "Server");
                            return 1;
                        })));

        BurmaldaPlatform.onPlayerDisconnect(player -> {
            UUID uuid = player.getUUID();
            pendingGreetings.remove(uuid);
            pendingPlayers.remove(uuid);
            readyPlayers.remove(uuid);
            MinecraftServer srv = BurmaldaCompat.server(player);
            if (!pendingPlayers.isEmpty() && readyPlayers.containsAll(pendingPlayers)
                    && !countdownStarted && pendingServer != null && srv != null) {
                beginCountdown(srv);
            }
        });
    }

    public static void onPlayerReady(ServerPlayer player) {
        if (pendingServer == null || countdownStarted) return;
        readyPlayers.add(player.getUUID());

        String readyStr = readyPlayers.stream()
                .map(uuid -> {
                    ServerPlayer p = pendingServer.getPlayerList().getPlayer(uuid);
                    return p != null ? p.getName().getString() : null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.joining(","));

        for (ServerPlayer p : pendingServer.getPlayerList().getPlayers()) {
            BurmaldaNetwork.sendReadyUpdate(p, readyStr);
        }

        if (readyPlayers.containsAll(pendingPlayers)) {
            beginCountdown(pendingServer);
        }
    }

    public static void onPlayerCancel(MinecraftServer server) {
        if (pendingServer == null || countdownStarted) return;

        pendingPlayers.clear();
        readyPlayers.clear();
        countdownStarted = false;
        countdownTicks   = -1;
        pendingServer    = null;
        awaitingConfirmation = false;

        BurmaldaCompat.broadcast(server, BurmaldaCompat.lit("\u00a7c[Burmalda] ").append(BurmaldaCompat.tr("burmalda.chat.cancelled")), false);

        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            BurmaldaNetwork.sendGuideCancelled(p);
        }
        BurmaldaLogger.info("Guide cancelled by a player");
    }

    public static void requestActivation(MinecraftServer server, String activatorName) {
        BurmaldaState state = BurmaldaState.getServerState(server);
        if (state.modActive) {
            BurmaldaCompat.broadcast(server, BurmaldaCompat.lit("\u00a7c[Burmalda] ").append(BurmaldaCompat.tr("burmalda.chat.already_active")), false);
            return;
        }
        awaitingConfirmation = false;
        pendingActivator = activatorName;
        openGuideForAll(server);
        BurmaldaLogger.info("Guide opened via click/command by " + activatorName);
    }

    private static void openGuideForAll(MinecraftServer server) {
        pendingPlayers.clear();
        readyPlayers.clear();
        countdownStarted = false;
        countdownTicks   = -1;
        pendingServer    = server;

        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        boolean solo = players.size() == 1;

        for (ServerPlayer p : players) pendingPlayers.add(p.getUUID());

        String playersStr = solo ? "" : players.stream()
                .map(p -> p.getName().getString())
                .collect(Collectors.joining(","));

        for (ServerPlayer p : players) {
            BurmaldaNetwork.sendGuideOpen(p, solo, playersStr);
        }
    }

    private static void beginCountdown(MinecraftServer server) {
        if (countdownStarted) return;
        countdownStarted = true;
        countdownTicks   = 100;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            BurmaldaNetwork.sendStartCountdown(p);
        }
        BurmaldaLogger.info("Guide confirmed - mod starts in 5 s");
    }

    private static void doStartMod(MinecraftServer server) {
        BurmaldaState state = BurmaldaState.getServerState(server);
        if (state.modActive) return;

        DebuffManager.onModStart(server);

        state.modActive    = true;
        state.ticksInCycle = 0;
        state.setDirty();

        String phraseKey = MEME_PHRASE_KEYS[RANDOM.nextInt(MEME_PHRASE_KEYS.length)];
        BurmaldaCompat.broadcast(server,
                BurmaldaCompat.lit("\u00a7a[Burmalda] \u00a7f").append(BurmaldaCompat.tr("burmalda.chat.started"))
                        .append(BurmaldaCompat.lit(" \u00a77")).append(BurmaldaCompat.tr(phraseKey)), false);

        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            BurmaldaAdvancements.trigger(p, BurmaldaAdvancements.MOD_STARTED);
            BurmaldaAdvancements.trigger(p, BurmaldaAdvancements.WELCOME);
            BurmaldaNetwork.sendModActivated(p, pendingActivator);
        }

        DebuffTimer.schedulePendingAssign();
        BurmaldaLogger.info("Mod activated (via guide) by " + pendingActivator);

        pendingPlayers.clear();
        readyPlayers.clear();
        countdownStarted = false;
        countdownTicks   = -1;
        pendingServer    = null;
    }

    private static void sendMixaoldGreeting(ServerPlayer player) {
        MutableComponent authorLink = BurmaldaCompat.lit("Mixaold").withStyle(s -> s
                .withColor(TextColor.fromRgb(0x55AAFF))
                .withBold(true)
                .withUnderlined(true)
                .withClickEvent(BurmaldaCompat.openUrlClick("https://www.youtube.com/@MIXAOLD")));

        MutableComponent phrase = BurmaldaCompat.tr("burmalda.chat.greeting.phrase").withStyle(s -> s
                .withClickEvent(BurmaldaCompat.runCommandClick("/burmalda_start")));

        Component msg = BurmaldaCompat.lit("\u00a77[")
                .append(authorLink)
                .append(BurmaldaCompat.lit("\u00a77] \u00a7f"))
                .append(BurmaldaCompat.tr("burmalda.chat.greeting.before"))
                .append(phrase)
                .append(BurmaldaCompat.tr("burmalda.chat.greeting.after"));

        BurmaldaCompat.sendMsg(player, msg, false);
    }
}
