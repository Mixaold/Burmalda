package com.mixaold.burmalda.debuff.solo;

import com.mixaold.burmalda.util.BurmaldaCompat;

import com.mixaold.burmalda.debuff.Debuff;
import com.mixaold.burmalda.debuff.DebuffType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.BlastFurnaceMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.SmokerMenu;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class KorpPismoDebuff extends Debuff {

    private static final int INTERVAL = 800;
    private Component lastAction = action("standby", "was in standby mode");

    public KorpPismoDebuff() {
        super("korp_pismo", "Corporate Email",
                "Official email to all players about your actions",
                DebuffType.SOLO);
    }

    /** Localized action phrase — Russian via ru_ru.json, English fallback baked in. */
    private static Component action(String suffix, String fallback) {
        return BurmaldaCompat.tr("burmalda.chat.korp_pismo.action." + suffix, fallback);
    }

    @Override
    public void onStart(ServerPlayer player) {
        lastAction = action("standby", "was in standby mode");
    }

    @Override
    public void onPlayerTick(ServerPlayer player, int ticksActive) {
        net.minecraft.world.inventory.AbstractContainerMenu sh = player.containerMenu;
        if (!(sh instanceof InventoryMenu)) {
            if (sh instanceof CraftingMenu) lastAction = action("crafting", "was crafting");
            else if (sh instanceof FurnaceMenu
                  || sh instanceof BlastFurnaceMenu
                  || sh instanceof SmokerMenu) lastAction = action("smelting", "was smelting ore");
            else if (sh instanceof EnchantmentMenu) lastAction = action("enchanting", "was enchanting items");
            else if (sh instanceof AnvilMenu) lastAction = action("anvil", "was repairing or renaming");
            else if (sh instanceof BrewingStandMenu) lastAction = action("brewing", "was brewing potions");
            else lastAction = action("chest", "was examining chest contents");
        } else if (player.isUsingItem()) lastAction = action("eating", "was consuming food");
        else if (player.isInLava()) lastAction = action("lava", "was making contact with lava");
        else if (player.isInWater()) lastAction = action("water", "was performing aquatic procedures");
        else if (player.isShiftKeyDown()) lastAction = action("sneaking", "was conducting reconnaissance activities");
        else if (Math.abs(player.getDeltaMovement().x) > 0.05 || Math.abs(player.getDeltaMovement().z) > 0.05)
            lastAction = action("moving", "was performing locomotion");
        else lastAction = action("standby", "was in standby mode");

        if (ticksActive % INTERVAL != 0) return;

        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        BurmaldaCompat.broadcast(com.mixaold.burmalda.util.BurmaldaCompat.server(player), 
                BurmaldaCompat.tr("burmalda.chat.korp_pismo.email",
                        "§3[Corp.Mail] §fDear colleagues, I hereby inform you that at %s %s %s. Please take note.",
                        time, player.getName().getString(), lastAction),
                false);
    }
}
