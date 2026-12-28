package com.mixaold.burmalda;

import com.mixaold.burmalda.advancement.BurmaldaAdvancements;
import com.mixaold.burmalda.advancement.BurmaldaEventCriterion;
import com.mixaold.burmalda.chat.ActivationHandler;
import com.mixaold.burmalda.command.DebuffCommand;
import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffManager;
import com.mixaold.burmalda.debuff.DebuffRegistry;
import com.mixaold.burmalda.debuff.group.MagazinZakrytDebuff;
import com.mixaold.burmalda.debuff.group.YashchikPandoryDebuff;
import com.mixaold.burmalda.debuff.solo.DoprosDebuff;
import com.mixaold.burmalda.debuff.solo.NetDebuff;
import com.mixaold.burmalda.network.BurmaldaNetwork;
import com.mixaold.burmalda.state.BurmaldaState;
import com.mixaold.burmalda.timer.DebuffTimer;
import com.mixaold.burmalda.util.BurmaldaCompat;
import com.mixaold.burmalda.util.BurmaldaLogger;
import com.mixaold.burmalda.util.BurmaldaPlatform;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

//? if fabric {
public class BurmaldaMod implements net.fabricmc.api.ModInitializer {
    public static final String MOD_ID = "burmalda";

    @Override
    public void onInitialize() {
        initCommon();
    }
//? } elif forge {
/*@net.minecraftforge.fml.common.Mod("burmalda")
public class BurmaldaMod {
    public static final String MOD_ID = "burmalda";

    //? if >=1.21.4 {
    public BurmaldaMod(net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext ctx) {
        registerForgeCriterion(ctx);
        initCommon();
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT) {
            BurmaldaClient.initForge(ctx);
        }
    }
    //? } else {
    public BurmaldaMod() {
        //? if >=1.21 {
        registerForgeCriterionLegacy();
        //? }
        initCommon();
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT) {
            BurmaldaClient.initForgeLegacy();
        }
    }
    //? }

    //? if >=26.2 {
    private static void registerForgeCriterion(net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext ctx) {
        net.minecraftforge.registries.DeferredRegister<net.minecraft.advancements.triggers.CriterionTrigger<?>> reg =
                net.minecraftforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.TRIGGER_TYPE, MOD_ID);
        BurmaldaEventCriterion crit = new BurmaldaEventCriterion();
        BurmaldaAdvancements.EVENT = crit;
        reg.register("event", () -> crit);
        reg.register(ctx.getModBusGroup());
    }
    //? } elif >=1.21.6 {
    private static void registerForgeCriterion(net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext ctx) {
        net.minecraftforge.registries.DeferredRegister<net.minecraft.advancements.CriterionTrigger<?>> reg =
                net.minecraftforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.TRIGGER_TYPE, MOD_ID);
        BurmaldaEventCriterion crit = new BurmaldaEventCriterion();
        BurmaldaAdvancements.EVENT = crit;
        reg.register("event", () -> crit);
        reg.register(ctx.getModBusGroup());
    }
    //? } elif >=1.21.4 {
    private static void registerForgeCriterion(net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext ctx) {
        net.minecraftforge.registries.DeferredRegister<net.minecraft.advancements.CriterionTrigger<?>> reg =
                net.minecraftforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.TRIGGER_TYPE, MOD_ID);
        BurmaldaEventCriterion crit = new BurmaldaEventCriterion();
        BurmaldaAdvancements.EVENT = crit;
        reg.register("event", () -> crit);
        reg.register(ctx.getModEventBus());
    }
    //? } elif >=1.21 {
    private static void registerForgeCriterionLegacy() {
        net.minecraftforge.registries.DeferredRegister<net.minecraft.advancements.CriterionTrigger<?>> reg =
                net.minecraftforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.TRIGGER_TYPE, MOD_ID);
        BurmaldaEventCriterion crit = new BurmaldaEventCriterion();
        BurmaldaAdvancements.EVENT = crit;
        reg.register("event", () -> crit);
        reg.register(net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus());
    }
    //? }
*///? } elif neoforge {
/*@net.neoforged.fml.common.Mod("burmalda")
public class BurmaldaMod {
    public static final String MOD_ID = "burmalda";

    public BurmaldaMod(net.neoforged.bus.api.IEventBus modBus) {
        //? if >=26.2 {
        net.neoforged.neoforge.registries.DeferredRegister<net.minecraft.advancements.triggers.CriterionTrigger<?>> reg =
                net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.TRIGGER_TYPE, MOD_ID);
        BurmaldaEventCriterion crit = new BurmaldaEventCriterion();
        BurmaldaAdvancements.EVENT = crit;
        reg.register("event", () -> crit);
        reg.register(modBus);
        //? } elif >=1.21 {
        net.neoforged.neoforge.registries.DeferredRegister<net.minecraft.advancements.CriterionTrigger<?>> reg =
                net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.TRIGGER_TYPE, MOD_ID);
        BurmaldaEventCriterion crit = new BurmaldaEventCriterion();
        BurmaldaAdvancements.EVENT = crit;
        reg.register("event", () -> crit);
        reg.register(modBus);
        //? }
        BurmaldaNetwork.registerNeoForge(modBus);
        initCommon();
        //? if >=1.21.9 {
        if (net.neoforged.fml.loading.FMLEnvironment.getDist() == net.neoforged.api.distmarker.Dist.CLIENT) {
        //? } else {
        if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT) {
        //? }
            BurmaldaClient.initNeoForge(modBus);
        }
    }
*///? }

