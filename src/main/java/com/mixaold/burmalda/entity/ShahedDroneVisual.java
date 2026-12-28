package com.mixaold.burmalda.entity;

import com.mixaold.burmalda.util.BurmaldaCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

//? if >=1.20.1 {
import com.mixaold.burmalda.mixin.BlockDisplayStateInvoker;
import com.mixaold.burmalda.mixin.DisplayTransformInvoker;
import com.mojang.math.Transformation;
import net.minecraft.util.Brightness;
import net.minecraft.world.entity.Display;
import org.joml.Quaternionf;
import org.joml.Vector3f;
//? } else {
/*import com.mixaold.burmalda.mixin.ArmorStandMarkerInvoker;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
*///? }

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Quadcopter visual for an invisible Shahed carrier.
 * Uses vanilla BlockDisplay entities on >=1.20.1 and invisible marker ArmorStands wearing blocks on <=1.19.2.
 */
public final class ShahedDroneVisual {
    private ShahedDroneVisual() {}

    private static final Map<Integer, List<UUID>> PARTS = new HashMap<>();

    private static final class Part {
        final float ox, oy, oz, sx, sy, sz;
        final Block block;
        final boolean spin;
        Part(float ox, float oy, float oz, float sx, float sy, float sz, Block block, boolean spin) {
            this.ox = ox; this.oy = oy; this.oz = oz;
            this.sx = sx; this.sy = sy; this.sz = sz;
            this.block = block; this.spin = spin;
        }
    }

    private static final Part[] LAYOUT = {
        new Part(0f, 0f, 0f, 0.45f, 0.16f, 0.45f, Blocks.POLISHED_BLACKSTONE, false),
        new Part(0f, -0.12f, 0f, 0.14f, 0.10f, 0.14f, com.mixaold.burmalda.util.BurmaldaCompat.concrete(net.minecraft.world.item.DyeColor.LIME), false),
        new Part( 0.38f, 0.02f,  0.38f, 0.18f, 0.14f, 0.18f, Blocks.POLISHED_BLACKSTONE, false),
        new Part(-0.38f, 0.02f,  0.38f, 0.18f, 0.14f, 0.18f, Blocks.POLISHED_BLACKSTONE, false),
        new Part( 0.38f, 0.02f, -0.38f, 0.18f, 0.14f, 0.18f, Blocks.POLISHED_BLACKSTONE, false),
        new Part(-0.38f, 0.02f, -0.38f, 0.18f, 0.14f, 0.18f, Blocks.POLISHED_BLACKSTONE, false),
        new Part( 0.38f, 0.17f,  0.38f, 0.55f, 0.05f, 0.12f, com.mixaold.burmalda.util.BurmaldaCompat.concrete(net.minecraft.world.item.DyeColor.LIGHT_GRAY), true),
        new Part(-0.38f, 0.17f,  0.38f, 0.55f, 0.05f, 0.12f, com.mixaold.burmalda.util.BurmaldaCompat.concrete(net.minecraft.world.item.DyeColor.LIGHT_GRAY), true),
        new Part( 0.38f, 0.17f, -0.38f, 0.55f, 0.05f, 0.12f, com.mixaold.burmalda.util.BurmaldaCompat.concrete(net.minecraft.world.item.DyeColor.LIGHT_GRAY), true),
        new Part(-0.38f, 0.17f, -0.38f, 0.55f, 0.05f, 0.12f, com.mixaold.burmalda.util.BurmaldaCompat.concrete(net.minecraft.world.item.DyeColor.LIGHT_GRAY), true),
    };

    //? if <=1.19.2 {
    /*private static final Part[] LEGACY_LAYOUT = {
        new Part(0f, 0f, 0f, 1f, 1f, 1f, Blocks.POLISHED_BLACKSTONE, false),
        new Part( 0.55f, 0.12f,  0.55f, 1f, 1f, 1f, com.mixaold.burmalda.util.BurmaldaCompat.concrete(net.minecraft.world.item.DyeColor.LIGHT_GRAY), true),
        new Part(-0.55f, 0.12f,  0.55f, 1f, 1f, 1f, com.mixaold.burmalda.util.BurmaldaCompat.concrete(net.minecraft.world.item.DyeColor.LIGHT_GRAY), true),
        new Part( 0.55f, 0.12f, -0.55f, 1f, 1f, 1f, com.mixaold.burmalda.util.BurmaldaCompat.concrete(net.minecraft.world.item.DyeColor.LIGHT_GRAY), true),
        new Part(-0.55f, 0.12f, -0.55f, 1f, 1f, 1f, com.mixaold.burmalda.util.BurmaldaCompat.concrete(net.minecraft.world.item.DyeColor.LIGHT_GRAY), true),
    };
    *///? }

