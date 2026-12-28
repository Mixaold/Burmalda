package com.mixaold.burmalda.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
*///? } else {
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
//? }
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.phys.Vec3;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///? } else {
import net.minecraft.resources.ResourceLocation;
//? }
//? if >=1.21.2 {
/*import net.minecraft.world.entity.EntitySpawnReason;
*///? }
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.WrittenBookContent;
//? }
//? if >=1.19.3 {
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
//? } else {
/*import net.minecraft.core.Registry;
*///? }
//? if >=1.20.1 {
import net.minecraft.world.level.block.entity.SignText;
//? }

import java.util.ArrayList;
import java.util.List;

/**
 * Unified cross-version shims for Burmalda across Minecraft 1.16.5 through 26.4.1 (Mojang mappings).
 */
public final class BurmaldaCompat {
    private BurmaldaCompat() {}

    //? if >=1.21.11 {
    /*public static Identifier id(String ns, String path) {
        return Identifier.fromNamespaceAndPath(ns, path);
    }
    *///? } elif >=1.21 {
    public static ResourceLocation id(String ns, String path) {
        return ResourceLocation.fromNamespaceAndPath(ns, path);
    }
    //? } else {
    /*public static ResourceLocation id(String ns, String path) {
        return new ResourceLocation(ns, path);
    }
    *///? }

    public static MutableComponent lit(String text) {
        //? if >=1.19.2 {
        return Component.literal(text == null ? "" : text);
        //? } else {
        /*return new net.minecraft.network.chat.TextComponent(text == null ? "" : text);
        *///? }
    }

    public static MutableComponent empty() {
        //? if >=1.19.2 {
        return Component.empty();
        //? } else {
        /*return new net.minecraft.network.chat.TextComponent("");
        *///? }
    }

    public static MutableComponent tr(String key) {
        //? if >=1.19.2 {
        return Component.translatable(key);
        //? } else {
        /*return new net.minecraft.network.chat.TranslatableComponent(key);
        *///? }
    }

    public static MutableComponent tr(String key, String fallback) {
        //? if >=1.19.4 {
        return Component.translatableWithFallback(key, fallback);
        //? } elif >=1.19.2 {
        /*return Component.translatable(key);
        *///? } else {
        /*return new net.minecraft.network.chat.TranslatableComponent(key);
        *///? }
    }

    public static MutableComponent tr(String key, String fallback, Object... args) {
        //? if >=1.19.4 {
        return Component.translatableWithFallback(key, fallback, args);
        //? } elif >=1.19.2 {
        /*return Component.translatable(key, args);
        *///? } else {
        /*return new net.minecraft.network.chat.TranslatableComponent(key, args);
        *///? }
    }

    public static void sendMsg(ServerPlayer player, Component msg, boolean actionBar) {
        msg(player, msg, actionBar);
    }

    public static void broadcast(MinecraftServer server, Component msg, boolean actionBar) {
        //? if >=1.19.2 {
        server.getPlayerList().broadcastSystemMessage(msg, actionBar);
        //? } else {
        /*server.getPlayerList().broadcastMessage(msg, net.minecraft.network.chat.ChatType.SYSTEM, net.minecraft.Util.NIL_UUID);
        *///? }
    }

    public static boolean isClientSide(Level level) {
        //? if >=1.21.9 {
        /*return level.isClientSide();
        *///? } else {
        return level.isClientSide;
        //? }
    }

    public static ServerLevel world(ServerPlayer player) {
        //? if >=1.21.9 {
        /*return player.level();
        *///? } elif >=1.21.6 {
        /*return player.level();
        *///? } elif >=1.20.1 {
        return player.serverLevel();
        //? } else {
        /*return player.getLevel();
        *///? }
    }

    public static Vec3 pos(Entity e) {
        return e.position();
    }

    public static Level entityWorld(Entity e) {
        //? if >=1.20.1 {
        return e.level();
        //? } else {
        /*return e.level;
        *///? }
    }

    public static MinecraftServer server(Entity e) {
        //? if >=1.21.9 {
        /*return ((ServerLevel) e.level()).getServer();
        *///? } else {
        return e.getServer();
        //? }
    }

    public static boolean isRemoved(Entity e) {
        //? if >=1.18.2 {
        return e.isRemoved();
        //? } else {
        /*return e.removed;
        *///? }
    }

    public static void discard(Entity e) {
        //? if >=1.18.2 {
        e.discard();
        //? } else {
        /*e.remove();
        *///? }
    }

