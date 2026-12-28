package com.mixaold.burmalda.advancement;

import com.mixaold.burmalda.util.BurmaldaCompat;
//? if >=26.2 {
/*import net.minecraft.advancements.triggers.CriteriaTriggers;
*///? } else {
import net.minecraft.advancements.CriteriaTriggers;
//? }
import net.minecraft.server.level.ServerPlayer;

public class BurmaldaAdvancements {

    public static BurmaldaEventCriterion EVENT;

    public static final String MOD_STARTED             = "mod_started";
    public static final String BOMBA_EXPLODE           = "bomba_explode";
    public static final String HOT_POTATO              = "hot_potato";
    public static final String OBSHCHAGA_LINKED        = "obshchaga_linked";
    public static final String CYCLE_SURVIVED          = "cycle_survived";
    public static final String LIGHTNING_HIT           = "lightning_hit";
    public static final String ANTIGRAVITY_LAUNCH      = "antigravity_launch";
    public static final String KLEPTO_VICTIM           = "klepto_victim";
    public static final String SHAHED_SURVIVED         = "shahed_survived";
    public static final String SHAHED_ACE              = "shahed_ace";
    public static final String ZOOPARK_WITHER_SURVIVED = "zoopark_wither_survived";
    public static final String DEMBEL                  = "dembel";
    public static final String COMMANDER_TOUCHED       = "commander_touched";
    public static final String PANDORA_OPENED          = "pandora_opened";
    public static final String DOPROS_DOOR             = "dopros_door";
    public static final String WELCOME                 = "welcome";

    public static void register() {
        //? if fabric && >=1.20.4 {
        EVENT = net.minecraft.core.Registry.register(
                net.minecraft.core.registries.BuiltInRegistries.TRIGGER_TYPES,
                BurmaldaCompat.id("burmalda", "event"),
                new BurmaldaEventCriterion());
        //? } elif <=1.16.5 {
        /*EVENT = registerReflect(new BurmaldaEventCriterion());
        *///? } elif fabric || <=1.20.4 {
        /*EVENT = CriteriaTriggers.register(
                //? if >=1.20.4 {
                "burmalda:event",
                //? }
                new BurmaldaEventCriterion());
        *///? } else {
        /*// Registered via DeferredRegister on Forge/NeoForge >=1.21
        *///? }
    }

    //? if <=1.16.5 {
    /*private static BurmaldaEventCriterion registerReflect(BurmaldaEventCriterion trigger) {
        try {
            for (java.lang.reflect.Method m : CriteriaTriggers.class.getDeclaredMethods()) {
                if (java.lang.reflect.Modifier.isStatic(m.getModifiers())
                        && m.getParameterCount() == 1
                        && net.minecraft.advancements.CriterionTrigger.class.isAssignableFrom(m.getParameterTypes()[0])) {
                    m.setAccessible(true);
                    m.invoke(null, trigger);
                    return trigger;
                }
            }
        } catch (Throwable ignored) {}
        return trigger;
    }
    *///? }

    public static void trigger(ServerPlayer player, String event) {
        if (EVENT != null && player != null) {
            try {
                EVENT.trigger(player, event);
            } catch (Throwable ignored) {}
        }
    }
}