    public static void spawn(ServerLevel world, Entity carrier) {
        List<UUID> ids = new ArrayList<>();
        //? if >=1.20.1 {
        for (Part p : LAYOUT) {
            Display.BlockDisplay d = new Display.BlockDisplay(com.mixaold.burmalda.util.BurmaldaEntities.BLOCK_DISPLAY, world);
            d.setPos(carrier.getX(), carrier.getY() + 0.3, carrier.getZ());
            ((BlockDisplayStateInvoker) d).burmalda$setBlockState(p.block.defaultBlockState());
            DisplayTransformInvoker inv = (DisplayTransformInvoker) d;
            //? if >=1.20.4 {
            inv.burmalda$setTeleportDuration(3);
            //? }
            inv.burmalda$setBrightness(new Brightness(15, 15));
            d.setNoGravity(true);
            com.mixaold.burmalda.util.BurmaldaCompat.setInvulnerable(d, true);
            d.setSilent(true);
            world.addFreshEntity(d);
            ids.add(d.getUUID());
        }
        //? } else {
        /*for (Part p : LEGACY_LAYOUT) {
            ArmorStand stand = new ArmorStand(world, carrier.getX() + p.ox, carrier.getY() + p.oy - 1.2, carrier.getZ() + p.oz);
            stand.setNoGravity(true);
            com.mixaold.burmalda.util.BurmaldaCompat.setInvulnerable(stand, true);
            stand.setSilent(true);
            stand.setInvisible(true);
            ((ArmorStandMarkerInvoker) stand).burmalda$setMarker(true);
            stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(p.block));
            world.addFreshEntity(stand);
            ids.add(stand.getUUID());
        }
        *///? }
        PARTS.put(carrier.getId(), ids);
        update(world, carrier, 0);
    }

    public static void update(ServerLevel world, Entity carrier, int tick) {
        List<UUID> ids = PARTS.get(carrier.getId());
        if (ids == null) return;
        double cx = carrier.getX(), cy = carrier.getY() + 0.3, cz = carrier.getZ();
        //? if >=1.20.1 {
        float spin = tick * 1.3f;
        for (int i = 0; i < ids.size() && i < LAYOUT.length; i++) {
            Entity e = world.getEntity(ids.get(i));
            if (!(e instanceof Display.BlockDisplay)) continue;
            Display.BlockDisplay d = (Display.BlockDisplay) e;
            Part p = LAYOUT[i];
            d.setPos(cx, cy, cz);

            Quaternionf rot = p.spin ? new Quaternionf().rotateY(spin) : new Quaternionf();
            Vector3f half = rot.transform(new Vector3f(p.sx * 0.5f, p.sy * 0.5f, p.sz * 0.5f));
            Vector3f t = new Vector3f(p.ox - half.x, p.oy - half.y, p.oz - half.z);
            Transformation at = new Transformation(t, rot, new Vector3f(p.sx, p.sy, p.sz), new Quaternionf());
            ((DisplayTransformInvoker) d).burmalda$setTransformation(at);
        }
        //? } else {
        /*float spinDeg = (tick * 45f) % 360f;
        for (int i = 0; i < ids.size() && i < LEGACY_LAYOUT.length; i++) {
            Entity e = world.getEntity(ids.get(i));
            if (!(e instanceof ArmorStand)) continue;
            Part p = LEGACY_LAYOUT[i];
            e.setPos(cx + p.ox, cy + p.oy - 1.5, cz + p.oz);
            if (p.spin) {
                //? if >=1.18.2 {
                com.mixaold.burmalda.util.BurmaldaCompat.setYRot(e, spinDeg);
                //? } else {
                e.yRot = spinDeg;
                //? }
            }
        }
        *///? }
    }

    public static void remove(ServerLevel world, int carrierId) {
        List<UUID> ids = PARTS.remove(carrierId);
        if (ids == null) return;
        for (UUID id : ids) {
            Entity e = world.getEntity(id);
            if (e != null) BurmaldaCompat.discard(e);
        }
    }
}