    public static BlockPos blockPos(double x, double y, double z) {
        return new BlockPos((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
    }

    public static void markVelocityDirty(Entity e) {
        //? if >=26.3 {
        /*e.syncVelocity = true;
        *///? } else {
        e.hurtMarked = true;
        //? }
    }

    public static void pushVelocity(ServerPlayer p, double ax, double ay, double az) {
        p.push(ax, ay, az);
        markVelocityDirty(p);
        p.connection.send(new ClientboundSetEntityMotionPacket(p));
    }

    public static <T extends Entity> T create(EntityType<T> type, ServerLevel world) {
        //? if >=1.21.2 {
        /*return type.create(world, EntitySpawnReason.EVENT);
        *///? } else {
        return type.create(world);
        //? }
    }

    public static boolean damage(LivingEntity entity, DamageSource source, float amount) {
        //? if >=1.21.2 {
        /*return entity.hurtServer((ServerLevel) entityWorld(entity), source, amount);
        *///? } else {
        return entity.hurt(source, amount);
        //? }
    }

    public static void kill(LivingEntity entity) {
        //? if >=1.21.2 {
        /*entity.kill((ServerLevel) entityWorld(entity));
        *///? } else {
        entity.kill();
        //? }
    }

    public static void teleport(ServerPlayer p, ServerLevel world,
                                double x, double y, double z, float yaw, float pitch) {
        //? if >=1.21.2 {
        /*p.teleportTo(world, x, y, z, java.util.Collections.emptySet(), yaw, pitch, true);
        *///? } else {
        p.teleportTo(world, x, y, z, yaw, pitch);
        //? }
    }

    public static <T extends ParticleOptions> void spawnParticles(ServerLevel world, ServerPlayer viewer, T particle,
            boolean force, double x, double y, double z, int count, double dx, double dy, double dz, double speed) {
        //? if >=1.21.4 {
        /*world.sendParticles(viewer, particle, force, false, x, y, z, count, dx, dy, dz, speed);
        *///? } else {
        world.sendParticles(viewer, particle, force, x, y, z, count, dx, dy, dz, speed);
        //? }
    }

    public static void explode(ServerLevel world, Entity source, double x, double y, double z, float radius, boolean fire) {
        //? if >=1.19.3 {
        world.explode(source, x, y, z, radius, fire, Level.ExplosionInteraction.TNT);
        //? } else {
        /*world.explode(source, x, y, z, radius, fire, net.minecraft.world.level.Explosion.BlockInteraction.BREAK);
        *///? }
    }

    public static SoundEvent sound(SoundEvent s) {
        return s;
    }

    //? if >=1.19.3 {
    public static SoundEvent sound(Holder<SoundEvent> h) {
        return h.value();
    }
    //? }

    public static int nbtGetInt(CompoundTag nbt, String key) {
        //? if >=1.21.5 {
        /*return nbt.getIntOr(key, 0);
        *///? } else {
        return nbt.getInt(key);
        //? }
    }

    public static boolean nbtGetBoolean(CompoundTag nbt, String key) {
        //? if >=1.21.5 {
        /*return nbt.getBooleanOr(key, false);
        *///? } else {
        return nbt.getBoolean(key);
        //? }
    }

    public static boolean isGamemasterOp(ServerPlayer p) {
        if (p == null) return false;
        //? if >=1.21.11 {
        /*return p.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER);
        *///? } else {
        return p.hasPermissions(2);
        //? }
    }

    public static void setCustomName(ItemStack stack, Component name) {
        //? if >=1.20.5 {
        stack.set(DataComponents.CUSTOM_NAME, name);
        //? } else {
        /*stack.setHoverName(name);
        *///? }
    }

    public static void setCustomTagBool(ItemStack stack, String key, boolean val) {
        //? if >=1.20.5 {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putBoolean(key, val);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        //? } else {
        /*stack.getOrCreateTag().putBoolean(key, val);
        *///? }
    }

    public static boolean hasCustomTagBool(ItemStack stack, String key) {
        if (stack == null || stack.isEmpty()) return false;
        //? if >=1.20.5 {
        CustomData cd = stack.get(DataComponents.CUSTOM_DATA);
        return cd != null && nbtGetBoolean(cd.copyTag(), key);
        //? } else {
        /*return stack.hasTag() && stack.getTag().getBoolean(key);
        *///? }
    }

    public static void setWrittenBook(ItemStack book, String title, String author, List<Component> pages) {
        //? if >=1.20.5 {
        List<Filterable<Component>> fp = new ArrayList<>();
        for (Component c : pages) fp.add(Filterable.passThrough(c));
        book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(Filterable.passThrough(title), author, 0, fp, true));
        //? } else {
        /*CompoundTag tag = book.getOrCreateTag();
        tag.putString("title", title);
        tag.putString("author", author);
        tag.putBoolean("resolved", true);
        ListTag list = new ListTag();
        for (Component c : pages) {
            list.add(StringTag.valueOf(Component.Serializer.toJson(c)));
        }
        tag.put("pages", list);
        *///? }
    }

    public static void enchantPower(ServerPlayer ctx, ItemStack bow, int level) {
        //? if >=1.21.2 {
        /*var reg = server(ctx).registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        bow.enchant(reg.getOrThrow(Enchantments.POWER), level);
        *///? } elif >=1.21 {
        net.minecraft.core.HolderLookup.RegistryLookup<net.minecraft.world.item.enchantment.Enchantment> reg =
                server(ctx).registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        bow.enchant(reg.getOrThrow(Enchantments.POWER), level);
        //? } else {
        /*bow.enchant(Enchantments.POWER_ARROWS, level);
        *///? }
    }

    public static void setSignLines(SignBlockEntity sign, Component l0, Component l1, Component l2, Component l3) {
        //? if >=26.3 {
        /*java.util.List<Component> lines = java.util.Arrays.asList(l0, l1, l2, l3);
        SignText st = new SignText(lines, lines, net.minecraft.world.item.DyeColor.BLACK, false);
        sign.setText(st, net.minecraft.world.level.block.entity.SignTextSlot.FRONT);
        *///? } elif >=1.20.1 {
        SignText st = new SignText()
                .setMessage(0, l0).setMessage(1, l1).setMessage(2, l2).setMessage(3, l3);
        sign.setText(st, true);
        //? } else {
        /*sign.setMessage(0, l0);
        sign.setMessage(1, l1);
        sign.setMessage(2, l2);
        sign.setMessage(3, l3);
        *///? }
    }

    public static void setVillagerProfession(Villager villager, ServerLevel world, String profName) {
        //? if >=1.21.5 {
        /*net.minecraft.resources.ResourceKey<VillagerProfession> key =
                "nitwit".equals(profName) ? VillagerProfession.NITWIT : VillagerProfession.LIBRARIAN;
        villager.setVillagerData(villager.getVillagerData().withProfession(
                world.registryAccess().lookupOrThrow(Registries.VILLAGER_PROFESSION).getOrThrow(key)));
        *///? } else {
        VillagerProfession prof = "nitwit".equals(profName) ? VillagerProfession.NITWIT : VillagerProfession.LIBRARIAN;
        villager.setVillagerData(villager.getVillagerData().setProfession(prof));
        //? }
    }

    public static List<Item> allItems() {
        List<Item> out = new ArrayList<>();
        //? if >=1.19.3 {
        for (Item it : BuiltInRegistries.ITEM) out.add(it);
        //? } else {
        /*for (Item it : Registry.ITEM) out.add(it);
        *///? }
        return out;
    }

    public static List<Block> allBlocks() {
        List<Block> out = new ArrayList<>();
        //? if >=1.19.3 {
        for (Block b : BuiltInRegistries.BLOCK) out.add(b);
        //? } else {
        /*for (Block b : Registry.BLOCK) out.add(b);
        *///? }
        return out;
    }

    public static ClickEvent openUrlClick(String url) {
        //? if >=1.21.5 {
        /*return new ClickEvent.OpenUrl(java.net.URI.create(url));
        *///? } else {
        return new ClickEvent(ClickEvent.Action.OPEN_URL, url);
        //? }
    }

    public static ClickEvent runCommandClick(String cmd) {
        //? if >=1.21.5 {
        /*return new ClickEvent.RunCommand(cmd);
        *///? } else {
        return new ClickEvent(ClickEvent.Action.RUN_COMMAND, cmd);
        //? }
    }

    public static int minBuildY(ServerLevel world) {
        //? if >=1.21.2 {
        /*return world.getMinY();
        *///? } elif >=1.18.2 {
        return world.getMinBuildHeight();
        //? } else {
        /*return 0;
        *///? }
    }

    public static boolean isInBuildBounds(ServerLevel world, BlockPos pos) {
        //? if >=1.18.2 {
        return world.isInWorldBounds(pos);
        //? } else {
        /*return Level.isInWorldBounds(pos);
        *///? }
    }

    public static DamageSource genericDamage(ServerLevel world) {
        //? if >=1.19.4 {
        return world.damageSources().generic();
        //? } else {
        /*return DamageSource.GENERIC;
        *///? }
    }

    public static DamageSource magicDamage(ServerLevel world) {
        //? if >=1.19.4 {
        return world.damageSources().magic();
        //? } else {
        /*return DamageSource.MAGIC;
        *///? }
    }

    public static DamageSource starveDamage(ServerLevel world) {
        //? if >=1.19.4 {
        return world.damageSources().starve();
        //? } else {
        /*return DamageSource.STARVE;
        *///? }
    }

    public static DamageSource explosionDamage(ServerLevel world, Entity attacker) {
        //? if >=1.19.4 {
        return world.damageSources().explosion(null, attacker);
        //? } else {
        /*return DamageSource.explosion((LivingEntity) null);
        *///? }
    }

    public static int maxStackSize(Item item) {
        //? if >=1.20.5 {
        return item.getDefaultMaxStackSize();
        //? } else {
        /*return item.getMaxStackSize();
        *///? }
    }

    public static ItemStack makeFireworkRocket(int color) {
        ItemStack rocket = new ItemStack(net.minecraft.world.item.Items.FIREWORK_ROCKET);
        //? if >=1.20.5 {
        it.unimi.dsi.fastutil.ints.IntArrayList colors = new it.unimi.dsi.fastutil.ints.IntArrayList(new int[]{color});
        net.minecraft.world.item.component.FireworkExplosion explosion =
                new net.minecraft.world.item.component.FireworkExplosion(
                        net.minecraft.world.item.component.FireworkExplosion.Shape.BURST,
                        colors, new it.unimi.dsi.fastutil.ints.IntArrayList(), true, false);
        rocket.set(DataComponents.FIREWORKS, new net.minecraft.world.item.component.Fireworks(2, java.util.Arrays.asList(explosion)));
        //? } else {
        /*CompoundTag exp = new CompoundTag();
        exp.putByte("Type", (byte) 4);
        exp.putIntArray("Colors", new int[]{color});
        exp.putBoolean("Flicker", true);
        ListTag exps = new ListTag();
        exps.add(exp);
        CompoundTag fw = new CompoundTag();
        fw.putByte("Flight", (byte) 2);
        fw.put("Explosions", exps);
        rocket.getOrCreateTag().put("Fireworks", fw);
        *///? }
        return rocket;
    }

    public static void applyLowGravity(LivingEntity e) {
        //? if >=1.21 {
        net.minecraft.world.entity.ai.attributes.AttributeInstance inst =
                e.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.GRAVITY);
        if (inst == null) return;
        //? if >=1.21.11 {
        /*Identifier mid = id("burmalda", "low_gravity");
        *///? } else {
        ResourceLocation mid = id("burmalda", "low_gravity");
        //? }
        if (inst.getModifier(mid) == null) {
            inst.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                    mid, -0.65, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        if (e instanceof ServerPlayer) {
            ServerPlayer sp = (ServerPlayer) e;
            sp.connection.send(new net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket(
                    sp.getId(), java.util.Collections.singletonList(inst)));
        }
        //? } else {
        /*e.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.SLOW_FALLING, 60, 0, false, false));
        e.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.JUMP, 60, 2, false, false));
        *///? }
    }

    public static void removeLowGravity(LivingEntity e) {
        //? if >=1.21 {
        net.minecraft.world.entity.ai.attributes.AttributeInstance inst =
                e.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.GRAVITY);
        if (inst == null) return;
        inst.removeModifier(id("burmalda", "low_gravity"));
        if (e instanceof ServerPlayer) {
            ServerPlayer sp = (ServerPlayer) e;
            sp.connection.send(new net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket(
                    sp.getId(), java.util.Collections.singletonList(inst)));
        }
        //? } else {
        /*e.removeEffect(net.minecraft.world.effect.MobEffects.SLOW_FALLING);
        e.removeEffect(net.minecraft.world.effect.MobEffects.JUMP);
        *///? }
    }