    public static void initCommon() {
        BurmaldaLogger.init(BurmaldaPlatform.gameDir());
        BurmaldaLogger.info("Initializing Burmalda mod...");

        BurmaldaPlatform.wirePlatformEvents();
        DebuffRegistry.register();
        BurmaldaAdvancements.register();
        BurmaldaNetwork.registerServer();
        DebuffTimer.register();
        ActivationHandler.register();
        DebuffCommand.register();

        registerContainerBlock();
        registerPlayerJoin();
        registerBlockBreak();

        BurmaldaLogger.info("Burmalda mod initialized. " +
                DebuffRegistry.getSoloDebuffs().size() + " solo + " +
                DebuffRegistry.getGroupDebuffs().size() + " group debuffs loaded.");
    }

    private static void registerPlayerJoin() {
        BurmaldaPlatform.onPlayerJoin((player, server) ->
                server.execute(() -> {
                    if (BurmaldaState.getServerState(server).modActive) {
                        BurmaldaAdvancements.trigger(player, BurmaldaAdvancements.WELCOME);
                    }
                    DebuffManager.tryAddToObshchaga(server, player);
                }));

        BurmaldaPlatform.onPlayerDisconnect(DebuffManager::onPlayerDisconnect);
    }

    private static void registerBlockBreak() {
        BurmaldaPlatform.onBlockBreak((world, player, pos, state) -> {
            if (BurmaldaCompat.isClientSide(world)) return;
            if (!(player instanceof ServerPlayer)) return;
            ServerPlayer sp = (ServerPlayer) player;
            DebuffManager.onPlayerBlockBreak(sp, pos, state);
            YashchikPandoryDebuff.handleBreak(pos, sp, BurmaldaCompat.server(sp));
        });
    }

    private static void registerContainerBlock() {
        BurmaldaPlatform.onUseBlock((player, world, hand, hitResult) -> {
            if (BurmaldaCompat.isClientSide(world)) return false;
            if (!MagazinZakrytDebuff.containersBlocked) return false;
            BlockState blockState = world.getBlockState(hitResult.getBlockPos());
            if (blockState.getMenuProvider(world, hitResult.getBlockPos()) != null) {
                if (player instanceof ServerPlayer) {
                    BurmaldaCompat.sendMsg((ServerPlayer) player,
                            BurmaldaCompat.tr("burmalda.chat.magazin_zakryt.blocked", "\u00a7c[Store Closed] \u00a7fClosed. Come back tomorrow."), true);
                }
                return true;
            }
            return false;
        });

        BurmaldaPlatform.onUseBlock((player, world, hand, hitResult) -> {
            if (BurmaldaCompat.isClientSide(world)) return false;
            if (!(player instanceof ServerPlayer)) return false;
            ServerPlayer sp = (ServerPlayer) player;
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof BlockItem) {
                Debuff d = DebuffManager.getActiveDebuff(sp.getUUID());
                if (d instanceof NetDebuff) ((NetDebuff) d).triggerExternal();
            }
            return false;
        });

        BurmaldaPlatform.onUseBlock((player, world, hand, hitResult) -> {
            if (BurmaldaCompat.isClientSide(world)) return false;
            if (player instanceof ServerPlayer) {
                ServerPlayer sp = (ServerPlayer) player;
                return YashchikPandoryDebuff.handleUse(hitResult.getBlockPos(), sp, BurmaldaCompat.server(sp));
            }
            return false;
        });

        BurmaldaPlatform.onUseBlock((player, world, hand, hitResult) -> {
            if (BurmaldaCompat.isClientSide(world)) return false;
            if (player instanceof ServerPlayer) {
                return DoprosDebuff.handleUse(hitResult.getBlockPos(), (ServerPlayer) player);
            }
            return false;
        });
    }
}
