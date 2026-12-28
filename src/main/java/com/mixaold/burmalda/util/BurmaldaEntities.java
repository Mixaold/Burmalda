package com.mixaold.burmalda.util;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.boss.wither.WitherBoss;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;
*///? } else {
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
//? }
//? if >=1.20.1 {
import net.minecraft.world.entity.Display;
//? }
//? if >=26.2 {
/*import net.minecraft.world.entity.EntityTypes;
*///? }

public final class BurmaldaEntities {
    private BurmaldaEntities() {}

    //? if >=26.2 {
    /*public static final EntityType<ArmorStand> ARMOR_STAND = EntityTypes.ARMOR_STAND;
    public static final EntityType<Display.BlockDisplay> BLOCK_DISPLAY = EntityTypes.BLOCK_DISPLAY;
    public static final EntityType<? extends Mob> CAVE_SPIDER = EntityTypes.CAVE_SPIDER;
    public static final EntityType<? extends Mob> CREEPER = EntityTypes.CREEPER;
    public static final EntityType<? extends Mob> DROWNED = EntityTypes.DROWNED;
    public static final EntityType<? extends Mob> HUSK = EntityTypes.HUSK;
    public static final EntityType<IronGolem> IRON_GOLEM = EntityTypes.IRON_GOLEM;
    public static final EntityType<LightningBolt> LIGHTNING_BOLT = EntityTypes.LIGHTNING_BOLT;
    public static final EntityType<? extends Mob> PHANTOM = EntityTypes.PHANTOM;
    public static final EntityType<Pig> PIG = EntityTypes.PIG;
    public static final EntityType<? extends Mob> PILLAGER = EntityTypes.PILLAGER;
    public static final EntityType<? extends Mob> RAVAGER = EntityTypes.RAVAGER;
    public static final EntityType<Skeleton> SKELETON = EntityTypes.SKELETON;
    public static final EntityType<? extends Mob> SPIDER = EntityTypes.SPIDER;
    public static final EntityType<? extends Mob> STRAY = EntityTypes.STRAY;
    public static final EntityType<PrimedTnt> TNT = EntityTypes.TNT;
    public static final EntityType<Villager> VILLAGER = EntityTypes.VILLAGER;
    public static final EntityType<? extends Mob> VINDICATOR = EntityTypes.VINDICATOR;
    public static final EntityType<? extends Mob> WITCH = EntityTypes.WITCH;
    public static final EntityType<WitherBoss> WITHER = EntityTypes.WITHER;
    public static final EntityType<? extends Mob> WITHER_SKELETON = EntityTypes.WITHER_SKELETON;
    public static final EntityType<Zombie> ZOMBIE = EntityTypes.ZOMBIE;
    *///? } else {
    public static final EntityType<ArmorStand> ARMOR_STAND = EntityType.ARMOR_STAND;
    //? if >=1.20.1 {
    public static final EntityType<Display.BlockDisplay> BLOCK_DISPLAY = EntityType.BLOCK_DISPLAY;
    //? }
    public static final EntityType<? extends Mob> CAVE_SPIDER = EntityType.CAVE_SPIDER;
    public static final EntityType<? extends Mob> CREEPER = EntityType.CREEPER;
    public static final EntityType<? extends Mob> DROWNED = EntityType.DROWNED;
    public static final EntityType<? extends Mob> HUSK = EntityType.HUSK;
    public static final EntityType<IronGolem> IRON_GOLEM = EntityType.IRON_GOLEM;
    public static final EntityType<LightningBolt> LIGHTNING_BOLT = EntityType.LIGHTNING_BOLT;
    public static final EntityType<? extends Mob> PHANTOM = EntityType.PHANTOM;
    public static final EntityType<Pig> PIG = EntityType.PIG;
    public static final EntityType<? extends Mob> PILLAGER = EntityType.PILLAGER;
    public static final EntityType<? extends Mob> RAVAGER = EntityType.RAVAGER;
    public static final EntityType<Skeleton> SKELETON = EntityType.SKELETON;
    public static final EntityType<? extends Mob> SPIDER = EntityType.SPIDER;
    public static final EntityType<? extends Mob> STRAY = EntityType.STRAY;
    public static final EntityType<PrimedTnt> TNT = EntityType.TNT;
    public static final EntityType<Villager> VILLAGER = EntityType.VILLAGER;
    public static final EntityType<? extends Mob> VINDICATOR = EntityType.VINDICATOR;
    public static final EntityType<? extends Mob> WITCH = EntityType.WITCH;
    public static final EntityType<WitherBoss> WITHER = EntityType.WITHER;
    public static final EntityType<? extends Mob> WITHER_SKELETON = EntityType.WITHER_SKELETON;
    public static final EntityType<Zombie> ZOMBIE = EntityType.ZOMBIE;
    //? }
}