    public static boolean hasGravityAttribute() {
        //? if >=1.20.5 {
        return true;
        //? } else {
        /*return false;
        *///? }
    }

    public static void applyZeroGravity(ServerPlayer p) {
        //? if >=1.21.2 {
        /*var attr = p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.GRAVITY);
        if (attr != null) {
            var mid = id("burmalda", "zero_gravity");
            if (attr.getModifier(mid) == null) {
                attr.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                        mid, -0.82, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }
        *///? } elif >=1.21 {
        net.minecraft.world.entity.ai.attributes.AttributeInstance attr =
                p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.GRAVITY);
        if (attr != null) {
            ResourceLocation mid = id("burmalda", "zero_gravity");
            if (attr.getModifier(mid) == null) {
                attr.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                        mid, -0.82, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }
        //? } else {
        /*p.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.SLOW_FALLING, 60, 0, false, false));
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.JUMP, 60, 3, false, false));
        *///? }
    }

    public static void removeZeroGravity(ServerPlayer p) {
        //? if >=1.21 {
        net.minecraft.world.entity.ai.attributes.AttributeInstance attr =
                p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.GRAVITY);
        if (attr != null) {
            attr.removeModifier(id("burmalda", "zero_gravity"));
        }
        //? } else {
        /*p.removeEffect(net.minecraft.world.effect.MobEffects.SLOW_FALLING);
        p.removeEffect(net.minecraft.world.effect.MobEffects.JUMP);
        *///? }
    }

    public static void setGlowing(Entity e, boolean glowing) {
        //? if >=1.18.2 {
        e.setGlowingTag(glowing);
        //? } else {
        /*e.setGlowing(glowing);
        *///? }
    }

    public static net.minecraft.world.entity.item.FallingBlockEntity spawnFallingBlock(
            ServerLevel world, BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        //? if >=1.18.2 {
        return net.minecraft.world.entity.item.FallingBlockEntity.fall(world, pos, state);
        //? } else {
        /*net.minecraft.world.entity.item.FallingBlockEntity fb =
                new net.minecraft.world.entity.item.FallingBlockEntity(
                        world, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, state);
        world.addFreshEntity(fb);
        return fb;
        *///? }
    }

    public static net.minecraft.core.particles.ParticleOptions sporeParticle() {
        //? if >=1.18.2 {
        return net.minecraft.core.particles.ParticleTypes.SPORE_BLOSSOM_AIR;
        //? } else {
        /*return net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER;
        *///? }
    }

    public static net.minecraft.world.level.block.Block mossOrGreenWool() {
        //? if >=1.18.2 {
        return net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
        //? } else {
        /*return wool(net.minecraft.world.item.DyeColor.GREEN);
        *///? }
    }

    public static BlockPos blockPos(Vec3 v) {
        return blockPos(v.x, v.y, v.z);
    }

    public static void msg(ServerPlayer p, Component c, boolean actionBar) {
        //? if >=26.1 {
        /*if (actionBar) p.sendOverlayMessage(c); else p.sendSystemMessage(c);
        *///? } else {
        p.displayClientMessage(c, actionBar);
        //? }
    }

    public static net.minecraft.world.entity.player.Inventory inventory(net.minecraft.world.entity.player.Player p) {
        //? if >=1.18.2 {
        return p.getInventory();
        //? } else {
        /*return p.inventory;
        *///? }
    }

    public static void syncInventory(ServerPlayer p) {
        //? if >=1.18.2 {
        p.containerMenu.sendAllDataToRemote();
        //? } else {
        /*p.inventoryMenu.broadcastChanges();
        *///? }
    }

    public static boolean onGround(Entity e) {
        //? if >=1.20.1 {
        return e.onGround();
        //? } else {
        /*return e.isOnGround();
        *///? }
    }

    public static float yRot(Entity e) {
        //? if >=1.18.2 {
        return e.getYRot();
        //? } else {
        /*return e.yRot;
        *///? }
    }

    public static float xRot(Entity e) {
        //? if >=1.18.2 {
        return e.getXRot();
        //? } else {
        /*return e.xRot;
        *///? }
    }

    public static void setYRot(Entity e, float y) {
        //? if >=1.18.2 {
        e.setYRot(y);
        //? } else {
        /*e.yRot = y;
        *///? }
    }

    public static float yBodyRot(LivingEntity e) {
        //? if >=1.19.2 {
        return e.getVisualRotationYInDegrees();
        //? } else {
        /*return e.yBodyRot;
        *///? }
    }

    public static Vec3 eyePos(Entity e) {
        //? if >=1.18.2 {
        return e.getEyePosition();
        //? } else {
        /*return e.getEyePosition(1.0f);
        *///? }
    }

    public static void setInvulnerable(Entity e, boolean invuln) {
        //? if >=26.3 {
        /*e.setPermanentlyInvulnerable(invuln);
        *///? } else {
        e.setInvulnerable(invuln);
        //? }
    }

    public static void setDayTime(ServerLevel world, long time) {
        //? if >=26.1 {
        /*try {
            world.clockManager().setTotalTicks(
                    world.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.WORLD_CLOCK)
                            .getOrThrow(net.minecraft.world.clock.WorldClocks.OVERWORLD),
                    time);
        } catch (Throwable ignored) {}
        *///? } else {
        world.setDayTime(time);
        //? }
    }

    public static void dropItem(ServerPlayer p, ItemStack stack) {
        if (stack == null || stack.isEmpty()) return;
        ServerLevel w = world(p);
        net.minecraft.world.entity.item.ItemEntity ie = new net.minecraft.world.entity.item.ItemEntity(
                w, p.getX(), p.getY() + 0.5, p.getZ(), stack.copy());
        ie.setDefaultPickUpDelay();
        w.addFreshEntity(ie);
    }

    public static void giveOrDrop(ServerPlayer p, ItemStack stack) {
        if (stack == null || stack.isEmpty()) return;
        if (!inventory(p).add(stack)) {
            dropItem(p, stack);
        }
    }

    public static net.minecraft.world.phys.AABB aabbOfSize(Vec3 c, double dx, double dy, double dz) {
        return new net.minecraft.world.phys.AABB(
                c.x - dx * 0.5, c.y - dy * 0.5, c.z - dz * 0.5,
                c.x + dx * 0.5, c.y + dy * 0.5, c.z + dz * 0.5);
    }

    public static boolean isSameItemSameData(ItemStack a, ItemStack b) {
        //? if >=1.20.5 {
        return ItemStack.isSameItemSameComponents(a, b);
        //? } elif >=1.20.1 {
        /*return ItemStack.isSameItemSameTags(a, b);
        *///? } else {
        /*return ItemStack.isSame(a, b) && ItemStack.tagMatches(a, b);
        *///? }
    }

    public static void finalizeSpawn(net.minecraft.world.entity.Mob mob, ServerLevel world, BlockPos pos) {
        //? if >=1.21.2 {
        /*mob.finalizeSpawn(world, world.getCurrentDifficultyAt(pos), EntitySpawnReason.COMMAND, null);
        *///? } elif >=1.20.5 {
        mob.finalizeSpawn(world, world.getCurrentDifficultyAt(pos), net.minecraft.world.entity.MobSpawnType.COMMAND, null);
        //? } else {
        /*mob.finalizeSpawn(world, world.getCurrentDifficultyAt(pos), net.minecraft.world.entity.MobSpawnType.COMMAND, null, null);
        *///? }
    }

    // ---- MobEffects across 1.16.5 - 26.4 ----
    //? if >=1.20.5 {
    public static net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effSpeed() {
        //? if >=1.21.5 {
        /*return net.minecraft.world.effect.MobEffects.SPEED;
        *///? } else {
        return net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED;
        //? }
    }
    public static net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effSlowness() {
        //? if >=1.21.5 {
        /*return net.minecraft.world.effect.MobEffects.SLOWNESS;
        *///? } else {
        return net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN;
        //? }
    }
    public static net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effHaste() {
        //? if >=1.21.5 {
        /*return net.minecraft.world.effect.MobEffects.HASTE;
        *///? } else {
        return net.minecraft.world.effect.MobEffects.DIG_SPEED;
        //? }
    }
    public static net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effMiningFatigue() {
        //? if >=1.21.5 {
        /*return net.minecraft.world.effect.MobEffects.MINING_FATIGUE;
        *///? } else {
        return net.minecraft.world.effect.MobEffects.DIG_SLOWDOWN;
        //? }
    }
    public static net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effStrength() {
        //? if >=1.21.5 {
        /*return net.minecraft.world.effect.MobEffects.STRENGTH;
        *///? } else {
        return net.minecraft.world.effect.MobEffects.DAMAGE_BOOST;
        //? }
    }
    public static net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effJumpBoost() {
        //? if >=1.21.5 {
        /*return net.minecraft.world.effect.MobEffects.JUMP_BOOST;
        *///? } else {
        return net.minecraft.world.effect.MobEffects.JUMP;
        //? }
    }
    public static net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effNausea() {
        //? if >=1.21.5 {
        /*return net.minecraft.world.effect.MobEffects.NAUSEA;
        *///? } else {
        return net.minecraft.world.effect.MobEffects.CONFUSION;
        //? }
    }
    public static net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effResistance() {
        //? if >=1.21.5 {
        /*return net.minecraft.world.effect.MobEffects.RESISTANCE;
        *///? } else {
        return net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE;
        //? }
    }
    public static net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effInstantDamage() {
        //? if >=1.21.5 {
        /*return net.minecraft.world.effect.MobEffects.INSTANT_DAMAGE;
        *///? } else {
        return net.minecraft.world.effect.MobEffects.HARM;
        //? }
    }
    public static net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effInstantHealth() {
        //? if >=1.21.5 {
        /*return net.minecraft.world.effect.MobEffects.INSTANT_HEALTH;
        *///? } else {
        return net.minecraft.world.effect.MobEffects.HEAL;
        //? }
    }
    //? } else {
    /*public static net.minecraft.world.effect.MobEffect effSpeed() { return net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED; }
    public static net.minecraft.world.effect.MobEffect effSlowness() { return net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN; }
    public static net.minecraft.world.effect.MobEffect effHaste() { return net.minecraft.world.effect.MobEffects.DIG_SPEED; }
    public static net.minecraft.world.effect.MobEffect effMiningFatigue() { return net.minecraft.world.effect.MobEffects.DIG_SLOWDOWN; }
    public static net.minecraft.world.effect.MobEffect effStrength() { return net.minecraft.world.effect.MobEffects.DAMAGE_BOOST; }
    public static net.minecraft.world.effect.MobEffect effJumpBoost() { return net.minecraft.world.effect.MobEffects.JUMP; }
    public static net.minecraft.world.effect.MobEffect effNausea() { return net.minecraft.world.effect.MobEffects.CONFUSION; }
    public static net.minecraft.world.effect.MobEffect effResistance() { return net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE; }
    public static net.minecraft.world.effect.MobEffect effInstantDamage() { return net.minecraft.world.effect.MobEffects.HARM; }
    public static net.minecraft.world.effect.MobEffect effInstantHealth() { return net.minecraft.world.effect.MobEffects.HEAL; }
    *///? }

    // ---- ColorCollection dyed blocks across 1.16.5 - 26.4 ----
    public static Block concrete(net.minecraft.world.item.DyeColor c) {
        //? if >=26.2 {
        /*return net.minecraft.world.level.block.Blocks.CONCRETE.pick(c);
        *///? } else {
        switch (c) {
            case WHITE: return net.minecraft.world.level.block.Blocks.WHITE_CONCRETE;
            case LIGHT_GRAY: return net.minecraft.world.level.block.Blocks.LIGHT_GRAY_CONCRETE;
            case GRAY: return net.minecraft.world.level.block.Blocks.GRAY_CONCRETE;
            case BLACK: return net.minecraft.world.level.block.Blocks.BLACK_CONCRETE;
            case RED: return net.minecraft.world.level.block.Blocks.RED_CONCRETE;
            case YELLOW: return net.minecraft.world.level.block.Blocks.YELLOW_CONCRETE;
            case LIME: return net.minecraft.world.level.block.Blocks.LIME_CONCRETE;
            case LIGHT_BLUE: return net.minecraft.world.level.block.Blocks.LIGHT_BLUE_CONCRETE;
            case BLUE: return net.minecraft.world.level.block.Blocks.BLUE_CONCRETE;
            default: return net.minecraft.world.level.block.Blocks.GRAY_CONCRETE;
        }
        //? }
    }

    public static Block terracotta(net.minecraft.world.item.DyeColor c) {
        //? if >=26.2 {
        /*return net.minecraft.world.level.block.Blocks.DYED_TERRACOTTA.pick(c);
        *///? } else {
        switch (c) {
            case WHITE: return net.minecraft.world.level.block.Blocks.WHITE_TERRACOTTA;
            case LIGHT_GRAY: return net.minecraft.world.level.block.Blocks.LIGHT_GRAY_TERRACOTTA;
            case BROWN: return net.minecraft.world.level.block.Blocks.BROWN_TERRACOTTA;
            case GREEN: return net.minecraft.world.level.block.Blocks.GREEN_TERRACOTTA;
            case RED: return net.minecraft.world.level.block.Blocks.RED_TERRACOTTA;
            default: return net.minecraft.world.level.block.Blocks.TERRACOTTA;
        }
        //? }
    }

    public static Block wool(net.minecraft.world.item.DyeColor c) {
        //? if >=26.2 {
        /*return net.minecraft.world.level.block.Blocks.WOOL.pick(c);
        *///? } else {
        switch (c) {
            case LIGHT_GRAY: return net.minecraft.world.level.block.Blocks.LIGHT_GRAY_WOOL;
            case GREEN: return net.minecraft.world.level.block.Blocks.GREEN_WOOL;
            default: return net.minecraft.world.level.block.Blocks.WHITE_WOOL;
        }
        //? }
    }

    public static Block bed(net.minecraft.world.item.DyeColor c) {
        //? if >=26.2 {
        /*return net.minecraft.world.level.block.Blocks.BED.pick(c);
        *///? } else {
        return net.minecraft.world.level.block.Blocks.RED_BED;
        //? }
    }

    public static Block wallBanner(net.minecraft.world.item.DyeColor c) {
        //? if >=26.2 {
        /*return net.minecraft.world.level.block.Blocks.WALL_BANNER.pick(c);
        *///? } else {
        return c == net.minecraft.world.item.DyeColor.RED
                ? net.minecraft.world.level.block.Blocks.RED_WALL_BANNER
                : net.minecraft.world.level.block.Blocks.WHITE_WALL_BANNER;
        //? }
    }

    // ---- 1.16.5 legacy block/item/tag fallbacks ----
    public static Block polishedDeepslate() {
        //? if >=1.18.2 {
        return net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE;
        //? } else {
        /*return net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE;
        *///? }
    }

    public static Block shortGrass() {
        //? if >=1.20.4 {
        return net.minecraft.world.level.block.Blocks.SHORT_GRASS;
        //? } else {
        /*return net.minecraft.world.level.block.Blocks.GRASS;
        *///? }
    }

    public static Item pointedDripstoneItem() {
        //? if >=1.18.2 {
        return net.minecraft.world.item.Items.POINTED_DRIPSTONE;
        //? } else {
        /*return net.minecraft.world.item.Items.FLINT;
        *///? }
    }

    public static Block calcite() {
        //? if >=1.18.2 {
        return net.minecraft.world.level.block.Blocks.CALCITE;
        //? } else {
        /*return net.minecraft.world.level.block.Blocks.DIORITE;
        *///? }
    }

    public static Block tuff() {
        //? if >=1.18.2 {
        return net.minecraft.world.level.block.Blocks.TUFF;
        //? } else {
        /*return net.minecraft.world.level.block.Blocks.ANDESITE;
        *///? }
    }

    public static boolean isDirtBlock(net.minecraft.world.level.block.state.BlockState st) {
        //? if >=1.18.2 {
        return st.is(net.minecraft.tags.BlockTags.DIRT);
        //? } else {
        /*Block b = st.getBlock();
        return b == net.minecraft.world.level.block.Blocks.DIRT
                || b == net.minecraft.world.level.block.Blocks.GRASS_BLOCK
                || b == net.minecraft.world.level.block.Blocks.COARSE_DIRT
                || b == net.minecraft.world.level.block.Blocks.PODZOL;
        *///? }
    }

    public static long getDayTime(ServerLevel world) {
        //? if >=26.3 {
        /*try {
            return world.clockManager().getInstance(
                    world.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.WORLD_CLOCK)
                            .getOrThrow(net.minecraft.world.clock.WorldClocks.OVERWORLD)).totalTicks();
        } catch (Throwable ignored) { return 0L; }
        *///? } elif >=26.1 {
        /*try {
            return world.clockManager().getTotalTicks(
                    world.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.WORLD_CLOCK)
                            .getOrThrow(net.minecraft.world.clock.WorldClocks.OVERWORLD));
        } catch (Throwable ignored) { return 0L; }
        *///? } else {
        return world.getDayTime();
        //? }
    }

    public static SoundEvent soundAnvilPlace() {
        //? if >=26.4 {
        /*return net.minecraft.sounds.SoundEvents.ANVIL.placeSound().map(net.minecraft.core.Holder::value).orElse(net.minecraft.sounds.SoundEvents.ANVIL_LAND);
        *///? } else {
        return net.minecraft.world.level.block.SoundType.ANVIL.getPlaceSound();
        //? }
    }

    public static SoundEvent soundGravelBreak() {
        //? if >=26.4 {
        /*return net.minecraft.sounds.SoundEvents.GRAVEL.breakSound().map(net.minecraft.core.Holder::value).orElse(net.minecraft.sounds.SoundEvents.ANVIL_LAND);
        *///? } else {
        return net.minecraft.world.level.block.SoundType.GRAVEL.getBreakSound();
        //? }
    }

    public static SoundEvent soundStoneBreak() {
        //? if >=26.4 {
        /*return net.minecraft.sounds.SoundEvents.STONE.breakSound().map(net.minecraft.core.Holder::value).orElse(net.minecraft.sounds.SoundEvents.ANVIL_LAND);
        *///? } else {
        return net.minecraft.world.level.block.SoundType.STONE.getBreakSound();
        //? }
    }

    public static SoundEvent soundStonePlace() {
        //? if >=26.4 {
        /*return net.minecraft.sounds.SoundEvents.STONE.placeSound().map(net.minecraft.core.Holder::value).orElse(net.minecraft.sounds.SoundEvents.ANVIL_LAND);
        *///? } else {
        return net.minecraft.world.level.block.SoundType.STONE.getPlaceSound();
        //? }
    }

    public static SoundEvent soundWoodStep() {
        //? if >=26.4 {
        /*return net.minecraft.sounds.SoundEvents.WOOD.stepSound().map(net.minecraft.core.Holder::value).orElse(net.minecraft.sounds.SoundEvents.ANVIL_LAND);
        *///? } else {
        return net.minecraft.world.level.block.SoundType.WOOD.getStepSound();
        //? }
    }

    public static boolean isCoalOre(net.minecraft.world.level.block.state.BlockState st) {
        //? if >=26.3 {
        /*return st.is(net.minecraft.tags.BlockTags.ORES);
        *///? } elif >=26.2 {
        /*Block b = st.getBlock();
        return b == net.minecraft.world.level.block.Blocks.COAL_ORE || b == net.minecraft.world.level.block.Blocks.DEEPSLATE_COAL_ORE;
        *///? } elif >=1.18.2 {
        return st.is(net.minecraft.tags.BlockTags.COAL_ORES);
        //? } else {
        /*return st.getBlock() == net.minecraft.world.level.block.Blocks.COAL_ORE;
        *///? }
    }

    public static boolean isIronOre(net.minecraft.world.level.block.state.BlockState st) {
        //? if >=1.18.2 {
        return st.is(net.minecraft.tags.BlockTags.IRON_ORES);
        //? } else {
        /*return st.getBlock() == net.minecraft.world.level.block.Blocks.IRON_ORE;
        *///? }
    }

    public static boolean isFlower(net.minecraft.world.level.block.state.BlockState st) {
        //? if >=26.2 {
        /*return st.is(net.minecraft.tags.BlockTags.SMALL_FLOWERS);
        *///? } else {
        return st.is(net.minecraft.tags.BlockTags.FLOWERS);
        //? }
    }

    public static boolean isDiamondOre(net.minecraft.world.level.block.state.BlockState st) {
        //? if >=26.3 {
        /*return st.is(net.minecraft.tags.BlockTags.ORES);
        *///? } elif >=26.2 {
        /*Block b = st.getBlock();
        return b == net.minecraft.world.level.block.Blocks.DIAMOND_ORE || b == net.minecraft.world.level.block.Blocks.DEEPSLATE_DIAMOND_ORE;
        *///? } elif >=1.18.2 {
        return st.is(net.minecraft.tags.BlockTags.DIAMOND_ORES);
        //? } else {
        /*return st.getBlock() == net.minecraft.world.level.block.Blocks.DIAMOND_ORE;
        *///? }
    }
}
