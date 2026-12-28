package com.mixaold.burmalda.advancement;

import com.mixaold.burmalda.util.BurmaldaCompat;
import net.minecraft.server.level.ServerPlayer;

//? if >=26.3 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.Optional;

public class BurmaldaEventCriterion extends SimpleCriterionTrigger<BurmaldaEventCriterion.Conditions> {

    public static final class Conditions implements SimpleCriterionTrigger.SimpleInstance {
        private final String event;

        public Conditions(String event) {
            this.event = event;
        }

        @Override
        public Optional<Holder<LootItemCondition>> player() {
            return Optional.empty();
        }

        public String event() {
            return event;
        }

        public static final Codec<Conditions> CODEC = RecordCodecBuilder.create(i ->
                i.group(
                        Codec.STRING.fieldOf("event").forGetter(Conditions::event)
                ).apply(i, Conditions::new));
    }

    @Override
    public Codec<Conditions> codec() {
        return Conditions.CODEC;
    }

    public void trigger(ServerPlayer player, String event) {
        super.trigger(player, c -> c.event().equals(event));
    }
}
*///? } elif >=26.2 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.predicates.ContextAwarePredicate;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import java.util.Optional;

public class BurmaldaEventCriterion extends SimpleCriterionTrigger<BurmaldaEventCriterion.Conditions> {

    public static final class Conditions implements SimpleCriterionTrigger.SimpleInstance {
        private final String event;

        public Conditions(String event) {
            this.event = event;
        }

        @Override
        public Optional<ContextAwarePredicate> player() {
            return Optional.empty();
        }

        public String event() {
            return event;
        }

        public static final Codec<Conditions> CODEC = RecordCodecBuilder.create(i ->
                i.group(
                        Codec.STRING.fieldOf("event").forGetter(Conditions::event)
                ).apply(i, Conditions::new));
    }

    @Override
    public Codec<Conditions> codec() {
        return Conditions.CODEC;
    }

    public void trigger(ServerPlayer player, String event) {
        super.trigger(player, c -> c.event().equals(event));
    }
}
*///? } elif >=1.20.4 {
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
//? if >=1.21.11 {
/*import net.minecraft.advancements.criterion.ContextAwarePredicate;
import net.minecraft.advancements.criterion.SimpleCriterionTrigger;
*///? } else {
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
//? }
import java.util.Optional;

public class BurmaldaEventCriterion extends SimpleCriterionTrigger<BurmaldaEventCriterion.Conditions> {

    public static final class Conditions implements SimpleCriterionTrigger.SimpleInstance {
        private final Optional<ContextAwarePredicate> player;
        private final String event;

        public Conditions(Optional<ContextAwarePredicate> player, String event) {
            this.player = player;
            this.event = event;
        }

        @Override
        public Optional<ContextAwarePredicate> player() {
            return player;
        }

        public String event() {
            return event;
        }

        public static final Codec<Conditions> CODEC = RecordCodecBuilder.create(i ->
                i.group(
                        ContextAwarePredicate.CODEC.optionalFieldOf("player").forGetter(Conditions::player),
                        Codec.STRING.fieldOf("event").forGetter(Conditions::event)
                ).apply(i, Conditions::new));
    }

    @Override
    public Codec<Conditions> codec() {
        return Conditions.CODEC;
    }

    public void trigger(ServerPlayer player, String event) {
        super.trigger(player, c -> c.event().equals(event));
    }
}
//? } else {
/*import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
//? if >=1.20.1 {
import net.minecraft.advancements.critereon.ContextAwarePredicate;
//? } else {
import net.minecraft.advancements.critereon.EntityPredicate;
//? }
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

public class BurmaldaEventCriterion extends SimpleCriterionTrigger<BurmaldaEventCriterion.Conditions> {
    private static final ResourceLocation ID = BurmaldaCompat.id("burmalda", "event");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    //? if >=1.20.1 {
    protected Conditions createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext ctx) {
    //? } else {
    protected Conditions createInstance(JsonObject json, EntityPredicate.Composite player, DeserializationContext ctx) {
    //? }
        String ev = GsonHelper.getAsString(json, "event", "");
        return new Conditions(player, ev);
    }

    public void trigger(ServerPlayer player, String event) {
        super.trigger(player, c -> c.event.equals(event));
    }

    public static final class Conditions extends AbstractCriterionTriggerInstance {
        final String event;

        //? if >=1.20.1 {
        public Conditions(ContextAwarePredicate player, String event) {
        //? } else {
        public Conditions(EntityPredicate.Composite player, String event) {
        //? }
            super(ID, player);
            this.event = event;
        }
    }
}
*///? }
